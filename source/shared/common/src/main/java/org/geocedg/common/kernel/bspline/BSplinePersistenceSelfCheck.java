/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.kernel.bspline;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;

import org.geocedg.common.kernel.algos.AlgoBSpline;
import org.geocedg.common.math.bspline.BSplineData;
import org.geogebra.common.kernel.Kernel;
import org.geogebra.common.kernel.Macro;
import org.geogebra.common.kernel.MacroKernel;
import org.geogebra.common.kernel.algos.ConstructionElement;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.geos.GeoList;
import org.geogebra.common.kernel.geos.GeoNumberValue;

/**
 * Persistence self-check of {@code dxf-spline-approximation.md} section 12.3: after the
 * creation of a converted or approximating {@code BSpline} and before its Undo step is
 * stored, the new objects are serialized with the document writer of construction elements,
 * the result is parsed in an isolated reader (a separate macro kernel, as the locus macros
 * do, with every new label reserved so that nothing resolves in the live construction), and
 * the bit patterns of degree, knots and control points, the recomputed definition digest and
 * the provenance block read back are compared with what was computed. Any difference makes
 * the creation fail atomically with {@code PERSISTENCE_NOT_EXACT}; the comparison never
 * repairs anything. Reading the block here is the codec's own verification of its bytes, not
 * a read of its meaning (section 10.2).
 */
public final class BSplinePersistenceSelfCheck {

	private BSplinePersistenceSelfCheck() {
	}

	/** Outcome of one self-check. */
	public static final class Report {
		private final String difference;

		private Report(String difference) {
			this.difference = difference;
		}

		/** @return whether everything read back is bit-identical */
		public boolean isExact() {
			return difference == null;
		}

		/** @return first difference found, or null when exact */
		public String getDifference() {
			return difference;
		}

		@Override
		public String toString() {
			return isExact() ? "EXACT" : "PERSISTENCE_NOT_EXACT: " + difference;
		}
	}

	/**
	 * @param bspline the new command, with its block attached
	 * @param created every object of the creation step (inputs and the curve)
	 * @param expected the data the creation was computed from (after the {@code -0.0}
	 *            replacement of section 4.2)
	 * @param expectedBlock the block that was attached
	 * @return {@link Report#isExact()} or the first difference
	 */
	public static Report check(AlgoBSpline bspline, Collection<GeoElement> created,
			BSplineData expected, List<? extends Map.Entry<String, String>> expectedBlock) {
		Objects.requireNonNull(expected, "expected");
		Objects.requireNonNull(expectedBlock, "expectedBlock");
		GeoElement output = bspline.getOutput(0);
		TreeSet<ConstructionElement> elements = new TreeSet<>();
		for (GeoElement geo : created) {
			elements.add(geo.isIndependent() ? geo : geo.getParentAlgorithm());
		}
		elements.add(bspline);
		Kernel kernel = bspline.getKernel();
		MacroKernel isolated = kernel.newMacroKernel();
		for (GeoElement geo : created) {
			isolated.addReservedLabel(geo.getLabelSimple());
		}
		isolated.addReservedLabel(output.getLabelSimple());
		GeoElement reread;
		try {
			isolated.loadXML(Macro.buildMacroXML(kernel, elements).toString());
			reread = isolated.lookupLabel(output.getLabelSimple());
		} catch (Exception failure) {
			return new Report("isolated reader rejected the XML: " + failure);
		}
		if (reread == null || !(reread.getParentAlgorithm() instanceof AlgoBSpline)) {
			return new Report("the BSpline was not read back");
		}
		AlgoBSpline algorithm = (AlgoBSpline) reread.getParentAlgorithm();
		GeoElement[] input = algorithm.getInput();
		BSplineDefinition2D definition = BSplineDefinition2D.capture((GeoList) input[0],
				(GeoNumberValue) input[1], input.length > 2 ? (GeoList) input[2] : null);
		if (!definition.isValid()) {
			return new Report("the definition read back is undefined: "
					+ definition.getInvalidity());
		}
		String dataDifference = compare(expected, definition.getData());
		if (dataDifference != null) {
			return new Report(dataDifference);
		}
		BSplineProvenanceBlock block = BSplineProvenanceBlock.of(
				algorithm.getPersistedContract());
		if (!block.isInterpretable()) {
			return new Report("the block read back is " + block);
		}
		if (!block.getAttributes().equals(expectedBlock)) {
			return new Report("the block read back has other attributes");
		}
		String digest = definition.getDefinitionDigestHex();
		if (!digest.equals(block.getProvenance().getDefinitionDigest())) {
			return new Report("recomputed digest " + digest + " differs from definitionDigest");
		}
		return new Report(null);
	}

	private static String compare(BSplineData expected, BSplineData actual) {
		if (expected.degree() != actual.degree()) {
			return "degree " + actual.degree() + " instead of " + expected.degree();
		}
		String knots = compare("knot", expected.knots(), actual.knots());
		if (knots != null) {
			return knots;
		}
		String xs = compare("x", expected.xs(), actual.xs());
		return xs != null ? xs : compare("y", expected.ys(), actual.ys());
	}

	private static String compare(String name, double[] expected, double[] actual) {
		if (expected.length != actual.length) {
			return name + " count " + actual.length + " instead of " + expected.length;
		}
		for (int i = 0; i < expected.length; i++) {
			if (Double.doubleToRawLongBits(expected[i])
					!= Double.doubleToRawLongBits(actual[i])) {
				return name + " " + i + " is " + Double.toHexString(actual[i]) + " instead of "
						+ Double.toHexString(expected[i]);
			}
		}
		return null;
	}
}
