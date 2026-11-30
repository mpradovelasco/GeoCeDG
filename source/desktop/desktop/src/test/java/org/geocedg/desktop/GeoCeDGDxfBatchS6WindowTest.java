/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.P6;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import javax.swing.SwingUtilities;

import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geogebra.desktop.gui.app.GeoGebraFrame;
import org.geogebra.desktop.gui.view.consprotocol.ConstructionProtocolViewD;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * Decision S6 of the author (2026-11-30), condition 6, level W: in the real GeoCeDG window of
 * a child process, with the Construction Protocol visible, batches of growing size are
 * imported into one growing document. For each one the child reports the slices of the
 * refresh after the linearization point, the event-thread latency while they run, and
 * whether the Protocol equals a complete update and a rebuild.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class GeoCeDGDxfBatchS6WindowTest {
	private static final String PREFIX = "DXFS6|";
	/** Entities per batch in the registered test; the report probe adds larger ones. */
	static final String SIZES = "16,64,256";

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

		/** Event-thread latency samples with their posting time. */
		static final class Sampler implements Runnable {
			final AtomicBoolean stop = new AtomicBoolean();
			final List<long[]> samples = new ArrayList<>();

			@Override
			public void run() {
				while (!stop.get()) {
					long posted = System.nanoTime();
					SwingUtilities.invokeLater(() -> {
						synchronized (samples) {
							samples.add(new long[] {posted, System.nanoTime() - posted});
						}
					});
					PreG9BR6PlusF3Fixtures.sleep(10);
				}
			}

			/** @return count|max ms of the samples posted from {@code from} to {@code to} */
			String between(long from, long to) {
				long max = 0;
				int count = 0;
				synchronized (samples) {
					for (long[] sample : samples) {
						if (sample[0] >= from && sample[0] <= to) {
							count++;
							max = Math.max(max, sample[1]);
						}
					}
				}
				return count + "|" + TimeUnit.NANOSECONDS.toMillis(max);
			}
		}

		/**
		 * @param args settings file, work directory, entities per batch (comma separated)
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
			GeoGebraFrame window = frame;
			GeoCeDGDxfBatchWindowTest.Driver.edt(() -> {
				app.getGuiManager().setShowView(true,
						org.geogebra.common.main.App.VIEW_CONSTRUCTION_PROTOCOL);
				// in an 800 x 600 window the docked Protocol gets no viewport height: the
				// window is enlarged so that its rows are on screen (condition 6)
				window.setSize(1400, 900);
				window.validate();
				G9U1TestApp.eval(app, "A=(1,1)");
				PreG9BR6PlusF3Fixtures.baseline(app);
				return null;
			});
			Thread.sleep(1000);
			report("protocolShowing", GeoCeDGDxfBatchWindowTest.Driver.edt(() -> app
					.getGuiManager()
					.showView(org.geogebra.common.main.App.VIEW_CONSTRUCTION_PROTOCOL)));
			report("protocolViewport", GeoCeDGDxfBatchWindowTest.Driver.edt(() -> {
				javax.swing.JScrollPane pane = ((ConstructionProtocolViewD) ((GuiManagerGeoCeDG) app
						.getGuiManager()).getConstructionProtocolView()).getCpPanel();
				return pane.isShowing() + "/" + pane.getViewport().getWidth() + "x"
						+ pane.getViewport().getHeight();
			}));
			Sampler sampler = new Sampler();
			Thread sampling = new Thread(sampler, "dxf-s6-sampler");
			sampling.setDaemon(true);
			sampling.start();
			int round = 0;
			for (String size : args[2].split(",")) {
				round++;
				String tag = "r" + round + ".";
				int entities = Integer.parseInt(size.trim());
				final int prior = GeoCeDGDxfBatchWindowTest.Driver.edt(
						() -> GeoCeDGDxfBatchWindowTest.Driver.protocolRows(app));
				int number = round;
				DxfImportReport read = GeoCeDGDxfBatchWindowTest.Driver.edt(() ->
						GeoCeDGDxfBatchTestCorpus.read(app,
								GeoCeDGDxfBatchTestCorpus.repeat(entities, P6), "W" + number));
				AtomicLong refreshStart = new AtomicLong();
				GeoCeDGDxfBatchController controller = new GeoCeDGDxfBatchController(app, read,
						GeoCeDGDxfBatchI0Test.constructions(),
						new GeoCeDGDxfBatchWindowTest.Driver.WindowUi(),
						new GeoCeDGDxfBatchTransaction.Faults() {
							@Override
							public void beforeRefresh() {
								refreshStart.set(System.nanoTime());
							}
						}, GeoCeDGDxfBatchController.DEFAULT_SLICE_NANOS);
				GeoCeDGDxfBatchWindowTest.Driver.edt(() -> {
					controller.start();
					return null;
				});
				report(tag + "terminal", controller.awaitTerminal(900));
				long end = System.nanoTime();
				report(tag + "state", controller.state() + "/" + controller.cause());
				report(tag + "entities", entities);
				report(tag + "timings", controller.timings());
				report(tag + "refreshLatency", sampler.between(refreshStart.get(), end));
				report(tag + "refreshSeconds", (end - refreshStart.get()) / 1e9);
				// deferred work after the end (a re-measurement of every row after a change of
				// the "No." column width would show here, review M2)
				Thread.sleep(3000);
				report(tag + "afterEndLatency", sampler.between(end,
						end + TimeUnit.SECONDS.toNanos(3)));
				report(tag + "numberColumn", GeoCeDGDxfBatchWindowTest.Driver.edt(() ->
						((ConstructionProtocolViewD) ((GuiManagerGeoCeDG) app.getGuiManager())
								.getConstructionProtocolView()).getTableColumns()[0].getWidth()
								+ " for step " + ((GuiManagerGeoCeDG) app.getGuiManager())
										.getConstructionProtocolView().getLastStepNumber()));
				PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
				GeoCeDGDxfBatchWindowTest.Driver.edt(() -> {
					ConstructionProtocolViewD protocol = (ConstructionProtocolViewD)
							((GuiManagerGeoCeDG) app.getGuiManager()).getConstructionProtocolView();
					report(tag + "rows", prior + "->" + protocol.getData().getRowCount());
					List<String> shown = GeoCeDGDxfBatchS6ProtocolTest.snapshot(protocol);
					protocol.getData().updateAll();
					report(tag + "equalsCompleteUpdate",
							shown.equals(GeoCeDGDxfBatchS6ProtocolTest.snapshot(protocol)));
					protocol.getData().initView();
					protocol.getData().updateAll();
					List<String> rebuilt = GeoCeDGDxfBatchS6ProtocolTest.snapshot(protocol);
					shown.removeIf(line -> line.startsWith("selection "));
					rebuilt.removeIf(line -> line.startsWith("selection "));
					report(tag + "equalsRebuild", shown.equals(rebuilt));
					return null;
				});
			}
			columnChange(app, sampler);
			sampler.stop.set(true);
			report("done", true);
			Runtime.getRuntime().halt(0);
		}

		/**
		 * Condition 5 of the integration decision: the column widths change in the real window
		 * after the largest batch, as when the user drags the divider beside the Protocol and
		 * widens it. Every row is measured again in bounded events (review M2); the child
		 * reports the table widths, whether the measurement was seen running, the latency until
		 * it ends and whether the heights equal one complete measurement.
		 */
		private static void columnChange(AppGeoCeDG app, Sampler sampler) throws Exception {
			ConstructionProtocolViewD protocol = (ConstructionProtocolViewD)
					((GuiManagerGeoCeDG) app.getGuiManager()).getConstructionProtocolView();
			java.lang.reflect.Field pending =
					ConstructionProtocolViewD.class.getDeclaredField("rowHeightUpdatePending");
			pending.setAccessible(true);
			int before = GeoCeDGDxfBatchWindowTest.Driver.edt(() -> protocol.getTable().getWidth());
			long start = System.nanoTime();
			report("columnRows", GeoCeDGDxfBatchWindowTest.Driver.edt(() -> {
				java.awt.Component c = protocol.getCpPanel();
				while (c != null && !(c instanceof javax.swing.JSplitPane split
						&& split.getOrientation() == javax.swing.JSplitPane.HORIZONTAL_SPLIT)) {
					c = c.getParent();
				}
				if (c instanceof javax.swing.JSplitPane split) {
					split.setDividerLocation(split.getDividerLocation() + 160);
					split.validate();
				}
				return protocol.getData().getRowCount();
			}));
			boolean seenRunning = false;
			long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(60);
			while (System.nanoTime() < deadline) {
				boolean running = GeoCeDGDxfBatchWindowTest.Driver.edt(
						() -> pending.getBoolean(protocol));
				seenRunning |= running;
				if (!running && System.nanoTime() - start > TimeUnit.MILLISECONDS.toNanos(500)) {
					break;
				}
				Thread.sleep(20);
			}
			long end = System.nanoTime();
			report("columnWidths", before + "->" + GeoCeDGDxfBatchWindowTest.Driver.edt(
					() -> protocol.getTable().getWidth()));
			report("columnSeenRunning", seenRunning);
			report("columnMeasured", !GeoCeDGDxfBatchWindowTest.Driver.edt(
					() -> pending.getBoolean(protocol)));
			report("columnSeconds", (end - start) / 1e9);
			report("columnLatency", sampler.between(start, end));
			report("columnEqualsComplete", GeoCeDGDxfBatchWindowTest.Driver.edt(() -> {
				List<String> measured = GeoCeDGDxfBatchS6ProtocolTest.snapshot(protocol);
				protocol.getData().updateAll();
				return measured.equals(GeoCeDGDxfBatchS6ProtocolTest.snapshot(protocol));
			}));
		}
	}

	/**
	 * @param work work directory of the child
	 * @param sizes entities per batch
	 * @param seconds limit
	 * @return the reported key/value lines and the transcript tail
	 */
	static Map<String, String> runChild(Path work, String sizes, long seconds) throws Exception {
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
		command.add(work.resolve("settings-dxf-s6.properties").toString());
		command.add(work.toString());
		command.add(sizes);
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
		boolean ended = process.waitFor(seconds, TimeUnit.SECONDS);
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

	/** @return max ms of the refresh slices in a timings list, or -1 */
	static double refreshSliceMax(String timings) {
		for (String line : timings.replace("[", "").replace("]", "").split(", ")) {
			String[] parts = line.split("\\|");
			if ("refresh.slice".equals(parts[0])) {
				return Double.parseDouble(parts[2]);
			}
		}
		return -1;
	}

	@Test
	void theDividedRefreshKeepsTheRealWindowResponsiveAndEqualsACompleteUpdate()
			throws Exception {
		// level W fails, never skips, without a display
		assertFalse(GraphicsEnvironment.isHeadless(), "level W needs a display");
		Map<String, String> r = runChild(dir, SIZES, 600);
		System.out.println("DXF batch S6 level W report: " + r);
		assertEquals("true", r.get("done"), r.toString());
		assertEquals("true", r.get("protocolShowing"));
		// the Protocol rows are on screen: a viewport with an area
		String[] viewport = r.get("protocolViewport").split("[/x]");
		assertEquals("true", viewport[0], r.get("protocolViewport"));
		assertTrue(Integer.parseInt(viewport[1]) > 100 && Integer.parseInt(viewport[2]) > 100,
				r.get("protocolViewport"));
		String[] sizes = SIZES.split(",");
		for (int round = 1; round <= sizes.length; round++) {
			String tag = "r" + round + ".";
			assertEquals("COMPLETED/null", r.get(tag + "state"), tag);
			assertEquals("true", r.get(tag + "equalsCompleteUpdate"), tag + " condition 7");
			assertEquals("true", r.get(tag + "equalsRebuild"), tag + " condition 7");
			double slice = refreshSliceMax(r.get(tag + "timings"));
			assertTrue(slice >= 0, r.get(tag + "timings"));
			// each slice bounded by its budget and one group, whatever the batch (section
			// 12.9; the exact figures are reported, the margin absorbs machine noise)
			assertTrue(slice < 100 + 150, tag + " refresh slice " + slice + " ms");
			// condition 7: no prolonged block of the event thread during the refresh or right
			// after it (samples|max ms)
			assertTrue(Long.parseLong(r.get(tag + "refreshLatency").split("\\|")[1]) < 250,
					tag + " " + r.get(tag + "refreshLatency"));
			assertTrue(Long.parseLong(r.get(tag + "afterEndLatency").split("\\|")[1]) < 250,
					tag + " " + r.get(tag + "afterEndLatency"));
		}
		// a column width change on the resulting protocol: measured again in bounded events
		String[] widths = r.get("columnWidths").split("->");
		assertTrue(Integer.parseInt(widths[1]) > Integer.parseInt(widths[0]),
				"the columns changed: " + r.get("columnWidths"));
		assertEquals("true", r.get("columnSeenRunning"), r.toString());
		assertEquals("true", r.get("columnMeasured"), r.toString());
		assertEquals("true", r.get("columnEqualsComplete"), r.toString());
		assertTrue(Long.parseLong(r.get("columnLatency").split("\\|")[1]) < 250,
				r.get("columnLatency"));
	}
}
