/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStorePolicy;
import org.geocedg.common.importer.dxf.DxfStoredReference;

/**
 * The store-delta companion {@code BatchStoreDelta} of one batch Undo command
 * ({@code cedg-dxf-batch-import/v1} section 12.6, store section 7.3, ADR 0046 decisions 3 and
 * 4). Immutable list of the ids the batch admitted; in memory only, never persisted, never in
 * the construction XML; held in the side table of {@link GeoCeDGUndoManager} keyed by its
 * command and dropped with it. It creates no {@code GeoElement}, no DAG entry and no
 * construction dependency.
 */
final class GeoCeDGDxfBatchCompanion {

	private final GeoCeDGDxfReferenceSession session;
	private final Supplier<DxfReferenceStorePolicy> policy;
	private final Consumer<String> refusal;
	private final Set<DxfReferenceId> ids;
	private List<GeoCeDGDxfReferenceSession.Retained> retained;

	/**
	 * @param session the document store
	 * @param policy station budget
	 * @param refusal presenter of a refused Redo (its typed cause)
	 * @param added the references the batch admitted
	 */
	GeoCeDGDxfBatchCompanion(GeoCeDGDxfReferenceSession session,
			Supplier<DxfReferenceStorePolicy> policy, Consumer<String> refusal,
			List<DxfStoredReference> added) {
		this.session = Objects.requireNonNull(session, "session");
		this.policy = Objects.requireNonNull(policy, "policy");
		this.refusal = Objects.requireNonNull(refusal, "refusal");
		Set<DxfReferenceId> list = new LinkedHashSet<>();
		for (DxfStoredReference stored : added) {
			list.add(stored.id());
		}
		this.ids = Collections.unmodifiableSet(list);
	}

	/** Undo across the batch state, after the previous construction state loaded. */
	void afterUndo() {
		retained = session.removeForBatchUndo(ids);
	}

	/**
	 * DB-6: Redo across the batch state is refused atomically, before loading, when a retained
	 * id is in the store or the budget would be exceeded.
	 *
	 * @return whether the Redo may proceed
	 */
	boolean mayRedo() {
		if (retained == null) {
			return true;
		}
		String cause = session.batchRedoRefusal(retained, policy.get());
		if (cause != null) {
			refusal.accept(cause);
			return false;
		}
		return true;
	}

	/** Redo across the batch state, after it loaded: the same ids, never minted again. */
	void afterRedo() {
		if (retained != null) {
			session.reinsertForBatchRedo(retained);
			retained = null;
		}
	}

	/** @return the ids retained for Redo (they count as in use when minting) */
	Set<DxfReferenceId> retainedIds() {
		if (retained == null) {
			return Set.of();
		}
		List<DxfReferenceId> out = new ArrayList<>();
		for (GeoCeDGDxfReferenceSession.Retained entry : retained) {
			out.add(entry.stored().id());
		}
		return Set.copyOf(out);
	}

	/** @return the ids the batch admitted */
	Set<DxfReferenceId> ids() {
		return ids;
	}
}
