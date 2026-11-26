/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.geocedg.common.export.DxfReferenceExportItem.Disposition;
import org.geocedg.common.export.DxfReferenceExportItem.ExclusionReason;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;

/**
 * The population "external references" of one export operation
 * ({@code cedg-reference-export/v1} sections 3, 8 and 9): the store snapshot taken for the
 * operation, one item per stored reference, the operation-level diagnostics and the counts of
 * the preflight. It is separate from the semantic population and the selection: its members
 * are store records identified by {@code referenceId}, never model entities.
 */
public final class DxfReferencePopulation {

	/** Operation-level outcome of the reference option (section 10). */
	public enum Situation {
		/** At least one reference is written (situation A; exclusions may also exist). */
		WRITTEN,
		/** No reference is written and at least one is excluded and documented (B). */
		EXCLUDED_DOCUMENTED,
		/** An included reference is not writable: no DXF and no sidecar (C). */
		REJECTED
	}

	@FunctionalInterface
	interface CurrentnessGuard {
		/** @return whether the snapshot and the resolver inputs are still current */
		boolean isCurrent();
	}

	private final DxfReferenceExportRequest request;
	private final DxfReferenceStoreSnapshot snapshot;
	private final List<DxfReferenceExportItem> items;
	private final List<DxfReferenceExportDiagnostic> diagnostics;
	private final CurrentnessGuard guard;

	DxfReferencePopulation(DxfReferenceExportRequest request, DxfReferenceStoreSnapshot snapshot,
			List<DxfReferenceExportItem> items, List<DxfReferenceExportDiagnostic> diagnostics,
			CurrentnessGuard guard) {
		this.request = Objects.requireNonNull(request, "request");
		this.snapshot = Objects.requireNonNull(snapshot, "snapshot");
		this.items = Collections.unmodifiableList(new ArrayList<>(items));
		this.diagnostics = Collections.unmodifiableList(new ArrayList<>(diagnostics));
		this.guard = Objects.requireNonNull(guard, "guard");
	}

	/** @return the request of the option */
	public DxfReferenceExportRequest getRequest() {
		return request;
	}

	/** @return the store snapshot of the operation */
	public DxfReferenceStoreSnapshot getSnapshot() {
		return snapshot;
	}

	/** @return one item per stored reference, in store list order */
	public List<DxfReferenceExportItem> getItems() {
		return items;
	}

	/** @return items to be written, in store list order (their DXF order) */
	public List<DxfReferenceExportItem> getWrittenItems() {
		return filter(Disposition.WRITTEN);
	}

	/** @return excluded items */
	public List<DxfReferenceExportItem> getExcludedItems() {
		return filter(Disposition.EXCLUDED);
	}

	/** @return included items that are not writable */
	public List<DxfReferenceExportItem> getNotWritableItems() {
		return filter(Disposition.NOT_WRITABLE);
	}

	private List<DxfReferenceExportItem> filter(Disposition disposition) {
		List<DxfReferenceExportItem> result = new ArrayList<>();
		for (DxfReferenceExportItem item : items) {
			if (item.getDisposition() == disposition) {
				result.add(item);
			}
		}
		return Collections.unmodifiableList(result);
	}

	/** @return all diagnostics, reference-level and construction-level */
	public List<DxfReferenceExportDiagnostic> getDiagnostics() {
		return diagnostics;
	}

	/** @return references included and participating (written or not writable) */
	public int getIncludedCount() {
		return getWrittenCount() + getNotWritableCount();
	}

	/** @return references written */
	public int getWrittenCount() {
		return getWrittenItems().size();
	}

	/** @return included references that are not writable */
	public int getNotWritableCount() {
		return getNotWritableItems().size();
	}

	/** @return references excluded as validly represented */
	public int getExcludedRepresentedCount() {
		return count(ExclusionReason.REPRESENTED_BY_EXACT_CONVERSION)
				+ count(ExclusionReason.REPRESENTED_BY_APPROXIMATION);
	}

	/** @return references excluded by the user in the operation */
	public int getExcludedByUserCount() {
		return count(ExclusionReason.USER_EXCLUDED);
	}

	/** @return references excluded by their persistent preference */
	public int getExcludedByPreferenceCount() {
		return count(ExclusionReason.PREFERENCE_EXCLUDED);
	}

	/** @return included references proved outside the explicit export area */
	public int getOutsideExportAreaCount() {
		return count(ExclusionReason.OUTSIDE_EXPORT_AREA);
	}

	private int count(ExclusionReason reason) {
		int count = 0;
		for (DxfReferenceExportItem item : items) {
			if (item.getExclusionReason() == reason) {
				count++;
			}
		}
		return count;
	}

	/** @return the operation-level outcome of section 10 */
	public Situation getSituation() {
		if (getNotWritableCount() > 0) {
			return Situation.REJECTED;
		}
		return getWrittenCount() > 0 ? Situation.WRITTEN : Situation.EXCLUDED_DOCUMENTED;
	}

	/** @return whether the snapshot and the resolver inputs are still current */
	public boolean isCurrent() {
		try {
			return guard.isCurrent();
		} catch (RuntimeException exception) {
			return false;
		}
	}
}
