/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.kernel.bspline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.geocedg.common.kernel.algos.AlgoBSpline;
import org.geocedg.common.kernel.algos.AlgoSplineV2;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.SourceNature;
import org.geocedg.common.kernel.bspline.BSplineContractException.Code;
import org.geocedg.common.kernel.geos.GeoLocusV2;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geocedg.common.math.bspline.BSplineData;
import org.geocedg.common.math.bspline.BSplineExactConversion;
import org.geocedg.common.math.bspline.BSplineFitMonitor;
import org.geocedg.common.math.bspline.BSplineFitResult;
import org.geocedg.common.math.bspline.BSplineLimits;
import org.geocedg.common.math.bspline.BSplineParamLsq;
import org.geocedg.common.math.bspline.BSplineParamLsqConstants;
import org.geocedg.common.math.bspline.BSplineValidation;
import org.geogebra.common.AppCommonFactory;
import org.geogebra.common.BaseUnitTest;
import org.geogebra.common.jre.headless.AppCommon;
import org.geogebra.common.kernel.Construction;
import org.geogebra.common.kernel.commands.AlgebraProcessor;
import org.geogebra.common.kernel.commands.EvalInfo;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.geos.GeoPoint;
import org.geogebra.common.util.InternalClipboard;
import org.geogebra.test.commands.ErrorAccumulator;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF1, family level ({@code dxf-spline-approximation.md} sections 10 to 13;
 * {@code bspline-2d.md} section 10.5): the GeoCeDG factory of the provenance block for an
 * exact conversion and an approximation, attached to a {@code BSpline} built on the exact
 * route R2 of MAINT-A-DXF1-S0; the persistence self-check of section 12.3 that re-reads data,
 * digest and block in an isolated reader and detects a loss; the block kept by the
 * replacement route of a compatible redefinition (KD-1 closed, AX-D13) and dropped by a
 * replacement with another family; and the recorded deviation D-INT-1 (a duplicated attribute
 * of a {@code version="1"} block still fails closed in the MAINT-A2 reader, pending the
 * author's decision).
 */
public class PreG9BMaintADxf1FamilyProvenanceTest extends BaseUnitTest {
	private static final BSplineLimits SOURCE_LIMITS = BSplineLimits.of(7, 1024);
	private static final String REFERENCE_ID = "fedcba9876543210fedcba9876543210";
	private static final String DIGEST_A =
			"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
	private static final String DIGEST_B =
			"bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
	private static final String DIGEST_C =
			"cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc";
	/** Strings that need both XML escaping and the code-point escape of the store. */
	private static final String HARD_NAME = "plan \\ \"q\" & <x> \u0001 \ud800 😀.dxf";

	@Override
	public AppCommon createAppCommon() {
		return AppCommonFactory.create(new AppConfigGeoCeDG(true));
	}

	private static BSplineData source(int p, double[] knots, double[] xs, double[] ys,
			double[] ws) {
		BSplineValidation validation = BSplineData.validate(p, knots, xs, ys, ws,
				SOURCE_LIMITS);
		assertTrue(validation.isValid(), () -> "fixture " + validation.cause());
		return validation.data();
	}

	private static BSplineData quarterCircle() {
		double r = Math.sqrt(2) / 2;
		return source(2, new double[] {0, 0, 0, 1, 1, 1}, new double[] {1, 1, 0},
				new double[] {0, 1, 1}, new double[] {1, r, 1});
	}

	private static BSplineReferenceProvenance reference(SourceNature nature, String name) {
		return new BSplineReferenceProvenance(REFERENCE_ID, nature, DIGEST_A, DIGEST_B,
				DIGEST_C, name, "2A", "CURVES\\0", new double[] {1, -0.0, 0, 1, 1e6, 2.5});
	}

	/** Route R2 of MAINT-A-DXF1-S0: free points by value, a knot list of shortest decimals. */
	private List<GeoElement> createR2(String curve, String prefix, String knotList,
			BSplineData data) {
		Construction cons = getConstruction();
		List<GeoElement> created = new ArrayList<>();
		StringBuilder points = new StringBuilder();
		for (int i = 0; i < data.controlPointCount(); i++) {
			GeoPoint point = new GeoPoint(cons, data.x(i), data.y(i), 1.0);
			point.setLabel(prefix + "_{" + (i + 1) + "}");
			created.add(point);
			points.append(i == 0 ? "" : ",").append(point.getLabelSimple());
		}
		StringBuilder knots = new StringBuilder();
		for (double knot : data.knots()) {
			knots.append(knots.length() == 0 ? "" : ",").append(Double.toString(knot));
		}
		created.add(add(knotList + "={" + knots + "}"));
		GeoLocusV2 output = add(curve + "=BSpline({" + points + "}," + data.degree() + ","
				+ knotList + ")");
		for (GeoElement input : output.getParentAlgorithm().getInput()) {
			if (!created.contains(input)) {
				created.add(input);
			}
		}
		created.add(output);
		return created;
	}

	private AlgoBSpline algo(String label) {
		return (AlgoBSpline) lookup(label).getParentAlgorithm();
	}

	private BSplineProvenanceInspection inspect(String label) {
		return BSplineProvenanceInspection.ofElement(lookup(label));
	}

	private String digest(String label) {
		return algo(label).getCapturedDefinition().getDefinitionDigestHex();
	}

	private static BSplineFitResult fit(BSplineData source) {
		BSplineParamLsqConstants constants = BSplineParamLsqConstants.CANDIDATE_V1;
		BSplineFitResult result = BSplineParamLsq.approximate(source, 3,
				BSplineParamLsq.proposedTolerance(source, constants), 128, constants,
				BSplineFitMonitor.NONE);
		assertTrue(result.isSuccess(), result::toString);
		return result;
	}

	@Test
	void approximationBlockIsAttachedReadAndSelfChecked() {
		activateUndo();
		BSplineFitResult result = fit(quarterCircle());
		BSplineData data = BSplineExactConversion.withoutNegativeZeros(result.approximation());
		List<GeoElement> created = createR2("b", "P", "K", data);
		List<Map.Entry<String, String>> block = BSplineProvenanceFactory.approximation(
				reference(SourceNature.RATIONAL, "arc.dxf"), digest("b"), result,
				BSplineParamLsqConstants.CANDIDATE_V1);
		assertEquals(30, block.size());
		BSplineProvenanceFactory.attach(algo("b"), block);
		BSplinePersistenceSelfCheck.Report report = BSplinePersistenceSelfCheck.check(algo("b"),
				created, data, block);
		assertTrue(report.isExact(), report.toString());
		BSplineProvenanceInspection inspection = inspect("b");
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, inspection.getApplicability());
		BSplineApproximationProvenance.Approximation measures = inspection.getProvenance()
				.getApproximation();
		assertEquals(Double.doubleToRawLongBits(result.errorEstimate()),
				Double.doubleToRawLongBits(measures.getErrorEstimate()));
		assertEquals(result.approximation().controlPointCount(), measures.getControlPoints());
		assertEquals(BSplineApproximationProvenance.BoundStatus.NOT_COMPUTED,
				measures.getBoundStatus());
		getApp().storeUndoInfo();
		String saved = getApp().getXML();
		reload();
		assertEquals(saved, getApp().getXML(), "save, reopen, save byte-identical");
		assertEquals(block, inspect("b").getBlock().getAttributes());
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, inspect("b").getApplicability());
		getApp().storeUndoInfo();
		GeoPoint moved = (GeoPoint) lookup("P_{2}");
		moved.setCoords(moved.getInhomX() + 0.25, moved.getInhomY(), 1);
		moved.updateCascade();
		getApp().storeUndoInfo();
		assertEquals(BSplineProvenanceApplicability.NOT_APPLICABLE_DEFINITION_CHANGED,
				inspect("b").getApplicability());
		getKernel().undo();
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, inspect("b").getApplicability());
		paste(InternalClipboard.getTextToSave(getApp(),
				Collections.singletonList(lookup("b")), text -> text));
		int blocks = 0;
		for (GeoElement geo : getConstruction().getGeoSetConstructionOrder()) {
			BSplineProvenanceInspection copy = BSplineProvenanceInspection.ofElement(geo);
			if (copy != null && copy.hasBlock()) {
				blocks++;
				assertEquals(block, copy.getBlock().getAttributes());
				assertEquals(BSplineProvenanceApplicability.APPLICABLE, copy.getApplicability());
			}
		}
		assertEquals(2, blocks, "the copy carries the same block");
	}

	@Test
	void exactConversionBlockWithEscapedStringsRoundTrips() {
		BSplineData polynomial = source(3, new double[] {0, 0, 0, 0, 0.5, 0.5, 1, 1, 1, 1},
				new double[] {-0.0, 0.1 + 0.2, 2.0 / 3, 1, Math.nextUp(1.0), 3},
				new double[] {0, 1, -0.0, 1, 0.5, 0}, new double[] {2.5, 2.5, 2.5, 2.5, 2.5,
						2.5});
		BSplineExactConversion conversion = BSplineExactConversion.convert(polynomial);
		assertTrue(conversion.isConverted());
		assertEquals(2, conversion.negativeZerosReplaced());
		BSplineData data = conversion.data();
		List<GeoElement> created = createR2("e", "Q", "J", data);
		List<Map.Entry<String, String>> block = BSplineProvenanceFactory.exactConversion(
				reference(SourceNature.RATIONAL_EQUAL_WEIGHTS, HARD_NAME), digest("e"));
		assertEquals(15, block.size());
		BSplineProvenanceFactory.attach(algo("e"), block);
		assertTrue(BSplinePersistenceSelfCheck.check(algo("e"), created, data, block)
				.isExact());
		reload();
		BSplineApproximationProvenance provenance = inspect("e").getProvenance();
		assertNotNull(provenance, inspect("e").getBlock().toString());
		assertTrue(provenance.isExactConversion());
		assertEquals(HARD_NAME, provenance.getSourceFileName(), "decoded exactly");
		assertEquals("CURVES\\0", provenance.getSourceEntityLayer());
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, inspect("e").getApplicability());
		assertEquals("a\\u{5C}b\\u{1}\\u{D800}c😀",
				BSplineProvenanceFactory.escape("a\\b\u0001\ud800c😀"));
		assertEquals("\t\n\r", BSplineProvenanceFactory.escape("\t\n\r"),
				"XML 1.0 carries tab, line feed and carriage return");
	}

	@Test
	void selfCheckDetectsALossyRouteAndAnotherBlock() {
		BSplineData raw = source(2, new double[] {0, 0, 0, 1, 1, 1},
				new double[] {-0.0, 1, 2}, new double[] {0, 1, 0}, null);
		List<GeoElement> created = createR2("c", "R", "L", raw);
		List<Map.Entry<String, String>> block = BSplineProvenanceFactory.exactConversion(
				reference(SourceNature.POLYNOMIAL, "z.dxf"), digest("c"));
		BSplineProvenanceFactory.attach(algo("c"), block);
		BSplinePersistenceSelfCheck.Report unnormalized = BSplinePersistenceSelfCheck.check(
				algo("c"), created, raw, block);
		assertFalse(unnormalized.isExact(), "-0.0 not replaced: the free point writes 0");
		assertTrue(unnormalized.getDifference().startsWith("x 0"), unnormalized.toString());
		BSplineData normalized = BSplineExactConversion.withoutNegativeZeros(raw);
		BSplinePersistenceSelfCheck.Report digestMismatch = BSplinePersistenceSelfCheck.check(
				algo("c"), created, normalized, block);
		assertFalse(digestMismatch.isExact(), "the recorded digest is that of the -0.0 data");
		List<Map.Entry<String, String>> other = BSplineProvenanceFactory.exactConversion(
				reference(SourceNature.POLYNOMIAL, "other.dxf"), digest("c"));
		assertFalse(BSplinePersistenceSelfCheck.check(algo("c"), created, raw, other)
				.isExact());
	}

	@Test
	void factoryNeverProducesABlockItWouldNotInterpret() {
		BSplineFitResult result = fit(quarterCircle());
		assertThrows(IllegalArgumentException.class, () -> BSplineProvenanceFactory
				.exactConversion(reference(SourceNature.RATIONAL, "x"), DIGEST_A));
		assertThrows(IllegalArgumentException.class, () -> BSplineProvenanceFactory
				.exactConversion(reference(SourceNature.POLYNOMIAL, "x"), "not a digest"));
		assertThrows(IllegalArgumentException.class, () -> BSplineProvenanceFactory
				.approximation(reference(SourceNature.RATIONAL, "x"), DIGEST_A, result,
						BSplineParamLsqConstants.CANDIDATE_V1.withRoundLimit(8)));
		BSplineFitResult failed = BSplineParamLsq.approximate(quarterCircle(), 3, 1e-9, 8,
				BSplineParamLsqConstants.CANDIDATE_V1, BSplineFitMonitor.NONE);
		assertFalse(failed.isSuccess());
		assertThrows(IllegalArgumentException.class, () -> BSplineProvenanceFactory
				.approximation(reference(SourceNature.RATIONAL, "x"), DIGEST_A, failed,
						BSplineParamLsqConstants.CANDIDATE_V1));
		assertThrows(IllegalArgumentException.class, () -> BSplineContractXml.PersistedContract
				.of(BSplineContractXml.KNOTS_EXPLICIT).withApproximationProvenance(
						Collections.singletonList(Map.entry("version", "1"))));
		assertThrows(IllegalArgumentException.class, () -> new BSplineReferenceProvenance(
				REFERENCE_ID, SourceNature.POLYNOMIAL, DIGEST_A, DIGEST_B, DIGEST_C, "n", "h",
				"l", new double[5]));
	}

	@Test
	void kd1ReplacementRouteKeepsTheBlockAndAnotherFamilyDropsIt() {
		BSplineFitResult result = fit(quarterCircle());
		BSplineData data = BSplineExactConversion.withoutNegativeZeros(result.approximation());
		createR2("b", "P", "K", data);
		String identity = ((GeoLocusV2) lookup("b")).getPersistentLocusId().toExternalForm();
		List<Map.Entry<String, String>> block = BSplineProvenanceFactory.approximation(
				reference(SourceNature.RATIONAL, "arc.dxf"), digest("b"), result,
				BSplineParamLsqConstants.CANDIDATE_V1);
		BSplineProvenanceFactory.attach(algo("b"), block);
		String inputs = labels(lookup("b"));
		String list = inputs.substring(0, inputs.indexOf(','));
		String literalDegree = "BSpline(" + list + "," + data.degree() + ",K)";
		String errors = redefine(lookup("b"), literalDegree, true);
		assertTrue(errors.isBlank(), errors);
		assertNotEquals(identity,
				((GeoLocusV2) lookup("b")).getPersistentLocusId().toExternalForm(),
				"the replacement route gives a new durable identity");
		assertTrue(algo("b").getPersistedContract().hasApproximationProvenance(),
				"KD-1 closed: the replacement route keeps the block");
		assertEquals(block, inspect("b").getBlock().getAttributes());
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, inspect("b").getApplicability(),
				"equal values: applicability by digest");
		reload();
		assertEquals(block, inspect("b").getBlock().getAttributes());
		String ordinaryErrors = redefine(lookup("b"), labels(lookup("b")).isEmpty() ? ""
				: "BSpline(" + labels(lookup("b")) + ")", false);
		System.out.println("DXF1 NUM-6 ordinary identical redefinition errors=["
				+ ordinaryErrors.trim() + "] block="
				+ algo("b").getPersistedContract().hasApproximationProvenance());
		assertTrue(algo("b").getPersistedContract().hasApproximationProvenance());
		double[] knots = data.knots();
		int middle = knots.length / 2;
		knots[middle] = Math.nextUp(knots[middle]);
		StringBuilder changed = new StringBuilder();
		for (double knot : knots) {
			changed.append(changed.length() == 0 ? "" : ",").append(Double.toString(knot));
		}
		String changedErrors = redefine(lookup("b"), "BSpline(" + list + "," + data.degree()
				+ ",{" + changed + "})", true);
		assertTrue(changedErrors.isBlank(), changedErrors);
		assertEquals(block, inspect("b").getBlock().getAttributes(),
				"a changed compatible replacement keeps the block");
		assertEquals(BSplineProvenanceApplicability.NOT_APPLICABLE_DEFINITION_CHANGED,
				inspect("b").getApplicability(), "one ulp of one knot: not applicable");
		String splineErrors = redefine(lookup("b"), "SplineV2(" + list + ",3)", true);
		assertTrue(splineErrors.isBlank(), splineErrors);
		assertTrue(lookup("b").getParentAlgorithm() instanceof AlgoSplineV2);
		assertFalse(getApp().getXML().contains("approximationProvenance"),
				"a replacement by another family drops the block");
	}

	@Test
	void dInt1DuplicatedProvenanceAttributeStillFailsClosedPendingAuthorDecision() {
		createR2("b", "P", "K", fit(quarterCircle()).approximation());
		String element = "<geocedgBSpline contract=\"bspline-2d/v1\" knots=\"explicit\"/>";
		String xml = getApp().getXML();
		assertTrue(xml.contains(element));
		String duplicated = xml.replace(element, "<geocedgBSpline contract=\"bspline-2d/v1\""
				+ " knots=\"explicit\"><approximationProvenance version=\"1\""
				+ " operation=\"EXACT_CONVERSION\" operation=\"EXACT_CONVERSION\"/>"
				+ "</geocedgBSpline>");
		String before = getApp().getXML();
		try {
			getApp().getXMLio().processXMLString(duplicated, true, false);
			fail("D-INT-1 changed: a duplicated attribute is now accepted; "
					+ "record the author's decision and update this pin");
		} catch (Throwable failure) {
			BSplineContractException rejection = BSplineContractException.find(failure);
			assertNotNull(rejection, failure.toString());
			assertEquals(Code.MALFORMED_CONTRACT, rejection.getCode(),
					"RECORDED DEVIATION D-INT-1: section 10.3 asks for NOT_INTERPRETABLE");
		}
		assertEquals(before, getApp().getXML(), "the document is restored");
		assertEquals(BSplineProvenanceBlock.Defect.DUPLICATED_ATTRIBUTE,
				BSplineProvenanceBlock.parse(List.of(Map.entry("version", "1"),
						Map.entry("operation", "EXACT_CONVERSION"),
						Map.entry("operation", "EXACT_CONVERSION"))).getDefect(),
				"the DXF1-M parser types the duplicate as NOT_INTERPRETABLE");
	}

	private static String labels(GeoElement curve) {
		StringBuilder text = new StringBuilder();
		for (GeoElement input : curve.getParentAlgorithm().getInput()) {
			text.append(text.length() == 0 ? "" : ",").append(input.getLabelSimple());
		}
		return text.toString();
	}

	private String redefine(GeoElement target, String definition, boolean replacement) {
		ErrorAccumulator errors = new ErrorAccumulator();
		EvalInfo info = new EvalInfo(true, true).withSymbolicMode(
				AlgebraProcessor.getRedefinitionMode(target, getKernel()))
				.withLabelRedefinitionAllowedFor(target.getLabelSimple())
				.withSymbolic(true).withSliders(true);
		if (replacement) {
			info = info.withSpatialReplacementOperation();
		}
		getKernel().getAlgebraProcessor().changeGeoElementNoExceptionHandling(target,
				definition, info, false, ignored -> { }, errors);
		return errors.getErrors();
	}

	private void paste(String clipboard) {
		int separator = clipboard.indexOf('\n');
		List<String> labels = new ArrayList<>(List.of(clipboard.substring(0, separator)
				.split(" ")));
		InternalClipboard.pasteGeoGebraXMLInternal(getApp(), labels,
				clipboard.substring(separator));
	}
}
