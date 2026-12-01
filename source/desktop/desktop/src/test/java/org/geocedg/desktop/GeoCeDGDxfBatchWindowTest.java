/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.P6;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Dialog;
import java.awt.EventQueue;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JDialog;
import javax.swing.SwingUtilities;

import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.batch.DxfBatchEntity;
import org.geocedg.common.importer.dxf.batch.DxfBatchEstimate;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.plugin.EuclidianStyleConstants;
import org.geogebra.desktop.gui.app.GeoGebraFrame;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * Level W of the DXF batch (contract {@code cedg-dxf-batch-import/v1} section 18.1, DB-34): the
 * real GeoCeDG window of a child process with isolated settings and the real application-modal
 * progress dialog. Events are posted through the AWT event queue (modality filter and key
 * dispatchers included), never through operating-system input. The child reports key/value
 * lines; the test fails, and never skips, when no display is available.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class GeoCeDGDxfBatchWindowTest {
	private static final String PREFIX = "DXFW|";

	@TempDir
	Path dir;

	/** Child-process scenario in the real window. */
	public static final class Driver {
		private static final Map<String, String> REPORTED = new LinkedHashMap<>();

		private Driver() {
		}

		static void report(String key, Object value) {
			System.out.println(PREFIX + key + "|" + value);
			System.out.flush();
			REPORTED.put(key, String.valueOf(value));
		}

		static <T> T edt(Callable<T> action) throws Exception {
			AtomicReference<T> result = new AtomicReference<>();
			AtomicReference<Exception> failure = new AtomicReference<>();
			CountDownLatch done = new CountDownLatch(1);
			SwingUtilities.invokeLater(() -> {
				try {
					result.set(action.call());
				} catch (Exception thrown) {
					failure.set(thrown);
				} finally {
					done.countDown();
				}
			});
			if (!done.await(120, TimeUnit.SECONDS)) {
				report("error", "EDT step timed out");
				Runtime.getRuntime().halt(4);
			}
			if (failure.get() != null) {
				throw failure.get();
			}
			return result.get();
		}

		/** Event-thread latency sampler: a no-op event every 20 ms. */
		static final class Sampler implements Runnable {
			final AtomicBoolean stop = new AtomicBoolean();
			final List<Long> samples = new ArrayList<>();

			@Override
			public void run() {
				while (!stop.get()) {
					long posted = System.nanoTime();
					SwingUtilities.invokeLater(() -> {
						synchronized (samples) {
							samples.add((System.nanoTime() - posted) / 1_000_000);
						}
					});
					PreG9BR6PlusF3Fixtures.sleep(20);
				}
			}

			String summary() {
				synchronized (samples) {
					if (samples.isEmpty()) {
						return "0|0|0";
					}
					long[] sorted = samples.stream().mapToLong(Long::longValue).toArray();
					Arrays.sort(sorted);
					return sorted.length + "|" + sorted[(int) (sorted.length * 0.99)] + "|"
							+ sorted[sorted.length - 1];
				}
			}
		}

		/** The real progress dialog, with the acceptance answered and the result recorded. */
		static final class WindowUi implements GeoCeDGDxfBatchController.Ui {
			final AtomicReference<GeoCeDGDxfBatchController.State> last = new AtomicReference<>();

			@Override
			public boolean accept(AppGeoCeDG app, DxfBatchEstimate estimate, boolean again) {
				report(again ? "acceptAgain" : "accept", estimate.highSeconds());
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
						last.set(state);
						real.show(state, done, total);
					}

					@Override
					public void close() {
						real.close();
					}
				};
			}

			@Override
			public void result(AppGeoCeDG app, GeoCeDGDxfBatchController controller) {
				report("result", controller.state() + "/" + controller.cause());
			}

			@Override
			public void notice(AppGeoCeDG app, String text) {
				report("notice", text);
			}
		}

		static JDialog progressDialog(AppGeoCeDG app) {
			String title = app.layerText("DxfBatch.Title");
			for (Window window : Window.getWindows()) {
				if (window instanceof JDialog dialog && dialog.isShowing()
						&& title.equals(dialog.getTitle())) {
					return dialog;
				}
			}
			return null;
		}

		/**
		 * @param app document
		 * @param label object label
		 * @return the dash array of the stroke the Graphics view draws for the object
		 *         ("none" without a drawable, "solid" without dashes)
		 */
		static String drawnDash(AppGeoCeDG app, String label) throws ReflectiveOperationException {
			GeoElement geo = app.getKernel().lookupLabel(label);
			Object drawable = geo == null ? null : app.getEuclidianView1().getDrawableFor(geo);
			if (!(drawable instanceof org.geogebra.common.euclidian.Drawable)) {
				return "none";
			}
			java.lang.reflect.Field stroke = org.geogebra.common.euclidian.Drawable.class
					.getDeclaredField("objStroke");
			stroke.setAccessible(true);
			double[] dashes = ((org.geogebra.common.awt.GBasicStroke) stroke.get(drawable))
					.getDashArray();
			return dashes == null || dashes.length == 0 ? "solid" : "dashed";
		}

		/** @return the rows the Construction Protocol shows */
		static int protocolRows(AppGeoCeDG app) {
			return ((GuiManagerGeoCeDG) app.getGuiManager()).getConstructionProtocolView()
					.getData().getRowCount();
		}

		/**
		 * @param args settings file, work directory
		 * @throws Exception on a failed step
		 */
		public static void main(String[] args) throws Exception {
			final File work = new File(args[1]);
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
			GeoGebraFrame window = frame;
			AppGeoCeDG app = (AppGeoCeDG) window.getApplication();
			List<String> messages = new ArrayList<>();
			app.setInsertionMessageSink(message -> {
				synchronized (messages) {
					messages.add(message);
				}
			});
			edt(() -> {
				// Graphics, Algebra and the Construction Protocol visible (BT-59)
				app.getGuiManager().setShowView(true,
						org.geogebra.common.main.App.VIEW_CONSTRUCTION_PROTOCOL);
				G9U1TestApp.eval(app, "f(x)=x^2");
				G9U1TestApp.eval(app, "A=(1,1)");
				PreG9BR6PlusF3Fixtures.baseline(app);
				return null;
			});
			report("protocolShowing", edt(() -> app.getGuiManager().showView(
					org.geogebra.common.main.App.VIEW_CONSTRUCTION_PROTOCOL)));
			final int protocolBefore = edt(() -> protocolRows(app));
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			final GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
			Sampler sampler = new Sampler();
			Thread sampling = new Thread(sampler, "dxf-batch-w-sampler");
			sampling.setDaemon(true);
			sampling.start();

			// ---- scenario 1: a long confirmation cancelled in the real window
			DxfImportReport report = edt(() -> GeoCeDGDxfBatchTestCorpus.read(app,
					GeoCeDGDxfBatchTestCorpus.repeat(80, P6), "W"));
			WindowUi ui = new WindowUi();
			AtomicInteger created = new AtomicInteger();
			GeoCeDGDxfBatchController controller = new GeoCeDGDxfBatchController(app, report,
					GeoCeDGDxfBatchI0Test.constructions(), ui,
					new GeoCeDGDxfBatchTransaction.Faults() {
						@Override
						public void beforeCreate(int index) {
							created.set(index);
							// a long confirmation: about 25 ms per entity
							PreG9BR6PlusF3Fixtures.sleep(25);
						}
					}, GeoCeDGDxfBatchController.DEFAULT_SLICE_NANOS);
			edt(() -> {
				controller.start();
				return null;
			});
			long until = System.currentTimeMillis() + 60000;
			while ((controller.state() != GeoCeDGDxfBatchController.State.CONFIRMING
					|| created.get() < 12) && System.currentTimeMillis() < until) {
				Thread.sleep(20);
			}
			report("confirming", controller.state());
			JDialog dialog = edt(() -> progressDialog(app));
			report("progressDialogShowing", dialog != null);
			report("progressDialogModal", dialog != null
					&& dialog.getModalityType() == Dialog.ModalityType.APPLICATION_MODAL);
			report("progressText", dialog == null ? "" : edt(() -> String.valueOf(
					((javax.swing.JLabel) ((javax.swing.JPanel) dialog.getContentPane())
							.getComponent(0)).getText())));
			// provisional display: dashed and repainted
			report("provisionalStyle", edt(() -> {
				for (DxfBatchEntity entity : controller.transaction() == null
						? List.<DxfBatchEntity>of() : controller.entities()) {
					if (entity.curveLabel() != null) {
						GeoElement curve = app.getKernel().lookupLabel(entity.curveLabel());
						return curve != null && curve.isEuclidianVisible()
								&& curve.getLineType()
								== EuclidianStyleConstants.LINE_TYPE_DASHED_SHORT;
					}
				}
				return false;
			}));
			// what the Graphics view draws, not only the model attribute (BT-62)
			report("provisionalDrawn", edt(() -> {
				for (DxfBatchEntity entity : controller.entities()) {
					if (entity.curveLabel() != null) {
						return drawnDash(app, entity.curveLabel());
					}
				}
				return "none";
			}));
			report("framePainted", edt(() -> {
				BufferedImage image = new BufferedImage(Math.max(1, window.getWidth()),
						Math.max(1, window.getHeight()), BufferedImage.TYPE_INT_RGB);
				window.getRootPane().paint(image.getGraphics());
				return image.getWidth() > 1;
			}));
			// isolation of external routes through the real event queue
			EventQueue queue = Toolkit.getDefaultToolkit().getSystemEventQueue();
			queue.postEvent(new KeyEvent(window.getRootPane(), KeyEvent.KEY_PRESSED,
					System.currentTimeMillis(), KeyEvent.CTRL_DOWN_MASK, KeyEvent.VK_S, 's'));
			queue.postEvent(new WindowEvent(window, WindowEvent.WINDOW_CLOSING));
			Thread.sleep(400);
			report("mainWindowStillShowing", edt(window::isShowing));
			report("currentFileAfterCtrlS", edt(() -> String.valueOf(app.getCurrentFile())));
			report("globalDispatcherInert", edt(() -> !app.dispatchKeyEvent(new KeyEvent(
					window.getRootPane(), KeyEvent.KEY_PRESSED, System.currentTimeMillis(), 0,
					KeyEvent.VK_ESCAPE, KeyEvent.CHAR_UNDEFINED))));
			report("dialogStillShowingAfterGlobalEscape", edt(() -> progressDialog(app) != null));
			// runtime route inventory of section 12.11 (BT-61) in the real window process,
			// where java.awt is opened to enumerate every key dispatcher of the JVM
			List<String> inventory = new ArrayList<>();
			List<String> violations = new ArrayList<>();
			edt(() -> {
				GeoCeDGDxfBatchI0Test.routeInventory(app, inventory, violations);
				return null;
			});
			for (String line : inventory) {
				if (!line.startsWith("thread|")) {
					report("route." + line.replace('|', ':'), "");
				}
			}
			report("routeThreads", inventory.stream().filter(l -> l.startsWith("thread|")).count());
			report("routeDispatchers", inventory.stream()
					.filter(l -> l.startsWith("keyDispatchers|")).findFirst().orElse("none"));
			report("routeViolations", violations);
			// Escape on the progress dialog is a Cancel, never a hide
			if (dialog != null) {
				queue.postEvent(new KeyEvent(dialog.getContentPane(), KeyEvent.KEY_PRESSED,
						System.currentTimeMillis(), 0, KeyEvent.VK_ESCAPE,
						KeyEvent.CHAR_UNDEFINED));
			}
			Thread.sleep(400);
			boolean escaped = controller.log().stream()
					.anyMatch(l -> l.startsWith("cancel requested"));
			report("escapeCancelled", escaped);
			if (!escaped && dialog != null) {
				queue.postEvent(new WindowEvent(dialog, WindowEvent.WINDOW_CLOSING));
			}
			report("terminal1", controller.awaitTerminal(120));
			report("state1", controller.state() + "/" + controller.cause());
			report("timings1", controller.timings());
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			Thread.sleep(300);
			GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
			report("restoredDiff", before.diff(after));
			report("protocolAfterCancel", edt(() -> protocolRows(app)) + "/" + protocolBefore);
			report("colourCompensated", controller.transaction().colourOutcomes().stream()
					.allMatch(GeoCeDGDxfBatchColorIsolation.Outcome::compensated));
			report("dialogClosed", edt(() -> progressDialog(app) == null));
			synchronized (messages) {
				report("busyMessages", messages.size());
			}
			report("latency1", sampler.summary());

			// ---- scenario 2: completion, Undo, Redo, persistence in the same window
			synchronized (sampler.samples) {
				sampler.samples.clear();
			}
			DxfImportReport report2 = edt(() -> GeoCeDGDxfBatchTestCorpus.read(app,
					GeoCeDGDxfBatchI0Test.SMALL, "V"));
			GeoCeDGDxfBatchController complete = new GeoCeDGDxfBatchController(app, report2,
					GeoCeDGDxfBatchI0Test.constructions(), new WindowUi(),
					GeoCeDGDxfBatchTransaction.Faults.NONE,
					GeoCeDGDxfBatchController.DEFAULT_SLICE_NANOS);
			edt(() -> {
				complete.start();
				return null;
			});
			report("terminal2", complete.awaitTerminal(120));
			report("state2", complete.state() + "/" + complete.cause());
			report("timings2", complete.timings());
			report("documentObjects2", edt(() -> app.getKernel().getConstruction()
					.getGeoSetConstructionOrder().size()));
			report("protocolAfterCompletion", edt(() -> {
				int shown = protocolRows(app);
				GuiManagerGeoCeDG gui = (GuiManagerGeoCeDG) app.getGuiManager();
				gui.getConstructionProtocolView().getData().initView();
				return shown + "/" + protocolRows(app);
			}));
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			GeoCeDGDxfBatchI0Test.State committed = GeoCeDGDxfBatchI0Test.State.of(app);
			report("oneUndoStep", committed.commands().size() == before.commands().size() + 1);
			report("confirmedDrawn", edt(() -> {
				for (DxfBatchEntity entity : complete.entities()) {
					if (entity.curveLabel() != null) {
						return drawnDash(app, entity.curveLabel());
					}
				}
				return "none";
			}));
			report("colourAfterCompletion", before.fields().get("autoColor")
					.equals(committed.fields().get("autoColor")));
			edt(() -> {
				app.getKernel().undo();
				return null;
			});
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			GeoCeDGDxfBatchI0Test.State undone = GeoCeDGDxfBatchI0Test.State.of(app);
			report("undoRestoresConstruction", before.fields().get("constructionXml")
					.equals(undone.fields().get("constructionXml")));
			report("undoRemovesReferences", app.getDxfReferenceSession().size() == 0);
			edt(() -> {
				app.getKernel().redo();
				return null;
			});
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			GeoCeDGDxfBatchI0Test.State redone = GeoCeDGDxfBatchI0Test.State.of(app);
			report("redoRestoresConstruction", committed.fields().get("constructionXml")
					.equals(redone.fields().get("constructionXml")));
			report("redoRestoresReferences", app.getDxfReferenceSession().size()
					== GeoCeDGDxfBatchI0Test.SMALL.size());
			File saved = new File(work, "window.cedg");
			report("saved", edt(() -> app.saveGeoGebraFile(saved)));
			report("reopened", edt(() -> {
				AppGeoCeDG other = G9U1TestApp.create();
				boolean loaded = other.loadFile(saved, false);
				int curves = 0;
				for (DxfBatchEntity entity : complete.entities()) {
					GeoElement curve = entity.curveLabel() == null ? null
							: other.getKernel().lookupLabel(entity.curveLabel());
					if (curve != null && curve.isDefined()) {
						curves++;
					}
				}
				return loaded + "/" + curves + "/" + other.getDxfReferenceSession().size();
			}));
			report("latency2", sampler.summary());

			// ---- scenario 3: a larger completion, for the bounded-event figures (section 12.9)
			synchronized (sampler.samples) {
				sampler.samples.clear();
			}
			DxfImportReport report3 = edt(() -> GeoCeDGDxfBatchTestCorpus.read(app,
					GeoCeDGDxfBatchTestCorpus.repeat(64, P6), "X"));
			GeoCeDGDxfBatchController larger = new GeoCeDGDxfBatchController(app, report3,
					GeoCeDGDxfBatchI0Test.constructions(), new WindowUi(),
					GeoCeDGDxfBatchTransaction.Faults.NONE,
					GeoCeDGDxfBatchController.DEFAULT_SLICE_NANOS);
			edt(() -> {
				larger.start();
				return null;
			});
			report("terminal3", larger.awaitTerminal(180));
			report("state3", larger.state() + "/" + larger.cause());
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			report("timings3", larger.timings());
			report("documentObjects3", edt(() -> app.getKernel().getConstruction()
					.getGeoSetConstructionOrder().size()));
			report("protocolAfterCompletion3", edt(() -> {
				int shown = protocolRows(app);
				GuiManagerGeoCeDG gui = (GuiManagerGeoCeDG) app.getGuiManager();
				gui.getConstructionProtocolView().getData().initView();
				return shown + "/" + protocolRows(app);
			}));
			report("latency3", sampler.summary());
			sampler.stop.set(true);
			report("done", true);
			Runtime.getRuntime().halt(0);
		}
	}

	private Map<String, String> runChild() throws Exception {
		String java = ProcessHandle.current().info().command().orElse("java");
		List<String> command = new ArrayList<>();
		command.add(java);
		for (String argument : ManagementFactory.getRuntimeMXBean().getInputArguments()) {
			if (!argument.startsWith("-agentlib") && !argument.startsWith("-javaagent")
					&& !argument.startsWith("-Djava.security.manager")) {
				command.add(argument);
			}
		}
		// the route inventory enumerates the key dispatchers of the JVM (section 12.11)
		command.add("--add-opens");
		command.add("java.desktop/java.awt=ALL-UNNAMED");
		command.add("-cp");
		command.add(System.getProperty("java.class.path"));
		command.add(Driver.class.getName());
		command.add(dir.resolve("settings-dxf-batch.properties").toString());
		command.add(dir.toString());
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
		boolean ended = process.waitFor(300, TimeUnit.SECONDS);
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

	private static long field(String summary, int index) {
		return Long.parseLong(summary.split("\\|")[index]);
	}

	@Test
	void realWindowDemonstratesTheNineItemsOfDb34() throws Exception {
		// level W fails, never skips, without a display
		assertFalse(GraphicsEnvironment.isHeadless(), "level W needs a display");
		Map<String, String> r = runChild();
		System.out.println("DXF batch level W report: " + r);
		assertEquals("true", r.get("done"), r.toString());
		// responsive interface during the confirmation (samples|p99|max, ms)
		assertTrue(field(r.get("latency1"), 0) > 20, r.get("latency1"));
		// bounded by the slices (100 ms budget plus one entity of about 25 ms, repaint
		// included); observed maxima 315 to 351 ms on this workstation (gate review F9)
		assertTrue(field(r.get("latency1"), 2) < 1000, "bounded latency: " + r.get("latency1"));
		// the progress text of the confirmation (section 5.3)
		assertTrue(r.get("progressText").startsWith("Import in progress — provisional changes:"),
				r.get("progressText"));
		// effective cancellation, provisional display, isolation of external operations
		assertEquals("CONFIRMING", r.get("confirming"));
		assertEquals("true", r.get("progressDialogShowing"));
		assertEquals("true", r.get("progressDialogModal"));
		assertEquals("true", r.get("provisionalStyle"));
		assertEquals("dashed", r.get("provisionalDrawn"), "the view draws the provisional style");
		assertEquals("solid", r.get("confirmedDrawn"), "the view draws the definitive style");
		assertEquals("true", r.get("escapeCancelled"), "Escape on the dialog is a Cancel");
		assertEquals("true", r.get("framePainted"));
		assertEquals("true", r.get("mainWindowStillShowing"));
		assertEquals("null", r.get("currentFileAfterCtrlS"));
		assertEquals("true", r.get("globalDispatcherInert"));
		assertEquals("true", r.get("dialogStillShowingAfterGlobalEscape"));
		// runtime route inventory (BT-61): every dispatcher enumerated, nothing uncontrolled
		assertTrue(r.get("routeDispatchers").startsWith("keyDispatchers|enumerated|"),
				r.get("routeDispatchers"));
		assertEquals("[]", r.get("routeViolations"));
		assertEquals("CANCELLED/CANCELLED", r.get("state1"));
		// integral restoration and no undue global effect
		assertEquals("[]", r.get("restoredDiff"));
		assertEquals("true", r.get("colourCompensated"));
		assertEquals("true", r.get("dialogClosed"));
		// single Undo, Redo, coherent persistence and reopening
		assertEquals("COMPLETED/null", r.get("state2"));
		// the Construction Protocol is visible and follows the rollback and the completion
		assertEquals("true", r.get("protocolShowing"));
		String[] cancelRows = r.get("protocolAfterCancel").split("/");
		assertEquals(cancelRows[1], cancelRows[0], "protocol rows after the rollback");
		String[] completionRows = r.get("protocolAfterCompletion").split("/");
		assertEquals(completionRows[1], completionRows[0], "protocol rows after the completion");
		assertTrue(Integer.parseInt(completionRows[0]) > Integer.parseInt(cancelRows[1]));
		// every bounded event without Cancel measured in the real window (section 12.9, BT-59)
		for (String event : List.of("helper.create", "helper.release", "recovery.write",
				"E_begin", "E_final")) {
			assertTrue(r.get("timings2").contains(event + "|1|"), event + ": " + r.get("timings2"));
		}
		// the refresh after the linearization point, divided into slices (decision S6)
		assertTrue(r.get("timings2").contains("refresh.slice|"), r.get("timings2"));
		assertTrue(r.get("timings1").contains("E_rollback|1|"), r.get("timings1"));
		assertEquals("true", r.get("oneUndoStep"));
		assertEquals("true", r.get("colourAfterCompletion"));
		assertEquals("true", r.get("undoRestoresConstruction"));
		assertEquals("true", r.get("undoRemovesReferences"));
		assertEquals("true", r.get("redoRestoresConstruction"));
		assertEquals("true", r.get("redoRestoresReferences"));
		assertEquals("true", r.get("saved"));
		assertEquals("true/5/" + GeoCeDGDxfBatchI0Test.SMALL.size(), r.get("reopened"));
		// the larger completion: the protocol follows, the figures are recorded for the report
		assertEquals("COMPLETED/null", r.get("state3"));
		String[] largerRows = r.get("protocolAfterCompletion3").split("/");
		assertEquals(largerRows[1], largerRows[0], "protocol rows after the larger completion");
	}
}
