/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.kernel.bspline;

import java.util.Objects;

import org.geocedg.common.kernel.algos.AlgoBSpline;
import org.geogebra.common.kernel.algos.AlgoElement;
import org.geogebra.common.kernel.kernelND.GeoElementND;

/**
 * Read-only snapshot of the provenance state of one live {@code BSpline} at its current
 * revision ({@code dxf-spline-approximation.md} sections 10 and 11). MAINT-A-DXF1-M: the
 * only entry point outside the family for the two informative reads that section 10.2 and
 * {@code bspline-2d.md} section 10.5 permit, the presentation of the conversion or
 * approximation state to the user and the disposition resolver of
 * {@code cedg-reference-export/v1} section 6.3.
 *
 * <p>Taking a snapshot reads the block kept by the command and the captured definition of the
 * current revision; it changes nothing, is not a DAG input or a dependency, caches nothing
 * and stores no state. Take a new snapshot after any change of the construction.</p>
 */
public final class BSplineProvenanceInspection {
	private final BSplineProvenanceBlock block;
	private final String currentDefinitionDigest;
	private final BSplineProvenanceApplicability applicability;

	private BSplineProvenanceInspection(BSplineProvenanceBlock block,
			String currentDefinitionDigest) {
		this.block = block;
		this.currentDefinitionDigest = currentDefinitionDigest;
		this.applicability = BSplineProvenanceApplicability.of(block, currentDefinitionDigest);
	}

	/**
	 * @param algorithm parent algorithm of a native {@code BSpline}
	 * @return snapshot of its block and applicability at the current revision
	 */
	public static BSplineProvenanceInspection of(AlgoBSpline algorithm) {
		Objects.requireNonNull(algorithm, "algorithm");
		BSplineDefinition2D definition = algorithm.getCapturedDefinition();
		return new BSplineProvenanceInspection(
				BSplineProvenanceBlock.of(algorithm.getPersistedContract()),
				definition == null ? null : definition.getDefinitionDigestHex());
	}

	/**
	 * @param element any construction element, or null
	 * @return snapshot when the element is the output of a native {@code BSpline}, else null
	 */
	public static BSplineProvenanceInspection ofElement(GeoElementND element) {
		AlgoElement parent = element == null ? null : element.getParentAlgorithm();
		return parent instanceof AlgoBSpline ? of((AlgoBSpline) parent) : null;
	}

	/** @return parsed block, {@link BSplineProvenanceBlock.Status#ABSENT} when none */
	public BSplineProvenanceBlock getBlock() {
		return block;
	}

	/** @return whether the command carries a block, whatever its state */
	public boolean hasBlock() {
		return block.isPresent();
	}

	/** @return interpreted provenance, or null when absent or not interpretable */
	public BSplineApproximationProvenance getProvenance() {
		return block.getProvenance();
	}

	/**
	 * @return reference named by the block (32 lowercase hexadecimal digits), also when the
	 *         block is not interpretable, or null when it names none
	 */
	public String getNamedReferenceId() {
		return block.getNamedReferenceId();
	}

	/** @return applicability at the current revision, or null when there is no block */
	public BSplineProvenanceApplicability getApplicability() {
		return applicability;
	}

	/** @return whether the current revision is defined ({@code bspline-2d.md} section 7) */
	public boolean isRevisionDefined() {
		return currentDefinitionDigest != null;
	}

	/**
	 * @return digest of the current definition ({@code bspline-2d.md} section 12.3, derived,
	 *         never persisted), or null when the revision is undefined
	 */
	public String getCurrentDefinitionDigest() {
		return currentDefinitionDigest;
	}
}
