/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryType;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.CheckForNull;
import javax.swing.SwingUtilities;

import org.geocedg.common.importer.dxf.DxfReferenceStorePolicy;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geogebra.common.util.debug.Log;
import org.geogebra.desktop.io.DocumentArchivePreflight;
import org.geogebra.desktop.main.GeoGebraPreferencesD;
import org.geogebra.desktop.util.LoggerD;

/**
 * DXF-BATCH O1-B (author decision of 2026-11-30): the native verification of a recovery archive
 * in an independent JVM, so that its load never touches the global state of the live process
 * (the JVM-global automatic colour index and every other shared static). The live process
 * writes the archive; the separate JVM, started through the same entry point as the product
 * ({@link GeoCeDG#main} with {@value #DISPATCH}: the packaged launcher, or the current Java
 * runtime in development), runs the existing {@link DocumentArchivePreflight#validate} on
 * exactly those bytes (no second document reader) and answers with a typed result. The request
 * and the response carry the protocol, the operation identifier and the SHA-256 of the archive;
 * both are flat JSON objects read strictly on both sides. Every deviation (abnormal termination,
 * protocol error, insufficient memory, launch failure) and a Cancel are reported as failures
 * that leave the document untouched. The process tree ends with the call; the verifier also
 * ends by itself when the live process that asked, or the process that hosts it, ends. The
 * private directory, whose name carries the identity of the live process, is removed with the
 * call, by the verifier when the live process ended, or by a later sweep (at start-up and
 * before each verification). There is no time limit: the caller's Cancel ends the wait.
 */
final class GeoCeDGRecoveryVerifier {
	/** First argument of {@link GeoCeDG#main} that selects the verifier. */
	static final String DISPATCH = "--recovery-archive-verifier";
	/** Protocol identity carried by the request and the response. */
	static final String PROTOCOL = "geocedg-recovery-verify/1";
	static final String REQUEST = "request.json";
	static final String RESPONSE = "response.json";
	static final String ARCHIVE = "archive.cedg";
	/**
	 * Name prefix of the private directory of a verification, in the user temporary folder;
	 * the name continues with the process id and the start of the live process.
	 */
	static final String DIRECTORY_PREFIX = "geocedg-recovery-";
	/** Exit code of a verifier that wrote its response. */
	static final int EXIT_ANSWERED = 0;
	/**
	 * Exit code of a verifier that ran out of memory (after trying to answer); distinct from
	 * the codes of the Java launcher and of a native abort.
	 */
	static final int EXIT_OUT_OF_MEMORY = 87;
	/** Exit code of a verifier that could not answer, or that ended with its owner or host. */
	static final int EXIT_UNANSWERED = 2;
	private static final int MAX_MESSAGE_BYTES = 64 * 1024;
	private static final int MAX_DETAIL_CHARS = 512;
	private static final long POLL_MILLIS = 20;
	/** Age after which a private directory whose name names no process is abandoned. */
	private static final long UNOWNED_STALE_MILLIS = TimeUnit.HOURS.toMillis(24);
	/** Tolerance of a process start compared between two processes (clock granularity). */
	private static final long START_TOLERANCE_MILLIS = 1000;
	private static final int DELETE_ATTEMPTS = 5;
	private static final Pattern OWNED_DIRECTORY = Pattern.compile(
			Pattern.quote(DIRECTORY_PREFIX) + "([0-9]{1,18})-([0-9]{1,18})-.*");
	private static final Pattern SHA256 = Pattern.compile("[0-9a-f]{64}");
	private static final Pattern OPERATION_ID = Pattern.compile("[A-Za-z0-9._-]{1,128}");
	private static final Set<String> REQUEST_KEYS = Set.of("protocol", "operationId",
			"archiveSha256", "archiveBytes", "locusV2CreationEnabled", "extendedDxfEnabled",
			"maxReferences", "maxValues", "ownerPid", "ownerStartMillis");
	private static final Set<String> RESPONSE_KEYS = Set.of("protocol", "operationId",
			"archiveSha256", "result", "documentId", "detail", "startupMillis", "verifyMillis",
			"heapPeakBytes");
	/** The JSON null of a strictly read message. */
	private static final Object JSON_NULL = new Object();
	/**
	 * Names of the private directories of this process in use by a verification; created and
	 * registered under its lock, so that a sweep never removes one in use and removes every other.
	 */
	private static final Set<String> IN_USE = ConcurrentHashMap.newKeySet();

	private GeoCeDGRecoveryVerifier() {
	}

	/** Result the verifier JVM writes in its response. */
	enum Answer {
		/** the native preflight accepted the archive */
		VALID,
		/** the native preflight rejected the archive or failed reading it */
		INVALID,
		/** the verifier ran out of memory */
		OUT_OF_MEMORY,
		/** the archive read by the verifier is not the archive of the request */
		ARCHIVE_MISMATCH
	}

	/** Outcome of a verification, as seen by the live process. */
	enum Kind {
		/** verified: the native preflight of the separate JVM accepted the exact archive */
		VALID,
		/** the native preflight rejected the archive */
		INVALID,
		/** the separate JVM ran out of memory */
		OUT_OF_MEMORY,
		/** the response is missing, malformed or does not match the request */
		PROTOCOL_ERROR,
		/** the separate JVM ended without answering */
		ABNORMAL_EXIT,
		/** the separate JVM could not be started */
		LAUNCH_FAILED,
		/** the caller cancelled; the process tree was ended */
		CANCELLED
	}

	/**
	 * @param kind outcome
	 * @param detail diagnostic text, or empty
	 * @param exitCode exit code of the separate JVM, or -1
	 * @param wallMillis from the start of the process to its end (or to the end of the wait)
	 * @param startupMillis reported by the verifier: from the start of its JVM to its entry
	 * @param verifyMillis reported by the verifier: duration of the native preflight
	 * @param heapPeakBytes reported by the verifier: sum of the peak usage of its heap pools
	 *            (grows with its maximum heap; not the memory the load needs)
	 * @param documentId reported by the verifier: identity in the archive, or null
	 * @param cancelMillis for a Cancel: from its observation to the end of the process tree
	 */
	record Outcome(Kind kind, String detail, int exitCode, long wallMillis, long startupMillis,
			long verifyMillis, long heapPeakBytes, @CheckForNull String documentId,
			long cancelMillis) {
		boolean valid() {
			return kind == Kind.VALID;
		}

		static Outcome of(Kind kind, String detail, int exitCode, long wallMillis) {
			return new Outcome(kind, detail, exitCode, wallMillis, -1, -1, -1, null, -1);
		}
	}

	/**
	 * The request of one verification.
	 *
	 * @param operationId operation identifier ({@code [A-Za-z0-9._-]}, at most 128)
	 * @param archiveSha256 SHA-256 of the archive, lowercase hexadecimal
	 * @param archiveBytes length of the archive
	 * @param locusV2CreationEnabled runtime feature of the live configuration
	 * @param extendedDxfEnabled runtime feature of the live configuration
	 * @param maxReferences store budget of the live configuration
	 * @param maxValues store budget of the live configuration
	 * @param ownerPid process id of the live process that asks
	 * @param ownerStartMillis start of that process (epoch milliseconds), or 0 if unknown
	 */
	record Request(String operationId, String archiveSha256, long archiveBytes,
			boolean locusV2CreationEnabled, boolean extendedDxfEnabled, int maxReferences,
			long maxValues, long ownerPid, long ownerStartMillis) {
		/**
		 * @param operationId operation identifier
		 * @param archive the archive
		 * @param config live configuration whose preflight values are carried
		 * @return the request of this process
		 */
		static Request of(String operationId, byte[] archive, AppConfigGeoCeDG config) {
			DxfReferenceStorePolicy policy = config.getReferenceStorePolicy();
			return new Request(operationId, GeoCeDGExpertWorker.sha256(archive), archive.length,
					config.getRuntimeFeatureService().isLocusV2CreationEnabled(),
					config.getRuntimeFeatureService().isExtendedDxfEnabled(),
					policy.maxReferences(), policy.maxValues(), Owner.PID, Owner.START_MILLIS);
		}

		String json() {
			Map<String, Object> object = new LinkedHashMap<>();
			object.put("protocol", PROTOCOL);
			object.put("operationId", operationId);
			object.put("archiveSha256", archiveSha256);
			object.put("archiveBytes", archiveBytes);
			object.put("locusV2CreationEnabled", locusV2CreationEnabled);
			object.put("extendedDxfEnabled", extendedDxfEnabled);
			object.put("maxReferences", (long) maxReferences);
			object.put("maxValues", maxValues);
			object.put("ownerPid", ownerPid);
			object.put("ownerStartMillis", ownerStartMillis);
			return GeoCeDGRecoveryVerifier.json(object);
		}

		static Request parse(byte[] raw) throws IOException {
			Map<String, Object> object = strictObject(raw, REQUEST_KEYS);
			long references = number(object, "maxReferences");
			Request request = new Request(text(object, "operationId"),
					text(object, "archiveSha256"), number(object, "archiveBytes"),
					bool(object, "locusV2CreationEnabled"), bool(object, "extendedDxfEnabled"),
					(int) Math.min(references, Integer.MAX_VALUE), number(object, "maxValues"),
					number(object, "ownerPid"), number(object, "ownerStartMillis"));
			// no size limit of its own: only what one byte array can hold
			if (!PROTOCOL.equals(text(object, "protocol"))
					|| !OPERATION_ID.matcher(request.operationId).matches()
					|| !SHA256.matcher(request.archiveSha256).matches()
					|| request.archiveBytes == 0
					|| request.archiveBytes > Integer.MAX_VALUE - 8
					|| references > Integer.MAX_VALUE
					|| request.ownerPid == 0) {
				throw new IOException("request outside the protocol");
			}
			return request;
		}
	}

	/** This process, as the owner of the verifications it asks for. */
	private static final class Owner {
		static final long PID = ProcessHandle.current().pid();
		static final long START_MILLIS = startMillis(ProcessHandle.current());

		private Owner() {
		}
	}

	private static long startMillis(ProcessHandle process) {
		return process.info().startInstant().map(Instant::toEpochMilli).orElse(0L);
	}

	/**
	 * @param pid process id
	 * @param startMillis its start (epoch milliseconds), or 0 if unknown
	 * @return the process, if it is alive and is the one that started then
	 */
	private static Optional<ProcessHandle> process(long pid, long startMillis) {
		return ProcessHandle.of(pid).filter(ProcessHandle::isAlive).filter(process -> {
			long started = startMillis(process);
			return startMillis == 0 || started == 0
					|| Math.abs(started - startMillis) <= START_TOLERANCE_MILLIS;
		});
	}

	/**
	 * @param pid process id of the live process
	 * @param startMillis its start, or 0
	 * @return the name prefix of its private directories
	 */
	static String directoryPrefix(long pid, long startMillis) {
		return DIRECTORY_PREFIX + pid + "-" + startMillis + "-";
	}

	/** How the separate JVM is started (tests start other entry points). */
	interface Launch {
		/**
		 * @param directory private directory of the verification
		 * @param heapBytes maximum heap of the separate JVM
		 * @return the started process
		 * @throws IOException if it cannot be started
		 */
		Process start(Path directory, long heapBytes) throws IOException;
	}

	/**
	 * The product launch: the packaged launcher named by {@code jpackage.app-path} with
	 * {@value #DISPATCH}, or, in development, the current Java runtime with
	 * {@link GeoCeDG#main} and {@value #DISPATCH} (the same dispatch).
	 */
	static final Launch PRODUCT = (directory, heapBytes) -> {
		String appPath = System.getProperty(GeoCeDGBundledToolCatalog.LAUNCHER_PROPERTY);
		if (appPath == null) {
			return javaLaunch(GeoCeDG.class.getName(), true, List.of()).start(directory,
					heapBytes);
		}
		Path launcher = Path.of(appPath).toAbsolutePath().normalize();
		if (!Files.isRegularFile(launcher)) {
			throw new IOException("Packaged GeoCeDG launcher is unavailable");
		}
		ProcessBuilder builder = GeoCeDGClassicDiagnosticLaunch.processBuilder(
				List.of(launcher.toString(), DISPATCH, directory.toString()));
		clearJavaEnvironment(builder);
		String heap = heapOption(heapBytes);
		StringBuilder options = new StringBuilder(heap == null ? "" : heap);
		options.append(" \"-Djava.io.tmpdir=").append(directory).append('"');
		for (String option : crashOptions(directory)) {
			options.append(" \"").append(option).append('"');
		}
		builder.environment().put("JAVA_TOOL_OPTIONS", options.toString().trim());
		return builder.start();
	};

	/**
	 * Crash output of the separate JVM stays in its private directory (removed with it): no
	 * core dump, which would hold the document, and the crash and replay logs there.
	 */
	private static List<String> crashOptions(Path directory) {
		return List.of("-XX:-CreateCoredumpOnCrash",
				"-XX:ErrorFile=" + directory.resolve("hs_err_%p.log"),
				"-XX:ReplayDataFile=" + directory.resolve("replay_%p.log"));
	}

	/**
	 * A launch through the current Java runtime.
	 *
	 * @param mainClass entry point
	 * @param dispatch whether {@value #DISPATCH} precedes the directory argument
	 * @param extraOptions further JVM options, after the heap option
	 * @return the launch
	 */
	static Launch javaLaunch(String mainClass, boolean dispatch, List<String> extraOptions) {
		return (directory, heapBytes) -> {
			Path bin = Path.of(System.getProperty("java.home"), "bin");
			Path executable = bin.resolve(File.separatorChar == '\\' ? "javaw.exe" : "java");
			if (!Files.isRegularFile(executable)) {
				throw new IOException("Current runtime cannot start a separate Java verifier");
			}
			List<String> arguments = new ArrayList<>();
			String heap = heapOption(heapBytes);
			if (heap != null) {
				arguments.add(heap);
			}
			arguments.add("-Djava.io.tmpdir=" + directory);
			arguments.addAll(crashOptions(directory));
			arguments.addAll(extraOptions);
			arguments.addAll(GeoCeDGClassicDiagnosticLaunch.moduleAccessOptions(
					ManagementFactory.getRuntimeMXBean().getInputArguments()));
			arguments.addAll(List.of("-cp", System.getProperty("java.class.path"), mainClass));
			if (dispatch) {
				arguments.add(DISPATCH);
			}
			arguments.add(directory.toString());
			// the class path can exceed the Windows command-line length: an argument file, in
			// the encoding the launcher reads it with (a path it cannot encode fails here)
			Path argumentFile = directory.resolve("verifier.args");
			Files.write(argumentFile, arguments.stream().map(GeoCeDGRecoveryVerifier::quote)
					.toList(), nativeCharset());
			ProcessBuilder builder = GeoCeDGClassicDiagnosticLaunch.processBuilder(
					List.of(executable.toString(), "@" + argumentFile));
			clearJavaEnvironment(builder);
			return builder.start();
		};
	}

	private static Charset nativeCharset() {
		String name = System.getProperty("native.encoding");
		try {
			return name == null ? Charset.defaultCharset() : Charset.forName(name);
		} catch (IllegalArgumentException unsupported) {
			return Charset.defaultCharset();
		}
	}

	private static void clearJavaEnvironment(ProcessBuilder builder) {
		builder.environment().remove("JDK_JAVA_OPTIONS");
		builder.environment().remove("_JAVA_OPTIONS");
		builder.environment().remove("JAVA_TOOL_OPTIONS");
	}

	/** @return the maximum heap of the live process for the verifier, or null if unbounded */
	private static @CheckForNull String heapOption(long heapBytes) {
		if (heapBytes <= 0 || heapBytes == Long.MAX_VALUE) {
			return null;
		}
		return "-Xmx" + Math.max(64, heapBytes / (1024 * 1024)) + "m";
	}

	private static String quote(String argument) {
		return "\"" + argument.replace("\\", "\\\\").replace("\"", "\\\"")
				.replace("\n", "\\n").replace("\r", "\\r") + "\"";
	}

	// ------------------------------------------------ live process

	/**
	 * Verifies the archive in a separate JVM with the maximum heap of the live process. Blocks
	 * the calling thread, never the event thread, until the verifier ends or the caller
	 * cancels; the process tree is gone when this returns, and the private directory is
	 * removed then or as soon as the process ends. The private directories of earlier
	 * verifications whose live process ended are removed meanwhile, on another thread.
	 *
	 * @param archive archive bytes (never changed)
	 * @param request request of this archive
	 * @param cancelled polled every {@value #POLL_MILLIS} ms
	 * @param launch how to start the separate JVM
	 * @return the outcome; never throws for a verification failure
	 */
	static Outcome verify(byte[] archive, Request request, BooleanSupplier cancelled,
			Launch launch) {
		if (SwingUtilities.isEventDispatchThread()) {
			throw new IllegalStateException("the verification never blocks the event thread");
		}
		long start = System.nanoTime();
		sweepAbandonedInBackground();
		Path directory;
		try {
			synchronized (IN_USE) {
				directory = Files.createTempDirectory(
						directoryPrefix(Owner.PID, Owner.START_MILLIS));
				IN_USE.add(directory.getFileName().toString());
			}
		} catch (IOException failure) {
			return Outcome.of(Kind.LAUNCH_FAILED, "private directory: " + failure, -1, 0);
		}
		Process process = null;
		boolean interrupted = false;
		try {
			Files.write(directory.resolve(ARCHIVE), archive, StandardOpenOption.CREATE_NEW);
			Files.writeString(directory.resolve(REQUEST), request.json(),
					StandardOpenOption.CREATE_NEW);
			if (cancelled.getAsBoolean()) {
				return Outcome.of(Kind.CANCELLED, "before the start", -1, millis(start));
			}
			process = launch.start(directory, Runtime.getRuntime().maxMemory());
			process.getOutputStream().close();
			while (!process.waitFor(POLL_MILLIS, TimeUnit.MILLISECONDS)) {
				if (cancelled.getAsBoolean()) {
					long observed = System.nanoTime();
					endTree(process);
					return new Outcome(Kind.CANCELLED, "during the verification", -1,
							millis(start), -1, -1, -1, null, millis(observed));
				}
			}
			return read(directory, request, process.exitValue(), millis(start));
		} catch (IOException failure) {
			return Outcome.of(Kind.LAUNCH_FAILED, String.valueOf(failure), -1, millis(start));
		} catch (InterruptedException interruption) {
			// the flag is restored after the process tree ended, which waits
			interrupted = true;
			return Outcome.of(Kind.CANCELLED, "interrupted", -1, millis(start));
		} finally {
			if (process != null && process.isAlive()) {
				endTree(process);
			}
			if (process != null && process.isAlive()) {
				process.onExit().thenRun(() -> release(directory));
			} else {
				release(directory);
			}
			if (interrupted) {
				Thread.currentThread().interrupt();
			}
		}
	}

	private static Outcome read(Path directory, Request request, int exitCode, long wall) {
		Path response = directory.resolve(RESPONSE);
		if (!Files.isRegularFile(response, LinkOption.NOFOLLOW_LINKS)) {
			Kind kind = exitCode == EXIT_OUT_OF_MEMORY ? Kind.OUT_OF_MEMORY
					: exitCode == EXIT_ANSWERED ? Kind.PROTOCOL_ERROR : Kind.ABNORMAL_EXIT;
			return Outcome.of(kind, "no response, exit " + exitCode, exitCode, wall);
		}
		try {
			Map<String, Object> object = strictObject(
					GeoCeDGExpertWorker.readBounded(response, MAX_MESSAGE_BYTES), RESPONSE_KEYS);
			Answer answer = Answer.valueOf(text(object, "result"));
			String documentId = object.get("documentId") == JSON_NULL ? null
					: text(object, "documentId");
			String detail = text(object, "detail");
			if (!PROTOCOL.equals(text(object, "protocol"))
					|| !request.operationId().equals(text(object, "operationId"))
					|| !request.archiveSha256().equals(text(object, "archiveSha256"))
					|| !boundedDetail(detail).equals(detail)
					|| (answer == Answer.OUT_OF_MEMORY) != (exitCode == EXIT_OUT_OF_MEMORY)
					|| (answer != Answer.OUT_OF_MEMORY && exitCode != EXIT_ANSWERED)) {
				return Outcome.of(Kind.PROTOCOL_ERROR, "response does not match the request"
						+ ", exit " + exitCode, exitCode, wall);
			}
			Kind kind = switch (answer) {
			case VALID -> Kind.VALID;
			case INVALID -> Kind.INVALID;
			case OUT_OF_MEMORY -> Kind.OUT_OF_MEMORY;
			case ARCHIVE_MISMATCH -> Kind.PROTOCOL_ERROR;
			};
			return new Outcome(kind, answer + (detail.isEmpty() ? "" : ": " + detail), exitCode,
					wall, number(object, "startupMillis"), number(object, "verifyMillis"),
					number(object, "heapPeakBytes"), documentId, -1);
		} catch (IOException | IllegalArgumentException failure) {
			return Outcome.of(Kind.PROTOCOL_ERROR, "invalid response: " + failure, exitCode,
					wall);
		}
	}

	/** Ends the process and every descendant (the packaged launcher hosts the JVM in one). */
	private static void endTree(Process process) {
		List<ProcessHandle> descendants = process.descendants().toList();
		descendants.forEach(ProcessHandle::destroyForcibly);
		process.destroyForcibly();
		try {
			process.waitFor(5, TimeUnit.SECONDS);
			for (ProcessHandle descendant : descendants) {
				descendant.onExit().get(5, TimeUnit.SECONDS);
			}
		} catch (InterruptedException interrupted) {
			Thread.currentThread().interrupt();
		} catch (Exception notEnded) {
			Log.error("recovery verifier: a process did not end: " + notEnded);
		}
	}

	/**
	 * Removes the private directory of a finished verification; if it cannot be removed now
	 * (a scanner holds a file), it is no longer in use and a later sweep removes it.
	 */
	private static void release(Path directory) {
		deleteDirectory(directory, DELETE_ATTEMPTS);
		IN_USE.remove(directory.getFileName().toString());
	}

	/** Runs {@link #sweepAbandoned} on a daemon thread (at start-up, before a verification). */
	static void sweepAbandonedInBackground() {
		Thread sweep = new Thread(GeoCeDGRecoveryVerifier::sweepAbandoned,
				"geocedg-recovery-sweep");
		sweep.setDaemon(true);
		sweep.setPriority(Thread.MIN_PRIORITY);
		sweep.start();
	}

	/**
	 * Removes the private directories of earlier verifications whose live process ended (it
	 * died before removing them) or that could not be removed at the time: plain directories
	 * whose name names a process that is no longer alive, plain directories of this process
	 * no longer in use, and plain directories whose name names no process, after
	 * {@link #UNOWNED_STALE_MILLIS}. Links, junctions and files are never touched, and the
	 * directories of another live GeoCeDG, whatever its version, are kept.
	 */
	static void sweepAbandoned() {
		List<Path> abandoned = new ArrayList<>();
		try (DirectoryStream<Path> entries = Files.newDirectoryStream(
				Path.of(System.getProperty("java.io.tmpdir")), DIRECTORY_PREFIX + "*")) {
			for (Path entry : entries) {
				BasicFileAttributes attributes;
				try {
					attributes = Files.readAttributes(entry, BasicFileAttributes.class,
							LinkOption.NOFOLLOW_LINKS);
				} catch (IOException gone) {
					continue;
				}
				if (attributes.isDirectory() && !attributes.isOther()
						&& !attributes.isSymbolicLink() && abandoned(entry, attributes)) {
					abandoned.add(entry);
				}
			}
		} catch (IOException | RuntimeException failure) {
			Log.debug("recovery verifier: sweep: " + failure);
		}
		abandoned.forEach(directory -> deleteDirectory(directory, DELETE_ATTEMPTS));
	}

	private static boolean abandoned(Path directory, BasicFileAttributes attributes) {
		Matcher owner = OWNED_DIRECTORY.matcher(directory.getFileName().toString());
		if (owner.matches()) {
			long pid = Long.parseLong(owner.group(1));
			long started = Long.parseLong(owner.group(2));
			if (pid == Owner.PID && started == Owner.START_MILLIS) {
				synchronized (IN_USE) {
					return !IN_USE.contains(directory.getFileName().toString());
				}
			}
			return process(pid, started).isEmpty();
		}
		return attributes.lastModifiedTime().toMillis()
				< System.currentTimeMillis() - UNOWNED_STALE_MILLIS;
	}

	/**
	 * @param directory directory to remove with its content; a link or a junction inside is
	 *            removed itself, never entered
	 * @param attempts attempts, 100 ms apart (a scanner may hold a file for a moment)
	 * @return whether it is gone
	 */
	static boolean deleteDirectory(Path directory, int attempts) {
		for (int attempt = 1; attempt <= attempts; attempt++) {
			if (attempt > 1) {
				try {
					Thread.sleep(100);
				} catch (InterruptedException interrupted) {
					Thread.currentThread().interrupt();
					return false;
				}
			}
			try {
				Files.walkFileTree(directory, new TreeRemoval());
				return true;
			} catch (IOException failure) {
				if (attempt == attempts) {
					Log.debug("recovery verifier: directory not removed: " + failure);
				}
			}
		}
		return false;
	}

	/** Removes a tree without following a link or a junction (an "other" directory). */
	private static final class TreeRemoval extends SimpleFileVisitor<Path> {
		@Override
		public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes)
				throws IOException {
			if (attributes.isOther()) {
				Files.deleteIfExists(directory);
				return FileVisitResult.SKIP_SUBTREE;
			}
			return FileVisitResult.CONTINUE;
		}

		@Override
		public FileVisitResult visitFile(Path file, BasicFileAttributes attributes)
				throws IOException {
			Files.deleteIfExists(file);
			return FileVisitResult.CONTINUE;
		}

		@Override
		public FileVisitResult visitFileFailed(Path file, IOException failure)
				throws IOException {
			// a dangling or unreadable link or junction: removed as a link, never entered
			BasicFileAttributes attributes;
			try {
				attributes = Files.readAttributes(file, BasicFileAttributes.class,
						LinkOption.NOFOLLOW_LINKS);
			} catch (NoSuchFileException gone) {
				return FileVisitResult.CONTINUE;
			}
			if (attributes.isSymbolicLink() || attributes.isOther()) {
				Files.deleteIfExists(file);
				return FileVisitResult.CONTINUE;
			}
			if (failure instanceof NoSuchFileException) {
				return FileVisitResult.CONTINUE;
			}
			throw failure;
		}

		@Override
		public FileVisitResult postVisitDirectory(Path directory, IOException failure)
				throws IOException {
			if (failure != null && !(failure instanceof NoSuchFileException)) {
				throw failure;
			}
			Files.deleteIfExists(directory);
			return FileVisitResult.CONTINUE;
		}
	}

	private static long millis(long startNanos) {
		return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
	}

	// ------------------------------------------------ strict JSON

	/** Writes a flat JSON object of strings, non-negative integers, booleans and nulls. */
	static String json(Map<String, ?> object) {
		StringBuilder out = new StringBuilder("{");
		for (Map.Entry<String, ?> entry : object.entrySet()) {
			if (out.length() > 1) {
				out.append(',');
			}
			quoteJson(out, entry.getKey());
			out.append(':');
			Object value = entry.getValue();
			if (value == null) {
				out.append("null");
			} else if (value instanceof String string) {
				quoteJson(out, string);
			} else if (value instanceof Long || value instanceof Boolean) {
				out.append(value);
			} else {
				throw new IllegalArgumentException("not a protocol value: " + value);
			}
		}
		return out.append('}').toString();
	}

	private static void quoteJson(StringBuilder out, String text) {
		out.append('"');
		for (int i = 0; i < text.length(); i++) {
			char ch = text.charAt(i);
			if (ch == '"' || ch == '\\') {
				out.append('\\').append(ch);
			} else if (ch < 0x20) {
				out.append('\\').append('u')
						.append(String.format(Locale.ROOT, "%04x", (int) ch));
			} else {
				out.append(ch);
			}
		}
		out.append('"');
	}

	/**
	 * Reads one flat JSON object strictly (RFC 8259, restricted to what the protocol uses):
	 * valid UTF-8; string, non-negative integer, boolean and null values only; no duplicate
	 * keys, no other separator than {@code :} and {@code ,}, no control character (escaped or
	 * not) and no unpaired surrogate in a string, nothing after the object; exactly the given
	 * keys.
	 */
	static Map<String, Object> strictObject(byte[] raw, Set<String> keys) throws IOException {
		String json;
		try {
			json = StandardCharsets.UTF_8.newDecoder()
					.onMalformedInput(CodingErrorAction.REPORT)
					.onUnmappableCharacter(CodingErrorAction.REPORT)
					.decode(ByteBuffer.wrap(raw)).toString();
		} catch (CharacterCodingException failure) {
			throw new IOException("message is not UTF-8", failure);
		}
		Map<String, Object> object = new StrictReader(json).object();
		if (!object.keySet().equals(keys)) {
			throw new IOException("message keys " + new TreeSet<>(object.keySet()));
		}
		return object;
	}

	private static final class StrictReader {
		private static final String HEX = "0123456789abcdefABCDEF";
		private final String text;
		private int at;

		StrictReader(String text) {
			this.text = text;
		}

		Map<String, Object> object() throws IOException {
			space();
			expect('{');
			Map<String, Object> object = new LinkedHashMap<>();
			space();
			if (peek() == '}') {
				at++;
			} else {
				while (true) {
					space();
					String key = string();
					if (object.containsKey(key)) {
						throw new IOException("duplicate key " + key);
					}
					space();
					expect(':');
					space();
					object.put(key, value());
					space();
					char separator = next();
					if (separator == '}') {
						break;
					}
					if (separator != ',') {
						throw new IOException("unexpected separator at " + (at - 1));
					}
				}
			}
			space();
			if (at != text.length()) {
				throw new IOException("trailing data after the message");
			}
			return object;
		}

		private Object value() throws IOException {
			char ch = peek();
			if (ch == '"') {
				return string();
			}
			if (ch >= '0' && ch <= '9') {
				return number();
			}
			for (String literal : List.of("true", "false", "null")) {
				if (text.startsWith(literal, at)) {
					at += literal.length();
					return "null".equals(literal) ? JSON_NULL : Boolean.valueOf(literal);
				}
			}
			throw new IOException("unexpected value at " + at);
		}

		private Long number() throws IOException {
			int start = at;
			long value = 0;
			while (at < text.length() && text.charAt(at) >= '0' && text.charAt(at) <= '9') {
				try {
					value = Math.addExact(Math.multiplyExact(value, 10), text.charAt(at) - '0');
				} catch (ArithmeticException overflow) {
					throw new IOException("number out of range at " + start);
				}
				at++;
			}
			if (at - start > 1 && text.charAt(start) == '0') {
				throw new IOException("leading zero at " + start);
			}
			return value;
		}

		private String string() throws IOException {
			expect('"');
			StringBuilder out = new StringBuilder();
			while (true) {
				char ch = next();
				if (ch == '"') {
					return checked(out.toString());
				}
				if (ch < 0x20) {
					throw new IOException("control character in a string at " + (at - 1));
				}
				if (ch != '\\') {
					out.append(ch);
					continue;
				}
				char escape = next();
				switch (escape) {
				case '"', '\\', '/' -> out.append(escape);
				case 'b' -> out.append('\b');
				case 'f' -> out.append('\f');
				case 'n' -> out.append('\n');
				case 'r' -> out.append('\r');
				case 't' -> out.append('\t');
				case 'u' -> out.append(hex());
				default -> throw new IOException("invalid escape at " + (at - 1));
				}
			}
		}

		/** @return the string, if it has no control character and no unpaired surrogate */
		private String checked(String value) throws IOException {
			for (int i = 0; i < value.length(); i++) {
				char ch = value.charAt(i);
				boolean paired = Character.isHighSurrogate(ch) && i + 1 < value.length()
						&& Character.isLowSurrogate(value.charAt(i + 1));
				if (ch < 0x20 || ch == 0x7f || (Character.isSurrogate(ch) && !paired)) {
					throw new IOException("control character or unpaired surrogate in a string");
				}
				if (paired) {
					i++;
				}
			}
			return value;
		}

		private char hex() throws IOException {
			int value = 0;
			for (int i = 0; i < 4; i++) {
				int digit = HEX.indexOf(next());
				if (digit < 0) {
					throw new IOException("invalid escape at " + (at - 1));
				}
				value = value * 16 + (digit > 15 ? digit - 6 : digit);
			}
			return (char) value;
		}

		private void space() {
			while (at < text.length() && " \t\n\r".indexOf(text.charAt(at)) >= 0) {
				at++;
			}
		}

		private char peek() throws IOException {
			if (at >= text.length()) {
				throw new IOException("incomplete message");
			}
			return text.charAt(at);
		}

		private char next() throws IOException {
			char ch = peek();
			at++;
			return ch;
		}

		private void expect(char wanted) throws IOException {
			if (next() != wanted) {
				throw new IOException("expected '" + wanted + "' at " + (at - 1));
			}
		}
	}

	private static String text(Map<String, Object> object, String key) throws IOException {
		if (object.get(key) instanceof String value) {
			return value;
		}
		throw new IOException(key + " is not a string");
	}

	private static long number(Map<String, Object> object, String key) throws IOException {
		if (object.get(key) instanceof Long value) {
			return value;
		}
		throw new IOException(key + " is not a non-negative integer");
	}

	private static boolean bool(Map<String, Object> object, String key) throws IOException {
		if (object.get(key) instanceof Boolean value) {
			return value;
		}
		throw new IOException(key + " is not a boolean");
	}

	// ------------------------------------------------ separate JVM

	static boolean isDispatch(String[] arguments) {
		return arguments.length > 0 && DISPATCH.equals(arguments[0]);
	}

	/** What the verifier runs on the archive: in the product, the native preflight. */
	interface Validation {
		/**
		 * @param archive the archive
		 * @param config the preflight configuration of the live process
		 * @return whether the archive is accepted
		 * @throws Exception if it cannot be read
		 */
		boolean validate(byte[] archive, AppConfigGeoCeDG config) throws Exception;
	}

	/**
	 * Entry of the separate JVM ({@link GeoCeDG#main} with {@value #DISPATCH}): reads the
	 * request and the archive of the private directory, runs the native preflight of the
	 * product on the event thread of this JVM, writes the typed response and halts. It never
	 * shows a window, reads the user preferences or touches the live process.
	 *
	 * @param args the private directory
	 */
	static void main(String[] args) {
		int code;
		try {
			code = run(args, DocumentArchivePreflight::validate);
		} catch (OutOfMemoryError oom) {
			code = EXIT_OUT_OF_MEMORY;
		} catch (Exception | Error unexpected) {
			code = EXIT_UNANSWERED;
		}
		// no shutdown hook, no lingering thread: the response is complete or absent
		Runtime.getRuntime().halt(code);
	}

	/**
	 * The verification of the separate JVM.
	 *
	 * @param args the private directory
	 * @param validation what is run on the archive
	 * @return the exit code
	 */
	static int run(String[] args, Validation validation) {
		long entry = System.currentTimeMillis();
		if (args.length != 1) {
			return EXIT_UNANSWERED;
		}
		Path directory = Path.of(args[0]);
		Request request;
		try {
			Log.setLogger(new LoggerD());
			// a private portable preference file: the user preferences are never read
			GeoGebraPreferencesD.setPropertyFileName(
					directory.resolve("preferences.properties").toString());
			request = Request.parse(GeoCeDGExpertWorker.readBounded(
					directory.resolve(REQUEST), MAX_MESSAGE_BYTES));
		} catch (OutOfMemoryError oom) {
			return EXIT_OUT_OF_MEMORY;
		} catch (Exception | Error unreadable) {
			return EXIT_UNANSWERED;
		}
		watch(directory, request);
		long startup = Math.max(0, entry - ManagementFactory.getRuntimeMXBean().getStartTime());
		try {
			Path archivePath = directory.resolve(ARCHIVE);
			long size = Files.readAttributes(archivePath, BasicFileAttributes.class,
					LinkOption.NOFOLLOW_LINKS).size();
			if (size != request.archiveBytes()) {
				answer(directory, request, Answer.ARCHIVE_MISMATCH, null, "bytes " + size,
						startup, 0);
				return EXIT_ANSWERED;
			}
			byte[] archive = GeoCeDGExpertWorker.readBounded(archivePath,
					(int) request.archiveBytes());
			String digest = GeoCeDGExpertWorker.sha256(archive);
			if (archive.length != request.archiveBytes()
					|| !digest.equals(request.archiveSha256())) {
				answer(directory, request, Answer.ARCHIVE_MISMATCH, null,
						"bytes " + archive.length + ", sha-256 " + digest, startup, 0);
				return EXIT_ANSWERED;
			}
			AppConfigGeoCeDG config = AppGeoCeDG.documentPreflightConfig(
					request.locusV2CreationEnabled(), request.extendedDxfEnabled(),
					DxfReferenceStorePolicy.of(request.maxReferences(), request.maxValues()));
			long start = System.nanoTime();
			Object[] result = new Object[1];
			SwingUtilities.invokeAndWait(() -> {
				try {
					result[0] = validation.validate(archive, config);
				} catch (Exception | Error failure) {
					result[0] = failure;
				}
			});
			long verify = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
			if (result[0] instanceof OutOfMemoryError oom) {
				throw oom;
			}
			boolean valid = Boolean.TRUE.equals(result[0]);
			String detail = result[0] instanceof Throwable failure
					? failure.getClass().getSimpleName() + " " + failure.getMessage()
					: valid ? "" : "rejected by the native preflight";
			answer(directory, request, valid ? Answer.VALID : Answer.INVALID,
					valid ? GeoCeDGRecoverySnapshot.documentId(archive) : null, detail, startup,
					verify);
			return EXIT_ANSWERED;
		} catch (OutOfMemoryError oom) {
			try {
				answer(directory, request, Answer.OUT_OF_MEMORY, null, "", startup, 0);
			} catch (Exception | Error unanswered) {
				// no memory left to answer: the exit code tells
			}
			return EXIT_OUT_OF_MEMORY;
		} catch (Exception | Error failure) {
			try {
				answer(directory, request, Answer.INVALID, null,
						failure.getClass().getSimpleName() + " " + failure.getMessage(),
						startup, 0);
				return EXIT_ANSWERED;
			} catch (Exception | Error unanswered) {
				return EXIT_UNANSWERED;
			}
		}
	}

	/**
	 * The verifier never outlives the live process that asked (its pid and start) nor the
	 * process that hosts it: when the live process ends, the verifier removes the private
	 * directory, which nobody else would remove, and halts without answering; when its host
	 * ends, it halts.
	 *
	 * @param directory private directory
	 * @param request request naming the live process
	 */
	static void watch(Path directory, Request request) {
		Optional<ProcessHandle> owner = process(request.ownerPid(), request.ownerStartMillis());
		if (owner.isEmpty()) {
			abandon(directory);
			return;
		}
		owner.get().onExit().thenRun(() -> abandon(directory));
		Optional<ProcessHandle> host;
		try {
			host = ProcessHandle.current().parent();
		} catch (UnsupportedOperationException unknown) {
			return;
		}
		if (host.isEmpty()) {
			// the host already ended (a Cancel raced the start): nobody waits for an answer
			Runtime.getRuntime().halt(EXIT_UNANSWERED);
			return;
		}
		host.get().onExit().thenRun(() -> {
			if (process(request.ownerPid(), request.ownerStartMillis()).isEmpty()) {
				abandon(directory);
			}
			Runtime.getRuntime().halt(EXIT_UNANSWERED);
		});
	}

	private static void abandon(Path directory) {
		deleteDirectory(directory, DELETE_ATTEMPTS);
		Runtime.getRuntime().halt(EXIT_UNANSWERED);
	}

	/** @return printable ASCII, at most {@value #MAX_DETAIL_CHARS} characters */
	static String boundedDetail(@CheckForNull String detail) {
		String text = detail == null ? "" : detail;
		StringBuilder out = new StringBuilder();
		for (int i = 0; i < text.length() && out.length() < MAX_DETAIL_CHARS; i++) {
			char ch = text.charAt(i);
			out.append(ch >= 0x20 && ch < 0x7f ? ch : '?');
		}
		return out.toString();
	}

	private static void answer(Path directory, Request request, Answer answer,
			@CheckForNull String documentId, String detail, long startup, long verify)
			throws IOException {
		long heapPeak = 0;
		for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
			if (pool.getType() == MemoryType.HEAP && pool.getPeakUsage() != null) {
				heapPeak += pool.getPeakUsage().getUsed();
			}
		}
		Map<String, Object> object = new LinkedHashMap<>();
		object.put("protocol", PROTOCOL);
		object.put("operationId", request.operationId());
		// the digest of the request: the verifier read exactly those bytes, or answers that
		// it did not (ARCHIVE_MISMATCH, with what it read in the detail)
		object.put("archiveSha256", request.archiveSha256());
		object.put("result", answer.name());
		object.put("documentId", documentId);
		object.put("detail", boundedDetail(detail));
		object.put("startupMillis", startup);
		object.put("verifyMillis", verify);
		object.put("heapPeakBytes", heapPeak);
		// complete or absent: written aside, then moved in one step
		Path temporary = directory.resolve(RESPONSE + ".tmp");
		Files.deleteIfExists(temporary);
		Files.writeString(temporary, json(object), StandardCharsets.UTF_8,
				StandardOpenOption.CREATE_NEW);
		Files.move(temporary, directory.resolve(RESPONSE), StandardCopyOption.ATOMIC_MOVE);
	}
}
