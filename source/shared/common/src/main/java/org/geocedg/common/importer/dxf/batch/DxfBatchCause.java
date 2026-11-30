/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.batch;

/**
 * Global causes of a batch of {@code cedg-dxf-batch-import/v1} (sections 11.2 and 11.3);
 * per-entity causes are those of {@code DxfConversionCause}.
 */
public enum DxfBatchCause {
	/** the user cancelled (also at the acceptance dialog) */
	CANCELLED,
	/** construction mode not offered for this document (section 6.1) */
	CONSTRUCTION_MODE_UNAVAILABLE,
	/** the file has no admitted record (section 9) */
	NO_ADMITTED_REFERENCES,
	/** the store budget would be exceeded */
	STORE_BUDGET_EXCEEDED,
	/** a stored string would exceed its limit */
	STRING_TOO_LONG,
	/** the memory admission refused the batch before any mutation (section 15.2) */
	BATCH_MEMORY_LIMIT_EXCEEDED,
	/** the document changed since the acceptance (section 5.3) */
	BATCH_DOCUMENT_CHANGED,
	/** a foreign Undo store is still pending at the barrier (section 12.7) */
	BATCH_STORE_PENDING,
	/** the verified recovery archive could not be captured (section 12.4) */
	BATCH_RECOVERY_SNAPSHOT_FAILED,
	/** the global validation of step 5 failed */
	BATCH_VALIDATION_FAILED,
	/** a verification of a created construction failed (section 12.5) */
	BATCH_INTEGRITY_FAILED,
	/** the Undo record or the quiescence re-check failed before the LP */
	BATCH_CONFIRMATION_FAILED,
	/** an unexpected exception or non-memory error */
	BATCH_INTERNAL_ERROR,
	/** a memory error during the transaction */
	BATCH_RESOURCE_EXHAUSTED,
	/** the restoration or its certificate failed; last resort entered */
	BATCH_RESTORATION_FAILED
}
