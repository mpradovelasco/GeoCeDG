/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

import javax.annotation.CheckForNull;

/**
 * Read-only access to the store of the open document ({@code cedg-reference-store/v1}),
 * implemented by the host that owns it. The export of references takes its snapshot here
 * ({@code cedg-reference-export/v1} section 8 item 1) and the conversion and approximation
 * service finds the reference by its persistent identifier ({@code dxf-spline-approximation/v1}
 * section 3, decision AX-D1). Consumers never mutate the store through this interface.
 */
public interface DxfReferenceStoreSnapshotProvider extends DxfReferenceLookup {

	/**
	 * The current snapshot. The implementation returns the same instance while the store is
	 * unchanged and a new instance after every change of the store, so that a consumer can
	 * detect staleness by identity ({@code cedg-reference-export/v1} section 8 item 1). It may
	 * be called from any thread.
	 *
	 * @return the current immutable snapshot, {@link DxfReferenceStoreSnapshot#EMPTY} when the
	 *         document has no reference
	 */
	DxfReferenceStoreSnapshot snapshot();

	/**
	 * @param id durable identifier
	 * @return the reference with that identifier in the current snapshot, or {@code null}
	 */
	@Override
	default @CheckForNull DxfStoredReference find(DxfReferenceId id) {
		return snapshot().find(id);
	}
}
