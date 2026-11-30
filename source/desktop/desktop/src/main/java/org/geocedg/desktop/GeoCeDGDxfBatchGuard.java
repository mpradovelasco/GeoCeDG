/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * JVM-wide registry of the open DXF batch transactions ({@code cedg-dxf-batch-import/v1}
 * sections 5.3 and 12.11): the central guard of the GeoCeDG application consults it for its
 * own document, and every GeoCeDG key dispatcher of the process (every window and every hidden
 * helper) consults it for any document, so that no shortcut acts and no dialog is hidden by
 * the inherited Escape handling while a batch is open. Each entry holds the transaction token
 * of the document's open batch: the per-document generation against which every event of a
 * batch is checked, and the only key that may close the entry.
 */
final class GeoCeDGDxfBatchGuard {

	private static final Map<AppGeoCeDG, Long> OPEN = new IdentityHashMap<>();

	private GeoCeDGDxfBatchGuard() {
	}

	/**
	 * @param app document whose batch opens (from the acceptance to the terminal state)
	 * @param token the batch's transaction token
	 * @return whether it opened; false when another batch of the document is open
	 */
	static synchronized boolean open(AppGeoCeDG app, long token) {
		if (OPEN.containsKey(app)) {
			return false;
		}
		OPEN.put(app, token);
		return true;
	}

	/**
	 * Closes the entry only when it belongs to the given token, so that a refused or stale
	 * batch never closes the guard of the open one.
	 *
	 * @param app document whose batch reached its terminal state
	 * @param token the batch's transaction token
	 */
	static synchronized void close(AppGeoCeDG app, long token) {
		Long current = OPEN.get(app);
		if (current != null && current == token) {
			OPEN.remove(app);
		}
	}

	/**
	 * @param app document
	 * @param token a transaction token
	 * @return whether the token is the current generation of the document's open batch
	 */
	static synchronized boolean isCurrent(AppGeoCeDG app, long token) {
		Long current = OPEN.get(app);
		return current != null && current == token;
	}

	/**
	 * @param app document
	 * @return whether a batch of that document is open
	 */
	static synchronized boolean isOpen(AppGeoCeDG app) {
		return OPEN.containsKey(app);
	}

	/** @return whether a batch of any document of the process is open */
	static synchronized boolean isAnyOpen() {
		return !OPEN.isEmpty();
	}
}
