/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.math.bspline;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Approximation method {@code bspline-param-lsq/v1} of {@code dxf-spline-approximation.md}
 * section 5: a polynomial B-spline {@code A} of degree {@code q} that approximates the
 * (possibly rational) source curve {@code C} in the same parameter {@code u} on the same
 * domain, by least squares with fixed endpoints, Householder QR without pivoting, the knot
 * strategy {@code source-knots-bisection/v1}, adaptive refinement, and three disjoint measure
 * sets: the fit samples ({@code uniform-2q2/v1}), the refinement grid ({@code midgrid-4q4/v1})
 * and the held-out verification set ({@code heldout-midgrid-8q8-golden40/v1}), evaluated once
 * on the final candidate.
 *
 * <p><b>Determinism (section 15).</b> binary64 only, without fused multiply-add,
 * parallelism, {@code Math.pow}, {@code hypot} or transcendental functions (only
 * {@code + - * /} and {@code Math.sqrt}); fixed order of samples, rows, columns, reflectors,
 * back substitution, bisections and golden-section iterations; no dependence on view, time or
 * caller. Every evaluation of {@code C} and {@code A} is the homogeneous de Boor algorithm of
 * {@link BSplineEvaluation}; the basis values use the span lookup of {@link BSplineData} and
 * the Cox-de Boor recurrence of {@link BSplineBasis}. Operations on exact zeros outside the
 * band of the matrix are skipped; they would not change any value.</p>
 *
 * <p><b>Interpretations</b> where the contract is silent, measured by MAINT-A-DXF1-S0 (P-1 to
 * P-3) and recorded for the author: I-DXF1-1 a round is a fit and the initial fit is round 1;
 * the stagnation count compares each round with the best indicator so far. I-DXF1-2 when no
 * unknown is left ({@code m - 1 = 0}) the condition estimate is 1. I-DXF1-3 a point of the
 * verification grid is a local maximum when its left neighbour is strictly smaller and its
 * right neighbour is not larger; the end points compare with their single neighbour and their
 * bracket ends at the span end; golden-section points that coincide with a fit sample, a
 * refinement point or a knot steer the search but do not join the set. I-DXF1-4 preconditions
 * are checked in the order of the table of section 9.</p>
 *
 * <p>The method never throws for admissible input: every failure is a typed
 * {@link BSplineFitOutcome}. The constants are read from a
 * {@link BSplineParamLsqConstants} instance (candidates pending the author's decision).</p>
 */
public final class BSplineParamLsq {
	/** Method identifier. */
	public static final String METHOD = "bspline-param-lsq/v1";
	/** Knot strategy identifier (sections 5.4 and 5.7). */
	public static final String KNOT_STRATEGY = "source-knots-bisection/v1";
	/** Sample rule identifier (section 5.5). */
	public static final String SAMPLE_RULE = "uniform-2q2/v1";
	/** Refinement rule identifier (section 5.7). */
	public static final String REFINEMENT_RULE = "midgrid-4q4/v1";
	/** Verification rule identifier (section 6.2). */
	public static final String VERIFICATION_RULE = "heldout-midgrid-8q8-golden40/v1";
	/** {@code (sqrt(5) - 1) / 2} rounded to binary64, written as a literal. */
	private static final double GOLDEN_RATIO = 0.6180339887498949;

	private BSplineParamLsq() {
	}

	/**
	 * @param data source data
	 * @return {@code S = max_i max(|x_i|, |y_i|)}
	 */
	public static double scale(BSplineData data) {
		double s = 0;
		for (int i = 0; i < data.controlPointCount(); i++) {
			s = Math.max(s, Math.max(Math.abs(data.x(i)), Math.abs(data.y(i))));
		}
		return s;
	}

	/**
	 * @param data source data
	 * @return {@code max(1, w_max / w_min)} over the effective weights
	 */
	public static double weightRatio(BSplineData data) {
		double min = Double.POSITIVE_INFINITY;
		double max = 0;
		for (int i = 0; i < data.controlPointCount(); i++) {
			min = Math.min(min, data.weight(i));
			max = Math.max(max, data.weight(i));
		}
		return Math.max(1, max / min);
	}

	/**
	 * @param data source data
	 * @param constants constant set
	 * @return {@code eps_floor = factor * S * max(1, w_max / w_min)} (section 8)
	 */
	public static double numericalFloor(BSplineData data, BSplineParamLsqConstants constants) {
		return constants.floorFactor() * scale(data) * weightRatio(data);
	}

	/**
	 * @param data source data
	 * @return diagonal of the bounding box of the control polygon
	 */
	public static double controlPolygonDiagonal(BSplineData data) {
		double minX = Double.POSITIVE_INFINITY;
		double minY = Double.POSITIVE_INFINITY;
		double maxX = Double.NEGATIVE_INFINITY;
		double maxY = Double.NEGATIVE_INFINITY;
		for (int i = 0; i < data.controlPointCount(); i++) {
			minX = Math.min(minX, data.x(i));
			maxX = Math.max(maxX, data.x(i));
			minY = Math.min(minY, data.y(i));
			maxY = Math.max(maxY, data.y(i));
		}
		double dx = maxX - minX;
		double dy = maxY - minY;
		return Math.sqrt(dx * dx + dy * dy);
	}

	/**
	 * @param data source data
	 * @param constants constant set
	 * @return the dialog proposal {@code max(10^-6 * diag, 2 * eps_floor)} (section 8)
	 */
	public static double proposedTolerance(BSplineData data,
			BSplineParamLsqConstants constants) {
		return Math.max(constants.proposalRelativeFactor() * controlPolygonDiagonal(data),
				constants.proposalFloorMultiple() * numericalFloor(data, constants));
	}

	/**
	 * @param data source data
	 * @param constants constant set
	 * @return whether the floor term decides the proposal (the dialog shows a notice)
	 */
	public static boolean floorDecidesProposal(BSplineData data,
			BSplineParamLsqConstants constants) {
		return constants.proposalFloorMultiple() * numericalFloor(data, constants)
				> constants.proposalRelativeFactor() * controlPolygonDiagonal(data);
	}

	/**
	 * Initial knot vector of section 5.4: clamped ends of multiplicity {@code q + 1} at
	 * {@code a} and {@code b}; each distinct interior source knot of multiplicity {@code k}
	 * (continuity {@code c = p - k}) with multiplicity {@code max(1, q - c)}.
	 *
	 * @param source source data
	 * @param q degree of the approximation, {@code 1..7}
	 * @return the knot vector
	 */
	public static double[] initialKnots(BSplineData source, int q) {
		int p = source.degree();
		double a = source.domainStart();
		double b = source.domainEnd();
		List<Double> knots = new ArrayList<>();
		for (int i = 0; i <= q; i++) {
			knots.add(a);
		}
		for (BSplineInteriorKnot knot : source.interiorKnots()) {
			int continuity = p - knot.multiplicity();
			int entries = Math.max(1, q - continuity);
			for (int k = 0; k < entries; k++) {
				knots.add(knot.value());
			}
		}
		for (int i = 0; i <= q; i++) {
			knots.add(b);
		}
		double[] out = new double[knots.size()];
		for (int i = 0; i < out.length; i++) {
			out[i] = knots.get(i);
		}
		return out;
	}

	/**
	 * @param source source data
	 * @param q degree of the approximation
	 * @return control points needed by the initial knot vector
	 */
	public static int initialControlPointCount(BSplineData source, int q) {
		return initialKnots(source, q).length - q - 1;
	}

	/**
	 * Offer rule of sections 4.1 and 5.4 (decision AX-D11): the operation Approximate is
	 * offered only when the initial knot vector fits in {@code N_A} for some admissible degree.
	 *
	 * @param source source data
	 * @param pointLimit point limit {@code N_A}
	 * @return whether some {@code q} in {@code 1..7} fits
	 */
	public static boolean isApproximableWithSomeDegree(BSplineData source, int pointLimit) {
		for (int q = BSplineParamLsqConstants.MIN_DEGREE;
				q <= BSplineParamLsqConstants.MAX_DEGREE; q++) {
			if (initialControlPointCount(source, q) <= pointLimit) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Runs the method.
	 *
	 * @param source validated data of the reference (its {@code data}, effective weights)
	 * @param degree degree {@code q}
	 * @param tolerance tolerance {@code epsilon}, model units of the document
	 * @param pointLimit point limit {@code N_A}
	 * @param constants constant set
	 * @param monitor cancellation and progress
	 * @return typed result; never throws for any degree, tolerance or point limit
	 */
	public static BSplineFitResult approximate(BSplineData source, int degree,
			double tolerance, int pointLimit, BSplineParamLsqConstants constants,
			BSplineFitMonitor monitor) {
		return approximate(source, degree, tolerance, pointLimit, constants, monitor, null);
	}

	/**
	 * Test entry point with an audit of the measure sets and the AP-11 design injection.
	 *
	 * @param audit audit receiving the sets, or null
	 * @return typed result
	 */
	static BSplineFitResult approximate(BSplineData source, int degree, double tolerance,
			int pointLimit, BSplineParamLsqConstants constants, BSplineFitMonitor monitor,
			Audit audit) {
		Run run = new Run(Objects.requireNonNull(source, "source"), degree, tolerance,
				pointLimit, Objects.requireNonNull(constants, "constants"),
				Objects.requireNonNull(monitor, "monitor"), audit);
		BSplineFitOutcome outcome;
		try {
			outcome = run.execute();
		} catch (Stop stop) {
			outcome = stop.outcome;
		}
		return run.result(outcome);
	}

	/** Test audit of the three measure sets of the final candidate (AP-14, AP-11). */
	static final class Audit {
		/** When set, the samples of spans {@code 1..q+1} are left out of the system (AP-11). */
		boolean dropSamplesOfSpansOneToQPlusOne;
		/** Fit samples of the last fit, per span. */
		double[][] fitSamples;
		/** Refinement-grid points kept in the last fit, per span. */
		double[][] refinementPoints;
		/** Points of the held-out verification set, in evaluation order. */
		final List<Double> verificationPoints = new ArrayList<>();
		/** Fit evaluations of the source and approximation performed after verification. */
		int evaluationsAfterVerification;
	}

	private static final class Stop extends Exception {
		private static final long serialVersionUID = 1L;
		private final BSplineFitOutcome outcome;

		Stop(BSplineFitOutcome outcome) {
			super(null, null, false, false);
			this.outcome = outcome;
		}
	}

	/** One fit of one knot vector. */
	private static final class Fit {
		double[] breaks;
		double[][] samples;
		double[][] refinement;
		double[] spanIndicators;
		double globalIndicator;
		double residualMax;
		double residualRms;
		double condition;
		BSplineData data;
	}

	private static final class Run {
		private final BSplineData source;
		private final int q;
		private final double tolerance;
		private final int pointLimit;
		private final BSplineParamLsqConstants constants;
		private final BSplineFitMonitor monitor;
		private final Audit audit;
		private double floor = Double.NaN;
		private long evaluations;
		private int rounds;
		private int controlPoints;
		private double residualMax = Double.NaN;
		private double residualRms = Double.NaN;
		private double errorEstimate = Double.NaN;
		private double condition = Double.NaN;
		private double best = Double.POSITIVE_INFINITY;
		private int bestControlPoints;
		private BSplineData approximation;
		private int fitSamples;
		private int skippedRefinement;
		private int verificationPoints;
		private int skippedVerification;
		private int verificationRuns;
		private int goldenSearches;
		private double worstCondition = Double.NaN;
		private double smallestRatio = Double.POSITIVE_INFINITY;
		private boolean verified;

		Run(BSplineData source, int q, double tolerance, int pointLimit,
				BSplineParamLsqConstants constants, BSplineFitMonitor monitor, Audit audit) {
			this.source = source;
			this.q = q;
			this.tolerance = tolerance;
			this.pointLimit = pointLimit;
			this.constants = constants;
			this.monitor = monitor;
			this.audit = audit;
		}

		BSplineFitResult result(BSplineFitOutcome outcome) {
			return new BSplineFitResult(outcome, outcome.isSuccess() ? approximation : null, q,
					pointLimit, tolerance, floor, rounds, controlPoints, residualMax,
					residualRms, errorEstimate, condition, best, bestControlPoints, evaluations,
					new BSplineFitResult.Diagnostics(fitSamples, skippedRefinement,
							verificationPoints, skippedVerification, verificationRuns,
							goldenSearches, worstCondition, smallestRatio));
		}

		BSplineFitOutcome execute() throws Stop {
			floor = numericalFloor(source, constants);
			if (q < BSplineParamLsqConstants.MIN_DEGREE
					|| q > BSplineParamLsqConstants.MAX_DEGREE) {
				return BSplineFitOutcome.DEGREE_OUT_OF_RANGE;
			}
			if (!(tolerance > 0) || !Double.isFinite(tolerance)) {
				return BSplineFitOutcome.TOLERANCE_INVALID;
			}
			if (tolerance < floor) {
				return BSplineFitOutcome.TOLERANCE_BELOW_NUMERICAL_FLOOR;
			}
			if (pointLimit < q + 1 || pointLimit > BSplineParamLsqConstants.MAX_POINT_LIMIT) {
				return BSplineFitOutcome.POINT_LIMIT_INVALID;
			}
			double[] knots = initialKnots(source, q);
			controlPoints = knots.length - q - 1;
			if (controlPoints > pointLimit) {
				return BSplineFitOutcome.INITIAL_KNOTS_EXCEED_POINT_LIMIT;
			}
			int stale = 0;
			for (int round = 1;; round++) {
				Fit fit = fit(knots);
				rounds = round;
				controlPoints = fit.data.controlPointCount();
				residualMax = fit.residualMax;
				residualRms = fit.residualRms;
				condition = fit.condition;
				if (fit.globalIndicator < best) {
					best = fit.globalIndicator;
					bestControlPoints = controlPoints;
					stale = 0;
				} else {
					stale++;
				}
				monitor.roundCompleted(round, controlPoints, fit.globalIndicator);
				int failing = 0;
				for (double indicator : fit.spanIndicators) {
					if (indicator > tolerance) {
						failing++;
					}
				}
				if (failing == 0) {
					errorEstimate = verify(fit);
					if (residualMax <= tolerance && errorEstimate <= tolerance) {
						approximation = fit.data;
						return BSplineFitOutcome.SUCCESS;
					}
					return BSplineFitOutcome.VERIFICATION_NOT_PASSED;
				}
				if (stale >= constants.stagnationRounds()) {
					return BSplineFitOutcome.STAGNATION;
				}
				if (round >= constants.roundLimit()) {
					return BSplineFitOutcome.TOLERANCE_NOT_REACHED_ROUND_LIMIT;
				}
				if (controlPoints + failing > pointLimit) {
					return BSplineFitOutcome.TOLERANCE_NOT_REACHED_POINT_LIMIT;
				}
				knots = refine(knots, fit);
			}
		}

		private BSplinePoint evaluate(BSplineData data, double u) throws Stop {
			if (monitor.isCancelled()) {
				throw new Stop(BSplineFitOutcome.CANCELLED);
			}
			if (evaluations >= constants.workLimit()) {
				throw new Stop(BSplineFitOutcome.WORK_LIMIT_EXHAUSTED);
			}
			evaluations++;
			if (verified && audit != null) {
				audit.evaluationsAfterVerification++;
			}
			BSplinePoint point = BSplineEvaluation.point(data, u);
			if (!point.isOk() || !Double.isFinite(point.x()) || !Double.isFinite(point.y())) {
				throw new Stop(BSplineFitOutcome.NONFINITE_RESULT);
			}
			return point;
		}

		private static double distance(double cx, double cy, BSplinePoint a) throws Stop {
			double dx = cx - a.x();
			double dy = cy - a.y();
			double e = Math.sqrt(dx * dx + dy * dy);
			if (!Double.isFinite(e)) {
				throw new Stop(BSplineFitOutcome.NONFINITE_RESULT);
			}
			return e;
		}

		private double error(BSplineData fitted, double u) throws Stop {
			BSplinePoint c = evaluate(source, u);
			return distance(c.x(), c.y(), evaluate(fitted, u));
		}

		private Fit fit(double[] knots) throws Stop {
			Fit fit = new Fit();
			fit.breaks = distinct(knots);
			int spanCount = fit.breaks.length - 1;
			int kFit = BSplineParamLsqConstants.fitSamples(q);
			fit.samples = new double[spanCount][kFit];
			for (int s = 0; s < spanCount; s++) {
				double alpha = fit.breaks[s];
				double beta = fit.breaks[s + 1];
				double width = beta - alpha;
				for (int i = 1; i <= kFit; i++) {
					double u = alpha + width * ((double) i / (kFit + 1));
					if (!(alpha < u && u < beta) || i > 1 && !(fit.samples[s][i - 2] < u)) {
						throw new Stop(BSplineFitOutcome.SAMPLE_DESIGN_DEGENERATE);
					}
					fit.samples[s][i - 1] = u;
				}
			}
			int m = knots.length - q - 2;
			double[] xs = new double[m + 1];
			double[] ys = new double[m + 1];
			xs[0] = source.x(0);
			ys[0] = source.y(0);
			xs[m] = source.x(source.controlPointCount() - 1);
			ys[m] = source.y(source.controlPointCount() - 1);
			double[][] cx = new double[spanCount][kFit];
			double[][] cy = new double[spanCount][kFit];
			for (int s = 0; s < spanCount; s++) {
				for (int i = 0; i < kFit; i++) {
					BSplinePoint c = evaluate(source, fit.samples[s][i]);
					cx[s][i] = c.x();
					cy[s][i] = c.y();
				}
			}
			if (m - 1 > 0) {
				solve(knots, m, fit, cx, cy, xs, ys);
			} else {
				fit.condition = 1;
			}
			BSplineValidation validation = BSplineData.validate(q, knots, xs, ys, null,
					BSplineExactConversion.FAMILY_LIMITS);
			if (!validation.isValid()) {
				if (validation.cause() == BSplineDataCause.NONFINITE_DATA) {
					throw new Stop(BSplineFitOutcome.NONFINITE_RESULT);
				}
				throw new IllegalStateException("approximation outside the family: "
						+ validation.cause());
			}
			fit.data = validation.data();
			fitSamples = spanCount * kFit;
			measure(fit, cx, cy);
			if (audit != null) {
				audit.fitSamples = fit.samples;
				audit.refinementPoints = fit.refinement;
			}
			return fit;
		}

		/** Sample residual, then the refinement grid; sums in increasing {@code u}. */
		private void measure(Fit fit, double[][] cx, double[][] cy) throws Stop {
			int spanCount = fit.breaks.length - 1;
			fit.spanIndicators = new double[spanCount];
			double sum = 0;
			int count = 0;
			double max = 0;
			for (int s = 0; s < spanCount; s++) {
				double spanMax = 0;
				for (int i = 0; i < fit.samples[s].length; i++) {
					double e = distance(cx[s][i], cy[s][i],
							evaluate(fit.data, fit.samples[s][i]));
					spanMax = Math.max(spanMax, e);
					sum += e * e;
					count++;
				}
				max = Math.max(max, spanMax);
				fit.spanIndicators[s] = spanMax;
			}
			fit.residualMax = max;
			fit.residualRms = Math.sqrt(sum / count);
			int kRef = BSplineParamLsqConstants.refinementPoints(q);
			fit.refinement = new double[spanCount][];
			for (int s = 0; s < spanCount; s++) {
				double alpha = fit.breaks[s];
				double beta = fit.breaks[s + 1];
				double width = beta - alpha;
				double[] grid = new double[kRef];
				int kept = 0;
				for (int j = 1; j <= kRef; j++) {
					double g = alpha + width * ((j - 0.5) / kRef);
					if (!(alpha < g && g < beta) || contains(fit.samples[s], g)) {
						skippedRefinement++;
						continue;
					}
					grid[kept++] = g;
					fit.spanIndicators[s] = Math.max(fit.spanIndicators[s], error(fit.data, g));
				}
				fit.refinement[s] = Arrays.copyOf(grid, kept);
			}
			fit.globalIndicator = 0;
			for (double indicator : fit.spanIndicators) {
				fit.globalIndicator = Math.max(fit.globalIndicator, indicator);
			}
		}

		/** Rows, columns and the Householder solve of section 5.6. */
		private void solve(double[] knots, int m, Fit fit, double[][] cx, double[][] cy,
				double[] xs, double[] ys) throws Stop {
			BSplineData spans = BSplineData.trusted(q, knots, new double[m + 1],
					new double[m + 1], null);
			int columns = m - 1;
			List<double[]> rowList = new ArrayList<>();
			List<Integer> rowSpans = new ArrayList<>();
			List<double[]> rowRhs = new ArrayList<>();
			for (int s = 0; s < fit.samples.length; s++) {
				if (audit != null && audit.dropSamplesOfSpansOneToQPlusOne && s >= 1
						&& s <= q + 1) {
					continue;
				}
				for (int i = 0; i < fit.samples[s].length; i++) {
					double u = fit.samples[s][i];
					int span = spans.findSpan(u).spanKnotIndex();
					double[] basis = BSplineBasis.values(knots, q, span, u);
					double ex = cx[s][i];
					double ey = cy[s][i];
					for (int k = 0; k <= q; k++) {
						int index = span - q + k;
						if (index == 0) {
							ex = ex - basis[k] * xs[0];
							ey = ey - basis[k] * ys[0];
						} else if (index == m) {
							ex = ex - basis[k] * xs[m];
							ey = ey - basis[k] * ys[m];
						}
					}
					rowList.add(basis);
					rowSpans.add(span);
					rowRhs.add(new double[] {ex, ey});
				}
			}
			int rows = rowList.size();
			if (rows < columns) {
				throw new Stop(BSplineFitOutcome.RANK_DEFICIENT);
			}
			double[][] a = new double[rows][columns];
			double[] rx = new double[rows];
			double[] ry = new double[rows];
			int[] firstColumn = new int[rows];
			int[] lastColumn = new int[rows];
			for (int r = 0; r < rows; r++) {
				int span = rowSpans.get(r);
				double[] basis = rowList.get(r);
				firstColumn[r] = Integer.MAX_VALUE;
				lastColumn[r] = -1;
				for (int k = 0; k <= q; k++) {
					int index = span - q + k;
					if (index > 0 && index < m) {
						a[r][index - 1] = basis[k];
						firstColumn[r] = Math.min(firstColumn[r], index - 1);
						lastColumn[r] = Math.max(lastColumn[r], index - 1);
					}
				}
				rx[r] = rowRhs.get(r)[0];
				ry[r] = rowRhs.get(r)[1];
			}
			householder(a, rx, ry, firstColumn, lastColumn, fit);
			for (int k = 0; k < columns; k++) {
				if (!Double.isFinite(rx[k]) || !Double.isFinite(ry[k])) {
					throw new Stop(BSplineFitOutcome.NONFINITE_RESULT);
				}
				xs[k + 1] = rx[k];
				ys[k + 1] = ry[k];
			}
		}

		/**
		 * Householder QR without pivoting, fixed column order, reflector
		 * {@code v = x + s|x|e_1} with {@code s = +1} when {@code x_1 >= 0}, two right-hand
		 * sides, rank guard, back substitution. Overwrites the first entries of {@code rx} and
		 * {@code ry} with the solution. Rows are in increasing {@code u}, so the non-zero rows
		 * of each column and the non-zero columns of each row form nondecreasing envelopes;
		 * products with exact zeros outside them are skipped.
		 */
		private void householder(double[][] a, double[] rx, double[] ry, int[] firstColumn,
				int[] lastColumn, Fit fit) throws Stop {
			int rows = a.length;
			int columns = a[0].length;
			int[] lastRow = new int[columns];
			Arrays.fill(lastRow, -1);
			for (int r = 0; r < rows; r++) {
				for (int c = Math.max(0, firstColumn[r]); c <= lastColumn[r]; c++) {
					lastRow[c] = r;
				}
			}
			for (int c = 1; c < columns; c++) {
				lastRow[c] = Math.max(lastRow[c], lastRow[c - 1]);
			}
			int[] lastColumnOfRow = lastColumn.clone();
			for (int r = 1; r < rows; r++) {
				lastColumnOfRow[r] = Math.max(lastColumnOfRow[r], lastColumnOfRow[r - 1]);
			}
			double[] diagonal = new double[columns];
			for (int k = 0; k < columns; k++) {
				int end = Math.max(lastRow[k], k);
				int columnEnd = Math.min(columns - 1, lastColumnOfRow[end]);
				double norm2 = 0;
				for (int i = k; i <= end; i++) {
					norm2 += a[i][k] * a[i][k];
				}
				double norm = Math.sqrt(norm2);
				if (norm == 0) {
					diagonal[k] = 0;
					continue;
				}
				double x1 = a[k][k];
				double sign = x1 >= 0 ? 1 : -1;
				double v1 = x1 + sign * norm;
				double vtv = v1 * v1;
				for (int i = k + 1; i <= end; i++) {
					vtv += a[i][k] * a[i][k];
				}
				a[k][k] = v1;
				for (int c = k + 1; c <= columnEnd; c++) {
					double dot = 0;
					for (int i = k; i <= end; i++) {
						dot += a[i][k] * a[i][c];
					}
					double factor = 2 * dot / vtv;
					for (int i = k; i <= end; i++) {
						a[i][c] -= factor * a[i][k];
					}
				}
				double dotX = 0;
				double dotY = 0;
				for (int i = k; i <= end; i++) {
					dotX += a[i][k] * rx[i];
					dotY += a[i][k] * ry[i];
				}
				double factorX = 2 * dotX / vtv;
				double factorY = 2 * dotY / vtv;
				for (int i = k; i <= end; i++) {
					rx[i] -= factorX * a[i][k];
					ry[i] -= factorY * a[i][k];
				}
				diagonal[k] = -sign * norm;
				a[k][k] = diagonal[k];
				for (int i = k + 1; i <= end; i++) {
					a[i][k] = 0;
				}
			}
			double max = 0;
			double min = Double.POSITIVE_INFINITY;
			for (double value : diagonal) {
				max = Math.max(max, Math.abs(value));
				min = Math.min(min, Math.abs(value));
			}
			fit.condition = max / min;
			worstCondition = Double.isNaN(worstCondition) ? fit.condition
					: Math.max(worstCondition, fit.condition);
			smallestRatio = Math.min(smallestRatio, max == 0 ? 0 : min / max);
			for (double value : diagonal) {
				if (Math.abs(value) <= constants.rankThreshold() * max) {
					condition = fit.condition;
					throw new Stop(BSplineFitOutcome.RANK_DEFICIENT);
				}
			}
			for (int k = columns - 1; k >= 0; k--) {
				int end = Math.min(columns - 1, lastColumnOfRow[Math.max(lastRow[k], k)]);
				double sx = rx[k];
				double sy = ry[k];
				for (int c = k + 1; c <= end; c++) {
					sx -= a[k][c] * rx[c];
					sy -= a[k][c] * ry[c];
				}
				rx[k] = sx / a[k][k];
				ry[k] = sy / a[k][k];
			}
		}

		/** Bisection of every failing span, in increasing order (section 5.7). */
		private double[] refine(double[] knots, Fit fit) throws Stop {
			List<Double> inserted = new ArrayList<>();
			for (int s = 0; s < fit.spanIndicators.length; s++) {
				if (fit.spanIndicators[s] > tolerance) {
					double alpha = fit.breaks[s];
					double beta = fit.breaks[s + 1];
					double t = alpha + 0.5 * (beta - alpha);
					if (!(alpha < t && t < beta)) {
						throw new Stop(BSplineFitOutcome.SPAN_NOT_SPLITTABLE);
					}
					inserted.add(t);
				}
			}
			double[] out = new double[knots.length + inserted.size()];
			int i = 0;
			int j = 0;
			int k = 0;
			while (i < knots.length || j < inserted.size()) {
				if (j >= inserted.size() || i < knots.length && knots[i] <= inserted.get(j)) {
					out[k++] = knots[i++];
				} else {
					out[k++] = inserted.get(j++);
				}
			}
			return out;
		}

		/** Held-out estimate of section 6.2, evaluated once on the final candidate. */
		private double verify(Fit fit) throws Stop {
			verificationRuns++;
			int kVer = BSplineParamLsqConstants.verificationPoints(q);
			double estimate = 0;
			for (int s = 0; s < fit.breaks.length - 1; s++) {
				double alpha = fit.breaks[s];
				double beta = fit.breaks[s + 1];
				double width = beta - alpha;
				double[] us = new double[kVer];
				double[] es = new double[kVer];
				int kept = 0;
				for (int j = 1; j <= kVer; j++) {
					double v = alpha + width * ((j - 0.5) / kVer);
					if (excluded(fit, s, v)) {
						skippedVerification++;
						continue;
					}
					us[kept] = v;
					es[kept] = error(fit.data, v);
					record(v);
					estimate = Math.max(estimate, es[kept]);
					kept++;
				}
				for (int j = 0; j < kept; j++) {
					boolean leftSmaller = j == 0 || es[j] > es[j - 1];
					boolean rightNotLarger = j == kept - 1 || es[j] >= es[j + 1];
					if (leftSmaller && rightNotLarger) {
						double low = j == 0 ? alpha : us[j - 1];
						double high = j == kept - 1 ? beta : us[j + 1];
						estimate = Math.max(estimate, golden(fit, s, low, high));
					}
				}
			}
			verified = true;
			return estimate;
		}

		private void record(double v) {
			verificationPoints++;
			if (audit != null) {
				audit.verificationPoints.add(v);
			}
		}

		private boolean excluded(Fit fit, int span, double v) {
			return !(fit.breaks[span] < v && v < fit.breaks[span + 1])
					|| contains(fit.samples[span], v) || contains(fit.refinement[span], v);
		}

		/** 40 fixed golden-section iterations maximizing the error in a bracket. */
		private double golden(Fit fit, int span, double low, double high) throws Stop {
			goldenSearches++;
			double a = low;
			double b = high;
			double c = b - GOLDEN_RATIO * (b - a);
			double d = a + GOLDEN_RATIO * (b - a);
			double best = 0;
			double fc = error(fit.data, c);
			best = Math.max(best, admit(fit, span, c, fc));
			double fd = error(fit.data, d);
			best = Math.max(best, admit(fit, span, d, fd));
			for (int iteration = 0; iteration < BSplineParamLsqConstants.GOLDEN_ITERATIONS;
					iteration++) {
				if (fc >= fd) {
					b = d;
					d = c;
					fd = fc;
					c = b - GOLDEN_RATIO * (b - a);
					fc = error(fit.data, c);
					best = Math.max(best, admit(fit, span, c, fc));
				} else {
					a = c;
					c = d;
					fc = fd;
					d = a + GOLDEN_RATIO * (b - a);
					fd = error(fit.data, d);
					best = Math.max(best, admit(fit, span, d, fd));
				}
			}
			return best;
		}

		/** @return the error when the point joins the verification set, else 0 */
		private double admit(Fit fit, int span, double u, double e) {
			if (excluded(fit, span, u)) {
				skippedVerification++;
				return 0;
			}
			record(u);
			return e;
		}
	}

	private static boolean contains(double[] values, double value) {
		for (double candidate : values) {
			if (candidate == value) {
				return true;
			}
		}
		return false;
	}

	private static double[] distinct(double[] knots) {
		double[] values = new double[knots.length];
		int count = 0;
		for (double knot : knots) {
			if (count == 0 || knot != values[count - 1]) {
				values[count++] = knot;
			}
		}
		return Arrays.copyOf(values, count);
	}
}
