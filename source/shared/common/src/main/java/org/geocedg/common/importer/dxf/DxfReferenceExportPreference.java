/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

/**
 * Persistent export preference of one stored reference: the {@code export} attribute of
 * {@code cedg-reference-store/v1} section 5.2 item 7, read by the resolver of
 * {@code cedg-reference-export/v1} sections 6.2 and 6.4. It is the only reference-side datum
 * of the export correspondence; the store keeps no derivation history. The constant names are
 * the written tokens.
 */
public enum DxfReferenceExportPreference {
	/** The resolved state decides the default inclusion (export contract section 7.1). */
	AUTO,
	/** Included by preference (state {@code USER_CHOICE}, export contract section 6.4). */
	INCLUDE,
	/** Excluded by preference (state {@code USER_CHOICE}, export contract section 6.4). */
	EXCLUDE;

	/** The preference of an imported reference (store contract sections 5.2 and 7). */
	public static final DxfReferenceExportPreference DEFAULT = AUTO;
}
