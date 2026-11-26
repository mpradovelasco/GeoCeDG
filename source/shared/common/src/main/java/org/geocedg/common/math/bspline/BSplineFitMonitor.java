/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.math.bspline;

/**
 * Cancellation and progress of one run of {@code bspline-param-lsq/v1}
 * ({@code dxf-spline-approximation.md} sections 5.8 and 13.1). Cancellation is polled before
 * every evaluation of the source or of the fit, before the work limit, so that
 * {@code CANCELLED} wins over {@code WORK_LIMIT_EXHAUSTED}. Progress is reported after each
 * completed fit. Neither changes the computed data.
 */
public interface BSplineFitMonitor {
	/** A monitor that never cancels and ignores progress. */
	BSplineFitMonitor NONE = () -> false;

	/** @return whether the caller asked to stop; polled before every evaluation */
	boolean isCancelled();

	/**
	 * Called after each completed fit.
	 *
	 * @param round number of the fit, starting at 1
	 * @param controlPoints control points of that fit
	 * @param globalIndicator maximum of its span indicators
	 */
	default void roundCompleted(int round, int controlPoints, double globalIndicator) {
		// progress is optional
	}
}
