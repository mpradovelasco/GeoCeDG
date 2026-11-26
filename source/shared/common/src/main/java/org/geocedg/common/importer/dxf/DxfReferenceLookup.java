/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

import javax.annotation.CheckForNull;

/**
 * Read-only lookup of a stored reference by its durable identifier
 * ({@code cedg-reference-store/v1} section 6). Consumers name a reference only by
 * {@link DxfReferenceId}, never by index, label, layer, handle, coordinates or order
 * ({@code dxf-spline-approximation/v1} section 3, decision AX-D1;
 * {@code cedg-reference-export/v1} section 6.1).
 */
public interface DxfReferenceLookup {

	/**
	 * @param id durable identifier
	 * @return the stored reference with that identifier, or {@code null} when the store holds
	 *         none (for example an orphan provenance block)
	 */
	@CheckForNull DxfStoredReference find(DxfReferenceId id);
}
