/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.approximation;

import javax.annotation.CheckForNull;

import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.Operation;
import org.geocedg.common.math.bspline.BSplineFitResult;

/**
 * Immediate result of one conversion or approximation ({@code dxf-spline-approximation.md}
 * section 9): the created curve on success, or exactly one typed cause. It is an operation
 * result shown once and kept in the in-memory session report; it is never persisted and is
 * never a state of the reference.
 */
public final class DxfConversionResult {
	private final String referenceId;
	private final Operation operation;
	private final DxfConversionCause cause;
	private final String curveLabel;
	private final BSplineFitResult fit;
	private final int negativeZerosReplaced;
	private final String detail;

	private DxfConversionResult(String referenceId, Operation operation,
			DxfConversionCause cause, String curveLabel, BSplineFitResult fit,
			int negativeZerosReplaced, String detail) {
		this.referenceId = referenceId;
		this.operation = operation;
		this.cause = cause;
		this.curveLabel = curveLabel;
		this.fit = fit;
		this.negativeZerosReplaced = negativeZerosReplaced;
		this.detail = detail;
	}

	static DxfConversionResult success(String referenceId, Operation operation,
			String curveLabel, BSplineFitResult fit, int negativeZerosReplaced) {
		return new DxfConversionResult(referenceId, operation, null, curveLabel, fit,
				negativeZerosReplaced, null);
	}

	static DxfConversionResult failure(String referenceId, Operation operation,
			DxfConversionCause cause, BSplineFitResult fit, String detail) {
		return new DxfConversionResult(referenceId, operation, cause, null, fit, 0, detail);
	}

	/** @return store identifier of the reference, 32 lowercase hexadecimal digits */
	public String getReferenceId() {
		return referenceId;
	}

	/** @return requested operation */
	public Operation getOperation() {
		return operation;
	}

	/** @return whether the construction was created */
	public boolean isSuccess() {
		return cause == null;
	}

	/** @return the typed cause of a failure, or null on success */
	public @CheckForNull DxfConversionCause getCause() {
		return cause;
	}

	/** @return label of the created curve, or null on failure */
	public @CheckForNull String getCurveLabel() {
		return curveLabel;
	}

	/**
	 * @return result of the method for an approximation (measures on success; best indicator,
	 *         its point count, rounds and work on a failure of the method), else null
	 */
	public @CheckForNull BSplineFitResult getFit() {
		return fit;
	}

	/** @return number of {@code -0.0} replaced by {@code +0.0} before creation */
	public int getNegativeZerosReplaced() {
		return negativeZerosReplaced;
	}

	/** @return technical detail of a creation or persistence failure, or null */
	public @CheckForNull String getDetail() {
		return detail;
	}

	@Override
	public String toString() {
		return "DxfConversionResult[" + operation + " " + referenceId + " "
				+ (isSuccess() ? "created " + curveLabel : cause.name()) + "]";
	}
}
