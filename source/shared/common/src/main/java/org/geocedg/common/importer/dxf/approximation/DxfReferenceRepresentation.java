/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.approximation;

import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.Operation;
import org.geocedg.common.kernel.bspline.BSplineProvenanceApplicability;
import org.geocedg.common.kernel.bspline.BSplineProvenanceInspection;
import org.geogebra.common.kernel.Construction;
import org.geogebra.common.kernel.geos.GeoElement;

/**
 * Short state of a reference shown to the user ({@code dxf-spline-approximation.md}
 * section 14; states of {@code cedg-reference-export/v1} section 6.4 without the user's
 * export choice). It is an informative read of the passive provenance blocks of the current
 * {@code Construction} (the presentation read permitted by section 10.2), computed at each
 * call and never stored: "No CeDG representation", "Converted", "Approximated", "Related
 * construction modified" or "Association unresolved". The export disposition itself belongs
 * to the export resolver; the two reads follow the same rules of section 6.3.
 */
public enum DxfReferenceRepresentation {
	/** No defined construction represents or names the reference. */
	NO_CEDG_REPRESENTATION,
	/** A defined construction validly represents it by exact conversion. */
	REPRESENTED_EXACT,
	/** A defined construction validly represents it by approximation. */
	REPRESENTED_APPROXIMATION,
	/** A related construction exists, but its definition changed. */
	RELATED_CONSTRUCTION_MODIFIED,
	/** A construction names it with a block not interpretable or another data digest. */
	ASSOCIATION_UNRESOLVED;

	/**
	 * @param referenceId store identifier (32 lowercase hexadecimal digits)
	 * @param dataDigest the reference's {@code dataDigest}
	 * @param construction current construction
	 * @return the state, in the precedence order of export section 6.4
	 */
	public static DxfReferenceRepresentation of(String referenceId, String dataDigest,
			Construction construction) {
		boolean exact = false;
		boolean approximation = false;
		boolean modified = false;
		boolean unresolved = false;
		for (GeoElement geo : construction.getGeoSetConstructionOrder()) {
			BSplineProvenanceInspection inspection = BSplineProvenanceInspection.ofElement(geo);
			if (inspection == null || !inspection.hasBlock() || !geo.isDefined()
					|| !inspection.isRevisionDefined()
					|| !referenceId.equals(inspection.getNamedReferenceId())) {
				continue;
			}
			BSplineApproximationProvenance provenance = inspection.getProvenance();
			if (provenance == null
					|| !dataDigest.equals(provenance.getReferenceDataSha256())) {
				unresolved = true;
			} else if (inspection.getApplicability() == BSplineProvenanceApplicability
					.APPLICABLE) {
				exact |= provenance.getOperation() == Operation.EXACT_CONVERSION;
				approximation |= provenance.getOperation() == Operation.APPROXIMATION;
			} else {
				modified = true;
			}
		}
		if (exact) {
			return REPRESENTED_EXACT;
		}
		if (approximation) {
			return REPRESENTED_APPROXIMATION;
		}
		if (modified) {
			return RELATED_CONSTRUCTION_MODIFIED;
		}
		return unresolved ? ASSOCIATION_UNRESOLVED : NO_CEDG_REPRESENTATION;
	}

	/**
	 * Removal confirmation of {@code cedg-reference-store/v1} section 7 (RC-22): the live
	 * constructions whose provenance block names the reference, interpretable or not.
	 *
	 * @param construction current construction
	 * @param referenceId store identifier
	 * @return number of {@code BSpline} constructions naming it
	 */
	public static int namingCount(Construction construction, String referenceId) {
		int count = 0;
		for (GeoElement geo : construction.getGeoSetConstructionOrder()) {
			BSplineProvenanceInspection inspection = BSplineProvenanceInspection.ofElement(geo);
			if (inspection != null && referenceId.equals(inspection.getNamedReferenceId())) {
				count++;
			}
		}
		return count;
	}
}
