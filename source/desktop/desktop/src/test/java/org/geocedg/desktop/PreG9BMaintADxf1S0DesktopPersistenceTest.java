/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.PreG9BR6PlusF3Fixtures.app;
import static org.geocedg.desktop.PreG9BR6PlusF3Fixtures.awaitQuiescent;
import static org.geocedg.desktop.PreG9BR6PlusF3Fixtures.baseline;
import static org.geocedg.desktop.PreG9BR6PlusF3Fixtures.insert;
import static org.geocedg.desktop.PreG9BR6PlusF3Fixtures.must;
import static org.geocedg.desktop.PreG9BR6PlusF3Fixtures.onEdt;
import static org.geocedg.desktop.PreG9BR6PlusF3Fixtures.save;
import static org.geocedg.desktop.PreG9BR6PlusF3Fixtures.store;
import static org.geocedg.desktop.PreG9BR6PlusF3Fixtures.undo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.geocedg.common.kernel.algos.AlgoBSpline;
import org.geocedg.common.kernel.bspline.BSplineDefinition2D;
import org.geocedg.common.kernel.geos.GeoLocusV2;
import org.geocedg.common.kernel.units.UnitState;
import org.geocedg.common.math.bspline.BSplineCanonicalEncoding;
import org.geocedg.common.math.bspline.BSplineData;
import org.geocedg.common.math.bspline.BSplineValidation;
import org.geogebra.common.kernel.Construction;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.geos.GeoNumeric;
import org.geogebra.common.kernel.geos.GeoPoint;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * PRE-G9B-MAINT-A-DXF1-S0 (CHARACTERIZATION, no product change): the Desktop routes of the
 * numeric-persistence cases of {@code dxf-spline-approximation/v1} (A-N2 matrix NUM-3 to
 * NUM-5 and NUM-10) for the input representation of section 12.2 (route R2: free points set
 * by value, one knot list defined by shortest decimals, integer degree): the native archive
 * (save, reopen, save), Insert File through the real insertion transaction, the Desktop
 * clipboard through Ctrl+C / Ctrl+V, and Undo/Redo of the creation itself through the
 * asynchronous GeoCeDG undo manager. The provenance block is an XML fixture of the section
 * 10.1 grammar (no factory attaches one at the base). The headless cases live in
 * {@code org.geocedg.common.kernel.bspline.PreG9BMaintADxf1S0NumericPersistenceTest}.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class PreG9BMaintADxf1S0DesktopPersistenceTest {
	private static final String TAG = "DXF1-S0 desktop ";
	private static final String ELEMENT_EXPLICIT =
			"<geocedgBSpline contract=\"bspline-2d/v1\" knots=\"explicit\"/>";
	private static final Pattern BLOCK = Pattern.compile("<approximationProvenance [^>]*/>");
	private static final Pattern DEFINITION_DIGEST =
			Pattern.compile("definitionDigest=\"([0-9a-f]{64})\"");
	private static final double[] X = {0.1 + 0.2, 2.0 / 3, Math.nextUp(1.0),
			123456789.12345678, 1.0E16 + 2, 9.223372036854775807E18,
			Math.nextDown(Double.MIN_NORMAL), Math.PI, -(0.1 + 0.7)};
	private static final double[] Y = {1.0 / 3, 100.0 / 3, Math.nextDown(1.0),
			Math.nextUp(1.0E15), 9007199254740992.0, Double.MIN_NORMAL, Double.MIN_VALUE,
			Math.E, -Double.MAX_VALUE};
	private static final double[] KNOTS = {0.1 + 0.2, 0.1 + 0.2, 0.1 + 0.2, 0.1 + 0.2,
			1.0 / 3, Math.nextUp(1.0 / 3), 2.0 / 3, 2.0 / 3, 100.0 / 3, Math.nextUp(1.0E15),
			Math.nextUp(1.0E15), Math.nextUp(1.0E15), Math.nextUp(1.0E15)};

	@TempDir
	Path dir;

	private static String hex(double value) {
		return Long.toHexString(Double.doubleToRawLongBits(value));
	}

	private static String render(BSplineData data) {
		StringBuilder text = new StringBuilder("p=").append(data.degree()).append(" k=");
		for (double knot : data.knots()) {
			text.append(hex(knot)).append(',');
		}
		text.append(" x=");
		for (double x : data.xs()) {
			text.append(hex(x)).append(',');
		}
		text.append(" y=");
		for (double y : data.ys()) {
			text.append(hex(y)).append(',');
		}
		return text.append(" digest=").append(BSplineCanonicalEncoding.digestHex(
				BSplineDefinition2D.CONTRACT, data)).toString();
	}

	private static String expected() {
		BSplineValidation validation = BSplineData.validate(3, KNOTS, X, Y, null,
				BSplineDefinition2D.LIMITS);
		assertTrue(validation.isValid());
		return render(validation.data());
	}

	private static String state(GeoElement geo) {
		assertTrue(geo instanceof GeoLocusV2 && geo.getParentAlgorithm() instanceof AlgoBSpline,
				() -> "not a BSpline: " + geo);
		BSplineDefinition2D definition = ((AlgoBSpline) geo.getParentAlgorithm())
				.getCapturedDefinition();
		assertTrue(definition != null && definition.isValid());
		return render(definition.getData());
	}

	private static String digest(GeoElement geo) {
		return ((AlgoBSpline) geo.getParentAlgorithm()).getCapturedDefinition()
				.getDefinitionDigestHex();
	}

	private static List<GeoElement> bsplines(AppGeoCeDG app) {
		List<GeoElement> found = new ArrayList<>();
		for (GeoElement geo : app.getKernel().getConstruction().getGeoSetConstructionOrder()) {
			if (geo.getParentAlgorithm() instanceof AlgoBSpline) {
				found.add(geo);
			}
		}
		return found;
	}

	private static List<String> blocks(String xml) {
		List<String> found = new ArrayList<>();
		Matcher matcher = BLOCK.matcher(xml);
		while (matcher.find()) {
			found.add(matcher.group());
		}
		return found;
	}

	private static String recordedDigest(String block) {
		Matcher matcher = DEFINITION_DIGEST.matcher(block);
		assertTrue(matcher.find());
		return matcher.group(1);
	}

	private static String literal(double[] values) {
		StringBuilder text = new StringBuilder("{");
		for (int i = 0; i < values.length; i++) {
			text.append(i == 0 ? "" : ",").append(Double.toString(values[i]));
		}
		return text.append('}').toString();
	}

	/** Route R2 of section 12.2. */
	private static void createR2(AppGeoCeDG app) {
		Construction cons = app.getKernel().getConstruction();
		StringBuilder labels = new StringBuilder("{");
		for (int i = 0; i < X.length; i++) {
			GeoPoint point = new GeoPoint(cons, X[i], Y[i], 1.0);
			point.setLabel("P_{" + (i + 1) + "}");
			labels.append(i == 0 ? "" : ",").append("P_{").append(i + 1).append('}');
		}
		must(app, "K=" + literal(KNOTS));
		must(app, "b=BSpline(" + labels.append('}') + ",3,K)");
	}

	private static String block(String definitionDigest) {
		return "<approximationProvenance version=\"1\" operation=\"EXACT_CONVERSION\""
				+ " method=\"exact-conversion/v1\" sourceContract=\"dxf-spline-reference/v1\""
				+ " storeContract=\"cedg-reference-store/v1\""
				+ " referenceId=\"0123456789abcdef0123456789abcdef\" sourceNature=\"POLYNOMIAL\""
				+ " sourceDataSha256=\"" + "ab".repeat(32) + "\" referenceDataSha256=\""
				+ "cd".repeat(32) + "\" sourceFileSha256=\"" + "ef".repeat(32) + "\""
				+ " sourceFileName=\"plan &amp; alzado.dxf\" sourceEntityHandle=\"1A\""
				+ " sourceEntityLayer=\"Curvas\" transform=\"3ff0000000000000 0000000000000000"
				+ " 0000000000000000 3ff0000000000000 0000000000000000 0000000000000000\""
				+ " definitionDigest=\"" + definitionDigest + "\"/>";
	}

	private static void injectBlock(AppGeoCeDG app, String definitionDigest) {
		String xml = app.getXML();
		String needle = ELEMENT_EXPLICIT + "\n";
		assertEquals(xml.indexOf(needle), xml.lastIndexOf(needle));
		assertTrue(xml.contains(needle));
		app.setXML(xml.replace(needle,
				"<geocedgBSpline contract=\"bspline-2d/v1\" knots=\"explicit\">\n\t\t"
						+ block(definitionDigest) + "\n</geocedgBSpline>\n"), true);
	}

	private static String entry(File archive, String name) throws Exception {
		try (ZipFile zip = new ZipFile(archive)) {
			ZipEntry entry = zip.getEntry(name);
			assertNotNull(entry, name);
			return new String(zip.getInputStream(entry).readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	private static String construction(String xml) {
		return xml.substring(xml.indexOf("<construction"), xml.indexOf("</construction>"));
	}

	private static KeyEvent ctrl(AppGeoCeDG app, int keyCode) {
		return new KeyEvent(app.getEuclidianView1().getJPanel(), KeyEvent.KEY_PRESSED,
				System.currentTimeMillis(), InputEvent.CTRL_DOWN_MASK, keyCode,
				KeyEvent.CHAR_UNDEFINED);
	}

	/**
	 * NUM-3 on the native archive and NUM-5 Insert File: save, reopen in a new window, save
	 * again with a byte-identical construction; Insert File through the real insertion
	 * transaction keeps the binary64 inputs, the digest and the block.
	 */
	@Test
	void nativeArchiveAndInsertFileKeepInputsDigestAndBlock() throws Exception {
		String expected = expected();
		AppGeoCeDG author = app(UnitState.EMPTY);
		createR2(author);
		assertEquals(expected, state(author.getKernel().lookupLabel("b")));
		String digest = digest(author.getKernel().lookupLabel("b"));
		injectBlock(author, digest);
		String block = blocks(author.getXML()).get(0);
		File first = save(author, dir, "dxf1-s0");
		String firstXml = entry(first, "geogebra.xml");
		assertEquals(Collections.singletonList(block), blocks(firstXml));

		AppGeoCeDG reopened = app(UnitState.EMPTY);
		assertTrue(reopened.loadFile(first, false));
		assertEquals(expected, state(reopened.getKernel().lookupLabel("b")), "NUM-3 reopen");
		File second = save(reopened, dir, "dxf1-s0-again");
		assertEquals(construction(firstXml), construction(entry(second, "geogebra.xml")),
				"NUM-3 save, reopen, save is byte-identical in the native archive");

		AppGeoCeDG receiver = app(UnitState.EMPTY);
		must(receiver, "Z=(20,30)");
		baseline(receiver);
		GeoCeDGDocumentInsertion.Result result = insert(receiver, first);
		assertEquals(GeoCeDGDocumentInsertion.Outcome.INSERTED, result.getOutcome(),
				() -> result.getMessage() + " " + result.getFailure());
		awaitQuiescent(receiver);
		List<GeoElement> inserted = bsplines(receiver);
		assertEquals(1, inserted.size());
		System.out.println(TAG + "NUM-5 Insert File label " + inserted.get(0).getLabelSimple());
		assertEquals(expected, state(inserted.get(0)), "NUM-5 Insert File");
		assertEquals(Collections.singletonList(block), blocks(receiver.getXML()),
				"Insert File copies the block");
		assertEquals(digest, recordedDigest(blocks(receiver.getXML()).get(0)), "NUM-10");
		assertEquals(digest, digest(inserted.get(0)));
	}

	/** NUM-5 on the Desktop clipboard (Ctrl+C / Ctrl+V of the BSpline). */
	@Test
	void desktopClipboardCopyKeepsInputsDigestAndBlock() throws Exception {
		final String expected = expected();
		AppGeoCeDG app = app(UnitState.EMPTY);
		createR2(app);
		String digest = digest(app.getKernel().lookupLabel("b"));
		injectBlock(app, digest);
		final String block = blocks(app.getXML()).get(0);
		baseline(app);
		GeoElement curve = app.getKernel().lookupLabel("b");
		onEdt(() -> {
			app.getSelectionManager().setSelectedGeos(new ArrayList<>(List.of(curve)));
			app.getGlobalKeyDispatcher().dispatchKeyEvent(ctrl(app, KeyEvent.VK_C));
			app.getGlobalKeyDispatcher().dispatchKeyEvent(ctrl(app, KeyEvent.VK_V));
		});
		awaitQuiescent(app);
		List<GeoElement> curves = bsplines(app);
		assertEquals(2, curves.size(), "one pasted copy");
		GeoElement copy = curves.get(1);
		System.out.println(TAG + "NUM-5 Desktop clipboard copy label " + copy.getLabelSimple());
		assertEquals(expected, state(copy), "NUM-5 Desktop clipboard copy");
		assertEquals(expected, state(app.getKernel().lookupLabel("b")));
		assertNotEquals(((GeoLocusV2) curve).getPersistentLocusId().toExternalForm(),
				((GeoLocusV2) copy).getPersistentLocusId().toExternalForm());
		assertEquals(List.of(block, block), blocks(app.getXML()), "the copy carries the block");
		assertEquals(digest, digest(copy), "NUM-10 after the Desktop paste");
	}

	/**
	 * NUM-4: Undo and Redo of the creation as one step and of an unrelated later step through
	 * the asynchronous GeoCeDG undo manager.
	 */
	@Test
	void undoRedoOfTheCreationAndOfALaterStep() throws Exception {
		final String expected = expected();
		AppGeoCeDG app = app(UnitState.EMPTY);
		must(app, "spare=1");
		baseline(app);
		createR2(app);
		store(app);
		final String created = app.getXML();
		onEdt(() -> undo(app).undo());
		awaitQuiescent(app);
		assertNull(app.getKernel().lookupLabel("b"), "undo removes the creation");
		assertNull(app.getKernel().lookupLabel("K"));
		assertNull(app.getKernel().lookupLabel("P_{1}"));
		onEdt(() -> undo(app).redo());
		awaitQuiescent(app);
		assertEquals(expected, state(app.getKernel().lookupLabel("b")), "NUM-4 redo creation");
		assertEquals(construction(created), construction(app.getXML()));
		GeoNumeric spare = (GeoNumeric) app.getKernel().lookupLabel("spare");
		spare.setValue(2);
		spare.updateCascade();
		store(app);
		onEdt(() -> undo(app).undo());
		awaitQuiescent(app);
		assertEquals(expected, state(app.getKernel().lookupLabel("b")), "NUM-4 undo later");
		onEdt(() -> undo(app).redo());
		awaitQuiescent(app);
		assertEquals(expected, state(app.getKernel().lookupLabel("b")), "NUM-4 redo later");
		assertEquals(2, ((GeoNumeric) app.getKernel().lookupLabel("spare")).getValue(), 0);
	}
}
