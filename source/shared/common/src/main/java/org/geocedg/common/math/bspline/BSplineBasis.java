/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.math.bspline;

/**
 * Non-zero B-spline basis values on one span by the Cox-de Boor recurrence in its
 * triangular form (The NURBS Book, algorithm A2.2), with a fixed order of operations and only
 * {@code + - * /}. Used by {@code bspline-param-lsq/v1} for the rows of its least-squares
 * matrix ({@code dxf-spline-approximation.md} section 5.6).
 */
final class BSplineBasis {

	private BSplineBasis() {
	}

	/**
	 * @param knots knot vector
	 * @param degree degree {@code q}
	 * @param span knot index {@code j} of the non-degenerate span that owns {@code u}
	 * @param u parameter inside that span
	 * @return {@code N_{j-q,q}(u) .. N_{j,q}(u)}
	 */
	static double[] values(double[] knots, int degree, int span, double u) {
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
}
