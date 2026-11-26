/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshotProvider;
import org.geogebra.common.kernel.Construction;

/**
 * The reference option of one DXF export operation ({@code cedg-reference-export/v1} sections
 * 8 item 1 and 11): chosen explicitly by the user, it names the store of the open document,
 * the construction whose provenance blocks the resolver reads, the per-operation inclusions
 * of the "Review" dialog (decision RX-D10; they never change the persistent preference) and
 * the reference presentation color. Without this request, which is the default of every
 * export, no reference is written and the export is the approved one.
 */
public final class DxfReferenceExportRequest {

	/** Policy identifier written into the sidecar. */
	public static final String POLICY = "cedg-reference-export/v1";

	private final DxfReferenceStoreSnapshotProvider store;
	private final Construction construction;
	private final Map<DxfReferenceId, Boolean> operationChoices;
	private final int presentationTrueColor;

	private DxfReferenceExportRequest(DxfReferenceStoreSnapshotProvider store,
			Construction construction, Map<DxfReferenceId, Boolean> operationChoices,
			int presentationTrueColor) {
		this.store = Objects.requireNonNull(store, "store");
		this.construction = Objects.requireNonNull(construction, "construction");
		Map<DxfReferenceId, Boolean> copy = new LinkedHashMap<>();
		if (operationChoices != null) {
			for (Map.Entry<DxfReferenceId, Boolean> entry : operationChoices.entrySet()) {
				copy.put(Objects.requireNonNull(entry.getKey(), "reference id"),
						Objects.requireNonNull(entry.getValue(), "inclusion"));
			}
		}
		this.operationChoices = Collections.unmodifiableMap(copy);
		this.presentationTrueColor = presentationTrueColor & 0xffffff;
	}

	/**
	 * @param store read-only store of the open document
	 * @param construction construction of the same document
	 * @param operationChoices per-operation inclusions chosen by the user; copied
	 * @param presentationTrueColor reference presentation color as {@code 0xRRGGBB}
	 * @return the option, on
	 */
	public static DxfReferenceExportRequest of(DxfReferenceStoreSnapshotProvider store,
			Construction construction, Map<DxfReferenceId, Boolean> operationChoices,
			int presentationTrueColor) {
		return new DxfReferenceExportRequest(store, construction, operationChoices,
				presentationTrueColor);
	}

	/** @return read-only store of the open document */
	public DxfReferenceStoreSnapshotProvider getStore() {
		return store;
	}

	/** @return construction whose blocks the resolver reads */
	public Construction getConstruction() {
		return construction;
	}

	/** @return per-operation inclusions, unmodifiable */
	public Map<DxfReferenceId, Boolean> getOperationChoices() {
		return operationChoices;
	}

	/** @return reference presentation color (code 420) */
	public int getPresentationTrueColor() {
		return presentationTrueColor;
	}
}
