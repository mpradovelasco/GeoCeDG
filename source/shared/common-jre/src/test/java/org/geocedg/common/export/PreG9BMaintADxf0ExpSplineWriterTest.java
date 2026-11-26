/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.id;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.read;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.reimport;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.source;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.stored;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.COLOR;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.entities;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.handseed;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.layerTable;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.preflight;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.geocedg.common.export.DxfReferenceExportDiagnostic.FieldKind;
import org.geocedg.common.export.DxfReferenceExportItem.Disposition;
import org.geocedg.common.export.DxfReferenceExportItem.ExclusionReason;
import org.geocedg.common.export.DxfReferenceExportItem.NotWritableReason;
import org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.Source;
import org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.Store;
import org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.Pairs;
import org.geocedg.common.importer.dxf.DxfNature;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geocedg.common.math.bspline.BSplineData;
import org.geocedg.common.math.bspline.BSplineWeightMode;
import org.geogebra.common.AppCommonFactory;
import org.geogebra.common.BaseUnitTest;
import org.geogebra.common.jre.headless.AppCommon;
import org.geogebra.common.kernel.geos.GeoElement;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP, {@code cedg-reference-export/v1} sections 4 and 5: the golden
 * {@code SPLINE} pairs (RX-2), their re-import with the GeoCeDG reader (RX-3), extreme values
 * and the write round-trip check (RX-4), handles, layer and comment (RX-13), the token rule
 * {@code EXPONENT_NOT_PORTABLE} (RX-19) and the rational reference written as rational (SEP-6).
 * Records are read from hand-written source files by the approved reader.
 */
class PreG9BMaintADxf0ExpSplineWriterTest extends BaseUnitTest {

	private final GeometryExportService service = new GeometryExportService();

	@Override
	public AppCommon createAppCommon() {
		return AppCommonFactory.create(new AppConfigGeoCeDG(true));
	}

	private GeometryExportPreflight referencesOnly(Store store) {
		return preflight(service, Collections.emptyList(), GeometryExportContext.UNSPECIFIED,
				store, getConstruction(), Collections.emptyMap());
	}

	private String exportOne(Source source) {
		DxfSplineReference record = read(source);
		GeometryExportPreflight preflight = referencesOnly(new Store().set(stored(1, record)));
		assertTrue(preflight.isWritable(), source.handle);
		return service.encode(preflight).getDxfText();
	}

	private static void assertSameData(BSplineData expected, BSplineData actual) {
		assertEquals(expected.degree(), actual.degree());
		assertEquals(expected.knotCount(), actual.knotCount());
		assertEquals(expected.controlPointCount(), actual.controlPointCount());
		for (int i = 0; i < expected.knotCount(); i++) {
			assertTrue(expected.knot(i) == actual.knot(i), "knot " + i);
		}
		for (int i = 0; i < expected.controlPointCount(); i++) {
			assertTrue(expected.x(i) == actual.x(i), "x " + i);
			assertTrue(expected.y(i) == actual.y(i), "y " + i);
			assertTrue(expected.weight(i) == actual.weight(i), "w " + i);
		}
	}

	// ---------------------------------------------------------------- RX-2, SEP-6

	@Test
	void rx2RationalQuarterHasTheExactGroupOrderOfSection4() {
		String text = exportOne(PreG9BMaintADxf0ExpFixtures.quarter());
		List<Pairs> splines = entities(text, "SPLINE");
		assertEquals(1, splines.size());
		Pairs spline = splines.get(0);
		List<Integer> expected = new ArrayList<>(Arrays.asList(0, 5, 100, 8, 420, 999, 100,
				210, 220, 230, 70, 71, 72, 73, 74, 40, 40, 40, 40, 40, 40));
		for (int i = 0; i < 3; i++) {
			expected.addAll(Arrays.asList(10, 20, 30, 41));
		}
		assertEquals(expected, spline.codes);
		assertEquals(Arrays.asList("SPLINE", "100", "AcDbEntity", "GEOCEDG_REF",
				Integer.toString(COLOR), "GeoCeDG imported reference " + id(1).hex()
						+ " (dxf-spline-reference/v1); not CeDG construction geometry",
				"AcDbSpline", "0.0", "0.0", "1.0", "12", "2", "6", "3", "0"),
				spline.values.subList(0, 15));
		assertEquals(Arrays.asList("0.0", "0.0", "0.0", "1.0", "1.0", "1.0"), spline.all(40));
		assertEquals(Arrays.asList("1.0", Double.toString(PreG9BMaintADxf0ExpFixtures.W),
				"1.0"), spline.all(41));
		assertEquals(Arrays.asList("0.0", "0.0", "0.0"), spline.all(30));
		// SEP-6: a rational reference is a rational SPLINE, never a polyline
		assertTrue(entities(text, "LWPOLYLINE").isEmpty());
		assertNull(spline.first(42));
		assertNull(spline.first(43));
		assertNull(spline.first(11));
	}

	@Test
	void rx2FlagsByNatureClosureAndDegree() {
		final Map<String, Integer> flags = new LinkedHashMap<>();
		Map<String, Source> sources = new LinkedHashMap<>();
		sources.put("polynomial", PreG9BMaintADxf0ExpFixtures.polynomialCubic());
		sources.put("explicitUnit", PreG9BMaintADxf0ExpFixtures.polynomialExplicitUnit());
		sources.put("equalWeights", PreG9BMaintADxf0ExpFixtures.rationalEqualWeights());
		sources.put("quarter", PreG9BMaintADxf0ExpFixtures.quarter());
		sources.put("half", PreG9BMaintADxf0ExpFixtures.half());
		sources.put("full", PreG9BMaintADxf0ExpFixtures.fullCircle());
		sources.put("ratio", PreG9BMaintADxf0ExpFixtures.ratioMillion());
		for (int degree = 1; degree <= 7; degree++) {
			sources.put("degree" + degree, PreG9BMaintADxf0ExpFixtures.degree(degree));
		}
		for (Map.Entry<String, Source> entry : sources.entrySet()) {
			Pairs spline = entities(exportOne(entry.getValue()), "SPLINE").get(0);
			int flag = Integer.parseInt(spline.first(70));
			flags.put(entry.getKey(), flag);
			assertEquals(0, flag & 2, "never periodic");
			assertEquals(0, flag & 16, "never linear flag");
			assertEquals("0", spline.first(74), "no fit points");
			assertTrue(spline.all(11).isEmpty());
			int knots = Integer.parseInt(spline.first(72));
			int points = Integer.parseInt(spline.first(73));
			int degree = Integer.parseInt(spline.first(71));
			assertEquals(points + degree + 1, knots);
			assertEquals(knots, spline.all(40).size());
			assertEquals(points, spline.all(10).size());
			assertEquals((flag & 4) != 0 ? points : 0, spline.all(41).size());
		}
		assertEquals(8, flags.get("polynomial"));
		assertEquals(8, flags.get("explicitUnit"), "unit weights are not written (RX-D3)");
		assertEquals(12, flags.get("equalWeights"));
		assertEquals(12, flags.get("quarter"));
		assertEquals(12, flags.get("half"));
		assertEquals(13, flags.get("full"), "exact closure: flag 1");
		assertEquals(12, flags.get("ratio"));
		for (int degree = 1; degree <= 7; degree++) {
			assertEquals(9, flags.get("degree" + degree), "closed polynomial degree " + degree);
		}
	}

	// ---------------------------------------------------------------- RX-3

	@Test
	void rx3ReimportGivesTheExportedDataNatureAndWeightPresence() {
		List<Source> sources = new ArrayList<>(Arrays.asList(
				PreG9BMaintADxf0ExpFixtures.polynomialCubic(),
				PreG9BMaintADxf0ExpFixtures.polynomialExplicitUnit(),
				PreG9BMaintADxf0ExpFixtures.rationalEqualWeights(),
				PreG9BMaintADxf0ExpFixtures.quarter(), PreG9BMaintADxf0ExpFixtures.half(),
				PreG9BMaintADxf0ExpFixtures.fullCircle(),
				PreG9BMaintADxf0ExpFixtures.ratioMillion()));
		for (int degree = 1; degree <= 7; degree++) {
			sources.add(PreG9BMaintADxf0ExpFixtures.degree(degree));
		}
		List<DxfStoredReference> stored = new ArrayList<>();
		for (int i = 0; i < sources.size(); i++) {
			stored.add(stored(i, read(sources.get(i))));
		}
		GeometryExportPreflight preflight = referencesOnly(
				new Store().set(stored.toArray(new DxfStoredReference[0])));
		String text = service.encode(preflight).getDxfText();
		List<DxfSplineReference> reread = reimport(text);
		assertEquals(stored.size(), reread.size());
		for (int i = 0; i < stored.size(); i++) {
			DxfSplineReference original = stored.get(i).reference();
			DxfSplineReference again = reread.get(i);
			assertSameData(original.data(), again.sourceData());
			assertEquals(original.nature(), again.nature());
			boolean written = original.nature() != DxfNature.POLYNOMIAL;
			assertEquals(written ? BSplineWeightMode.EXPLICIT : BSplineWeightMode.IMPLICIT_UNIT,
					again.weightProvenance(), "explicit weights iff written");
			assertEquals(original.isExactlyClosed(), again.isExactlyClosed());
			assertEquals(0.0, again.planeZ());
		}
	}

	@Test
	void rx3TransformedDataAreWrittenNotTheSourceData() {
		DxfSplineReference record = read(PreG9BMaintADxf0ExpFixtures.quarter(), "t.dxf",
				org.geocedg.common.importer.dxf.DxfAffineTransform.of(2, 0, 0, 2, 10, -5));
		String text = service.encode(referencesOnly(new Store().set(stored(1, record))))
				.getDxfText();
		DxfSplineReference again = reimport(text).get(0);
		assertSameData(record.data(), again.sourceData());
		assertEquals(10 + 2.0, again.sourceData().x(0));
	}

	// ---------------------------------------------------------------- RX-4

	@Test
	void rx4ExtremeTwoDigitExponentsSeventeenDigitsAndSignedZeroRoundTrip() {
		double seventeen = 0.1 + 0.2;
		double[] xs = {-0.0, 1.0E-99, -1.0E-99, Math.nextDown(1.0E100),
			-Math.nextDown(1.0E100), seventeen};
		double[] ys = {0.0, 2.2250738585072014E-99, 123456789.12345678, -0.0,
			Math.nextUp(1.0), 1.7976931348623157E99};
		double[] knots = {0, 0, 0.1, 0.30000000000000004, 0.7, 1.0E-50 + 0.9, 1, 1};
		Source source = source(1, knots, xs, ys).handle("ADV");
		DxfSplineReference record = read(source);
		GeometryExportPreflight preflight = referencesOnly(new Store().set(stored(1, record)));
		assertTrue(preflight.isWritable());
		String text = service.encode(preflight).getDxfText();
		Pairs spline = entities(text, "SPLINE").get(0);
		for (String token : spline.all(10)) {
			assertFalse(token.startsWith("-0.0") && Double.parseDouble(token) == 0,
					"-0.0 is written 0.0");
		}
		assertEquals("0.0", spline.all(10).get(0));
		assertEquals("0.0", spline.all(20).get(3));
		assertEquals("0.30000000000000004", spline.all(10).get(5));
		assertEquals("9.999999999999998E99", spline.all(10).get(3));
		assertEquals("1.0E-99", spline.all(10).get(1));
		assertSameData(record.data(), reimport(text).get(0).sourceData());
	}

	@Test
	void rx4InjectedMismatchIsNotWritableAndTheEncodeCheckRejectsIt() {
		DxfSplineReference record = read(PreG9BMaintADxf0ExpFixtures.quarter());
		Store store = new Store().set(stored(1, record));
		GeometryExportService faulty = new GeometryExportService(
				new GeoElementGeometryExportAdapter(), new G9X1GeometryExportAdapter(),
				new DxfExporter(value -> value == PreG9BMaintADxf0ExpFixtures.W
						? Double.toString(Math.nextUp(value)) : DxfExporter.formatReal(value)));
		GeometryExportPreflight preflight = preflight(faulty, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, store, getConstruction(),
				Collections.emptyMap());
		DxfReferenceExportItem item = preflight.getReferences().getItems().get(0);
		assertEquals(Disposition.NOT_WRITABLE, item.getDisposition());
		assertEquals(NotWritableReason.WRITE_ROUND_TRIP_FAILED, item.getNotWritableReason());
		assertEquals(FieldKind.WEIGHT, item.getOffendingValues().get(0).getFieldKind());
		assertEquals(1, item.getOffendingValues().get(0).getIndex());
		assertFalse(preflight.isWritable());
		assertEquals(DxfReferencePopulation.Situation.REJECTED,
				preflight.getReferences().getSituation());
		assertThrows(IllegalStateException.class, () -> faulty.encode(preflight));

		// the check of the produced text, independent of the preflight decision
		boolean[] corrupt = {false};
		GeometryExportService late = new GeometryExportService(
				new GeoElementGeometryExportAdapter(), new G9X1GeometryExportAdapter(),
				new DxfExporter(value -> corrupt[0] && value == PreG9BMaintADxf0ExpFixtures.W
						? Double.toString(Math.nextDown(value)) : DxfExporter.formatReal(value)));
		GeometryExportPreflight admitted = preflight(late, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, store, getConstruction(),
				Collections.emptyMap());
		assertTrue(admitted.isWritable());
		corrupt[0] = true;
		IllegalStateException failure = assertThrows(IllegalStateException.class,
				() -> late.encode(admitted));
		assertTrue(failure.getMessage().contains("WRITE_ROUND_TRIP_FAILED"),
				failure.getMessage());
	}

	// ---------------------------------------------------------------- RX-13

	@Test
	void rx13HandlesLayerCommentAndAsciiWithNonAsciiProvenance() {
		GeoElement segment = add("s=Segment((0,0),(1,1))");
		GeoElement circle = add("c=Circle((0,0),2)");
		List<GeoElement> sources = Arrays.asList(segment, circle);
		String off = service.encode(preflight(service, sources,
				GeometryExportContext.UNSPECIFIED, null, getConstruction(), null)).getDxfText();
		DxfSplineReference nonAscii = read(PreG9BMaintADxf0ExpFixtures.quarter()
				.layer("Capa-ñé").handle("Aé"), "plán.dxf",
				org.geocedg.common.importer.dxf.DxfAffineTransform.IDENTITY);
		Store store = new Store().set(stored(1, nonAscii),
				stored(2, read(PreG9BMaintADxf0ExpFixtures.polynomialCubic())));
		DxfEncodingResult on = service.encode(preflight(service, sources,
				GeometryExportContext.UNSPECIFIED, store, getConstruction(),
				Collections.emptyMap()));
		String text = on.getDxfText();
		for (int i = 0; i < text.length(); i++) {
			assertTrue(text.charAt(i) < 0x80, "pure ASCII DXF");
		}
		// construction entities: same handles and same records as with the option off
		assertEquals(entities(off, "LINE").get(0).values, entities(text, "LINE").get(0).values);
		assertEquals(entities(off, "CIRCLE").get(0).values,
				entities(text, "CIRCLE").get(0).values);
		assertEquals("100", entities(text, "LINE").get(0).first(5));
		assertEquals("101", entities(text, "CIRCLE").get(0).first(5));
		List<Pairs> splines = entities(text, "SPLINE");
		assertEquals("102", splines.get(0).first(5));
		assertEquals("103", splines.get(1).first(5));
		assertEquals("102", handseed(off));
		assertEquals("104", handseed(text));
		assertEquals("102", on.getReferenceEncoding(id(1).hex()).getHandle());
		assertEquals("SPLINE", on.getReferenceEncoding(id(2).hex()).getEntityType());
		assertEquals(2, on.getEncodedEntities().size());
		assertFalse(layerTable(off).contains("GEOCEDG_REF"));
		assertEquals("GEOCEDG_REF", layerTable(text).get(layerTable(text).size() - 1));
		assertTrue(splines.get(0).first(999).contains(id(1).hex()));
		assertFalse(text.contains("Capa"));
		// the entity text after the references is unchanged: OBJECTS identical
		assertEquals(off.substring(off.indexOf("OBJECTS")), text.substring(
				text.indexOf("OBJECTS")));
	}

	@Test
	void rx13NoReferenceLayerWhenEveryReferenceIsExcluded() {
		GeoElement segment = add("s=Segment((0,0),(1,1))");
		DxfReferenceId excluded = id(1);
		Store store = new Store().set(stored(1, read(PreG9BMaintADxf0ExpFixtures.quarter())));
		Map<DxfReferenceId, Boolean> choices = new LinkedHashMap<>();
		choices.put(excluded, false);
		GeometryExportPreflight preflight = preflight(service, Arrays.asList(segment),
				GeometryExportContext.UNSPECIFIED, store, getConstruction(), choices);
		assertTrue(preflight.isWritable());
		assertEquals(DxfReferencePopulation.Situation.EXCLUDED_DOCUMENTED,
				preflight.getReferences().getSituation());
		assertTrue(preflight.isSidecarRequired(), "situation B: sidecar mandatory");
		String text = service.encode(preflight).getDxfText();
		String off = service.encode(preflight(service, Arrays.asList(segment),
				GeometryExportContext.UNSPECIFIED, null, getConstruction(), null)).getDxfText();
		assertEquals(off, text, "nothing written: the approved bytes");
		assertFalse(layerTable(text).contains("GEOCEDG_REF"));
	}

	// ---------------------------------------------------------------- RX-19

	private void assertNotPortable(Source source, FieldKind kind, int index, String token) {
		DxfSplineReference record = read(source);
		GeoElement segment = add("s=Segment((0,0),(1,1))");
		Store store = new Store().set(stored(1, record));
		GeometryExportPreflight preflight = preflight(service, Arrays.asList(segment),
				GeometryExportContext.UNSPECIFIED, store, getConstruction(),
				Collections.emptyMap());
		DxfReferenceExportItem item = preflight.getReferences().getItems().get(0);
		assertEquals(Disposition.NOT_WRITABLE, item.getDisposition(), token);
		assertEquals(NotWritableReason.EXPONENT_NOT_PORTABLE, item.getNotWritableReason());
		DxfReferenceExportDiagnostic.Value first = item.getOffendingValues().get(0);
		assertEquals(kind, first.getFieldKind(), token);
		assertEquals(index, first.getIndex(), token);
		assertEquals(token, first.getToken());
		assertTrue(first.getValue() == Double.parseDouble(token));
		assertFalse(preflight.isWritable(), "situation C");
		assertEquals(DxfReferencePopulation.Situation.REJECTED,
				preflight.getReferences().getSituation());
		assertThrows(IllegalStateException.class, () -> service.encode(preflight));
		// after the user excludes it the export completes (situation B) and keeps the value
		Map<DxfReferenceId, Boolean> choices = new LinkedHashMap<>();
		choices.put(id(1), false);
		GeometryExportPreflight excluded = preflight(service, Arrays.asList(segment),
				GeometryExportContext.UNSPECIFIED, store, getConstruction(), choices);
		assertTrue(excluded.isWritable());
		DxfReferenceExportItem kept = excluded.getReferences().getItems().get(0);
		assertEquals(ExclusionReason.USER_EXCLUDED, kept.getExclusionReason());
		assertEquals(token, kept.getOffendingValues().get(0).getToken());
		String text = service.encode(excluded).getDxfText();
		assertTrue(entities(text, "SPLINE").isEmpty());
		assertTrue(entities(text, "LWPOLYLINE").isEmpty(), "never a polyline");
		assertFalse(text.contains(token));
		segment.remove();
	}

	@Test
	void rx19ThreeDigitExponentsInCoordinatesAreNotWritable() {
		double[] knots = {0, 0, 1, 1};
		String[] values = {"4.9E-324", "1.0E-100", "-1.0E-150", "9.999999999999998E-100",
			"1.0E100", "-1.0E200", "1.7976931348623157E308"};
		for (String token : values) {
			double value = Double.parseDouble(token);
			assertEquals(token, Double.toString(value));
			assertNotPortable(source(1, knots, new double[] {value, 1}, new double[] {0, 1}),
					FieldKind.CONTROL_POINT_X, 0, token);
			assertNotPortable(source(1, knots, new double[] {0, 1}, new double[] {1, value}),
					FieldKind.CONTROL_POINT_Y, 1, token);
		}
	}

	@Test
	void rx19ThreeDigitExponentsInKnotsAndWeightsAreNotWritable() {
		assertNotPortable(source(2, new double[] {0, 0, 0, 1.0E-150, 1, 1, 1},
				new double[] {0, 1, 2, 3}, new double[] {0, 1, 0, 1}), FieldKind.KNOT, 3,
				"1.0E-150");
		assertNotPortable(source(2, new double[] {0, 0, 0, 1.0E200, 1.0E200, 1.0E200},
				new double[] {0, 1, 2}, new double[] {0, 1, 0}), FieldKind.KNOT, 3, "1.0E200");
		assertNotPortable(source(2, new double[] {0, 0, 0, 1, 1, 1}, new double[] {0, 1, 2},
				new double[] {0, 1, 0}).weights("1.0E-150", "1.0E-150", "1.0E-150"),
				FieldKind.WEIGHT, 0, "1.0E-150");
		assertNotPortable(source(2, new double[] {0, 0, 0, 1, 1, 1}, new double[] {0, 1, 2},
				new double[] {0, 1, 0}).weights("1.0E200", "1.0E200", "1.0E200"),
				FieldKind.WEIGHT, 0, "1.0E200");
	}

	@Test
	void rx19BoundaryValuesAreWrittenNormally() {
		double[] boundary = {1.0E-99, Math.nextDown(1.0E100), -1.0E-99, -Math.nextDown(1.0E100)};
		DxfSplineReference record = read(source(1, new double[] {0, 0, 1, 2, 3, 3}, boundary,
				new double[] {boundary[1], boundary[0], boundary[3], boundary[2]}));
		GeometryExportPreflight preflight = referencesOnly(new Store().set(stored(1, record)));
		assertTrue(preflight.isWritable());
		Pairs spline = entities(service.encode(preflight).getDxfText(), "SPLINE").get(0);
		assertEquals(Arrays.asList("1.0E-99", "9.999999999999998E99", "-1.0E-99",
				"-9.999999999999998E99"), spline.all(10));
		assertFalse(DxfReferenceSplineWriter.hasThreeDigitExponent("9.999999999999998E99"));
		assertTrue(DxfReferenceSplineWriter.hasThreeDigitExponent("1.0E100"));
		assertTrue(DxfReferenceSplineWriter.hasThreeDigitExponent("4.9E-324"));
		assertFalse(DxfReferenceSplineWriter.hasThreeDigitExponent("123.5"));
	}

	@Test
	void writtenItemCarriesTheFidelityClassAndNeverEntersTheModel() {
		GeometryExportPreflight preflight = referencesOnly(new Store().set(
				stored(1, read(PreG9BMaintADxf0ExpFixtures.half()))));
		assertEquals("REFERENCE_DEFINITION", DxfReferenceExportItem.FIDELITY);
		assertTrue(preflight.getModel().getEntities().isEmpty());
		assertTrue(preflight.getModel().getOutcomes().isEmpty());
		assertEquals(0, preflight.getExactCount());
		DxfEncodingResult encoding = service.encode(preflight);
		assertTrue(encoding.getEncodedEntities().isEmpty());
		assertNotNull(encoding.getReferenceEncoding(id(1).hex()));
		assertTrue(encoding.getDxfText().contains("fidelity sidecar required"));
	}
}
