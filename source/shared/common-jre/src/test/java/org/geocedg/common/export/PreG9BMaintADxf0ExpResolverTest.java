/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.id;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.read;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.stored;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.entities;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.preflight;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.geocedg.common.export.DxfReferenceExportDiagnostic.Code;
import org.geocedg.common.export.DxfReferenceExportItem.Disposition;
import org.geocedg.common.export.DxfReferenceExportItem.ExclusionReason;
import org.geocedg.common.export.DxfReferenceResolver.Selection;
import org.geocedg.common.export.DxfReferenceResolver.State;
import org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.Store;
import org.geocedg.common.importer.dxf.DxfReferenceExportPreference;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.kernel.bspline.BSplineProvenanceApplicability;
import org.geocedg.common.kernel.bspline.BSplineProvenanceBlock;
import org.geocedg.common.kernel.bspline.BSplineProvenanceInspection;
import org.geocedg.common.kernel.bspline.PreG9BMaintADxf0ExpProvenanceBridge;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geogebra.common.AppCommonFactory;
import org.geogebra.common.BaseUnitTest;
import org.geogebra.common.jre.headless.AppCommon;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.geos.GeoNumeric;
import org.geogebra.common.kernel.geos.GeoPoint;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP, {@code cedg-reference-export/v1} sections 6 and 7: the resolved
 * states and the eight cases of the author instruction built by identifiers (RX-5), no
 * association by coordinates, labels or order (RX-6, SEP-9), the related construction modified
 * (RX-8), explicit selection and persistent preference (RX-9), and exporting without mutation
 * (RX-10). Provenance blocks are written as fixtures by the DXF1-M helper, injected into live
 * {@code BSpline} constructions and read through the DXF1-M parser.
 */
class PreG9BMaintADxf0ExpResolverTest extends BaseUnitTest {

	private static final String OTHER_DIGEST =
			"4444444444444444444444444444444444444444444444444444444444444444";
	private final GeometryExportService service = new GeometryExportService();
	private final DxfSplineReference quarter = read(PreG9BMaintADxf0ExpFixtures.quarter());
	private final DxfSplineReference cubic = read(PreG9BMaintADxf0ExpFixtures.polynomialCubic());

	@Override
	public AppCommon createAppCommon() {
		return AppCommonFactory.create(new AppConfigGeoCeDG(true));
	}

	/** One BSpline far from any reference, named {@code label}, with knot slider {@code t}. */
	private void curve(String label, String suffix) {
		add("A" + suffix + "=(100,100)");
		add("B" + suffix + "=(101,102)");
		add("C" + suffix + "=(103,102.5)");
		add("D" + suffix + "=(104,100.5)");
		add("E" + suffix + "=(106,101)");
		add("t" + suffix + "=1.5");
		add("K" + suffix + "={0,0,0,0,t" + suffix + ",4,4,4,4}");
		add("n" + suffix + "=3");
		add(label + "=BSpline({A" + suffix + ",B" + suffix + ",C" + suffix + ",D" + suffix
				+ ",E" + suffix + "},n" + suffix + ",K" + suffix + ")");
	}

	private String digest(String label) {
		BSplineProvenanceInspection inspection =
				BSplineProvenanceInspection.ofElement(lookup(label));
		assertNotNull(inspection);
		return inspection.getCurrentDefinitionDigest();
	}

	/** Replaces the family element of the BSpline {@code label} by one carrying the block. */
	private void inject(String label, List<Map.Entry<String, String>> block) {
		String xml = getApp().getXML();
		String element = PreG9BMaintADxf0ExpProvenanceBridge.ELEMENT_EXPLICIT;
		int output = xml.indexOf("<element type=\"locusv2\" label=\"" + label + "\"");
		assertTrue(output >= 0, "BSpline " + label);
		int index = xml.lastIndexOf(element, output);
		int next = xml.indexOf("<command", index);
		assertTrue(index >= 0 && (next < 0 || next > output),
				"family element of " + label);
		String replaced = xml.substring(0, index)
				+ PreG9BMaintADxf0ExpProvenanceBridge.familyElementXml(block)
				+ xml.substring(index + element.length());
		getApp().setXML(replaced, true);
	}

	private DxfReferenceResolver.Result resolve(Store store,
			Map<DxfReferenceId, Boolean> choices) {
		return DxfReferenceResolver.resolve(store.snapshot(),
				DxfReferenceResolver.observe(getConstruction()), choices);
	}

	private static DxfReferenceResolver.Resolution of(DxfReferenceResolver.Result result,
			DxfReferenceId id) {
		for (DxfReferenceResolver.Resolution resolution : result.getResolutions()) {
			if (resolution.getReference().id().equals(id)) {
				return resolution;
			}
		}
		throw new AssertionError("no resolution " + id);
	}

	private void move(String label, double x, double y) {
		GeoPoint point = (GeoPoint) lookup(label);
		point.setCoords(x, y, 1);
		point.updateCascade();
	}

	// ------------------------------------------------------------- RX-5 states and cases

	@Test
	void rx5Case1And6NeverConvertedOrFailedApproximationIsIncluded() {
		curve("b", "");
		Store store = new Store().set(stored(1, quarter));
		DxfReferenceResolver.Resolution resolution = of(resolve(store, null), id(1));
		assertEquals(State.NO_CEDG_REPRESENTATION, resolution.getState());
		assertEquals(Selection.DEFAULT, resolution.getSelection());
		assertTrue(resolution.isIncluded());
		assertTrue(resolution.getDiagnostics().isEmpty());
	}

	@Test
	void rx5Case2And3RepresentedAreExcludedAndTheConstructionIsExportedUnfiltered() {
		curve("b", "");
		curve("c", "2");
		inject("b", PreG9BMaintADxf0ExpProvenanceBridge.exact(id(1).hex(), quarter.dataDigest(),
				digest("b")));
		inject("c", PreG9BMaintADxf0ExpProvenanceBridge.approximation(id(2).hex(),
				cubic.dataDigest(), digest("c")));
		Store store = new Store().set(stored(1, quarter), stored(2, cubic));
		DxfReferenceResolver.Result result = resolve(store, null);
		DxfReferenceResolver.Resolution exact = of(result, id(1));
		DxfReferenceResolver.Resolution approximation = of(result, id(2));
		assertEquals(State.REPRESENTED_EXACT, exact.getState());
		assertFalse(exact.isIncluded());
		assertEquals(Collections.singletonList(Code.REPRESENTED_BY_EXACT_CONVERSION),
				exact.getDiagnostics());
		assertEquals("b", exact.getRepresenting().get(0).getLabel());
		assertEquals(State.REPRESENTED_APPROXIMATION, approximation.getState());
		assertFalse(approximation.isIncluded());
		assertEquals(Collections.singletonList(Code.REPRESENTED_BY_APPROXIMATION),
				approximation.getDiagnostics());

		List<GeoElement> sources = new ArrayList<>(getConstruction()
				.getGeoSetConstructionOrder());
		GeometryExportPreflight off = preflight(service, sources,
				GeometryExportContext.UNSPECIFIED, null, getConstruction(), null);
		GeometryExportPreflight on = preflight(service, sources,
				GeometryExportContext.UNSPECIFIED, store, getConstruction(),
				Collections.emptyMap());
		assertEquals(off.getModel().getEntities().size(), on.getModel().getEntities().size(),
				"constructions are never filtered");
		assertEquals(off.getModel().getOutcomes().size(), on.getModel().getOutcomes().size());
		assertTrue(on.isWritable());
		assertEquals(2, on.getReferences().getExcludedRepresentedCount());
		DxfEncodingResult encoding = service.encode(on);
		assertTrue(entities(encoding.getDxfText(), "SPLINE").isEmpty());
		assertEquals(service.encode(off).getDxfText(), encoding.getDxfText());
		for (DxfReferenceExportItem item : on.getReferences().getItems()) {
			assertEquals(Disposition.EXCLUDED, item.getDisposition());
		}
		assertEquals(ExclusionReason.REPRESENTED_BY_EXACT_CONVERSION,
				on.getReferences().getItems().get(0).getExclusionReason());
		assertEquals(ExclusionReason.REPRESENTED_BY_APPROXIMATION,
				on.getReferences().getItems().get(1).getExclusionReason());
	}

	@Test
	void rx5Case4And8ModifiedThenReturnedExactly() {
		curve("b", "");
		inject("b", PreG9BMaintADxf0ExpProvenanceBridge.exact(id(1).hex(), quarter.dataDigest(),
				digest("b")));
		Store store = new Store().set(stored(1, quarter));
		move("A", 100.5, 100);
		DxfReferenceResolver.Resolution modified = of(resolve(store, null), id(1));
		assertEquals(State.RELATED_CONSTRUCTION_MODIFIED, modified.getState());
		assertTrue(modified.isIncluded(), "D-R1-6 alternative A");
		assertEquals(Collections.singletonList(Code.RELATED_CONSTRUCTION_MODIFIED),
				modified.getDiagnostics());
		assertEquals("b", modified.getRelatedModified().get(0).getLabel());
		move("A", 100, 100);
		assertEquals(State.REPRESENTED_EXACT, of(resolve(store, null), id(1)).getState(),
				"an exact return represents again");
	}

	@Test
	void rx5Case5DeletedOrUndefinedConstructionCountsAsAbsent() {
		curve("b", "");
		inject("b", PreG9BMaintADxf0ExpProvenanceBridge.exact(id(1).hex(), quarter.dataDigest(),
				digest("b")));
		Store store = new Store().set(stored(1, quarter));
		GeoNumeric knot = (GeoNumeric) lookup("t");
		knot.setValue(5);
		knot.updateCascade();
		DxfReferenceResolver.Resolution undefined = of(resolve(store, null), id(1));
		assertEquals(State.NO_CEDG_REPRESENTATION, undefined.getState());
		assertTrue(undefined.isIncluded());
		knot.setValue(1.5);
		knot.updateCascade();
		assertEquals(State.REPRESENTED_EXACT, of(resolve(store, null), id(1)).getState());
		lookup("b").remove();
		assertEquals(State.NO_CEDG_REPRESENTATION, of(resolve(store, null), id(1)).getState());
	}

	@Test
	void rx5Case7CopiedOrReimportedReferenceIsResolvedOnItsOwn() {
		curve("b", "");
		inject("b", PreG9BMaintADxf0ExpProvenanceBridge.exact(id(1).hex(), quarter.dataDigest(),
				digest("b")));
		DxfSplineReference reimported = read(PreG9BMaintADxf0ExpFixtures.quarter());
		assertEquals(quarter.dataDigest(), reimported.dataDigest());
		Store store = new Store().set(stored(1, quarter), stored(2, reimported));
		DxfReferenceResolver.Result result = resolve(store, null);
		assertEquals(State.REPRESENTED_EXACT, of(result, id(1)).getState());
		DxfReferenceResolver.Resolution copy = of(result, id(2));
		assertEquals(State.NO_CEDG_REPRESENTATION, copy.getState(),
				"never linked by data");
		assertTrue(copy.isIncluded());
		assertTrue(copy.getDiagnostics().contains(Code.SAME_DATA_AS_REFERENCE));
		assertEquals(Collections.singletonList(id(1).hex()), copy.getSameDataReferenceIds());
		assertTrue(of(result, id(1)).getDiagnostics().contains(Code.SAME_DATA_AS_REFERENCE));
	}

	@Test
	void rx5Case8UnresolvedAssociationAndOrphanProvenance() {
		curve("b", "");
		curve("c", "2");
		curve("d", "3");
		inject("b", PreG9BMaintADxf0ExpProvenanceBridge.broken(
				PreG9BMaintADxf0ExpProvenanceBridge.exact(id(1).hex(), quarter.dataDigest(),
						digest("b"))));
		inject("c", PreG9BMaintADxf0ExpProvenanceBridge.exact(id(2).hex(), OTHER_DIGEST,
				digest("c")));
		inject("d", PreG9BMaintADxf0ExpProvenanceBridge.exact(id(9).hex(), cubic.dataDigest(),
				digest("d")));
		Store store = new Store().set(stored(1, quarter), stored(2, cubic));
		List<DxfReferenceResolver.ConstructionProvenance> observed =
				DxfReferenceResolver.observe(getConstruction());
		assertEquals(3, observed.size());
		assertFalse(observed.get(0).isInterpretable());
		assertEquals(id(1).hex(), observed.get(0).getNamedReferenceId());
		DxfReferenceResolver.Result result = resolve(store, null);
		for (DxfReferenceId reference : new DxfReferenceId[] {id(1), id(2)}) {
			DxfReferenceResolver.Resolution unresolved = of(result, reference);
			assertEquals(State.ASSOCIATION_UNRESOLVED, unresolved.getState());
			assertTrue(unresolved.isIncluded());
			assertEquals(Collections.singletonList(Code.ASSOCIATION_UNRESOLVABLE),
					unresolved.getDiagnostics());
		}
		assertEquals(1, result.getOrphans().size());
		assertEquals("d", result.getOrphans().get(0).getLabel());
		GeometryExportPreflight preflight = preflight(service, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, store, getConstruction(),
				Collections.emptyMap());
		boolean orphan = false;
		for (DxfReferenceExportDiagnostic diagnostic : preflight.getReferences()
				.getDiagnostics()) {
			orphan |= diagnostic.getCode() == Code.ORPHAN_REFERENCE_PROVENANCE
					&& "d".equals(diagnostic.getConstruction().getLabel());
		}
		assertTrue(orphan);
		assertEquals(2, preflight.getReferences().getWrittenCount());
	}

	@Test
	void pureResolverTableUsesOnlyIdentifierDigestAndApplicability() {
		BSplineProvenanceBlock exact = BSplineProvenanceBlock.parse(
				PreG9BMaintADxf0ExpProvenanceBridge.exact(id(1).hex(), quarter.dataDigest(),
						OTHER_DIGEST));
		List<DxfReferenceResolver.ConstructionProvenance> observations = new ArrayList<>();
		observations.add(DxfReferenceResolver.ConstructionProvenance.of("geo-1-b", "b", true,
				exact, BSplineProvenanceApplicability.APPLICABLE));
		DxfReferenceStoreSnapshot snapshot = DxfReferenceStoreSnapshot.of(
				Collections.singletonList(stored(1, quarter)));
		assertEquals(State.REPRESENTED_EXACT, DxfReferenceResolver.resolve(snapshot,
				observations, null).getResolutions().get(0).getState());
		observations.set(0, DxfReferenceResolver.ConstructionProvenance.of("geo-1-b", "b",
				false, exact, BSplineProvenanceApplicability.NOT_APPLICABLE_UNDEFINED));
		assertEquals(State.NO_CEDG_REPRESENTATION, DxfReferenceResolver.resolve(snapshot,
				observations, null).getResolutions().get(0).getState());
		observations.set(0, DxfReferenceResolver.ConstructionProvenance.of("geo-1-b", "b",
				true, exact, BSplineProvenanceApplicability.NOT_APPLICABLE_DEFINITION_CHANGED));
		assertEquals(State.RELATED_CONSTRUCTION_MODIFIED, DxfReferenceResolver.resolve(
				snapshot, observations, null).getResolutions().get(0).getState());
	}

	// ------------------------------------------------------------- RX-6, SEP-9

	@Test
	void rx6NoAssociationByGeometryLabelsOrOrder() {
		// a construction with the very control polygon of the reference but without block
		add("P0=(1,0)");
		add("P1=(1,1)");
		add("P2=(0,1)");
		add("m=2");
		add("Kq={0,0,0,1,1,1}");
		add("q=BSpline({P0,P1,P2},m,Kq)");
		Store store = new Store().set(stored(1, quarter), stored(2, cubic));
		assertEquals(State.NO_CEDG_REPRESENTATION, of(resolve(store, null), id(1)).getState());
		// a far construction with a valid block represents the reference
		curve("b", "");
		inject("b", PreG9BMaintADxf0ExpProvenanceBridge.exact(id(2).hex(), cubic.dataDigest(),
				digest("b")));
		assertEquals(State.REPRESENTED_EXACT, of(resolve(store, null), id(2)).getState());
		assertEquals(State.NO_CEDG_REPRESENTATION, of(resolve(store, null), id(1)).getState());
		// renaming the construction and the references and reordering the list change nothing
		lookup("b").rename("renamed");
		Store reordered = new Store().set(stored(2, cubic).withName("first"),
				stored(1, quarter).withName("second"));
		DxfReferenceResolver.Result result = resolve(reordered, null);
		assertEquals(State.REPRESENTED_EXACT, of(result, id(2)).getState());
		assertEquals("renamed", of(result, id(2)).getRepresenting().get(0).getLabel());
		assertEquals(State.NO_CEDG_REPRESENTATION, of(result, id(1)).getState());
	}

	// ------------------------------------------------------------- RX-8, RX-9

	@Test
	void rx8ModifiedIsIncludedWithNoticeAndTheUserCanExcludeIt() {
		curve("b", "");
		inject("b", PreG9BMaintADxf0ExpProvenanceBridge.exact(id(1).hex(), quarter.dataDigest(),
				digest("b")));
		move("B", 101, 103);
		Store store = new Store().set(stored(1, quarter));
		List<GeoElement> sources = new ArrayList<>(getConstruction()
				.getGeoSetConstructionOrder());
		GeometryExportPreflight preflight = preflight(service, sources,
				GeometryExportContext.UNSPECIFIED, store, getConstruction(),
				Collections.emptyMap());
		DxfReferenceExportItem item = preflight.getReferences().getItems().get(0);
		assertEquals(Disposition.WRITTEN, item.getDisposition());
		assertEquals(State.RELATED_CONSTRUCTION_MODIFIED, item.getResolution().getState());
		boolean notice = false;
		for (DxfReferenceExportDiagnostic diagnostic : preflight.getReferences()
				.getDiagnostics()) {
			notice |= diagnostic.getCode() == Code.RELATED_CONSTRUCTION_MODIFIED
					&& "b".equals(diagnostic.getConstruction().getLabel());
		}
		assertTrue(notice);
		String text = service.encode(preflight).getDxfText();
		assertEquals(1, entities(text, "SPLINE").size());
		assertFalse(entities(text, "LWPOLYLINE").isEmpty(), "the modified construction too");
		Map<DxfReferenceId, Boolean> exclude = new LinkedHashMap<>();
		exclude.put(id(1), false);
		GeometryExportPreflight excluded = preflight(service, sources,
				GeometryExportContext.UNSPECIFIED, store, getConstruction(), exclude);
		DxfReferenceExportItem userExcluded = excluded.getReferences().getItems().get(0);
		assertEquals(ExclusionReason.USER_EXCLUDED, userExcluded.getExclusionReason());
		assertEquals(State.USER_CHOICE, userExcluded.getResolution().getState());
		assertEquals(State.RELATED_CONSTRUCTION_MODIFIED,
				userExcluded.getResolution().getUnderlyingState());
		assertTrue(userExcluded.getOffendingValues().isEmpty());
	}

	@Test
	void rx9ExplicitSelectionAndPersistentPreference() {
		curve("b", "");
		inject("b", PreG9BMaintADxf0ExpProvenanceBridge.exact(id(1).hex(), quarter.dataDigest(),
				digest("b")));
		Store store = new Store().set(stored(1, quarter), stored(2, cubic));
		Map<DxfReferenceId, Boolean> choices = new LinkedHashMap<>();
		choices.put(id(1), true);
		choices.put(id(2), false);
		DxfReferenceResolver.Result result = resolve(store, choices);
		DxfReferenceResolver.Resolution duplicate = of(result, id(1));
		assertEquals(Selection.USER_INCLUDED, duplicate.getSelection());
		assertTrue(duplicate.isIncluded());
		assertEquals(State.USER_CHOICE, duplicate.getState());
		assertEquals(State.REPRESENTED_EXACT, duplicate.getUnderlyingState());
		assertTrue(duplicate.getDiagnostics().contains(Code.DUPLICATE_REPRESENTATION));
		assertEquals(Selection.USER_EXCLUDED, of(result, id(2)).getSelection());
		assertFalse(of(result, id(2)).isIncluded());

		List<GeoElement> sources = new ArrayList<>(getConstruction()
				.getGeoSetConstructionOrder());
		GeometryExportPreflight both = preflight(service, sources,
				GeometryExportContext.UNSPECIFIED, store, getConstruction(), choices);
		String text = service.encode(both).getDxfText();
		assertEquals(1, entities(text, "SPLINE").size(), "the represented reference is written");
		assertFalse(entities(text, "LWPOLYLINE").isEmpty(), "and its construction");

		Store preferences = new Store().set(
				stored(1, quarter, DxfReferenceExportPreference.INCLUDE),
				stored(2, cubic, DxfReferenceExportPreference.EXCLUDE));
		DxfReferenceResolver.Result preferred = resolve(preferences, null);
		assertEquals(Selection.PREFERENCE_INCLUDED, of(preferred, id(1)).getSelection());
		assertTrue(of(preferred, id(1)).getDiagnostics()
				.contains(Code.DUPLICATE_REPRESENTATION));
		assertEquals(Selection.PREFERENCE_EXCLUDED, of(preferred, id(2)).getSelection());
		GeometryExportPreflight byPreference = preflight(service, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, preferences, getConstruction(),
				Collections.emptyMap());
		assertEquals(1, byPreference.getReferences().getExcludedByPreferenceCount());
		assertEquals(1, byPreference.getReferences().getWrittenCount());
		// the operation choice prevails over the preference for this operation only
		Map<DxfReferenceId, Boolean> override = new LinkedHashMap<>();
		override.put(id(2), true);
		assertEquals(Selection.USER_INCLUDED, of(resolve(preferences, override), id(2))
				.getSelection());
		assertEquals(DxfReferenceExportPreference.EXCLUDE,
				preferences.snapshot().references().get(1).exportPreference());
	}

	// ------------------------------------------------------------- RX-10

	@Test
	void rx10ExportingMutatesNeitherConstructionNorStoreNorSavedState() {
		curve("b", "");
		inject("b", PreG9BMaintADxf0ExpProvenanceBridge.exact(id(1).hex(), quarter.dataDigest(),
				digest("b")));
		getApp().setSaved();
		String xml = getApp().getXML();
		Store store = new Store().set(stored(1, quarter), stored(2, cubic));
		DxfReferenceStoreSnapshot before = store.snapshot();
		List<DxfStoredReference> records = new ArrayList<>(before.references());
		Map<DxfReferenceId, Boolean> choices = new LinkedHashMap<>();
		choices.put(id(1), true);
		List<GeoElement> sources = new ArrayList<>(getConstruction()
				.getGeoSetConstructionOrder());
		GeometryExportPreflight preflight = preflight(service, sources,
				GeometryExportContext.UNSPECIFIED, store, getConstruction(), choices);
		service.encode(preflight);
		assertEquals(xml, getApp().getXML());
		assertTrue(getApp().isSaved());
		assertSame(before, store.snapshot());
		assertEquals(records, store.snapshot().references());
		assertEquals(DxfReferenceExportPreference.AUTO,
				store.snapshot().references().get(0).exportPreference());
		assertTrue(preflight.isSourceRevisionCurrent());
		// a change of the store after the preflight makes it stale
		store.set(stored(1, quarter));
		assertFalse(preflight.isSourceRevisionCurrent());
	}

	@Test
	void stalenessFollowsTheProvenanceOfConstructionsOutsideThePopulation() {
		curve("b", "");
		inject("b", PreG9BMaintADxf0ExpProvenanceBridge.exact(id(1).hex(), quarter.dataDigest(),
				digest("b")));
		Store store = new Store().set(stored(1, quarter));
		GeometryExportPreflight preflight = preflight(service, Collections.emptyList(),
				GeometryExportContext.UNSPECIFIED, store, getConstruction(),
				Collections.emptyMap());
		assertTrue(preflight.isSourceRevisionCurrent());
		move("A", 100.25, 100);
		assertFalse(preflight.isSourceRevisionCurrent(),
				"the state of the reference changed after the preflight");
	}
}
