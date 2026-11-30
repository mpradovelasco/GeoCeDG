/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * JVM-wide registry of the open DXF batch transactions ({@code cedg-dxf-batch-import/v1}
 * section 12.11): the central guard of the GeoCeDG application consults it for its own
 * document, and every GeoCeDG key dispatcher of the process (every window and every hidden
 * helper) consults it for any document, so that no shortcut acts and no dialog is hidden by
 * the inherited Escape handling while a batch is open.
 */
final class GeoCeDGDxfBatchGuard {

	private static final Set<AppGeoCeDG> OPEN = Collections.newSetFromMap(new IdentityHashMap<>());

	private GeoCeDGDxfBatchGuard() {
	}

	/** @param app document whose batch opens (from the acceptance to the terminal state) */
	static synchronized void open(AppGeoCeDG app) {
		OPEN.add(app);
	}

	/** @param app document whose batch reached its terminal state */
	static synchronized void close(AppGeoCeDG app) {
		OPEN.remove(app);
	}

	/**
	 * @param app document
	 * @return whether a batch of that document is open
	 */
	static synchronized boolean isOpen(AppGeoCeDG app) {
		return OPEN.contains(app);
	}

	/** @return whether a batch of any document of the process is open */
	static synchronized boolean isAnyOpen() {
		return !OPEN.isEmpty();
	}
}
