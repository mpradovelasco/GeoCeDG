/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.kernel.bspline;

import java.util.List;
import java.util.Map;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP test bridge: exposes the DXF1-M provenance fixtures
 * ({@link PreG9BMaintADxf1ProvenanceFixtures}, package-private) to the export tests, so that
 * blocks are written as fixtures by the DXF1-M helper and read through the DXF1-M parser,
 * never redefined. Only the reference identifier and the two digests the resolver reads are
 * set.
 */
public final class PreG9BMaintADxf0ExpProvenanceBridge {

	/** The family element of a BSpline with explicit knots and no block. */
	public static final String ELEMENT_EXPLICIT =
			"<geocedgBSpline contract=\"bspline-2d/v1\" knots=\"explicit\"/>\n";

	private PreG9BMaintADxf0ExpProvenanceBridge() {
	}

	/**
	 * @param referenceId 32-hex identifier named by the block
	 * @param referenceDataSha256 recorded reference data digest
	 * @param definitionDigest recorded definition digest
	 * @return a complete exact-conversion block in written order
	 */
	public static List<Map.Entry<String, String>> exact(String referenceId,
			String referenceDataSha256, String definitionDigest) {
		List<Map.Entry<String, String>> block =
				PreG9BMaintADxf1ProvenanceFixtures.exact(definitionDigest);
		PreG9BMaintADxf1ProvenanceFixtures.set(block, "referenceId", referenceId);
		PreG9BMaintADxf1ProvenanceFixtures.set(block, "referenceDataSha256",
				referenceDataSha256);
		return block;
	}

	/**
	 * @param referenceId 32-hex identifier named by the block
	 * @param referenceDataSha256 recorded reference data digest
	 * @param definitionDigest recorded definition digest
	 * @return a complete approximation block (bound not computed) in written order
	 */
	public static List<Map.Entry<String, String>> approximation(String referenceId,
			String referenceDataSha256, String definitionDigest) {
		List<Map.Entry<String, String>> block = PreG9BMaintADxf1ProvenanceFixtures
				.approximation(definitionDigest, "NOT_COMPUTED");
		PreG9BMaintADxf1ProvenanceFixtures.set(block, "referenceId", referenceId);
		PreG9BMaintADxf1ProvenanceFixtures.set(block, "referenceDataSha256",
				referenceDataSha256);
		return block;
	}

	/**
	 * @param block block attributes
	 * @return the same block with an attribute outside the grammar (not interpretable)
	 */
	public static List<Map.Entry<String, String>> broken(List<Map.Entry<String, String>> block) {
		return PreG9BMaintADxf1ProvenanceFixtures.with(block, "extra", "x");
	}

	/**
	 * @param block block attributes
	 * @return the family element XML with the block, as the MAINT-A2 writer lays it out
	 */
	public static String familyElementXml(List<Map.Entry<String, String>> block) {
		return PreG9BMaintADxf1ProvenanceFixtures.familyElementXml(
				BSplineContractXml.KNOTS_EXPLICIT, block);
	}
}
