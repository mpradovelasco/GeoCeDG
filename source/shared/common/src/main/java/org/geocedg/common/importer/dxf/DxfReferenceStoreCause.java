/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

/**
 * Typed failure causes of {@code cedg-reference-store/v1} (section 10). A failure of any
 * cause rejects the whole store; a subset is never loaded.
 */
public enum DxfReferenceStoreCause {
	/** Section 5.2 item 1: {@code contract} other than {@code cedg-reference-store/v1}. */
	UNSUPPORTED_STORE_VERSION,
	/** Section 4 (RC-D8): an unknown root entry {@code geocedg_*} or a duplicated store. */
	UNKNOWN_GEOCEDG_ENTRY,
	/** Section 5.3: declared or actual count, values or bytes above the station budget. */
	STORE_BUDGET_EXCEEDED,
	/** Section 5.2 item 6: an import or rename whose string exceeds 1024 bytes escaped. */
	STRING_TOO_LONG,
	/** Sections 5.1 to 5.3: grammar, encoding, numbers, attributes, counts or bounds. */
	MALFORMED_STORE,
	/** Section 9 item 3: a record that fails the data predicates of the import. */
	INADMISSIBLE_RECORD,
	/** Section 9 item 4: the transformed data differ from {@code T(source)}. */
	TRANSFORM_MISMATCH,
	/** Section 9 item 5: a recomputed digest differs from the stored one. */
	DIGEST_MISMATCH,
	/** Section 9 item 6: two references share an identifier. */
	DUPLICATE_ID
}
