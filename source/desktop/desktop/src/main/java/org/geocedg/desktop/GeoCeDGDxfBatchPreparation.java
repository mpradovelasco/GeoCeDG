/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;

import javax.swing.Timer;

import org.geocedg.common.importer.dxf.approximation.DxfConversionSessionReport;
import org.geocedg.common.importer.dxf.approximation.DxfReferenceConversionService;
import org.geocedg.common.importer.dxf.batch.DxfBatchEntity;
import org.geocedg.common.importer.dxf.batch.DxfBatchOutcome;
import org.geogebra.common.main.undo.UndoCommand;
import org.geogebra.common.util.debug.Log;
import org.geogebra.desktop.gui.app.GeoGebraFrame;

/**
 * Step 4 of {@code cedg-dxf-batch-import/v1} (section 12.3): every constructible entity is
 * created atomically by route R2, with its provenance block and the persistence self-check, in
 * an auxiliary host that is never the active document, a hidden helper of the Insert File
 * pattern ({@link AppGeoCeDG#newInsertionHelper}, {@link AppGeoCeDG#releaseInsertionHelper},
 * rules H-1 to H-3), created, used and released on the event thread in time-bounded slices.
 * The output per entity is pure data (definition digest and block); the helper's labels and
 * identities are discarded. A per-entity failure removes only that entity's objects and keeps
 * the reference (section 11.1).
 */
final class GeoCeDGDxfBatchPreparation {

	private final AppGeoCeDG app;
	private final List<DxfBatchEntity> entities;
	private final IntConsumer beforePrepare;
	private final DxfReferenceConversionService.CreationHook creationHook;
	private AppGeoCeDG helper;
	private DxfReferenceConversionService service;
	private int next;
	private static final int UNDO_RETRY_MS = 50;
	private static final int UNDO_RETRIES = 200;
	private static final long UNDO_WAIT_NANOS = 2_000_000_000L;

	/**
	 * @param app live document (owner of the helper)
	 * @param entities constructible entities, in file order
	 * @param beforePrepare fault seam of the tests, called with each entity index
	 * @param creationHook fault seam of the tests in the service of the auxiliary host
	 *            ({@link DxfReferenceConversionService.CreationHook#NONE} in production)
	 */
	GeoCeDGDxfBatchPreparation(AppGeoCeDG app, List<DxfBatchEntity> entities,
			IntConsumer beforePrepare, DxfReferenceConversionService.CreationHook creationHook) {
		this.app = Objects.requireNonNull(app, "app");
		this.entities = List.copyOf(entities);
		this.beforePrepare = Objects.requireNonNull(beforePrepare, "beforePrepare");
		this.creationHook = Objects.requireNonNull(creationHook, "creationHook");
	}

	/**
	 * Creates the helper (one bounded event of the event thread, section 12.9) and gives the
	 * active instance back to the live document at once.
	 *
	 * @param candidate the batch's candidate store (the helper's store)
	 */
	void open(GeoCeDGDxfReferenceSession.BatchCandidate candidate) {
		GeoGebraFrame active = GeoGebraFrame.getActiveInstance();
		helper = app.newInsertionHelper();
		GeoGebraFrame nowActive = GeoGebraFrame.getActiveInstance();
		if (active != null && nowActive != null && nowActive.getApplication() == helper
				&& GeoGebraFrame.getInstances().contains(active)) {
			active.windowGainedFocus(null);
		}
		helper.getKernel().setUndoActive(false);
		helper.getKernel().setNotifyViewsActive(false);
		helper.getDxfReferenceSession().install(candidate.candidate());
		service = new DxfReferenceConversionService(helper.getKernel(),
				helper.getDxfReferenceSession(), new DxfConversionSessionReport(), creationHook);
	}

	/**
	 * One preparation slice.
	 *
	 * @param budgetNanos slice budget
	 * @return whether every entity is prepared
	 */
	boolean slice(long budgetNanos) {
		long start = System.nanoTime();
		while (next < entities.size()) {
			DxfBatchEntity entity = entities.get(next);
			beforePrepare.accept(next);
			DxfReferenceConversionService.BatchCreation creation = service.createForBatch(
					entity.stored(), entity.data(), entity.fit());
			if (creation.isSuccess()) {
				entity.prepared(creation.getDefinitionDigest(), creation.getBlock());
			} else {
				service.removeBatchObjects(creation);
				entity.kept(DxfBatchOutcome.KEPT_AFTER_FAILURE, creation.getCause(),
						creation.getDetail(), entity.fit());
			}
			next++;
			if (System.nanoTime() - start >= budgetNanos) {
				break;
			}
		}
		return next >= entities.size();
	}

	/** @return entities prepared so far */
	int prepared() {
		return next;
	}

	/** @return entities to prepare */
	int total() {
		return entities.size();
	}

	/** Releases the helper on every exit (H-3), before any terminal state is declared. */
	void close() {
		if (helper != null) {
			AppGeoCeDG released = helper;
			helper = null;
			service = null;
			try {
				deleteUndoStates(released);
			} finally {
				// H-3: the release happens whatever the deletion did (second review, N3)
				app.releaseInsertionHelper(released);
			}
		}
	}

	/**
	 * Section 12.12 G3 and G4 (gate review, BT-65): the helper stored its initial Undo state
	 * in a temporary file when it was created; the file is deleted with the helper. A store
	 * still pending is waited for by a timer of the event thread, never on it.
	 *
	 * @param released the helper being released
	 */
	static void deleteUndoStates(AppGeoCeDG released) {
		if (!(released.getKernel().getConstruction().getUndoManager()
				instanceof GeoCeDGUndoManager undo)) {
			return;
		}
		// the helper's initial store finished long before in practice; a store still pending
		// is waited for within this bounded event, so that the file is gone before the
		// terminal state (G3); the timer below is only the fallback of that bound
		long until = System.nanoTime() + UNDO_WAIT_NANOS;
		while (!storeEnded(undo) && System.nanoTime() < until) {
			try {
				Thread.sleep(5);
			} catch (InterruptedException interrupted) {
				Thread.currentThread().interrupt();
				break;
			}
		}
		if (storeEnded(undo)) {
			deleteCommands(undo);
			return;
		}
		Log.debug("DXF batch: the helper's Undo store is still pending; deleted later");
		int[] attempts = {0};
		Timer retry = new Timer(UNDO_RETRY_MS, null);
		retry.addActionListener(event -> {
			if (storeEnded(undo) || ++attempts[0] >= UNDO_RETRIES) {
				retry.stop();
				deleteCommands(undo);
			}
		});
		retry.start();
	}

	/**
	 * @param undo the helper's Undo manager
	 * @return whether its initial store ended: nothing pending, or a failed store (a failed
	 *         store leaves the pending count and marks the history degraded; review R3)
	 */
	private static boolean storeEnded(GeoCeDGUndoManager undo) {
		return undo.getPendingStores() == 0 || undo.isDegraded();
	}

	private static void deleteCommands(GeoCeDGUndoManager undo) {
		synchronized (undo) {
			for (UndoCommand command : undo.getCommands()) {
				try {
					command.delete();
				} catch (RuntimeException failure) {
					Log.debug(failure);
				}
			}
			undo.clearUndoInfo();
		}
	}

	/** @return whether the helper is alive (tests) */
	boolean isOpen() {
		return helper != null;
	}
}
