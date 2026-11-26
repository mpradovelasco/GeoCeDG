/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.approximation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * In-memory session report of reference operations ({@code dxf-spline-approximation.md}
 * section 9, author decision D-R1-5): the last {@value #CAPACITY} results, oldest dropped
 * first. It is not saved, not in Undo, not exported and is discarded with the document; after
 * saving and reopening, a reference is simply a reference without CeDG representation.
 */
public final class DxfConversionSessionReport {
	/** Entries kept (bound proposed by the contract). */
	public static final int CAPACITY = 100;

	private final Deque<DxfConversionResult> entries = new ArrayDeque<>();

	/** @param result an operation result, success or failure */
	public synchronized void add(DxfConversionResult result) {
		entries.addLast(result);
		while (entries.size() > CAPACITY) {
			entries.removeFirst();
		}
	}

	/** @return entries from the oldest to the newest, unmodifiable copy */
	public synchronized List<DxfConversionResult> entries() {
		return Collections.unmodifiableList(new ArrayList<>(entries));
	}

	/** Discards every entry (document transition). */
	public synchronized void clear() {
		entries.clear();
	}
}
