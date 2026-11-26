/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

import java.util.Objects;

import javax.annotation.CheckForNull;

/**
 * One record of the document store ({@code cedg-reference-store/v1} sections 5 and 6): the
 * durable identifier, the admitted import record, the user's name when renamed, the document
 * visibility and the persistent export preference. Immutable; a mutation of the store gives a
 * new instance through the {@code with} methods.
 *
 * <p>The reference data are those of the reused {@link DxfSplineReference}: the binary64
 * source data, the transformed data, the transformation, the plane {@code z}, the file and
 * entity provenance, the diagnostics and both data digests, exactly as admitted. Nothing here
 * recomputes or replaces them (section 5.2 item 3). The record is external data of the
 * document, outside the construction and its dependency graph.</p>
 */
public final class DxfStoredReference {

	private final DxfReferenceId id;
	private final DxfSplineReference reference;
	private final @CheckForNull String name;
	private final boolean visible;
	private final DxfReferenceExportPreference exportPreference;

	private DxfStoredReference(DxfReferenceId id, DxfSplineReference reference,
			@CheckForNull String name, boolean visible,
			DxfReferenceExportPreference exportPreference) {
		this.id = Objects.requireNonNull(id, "id");
		this.reference = Objects.requireNonNull(reference, "reference");
		this.name = name;
		this.visible = visible;
		this.exportPreference = Objects.requireNonNull(exportPreference, "exportPreference");
	}

	/**
	 * A record as section 7 admits it on import: visible, preference
	 * {@link DxfReferenceExportPreference#DEFAULT}, not renamed.
	 *
	 * @param id freshly minted identifier
	 * @param reference admitted import record
	 * @return the stored record
	 */
	public static DxfStoredReference admitted(DxfReferenceId id, DxfSplineReference reference) {
		return new DxfStoredReference(id, reference, null, true,
				DxfReferenceExportPreference.DEFAULT);
	}

	/**
	 * A record with every stored field given, as a store read from a document holds it.
	 *
	 * @param id identifier
	 * @param reference import record
	 * @param name the user's name, or {@code null} when never renamed (section 5.2 item 8)
	 * @param visible document visibility
	 * @param exportPreference persistent export preference
	 * @return the stored record
	 */
	public static DxfStoredReference of(DxfReferenceId id, DxfSplineReference reference,
			@CheckForNull String name, boolean visible,
			DxfReferenceExportPreference exportPreference) {
		return new DxfStoredReference(id, reference, name, visible, exportPreference);
	}

	/**
	 * @return the durable identifier (section 6)
	 */
	public DxfReferenceId id() {
		return id;
	}

	/**
	 * @return the import record with its source data, transformed data, transformation,
	 *         provenance, diagnostics and digests
	 */
	public DxfSplineReference reference() {
		return reference;
	}

	/**
	 * A name is never identity nor association; when absent, the display name is derived
	 * from provenance by the frontend (section 5.2 item 8).
	 *
	 * @return the user's name, or {@code null} when the reference was never renamed
	 */
	public @CheckForNull String name() {
		return name;
	}

	/**
	 * @return whether the reference is shown in the document (presentation, not a layer)
	 */
	public boolean visible() {
		return visible;
	}

	/**
	 * @return the persistent export preference (section 5.2 item 7)
	 */
	public DxfReferenceExportPreference exportPreference() {
		return exportPreference;
	}

	/**
	 * @param newName the user's name, or {@code null} for the derived display name
	 * @return this record renamed
	 */
	public DxfStoredReference withName(@CheckForNull String newName) {
		return new DxfStoredReference(id, reference, newName, visible, exportPreference);
	}

	/**
	 * @param newVisible document visibility
	 * @return this record shown or hidden
	 */
	public DxfStoredReference withVisible(boolean newVisible) {
		return new DxfStoredReference(id, reference, name, newVisible, exportPreference);
	}

	/**
	 * @param preference persistent export preference
	 * @return this record with that preference
	 */
	public DxfStoredReference withExportPreference(DxfReferenceExportPreference preference) {
		return new DxfStoredReference(id, reference, name, visible, preference);
	}
}
