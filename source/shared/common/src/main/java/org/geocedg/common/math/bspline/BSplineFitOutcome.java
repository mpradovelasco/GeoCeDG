/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.math.bspline;

/**
 * Outcome of one run of {@code bspline-param-lsq/v1}: success or exactly one typed cause of
 * {@code dxf-spline-approximation.md} section 9 that the pure method can produce. The causes
 * that need the store, the document or the family ({@code REFERENCE_UNAVAILABLE},
 * {@code STORE_UNAVAILABLE}, {@code CONSTRUCTION_REJECTED}, {@code PERSISTENCE_NOT_EXACT})
 * belong to the creation service.
 */
public enum BSplineFitOutcome {
	/** Every span indicator, the sample residual and the held-out estimate are within tolerance. */
	SUCCESS(Category.SUCCESS),
	/** {@code q} outside {@code 1..7}. */
	DEGREE_OUT_OF_RANGE(Category.PRECONDITION),
	/** Tolerance not finite or not positive. */
	TOLERANCE_INVALID(Category.PRECONDITION),
	/** Tolerance below {@code eps_floor} (section 8). */
	TOLERANCE_BELOW_NUMERICAL_FLOOR(Category.PRECONDITION),
	/** {@code N_A} outside {@code q + 1 .. 128}. */
	POINT_LIMIT_INVALID(Category.PRECONDITION),
	/** The initial knot vector of section 5.4 already needs more than {@code N_A} points. */
	INITIAL_KNOTS_EXCEED_POINT_LIMIT(Category.PRECONDITION),
	/** A fit sample fails {@code alpha < u_i < beta} or two samples coincide (section 5.5). */
	SAMPLE_DESIGN_DEGENERATE(Category.NUMERICAL),
	/** {@code |R_jj| <= rho_rank * max |R_ii|} (section 5.6). */
	RANK_DEFICIENT(Category.NUMERICAL),
	/** A span to bisect has no binary64 midpoint strictly inside (section 5.7). */
	SPAN_NOT_SPLITTABLE(Category.NUMERICAL),
	/** A solved coordinate, an evaluation or an error is not finite. */
	NONFINITE_RESULT(Category.NUMERICAL),
	/** The next round would exceed {@code N_A} control points. */
	TOLERANCE_NOT_REACHED_POINT_LIMIT(Category.STOP),
	/** {@code R_MAX} rounds completed. */
	TOLERANCE_NOT_REACHED_ROUND_LIMIT(Category.STOP),
	/** The best global indicator did not strictly decrease for {@code STAG} rounds. */
	STAGNATION(Category.STOP),
	/** {@code W_EVAL_MAX} evaluations consumed. */
	WORK_LIMIT_EXHAUSTED(Category.STOP),
	/** Every span indicator within tolerance but the held-out estimate (or residual) above. */
	VERIFICATION_NOT_PASSED(Category.STOP),
	/** Cancelled by the caller. */
	CANCELLED(Category.STOP);

	/** Classes of section 9. */
	public enum Category {
		/** The run succeeded. */
		SUCCESS,
		/** Checked before any fit. */
		PRECONDITION,
		/** Numerical failure of the design, the solver or the evaluation. */
		NUMERICAL,
		/** A stop rule of section 5.8. */
		STOP
	}

	private final Category category;

	BSplineFitOutcome(Category category) {
		this.category = category;
	}

	/** @return class of section 9 */
	public Category category() {
		return category;
	}

	/** @return whether this is {@link #SUCCESS} */
	public boolean isSuccess() {
		return this == SUCCESS;
	}
}
