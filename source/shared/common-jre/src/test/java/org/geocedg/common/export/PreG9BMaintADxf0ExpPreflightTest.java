/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.id;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.read;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.source;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.stored;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.entities;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.preflight;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.geocedg.common.export.DxfReferenceExportDiagnostic.Code;
import org.geocedg.common.export.DxfReferenceExportItem.AreaParticipation;
import org.geocedg.common.export.DxfReferenceExportItem.Disposition;
import org.geocedg.common.export.DxfReferenceExportItem.ExclusionReason;
import org.geocedg.common.export.GeometryExportModel.SelectionMode;
import org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.Store;
import org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.Pairs;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.kernel.layers.HiddenLayerSet;
import org.geocedg.common.kernel.units.UnitState;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geogebra.common.AppCommonFactory;
import org.geogebra.common.BaseUnitTest;
import org.geogebra.common.jre.headless.AppCommon;
import org.geogebra.common.kernel.geos.GeoElement;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP, {@code cedg-reference-export/v1} sections 0, 7, 8 and 9: the
 * approved export unchanged with the option off or without references (RX-1 at service
 * level), strictness (RX-12), hidden references, the explicit export area and the selection
 * (RX-14), and the references-only export (RX-15 cases a to d).
 */
class PreG9BMaintADxf0ExpPreflightTest extends BaseUnitTest {

	private final GeometryExportService service = new GeometryExportService();
	private final DxfSplineReference quarter = read(PreG9BMaintADxf0ExpFixtures.quarter());

	@Override
	public AppCommon createAppCommon() {
		return AppCommonFactory.create(new AppConfigGeoCeDG(true));
	}

	private static GeometryExportContext area(double xmin, double xmax, double ymin,
			double ymax) {
		return GeometryExportContext.of(UnitState.EMPTY, HiddenLayerSet.EMPTY,
				GeometryExportArea.explicit(GeometryExportArea.Producer.MANUAL, xmin, xmax,
						ymin, ymax, 1));
	}

	private List<GeoElement> document() {
		add("A=(0,0)");
		add("s=Segment((0,0),(1,1))");
		add("c=Circle((0,0),2)");
		add("e=Ellipse((0,0),(3,0),4)");
		return new ArrayList<>(getConstruction().getGeoSetConstructionOrder());
	}

	// ---------------------------------------------------------------- RX-1

	@Test
	void rx1OptionOffOrEmptyStoreGivesTheApprovedPreflightAndBytes() {
		List<GeoElement> sources = document();
		GeometryExportPreflight approved = service.preflight(sources,
				SelectionMode.COMPLETE_CONSTRUCTION, PreG9BMaintADxf0ExpTestSupport.request(),
				() -> GeometryExportContext.UNSPECIFIED);
		GeometryExportPreflight off = preflight(service, sources,
				GeometryExportContext.UNSPECIFIED, null, getConstruction(), null);
		GeometryExportPreflight empty = preflight(service, sources,
				GeometryExportContext.UNSPECIFIED, new Store(), getConstruction(),
				Collections.emptyMap());
		for (GeometryExportPreflight preflight : Arrays.asList(off, empty)) {
			assertNull(preflight.getReferences());
			assertEquals(approved.isWritable(), preflight.isWritable());
			assertEquals(approved.isSidecarRequired(), preflight.isSidecarRequired());
			assertEquals(service.encode(approved).getDxfText(),
					service.encode(preflight).getDxfText());
			assertTrue(service.encode(preflight).getEncodedReferences().isEmpty());
		}
		// the exact-only G5 API is untouched
		GeometryExportModel model = service.createModel(sources,
				SelectionMode.COMPLETE_CONSTRUCTION, GeometryExportContext.UNSPECIFIED);
		assertFalse(service.exportDxf(model).contains("SPLINE"));
	}

	@Test
	void rx1EmptyPopulationWithoutTheOptionIsNotWritable() {
		GeometryExportPreflight off = preflight(service, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, null, getConstruction(), null);
		assertFalse(off.isWritable(), "RX-15 (c): no file, as the approved rule");
		assertThrows(IllegalStateException.class, () -> service.encode(off));
	}

	// ---------------------------------------------------------------- RX-12

	@Test
	void rx12AnIncludedNotWritableReferenceRejectsTheWholeOperation() {
		List<GeoElement> sources = document();
		DxfSplineReference subnormal = read(source(1, new double[] {0, 0, 1, 1},
				new double[] {4.9E-324, 1}, new double[] {0, 1}));
		Store store = new Store().set(stored(1, quarter), stored(2, subnormal));
		GeometryExportPreflight rejected = preflight(service, sources,
				GeometryExportContext.UNSPECIFIED, store, getConstruction(),
				Collections.emptyMap());
		assertFalse(rejected.isWritable(), "nothing partial presented as a success");
		assertEquals(1, rejected.getReferences().getWrittenCount());
		assertEquals(1, rejected.getReferences().getNotWritableCount());
		assertEquals(DxfReferencePopulation.Situation.REJECTED,
				rejected.getReferences().getSituation());
		assertThrows(IllegalStateException.class, () -> service.encode(rejected));
		assertThrows(IllegalArgumentException.class, () -> new DxfExporter().encode(
				rejected.getModel(), rejected.getReferences()));
		boolean cause = false;
		for (DxfReferenceExportDiagnostic diagnostic : rejected.getReferences()
				.getDiagnostics()) {
			cause |= diagnostic.getCode() == Code.EXPONENT_NOT_PORTABLE
					&& id(2).hex().equals(diagnostic.getReferenceId())
					&& "4.9E-324".equals(diagnostic.getValue().getToken());
		}
		assertTrue(cause, rejected.getReferences().getDiagnostics().toString());
		Map<DxfReferenceId, Boolean> exclude = new LinkedHashMap<>();
		exclude.put(id(2), false);
		GeometryExportPreflight completed = preflight(service, sources,
				GeometryExportContext.UNSPECIFIED, store, getConstruction(), exclude);
		assertTrue(completed.isWritable());
		assertEquals(DxfReferencePopulation.Situation.WRITTEN,
				completed.getReferences().getSituation());
		assertEquals(1, entities(service.encode(completed).getDxfText(), "SPLINE").size());
	}

	// ---------------------------------------------------------------- RX-14

	@Test
	void rx14HiddenReferencesAreWrittenWithGroup60() {
		Store store = new Store().set(stored(1, quarter).withVisible(false),
				stored(2, read(PreG9BMaintADxf0ExpFixtures.polynomialCubic())));
		GeometryExportPreflight preflight = preflight(service, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, store, getConstruction(),
				Collections.emptyMap());
		assertTrue(preflight.getReferences().getItems().get(0).isHidden());
		List<Pairs> splines = entities(service.encode(preflight).getDxfText(), "SPLINE");
		assertEquals("1", splines.get(0).first(60));
		assertNull(splines.get(1).first(60));
		assertEquals(Arrays.asList(0, 5, 100, 8, 420, 999, 60, 100),
				splines.get(0).codes.subList(0, 8));
	}

	@Test
	void rx14ExportAreaUsesTheExactControlPolygonHull() {
		DxfSplineReference inside = quarter;
		DxfSplineReference far = read(source(1, new double[] {0, 0, 1, 1},
				new double[] {10, 11}, new double[] {10, 11}));
		// the bounding boxes overlap the area but the hull is separated by its diagonal edge
		DxfSplineReference diagonal = read(source(1, new double[] {0, 0, 1, 1},
				new double[] {1.25, 3}, new double[] {3, 1.25}));
		DxfSplineReference crossing = read(source(1, new double[] {0, 0, 1, 1},
				new double[] {0.5, 5}, new double[] {0.5, 5}));
		Store store = new Store().set(stored(1, inside), stored(2, far), stored(3, diagonal),
				stored(4, crossing));
		GeometryExportPreflight preflight = preflight(service, Collections.emptyList(),
				area(-2, 2, -2, 2), store, getConstruction(), Collections.emptyMap());
		List<DxfReferenceExportItem> items = preflight.getReferences().getItems();
		assertEquals(AreaParticipation.PARTICIPATES, items.get(0).getAreaParticipation());
		assertEquals(ExclusionReason.OUTSIDE_EXPORT_AREA, items.get(1).getExclusionReason());
		assertEquals(ExclusionReason.OUTSIDE_EXPORT_AREA, items.get(2).getExclusionReason());
		assertEquals(AreaParticipation.PARTICIPATES_CONSERVATIVE,
				items.get(3).getAreaParticipation());
		assertEquals(Disposition.WRITTEN, items.get(3).getDisposition());
		assertEquals(2, preflight.getReferences().getOutsideExportAreaCount());
		boolean conservative = false;
		for (DxfReferenceExportDiagnostic diagnostic : preflight.getReferences()
				.getDiagnostics()) {
			conservative |= diagnostic.getCode() == Code.PARTICIPATION_CONSERVATIVE
					&& id(4).hex().equals(diagnostic.getReferenceId());
		}
		assertTrue(conservative);
		// written whole, never clipped
		Pairs written = entities(service.encode(preflight).getDxfText(), "SPLINE").get(1);
		assertEquals(Arrays.asList("0.5", "5.0"), written.all(10));
		// touching the closed area participates; an outside reference never blocks
		DxfSplineReference touching = read(source(1, new double[] {0, 0, 1, 1},
				new double[] {2, 3}, new double[] {0, 0}));
		DxfSplineReference notWritableOutside = read(source(1, new double[] {0, 0, 1, 1},
				new double[] {1.0E200, 1.0E201}, new double[] {0, 0}));
		GeometryExportPreflight touchingPreflight = preflight(service, Collections.emptyList(),
				area(-2, 2, -2, 2), new Store().set(stored(1, touching),
						stored(2, notWritableOutside)), getConstruction(),
				Collections.emptyMap());
		assertEquals(Disposition.WRITTEN,
				touchingPreflight.getReferences().getItems().get(0).getDisposition());
		assertEquals(ExclusionReason.OUTSIDE_EXPORT_AREA,
				touchingPreflight.getReferences().getItems().get(1).getExclusionReason());
		assertTrue(touchingPreflight.isWritable());
	}

	@Test
	void rx14SelectionExportWithoutTheOptionHasNoReference() {
		GeoElement segment = add("s=Segment((0,0),(1,1))");
		Store store = new Store().set(stored(1, quarter));
		GeometryExportPreflight selection = service.preflight(Arrays.asList(segment),
				SelectionMode.CURRENT_SELECTION, PreG9BMaintADxf0ExpTestSupport.request(),
				() -> GeometryExportContext.UNSPECIFIED);
		assertNull(selection.getReferences());
		assertTrue(entities(service.encode(selection).getDxfText(), "SPLINE").isEmpty());
		GeometryExportPreflight withOption = service.preflight(Arrays.asList(segment),
				SelectionMode.CURRENT_SELECTION, PreG9BMaintADxf0ExpTestSupport.request(),
				() -> GeometryExportContext.UNSPECIFIED, DxfReferenceExportRequest.of(store,
						getConstruction(), null, PreG9BMaintADxf0ExpTestSupport.COLOR));
		assertEquals(1, entities(service.encode(withOption).getDxfText(), "SPLINE").size(),
				"references enter only through the option");
		assertTrue(store.snapshotReads() > 0);
	}

	// ---------------------------------------------------------------- RX-15 (a) to (d)

	@Test
	void rx15ReferencesOnlyExports() {
		Store store = new Store().set(stored(1, quarter));
		// (a) one writable reference: a DXF with only SPLINE entities
		GeometryExportPreflight written = preflight(service, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, store, getConstruction(),
				Collections.emptyMap());
		assertTrue(written.isWritable());
		assertTrue(written.isSidecarRequired());
		assertTrue(written.getModel().getEntities().isEmpty(), "never in the neutral model");
		String text = service.encode(written).getDxfText();
		assertEquals(1, entities(text, "SPLINE").size());
		for (String type : new String[] {"LINE", "CIRCLE", "LWPOLYLINE", "POINT"}) {
			assertTrue(entities(text, type).isEmpty());
		}
		// (b) every reference excluded or outside the area: no file
		Map<DxfReferenceId, Boolean> exclude = new LinkedHashMap<>();
		exclude.put(id(1), false);
		GeometryExportPreflight excluded = preflight(service, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, store, getConstruction(), exclude);
		assertFalse(excluded.isWritable());
		assertEquals(DxfReferencePopulation.Situation.EXCLUDED_DOCUMENTED,
				excluded.getReferences().getSituation());
		GeometryExportPreflight outside = preflight(service, Collections.emptyList(),
				area(50, 60, 50, 60), store, getConstruction(), Collections.emptyMap());
		assertFalse(outside.isWritable());
		// (c) the option off
		assertFalse(preflight(service, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, null, getConstruction(), null).isWritable());
		// (d) only one included reference, not writable: rejected (situation C)
		Store notWritable = new Store().set(stored(1, read(source(1, new double[] {0, 0, 1, 1},
				new double[] {0, 1}, new double[] {-1.0E-150, 1}))));
		GeometryExportPreflight rejected = preflight(service, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, notWritable, getConstruction(),
				Collections.emptyMap());
		assertFalse(rejected.isWritable());
		assertEquals(DxfReferencePopulation.Situation.REJECTED,
				rejected.getReferences().getSituation());
		assertEquals(DxfReferenceExportItem.NotWritableReason.EXPONENT_NOT_PORTABLE,
				rejected.getReferences().getItems().get(0).getNotWritableReason());
	}

	@Test
	void snapshotIsTakenOnceAndIdentityMarksStaleness() {
		Store store = new Store().set(stored(1, quarter));
		GeometryExportPreflight preflight = preflight(service, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, store, getConstruction(),
				Collections.emptyMap());
		DxfReferenceStoreSnapshot captured = preflight.getReferences().getSnapshot();
		assertTrue(preflight.isSourceRevisionCurrent());
		store.set(stored(1, quarter));
		assertFalse(preflight.isSourceRevisionCurrent());
		assertThrows(IllegalStateException.class, () -> service.encode(preflight));
		assertEquals(1, captured.size());
	}
}
