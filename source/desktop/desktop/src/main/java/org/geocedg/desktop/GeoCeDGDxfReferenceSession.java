/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.UnaryOperator;

import javax.annotation.CheckForNull;

import org.geocedg.common.importer.dxf.DxfReferenceExportPreference;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStoreCodec;
import org.geocedg.common.importer.dxf.DxfReferenceStoreException;
import org.geocedg.common.importer.dxf.DxfReferenceStorePolicy;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshotProvider;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geogebra.common.util.debug.Log;

/**
 * PRE-G9B-MAINT-A-DXF0-RC document store {@code R-c} of imported DXF references
 * ({@code cedg-reference-store/v1}, ADR 0044). It belongs to the open document, never to
 * {@code Construction}: references are addressed by their durable identifier, saved in the
 * archive entry {@code geocedg_references.xml} and reopened without the DXF file. Store
 * operations mark the document modified and add no Undo/Redo entry; Undo/Redo never touch
 * the store (section 7). Visibility is presentation, not a layer of the construction's layer
 * domain.
 *
 * <p>The live store is one immutable snapshot replaced by a reference swap: the export takes
 * it as is, and a new snapshot instance is published after every change
 * ({@link DxfReferenceStoreSnapshotProvider}). Document transitions install a prepared store
 * by a non-throwing swap (section 7.1) that does not mark the document modified.</p>
 */
public final class GeoCeDGDxfReferenceSession implements DxfReferenceStoreSnapshotProvider {

	/**
	 * PRE-G9B-MAINT-A-DXF0-RC: the number of live constructions that name a reference in
	 * their provenance (section 7, removal). The passive provenance block is written only
	 * by {@code MAINT-A-DXF1}; until then no construction names a reference.
	 */
	interface DerivedConstructions {
		int count(DxfReferenceId id);
	}

	private static volatile DxfReferenceStorePolicy stationPolicy;
	private static volatile DxfReferenceStorePolicy stationPolicyOverride;

	private volatile DxfReferenceStoreSnapshot snapshot = DxfReferenceStoreSnapshot.EMPTY;
	private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
	private final List<Runnable> modificationListeners = new CopyOnWriteArrayList<>();
	private final SecureRandom random = new SecureRandom();
	private DerivedConstructions derivedConstructions = id -> 0;

	/**
	 * Section 5.3: the station budget, read once per process from the administrative
	 * system property {@code cedg.references.store.budget} or, without it, from the GeoCeDG
	 * preference of the same name; {@link DxfReferenceStorePolicy#INITIAL} otherwise.
	 *
	 * @return the budget of this station
	 */
	static DxfReferenceStorePolicy stationPolicy() {
		DxfReferenceStorePolicy override = stationPolicyOverride;
		if (override != null) {
			return override;
		}
		DxfReferenceStorePolicy policy = stationPolicy;
		if (policy == null) {
			String preference = null;
			try {
				preference = GeoCeDGPresentationPreferences.systemStore()
						.load(DxfReferenceStorePolicy.CONFIGURATION_KEY);
			} catch (RuntimeException unavailable) {
				Log.debug(unavailable);
			}
			policy = DxfReferenceStorePolicy.resolve(
					System.getProperty(DxfReferenceStorePolicy.CONFIGURATION_KEY), preference);
			stationPolicy = policy;
		}
		return policy;
	}

	/**
	 * Test seam: the station budget seen by applications created while the handle is open.
	 *
	 * @param policy budget
	 * @return a handle that restores the previous budget
	 */
	static AutoCloseable useStationPolicyForTesting(DxfReferenceStorePolicy policy) {
		DxfReferenceStorePolicy previous = stationPolicyOverride;
		stationPolicyOverride = policy;
		return () -> stationPolicyOverride = previous;
	}

	/** @param listener called after every change (presentation repaint); must not throw */
	void addListener(Runnable listener) {
		listeners.add(listener);
	}

	/** @param listener called after every user change (the document becomes modified) */
	void addModificationListener(Runnable listener) {
		modificationListeners.add(listener);
	}

	/** @param counter live constructions naming a reference (removal confirmation) */
	void setDerivedConstructions(DerivedConstructions counter) {
		derivedConstructions = Objects.requireNonNull(counter, "counter");
	}

	/**
	 * @param id reference
	 * @return live constructions whose provenance names the reference
	 */
	int derivedConstructionCount(DxfReferenceId id) {
		return derivedConstructions.count(id);
	}

	@Override
	public DxfReferenceStoreSnapshot snapshot() {
		return snapshot;
	}

	/** @return current references in list order, unmodifiable */
	public List<DxfStoredReference> entries() {
		return snapshot.references();
	}

	/** @return whether no reference is stored */
	public boolean isEmpty() {
		return snapshot.isEmpty();
	}

	/** @return number of stored references */
	public int size() {
		return snapshot.size();
	}

	/**
	 * Import (section 7): admitted records get new identifiers, {@code visible} and
	 * {@code AUTO}; the whole import is checked against the budget and the string limit
	 * before anything is added, and rejected as a whole.
	 *
	 * @param records admitted records in file order
	 * @param policy station budget
	 * @return the stored references that were added
	 * @throws DxfReferenceStoreException {@code STRING_TOO_LONG} or
	 *             {@code STORE_BUDGET_EXCEEDED}; nothing was added
	 */
	List<DxfStoredReference> addAll(List<DxfSplineReference> records,
			DxfReferenceStorePolicy policy) throws DxfReferenceStoreException {
		if (records.isEmpty()) {
			return List.of();
		}
		for (DxfSplineReference record : records) {
			DxfReferenceStoreCodec.requireStoredStrings(record);
		}
		DxfReferenceStoreSnapshot current = snapshot;
		Set<DxfReferenceId> used = new HashSet<>();
		for (DxfStoredReference stored : current.references()) {
			used.add(stored.id());
		}
		List<DxfStoredReference> next = new ArrayList<>(current.references());
		List<DxfStoredReference> added = new ArrayList<>();
		for (DxfSplineReference record : records) {
			DxfReferenceId id = DxfReferenceId.mint(random, used::contains);
			used.add(id);
			DxfStoredReference stored = DxfStoredReference.admitted(id, record);
			next.add(stored);
			added.add(stored);
		}
		DxfReferenceStoreSnapshot candidate = DxfReferenceStoreSnapshot.of(next);
		DxfReferenceStoreCodec.usage(candidate).require(policy);
		publish(candidate, true);
		return added;
	}

	/**
	 * @param id reference
	 * @param visible new visibility (presentation)
	 * @return whether the reference exists
	 */
	boolean setVisible(DxfReferenceId id, boolean visible) {
		try {
			return change(id, stored -> stored.withVisible(visible), null);
		} catch (DxfReferenceStoreException impossible) {
			throw new IllegalStateException(impossible);
		}
	}

	/**
	 * Section 5.2 items 6 and 8: a rename beyond 1024 bytes after escaping or beyond the
	 * budget is refused; {@code null} returns to the derived name.
	 *
	 * @param id reference
	 * @param name the user's name, or {@code null}
	 * @param policy station budget
	 * @return whether the reference exists
	 * @throws DxfReferenceStoreException {@code STRING_TOO_LONG} or
	 *             {@code STORE_BUDGET_EXCEEDED}; nothing changed
	 */
	boolean rename(DxfReferenceId id, @CheckForNull String name, DxfReferenceStorePolicy policy)
			throws DxfReferenceStoreException {
		if (name != null) {
			DxfReferenceStoreCodec.requireStringLength("name", name);
		}
		return change(id, stored -> stored.withName(name), policy);
	}

	/**
	 * @param id reference
	 * @param preference persistent export preference
	 * @param policy station budget
	 * @return whether the reference exists
	 * @throws DxfReferenceStoreException {@code STORE_BUDGET_EXCEEDED}; nothing changed
	 */
	boolean setExportPreference(DxfReferenceId id, DxfReferenceExportPreference preference,
			DxfReferenceStorePolicy policy) throws DxfReferenceStoreException {
		return change(id, stored -> stored.withExportPreference(preference), policy);
	}

	/**
	 * Explicit removal (decision RC-D5): outside Undo; the caller has confirmed it.
	 *
	 * @param id reference
	 * @return whether a reference was removed
	 */
	boolean remove(DxfReferenceId id) {
		List<DxfStoredReference> next = new ArrayList<>();
		boolean removed = false;
		for (DxfStoredReference stored : snapshot.references()) {
			if (stored.id().equals(id)) {
				removed = true;
			} else {
				next.add(stored);
			}
		}
		if (removed) {
			publish(DxfReferenceStoreSnapshot.of(next), true);
		}
		return removed;
	}

	/**
	 * Section 7.1 item 2: installs the store of a committed document transition by a
	 * non-throwing swap; the document is not marked modified.
	 *
	 * @param store prepared store
	 */
	void install(DxfReferenceStoreSnapshot store) {
		DxfReferenceStoreSnapshot next = store == null ? DxfReferenceStoreSnapshot.EMPTY : store;
		if (next == snapshot || next.isEmpty() && snapshot.isEmpty()) {
			return;
		}
		publish(next, false);
	}

	/** Clears the store (New, Reset without file, Close, API replacement). */
	void clear() {
		install(DxfReferenceStoreSnapshot.EMPTY);
	}

	// ------------------------------------------------ DXF-BATCH (store section 7.3)

	/**
	 * A prepared batch candidate: the live snapshot it extends, the candidate and the
	 * references it adds. Never published until the batch's final phase.
	 *
	 * @param base live snapshot the candidate was built from
	 * @param candidate base plus the batch's records
	 * @param added the batch's references with their new ids, in file order
	 */
	record BatchCandidate(DxfReferenceStoreSnapshot base, DxfReferenceStoreSnapshot candidate,
			List<DxfStoredReference> added) {
	}

	/** A reference retained across the Undo of a batch: its current record and index. */
	record Retained(DxfStoredReference stored, int index) {
	}

	/**
	 * {@code cedg-dxf-batch-import/v1} section 7 and store section 7.3: this session, the
	 * minting authority of reference ids, mints the batch's ids against every id of the live
	 * store, of the batch and of the records retained for Redo, checks the strings and the
	 * budget of the whole candidate, and publishes nothing.
	 *
	 * @param records admitted records in file order
	 * @param retainedForRedo ids retained for Redo by batch companions
	 * @param policy station budget
	 * @return the prepared candidate
	 * @throws DxfReferenceStoreException {@code STRING_TOO_LONG} or
	 *             {@code STORE_BUDGET_EXCEEDED}; nothing changed
	 */
	BatchCandidate prepareBatchCandidate(List<DxfSplineReference> records,
			Set<DxfReferenceId> retainedForRedo, DxfReferenceStorePolicy policy)
			throws DxfReferenceStoreException {
		for (DxfSplineReference record : records) {
			DxfReferenceStoreCodec.requireStoredStrings(record);
		}
		DxfReferenceStoreSnapshot base = snapshot;
		Set<DxfReferenceId> used = new HashSet<>(retainedForRedo);
		for (DxfStoredReference stored : base.references()) {
			used.add(stored.id());
		}
		List<DxfStoredReference> next = new ArrayList<>(base.references());
		List<DxfStoredReference> added = new ArrayList<>();
		for (DxfSplineReference record : records) {
			DxfReferenceId id = DxfReferenceId.mint(random, used::contains);
			used.add(id);
			DxfStoredReference stored = DxfStoredReference.admitted(id, record);
			next.add(stored);
			added.add(stored);
		}
		DxfReferenceStoreSnapshot candidate = DxfReferenceStoreSnapshot.of(next);
		DxfReferenceStoreCodec.usage(candidate).require(policy);
		return new BatchCandidate(base, candidate, List.copyOf(added));
	}

	/**
	 * Publishes a prepared candidate by a non-throwing swap in the batch's final phase; the
	 * document becomes modified.
	 *
	 * @param prepared candidate whose base is the live snapshot
	 */
	void publishBatch(BatchCandidate prepared) {
		if (prepared.base() != snapshot) {
			throw new IllegalStateException("the store changed since the batch was prepared");
		}
		publish(prepared.candidate(), true);
	}

	/**
	 * Undo across a batch (store section 7.3): removes the listed references still present,
	 * by one swap, and retains their current records and indices; a reference removed
	 * meanwhile is not retained.
	 *
	 * @param ids the batch's ids
	 * @return the retained records
	 */
	List<Retained> removeForBatchUndo(Set<DxfReferenceId> ids) {
		List<Retained> retained = new ArrayList<>();
		List<DxfStoredReference> next = new ArrayList<>();
		List<DxfStoredReference> current = snapshot.references();
		for (int i = 0; i < current.size(); i++) {
			DxfStoredReference stored = current.get(i);
			if (ids.contains(stored.id())) {
				retained.add(new Retained(stored, i));
			} else {
				next.add(stored);
			}
		}
		if (!retained.isEmpty()) {
			publish(DxfReferenceStoreSnapshot.of(next), false);
		}
		return retained;
	}

	/**
	 * Redo across a batch (DB-6): the refusal, checked before loading.
	 *
	 * @param retained records retained by the Undo
	 * @param policy station budget
	 * @return {@code BATCH_REDO_ID_CONFLICT}, {@code STORE_BUDGET_EXCEEDED} or null
	 */
	@CheckForNull String batchRedoRefusal(List<Retained> retained, DxfReferenceStorePolicy policy) {
		Set<DxfReferenceId> live = new HashSet<>();
		for (DxfStoredReference stored : snapshot.references()) {
			live.add(stored.id());
		}
		for (Retained entry : retained) {
			if (live.contains(entry.stored().id())) {
				return "BATCH_REDO_ID_CONFLICT";
			}
		}
		try {
			DxfReferenceStoreCodec.usage(reinserted(retained)).require(policy);
		} catch (DxfReferenceStoreException rejection) {
			return "STORE_BUDGET_EXCEEDED";
		}
		return null;
	}

	/**
	 * Redo across a batch: reinserts the retained records at their indices, clamped,
	 * ascending (DB-7), by one swap, with the same ids.
	 *
	 * @param retained records retained by the Undo
	 */
	void reinsertForBatchRedo(List<Retained> retained) {
		if (!retained.isEmpty()) {
			publish(reinserted(retained), false);
		}
	}

	private DxfReferenceStoreSnapshot reinserted(List<Retained> retained) {
		List<DxfStoredReference> next = new ArrayList<>(snapshot.references());
		List<Retained> ordered = new ArrayList<>(retained);
		ordered.sort((left, right) -> Integer.compare(left.index(), right.index()));
		for (Retained entry : ordered) {
			next.add(Math.min(entry.index(), next.size()), entry.stored());
		}
		return DxfReferenceStoreSnapshot.of(next);
	}

	private boolean change(DxfReferenceId id, UnaryOperator<DxfStoredReference> edit,
			@CheckForNull DxfReferenceStorePolicy policy) throws DxfReferenceStoreException {
		List<DxfStoredReference> next = new ArrayList<>();
		boolean found = false;
		for (DxfStoredReference stored : snapshot.references()) {
			if (stored.id().equals(id)) {
				next.add(edit.apply(stored));
				found = true;
			} else {
				next.add(stored);
			}
		}
		if (!found) {
			return false;
		}
		DxfReferenceStoreSnapshot candidate = DxfReferenceStoreSnapshot.of(next);
		if (policy != null) {
			DxfReferenceStoreCodec.usage(candidate).require(policy);
		}
		publish(candidate, true);
		return true;
	}

	private void publish(DxfReferenceStoreSnapshot next, boolean userChange) {
		snapshot = next;
		if (userChange) {
			for (Runnable listener : modificationListeners) {
				notifySafely(listener);
			}
		}
		for (Runnable listener : listeners) {
			notifySafely(listener);
		}
	}

	private static void notifySafely(Runnable listener) {
		try {
			listener.run();
		} catch (RuntimeException failure) {
			Log.debug(failure);
		}
	}
}
