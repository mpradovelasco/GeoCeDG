/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.math.bspline;

import javax.annotation.CheckForNull;

/**
 * Immutable result of one run of {@code bspline-param-lsq/v1}
 * ({@code dxf-spline-approximation.md} sections 5, 6 and 9). On success it carries the
 * polynomial approximation and its measures with their grades; on failure it carries only the
 * typed cause, the best global indicator reached with its number of control points, the
 * rounds and the work used (section 9: nothing else of a failed computation is presented).
 * The remaining counters are diagnostics of the advanced report and of the tests.
 */
public final class BSplineFitResult {
	private final BSplineFitOutcome outcome;
	private final BSplineData approximation;
	private final int degree;
	private final int pointLimit;
	private final double tolerance;
	private final double numericalFloor;
	private final int rounds;
	private final int controlPoints;
	private final double residualMax;
	private final double residualRms;
	private final double errorEstimate;
	private final double conditionEstimate;
	private final double bestIndicator;
	private final int bestIndicatorControlPoints;
	private final long evaluations;
	private final Diagnostics diagnostics;

	/** Counters of the run (advanced report and AP-11, AP-14 evidence). */
	public static final class Diagnostics {
		private final int fitSamples;
		private final int skippedRefinementPoints;
		private final int verificationPoints;
		private final int skippedVerificationPoints;
		private final int verificationRuns;
		private final int goldenSearches;
		private final double worstConditionEstimate;
		private final double smallestDiagonalRatio;

		Diagnostics(int fitSamples, int skippedRefinementPoints, int verificationPoints,
				int skippedVerificationPoints, int verificationRuns, int goldenSearches,
				double worstConditionEstimate, double smallestDiagonalRatio) {
			this.fitSamples = fitSamples;
			this.skippedRefinementPoints = skippedRefinementPoints;
			this.verificationPoints = verificationPoints;
			this.skippedVerificationPoints = skippedVerificationPoints;
			this.verificationRuns = verificationRuns;
			this.goldenSearches = goldenSearches;
			this.worstConditionEstimate = worstConditionEstimate;
			this.smallestDiagonalRatio = smallestDiagonalRatio;
		}

		/** @return fit samples of the last fit */
		public int fitSamples() {
			return fitSamples;
		}

		/** @return refinement-grid points skipped for a binary64 coincidence, all rounds */
		public int skippedRefinementPoints() {
			return skippedRefinementPoints;
		}

		/** @return points that entered the held-out verification set */
		public int verificationPoints() {
			return verificationPoints;
		}

		/** @return verification points skipped for a binary64 coincidence */
		public int skippedVerificationPoints() {
			return skippedVerificationPoints;
		}

		/** @return times the verification set was evaluated (0 or 1) */
		public int verificationRuns() {
			return verificationRuns;
		}

		/** @return golden-section searches of the verification */
		public int goldenSearches() {
			return goldenSearches;
		}

		/** @return largest condition estimate over all fits (diagnostic) */
		public double worstConditionEstimate() {
			return worstConditionEstimate;
		}

		/** @return smallest {@code min |R_ii| / max |R_ii|} over all solved fits */
		public double smallestDiagonalRatio() {
			return smallestDiagonalRatio;
		}
	}

	BSplineFitResult(BSplineFitOutcome outcome, BSplineData approximation, int degree,
			int pointLimit, double tolerance, double numericalFloor, int rounds,
			int controlPoints, double residualMax, double residualRms, double errorEstimate,
			double conditionEstimate, double bestIndicator, int bestIndicatorControlPoints,
			long evaluations, Diagnostics diagnostics) {
		this.outcome = outcome;
		this.approximation = approximation;
		this.degree = degree;
		this.pointLimit = pointLimit;
		this.tolerance = tolerance;
		this.numericalFloor = numericalFloor;
		this.rounds = rounds;
		this.controlPoints = controlPoints;
		this.residualMax = residualMax;
		this.residualRms = residualRms;
		this.errorEstimate = errorEstimate;
		this.conditionEstimate = conditionEstimate;
		this.bestIndicator = bestIndicator;
		this.bestIndicatorControlPoints = bestIndicatorControlPoints;
		this.evaluations = evaluations;
		this.diagnostics = diagnostics;
	}

	/** @return success or the typed cause */
	public BSplineFitOutcome outcome() {
		return outcome;
	}

	/** @return whether the run succeeded */
	public boolean isSuccess() {
		return outcome.isSuccess();
	}

	/** @return polynomial approximation of degree {@code q}, or null unless successful */
	public @CheckForNull BSplineData approximation() {
		return approximation;
	}

	/** @return requested degree {@code q} */
	public int degree() {
		return degree;
	}

	/** @return requested point limit {@code N_A} */
	public int pointLimit() {
		return pointLimit;
	}

	/** @return requested tolerance {@code epsilon} */
	public double tolerance() {
		return tolerance;
	}

	/** @return numerical floor {@code eps_floor} of the source (section 8) */
	public double numericalFloor() {
		return numericalFloor;
	}

	/** @return fits performed; the initial fit is round 1 (interpretation I-DXF1-1) */
	public int rounds() {
		return rounds;
	}

	/** @return control points of the last fit, or of the initial vector before any fit */
	public int controlPoints() {
		return controlPoints;
	}

	/** @return sample residual maximum, grade {@code SAMPLE_RESIDUAL}; NaN before a fit */
	public double residualMax() {
		return residualMax;
	}

	/** @return sample residual root mean square, grade {@code SAMPLE_RESIDUAL} */
	public double residualRms() {
		return residualRms;
	}

	/** @return held-out estimate, grade {@code ESTIMATED}; NaN unless verified */
	public double errorEstimate() {
		return errorEstimate;
	}

	/**
	 * @return condition estimate {@code max |R_ii| / min |R_ii|} of the last fit; 1 when no
	 *         system is solved (interpretation I-DXF1-2); a diagnostic, never a guarantee
	 */
	public double conditionEstimate() {
		return conditionEstimate;
	}

	/** @return best global indicator reached; infinite before a fit */
	public double bestIndicator() {
		return bestIndicator;
	}

	/** @return control points of the fit with the best indicator */
	public int bestIndicatorControlPoints() {
		return bestIndicatorControlPoints;
	}

	/** @return evaluations of the source and of the fits consumed */
	public long evaluations() {
		return evaluations;
	}

	/** @return counters of the run */
	public Diagnostics diagnostics() {
		return diagnostics;
	}

	@Override
	public String toString() {
		return "BSplineFitResult[" + outcome + " q=" + degree + " rounds=" + rounds
				+ " points=" + controlPoints + " residualMax=" + residualMax + " estimate="
				+ errorEstimate + " best=" + bestIndicator + "@" + bestIndicatorControlPoints
				+ " work=" + evaluations + "]";
	}
}
