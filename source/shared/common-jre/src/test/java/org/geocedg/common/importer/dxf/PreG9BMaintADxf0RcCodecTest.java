/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

import org.geocedg.common.importer.dxf.DxfTestFiles.Dxf;
import org.geocedg.common.importer.dxf.DxfTestFiles.Spline;
import org.geocedg.common.math.bspline.BSplineData;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF0-RC: the codec of {@code cedg-reference-store/v1} (matrix cases RC-1,
 * RC-2, RC-3, RC-5, RC-6, RC-7, RC-21, RC-23, RC-24, RC-25 and RC-26 at the codec level, and
 * the opaque reading of GeoCeDG Classic, section 7.2). Records come from the product importer;
 * every comparison is on binary64 bit patterns.
 */
final class PreG9BMaintADxf0RcCodecTest {

	private static final DxfReferenceStorePolicy POLICY = DxfReferenceStorePolicy.INITIAL;

	// ------------------------------------------------------------------ helpers

	static List<DxfSplineReference> records(byte[] dxf, DxfAffineTransform transform) {
		DxfImportReport report = DxfSplineReader.read(dxf, "plan.dxf", transform, "mm",
				DxfImportLimits.DEFAULT);
		assertNull(report.fileCause());
		return report.records();
	}

	static DxfReferenceId id(int index) {
		return DxfReferenceId.parse(String.format(Locale.ROOT, "%032x", index + 1));
	}

	static DxfReferenceStoreSnapshot store(List<DxfSplineReference> records) {
		List<DxfStoredReference> stored = new ArrayList<>();
		for (int i = 0; i < records.size(); i++) {
			stored.add(DxfStoredReference.admitted(id(i), records.get(i)));
		}
		return DxfReferenceStoreSnapshot.of(stored);
	}

	static DxfReferenceStoreSnapshot load(byte[] bytes) throws Exception {
		return DxfReferenceStoreCodec.load(new ByteArrayInputStream(bytes), POLICY,
				DxfImportLimits.DEFAULT);
	}

	static DxfReferenceStoreCause cause(byte[] bytes) {
		return cause(bytes, POLICY);
	}

	static DxfReferenceStoreCause cause(byte[] bytes, DxfReferenceStorePolicy policy) {
		DxfReferenceStoreException load = assertThrows(DxfReferenceStoreException.class,
				() -> DxfReferenceStoreCodec.load(new ByteArrayInputStream(bytes), policy,
						DxfImportLimits.DEFAULT));
		DxfReferenceStoreException validate = assertThrows(DxfReferenceStoreException.class,
				() -> DxfReferenceStoreCodec.validate(new ByteArrayInputStream(bytes), policy));
		assertEquals(load.storeCause(), validate.storeCause(), "preflight and live agree");
		return load.storeCause();
	}

	static String text(byte[] bytes) {
		return new String(bytes, StandardCharsets.UTF_8);
	}

	static byte[] utf8(String text) {
		return text.getBytes(StandardCharsets.UTF_8);
	}

	static byte[] edit(byte[] bytes, String from, String to) {
		String text = text(bytes);
		int index = text.indexOf(from);
		assertTrue(index >= 0, from);
		return utf8(text.substring(0, index) + to + text.substring(index + from.length()));
	}

	static List<DxfSplineReference> quarterAndCubic() {
		return records(DxfTestFiles.file(4, DxfTestFiles.quarter(), DxfTestFiles.cubic()),
				DxfAffineTransform.IDENTITY);
	}

	static byte[] oneQuarter() {
		return DxfReferenceStoreCodec.toBytes(store(records(DxfTestFiles.file(4,
				DxfTestFiles.quarter()), DxfAffineTransform.IDENTITY)));
	}

	static void assertSameBits(double[] expected, double[] actual, String what) {
		assertEquals(expected.length, actual.length, what);
		for (int i = 0; i < expected.length; i++) {
			assertEquals(Double.doubleToRawLongBits(expected[i]),
					Double.doubleToRawLongBits(actual[i]), what + "[" + i + "]");
		}
	}

	static void assertSameData(BSplineData expected, BSplineData actual, String what) {
		assertEquals(expected.degree(), actual.degree(), what);
		assertEquals(expected.weightMode(), actual.weightMode(), what);
		assertSameBits(expected.knots(), actual.knots(), what + " knots");
		assertSameBits(expected.xs(), actual.xs(), what + " x");
		assertSameBits(expected.ys(), actual.ys(), what + " y");
		if (expected.explicitWeights() != null) {
			assertSameBits(expected.explicitWeights(), actual.explicitWeights(), what + " w");
		}
	}

	/** Every stored field, bit for bit, and the recomputed ones (RC-1). */
	static void assertSameReference(DxfStoredReference expected, DxfStoredReference actual) {
		assertEquals(expected.id(), actual.id());
		assertEquals(expected.name(), actual.name());
		assertEquals(expected.visible(), actual.visible());
		assertSame(expected.exportPreference(), actual.exportPreference());
		DxfSplineReference e = expected.reference();
		DxfSplineReference a = actual.reference();
		String what = e.handle();
		assertSameData(e.sourceData(), a.sourceData(), what + " source");
		assertSameData(e.data(), a.data(), what + " data");
		assertSameBits(new double[] {e.planeZ()}, new double[] {a.planeZ()}, what + " planeZ");
		assertSameBits(e.transform().coefficients(), a.transform().coefficients(), what);
		assertSame(e.nature(), a.nature(), what);
		assertEquals(e.rationalFlagSet(), a.rationalFlagSet(), what);
		assertSameBits(e.effectiveWeights(), a.effectiveWeights(), what + " effective w");
		assertEquals(e.isExactlyClosed(), a.isExactlyClosed(), what);
		assertEquals(e.continuity().size(), a.continuity().size(), what);
		for (int i = 0; i < e.continuity().size(); i++) {
			assertEquals(e.continuity().get(i).value(), a.continuity().get(i).value(), what);
			assertEquals(e.continuity().get(i).continuityOrder(),
					a.continuity().get(i).continuityOrder(), what);
		}
		assertEquals(e.file().fileSha256(), a.file().fileSha256());
		assertEquals(e.file().fileBaseName(), a.file().fileBaseName());
		assertEquals(e.file().acadVersion(), a.file().acadVersion());
		assertEquals(e.file().insUnits(), a.file().insUnits());
		assertEquals(e.file().documentUnit(), a.file().documentUnit());
		assertEquals(e.handle(), a.handle());
		assertEquals(e.layer(), a.layer());
		assertEquals(e.ordinal(), a.ordinal());
		assertEquals(e.normalGroups(), a.normalGroups(), what);
		for (int group : e.normalGroups()) {
			assertSameBits(new double[] {e.normalGroupValue(group)},
					new double[] {a.normalGroupValue(group)}, what + " normal " + group);
		}
		double[] en = e.normal();
		double[] an = a.normal();
		if (en == null) {
			assertNull(an);
		} else {
			assertSameBits(en, an, what + " normal array");
		}
		assertEquals(e.diagnostics(), a.diagnostics(), what);
		assertEquals(e.unrecognizedCodes(), a.unrecognizedCodes(), what);
		assertEquals(e.sourceDigest(), a.sourceDigest(), what);
		assertEquals(e.dataDigest(), a.dataDigest(), what);
		DxfTessellation et = e.tessellation();
		DxfTessellation at = a.tessellation();
		assertEquals(et.size(), at.size(), what + " tessellation");
		assertEquals(et.isComplete(), at.isComplete(), what);
		for (int i = 0; i < et.size(); i++) {
			assertEquals(Double.doubleToRawLongBits(et.x(i)), Double.doubleToRawLongBits(at.x(i)));
			assertEquals(Double.doubleToRawLongBits(et.y(i)), Double.doubleToRawLongBits(at.y(i)));
		}
	}

	static void assertSameStore(DxfReferenceStoreSnapshot expected,
			DxfReferenceStoreSnapshot actual) {
		assertEquals(expected.size(), actual.size());
		for (int i = 0; i < expected.size(); i++) {
			assertSameReference(expected.references().get(i), actual.references().get(i));
		}
	}

	// ------------------------------------------------------------------ RC-1, RC-2, RC-3

	@Test
	void rc1EveryStoredFieldRoundTripsBitForBit() throws Exception {
		List<DxfSplineReference> all = new ArrayList<>();
		all.addAll(records(DxfTestFiles.fixture("dx13-weight-representations.dxf"),
				DxfAffineTransform.IDENTITY));
		all.addAll(records(DxfTestFiles.fixture("dx1-quarter-circle-Q.dxf"),
				DxfAffineTransform.IDENTITY));
		all.addAll(records(DxfTestFiles.fixture("dx1-semicircle-H.dxf"),
				DxfAffineTransform.IDENTITY));
		all.addAll(records(DxfTestFiles.fixture("dx1-polynomial-cubic.dxf"),
				DxfAffineTransform.of(0.5, -2, 3, 0.25, -7.5, 1e-3)));
		// ADV values: subnormal, signed zero, huge and tiny magnitudes in coordinates and knots
		Spline adv = Spline.of(2, DxfTestFiles.values(-0.0, -0.0, -0.0, 4.9E-324, 1e300,
				1e300, 1e300), DxfTestFiles.values(-0.0, 4.9E-324, -2.5E-310, 1e300),
				DxfTestFiles.values(1.0000000000000002, -0.0, 0.0, -1e-300)).handle("ADV")
				.extra(999, "comment").extra(90, "7");
		all.addAll(records(DxfTestFiles.file(null, adv), DxfAffineTransform.IDENTITY));
		assertEquals(10, all.size());
		List<DxfStoredReference> stored = new ArrayList<>();
		for (int i = 0; i < all.size(); i++) {
			DxfStoredReference reference = DxfStoredReference.admitted(id(i), all.get(i));
			if (i == 1) {
				reference = reference.withName("Renamed \u00e9 & <x> \"q\" \\ \u0001");
			}
			if (i == 2) {
				reference = reference.withVisible(false)
						.withExportPreference(DxfReferenceExportPreference.EXCLUDE);
			}
			if (i == 3) {
				reference = reference.withExportPreference(DxfReferenceExportPreference.INCLUDE);
			}
			stored.add(reference);
		}
		DxfReferenceStoreSnapshot original = DxfReferenceStoreSnapshot.of(stored);
		byte[] bytes = DxfReferenceStoreCodec.toBytes(original);
		DxfReferenceStoreSnapshot reopened = load(bytes);
		assertSameStore(original, reopened);
		assertEquals(all.size(), DxfReferenceStoreCodec.validate(new ByteArrayInputStream(bytes),
				POLICY));
		// RC-2: second save byte-identical, no timestamp
		assertArrayEquals(bytes, DxfReferenceStoreCodec.toBytes(reopened));
		assertArrayEquals(bytes, DxfReferenceStoreCodec.toBytes(load(bytes)));
		DxfReferenceStoreCodec.Usage usage = DxfReferenceStoreCodec.usage(original);
		assertEquals(bytes.length, usage.bytes());
		assertEquals(all.size(), usage.references());
		// signed zero preserved in the stored text
		assertTrue(text(bytes).contains("8000000000000000"));
	}

	@Test
	void rc3AnEmptyStoreHasNoEntry() {
		assertEquals(new DxfReferenceStoreCodec.Usage(0, 0, 0),
				DxfReferenceStoreCodec.usage(DxfReferenceStoreSnapshot.EMPTY));
		assertThrows(IllegalArgumentException.class,
				() -> DxfReferenceStoreCodec.toBytes(DxfReferenceStoreSnapshot.EMPTY));
	}

	@Test
	void theWrittenFormIsTheCanonicalSectionFiveForm() throws Exception {
		String text = text(oneQuarter());
		assertTrue(text.startsWith("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
				+ "<geocedgReferenceStore contract=\"cedg-reference-store/v1\" count=\"1\""
				+ " values=\"28\"><reference id=\"00000000000000000000000000000001\""
				+ " record=\"dxf-spline-reference/v1\" visible=\"true\" export=\"AUTO\">"
				+ "<file sha256=\""), text);
		assertTrue(text.contains("<entity handle=\"Q1\" layer=\"REF\" ordinal=\"1\""
				+ " planeZ=\"0000000000000000\" normalGroups=\"none\"/>"
				+ "<representation rationalFlag=\"SET\" weights=\"EXPLICIT\"/>"
				+ "<transform coefficients=\"3ff0000000000000 0000000000000000 0000000000000000"
				+ " 3ff0000000000000 0000000000000000 0000000000000000\"/>"), text);
		assertTrue(text.endsWith("</reference></geocedgReferenceStore>"), text);
		assertFalse(text.contains("\n"));
		assertFalse(text.contains("<diagnostics"), "no diagnostics element without codes");
	}

	// ------------------------------------------------------------------ RC-5, RC-6, RC-7

	@Test
	void rc5UnknownVersionsAreRejectedBeforeAnythingElse() {
		byte[] v2 = edit(oneQuarter(), "cedg-reference-store/v1", "cedg-reference-store/v2");
		assertEquals(DxfReferenceStoreCause.UNSUPPORTED_STORE_VERSION, cause(v2));
		// the version is checked before the other root attributes and the budget
		byte[] v2Huge = edit(v2, "count=\"1\"", "count=\"999999999\" extra=\"x\"");
		assertEquals(DxfReferenceStoreCause.UNSUPPORTED_STORE_VERSION, cause(v2Huge));
		byte[] missing = edit(oneQuarter(), " contract=\"cedg-reference-store/v1\"", "");
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(missing));
	}

	@Test
	void rc6TheMalformationMatrixIsMalformedStore() {
		byte[] good = oneQuarter();
		String s = text(good);
		String knots = s.substring(s.indexOf(" knots=\"") + 8, s.indexOf("\" x=\""));
		String[][] edits = {
			{" visible=\"true\"", ""},
			{"<file ", "<file foo=\"1\" "},
			{" visible=\"true\"", " visible=\"true\" visible=\"true\""},
			{"<digests ", "<extra/><digests "},
			{"<transform ", "<transform coefficients=\"0\"/><transform "},
			{"values=\"28\">", "values=\"28\">\n"},
			{"<?xml version=\"1.0\" encoding=\"UTF-8\"?>",
				"<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
						+ "<!DOCTYPE x [<!ENTITY e SYSTEM \"f\">]>"},
			{"layer=\"REF\"", "layer=\"&e;\""},
			{"degree=\"2\"", "degree=\"02\""},
			{"count=\"1\"", "count=\"+1\""},
			{"planeZ=\"0000000000000000\"", "planeZ=\"7ff0000000000000\""},
			{"planeZ=\"0000000000000000\"", "planeZ=\"7ff8000000000000\""},
			{" knots=\"" + knots + "\"", " knots=\"" + knots.substring(17) + "\""},
			{" knots=\"" + knots + "\"", " knots=\"" + knots.replace(' ', '\t') + "\""},
			{"weights=\"EXPLICIT\"", "weights=\"IMPLICIT_UNIT\""},
			{"count=\"1\"", "count=\"2\""},
			{"values=\"28\"", "values=\"27\""},
			{"values=\"28\"", "values=\"29\""},
			{"<reference ", "<!-- c --><reference "},
			{"<reference ", "<?pi x?><reference "},
			{"</geocedgReferenceStore>", "</geocedgReferenceStore>\n"},
			{"<?xml", "\ufeff<?xml"},
			{"normalGroups=\"none\"", "normalGroups=\"none\" normal=\"0000000000000000\""},
			{"record=\"dxf-spline-reference/v1\"", "record=\"dxf-spline-reference/v2\""},
			{"export=\"AUTO\"", "export=\"auto\""},
			{"visible=\"true\"", "visible=\"TRUE\""},
			{"<file sha256=\"", "<file sha256=\"A"},
			{"</reference>", ""},
			{"<entity ", "<entity>"}
		};
		for (String[] change : edits) {
			assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(edit(good, change[0],
					change[1])), change[1]);
		}
		// EXPLICIT without w
		String withoutW = s.replaceFirst(" w=\"[0-9a-f ]+\"", "");
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(utf8(withoutW)));
		// uppercase hexadecimal digits
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(edit(good,
				"3ff0000000000000 0000000000000000 0000000000000000",
				"3FF0000000000000 0000000000000000 0000000000000000")));
	}

	@Test
	void rc7IntegrityFailuresHaveTheirTypedCauses() throws Exception {
		byte[] good = oneQuarter();
		String s = text(good);
		int data = s.indexOf("<data x=\"") + 9;
		String first = s.substring(data, data + 16);
		String flipped = first.substring(0, 15) + (first.charAt(15) == '0' ? '1' : '0');
		assertEquals(DxfReferenceStoreCause.TRANSFORM_MISMATCH,
				cause(utf8(s.substring(0, data) + flipped + s.substring(data + 16))));
		int digest = s.indexOf("<digests source=\"") + 17;
		String d = s.substring(digest, digest + 64);
		String other = (d.charAt(0) == 'a' ? 'b' : 'a') + d.substring(1);
		assertEquals(DxfReferenceStoreCause.DIGEST_MISMATCH,
				cause(utf8(s.substring(0, digest) + other + s.substring(digest + 64))));
		// a duplicated id
		String body = s.substring(s.indexOf("<reference "), s.indexOf("</geocedgReferenceStore>"));
		String two = s.substring(0, s.indexOf("<reference ")).replace("count=\"1\" values=\"28\"",
				"count=\"2\" values=\"56\"") + body + body + "</geocedgReferenceStore>";
		assertEquals(DxfReferenceStoreCause.DUPLICATE_ID, cause(utf8(two)));
		// invalid UTF-8 inside a string attribute
		byte[] raw = good.clone();
		raw[s.indexOf("layer=\"REF\"") + 8] = (byte) 0xC3;
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(raw));
		// a record that fails an import predicate: a weight of zero
		String w = s.substring(s.indexOf(" w=\"") + 4, s.indexOf("\"/><data"));
		String zero = "0000000000000000" + w.substring(16);
		assertEquals(DxfReferenceStoreCause.INADMISSIBLE_RECORD,
				cause(edit(good, " w=\"" + w + "\"", " w=\"" + zero + "\"")));
		// degree out of range with a consistent list length (c + p + 1 knots)
		String knots = s.substring(s.indexOf(" knots=\"") + 8, s.indexOf("\" x=\""));
		assertEquals(DxfReferenceStoreCause.INADMISSIBLE_RECORD, cause(edit(edit(edit(good,
				"degree=\"2\"", "degree=\"0\""), " knots=\"" + knots + "\"", " knots=\""
						+ knots.substring(0, 4 * 17 - 1) + "\""), "values=\"28\"",
				"values=\"26\"")));
	}

	// ------------------------------------------------------------------ RC-21

	@Test
	void rc21StringsRoundTripEscapedAndBounded() throws Exception {
		Dxf dxf = new Dxf().header("AC1027", 4).entities();
		Spline spline = DxfTestFiles.quarter().handle("H\\\u00e9\u0001");
		spline.layer = "Capa \u00f1 & <\"> \\ \u20ac \ud83d\ude00";
		spline.writeTo(dxf);
		byte[] file = dxf.end().getBytes(StandardCharsets.UTF_8);
		List<DxfSplineReference> imported = records(file, DxfAffineTransform.IDENTITY);
		DxfReferenceStoreSnapshot original = DxfReferenceStoreSnapshot.of(List.of(
				DxfStoredReference.admitted(id(0), imported.get(0))
						.withName("tab\there\nline\rret \ufffe \uffff \ud800")));
		byte[] bytes = DxfReferenceStoreCodec.toBytes(original);
		String text = text(bytes);
		assertTrue(text.contains("\\u{9}"), text);
		assertTrue(text.contains("\\u{5C}"), text);
		assertTrue(text.contains("\\u{FFFE}"), text);
		assertTrue(text.contains("\\u{D800}"), text);
		assertTrue(text.contains("&amp; &lt;&quot;&gt;"), text);
		assertTrue(text.contains("\ud83d\ude00"), "a valid pair stays literal");
		DxfReferenceStoreSnapshot reopened = load(bytes);
		assertSameStore(original, reopened);
		assertArrayEquals(bytes, DxfReferenceStoreCodec.toBytes(reopened));
		// 1024 bytes after escaping are admitted, 1025 are refused, never truncated
		String exact = "&".repeat(204) + "abcd";
		assertEquals(1024, DxfReferenceStoreCodec.escapedLength(exact));
		DxfReferenceStoreCodec.requireStringLength("name", exact);
		DxfReferenceStoreException tooLong = assertThrows(DxfReferenceStoreException.class,
				() -> DxfReferenceStoreCodec.requireStringLength("name", exact + "e"));
		assertEquals(DxfReferenceStoreCause.STRING_TOO_LONG, tooLong.storeCause());
		DxfReferenceStoreSnapshot named = DxfReferenceStoreSnapshot.of(List.of(
				DxfStoredReference.admitted(id(0), imported.get(0)).withName(exact)));
		assertEquals(exact, load(DxfReferenceStoreCodec.toBytes(named)).references().get(0)
				.name());
		// a stored string beyond its bound rejects the document while it is read
		byte[] beyond = edit(DxfReferenceStoreCodec.toBytes(named), "<name text=\"",
				"<name text=\"e");
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(beyond));
		// non-canonical or unknown backslash sequences
		for (String escape : new String[] {"\\u{41}", "\\u{05C}", "\\u{5c}", "\\n", "\\u{}",
			"\\u{1234567}", "\\u{110000}"}) {
			assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(edit(bytes,
					"<name text=\"", "<name text=\"" + escape)), escape);
		}
		// a base name never carries a path
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(edit(bytes,
				"baseName=\"plan.dxf\"", "baseName=\"dir/plan.dxf\"")));
	}

	@Test
	void anImportWhoseProvenanceStringIsTooLongIsRefusedAsAWhole() {
		Spline spline = DxfTestFiles.quarter().handle("X".repeat(1025));
		DxfSplineReference record = records(DxfTestFiles.file(4, spline),
				DxfAffineTransform.IDENTITY).get(0);
		DxfReferenceStoreException refusal = assertThrows(DxfReferenceStoreException.class,
				() -> DxfReferenceStoreCodec.requireStoredStrings(record));
		assertEquals(DxfReferenceStoreCause.STRING_TOO_LONG, refusal.storeCause());
	}

	// ------------------------------------------------------------------ RC-23, RC-24

	/** A synthetic admitted record of degree 1 with {@code c} control points (5c + 9 + g values). */
	static DxfSplineReference synthetic(int c, int groups) {
		String[] knots = new String[c + 2];
		knots[0] = "0";
		for (int i = 1; i <= c; i++) {
			knots[i] = Integer.toString(i - 1);
		}
		knots[c + 1] = Integer.toString(c - 1);
		String[] xs = new String[c];
		String[] ys = new String[c];
		for (int i = 0; i < c; i++) {
			xs[i] = Integer.toString(i);
			ys[i] = Integer.toString(i % 3);
		}
		Spline spline = Spline.of(1, knots, xs, ys).handle("S");
		for (int g = 0; g < groups; g++) {
			spline.extra(230 - 10 * g, "1.0");
		}
		return records(DxfTestFiles.file(4, spline), DxfAffineTransform.IDENTITY).get(0);
	}

	@Test
	void rc23AStoreAtTheInitialBudgetIsAcceptedAndOneValueMoreIsNot() throws Exception {
		DxfSplineReference record = synthetic(28, 1);
		assertEquals(150, DxfReferenceStoreCodec.values(record));
		List<DxfStoredReference> stored = new ArrayList<>(10_000);
		for (int i = 0; i < 10_000; i++) {
			stored.add(DxfStoredReference.admitted(id(i), record));
		}
		DxfReferenceStoreSnapshot atBudget = DxfReferenceStoreSnapshot.of(stored);
		DxfReferenceStoreCodec.Usage usage = DxfReferenceStoreCodec.usage(atBudget);
		assertEquals(10_000, usage.references());
		assertEquals(1_500_000L, usage.values());
		assertTrue(usage.within(POLICY), usage.toString());
		byte[] bytes = DxfReferenceStoreCodec.toBytes(atBudget);
		assertEquals(10_000, DxfReferenceStoreCodec.validate(new ByteArrayInputStream(bytes),
				POLICY));
		// one value more: rejected before allocation with the required values
		stored.set(0, DxfStoredReference.admitted(id(0), synthetic(28, 0)));
		stored.set(1, DxfStoredReference.admitted(id(1), synthetic(28, 3)));
		DxfReferenceStoreSnapshot over = DxfReferenceStoreSnapshot.of(stored);
		assertEquals(1_500_001L, DxfReferenceStoreCodec.usage(over).values());
		byte[] overBytes = DxfReferenceStoreCodec.toBytes(over);
		DxfReferenceStoreException rejection = assertThrows(DxfReferenceStoreException.class,
				() -> DxfReferenceStoreCodec.validate(new ByteArrayInputStream(overBytes),
						POLICY));
		assertEquals(DxfReferenceStoreCause.STORE_BUDGET_EXCEEDED, rejection.storeCause());
		assertEquals(1_500_001L, rejection.requiredValues());
		assertEquals(10_000L, rejection.requiredReferences());
		assertSame(POLICY, rejection.policy());
		// the same store after an explicit administrative increase
		DxfReferenceStorePolicy raised = DxfReferenceStorePolicy.resolve("10000,1500001", null);
		assertEquals(10_000, DxfReferenceStoreCodec.validate(new ByteArrayInputStream(overBytes),
				raised));
		assertThrows(DxfReferenceStoreException.class,
				() -> DxfReferenceStoreCodec.usage(over).require(POLICY));
	}

	@Test
	void rc23TheBudgetConfigurationIsExplicitAndFinite() {
		assertSame(POLICY, DxfReferenceStorePolicy.resolve(null, null));
		assertEquals(DxfReferenceStorePolicy.of(20_000, 2_000_000),
				DxfReferenceStorePolicy.resolve(null, "20000,2000000"));
		assertEquals(DxfReferenceStorePolicy.of(5, 6),
				DxfReferenceStorePolicy.resolve("5,6", "20000,2000000"), "the override wins");
		for (String invalid : new String[] {"", "1", "0,1", "1,0", "-1,2", "01,2", "1,2,3",
			"a,b", "99999999999,1", "1,99999999999999999999", "1,1e9"}) {
			assertNull(DxfReferenceStorePolicy.parse(invalid), invalid);
			assertSame(POLICY, DxfReferenceStorePolicy.resolve(invalid, null), invalid);
		}
		assertEquals("10000,1500000", POLICY.format());
	}

	/** An endless stream of one byte: an inflation bomb seen through the inflater. */
	private static InputStream endless(byte[] head, byte fill) {
		return new InputStream() {
			private long position;

			@Override
			public int read() {
				return position < head.length ? head[(int) position++] & 0xFF : fill & 0xFF;
			}

			@Override
			public int read(byte[] buffer, int offset, int length) {
				for (int i = 0; i < length; i++) {
					buffer[offset + i] = (byte) read();
				}
				position += 0;
				return length;
			}
		};
	}

	@Test
	void rc24TheReaderStopsAtEveryBound() {
		DxfReferenceStorePolicy small = DxfReferenceStorePolicy.of(10, 1_000);
		// inflation beyond the byte budget: an endless numeric list is stopped by the byte
		// counter at maxEntryBytes + 1, below the bound of the attribute
		byte[] head = utf8("<?xml version=\"1.0\" encoding=\"UTF-8\"?><geocedgReferenceStore"
				+ " contract=\"cedg-reference-store/v1\" count=\"1\" values=\"28\"><reference"
				+ " id=\"00000000000000000000000000000001\" record=\"dxf-spline-reference/v1\""
				+ " visible=\"true\" export=\"AUTO\"><source degree=\"2\" controlPoints=\"3\""
				+ " knots=\"");
		DxfReferenceStoreException bomb = assertThrows(DxfReferenceStoreException.class,
				() -> DxfReferenceStoreCodec.validate(endless(head, (byte) '0'),
						DxfReferenceStorePolicy.of(1, 28)));
		assertEquals(DxfReferenceStoreCause.STORE_BUDGET_EXCEEDED, bomb.storeCause());
		assertEquals(DxfReferenceStorePolicy.of(1, 28).maxEntryBytes() + 1, bomb.requiredBytes());
		DxfReferenceStoreException garbage = assertThrows(DxfReferenceStoreException.class,
				() -> DxfReferenceStoreCodec.validate(endless(new byte[0], (byte) ' '), small));
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, garbage.storeCause());
		// a single attribute longer than its bound, within the entry budget
		DxfReferenceStoreException attribute = assertThrows(DxfReferenceStoreException.class,
				() -> DxfReferenceStoreCodec.validate(endless(head, (byte) '0'), POLICY));
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, attribute.storeCause());
		assertTrue(attribute.getMessage().contains("beyond its bound"), attribute.getMessage());
		// declared count or values above the budget: rejected at the root
		byte[] good = oneQuarter();
		assertEquals(DxfReferenceStoreCause.STORE_BUDGET_EXCEEDED, cause(edit(good,
				"count=\"1\"", "count=\"10001\"")));
		assertEquals(DxfReferenceStoreCause.STORE_BUDGET_EXCEEDED, cause(edit(good,
				"values=\"28\"", "values=\"1500001\"")));
		// the honest byte counter: counts within the budget, an entry larger than its bytes
		byte[] named = DxfReferenceStoreCodec.toBytes(DxfReferenceStoreSnapshot.of(List.of(
				DxfStoredReference.admitted(id(0), records(DxfTestFiles.file(4,
						DxfTestFiles.quarter()), DxfAffineTransform.IDENTITY).get(0))
						.withName("n".repeat(1000)))));
		assertTrue(named.length > DxfReferenceStorePolicy.of(1, 28).maxEntryBytes());
		assertEquals(DxfReferenceStoreCause.STORE_BUDGET_EXCEEDED,
				cause(named, DxfReferenceStorePolicy.of(1, 28)));
		// a declared size smaller than the content: stopped by the running counter
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(edit(good, "values=\"28\"",
				"values=\"10\"")));
		// a hostile list length: never allocated
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(edit(good,
				"controlPoints=\"3\"", "controlPoints=\"999999999999\"")));
	}

	// ------------------------------------------------------------------ RC-25

	static DxfSplineReference withNormal(String... groups) {
		Spline spline = DxfTestFiles.quarter();
		for (int i = 0; i < groups.length; i += 2) {
			spline.extra(Integer.parseInt(groups[i]), groups[i + 1]);
		}
		return records(DxfTestFiles.file(4, spline), DxfAffineTransform.IDENTITY).get(0);
	}

	@Test
	void rc25ThePlaneNormalGroupsAndTheirPresence() throws Exception {
		// (a) none
		DxfSplineReference none = withNormal();
		assertEquals(List.of(), none.normalGroups());
		assertNull(none.normal());
		assertFalse(none.diagnostics().contains(DxfDiagnostic.NORMAL_RECORDED));
		assertSameBits(new double[] {0, 0, 1}, none.effectiveNormal(), "(d) all absent");
		// (b) the three groups, also when they equal 0 0 1 and 0 0 0
		DxfSplineReference full = withNormal("210", "0.0", "220", "0.0", "230", "1.0");
		assertEquals(List.of(210, 220, 230), full.normalGroups());
		DxfSplineReference zeros = withNormal("210", "0.0", "220", "-0.0", "230", "0.0");
		assertEquals(List.of(210, 220, 230), zeros.normalGroups());
		assertEquals(Double.doubleToRawLongBits(-0.0),
				Double.doubleToRawLongBits(zeros.normalGroupValue(220)), "(f) -0.0 kept");
		assertSameBits(new double[] {0.0, -0.0, 0.0}, zeros.effectiveNormal(), "(d)");
		// (c) each partial subset, with -0.0 and a non-default value
		String[][] subsets = {{"210"}, {"220"}, {"230"}, {"210", "220"}, {"210", "230"},
			{"220", "230"}};
		for (String[] subset : subsets) {
			List<String> pairs = new ArrayList<>();
			List<Integer> expected = new ArrayList<>();
			for (int i = 0; i < subset.length; i++) {
				pairs.add(subset[i]);
				pairs.add(i == 0 ? "-0.0" : "0.25");
				expected.add(Integer.parseInt(subset[i]));
			}
			DxfSplineReference partial = withNormal(pairs.toArray(new String[0]));
			assertEquals(expected, partial.normalGroups(), String.join(" ", subset));
			assertTrue(partial.diagnostics().contains(DxfDiagnostic.NORMAL_RECORDED));
			double[] effective = partial.effectiveNormal();
			for (int axis = 0; axis < 3; axis++) {
				int group = 210 + 10 * axis;
				double value = expected.contains(group) ? partial.normalGroupValue(group)
						: axis == 2 ? 1.0 : 0.0;
				assertEquals(Double.doubleToRawLongBits(value),
						Double.doubleToRawLongBits(effective[axis]), "(d) " + group);
				if (!expected.contains(group)) {
					DxfSplineReference copy = partial;
					assertThrows(IllegalArgumentException.class,
							() -> copy.normalGroupValue(group), "absent never has a value");
				}
			}
			// stored and reopened: only the groups present, never 0.0 or 1.0 for an absent one
			byte[] bytes = DxfReferenceStoreCodec.toBytes(DxfReferenceStoreSnapshot.of(
					List.of(DxfStoredReference.admitted(id(0), partial))));
			String text = text(bytes);
			assertTrue(text.contains("normalGroups=\"" + String.join(" ", subset) + "\""), text);
			assertEquals(28 + subset.length, DxfReferenceStoreCodec.values(partial));
			DxfReferenceStoreSnapshot reopened = load(bytes);
			assertEquals(expected, reopened.references().get(0).reference().normalGroups());
			assertArrayEquals(bytes, DxfReferenceStoreCodec.toBytes(reopened));
		}
		// 230 alone and 0 0 v stay distinct
		DxfSplineReference only230 = withNormal("230", "2.0");
		DxfSplineReference explicit = withNormal("210", "0.0", "220", "0.0", "230", "2.0");
		assertFalse(only230.normalGroups().equals(explicit.normalGroups()));
		assertSameBits(only230.effectiveNormal(), explicit.effectiveNormal(), "same effective");
		// (e) a group repeated within one entity: the last occurrence
		DxfSplineReference repeated = withNormal("230", "1.0", "230", "-0.0");
		assertEquals(Double.doubleToRawLongBits(-0.0),
				Double.doubleToRawLongBits(repeated.normalGroupValue(230)));
		// (f) the import record keeps the existing array and diagnostics (D-R4-1 cond. 2)
		assertSameBits(new double[] {0.0, -0.0, 0.0}, zeros.normal(), "existing array");
		double[] partialArray = withNormal("230", "-0.0").normal();
		assertSameBits(new double[] {0.0, 0.0, -0.0}, partialArray, "absent components 0.0");
		// malformed variants
		byte[] stored = DxfReferenceStoreCodec.toBytes(DxfReferenceStoreSnapshot.of(List.of(
				DxfStoredReference.admitted(id(0), withNormal("210", "0.5", "230", "1.0")))));
		String[][] bad = {
			{"normalGroups=\"210 230\"", "normalGroups=\"230 210\""},
			{"normalGroups=\"210 230\"", "normalGroups=\"210 210\""},
			{"normalGroups=\"210 230\"", "normalGroups=\"210 240\""},
			{"normalGroups=\"210 230\"", "normalGroups=\"210\""},
			{"normalGroups=\"210 230\"", "normalGroups=\"none\""},
			{"normalGroups=\"210 230\"", "normalGroups=\"210  230\""},
			{" codes=\"NORMAL_RECORDED\"", " codes=\"CLOSED_FLAG_CONTRADICTED\""}
		};
		for (String[] change : bad) {
			assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(edit(stored, change[0],
					change[1])), change[1]);
		}
		// NORMAL_RECORDED without groups
		byte[] plain = oneQuarter();
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(edit(plain,
				"</reference>", "<diagnostics codes=\"NORMAL_RECORDED\"/></reference>")));
	}

	// ------------------------------------------------------------------ RC-26

	@Test
	void rc26TheValuesCounterIsExactAndOrderIndependent() throws Exception {
		// the example of section 5.1: rational quadratic, three points, explicit weights,
		// group 230 only: 29 values; without any group 28
		assertEquals(29, DxfReferenceStoreCodec.values(withNormal("230", "1.0")));
		assertEquals(28, DxfReferenceStoreCodec.values(withNormal()));
		List<DxfSplineReference> mix = new ArrayList<>(quarterAndCubic());
		mix.add(withNormal("210", "1.0", "220", "0.0", "230", "0.0"));
		mix.addAll(records(DxfTestFiles.fixture("dx13-weight-representations.dxf"),
				DxfAffineTransform.IDENTITY));
		long expected = 0;
		for (DxfSplineReference record : mix) {
			BSplineData source = record.sourceData();
			int c = source.controlPointCount();
			int e = source.explicitWeights() == null ? 0 : 1;
			expected += c + source.degree() + 1 + (4 + e) * c + 7 + record.normalGroups().size();
		}
		DxfReferenceStoreSnapshot snapshot = store(mix);
		byte[] bytes = DxfReferenceStoreCodec.toBytes(snapshot);
		assertTrue(text(bytes).contains("values=\"" + expected + "\""), "the writer declares it");
		// attributes and elements permuted: the same store
		String s = text(bytes);
		String permuted = s.replace("<representation rationalFlag=\"SET\" weights=\"EXPLICIT\"/>",
				"<representation weights=\"EXPLICIT\" rationalFlag=\"SET\"/>");
		int start = permuted.indexOf("<source ");
		int end = permuted.indexOf("/>", start) + 2;
		String source = permuted.substring(start, end);
		int digestsStart = permuted.indexOf("<digests ");
		int digestsEnd = permuted.indexOf("/>", digestsStart) + 2;
		String digests = permuted.substring(digestsStart, digestsEnd);
		permuted = permuted.substring(0, start) + digests + permuted.substring(end, digestsStart)
				+ source + permuted.substring(digestsEnd);
		permuted = permuted.replace("<geocedgReferenceStore contract=\"cedg-reference-store/v1\""
				+ " count=\"" + mix.size() + "\" values=\"" + expected + "\">",
				"<geocedgReferenceStore values=\"" + expected + "\" count=\"" + mix.size()
						+ "\" contract=\"cedg-reference-store/v1\">");
		assertFalse(permuted.equals(s));
		assertSameStore(snapshot, load(utf8(permuted)));
		// one below and one above the exact count
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(edit(bytes,
				"values=\"" + expected + "\"", "values=\"" + (expected - 1) + "\"")));
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(edit(bytes,
				"values=\"" + expected + "\"", "values=\"" + (expected + 1) + "\"")));
		// above maxValues: rejected before any allocation
		DxfReferenceStorePolicy below = DxfReferenceStorePolicy.of(100, expected - 1);
		DxfReferenceStoreException budget = assertThrows(DxfReferenceStoreException.class,
				() -> DxfReferenceStoreCodec.validate(new ByteArrayInputStream(bytes), below));
		assertEquals(DxfReferenceStoreCause.STORE_BUDGET_EXCEEDED, budget.storeCause());
		assertEquals(expected, budget.requiredValues());
	}

	// ------------------------------------------------------------------ Classic (section 7.2)

	@Test
	void theOpaqueClassicReadingKeepsTheBytesUnderTheByteLevelLimits() throws Exception {
		byte[] good = oneQuarter();
		assertArrayEquals(good, DxfReferenceStoreCodec.readOpaque(new ByteArrayInputStream(good),
				POLICY));
		// a future version is preserved opaquely: Classic decodes and validates nothing
		byte[] v2 = edit(good, "cedg-reference-store/v1", "cedg-reference-store/v2");
		assertArrayEquals(v2, DxfReferenceStoreCodec.readOpaque(new ByteArrayInputStream(v2),
				POLICY));
		String s = text(good);
		int digest = s.indexOf("<digests source=\"") + 17;
		byte[] corrupt = utf8(s.substring(0, digest) + (s.charAt(digest) == 'a' ? 'b' : 'a')
				+ s.substring(digest + 1));
		assertEquals(DxfReferenceStoreCause.DIGEST_MISMATCH, cause(corrupt));
		assertArrayEquals(corrupt, DxfReferenceStoreCodec.readOpaque(
				new ByteArrayInputStream(corrupt), POLICY));
		// the declared counts against the budget, the byte counter and the attribute bounds
		DxfReferenceStoreException count = assertThrows(DxfReferenceStoreException.class,
				() -> DxfReferenceStoreCodec.readOpaque(new ByteArrayInputStream(edit(good,
						"count=\"1\"", "count=\"10001\"")), POLICY));
		assertEquals(DxfReferenceStoreCause.STORE_BUDGET_EXCEEDED, count.storeCause());
		DxfReferenceStoreException bytes = assertThrows(DxfReferenceStoreException.class,
				() -> DxfReferenceStoreCodec.readOpaque(new ByteArrayInputStream(good),
						DxfReferenceStorePolicy.of(1, 1)));
		assertEquals(DxfReferenceStoreCause.STORE_BUDGET_EXCEEDED, bytes.storeCause());
		DxfReferenceStoreException attribute = assertThrows(DxfReferenceStoreException.class,
				() -> DxfReferenceStoreCodec.readOpaque(new ByteArrayInputStream(edit(good,
						"layer=\"REF\"", "layer=\"" + "x".repeat(1025) + "\"")), POLICY));
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, attribute.storeCause());
	}

	@Test
	void theCodecRecomputesWhatIsNeverStored() throws Exception {
		DxfReferenceStoreSnapshot snapshot = store(quarterAndCubic());
		String text = text(DxfReferenceStoreCodec.toBytes(snapshot));
		for (String derived : new String[] {"nature", "RATIONAL\"", "domain", "closure",
			"continuity", "tessellation", "RENDER_INCOMPLETE", "effective"}) {
			assertFalse(text.contains(derived), derived);
		}
		DxfReferenceStoreSnapshot reopened = load(DxfReferenceStoreCodec.toBytes(snapshot));
		for (int i = 0; i < snapshot.size(); i++) {
			DxfSplineReference before = snapshot.references().get(i).reference();
			DxfSplineReference after = reopened.references().get(i).reference();
			assertSame(before.nature(), after.nature());
			assertEquals(before.isExactlyClosed(), after.isExactlyClosed());
			assertEquals(before.domainStart(), after.domainStart());
			assertEquals(before.domainEnd(), after.domainEnd());
			assertEquals(EnumSet.copyOf(before.diagnostics().isEmpty()
					? EnumSet.noneOf(DxfDiagnostic.class) : before.diagnostics()),
					EnumSet.copyOf(after.diagnostics().isEmpty()
							? EnumSet.noneOf(DxfDiagnostic.class) : after.diagnostics()));
		}
	}

	@Test
	void validationNeverMutatesTheInputBeyondTheEntry() throws IOException {
		byte[] good = oneQuarter();
		byte[] followed = new byte[good.length + 4];
		System.arraycopy(good, 0, followed, 0, good.length);
		assertEquals(DxfReferenceStoreCause.MALFORMED_STORE, cause(followed));
	}
}
