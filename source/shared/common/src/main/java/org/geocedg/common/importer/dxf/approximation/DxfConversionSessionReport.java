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
import java.util.Objects;

import javax.annotation.CheckForNull;

/**
 * In-memory session report of reference operations ({@code dxf-spline-approximation.md}
 * section 9, author decision D-R1-5): the last {@value #CAPACITY} items, oldest dropped
 * first. It is not saved, not in Undo, not exported and is discarded with the document; after
 * saving and reopening, a reference is simply a reference without CeDG representation. An item
 * is an operation result or, since {@code cedg-dxf-batch-import/v1} section 14, the one
 * summary line of a DXF batch import.
 */
public final class DxfConversionSessionReport {
	/** Entries kept (bound proposed by the contract). */
	public static final int CAPACITY = 100;

	/** One item: an operation result or the summary line of a DXF batch. */
	public static final class Item {
		private final DxfConversionResult result;
		private final String summary;

		private Item(@CheckForNull DxfConversionResult result, @CheckForNull String summary) {
			this.result = result;
			this.summary = summary;
		}

		/** @return the operation result, or null for a batch summary */
		public @CheckForNull DxfConversionResult result() {
			return result;
		}

		/** @return the batch summary line, or null for an operation result */
		public @CheckForNull String summary() {
			return summary;
		}
	}

	private final Deque<Item> items = new ArrayDeque<>();

	/** @param result an operation result, success or failure */
	public synchronized void add(DxfConversionResult result) {
		push(new Item(Objects.requireNonNull(result, "result"), null));
	}

	/**
	 * @param line the one summary line of a DXF batch import ({@code cedg-dxf-batch-import/v1}
	 *            section 14)
	 */
	public synchronized void addSummary(String line) {
		push(new Item(null, Objects.requireNonNull(line, "line")));
	}

	private void push(Item item) {
		items.addLast(item);
		while (items.size() > CAPACITY) {
			items.removeFirst();
		}
	}

	/** @return operation results from the oldest to the newest, unmodifiable copy */
	public synchronized List<DxfConversionResult> entries() {
		List<DxfConversionResult> results = new ArrayList<>();
		for (Item item : items) {
			if (item.result != null) {
				results.add(item.result);
			}
		}
		return Collections.unmodifiableList(results);
	}

	/** @return every item from the oldest to the newest, unmodifiable copy */
	public synchronized List<Item> items() {
		return Collections.unmodifiableList(new ArrayList<>(items));
	}

	/** Discards every entry (document transition). */
	public synchronized void clear() {
		items.clear();
	}
}
