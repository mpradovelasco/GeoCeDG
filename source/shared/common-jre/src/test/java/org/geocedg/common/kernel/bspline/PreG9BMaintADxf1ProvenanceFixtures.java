/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.kernel.bspline;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * PRE-G9B-MAINT-A-DXF1-M test fixtures: complete provenance blocks of the grammar
 * {@code approximationProvenance version="1"} ({@code dxf-spline-approximation.md} section
 * 10.1) as ordered attribute lists, their XML form and small list edits. Fixture values only;
 * MAINT-A-DXF1-M writes no block in product code.
 */
final class PreG9BMaintADxf1ProvenanceFixtures {
	static final String REFERENCE_ID = "0123456789abcdef0123456789abcdef";
	static final String SOURCE_DIGEST =
			"1111111111111111111111111111111111111111111111111111111111111111";
	static final String DATA_DIGEST =
			"2222222222222222222222222222222222222222222222222222222222222222";
	static final String FILE_DIGEST =
			"3333333333333333333333333333333333333333333333333333333333333333";
	static final String OTHER_DIGEST =
			"4444444444444444444444444444444444444444444444444444444444444444";
	/** Raw (XML-decoded) file name with characters that need XML escaping and one escape. */
	static final String RAW_FILE_NAME = "plan & <survey> \"q\" a\\u{5C}b.dxf";
	/** {@link #RAW_FILE_NAME} after the code-point escape is decoded. */
	static final String FILE_NAME = "plan & <survey> \"q\" a\\b.dxf";
	static final String RAW_LAYER = "CURVES\\u{9}X";
	static final String LAYER = "CURVES\tX";
	static final double[] TRANSFORM = {1, -0.0, 0, 1, 1e6, 2.5};
	static final double TOLERANCE = 1.414e-6;
	static final double RESIDUAL_MAX = 4.1e-7;
	static final double RESIDUAL_RMS = 2.0e-7;
	static final double ERROR_ESTIMATE = 5.49e-7;
	static final double CONDITION = 1.535;
	static final double BOUND = 1.2e-6;

	private PreG9BMaintADxf1ProvenanceFixtures() {
	}

	static String bits(double value) {
		String hex = Long.toHexString(Double.doubleToRawLongBits(value));
		return "0000000000000000".substring(hex.length()) + hex;
	}

	static String transformText(double... coefficients) {
		StringBuilder text = new StringBuilder();
		for (double coefficient : coefficients) {
			text.append(text.length() == 0 ? "" : " ").append(bits(coefficient));
		}
		return text.toString();
	}

	private static void put(List<Map.Entry<String, String>> list, String name, String value) {
		list.add(new AbstractMap.SimpleImmutableEntry<>(name, value));
	}

	/** Exact conversion block, 15 attributes in the written order. */
	static List<Map.Entry<String, String>> exact(String definitionDigest) {
		List<Map.Entry<String, String>> list = new ArrayList<>();
		put(list, "version", "1");
		put(list, "operation", "EXACT_CONVERSION");
		put(list, "method", "exact-conversion/v1");
		put(list, "sourceContract", "dxf-spline-reference/v1");
		put(list, "storeContract", "cedg-reference-store/v1");
		put(list, "referenceId", REFERENCE_ID);
		put(list, "sourceNature", "RATIONAL_EQUAL_WEIGHTS");
		put(list, "sourceDataSha256", SOURCE_DIGEST);
		put(list, "referenceDataSha256", DATA_DIGEST);
		put(list, "sourceFileSha256", FILE_DIGEST);
		put(list, "sourceFileName", RAW_FILE_NAME);
		put(list, "sourceEntityHandle", "2A");
		put(list, "sourceEntityLayer", RAW_LAYER);
		put(list, "transform", transformText(TRANSFORM));
		put(list, "definitionDigest", definitionDigest);
		return list;
	}

	/** Approximation block: 30 attributes, or 31 when the bound status is CERTIFIED. */
	static List<Map.Entry<String, String>> approximation(String definitionDigest,
			String boundStatus) {
		List<Map.Entry<String, String>> list = exact(definitionDigest);
		set(list, "operation", "APPROXIMATION");
		set(list, "method", "bspline-param-lsq/v1");
		set(list, "sourceNature", "RATIONAL");
		put(list, "degree", "3");
		put(list, "controlPoints", "19");
		put(list, "pointLimit", "128");
		put(list, "rounds", "4");
		put(list, "tolerance", bits(TOLERANCE));
		put(list, "constantsVersion", "bspline-param-lsq-constants/v1");
		put(list, "knotStrategy", "source-knots-bisection/v1");
		put(list, "sampleRule", "uniform-2q2/v1");
		put(list, "refinementRule", "midgrid-4q4/v1");
		put(list, "verificationRule", "heldout-midgrid-8q8-golden40/v1");
		put(list, "residualMax", bits(RESIDUAL_MAX));
		put(list, "residualRms", bits(RESIDUAL_RMS));
		put(list, "errorEstimate", bits(ERROR_ESTIMATE));
		put(list, "conditionEstimate", bits(CONDITION));
		put(list, "boundStatus", boundStatus);
		if ("CERTIFIED".equals(boundStatus)) {
			put(list, "certifiedBound", bits(BOUND));
		}
		return list;
	}

	/** Replaces the value of the first attribute of that name (it must exist). */
	static List<Map.Entry<String, String>> set(List<Map.Entry<String, String>> list,
			String name, String value) {
		for (int index = 0; index < list.size(); index++) {
			if (list.get(index).getKey().equals(name)) {
				list.set(index, new AbstractMap.SimpleImmutableEntry<>(name, value));
				return list;
			}
		}
		throw new IllegalArgumentException("no attribute " + name);
	}

	/** @return a copy without the attribute of that name */
	static List<Map.Entry<String, String>> without(List<Map.Entry<String, String>> list,
			String name) {
		List<Map.Entry<String, String>> copy = new ArrayList<>();
		for (Map.Entry<String, String> entry : list) {
			if (!entry.getKey().equals(name)) {
				copy.add(entry);
			}
		}
		return copy;
	}

	/** @return the same attributes with an appended one */
	static List<Map.Entry<String, String>> with(List<Map.Entry<String, String>> list,
			String name, String value) {
		List<Map.Entry<String, String>> copy = new ArrayList<>(list);
		put(copy, name, value);
		return copy;
	}

	/** XML of the family element with the block, as the MAINT-A2 writer lays it out. */
	static String familyElementXml(String knotRule, List<Map.Entry<String, String>> block) {
		StringBuilder xml = new StringBuilder("<geocedgBSpline contract=\"bspline-2d/v1\" knots=\"")
				.append(knotRule).append("\">\n\t\t<approximationProvenance");
		for (Map.Entry<String, String> attribute : block) {
			xml.append(' ').append(attribute.getKey()).append("=\"")
					.append(escapeXml(attribute.getValue())).append('"');
		}
		return xml.append("/>\n</geocedgBSpline>\n").toString();
	}

	private static String escapeXml(String value) {
		return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
				.replace("\"", "&quot;").replace("\t", "&#9;");
	}
}
