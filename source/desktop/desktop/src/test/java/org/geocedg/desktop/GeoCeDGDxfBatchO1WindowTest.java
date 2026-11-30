/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.P6;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import javax.swing.JButton;
import javax.swing.JDialog;

import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.batch.DxfBatchEstimate;
import org.geogebra.desktop.gui.app.GeoGebraFrame;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * DXF-BATCH O1-B (author decision of 2026-11-30), level W: in the real GeoCeDG window of a
 * child process, on a prior document of about 2 600 objects, the recovery archive is verified
 * by a separate JVM while the interface stays responsive; the Cancel button of the real
 * progress dialog ends the verification and the batch with the document unchanged; a batch
 * completes; the global state of the window process never changes.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class GeoCeDGDxfBatchO1WindowTest {
	private static final String PREFIX = "DXFO1|";

	@TempDir
	Path dir;

	/** Child-process scenario. */
	public static final class Driver {
		private Driver() {
		}

		static void report(String key, Object value) {
			System.out.println(PREFIX + key + "|" + value);
			System.out.flush();
		}

		/** The real dialogs, with a hook at each progress state. */
		static final class HookedUi implements GeoCeDGDxfBatchController.Ui {
			final AtomicInteger recoveryShows = new AtomicInteger();
			final AtomicLong recoveryStart = new AtomicLong();
			final boolean cancelDuringVerification;
			volatile JDialog dialog;

			HookedUi(boolean cancelDuringVerification) {
				this.cancelDuringVerification = cancelDuringVerification;
			}

			@Override
			public boolean accept(AppGeoCeDG app, DxfBatchEstimate estimate, boolean again) {
				return true;
			}

			@Override
			public GeoCeDGDxfBatchController.Progress open(AppGeoCeDG app,
					GeoCeDGDxfBatchController controller) {
				GeoCeDGDxfBatchController.Progress real = GeoCeDGDxfBatchDialogs.SWING.open(app,
						controller);
				return new GeoCeDGDxfBatchController.Progress() {
					@Override
					public void show(GeoCeDGDxfBatchController.State state, int done, int total) {
						real.show(state, done, total);
						// processing without a total is shown right before the recovery
						// archive is written, and again right before its verification starts
						if (state != GeoCeDGDxfBatchController.State.PROCESSING || total != 0) {
							return;
						}
						int recoveryShow = recoveryShows.incrementAndGet();
						if (recoveryShow == 1) {
							recoveryStart.set(System.nanoTime());
						}
						if (recoveryShow == 2 && cancelDuringVerification) {
							Thread later = new Thread(() -> {
								// the verifier JVM is a child of this process: once it
								// runs, the verification is in progress
								long deadline = System.currentTimeMillis() + 60000;
								while (ProcessHandle.current().children().findAny().isEmpty()
										&& System.currentTimeMillis() < deadline) {
									PreG9BR6PlusF3Fixtures.sleep(10);
								}
								report("verifierRunning", ProcessHandle.current().children()
										.findAny().isPresent());
								PreG9BR6PlusF3Fixtures.sleep(300);
								javax.swing.SwingUtilities.invokeLater(() -> {
									JDialog shown = GeoCeDGDxfBatchWindowTest.Driver
											.progressDialog(app);
									JButton cancel = shown == null ? null
											: cancelButton(shown.getContentPane());
									report("cancelClicked", cancel != null);
									if (cancel != null) {
										cancel.doClick();
									}
								});
							});
							later.start();
						}
					}

					@Override
					public void close() {
						real.close();
					}
				};
			}

			@Override
			public void result(AppGeoCeDG app, GeoCeDGDxfBatchController controller) {
				// no result dialog in the scenario
			}

			@Override
			public void notice(AppGeoCeDG app, String text) {
				report("notice", text);
			}
		}

		static JButton cancelButton(Container container) {
			for (Component component : container.getComponents()) {
				if (component instanceof JButton button && button.isEnabled()) {
					return button;
				}
				if (component instanceof Container inner) {
					JButton found = cancelButton(inner);
					if (found != null) {
						return found;
					}
				}
			}
			return null;
		}

		static GeoCeDGDxfBatchController batch(AppGeoCeDG app, int entities, String prefix,
				HookedUi ui) throws Exception {
			DxfImportReport read = GeoCeDGDxfBatchWindowTest.Driver.edt(() ->
					GeoCeDGDxfBatchTestCorpus.read(app,
							GeoCeDGDxfBatchTestCorpus.repeat(entities, P6), prefix));
			GeoCeDGDxfBatchController controller = new GeoCeDGDxfBatchController(app, read,
					GeoCeDGDxfBatchI0Test.constructions(), ui,
					GeoCeDGDxfBatchTransaction.Faults.NONE,
					GeoCeDGDxfBatchController.DEFAULT_SLICE_NANOS);
			GeoCeDGDxfBatchWindowTest.Driver.edt(() -> {
				controller.start();
				return null;
			});
			if (!controller.awaitTerminal(900)) {
				report("error", "no terminal state " + prefix);
				Runtime.getRuntime().halt(6);
			}
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			return controller;
		}

		/**
		 * @param args settings file
		 * @throws Exception on a failed step
		 */
		public static void main(String[] args) throws Exception {
			GeoCeDG.main(new String[] {"--settingsfile=" + args[0], "--language=en"});
			GeoGebraFrame frame = null;
			long deadline = System.currentTimeMillis() + 90000;
			while (frame == null && System.currentTimeMillis() < deadline) {
				if (GeoGebraFrame.getInstanceCount() > 0) {
					GeoGebraFrame first = GeoGebraFrame.getInstances().get(0);
					if (first.isShowing() && first.getApplication() != null
							&& !first.getApplication().isIniting()) {
						frame = first;
					}
				}
				Thread.sleep(100);
			}
			if (frame == null) {
				report("error", "no window");
				Runtime.getRuntime().halt(5);
			}
			AppGeoCeDG app = (AppGeoCeDG) frame.getApplication();
			GeoCeDGDxfBatchWindowTest.Driver.edt(() -> {
				G9U1TestApp.eval(app, "A=(1,1)");
				G9U1TestApp.eval(app, "f(x)=x^2");
				PreG9BR6PlusF3Fixtures.baseline(app);
				return null;
			});
			GeoCeDGDxfBatchS6WindowTest.Driver.Sampler sampler =
					new GeoCeDGDxfBatchS6WindowTest.Driver.Sampler();
			Thread sampling = new Thread(sampler, "dxf-o1-sampler");
			sampling.setDaemon(true);
			sampling.start();
			// the prior document of about 2 600 objects
			GeoCeDGDxfBatchController prior = batch(app, 256, "P", new HookedUi(false));
			report("priorState", prior.state() + "/" + prior.cause());
			report("priorObjects", GeoCeDGDxfBatchWindowTest.Driver.edt(() -> app.getKernel()
					.getConstruction().getGeoSetConstructionOrder().size()));
			Map<String, String> global = GeoCeDGDxfBatchWindowTest.Driver.edt(
					GeoCeDGRecoveryVerifierTest::globalState);
			String construction = GeoCeDGDxfBatchWindowTest.Driver.edt(
					() -> app.getXML().replaceAll("<geogebra[^>]*>", ""));
			// Cancel with the button of the real dialog during the verification
			HookedUi cancelling = new HookedUi(true);
			GeoCeDGDxfBatchController cancelled = batch(app, 16, "C", cancelling);
			long cancelEnd = System.nanoTime();
			report("cancelState", cancelled.state() + "/" + cancelled.cause());
			report("cancelOutcome", cancelled.recoveryOutcome());
			report("cancelLatency", sampler.between(cancelling.recoveryStart.get(),
					cancelEnd));
			report("cancelConstructionUnchanged", construction.equals(
					GeoCeDGDxfBatchWindowTest.Driver.edt(
							() -> app.getXML().replaceAll("<geogebra[^>]*>", ""))));
			report("cancelGlobalUnchanged", global.equals(GeoCeDGDxfBatchWindowTest.Driver.edt(
					GeoCeDGRecoveryVerifierTest::globalState)));
			// a completed batch
			HookedUi completing = new HookedUi(false);
			GeoCeDGDxfBatchController completed = batch(app, 16, "K", completing);
			long completedEnd = System.nanoTime();
			report("completeState", completed.state() + "/" + completed.cause());
			report("completeOutcome", completed.recoveryOutcome());
			report("completeTimings", completed.timings());
			report("completeLatency", sampler.between(completing.recoveryStart.get(),
					completedEnd));
			Map<String, String> after = GeoCeDGDxfBatchWindowTest.Driver.edt(
					GeoCeDGRecoveryVerifierTest::globalState);
			report("completeColourUnchanged", global.get("autoColor.CURVES").equals(
					after.get("autoColor.CURVES")));
			sampler.stop.set(true);
			report("done", true);
			Runtime.getRuntime().halt(0);
		}
	}

	private static long max(String latency) {
		return Long.parseLong(latency.split("\\|")[1]);
	}

	@Test
	void theRecoveryVerificationRunsInASeparateJvmAndCanBeCancelled() throws Exception {
		assertFalse(GraphicsEnvironment.isHeadless(), "level W needs a display");
		Map<String, String> r = runChild(dir);
		System.out.println("DXF batch O1-B level W report: " + r);
		assertEquals("true", r.get("done"), r.toString());
		assertEquals("COMPLETED/null", r.get("priorState"));
		// Cancel during the verification: the batch ends before any mutation
		assertEquals("true", r.get("verifierRunning"), r.toString());
		assertEquals("true", r.get("cancelClicked"), r.toString());
		assertEquals("CANCELLED/CANCELLED", r.get("cancelState"), r.toString());
		assertTrue(r.get("cancelOutcome").contains("detail=during the verification"),
				r.get("cancelOutcome"));
		assertTrue(r.get("cancelOutcome").startsWith("Outcome[kind=CANCELLED"),
				r.get("cancelOutcome"));
		assertEquals("true", r.get("cancelConstructionUnchanged"));
		assertEquals("true", r.get("cancelGlobalUnchanged"));
		// a responsive interface during the verification of the separate JVM
		assertTrue(max(r.get("cancelLatency")) < 250, r.get("cancelLatency"));
		assertEquals("COMPLETED/null", r.get("completeState"), r.toString());
		assertTrue(r.get("completeOutcome").startsWith("Outcome[kind=VALID"),
				r.get("completeOutcome"));
		assertTrue(max(r.get("completeLatency")) < 250, r.get("completeLatency"));
		assertEquals("true", r.get("completeColourUnchanged"));
	}

	private static Map<String, String> runChild(Path work) throws Exception {
		String java = ProcessHandle.current().info().command().orElse("java");
		List<String> command = new ArrayList<>();
		command.add(java);
		for (String argument : ManagementFactory.getRuntimeMXBean().getInputArguments()) {
			if (!argument.startsWith("-agentlib") && !argument.startsWith("-javaagent")
					&& !argument.startsWith("-Djava.security.manager")) {
				command.add(argument);
			}
		}
		command.add("-cp");
		command.add(System.getProperty("java.class.path"));
		command.add(Driver.class.getName());
		command.add(work.resolve("settings-dxf-o1.properties").toString());
		Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
		Map<String, String> report = new LinkedHashMap<>();
		StringBuilder transcript = new StringBuilder();
		Thread reader = new Thread(() -> {
			try (BufferedReader in = new BufferedReader(new InputStreamReader(
					process.getInputStream(), StandardCharsets.UTF_8))) {
				String line;
				while ((line = in.readLine()) != null) {
					transcript.append(line).append('\n');
					if (line.startsWith(PREFIX)) {
						String[] parts = line.split("\\|", 3);
						synchronized (report) {
							report.put(parts[1], parts.length > 2 ? parts[2] : "");
						}
					}
				}
			} catch (java.io.IOException ignored) {
				// process ended
			}
		});
		reader.start();
		boolean ended = process.waitFor(600, TimeUnit.SECONDS);
		if (!ended) {
			process.destroyForcibly();
		}
		reader.join(10000);
		synchronized (report) {
			report.put("ended", String.valueOf(ended));
			report.put("transcriptTail", transcript.length() > 4000
					? transcript.substring(transcript.length() - 4000) : transcript.toString());
			return report;
		}
	}
}
