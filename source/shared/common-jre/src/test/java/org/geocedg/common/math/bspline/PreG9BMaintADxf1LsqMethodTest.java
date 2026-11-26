/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.math.bspline;

import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.FIXED;
import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.closedCircle;
import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.format;
import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.quarterCircle;
import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.randomPolygon;
import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.randomWeights;
import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.referenceMaximum;
import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.run;
import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.semicircleDoubleKnot;
import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.source;
import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.uniformKnots;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF1, library level ({@code dxf-spline-approximation.md} sections 4 to 9;
 * A-N2 matrix AP-1 to AP-11 and AP-14): exact conversion bit for bit, the parametric
 * least-squares method on the AP references with its measures, endpoints, closure and knot
 * multiplicities, every typed cause, cancellation before the work limit, determinism, rank and
 * conditioning, and the three disjoint measure sets with the held-out set evaluated once.
 */
public class PreG9BMaintADxf1LsqMethodTest {

	private static long bits(double value) {
		return Double.doubleToRawLongBits(value);
	}

	private static String fingerprint(BSplineFitResult result) {
		StringBuilder text = new StringBuilder(result.outcome().name()).append('|')
				.append(result.rounds()).append('|').append(result.controlPoints());
		for (double value : new double[] {result.residualMax(), result.residualRms(),
				result.errorEstimate(), result.conditionEstimate(), result.bestIndicator()}) {
			text.append('|').append(Long.toHexString(bits(value)));
		}
		BSplineData a = result.approximation();
		if (a != null) {
			for (double[] array : new double[][] {a.knots(), a.xs(), a.ys()}) {
				text.append('|');
				for (double value : array) {
					text.append(Long.toHexString(bits(value))).append(',');
				}
			}
		}
		return text.append('|').append(result.evaluations()).toString();
	}

	// ------------------------------------------------------------------ AP-1 exact conversion

	@Test
	void ap1ExactConversionKeepsTheDataBitForBitExceptTheSignOfZero() {
		double[] adv = {0.1 + 0.2, 2.0 / 3, 100.0 / 3, Math.nextUp(1.0), Math.nextDown(1.0),
				123456789.12345678, Math.nextUp(1e15), 1e16 + 2, Math.scalb(1.0, 53),
				Double.MIN_NORMAL, Math.nextDown(Double.MIN_NORMAL), Double.MIN_VALUE,
				-Double.MAX_VALUE / 4, Math.PI, Math.E, -(0.1 + 0.7), -0.0};
		for (int p = 1; p <= 7; p++) {
			int count = p + 4;
			double[] knots = uniformKnots(p, count, 0, 1);
			if (p >= 2) {
				knots[p + 2] = knots[p + 1];
			}
			double[] xs = new double[count];
			double[] ys = new double[count];
			for (int i = 0; i < count; i++) {
				xs[i] = adv[(i + p) % adv.length];
				ys[i] = adv[(2 * i + p) % adv.length];
			}
			xs[0] = -0.0;
			for (double[] weights : new double[][] {null, {2.5}, {1}}) {
				double[] ws = null;
				if (weights != null) {
					ws = new double[count];
					java.util.Arrays.fill(ws, weights[0]);
				}
				BSplineData data = source(p, knots, xs, ys, ws);
				BSplineExactConversion conversion = BSplineExactConversion.convert(data);
				assertEquals(BSplineExactConversion.Status.CONVERTED, conversion.status());
				BSplineData converted = conversion.data();
				assertEquals(BSplineWeightMode.IMPLICIT_UNIT, converted.weightMode(),
						"a common weight is dropped");
				assertEquals(p, converted.degree());
				assertTrue(conversion.negativeZerosReplaced() >= 1, "-0.0 reported");
				for (int i = 0; i < count; i++) {
					assertTrue(converted.x(i) == xs[i] && converted.y(i) == ys[i],
							"equal under ==");
					assertTrue(bits(converted.x(i)) == bits(xs[i])
							|| bits(xs[i]) == Long.MIN_VALUE && bits(converted.x(i)) == 0);
					assertTrue(bits(converted.y(i)) == bits(ys[i])
							|| bits(ys[i]) == Long.MIN_VALUE && bits(converted.y(i)) == 0);
				}
				assertArrayEquals(knots, converted.knots());
				assertEquals(0, BSplineExactConversion.countNegativeZeros(converted));
			}
		}
		BSplineData rational = quarterCircle(0);
		assertEquals(BSplineExactConversion.Status.NOT_POLYNOMIAL_EQUIVALENT,
				BSplineExactConversion.convert(rational).status());
		assertNull(BSplineExactConversion.convert(rational).data());
	}

	// ------------------------------------------------------------------ AP-1b

	@Test
	void ap1bLargePolynomialReferencesAreNeverConvertedAndOfferedOnlyWhenTheyFit() {
		Random random = new Random(1291024L);
		for (int count : new int[] {129, 1024}) {
			double[][] polygon = randomPolygon(random, count, 10);
			BSplineData data = source(3, uniformKnots(3, count, 0, 1), polygon[0], polygon[1],
					null);
			BSplineExactConversion conversion = BSplineExactConversion.convert(data);
			assertEquals(BSplineExactConversion.Status.OUTSIDE_FAMILY_LIMITS,
					conversion.status());
			assertEquals(BSplineDataCause.TOO_MANY_CONTROL_POINTS, conversion.familyCause());
			for (int q = 1; q <= 7; q++) {
				int initial = BSplineParamLsq.initialControlPointCount(data, q);
				// at least n - p + q + 1 for simple source knots (section 4.1), equal while
				// q <= p, where every simple knot enters once
				assertTrue(initial >= count - 3 + q, "at least n - p + q + 1");
				if (q <= 3) {
					assertEquals(count - 3 + q, initial, "n - p + q + 1 for q <= p");
				}
				if (initial > 128) {
					assertEquals(BSplineFitOutcome.INITIAL_KNOTS_EXCEED_POINT_LIMIT,
							BSplineParamLsq.approximate(data, q, 1e-3, 128, FIXED,
									BSplineFitMonitor.NONE).outcome());
				}
			}
			assertEquals(count == 129, BSplineParamLsq.isApproximableWithSomeDegree(data, 128),
					"Approximate is offered only when some q fits");
		}
	}

	// ------------------------------------------------------------------ AP-2, AP-2b, AP-5

	@Test
	void ap2QuarterCircleSucceedsWithBothMeasuresAndFixedEndpoints() {
		BSplineData circle = quarterCircle(0);
		BSplineFitResult result = run("AP-2 quarter circle", circle, 3);
		assertEquals(BSplineFitOutcome.SUCCESS, result.outcome());
		assertTrue(result.residualMax() <= result.tolerance());
		assertTrue(result.errorEstimate() <= result.tolerance());
		assertTrue(result.residualRms() >= 0);
		BSplineData a = result.approximation();
		assertEquals(3, a.degree());
		assertEquals(BSplineWeightMode.IMPLICIT_UNIT, a.weightMode());
		assertEquals(circle.domainStart(), a.domainStart(), 0.0, "same domain");
		assertEquals(circle.domainEnd(), a.domainEnd(), 0.0);
		int last = a.controlPointCount() - 1;
		assertEquals(bits(circle.x(0)), bits(a.x(0)), "Q_0 = P_0 copied");
		assertEquals(bits(circle.y(0)), bits(a.y(0)));
		assertEquals(bits(circle.x(2)), bits(a.x(last)), "Q_m = P_n copied");
		assertEquals(bits(circle.y(2)), bits(a.y(last)));
		assertEquals(result.controlPoints(), a.controlPointCount());
		double reference = referenceMaximum(circle, a, 512);
		System.out.println("DXF1 AP AP-2 reference maximum " + format(reference)
				+ " estimate/reference=" + format(result.errorEstimate() / reference)
				+ " residual/reference=" + format(result.residualMax() / reference));
		assertTrue(result.conditionEstimate() >= 1);
	}

	@Test
	void ap2bDoubleKnotKeepsACornerAndAp5ClosedCircleStaysExactlyClosed() {
		BSplineData semicircle = semicircleDoubleKnot();
		for (int q = 1; q <= 7; q++) {
			double[] initial = BSplineParamLsq.initialKnots(semicircle, q);
			int multiplicity = 0;
			for (double knot : initial) {
				multiplicity += knot == 1 ? 1 : 0;
			}
			assertEquals(Math.max(1, q), multiplicity, "max(1, q - c) with c = 0 at the corner");
		}
		BSplineFitResult corner = run("AP-2b semicircle double knot", semicircle, 3);
		assertEquals(BSplineFitOutcome.SUCCESS, corner.outcome());
		assertEquals(3, corner.approximation().multiplicity(1.0), "C^0 kept at the corner");
		BSplineData circle = closedCircle();
		for (int q : new int[] {3, 4, 5}) {
			BSplineFitResult closed = run("AP-5 closed circle", circle, q);
			assertEquals(BSplineFitOutcome.SUCCESS, closed.outcome(), "q=" + q);
			BSplineData a = closed.approximation();
			int last = a.controlPointCount() - 1;
			assertEquals(bits(a.x(0)), bits(a.x(last)), "exactly closed C^0");
			assertEquals(bits(a.y(0)), bits(a.y(last)));
			assertTrue(a.isExactlyClosed());
		}
	}

	@Test
	void ap2cFarCoordinatesRaiseTheFloorAndTheProposalSaysSo() {
		for (double offset : new double[] {0, 1e6, 1e9}) {
			BSplineData data = quarterCircle(offset);
			double floor = BSplineParamLsq.numericalFloor(data, FIXED);
			assertEquals(Math.scalb(1.0, -40) * BSplineParamLsq.scale(data)
					* BSplineParamLsq.weightRatio(data), floor, 0.0);
			assertEquals(offset > 1e6, BSplineParamLsq.floorDecidesProposal(data, FIXED),
					"offset " + offset);
			BSplineFitResult result = run("AP-2c offset " + format(offset), data, 3);
			assertNotNull(result.outcome());
			assertEquals(floor, result.numericalFloor(), 0.0);
		}
		Random random = new Random(26L);
		double[][] polygon = randomPolygon(random, 8, 5);
		for (double ratio : new double[] {1e2, 1e4, 1e6}) {
			double[] ws = randomWeights(random, 8, ratio);
			BSplineData data = source(3, uniformKnots(3, 8, 0, 1), polygon[0], polygon[1], ws);
			BSplineFitResult result = run("AP-2c weight ratio " + format(ratio), data, 3);
			if (!result.isSuccess()) {
				assertNull(result.approximation());
				assertTrue(result.bestIndicator() > 0 && result.bestIndicatorControlPoints() > 0,
						"a failure reports the best indicator and its point count");
			}
		}
	}

	@Test
	void ap2dNearDegenerateDesignsGiveAResultOrATypedCause() {
		BSplineData coincident = source(3, uniformKnots(3, 6, 0, 1),
				new double[] {0, 1, 1, 2, 3, 3}, new double[] {0, 1, 1, 0, 1, 1},
				new double[] {1, 2, 2, 1, 1, 3});
		assertEquals(BSplineFitOutcome.SUCCESS,
				run("AP-2d consecutive coincident", coincident, 3).outcome());
		BSplineData all = source(2, uniformKnots(2, 5, 0, 1), new double[] {2, 2, 2, 2, 2},
				new double[] {3, 3, 3, 3, 3}, new double[] {1, 2, 1, 2, 1});
		BSplineFitResult allResult = run("AP-2d all coincident", all, 3);
		assertEquals(BSplineFitOutcome.SUCCESS, allResult.outcome());
		BSplineData oneUlp = source(2, new double[] {0, 0, 0, 0.5, Math.nextUp(0.5), 1, 1, 1},
				new double[] {0, 1, 2, 3, 4}, new double[] {0, 1, 0, 1, 0},
				new double[] {1, 2, 1, 2, 1});
		assertEquals(BSplineFitOutcome.SAMPLE_DESIGN_DEGENERATE,
				run("AP-2d span of 1 ulp", oneUlp, 3).outcome());
		BSplineFitResult segment = run("AP-2d degree 1 single span", source(1,
				new double[] {0, 0, 1, 1}, new double[] {0, 1}, new double[] {0, 1}, null), 1);
		assertEquals(BSplineFitOutcome.SUCCESS, segment.outcome());
		assertEquals(1.0, segment.conditionEstimate(), 0.0, "I-DXF1-2: no system solved");
	}

	// ------------------------------------------------------------------ AP-3 typed causes

	@Test
	void ap3EveryPreconditionAndStopCauseIsTyped() {
		BSplineData circle = quarterCircle(0);
		double floor = BSplineParamLsq.numericalFloor(circle, FIXED);
		double eps = BSplineParamLsq.proposedTolerance(circle, FIXED);
		BSplineFitMonitor none = BSplineFitMonitor.NONE;
		for (int q : new int[] {0, 8, -1}) {
			assertEquals(BSplineFitOutcome.DEGREE_OUT_OF_RANGE,
					BSplineParamLsq.approximate(circle, q, eps, 128, FIXED, none).outcome());
		}
		for (double bad : new double[] {0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
			assertEquals(BSplineFitOutcome.TOLERANCE_INVALID,
					BSplineParamLsq.approximate(circle, 3, bad, 128, FIXED, none).outcome());
		}
		BSplineData far = quarterCircle(1e9);
		assertEquals(BSplineFitOutcome.TOLERANCE_BELOW_NUMERICAL_FLOOR, BSplineParamLsq
				.approximate(far, 3, BSplineParamLsq.numericalFloor(far, FIXED) / 2, 128,
						FIXED, none).outcome());
		assertTrue(floor > 0);
		for (int limit : new int[] {3, 129}) {
			assertEquals(BSplineFitOutcome.POINT_LIMIT_INVALID,
					BSplineParamLsq.approximate(circle, 3, eps, limit, FIXED, none)
							.outcome());
		}
		BSplineFitResult pointLimit = run("AP-3 N_A=8", circle, 3, eps * 1e-3, 8, FIXED,
				null);
		assertEquals(BSplineFitOutcome.TOLERANCE_NOT_REACHED_POINT_LIMIT, pointLimit.outcome());
		assertNull(pointLimit.approximation());
		assertTrue(pointLimit.bestIndicator() > pointLimit.tolerance());
		assertEquals(BSplineFitOutcome.TOLERANCE_NOT_REACHED_ROUND_LIMIT, run("AP-3 R_MAX=2",
				circle, 3, eps * 1e-3, 128, FIXED.withRoundLimit(2), null).outcome());
		BSplineFitResult work = run("AP-3 W_EVAL_MAX=500", circle, 3, eps, 128,
				FIXED.withWorkLimit(500), null);
		assertEquals(BSplineFitOutcome.WORK_LIMIT_EXHAUSTED, work.outcome());
		assertEquals(500, work.evaluations());
		AtomicInteger polls = new AtomicInteger();
		BSplineFitResult cancelled = BSplineParamLsq.approximate(circle, 3, eps, 128,
				FIXED.withWorkLimit(500), () -> polls.incrementAndGet() > 500);
		assertEquals(BSplineFitOutcome.CANCELLED, cancelled.outcome(),
				"cancellation wins over the work limit at the same evaluation");
		Random random = new Random(7L);
		double[] spike = randomWeights(random, 10, 2);
		spike[5] = 1e8;
		double[][] polygon = randomPolygon(random, 10, 5);
		BSplineData peak = source(3, uniformKnots(3, 10, 0, 1), polygon[0], polygon[1], spike);
		BSplineFitResult stagnation = run("AP-3 weight spike", peak, 3);
		assertTrue(stagnation.outcome() == BSplineFitOutcome.STAGNATION
				|| stagnation.outcome() == BSplineFitOutcome.TOLERANCE_NOT_REACHED_POINT_LIMIT,
				stagnation::toString);
		List<BSplineFitOutcome> spikes = new ArrayList<>();
		for (double weight : new double[] {1.0E3, 1.0E4, 1.0E5, 1.0E6, 1.0E8}) {
			BSplineData sharp = source(2, new double[] {0, 0, 0, 1, 1, 1},
					new double[] {0, 1, 2}, new double[] {0, 1, 0},
					new double[] {1, weight, 1});
			for (int q : new int[] {1, 3, 7}) {
				spikes.add(run("AP-3 spike w=" + format(weight), sharp, q).outcome());
			}
		}
		assertTrue(spikes.contains(BSplineFitOutcome.STAGNATION), spikes::toString);
		for (BSplineFitOutcome outcome : BSplineFitOutcome.values()) {
			assertEquals(outcome == BSplineFitOutcome.SUCCESS, outcome.isSuccess());
		}
	}

	@Test
	void ap3HeldOutFailureIsVerificationNotPassedAndNeverValid() {
		BSplineData circle = closedCircle();
		List<String> outcomes = new ArrayList<>();
		BSplineFitResult found = null;
		for (int q = 2; q <= 7 && found == null; q++) {
			for (double relative : new double[] {1e-6, 3e-6, 1e-5, 3e-5, 1e-4}) {
				double eps = relative * BSplineParamLsq.controlPolygonDiagonal(circle);
				BSplineFitResult result = BSplineParamLsq.approximate(circle, q, eps, 128,
						FIXED, BSplineFitMonitor.NONE);
				outcomes.add(q + "/" + format(relative) + ":" + result.outcome());
				if (result.outcome() == BSplineFitOutcome.VERIFICATION_NOT_PASSED) {
					found = result;
					break;
				}
			}
		}
		System.out.println("DXF1 AP AP-3 held-out search " + outcomes);
		assertNotNull(found, "AP-5 closed circle: q = 5, epsilon = 3e-6 * diag (measured)");
		assertNull(found.approximation(), "a missed tolerance is never presented as valid");
		assertTrue(found.errorEstimate() > found.tolerance()
				|| found.residualMax() > found.tolerance());
		assertEquals(1, found.diagnostics().verificationRuns());
	}

	// ------------------------------------------------------------------ AP-7 determinism

	@Test
	void ap7RunsAreBitIdenticalOnAnyCaller() throws Exception {
		BSplineData circle = closedCircle();
		double eps = BSplineParamLsq.proposedTolerance(circle, FIXED);
		String first = fingerprint(BSplineParamLsq.approximate(circle, 3, eps, 128, FIXED,
				BSplineFitMonitor.NONE));
		String second = fingerprint(BSplineParamLsq.approximate(circle, 3, eps, 128, FIXED,
				BSplineFitMonitor.NONE));
		AtomicReference<String> other = new AtomicReference<>();
		Thread worker = new Thread(() -> other.set(fingerprint(BSplineParamLsq.approximate(
				circle, 3, eps, 128, FIXED, BSplineFitMonitor.NONE))));
		worker.start();
		worker.join();
		assertEquals(first, second);
		assertEquals(first, other.get());
		List<Integer> rounds = new ArrayList<>();
		BSplineParamLsq.approximate(circle, 3, eps, 128, FIXED, new BSplineFitMonitor() {
			@Override
			public boolean isCancelled() {
				return false;
			}

			@Override
			public void roundCompleted(int round, int controlPoints, double indicator) {
				rounds.add(round);
			}
		});
		assertEquals(1, (int) rounds.get(0), "I-DXF1-1: the initial fit is round 1");
	}

	// ------------------------------------------------------------------ AP-11

	@Test
	void ap11ConditioningRankGuardAndTinySpans() {
		Random random = new Random(20261126L);
		double[][] polygon = randomPolygon(random, 12, 5);
		double[] ws = randomWeights(random, 12, 4);
		List<String> kappas = new ArrayList<>();
		for (double offset : new double[] {0, 1.0E3, 1.0E6, 1.0E9, 1.0E12}) {
			BSplineData data = source(3, uniformKnots(3, 12, offset, 1), polygon[0],
					polygon[1], ws);
			BSplineFitResult result = run("AP-11 uniform offset=" + format(offset), data, 3);
			kappas.add(format(result.conditionEstimate()));
			assertTrue(result.diagnostics().smallestDiagonalRatio() > Math.scalb(1.0, -40));
		}
		System.out.println("DXF1 AP AP-11 kappa by offset " + kappas);
		BSplineData uniform = source(3, uniformKnots(3, 12, 0, 1), polygon[0], polygon[1], ws);
		BSplineParamLsq.Audit injection = new BSplineParamLsq.Audit();
		injection.dropSamplesOfSpansOneToQPlusOne = true;
		BSplineFitResult injected = run("AP-11 injected Schoenberg-Whitney violation", uniform,
				3, BSplineParamLsq.proposedTolerance(uniform, FIXED), 128, FIXED,
				injection);
		assertEquals(BSplineFitOutcome.RANK_DEFICIENT, injected.outcome());
		assertEquals(0.0, injected.diagnostics().smallestDiagonalRatio(), 0.0);
		for (int ulps : new int[] {2, 8, 32, 64}) {
			double a = 0.5;
			double b = a;
			for (int k = 0; k < ulps; k++) {
				b = Math.nextUp(b);
			}
			BSplineData tiny = source(2, new double[] {0, 0, 0, a, b, 1, 1, 1},
					new double[] {0, 1, 2, 3, 4}, new double[] {0, 1, 0, 1, 0},
					new double[] {1, 2, 1, 2, 1});
			BSplineFitOutcome outcome = run("AP-11 span of " + ulps + " ulps", tiny, 3)
					.outcome();
			assertTrue(outcome == BSplineFitOutcome.SAMPLE_DESIGN_DEGENERATE
					|| outcome == BSplineFitOutcome.SPAN_NOT_SPLITTABLE
					|| outcome == BSplineFitOutcome.SUCCESS, outcome::name);
		}
	}

	// ------------------------------------------------------------------ AP-14

	@Test
	void ap14ThreeDisjointSetsAndOneHeldOutEvaluation() {
		for (BSplineData data : new BSplineData[] {quarterCircle(0), semicircleDoubleKnot(),
				closedCircle()}) {
			BSplineParamLsq.Audit audit = new BSplineParamLsq.Audit();
			BSplineFitResult result = run("AP-14", data, 3,
					BSplineParamLsq.proposedTolerance(data, FIXED), 128, FIXED, audit);
			assertEquals(BSplineFitOutcome.SUCCESS, result.outcome());
			Set<Long> fit = new HashSet<>();
			for (double[] span : audit.fitSamples) {
				for (double u : span) {
					fit.add(bits(u));
				}
			}
			Set<Long> refinement = new HashSet<>();
			for (double[] span : audit.refinementPoints) {
				for (double u : span) {
					assertFalse(fit.contains(bits(u)), "refinement point equals a fit sample");
					refinement.add(bits(u));
				}
			}
			assertFalse(audit.verificationPoints.isEmpty());
			for (double v : audit.verificationPoints) {
				assertFalse(fit.contains(bits(v)), "verification point equals a fit sample");
				assertFalse(refinement.contains(bits(v)), "verification equals refinement");
			}
			assertEquals(1, result.diagnostics().verificationRuns(), "evaluated once");
			assertEquals(0, audit.evaluationsAfterVerification, "after refinement stops");
			assertEquals(audit.verificationPoints.size(),
					result.diagnostics().verificationPoints());
		}
	}

	// ------------------------------------------------------------------ constants

	@Test
	void fixedConstantsAreExplicitAndVariantsAreNotTheLabel() {
		BSplineParamLsqConstants c = BSplineParamLsqConstants.V1;
		assertEquals("bspline-param-lsq-constants/v1", BSplineParamLsqConstants.VERSION);
		assertEquals("FIXED BY AUTHOR DECISION AX-D6 (2026-11-26)",
				BSplineParamLsqConstants.STATUS);
		BSplineData circle = quarterCircle(0);
		assertEquals(Math.max(1e-5 * BSplineParamLsq.controlPolygonDiagonal(circle),
				2 * BSplineParamLsq.numericalFloor(circle, c)),
				BSplineParamLsq.proposedTolerance(circle, c), 0.0,
				"AX-D6 proposal max(10^-5 * D, 2 * eps_floor)");
		assertEquals(Math.sqrt(2) * 1e-5, BSplineParamLsq.proposedTolerance(circle, c), 0.0);
		assertTrue(c.isVersion1());
		assertEquals(16, c.roundLimit());
		assertEquals(3, c.stagnationRounds());
		assertEquals(10_000_000L, c.workLimit());
		assertEquals(Math.scalb(1.0, -40), c.rankThreshold(), 0.0);
		assertEquals(Math.scalb(1.0, -40), c.floorFactor(), 0.0);
		assertEquals(1e-5, c.proposalRelativeFactor(), 0.0);
		assertEquals(2, c.proposalFloorMultiple(), 0.0);
		assertEquals(3, c.defaultDegree());
		assertEquals(128, c.defaultPointLimit());
		assertEquals(8, BSplineParamLsqConstants.fitSamples(3));
		assertEquals(16, BSplineParamLsqConstants.refinementPoints(3));
		assertEquals(32, BSplineParamLsqConstants.verificationPoints(3));
		assertFalse(c.withRoundLimit(2).isVersion1());
		assertFalse(c.withStagnationRounds(100).isVersion1());
		assertFalse(c.withWorkLimit(500).isVersion1());
		assertFalse(c.withRankThreshold(0).isVersion1());
		assertTrue(c.withRoundLimit(16).isVersion1());
		assertSame(c, BSplineParamLsqConstants.V1);
		assertTrue(c.toString().contains("AX-D6"));
	}
}
