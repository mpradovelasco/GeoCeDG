/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;

import javax.swing.JComponent;

import org.geogebra.common.euclidian.EuclidianView;
import org.geogebra.desktop.euclidian.EuclidianViewTransferHandler;

/**
 * The inherited drop route of a Graphics view (images, text, PlotPanel copies, CAS cells),
 * consulted against the central transaction guard ({@code cedg-dxf-batch-import/v1} section
 * 12.11, DB-33; gate review F4): while the document is locked by a DXF batch or by the Insert
 * File isolation nothing is accepted, so no drop can create objects or store an Undo state
 * beside the transaction. Otherwise the inherited behaviour is unchanged.
 */
final class GeoCeDGEuclidianViewTransferHandler extends EuclidianViewTransferHandler {
	private static final long serialVersionUID = 1L;

	private final transient AppGeoCeDG app;

	/**
	 * @param view the Graphics view whose panel receives the drops
	 */
	GeoCeDGEuclidianViewTransferHandler(EuclidianView view) {
		super(view);
		this.app = (AppGeoCeDG) view.getApplication();
	}

	@Override
	public boolean canImport(JComponent component, DataFlavor[] flavors) {
		return !app.isDocumentLocked() && super.canImport(component, flavors);
	}

	@Override
	public boolean importData(JComponent component, Transferable transferable) {
		if (app.isDocumentLocked()) {
			app.showInsertionMessage(app.documentLockText());
			return false;
		}
		return super.importData(component, transferable);
	}
}
