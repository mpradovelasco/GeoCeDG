/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.batch;

import javax.annotation.CheckForNull;

import org.geocedg.common.importer.dxf.approximation.DxfConversionCause;
import org.geocedg.common.math.bspline.BSplineData;
import org.geocedg.common.math.bspline.BSplineParamLsq;
import org.geocedg.common.math.bspline.BSplineParamLsqConstants;

/**
 * Effective tolerance per reference of {@code cedg-dxf-batch-import/v1} section 6.3. It reuses
 * the helpers of {@code dxf-spline-approximation/v1} section 8 (AX-D6): no second formula. With
 * {@code f = 10^-5} the value is bit for bit {@link BSplineParamLsq#proposedTolerance} and the
 * floor notice is {@link BSplineParamLsq#floorDecidesProposal}.
 */
public final class DxfBatchTolerance {

	private final double tolerance;
	private final boolean floorDecides;
	private final DxfConversionCause failure;

	private DxfBatchTolerance(double tolerance, boolean floorDecides,
			@CheckForNull DxfConversionCause failure) {
		this.tolerance = tolerance;
		this.floorDecides = floorDecides;
		this.failure = failure;
	}

	/**
	 * @param data transformed data of the reference, in model units
	 * @param options batch options
	 * @return the effective tolerance or its typed failure
	 */
	public static DxfBatchTolerance of(BSplineData data, DxfBatchOptions options) {
		BSplineParamLsqConstants constants = BSplineParamLsqConstants.V1;
		double floor = BSplineParamLsq.numericalFloor(data, constants);
		if (options.toleranceMode() == DxfBatchOptions.ToleranceMode.ABSOLUTE) {
			double epsilon = options.absoluteTolerance();
			if (!Double.isFinite(epsilon) || epsilon <= 0) {
				return new DxfBatchTolerance(Double.NaN, false,
						DxfConversionCause.TOLERANCE_INVALID);
			}
			if (epsilon < floor) {
				return new DxfBatchTolerance(epsilon, false,
						DxfConversionCause.TOLERANCE_BELOW_NUMERICAL_FLOOR);
			}
			return new DxfBatchTolerance(epsilon, false, null);
		}
		double relative = options.relativeFactor() * BSplineParamLsq.controlPolygonDiagonal(data);
		double floorTerm = constants.proposalFloorMultiple() * floor;
		// the same expression as BSplineParamLsq.proposedTolerance, with f in place of 10^-5
		double epsilon = Math.max(relative, floorTerm);
		if (!Double.isFinite(epsilon) || epsilon <= 0) {
			return new DxfBatchTolerance(Double.NaN, false, DxfConversionCause.TOLERANCE_INVALID);
		}
		return new DxfBatchTolerance(epsilon, floorTerm > relative, null);
	}

	/** @return the effective tolerance in model units (NaN on failure) */
	public double tolerance() {
		return tolerance;
	}

	/** @return whether the floor term decides the tolerance (notice) */
	public boolean floorDecides() {
		return floorDecides;
	}

	/** @return the typed failure, or null */
	public @CheckForNull DxfConversionCause failure() {
		return failure;
	}
}
