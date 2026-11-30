/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Frame;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.swing.SwingUtilities;

import org.geocedg.common.importer.dxf.batch.DxfBatchCause;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geogebra.common.kernel.AutoColor;
import org.geogebra.common.util.debug.Log;
import org.geogebra.desktop.gui.app.GeoGebraFrame;
import org.geogebra.desktop.io.DocumentArchivePreflight;
import org.geogebra.desktop.main.GeoGebraPreferencesD;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * DXF-BATCH O1-B (author decision of 2026-11-30) at level D: the native verification of the
 * recovery archive in a separate JVM. The exact archive is accepted by the product preflight
 * of that JVM; the live process keeps its global state; the protocol is read strictly; every
 * protocol deviation, abnormal end, lack of memory, launch failure and Cancel is a failure that
 * leaves the document untouched; the process tree and the private directory never outlive the
 * verification, nor the live process; a document changed during the verification is refused
 * at {@code E_begin}.
 */
@ExtendWith(G9U1TestApp.Lifecycle.class)
class GeoCeDGRecoveryVerifierTest {
	private static final String[] DOCUMENT = {"A=(1,1)", "B=(4,2)", "s=Segment(A,B)",
			"f(x)=x^2", "g(x)=sin(x)", "c=Circle(A,B)"};

	private static AppGeoCeDG document() throws Exception {
		return GeoCeDGDxfBatchI0Test.live(DOCUMENT);
	}

	private static GeoCeDGRecoveryVerifier.Request request(AppGeoCeDG app, byte[] archive) {
		return GeoCeDGRecoveryVerifier.Request.of("o1b-test", archive,
				(AppConfigGeoCeDG) app.getConfig());
	}

	/** @return the request, owned by another process */
	private static GeoCeDGRecoveryVerifier.Request owned(GeoCeDGRecoveryVerifier.Request request,
			ProcessHandle owner) {
		return new GeoCeDGRecoveryVerifier.Request(request.operationId(),
				request.archiveSha256(), request.archiveBytes(), request.locusV2CreationEnabled(),
				request.extendedDxfEnabled(), request.maxReferences(), request.maxValues(),
				owner.pid(), start(owner));
	}

	private static long start(ProcessHandle process) {
		return process.info().startInstant().map(Instant::toEpochMilli).orElse(0L);
	}

	private static byte[] archive(AppGeoCeDG app) throws Exception {
		return PreG9BR6PlusF3Fixtures.onEdt(() -> GeoCeDGRecoverySnapshot.write(app));
	}

	private static GeoCeDGRecoveryVerifier.Launch fake(Class<?> main) {
		return fake(main, List.of());
	}

	private static GeoCeDGRecoveryVerifier.Launch fake(Class<?> main, List<String> options) {
		return GeoCeDGRecoveryVerifier.javaLaunch(main.getName(), false, options);
	}

	private static GeoCeDGDxfBatchTransaction.Faults faults(
			GeoCeDGRecoveryVerifier.Launch launch) {
		return new GeoCeDGDxfBatchTransaction.Faults() {
			@Override
			public GeoCeDGRecoveryVerifier.Launch recoveryLaunch() {
				return launch;
			}
		};
	}

	/** A launch that remembers the processes it started. */
	private static final class Recording implements GeoCeDGRecoveryVerifier.Launch {
		final GeoCeDGRecoveryVerifier.Launch launch;
		final List<Process> started = new CopyOnWriteArrayList<>();

		Recording(GeoCeDGRecoveryVerifier.Launch launch) {
			this.launch = launch;
		}

		@Override
		public Process start(Path directory, long heapBytes) throws IOException {
			Process process = launch.start(directory, heapBytes);
			started.add(process);
			return process;
		}

		void assertEnded(String name) {
			for (Process process : started) {
				assertFalse(process.isAlive(), name + ": no verifier process remains");
			}
		}
	}

	/** The global state of this JVM that a native load in it would touch. */
	static Map<String, String> globalState() throws Exception {
		Map<String, String> state = new TreeMap<>();
		for (AutoColor scheme : AutoColor.values()) {
			state.put("autoColor." + scheme, String.valueOf(scheme.getNext(false)));
		}
		state.put("logger", Log.getLogger() == null ? "null"
				: Log.getLogger().getClass().getName() + "@"
						+ System.identityHashCode(Log.getLogger()));
		Field preferences = GeoGebraPreferencesD.class.getDeclaredField("PROPERTY_FILEPATH");
		preferences.setAccessible(true);
		state.put("preferencesFile", String.valueOf(preferences.get(null)));
		Map<String, String> properties = new TreeMap<>();
		System.getProperties().forEach((key, value) -> properties.put(String.valueOf(key),
				String.valueOf(value)));
		state.put("systemProperties", properties.toString());
		// disposed frames stay listed until collected: only the displayable ones count
		state.put("frames", String.valueOf(Arrays.stream(Frame.getFrames())
				.filter(Frame::isDisplayable).count()));
		state.put("geoGebraFrames", String.valueOf(GeoGebraFrame.getInstanceCount()));
		return state;
	}

	private static Set<String> recoveryDirectories() throws Exception {
		Set<String> found = new TreeSet<>();
		try (var paths = Files.list(Path.of(System.getProperty("java.io.tmpdir")))) {
			paths.filter(path -> path.getFileName().toString()
					.startsWith(GeoCeDGRecoveryVerifier.DIRECTORY_PREFIX))
					.forEach(path -> found.add(path.toString()));
		}
		return found;
	}

	/**
	 * Directories of earlier runs may be swept meanwhile, and other test JVMs share the folder:
	 * only new directories of this process are residue.
	 */
	private static void assertNoNewRecoveryDirectory(Set<String> before, String name)
			throws Exception {
		String own = GeoCeDGRecoveryVerifier.directoryPrefix(ProcessHandle.current().pid(),
				start(ProcessHandle.current()));
		Set<String> added = new TreeSet<>(recoveryDirectories());
		added.removeAll(before);
		added.removeIf(path -> !Path.of(path).getFileName().toString().startsWith(own));
		assertEquals(Set.of(), added, name + ": no private directory remains");
	}

	private static void junction(Path link, Path target) throws Exception {
		Process mklink = new ProcessBuilder("cmd", "/c", "mklink", "/J", link.toString(),
				target.toString()).redirectErrorStream(true).start();
		mklink.getInputStream().readAllBytes();
		assertTrue(mklink.waitFor(30, TimeUnit.SECONDS));
		assertEquals(0, mklink.exitValue(), "junction " + link);
	}

	/**
	 * A private directory with the content the live process prepares, under a name that
	 * names no process, so that no concurrent sweep removes it during the test (the product
	 * naming is checked in {@link #theSeparateJvmVerifiesTheExactArchiveAndLeavesThisJvmUntouched}).
	 */
	private static Path privateDirectory(byte[] archive, GeoCeDGRecoveryVerifier.Request request)
			throws IOException {
		Path directory = Files.createTempDirectory(GeoCeDGRecoveryVerifier.DIRECTORY_PREFIX);
		Files.write(directory.resolve(GeoCeDGRecoveryVerifier.ARCHIVE), archive);
		Files.writeString(directory.resolve(GeoCeDGRecoveryVerifier.REQUEST), request.json());
		return directory;
	}

	private static long awaitPid(Path pidFile) throws IOException {
		long deadline = System.currentTimeMillis() + 60000;
		while (System.currentTimeMillis() < deadline) {
			if (Files.exists(pidFile)) {
				String text = Files.readString(pidFile).trim();
				if (!text.isEmpty()) {
					return Long.parseLong(text);
				}
			}
			PreG9BR6PlusF3Fixtures.sleep(20);
		}
		throw new AssertionError("no pid file " + pidFile);
	}

	private static boolean ends(long pid, long seconds) {
		long deadline = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(seconds);
		while (ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false)) {
			if (System.currentTimeMillis() > deadline) {
				return false;
			}
			PreG9BR6PlusF3Fixtures.sleep(20);
		}
		return true;
	}

	/**
	 * Items 1, 2 and 6: the archive written by the live process is accepted by the native
	 * preflight of the separate JVM (its identity and digest are those of the request), and
	 * the live process keeps its global state, which the same preflight run in this JVM changes
	 * (the automatic colour index advances for the two functions of the document).
	 */
	@Test
	void theSeparateJvmVerifiesTheExactArchiveAndLeavesThisJvmUntouched() throws Exception {
		AppGeoCeDG app = document();
		byte[] archive = archive(app);
		Set<String> directories = recoveryDirectories();
		Map<String, String> before = globalState();
		List<String> names = new CopyOnWriteArrayList<>();
		GeoCeDGRecoveryVerifier.Outcome outcome = GeoCeDGRecoveryVerifier.verify(archive,
				request(app, archive), () -> false, (directory, heap) -> {
					names.add(directory.getFileName().toString());
					return GeoCeDGRecoveryVerifier.PRODUCT.start(directory, heap);
				});
		assertEquals(GeoCeDGRecoveryVerifier.Kind.VALID, outcome.kind(), outcome.toString());
		assertEquals(1, names.size());
		assertTrue(names.get(0).startsWith(GeoCeDGRecoveryVerifier.directoryPrefix(
				ProcessHandle.current().pid(), start(ProcessHandle.current()))),
				"the private directory names this process: " + names);
		assertEquals(app.getUniqueId(), outcome.documentId());
		assertTrue(outcome.startupMillis() >= 0 && outcome.verifyMillis() >= 0
				&& outcome.heapPeakBytes() > 0, outcome.toString());
		assertEquals(before, globalState(), "the live process keeps its global state");
		assertNoNewRecoveryDirectory(directories, "valid");
		// control: the same preflight in this JVM changes its global state
		Map<String, String> inProcess = PreG9BR6PlusF3Fixtures.onEdt(() -> {
			assertTrue(DocumentArchivePreflight.validate(archive,
					app.createDocumentPreflightConfig()));
			return globalState();
		});
		assertNotEquals(before.get("autoColor.CURVES"), inProcess.get("autoColor.CURVES"),
				"control: an in-process preflight advances the colour index");
		// restore the index this control advanced (test hygiene only)
		String wanted = before.get("autoColor.CURVES");
		for (int i = 0; i < 64 && !String.valueOf(AutoColor.CURVES.getNext(false)).equals(wanted);
				i++) {
			AutoColor.CURVES.getNext(true);
		}
	}

	/** Item 2: an archive the native preflight rejects is INVALID, never accepted. */
	@Test
	void anArchiveTheNativePreflightRejectsIsInvalid() throws Exception {
		AppGeoCeDG app = document();
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
			zip.putNextEntry(new ZipEntry("geogebra.xml"));
			zip.write("<geogebra format=\"5.0\"><construction><element type=".getBytes(
					StandardCharsets.UTF_8));
			zip.closeEntry();
		}
		for (byte[] archive : List.of(bytes.toByteArray(),
				"not an archive".getBytes(StandardCharsets.UTF_8))) {
			GeoCeDGRecoveryVerifier.Outcome outcome = GeoCeDGRecoveryVerifier.verify(archive,
					request(app, archive), () -> false, GeoCeDGRecoveryVerifier.PRODUCT);
			assertEquals(GeoCeDGRecoveryVerifier.Kind.INVALID, outcome.kind(),
					outcome.toString());
		}
	}

	/**
	 * Item 3: the verifier of the product reads exactly the archive of the request; other bytes
	 * (another digest, another length) are answered ARCHIVE_MISMATCH without a load, which the
	 * live process never accepts.
	 */
	@Test
	void otherBytesThanTheRequestAreNeverVerified() throws Exception {
		AppGeoCeDG app = document();
		byte[] archive = archive(app);
		byte[] otherDigest = archive.clone();
		otherDigest[otherDigest.length / 2] ^= 1;
		for (byte[] other : List.of(otherDigest, Arrays.copyOf(archive, archive.length + 1))) {
			GeoCeDGRecoveryVerifier.Outcome outcome = GeoCeDGRecoveryVerifier.verify(archive,
					request(app, other), () -> false, GeoCeDGRecoveryVerifier.PRODUCT);
			assertEquals(GeoCeDGRecoveryVerifier.Kind.PROTOCOL_ERROR, outcome.kind(),
					outcome.toString());
			assertTrue(outcome.detail().startsWith("ARCHIVE_MISMATCH"), outcome.toString());
		}
	}

	/**
	 * Item 3: requests and responses are read strictly: only a flat JSON object with exactly
	 * the protocol keys and value types, without duplicates, other separators, comments,
	 * non-string literals, numbers outside the non-negative integers, control characters,
	 * invalid escapes, invalid UTF-8 or anything after the object.
	 */
	@Test
	void theProtocolIsReadStrictly() throws Exception {
		GeoCeDGRecoveryVerifier.Request request = new GeoCeDGRecoveryVerifier.Request("op-1",
				"a".repeat(64), 10, true, false, 5, 6, 7, 8);
		String json = request.json();
		assertEquals(request, GeoCeDGRecoveryVerifier.Request.parse(
				json.getBytes(StandardCharsets.UTF_8)));
		String quoted = "with \"quotes\", a \\ backslash, a / slash and " + (char) 0xe9;
		Map<String, Object> written = new LinkedHashMap<>();
		written.put("text", quoted);
		written.put("number", 12L);
		written.put("flag", false);
		written.put("nothing", null);
		Map<String, Object> read = GeoCeDGRecoveryVerifier.strictObject(
				GeoCeDGRecoveryVerifier.json(written).getBytes(StandardCharsets.UTF_8),
				written.keySet());
		assertEquals(quoted, read.get("text"));
		assertEquals(12L, read.get("number"));
		assertEquals(false, read.get("flag"));
		List<String> rejected = List.of(
				json.replace("}", ",\"operationId\":\"op-2\"}"),
				json.replace("\"op-1\"", "op-1"),
				json.replace("\"operationId\":", "\"operationId\"="),
				json.replace(",\"archiveSha256\"", ";\"archiveSha256\""),
				json.replace("\"op-1\"", "'op-1'"),
				json + (char) 0 + "{}",
				json + " {}",
				"/* comment */" + json,
				json.replace("\"op-1\"", "{\"a\":1}"),
				json.replace("\"op-1\"", "[\"op-1\"]"),
				json.replace("\"archiveBytes\":10", "\"archiveBytes\":010"),
				json.replace("\"archiveBytes\":10", "\"archiveBytes\":-10"),
				json.replace("\"archiveBytes\":10", "\"archiveBytes\":10.0"),
				json.replace("\"archiveBytes\":10", "\"archiveBytes\":1e1"),
				json.replace("\"archiveBytes\":10", "\"archiveBytes\":99999999999999999999"),
				json.replace("\"op-1\"", "123"),
				json.replace("true", "\"true\""),
				json.replace("true", "True"),
				json.replace(",\"maxValues\":6", ""),
				json.replace("}", ",\"extra\":1}"),
				json.replace("op-1", "op" + (char) 1),
				json.replace("op-1", "op\\x41"),
				json.replace("op-1", "op\\u00g1"),
				json.replace("op-1", "op 1"),
				json.replace("verify/1", "verify/2"),
				json.replace("\"ownerPid\":7", "\"ownerPid\":0"),
				json.substring(0, json.length() - 1),
				"");
		List<String> accepted = new ArrayList<>();
		for (String text : rejected) {
			try {
				GeoCeDGRecoveryVerifier.Request.parse(text.getBytes(StandardCharsets.UTF_8));
				accepted.add(text);
			} catch (IOException expected) {
				// rejected
			}
		}
		assertEquals(List.of(), accepted);
		String escape = "\\" + "u";
		for (String text : List.of("a" + escape + "0001", "a" + escape + "d800",
				"a" + escape + "dc00b", "a" + (char) 0x7f)) {
			assertThrows(IOException.class, () -> GeoCeDGRecoveryVerifier.strictObject(
					("{\"text\":\"" + text + "\"}").getBytes(StandardCharsets.UTF_8),
					Set.of("text")), text);
		}
		assertEquals("a" + (char) 0xd83d + (char) 0xde00, GeoCeDGRecoveryVerifier.strictObject(
				("{\"text\":\"a" + escape + "d83d" + escape + "de00\"}")
						.getBytes(StandardCharsets.UTF_8), Set.of("text")).get("text"));
		byte[] invalidUtf8 = json.replace("op-1", "op-X").getBytes(StandardCharsets.UTF_8);
		invalidUtf8[json.indexOf("op-1") + 3] = (byte) 0xc3;
		assertThrows(IOException.class, () -> GeoCeDGRecoveryVerifier.Request.parse(invalidUtf8));
	}

	/** Items 3 and 5: every deviation from the protocol is classified, never accepted. */
	@Test
	void everyProtocolDeviationIsAFailure() throws Exception {
		AppGeoCeDG app = document();
		byte[] archive = archive(app);
		GeoCeDGRecoveryVerifier.Request request = request(app, archive);
		Map<Class<?>, GeoCeDGRecoveryVerifier.Kind> expected = Map.ofEntries(
				Map.entry(GeoCeDGRecoveryVerifierFakes.NoResponse.class,
						GeoCeDGRecoveryVerifier.Kind.PROTOCOL_ERROR),
				Map.entry(GeoCeDGRecoveryVerifierFakes.Crash.class,
						GeoCeDGRecoveryVerifier.Kind.ABNORMAL_EXIT),
				Map.entry(GeoCeDGRecoveryVerifierFakes.Garbage.class,
						GeoCeDGRecoveryVerifier.Kind.PROTOCOL_ERROR),
				Map.entry(GeoCeDGRecoveryVerifierFakes.WrongOperation.class,
						GeoCeDGRecoveryVerifier.Kind.PROTOCOL_ERROR),
				Map.entry(GeoCeDGRecoveryVerifierFakes.WrongDigest.class,
						GeoCeDGRecoveryVerifier.Kind.PROTOCOL_ERROR),
				Map.entry(GeoCeDGRecoveryVerifierFakes.ExtraKey.class,
						GeoCeDGRecoveryVerifier.Kind.PROTOCOL_ERROR),
				Map.entry(GeoCeDGRecoveryVerifierFakes.Trailing.class,
						GeoCeDGRecoveryVerifier.Kind.PROTOCOL_ERROR),
				Map.entry(GeoCeDGRecoveryVerifierFakes.DuplicateKey.class,
						GeoCeDGRecoveryVerifier.Kind.PROTOCOL_ERROR),
				Map.entry(GeoCeDGRecoveryVerifierFakes.Unquoted.class,
						GeoCeDGRecoveryVerifier.Kind.PROTOCOL_ERROR),
				Map.entry(GeoCeDGRecoveryVerifierFakes.NulTrailing.class,
						GeoCeDGRecoveryVerifier.Kind.PROTOCOL_ERROR),
				Map.entry(GeoCeDGRecoveryVerifierFakes.QuotedNumber.class,
						GeoCeDGRecoveryVerifier.Kind.PROTOCOL_ERROR),
				Map.entry(GeoCeDGRecoveryVerifierFakes.NonAsciiDetail.class,
						GeoCeDGRecoveryVerifier.Kind.PROTOCOL_ERROR),
				Map.entry(GeoCeDGRecoveryVerifierFakes.ValidButFailed.class,
						GeoCeDGRecoveryVerifier.Kind.PROTOCOL_ERROR),
				Map.entry(GeoCeDGRecoveryVerifierFakes.Invalid.class,
						GeoCeDGRecoveryVerifier.Kind.INVALID),
				Map.entry(GeoCeDGRecoveryVerifierFakes.OutOfMemory.class,
						GeoCeDGRecoveryVerifier.Kind.OUT_OF_MEMORY),
				Map.entry(GeoCeDGRecoveryVerifierFakes.UnansweredOutOfMemory.class,
						GeoCeDGRecoveryVerifier.Kind.OUT_OF_MEMORY));
		Set<String> directories = recoveryDirectories();
		List<String> wrong = new ArrayList<>();
		for (Map.Entry<Class<?>, GeoCeDGRecoveryVerifier.Kind> entry : expected.entrySet()) {
			GeoCeDGRecoveryVerifier.Outcome outcome = GeoCeDGRecoveryVerifier.verify(archive,
					request, () -> false, fake(entry.getKey()));
			if (outcome.kind() != entry.getValue()) {
				wrong.add(entry.getKey().getSimpleName() + " -> " + outcome);
			}
		}
		assertEquals(List.of(), wrong);
		assertNoNewRecoveryDirectory(directories, "deviations");
		GeoCeDGRecoveryVerifier.Outcome unstartable = GeoCeDGRecoveryVerifier.verify(archive,
				request, () -> false, (directory, heap) -> {
					throw new IOException("no runtime");
				});
		assertEquals(GeoCeDGRecoveryVerifier.Kind.LAUNCH_FAILED, unstartable.kind());
	}

	/**
	 * Item 5: a verifier JVM too small even to start ends abnormally, never with an acceptance
	 * (a verifier that runs out of memory during the load answers OUT_OF_MEMORY: the
	 * OutOfMemory fake of {@link #everyProtocolDeviationIsAFailure}).
	 */
	@Test
	void insufficientMemoryIsAFailure() throws Exception {
		AppGeoCeDG app = document();
		byte[] archive = archive(app);
		GeoCeDGRecoveryVerifier.Outcome outcome = GeoCeDGRecoveryVerifier.verify(archive,
				request(app, archive), () -> false, GeoCeDGRecoveryVerifier.javaLaunch(
						GeoCeDG.class.getName(), true, List.of("-Xmx8m")));
		assertTrue(outcome.kind() == GeoCeDGRecoveryVerifier.Kind.OUT_OF_MEMORY
				|| outcome.kind() == GeoCeDGRecoveryVerifier.Kind.ABNORMAL_EXIT,
				outcome.toString());
	}

	/**
	 * Items 4 and 5: a Cancel ends a verifier that never answers, and also the process it
	 * hosts the JVM in (as the packaged launcher does); nothing outlives the call.
	 */
	@Test
	void aCancelEndsTheWholeProcessTree(@TempDir Path dir) throws Exception {
		AppGeoCeDG app = document();
		byte[] archive = archive(app);
		Set<String> directories = recoveryDirectories();
		Path pidFile = dir.resolve("grandchild.pid");
		AtomicBoolean cancel = new AtomicBoolean();
		Thread canceller = new Thread(() -> {
			long deadline = System.currentTimeMillis() + 60000;
			while (!Files.exists(pidFile) && System.currentTimeMillis() < deadline) {
				PreG9BR6PlusF3Fixtures.sleep(20);
			}
			cancel.set(true);
		});
		canceller.start();
		GeoCeDGRecoveryVerifier.Outcome outcome = GeoCeDGRecoveryVerifier.verify(archive,
				request(app, archive), cancel::get, fake(GeoCeDGRecoveryVerifierFakes.Spawner.class,
						List.of("-Dgeocedg.test.pidfile=" + pidFile)));
		canceller.join();
		assertEquals(GeoCeDGRecoveryVerifier.Kind.CANCELLED, outcome.kind(), outcome.toString());
		assertTrue(outcome.cancelMillis() >= 0 && outcome.cancelMillis() < 10000,
				outcome.toString());
		long grandchild = Long.parseLong(Files.readString(pidFile).trim());
		assertFalse(ProcessHandle.of(grandchild).map(ProcessHandle::isAlive).orElse(false),
				"the hosted JVM ended");
		assertNoNewRecoveryDirectory(directories, "cancel");
	}

	/**
	 * Item 5: the verifier never outlives the live process that asked, nor the process that
	 * hosts it. (a) The live process ended before the verifier started: the verifier of the
	 * product removes the private directory, which nobody else would remove, and ends without
	 * answering. (b) The live process ends during the verification: the same. (c) The host
	 * ends, as the packaged launcher would if it were ended alone: the hosted verifier ends by
	 * itself and leaves the directory to the live process. (d) The host had already ended when
	 * the hosted verifier starts watching: it ends by itself.
	 */
	@Test
	void theVerifierNeverOutlivesTheLiveProcessOrItsHost(@TempDir Path dir) throws Exception {
		AppGeoCeDG app = document();
		byte[] archive = archive(app);
		GeoCeDGRecoveryVerifier.Request request = request(app, archive);
		// (a)
		Process ended = fake(GeoCeDGRecoveryVerifierFakes.Hang.class)
				.start(Files.createDirectories(dir.resolve("owner-a")), 0);
		ProcessHandle endedOwner = ended.toHandle();
		GeoCeDGRecoveryVerifier.Request orphan = owned(request, endedOwner);
		ended.destroyForcibly();
		assertTrue(ended.waitFor(10, TimeUnit.SECONDS));
		Path privateA = privateDirectory(archive, orphan);
		Process verifier = GeoCeDGRecoveryVerifier.javaLaunch(GeoCeDG.class.getName(), true,
				List.of()).start(privateA, 0);
		assertTrue(verifier.waitFor(60, TimeUnit.SECONDS), "(a) the verifier ended");
		assertEquals(GeoCeDGRecoveryVerifier.EXIT_UNANSWERED, verifier.exitValue());
		assertFalse(Files.exists(privateA), "(a) the verifier removed the directory");
		// (b)
		Process owner = fake(GeoCeDGRecoveryVerifierFakes.Hang.class)
				.start(Files.createDirectories(dir.resolve("owner-b")), 0);
		Path privateB = privateDirectory(archive, owned(request, owner.toHandle()));
		Path watchingPid = dir.resolve("watching-b.pid");
		Process watching = fake(GeoCeDGRecoveryVerifierFakes.WatchingHang.class,
				List.of("-Dgeocedg.test.pidfile=" + watchingPid)).start(privateB, 0);
		awaitPid(watchingPid);
		assertTrue(watching.isAlive(), "(b) the verifier waits while the live process lives");
		owner.destroyForcibly();
		assertTrue(watching.waitFor(30, TimeUnit.SECONDS), "(b) the verifier ended");
		assertEquals(GeoCeDGRecoveryVerifier.EXIT_UNANSWERED, watching.exitValue());
		assertFalse(Files.exists(privateB), "(b) the verifier removed the directory");
		// (c)
		Path privateC = privateDirectory(archive, request);
		Path hostedPid = dir.resolve("hosted-c.pid");
		Process host = fake(GeoCeDGRecoveryVerifierFakes.Spawner.class,
				List.of("-Dgeocedg.test.pidfile=" + hostedPid, "-Dgeocedg.test.grandchild="
						+ GeoCeDGRecoveryVerifierFakes.WatchingHang.class.getName()))
				.start(privateC, 0);
		long hosted = awaitPid(hostedPid);
		host.destroyForcibly();
		assertTrue(host.waitFor(10, TimeUnit.SECONDS));
		assertTrue(ends(hosted, 30), "(c) the hosted verifier ended with its host");
		assertTrue(Files.exists(privateC), "(c) the live process removes its own directory");
		assertTrue(GeoCeDGRecoveryVerifier.deleteDirectory(privateC, 5));
		// (d) the host already ended when the hosted verifier starts watching
		Path privateD = privateDirectory(archive, request);
		Path lostPid = dir.resolve("hosted-d.pid");
		Process quickHost = fake(GeoCeDGRecoveryVerifierFakes.Spawner.class,
				List.of("-Dgeocedg.test.pidfile=" + lostPid, "-Dgeocedg.test.hostExits=true",
						"-Dgeocedg.test.watchDelay=2000", "-Dgeocedg.test.grandchild="
								+ GeoCeDGRecoveryVerifierFakes.WatchingHang.class.getName()))
				.start(privateD, 0);
		assertTrue(quickHost.waitFor(30, TimeUnit.SECONDS), "(d) the host ended");
		long lost = awaitPid(lostPid);
		assertTrue(ends(lost, 30), "(d) a verifier whose host already ended ends by itself");
		assertTrue(GeoCeDGRecoveryVerifier.deleteDirectory(privateD, 5));
	}

	/**
	 * Items 4 and 5 through the batch: a Cancel during the verification and every failure of
	 * the verification (abnormal end, other bytes, rejection, another document, lack of
	 * memory, launch failure, an exception or an error of the verification thread itself)
	 * end the batch before any mutation, with the prior state complete, no verifier process
	 * and no private directory left.
	 */
	@Test
	void theBatchNeverMutatesWithoutAVerifiedArchive(@TempDir Path dir) throws Exception {
		Path pidFile = dir.resolve("hang.pid");
		Map<String, GeoCeDGRecoveryVerifier.Launch> launches = new LinkedHashMap<>();
		launches.put("Cancel", fake(GeoCeDGRecoveryVerifierFakes.Hang.class,
				List.of("-Dgeocedg.test.pidfile=" + pidFile)));
		launches.put("Crash", fake(GeoCeDGRecoveryVerifierFakes.Crash.class));
		launches.put("WrongDigest", fake(GeoCeDGRecoveryVerifierFakes.WrongDigest.class));
		launches.put("Invalid", fake(GeoCeDGRecoveryVerifierFakes.Invalid.class));
		launches.put("ForeignDocument", fake(GeoCeDGRecoveryVerifierFakes.ForeignDocument.class));
		launches.put("OutOfMemory", fake(GeoCeDGRecoveryVerifierFakes.OutOfMemory.class));
		launches.put("LaunchFailed", (directory, heap) -> {
			throw new IOException("no runtime");
		});
		launches.put("WorkerException", (directory, heap) -> {
			throw new IllegalStateException("test: a defect of the launch");
		});
		launches.put("WorkerError", (directory, heap) -> {
			throw new OutOfMemoryError("test: no memory in the live process");
		});
		for (Map.Entry<String, GeoCeDGRecoveryVerifier.Launch> entry : launches.entrySet()) {
			String name = entry.getKey();
			DxfBatchCause refusal = "WorkerError".equals(name)
					? DxfBatchCause.BATCH_RESOURCE_EXHAUSTED
					: DxfBatchCause.BATCH_RECOVERY_SNAPSHOT_FAILED;
			boolean cancelled = "Cancel".equals(name);
			AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)", "f(x)=x^2");
			GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
			Map<String, String> global = globalState();
			Set<String> directories = recoveryDirectories();
			GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
			Recording launch = new Recording(entry.getValue());
			Thread canceller = new Thread(() -> {
				// the verifier runs once it wrote its pid: cancel during the verification
				long deadline = System.currentTimeMillis() + 60000;
				while (!Files.exists(pidFile) && System.currentTimeMillis() < deadline) {
					PreG9BR6PlusF3Fixtures.sleep(20);
				}
				SwingUtilities.invokeLater(ui.controller::requestCancel);
			});
			if (cancelled) {
				canceller.start();
			}
			GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app,
					GeoCeDGDxfBatchI0Test.SMALL, "V", ui, faults(launch),
					GeoCeDGDxfBatchController.DEFAULT_SLICE_NANOS);
			if (cancelled) {
				canceller.join();
				assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state(), name);
				assertNotNull(controller.recoveryOutcome());
				assertEquals(GeoCeDGRecoveryVerifier.Kind.CANCELLED,
						controller.recoveryOutcome().kind(), name);
			} else {
				assertEquals(GeoCeDGDxfBatchController.State.REFUSED, controller.state(),
						name + " " + controller.detail());
				assertEquals(refusal, controller.cause(), name);
			}
			GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
			assertEquals(List.of(), before.diff(after), name + ": the document is untouched");
			GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
			assertEquals(global, globalState(), name + ": the global state is untouched");
			launch.assertEnded(name);
			assertNoNewRecoveryDirectory(directories, name);
		}
	}

	/**
	 * Item 5: the sweep of abandoned private directories removes only plain directories of an
	 * ended live process (named by its process id and start), plain directories of this
	 * process no longer in use, and plain directories without a named process older than a
	 * day; it keeps the directories of another live process, the directory of a verification
	 * in progress, files and junctions; removing a directory never enters a junction in it.
	 */
	@Test
	void theSweepRemovesOnlyAbandonedDirectories(@TempDir Path dir) throws Exception {
		Process other = fake(GeoCeDGRecoveryVerifierFakes.Hang.class)
				.start(Files.createDirectories(dir.resolve("other")), 0);
		Process ended = fake(GeoCeDGRecoveryVerifierFakes.Hang.class)
				.start(Files.createDirectories(dir.resolve("ended")), 0);
		String endedPrefix = GeoCeDGRecoveryVerifier.directoryPrefix(ended.pid(),
				start(ended.toHandle()));
		ended.destroyForcibly();
		assertTrue(ended.waitFor(10, TimeUnit.SECONDS));
		Path temporary = Path.of(System.getProperty("java.io.tmpdir"));
		Path endedDirectory = Files.createTempDirectory(endedPrefix);
		Files.writeString(endedDirectory.resolve(GeoCeDGRecoveryVerifier.ARCHIVE), "copy");
		Path otherDirectory = Files.createTempDirectory(GeoCeDGRecoveryVerifier.directoryPrefix(
				other.pid(), start(other.toHandle())));
		Path ownDirectory = Files.createTempDirectory(GeoCeDGRecoveryVerifier.directoryPrefix(
				ProcessHandle.current().pid(), start(ProcessHandle.current())));
		Path unownedFresh = Files.createTempDirectory(
				GeoCeDGRecoveryVerifier.DIRECTORY_PREFIX + "unowned-");
		Path unownedOld = Files.createTempDirectory(
				GeoCeDGRecoveryVerifier.DIRECTORY_PREFIX + "unowned-");
		Files.setLastModifiedTime(unownedOld, FileTime.fromMillis(
				System.currentTimeMillis() - TimeUnit.HOURS.toMillis(25)));
		Path file = Files.createTempFile(endedPrefix, ".file");
		Path target = Files.createDirectories(dir.resolve("target"));
		Path sentinel = Files.writeString(target.resolve("sentinel.txt"), "kept");
		boolean windows = File.separatorChar == '\\';
		Path sweptJunction = temporary.resolve(endedPrefix + "junction-" + UUID.randomUUID());
		if (windows) {
			junction(sweptJunction, target);
			junction(endedDirectory.resolve("link"), target);
		}
		try {
			GeoCeDGRecoveryVerifier.sweepAbandoned();
			assertFalse(Files.exists(endedDirectory, LinkOption.NOFOLLOW_LINKS),
					"the directory of an ended process is removed");
			assertTrue(Files.isDirectory(otherDirectory), "another live process keeps it");
			assertFalse(Files.exists(ownDirectory), "a leftover of this process is removed");
			assertTrue(Files.isDirectory(unownedFresh), "a recent unowned directory is kept");
			assertFalse(Files.exists(unownedOld), "an unowned directory older than a day goes");
			assertTrue(Files.isRegularFile(file), "a file is never swept");
			assertTrue(Files.isRegularFile(sentinel), "nothing behind a junction is removed");
			if (windows) {
				assertTrue(Files.exists(sweptJunction, LinkOption.NOFOLLOW_LINKS),
						"a junction is never swept");
			}
		} finally {
			other.destroyForcibly();
			other.waitFor(10, TimeUnit.SECONDS);
			for (Path kept : List.of(endedDirectory, otherDirectory, ownDirectory, unownedFresh,
					unownedOld)) {
				GeoCeDGRecoveryVerifier.deleteDirectory(kept, 5);
			}
			Files.deleteIfExists(file);
			if (windows) {
				// removes the junction itself
				Files.deleteIfExists(sweptJunction);
			}
		}
		assertTrue(Files.isRegularFile(sentinel), "removing the junctions kept their target");
		// the directory of a verification in progress in this process is kept
		AppGeoCeDG app = document();
		byte[] archive = archive(app);
		Path pidFile = dir.resolve("in-use.pid");
		AtomicBoolean cancel = new AtomicBoolean();
		AtomicReference<GeoCeDGRecoveryVerifier.Outcome> outcome = new AtomicReference<>();
		AtomicReference<Path> inUse = new AtomicReference<>();
		Thread verification = new Thread(() -> outcome.set(GeoCeDGRecoveryVerifier.verify(
				archive, request(app, archive), cancel::get, (directory, heap) -> {
					inUse.set(directory);
					return fake(GeoCeDGRecoveryVerifierFakes.Hang.class,
							List.of("-Dgeocedg.test.pidfile=" + pidFile)).start(directory, heap);
				})));
		verification.start();
		awaitPid(pidFile);
		GeoCeDGRecoveryVerifier.sweepAbandoned();
		assertTrue(Files.isDirectory(inUse.get()), "a directory in use is never swept");
		cancel.set(true);
		verification.join(30000);
		assertEquals(GeoCeDGRecoveryVerifier.Kind.CANCELLED, outcome.get().kind());
		assertFalse(Files.exists(inUse.get()), "and it is removed with its verification");
	}

	/**
	 * The freshness check of {@code E_begin} after the verification, which now lasts seconds:
	 * a document changed during the verification is refused with BATCH_DOCUMENT_CHANGED,
	 * although its prior archive was verified, and the batch mutates nothing.
	 */
	@Test
	void aDocumentChangedDuringTheVerificationIsRefusedAtTheBegin() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)", "f(x)=x^2");
		AtomicReference<GeoCeDGDxfBatchI0Test.State> changed = new AtomicReference<>();
		GeoCeDGRecoveryVerifier.Launch changing = (directory, heap) -> {
			try {
				PreG9BR6PlusF3Fixtures.onEdt(() -> {
					G9U1TestApp.eval(app, "Z=(9,9)");
					return null;
				});
				GeoCeDGDxfBatchI0Test.awaitNoPendingStore(app);
				changed.set(GeoCeDGDxfBatchI0Test.State.of(app));
			} catch (Exception failure) {
				throw new IOException(failure);
			}
			return GeoCeDGRecoveryVerifier.PRODUCT.start(directory, heap);
		};
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app,
				GeoCeDGDxfBatchI0Test.SMALL, "F", new GeoCeDGDxfBatchI0Test.RecordingUi(),
				faults(changing), GeoCeDGDxfBatchController.DEFAULT_SLICE_NANOS);
		assertEquals(GeoCeDGDxfBatchController.State.REFUSED, controller.state(),
				String.valueOf(controller.detail()));
		assertEquals(DxfBatchCause.BATCH_DOCUMENT_CHANGED, controller.cause());
		assertEquals(GeoCeDGRecoveryVerifier.Kind.VALID, controller.recoveryOutcome().kind());
		assertNotNull(changed.get());
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		// the change was observed during the batch, with its guard held: only the guard differs
		assertEquals(List.of(), changed.get().diff(after).stream()
				.filter(line -> !line.startsWith("guard:") && !line.startsWith("locked:"))
				.toList(), "nothing was mutated after the change");
		assertEquals(false, after.fields().get("guard"), "guard closed");
		assertEquals(false, after.fields().get("locked"), "document unlocked");
	}

	/** Item 2: a batch completes with the archive verified by the separate JVM. */
	@Test
	void aBatchCompletesWithTheArchiveVerifiedInTheSeparateJvm() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)", "f(x)=x^2");
		Map<String, String> global = globalState();
		Set<String> directories = recoveryDirectories();
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app,
				GeoCeDGDxfBatchI0Test.SMALL, "W", new GeoCeDGDxfBatchI0Test.RecordingUi(),
				GeoCeDGDxfBatchTransaction.Faults.NONE,
				GeoCeDGDxfBatchController.DEFAULT_SLICE_NANOS);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state(),
				String.valueOf(controller.detail()));
		assertEquals(GeoCeDGRecoveryVerifier.Kind.VALID, controller.recoveryOutcome().kind());
		assertTrue(controller.timings().stream().anyMatch(t -> t.startsWith("recovery.write|1|")),
				controller.timings().toString());
		assertTrue(controller.timings().stream().anyMatch(t -> t.startsWith("recovery.verify|1|")),
				controller.timings().toString());
		assertEquals(global.get("autoColor.CURVES"), globalState().get("autoColor.CURVES"),
				"no colour consumed by the verification in this JVM");
		assertNoNewRecoveryDirectory(directories, "completed");
	}
}
