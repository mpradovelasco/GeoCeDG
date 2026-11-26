/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.math.bspline;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import java.util.Random;

import org.geocedg.common.math.bspline.ExactRationalBSplineReference.Fraction;

/**
 * PRE-G9B-MAINT-A-DXF1 library fixtures: the AP references of the A-N2 validation matrix as
 * validated source data, a run helper that prints one evidence line per run, and the
 * high-precision test reference of section 6.4 (exact rational evaluation; never a
 * certification).
 */
final class PreG9BMaintADxf1LsqFixtures {
	/** Limits of a source reference (the import admits up to 1024 points). */
	static final BSplineLimits SOURCE_LIMITS = BSplineLimits.of(7, 1024);
	/** The binary64 of {@code sqrt(2) / 2}. */
	static final double R = Math.sqrt(2) / 2;
	static final BSplineParamLsqConstants CANDIDATE = BSplineParamLsqConstants.CANDIDATE_V1;

	private PreG9BMaintADxf1LsqFixtures() {
	}

	static BSplineData source(int p, double[] knots, double[] xs, double[] ys, double[] ws) {
		BSplineValidation validation = BSplineData.validate(p, knots, xs, ys, ws,
				SOURCE_LIMITS);
		assertTrue(validation.isValid(), () -> "fixture invalid " + validation.cause());
		return validation.data();
	}

	/** AP-2: rational quarter circle, {@code w_1} the binary64 of {@code sqrt(2)/2}. */
	static BSplineData quarterCircle(double offset) {
		return source(2, new double[] {0, 0, 0, 1, 1, 1},
				new double[] {offset + 1, offset + 1, offset},
				new double[] {offset, offset + 1, offset + 1}, new double[] {1, R, 1});
	}

	/** AP-2b: semicircle with a double interior knot ({@code C^0}). */
	static BSplineData semicircleDoubleKnot() {
		return source(2, new double[] {0, 0, 0, 1, 1, 2, 2, 2}, new double[] {1, 1, 0, -1, -1},
				new double[] {0, 1, 1, 1, 0}, new double[] {1, R, 1, R, 1});
	}

	/** AP-5: exactly closed rational circle. */
	static BSplineData closedCircle() {
		return source(2, new double[] {0, 0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 4},
				new double[] {1, 1, 0, -1, -1, -1, 0, 1, 1},
				new double[] {0, 1, 1, 1, 0, -1, -1, -1, 0},
				new double[] {1, R, 1, R, 1, R, 1, R, 1});
	}

	static double[] uniformKnots(int p, int pointCount, double offset, double width) {
		double[] knots = new double[pointCount + p + 1];
		int interior = pointCount - p - 1;
		for (int i = 0; i < knots.length; i++) {
			int k = Math.min(Math.max(i - p, 0), interior + 1);
			knots[i] = offset + width * ((double) k / (interior + 1));
		}
		return knots;
	}

	static double[][] randomPolygon(Random random, int count, double radius) {
		double[] xs = new double[count];
		double[] ys = new double[count];
		for (int i = 0; i < count; i++) {
			xs[i] = radius * (2 * random.nextDouble() - 1);
			ys[i] = radius * (2 * random.nextDouble() - 1);
		}
		return new double[][] {xs, ys};
	}

	static double[] randomWeights(Random random, int count, double ratio) {
		double[] ws = new double[count];
		for (int i = 0; i < count; i++) {
			ws[i] = Math.exp(Math.log(ratio) * random.nextDouble());
		}
		return ws;
	}

	static String format(double value) {
		return String.format(Locale.ROOT, "%.3e", value);
	}

	static BSplineFitResult run(String id, BSplineData data, int q, double tolerance,
			int pointLimit, BSplineParamLsqConstants constants,
			BSplineParamLsq.Audit audit) {
		long start = System.nanoTime();
		BSplineFitResult result = BSplineParamLsq.approximate(data, q, tolerance, pointLimit,
				constants, BSplineFitMonitor.NONE, audit);
		long millis = (System.nanoTime() - start) / 1_000_000;
		BSplineFitResult.Diagnostics d = result.diagnostics();
		System.out.println("DXF1 AP " + id + " q=" + q + " eps=" + format(tolerance)
				+ " floor=" + format(result.numericalFloor()) + " outcome=" + result.outcome()
				+ " rounds=" + result.rounds() + " cp=" + result.controlPoints() + " best="
				+ format(result.bestIndicator()) + "@" + result.bestIndicatorControlPoints()
				+ " resMax=" + format(result.residualMax()) + " resRms="
				+ format(result.residualRms()) + " est=" + format(result.errorEstimate())
				+ " kappa=" + format(result.conditionEstimate()) + " worstKappa="
				+ format(d.worstConditionEstimate()) + " minDiagRatio="
				+ format(d.smallestDiagonalRatio()) + " evals=" + result.evaluations()
				+ " ms=" + millis + " verRuns=" + d.verificationRuns() + " verPts="
				+ d.verificationPoints() + " skipRef=" + d.skippedRefinementPoints()
				+ " skipVer=" + d.skippedVerificationPoints() + " golden="
				+ d.goldenSearches());
		return result;
	}

	static BSplineFitResult run(String id, BSplineData data, int q) {
		return run(id, data, q, BSplineParamLsq.proposedTolerance(data, CANDIDATE),
				CANDIDATE.defaultPointLimit(), CANDIDATE, null);
	}

	static double[] distinct(double[] knots) {
		double[] values = new double[knots.length];
		int count = 0;
		for (double knot : knots) {
			if (count == 0 || knot != values[count - 1]) {
				values[count++] = knot;
			}
		}
		return java.util.Arrays.copyOf(values, count);
	}

	/**
	 * High-precision test reference (section 6.4): exact rational evaluation of source and
	 * approximation on {@code perSpan - 1} interior points of every span of the approximation.
	 */
	static double referenceMaximum(BSplineData c, BSplineData a, int perSpan) {
		double[] spans = distinct(a.knots());
		double[] ws = c.explicitWeights();
		double best = 0;
		for (int s = 0; s + 1 < spans.length; s++) {
			for (int i = 1; i < perSpan; i++) {
				double u = spans[s] + (spans[s + 1] - spans[s]) * ((double) i / perSpan);
				Fraction exactU = Fraction.of(u);
				int jc = ExactRationalBSplineReference.ownerSpan(c.knots(), c.degree(),
						c.controlPointCount() - 1, u);
				int ja = ExactRationalBSplineReference.ownerSpan(a.knots(), a.degree(),
						a.controlPointCount() - 1, u);
				Fraction[] pc = ExactRationalBSplineReference.point(c.knots(), c.degree(),
						c.xs(), c.ys(), ws, jc, exactU);
				Fraction[] pa = ExactRationalBSplineReference.point(a.knots(), a.degree(),
						a.xs(), a.ys(), null, ja, exactU);
				Fraction dx = pc[0].sub(pa[0]);
				Fraction dy = pc[1].sub(pa[1]);
				best = Math.max(best, Math.sqrt(dx.mul(dx).add(dy.mul(dy)).approx()));
			}
		}
		return best;
	}
}
