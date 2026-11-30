/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import org.geogebra.desktop.gui.view.consprotocol.ConstructionProtocolNavigationD;
import org.geogebra.desktop.main.AppD;

/**
 * The inherited navigation bar of the Construction Protocol, with its playback state readable
 * by the DXF batch ({@code cedg-dxf-batch-import/v1} section 5.3: Construction Protocol playback
 * is suspended from the acceptance). The inherited player cannot be paused from outside, so the
 * batch is refused while a playback runs (I1, review N3). Behaviour otherwise inherited.
 */
final class GeoCeDGConstructionProtocolNavigation extends ConstructionProtocolNavigationD {

	/**
	 * @param app application
	 * @param viewID view of the navigation bar
	 */
	GeoCeDGConstructionProtocolNavigation(AppD app, int viewID) {
		super(app, viewID);
	}

	/** @return whether the automatic playback of the construction runs */
	boolean isPlaybackRunning() {
		return isPlaying();
	}
}
