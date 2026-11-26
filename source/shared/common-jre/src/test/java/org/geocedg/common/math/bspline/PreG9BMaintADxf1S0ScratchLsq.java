/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.math.bspline;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * CHARACTERIZATION SCRATCH of PRE-G9B-MAINT-A-DXF1-S0, test sources only. It is NOT the
 * product method and MAINT-A-DXF1 must not promote it: it exists to measure first candidate
 * values of the constants {@code bspline-param-lsq-constants/v1} of
 * {@code dxf-spline-approximation/v1} section 8 on the AP fixtures. It follows sections 5.4 to
 * 5.8 and 6.1 to 6.2 as written (parametric least squares on the original parameter, fixed
 * endpoints, source knots kept with multiplicity {@code max(1, q - c)}, Householder QR without
 * pivoting on a banded matrix, numerical rank guard, all-spans bisection, three disjoint
 * sample sets, a held-out verification set evaluated once with golden-section refinement).
 * Interpretations of points the contract leaves open are named in {@link Interpretation}.
 * Every evaluation of the source and of the approximation goes through the shared library
 * ({@link BSplineEvaluation#point}); only {@code + - * /} and {@code Math.sqrt} are used.
 */
final class PreG9BMaintADxf1S0ScratchLsq {
	/** Limits of the scratch evaluation of a source (import admits up to 1024 points). */
	static final BSplineLimits SOURCE_LIMITS = BSplineLimits.of(7, 65536);
	/** Limits of the approximation ({@code bspline-2d/v1}). */
	static final BSplineLimits FAMILY_LIMITS = BSplineLimits.of(7, 128);
	/** {@code 2^-40}. */
	static final double TWO_POW_M40 = 1.0 / 1099511627776.0;

	/**
	 * Interpretations used where section 5.8 is silent; reported as open points.
	 * ROUND: the initial fit is round 1, so {@code R_MAX} bounds the number of fits.
	 * STAGNATION: "not strictly decreased" is measured against the best indicator so far.
	 * LOCAL_MAXIMUM: a grid point whose evaluated left neighbour is strictly smaller and whose
	 * right neighbour is not larger; the first and last points compare with one neighbour and
	 * their bracket ends at the span end.
	 */
	enum Interpretation {
		ROUND, STAGNATION, LOCAL_MAXIMUM
	}

	/** Typed outcomes of section 9 that the scratch can produce. */
	enum Cause {
		SUCCESS, DEGREE_OUT_OF_RANGE, TOLERANCE_INVALID, TOLERANCE_BELOW_NUMERICAL_FLOOR,
		POINT_LIMIT_INVALID, INITIAL_KNOTS_EXCEED_POINT_LIMIT, SAMPLE_DESIGN_DEGENERATE,
		RANK_DEFICIENT, SPAN_NOT_SPLITTABLE, NONFINITE_RESULT, TOLERANCE_NOT_REACHED_POINT_LIMIT,
		TOLERANCE_NOT_REACHED_ROUND_LIMIT, STAGNATION, WORK_LIMIT_EXHAUSTED,
		VERIFICATION_NOT_PASSED
	}

	/** The candidate constants of section 8 (mutable only to probe their effect). */
	static final class Constants {
		int roundLimit = 16;
		int stagnationRounds = 3;
		long workLimit = 10_000_000L;
		double rankThreshold = TWO_POW_M40;
		double floorFactor = TWO_POW_M40;
		int goldenIterations = 40;

		static Constants candidate() {
			return new Constants();
		}
	}

	/** Test-only fault injection for AP-11 (a design that violates Schoenberg-Whitney). */
	enum Injection {
		NONE, DROP_SAMPLES_OF_SPANS_1_TO_Q_PLUS_1
	}

	/** Result and instrumentation of one run. */
	static final class Result {
		Cause cause;
		int rounds;
		int controlPoints;
		double bestIndicator = Double.POSITIVE_INFINITY;
		int bestControlPoints;
		double residualMax = Double.NaN;
		double residualRms = Double.NaN;
		double errorEstimate = Double.NaN;
		double conditionEstimate = Double.NaN;
		double worstConditionEstimate;
		double smallestDiagonalRatio = Double.POSITIVE_INFINITY;
		long evaluations;
		long nanos;
		int verificationRuns;
		int skippedRefinementPoints;
		int skippedVerificationPoints;
		int goldenSearches;
		int fitSamples;
		double tolerance;
		double floor;
		double[] knots;
		double[] xs;
		double[] ys;
		List<Double> indicators = new ArrayList<>();

		/** @return bit-exact fingerprint of data and measures (AP-7) */
		String fingerprint() {
			StringBuilder text = new StringBuilder(cause.name()).append('|').append(rounds)
					.append('|').append(controlPoints);
			for (double value : new double[] {residualMax, residualRms, errorEstimate,
					conditionEstimate, bestIndicator}) {
				text.append('|').append(Long.toHexString(Double.doubleToRawLongBits(value)));
			}
			for (double[] array : new double[][] {knots, xs, ys}) {
				text.append('|');
				if (array != null) {
					for (double value : array) {
						text.append(Long.toHexString(Double.doubleToRawLongBits(value)))
								.append(',');
					}
				}
			}
			return text.append('|').append(evaluations).toString();
		}
	}

	private static final class Stop extends RuntimeException {
		private static final long serialVersionUID = 1L;
		private final Cause cause;

		Stop(Cause cause) {
			super(cause.name(), null, false, false);
			this.cause = cause;
		}
	}

	private final BSplineData source;
	private final int q;
	private final double tolerance;
	private final int pointLimit;
	private final Constants constants;
	private final Injection injection;
	private final Result result = new Result();

	private PreG9BMaintADxf1S0ScratchLsq(BSplineData source, int q, double tolerance,
			int pointLimit, Constants constants, Injection injection) {
		this.source = source;
		this.q = q;
		this.tolerance = tolerance;
		this.pointLimit = pointLimit;
		this.constants = constants;
		this.injection = injection;
	}

	/** {@code S = max_i max(|x_i|, |y_i|)}. */
	static double scale(BSplineData data) {
		double s = 0;
		for (int i = 0; i < data.controlPointCount(); i++) {
			s = Math.max(s, Math.max(Math.abs(data.x(i)), Math.abs(data.y(i))));
		}
		return s;
	}

	/** {@code max(1, w_max / w_min)}. */
	static double weightRatio(BSplineData data) {
		double min = Double.POSITIVE_INFINITY;
		double max = 0;
		for (int i = 0; i < data.controlPointCount(); i++) {
			min = Math.min(min, data.weight(i));
			max = Math.max(max, data.weight(i));
		}
		return Math.max(1, max / min);
	}

	/** {@code eps_floor} of section 8. */
	static double floor(BSplineData data, Constants constants) {
		return constants.floorFactor * scale(data) * weightRatio(data);
	}

	/** Diagonal of the bounding box of the control polygon. */
	static double diagonal(BSplineData data) {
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

	/** The dialog proposal {@code max(1e-6 * diag, 2 * eps_floor)}. */
	static double proposedTolerance(BSplineData data, Constants constants) {
		return Math.max(1.0E-6 * diagonal(data), 2 * floor(data, constants));
	}

	/** Initial knot vector of section 5.4. */
	static double[] initialKnots(BSplineData source, int q) {
		int p = source.degree();
		double a = source.domainStart();
		double b = source.domainEnd();
		List<Double> knots = new ArrayList<>();
		for (int i = 0; i <= q; i++) {
			knots.add(a);
		}
		double[] u = source.knots();
		int index = 0;
		while (index < u.length) {
			double value = u[index];
			int multiplicity = 0;
			while (index < u.length && u[index] == value) {
				multiplicity++;
				index++;
			}
			if (value > a && value < b) {
				int continuity = p - multiplicity;
				int entries = Math.max(1, q - continuity);
				for (int k = 0; k < entries; k++) {
					knots.add(value);
				}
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

	static Result approximate(BSplineData source, int q, double tolerance, int pointLimit,
			Constants constants, Injection injection) {
		PreG9BMaintADxf1S0ScratchLsq run = new PreG9BMaintADxf1S0ScratchLsq(source, q,
				tolerance, pointLimit, constants, injection);
		long start = System.nanoTime();
		try {
			run.execute();
		} catch (Stop stop) {
			run.result.cause = stop.cause;
		}
		run.result.nanos = System.nanoTime() - start;
		return run.result;
	}

	private void execute() {
		result.tolerance = tolerance;
		result.floor = floor(source, constants);
		if (q < 1 || q > 7) {
			throw new Stop(Cause.DEGREE_OUT_OF_RANGE);
		}
		if (pointLimit < q + 1 || pointLimit > 128) {
			throw new Stop(Cause.POINT_LIMIT_INVALID);
		}
		if (!(tolerance > 0) || !Double.isFinite(tolerance)) {
			throw new Stop(Cause.TOLERANCE_INVALID);
		}
		if (tolerance < result.floor) {
			throw new Stop(Cause.TOLERANCE_BELOW_NUMERICAL_FLOOR);
		}
		double[] knots = initialKnots(source, q);
		if (knots.length - q - 1 > pointLimit) {
			result.controlPoints = knots.length - q - 1;
			throw new Stop(Cause.INITIAL_KNOTS_EXCEED_POINT_LIMIT);
		}
		int stale = 0;
		for (int round = 1;; round++) {
			result.rounds = round;
			Fit fit = fit(knots);
			result.controlPoints = fit.data.controlPointCount();
			result.indicators.add(fit.globalIndicator);
			if (fit.globalIndicator < result.bestIndicator) {
				result.bestIndicator = fit.globalIndicator;
				result.bestControlPoints = result.controlPoints;
				stale = 0;
			} else {
				stale++;
			}
			result.knots = fit.data.knots();
			result.xs = fit.data.xs();
			result.ys = fit.data.ys();
			result.conditionEstimate = fit.condition;
			result.residualMax = fit.residualMax;
			result.residualRms = fit.residualRms;
			int failing = 0;
			for (double indicator : fit.spanIndicators) {
				if (indicator > tolerance) {
					failing++;
				}
			}
			if (failing == 0) {
				result.errorEstimate = verify(fit);
				result.cause = result.residualMax <= tolerance
						&& result.errorEstimate <= tolerance ? Cause.SUCCESS
								: Cause.VERIFICATION_NOT_PASSED;
				return;
			}
			if (stale >= constants.stagnationRounds) {
				throw new Stop(Cause.STAGNATION);
			}
			if (round >= constants.roundLimit) {
				throw new Stop(Cause.TOLERANCE_NOT_REACHED_ROUND_LIMIT);
			}
			if (result.controlPoints + failing > pointLimit) {
				throw new Stop(Cause.TOLERANCE_NOT_REACHED_POINT_LIMIT);
			}
			knots = refine(knots, fit);
		}
	}

	/** One fit with its per-span indicators. */
	private static final class Fit {
		BSplineData data;
		double[] spans;
		double[][] samples;
		double[][] refinement;
		double[] spanIndicators;
		double globalIndicator;
		double residualMax;
		double residualRms;
		double condition;
	}

	private BSplinePoint evaluate(BSplineData data, double u) {
		result.evaluations++;
		if (result.evaluations > constants.workLimit) {
			throw new Stop(Cause.WORK_LIMIT_EXHAUSTED);
		}
		BSplinePoint point = BSplineEvaluation.point(data, u);
		if (!point.isOk()) {
			throw new IllegalStateException("evaluation outside the domain at " + u);
		}
		return point;
	}

	private double error(BSplineData approximation, double u) {
		BSplinePoint c = evaluate(source, u);
		BSplinePoint a = evaluate(approximation, u);
		double dx = c.x() - a.x();
		double dy = c.y() - a.y();
		return Math.sqrt(dx * dx + dy * dy);
	}

	static double[] distinct(double[] knots) {
		double[] values = new double[knots.length];
		int count = 0;
		for (double knot : knots) {
			if (count == 0 || knot != values[count - 1]) {
				values[count++] = knot;
			}
		}
		return Arrays.copyOf(values, count);
	}

	private Fit fit(double[] knots) {
		Fit fit = new Fit();
		fit.spans = distinct(knots);
		int spanCount = fit.spans.length - 1;
		int kFit = 2 * q + 2;
		final int kRef = 4 * q + 4;
		fit.samples = new double[spanCount][];
		List<Double> rows = new ArrayList<>();
		for (int s = 0; s < spanCount; s++) {
			double alpha = fit.spans[s];
			double beta = fit.spans[s + 1];
			double[] spanSamples = new double[kFit];
			for (int i = 1; i <= kFit; i++) {
				double u = alpha + (beta - alpha) * ((double) i / (kFit + 1));
				if (!(alpha < u && u < beta) || i > 1 && !(spanSamples[i - 2] < u)) {
					throw new Stop(Cause.SAMPLE_DESIGN_DEGENERATE);
				}
				spanSamples[i - 1] = u;
			}
			fit.samples[s] = spanSamples;
			if (injection == Injection.DROP_SAMPLES_OF_SPANS_1_TO_Q_PLUS_1 && s >= 1
					&& s <= q + 1) {
				continue;
			}
			for (double u : spanSamples) {
				rows.add(u);
			}
		}
		result.fitSamples = rows.size();
		int m = knots.length - q - 2;
		double q0x = source.x(0);
		double q0y = source.y(0);
		double qmx = source.x(source.controlPointCount() - 1);
		double qmy = source.y(source.controlPointCount() - 1);
		double[] xs = new double[m + 1];
		double[] ys = new double[m + 1];
		xs[0] = q0x;
		ys[0] = q0y;
		xs[m] = qmx;
		ys[m] = qmy;
		int columns = m - 1;
		double[] cx = new double[rows.size()];
		double[] cy = new double[rows.size()];
		if (columns > 0) {
			int rowCount = rows.size();
			double[][] matrix = new double[rowCount][columns];
			double[] rx = new double[rowCount];
			double[] ry = new double[rowCount];
			int[] firstColumn = new int[rowCount];
			int[] lastColumn = new int[rowCount];
			for (int r = 0; r < rowCount; r++) {
				double u = rows.get(r);
				int span = spanIndex(knots, u);
				double[] basis = basis(knots, q, span, u);
				BSplinePoint c = evaluate(source, u);
				cx[r] = c.x();
				cy[r] = c.y();
				double ex = c.x();
				double ey = c.y();
				firstColumn[r] = Integer.MAX_VALUE;
				lastColumn[r] = -1;
				for (int k = 0; k <= q; k++) {
					int index = span - q + k;
					if (index == 0) {
						ex = ex - basis[k] * q0x;
						ey = ey - basis[k] * q0y;
					} else if (index == m) {
						ex = ex - basis[k] * qmx;
						ey = ey - basis[k] * qmy;
					} else {
						matrix[r][index - 1] = basis[k];
						firstColumn[r] = Math.min(firstColumn[r], index - 1);
						lastColumn[r] = Math.max(lastColumn[r], index - 1);
					}
				}
				rx[r] = ex;
				ry[r] = ey;
			}
			solve(matrix, rx, ry, firstColumn, lastColumn, fit);
			for (int k = 0; k < columns; k++) {
				xs[k + 1] = rx[k];
				ys[k + 1] = ry[k];
				if (!Double.isFinite(rx[k]) || !Double.isFinite(ry[k])) {
					throw new Stop(Cause.NONFINITE_RESULT);
				}
			}
		} else {
			fit.condition = 1;
		}
		BSplineValidation validation = BSplineData.validate(q, knots, xs, ys, null,
				FAMILY_LIMITS);
		if (!validation.isValid()) {
			throw new IllegalStateException("approximation invalid: " + validation.cause());
		}
		fit.data = validation.data();
		// residuals over the fit samples (sum in increasing u)
		fit.spanIndicators = new double[spanCount];
		double sum = 0;
		int count = 0;
		double max = 0;
		for (int s = 0; s < spanCount; s++) {
			double spanMax = 0;
			for (double u : fit.samples[s]) {
				double e = error(fit.data, u);
				spanMax = Math.max(spanMax, e);
				sum += e * e;
				count++;
			}
			max = Math.max(max, spanMax);
			fit.spanIndicators[s] = spanMax;
		}
		fit.residualMax = max;
		fit.residualRms = Math.sqrt(sum / count);
		// refinement grid, disjoint from the fit samples
		fit.refinement = new double[spanCount][];
		for (int s = 0; s < spanCount; s++) {
			double alpha = fit.spans[s];
			double beta = fit.spans[s + 1];
			double[] grid = new double[kRef];
			int kept = 0;
			for (int j = 1; j <= kRef; j++) {
				double g = alpha + (beta - alpha) * ((j - 0.5) / kRef);
				if (contains(fit.samples[s], g) || !(alpha < g && g < beta)) {
					result.skippedRefinementPoints++;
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
		return fit;
	}

	private static boolean contains(double[] values, double value) {
		for (double candidate : values) {
			if (candidate == value) {
				return true;
			}
		}
		return false;
	}

	/** Largest {@code j} with {@code t_j <= u < t_{j+1}} for an interior sample. */
	static int spanIndex(double[] knots, double u) {
		int low = 0;
		int high = knots.length - 1;
		while (high - low > 1) {
			int mid = (low + high) >>> 1;
			if (knots[mid] <= u) {
				low = mid;
			} else {
				high = mid;
			}
		}
		return low;
	}

	/** Cox-de Boor triangle (The NURBS Book A2.2): {@code N_{span-q..span, q}(u)}. */
	static double[] basis(double[] knots, int degree, int span, double u) {
		double[] n = new double[degree + 1];
		double[] left = new double[degree + 1];
		double[] right = new double[degree + 1];
		n[0] = 1;
		for (int j = 1; j <= degree; j++) {
			left[j] = u - knots[span + 1 - j];
			right[j] = knots[span + j] - u;
			double saved = 0;
			for (int r = 0; r < j; r++) {
				double temp = n[r] / (right[r + 1] + left[j - r]);
				n[r] = saved + right[r + 1] * temp;
				saved = left[j - r] * temp;
			}
			n[j] = saved;
		}
		return n;
	}

	/**
	 * Householder QR without pivoting, fixed column order, {@code v = x + s|x|e1} with
	 * {@code s = +1} when {@code x1 >= 0}; two right-hand sides; banded (operations on exact
	 * zeros outside the envelope are skipped). Overwrites {@code rx, ry} with the solution in
	 * their first entries.
	 */
	private void solve(double[][] a, double[] rx, double[] ry, int[] firstColumn,
			int[] lastColumn, Fit fit) {
		int rows = a.length;
		int columns = a[0].length;
		// row envelope of each column (rows sorted by u, so contiguous and nondecreasing)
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
		if (rows < columns) {
			throw new Stop(Cause.RANK_DEFICIENT);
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
			// v'v by explicit summation (no cancellation shortcut)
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
		result.worstConditionEstimate = Math.max(result.worstConditionEstimate,
				fit.condition);
		result.smallestDiagonalRatio = Math.min(result.smallestDiagonalRatio, min / max);
		for (double value : diagonal) {
			if (Math.abs(value) <= constants.rankThreshold * max) {
				throw new Stop(Cause.RANK_DEFICIENT);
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

	private double[] refine(double[] knots, Fit fit) {
		List<Double> inserted = new ArrayList<>();
		for (int s = 0; s < fit.spanIndicators.length; s++) {
			if (fit.spanIndicators[s] > tolerance) {
				double alpha = fit.spans[s];
				double beta = fit.spans[s + 1];
				double t = alpha + 0.5 * (beta - alpha);
				if (!(alpha < t && t < beta)) {
					throw new Stop(Cause.SPAN_NOT_SPLITTABLE);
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
	private double verify(Fit fit) {
		result.verificationRuns++;
		int kVer = 8 * q + 8;
		double estimate = 0;
		for (int s = 0; s < fit.spans.length - 1; s++) {
			double alpha = fit.spans[s];
			double beta = fit.spans[s + 1];
			double[] us = new double[kVer];
			double[] es = new double[kVer];
			int kept = 0;
			for (int j = 1; j <= kVer; j++) {
				double v = alpha + (beta - alpha) * ((j - 0.5) / kVer);
				if (contains(fit.samples[s], v) || contains(fit.refinement[s], v)
						|| !(alpha < v && v < beta)) {
					result.skippedVerificationPoints++;
					continue;
				}
				us[kept] = v;
				es[kept] = error(fit.data, v);
				estimate = Math.max(estimate, es[kept]);
				kept++;
			}
			for (int j = 0; j < kept; j++) {
				boolean leftOk = j == 0 || es[j] > es[j - 1];
				boolean rightOk = j == kept - 1 || es[j] >= es[j + 1];
				if (leftOk && rightOk) {
					double low = j == 0 ? alpha : us[j - 1];
					double high = j == kept - 1 ? beta : us[j + 1];
					estimate = Math.max(estimate, golden(fit, s, low, high));
				}
			}
		}
		return estimate;
	}

	private double golden(Fit fit, int span, double low, double high) {
		result.goldenSearches++;
		final double ratio = 0.6180339887498949;
		double a = low;
		double b = high;
		double c = b - ratio * (b - a);
		double d = a + ratio * (b - a);
		double best = 0;
		double fc = goldenPoint(fit, span, c);
		double fd = goldenPoint(fit, span, d);
		best = Math.max(best, Math.max(fc, fd));
		for (int iteration = 0; iteration < constants.goldenIterations; iteration++) {
			if (fc >= fd) {
				b = d;
				d = c;
				fd = fc;
				c = b - ratio * (b - a);
				fc = goldenPoint(fit, span, c);
				best = Math.max(best, fc);
			} else {
				a = c;
				c = d;
				fc = fd;
				d = a + ratio * (b - a);
				fd = goldenPoint(fit, span, d);
				best = Math.max(best, fd);
			}
		}
		return best;
	}

	private double goldenPoint(Fit fit, int span, double u) {
		if (contains(fit.samples[span], u) || contains(fit.refinement[span], u)
				|| !(fit.spans[span] < u && u < fit.spans[span + 1])) {
			result.skippedVerificationPoints++;
			return 0;
		}
		return error(fit.data, u);
	}
}
