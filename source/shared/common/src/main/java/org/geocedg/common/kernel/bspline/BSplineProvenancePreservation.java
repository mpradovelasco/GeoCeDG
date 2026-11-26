/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.kernel.bspline;

import org.geocedg.common.kernel.algos.AlgoBSpline;
import org.geogebra.common.kernel.algos.AlgoElement;

/**
 * Keeps the passive provenance block of a {@code BSpline} through the replacement route of a
 * compatible redefinition ({@code bspline-2d.md} section 10.5; {@code dxf-spline-approximation.md}
 * section 2 fact 7, section 13.1 and decision AX-D13, closing KD-1 of MAINT-A-DXF1-S0). The
 * replacement route builds a new {@code AlgoBSpline} without the block; depending on the
 * construction it then installs the new element directly or rebuilds the construction from
 * XML written from the new command. This hook runs once, when the replacement starts, and
 * copies the block of the replaced command to the new one, so that every later step (direct
 * installation, XML snapshot and rebuild, collected redefinition) carries it. It changes no
 * grammar, no geometry and no dependency: the applicability of the copied block is
 * recomputed from the new definition by digest (section 11). A replacement by another family
 * keeps nothing, as section 10.5 requires.
 */
public final class BSplineProvenancePreservation {

	private BSplineProvenancePreservation() {
	}

	/**
	 * @param replaced parent algorithm of the replaced element, or null
	 * @param replacement parent algorithm of the replacement element, or null
	 * @return whether a block was carried over
	 */
	public static boolean beforeReplacement(AlgoElement replaced, AlgoElement replacement) {
		if (!(replaced instanceof AlgoBSpline) || !(replacement instanceof AlgoBSpline)
				|| replaced == replacement) {
			return false;
		}
		AlgoBSpline from = (AlgoBSpline) replaced;
		AlgoBSpline to = (AlgoBSpline) replacement;
		if (!from.getV2RedefineContractId().equals(to.getV2RedefineContractId())) {
			return false;
		}
		BSplineContractXml.PersistedContract kept = from.getPersistedContract();
		if (!kept.hasApproximationProvenance()) {
			return false;
		}
		to.restorePersistedContract(kept.withKnotRule(to.getKnotRule()));
		return true;
	}
}
