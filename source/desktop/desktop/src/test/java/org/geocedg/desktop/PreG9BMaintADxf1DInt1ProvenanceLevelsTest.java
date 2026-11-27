/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.G9U1TestApp.eval;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.STORE_ENTRY;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.XML_ENTRY;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.entries;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.kernel.bspline.BSplineContractException.Code;
import org.geocedg.common.kernel.bspline.BSplineProvenanceApplicability;
import org.geocedg.common.kernel.bspline.BSplineProvenanceBlock;
import org.geocedg.common.kernel.bspline.BSplineProvenanceInspection;
import org.geogebra.common.kernel.geos.GeoElement;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * PRE-G9B-MAINT INTEROP-CLOSEOUT-R1, author decision D-INT-1: the three levels of
 * {@code dxf-spline-approximation.md} section 10.3 and {@code bspline-2d.md} section 10.5 as
 * precised, exercised through the real native open transaction of the Desktop product while
 * the current document holds imported references. Level 1 (a duplicated attribute) and level 2
 * (content inside the block, a second block) reject the document with
 * {@code MALFORMED_CONTRACT} and keep the previous document, its store, file and saved state;
 * an unknown or absent {@code version} keeps the fail-closed rule; level 3 (a single empty
 * {@code version="1"} element with missing, unknown, misordered or illegible attributes) loads
 * the valid B-spline, types the block {@code NOT_INTERPRETABLE}, creates no reference and keeps
 * the block on save. No product code is involved beyond the existing reader.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class PreG9BMaintADxf1DInt1ProvenanceLevelsTest {
	private static final String FAMILY =
			"<geocedgBSpline contract=\"bspline-2d/v1\" knots=\"explicit\"/>";
	private static final String OPEN =
			"<geocedgBSpline contract=\"bspline-2d/v1\" knots=\"explicit\">";
	private static final String CLOSE = "</geocedgBSpline>";

	@TempDir
	Path temporary;

	/** Native archive of a document with one explicit BSpline b, its family element replaced. */
	private static byte[] archiveWith(String familyElement) throws Exception {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "A=(0,0)");
		eval(author, "B=(1,2)");
		eval(author, "C=(2,-1)");
		eval(author, "D=(3,0)");
		eval(author, "K={0,0,0,0,1,1,1,1}");
		eval(author, "b=BSpline({A,B,C,D},3,K)");
		byte[] base = GeoCeDGExpertIntegrity.nativeArchive(author);
		String xml = new String(entries(base).get(XML_ENTRY), StandardCharsets.UTF_8);
		assertEquals(xml.indexOf(FAMILY), xml.lastIndexOf(FAMILY), "one family element");
		assertTrue(xml.contains(FAMILY), xml);
		assertFalse(entries(base).containsKey(STORE_ENTRY), "the source holds no reference");
		Map<String, byte[]> parts = new LinkedHashMap<>(entries(base));
		parts.put(XML_ENTRY, xml.replace(FAMILY, familyElement).getBytes(StandardCharsets.UTF_8));
		return PreG9BMaintADxf0RcS0Fixtures.zip(parts);
	}

	private static String block(String attributes) {
		return OPEN + "<approximationProvenance " + attributes + "/>" + CLOSE;
	}

	/** The current document: one point, three imported references, saved to a file. */
	private AppGeoCeDG currentDocument(String name) throws Exception {
		Path dxf = temporary.resolve("d-int-1-references.dxf");
		if (!Files.exists(dxf)) {
			Files.writeString(dxf, PreG9BMaintADxf0RcDesktopTest.dxf(),
					StandardCharsets.US_ASCII);
		}
		AppGeoCeDG app = G9U1TestApp.create();
		eval(app, "T=(7,7)");
		app.getDxfReferenceImport().setPorts(host -> dxf.toFile(),
				(host, preview) -> DxfAffineTransform.IDENTITY,
				(host, title, text, details) -> { }, host -> { });
		assertNotNull(app.getDxfReferenceImport().importFile(dxf.toFile()));
		assertEquals(3, app.getDxfReferenceSession().entries().size());
		assertTrue(app.saveGeoGebraFile(temporary.resolve(name).toFile()), name);
		return app;
	}

	private static String constructionSection(AppGeoCeDG app) {
		return PreG9BMaintADxf0RcS0OpenRoutesTest.constructionSection(app.getXML());
	}

	private void assertRejectedKeepingThePreviousDocument(String name, String familyElement,
			Code expected) throws Exception {
		byte[] archive = archiveWith(familyElement);
		AppGeoCeDG app = currentDocument("d-int-1-own-" + name + ".cedg");
		File currentFile = app.getCurrentFile();
		DxfReferenceStoreSnapshot store = app.getDxfReferenceSession().snapshot();
		String construction = constructionSection(app);
		List<String> messages = new ArrayList<>();
		app.setUnitLoadErrorSink(messages::add);
		Path target = temporary.resolve("d-int-1-target-" + name + ".cedg");
		Files.write(target, archive);
		assertFalse(app.loadFile(target.toFile(), false), name + ": accepted");
		assertSame(store, app.getDxfReferenceSession().snapshot(), name + ": store replaced");
		assertEquals(construction, constructionSection(app), name + ": construction changed");
		assertEquals(currentFile, app.getCurrentFile(), name + ": current file changed");
		assertTrue(app.isSaved(), name + ": saved state changed");
		assertArrayEquals(archive, Files.readAllBytes(target), name + ": file altered");
		assertEquals(List.of(app.layerText("BSpline.LoadError." + expected.name(),
				target.getFileName().toString())), messages,
				name + ": the existing typed open diagnostic, naming the file");
	}

	@Test
	void levelOneDuplicatedAttributesRejectTheDocumentAndKeepThePreviousOne()
			throws Exception {
		assertRejectedKeepingThePreviousDocument("duplicated-operation",
				block("version=\"1\" operation=\"EXACT_CONVERSION\""
						+ " operation=\"EXACT_CONVERSION\""), Code.MALFORMED_CONTRACT);
		assertRejectedKeepingThePreviousDocument("duplicated-version",
				block("version=\"1\" version=\"1\""), Code.MALFORMED_CONTRACT);
	}

	@Test
	void levelTwoContentOrASecondBlockRejectsTheDocumentAndKeepsThePreviousOne()
			throws Exception {
		assertRejectedKeepingThePreviousDocument("child-element", OPEN
				+ "<approximationProvenance version=\"1\"><x/></approximationProvenance>"
				+ CLOSE, Code.MALFORMED_CONTRACT);
		assertRejectedKeepingThePreviousDocument("text", OPEN
				+ "<approximationProvenance version=\"1\">text</approximationProvenance>"
				+ CLOSE, Code.MALFORMED_CONTRACT);
		assertRejectedKeepingThePreviousDocument("second-block", OPEN
				+ "<approximationProvenance version=\"1\"/>"
				+ "<approximationProvenance version=\"1\"/>" + CLOSE,
				Code.MALFORMED_CONTRACT);
	}

	@Test
	void unknownOrAbsentVersionsStillFailClosed() throws Exception {
		assertRejectedKeepingThePreviousDocument("version-2",
				block("version=\"2\" operation=\"EXACT_CONVERSION\""),
				Code.UNSUPPORTED_PROVENANCE_VERSION);
		assertRejectedKeepingThePreviousDocument("no-version",
				block("operation=\"EXACT_CONVERSION\""), Code.MALFORMED_CONTRACT);
	}

	@Test
	void levelThreeAttributeDefectsLoadNotInterpretableAndKeepTheBlock() throws Exception {
		Map<String, String> cases = new LinkedHashMap<>();
		cases.put("unknown-and-missing",
				"version=\"1\" operation=\"EXACT_CONVERSION\" futureMeasure=\"1\"");
		cases.put("misordered", "operation=\"EXACT_CONVERSION\" version=\"1\"");
		cases.put("illegible", "version=\"1\" operation=\"SOMETHING_ELSE\""
				+ " referenceId=\"not-an-id\"");
		for (Map.Entry<String, String> item : cases.entrySet()) {
			String name = item.getKey();
			String element = "<approximationProvenance " + item.getValue() + "/>";
			AppGeoCeDG app = currentDocument("d-int-1-own-" + name + ".cedg");
			Path target = temporary.resolve("d-int-1-level3-" + name + ".cedg");
			Files.write(target, archiveWith(OPEN + element + CLOSE));
			assertTrue(app.loadFile(target.toFile(), false), name + ": rejected");
			GeoElement curve = app.getKernel().lookupLabel("b");
			assertNotNull(curve, name);
			assertTrue(curve.isDefined(), name + ": the B-spline stays valid");
			BSplineProvenanceInspection inspection = BSplineProvenanceInspection.ofElement(curve);
			assertNotNull(inspection, name);
			assertEquals(BSplineProvenanceBlock.Status.NOT_INTERPRETABLE,
					inspection.getBlock().getStatus(), name);
			assertEquals(BSplineProvenanceApplicability.NOT_INTERPRETABLE,
					inspection.getApplicability(), name + ": measures not applicable");
			assertFalse(inspection.getApplicability().isApplicable(), name);
			assertNull(inspection.getProvenance(), name + ": no interpreted provenance");
			assertTrue(app.getDxfReferenceSession().entries().isEmpty(),
					name + ": no reference is created or associated");
			assertTrue(app.getXML().contains(element), name + ": block kept in the document");
			Path saved = temporary.resolve("d-int-1-saved-" + name + ".cedg");
			assertTrue(app.saveGeoGebraFile(saved.toFile()), name);
			String savedXml = new String(entries(Files.readAllBytes(saved)).get(XML_ENTRY),
					StandardCharsets.UTF_8);
			assertTrue(savedXml.contains(element), name + ": block kept byte for byte on save");
			AppGeoCeDG reopened = G9U1TestApp.create();
			assertTrue(reopened.loadFile(saved.toFile(), false), name + ": reopen");
			assertEquals(app.getXML(), reopened.getXML(), name + ": save and reopen are stable");
		}
	}
}
