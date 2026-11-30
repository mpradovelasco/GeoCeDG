/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.awt.AWTEvent;
import java.awt.EventQueue;
import java.awt.Toolkit;
import java.util.EmptyStackException;
import java.util.Objects;

import javax.annotation.CheckForNull;
import javax.swing.SwingUtilities;

import org.geogebra.common.awt.GColor;
import org.geogebra.common.kernel.AutoColor;
import org.geogebra.common.main.App;
import org.geogebra.common.util.debug.Log;

/**
 * Isolation of the automatic-colour consumption of a native load owned by a DXF batch
 * transaction ({@code cedg-dxf-batch-import/v1} section 12.12, rows G1 and G6; DB-35).
 *
 * <p>Every consumer of the JVM-global {@link AutoColor} index is a construction mutation; a
 * native load advances it once per automatic-colour object. When the load runs on the event
 * thread inside one event owned by the transaction, with error dialogs off, and a pushed event
 * queue observes that no event at all was dispatched during it (invocation events and
 * secondary loops included), the consumption is attributed to the load alone: before the load
 * the next colour of each scheme is read without advancing it; after it, each scheme is
 * advanced through the public API until that colour is next again (the colours of a scheme are
 * pairwise distinct, so this is at most one cycle). Consumption by other documents between
 * events is preserved, and no value captured earlier is ever restored. Without the asserted
 * exclusivity nothing is compensated and the residual is reported.</p>
 */
final class GeoCeDGDxfBatchColorIsolation {

	/** Longest cycle the compensation walks (the schemes have 5 to 7 colours). */
	private static final int MAX_STEPS = 64;

	/** A load whose consumption is isolated. */
	interface Load {
		/**
		 * @throws Exception any failure of the load (propagated after the compensation)
		 */
		void run() throws Exception;
	}

	/** What the isolation did. */
	record Outcome(boolean compensated, int advanced, @CheckForNull String residual) {
	}

	/** Event queue pushed for the duration of the load: counts every dispatched event. */
	private static final class CountingQueue extends EventQueue {
		private int dispatched;

		@Override
		protected void dispatchEvent(AWTEvent event) {
			dispatched++;
			super.dispatchEvent(event);
		}

		boolean popSafely() {
			try {
				pop();
				return true;
			} catch (EmptyStackException | SecurityException failure) {
				Log.debug(failure);
				return false;
			}
		}
	}

	private GeoCeDGDxfBatchColorIsolation() {
	}

	/**
	 * Runs the load and isolates its automatic-colour consumption.
	 *
	 * @param app the document whose error dialogs are switched off during the load
	 * @param load the native load
	 * @param sink receives the outcome (also when the load fails)
	 * @throws Exception the failure of the load
	 */
	static void run(App app, Load load, java.util.function.Consumer<Outcome> sink)
			throws Exception {
		Objects.requireNonNull(load, "load");
		if (!SwingUtilities.isEventDispatchThread()) {
			try {
				load.run();
			} finally {
				sink.accept(new Outcome(false, 0, "load off the event thread"));
			}
			return;
		}
		AutoColor[] schemes = AutoColor.values();
		GColor[] next = new GColor[schemes.length];
		for (int i = 0; i < schemes.length; i++) {
			next[i] = schemes[i].getNext(false);
		}
		boolean dialogs = app.isErrorDialogsActive();
		app.setErrorDialogsActive(false);
		CountingQueue queue = new CountingQueue();
		boolean pushed = false;
		try {
			Toolkit.getDefaultToolkit().getSystemEventQueue().push(queue);
			pushed = true;
		} catch (RuntimeException failure) {
			Log.debug(failure);
		}
		try {
			load.run();
		} finally {
			boolean popped = pushed && queue.popSafely();
			app.setErrorDialogsActive(dialogs);
			sink.accept(compensate(schemes, next, pushed, popped, queue.dispatched));
		}
	}

	private static Outcome compensate(AutoColor[] schemes, GColor[] next, boolean pushed,
			boolean popped, int dispatched) {
		if (!pushed || !popped) {
			return new Outcome(false, 0, "the dispatch detector could not be installed");
		}
		if (dispatched > 0) {
			return new Outcome(false, 0, dispatched + " events dispatched during the load");
		}
		int advanced = 0;
		for (int i = 0; i < schemes.length; i++) {
			int steps = 0;
			while (!schemes[i].getNext(false).equals(next[i])) {
				if (steps++ >= MAX_STEPS) {
					return new Outcome(false, advanced, "colour of " + schemes[i] + " not found");
				}
				schemes[i].getNext(true);
				advanced++;
			}
		}
		return new Outcome(true, advanced, null);
	}
}
