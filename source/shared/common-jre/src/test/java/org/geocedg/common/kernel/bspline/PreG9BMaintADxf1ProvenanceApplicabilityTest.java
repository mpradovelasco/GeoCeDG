/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.kernel.bspline;

import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.FILE_NAME;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.LAYER;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.OTHER_DIGEST;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.REFERENCE_ID;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.approximation;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.exact;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.familyElementXml;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.set;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.geocedg.common.kernel.algos.AlgoBSpline;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geogebra.common.AppCommonFactory;
import org.geogebra.common.BaseUnitTest;
import org.geogebra.common.jre.headless.AppCommon;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.geos.GeoNumeric;
import org.geogebra.common.kernel.geos.GeoPoint;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF1-M: applicability by definition digest ({@code
 * dxf-spline-approximation.md} section 11, closing BS-24; AP-4 and AP-9 with blocks injected
 * as XML fixtures, since MAINT-A-DXF1-M writes no block) and the read-only live inspection:
 * the four states, moves and exact returns, undefined revisions, signed zero, style and name
 * changes that never count, Undo/Redo, save and reopen, the block bytes unchanged by reading,
 * and a block that is not interpretable loading with its object and naming its reference.
 */
public class PreG9BMaintADxf1ProvenanceApplicabilityTest extends BaseUnitTest {
	private static final String ELEMENT_EXPLICIT =
			"<geocedgBSpline contract=\"bspline-2d/v1\" knots=\"explicit\"/>\n";

	@Override
	public AppCommon createAppCommon() {
		return AppCommonFactory.create(new AppConfigGeoCeDG(true));
	}

	private void curve() {
		for (String point : new String[] {"A=(0,0)", "B=(1,2)", "C=(3,2.5)", "D=(4,0.5)",
				"E=(6,1)"}) {
			add(point);
		}
		add("t=1.5");
		add("K={0,0,0,0,t,4,4,4,4}");
		add("b=BSpline({A,B,C,D,E},3,K)");
	}

	private BSplineProvenanceInspection inspect() {
		return BSplineProvenanceInspection.ofElement(lookup("b"));
	}

	private String liveDigest() {
		String digest = inspect().getCurrentDefinitionDigest();
		assertNotNull(digest);
		return digest;
	}

	/** Replaces the family element of the single BSpline by one carrying the block. */
	private void inject(List<Map.Entry<String, String>> block) {
		String xml = getApp().getXML();
		assertTrue(xml.contains(ELEMENT_EXPLICIT));
		getApp().setXML(xml.replace(ELEMENT_EXPLICIT, familyElementXml(
				BSplineContractXml.KNOTS_EXPLICIT, block)), true);
	}

	private BSplineProvenanceApplicability applicability() {
		return inspect().getApplicability();
	}

	private void move(String label, double x, double y) {
		GeoPoint point = (GeoPoint) lookup(label);
		point.setCoords(x, y, 1);
		point.updateCascade();
	}

	private void knot(double value) {
		GeoNumeric knot = (GeoNumeric) lookup("t");
		knot.setValue(value);
		knot.updateCascade();
	}

	@Test
	void pureApplicabilityTable() {
		BSplineProvenanceBlock block = BSplineProvenanceBlock.parse(exact(OTHER_DIGEST));
		assertEquals(BSplineProvenanceApplicability.APPLICABLE,
				BSplineProvenanceApplicability.of(block, OTHER_DIGEST));
		assertTrue(BSplineProvenanceApplicability.of(block, OTHER_DIGEST).isApplicable());
		assertEquals(BSplineProvenanceApplicability.NOT_APPLICABLE_DEFINITION_CHANGED,
				BSplineProvenanceApplicability.of(block,
						PreG9BMaintADxf1ProvenanceFixtures.DATA_DIGEST));
		assertEquals(BSplineProvenanceApplicability.NOT_APPLICABLE_UNDEFINED,
				BSplineProvenanceApplicability.of(block, (String) null));
		assertEquals(BSplineProvenanceApplicability.NOT_APPLICABLE_UNDEFINED,
				BSplineProvenanceApplicability.of(block, (BSplineDefinition2D) null));
		BSplineProvenanceBlock broken = BSplineProvenanceBlock.parse(
				with(exact(OTHER_DIGEST), "extra", "x"));
		for (String digest : new String[] {OTHER_DIGEST, null}) {
			assertEquals(BSplineProvenanceApplicability.NOT_INTERPRETABLE,
					BSplineProvenanceApplicability.of(broken, digest));
		}
		assertFalse(BSplineProvenanceApplicability.NOT_INTERPRETABLE.isApplicable());
	}

	@Test
	void curveWithoutBlockAndOtherElements() {
		curve();
		BSplineProvenanceInspection inspection = inspect();
		assertFalse(inspection.hasBlock());
		assertEquals(BSplineProvenanceBlock.Status.ABSENT, inspection.getBlock().getStatus());
		assertNull(inspection.getApplicability());
		assertNull(inspection.getProvenance());
		assertNull(inspection.getNamedReferenceId());
		assertTrue(inspection.isRevisionDefined());
		assertEquals(((AlgoBSpline) lookup("b").getParentAlgorithm()).getCapturedDefinition()
				.getDefinitionDigestHex(), inspection.getCurrentDefinitionDigest());
		assertNull(BSplineProvenanceInspection.ofElement(lookup("A")));
		assertNull(BSplineProvenanceInspection.ofElement(lookup("K")));
		assertNull(BSplineProvenanceInspection.ofElement(null));
	}

	@Test
	void ap4ApplicabilityFollowsTheCurrentDefinitionOnly() {
		curve();
		String digest = liveDigest();
		inject(approximation(digest, "NOT_COMPUTED"));
		BSplineProvenanceInspection inspection = inspect();
		assertTrue(inspection.hasBlock());
		assertTrue(inspection.getBlock().isInterpretable(), inspection.getBlock().toString());
		assertEquals(REFERENCE_ID, inspection.getNamedReferenceId());
		assertEquals(REFERENCE_ID, inspection.getProvenance().getReferenceId());
		assertEquals(digest, inspection.getCurrentDefinitionDigest(), "exact reload");
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, applicability());

		GeoElement curve = lookup("b");
		curve.setEuclidianVisible(false);
		curve.setLineThickness(9);
		curve.updateRepaint();
		curve.rename("renamed");
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, BSplineProvenanceInspection
				.ofElement(lookup("renamed")).getApplicability(), "style and name never count");
		curve.rename("b");

		move("E", 6.5, 1.75);
		assertEquals(BSplineProvenanceApplicability.NOT_APPLICABLE_DEFINITION_CHANGED,
				applicability());
		assertTrue(lookup("b").isDefined(), "the object stays a valid B-spline");
		move("E", 6, 1);
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, applicability(),
				"an exact return restores applicability");

		knot(5);
		assertFalse(inspect().isRevisionDefined());
		assertNull(inspect().getCurrentDefinitionDigest());
		assertEquals(BSplineProvenanceApplicability.NOT_APPLICABLE_UNDEFINED, applicability());
		knot(Math.nextUp(1.5));
		assertEquals(BSplineProvenanceApplicability.NOT_APPLICABLE_DEFINITION_CHANGED,
				applicability(), "one ulp of a knot counts");
		knot(1.5);
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, applicability());

		move("A", -0.0, 0);
		assertEquals(BSplineProvenanceApplicability.NOT_APPLICABLE_DEFINITION_CHANGED,
				applicability(), "-0.0 against 0.0 loses applicability (declared)");
		move("A", 0, 0);
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, applicability());
	}

	@Test
	void undoRedoAndReopenRecomputeApplicability() {
		activateUndo();
		curve();
		inject(exact(liveDigest()));
		getApp().storeUndoInfo();
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, applicability());
		assertTrue(inspect().getProvenance().isExactConversion());
		move("D", 4.25, 0.5);
		getApp().storeUndoInfo();
		assertEquals(BSplineProvenanceApplicability.NOT_APPLICABLE_DEFINITION_CHANGED,
				applicability());
		getKernel().undo();
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, applicability(), "undo");
		getKernel().redo();
		assertEquals(BSplineProvenanceApplicability.NOT_APPLICABLE_DEFINITION_CHANGED,
				applicability(), "redo");
		getKernel().undo();
		String saved = getApp().getXML();
		reload();
		assertEquals(saved, getApp().getXML(), "reading the block changes no byte");
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, applicability(), "reopen");
	}

	@Test
	void escapedStringsAreReadAfterTheDocumentRoundTrip() {
		curve();
		List<Map.Entry<String, String>> block = exact(liveDigest());
		inject(block);
		String saved = getApp().getXML();
		reload();
		assertEquals(saved, getApp().getXML());
		BSplineApproximationProvenance provenance = inspect().getProvenance();
		assertNotNull(provenance, inspect().getBlock().toString());
		assertEquals(FILE_NAME, provenance.getSourceFileName());
		assertEquals(LAYER, provenance.getSourceEntityLayer());
		assertEquals(block, inspect().getBlock().getAttributes(),
				"the kept attributes are the written ones, in order");
	}

	@Test
	void ap9BlockThatIsNotInterpretableLoadsAndStillNamesItsReference() {
		curve();
		String digest = liveDigest();
		inject(with(approximation(digest, "NOT_COMPUTED"), "futureMeasure", "1"));
		assertTrue(lookup("b").isDefined(), "the document and the object load");
		BSplineProvenanceInspection inspection = inspect();
		assertEquals(BSplineProvenanceBlock.Status.NOT_INTERPRETABLE,
				inspection.getBlock().getStatus());
		assertEquals(BSplineProvenanceBlock.Defect.UNKNOWN_ATTRIBUTE,
				inspection.getBlock().getDefect());
		assertNull(inspection.getProvenance());
		assertEquals(REFERENCE_ID, inspection.getNamedReferenceId());
		assertEquals(BSplineProvenanceApplicability.NOT_INTERPRETABLE, applicability());
		knot(5);
		assertEquals(BSplineProvenanceApplicability.NOT_INTERPRETABLE, applicability(),
				"decided before the revision state");
		knot(1.5);
		String saved = getApp().getXML();
		assertTrue(saved.contains("futureMeasure=\"1\""), "the block is kept unchanged");
		reload();
		assertEquals(saved, getApp().getXML());
		assertEquals(REFERENCE_ID, inspect().getNamedReferenceId());

		inject2(set(approximation(digest, "NOT_COMPUTED"), "referenceId", "not-an-id"));
		assertTrue(lookup("b").isDefined());
		assertEquals(BSplineProvenanceApplicability.NOT_INTERPRETABLE, applicability());
		assertNull(inspect().getNamedReferenceId(), "an illegible id names no reference");
	}

	/** Replaces an existing block of the single BSpline by another one. */
	private void inject2(List<Map.Entry<String, String>> block) {
		String xml = getApp().getXML();
		int start = xml.indexOf("<geocedgBSpline");
		String close = "</geocedgBSpline>\n";
		int end = xml.indexOf(close, start) + close.length();
		getApp().setXML(xml.substring(0, start) + familyElementXml(
				BSplineContractXml.KNOTS_EXPLICIT, block) + xml.substring(end), true);
	}
}
