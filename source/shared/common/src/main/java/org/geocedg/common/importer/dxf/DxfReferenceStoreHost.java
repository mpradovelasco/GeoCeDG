/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

/**
 * The document host of a store ({@code cedg-reference-store/v1} section 13): implemented by
 * the GeoCeDG application that owns the live document; a disposable preflight application
 * is no host and only validates.
 *
 * <p>The archive reader hands over the store it prepared only at the end of a successful
 * document read (section 7.1 item 1): the host keeps it in a pending slot and installs it by
 * a non-throwing swap at the commit of the document transition, never in a reload that is not
 * a document change. The writer asks the host for the store to write before the construction
 * XML.</p>
 */
public interface DxfReferenceStoreHost {

	/**
	 * Called once at the end of every successful document archive read; an archive without
	 * the entry yields {@link DxfReferenceStoreSnapshot#EMPTY}. Must not throw and must not
	 * touch the live store.
	 *
	 * @param store the prepared, completely validated store
	 */
	void referenceStorePrepared(DxfReferenceStoreSnapshot store);

	/**
	 * @return the live store to write; {@link DxfReferenceStoreSnapshot#EMPTY} writes no
	 *         entry (section 5.4)
	 */
	DxfReferenceStoreSnapshot referenceStoreToWrite();
}
