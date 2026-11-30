/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.GeoCeDGDxfBatchI0Test.SMALL;
import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.NA200;
import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.P6;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.geocedg.common.export.DxfReferenceResolver;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStorePolicy;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.batch.DxfBatchEntity;
import org.geocedg.common.importer.dxf.batch.DxfBatchOutcome;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geogebra.common.main.undo.UndoCommand;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * PRE-G9B-MAINT-A-DXF-BATCH I1 (contract {@code cedg-dxf-batch-import/v1} sections 7, 12.6 and
 * 13), level D: history, identities, saved state and persistence of a batch — the cases the
 * coverage audit of I1 found partial or absent: BT-13 (two Undo/Redo cycles), BT-14 (a Redo
 * refused by the store budget), BT-15 (edits outside Undo between the batch and its Undo),
 * BT-16 (save and reopen after Undo and after a rollback), BT-18 (prior objects after Undo,
 * Redo and rollback), BT-20 (saved flag), BT-29 (determinism), BT-30 (semantic separation),
 * BT-37 (release of the companion), BT-38 (a batch without constructions) and BT-57
 * (non-trivial histories).
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class GeoCeDGDxfBatchI1HistoryTest {
	private static final long ONE_ENTITY = 1L;

	/**
	 * BT-57: a prefix of several states, two Redo states and the cursor in the middle. A
	 * rollback keeps commands (by identity), cursor and Redo states; a confirmation keeps the
	 * prefix and its objects, removes the Redo states and appends one step.
	 */
	@Test
	void nonTrivialHistoriesAreKeptByARollbackAndSplicedByAConfirmation() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live();
		for (int i = 0; i < 5; i++) {
			act(app, "H_" + i + "=(" + i + "," + i + ")");
		}
		undo(app);
		undo(app);
		GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		// the cursor is the iterator position: the commands before it are the prefix
		int cursor = (Integer) before.fields().get("cursor");
		assertTrue(cursor < before.commandCount(), "Redo states exist");
		GeoCeDGDxfBatchI0Test.RecordingUi cancel = cancelAtConfirmation();
		GeoCeDGDxfBatchController rolled = GeoCeDGDxfBatchI0Test.run(app, SMALL, "HR", cancel,
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, rolled.state());
		GeoCeDGDxfBatchI0Test.assertCompleteRestoration(before,
				GeoCeDGDxfBatchI0Test.State.of(app), rolled);
		GeoCeDGDxfBatchController done = GeoCeDGDxfBatchI0Test.run(app, List.of(P6), "HC",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), GeoCeDGDxfBatchTransaction.Faults.NONE,
				ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, done.state());
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		assertEquals(cursor + 1, after.commandCount(), "prefix + the batch; Redo removed");
		assertEquals(cursor + 1, after.fields().get("cursor"));
		for (int i = 0; i < cursor; i++) {
			assertSame(before.commands().get(i), after.commands().get(i), "prefix command " + i);
		}
		for (int i = 0; i < 5; i++) {
			// the initial state, then one state per H_i
			boolean kept = i < cursor - 1;
			assertEquals(kept, app.getKernel().lookupLabel("H_" + i) != null, "H_" + i);
		}
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
	}

	/** BT-57: a full history of 100 states prunes the oldest when the batch is spliced. */
	@Test
	void aFullHistoryPrunesTheOldestStateAtTheSplice() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live();
		GeoCeDGUndoManager undo = PreG9BR6PlusF3Fixtures.undo(app);
		for (int i = 0; undo.getCommands().size() < 100 && i < 150; i++) {
			act(app, "F_" + i + "=(" + i + ",0)");
		}
		List<UndoCommand> full = undo.getCommands();
		assertEquals(100, full.size());
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app, List.of(P6), "FH",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), GeoCeDGDxfBatchTransaction.Faults.NONE,
				ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		List<UndoCommand> spliced = undo.getCommands();
		assertEquals(100, spliced.size(), "pruned at 100");
		assertFalse(spliced.contains(full.get(0)), "the oldest state pruned");
		assertSame(full.get(1), spliced.get(0));
		assertSame(full.get(99), spliced.get(98));
		assertEquals(100, undo.getCursor(), "the batch is the current state");
	}

	/**
	 * BT-37: the companion of the batch is released when its Redo is pruned by a later
	 * action; its ids stop being reserved.
	 */
	@Test
	void theCompanionIsReleasedWhenItsRedoIsPruned() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live();
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app, List.of(P6, P6),
				"CR", new GeoCeDGDxfBatchI0Test.RecordingUi(),
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		GeoCeDGUndoManager undo = PreG9BR6PlusF3Fixtures.undo(app);
		Set<String> batchIds = Set.copyOf(GeoCeDGDxfBatchI0Test.ids(app));
		assertEquals(1, undo.companionCount());
		undo(app);
		Set<String> retained = new java.util.HashSet<>();
		for (DxfReferenceId id : PreG9BR6PlusF3Fixtures.onEdt(undo::retainedReferenceIds)) {
			retained.add(id.hex());
		}
		assertEquals(batchIds, retained, "retained for Redo while the Redo exists");
		act(app, "Later=(1,2)");
		assertEquals(0, undo.companionCount(), "released with the pruned Redo");
		assertTrue(PreG9BR6PlusF3Fixtures.onEdt(undo::retainedReferenceIds).isEmpty(),
				"its ids are no longer reserved");
	}

	/**
	 * BT-38: a batch whose entities all stay references creates one Undo step that only
	 * removes the batch's references; Redo restores the same ids.
	 */
	@Test
	void aBatchWithoutConstructionsIsOneStepOfReferencesOnly() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app,
				List.of(NA200, NA200), "NC", new GeoCeDGDxfBatchI0Test.RecordingUi(),
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state(),
				String.valueOf(controller.detail()));
		for (DxfBatchEntity entity : controller.entities()) {
			assertEquals(DxfBatchOutcome.KEPT_NOT_CONVERTIBLE, entity.outcome());
		}
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		assertEquals(before.fields().get("constructionXml"), after.fields().get("constructionXml"));
		assertEquals(before.commandCount() + 1, after.commandCount(), "one Undo step");
		List<String> ids = GeoCeDGDxfBatchI0Test.ids(app);
		assertEquals(2, ids.size());
		undo(app);
		assertEquals(0, app.getDxfReferenceSession().size());
		assertEquals(before.fields().get("constructionXml"),
				GeoCeDGDxfBatchI0Test.State.of(app).fields().get("constructionXml"));
		redo(app);
		assertEquals(ids, GeoCeDGDxfBatchI0Test.ids(app), "the same ids");
	}

	/**
	 * BT-20: confirming, Undo and Redo leave the document modified, from a saved and from a
	 * modified document; Undo never restores "saved".
	 */
	@Test
	void confirmUndoAndRedoLeaveTheDocumentModified() throws Exception {
		for (boolean startSaved : new boolean[] {true, false}) {
			AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
			if (!startSaved) {
				PreG9BR6PlusF3Fixtures.onEdt(app::setUnsaved);
			}
			assertEquals(startSaved, app.isSaved());
			GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app,
					List.of(P6), "SF" + startSaved, new GeoCeDGDxfBatchI0Test.RecordingUi(),
					GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
			assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
			assertFalse(app.isSaved(), "confirmed: modified (" + startSaved + ")");
			undo(app);
			assertFalse(app.isSaved(), "Undo: modified (" + startSaved + ")");
			redo(app);
			assertFalse(app.isSaved(), "Redo: modified (" + startSaved + ")");
		}
	}

	/**
	 * BT-15: a reference of the batch renamed and another removed (store edits outside Undo)
	 * between the batch and its Undo: the Undo removes the batch references present, the Redo
	 * reinserts them with their changes, and the removed one does not come back.
	 */
	@Test
	void editsOutsideUndoBetweenTheBatchAndItsUndoAreKept() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live();
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app,
				List.of(P6, P6, P6), "EO", new GeoCeDGDxfBatchI0Test.RecordingUi(),
				GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		List<DxfStoredReference> entries = app.getDxfReferenceSession().entries();
		DxfReferenceId renamed = entries.get(0).id();
		DxfReferenceId removed = entries.get(1).id();
		DxfReferenceId untouched = entries.get(2).id();
		assertNull(PreG9BR6PlusF3Fixtures.onEdt(
				() -> GeoCeDGDxfReferenceImport.rename(app, renamed, "Renamed")));
		assertTrue(PreG9BR6PlusF3Fixtures.onEdt(
				() -> app.getDxfReferenceSession().remove(removed)));
		undo(app);
		assertEquals(0, app.getDxfReferenceSession().size(), "the batch references removed");
		redo(app);
		List<String> back = GeoCeDGDxfBatchI0Test.ids(app);
		assertEquals(List.of(renamed.hex(), untouched.hex()), back,
				"reinserted with their changes; the removed one does not come back");
		assertTrue(GeoCeDGDxfReferenceText.displayName(app.getDxfReferenceSession().entries()
				.get(0)).contains("Renamed"));
	}

	/**
	 * BT-14: a Redo that would exceed the store budget is refused atomically with its cause;
	 * construction, store and history are unchanged.
	 */
	@Test
	void aRedoAboveTheStoreBudgetIsRefusedWithNothingChanged() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live();
		GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app, List.of(P6, P6),
				"RB", ui, GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		undo(app);
		AppConfigGeoCeDG config = (AppConfigGeoCeDG) app.getConfig();
		DxfReferenceStorePolicy previous = config.getReferenceStorePolicy();
		config.setReferenceStorePolicy(DxfReferenceStorePolicy.of(1, previous.maxValues()));
		try {
			GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
			PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().redo());
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			PreG9BR6PlusF3Fixtures.onEdt(() -> {
			});
			GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
			assertEquals(List.of(), before.diff(after), "nothing changed");
			assertEquals(1, ui.notices.size(), ui.notices.toString());
			assertTrue(ui.notices.get(0).contains("store budget"), ui.notices.get(0));
		} finally {
			config.setReferenceStorePolicy(previous);
		}
	}

	/**
	 * BT-13, BT-18: two Undo/Redo cycles give the same construction and ids each time; the
	 * prior objects stay intact (XML per object) after the batch, Undo, Redo and a rollback.
	 */
	@Test
	void twoCyclesKeepIdentitiesAndThePriorObjects() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("P_1=(3,4)", "K_1={1,2,3}",
				"b_1=Circle((0,0),2)");
		Map<String, String> prior = PreG9BR6PlusF3Fixtures.onEdt(() -> Map.of(
				"P_1", G9U1TestApp.lookup(app, "P_1").getXML(),
				"K_1", G9U1TestApp.lookup(app, "K_1").getXML(),
				"b_1", G9U1TestApp.lookup(app, "b_1").getXML()));
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app, SMALL, "TC",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), GeoCeDGDxfBatchTransaction.Faults.NONE,
				ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		assertPrior(app, prior, "batch");
		String committed = (String) GeoCeDGDxfBatchI0Test.State.of(app).fields()
				.get("constructionXml");
		List<String> ids = GeoCeDGDxfBatchI0Test.ids(app);
		for (int cycle = 1; cycle <= 2; cycle++) {
			undo(app);
			assertPrior(app, prior, "Undo " + cycle);
			redo(app);
			assertPrior(app, prior, "Redo " + cycle);
			assertEquals(committed, GeoCeDGDxfBatchI0Test.State.of(app).fields()
					.get("constructionXml"), "cycle " + cycle);
			assertEquals(ids, GeoCeDGDxfBatchI0Test.ids(app), "cycle " + cycle);
		}
		GeoCeDGDxfBatchController rolled = GeoCeDGDxfBatchI0Test.run(app, SMALL, "TR",
				cancelAtConfirmation(), GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, rolled.state());
		assertPrior(app, prior, "rollback");
	}

	/**
	 * BT-29: two equal batches into two empty documents give identical data, blocks (except
	 * the reference id) and results.
	 */
	@Test
	void twoEqualBatchesAreDeterministic() throws Exception {
		List<List<String>> runs = new ArrayList<>();
		for (int i = 0; i < 2; i++) {
			AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live();
			GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app, SMALL, "DT",
					new GeoCeDGDxfBatchI0Test.RecordingUi(),
					GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
			assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
			List<String> run = new ArrayList<>();
			for (DxfBatchEntity entity : controller.entities()) {
				StringBuilder line = new StringBuilder().append(entity.outcome()).append(' ')
						.append(entity.cause()).append(' ').append(entity.definitionDigest())
						.append(' ').append(Double.doubleToRawLongBits(entity.tolerance()));
				if (entity.fit() != null) {
					line.append(' ').append(Double.doubleToRawLongBits(entity.fit().residualMax()))
							.append(' ').append(entity.fit().controlPoints());
				}
				if (entity.block() != null) {
					for (Map.Entry<String, String> field : entity.block()) {
						if (!field.getKey().toLowerCase(java.util.Locale.ROOT)
								.contains("referenceid")) {
							line.append(' ').append(field.getKey()).append('=')
									.append(field.getValue());
						}
					}
				}
				run.add(line.toString());
			}
			runs.add(run);
		}
		assertEquals(runs.get(0), runs.get(1));
	}

	/**
	 * BT-30 (RX-7): after the batch, Undo and Redo no reference is a construction object and
	 * the export resolver finds no orphan construction.
	 */
	@Test
	void referencesStaySeparateFromTheConstruction() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live();
		int objects = (Integer) GeoCeDGDxfBatchI0Test.State.of(app).fields().get("geos");
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app, SMALL, "SP",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), GeoCeDGDxfBatchTransaction.Faults.NONE,
				ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		int created = 0;
		for (DxfBatchEntity entity : controller.entities()) {
			created += entity.isConstructible() && entity.curveLabel() != null
					? entity.objectCount() : 0;
		}
		assertSeparate(app, objects + created, "batch");
		undo(app);
		assertSeparate(app, objects, "Undo");
		redo(app);
		assertSeparate(app, objects + created, "Redo");
	}

	/**
	 * BT-16: save and reopen after the Undo of a batch and after a rollback give the prior
	 * document; a Save As of the confirmed batch reopens with its references and curves.
	 */
	@Test
	void saveAndReopenAfterUndoRollbackAndSaveAs(@TempDir Path dir) throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		String prior = construction(app);
		GeoCeDGDxfBatchController rolled = GeoCeDGDxfBatchI0Test.run(app, SMALL, "SR",
				cancelAtConfirmation(), GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, rolled.state());
		AppGeoCeDG afterRollback = reopen(PreG9BR6PlusF3Fixtures.onEdt(
				() -> PreG9BR6PlusF3Fixtures.save(app, dir, "rolled")));
		assertEquals(prior, construction(afterRollback));
		assertEquals(0, afterRollback.getDxfReferenceSession().size());
		GeoCeDGDxfBatchController done = GeoCeDGDxfBatchI0Test.run(app, SMALL, "SA",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), GeoCeDGDxfBatchTransaction.Faults.NONE,
				ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, done.state());
		String committed = construction(app);
		List<String> ids = GeoCeDGDxfBatchI0Test.ids(app);
		AppGeoCeDG savedAs = reopen(PreG9BR6PlusF3Fixtures.onEdt(
				() -> PreG9BR6PlusF3Fixtures.save(app, dir, "saved-as")));
		assertEquals(committed, construction(savedAs));
		assertEquals(ids, GeoCeDGDxfBatchI0Test.ids(savedAs));
		undo(app);
		AppGeoCeDG afterUndo = reopen(PreG9BR6PlusF3Fixtures.onEdt(
				() -> PreG9BR6PlusF3Fixtures.save(app, dir, "undone")));
		assertEquals(prior, construction(afterUndo));
		assertEquals(0, afterUndo.getDxfReferenceSession().size());
	}

	// ------------------------------------------------ helpers

	private static GeoCeDGDxfBatchI0Test.RecordingUi cancelAtConfirmation() {
		GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
		ui.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING && done >= 2) {
				ui.controller.requestCancel();
			}
		};
		return ui;
	}

	private static void act(AppGeoCeDG app, String command) throws Exception {
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			G9U1TestApp.eval(app, command);
			app.storeUndoInfo();
		});
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
	}

	private static void undo(AppGeoCeDG app) throws Exception {
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().undo());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
	}

	private static void redo(AppGeoCeDG app) throws Exception {
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().redo());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
	}

	private static void assertPrior(AppGeoCeDG app, Map<String, String> prior, String when)
			throws Exception {
		for (Map.Entry<String, String> entry : prior.entrySet()) {
			assertEquals(entry.getValue(), PreG9BR6PlusF3Fixtures.onEdt(
					() -> G9U1TestApp.lookup(app, entry.getKey()).getXML()),
					entry.getKey() + " after " + when);
		}
	}

	private static void assertSeparate(AppGeoCeDG app, int objects, String when)
			throws Exception {
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			assertEquals(objects, app.getKernel().getConstruction().getGeoSetConstructionOrder()
					.size(), "no construction object for a reference (" + when + ")");
			for (DxfStoredReference stored : app.getDxfReferenceSession().entries()) {
				assertNull(app.getKernel().lookupLabel(stored.id().hex()), when);
			}
			assertTrue(DxfReferenceResolver.resolve(app.getDxfReferenceSession().snapshot(),
					DxfReferenceResolver.observe(app.getKernel().getConstruction()), null)
					.getOrphans().isEmpty(), "orphans=0 (" + when + ")");
			return null;
		});
	}

	private static String construction(AppGeoCeDG app) throws Exception {
		return PreG9BR6PlusF3Fixtures.onEdt(() -> GeoCeDGDocumentInsertion.Certificate
				.normalize(app.getKernel().getConstruction().getCurrentUndoXML(false)
						.toString()));
	}

	private static AppGeoCeDG reopen(File file) throws Exception {
		return PreG9BR6PlusF3Fixtures.onEdt(() -> {
			AppGeoCeDG other = G9U1TestApp.create();
			assertTrue(other.loadFile(file, false));
			return other;
		});
	}
}
