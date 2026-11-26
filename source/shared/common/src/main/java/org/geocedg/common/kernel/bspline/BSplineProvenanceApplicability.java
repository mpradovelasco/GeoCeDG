/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.kernel.bspline;

/**
 * Applicability of a provenance block to the current revision of its {@code BSpline}
 * ({@code dxf-spline-approximation.md} section 11, closing BS-24; {@code bspline-2d.md}
 * section 10.5). It is a function of the current data only: it is computed at each revision,
 * never stored, and needs no identity or dependency. A change counts only when it changes the
 * digested data (degree, knots, control points, weights) of {@code bspline-2d.md} section
 * 12.3; style, name, visibility or layer never count; returning exactly to the same binary64
 * values restores applicability, and {@code -0.0} against {@code 0.0} loses it.
 */
public enum BSplineProvenanceApplicability {
	/** The revision is defined and its digest equals the recorded {@code definitionDigest}. */
	APPLICABLE,
	/** The revision is defined and the digests differ. */
	NOT_APPLICABLE_DEFINITION_CHANGED,
	/** The revision is undefined ({@code bspline-2d.md} section 7). */
	NOT_APPLICABLE_UNDEFINED,
	/** The block is not interpretable (section 10.3); decided before the revision state. */
	NOT_INTERPRETABLE;

	/**
	 * @param block parsed block of the command
	 * @param currentDefinitionDigest digest of the current definition (64 lowercase
	 *            hexadecimal digits), or null when the current revision is undefined
	 * @return applicability, or null when the command carries no block
	 */
	public static BSplineProvenanceApplicability of(BSplineProvenanceBlock block,
			String currentDefinitionDigest) {
		if (block == null || !block.isPresent()) {
			return null;
		}
		if (!block.isInterpretable()) {
			return NOT_INTERPRETABLE;
		}
		if (currentDefinitionDigest == null) {
			return NOT_APPLICABLE_UNDEFINED;
		}
		return block.getProvenance().getDefinitionDigest().equals(currentDefinitionDigest)
				? APPLICABLE : NOT_APPLICABLE_DEFINITION_CHANGED;
	}

	/**
	 * @param block parsed block of the command
	 * @param definition captured definition of the current revision, or null before the
	 *            output has its identity (treated as undefined)
	 * @return applicability, or null when the command carries no block
	 */
	public static BSplineProvenanceApplicability of(BSplineProvenanceBlock block,
			BSplineDefinition2D definition) {
		return of(block, definition == null ? null : definition.getDefinitionDigestHex());
	}

	/** @return whether the recorded measures are a current guarantee of the construction */
	public boolean isApplicable() {
		return this == APPLICABLE;
	}
}
