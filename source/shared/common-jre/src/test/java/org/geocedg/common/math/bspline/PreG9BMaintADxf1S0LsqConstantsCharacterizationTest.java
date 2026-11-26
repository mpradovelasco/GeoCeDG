/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.math.bspline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

import org.geocedg.common.math.bspline.ExactRationalBSplineReference.Fraction;
import org.geocedg.common.math.bspline.PreG9BMaintADxf1S0ScratchLsq.Cause;
import org.geocedg.common.math.bspline.PreG9BMaintADxf1S0ScratchLsq.Constants;
import org.geocedg.common.math.bspline.PreG9BMaintADxf1S0ScratchLsq.Injection;
import org.geocedg.common.math.bspline.PreG9BMaintADxf1S0ScratchLsq.Result;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF1-S0 (CHARACTERIZATION, no product change): first measurements of the
 * candidate constants {@code bspline-param-lsq-constants/v1} of
 * {@code dxf-spline-approximation/v1} section 8 on the AP fixtures of the A-N2 validation
 * matrix section 4, with the test-only scratch {@link PreG9BMaintADxf1S0ScratchLsq}. The
 * printed lines (prefix {@code DXF1-S0 AP}) are the measurements of the characterization
 * report; the assertions pin only structural facts and the observed typed causes. Fixing any
 * constant is reserved to the author; nothing here is a product guarantee.
 */
public class PreG9BMaintADxf1S0LsqConstantsCharacterizationTest {
	private static final double R = Math.sqrt(2) / 2;
	private static final Constants CANDIDATE = Constants.candidate();

	static BSplineData source(int p, double[] knots, double[] xs, double[] ys, double[] ws) {
		BSplineValidation validation = BSplineData.validate(p, knots, xs, ys, ws,
				PreG9BMaintADxf1S0ScratchLsq.SOURCE_LIMITS);
		assertTrue(validation.isValid(), () -> "fixture invalid " + validation.cause());
		return validation.data();
	}

	static BSplineData quarterCircle(double offset) {
		return source(2, new double[] {0, 0, 0, 1, 1, 1},
				new double[] {offset + 1, offset + 1, offset}, new double[] {offset,
						offset + 1, offset + 1}, new double[] {1, R, 1});
	}

	static BSplineData semicircleDoubleKnot() {
		return source(2, new double[] {0, 0, 0, 1, 1, 2, 2, 2}, new double[] {1, 1, 0, -1, -1},
				new double[] {0, 1, 1, 1, 0}, new double[] {1, R, 1, R, 1});
	}

	static BSplineData closedCircle() {
		return source(2, new double[] {0, 0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 4},
				new double[] {1, 1, 0, -1, -1, -1, 0, 1, 1},
				new double[] {0, 1, 1, 1, 0, -1, -1, -1, 0},
				new double[] {1, R, 1, R, 1, R, 1, R, 1});
	}

	static String format(double value) {
		return String.format(Locale.ROOT, "%.3e", value);
	}

	static Result run(String id, BSplineData data, int q, double tolerance, int pointLimit,
			Constants constants, Injection injection) {
		Result result = PreG9BMaintADxf1S0ScratchLsq.approximate(data, q, tolerance, pointLimit,
				constants, injection);
		System.out.println("DXF1-S0 AP " + id + " q=" + q + " eps=" + format(tolerance)
				+ " floor=" + format(result.floor) + " cause=" + result.cause + " rounds="
				+ result.rounds + " cp=" + result.controlPoints + " best="
				+ format(result.bestIndicator) + "@" + result.bestControlPoints + " resMax="
				+ format(result.residualMax) + " resRms=" + format(result.residualRms)
				+ " est=" + format(result.errorEstimate) + " kappa="
				+ format(result.conditionEstimate) + " worstKappa="
				+ format(result.worstConditionEstimate) + " minDiagRatio="
				+ format(result.smallestDiagonalRatio) + " evals=" + result.evaluations
				+ " ms=" + result.nanos / 1_000_000 + " verRuns=" + result.verificationRuns
				+ " skipRef=" + result.skippedRefinementPoints + " skipVer="
				+ result.skippedVerificationPoints + " golden=" + result.goldenSearches);
		return result;
	}

	static Result run(String id, BSplineData data, int q) {
		return run(id, data, q, PreG9BMaintADxf1S0ScratchLsq.proposedTolerance(data, CANDIDATE),
				128, CANDIDATE, Injection.NONE);
	}

	/**
	 * High-precision test reference (never a certification, contract section 6.4): exact
	 * rational evaluation of source and approximation on a dense grid of each span.
	 */
	static double referenceMaximum(BSplineData c, Result a, int perSpan) {
		double[] spans = PreG9BMaintADxf1S0ScratchLsq.distinct(a.knots);
		int q = a.knots.length - a.xs.length - 1;
		double[] ws = c.explicitWeights();
		double best = 0;
		for (int s = 0; s + 1 < spans.length; s++) {
			for (int i = 1; i < perSpan; i++) {
				double u = spans[s] + (spans[s + 1] - spans[s]) * ((double) i / perSpan);
				Fraction exactU = Fraction.of(u);
				int jc = ExactRationalBSplineReference.ownerSpan(c.knots(), c.degree(),
						c.controlPointCount() - 1, u);
				int ja = ExactRationalBSplineReference.ownerSpan(a.knots, q, a.xs.length - 1, u);
				Fraction[] pc = ExactRationalBSplineReference.point(c.knots(), c.degree(),
						c.xs(), c.ys(), ws, jc, exactU);
				Fraction[] pa = ExactRationalBSplineReference.point(a.knots, q, a.xs, a.ys,
						null, ja, exactU);
				Fraction dx = pc[0].sub(pa[0]);
				Fraction dy = pc[1].sub(pa[1]);
				best = Math.max(best, Math.sqrt(dx.mul(dx).add(dy.mul(dy)).approx()));
			}
		}
		return best;
	}

	private static void assertDisjointAndHeldOut(Result result) {
		assertEquals(0, result.skippedRefinementPoints, "AP-14 refinement grid disjoint");
		assertEquals(0, result.skippedVerificationPoints, "AP-14 verification set disjoint");
		assertEquals(1, result.verificationRuns, "AP-14 verification evaluated once");
	}

	// --------------------------------------------------------------- AP-2, AP-2b, AP-5

	@Test
	void ap2QuarterCircleAllDegreesAndTolerances() {
		BSplineData data = quarterCircle(0);
		for (int q = 1; q <= 7; q++) {
			Result result = run("AP-2 quarter", data, q);
			if (q == 1) {
				// a polygon needs about 465 segments for 1e-6 * diag on a quarter circle
				assertEquals(Cause.TOLERANCE_NOT_REACHED_POINT_LIMIT, result.cause);
				continue;
			}
			assertEquals(Cause.SUCCESS, result.cause, "q=" + q);
			assertTrue(result.residualMax <= result.tolerance
					&& result.errorEstimate <= result.tolerance);
			assertDisjointAndHeldOut(result);
			if (q == 3) {
				double reference = referenceMaximum(data, result, 512);
				System.out.println("DXF1-S0 AP AP-2 reference q=3 refMax=" + format(reference)
						+ " est/ref=" + format(result.errorEstimate / reference)
						+ " resMax/ref=" + format(result.residualMax / reference));
			}
		}
		double diagonal = PreG9BMaintADxf1S0ScratchLsq.diagonal(data);
		for (double relative : new double[] {1.0E-3, 1.0E-6, 1.0E-9, 1.0E-11}) {
			run("AP-2 quarter rel=" + format(relative), data, 3, relative * diagonal, 128,
					CANDIDATE, Injection.NONE);
		}
	}

	@Test
	void ap2bSemicircleWithDoubleKnotAndAp5ClosedCircle() {
		BSplineData semicircle = semicircleDoubleKnot();
		double[] initial = PreG9BMaintADxf1S0ScratchLsq.initialKnots(semicircle, 3);
		assertEquals("[0.0, 0.0, 0.0, 0.0, 1.0, 1.0, 1.0, 2.0, 2.0, 2.0, 2.0]",
				Arrays.toString(initial), "multiplicity q at the double knot (C^0)");
		for (int q = 1; q <= 7; q++) {
			Result result = run("AP-2b semicircle", semicircle, q);
			if (q == 1) {
				assertEquals(Cause.TOLERANCE_NOT_REACHED_POINT_LIMIT, result.cause);
				continue;
			}
			assertEquals(Cause.SUCCESS, result.cause, "q=" + q);
			assertDisjointAndHeldOut(result);
		}
		BSplineData circle = closedCircle();
		for (int q = 1; q <= 7; q++) {
			Result result = run("AP-5 closed circle", circle, q);
			if (q <= 2) {
				assertEquals(Cause.TOLERANCE_NOT_REACHED_POINT_LIMIT, result.cause);
				continue;
			}
			// observed: q = 6 meets the tolerance on the fit samples and the refinement
			// grid but not on the held-out set (estimate 3.25e-6 > eps 2.83e-6)
			assertTrue(result.cause == (q == 6 ? Cause.VERIFICATION_NOT_PASSED : Cause.SUCCESS)
					|| q == 7 && result.cause == Cause.VERIFICATION_NOT_PASSED,
					"q=" + q + " " + result.cause);
			assertDisjointAndHeldOut(result);
			int m = result.xs.length - 1;
			assertEquals(Double.doubleToRawLongBits(result.xs[0]),
					Double.doubleToRawLongBits(result.xs[m]), "exactly closed C^0");
			assertEquals(Double.doubleToRawLongBits(result.ys[0]),
					Double.doubleToRawLongBits(result.ys[m]));
		}
	}

	// --------------------------------------------------------------- AP-2c, AP-2d

	@Test
	void ap2cWeightRatioAndFarCoordinates() {
		for (double offset : new double[] {0, 1.0E6, 1.0E9}) {
			BSplineData data = quarterCircle(offset);
			double floor = PreG9BMaintADxf1S0ScratchLsq.floor(data, CANDIDATE);
			double proposal = PreG9BMaintADxf1S0ScratchLsq.proposedTolerance(data, CANDIDATE);
			boolean floorDecides = proposal == 2 * floor;
			System.out.println("DXF1-S0 AP AP-2c offset=" + format(offset) + " floor="
					+ format(floor) + " proposal=" + format(proposal) + " floorDecides="
					+ floorDecides);
			for (int q : new int[] {2, 3, 5}) {
				run("AP-2c quarter offset=" + format(offset), data, q);
			}
		}
		for (double ratio : new double[] {1.0E2, 1.0E4, 1.0E6}) {
			BSplineData data = source(3, new double[] {0, 0, 0, 0, 1, 1, 1, 1},
					new double[] {0, 1, 2, 3}, new double[] {0, 2, -1, 1},
					new double[] {1, ratio, ratio, 1});
			for (int q : new int[] {3, 5}) {
				run("AP-2c weights ratio=" + format(ratio), data, q);
			}
		}
	}

	@Test
	void ap2dNearDegenerateDesigns() {
		BSplineData coincident = source(2, new double[] {0, 0, 0, 0.5, 1, 1, 1},
				new double[] {0, 1, 1, 2}, new double[] {0, 1, 1, 0}, new double[] {1, 2, 2, 1});
		Result first = run("AP-2d coincident consecutive", coincident, 3);
		BSplineData single = source(2, new double[] {0, 0, 0, 1, 1, 1},
				new double[] {1, 1, 1}, new double[] {2, 2, 2}, new double[] {1, 3, 1});
		Result point = run("AP-2d all coincident", single, 3, 1.0E-9, 128, CANDIDATE,
				Injection.NONE);
		double half = 0.5;
		BSplineData ulp = source(2, new double[] {0, 0, 0, half, Math.nextUp(half), 1, 1, 1},
				new double[] {0, 1, 2, 3, 4}, new double[] {0, 1, 0, 1, 0},
				new double[] {1, 2, 1, 2, 1});
		Result oneUlp = run("AP-2d one-ulp span", ulp, 3);
		assertEquals(Cause.SUCCESS, first.cause);
		assertEquals(Cause.SUCCESS, point.cause, "a point curve is met at once");
		assertEquals(Cause.SAMPLE_DESIGN_DEGENERATE, oneUlp.cause);
	}

	// --------------------------------------------------------------- AP-11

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

	@Test
	void ap11ConditioningRankAndTinySpans() {
		Random random = new Random(20261126L);
		double[][] polygon = randomPolygon(random, 12, 5);
		double[] ws = randomWeights(random, 12, 4);
		List<String> kappas = new ArrayList<>();
		for (double offset : new double[] {0, 1.0E3, 1.0E6, 1.0E9, 1.0E12}) {
			BSplineData data = source(3, uniformKnots(3, 12, offset, 1), polygon[0], polygon[1],
					ws);
			Result result = run("AP-11 uniform offset=" + format(offset), data, 3);
			kappas.add(format(result.conditionEstimate));
		}
		System.out.println("DXF1-S0 AP AP-11 kappa by offset " + kappas);
		double[] graded = new double[16];
		for (int i = 0; i < 4; i++) {
			graded[i] = 0;
			graded[15 - i] = 1;
		}
		for (int i = 4; i < 12; i++) {
			graded[i] = Math.scalb(1.0, i - 12);
		}
		run("AP-11 graded ratio 2", source(3, graded, polygon[0], polygon[1], ws), 3);
		double[] steep = graded.clone();
		for (int i = 4; i < 12; i++) {
			steep[i] = Math.scalb(1.0, 4 * (i - 12));
		}
		run("AP-11 graded ratio 16", source(3, steep, polygon[0], polygon[1], ws), 3);
		BSplineData uniform = source(3, uniformKnots(3, 12, 0, 1), polygon[0], polygon[1], ws);
		Result injected = run("AP-11 injected Schoenberg-Whitney violation", uniform, 3,
				PreG9BMaintADxf1S0ScratchLsq.proposedTolerance(uniform, CANDIDATE), 128,
				CANDIDATE, Injection.DROP_SAMPLES_OF_SPANS_1_TO_Q_PLUS_1);
		assertEquals(Cause.RANK_DEFICIENT, injected.cause);
		for (int ulps : new int[] {2, 8, 32, 64}) {
			double a = 0.5;
			double b = a;
			for (int k = 0; k < ulps; k++) {
				b = Math.nextUp(b);
			}
			BSplineData tiny = source(2, new double[] {0, 0, 0, a, b, 1, 1, 1},
					new double[] {0, 1, 2, 3, 4}, new double[] {0, 1, 0, 1, 0},
					new double[] {1, 2, 1, 2, 1});
			Result result = run("AP-11 span of " + ulps + " ulps", tiny, 3);
			assertTrue(result.cause == Cause.SAMPLE_DESIGN_DEGENERATE
					|| result.cause == Cause.SPAN_NOT_SPLITTABLE
					|| result.cause == Cause.SUCCESS, result.cause::name);
		}
	}

	// --------------------------------------------------------------- AP-1b

	@Test
	void ap1bLargePolynomialReferences() {
		Random random = new Random(1291024L);
		for (int pointCount : new int[] {129, 1024}) {
			double[][] polygon = randomPolygon(random, pointCount, 10);
			for (boolean doubled : new boolean[] {false, true}) {
				double[] knots = uniformKnots(3, pointCount, 0, 1);
				if (doubled) {
					// interior knots in pairs (multiplicity 2): same count, half the values
					for (int i = 4; i + 1 < pointCount; i += 2) {
						knots[i + 1] = knots[i];
					}
				}
				BSplineData data = source(3, knots, polygon[0], polygon[1], null);
				StringBuilder line = new StringBuilder("DXF1-S0 AP AP-1b n+1=" + pointCount
						+ " doubled=" + doubled + " initial:");
				for (int q = 1; q <= 7; q++) {
					int initial = PreG9BMaintADxf1S0ScratchLsq.initialKnots(data, q).length
							- q - 1;
					line.append(" q").append(q).append('=').append(initial);
					Result result = PreG9BMaintADxf1S0ScratchLsq.approximate(data, q,
							PreG9BMaintADxf1S0ScratchLsq.proposedTolerance(data, CANDIDATE),
							128, CANDIDATE, Injection.NONE);
					line.append('/').append(result.cause);
					if (initial > 128) {
						assertEquals(Cause.INITIAL_KNOTS_EXCEED_POINT_LIMIT, result.cause);
					}
				}
				System.out.println(line);
			}
		}
	}

	// --------------------------------------------------------------- AP-3

	@Test
	void ap3TypedStopCauses() {
		BSplineData quarter = quarterCircle(0);
		double floor = PreG9BMaintADxf1S0ScratchLsq.floor(quarter, CANDIDATE);
		assertEquals(Cause.TOLERANCE_BELOW_NUMERICAL_FLOOR, run("AP-3 below floor", quarter, 3,
				floor / 2, 128, CANDIDATE, Injection.NONE).cause);
		assertEquals(Cause.TOLERANCE_NOT_REACHED_POINT_LIMIT, run("AP-3 N_A=8", quarter, 3,
				1.0E-9, 8, CANDIDATE, Injection.NONE).cause);
		Constants twoRounds = Constants.candidate();
		twoRounds.roundLimit = 2;
		assertEquals(Cause.TOLERANCE_NOT_REACHED_ROUND_LIMIT, run("AP-3 R_MAX=2", quarter, 3,
				1.0E-10, 128, twoRounds, Injection.NONE).cause);
		Constants work = Constants.candidate();
		work.workLimit = 500;
		assertEquals(Cause.WORK_LIMIT_EXHAUSTED, run("AP-3 W_EVAL_MAX=500", quarter, 3,
				1.0E-10, 128, work, Injection.NONE).cause);
		// sharp rational spikes: observed causes with the candidate constants
		for (double weight : new double[] {1.0E3, 1.0E4, 1.0E5, 1.0E6, 1.0E8}) {
			BSplineData spike = source(2, new double[] {0, 0, 0, 1, 1, 1},
					new double[] {0, 1, 2}, new double[] {0, 1, 0},
					new double[] {1, weight, 1});
			for (int q : new int[] {1, 3, 7}) {
				run("AP-3 spike w=" + format(weight), spike, q);
			}
		}
		// near the floor: stagnation or success
		for (int q : new int[] {3, 7}) {
			for (double factor : new double[] {1, 2, 16, 1024}) {
				run("AP-3 near floor x" + factor, quarter, q, factor * floor, 128, CANDIDATE,
						Injection.NONE);
			}
		}
		// sensitivity of the spike outcomes to STAG
		for (int stagnation : new int[] {3, 5, 8, 100}) {
			Constants variant = Constants.candidate();
			variant.stagnationRounds = stagnation;
			for (double weight : new double[] {1.0E2, 1.0E4}) {
				BSplineData spike = source(2, new double[] {0, 0, 0, 1, 1, 1},
						new double[] {0, 1, 2}, new double[] {0, 1, 0},
						new double[] {1, weight, 1});
				run("AP-3 STAG=" + stagnation + " spike w=" + format(weight), spike, 3,
						PreG9BMaintADxf1S0ScratchLsq.proposedTolerance(spike, variant), 128,
						variant, Injection.NONE);
			}
		}
	}

	/** Effect of the tolerance and of STAG on the random sweep (q = 3). */
	@Test
	void sweepSensitivityToToleranceAndStagnation() {
		for (double relative : new double[] {1.0E-4, 1.0E-5, 1.0E-6}) {
			for (int stagnation : new int[] {3, 100}) {
				Constants variant = Constants.candidate();
				variant.stagnationRounds = stagnation;
				Random random = new Random(26112026L);
				Map<Cause, Integer> causes = new EnumMap<>(Cause.class);
				int maxPoints = 0;
				for (int trial = 0; trial < 60; trial++) {
					int p = 2 + random.nextInt(4);
					int count = p + 1 + random.nextInt(12);
					double[] knots = new double[count + p + 1];
					int interior = count - p - 1;
					double[] values = new double[interior];
					for (int i = 0; i < interior; i++) {
						values[i] = random.nextDouble();
					}
					Arrays.sort(values);
					for (int i = 0; i <= p; i++) {
						knots[i] = 0;
						knots[knots.length - 1 - i] = 1;
					}
					System.arraycopy(values, 0, knots, p + 1, interior);
					double[][] polygon = randomPolygon(random, count, 10);
					double[] ws = randomWeights(random, count, 10);
					BSplineValidation validation = BSplineData.validate(p, knots, polygon[0],
							polygon[1], ws, PreG9BMaintADxf1S0ScratchLsq.SOURCE_LIMITS);
					if (!validation.isValid()) {
						continue;
					}
					BSplineData data = validation.data();
					double tolerance = Math.max(relative
							* PreG9BMaintADxf1S0ScratchLsq.diagonal(data),
							2 * PreG9BMaintADxf1S0ScratchLsq.floor(data, variant));
					Result result = PreG9BMaintADxf1S0ScratchLsq.approximate(data, 3,
							tolerance, 128, variant, Injection.NONE);
					causes.merge(result.cause, 1, Integer::sum);
					maxPoints = Math.max(maxPoints, result.controlPoints);
				}
				System.out.println("DXF1-S0 AP sweep-sensitivity ratio=10 rel=" + format(relative)
						+ " STAG=" + stagnation + " causes=" + causes + " maxCp=" + maxPoints);
			}
		}
	}

	// --------------------------------------------------------------- AP-7

	@Test
	void ap7RunsAreBitIdenticalOnAnyThread() throws Exception {
		BSplineData data = semicircleDoubleKnot();
		double tolerance = PreG9BMaintADxf1S0ScratchLsq.proposedTolerance(data, CANDIDATE);
		String first = PreG9BMaintADxf1S0ScratchLsq.approximate(data, 3, tolerance, 128,
				CANDIDATE, Injection.NONE).fingerprint();
		String second = PreG9BMaintADxf1S0ScratchLsq.approximate(data, 3, tolerance, 128,
				CANDIDATE, Injection.NONE).fingerprint();
		AtomicReference<String> worker = new AtomicReference<>();
		Thread thread = new Thread(() -> worker.set(PreG9BMaintADxf1S0ScratchLsq.approximate(
				data, 3, tolerance, 128, CANDIDATE, Injection.NONE).fingerprint()));
		thread.start();
		thread.join();
		assertEquals(first, second);
		assertEquals(first, worker.get());
	}

	// --------------------------------------------------------------- sweep

	@Test
	void randomRationalSweepSuccessRatesAndCosts() {
		Random random = new Random(26112026L);
		for (double ratio : new double[] {2, 10, 100}) {
			Map<Cause, Integer> causes = new EnumMap<>(Cause.class);
			int cases = 0;
			int maxRounds = 0;
			int maxPoints = 0;
			long maxEvaluations = 0;
			long maxMillis = 0;
			long totalMillis = 0;
			double worstKappa = 0;
			double smallestRatio = Double.POSITIVE_INFINITY;
			double maxEstimateOverTolerance = 0;
			int[] roundHistogram = new int[17];
			for (int trial = 0; trial < 60; trial++) {
				int p = 2 + random.nextInt(4);
				int count = p + 1 + random.nextInt(12);
				double[] knots = new double[count + p + 1];
				int interior = count - p - 1;
				double[] values = new double[interior];
				for (int i = 0; i < interior; i++) {
					values[i] = random.nextDouble();
				}
				Arrays.sort(values);
				for (int i = 0; i <= p; i++) {
					knots[i] = 0;
					knots[knots.length - 1 - i] = 1;
				}
				System.arraycopy(values, 0, knots, p + 1, interior);
				double[][] polygon = randomPolygon(random, count, 10);
				double[] ws = randomWeights(random, count, ratio);
				BSplineValidation validation = BSplineData.validate(p, knots, polygon[0],
						polygon[1], ws, PreG9BMaintADxf1S0ScratchLsq.SOURCE_LIMITS);
				if (!validation.isValid()) {
					continue;
				}
				cases++;
				BSplineData data = validation.data();
				Result result = PreG9BMaintADxf1S0ScratchLsq.approximate(data, 3,
						PreG9BMaintADxf1S0ScratchLsq.proposedTolerance(data, CANDIDATE), 128,
						CANDIDATE, Injection.NONE);
				causes.merge(result.cause, 1, Integer::sum);
				maxRounds = Math.max(maxRounds, result.rounds);
				maxPoints = Math.max(maxPoints, result.controlPoints);
				maxEvaluations = Math.max(maxEvaluations, result.evaluations);
				maxMillis = Math.max(maxMillis, result.nanos / 1_000_000);
				totalMillis += result.nanos / 1_000_000;
				worstKappa = Math.max(worstKappa, result.worstConditionEstimate);
				smallestRatio = Math.min(smallestRatio, result.smallestDiagonalRatio);
				if (result.cause == Cause.SUCCESS) {
					roundHistogram[Math.min(result.rounds, 16)]++;
					maxEstimateOverTolerance = Math.max(maxEstimateOverTolerance,
							result.errorEstimate / result.tolerance);
				}
			}
			System.out.println("DXF1-S0 AP sweep ratio=" + format(ratio) + " cases=" + cases
					+ " causes=" + causes + " maxRounds=" + maxRounds + " maxCp=" + maxPoints
					+ " maxEvals=" + maxEvaluations + " maxMs=" + maxMillis + " totalMs="
					+ totalMillis + " worstKappa=" + format(worstKappa) + " minDiagRatio="
					+ format(smallestRatio) + " maxEst/eps=" + format(maxEstimateOverTolerance)
					+ " roundsHistogram=" + Arrays.toString(roundHistogram));
			assertTrue(cases > 0);
		}
	}

	// --------------------------------------------------------------- floor noise

	/**
	 * Section 8 error model behind {@code eps_floor}: the measured forward error of the
	 * library's floating evaluation of a rational record against exact rational evaluation,
	 * in units of {@code 2^-53 * S * max(1, w_max / w_min)}. The floor factor {@code 2^-40}
	 * is {@code 8192} such units.
	 */
	@Test
	void floorRuleAgainstMeasuredEvaluationNoise() {
		Random random = new Random(40L);
		double unit = Math.scalb(1.0, -53);
		for (double ratio : new double[] {1, 1.0E3, 1.0E6}) {
			for (double offset : new double[] {0, 1.0E6, 1.0E9}) {
				double worst = 0;
				for (int p = 1; p <= 7; p++) {
					for (int trial = 0; trial < 3; trial++) {
						int count = p + 1 + random.nextInt(6);
						double[][] polygon = randomPolygon(random, count, 10);
						for (int i = 0; i < count; i++) {
							polygon[0][i] += offset;
							polygon[1][i] += offset;
						}
						double[] ws = ratio == 1 ? null : randomWeights(random, count, ratio);
						if (ws != null) {
							ws[0] = 1;
							ws[count - 1] = ratio;
						}
						BSplineData data = source(p, uniformKnots(p, count, 0, 1), polygon[0],
								polygon[1], ws);
						double scale = PreG9BMaintADxf1S0ScratchLsq.scale(data)
								* PreG9BMaintADxf1S0ScratchLsq.weightRatio(data);
						for (int k = 0; k < 40; k++) {
							double u = random.nextDouble();
							BSplinePoint floating = BSplineEvaluation.point(data, u);
							int j = ExactRationalBSplineReference.ownerSpan(data.knots(), p,
									count - 1, u);
							Fraction[] exact = ExactRationalBSplineReference.point(data.knots(),
									p, data.xs(), data.ys(), ws, j, Fraction.of(u));
							Fraction dx = Fraction.of(floating.x()).sub(exact[0]);
							Fraction dy = Fraction.of(floating.y()).sub(exact[1]);
							double error = Math.sqrt(dx.mul(dx).add(dy.mul(dy)).approx());
							worst = Math.max(worst, error / (unit * scale));
						}
					}
				}
				System.out.println("DXF1-S0 AP floor-noise ratio=" + format(ratio) + " offset="
						+ format(offset) + " worstError/(u*S*ratio)=" + format(worst)
						+ " floorMargin=" + format(8192 / Math.max(worst, 1.0E-300)));
			}
		}
	}
}
