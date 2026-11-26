/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.kernel.bspline;

import java.util.Objects;

import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.SourceNature;

/**
 * The provenance fields of one imported reference that a provenance block copies
 * ({@code dxf-spline-approximation.md} sections 3 and 10.1): store identifier, nature, data
 * digests, file digest and base name, entity handle and layer, and the six transformation
 * coefficients. Plain values only; the creation service fills them from the store record.
 * They are provenance, never identity and never a DAG input.
 */
public final class BSplineReferenceProvenance {
	private final String referenceId;
	private final SourceNature nature;
	private final String sourceDataSha256;
	private final String referenceDataSha256;
	private final String sourceFileSha256;
	private final String sourceFileName;
	private final String sourceEntityHandle;
	private final String sourceEntityLayer;
	private final double[] transform;

	/**
	 * @param referenceId store identifier, 32 lowercase hexadecimal digits
	 * @param nature nature of the reference
	 * @param sourceDataSha256 the record's {@code sourceDigest}
	 * @param referenceDataSha256 the record's {@code dataDigest}
	 * @param sourceFileSha256 digest of the source file
	 * @param sourceFileName base name of the source file
	 * @param sourceEntityHandle entity handle
	 * @param sourceEntityLayer entity layer
	 * @param transform the six coefficients {@code a b c d e f}
	 */
	public BSplineReferenceProvenance(String referenceId, SourceNature nature,
			String sourceDataSha256, String referenceDataSha256, String sourceFileSha256,
			String sourceFileName, String sourceEntityHandle, String sourceEntityLayer,
			double[] transform) {
		this.referenceId = Objects.requireNonNull(referenceId, "referenceId");
		this.nature = Objects.requireNonNull(nature, "nature");
		this.sourceDataSha256 = Objects.requireNonNull(sourceDataSha256, "sourceDataSha256");
		this.referenceDataSha256 = Objects.requireNonNull(referenceDataSha256,
				"referenceDataSha256");
		this.sourceFileSha256 = Objects.requireNonNull(sourceFileSha256, "sourceFileSha256");
		this.sourceFileName = Objects.requireNonNull(sourceFileName, "sourceFileName");
		this.sourceEntityHandle = Objects.requireNonNull(sourceEntityHandle,
				"sourceEntityHandle");
		this.sourceEntityLayer = Objects.requireNonNull(sourceEntityLayer,
				"sourceEntityLayer");
		if (transform.length != BSplineApproximationProvenance.TRANSFORM_COEFFICIENTS) {
			throw new IllegalArgumentException("transform needs six coefficients");
		}
		this.transform = transform.clone();
	}

	/** @return store identifier */
	public String getReferenceId() {
		return referenceId;
	}

	/** @return nature of the reference */
	public SourceNature getNature() {
		return nature;
	}

	/** @return the record's {@code sourceDigest} */
	public String getSourceDataSha256() {
		return sourceDataSha256;
	}

	/** @return the record's {@code dataDigest} */
	public String getReferenceDataSha256() {
		return referenceDataSha256;
	}

	/** @return digest of the source file */
	public String getSourceFileSha256() {
		return sourceFileSha256;
	}

	/** @return base name of the source file */
	public String getSourceFileName() {
		return sourceFileName;
	}

	/** @return entity handle */
	public String getSourceEntityHandle() {
		return sourceEntityHandle;
	}

	/** @return entity layer */
	public String getSourceEntityLayer() {
		return sourceEntityLayer;
	}

	/** @return a copy of the six transformation coefficients */
	public double[] getTransform() {
		return transform.clone();
	}
}
