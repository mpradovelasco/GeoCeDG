/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.geogebra.common.move.ggtapi.models.json.JSONObject;

/**
 * Separate-JVM entry points that break the recovery verification protocol on purpose
 * (DXF-BATCH O1-B tests). Each receives the private directory as its only argument.
 */
public final class GeoCeDGRecoveryVerifierFakes {
	private GeoCeDGRecoveryVerifierFakes() {
	}

	static GeoCeDGRecoveryVerifier.Request request(String directory) throws Exception {
		return GeoCeDGRecoveryVerifier.Request.parse(Files.readAllBytes(
				Path.of(directory, GeoCeDGRecoveryVerifier.REQUEST)));
	}

	/** @return a well-formed response to the request of the directory */
	static JSONObject response(String directory, String result) throws Exception {
		GeoCeDGRecoveryVerifier.Request request = request(directory);
		JSONObject object = new JSONObject();
		object.put("protocol", GeoCeDGRecoveryVerifier.PROTOCOL);
		object.put("operationId", request.operationId());
		object.put("archiveSha256", request.archiveSha256());
		object.put("result", result);
		object.put("documentId", JSONObject.NULL);
		object.put("detail", "fake");
		object.put("startupMillis", 1);
		object.put("verifyMillis", 1);
		object.put("heapPeakBytes", 1);
		return object;
	}

	static void write(String directory, String text) throws Exception {
		Files.writeString(Path.of(directory, GeoCeDGRecoveryVerifier.RESPONSE), text,
				StandardCharsets.UTF_8);
	}

	/** Ends at once, without a response, with exit code 0. */
	public static final class NoResponse {
		/** @param args the private directory */
		public static void main(String[] args) {
			System.exit(0);
		}
	}

	/** Ends at once, without a response, with exit code 7. */
	public static final class Crash {
		/** @param args the private directory */
		public static void main(String[] args) {
			System.exit(7);
		}
	}

	/** Answers something that is not JSON. */
	public static final class Garbage {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			write(args[0], "VALID, trust me");
			System.exit(0);
		}
	}

	/** Answers VALID for another operation. */
	public static final class WrongOperation {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			JSONObject object = response(args[0], "VALID");
			object.put("operationId", "another-operation");
			write(args[0], object.toString());
			System.exit(0);
		}
	}

	/** Answers VALID for other bytes. */
	public static final class WrongDigest {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			JSONObject object = response(args[0], "VALID");
			object.put("archiveSha256", "0".repeat(64));
			write(args[0], object.toString());
			System.exit(0);
		}
	}

	/** Answers VALID with a key outside the protocol. */
	public static final class ExtraKey {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			JSONObject object = response(args[0], "VALID");
			object.put("trusted", true);
			write(args[0], object.toString());
			System.exit(0);
		}
	}

	/** Answers VALID followed by more data. */
	public static final class Trailing {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			write(args[0], response(args[0], "VALID") + " {}");
			System.exit(0);
		}
	}

	/** Answers VALID but ends with exit code 1. */
	public static final class ValidButFailed {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			write(args[0], response(args[0], "VALID").toString());
			System.exit(1);
		}
	}

	/** Answers INVALID, as the native preflight does for a rejected archive. */
	public static final class Invalid {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			write(args[0], response(args[0], "INVALID").toString());
			System.exit(0);
		}
	}

	/** Answers INVALID, then repeats the result key with VALID. */
	public static final class DuplicateKey {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			String invalid = response(args[0], "INVALID").toString();
			write(args[0], invalid.substring(0, invalid.length() - 1) + ",\"result\":\"VALID\"}");
			System.exit(0);
		}
	}

	/** Answers VALID without quotes. */
	public static final class Unquoted {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			write(args[0], response(args[0], "VALID").toString()
					.replace("\"result\":\"VALID\"", "\"result\":VALID"));
			System.exit(0);
		}
	}

	/** Answers VALID followed by a NUL character and another object. */
	public static final class NulTrailing {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			write(args[0], response(args[0], "VALID").toString() + (char) 0 + "{}");
			System.exit(0);
		}
	}

	/** Answers VALID with a number written as a string. */
	public static final class QuotedNumber {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			write(args[0], response(args[0], "VALID").toString()
					.replace("\"startupMillis\":1", "\"startupMillis\":\"1\""));
			System.exit(0);
		}
	}

	/** Answers VALID with a detail outside printable ASCII. */
	public static final class NonAsciiDetail {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			JSONObject object = response(args[0], "VALID");
			object.put("detail", "caf" + (char) 0xe9);
			write(args[0], object.toString());
			System.exit(0);
		}
	}

	/** Answers VALID for a document that is not the live one. */
	public static final class ForeignDocument {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			JSONObject object = response(args[0], "VALID");
			object.put("documentId", "another-document");
			write(args[0], object.toString());
			System.exit(0);
		}
	}

	/** Runs the verifier of the product with a load that runs out of memory. */
	public static final class OutOfMemory {
		/** @param args the private directory */
		public static void main(String[] args) {
			Runtime.getRuntime().halt(GeoCeDGRecoveryVerifier.run(args, (archive, config) -> {
				throw new OutOfMemoryError("test: the load ran out of memory");
			}));
		}
	}

	/** Ends with the out-of-memory exit code, without a response. */
	public static final class UnansweredOutOfMemory {
		/** @param args the private directory */
		public static void main(String[] args) {
			System.exit(GeoCeDGRecoveryVerifier.EXIT_OUT_OF_MEMORY);
		}
	}

	/** Never answers. */
	public static final class Hang {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			String pidFile = System.getProperty("geocedg.test.pidfile");
			if (pidFile != null) {
				Files.writeString(Path.of(pidFile), Long.toString(ProcessHandle.current().pid()));
			}
			Thread.sleep(Long.MAX_VALUE);
		}
	}

	/**
	 * Watches its owner and its host as the verifier does, then never answers. With
	 * {@code geocedg.test.watchDelay} it writes its pid first and waits that long before
	 * watching (its host may end meanwhile).
	 */
	public static final class WatchingHang {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			String delay = System.getProperty("geocedg.test.watchDelay");
			if (delay != null) {
				Files.writeString(Path.of(System.getProperty("geocedg.test.pidfile")),
						Long.toString(ProcessHandle.current().pid()));
				Thread.sleep(Long.parseLong(delay));
			}
			GeoCeDGRecoveryVerifier.watch(Path.of(args[0]), request(args[0]));
			Hang.main(args);
		}
	}

	/**
	 * Hosts the verifier in a child process and never answers, as the packaged launcher hosts
	 * its JVM in a second process. The hosted entry point is {@link Hang}, or the class named
	 * by {@code geocedg.test.grandchild}; with {@code geocedg.test.hostExits} the host ends as
	 * soon as it started the hosted JVM.
	 */
	public static final class Spawner {
		/** @param args the private directory */
		public static void main(String[] args) throws Exception {
			Path bin = Path.of(System.getProperty("java.home"), "bin");
			Path java = bin.resolve(File.separatorChar == '\\' ? "javaw.exe" : "java");
			// the class path can exceed the command-line length: an argument file
			Path argumentFile = Path.of(args[0], "grandchild.args");
			Files.write(argumentFile, List.of(
					quote("-Dgeocedg.test.pidfile=" + System.getProperty("geocedg.test.pidfile")),
					quote("-Dgeocedg.test.watchDelay="
							+ System.getProperty("geocedg.test.watchDelay", "0")),
					"-cp", quote(System.getProperty("java.class.path")),
					System.getProperty("geocedg.test.grandchild", Hang.class.getName()),
					quote(args[0])));
			new ProcessBuilder(List.of(java.toString(), "@" + argumentFile))
					.redirectOutput(ProcessBuilder.Redirect.DISCARD)
					.redirectError(ProcessBuilder.Redirect.DISCARD).start();
			if (Boolean.getBoolean("geocedg.test.hostExits")) {
				System.exit(0);
			}
			Thread.sleep(Long.MAX_VALUE);
		}

		private static String quote(String argument) {
			return "\"" + argument.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
		}
	}
}
