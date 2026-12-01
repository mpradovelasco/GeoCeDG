/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.GeoCeDGDxfBatchI0Test.SMALL;
import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.P6;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.SecondaryLoop;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.TransferHandler;

import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.batch.DxfBatchCause;
import org.geogebra.common.awt.GColor;
import org.geogebra.common.kernel.AutoColor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * Corrections of the independent review of the I0 -> I1 gate (2026-11-30), level D: every
 * failure once the guard is open reaches a terminal state (F2); the restoration decides by the
 * detached history, not by the interface state (F5, F6); freshness between slices, including a
 * construction change made while kernel Undo is off (BT-67, F4); a failure in each substep of
 * the restoration enters the last resort (BT-33); the companion and the publication survive a
 * failure right after the linearization point (F7); a refused Redo is reported outside the
 * Undo monitor (F8); the colour-index cases BT-64 (d), (e) and (f); the drop route of the
 * Graphics view and {@code exitFrame} under the central guard (F4, F9).
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class GeoCeDGDxfBatchGateTest {
	private static final long ONE_ENTITY = 1L;

	private static GeoCeDGDxfBatchController run(AppGeoCeDG app,
			List<GeoCeDGDxfBatchTestCorpus.Spec> specs, String prefix,
			GeoCeDGDxfBatchI0Test.RecordingUi ui, GeoCeDGDxfBatchTransaction.Faults faults)
			throws Exception {
		return GeoCeDGDxfBatchI0Test.run(app, specs, prefix, ui, faults, ONE_ENTITY);
	}

	private static GeoCeDGDxfBatchI0Test.RecordingUi cancelAt(int done) {
		GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
		ui.onShow = (state, created) -> {
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING && created == done) {
				ui.controller.requestCancel();
			}
		};
		return ui;
	}

	/** Gate review F2: an error once the guard is open, before and during the preparation. */
	@Test
	void anErrorOnceTheGuardIsOpenReachesARefusalAndReleasesEverything() throws Exception {
		for (String where : List.of("afterGuardOpened", "beforePrepare")) {
			AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)", "f(x)=x^2");
			GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
			GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
			GeoCeDGDxfBatchController controller = run(app, SMALL, "G" + where.length(), ui,
					new GeoCeDGDxfBatchTransaction.Faults() {
						@Override
						public void afterGuardOpened() {
							if ("afterGuardOpened".equals(where)) {
								throw new OutOfMemoryError("injected after the guard");
							}
						}

						@Override
						public void beforePrepare(int index) {
							if ("beforePrepare".equals(where) && index == 1) {
								throw new OutOfMemoryError("injected in the preparation");
							}
						}
					});
			assertEquals(GeoCeDGDxfBatchController.State.REFUSED, controller.state(), where);
			assertEquals(DxfBatchCause.BATCH_RESOURCE_EXHAUSTED, controller.cause(), where);
			assertTrue(ui.resultShown, where + ": result reported");
			if ("beforePrepare".equals(where)) {
				assertEquals("closed", ui.states.get(ui.states.size() - 1),
						where + ": progress closed");
			}
			GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
			assertEquals(List.of(), before.diff(after), where + ": " + controller.log());
			GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
		}
	}

	/**
	 * Gate review F5 and F6: once the history is detached, any error, also while the interface
	 * asks for a new acceptance, ends in the certified restoration (ROLLED_BACK), never in a
	 * refusal that would leave the history detached.
	 */
	@Test
	void anErrorWhileTheHistoryIsDetachedRollsBackCompletely() throws Exception {
		// an error between two slices
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		AtomicInteger calls = new AtomicInteger();
		GeoCeDGDxfBatchController between = run(app, SMALL, "H",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void betweenSlices() {
						if (calls.incrementAndGet() == 3) {
							throw new OutOfMemoryError("injected between slices");
						}
					}
				});
		assertEquals(GeoCeDGDxfBatchController.State.ROLLED_BACK, between.state());
		assertEquals(DxfBatchCause.BATCH_RESOURCE_EXHAUSTED, between.cause());
		GeoCeDGDxfBatchI0Test.assertCompleteRestoration(before,
				GeoCeDGDxfBatchI0Test.State.of(app), between);
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, GeoCeDGDxfBatchI0Test.State.of(app));

		// the new acceptance during the confirmation fails
		AppGeoCeDG second = GeoCeDGDxfBatchI0Test.live("B=(2,2)");
		GeoCeDGDxfBatchI0Test.State prior = GeoCeDGDxfBatchI0Test.State.of(second);
		GeoCeDGDxfBatchI0Test.RecordingUi failing = new GeoCeDGDxfBatchI0Test.RecordingUi();
		failing.failAgain = new IllegalStateException("injected acceptance failure");
		GeoCeDGDxfBatchController asked = run(second,
				GeoCeDGDxfBatchTestCorpus.repeat(30, P6), "J", failing,
				new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void beforeCreate(int index) {
						// a confirmation far slower than estimated: asked again
						PreG9BR6PlusF3Fixtures.sleep(150);
					}
				});
		assertEquals(GeoCeDGDxfBatchController.State.ROLLED_BACK, asked.state(),
				String.valueOf(asked.log()));
		assertEquals(DxfBatchCause.BATCH_INTERNAL_ERROR, asked.cause());
		GeoCeDGDxfBatchI0Test.assertCompleteRestoration(prior,
				GeoCeDGDxfBatchI0Test.State.of(second), asked);
	}

	/**
	 * BT-67 and gate review F4: a change between two slices of the history activity, of the
	 * store or of the construction (an object added while kernel Undo is off, which the history
	 * activity does not see) rolls back completely with BATCH_DOCUMENT_CHANGED; so does a change
	 * that keeps the object count, a rename (I1, gate review N5).
	 */
	@Test
	void aChangeBetweenSlicesRollsBackCompletely() throws Exception {
		for (String what : List.of("history", "store", "construction", "rename")) {
			AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
			if ("store".equals(what)) {
				// a document with references, so that the empty store is a different snapshot
				// (DxfReferenceStoreSnapshot.of(empty) is the shared EMPTY instance)
				run(app, List.of(P6), "KS", new GeoCeDGDxfBatchI0Test.RecordingUi(),
						GeoCeDGDxfBatchTransaction.Faults.NONE);
				PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			}
			GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
			AtomicInteger calls = new AtomicInteger();
			Map<String, Object> observed = new LinkedHashMap<>();
			GeoCeDGDxfBatchController controller = run(app, SMALL, "K" + what.length(),
					new GeoCeDGDxfBatchI0Test.RecordingUi(),
					new GeoCeDGDxfBatchTransaction.Faults() {
						@Override
						public void betweenSlices() {
							if (calls.incrementAndGet() != 3) {
								return;
							}
							GeoCeDGUndoManager undo = PreG9BR6PlusF3Fixtures.undo(app);
							long activity = undo.getHistoryActivity();
							switch (what) {
							case "history":
								undo.undo();
								break;
							case "store":
								DxfReferenceStoreSnapshot other = DxfReferenceStoreSnapshot.EMPTY;
								observed.put("distinct", other != app.getDxfReferenceSession()
										.snapshot());
								app.getDxfReferenceSession().install(other);
								break;
							case "rename":
								int objects = app.getKernel().getConstruction()
										.getGeoSetConstructionOrder().size();
								observed.put("undoActive", app.getKernel().isUndoActive());
								observed.put("renamed", app.getKernel().lookupLabel("A")
										.rename("Arenamed"));
								observed.put("countKept", objects == app.getKernel()
										.getConstruction().getGeoSetConstructionOrder().size());
								break;
							default:
								observed.put("undoActive", app.getKernel().isUndoActive());
								G9U1TestApp.eval(app, "Zforeign=(5,5)");
								break;
							}
							observed.put("activityChanged", undo.getHistoryActivity() != activity);
						}
					});
			assertEquals(GeoCeDGDxfBatchController.State.ROLLED_BACK, controller.state(),
					what + ": " + controller.log());
			assertEquals(DxfBatchCause.BATCH_DOCUMENT_CHANGED, controller.cause(), what);
			if ("store".equals(what)) {
				assertEquals(true, observed.get("distinct"), "a different store snapshot");
			}
			if ("construction".equals(what)) {
				// negative control: only the object count sees this change
				assertEquals(false, observed.get("undoActive"), "kernel Undo is off");
				assertEquals(false, observed.get("activityChanged"),
						"the history activity alone would miss it");
			}
			if ("rename".equals(what)) {
				// negative control: neither the history activity nor the object count sees it
				assertEquals(true, observed.get("renamed"), "renamed");
				assertEquals(false, observed.get("undoActive"), "kernel Undo is off");
				assertEquals(true, observed.get("countKept"), "the count is kept");
				assertEquals(false, observed.get("activityChanged"), "the activity is kept");
				assertTrue(String.valueOf(controller.detail()).contains("A renamed"),
						String.valueOf(controller.log()));
			}
			GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
			GeoCeDGDxfBatchI0Test.assertCompleteRestoration(before, after, controller);
			GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
		}
	}

	/**
	 * BT-33: a failure in each substep of the restoration (native load, closing baseline,
	 * re-attachment, store, session) enters the last resort; its verified copy is the prior
	 * document, and the batch ends ROLLED_BACK with BATCH_RESTORATION_FAILED.
	 */
	@Test
	void aFailureInEachRestorationSubstepEntersTheLastResort(@TempDir Path dir) throws Exception {
		for (String substep : List.of("load", "closingBaseline", "attach", "store", "session")) {
			AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)", "c=Circle(A,2)");
			final String prior = construction(app);
			PreG9BR6PlusF3RecoveryTest.Scripted isolation =
					new PreG9BR6PlusF3RecoveryTest.Scripted();
			File copy = dir.resolve(substep + "-copy.cedg").toFile();
			isolation.copyTargets.add(copy);
			isolation.exits.add(GeoCeDGInsertionIsolation.Exit.SAVE_COPY);
			isolation.exits.add(GeoCeDGInsertionIsolation.Exit.CLOSE);
			AtomicInteger closed = new AtomicInteger();
			PreG9BR6PlusF3Fixtures.onEdt(() -> {
				app.getInsertionIsolation().setPresentation(isolation);
				app.getInsertionIsolation().setCloser(closing -> closed.incrementAndGet());
			});
			GeoCeDGDxfBatchController controller = run(app, SMALL, "L" + substep.length(),
					cancelAt(2), new GeoCeDGDxfBatchTransaction.Faults() {
						@Override
						public void beforeRestorationStep(String step) {
							if (substep.equals(step)) {
								throw new IllegalStateException("injected failure in " + step);
							}
						}
					});
			assertEquals(GeoCeDGDxfBatchController.State.ROLLED_BACK, controller.state(), substep);
			assertEquals(DxfBatchCause.BATCH_RESTORATION_FAILED, controller.cause(), substep);
			assertTrue(isolation.choices >= 2, substep + ": the isolation was entered");
			assertTrue(copy.isFile(), substep + ": verified copy written");
			assertEquals(1, closed.get(), substep + ": closed through the isolation exit");
			AppGeoCeDG reopened = PreG9BR6PlusF3Fixtures.onEdt(() -> {
				AppGeoCeDG other = G9U1TestApp.create();
				assertTrue(other.loadFile(copy, false));
				return other;
			});
			assertEquals(prior, construction(reopened),
					substep + ": the copy is the prior document");
			assertFalse(app.isInsertionIsolated(), substep + ": isolation ended");
			assertFalse(GeoCeDGDxfBatchGuard.isOpen(app), substep + ": guard closed");
			assertTrue(app.getKernel().isUndoActive(), substep + ": Undo resumed");
		}
	}

	/**
	 * Follow-up of the second review, R1: a failure of the presentation when RESTORING is
	 * shown never stops the restoration: the batch still ends with the certified restoration
	 * (here CANCELLED, the complete prior state), never with the guard released over an
	 * unrestored document.
	 */
	@Test
	void aFailureShowingTheRestorationStillRestores() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
		AtomicInteger thrown = new AtomicInteger();
		ui.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING && done == 2) {
				ui.controller.requestCancel();
			}
			if (state == GeoCeDGDxfBatchController.State.RESTORING
					&& thrown.getAndIncrement() == 0) {
				throw new OutOfMemoryError("injected while showing the restoration");
			}
		};
		GeoCeDGDxfBatchController controller = run(app, SMALL, "RS", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE);
		assertEquals(1, thrown.get(), "the presentation failed once");
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state(),
				String.valueOf(controller.log()));
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchI0Test.assertCompleteRestoration(before, after, controller);
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
	}

	/**
	 * Second review of the gate, N2: an error while the last resort is entered (here the
	 * isolation's presentation fails with a resource error) never ends the batch as a refusal
	 * that would declare the document unchanged: ROLLED_BACK with BATCH_RESTORATION_FAILED.
	 */
	@Test
	void anErrorEnteringTheLastResortIsNeverReportedAsUnchanged() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		PreG9BR6PlusF3RecoveryTest.Scripted isolation = new PreG9BR6PlusF3RecoveryTest.Scripted();
		isolation.probe = () -> {
			throw new OutOfMemoryError("injected while entering the last resort");
		};
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			app.getInsertionIsolation().setPresentation(isolation);
			app.getInsertionIsolation().setCloser(closing -> {
			});
		});
		GeoCeDGDxfBatchController controller = run(app, SMALL, "LR", cancelAt(2),
				new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void beforeRestorationStep(String step) {
						if ("session".equals(step)) {
							throw new IllegalStateException("injected session failure");
						}
					}
				});
		assertEquals(GeoCeDGDxfBatchController.State.ROLLED_BACK, controller.state(),
				String.valueOf(controller.log()));
		assertEquals(DxfBatchCause.BATCH_RESTORATION_FAILED, controller.cause());
		assertFalse(GeoCeDGDxfBatchGuard.isOpen(app), "guard closed");
	}

	/**
	 * Gate review F7: an error right after the linearization point (companion registered,
	 * before the cleanup) still reaches COMPLETED with its cause: the store holds the batch's
	 * references, the companion is registered, no temporary Undo file is left, and one Undo
	 * reverts constructions and references together.
	 */
	@Test
	void anErrorRightAfterTheLinearizationPointKeepsTheBatchCoherent() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchController controller = run(app, SMALL, "M",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void afterSplice() {
						throw new OutOfMemoryError("injected after the splice");
					}
				});
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		assertEquals(DxfBatchCause.BATCH_RESOURCE_EXHAUSTED, controller.cause());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		assertEquals(SMALL.size(), app.getDxfReferenceSession().size(), "references published");
		assertEquals(1, after.fields().get("companions"), "companion registered");
		assertEquals(before.commandCount() + 1, after.commandCount(), "one Undo step");
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().undo());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		GeoCeDGDxfBatchI0Test.State undone = GeoCeDGDxfBatchI0Test.State.of(app);
		assertEquals(before.fields().get("constructionXml"),
				undone.fields().get("constructionXml"));
		assertEquals(0, app.getDxfReferenceSession().size(), "Undo removes the references");
	}

	/**
	 * Gate review F8: a Redo refused by the companion (an id of the batch already live) changes
	 * nothing, not even the history activity, and its notice is shown after the Undo manager's
	 * monitor is released.
	 */
	@Test
	void aRefusedRedoChangesNothingAndIsReportedOutsideTheUndoMonitor() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
		GeoCeDGDxfBatchController controller = run(app, SMALL, "N", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		List<DxfStoredReference> batch = new ArrayList<>(app.getDxfReferenceSession().snapshot()
				.references());
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().undo());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		// an id the batch retained for its Redo becomes live again
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getDxfReferenceSession()
				.install(DxfReferenceStoreSnapshot.of(batch)));
		GeoCeDGUndoManager undo = PreG9BR6PlusF3Fixtures.undo(app);
		int cursor = undo.getCursor();
		long activity = undo.getHistoryActivity();
		int duringRedo = PreG9BR6PlusF3Fixtures.onEdt(() -> {
			app.getKernel().redo();
			return ui.notices.size();
		});
		PreG9BR6PlusF3Fixtures.onEdt(() -> { });
		assertEquals(0, duringRedo, "no notice under the Undo monitor");
		assertEquals(1, ui.notices.size(), "the refusal is reported: " + ui.notices);
		assertEquals(cursor, undo.getCursor(), "cursor unchanged");
		assertEquals(activity, undo.getHistoryActivity(), "history activity unchanged");
	}

	/**
	 * BT-64 (d): a second document consumes colours between two slices, then the batch is
	 * cancelled; the next colour reflects those consumptions, while the restoration's own
	 * consumption is compensated. Negative regression: the value captured at E_begin would
	 * erase them.
	 */
	@Test
	void aSecondDocumentConsumingColoursBetweenSlicesKeepsItsConsumption() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("f(x)=x^2", "A=(1,1)");
		AppGeoCeDG second = PreG9BR6PlusF3Fixtures.onEdt(() -> G9U1TestApp.create());
		String atStart = GeoCeDGDxfBatchI0Test.nextColours();
		AtomicReference<String> afterSecond = new AtomicReference<>();
		AtomicInteger calls = new AtomicInteger();
		GeoCeDGDxfBatchI0Test.RecordingUi ui = cancelAt(3);
		GeoCeDGDxfBatchController controller = run(app, SMALL, "P", ui,
				new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void betweenSlices() {
						if (calls.incrementAndGet() == 2) {
							G9U1TestApp.eval(second, "g(x)=x+1");
							G9U1TestApp.eval(second, "h(x)=x+2");
							G9U1TestApp.eval(second, "k(x)=x+3");
							afterSecond.set(GeoCeDGDxfBatchI0Test.nextColours());
						}
					}
				});
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state());
		assertNotNull(afterSecond.get());
		assertNotEquals(atStart, afterSecond.get(), "the second document consumed colours");
		for (GeoCeDGDxfBatchColorIsolation.Outcome outcome : controller.transaction()
				.colourOutcomes()) {
			assertTrue(outcome.compensated(), "restoration consumption compensated: " + outcome);
		}
		assertEquals(afterSecond.get(), GeoCeDGDxfBatchI0Test.nextColours(),
				"the k consumptions of the second document are kept");
	}

	/**
	 * BT-64 (e): the dispatch detector of the colour isolation sees both kinds of nested
	 * dispatch during a load (a secondary loop that only runs tasks, and a modal dialog); then
	 * nothing is compensated and the residual is reported. Control: a load that dispatches
	 * nothing is compensated exactly.
	 */
	@Test
	void theNestedDispatchDetectorSeesBothKinds() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live();
		AutoColor scheme = AutoColor.values()[0];
		List<GeoCeDGDxfBatchColorIsolation.Outcome> outcomes = new CopyOnWriteArrayList<>();
		String before = GeoCeDGDxfBatchI0Test.nextColours();
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			GeoCeDGDxfBatchColorIsolation.run(app, () -> {
				scheme.getNext(true);
				scheme.getNext(true);
			}, outcomes::add);
			return null;
		});
		// the compensation walks forward around the cycle back to the colour that was next
		assertTrue(outcomes.get(0).compensated(), "control: " + outcomes.get(0));
		assertTrue(outcomes.get(0).advanced() > 0, "control: " + outcomes.get(0));
		assertEquals(before, GeoCeDGDxfBatchI0Test.nextColours(), "control compensated exactly");
		// a secondary loop that only runs a task
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			GeoCeDGDxfBatchColorIsolation.run(app, () -> {
				scheme.getNext(true);
				SecondaryLoop loop = Toolkit.getDefaultToolkit().getSystemEventQueue()
						.createSecondaryLoop();
				SwingUtilities.invokeLater(loop::exit);
				loop.enter();
			}, outcomes::add);
			return null;
		});
		assertFalse(outcomes.get(1).compensated(), "secondary loop seen: " + outcomes.get(1));
		assertTrue(String.valueOf(outcomes.get(1).residual()).contains("dispatched"));
		// a modal dialog closed by a timer
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			GeoCeDGDxfBatchColorIsolation.run(app, () -> {
				scheme.getNext(true);
				JDialog dialog = new JDialog((java.awt.Frame) null, true);
				Timer close = new Timer(50, event -> dialog.dispose());
				close.setRepeats(false);
				close.start();
				dialog.setVisible(true);
			}, outcomes::add);
			return null;
		});
		assertFalse(outcomes.get(2).compensated(), "modal dialog seen: " + outcomes.get(2));
		assertTrue(String.valueOf(outcomes.get(2).residual()).contains("dispatched"));
		assertEquals(System.identityHashCode(Toolkit.getDefaultToolkit().getSystemEventQueue()),
				PreG9BR6PlusF3Fixtures.onEdt(() -> System.identityHashCode(
						Toolkit.getDefaultToolkit().getSystemEventQueue())),
				"the original event queue is back (G6)");
	}

	/**
	 * BT-64 (f): «Save verified copy» in the last-resort isolation is a user action whose
	 * inherited colour consumption is classified (debt O-23), not compensated: the index
	 * advances once per automatic-colour object of the prior document read by that action,
	 * while the batch's own loads are compensated.
	 */
	@Test
	void theVerifiedCopyOfTheLastResortHasTheInheritedColourConsumption(@TempDir Path dir)
			throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("f(x)=x^2", "g(x)=x+1", "A=(1,1)");
		PreG9BR6PlusF3RecoveryTest.Scripted isolation = new PreG9BR6PlusF3RecoveryTest.Scripted();
		File copy = dir.resolve("colour-copy.cedg").toFile();
		isolation.copyTargets.add(copy);
		isolation.exits.add(GeoCeDGInsertionIsolation.Exit.SAVE_COPY);
		isolation.exits.add(GeoCeDGInsertionIsolation.Exit.CLOSE);
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			app.getInsertionIsolation().setPresentation(isolation);
			app.getInsertionIsolation().setCloser(closing -> {
			});
		});
		Map<AutoColor, GColor> before = peek();
		GeoCeDGDxfBatchController controller = run(app, SMALL, "Q", cancelAt(2),
				new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void beforeRestorationStep(String step) {
						if ("session".equals(step)) {
							throw new IllegalStateException("injected session failure");
						}
					}
				});
		assertEquals(DxfBatchCause.BATCH_RESTORATION_FAILED, controller.cause());
		assertTrue(copy.isFile());
		for (GeoCeDGDxfBatchColorIsolation.Outcome outcome : controller.transaction()
				.colourOutcomes()) {
			assertTrue(outcome.compensated(), "the batch's own load compensated: " + outcome);
		}
		Map<AutoColor, Integer> advance = advanceSince(before);
		int total = advance.values().stream().mapToInt(Integer::intValue).sum();
		System.out.println("BT-64f colour advance of the last resort: " + advance);
		// observed: one step per automatic-colour object of the prior document (f and g), the
		// inherited consumption of reading the verified copy, classified as debt O-23
		assertEquals(2, total, "inherited consumption, one per automatic-colour object of the "
				+ "prior document: " + advance);
	}

	/**
	 * Gate review F4: the drop route of the Graphics view consults the central guard. Without a
	 * batch the inherited route accepts the flavour (negative control: the route is live; the
	 * complete text drop, which needs the frame's drop listener, runs at level W in
	 * {@code GeoCeDGDxfBatchRoutesWindowTest}); while a batch is open nothing is accepted and
	 * the document does not change.
	 */
	@Test
	void theDropRouteOfTheGraphicsViewIsRefusedWhileTheBatchIsOpen() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		JComponent panel = app.getEuclidianView1().getJPanel();
		TransferHandler handler = panel.getTransferHandler();
		assertTrue(handler instanceof GeoCeDGEuclidianViewTransferHandler, String.valueOf(handler));
		assertTrue(PreG9BR6PlusF3Fixtures.onEdt(() -> handler.canImport(panel,
				new java.awt.datatransfer.DataFlavor[] {
						java.awt.datatransfer.DataFlavor.stringFlavor})),
				"negative control: the route accepts a text outside a batch");
		final GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		List<String> messages = new CopyOnWriteArrayList<>();
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.setInsertionMessageSink(messages::add));
		Map<String, Object> observed = new LinkedHashMap<>();
		GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
		ui.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING && done == 2
					&& observed.isEmpty()) {
				observed.put("canImport", handler.canImport(panel,
						new java.awt.datatransfer.DataFlavor[] {
								java.awt.datatransfer.DataFlavor.stringFlavor}));
				observed.put("importData", handler.importData(panel,
						new StringSelection("during the batch")));
				// exitFrame of the document is refused too (gate review F9)
				app.exitFrame();
				observed.put("guardAfterExitFrame", GeoCeDGDxfBatchGuard.isOpen(app));
				ui.controller.requestCancel();
			}
		};
		GeoCeDGDxfBatchController controller = run(app, SMALL, "R", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE);
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state());
		assertEquals(false, observed.get("canImport"));
		assertEquals(false, observed.get("importData"));
		assertEquals(true, observed.get("guardAfterExitFrame"), "exitFrame refused");
		assertTrue(messages.size() >= 2, "visible reasons: " + messages);
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchI0Test.assertCompleteRestoration(before, after, controller);
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
	}

	// ------------------------------------------------ helpers

	private static String construction(AppGeoCeDG app) throws Exception {
		String xml = PreG9BR6PlusF3Fixtures.onEdt(
				() -> GeoCeDGDocumentInsertion.Certificate.normalize(app.getXML()));
		int start = xml.indexOf("<construction");
		int end = xml.lastIndexOf("</construction>");
		return start < 0 || end < 0 ? xml : xml.substring(start, end);
	}

	private static Map<AutoColor, GColor> peek() {
		Map<AutoColor, GColor> next = new EnumMap<>(AutoColor.class);
		for (AutoColor scheme : AutoColor.values()) {
			next.put(scheme, scheme.getNext(false));
		}
		return next;
	}

	/**
	 * Steps of each scheme since the given next colours (walks one full cycle, which leaves
	 * the index where it was; the colours of a scheme are pairwise distinct).
	 */
	private static Map<AutoColor, Integer> advanceSince(Map<AutoColor, GColor> before) {
		Map<AutoColor, Integer> out = new EnumMap<>(AutoColor.class);
		for (AutoColor scheme : AutoColor.values()) {
			GColor start = scheme.getNext(false);
			List<GColor> cycle = new ArrayList<>();
			do {
				cycle.add(scheme.getNext(true));
			} while (!scheme.getNext(false).equals(start) && cycle.size() < 64);
			int index = cycle.indexOf(before.get(scheme));
			assertTrue(index >= 0, "colour of " + scheme + " in its cycle");
			out.put(scheme, (cycle.size() - index) % cycle.size());
		}
		return out;
	}
}
