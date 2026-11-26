/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.math.bspline;

import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.CANDIDATE;
import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.SOURCE_LIMITS;
import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.format;
import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.randomPolygon;
import static org.geocedg.common.math.bspline.PreG9BMaintADxf1LsqFixtures.randomWeights;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF1: measured evidence for the constants
 * {@code bspline-param-lsq-constants/v1} (CANDIDATE - PENDING AUTHOR DECISION;
 * {@code dxf-spline-approximation.md} section 8, author decision of the joint instruction
 * section 7.3): success rates, typed failures, rounds, points, evaluations, time,
 * conditioning and the held-out margin of the product method on seeded random rational
 * references, and their sensitivity to the tolerance, to {@code q}, {@code STAG} and
 * {@code R_MAX}. Each case prints one {@code DXF1 CONST} line; the assertions check only the
 * invariants of every outcome (no constant is fixed here).
 */
public class PreG9BMaintADxf1ConstantsEvidenceTest {

	/** Seeded random clamped rational references, {@code p = 2..5}, 3 to 15 points. */
	private static List<BSplineData> references(long seed, double ratio, int count) {
		Random random = new Random(seed);
		List<BSplineData> references = new ArrayList<>();
		while (references.size() < count) {
			int p = 2 + random.nextInt(4);
			int points = p + 1 + random.nextInt(12);
			double[] knots = new double[points + p + 1];
			int interior = points - p - 1;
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
			double[][] polygon = randomPolygon(random, points, 10);
			double[] ws = randomWeights(random, points, ratio);
			BSplineValidation validation = BSplineData.validate(p, knots, polygon[0],
					polygon[1], ws, SOURCE_LIMITS);
			if (validation.isValid()) {
				references.add(validation.data());
			}
		}
		return references;
	}

	/** Aggregates one sweep and checks the invariants of each outcome. */
	private static String sweep(List<BSplineData> references, int q, double relative,
			BSplineParamLsqConstants constants) {
		Map<BSplineFitOutcome, Integer> outcomes = new EnumMap<>(BSplineFitOutcome.class);
		int maxRounds = 0;
		int maxPoints = 0;
		long maxEvaluations = 0;
		long maxMillis = 0;
		long totalMillis = 0;
		double worstKappa = 0;
		double smallestRatio = Double.POSITIVE_INFINITY;
		double maxEstimateOverTolerance = 0;
		double maxEstimateOverResidual = 0;
		int[] roundHistogram = new int[constants.roundLimit() + 1];
		for (BSplineData data : references) {
			double tolerance = relative == 0 ? BSplineParamLsq.proposedTolerance(data, constants)
					: Math.max(relative * BSplineParamLsq.controlPolygonDiagonal(data),
							2 * BSplineParamLsq.numericalFloor(data, constants));
			long start = System.nanoTime();
			BSplineFitResult result = BSplineParamLsq.approximate(data, q, tolerance,
					constants.defaultPointLimit(), constants, BSplineFitMonitor.NONE);
			long millis = (System.nanoTime() - start) / 1_000_000;
			outcomes.merge(result.outcome(), 1, Integer::sum);
			maxRounds = Math.max(maxRounds, result.rounds());
			maxPoints = Math.max(maxPoints, result.controlPoints());
			maxEvaluations = Math.max(maxEvaluations, result.evaluations());
			maxMillis = Math.max(maxMillis, millis);
			totalMillis += millis;
			if (!Double.isNaN(result.diagnostics().worstConditionEstimate())) {
				worstKappa = Math.max(worstKappa, result.diagnostics().worstConditionEstimate());
			}
			smallestRatio = Math.min(smallestRatio,
					result.diagnostics().smallestDiagonalRatio());
			if (result.isSuccess()) {
				assertNotNull(result.approximation());
				assertTrue(result.residualMax() <= tolerance
						&& result.errorEstimate() <= tolerance);
				assertTrue(result.approximation().controlPointCount() <= 128);
				roundHistogram[Math.min(result.rounds(), constants.roundLimit())]++;
				maxEstimateOverTolerance = Math.max(maxEstimateOverTolerance,
						result.errorEstimate() / tolerance);
				if (result.residualMax() > 0) {
					maxEstimateOverResidual = Math.max(maxEstimateOverResidual,
							result.errorEstimate() / result.residualMax());
				}
			} else {
				assertNull(result.approximation(), "a failure creates nothing");
			}
		}
		return "cases=" + references.size() + " outcomes=" + outcomes + " maxRounds="
				+ maxRounds + " maxCp=" + maxPoints + " maxEvals=" + maxEvaluations + " maxMs="
				+ maxMillis + " totalMs=" + totalMillis + " worstKappa=" + format(worstKappa)
				+ " minDiagRatio=" + format(smallestRatio) + " maxEst/eps="
				+ format(maxEstimateOverTolerance) + " maxEst/resMax="
				+ format(maxEstimateOverResidual) + " rounds=" + Arrays.toString(roundHistogram);
	}

	@Test
	void randomRationalSweepAtTheProposedTolerance() {
		for (double ratio : new double[] {2, 10, 100}) {
			String line = sweep(references(26112026L, ratio, 60), 3, 0, CANDIDATE);
			System.out.println("DXF1 CONST sweep ratio=" + format(ratio) + " q=3 eps=proposal "
					+ line);
		}
	}

	@Test
	void sensitivityToToleranceAndDegree() {
		List<BSplineData> references = references(26112027L, 10, 60);
		for (double relative : new double[] {1e-3, 1e-4, 1e-5, 1e-6}) {
			System.out.println("DXF1 CONST tolerance rel=" + format(relative) + " q=3 "
					+ sweep(references, 3, relative, CANDIDATE));
		}
		for (int q = 1; q <= 7; q++) {
			System.out.println("DXF1 CONST degree q=" + q + " eps=proposal "
					+ sweep(references, q, 0, CANDIDATE));
		}
	}

	@Test
	void sensitivityToStagnationAndRoundLimit() {
		List<BSplineData> references = references(26112028L, 100, 60);
		for (int stagnation : new int[] {1, 2, 3, 5, 100}) {
			System.out.println("DXF1 CONST STAG=" + stagnation + " ratio=100 q=3 "
					+ sweep(references, 3, 0, CANDIDATE.withStagnationRounds(stagnation)));
		}
		for (int rounds : new int[] {4, 8, 16, 32}) {
			System.out.println("DXF1 CONST R_MAX=" + rounds + " ratio=100 q=3 "
					+ sweep(references, 3, 0, CANDIDATE.withRoundLimit(rounds)));
		}
	}

	@Test
	void worstCaseCostStaysFarBelowTheWorkLimit() {
		// q = 7, N_A = 128, a tolerance below reach: every round runs until a stop rule
		List<BSplineData> references = references(26112029L, 100, 20);
		long worst = 0;
		Map<BSplineFitOutcome, Integer> outcomes = new EnumMap<>(BSplineFitOutcome.class);
		for (BSplineData data : references) {
			double tolerance = 2 * BSplineParamLsq.numericalFloor(data, CANDIDATE);
			BSplineFitResult result = BSplineParamLsq.approximate(data, 7, tolerance, 128,
					CANDIDATE, BSplineFitMonitor.NONE);
			worst = Math.max(worst, result.evaluations());
			outcomes.merge(result.outcome(), 1, Integer::sum);
		}
		System.out.println("DXF1 CONST cost q=7 eps=2*floor worstEvals=" + worst
				+ " outcomes=" + outcomes + " W_EVAL_MAX=" + CANDIDATE.workLimit());
		assertTrue(worst < CANDIDATE.workLimit());
	}
}
