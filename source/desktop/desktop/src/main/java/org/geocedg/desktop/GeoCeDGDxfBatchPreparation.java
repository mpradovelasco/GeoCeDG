/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.util.List;
import java.util.Objects;

import org.geocedg.common.importer.dxf.approximation.DxfConversionSessionReport;
import org.geocedg.common.importer.dxf.approximation.DxfReferenceConversionService;
import org.geocedg.common.importer.dxf.batch.DxfBatchEntity;
import org.geocedg.common.importer.dxf.batch.DxfBatchOutcome;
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
	private AppGeoCeDG helper;
	private DxfReferenceConversionService service;
	private int next;

	/**
	 * @param app live document (owner of the helper)
	 * @param entities constructible entities, in file order
	 */
	GeoCeDGDxfBatchPreparation(AppGeoCeDG app, List<DxfBatchEntity> entities) {
		this.app = Objects.requireNonNull(app, "app");
		this.entities = List.copyOf(entities);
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
				helper.getDxfReferenceSession(), new DxfConversionSessionReport(),
				DxfReferenceConversionService.CreationHook.NONE);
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
			app.releaseInsertionHelper(released);
		}
	}

	/** @return whether the helper is alive (tests) */
	boolean isOpen() {
		return helper != null;
	}
}
