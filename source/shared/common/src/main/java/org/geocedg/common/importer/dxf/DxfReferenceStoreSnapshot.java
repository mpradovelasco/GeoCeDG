/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.annotation.CheckForNull;

/**
 * Immutable snapshot of one document store ({@code cedg-reference-store/v1}): the stored
 * references in the order of the user's list (section 5.2 item 9; order is never identity),
 * each identifier unique (section 6). The export controller takes one snapshot per operation
 * ({@code cedg-reference-export/v1} section 8 item 1); it may be read from any thread.
 */
public final class DxfReferenceStoreSnapshot implements DxfReferenceLookup {

	/** The store contract identifier, the {@code contract} attribute (section 5.2 item 1). */
	public static final String CONTRACT = "cedg-reference-store/v1";
	/** The fixed name of the optional archive entry (section 4). */
	public static final String ENTRY_NAME = "geocedg_references.xml";

	/** The empty store: no entry is written for it (section 5.4). */
	public static final DxfReferenceStoreSnapshot EMPTY =
			new DxfReferenceStoreSnapshot(List.of(), Map.of());

	private final List<DxfStoredReference> references;
	private final Map<DxfReferenceId, DxfStoredReference> byId;

	private DxfReferenceStoreSnapshot(List<DxfStoredReference> references,
			Map<DxfReferenceId, DxfStoredReference> byId) {
		this.references = references;
		this.byId = byId;
	}

	/**
	 * @param references stored references in list order; copied
	 * @return the snapshot ({@link #EMPTY} for an empty list)
	 * @throws IllegalArgumentException when two references share an identifier
	 */
	public static DxfReferenceStoreSnapshot of(List<DxfStoredReference> references) {
		List<DxfStoredReference> copy = List.copyOf(references);
		if (copy.isEmpty()) {
			return EMPTY;
		}
		Map<DxfReferenceId, DxfStoredReference> byId = new HashMap<>();
		for (DxfStoredReference reference : copy) {
			if (byId.put(reference.id(), reference) != null) {
				throw new IllegalArgumentException("duplicate reference id " + reference.id());
			}
		}
		return new DxfReferenceStoreSnapshot(copy, Collections.unmodifiableMap(byId));
	}

	/**
	 * @return the stored references in list order, unmodifiable
	 */
	public List<DxfStoredReference> references() {
		return references;
	}

	/**
	 * @return number of stored references
	 */
	public int size() {
		return references.size();
	}

	/**
	 * @return whether the store is empty (section 5.4)
	 */
	public boolean isEmpty() {
		return references.isEmpty();
	}

	@Override
	public @CheckForNull DxfStoredReference find(DxfReferenceId id) {
		return byId.get(Objects.requireNonNull(id, "id"));
	}
}
