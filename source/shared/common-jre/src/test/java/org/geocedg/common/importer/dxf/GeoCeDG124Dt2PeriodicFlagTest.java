/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;

import org.geocedg.common.importer.dxf.DxfTestFiles.Spline;
import org.geocedg.common.importer.dxf.approximation.DxfConversionOffer;
import org.geocedg.common.importer.dxf.approximation.DxfReferenceConversionService;
import org.geocedg.common.importer.dxf.batch.DxfBatchComputation;
import org.geocedg.common.importer.dxf.batch.DxfBatchEntity;
import org.geocedg.common.importer.dxf.batch.DxfBatchOptions;
import org.geocedg.common.math.bspline.BSplineData;
import org.geocedg.common.math.bspline.BSplineFitMonitor;
import org.geocedg.common.math.bspline.BSplineFitResult;
import org.junit.jupiter.api.Test;

/**
 * GeoCeDG 1.2.4, DT-2: amendment A-DT2-1 of {@code dxf-spline-reference/v1} (option R, author
 * resolution of 2026-12-02). Flag 2 of group code 70 no longer decides admission alone: an entity
 * that sets it is admitted exactly when its own data are clamped and exactly closed, and flag 2
 * never changes the record. Cases V-1 to V-7 and the shared parts of V-8, V-9 and V-10 of the
 * Gate A dossier section 10, with authentic AutoCAD 2026 files and synthetic entities.
 */
final class GeoCeDG124Dt2PeriodicFlagTest {

	/** Data digest of the GeoCeDG-written C1 circle, published reader 1.2.3 (Gate A section 6). */
	private static final String C1_ORIGINAL_DATA_DIGEST =
			"5285b7741b79b7025c407d094454edf28866204794c045b9099d0b4a576945ac";
	/** Data digest of the X3 input as written (`70 = 9`), published reader 1.2.3. */
	private static final String X3_ORIGINAL_DATA_DIGEST =
			"ee77978d5214661d53d77f71bee96c189967d2cfca06706a09124c1e307dd14a";
	/** Data digest of the X1 corner-closed cubic, the container of the G file. */
	private static final String X1_ORIGINAL_DATA_DIGEST =
			"e3dfaf58b0097fd18505605c13624669e7fe1578e913f663d3b9927f6ddd103c";

	private static final String C1_FILE = "acad-2026/dt2-c1-circle9-flag13.acad2026-dxfout.dxf";
	private static final String X3_FILE = "acad-2026/dt2-x3-poly3-c1seam-flag9.acad2026-dxfout.dxf";
	private static final String G_FILE = "acad-2026/dt2-g-acad-created-closed.acad2026-dxfout.dxf";

	private static DxfImportReport read(byte[] bytes, String name) {
		return DxfSplineReader.read(bytes, name, DxfAffineTransform.IDENTITY,
				DxfFileProvenance.UNSPECIFIED_MODEL_UNIT, DxfImportLimits.DEFAULT);
	}

	private static DxfImportReport read(Spline... splines) {
		return read(DxfTestFiles.file(4, splines), "synthetic.dxf");
	}

	private static DxfSplineReference admitted(Spline spline) {
		DxfImportReport report = read(spline);
		assertNull(report.fileCause());
		assertEquals(List.of(), report.rejected(), "flags " + spline.flags);
		assertEquals(1, report.records().size());
		return report.records().get(0);
	}

	private static DxfCause rejected(Spline spline) {
		DxfImportReport report = read(spline);
		assertNull(report.fileCause());
		assertEquals(0, report.records().size(), "no geometry for a rejected entity");
		assertEquals(1, report.rejected().size());
		return report.rejected().get(0).cause();
	}

	/** Closed clamped cubic with a corner at the seam (the corner case of the dossier, X1). */
	private static Spline closedCubic(int flags) {
		return Spline.of(3, DxfTestFiles.values(0, 0, 0, 0, 1, 2, 2, 2, 2),
				DxfTestFiles.values(5, 7, 7, 5, 5), DxfTestFiles.values(0, 0, 2, 2, 0))
				.flags(flags).handle("CL");
	}

	/** Closed clamped rational quadratic: the 9-point unit circle of the C1 case. */
	private static Spline closedCircle(int flags) {
		String w = DxfTestFiles.W;
		return Spline.of(2, DxfTestFiles.values(0, 0, 0, 0.25, 0.25, 0.5, 0.5, 0.75, 0.75,
				1, 1, 1), DxfTestFiles.values(1, 1, 0, -1, -1, -1, 0, 1, 1),
				DxfTestFiles.values(0, 1, 1, 1, 0, -1, -1, -1, 0)).flags(flags)
				.weights("1.0", w, "1.0", w, "1.0", w, "1.0", w, "1.0").handle("CI");
	}

	private static void assertSameData(BSplineData expected, BSplineData actual) {
		assertEquals(expected.degree(), actual.degree());
		assertArrayEquals(expected.knots(), actual.knots());
		assertArrayEquals(expected.xs(), actual.xs());
		assertArrayEquals(expected.ys(), actual.ys());
		for (int i = 0; i < expected.controlPointCount(); i++) {
			assertEquals(Double.doubleToRawLongBits(expected.weight(i)),
					Double.doubleToRawLongBits(actual.weight(i)), "w " + i);
		}
	}

	private static void assertSameRecord(DxfSplineReference expected, DxfSplineReference actual) {
		assertEquals(expected.dataDigest(), actual.dataDigest());
		assertEquals(expected.sourceDigest(), actual.sourceDigest());
		assertEquals(expected.nature(), actual.nature());
		assertEquals(expected.rationalFlagSet(), actual.rationalFlagSet());
		assertEquals(expected.isExactlyClosed(), actual.isExactlyClosed());
		assertEquals(expected.domainStart(), actual.domainStart());
		assertEquals(expected.domainEnd(), actual.domainEnd());
		assertSameData(expected.sourceData(), actual.sourceData());
		assertSameData(expected.data(), actual.data());
	}

	private static String sha256(byte[] bytes) throws NoSuchAlgorithmException {
		return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
	}

	@Test
	void authenticFixturesAreTheArchivedBytesWithTheirCrlfLineEnds() throws Exception {
		assertEquals("2c832accffde61399d2ee8c1633f8c43e01b2b2d23ac4caecf0adea58ea656bd",
				sha256(DxfTestFiles.resource(C1_FILE)));
		assertEquals("141c9ef519b7f657b448c65df63209e6b742a5fd70293743ee72e35b38a6e02d",
				sha256(DxfTestFiles.resource(X3_FILE)));
		assertEquals("2c71af2d15f187e1ef0932c134b12b12e82fdf1dad67dfe0b3494fd5cacca155",
				sha256(DxfTestFiles.resource(G_FILE)));
		byte[] c1 = DxfTestFiles.resource(C1_FILE);
		int crlf = 0;
		int lf = 0;
		for (int i = 0; i < c1.length; i++) {
			if (c1[i] == '\n') {
				lf++;
				if (i > 0 && c1[i - 1] == '\r') {
					crlf++;
				}
			}
		}
		assertTrue(lf > 0);
		assertEquals(lf, crlf, "every line of the AutoCAD file ends with CRLF");
	}

	@Test
	void v1AutoCadSavedCircleWithFlag15IsAdmittedWithTheOriginalData() throws IOException {
		DxfImportReport report = read(DxfTestFiles.resource(C1_FILE), "C1.dxf");
		assertNull(report.fileCause());
		assertEquals(List.of(), report.rejected());
		assertEquals(1, report.records().size());
		DxfSplineReference c1 = report.records().get(0);
		assertEquals(C1_ORIGINAL_DATA_DIGEST, c1.dataDigest(),
				"AutoCAD kept knots, control points and weights bit for bit");
		assertEquals(DxfNature.RATIONAL, c1.nature());
		assertTrue(c1.rationalFlagSet());
		assertTrue(c1.isExactlyClosed());
		assertEquals(0.0, c1.domainStart());
		assertEquals(1.0, c1.domainEnd());
		assertTrue(c1.diagnostics().contains(DxfDiagnostic.TOLERANCES_IGNORED),
				"AutoCAD adds groups 42 and 43");
		assertFalse(c1.diagnostics().contains(DxfDiagnostic.CLOSED_FLAG_CONTRADICTED),
				"flag 1 is set and the data are closed");
		// The synthetic C1 circle with the GeoCeDG flag (13) and with AutoCAD's flag (15) is
		// the same record.
		assertSameRecord(admitted(closedCircle(13)), admitted(closedCircle(15)));
		assertEquals(C1_ORIGINAL_DATA_DIGEST, admitted(closedCircle(15)).dataDigest());
	}

	@Test
	void v2PolynomialAndAutoCadCreatedClosedSplinesAreAdmitted() throws IOException {
		DxfImportReport x3 = read(DxfTestFiles.resource(X3_FILE), "X3.dxf");
		assertEquals(List.of(), x3.rejected());
		assertEquals(1, x3.records().size());
		DxfSplineReference poly = x3.records().get(0);
		assertEquals(X3_ORIGINAL_DATA_DIGEST, poly.dataDigest(), "70: 9 -> 11, data unchanged");
		assertEquals(DxfNature.POLYNOMIAL, poly.nature());
		assertTrue(poly.isExactlyClosed());

		DxfImportReport g = read(DxfTestFiles.resource(G_FILE), "G.dxf");
		assertNull(g.fileCause());
		assertEquals(List.of(), g.rejected(), "G3 (1067) and G5 (3115) are no longer rejected");
		assertEquals(3, g.records().size());
		assertEquals(X1_ORIGINAL_DATA_DIGEST, g.records().get(0).dataDigest(),
				"the container's corner-closed cubic is unchanged");
		for (DxfSplineReference record : g.records()) {
			assertEquals(DxfNature.POLYNOMIAL, record.nature());
			assertTrue(record.isExactlyClosed());
			assertEquals(3, record.sourceData().degree());
		}
		DxfSplineReference g3 = g.records().get(1);
		DxfSplineReference g5 = g.records().get(2);
		assertTrue(g3.diagnostics().contains(DxfDiagnostic.FIT_POINTS_IGNORED),
				"G3 carries five fit points, recorded as ignored");
		assertArrayEquals(new double[] {0, 0, 0, 0, 4, 7, 11, 14, 14, 14, 14},
				g5.sourceData().knots(), "G5, periodic in AutoCAD's memory, is written clamped");
	}

	@Test
	void v3UnclampedPeriodicRepresentationsStayRejected() {
		// X15 as written: uniform knots, control points wrapped (P_4..P_6 = P_0..P_2), flag 2.
		Spline wrapped = Spline.of(3, DxfTestFiles.values(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10),
				DxfTestFiles.values(0, 4, 4, 0, 0, 4, 4), DxfTestFiles.values(0, 0, 3, 3, 0, 0, 3))
				.flags(11);
		assertEquals(DxfCause.PERIODIC_UNSUPPORTED, rejected(wrapped));
		// Unclamped with closed end points and flag 2: still no clamping.
		Spline closedUnclamped = Spline.of(3, DxfTestFiles.values(0, 1, 2, 3, 4, 5, 6, 7, 8),
				DxfTestFiles.values(0, 4, 4, 0, 0), DxfTestFiles.values(0, 0, 3, 3, 0)).flags(11);
		assertEquals(DxfCause.PERIODIC_UNSUPPORTED, rejected(closedUnclamped));
		// Clamped at the start only.
		Spline halfClamped = Spline.of(3, DxfTestFiles.values(0, 0, 0, 0, 1, 2, 3, 4, 4),
				DxfTestFiles.values(5, 7, 7, 5, 5), DxfTestFiles.values(0, 0, 2, 2, 0)).flags(11);
		assertEquals(DxfCause.PERIODIC_UNSUPPORTED, rejected(halfClamped));
	}

	@Test
	void v4UnclampedWithoutFlag2KeepsItsOwnCause() {
		Spline x16 = Spline.of(3, DxfTestFiles.values(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10),
				DxfTestFiles.values(0, 4, 4, 0, 0, 4, 4), DxfTestFiles.values(0, 0, 3, 3, 0, 0, 3))
				.flags(9);
		assertEquals(DxfCause.NOT_CLAMPED_UNSUPPORTED, rejected(x16));
		assertEquals(DxfCause.NOT_CLAMPED_UNSUPPORTED, rejected(x16.flags(8)));
	}

	@Test
	void v5Flag2NeverMakesAnOpenOrNearlyClosedCurveAdmissible() {
		// The existing case of PreG9BMaintADxf0ReaderTest: open cubic with flag 10.
		assertEquals(DxfCause.PERIODIC_UNSUPPORTED, rejected(DxfTestFiles.cubic().flags(10)));
		assertEquals(DxfCause.PERIODIC_UNSUPPORTED, rejected(DxfTestFiles.cubic().flags(11)));
		// X10: the corner-closed cubic with a gap of 1e-12 and flags 1 and 2.
		Spline gap = Spline.of(3, DxfTestFiles.values(0, 0, 0, 0, 1, 2, 2, 2, 2),
				new String[] {"5.0", "7.0", "7.0", "5.0", "5.000000000001"},
				DxfTestFiles.values(0, 0, 2, 2, 0)).flags(11);
		assertEquals(DxfCause.PERIODIC_UNSUPPORTED, rejected(gap));
		// One ulp is not closed: no tolerance.
		Spline ulp = Spline.of(3, DxfTestFiles.values(0, 0, 0, 0, 1, 2, 2, 2, 2),
				new String[] {"5.0", "7.0", "7.0", "5.0", Double.toString(Math.nextUp(5.0))},
				DxfTestFiles.values(0, 0, 2, 2, 0)).flags(11);
		assertEquals(DxfCause.PERIODIC_UNSUPPORTED, rejected(ulp));
		Spline ulpY = Spline.of(3, DxfTestFiles.values(0, 0, 0, 0, 1, 2, 2, 2, 2),
				DxfTestFiles.values(5, 7, 7, 5, 5),
				new String[] {"0.0", "0.0", "2.0", "2.0", Double.toString(Math.nextUp(0.0))})
				.flags(11);
		assertEquals(DxfCause.PERIODIC_UNSUPPORTED, rejected(ulpY));
		// Clamping is exact as well: one ulp in the last knots.
		Spline knotUlp = Spline.of(3, new String[] {"0.0", "0.0", "0.0", "0.0", "1.0", "2.0",
			"2.0", "2.0", Double.toString(Math.nextUp(2.0))}, DxfTestFiles.values(5, 7, 7, 5, 5),
				DxfTestFiles.values(0, 0, 2, 2, 0)).flags(11);
		assertEquals(DxfCause.PERIODIC_UNSUPPORTED, rejected(knotUlp));
		// Without flag 2 the same nearly clamped entity keeps its own cause.
		assertEquals(DxfCause.NOT_CLAMPED_UNSUPPORTED, rejected(knotUlp.flags(9)));
	}

	@Test
	void v6Flag2DoesNotChangeTheRecordOfClampedClosedData() {
		DxfSplineReference base = admitted(closedCubic(9));
		assertFalse(base.diagnostics().contains(DxfDiagnostic.CLOSED_FLAG_CONTRADICTED));
		for (int flags : new int[] {8, 10, 11, 1067, 3115, 9 | 16, 11 | 16 | 32}) {
			DxfSplineReference record = admitted(closedCubic(flags));
			assertSameRecord(base, record);
			Set<DxfDiagnostic> expected = EnumSet.noneOf(DxfDiagnostic.class);
			expected.addAll(base.diagnostics());
			if ((flags & 1) == 0) {
				expected.add(DxfDiagnostic.CLOSED_FLAG_CONTRADICTED);
			}
			assertEquals(expected, record.diagnostics(), "flags " + flags);
		}
		DxfSplineReference rational = admitted(closedCircle(13));
		for (int flags : new int[] {12, 14, 15}) {
			DxfSplineReference record = admitted(closedCircle(flags));
			assertSameRecord(rational, record);
			assertEquals((flags & 1) == 0,
					record.diagnostics().contains(DxfDiagnostic.CLOSED_FLAG_CONTRADICTED),
					"flags " + flags);
		}
		// A signed zero is equal under binary64 ==, the convention of the closure rule.
		Spline signedZero = Spline.of(3, DxfTestFiles.values(0, 0, 0, 0, 1, 2, 2, 2, 2),
				new String[] {"0.0", "2.0", "2.0", "0.0", "-0.0"},
				DxfTestFiles.values(0, 0, 2, 2, 0)).flags(11);
		assertTrue(admitted(signedZero).isExactlyClosed());
	}

	@Test
	void v7NoSeamRegularityIsRequired() {
		// X5: corner-closed cubic (no C1 seam) written with flags 1 and 2.
		DxfSplineReference corner = admitted(closedCubic(11));
		assertTrue(corner.isExactlyClosed());
		// Degree 1, closed square (X13), with flag 2.
		Spline square = Spline.of(1, DxfTestFiles.values(0, 0, 1, 2, 3, 4, 4),
				DxfTestFiles.values(0, 1, 1, 0, 0), DxfTestFiles.values(0, 0, 1, 1, 0)).flags(11);
		assertTrue(admitted(square).isExactlyClosed());
	}

	@Test
	void everyOtherPredicateStillAppliesToAnEntityWithFlag2() {
		// Predicate 2 is decided first; its structural conditions failing keeps its cause.
		Spline tooFew = Spline.of(3, DxfTestFiles.values(0, 0, 0, 0, 1, 1, 1), DxfTestFiles.values(
				0, 1, 0), DxfTestFiles.values(0, 1, 0)).flags(11);
		assertEquals(DxfCause.PERIODIC_UNSUPPORTED, rejected(tooFew));
		Spline counts = closedCubic(11);
		counts.knotCount = 8;
		assertEquals(DxfCause.PERIODIC_UNSUPPORTED, rejected(counts));
		Spline degree = Spline.of(8,
				DxfTestFiles.values(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1),
				DxfTestFiles.values(0, 1, 2, 3, 4, 5, 6, 7, 0),
				DxfTestFiles.values(0, 1, 0, 1, 0, 1, 0, 1, 0)).flags(11);
		assertEquals(DxfCause.PERIODIC_UNSUPPORTED, rejected(degree));
		// Clamped and closed: the later predicates decide with their own causes.
		Spline multiplicity = Spline.of(3, DxfTestFiles.values(0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2,
				2), DxfTestFiles.values(5, 7, 8, 7, 6, 5, 5, 5), DxfTestFiles.values(0, 0, 1, 2, 2,
				2, 1, 0)).flags(11);
		assertEquals(DxfCause.INTERIOR_MULTIPLICITY_UNSUPPORTED, rejected(multiplicity));
		Spline spatial = closedCubic(11);
		spatial.zs = DxfTestFiles.values(0, 0, 1, 0, 0);
		assertEquals(DxfCause.NONPLANAR_UNSUPPORTED, rejected(spatial));
		Spline nonUnit = closedCubic(11).weights("1", "2", "1", "1", "1");
		assertEquals(DxfCause.NON_UNIT_WEIGHTS_WITHOUT_RATIONAL_FLAG, rejected(nonUnit));
		Spline paper = closedCubic(11).extra(67, "1");
		assertEquals(DxfCause.PAPER_SPACE_UNSUPPORTED, rejected(paper));
		Spline malformed = Spline.of(3, DxfTestFiles.values(0, 0, 0, 0, 1, 2, 2, 2, 2),
				new String[] {"5.0", "7,0", "7.0", "5.0", "5.0"}, DxfTestFiles.values(0, 0, 2,
				2, 0)).flags(11);
		assertEquals(DxfCause.MALFORMED_REAL, rejected(malformed));
	}

	@Test
	void v8TheStoreOfAnAdmittedFlag2ReferenceRoundTripsLikeAnyClosedRecord() throws Exception {
		DxfSplineReference c1 = read(DxfTestFiles.resource(C1_FILE), "C1.dxf").records().get(0);
		DxfReferenceId id = DxfReferenceId.parse("0123456789abcdef0123456789abcdef");
		assertNotNull(id);
		DxfReferenceStoreSnapshot original = DxfReferenceStoreSnapshot.of(
				new ArrayList<>(List.of(DxfStoredReference.admitted(id, c1))));
		byte[] bytes = DxfReferenceStoreCodec.toBytes(original);
		DxfReferenceStoreSnapshot reopened = DxfReferenceStoreCodec.load(
				new ByteArrayInputStream(bytes), DxfReferenceStorePolicy.INITIAL,
				DxfImportLimits.DEFAULT);
		assertEquals(1, DxfReferenceStoreCodec.validate(new ByteArrayInputStream(bytes),
				DxfReferenceStorePolicy.INITIAL));
		assertArrayEquals(bytes, DxfReferenceStoreCodec.toBytes(reopened));
		assertSameRecord(c1, reopened.references().get(0).reference());
		String xml = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
		assertFalse(xml.contains("periodic"), "the store has no flag-2 field");
	}

	@Test
	void v9V10BatchConversionAndApproximationTreatFlag2DataLikeTheSameDataWithoutIt() {
		List<DxfStoredReference> withFlag = new ArrayList<>();
		List<DxfStoredReference> without = new ArrayList<>();
		int n = 0;
		for (int[] pair : new int[][] {{11, 9}, {15, 13}}) {
			Spline a = pair[0] == 11 ? closedCubic(pair[0]) : closedCircle(pair[0]);
			Spline b = pair[1] == 9 ? closedCubic(pair[1]) : closedCircle(pair[1]);
			DxfSplineReference ra = admitted(a);
			DxfSplineReference rb = admitted(b);
			assertEquals(DxfConversionOffer.of(rb), DxfConversionOffer.of(ra));
			BSplineFitResult fa = DxfReferenceConversionService.compute(ra, 3, 1e-3, 128,
					BSplineFitMonitor.NONE);
			BSplineFitResult fb = DxfReferenceConversionService.compute(rb, 3, 1e-3, 128,
					BSplineFitMonitor.NONE);
			assertEquals(fb.outcome(), fa.outcome());
			if (fb.isSuccess()) {
				assertSameData(fb.approximation(), fa.approximation());
			}
			withFlag.add(DxfStoredReference.admitted(storeId(++n), ra));
			without.add(DxfStoredReference.admitted(storeId(++n), rb));
		}
		assertEquals(DxfConversionOffer.CONVERT, DxfConversionOffer.of(withFlag.get(0)
				.reference()), "polynomial closed cubic: exact conversion offered");
		for (boolean approximation : new boolean[] {false, true}) {
			DxfBatchOptions options = DxfBatchOptions.defaults().withMode(
					DxfBatchOptions.Mode.REFERENCES_AND_CONSTRUCTIONS)
					.withApproximation(approximation);
			DxfBatchComputation a = DxfBatchComputation.compute(withFlag, options,
					BSplineFitMonitor.NONE);
			DxfBatchComputation b = DxfBatchComputation.compute(without, options,
					BSplineFitMonitor.NONE);
			assertEquals(b.objectCount(), a.objectCount());
			for (int i = 0; i < a.entities().size(); i++) {
				DxfBatchEntity ea = a.entities().get(i);
				DxfBatchEntity eb = b.entities().get(i);
				assertNotNull(ea.outcome());
				assertEquals(eb.outcome(), ea.outcome(), "entity " + i);
				if (eb.data() != null) {
					assertSameData(eb.data(), ea.data());
				}
			}
		}
	}

	private static DxfReferenceId storeId(int n) {
		DxfReferenceId id = DxfReferenceId.parse(String.format(java.util.Locale.ROOT,
				"%032x", n + 0xd2));
		assertNotNull(id);
		return id;
	}
}
