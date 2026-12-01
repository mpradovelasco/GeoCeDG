/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.EW12;
import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.NA200;
import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.P6;
import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.RA8;
import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.RJ100;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;

import javax.swing.JPanel;

import org.geocedg.common.document.controls.ControlLayout;
import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.approximation.DxfConversionCause;
import org.geocedg.common.importer.dxf.batch.DxfBatchCause;
import org.geocedg.common.importer.dxf.batch.DxfBatchEntity;
import org.geocedg.common.importer.dxf.batch.DxfBatchEstimate;
import org.geocedg.common.importer.dxf.batch.DxfBatchOptions;
import org.geocedg.common.importer.dxf.batch.DxfBatchOutcome;
import org.geocedg.common.kernel.algos.AlgoBSpline;
import org.geocedg.common.kernel.bspline.BSplineProvenanceApplicability;
import org.geocedg.common.kernel.bspline.BSplineProvenanceInspection;
import org.geogebra.common.awt.GColor;
import org.geogebra.common.kernel.AutoColor;
import org.geogebra.common.kernel.geos.AbsoluteScreenLocateable;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.geos.GeoNumeric;
import org.geogebra.common.kernel.geos.GeoPoint;
import org.geogebra.common.main.undo.UndoCommand;
import org.geogebra.common.plugin.Event;
import org.geogebra.common.plugin.EventType;
import org.geogebra.desktop.gui.app.GeoGebraFrame;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * PRE-G9B-MAINT-A-DXF-BATCH I0 vertical pilot (contract {@code cedg-dxf-batch-import/v1}
 * section 18.1, validation matrix section 4): the A2-I protocol end to end on product code with
 * defined objects and real reference provenance, on the mandatory scenarios. Each scenario
 * compares the complete relevant document state, not only counts. Level D (embedded host, ports
 * instead of dialogs); the real-window level W is {@code GeoCeDGDxfBatchWindowTest}.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class GeoCeDGDxfBatchI0Test {

	/** Exact conversions, one approximation, one fit failure, one non-approximable. */
	static final List<GeoCeDGDxfBatchTestCorpus.Spec> SMALL = List.of(P6, P6, EW12, RA8, RJ100,
			NA200, P6);
	private static final long ONE_ENTITY = 1L;

	// ------------------------------------------------ harness

	/** Recording interface ports with hooks at progress states. */
	static final class RecordingUi implements GeoCeDGDxfBatchController.Ui {
		volatile boolean answer = true;
		volatile boolean answerAgain = true;
		/** Thrown by a new acceptance (gate review F6), or null. */
		volatile RuntimeException failAgain;
		final AtomicInteger asks = new AtomicInteger();
		final AtomicInteger again = new AtomicInteger();
		final List<String> notices = new CopyOnWriteArrayList<>();
		final List<String> states = new CopyOnWriteArrayList<>();
		final List<DxfBatchEstimate> estimates = new CopyOnWriteArrayList<>();
		volatile BiConsumer<GeoCeDGDxfBatchController.State, Integer> onShow = (state, done) -> {
		};
		volatile GeoCeDGDxfBatchController controller;
		volatile boolean resultShown;

		@Override
		public boolean accept(AppGeoCeDG app, DxfBatchEstimate estimate, boolean later) {
			asks.incrementAndGet();
			estimates.add(estimate);
			if (later) {
				again.incrementAndGet();
				if (failAgain != null) {
					throw failAgain;
				}
				return answerAgain;
			}
			return answer;
		}

		@Override
		public GeoCeDGDxfBatchController.Progress open(AppGeoCeDG app,
				GeoCeDGDxfBatchController owner) {
			controller = owner;
			return new GeoCeDGDxfBatchController.Progress() {
				@Override
				public void show(GeoCeDGDxfBatchController.State state, int done, int total) {
					states.add(state + ":" + done + "/" + total);
					onShow.accept(state, done);
				}

				@Override
				public void close() {
					states.add("closed");
				}
			};
		}

		@Override
		public void result(AppGeoCeDG app, GeoCeDGDxfBatchController owner) {
			resultShown = true;
		}

		@Override
		public void notice(AppGeoCeDG app, String text) {
			notices.add(text);
		}
	}

	static DxfBatchOptions constructions() {
		return DxfBatchOptions.defaults()
				.withMode(DxfBatchOptions.Mode.REFERENCES_AND_CONSTRUCTIONS)
				.withApproximation(true);
	}

	/**
	 * The last resort opens a modal isolation dialog that would block a test JVM: a scripted
	 * presentation closes it at once, so that a failed restoration ends as ROLLED_BACK with
	 * its detail instead of hanging (the F3 recovery tests do the same).
	 */
	static AppGeoCeDG scriptedIsolation(AppGeoCeDG app) {
		app.getInsertionIsolation().setPresentation(new PreG9BR6PlusF3RecoveryTest.Scripted());
		app.getInsertionIsolation().setCloser(closing -> {
		});
		return app;
	}

	static AppGeoCeDG live(String... commands) throws Exception {
		return PreG9BR6PlusF3Fixtures.onEdt(() -> {
			AppGeoCeDG app = scriptedIsolation(G9U1TestApp.create());
			for (String command : commands) {
				G9U1TestApp.eval(app, command);
			}
			PreG9BR6PlusF3Fixtures.baseline(app);
			return app;
		});
	}

	static GeoCeDGDxfBatchController run(AppGeoCeDG app, List<GeoCeDGDxfBatchTestCorpus.Spec> specs,
			String prefix, RecordingUi ui, GeoCeDGDxfBatchTransaction.Faults faults, long slice)
			throws Exception {
		DxfImportReport report = PreG9BR6PlusF3Fixtures.onEdt(
				() -> GeoCeDGDxfBatchTestCorpus.read(app, specs, prefix));
		GeoCeDGDxfBatchController controller = new GeoCeDGDxfBatchController(app, report,
				constructions(), ui, faults, slice);
		PreG9BR6PlusF3Fixtures.onEdt(controller::start);
		assertTrue(controller.awaitTerminal(180), "terminal state not reached: "
				+ controller.state() + " " + controller.log());
		PreG9BR6PlusF3Fixtures.onEdt(() -> { });
		awaitNoPendingStore(app);
		return controller;
	}

	/** Like awaitQuiescent, but a degraded history (a test precondition) is not waited for. */
	static void awaitNoPendingStore(AppGeoCeDG app) {
		GeoCeDGUndoManager undo = PreG9BR6PlusF3Fixtures.undo(app);
		long deadline = System.nanoTime() + 10_000_000_000L;
		while (undo.getPendingStores() != 0) {
			if (System.nanoTime() > deadline) {
				throw new IllegalStateException("store did not complete");
			}
			PreG9BR6PlusF3Fixtures.sleep(5);
		}
	}

	/** Complete relevant document state (matrix section 0) and process state (G1, G4). */
	record State(Map<String, Object> fields, List<UndoCommand> commands) {
		static State of(AppGeoCeDG app) throws Exception {
			return PreG9BR6PlusF3Fixtures.onEdt(() -> {
				Map<String, Object> f = new LinkedHashMap<>();
				f.put("documentXml", sha(GeoCeDGDocumentInsertion.Certificate.normalize(
						app.getXML())));
				f.put("constructionXml", sha(app.getKernel().getConstruction()
						.getCurrentUndoXML(false).toString()));
				f.put("store", System.identityHashCode(app.getDxfReferenceSession().snapshot()));
				f.put("storeSize", app.getDxfReferenceSession().size());
				// matrix section 0 (I1, S4): inventory and hashes of the entries of the native
				// archive, the bytes of geocedg_references.xml included
				f.put("archive", archiveEntries(app));
				f.put("uuid", app.getUniqueId());
				f.put("file", String.valueOf(app.getCurrentFile()));
				f.put("saved", app.isSaved());
				GeoCeDGUndoManager undo = PreG9BR6PlusF3Fixtures.undo(app);
				f.put("cursor", undo.getCursor());
				f.put("pending", undo.getPendingStores());
				f.put("degraded", undo.isDegraded());
				List<String> selected = new ArrayList<>();
				for (GeoElement geo : app.getSelectionManager().getSelectedGeos()) {
					selected.add(geo.getLabelSimple());
				}
				f.put("selection", selected);
				f.put("mode", app.getMode());
				f.put("step", app.getKernel().getConstructionStep());
				f.put("maxLayer", app.getMaxLayerUsed());
				f.put("geos", app.getKernel().getConstruction().getGeoSetConstructionOrder()
						.size());
				f.put("autoColor", nextColours());
				f.put("frames", GeoGebraFrame.getInstances().size());
				f.put("awtListeners", Toolkit.getDefaultToolkit().getAWTEventListeners().length);
				f.put("guard", GeoCeDGDxfBatchGuard.isAnyOpen());
				f.put("locked", app.isDocumentLocked());
				f.put("activeView", app.getActiveEuclidianView() == null ? -1
						: app.getActiveEuclidianView().getViewID());
				f.put("scriptsBlocked", app.isBlockUpdateScripts());
				f.put("undoActive", app.getKernel().isUndoActive());
				f.put("isoALink", app.getLinkedIsoABorder() == null ? "none"
						: app.getLinkedIsoABorder().getPaper().getLabelSimple());
				f.put("isolated", app.isInsertionIsolated());
				f.put("companions", undo.companionCount());
				// BT-65 (section 12.12 G3, G4, G6): Undo temporary files, the system event
				// queue, the recent-file list and the active frame instance
				f.put("undoFiles", undoTemporaryFiles());
				f.put("eventQueue", System.identityHashCode(
						Toolkit.getDefaultToolkit().getSystemEventQueue()));
				f.put("recentFiles", recentFiles());
				GeoGebraFrame active = GeoGebraFrame.getActiveInstance();
				f.put("activeFrame", active == null ? 0 : System.identityHashCode(active));
				return new State(f, undo.getCommands());
			});
		}

		/** @return the number of history commands */
		int commandCount() {
			return commands.size();
		}

		List<String> diff(State other) {
			List<String> out = new ArrayList<>();
			for (Map.Entry<String, Object> e : fields.entrySet()) {
				if (!Objects.equals(e.getValue(), other.fields.get(e.getKey()))) {
					out.add(e.getKey() + ": " + e.getValue() + " -> "
							+ other.fields.get(e.getKey()));
				}
			}
			boolean same = commands.size() == other.commands.size();
			for (int i = 0; same && i < commands.size(); i++) {
				same = commands.get(i) == other.commands.get(i);
			}
			if (!same) {
				out.add("history command identity");
			}
			return out;
		}
	}

	static String nextColours() {
		StringBuilder out = new StringBuilder();
		for (AutoColor scheme : AutoColor.values()) {
			GColor colour = scheme.getNext(false);
			out.append(scheme).append('=').append(colour).append(' ');
		}
		return out.toString();
	}

	/** @return the Undo temporary files of the inherited file states (G3) */
	static int undoTemporaryFiles() {
		File[] files = new File(System.getProperty("java.io.tmpdir")).listFiles(
				(directory, name) -> name.startsWith("GeoGebraUndoInfo") && name.endsWith(".ggb"));
		return files == null ? 0 : files.length;
	}

	/** @return the recent-file list of the application (BT-65) */
	static List<String> recentFiles() {
		List<String> out = new ArrayList<>();
		for (int i = 0; i < org.geogebra.desktop.main.AppD.getFileListSize(); i++) {
			out.add(String.valueOf(org.geogebra.desktop.main.AppD.getFromFileList(i)));
		}
		return out;
	}

	static String sha(String text) throws Exception {
		return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
				.digest(text.getBytes(StandardCharsets.UTF_8)));
	}

	/**
	 * @param app document
	 * @return the entries of its native archive as written by a save, each with the SHA-256
	 *         of its bytes, in name order
	 */
	static String archiveEntries(AppGeoCeDG app) throws Exception {
		Map<String, String> entries = new java.util.TreeMap<>();
		try (java.util.zip.ZipInputStream zip = new java.util.zip.ZipInputStream(
				new java.io.ByteArrayInputStream(GeoCeDGRecoverySnapshot.write(app)))) {
			for (java.util.zip.ZipEntry entry = zip.getNextEntry(); entry != null;
					entry = zip.getNextEntry()) {
				entries.put(entry.getName(), HexFormat.of().formatHex(
						MessageDigest.getInstance("SHA-256").digest(zip.readAllBytes())));
			}
		}
		return entries.toString();
	}

	static void assertNoProcessResidue(State before, State after) {
		assertEquals(before.fields().get("frames"), after.fields().get("frames"), "helper frames");
		assertEquals(before.fields().get("awtListeners"), after.fields().get("awtListeners"),
				"AWT listeners");
		assertEquals(false, after.fields().get("guard"), "guard closed");
		assertEquals(false, after.fields().get("locked"), "document unlocked");
		// every suspension lifted with its prior value, on every terminal state
		for (String key : List.of("scriptsBlocked", "undoActive", "activeView", "isolated")) {
			assertEquals(before.fields().get(key), after.fields().get(key), key);
		}
		// BT-65: the original system event queue, the same recent files and active frame, and
		// no Undo temporary file left beside the history (one per command kept or added)
		for (String key : List.of("eventQueue", "recentFiles", "activeFrame")) {
			assertEquals(before.fields().get(key), after.fields().get(key), key);
		}
		assertEquals((Integer) before.fields().get("undoFiles")
				+ after.commandCount() - before.commandCount(), after.fields().get("undoFiles"),
				"Undo temporary files: one per history command");
	}

	static void assertCompleteRestoration(State before, State after,
			GeoCeDGDxfBatchController controller) {
		assertEquals(List.of(), before.diff(after), "complete prior state: " + controller.log());
		GeoCeDGDxfBatchTransaction tx = controller.transaction();
		if (tx != null) {
			for (GeoCeDGDxfBatchColorIsolation.Outcome outcome : tx.colourOutcomes()) {
				assertTrue(outcome.compensated(), "colour isolation: " + outcome);
			}
		}
	}

	// ------------------------------------------------ completion, Undo, Redo, persistence

	/** Empty document; BT-1, BT-2, BT-3, BT-4, BT-12, BT-13, BT-16, BT-64 (a), BT-65. */
	@Test
	void completesUndoesRedoesAndReopensOnAnEmptyDocument(@TempDir Path dir) throws Exception {
		AppGeoCeDG app = live();
		State before = State.of(app);
		RecordingUi ui = new RecordingUi();
		GeoCeDGDxfBatchController controller = run(app, SMALL, "E", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state(),
				String.valueOf(controller.detail()));
		State after = State.of(app);
		assertNoProcessResidue(before, after);
		assertEquals(before.fields().get("autoColor"), after.fields().get("autoColor"),
				"the batch consumes no automatic colour (BT-64 a)");
		assertEquals(before.commands().size() + 1, after.commands().size(), "one Undo step");
		assertEquals(1, after.fields().get("companions"));
		assertEquals(SMALL.size(), app.getDxfReferenceSession().size());
		int curves = 0;
		for (DxfBatchEntity entity : controller.entities()) {
			switch (entity.stored().reference().layer()) {
			case "LRJ" -> {
				assertEquals(DxfBatchOutcome.KEPT_AFTER_FAILURE, entity.outcome());
				assertNotNull(entity.cause());
				assertNull(entity.curveLabel());
			}
			case "LNA" -> assertEquals(DxfBatchOutcome.KEPT_NOT_CONVERTIBLE, entity.outcome());
			case "LRA" -> assertEquals(DxfBatchOutcome.APPROXIMATED, entity.outcome());
			default -> assertEquals(DxfBatchOutcome.CONVERTED, entity.outcome());
			}
			if (entity.curveLabel() != null) {
				curves++;
				GeoElement curve = G9U1TestApp.lookup(app, entity.curveLabel());
				assertTrue(curve.getParentAlgorithm() instanceof AlgoBSpline);
				assertTrue(curve.isDefined());
				assertEquals(BSplineProvenanceApplicability.APPLICABLE,
						BSplineProvenanceInspection.ofElement(curve).getApplicability());
				assertEquals(entity.definitionDigest(), BSplineProvenanceInspection
						.ofElement(curve).getCurrentDefinitionDigest());
			}
		}
		assertEquals(5, curves);
		String committed = (String) after.fields().get("constructionXml");
		final List<String> committedIds = ids(app);

		// one Undo removes the references and the constructions of the batch (BT-12)
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().undo());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		State undone = State.of(app);
		assertEquals(before.fields().get("constructionXml"),
				undone.fields().get("constructionXml"));
		assertEquals(0, app.getDxfReferenceSession().size());

		// Redo restores both with the same identities (BT-13)
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().redo());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		State redone = State.of(app);
		assertEquals(committed, redone.fields().get("constructionXml"));
		assertEquals(committedIds, ids(app));

		// save and reopen (BT-16)
		File file = PreG9BR6PlusF3Fixtures.onEdt(() -> PreG9BR6PlusF3Fixtures.save(app, dir, "i0"));
		AppGeoCeDG reopened = PreG9BR6PlusF3Fixtures.onEdt(() -> {
			AppGeoCeDG other = G9U1TestApp.create();
			assertTrue(other.loadFile(file, false));
			return other;
		});
		assertEquals(committedIds, ids(reopened));
		for (DxfBatchEntity entity : controller.entities()) {
			if (entity.curveLabel() != null) {
				GeoElement curve = G9U1TestApp.lookup(reopened, entity.curveLabel());
				assertTrue(curve.isDefined());
				assertEquals(entity.definitionDigest(), BSplineProvenanceInspection
						.ofElement(curve).getCurrentDefinitionDigest());
			}
		}
	}

	static List<String> ids(AppGeoCeDG app) {
		List<String> out = new ArrayList<>();
		for (DxfStoredReference stored : app.getDxfReferenceSession().entries()) {
			out.add(stored.id().hex());
		}
		return out;
	}

	/** Preexisting construction and references; BT-17, BT-18. */
	@Test
	void keepsPreexistingConstructionAndReferences() throws Exception {
		AppGeoCeDG app = live("P_1=(3,4)", "K_1={1,2,3}", "b_1=Circle((0,0),2)");
		RecordingUi first = new RecordingUi();
		run(app, List.of(P6, P6), "A", first, GeoCeDGDxfBatchTransaction.Faults.NONE,
				GeoCeDGDxfBatchController.DEFAULT_SLICE_NANOS);
		List<String> firstIds = ids(app);
		String p1 = PreG9BR6PlusF3Fixtures.onEdt(
				() -> G9U1TestApp.lookup(app, "P_1").getXML());
		RecordingUi second = new RecordingUi();
		GeoCeDGDxfBatchController controller = run(app, List.of(P6, EW12), "A", second,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		List<String> allIds = ids(app);
		assertEquals(4, allIds.size());
		assertEquals(firstIds, allIds.subList(0, 2), "previous references intact");
		assertEquals(4, allIds.stream().distinct().count(), "new ids distinct");
		assertEquals(p1, PreG9BR6PlusF3Fixtures.onEdt(
				() -> G9U1TestApp.lookup(app, "P_1").getXML()), "user object intact");
		for (DxfBatchEntity entity : controller.entities()) {
			assertNotEquals("P_1", entity.curveLabel());
		}
	}

	// ------------------------------------------------ cancellation

	/** Cancel during the preparation (step 4); BT-5, BT-6, BT-65. */
	@Test
	void cancelDuringPreparationLeavesNothing() throws Exception {
		AppGeoCeDG app = live("A=(1,1)");
		State before = State.of(app);
		RecordingUi ui = new RecordingUi();
		ui.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.PREPARING && done >= 1) {
				ui.controller.requestCancel();
			}
		};
		GeoCeDGDxfBatchController controller = run(app, SMALL, "C", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state());
		assertFalse(controller.preparation().isOpen(), "helper released");
		State after = State.of(app);
		assertCompleteRestoration(before, after, controller);
		assertNoProcessResidue(before, after);
	}

	/** Cancel at the acceptance dialog; BT-55. */
	@Test
	void refusalAtTheAcceptanceChangesNothing() throws Exception {
		AppGeoCeDG app = live("A=(1,1)");
		State before = State.of(app);
		RecordingUi ui = new RecordingUi();
		ui.answer = false;
		GeoCeDGDxfBatchController controller = run(app, SMALL, "R", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state());
		assertEquals(1, ui.asks.get());
		assertEquals(List.of(), before.diff(State.of(app)));
	}

	/** Cancel during the confirmation, with provisional objects; BT-58, BT-63, BT-64 (b). */
	@Test
	void cancelDuringConfirmationRestoresAndCompensatesTheColourIndex() throws Exception {
		// a function with automatic colour: every native reload consumes the index (B16)
		AppGeoCeDG app = live("f(x)=x^2", "A=(1,1)");
		State before = State.of(app);
		RecordingUi ui = new RecordingUi();
		AtomicReference<String> provisional = new AtomicReference<>();
		ui.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING && done == 2) {
				provisional.set(String.valueOf(app.getKernel().getConstruction()
						.getGeoSetConstructionOrder().size()));
				ui.controller.requestCancel();
			}
		};
		GeoCeDGDxfBatchController controller = run(app, SMALL, "D", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state(),
				String.valueOf(controller.detail()));
		assertNotEquals(String.valueOf(before.fields().get("geos")), provisional.get(),
				"provisional objects existed during the confirmation");
		State after = State.of(app);
		assertCompleteRestoration(before, after, controller);
		assertNoProcessResidue(before, after);
		assertFalse(controller.transaction().colourOutcomes().isEmpty(),
				"the restoration was isolated (the recovery preflight is in another JVM, O1-B)");
	}

	/**
	 * Cancel registered during the last slice, and Cancel during the final phase; BT-7, BT-40.
	 * The first case is the controller's defensive path: only its own hooks can register a
	 * Cancel while the slice runs; a user's click or dismissal is a separate event processed
	 * after the slice, in FINALIZING, and answered "use Undo" (level W,
	 * {@code GeoCeDGDxfBatchRoutesWindowTest}).
	 */
	@Test
	void cancelNearTheFinalPhase() throws Exception {
		AppGeoCeDG app = live("A=(1,1)");
		State before = State.of(app);
		RecordingUi ui = new RecordingUi();
		ui.onShow = (state, done) -> {
			// during the last slice (5 constructible entities): the final phase must not start
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING && done == 5) {
				ui.controller.requestCancel();
			}
		};
		GeoCeDGDxfBatchController controller = run(app, SMALL, "N", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state());
		assertCompleteRestoration(before, State.of(app), controller);

		RecordingUi finalUi = new RecordingUi();
		// once: the final phase and each slice of the divided refresh (decision S6) show it
		AtomicBoolean cancelled = new AtomicBoolean();
		finalUi.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.FINALIZING
					&& cancelled.compareAndSet(false, true)) {
				finalUi.controller.requestCancel();
			}
		};
		GeoCeDGDxfBatchController finished = run(app, SMALL, "F", finalUi,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, finished.state(),
				"a Cancel during the final phase does not cancel");
		assertEquals(1, finalUi.notices.size(), "answered: finalizing, use Undo");
	}

	// ------------------------------------------------ failures

	/** Recoverable per-entity failures; BT-3, BT-10, BT-26. */
	@Test
	void recoverableFailuresKeepTheReferenceAndContinue() throws Exception {
		AppGeoCeDG app = live();
		RecordingUi ui = new RecordingUi();
		GeoCeDGDxfBatchController controller = run(app, List.of(RJ100, P6, RJ100, P6), "K", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		int kept = 0;
		for (DxfBatchEntity entity : controller.entities()) {
			if (entity.outcome() == DxfBatchOutcome.KEPT_AFTER_FAILURE) {
				kept++;
				assertEquals(DxfConversionCause.Category.STOP, entity.cause().category());
			}
		}
		assertEquals(2, kept);
		assertEquals(4, app.getDxfReferenceSession().size(), "kept references are admitted");
	}

	/** Injected global failures: verification and record; BT-9, BT-27, BT-50 (a), BT-68. */
	@Test
	void globalFailuresRollBackCompletely() throws Exception {
		AppGeoCeDG app = live("f(x)=x^2");
		State before = State.of(app);
		GeoCeDGDxfBatchController integrity = run(app, SMALL, "G", new RecordingUi(),
				new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public boolean failVerification(int index) {
						return index == 2;
					}
				}, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.ROLLED_BACK, integrity.state());
		assertEquals(DxfBatchCause.BATCH_INTEGRITY_FAILED, integrity.cause());
		assertCompleteRestoration(before, State.of(app), integrity);

		GeoCeDGDxfBatchController record = run(app, SMALL, "H", new RecordingUi(),
				new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void beforeRecord() throws IOException {
						throw new IOException("injected record failure");
					}
				}, GeoCeDGDxfBatchController.DEFAULT_SLICE_NANOS);
		assertEquals(GeoCeDGDxfBatchController.State.ROLLED_BACK, record.state());
		assertEquals(DxfBatchCause.BATCH_CONFIRMATION_FAILED, record.cause());
		State after = State.of(app);
		assertCompleteRestoration(before, after, record);
		assertNoProcessResidue(before, after);
	}

	/** A store pending at the linearization point; BT-56, BT-69 (late task protocol). */
	@Test
	void aStorePendingAtTheLinearizationPointRollsBack() throws Exception {
		AppGeoCeDG app = live("A=(1,1)");
		State before = State.of(app);
		GeoCeDGDxfBatchController controller = run(app, List.of(P6, P6), "L", new RecordingUi(),
				new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void beforeRecord() {
						// inside the monitor: a foreign store is scheduled and stays pending
						app.getKernel().setUndoActive(true);
						app.storeUndoInfo();
						app.getKernel().setUndoActive(false);
					}
				}, GeoCeDGDxfBatchController.DEFAULT_SLICE_NANOS);
		assertEquals(GeoCeDGDxfBatchController.State.ROLLED_BACK, controller.state());
		assertEquals(DxfBatchCause.BATCH_CONFIRMATION_FAILED, controller.cause());
		PreG9BR6PlusF3Fixtures.sleep(300);
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		State after = State.of(app);
		assertCompleteRestoration(before, after, controller);
	}

	/** A degraded or busy history at the barrier: one deferral, then refusal; BT-41, DB-29. */
	@Test
	void aPendingForeignStoreAtTheBarrierRefusesBeforeMutation() throws Exception {
		AppGeoCeDG app = live("A=(1,1)");
		PreG9BR6PlusF3Fixtures.setAccounting(app, 0, true);
		State before = State.of(app);
		GeoCeDGDxfBatchController controller = run(app, List.of(P6), "B", new RecordingUi(),
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.REFUSED, controller.state());
		assertEquals(DxfBatchCause.BATCH_STORE_PENDING, controller.cause());
		State after = State.of(app);
		assertEquals(List.of(), before.diff(after));
		assertNoProcessResidue(before, after);
	}

	// ------------------------------------------------ isolation during the provisional state

	/** Document operations during the confirmation; BT-60, BT-61 (routes of level D), BT-70. */
	@Test
	void documentOperationsAreRefusedWhileProvisionalObjectsExist(@TempDir Path dir)
			throws Exception {
		AppGeoCeDG app = live("A=(1,1)");
		List<String> messages = new CopyOnWriteArrayList<>();
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.setInsertionMessageSink(messages::add));
		AppGeoCeDG other = live("B=(2,2)");
		RecordingUi ui = new RecordingUi();
		Map<String, Object> observed = new LinkedHashMap<>();
		ui.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING && done == 2
					&& observed.isEmpty()) {
				observed.put("locked", app.isDocumentLocked());
				observed.put("saveCurrentFile", app.saveCurrentFile());
				observed.put("saveAs", app.saveNativeAs(dir.resolve("partial.cedg").toFile()));
				observed.put("partialFileWritten", dir.resolve("partial.cedg").toFile().exists());
				observed.put("keyOwn", app.dispatchKeyEvent(key(app)));
				observed.put("keyOther", other.dispatchKeyEvent(key(other)));
				observed.put("insert", app.getDocumentInsertion().clipboardImageRefusal() != null);
				int framesBefore = GeoGebraFrame.getInstances().size();
				app.exit();
				observed.put("exitRefused", GeoGebraFrame.getInstances().size() == framesBefore);
				observed.put("undoBlocked", !app.getKernel().isUndoActive());
				ui.controller.requestCancel();
			}
		};
		GeoCeDGDxfBatchController controller = run(app, SMALL, "I", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state());
		assertEquals(true, observed.get("locked"));
		assertEquals(false, observed.get("saveCurrentFile"));
		assertEquals(false, observed.get("saveAs"));
		assertEquals(false, observed.get("partialFileWritten"), "no partial persistence");
		assertEquals(false, observed.get("keyOwn"), "no shortcut of this window acts");
		assertEquals(false, observed.get("keyOther"), "no shortcut of another window acts");
		assertEquals(true, observed.get("insert"), "insertion refused");
		assertEquals(true, observed.get("exitRefused"));
		assertEquals(true, observed.get("undoBlocked"));
		assertTrue(messages.size() >= 2, "visible reasons: " + messages);
		assertFalse(app.isDocumentLocked(), "unlocked after the terminal state");
	}

	/**
	 * Runtime enumeration of the routes while provisional objects exist (BT-61, completeness
	 * method of section 12.11): every registered action, every key dispatcher of the process,
	 * the AWT listeners and the live threads, with their control.
	 */
	@Test
	void runtimeInventoryOfTheRoutesWhileTheBatchIsOpen() throws Exception {
		AppGeoCeDG app = live("A=(1,1)");
		List<String> inventory = new CopyOnWriteArrayList<>();
		List<String> violations = new CopyOnWriteArrayList<>();
		RecordingUi ui = new RecordingUi();
		ui.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING && done == 2
					&& inventory.isEmpty()) {
				routeInventory(app, inventory, violations);
				ui.controller.requestCancel();
			}
		};
		State before = State.of(app);
		GeoCeDGDxfBatchController controller = run(app, SMALL, "Y", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		for (String line : inventory) {
			System.out.println("DXF-INVENTORY|" + line);
		}
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state(),
				String.valueOf(controller.detail()));
		assertTrue(inventory.stream().anyMatch(line -> line.startsWith("actions|")));
		assertEquals(List.of(), violations);
		assertCompleteRestoration(before, State.of(app), controller);
	}

	/**
	 * The runtime route inventory of section 12.11, taken while a batch holds provisional
	 * objects: every registered action must be refused with a reason; every key dispatcher of
	 * the process must be a GeoCeDG host and inert (the list is enumerated by reflection where
	 * the JVM opens {@code java.awt}, as at level W; otherwise only this host is exercised and
	 * the line says so); the AWT listeners and live threads are recorded for the report; the
	 * kernel event dispatcher, scripts and the kernel Undo must be suspended.
	 *
	 * @param app host with an open batch
	 * @param inventory receives one line per route
	 * @param violations receives one line per uncontrolled route
	 */
	static void routeInventory(AppGeoCeDG app, List<String> inventory, List<String> violations) {
		GeoCeDGActionRegistry registry = ((GuiManagerGeoCeDG) app.getGuiManager())
				.getActionRegistry();
		int refused = 0;
		for (String id : registry.ids()) {
			if (registry.unavailableReason(id) != null) {
				refused++;
			} else {
				violations.add("action available: " + id);
			}
		}
		inventory.add("actions|" + registry.ids().size() + "|refused|" + refused);
		List<java.awt.KeyEventDispatcher> list;
		try {
			java.lang.reflect.Method dispatchers = java.awt.KeyboardFocusManager.class
					.getDeclaredMethod("getKeyEventDispatchers");
			dispatchers.setAccessible(true);
			@SuppressWarnings("unchecked")
			List<java.awt.KeyEventDispatcher> found = (List<java.awt.KeyEventDispatcher>)
					dispatchers.invoke(java.awt.KeyboardFocusManager
							.getCurrentKeyboardFocusManager());
			list = found == null ? List.of() : found;
			inventory.add("keyDispatchers|enumerated|" + list.size());
		} catch (ReflectiveOperationException | RuntimeException closed) {
			list = List.of(app);
			inventory.add("keyDispatchers|not-enumerable-here|"
					+ closed.getClass().getSimpleName());
		}
		for (java.awt.KeyEventDispatcher dispatcher : list) {
			if (!(dispatcher instanceof AppGeoCeDG geoCeDG)) {
				// a dispatcher the product does not own is outside the closed list
				inventory.add("keyDispatcher|" + dispatcher.getClass().getName() + "|foreign");
				violations.add("foreign key dispatcher: " + dispatcher.getClass());
				continue;
			}
			boolean inert = !geoCeDG.dispatchKeyEvent(key(geoCeDG));
			inventory.add("keyDispatcher|" + dispatcher.getClass().getName() + "|inert|" + inert);
			if (!inert) {
				violations.add("key dispatcher acts: " + dispatcher);
			}
		}
		for (java.awt.event.AWTEventListener listener : Toolkit.getDefaultToolkit()
				.getAWTEventListeners()) {
			Object inner = listener instanceof java.awt.event.AWTEventListenerProxy proxy
					? proxy.getListener() : listener;
			String kind = awtListenerKind(inner.getClass().getName());
			inventory.add("awtListener|" + inner.getClass().getName() + "|" + kind);
			if (kind == null) {
				violations.add("unclassified AWT listener: " + inner.getClass().getName());
			}
		}
		for (Thread thread : Thread.getAllStackTraces().keySet()) {
			inventory.add("thread|" + thread.getName() + "|daemon|" + thread.isDaemon() + "|"
					+ threadKind(thread.getName()));
		}
		// S3 (gate review F4): the views coupled to the kernel, each classified
		try {
			java.lang.reflect.Field field = org.geogebra.common.kernel.Kernel.class
					.getDeclaredField("views");
			field.setAccessible(true);
			List<?> views = new ArrayList<>((List<?>) field.get(app.getKernel()));
			for (Object view : views) {
				String kind = viewKind(view);
				inventory.add("view|" + view.getClass().getName() + "|" + kind);
				if (kind == null) {
					violations.add("unclassified view: " + view.getClass().getName());
				}
			}
		} catch (ReflectiveOperationException | RuntimeException failure) {
			violations.add("views not enumerable: " + failure);
		}
		// the whole shortcut space through the process-wide GeoCeDG key dispatcher: nothing
		// is consumed and the construction does not change
		String construction = app.getKernel().getConstruction().getCurrentUndoXML(false)
				.toString();
		int[] modifiers = {0, KeyEvent.CTRL_DOWN_MASK,
				KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK, KeyEvent.ALT_DOWN_MASK,
				KeyEvent.CTRL_DOWN_MASK | KeyEvent.ALT_DOWN_MASK, KeyEvent.SHIFT_DOWN_MASK};
		List<Integer> codes = new ArrayList<>();
		for (int code = KeyEvent.VK_A; code <= KeyEvent.VK_Z; code++) {
			codes.add(code);
		}
		for (int code = KeyEvent.VK_0; code <= KeyEvent.VK_9; code++) {
			codes.add(code);
		}
		for (int code = KeyEvent.VK_F1; code <= KeyEvent.VK_F12; code++) {
			codes.add(code);
		}
		codes.addAll(List.of(KeyEvent.VK_DELETE, KeyEvent.VK_BACK_SPACE, KeyEvent.VK_ESCAPE,
				KeyEvent.VK_ENTER, KeyEvent.VK_TAB, KeyEvent.VK_PLUS, KeyEvent.VK_MINUS,
				KeyEvent.VK_EQUALS, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT, KeyEvent.VK_UP,
				KeyEvent.VK_DOWN, KeyEvent.VK_PAGE_UP, KeyEvent.VK_PAGE_DOWN));
		int consumed = 0;
		for (int modifier : modifiers) {
			for (int code : codes) {
				if (app.dispatchKeyEvent(new KeyEvent(app.getMainComponent(), KeyEvent.KEY_PRESSED,
						System.currentTimeMillis(), modifier, code, KeyEvent.CHAR_UNDEFINED))) {
					consumed++;
				}
			}
		}
		boolean unchanged = construction.equals(app.getKernel().getConstruction()
				.getCurrentUndoXML(false).toString());
		inventory.add("keySpace|" + modifiers.length * codes.size() + "|consumed|" + consumed
				+ "|constructionUnchanged|" + unchanged);
		if (consumed > 0 || !unchanged) {
			violations.add("a shortcut acted: " + consumed + " consumed, unchanged " + unchanged);
		}
		// the scripting API: reachable only through scripts, JavaScript listeners and
		// external callers, all suspended (checked below)
		int apiMethods = 0;
		for (java.lang.reflect.Method method : app.getGgbApi().getClass().getMethods()) {
			if (method.getDeclaringClass() != Object.class) {
				apiMethods++;
			}
		}
		inventory.add("api|" + app.getGgbApi().getClass().getName() + "|" + apiMethods
				+ "|reached only by scripts and listeners");
		try {
			java.lang.reflect.Field enabled = org.geogebra.common.plugin.EventDispatcher.class
					.getDeclaredField("listenersEnabled");
			enabled.setAccessible(true);
			boolean on = enabled.getBoolean(app.getEventDispatcher());
			inventory.add("eventDispatcherListenersEnabled|" + on);
			if (on) {
				violations.add("event dispatcher listeners enabled");
			}
		} catch (ReflectiveOperationException | RuntimeException failure) {
			violations.add("event dispatcher: " + failure);
		}
		inventory.add("scriptsBlocked|" + app.isBlockUpdateScripts());
		inventory.add("kernelUndoActive|" + app.getKernel().isUndoActive());
		if (app.getKernel().isUndoActive() || !app.isBlockUpdateScripts()) {
			violations.add("undo or scripts active");
		}
	}

	/**
	 * @param name AWT event listener class
	 * @return its classification (presentation infrastructure that never mutates the
	 *         document), or null when unclassified
	 */
	static String awtListenerKind(String name) {
		if (name.contains("BasicLookAndFeel$AWTEventHelper")) {
			return "look-and-feel popup closing";
		}
		if (name.contains("DockManagerD")) {
			return "focus of a docked panel on a click";
		}
		if (name.contains("LightweightDispatcher")) {
			return "dispatch to lightweight components";
		}
		if (name.startsWith("sun.awt.") || name.startsWith("javax.swing.")
				|| name.startsWith("java.awt.")) {
			return "JDK infrastructure";
		}
		return null;
	}

	/**
	 * @param name thread name
	 * @return its classification for the report
	 */
	static String threadKind(String name) {
		if (name.startsWith("AWT-") || name.startsWith("Java2D") || name.equals("TimerQueue")
				|| name.startsWith("Image ") || name.startsWith("Swing-Shell")) {
			return "AWT/Swing";
		}
		if (name.equals("Reference Handler") || name.equals("Finalizer")
				|| name.equals("Signal Dispatcher") || name.equals("Common-Cleaner")
				|| name.equals("Attach Listener") || name.equals("Notification Thread")
				|| name.equals("DestroyJavaVM") || name.equals("main")
				|| name.startsWith("process reaper") || name.startsWith("ForkJoinPool")
				|| name.startsWith("Keep-Alive")) {
			return "JVM";
		}
		if (name.startsWith("geocedg-dxf-batch-") || name.startsWith("dxf-batch-")) {
			return "batch (token-carrying)";
		}
		if (name.startsWith("Test worker") || name.startsWith("/127.0.0.1")
				|| name.startsWith("junit") || name.contains("Gradle")) {
			return "test host";
		}
		return "other (no document access found)";
	}

	/**
	 * @param view a view registered with the kernel
	 * @return its classification, or null when unclassified
	 */
	static String viewKind(Object view) {
		if (view instanceof org.geogebra.common.euclidian.EuclidianView) {
			return "display; input through the controller: modal-blocked, tools refused";
		}
		if (view instanceof org.geogebra.common.gui.view.algebra.AlgebraView) {
			return "display; input bar modal-blocked";
		}
		if (view instanceof org.geogebra.common.plugin.EventDispatcher) {
			return "kernel event dispatcher (scripts, JavaScript and Java listeners): disabled";
		}
		String name = view.getClass().getName();
		if (name.contains("ConstructionTableData") || name.contains("ConstructionProtocol")) {
			return "Construction Protocol rows; add/remove notifications suspended";
		}
		if (name.contains("Spreadsheet") || name.contains("Properties") || name.contains("CAS")
				|| name.contains("Probability") || name.contains("DataAnalysis")
				|| name.contains("Layer") || name.contains("Inspection")
				|| name.contains("Navigation") || name.contains("Toolbar")) {
			return "display; input modal-blocked";
		}
		return null;
	}

	/**
	 * Document with a control layout and a native point-on-path chain (B6b, B15): a Cancel
	 * during the confirmation and a completion with Undo and Redo keep the layout, its
	 * identities and the native inputs exact; BT-36 (compared fields), BT-46.
	 */
	@Test
	void aControlLayoutDocumentKeepsItsLayoutAndNativeInputs() throws Exception {
		AppGeoCeDG app = PreG9BR6PlusF3Fixtures.onEdt(() -> {
			AppGeoCeDG created = scriptedIsolation(G9U1TestApp.create());
			PreG9BR6PlusF3Fixtures.must(created, "A=(1,1)");
			PreG9BR6PlusF3Fixtures.must(created, "NativeCircle=Circle(A,2)");
			PreG9BR6PlusF3Fixtures.must(created, "NativePlace=Point(NativeCircle)");
			GeoElement control = PreG9BR6PlusF3Fixtures.must(created, "Control=Button()");
			AbsoluteScreenLocateable screen = (AbsoluteScreenLocateable) control;
			screen.setAbsoluteScreenLocActive(true);
			screen.setAbsoluteScreenLoc(10, 10);
			control.setEuclidianVisible(true);
			ControlLayout layout = created.getKernel().getConstruction().getControlLayout();
			ControlLayout.Panel panel = layout.addPanel(ControlLayout.Anchor.FIXED, 0, 0, 150, 90,
					true);
			layout.addSlot(panel.id(), control, 4, 6);
			PreG9BR6PlusF3Fixtures.baseline(created);
			return created;
		});
		String layout = layoutSignature(app);
		var nativeState = PreG9BR6PlusF3Fixtures.onEdt(() -> ((GeoPoint) G9U1TestApp.lookup(app,
				"NativePlace")).captureNativeRollbackState());
		assertNotNull(nativeState);
		State before = State.of(app);

		RecordingUi cancelUi = new RecordingUi();
		cancelUi.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING && done == 2) {
				cancelUi.controller.requestCancel();
			}
		};
		GeoCeDGDxfBatchController cancelled = run(app, SMALL, "K", cancelUi,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, cancelled.state(),
				String.valueOf(cancelled.detail()));
		assertCompleteRestoration(before, State.of(app), cancelled);
		assertEquals(layout, layoutSignature(app), "layout after the rollback");
		assertTrue(PreG9BR6PlusF3Fixtures.onEdt(() -> nativeState.matches(
				(GeoPoint) G9U1TestApp.lookup(app, "NativePlace"))),
				"native input after the rollback");

		GeoCeDGDxfBatchController completed = run(app, SMALL, "L", new RecordingUi(),
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, completed.state(),
				String.valueOf(completed.detail()));
		State committed = State.of(app);
		assertEquals(before.commands().size() + 1, committed.commands().size(), "one Undo step");
		assertEquals(layout, layoutSignature(app), "layout after the completion");
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().undo());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertEquals(before.fields().get("constructionXml"), State.of(app).fields()
				.get("constructionXml"));
		assertEquals(layout, layoutSignature(app), "layout after Undo");
		assertEquals(0, app.getDxfReferenceSession().size());
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().redo());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertEquals(committed.fields().get("constructionXml"), State.of(app).fields()
				.get("constructionXml"));
		assertEquals(layout, layoutSignature(app), "layout after Redo");
		assertEquals(SMALL.size(), app.getDxfReferenceSession().size());
		assertTrue(PreG9BR6PlusF3Fixtures.onEdt(() -> nativeState.matches(
				(GeoPoint) G9U1TestApp.lookup(app, "NativePlace"))), "native input after Redo");
	}

	private static String layoutSignature(AppGeoCeDG app) throws Exception {
		return PreG9BR6PlusF3Fixtures.onEdt(() -> {
			ControlLayout layout = app.getKernel().getConstruction().getControlLayout();
			ControlLayout.Slot slot = layout.slot(G9U1TestApp.lookup(app, "Control"));
			return layout.panels() + "|" + slot.panelId() + "/" + slot.id() + "/" + slot.dx()
					+ "/" + slot.dy();
		});
	}

	/**
	 * Scripts, JavaScript listeners and the API during the confirmation (BT-60, BT-61: the API
	 * is reachable in Desktop only from scripts and listeners, section 12.11): a document whose
	 * library registers an add listener and a click listener that write through the API sees
	 * neither the provisional objects nor a click while the batch is open, and both listeners
	 * still work after the rollback.
	 */
	@Test
	void scriptsListenersAndTheApiDoNotReachTheProvisionalState() throws Exception {
		AppGeoCeDG app = PreG9BR6PlusF3Fixtures.onEdt(() -> {
			AppGeoCeDG created = scriptedIsolation(G9U1TestApp.create());
			PreG9BR6PlusF3Fixtures.must(created, "A=(1,1)");
			PreG9BR6PlusF3Fixtures.must(created, "Witness=0");
			created.getKernel().setLibraryJavaScript("function batchAdd(name) {"
					+ " ggbApplet.setValue(\"Witness\", ggbApplet.getValue(\"Witness\") + 1);"
					+ " ggbApplet.getBase64(); }\n"
					+ "ggbApplet.registerAddListener(\"batchAdd\");\n"
					+ "function batchClick(name) { ggbApplet.setValue(\"Witness\", 100); }\n"
					+ "ggbApplet.registerClickListener(\"batchClick\");\n"
					+ "function ggbOnInit() {}");
			PreG9BR6PlusF3Fixtures.baseline(created);
			return created;
		});
		AtomicInteger javaEvents = new AtomicInteger();
		org.geogebra.common.plugin.EventListener counter = event -> javaEvents.incrementAndGet();
		int addListeners = PreG9BR6PlusF3Fixtures.onEdt(() -> {
			app.getEventDispatcher().addEventListener(counter);
			return app.getScriptManager().getAddListeners().size();
		});
		assertTrue(addListeners >= 1, "the library registered its add listener");
		State before = State.of(app);
		Map<String, Object> observed = new LinkedHashMap<>();
		RecordingUi ui = new RecordingUi();
		ui.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING && done == 2
					&& observed.isEmpty()) {
				javaEvents.set(0);
				// the route of every click script and click listener
				app.getEventDispatcher().dispatchEvent(new Event(EventType.CLICK,
						app.getKernel().lookupLabel("A")));
				observed.put("witness", ((GeoNumeric) app.getKernel().lookupLabel("Witness"))
						.getDouble());
				observed.put("javaEvents", javaEvents.get());
				observed.put("provisional", app.getKernel().getConstruction()
						.getGeoSetConstructionOrder().size());
				ui.controller.requestCancel();
			}
		};
		GeoCeDGDxfBatchController controller = run(app, SMALL, "S", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state(),
				String.valueOf(controller.detail()));
		assertEquals(0.0, observed.get("witness"), "no listener ran during the confirmation");
		assertEquals(0, observed.get("javaEvents"), "no event reached a listener");
		assertNotEquals(before.fields().get("geos"), observed.get("provisional"),
				"provisional objects existed");
		assertCompleteRestoration(before, State.of(app), controller);
		// the listeners are resumed, not dropped
		double afterClick = PreG9BR6PlusF3Fixtures.onEdt(() -> {
			assertEquals(addListeners, app.getScriptManager().getAddListeners().size());
			app.getEventDispatcher().dispatchEvent(new Event(EventType.CLICK,
					app.getKernel().lookupLabel("A")));
			app.getEventDispatcher().removeEventListener(counter);
			return ((GeoNumeric) app.getKernel().lookupLabel("Witness")).getDouble();
		});
		assertEquals(100.0, afterClick, "the click listener works after the rollback");
	}

	/**
	 * The Construction Protocol is not notified during the transaction (section 12.11) and is
	 * refreshed after the linearization point and after the restoration (section 12.9): its
	 * rows equal a rebuild from the construction after a Cancel, a completion, Undo and Redo.
	 */
	@Test
	void theConstructionProtocolFollowsTheRollbackAndTheCompletion() throws Exception {
		AppGeoCeDG app = live("A=(1,1)", "B=(2,3)", "s=Segment(A,B)");
		var data = PreG9BR6PlusF3Fixtures.onEdt(() -> {
			var protocol = ((org.geogebra.desktop.gui.GuiManagerD) app.getGuiManager())
					.getConstructionProtocolView().getData();
			protocol.attachView();
			return protocol;
		});
		int prior = PreG9BR6PlusF3Fixtures.onEdt(data::getRowCount);
		assertTrue(prior >= 3, "rows " + prior);
		RecordingUi cancelUi = new RecordingUi();
		cancelUi.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING && done == 2) {
				cancelUi.controller.requestCancel();
			}
		};
		run(app, SMALL, "Q", cancelUi, GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(prior, (int) PreG9BR6PlusF3Fixtures.onEdt(data::getRowCount),
				"rows after the rollback");
		assertEquals(prior, rebuiltRows(data), "a rebuild after the rollback");
		GeoCeDGDxfBatchController completed = run(app, SMALL, "U", new RecordingUi(),
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, completed.state());
		int afterCompletion = PreG9BR6PlusF3Fixtures.onEdt(data::getRowCount);
		assertTrue(afterCompletion > prior, "the batch objects are in the protocol");
		assertEquals(afterCompletion, rebuiltRows(data), "a rebuild after the completion");
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().undo());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertEquals(prior, (int) PreG9BR6PlusF3Fixtures.onEdt(data::getRowCount), "after Undo");
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().redo());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertEquals(afterCompletion, (int) PreG9BR6PlusF3Fixtures.onEdt(data::getRowCount),
				"after Redo");
	}

	private static int rebuiltRows(
			org.geogebra.common.gui.view.consprotocol.ConstructionProtocolView
					.ConstructionTableData data) throws Exception {
		return PreG9BR6PlusF3Fixtures.onEdt(() -> {
			int shown = data.getRowCount();
			data.initView();
			int rebuilt = data.getRowCount();
			return shown == rebuilt ? rebuilt : -rebuilt;
		});
	}

	/**
	 * Section 12.5 step 3 (e): after the linearization point nothing fails the transaction.
	 * An injected failure after the store swap leaves the confirmed batch, resumes every
	 * suspension and leaves Undo as the way to revert it; never a rollback.
	 */
	@Test
	void aFailureAfterTheLinearizationPointNeverRollsBack() throws Exception {
		AppGeoCeDG app = live("A=(1,1)");
		var protocol = PreG9BR6PlusF3Fixtures.onEdt(() -> {
			var data = ((org.geogebra.desktop.gui.GuiManagerD) app.getGuiManager())
					.getConstructionProtocolView().getData();
			data.attachView();
			return data;
		});
		final boolean scripts = app.isBlockUpdateScripts();
		State before = State.of(app);
		GeoCeDGDxfBatchController controller = run(app, SMALL, "Z", new RecordingUi(),
				new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void afterLinearization() {
						throw new IllegalStateException("injected after the linearization point");
					}
				}, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state(),
				String.valueOf(controller.detail()));
		assertEquals(DxfBatchCause.BATCH_INTERNAL_ERROR, controller.cause(),
				"the failure is reported with its cause, never hidden (BT-50 c)");
		assertTrue(String.valueOf(controller.detail()).contains("after the linearization point"));
		int rows = PreG9BR6PlusF3Fixtures.onEdt(protocol::getRowCount);
		assertEquals(rows, rebuiltRows(protocol), "the Protocol is refreshed on this path too");
		State after = State.of(app);
		assertEquals(before.commands().size() + 1, after.commands().size(), "the batch step stays");
		assertEquals(SMALL.size(), app.getDxfReferenceSession().size());
		assertNoProcessResidue(before, after);
		assertTrue(app.getKernel().isUndoActive(), "Undo resumed");
		assertEquals(scripts, app.isBlockUpdateScripts(), "scripts resumed");
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().undo());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertEquals(before.fields().get("constructionXml"), State.of(app).fields()
				.get("constructionXml"), "Undo reverts the batch");
		assertEquals(0, app.getDxfReferenceSession().size());
	}

	/**
	 * Section 12.9 acceptance criterion, characterization at level D with the Construction
	 * Protocol attached: each bounded event without Cancel occurs once per batch, and the
	 * fixed ones do not grow with the number of entities; only the slices grow in number,
	 * including the slices of the refresh after the linearization point (decision S6). The
	 * critical section grows with the resulting document; its duration is printed for the
	 * report, never presented as bounded.
	 */
	@Test
	void theBoundedEventsDoNotGrowWithTheBatch() throws Exception {
		Map<Integer, Map<String, String[]>> byCount = new LinkedHashMap<>();
		for (int count : new int[] {8, 64}) {
			AppGeoCeDG app = live();
			PreG9BR6PlusF3Fixtures.onEdt(() -> ((org.geogebra.desktop.gui.GuiManagerD) app
					.getGuiManager()).getConstructionProtocolView().getData().attachView());
			GeoCeDGDxfBatchController controller = run(app,
					GeoCeDGDxfBatchTestCorpus.repeat(count, P6), "T" + count, new RecordingUi(),
					GeoCeDGDxfBatchTransaction.Faults.NONE,
					GeoCeDGDxfBatchController.DEFAULT_SLICE_NANOS);
			assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
			Map<String, String[]> events = new LinkedHashMap<>();
			for (String line : controller.timings()) {
				System.out.println("DXF-TIMING|" + count + "|" + line);
				String[] parts = line.split("\\|");
				events.put(parts[0], parts);
			}
			byCount.put(count, events);
			for (String once : List.of("helper.create", "helper.release", "recovery.write",
					"E_begin", "E_final")) {
				assertEquals("1", events.get(once)[1], once + " occurs once");
			}
			// the sliced events: each slice bounded by the budget plus one entity (or one
			// refresh group, decision S6)
			for (String sliced : List.of("preparation.slice", "confirmation.slice",
					"refresh.slice")) {
				assertTrue(Double.parseDouble(events.get(sliced)[2]) < 100 + 150,
						sliced + " slice: " + events.get(sliced)[2] + " ms");
			}
			int rows = PreG9BR6PlusF3Fixtures.onEdt(() -> ((org.geogebra.desktop.gui.GuiManagerD)
					app.getGuiManager()).getConstructionProtocolView().getData().getRowCount());
			assertEquals(rows, rebuiltRows(((org.geogebra.desktop.gui.GuiManagerD)
					app.getGuiManager()).getConstructionProtocolView().getData()),
					"the divided refresh equals a rebuild");
		}
		for (String fixed : List.of("helper.create", "helper.release", "recovery.write",
				"E_begin")) {
			double small = Double.parseDouble(byCount.get(8).get(fixed)[2]);
			double large = Double.parseDouble(byCount.get(64).get(fixed)[2]);
			assertTrue(large <= 3 * small + 150, fixed + " grows with the batch: " + small
					+ " ms at 8, " + large + " ms at 64");
		}
	}

	/**
	 * Section 12.8 (review M1): a document whose export area is linked to an ISO-A sheet; the
	 * native reload of the restoration rebuilds every object, and the link is re-resolved by
	 * label and certified, as is the active view, before the cancellation is declared.
	 */
	@Test
	void theRestorationRelinksTheIsoASheetAndKeepsTheActiveView() throws Exception {
		AppGeoCeDG app = PreG9BR6PlusF3Fixtures.onEdt(() -> {
			AppGeoCeDG created = scriptedIsolation(G9U1TestApp.create());
			created.getDocumentUnits().replace(org.geocedg.common.kernel.units.UnitState.of(
					org.geocedg.common.kernel.units.UnitToken.MM, null, null));
			created.setDrawingScale(org.geocedg.desktop.export.DrawingScale.of(1, 50));
			PreG9BR6PlusE3IsoABorderDesktopTest.FakePrompt prompt =
					new PreG9BR6PlusE3IsoABorderDesktopTest.FakePrompt();
			prompt.sheet = new GeoCeDGIsoABorderPrompt.SheetRequest(3, true,
					org.geocedg.desktop.export.DrawingScale.of(1, 50), true, true);
			prompt.activate = true;
			created.setIsoABorderPrompt(prompt);
			GeoElement point = PreG9BR6PlusF3Fixtures.must(created, "P=(0,0)");
			created.getIsoABorderTool().create((GeoPoint) point, false);
			PreG9BR6PlusF3Fixtures.baseline(created);
			return created;
		});
		String linked = PreG9BR6PlusF3Fixtures.onEdt(() -> app.getLinkedIsoABorder() == null
				? null : app.getLinkedIsoABorder().getPaper().getLabelSimple());
		assertNotNull(linked, "the sheet is the linked export producer");
		State before = State.of(app);
		RecordingUi ui = new RecordingUi();
		ui.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING && done == 2) {
				ui.controller.requestCancel();
			}
		};
		GeoCeDGDxfBatchController controller = run(app, SMALL, "O", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state(),
				String.valueOf(controller.detail()));
		State after = State.of(app);
		assertCompleteRestoration(before, after, controller);
		assertNoProcessResidue(before, after);
		assertEquals(linked, after.fields().get("isoALink"), "the link is re-resolved by label");
	}

	/**
	 * Review D2: a linked ISO-A sheet that is undefined but live keeps its link (as the export
	 * area session keeps it); an ordinary Cancel restores it and never ends in the last resort.
	 */
	@Test
	void theRestorationKeepsTheLinkOfAnUndefinedSheet() throws Exception {
		AppGeoCeDG app = PreG9BR6PlusF3Fixtures.onEdt(() -> {
			AppGeoCeDG created = scriptedIsolation(G9U1TestApp.create());
			created.getDocumentUnits().replace(org.geocedg.common.kernel.units.UnitState.of(
					org.geocedg.common.kernel.units.UnitToken.MM, null, null));
			created.setDrawingScale(org.geocedg.desktop.export.DrawingScale.of(1, 50));
			PreG9BR6PlusE3IsoABorderDesktopTest.FakePrompt prompt =
					new PreG9BR6PlusE3IsoABorderDesktopTest.FakePrompt();
			prompt.activate = true;
			created.setIsoABorderPrompt(prompt);
			PreG9BR6PlusF3Fixtures.must(created, "P=(0,0)");
			GeoNumeric size = (GeoNumeric) PreG9BR6PlusF3Fixtures.must(created, "uu=1");
			GeoElement sheet = PreG9BR6PlusF3Fixtures.must(created,
					"IsoABorder(P,4,true,1,1,uu,false)");
			assertTrue(created.activateIsoABorder(
					org.geocedg.common.kernel.sheet.AlgoIsoABorder.ownerOf(sheet)));
			size.setValue(-1);
			size.updateCascade();
			PreG9BR6PlusF3Fixtures.baseline(created);
			return created;
		});
		String linked = PreG9BR6PlusF3Fixtures.onEdt(() -> app.getLinkedIsoABorder() == null
				? null : app.getLinkedIsoABorder().getPaper().getLabelSimple());
		assertNotNull(linked, "an undefined but live sheet keeps its link");
		State before = State.of(app);
		RecordingUi ui = new RecordingUi();
		ui.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING && done == 2) {
				ui.controller.requestCancel();
			}
		};
		GeoCeDGDxfBatchController controller = run(app, SMALL, "U2", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state(),
				String.valueOf(controller.detail()));
		State after = State.of(app);
		assertCompleteRestoration(before, after, controller);
		assertNoProcessResidue(before, after);
		assertEquals(linked, after.fields().get("isoALink"));
	}

	/**
	 * Review D1: a resource error after the linearization point, in the final phase or in the
	 * refresh, never leaves the batch open: the terminal state is reached, the guard and the
	 * dialog are released and the error is reported with its cause.
	 */
	@Test
	void aResourceErrorAfterTheLinearizationPointStillReachesTheTerminalState()
			throws Exception {
		for (String where : List.of("afterLinearization", "beforeRefresh")) {
			AppGeoCeDG app = live("A=(1,1)");
			State before = State.of(app);
			RecordingUi ui = new RecordingUi();
			GeoCeDGDxfBatchController controller = run(app, SMALL, "E" + where.length(), ui,
					new GeoCeDGDxfBatchTransaction.Faults() {
						@Override
						public void afterLinearization() {
							if ("afterLinearization".equals(where)) {
								throw new OutOfMemoryError(
										"injected after the linearization point");
							}
						}

						@Override
						public void beforeRefresh() {
							if ("beforeRefresh".equals(where)) {
								throw new OutOfMemoryError("injected in the refresh");
							}
						}
					}, ONE_ENTITY);
			assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state(), where);
			assertEquals(DxfBatchCause.BATCH_RESOURCE_EXHAUSTED, controller.cause(), where);
			assertTrue(ui.resultShown, where + ": the result is shown");
			assertTrue(ui.states.contains("closed"), where + ": the progress dialog is closed");
			State after = State.of(app);
			assertNoProcessResidue(before, after);
			assertEquals(before.commands().size() + 1, after.commands().size(), where);
		}
	}

	/**
	 * The last resort (review S2; BT-33, BT-63): a restoration that cannot be completed or
	 * certified is never declared a cancellation; the document enters the Insert File
	 * isolation with the verified recovery archive, whose copy is the prior document.
	 */
	@Test
	void anUncertifiableRestorationEntersTheLastResort(@TempDir Path dir) throws Exception {
		for (String where : List.of("beforeRestoration", "beforeCertificate")) {
			AppGeoCeDG app = live("A=(1,1)", "c=Circle(A,2)");
			final String prior = construction(app);
			PreG9BR6PlusF3RecoveryTest.Scripted isolation =
					new PreG9BR6PlusF3RecoveryTest.Scripted();
			File copy = dir.resolve(where + "-copy.cedg").toFile();
			isolation.copyTargets.add(copy);
			isolation.exits.add(GeoCeDGInsertionIsolation.Exit.SAVE_COPY);
			isolation.exits.add(GeoCeDGInsertionIsolation.Exit.CLOSE);
			AtomicInteger closed = new AtomicInteger();
			PreG9BR6PlusF3Fixtures.onEdt(() -> {
				app.getInsertionIsolation().setPresentation(isolation);
				app.getInsertionIsolation().setCloser(closing -> closed.incrementAndGet());
			});
			RecordingUi ui = new RecordingUi();
			ui.onShow = (state, done) -> {
				if (state == GeoCeDGDxfBatchController.State.CONFIRMING && done == 2) {
					ui.controller.requestCancel();
				}
			};
			GeoCeDGDxfBatchController controller = run(app, SMALL, "R" + where.length(), ui,
					new GeoCeDGDxfBatchTransaction.Faults() {
						@Override
						public void beforeRestoration() {
							if ("beforeRestoration".equals(where)) {
								throw new IllegalStateException("injected restoration failure");
							}
						}

						@Override
						public void beforeCertificate() {
							if ("beforeCertificate".equals(where)) {
								throw new IllegalStateException("injected certificate failure");
							}
						}
					}, ONE_ENTITY);
			assertEquals(GeoCeDGDxfBatchController.State.ROLLED_BACK, controller.state(), where);
			assertEquals(DxfBatchCause.BATCH_RESTORATION_FAILED, controller.cause(), where);
			assertTrue(isolation.choices >= 2, where + ": the isolation was entered");
			assertTrue(copy.isFile(), where + ": verified copy written");
			assertEquals(1, closed.get(), where + ": closed through the isolation exit");
			AppGeoCeDG reopened = PreG9BR6PlusF3Fixtures.onEdt(() -> {
				AppGeoCeDG other = G9U1TestApp.create();
				assertTrue(other.loadFile(copy, false));
				return other;
			});
			assertEquals(prior, construction(reopened),
					where + ": the copy is the prior document");
			assertFalse(app.isInsertionIsolated(), where + ": isolation ended");
			assertFalse(GeoCeDGDxfBatchGuard.isOpen(app), where + ": guard closed");
			assertTrue(app.getKernel().isUndoActive(), where + ": Undo resumed");
		}
	}

	/** The construction element of the normalized document XML (as the F3 recovery tests). */
	private static String construction(AppGeoCeDG app) throws Exception {
		String xml = PreG9BR6PlusF3Fixtures.onEdt(
				() -> GeoCeDGDocumentInsertion.Certificate.normalize(app.getXML()));
		int start = xml.indexOf("<construction");
		int end = xml.lastIndexOf("</construction>");
		return start < 0 || end < 0 ? xml : xml.substring(start, end);
	}

	/**
	 * Review N2 (section 5.3): the per-document generation. A second batch started on the
	 * document while one is open is refused, and its terminal state never closes the guard of
	 * the open batch.
	 */
	@Test
	void aSecondBatchOnTheSameDocumentIsRefusedAndNeverUnlocksIt() throws Exception {
		AppGeoCeDG app = live("A=(1,1)");
		State before = State.of(app);
		Map<String, Object> observed = new LinkedHashMap<>();
		RecordingUi ui = new RecordingUi();
		ui.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING && done == 2
					&& observed.isEmpty()) {
				GeoCeDGDxfBatchController second = new GeoCeDGDxfBatchController(app,
						GeoCeDGDxfBatchTestCorpus.read(app, List.of(P6), "S2"), constructions(),
						new RecordingUi(), GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
				second.start();
				observed.put("second", second.state() + "/" + second.cause());
				observed.put("lockedAfter", app.isDocumentLocked());
				ui.controller.requestCancel();
			}
		};
		GeoCeDGDxfBatchController controller = run(app, SMALL, "Q2", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals("REFUSED/BATCH_DOCUMENT_CHANGED", observed.get("second"));
		assertEquals(true, observed.get("lockedAfter"), "the open batch keeps the document locked");
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state());
		assertCompleteRestoration(before, State.of(app), controller);
	}

	private static KeyEvent key(AppGeoCeDG app) {
		JPanel source = new JPanel();
		return new KeyEvent(source, KeyEvent.KEY_PRESSED, System.currentTimeMillis(),
				KeyEvent.CTRL_DOWN_MASK, KeyEvent.VK_S, 's');
	}

	// ------------------------------------------------ estimate (DB-32)

	/** Estimate contents and re-acceptance during the confirmation; BT-55, BT-66. */
	@Test
	void aLaterEstimateAboveTheAcceptedBoundAsksAgain() throws Exception {
		AppGeoCeDG app = live();
		RecordingUi ui = new RecordingUi();
		GeoCeDGDxfBatchController controller = run(app, GeoCeDGDxfBatchTestCorpus.repeat(30, P6),
				"S", ui, new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void beforeCreate(int index) {
						// a confirmation far slower than estimated
						PreG9BR6PlusF3Fixtures.sleep(150);
					}
				}, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		assertTrue(ui.again.get() >= 1, "asked again during the confirmation: " + controller.log());
		DxfBatchEstimate first = ui.estimates.get(0);
		assertEquals(30, first.counts().admittedCount());
		assertEquals(30, first.counts().conversionCount());
		assertTrue(first.highSeconds() >= first.lowSeconds());
		assertFalse(first.isApproximationTimeUnpredictable());
	}

	/** References-only stays the existing import (BT-22, DB-4). */
	@Test
	void referencesOnlyModeIsTheExistingImport() throws Exception {
		AppGeoCeDG app = live();
		State before = State.of(app);
		GeoCeDGDxfReferenceImport flow = new GeoCeDGDxfReferenceImport(app);
		File dxf = File.createTempFile("i0-refs", ".dxf");
		dxf.deleteOnExit();
		java.nio.file.Files.writeString(dxf.toPath(), GeoCeDGDxfBatchTestCorpus.dxf(
				List.of(P6, P6), "O"), StandardCharsets.US_ASCII);
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			flow.setPorts(owner -> dxf, (owner, preview) -> preview.transform(),
					(owner, title, text, details) -> { }, owner -> { });
			flow.importFile(dxf);
		});
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		State after = State.of(app);
		assertEquals(2, app.getDxfReferenceSession().size());
		assertSame(null, flow.lastBatch());
		assertEquals(before.commands().size(), after.commands().size(), "no Undo step");
	}
}
