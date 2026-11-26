/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.approximation;

import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.math.bspline.BSplineData;
import org.geocedg.common.math.bspline.BSplineExactConversion;
import org.geocedg.common.math.bspline.BSplineParamLsq;
import org.geocedg.common.math.bspline.BSplineParamLsqConstants;

/**
 * Operation offered for one reference ({@code dxf-spline-approximation.md} sections 4.1, 4.4
 * and 5.4; decisions AX-D8 and AX-D11): exact conversion when the data allow it, otherwise
 * approximation when the initial knot vector fits in the largest point limit for some
 * admissible degree, otherwise none (the reference stays in the store and stays exportable).
 */
public enum DxfConversionOffer {
	/** "Convert to B-spline". */
	CONVERT,
	/** "Approximate...". */
	APPROXIMATE,
	/** Neither convertible nor approximable in v1. */
	NONE;

	/**
	 * @param reference imported reference
	 * @return the operation offered for its transformed data
	 */
	public static DxfConversionOffer of(DxfSplineReference reference) {
		BSplineData data = reference.data();
		if (BSplineExactConversion.convert(data).isConverted()) {
			return CONVERT;
		}
		return BSplineParamLsq.isApproximableWithSomeDegree(data,
				BSplineParamLsqConstants.MAX_POINT_LIMIT) ? APPROXIMATE : NONE;
	}
}
