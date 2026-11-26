/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.math.bspline;

import java.util.Objects;

import javax.annotation.CheckForNull;

/**
 * Exact conversion {@code exact-conversion/v1} of {@code dxf-spline-approximation.md} section 4
 * on the binary64 data of a reference: the same degree, the same knots and the same control
 * points, bit for bit except the sign of zero, with implicit unit weights. It is decided by
 * exact binary64 comparison only; no evaluation is compared and no measure is computed.
 *
 * <p>Criterion (section 4.1), in this order: (1) the effective weights are all exactly equal
 * (implicit unit weights included), which is the data form of the natures
 * {@code POLYNOMIAL} and {@code RATIONAL_EQUAL_WEIGHTS}; a {@code RATIONAL} reference is never
 * convertible in v1; (2) the data satisfy the family preconditions of
 * {@code bspline-2d/v1}. A common weight is dropped ({@link BSplineData#polynomialEquivalent()}),
 * never normalized otherwise. Every {@code -0.0} of the knots and coordinates is replaced by
 * {@code +0.0} before creation (decision AX-D12), and the number of replacements is
 * reported.</p>
 */
public final class BSplineExactConversion {
	/** Method identifier. */
	public static final String METHOD = "exact-conversion/v1";
	/** Limits of {@code bspline-2d/v1}. */
	public static final BSplineLimits FAMILY_LIMITS = BSplineLimits.of(
			BSplineParamLsqConstants.MAX_DEGREE, BSplineParamLsqConstants.MAX_POINT_LIMIT);

	/** Outcome of the criterion. */
	public enum Status {
		/** Convertible: the data are returned. */
		CONVERTED,
		/** Criterion 1 fails: the weights are not all equal. */
		NOT_POLYNOMIAL_EQUIVALENT,
		/** Criterion 2 fails: outside the family preconditions (non-convertible). */
		OUTSIDE_FAMILY_LIMITS
	}

	private final Status status;
	private final BSplineData data;
	private final BSplineDataCause familyCause;
	private final int negativeZerosReplaced;

	private BSplineExactConversion(Status status, BSplineData data,
			BSplineDataCause familyCause, int negativeZerosReplaced) {
		this.status = status;
		this.data = data;
		this.familyCause = familyCause;
		this.negativeZerosReplaced = negativeZerosReplaced;
	}

	/**
	 * Applies the criterion of section 4.1 to the data of a reference.
	 *
	 * @param source validated data of the reference (after its transformation)
	 * @return the converted polynomial data or the typed reason why it is not convertible
	 */
	public static BSplineExactConversion convert(BSplineData source) {
		Objects.requireNonNull(source, "source");
		BSplineData polynomial = source.polynomialEquivalent();
		if (polynomial == null) {
			return new BSplineExactConversion(Status.NOT_POLYNOMIAL_EQUIVALENT, null, null, 0);
		}
		ZeroNormalized normalized = normalizeNegativeZeros(polynomial);
		BSplineValidation validation = BSplineData.validate(polynomial.degree(),
				normalized.knots, normalized.xs, normalized.ys, null, FAMILY_LIMITS);
		if (!validation.isValid()) {
			return new BSplineExactConversion(Status.OUTSIDE_FAMILY_LIMITS, null,
					validation.cause(), 0);
		}
		return new BSplineExactConversion(Status.CONVERTED, validation.data(), null,
				normalized.replaced);
	}

	/**
	 * @param data polynomial or rational data
	 * @return the same data with every {@code -0.0} of the knots and coordinates replaced by
	 *         {@code +0.0} (weights are positive); equal under binary64 {@code ==}, the same
	 *         curve
	 */
	public static BSplineData withoutNegativeZeros(BSplineData data) {
		ZeroNormalized normalized = normalizeNegativeZeros(data);
		if (normalized.replaced == 0) {
			return data;
		}
		return BSplineData.trusted(data.degree(), normalized.knots, normalized.xs,
				normalized.ys, data.explicitWeights());
	}

	/**
	 * @param data any data
	 * @return number of {@code -0.0} bit patterns among its knots and coordinates
	 */
	public static int countNegativeZeros(BSplineData data) {
		return normalizeNegativeZeros(data).replaced;
	}

	/** @return outcome of the criterion */
	public Status status() {
		return status;
	}

	/** @return whether the reference is convertible */
	public boolean isConverted() {
		return status == Status.CONVERTED;
	}

	/** @return converted polynomial data without {@code -0.0}, or null unless converted */
	public @CheckForNull BSplineData data() {
		return data;
	}

	/** @return the family cause when outside the family limits, else null */
	public @CheckForNull BSplineDataCause familyCause() {
		return familyCause;
	}

	/** @return number of {@code -0.0} replaced by {@code +0.0} (reported in Details) */
	public int negativeZerosReplaced() {
		return negativeZerosReplaced;
	}

	private static final class ZeroNormalized {
		private final double[] knots;
		private final double[] xs;
		private final double[] ys;
		private int replaced;

		ZeroNormalized(BSplineData data) {
			knots = data.knots();
			xs = data.xs();
			ys = data.ys();
		}

		void normalize(double[] values) {
			for (int i = 0; i < values.length; i++) {
				if (Double.doubleToRawLongBits(values[i]) == Long.MIN_VALUE) {
					values[i] = 0.0;
					replaced++;
				}
			}
		}
	}

	private static ZeroNormalized normalizeNegativeZeros(BSplineData data) {
		ZeroNormalized normalized = new ZeroNormalized(data);
		normalized.normalize(normalized.knots);
		normalized.normalize(normalized.xs);
		normalized.normalize(normalized.ys);
		return normalized;
	}
}
