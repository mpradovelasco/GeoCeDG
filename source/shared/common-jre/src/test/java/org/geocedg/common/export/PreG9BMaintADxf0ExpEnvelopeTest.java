/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.read;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.source;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.stored;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.tokens;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.entities;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.preflight;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.geocedg.common.export.DxfReferenceAutoCadEnvelope.Condition;
import org.geocedg.common.export.DxfReferenceExportDiagnostic.Code;
import org.geocedg.common.export.DxfReferenceExportDiagnostic.FieldKind;
import org.geocedg.common.export.DxfReferenceExportItem.Disposition;
import org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.Source;
import org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.Store;
import org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.Pairs;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geogebra.common.AppCommonFactory;
import org.geogebra.common.BaseUnitTest;
import org.geogebra.common.jre.headless.AppCommon;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP, RX-20 ({@code cedg-reference-export/v1} section 12.4, amendment
 * RX-A1): the experimental AutoCAD 2026 envelope (weights at least {@code 1.0E-8}, coordinates
 * at most {@code 1.0E70}, knot spans at least {@code 1.0E-8}) gives a non-blocking warning
 * {@code AUTOCAD_ENVELOPE_EXCEEDED}; the reference is written unchanged, its disposition and the
 * situation of the operation do not change, boundary values give no warning, and a non-portable
 * value keeps {@code NOT_WRITABLE} / {@code EXPONENT_NOT_PORTABLE} (RX-D19).
 */
class PreG9BMaintADxf0ExpEnvelopeTest extends BaseUnitTest {

	private static final double BELOW_WEIGHT = Math.nextDown(1.0E-8);
	private static final double ABOVE_COORDINATE = Math.nextUp(1.0E70);
	private final GeometryExportService service = new GeometryExportService();

	@Override
	public AppCommon createAppCommon() {
		return AppCommonFactory.create(new AppConfigGeoCeDG(true));
	}

	private static Source weights(double weight) {
		String token = Double.toString(weight);
		return source(2, new double[] {0, 0, 0, 1, 1, 1}, new double[] {1, 1, 0},
				new double[] {0, 1, 1}).weights(token, token, token);
	}

	private static Source coordinate(double x) {
		return source(1, new double[] {0, 0, 1, 1}, new double[] {x, 0},
				new double[] {0, 1});
	}

	private static Source span(double width) {
		return source(1, new double[] {0, 0, width, 1, 1}, new double[] {0, 1, 2},
				new double[] {0, 1, 0});
	}

	private static List<Condition> conditions(DxfSplineReference record) {
		List<Condition> conditions = new ArrayList<>();
		for (DxfReferenceAutoCadEnvelope.Violation violation
				: DxfReferenceAutoCadEnvelope.check(record.data())) {
			conditions.add(violation.getCondition());
		}
		return conditions;
	}

	@Test
	void rx20BoundaryValuesAreInsideAndTheirNeighboursOutside() {
		assertEquals("9.999999999999999E-9", Double.toString(BELOW_WEIGHT));
		assertEquals("1.0000000000000002E70", Double.toString(ABOVE_COORDINATE));
		assertEquals(Collections.emptyList(), conditions(read(weights(1.0E-8))));
		assertEquals(Collections.singletonList(Condition.WEIGHT_BELOW_ENVELOPE),
				conditions(read(weights(BELOW_WEIGHT))));
		for (double sign : new double[] {1, -1}) {
			assertEquals(Collections.emptyList(), conditions(read(coordinate(sign * 1.0E70))));
			assertEquals(Collections.singletonList(Condition.COORDINATE_ABOVE_ENVELOPE),
					conditions(read(coordinate(sign * ABOVE_COORDINATE))));
		}
		assertEquals(Collections.emptyList(), conditions(read(span(1.0E-8))));
		assertEquals(Collections.singletonList(Condition.KNOT_SPAN_BELOW_ENVELOPE),
				conditions(read(span(BELOW_WEIGHT))));
		// polynomial references have unit weights; equal knots form no span
		assertEquals(Collections.emptyList(),
				conditions(read(PreG9BMaintADxf0ExpFixtures.polynomialCubic())));
		assertEquals(Collections.emptyList(),
				conditions(read(PreG9BMaintADxf0ExpFixtures.half())));
	}

	@Test
	void rx20SeveralConditionsAreNamedWithTheirFirstOffendingDatum() {
		Source all = source(2, new double[] {0, 0, 0, 1.0E-9, 1, 1, 1},
				new double[] {0, 1.0E71, 2, 3}, new double[] {0, 1, -2.0E72, 1})
				.weights("1.0E-9", "2.0E-9", "1.0E-9", "1.0E-9");
		List<DxfReferenceAutoCadEnvelope.Violation> violations =
				DxfReferenceAutoCadEnvelope.check(read(all).data());
		assertEquals(3, violations.size());
		assertEquals(Condition.WEIGHT_BELOW_ENVELOPE, violations.get(0).getCondition());
		assertEquals(FieldKind.WEIGHT, violations.get(0).getFieldKind());
		assertEquals(0, violations.get(0).getIndex());
		assertEquals(Condition.COORDINATE_ABOVE_ENVELOPE, violations.get(1).getCondition());
		assertEquals(FieldKind.CONTROL_POINT_X, violations.get(1).getFieldKind());
		assertEquals(1, violations.get(1).getIndex());
		assertTrue(violations.get(1).getValue() == 1.0E71);
		assertEquals(Condition.KNOT_SPAN_BELOW_ENVELOPE, violations.get(2).getCondition());
		assertEquals(2, violations.get(2).getIndex());
		assertTrue(violations.get(2).getValue() == 1.0E-9);
	}

	@Test
	void rx20OutsideReferencesAreWrittenUnchangedWithANonBlockingWarning() {
		Source outside = source(1, new double[] {0, 0, 1.0E-9, 1, 1},
				new double[] {0, 3.0E70, 2}, new double[] {0, 1, -0.0});
		DxfSplineReference record = read(outside);
		DxfSplineReference inside = read(PreG9BMaintADxf0ExpFixtures.quarter());
		GeometryExportPreflight preflight = preflight(service, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, new Store().set(stored(1, record),
						stored(2, inside)), getConstruction(), Collections.emptyMap());
		assertTrue(preflight.isWritable(), "never blocks");
		assertEquals(DxfReferencePopulation.Situation.WRITTEN,
				preflight.getReferences().getSituation());
		DxfReferenceExportItem item = preflight.getReferences().getItems().get(0);
		assertEquals(Disposition.WRITTEN, item.getDisposition());
		assertTrue(item.getResolution().isIncluded(), "default inclusion unchanged");
		assertTrue(item.isOutsideAutoCadEnvelope());
		assertFalse(preflight.getReferences().getItems().get(1).isOutsideAutoCadEnvelope());
		int warnings = 0;
		for (DxfReferenceExportDiagnostic diagnostic : preflight.getReferences()
				.getDiagnostics()) {
			if (diagnostic.getCode() == Code.AUTOCAD_ENVELOPE_EXCEEDED) {
				warnings++;
				assertEquals(item.getReferenceId(), diagnostic.getReferenceId());
				assertEquals(DxfReferenceAutoCadEnvelope.WARNING, diagnostic.getMessage());
				assertEquals(2, diagnostic.getEnvelopeViolations().size());
			}
		}
		assertEquals(1, warnings);
		assertTrue(DxfReferenceAutoCadEnvelope.WARNING.contains(
				"AutoCAD may reject this spline or the whole drawing, stop responding while "
						+ "opening it, or significantly change its geometry"));
		String text = service.encode(preflight).getDxfText();
		Pairs written = entities(text, "SPLINE").get(0);
		assertEquals(Arrays.asList(tokens(0, 0, 1.0E-9, 1, 1)), written.all(40));
		assertEquals(Arrays.asList("0.0", "3.0E70", "2.0"), written.all(10));
		assertEquals(Arrays.asList("0.0", "1.0", "0.0"), written.all(20));
		assertFalse(text.contains("AUTOCAD_ENVELOPE"), "the DXF itself is unchanged");
		PreG9BMaintADxf0ExpTestSupport.Pairs again = entities(service.encode(preflight(service,
				Collections.emptyList(), GeometryExportContext.UNSPECIFIED,
				new Store().set(stored(1, record)), getConstruction(), Collections.emptyMap()))
				.getDxfText(), "SPLINE").get(0);
		assertEquals(written.values, again.values);
	}

	@Test
	void rx20RelativeClosureConditionC1() {
		double[] knots = {0, 0, 0, 1, 1, 1};
		// end-point distance exactly 1.0E-8: inside; one ulp below: outside; equal: closed
		Source boundary = source(2, knots, new double[] {0, 1, 1.0E-8},
				new double[] {0, 1, 0});
		Source below = source(2, knots, new double[] {0, 1, Math.nextDown(1.0E-8)},
				new double[] {0, 1, 0});
		Source diagonal = source(2, knots, new double[] {5, 6, 5 + 6.0E-9},
				new double[] {5, 6, 5 + 6.0E-9});
		Source closed = source(2, knots, new double[] {0, 1, 0}, new double[] {0, 1, 0});
		assertEquals(Collections.emptyList(), conditions(read(boundary)));
		assertEquals(Collections.singletonList(Condition.CLOSURE_GAP_BELOW_ENVELOPE),
				conditions(read(below)));
		assertEquals(Collections.singletonList(Condition.CLOSURE_GAP_BELOW_ENVELOPE),
				conditions(read(diagonal)), "Euclidean distance 8.5e-9");
		assertEquals(Collections.emptyList(), conditions(read(closed)),
				"an exactly closed reference is not open");
		DxfReferenceAutoCadEnvelope.Violation violation =
				DxfReferenceAutoCadEnvelope.check(read(below).data()).get(0);
		assertEquals(2, violation.getIndex());
		assertTrue(violation.getValue() == Math.nextDown(1.0E-8));
		assertTrue(Double.isNaN(violation.getScale()));
		assertTrue(Condition.CLOSURE_GAP_BELOW_ENVELOPE.getRisk().contains(
				"AutoCAD may treat this open spline as closed"));
	}

	@Test
	void rx20RelativeSpanConditionC2AndTranslatedTwin() {
		double[] xs = {0, 1, 2, 3};
		double[] ys = {0, 1, 0, 1};
		// span [100, 101.5] relative to 101.5: 1.48e-2, inside; [100, 100.99]: 9.8e-3, outside
		Source inside = source(1, new double[] {0, 0, 100, 101.5, 200, 200}, xs, ys);
		Source outside = source(1, new double[] {0, 0, 100, 100.99, 200, 200}, xs, ys);
		// the same curve with every knot translated by 1e4 (an affine reparametrization)
		Source translated = source(1, new double[] {1e4, 1e4, 1e4 + 100, 1e4 + 101.5,
			1e4 + 200, 1e4 + 200}, xs, ys);
		Source scaled = source(1, new double[] {0, 0, 1e4, 1.015e4, 2e4, 2e4}, xs, ys);
		assertEquals(Collections.emptyList(), conditions(read(inside)));
		assertEquals(Collections.singletonList(Condition.RELATIVE_SPAN_BELOW_ENVELOPE),
				conditions(read(outside)));
		assertEquals(Collections.singletonList(Condition.RELATIVE_SPAN_BELOW_ENVELOPE),
				conditions(read(translated)), "translation changes the condition");
		assertEquals(Collections.emptyList(), conditions(read(scaled)),
				"scaling does not");
		DxfReferenceAutoCadEnvelope.Violation violation =
				DxfReferenceAutoCadEnvelope.check(read(outside).data()).get(0);
		assertEquals(2, violation.getIndex());
		assertTrue(violation.getScale() == 100.99);
		assertTrue(Condition.RELATIVE_SPAN_BELOW_ENVELOPE.getRisk().contains(
				"significant geometric deviation"));
	}

	@Test
	void rx20RelativeConditionsWarnWithoutChangingData() {
		Source both = source(1, new double[] {0, 0, 100, 100.5, 200, 200},
				new double[] {0, 1, 2, 5.0E-9}, new double[] {0, 1, 0, 0});
		DxfSplineReference record = read(both);
		GeometryExportPreflight preflight = preflight(service, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, new Store().set(stored(1, record)),
				getConstruction(), Collections.emptyMap());
		assertTrue(preflight.isWritable());
		DxfReferenceExportItem item = preflight.getReferences().getItems().get(0);
		assertEquals(Disposition.WRITTEN, item.getDisposition());
		assertEquals(2, item.getEnvelopeViolations().size());
		String message = null;
		for (DxfReferenceExportDiagnostic diagnostic : preflight.getReferences()
				.getDiagnostics()) {
			if (diagnostic.getCode() == Code.AUTOCAD_ENVELOPE_EXCEEDED) {
				message = diagnostic.getMessage();
			}
		}
		assertTrue(message.startsWith(DxfReferenceAutoCadEnvelope.WARNING), message);
		assertTrue(message.contains("Inferred closure"), message);
		assertTrue(message.contains("Geometric deviation"), message);
		Pairs written = entities(service.encode(preflight).getDxfText(), "SPLINE").get(0);
		assertEquals(Arrays.asList(tokens(0, 0, 100, 100.5, 200, 200)), written.all(40));
		assertEquals(Arrays.asList("0.0", "1.0", "2.0", "5.0E-9"), written.all(10));
		assertEquals("8", written.first(70), "no closure flag is written");
	}

	@Test
	void rx20NonPortableValuesKeepTheirPrecedence() {
		DxfSplineReference both = read(coordinate(1.0E100));
		GeometryExportPreflight preflight = preflight(service, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, new Store().set(stored(1, both)),
				getConstruction(), Collections.emptyMap());
		DxfReferenceExportItem item = preflight.getReferences().getItems().get(0);
		assertEquals(Disposition.NOT_WRITABLE, item.getDisposition());
		assertEquals(DxfReferenceExportItem.NotWritableReason.EXPONENT_NOT_PORTABLE,
				item.getNotWritableReason());
		assertTrue(item.isOutsideAutoCadEnvelope());
		assertFalse(preflight.isWritable());
		assertEquals(DxfReferencePopulation.Situation.REJECTED,
				preflight.getReferences().getSituation());
		// relative conditions (RX-A2) do not override RX-D19 either: the end-point gap
		// 1.0E-100 is below C1 and the span [100, 100.5] below C2, but the token is not portable
		DxfSplineReference relative = read(source(1, new double[] {0, 0, 100, 100.5, 200, 200},
				new double[] {0, 1, 2, 1.0E-100}, new double[] {0, 1, 0, 0}));
		GeometryExportPreflight second = preflight(service, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, new Store().set(stored(1, relative)),
				getConstruction(), Collections.emptyMap());
		DxfReferenceExportItem secondItem = second.getReferences().getItems().get(0);
		assertEquals(Disposition.NOT_WRITABLE, secondItem.getDisposition());
		assertEquals(DxfReferenceExportItem.NotWritableReason.EXPONENT_NOT_PORTABLE,
				secondItem.getNotWritableReason());
		assertEquals(Arrays.asList(Condition.CLOSURE_GAP_BELOW_ENVELOPE,
				Condition.RELATIVE_SPAN_BELOW_ENVELOPE), conditions(relative));
		assertFalse(second.isWritable());
	}
}
