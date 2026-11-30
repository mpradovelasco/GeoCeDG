/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.batch;

/** Per-entity outcome of {@code cedg-dxf-batch-import/v1} section 9. */
public enum DxfBatchOutcome {
	/** rejected by the reader, with its cause */
	NOT_IMPORTED,
	/** admitted in mode references only */
	IMPORTED,
	/** exact conversion: reference and construction */
	CONVERTED,
	/** approximation: reference and construction */
	APPROXIMATED,
	/** offer NONE: reference only */
	KEPT_NOT_CONVERTIBLE,
	/** offer APPROXIMATE with approximation off: reference only */
	KEPT_APPROXIMATION_DISABLED,
	/** a per-entity recoverable failure: reference only, with its typed cause */
	KEPT_AFTER_FAILURE;

	/** @return whether the outcome produces a construction */
	public boolean hasConstruction() {
		return this == CONVERTED || this == APPROXIMATED;
	}
}
