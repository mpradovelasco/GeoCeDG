/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.batch;

import java.util.Objects;

import javax.annotation.CheckForNull;

import org.geocedg.common.importer.dxf.approximation.DxfConversionCause;
import org.geocedg.common.math.bspline.BSplineParamLsqConstants;

/**
 * Options of one batch of {@code cedg-dxf-batch-import/v1} (section 6), edited in the dialog
 * before the batch runs. Immutable.
 *
 * <p>The relative factor {@code f} is a batch parameter distinct from the frozen proposal
 * factor of AX-D6; its default equals that factor, so the default reproduces the AX-D6
 * proposal bit for bit (section 6.2). The constants of {@code bspline-param-lsq-constants/v1}
 * are never batch parameters.</p>
 */
public final class DxfBatchOptions {

	/** Mode of the batch (section 6.1). */
	public enum Mode {
		/** exactly the existing import of references */
		REFERENCES_ONLY,
		/** the composite document transaction with constructions */
		REFERENCES_AND_CONSTRUCTIONS
	}

	/** Tolerance mode (section 6.2, DB-8). */
	public enum ToleranceMode {
		/** {@code eps_r = max(f * D_r, 2 * eps_floor,r)} per reference */
		RELATIVE,
		/** one absolute tolerance in model units */
		ABSOLUTE
	}

	/** Upper bound of the degree (dxf-spline-approximation/v1 section 5.3). */
	public static final int MAX_DEGREE = 7;

	private final Mode mode;
	private final boolean approximation;
	private final int degree;
	private final int pointLimit;
	private final ToleranceMode toleranceMode;
	private final double relativeFactor;
	private final double absoluteTolerance;

	private DxfBatchOptions(Mode mode, boolean approximation, int degree, int pointLimit,
			ToleranceMode toleranceMode, double relativeFactor, double absoluteTolerance) {
		this.mode = Objects.requireNonNull(mode, "mode");
		this.approximation = approximation;
		this.degree = degree;
		this.pointLimit = pointLimit;
		this.toleranceMode = Objects.requireNonNull(toleranceMode, "toleranceMode");
		this.relativeFactor = relativeFactor;
		this.absoluteTolerance = absoluteTolerance;
	}

	/**
	 * @return the defaults of section 6.2: references only, approximation off (DB-19), degree
	 *         3, point limit 128, relative tolerance with the AX-D6 factor
	 */
	public static DxfBatchOptions defaults() {
		BSplineParamLsqConstants constants = BSplineParamLsqConstants.V1;
		return new DxfBatchOptions(Mode.REFERENCES_ONLY, false, constants.defaultDegree(),
				constants.defaultPointLimit(), ToleranceMode.RELATIVE,
				constants.proposalRelativeFactor(), Double.NaN);
	}

	/**
	 * @param value mode
	 * @return a copy with that mode
	 */
	public DxfBatchOptions withMode(Mode value) {
		return new DxfBatchOptions(value, approximation, degree, pointLimit, toleranceMode,
				relativeFactor, absoluteTolerance);
	}

	/**
	 * @param value whether approximation is on
	 * @return a copy
	 */
	public DxfBatchOptions withApproximation(boolean value) {
		return new DxfBatchOptions(mode, value, degree, pointLimit, toleranceMode,
				relativeFactor, absoluteTolerance);
	}

	/**
	 * @param value degree {@code q}
	 * @return a copy
	 */
	public DxfBatchOptions withDegree(int value) {
		return new DxfBatchOptions(mode, approximation, value, pointLimit, toleranceMode,
				relativeFactor, absoluteTolerance);
	}

	/**
	 * @param value point limit {@code N_A}
	 * @return a copy
	 */
	public DxfBatchOptions withPointLimit(int value) {
		return new DxfBatchOptions(mode, approximation, degree, value, toleranceMode,
				relativeFactor, absoluteTolerance);
	}

	/**
	 * @param factor relative factor {@code f}
	 * @return a copy in relative mode
	 */
	public DxfBatchOptions withRelativeTolerance(double factor) {
		return new DxfBatchOptions(mode, approximation, degree, pointLimit,
				ToleranceMode.RELATIVE, factor, absoluteTolerance);
	}

	/**
	 * @param tolerance absolute tolerance in model units
	 * @return a copy in absolute mode
	 */
	public DxfBatchOptions withAbsoluteTolerance(double tolerance) {
		return new DxfBatchOptions(mode, approximation, degree, pointLimit,
				ToleranceMode.ABSOLUTE, relativeFactor, tolerance);
	}

	/**
	 * Section 6.2 rules, checked in the dialog before running.
	 *
	 * @return the typed cause of the first invalid value, or null
	 */
	public @CheckForNull DxfConversionCause invalidCause() {
		if (!approximation) {
			return null;
		}
		if (degree < 1 || degree > MAX_DEGREE) {
			return DxfConversionCause.DEGREE_OUT_OF_RANGE;
		}
		int maxPoints = BSplineParamLsqConstants.V1.defaultPointLimit();
		if (pointLimit < degree + 1 || pointLimit > maxPoints) {
			return DxfConversionCause.POINT_LIMIT_INVALID;
		}
		double tolerance = toleranceMode == ToleranceMode.RELATIVE ? relativeFactor
				: absoluteTolerance;
		if (!Double.isFinite(tolerance) || tolerance <= 0) {
			return DxfConversionCause.TOLERANCE_INVALID;
		}
		return null;
	}

	/** @return mode */
	public Mode mode() {
		return mode;
	}

	/** @return whether approximation is on */
	public boolean approximation() {
		return approximation;
	}

	/** @return degree {@code q} */
	public int degree() {
		return degree;
	}

	/** @return point limit {@code N_A} */
	public int pointLimit() {
		return pointLimit;
	}

	/** @return tolerance mode */
	public ToleranceMode toleranceMode() {
		return toleranceMode;
	}

	/** @return relative factor {@code f} */
	public double relativeFactor() {
		return relativeFactor;
	}

	/** @return absolute tolerance, or NaN when not typed */
	public double absoluteTolerance() {
		return absoluteTolerance;
	}

	@Override
	public String toString() {
		return "DxfBatchOptions[" + mode + ", approximation=" + approximation + ", q=" + degree
				+ ", N_A=" + pointLimit + ", " + toleranceMode + ", f=" + relativeFactor
				+ ", eps_abs=" + absoluteTolerance + "]";
	}
}
