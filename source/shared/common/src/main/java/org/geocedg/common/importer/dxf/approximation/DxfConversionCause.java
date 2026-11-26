/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.approximation;

import org.geocedg.common.math.bspline.BSplineFitOutcome;

/**
 * Typed cause of a failed conversion or approximation of a stored DXF reference
 * ({@code dxf-spline-approximation.md} section 9). The numerical and stop causes are those of
 * the pure method ({@link BSplineFitOutcome}); the store, offer, creation and persistence
 * causes belong to this service. A failure creates nothing, adds no Undo step, leaves the
 * reference and the store unchanged and is never persisted.
 */
public enum DxfConversionCause {
	/** The reference identifier is not in the store (section 9, precondition). */
	REFERENCE_UNAVAILABLE(Category.PRECONDITION),
	/** No document store is available (session-only references, decision AX-D1). */
	STORE_UNAVAILABLE(Category.PRECONDITION),
	/**
	 * The requested operation is not offered for this reference: a convertible reference is
	 * not approximated (AX-D8), a non-convertible one is not converted, no admissible degree
	 * fits its initial knots (AX-D11), or {@code BSpline} creation is not available here
	 * (interpretation I-DXF1-6: a guard of the service for an operation the interface does not
	 * offer).
	 */
	NOT_OFFERED(Category.PRECONDITION),
	/** {@code q} outside {@code 1..7}. */
	DEGREE_OUT_OF_RANGE(Category.PRECONDITION),
	/** Tolerance not finite or not positive. */
	TOLERANCE_INVALID(Category.PRECONDITION),
	/** Tolerance below the numerical floor. */
	TOLERANCE_BELOW_NUMERICAL_FLOOR(Category.PRECONDITION),
	/** Point limit outside {@code q + 1 .. 128}. */
	POINT_LIMIT_INVALID(Category.PRECONDITION),
	/** The initial knot vector already exceeds the point limit. */
	INITIAL_KNOTS_EXCEED_POINT_LIMIT(Category.PRECONDITION),
	/** Degenerate fit sample design. */
	SAMPLE_DESIGN_DEGENERATE(Category.NUMERICAL),
	/** Numerically rank-deficient least-squares system. */
	RANK_DEFICIENT(Category.NUMERICAL),
	/** A failing span has no binary64 midpoint. */
	SPAN_NOT_SPLITTABLE(Category.NUMERICAL),
	/** A nonfinite solution, evaluation or error. */
	NONFINITE_RESULT(Category.NUMERICAL),
	/** The next round would exceed the point limit. */
	TOLERANCE_NOT_REACHED_POINT_LIMIT(Category.STOP),
	/** The round limit was reached. */
	TOLERANCE_NOT_REACHED_ROUND_LIMIT(Category.STOP),
	/** The best indicator stopped decreasing. */
	STAGNATION(Category.STOP),
	/** The work limit was consumed. */
	WORK_LIMIT_EXHAUSTED(Category.STOP),
	/** The held-out estimate (or the residual) is above the tolerance. */
	VERIFICATION_NOT_PASSED(Category.STOP),
	/** Cancelled by the user. */
	CANCELLED(Category.STOP),
	/** The family published an undefined revision or the creation batch failed. */
	CONSTRUCTION_REJECTED(Category.CREATION),
	/** The persistence self-check of section 12.3 failed. */
	PERSISTENCE_NOT_EXACT(Category.PERSISTENCE);

	/** Classes of section 9. */
	public enum Category {
		/** Checked before any computation. */
		PRECONDITION,
		/** Numerical failure of the method. */
		NUMERICAL,
		/** A stop rule of the method. */
		STOP,
		/** The construction could not be created. */
		CREATION,
		/** The created data would not persist exactly. */
		PERSISTENCE
	}

	private final Category category;

	DxfConversionCause(Category category) {
		this.category = category;
	}

	/** @return class of section 9 */
	public Category category() {
		return category;
	}

	/**
	 * @param outcome a failed outcome of the pure method
	 * @return the cause of the same name
	 * @throws IllegalArgumentException for {@link BSplineFitOutcome#SUCCESS}
	 */
	public static DxfConversionCause of(BSplineFitOutcome outcome) {
		if (outcome.isSuccess()) {
			throw new IllegalArgumentException("success is not a cause");
		}
		return valueOf(outcome.name());
	}
}
