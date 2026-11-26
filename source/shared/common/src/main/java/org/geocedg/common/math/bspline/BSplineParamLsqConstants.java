/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.math.bspline;

/**
 * The constant set {@code bspline-param-lsq-constants/v1} of the approximation method
 * {@code bspline-param-lsq/v1} ({@code dxf-spline-approximation.md} section 8).
 *
 * <p><b>CANDIDATE - PENDING AUTHOR DECISION.</b> Every value below is the candidate of
 * section 8 (decision AX-D6), first measured by MAINT-A-DXF1-S0 and measured again by
 * MAINT-A-DXF1; fixing them, and freezing the label with them, is reserved to the author as a
 * closeout gate of MAINT-A-DXF1. Until then no provenance block may be written with them
 * outside the tests of that increment. This class is the only place where the values are
 * written; the method reads them from an instance, and variants exist only to measure the
 * effect of one value ({@link #isCandidateV1()} is then false and the label does not apply).</p>
 *
 * <p>The sample counts {@code K_FIT = 2q + 2}, {@code K_REF = 4q + 4} and
 * {@code K_VER = 8q + 8} and the 40 golden-section iterations are part of the rule identifiers
 * {@code uniform-2q2/v1}, {@code midgrid-4q4/v1} and {@code heldout-midgrid-8q8-golden40/v1};
 * they are exposed here as fixed functions, not as variable values.</p>
 */
public final class BSplineParamLsqConstants {
	/** Label of the constant set, named in the provenance block. */
	public static final String VERSION = "bspline-param-lsq-constants/v1";
	/** Maturity of every value of this class. */
	public static final String STATUS = "CANDIDATE - PENDING AUTHOR DECISION";
	/** Smallest admissible degree {@code q} (family limit). */
	public static final int MIN_DEGREE = 1;
	/** Largest admissible degree {@code q} (family limit, {@code bspline-2d/v1}). */
	public static final int MAX_DEGREE = 7;
	/** Largest admissible point limit {@code N_A} (family limit, {@code bspline-2d/v1}). */
	public static final int MAX_POINT_LIMIT = 128;
	/** Golden-section iterations of the verification rule (fixed by the rule identifier). */
	public static final int GOLDEN_ITERATIONS = 40;

	/** Candidate values of section 8. */
	public static final BSplineParamLsqConstants CANDIDATE_V1 = new BSplineParamLsqConstants(
			16, 3, 10_000_000L, 0x1.0p-40, 0x1.0p-40, 1.0E-6, 2.0, 3, 128);

	private final int roundLimit;
	private final int stagnationRounds;
	private final long workLimit;
	private final double rankThreshold;
	private final double floorFactor;
	private final double proposalRelativeFactor;
	private final double proposalFloorMultiple;
	private final int defaultDegree;
	private final int defaultPointLimit;

	private BSplineParamLsqConstants(int roundLimit, int stagnationRounds, long workLimit,
			double rankThreshold, double floorFactor, double proposalRelativeFactor,
			double proposalFloorMultiple, int defaultDegree, int defaultPointLimit) {
		this.roundLimit = roundLimit;
		this.stagnationRounds = stagnationRounds;
		this.workLimit = workLimit;
		this.rankThreshold = rankThreshold;
		this.floorFactor = floorFactor;
		this.proposalRelativeFactor = proposalRelativeFactor;
		this.proposalFloorMultiple = proposalFloorMultiple;
		this.defaultDegree = defaultDegree;
		this.defaultPointLimit = defaultPointLimit;
	}

	/** @return {@code R_MAX}: maximum number of fits (rounds), candidate 16 */
	public int roundLimit() {
		return roundLimit;
	}

	/** @return {@code STAG}: rounds without strict decrease of the best indicator, 3 */
	public int stagnationRounds() {
		return stagnationRounds;
	}

	/** @return {@code W_EVAL_MAX}: evaluations of the source or the fit, candidate 10^7 */
	public long workLimit() {
		return workLimit;
	}

	/** @return {@code rho_rank} of the numerical rank guard, candidate 2^-40 */
	public double rankThreshold() {
		return rankThreshold;
	}

	/** @return factor of the numerical floor {@code 2^-40 * S * max(1, w_max / w_min)} */
	public double floorFactor() {
		return floorFactor;
	}

	/** @return relative factor of the dialog proposal {@code 10^-6 * diag}, candidate */
	public double proposalRelativeFactor() {
		return proposalRelativeFactor;
	}

	/** @return multiple of the floor in the dialog proposal, candidate 2 */
	public double proposalFloorMultiple() {
		return proposalFloorMultiple;
	}

	/** @return default degree {@code q} of the dialog, candidate 3 (decision AX-D5) */
	public int defaultDegree() {
		return defaultDegree;
	}

	/** @return default point limit {@code N_A} of the dialog, candidate 128 */
	public int defaultPointLimit() {
		return defaultPointLimit;
	}

	/**
	 * @param q degree of the approximation
	 * @return {@code K_FIT(q) = 2q + 2} fit samples per common span
	 */
	public static int fitSamples(int q) {
		return 2 * q + 2;
	}

	/**
	 * @param q degree of the approximation
	 * @return {@code K_REF(q) = 4q + 4} refinement-grid points per common span
	 */
	public static int refinementPoints(int q) {
		return 4 * q + 4;
	}

	/**
	 * @param q degree of the approximation
	 * @return {@code K_VER(q) = 8q + 8} verification-grid points per common span
	 */
	public static int verificationPoints(int q) {
		return 8 * q + 8;
	}

	/** @return whether this instance holds exactly the candidate values of the label */
	public boolean isCandidateV1() {
		return roundLimit == CANDIDATE_V1.roundLimit
				&& stagnationRounds == CANDIDATE_V1.stagnationRounds
				&& workLimit == CANDIDATE_V1.workLimit
				&& rankThreshold == CANDIDATE_V1.rankThreshold
				&& floorFactor == CANDIDATE_V1.floorFactor
				&& proposalRelativeFactor == CANDIDATE_V1.proposalRelativeFactor
				&& proposalFloorMultiple == CANDIDATE_V1.proposalFloorMultiple
				&& defaultDegree == CANDIDATE_V1.defaultDegree
				&& defaultPointLimit == CANDIDATE_V1.defaultPointLimit;
	}

	/**
	 * @param value another {@code R_MAX}, at least 1
	 * @return a measurement variant
	 */
	public BSplineParamLsqConstants withRoundLimit(int value) {
		return new BSplineParamLsqConstants(Math.max(1, value), stagnationRounds, workLimit,
				rankThreshold, floorFactor, proposalRelativeFactor, proposalFloorMultiple,
				defaultDegree, defaultPointLimit);
	}

	/**
	 * @param value another {@code STAG}, at least 1
	 * @return a measurement variant
	 */
	public BSplineParamLsqConstants withStagnationRounds(int value) {
		return new BSplineParamLsqConstants(roundLimit, Math.max(1, value), workLimit,
				rankThreshold, floorFactor, proposalRelativeFactor, proposalFloorMultiple,
				defaultDegree, defaultPointLimit);
	}

	/**
	 * @param value another {@code W_EVAL_MAX}, at least 1
	 * @return a measurement variant
	 */
	public BSplineParamLsqConstants withWorkLimit(long value) {
		return new BSplineParamLsqConstants(roundLimit, stagnationRounds, Math.max(1, value),
				rankThreshold, floorFactor, proposalRelativeFactor, proposalFloorMultiple,
				defaultDegree, defaultPointLimit);
	}

	/**
	 * @param value another {@code rho_rank}, finite and in {@code [0, 1)}
	 * @return a measurement variant
	 */
	public BSplineParamLsqConstants withRankThreshold(double value) {
		if (!(value >= 0 && value < 1)) {
			throw new IllegalArgumentException("rank threshold " + value);
		}
		return new BSplineParamLsqConstants(roundLimit, stagnationRounds, workLimit, value,
				floorFactor, proposalRelativeFactor, proposalFloorMultiple, defaultDegree,
				defaultPointLimit);
	}

	@Override
	public String toString() {
		return VERSION + (isCandidateV1() ? "" : " (measurement variant)") + " [" + STATUS
				+ "] R_MAX=" + roundLimit + " STAG=" + stagnationRounds + " W_EVAL_MAX="
				+ workLimit + " rho_rank=" + rankThreshold + " floor=" + floorFactor
				+ " proposal=" + proposalRelativeFactor + "*diag, " + proposalFloorMultiple
				+ "*floor q=" + defaultDegree + " N_A=" + defaultPointLimit;
	}
}
