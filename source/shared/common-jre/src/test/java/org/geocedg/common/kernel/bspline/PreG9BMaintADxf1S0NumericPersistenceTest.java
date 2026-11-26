/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.kernel.bspline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.geocedg.common.kernel.algos.AlgoBSpline;
import org.geocedg.common.kernel.geos.GeoLocusV2;
import org.geocedg.common.kernel.locus.LocusV2PublicOperations;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geocedg.common.math.bspline.BSplineCanonicalEncoding;
import org.geocedg.common.math.bspline.BSplineData;
import org.geocedg.common.math.bspline.BSplineValidation;
import org.geogebra.common.AppCommonFactory;
import org.geogebra.common.BaseUnitTest;
import org.geogebra.common.io.XMLStringBuilder;
import org.geogebra.common.jre.headless.AppCommon;
import org.geogebra.common.kernel.Construction;
import org.geogebra.common.kernel.StringTemplate;
import org.geogebra.common.kernel.arithmetic.MyDouble;
import org.geogebra.common.kernel.commands.AlgebraProcessor;
import org.geogebra.common.kernel.commands.EvalInfo;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.geos.GeoList;
import org.geogebra.common.kernel.geos.GeoNumeric;
import org.geogebra.common.kernel.geos.GeoPoint;
import org.geogebra.common.util.InternalClipboard;
import org.geogebra.common.util.StringUtil;
import org.geogebra.test.commands.ErrorAccumulator;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF1-S0 (CHARACTERIZATION, no product change): numeric persistence of the
 * input representation that {@code dxf-spline-approximation/v1} section 12.2 prescribes for
 * the construction A-DXF1 will create, cases NUM-1 to NUM-10 of the A-N2 validation matrix
 * (section 5), on the shared headless host. The Desktop clipboard, Insert File, the native
 * archive and the Undo/Redo of the creation itself are characterized by
 * {@code org.geocedg.desktop.PreG9BMaintADxf1S0DesktopPersistenceTest}.
 *
 * <p>Route R2 (the route proposed to A-DXF1): every control point is a free point set with
 * binary64 coordinates ({@code new GeoPoint(cons, x, y, 1)}, never parsed from text); the
 * knots are one independent list whose definition text is the {@code Double.toString} of
 * each knot; the degree is an integer literal of the command. Route R3 (exact alternative):
 * the knots are free numbers set by value and referenced by label. Route R4 (programmatic
 * unlabelled lists, not admitted by section 12.2) is pinned as value-exact but not
 * byte-stable. The provenance block is injected as an XML fixture of the section 10.1
 * grammar because no factory attaches one at the base (contract section 2, fact 1).</p>
 *
 * <p>Every assertion pins current behaviour. The loss of the block on the replacement
 * redefinition route was KNOWN DEFECT KD-1 at the DXF1-S0 base (contract sections 2 fact 7
 * and 13.1, decision AX-D13); MAINT-A-DXF1 closes it and this test now pins the kept block.</p>
 */
public class PreG9BMaintADxf1S0NumericPersistenceTest extends BaseUnitTest {
	private static final String TAG = "DXF1-S0 ";
	private static final String ELEMENT_EXPLICIT =
			"<geocedgBSpline contract=\"bspline-2d/v1\" knots=\"explicit\"/>";
	private static final Pattern BLOCK = Pattern.compile("<approximationProvenance [^>]*/>");
	private static final Pattern DEFINITION_DIGEST =
			Pattern.compile("definitionDigest=\"([0-9a-f]{64})\"");
	private static final String HASH_A = "00112233445566778899aabbccddeeff"
			+ "00112233445566778899aabbccddeeff";
	private static final String HASH_B = "ffeeddccbbaa99887766554433221100"
			+ "ffeeddccbbaa99887766554433221100";

	/** ADV control points (A-N2 matrix section 0), degree 3, nine points. */
	static final double[] ADV_X = {0.1 + 0.2, 2.0 / 3, Math.nextUp(1.0), 123456789.12345678,
			1.0E16 + 2, 9.223372036854775807E18, Math.nextDown(Double.MIN_NORMAL), Math.PI,
			-(0.1 + 0.7)};
	static final double[] ADV_Y = {1.0 / 3, 100.0 / 3, Math.nextDown(1.0),
			Math.nextUp(1.0E15), 9007199254740992.0, Double.MIN_NORMAL, Double.MIN_VALUE,
			Math.E, -Double.MAX_VALUE};
	/** Clamped ends, the pair k, nextUp(k), and an equal pair (multiplicity 2). */
	static final double[] ADV_KNOTS = {0.1 + 0.2, 0.1 + 0.2, 0.1 + 0.2, 0.1 + 0.2, 1.0 / 3,
			Math.nextUp(1.0 / 3), 2.0 / 3, 2.0 / 3, 100.0 / 3, Math.nextUp(1.0E15),
			Math.nextUp(1.0E15), Math.nextUp(1.0E15), Math.nextUp(1.0E15)};
	static final int ADV_DEGREE = 3;

	/** NUM-8: signed zeros in coordinates and knots, degree 2. */
	static final double[] ZERO_X = {-0.0, 1, 2, 3};
	static final double[] ZERO_Y = {1, -0.0, 0.5, 0};
	static final double[] ZERO_KNOTS = {-0.0, -0.0, -0.0, 0.5, 1, 1, 1};

	@Override
	public AppCommon createAppCommon() {
		return AppCommonFactory.create(new AppConfigGeoCeDG(true));
	}

	// ------------------------------------------------------------------ helpers

	static String hex(double value) {
		return Long.toHexString(Double.doubleToRawLongBits(value));
	}

	static double[] normalizeZero(double[] values) {
		double[] out = values.clone();
		for (int i = 0; i < out.length; i++) {
			if (Double.doubleToRawLongBits(out[i]) == Double.doubleToRawLongBits(-0.0)) {
				out[i] = 0.0;
			}
		}
		return out;
	}

	static BSplineData data(int degree, double[] xs, double[] ys, double[] knots) {
		BSplineValidation validation = BSplineData.validate(degree, knots, xs, ys, null,
				BSplineDefinition2D.LIMITS);
		assertTrue(validation.isValid(), () -> "fixture invalid: " + validation.cause());
		return validation.data();
	}

	/** Bit patterns of degree, knots, coordinates and the definition digest. */
	static String render(BSplineData data) {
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

	private static AlgoBSpline algo(GeoElement curve) {
		return (AlgoBSpline) curve.getParentAlgorithm();
	}

	/** Live captured definition of a BSpline output, rendered bit for bit. */
	private static String state(GeoElement geo) {
		assertTrue(geo instanceof GeoLocusV2 && geo.getParentAlgorithm() instanceof AlgoBSpline,
				() -> "not a BSpline: " + geo);
		BSplineDefinition2D definition = algo(geo).getCapturedDefinition();
		assertNotNull(definition);
		assertTrue(definition.isValid(), () -> "invalid: " + definition.getInvalidity());
		String rendered = render(definition.getData());
		assertTrue(rendered.endsWith(definition.getDefinitionDigestHex()));
		return rendered;
	}

	private static String digest(GeoElement curve) {
		return algo(curve).getCapturedDefinition().getDefinitionDigestHex();
	}

	private static String literal(double[] values) {
		StringBuilder text = new StringBuilder("{");
		for (int i = 0; i < values.length; i++) {
			text.append(i == 0 ? "" : ",").append(Double.toString(values[i]));
		}
		return text.append('}').toString();
	}

	private static String labels(String prefix, int count) {
		StringBuilder text = new StringBuilder("{");
		for (int i = 1; i <= count; i++) {
			text.append(i == 1 ? "" : ",").append(prefix).append("_{").append(i).append('}');
		}
		return text.append('}').toString();
	}

	/** Free control points set by value, never parsed (section 12.2). */
	private void freePoints(String prefix, double[] xs, double[] ys) {
		Construction cons = getConstruction();
		for (int i = 0; i < xs.length; i++) {
			GeoPoint point = new GeoPoint(cons, xs[i], ys[i], 1.0);
			point.setLabel(prefix + "_{" + (i + 1) + "}");
		}
	}

	/** Route R2: free points, one knot list defined by shortest decimals, integer degree. */
	private GeoLocusV2 createR2(String curve, String pointPrefix, String knotList,
			int degree, double[] xs, double[] ys, double[] knots) {
		freePoints(pointPrefix, xs, ys);
		add(knotList + "=" + literal(knots));
		return add(curve + "=BSpline(" + labels(pointPrefix, xs.length) + "," + degree + ","
				+ knotList + ")");
	}

	/** Route R3: free points and free knot numbers set by value, referenced by label. */
	private GeoLocusV2 createR3(String curve, String pointPrefix, String knotPrefix,
			int degree, double[] xs, double[] ys, double[] knots) {
		freePoints(pointPrefix, xs, ys);
		Construction cons = getConstruction();
		for (int i = 0; i < knots.length; i++) {
			GeoNumeric knot = new GeoNumeric(cons, knots[i]);
			knot.setLabel(knotPrefix + "_{" + (i + 1) + "}");
		}
		return add(curve + "=BSpline(" + labels(pointPrefix, xs.length) + "," + degree + ","
				+ labels(knotPrefix, knots.length) + ")");
	}

	private static String provenanceBlock(String definitionDigest) {
		return "<approximationProvenance version=\"1\" operation=\"APPROXIMATION\""
				+ " method=\"bspline-param-lsq/v1\" sourceContract=\"dxf-spline-reference/v1\""
				+ " storeContract=\"cedg-reference-store/v1\""
				+ " referenceId=\"0123456789abcdef0123456789abcdef\" sourceNature=\"RATIONAL\""
				+ " sourceDataSha256=\"" + HASH_A + "\" referenceDataSha256=\"" + HASH_B + "\""
				+ " sourceFileSha256=\"" + HASH_A + "\""
				+ " sourceFileName=\"arc &amp; &lt;plan&gt; 1.dxf\" sourceEntityHandle=\"2F\""
				+ " sourceEntityLayer=\"0\" transform=\"3ff0000000000000 0000000000000000"
				+ " 0000000000000000 3ff0000000000000 0000000000000000 8000000000000000\""
				+ " definitionDigest=\"" + definitionDigest + "\" degree=\"3\""
				+ " controlPoints=\"9\" pointLimit=\"128\" rounds=\"2\""
				+ " tolerance=\"3eb0c6f7a0b5ed8d\""
				+ " constantsVersion=\"bspline-param-lsq-constants/v1\""
				+ " knotStrategy=\"source-knots-bisection/v1\" sampleRule=\"uniform-2q2/v1\""
				+ " refinementRule=\"midgrid-4q4/v1\""
				+ " verificationRule=\"heldout-midgrid-8q8-golden40/v1\""
				+ " residualMax=\"3e9a36e2eb1c432d\" residualRms=\"3e8a36e2eb1c432d\""
				+ " errorEstimate=\"3ea0c6f7a0b5ed8d\" conditionEstimate=\"4024000000000000\""
				+ " boundStatus=\"NOT_COMPUTED\"/>";
	}

	/** Injects the block into the single explicit BSpline element and reloads. */
	private void injectBlock(String definitionDigest) {
		String xml = getApp().getXML();
		String needle = ELEMENT_EXPLICIT + "\n";
		assertEquals(xml.indexOf(needle), xml.lastIndexOf(needle), "exactly one element");
		assertTrue(xml.contains(needle));
		String replacement = "<geocedgBSpline contract=\"bspline-2d/v1\" knots=\"explicit\">\n"
				+ "\t\t" + provenanceBlock(definitionDigest) + "\n</geocedgBSpline>\n";
		getApp().setXML(xml.replace(needle, replacement), true);
	}

	/** @return the block texts in document order */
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
		assertTrue(matcher.find(), block);
		return matcher.group(1);
	}

	private static List<Map.Entry<String, String>> blockAttributes(GeoElement curve) {
		return algo(curve).getPersistedContract().getApproximationProvenanceAttributes();
	}

	private GeoLocusV2 curve(String label) {
		return (GeoLocusV2) lookup(label);
	}

	private List<GeoLocusV2> bsplines() {
		List<GeoLocusV2> found = new ArrayList<>();
		for (GeoElement geo : getConstruction().getGeoSetConstructionOrder()) {
			if (geo.getParentAlgorithm() instanceof AlgoBSpline) {
				found.add((GeoLocusV2) geo);
			}
		}
		return found;
	}

	private void paste(String clipboard) {
		int separator = clipboard.indexOf('\n');
		List<String> labels = new ArrayList<>(Arrays.asList(
				clipboard.substring(0, separator).split(" ")));
		InternalClipboard.pasteGeoGebraXMLInternal(getApp(), labels,
				clipboard.substring(separator));
	}

	/**
	 * Redefinition through the ordinary route (the Algebra input redefinition) or through the
	 * explicit ADR 0026 replacement route, as in {@code MaintA2BSplinePersistenceTest}.
	 *
	 * @return accumulated errors, blank when applied
	 */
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

	private static String inputLabels(GeoElement curve) {
		StringBuilder text = new StringBuilder();
		for (GeoElement input : curve.getParentAlgorithm().getInput()) {
			text.append(text.length() == 0 ? "" : ",").append(input.getLabelSimple());
		}
		return text.toString();
	}

	private static String identity(GeoLocusV2 curve) {
		return curve.getPersistentLocusId().toExternalForm();
	}

	private static String lines(String xml, String... prefixes) {
		StringBuilder text = new StringBuilder();
		for (String line : xml.split("\n")) {
			String trimmed = line.trim();
			for (String prefix : prefixes) {
				if (trimmed.startsWith(prefix)) {
					text.append("   | ").append(trimmed).append('\n');
					break;
				}
			}
		}
		return text.toString();
	}

	// ------------------------------------------------------------------ NUM-1

	/** The ADV set of the A-N2 matrix (section 0), with negatives, as scalar values. */
	static double[] advScalars() {
		double[] base = {0.1 + 0.2, 1.0 / 3, 2.0 / 3, 100.0 / 3, Math.nextUp(1.0),
				Math.nextDown(1.0), 123456789.12345678, Math.nextUp(1.0E15), 1.0E16 + 2,
				9007199254740992.0, 9.223372036854775807E18, Double.MIN_NORMAL,
				Math.nextDown(Double.MIN_NORMAL), Double.MIN_VALUE, Double.MAX_VALUE, Math.PI,
				Math.E, Math.nextUp(1.0 / 3), 0.1 + 0.7, 1.0E22, 1.0E23, 2147483648.5,
				9007199254740993.0, 1.0E-7, 5.0E-5, 1.0E-300, 0.0};
		double[] all = new double[base.length * 2];
		for (int i = 0; i < base.length; i++) {
			all[2 * i] = base[i];
			all[2 * i + 1] = -base[i];
		}
		return all;
	}

	/**
	 * NUM-1: the scalar writers of the routes a {@code BSpline} uses ({@code Kernel.format}
	 * with the XML template, which returns {@code Kernel.formatRaw}; {@code MyDouble} with the
	 * XML template; {@code XMLStringBuilder.attr(double)}; and the {@code Double.toString}
	 * literal text of a list definition) round-trip every ADV value bit for bit, except
	 * {@code -0.0}, which the first three write as {@code 0} (the known loss); the literal
	 * text keeps it. A 15-significant-digit printer would lose most of the set.
	 */
	@Test
	void num1ScalarWritersRoundTripAdvExceptNegativeZero() throws Exception {
		int fifteenDigitLosses = 0;
		StringBuilder report = new StringBuilder();
		for (double value : advScalars()) {
			boolean negativeZero = Double.doubleToRawLongBits(value)
					== Double.doubleToRawLongBits(-0.0);
			String formatted = getKernel().format(value, StringTemplate.xmlTemplate);
			String myDouble = new MyDouble(getKernel(), value)
					.toString(StringTemplate.xmlTemplate);
			StringBuilder raw = new StringBuilder();
			new XMLStringBuilder(raw).attr("v", value);
			String attribute = raw.substring(raw.indexOf("\"") + 1, raw.lastIndexOf("\""));
			String shortest = Double.toString(value);
			double viaFormat = getKernel().getParser().parseGeoGebraExpression(formatted)
					.evaluateDouble();
			double viaMyDouble = getKernel().getParser().parseGeoGebraExpression(myDouble)
					.evaluateDouble();
			double viaAttribute = StringUtil.parseDouble(attribute);
			double viaLiteral = getKernel().getParser().parseGeoGebraExpression(shortest)
					.evaluateDouble();
			double expected = negativeZero ? 0.0 : value;
			assertEquals(hex(expected), hex(viaFormat), formatted);
			assertEquals(hex(expected), hex(viaMyDouble), myDouble);
			assertEquals(hex(expected), hex(viaAttribute), attribute);
			assertEquals(hex(value), hex(viaLiteral), "literal text keeps every value " + shortest);
			double fifteen = Double.parseDouble(String.format(Locale.ROOT, "%.15g", value));
			if (Double.doubleToRawLongBits(fifteen) != Double.doubleToRawLongBits(value)) {
				fifteenDigitLosses++;
			}
			report.append(TAG).append("NUM-1 ").append(hex(value)).append(" format=")
					.append(formatted).append(" attr=").append(attribute).append(" literal=")
					.append(shortest).append('\n');
		}
		assertEquals("0", getKernel().format(-0.0, StringTemplate.xmlTemplate));
		StringBuilder raw = new StringBuilder();
		new XMLStringBuilder(raw).attr("v", -0.0);
		assertEquals(" v=\"0\"", raw.toString(), "attr(double) writes -0.0 as 0");
		System.out.print(report);
		System.out.println(TAG + "NUM-1 values=" + advScalars().length
				+ " fifteenDigitPrinterLosses=" + fifteenDigitLosses);
		assertTrue(fifteenDigitLosses > 30, "a 15-digit printer would lose most of ADV");
	}

	// ------------------------------------------------- NUM-2 .. NUM-7, NUM-10 (R2)

	/**
	 * The chosen route R2 through creation (NUM-2), save and reopen twice with byte
	 * stability (NUM-3), Undo/Redo of an unrelated later step (NUM-4), copy and paste on the
	 * shared clipboard (NUM-5), both redefinition routes and a 1-ulp change (NUM-6), knot
	 * multiplicities including {@code k, nextUp(k)} (NUM-7), and, after every operation, the
	 * recorded {@code definitionDigest} of the block against the live digest (NUM-10).
	 */
	@Test
	void routeR2IsExactAndByteStableThroughEveryPersistenceRoute() {
		activateUndo();
		add("spare=1");
		String expected = render(data(ADV_DEGREE, ADV_X, ADV_Y, ADV_KNOTS));
		GeoLocusV2 created = createR2("b", "P", "K", ADV_DEGREE, ADV_X, ADV_Y, ADV_KNOTS);
		// NUM-2: the created inputs equal the data, the digest equals that of the data
		assertEquals(expected, state(created), "NUM-2 creation");
		String digest = digest(created);
		final String identity = identity(created);
		System.out.print(TAG + "R2 created XML\n" + lines(getApp().getXML(), "<element",
				"<expression", "<coords", "<value", "<command", "<input", "<geocedgBSpline"));

		// NUM-7: k, nextUp(k) stay distinct, the equal pair keeps multiplicity 2
		BSplineData live = algo(created).getCapturedDefinition().getData();
		assertEquals(1, live.multiplicity(1.0 / 3));
		assertEquals(1, live.multiplicity(Math.nextUp(1.0 / 3)));
		assertEquals(2, live.multiplicity(2.0 / 3));

		// block fixture with the live digest (no factory attaches one at the base)
		injectBlock(digest);
		final String block = blocks(getApp().getXML()).get(0);
		List<Map.Entry<String, String>> attributes = blockAttributes(curve("b"));
		assertEquals(30, attributes.size(), "the section 10.1 grammar of an approximation");
		assertEquals("sourceFileName", attributes.get(10).getKey());
		assertEquals("arc & <plan> 1.dxf", attributes.get(10).getValue(), "escaped string");
		assertEquals(expected, state(curve("b")));
		assertEquals(identity, identity(curve("b")));

		// NUM-3: save -> reopen -> save -> reopen, values and bytes
		String saved = getApp().getXML();
		reload();
		assertEquals(expected, state(curve("b")), "NUM-3 first reopen");
		String savedAgain = getApp().getXML();
		assertEquals(saved, savedAgain, "NUM-3 save, reopen, save is byte-identical");
		reload();
		assertEquals(expected, state(curve("b")), "NUM-3 second reopen");
		assertEquals(saved, getApp().getXML());
		assertEquals(Collections.singletonList(block), blocks(getApp().getXML()));
		assertEquals(digest, recordedDigest(block), "NUM-10 after reopen");
		assertEquals(attributes, blockAttributes(curve("b")));

		// NUM-4: Undo/Redo of an unrelated later step
		getApp().storeUndoInfo();
		GeoNumeric spare = (GeoNumeric) lookup("spare");
		spare.setValue(2);
		spare.updateCascade();
		getApp().storeUndoInfo();
		getKernel().undo();
		assertEquals(1, ((GeoNumeric) lookup("spare")).getValue(), 0);
		assertEquals(expected, state(curve("b")), "NUM-4 undo");
		assertEquals(Collections.singletonList(block), blocks(getApp().getXML()));
		getKernel().redo();
		assertEquals(2, ((GeoNumeric) lookup("spare")).getValue(), 0);
		assertEquals(expected, state(curve("b")), "NUM-4 redo");
		assertEquals(Collections.singletonList(block), blocks(getApp().getXML()));
		assertEquals(digest, digest(curve("b")), "NUM-10 after undo/redo");

		// NUM-5 (shared clipboard): the copy has a new identity, the same data and block
		paste(InternalClipboard.getTextToSave(getApp(),
				Collections.singletonList(lookup("b")), text -> text));
		List<GeoLocusV2> curves = bsplines();
		assertEquals(2, curves.size());
		GeoLocusV2 copy = curves.get(1);
		System.out.println(TAG + "NUM-5 shared copy label " + copy.getLabelSimple()
				+ " inputs " + inputLabels(copy));
		assertEquals(expected, state(copy), "NUM-5 copy");
		assertEquals(expected, state(curve("b")), "NUM-5 original");
		assertNotEquals(identity(curve("b")), identity(copy));
		assertEquals(Arrays.asList(block, block), blocks(getApp().getXML()),
				"the copy carries the same block");
		reload();
		assertEquals(expected, state(lookup(copy.getLabelSimple())), "NUM-5 copy reopened");
		assertEquals(digest, recordedDigest(blocks(getApp().getXML()).get(1)));
		assertEquals(digest, digest(lookup(copy.getLabelSimple())), "NUM-10 after copy");
		final String copyLabel = copy.getLabelSimple();

		// NUM-6, ordinary route on the BSpline with its own labelled inputs: accepted as the
		// same definition (Construction.replace updates in place), identity, algorithm
		// instance and block kept
		String own = "BSpline(" + inputLabels(curve("b")) + ")";
		AlgoBSpline before = algo(curve("b"));
		String ordinaryErrors = redefine(curve("b"), own, false);
		System.out.println(TAG + "NUM-6 ordinary same definition " + own + " errors=["
				+ ordinaryErrors.trim() + "] identityKept=" + identity.equals(identity(curve("b")))
				+ " sameAlgorithm=" + (before == algo(curve("b"))) + " blocks="
				+ blocks(getApp().getXML()).size());
		assertTrue(ordinaryErrors.isBlank(), ordinaryErrors);
		assertEquals(identity, identity(curve("b")));
		assertTrue(before == algo(curve("b")), "the same algorithm instance");
		assertEquals(expected, state(curve("b")));
		assertEquals(2, blocks(getApp().getXML()).size(), "block kept");
		assertEquals(digest, recordedDigest(blocks(getApp().getXML()).get(0)));

		// NUM-6/NUM-10: a 1-ulp change of an input (ordinary redefinition of the knot list)
		double[] moved = ADV_KNOTS.clone();
		moved[7] = Math.nextUp(moved[7]);
		String knotErrors = redefine(lookup("K"), literal(moved), false);
		assertTrue(knotErrors.isBlank(), knotErrors);
		assertEquals(identity, identity(curve("b")), "the BSpline algorithm is kept");
		assertNotEquals(digest, digest(curve("b")), "1 ulp changes the live digest");
		assertEquals(digest, recordedDigest(blocks(getApp().getXML()).get(0)),
				"the block is kept and no longer matches: not applicable");
		assertEquals(1, algo(curve("b")).getCapturedDefinition().getData()
				.multiplicity(2.0 / 3), "the pair is split by the 1-ulp move");
		assertTrue(redefine(lookup("K"), literal(ADV_KNOTS), false).isBlank());
		assertEquals(digest, digest(curve("b")), "the exact values restore the digest");
		assertEquals(expected, state(curve("b")));
		assertEquals(2, algo(curve("b")).getCapturedDefinition().getData()
				.multiplicity(2.0 / 3));

		// NUM-6, ordinary route with a different but equal-valued knot list: observed outcome
		add("K2=" + literal(ADV_KNOTS));
		String other = "BSpline(" + inputLabels(curve("b")).replace(",K", ",K2") + ")";
		AlgoBSpline beforeOther = algo(curve("b"));
		String otherErrors = redefine(curve("b"), other, false);
		boolean otherApplied = otherErrors.isBlank();
		System.out.println(TAG + "NUM-6 ordinary other list " + other + " errors=["
				+ otherErrors.trim() + "] identityKept=" + identity.equals(identity(curve("b")))
				+ " sameAlgorithm=" + (beforeOther == algo(curve("b"))) + " blockKept="
				+ algo(curve("b")).getPersistedContract().hasApproximationProvenance()
				+ " inputs=" + inputLabels(curve("b")));
		// refused today (REDEFINE_REJECTED surfaced as the generic input error); the
		// rollback restores the document from XML, so the algorithm instance is new while
		// identity, inputs, values and block are those of before
		assertFalse(otherApplied, "the ordinary route refuses a changed input list");
		assertEquals(expected, state(curve("b")));
		assertEquals(identity, identity(curve("b")));
		assertEquals("l1,a,K", inputLabels(curve("b")));
		assertTrue(algo(curve("b")).getPersistedContract().hasApproximationProvenance());
		assertEquals(2, blocks(getApp().getXML()).size());

		// NUM-6, replacement route with the own labelled inputs: refused today
		String ownReplacementErrors = redefine(curve("b"), own, true);
		System.out.println(TAG + "NUM-6 replacement same labels " + own + " errors=["
				+ ownReplacementErrors.trim() + "]");
		assertFalse(ownReplacementErrors.isBlank(), "a no-op replacement is refused");
		assertEquals(identity, identity(curve("b")));
		assertEquals(2, blocks(getApp().getXML()).size());

		// NUM-6, compatible replacement with a literal degree (equal values): applied, new
		// identity; MAINT-A-DXF1 closes KD-1 (contract section 2 fact 7, decision AX-D13):
		// the block is kept and its applicability follows the digest
		String literalDegree = "BSpline(l1," + ADV_DEGREE + ",K)";
		String replacementErrors = redefine(curve("b"), literalDegree, true);
		assertTrue(replacementErrors.isBlank(), replacementErrors);
		GeoLocusV2 replaced = curve("b");
		System.out.println(TAG + "NUM-6 replacement " + literalDegree + " identityKept="
				+ identity.equals(identity(replaced)) + " inputs=" + inputLabels(replaced)
				+ " blocks=" + blocks(getApp().getXML()).size());
		assertEquals(expected, state(replaced), "values exact on the replacement route");
		assertEquals(digest, digest(replaced));
		assertTrue(algo(replaced).getPersistedContract().hasApproximationProvenance(),
				"KD-1 closed by MAINT-A-DXF1: the replacement route keeps the block");
		assertEquals(BSplineProvenanceApplicability.APPLICABLE,
				BSplineProvenanceInspection.ofElement(replaced).getApplicability(),
				"equal values: the kept block applies by digest");
		assertEquals(2, blocks(getApp().getXML()).size(), "the curve and its copy");
		reload();
		assertEquals(expected, state(curve("b")));
		assertEquals(expected, state(lookup(copyLabel)));
		assertEquals(2, blocks(getApp().getXML()).size());
	}

	/** Route R3 (free knot numbers by label) through the same routes, without a block. */
	@Test
	void routeR3IsExactAndByteStable() {
		activateUndo();
		add("spare=1");
		String expected = render(data(ADV_DEGREE, ADV_X, ADV_Y, ADV_KNOTS));
		GeoLocusV2 created = createR3("b", "P", "k", ADV_DEGREE, ADV_X, ADV_Y, ADV_KNOTS);
		assertEquals(expected, state(created), "NUM-2 creation R3");
		System.out.print(TAG + "R3 created XML\n" + lines(getApp().getXML(), "<element",
				"<expression", "<value", "<command", "<input"));
		String saved = getApp().getXML();
		reload();
		assertEquals(expected, state(curve("b")));
		assertEquals(saved, getApp().getXML(), "R3 save, reopen, save is byte-identical");
		getApp().storeUndoInfo();
		GeoNumeric spare = (GeoNumeric) lookup("spare");
		spare.setValue(2);
		spare.updateCascade();
		getApp().storeUndoInfo();
		getKernel().undo();
		assertEquals(expected, state(curve("b")));
		getKernel().redo();
		assertEquals(expected, state(curve("b")));
		paste(InternalClipboard.getTextToSave(getApp(),
				Collections.singletonList(lookup("b")), text -> text));
		assertEquals(expected, state(bsplines().get(1)));
		reload();
		assertEquals(expected, state(bsplines().get(1)));
	}

	// ------------------------------------------------------------------ NUM-8

	/**
	 * NUM-8: data normalized before creation (contract section 4.2) are stable through save,
	 * reopen, Undo/Redo, copy and redefinition; without the normalization the free-point and
	 * free-number writers turn {@code -0.0} into {@code +0.0} and the digest changes after
	 * the first save (pinned), while the literal knot text keeps {@code -0.0}.
	 */
	@Test
	void num8NegativeZeroIsStableOnlyAfterNormalization() {
		activateUndo();
		add("spare=1");
		double[] xs = normalizeZero(ZERO_X);
		double[] ys = normalizeZero(ZERO_Y);
		double[] knots = normalizeZero(ZERO_KNOTS);
		String expected = render(data(2, xs, ys, knots));
		assertNotEquals(expected, render(data(2, ZERO_X, ZERO_Y, ZERO_KNOTS)),
				"-0.0 and +0.0 have different digests by design");
		createR2("c", "Q", "J", 2, xs, ys, knots);
		assertEquals(expected, state(curve("c")));
		injectBlock(digest(curve("c")));
		String saved = getApp().getXML();
		reload();
		assertEquals(expected, state(curve("c")));
		assertEquals(saved, getApp().getXML());
		getApp().storeUndoInfo();
		((GeoNumeric) lookup("spare")).setValue(3);
		lookup("spare").updateCascade();
		getApp().storeUndoInfo();
		getKernel().undo();
		assertEquals(expected, state(curve("c")));
		getKernel().redo();
		assertEquals(expected, state(curve("c")));
		paste(InternalClipboard.getTextToSave(getApp(),
				Collections.singletonList(lookup("c")), text -> text));
		assertEquals(expected, state(bsplines().get(1)));
		String replacement = "BSpline(l1,2,J)";
		String errors = redefine(curve("c"), replacement, true);
		assertTrue(errors.isBlank(), replacement + " " + errors);
		assertEquals(expected, state(curve("c")));
		for (String block : blocks(getApp().getXML())) {
			assertEquals(digest(curve("c")), recordedDigest(block), "NUM-10 for -0.0 data");
		}
	}

	/** NUM-8, the pinned loss without normalization, per writer. */
	@Test
	void num8UnnormalizedNegativeZeroIsLostByFreeObjectsAndKeptByLiteralText() {
		String raw = render(data(2, ZERO_X, ZERO_Y, ZERO_KNOTS));
		createR2("c", "Q", "J", 2, ZERO_X, ZERO_Y, ZERO_KNOTS);
		assertEquals(raw, state(curve("c")), "live data keep -0.0 before any save");
		String before = digest(curve("c"));
		System.out.print(TAG + "NUM-8 unnormalized XML\n" + lines(getApp().getXML(),
				"<coords", "<expression label=\"J\""));
		reload();
		BSplineData reopened = algo(curve("c")).getCapturedDefinition().getData();
		assertEquals(hex(0.0), hex(reopened.x(0)), "free point writes -0.0 as 0");
		assertEquals(hex(0.0), hex(reopened.y(1)), "free point writes -0.0 as 0");
		assertEquals(hex(-0.0), hex(reopened.knot(0)), "the literal knot text keeps -0.0");
		assertNotEquals(before, digest(curve("c")), "the digest changes after save");
		createR3("d", "R", "j", 2, normalizeZero(ZERO_X), normalizeZero(ZERO_Y), ZERO_KNOTS);
		assertEquals(hex(-0.0), hex(algo(curve("d")).getCapturedDefinition().getData()
				.knot(0)));
		reload();
		assertEquals(hex(0.0), hex(algo(curve("d")).getCapturedDefinition().getData()
				.knot(0)), "a free number writes -0.0 as 0");
	}

	// ------------------------------------------------------------------ NUM-9

	/**
	 * NUM-9: the objects of route R2 contain no list without definition and no knot that is
	 * serialized through an exact decimal; the 15-significant-digit path of
	 * {@code Kernel.format(BigDecimal, xmlTemplate)}, reached by a definition-less list of
	 * numbers that carry an exact decimal, is pinned as lossy.
	 */
	@Test
	void num9RouteInventoryAndPinnedFifteenDigitPath() {
		GeoLocusV2 created = createR2("b", "P", "K", ADV_DEGREE, ADV_X, ADV_Y, ADV_KNOTS);
		GeoElement[] inputs = created.getParentAlgorithm().getInput();
		assertEquals(3, inputs.length);
		StringBuilder inventory = new StringBuilder();
		for (GeoElement input : inputs) {
			inventory.append(input.getLabelSimple()).append(':').append(input.getXMLTypeString())
					.append(":independent=").append(input.isIndependent()).append(":definition=")
					.append(input.getDefinition() != null);
			if (input instanceof GeoNumeric) {
				inventory.append(":exactDecimal=").append(((GeoNumeric) input).toDecimal());
			}
			inventory.append(' ');
		}
		System.out.println(TAG + "NUM-9 inputs " + inventory);
		GeoList points = (GeoList) inputs[0];
		GeoList knots = (GeoList) inputs[2];
		assertNotNull(points.getDefinition(), "the point list has a definition");
		assertNotNull(knots.getDefinition(), "the knot list has a definition");
		for (int i = 0; i < points.size(); i++) {
			assertTrue(points.get(i).isIndependent() && points.get(i).isLabelSet());
		}
		String xml = getApp().getXML();
		assertTrue(xml.contains("<expression label=\"K\" exp=\"" + literal(ADV_KNOTS)
				.replace(",", ", ") + "\"/>"), "the knot text is the shortest decimals");
		BigDecimal degree = ((GeoNumeric) inputs[1]).toDecimal();
		assertTrue(degree == null || degree.compareTo(BigDecimal.valueOf(3)) == 0);

		// the pinned 15-digit route: a list without definition of exact-decimal numbers
		Construction cons = getConstruction();
		GeoList list = new GeoList(cons);
		double[] values = {0.1 + 0.2, 1.0 / 3, Math.nextUp(1.0), 123456789.12345678};
		for (double value : values) {
			GeoNumeric element = new GeoNumeric(cons, value);
			element.setExactValue(new BigDecimal(value));
			list.add(element);
		}
		list.setLabel("L");
		String written = lines(getApp().getXML(), "<expression label=\"L\"");
		System.out.print(TAG + "NUM-9 fifteen-digit route\n" + written);
		assertTrue(written.contains("{0.3,0.333333333333333,1,123456789.123457}"), written);
		reload();
		GeoList reread = (GeoList) lookup("L");
		for (int i = 0; i < values.length; i++) {
			assertNotEquals(hex(values[i]), hex(reread.get(i).evaluateDouble()),
					"15-digit loss pinned for " + values[i]);
		}
		assertEquals("0.3", getKernel().format(new BigDecimal(0.1 + 0.2),
				StringTemplate.xmlTemplate));
	}

	// ------------------------------------------------------------------ rejected route R4

	/**
	 * Route R4 (unlabelled lists built in code and passed to
	 * {@code LocusV2PublicOperations.createBSpline}): values exact, bytes not stable on save,
	 * reopen, save (A-N2 report section 4.2). Pinned with the differing lines; section 12.2
	 * does not admit the route.
	 */
	@Test
	void routeR4ProgrammaticListsKeepValuesButNotBytes() {
		Construction cons = getConstruction();
		GeoList points = new GeoList(cons);
		for (int i = 0; i < ADV_X.length; i++) {
			points.add(new GeoPoint(cons, ADV_X[i], ADV_Y[i], 1.0));
		}
		GeoList knots = new GeoList(cons);
		for (double knot : ADV_KNOTS) {
			knots.add(new GeoNumeric(cons, knot));
		}
		LocusV2PublicOperations.createBSpline(cons, "b", points,
				new GeoNumeric(cons, ADV_DEGREE), knots);
		String expected = render(data(ADV_DEGREE, ADV_X, ADV_Y, ADV_KNOTS));
		assertEquals(expected, state(curve("b")));
		String first = getApp().getXML();
		reload();
		assertEquals(expected, state(curve("b")));
		String second = getApp().getXML();
		reload();
		assertEquals(expected, state(curve("b")));
		String third = getApp().getXML();
		List<String> firstLines = Arrays.asList(first.split("\n"));
		List<String> secondLines = Arrays.asList(second.split("\n"));
		StringBuilder differences = new StringBuilder();
		for (int i = 0; i < Math.max(firstLines.size(), secondLines.size()); i++) {
			String a = i < firstLines.size() ? firstLines.get(i) : "<none>";
			String c = i < secondLines.size() ? secondLines.get(i) : "<none>";
			if (!a.equals(c)) {
				differences.append("   - ").append(a.trim()).append("\n   + ").append(c.trim())
						.append('\n');
			}
		}
		System.out.print(TAG + "R4 save-reopen-save differences\n" + differences);
		assertNotEquals(first, second, "R4 is not byte-stable on the first reopen");
		assertEquals(second, third, "R4 is byte-stable from the second save on");
	}

	/** Undo/Redo of the creation itself on the headless host (Desktop test covers it too). */
	@Test
	void num4UndoRedoOfTheCreationHeadless() {
		activateUndo();
		add("spare=1");
		getApp().storeUndoInfo();
		final String expected = render(data(ADV_DEGREE, ADV_X, ADV_Y, ADV_KNOTS));
		createR2("b", "P", "K", ADV_DEGREE, ADV_X, ADV_Y, ADV_KNOTS);
		getApp().storeUndoInfo();
		String created = getApp().getXML();
		getKernel().undo();
		assertNull(getKernel().lookupLabel("b"), "undo removes the creation");
		assertNull(getKernel().lookupLabel("K"));
		getKernel().redo();
		GeoElement redone = getKernel().lookupLabel("b");
		System.out.println(TAG + "NUM-4 headless redo of the creation restores b: "
				+ (redone != null));
		if (redone != null) {
			assertEquals(expected, state(redone));
			assertEquals(created, getApp().getXML());
		}
	}
}
