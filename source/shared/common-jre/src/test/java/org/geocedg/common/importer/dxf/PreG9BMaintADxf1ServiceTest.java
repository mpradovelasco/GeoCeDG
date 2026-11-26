/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.geocedg.common.export.DxfReferenceResolver;
import org.geocedg.common.importer.dxf.approximation.DxfConversionCause;
import org.geocedg.common.importer.dxf.approximation.DxfConversionOffer;
import org.geocedg.common.importer.dxf.approximation.DxfConversionResult;
import org.geocedg.common.importer.dxf.approximation.DxfConversionSessionReport;
import org.geocedg.common.importer.dxf.approximation.DxfReferenceConversionService;
import org.geocedg.common.kernel.algos.AlgoBSpline;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.Operation;
import org.geocedg.common.kernel.bspline.BSplineProvenanceApplicability;
import org.geocedg.common.kernel.bspline.BSplineProvenanceInspection;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geocedg.common.math.bspline.BSplineData;
import org.geocedg.common.math.bspline.BSplineFitMonitor;
import org.geocedg.common.math.bspline.BSplineFitResult;
import org.geocedg.common.math.bspline.BSplineParamLsq;
import org.geocedg.common.math.bspline.BSplineParamLsqConstants;
import org.geogebra.common.AppCommonFactory;
import org.geogebra.common.BaseUnitTest;
import org.geogebra.common.jre.headless.AppCommon;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.geos.GeoPoint;
import org.geogebra.common.util.InternalClipboard;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF1, creation service ({@code dxf-spline-approximation.md} sections 3, 4,
 * 5, 9, 10, 11, 12 and 13; A-N2 matrix AP-1, AP-2, AP-3, AP-4, AP-6, AP-7, AP-8, AP-10,
 * SEP-7, SEP-8 end to end): references read from a document store by identifier, exact
 * conversion and approximation created through route R2 with their block, applicability after
 * editing, one Undo step, persistence and copy, atomic failures with no trace and the
 * in-memory session report, the presentation state of a reference and the removal count.
 */
public class PreG9BMaintADxf1ServiceTest extends BaseUnitTest {
	private final SecureRandom random = new SecureRandom();
	private DxfReferenceStoreSnapshot snapshot = DxfReferenceStoreSnapshot.EMPTY;
	private final DxfConversionSessionReport report = new DxfConversionSessionReport();

	@Override
	public AppCommon createAppCommon() {
		return AppCommonFactory.create(new AppConfigGeoCeDG(true));
	}

	private List<DxfStoredReference> store(DxfTestFiles.Spline... splines) {
		DxfImportReport imported = DxfSplineReader.read(DxfTestFiles.file(4, splines),
				"plan.dxf", DxfAffineTransform.IDENTITY, "mm", DxfImportLimits.DEFAULT);
		assertNull(imported.fileCause());
		List<DxfStoredReference> stored = new ArrayList<>(snapshot.references());
		for (DxfSplineReference reference : imported.records()) {
			stored.add(DxfStoredReference.admitted(DxfReferenceId.mint(random, id -> false),
					reference));
		}
		snapshot = DxfReferenceStoreSnapshot.of(stored);
		return snapshot.references();
	}

	private DxfReferenceConversionService service(DxfReferenceConversionService.CreationHook hook) {
		return new DxfReferenceConversionService(getKernel(), () -> snapshot, report, hook);
	}

	private DxfReferenceConversionService service() {
		return service(DxfReferenceConversionService.CreationHook.NONE);
	}

	private BSplineProvenanceInspection inspect(DxfConversionResult result) {
		return BSplineProvenanceInspection.ofElement(lookup(result.getCurveLabel()));
	}

	private int objects() {
		return getConstruction().getGeoSetConstructionOrder().size();
	}

	/** The state of one reference from the single resolver of export sections 6.3 and 6.4. */
	private DxfReferenceResolver.State state(DxfStoredReference stored) {
		for (DxfReferenceResolver.Resolution resolution : DxfReferenceResolver.resolve(snapshot,
				DxfReferenceResolver.observe(getConstruction()), null).getResolutions()) {
			if (resolution.getReference().id().equals(stored.id())) {
				return resolution.getUnderlyingState();
			}
		}
		return null;
	}

	private int namingCount(DxfStoredReference stored) {
		int count = 0;
		for (DxfReferenceResolver.ConstructionProvenance observation
				: DxfReferenceResolver.observe(getConstruction())) {
			count += stored.id().hex().equals(observation.getNamedReferenceId()) ? 1 : 0;
		}
		return count;
	}

	private static double proposal(DxfStoredReference stored) {
		return BSplineParamLsq.proposedTolerance(stored.reference().data(),
				BSplineParamLsqConstants.V1);
	}

	@Test
	void offerFollowsConvertibilityAndApproximability() {
		List<DxfStoredReference> stored = store(DxfTestFiles.cubic(), DxfTestFiles.quarter());
		assertEquals(DxfConversionOffer.CONVERT, DxfConversionOffer.of(stored.get(0).reference()));
		assertEquals(DxfConversionOffer.APPROXIMATE,
				DxfConversionOffer.of(stored.get(1).reference()));
		assertEquals(DxfConversionCause.NOT_OFFERED, service().approximate(stored.get(0).id(), 3,
				1e-3, 128, BSplineFitMonitor.NONE).getCause(), "AX-D8");
		assertEquals(DxfConversionCause.NOT_OFFERED, service().convert(stored.get(1).id())
				.getCause(), "a RATIONAL reference is never converted");
	}

	@Test
	void ap1ExactConversionCreatesTheSameDataWithItsBlockInOneUndoStep() {
		activateUndo();
		DxfStoredReference cubic = store(DxfTestFiles.cubic()).get(0);
		getApp().storeUndoInfo();
		final int before = objects();
		final DxfReferenceStoreSnapshot storeBefore = snapshot;
		DxfConversionResult result = service().convert(cubic.id());
		assertTrue(result.isSuccess(), result::toString);
		assertEquals(Operation.EXACT_CONVERSION, result.getOperation());
		AlgoBSpline algorithm = (AlgoBSpline) lookup(result.getCurveLabel()).getParentAlgorithm();
		BSplineData created = algorithm.getCapturedDefinition().getData();
		BSplineData data = cubic.reference().data();
		assertEquals(data.degree(), created.degree());
		for (int i = 0; i < data.controlPointCount(); i++) {
			assertTrue(created.x(i) == data.x(i) && created.y(i) == data.y(i));
		}
		for (int i = 0; i < data.knotCount(); i++) {
			assertEquals(data.knot(i), created.knot(i), 0.0);
		}
		BSplineProvenanceInspection inspection = inspect(result);
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, inspection.getApplicability());
		BSplineApproximationProvenance provenance = inspection.getProvenance();
		assertTrue(provenance.isExactConversion());
		assertEquals(cubic.id().hex(), provenance.getReferenceId());
		assertEquals(cubic.reference().dataDigest(), provenance.getReferenceDataSha256());
		assertEquals(cubic.reference().handle(), provenance.getSourceEntityHandle());
		assertTrue(objects() > before);
		assertSame(storeBefore, snapshot, "the store is never written");
		assertEquals(DxfReferenceResolver.State.REPRESENTED_EXACT, state(cubic));

		getKernel().undo();
		assertEquals(before, objects(), "one Undo step removes everything created");
		assertEquals(DxfReferenceResolver.State.NO_CEDG_REPRESENTATION, state(cubic));

	}

	@Test
	void ap1NegativeZeroIsReplacedAndReported() {
		DxfTestFiles.Spline spline = DxfTestFiles.Spline.of(2,
				DxfTestFiles.values(0, 0, 0, 1, 1, 1), new String[] {"-0.0", "1", "2"},
				new String[] {"0", "1", "-0.0"}).weights("2.5", "2.5", "2.5").flags(12)
				.handle("Z1");
		DxfStoredReference stored = store(spline).get(0);
		assertEquals(DxfNature.RATIONAL_EQUAL_WEIGHTS, stored.reference().nature());
		DxfConversionResult result = service().convert(stored.id());
		assertTrue(result.isSuccess(), result::toString);
		assertEquals(org.geocedg.common.math.bspline.BSplineExactConversion.countNegativeZeros(
				stored.reference().data()), result.getNegativeZerosReplaced());
		System.out.println("DXF1 AP-1 negative zeros in the transformed data: "
				+ result.getNegativeZerosReplaced());
		BSplineData created = ((AlgoBSpline) lookup(result.getCurveLabel())
				.getParentAlgorithm()).getCapturedDefinition().getData();
		assertEquals(0, Double.doubleToRawLongBits(created.x(0)), "+0.0 after replacement");
	}

	@Test
	void ap2Ap4ApproximationRecordsItsMeasuresAndFollowsTheDefinition() {
		activateUndo();
		DxfStoredReference quarter = store(DxfTestFiles.quarter()).get(0);
		double eps = proposal(quarter);
		assertEquals(Math.sqrt(2) * 1e-5, eps, 0.0, "AX-D6 proposal");
		DxfConversionResult result = service().approximate(quarter.id(), 3, eps, 128,
				BSplineFitMonitor.NONE);
		assertTrue(result.isSuccess(), result::toString);
		BSplineFitResult fit = result.getFit();
		assertTrue(fit.residualMax() <= eps && fit.errorEstimate() <= eps);
		BSplineProvenanceInspection inspection = inspect(result);
		BSplineApproximationProvenance.Approximation measures = inspection.getProvenance()
				.getApproximation();
		assertEquals(Double.doubleToRawLongBits(fit.errorEstimate()),
				Double.doubleToRawLongBits(measures.getErrorEstimate()));
		assertEquals(BSplineParamLsqConstants.VERSION, measures.getConstantsVersion());
		assertEquals(DxfReferenceResolver.State.REPRESENTED_APPROXIMATION, state(quarter));

		AlgoBSpline algorithm = (AlgoBSpline) lookup(result.getCurveLabel()).getParentAlgorithm();
		GeoPoint control = (GeoPoint) algorithm.getInput(0).getParentAlgorithm().getInput(1);
		double x = control.getInhomX();
		double y = control.getInhomY();
		control.setCoords(x + 0.125, y, 1);
		control.updateCascade();
		getApp().storeUndoInfo();
		assertEquals(BSplineProvenanceApplicability.NOT_APPLICABLE_DEFINITION_CHANGED,
				inspect(result).getApplicability());
		assertEquals(DxfReferenceResolver.State.RELATED_CONSTRUCTION_MODIFIED, state(quarter));

		getKernel().undo();
		assertEquals(BSplineProvenanceApplicability.APPLICABLE,
				inspect(result).getApplicability(), "Undo restores applicability");
		control = (GeoPoint) lookup(control.getLabelSimple());
		control.setCoords(x, y, 1);
		control.updateCascade();
		assertEquals(BSplineProvenanceApplicability.APPLICABLE,
				inspect(result).getApplicability(), "an exact return keeps it");
	}

	@Test
	void ap6PersistenceAndCopyKeepDataAndBlock() {
		DxfStoredReference quarter = store(DxfTestFiles.quarter()).get(0);
		DxfConversionResult result = service().approximate(quarter.id(), 3, proposal(quarter),
				128, BSplineFitMonitor.NONE);
		assertTrue(result.isSuccess(), result::toString);
		String digest = inspect(result).getCurrentDefinitionDigest();
		List<?> block = inspect(result).getBlock().getAttributes();
		String saved = getApp().getXML();
		reload();
		assertEquals(saved, getApp().getXML(), "save, reopen, save byte-identical");
		assertEquals(digest, inspect(result).getCurrentDefinitionDigest());
		assertEquals(block, inspect(result).getBlock().getAttributes());
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, inspect(result).getApplicability());
		InternalClipboard.pasteGeoGebraXMLInternal(getApp(), new ArrayList<>(List.of(
				InternalClipboard.getTextToSave(getApp(), Collections.singletonList(lookup(
						result.getCurveLabel())), text -> text).split("\n", 2)[0].split(" "))),
				InternalClipboard.getTextToSave(getApp(), Collections.singletonList(lookup(
						result.getCurveLabel())), text -> text).split("\n", 2)[1]);
		assertEquals(2, namingCount(quarter), "the copy keeps the block and names the reference");
	}

	@Test
	void ap7TwoRunsGiveTheSameBlock() {
		DxfStoredReference quarter = store(DxfTestFiles.quarter()).get(0);
		DxfConversionResult first = service().approximate(quarter.id(), 3, proposal(quarter), 128,
				BSplineFitMonitor.NONE);
		DxfConversionResult second = service().approximate(quarter.id(), 3, proposal(quarter),
				128, BSplineFitMonitor.NONE);
		assertEquals(inspect(first).getBlock().getAttributes(),
				inspect(second).getBlock().getAttributes(), "identical data and block");
	}

	@Test
	void ap3Ap8Sep7FailuresLeaveNoTraceAndAreReportedInMemoryOnly() {
		activateUndo();
		DxfStoredReference quarter = store(DxfTestFiles.quarter()).get(0);
		getApp().storeUndoInfo();
		getApp().setSaved();
		final String before = getConstruction().getCurrentUndoXML(false).toString();
		final DxfReferenceStoreSnapshot storeBefore = snapshot;
		List<DxfConversionResult> results = new ArrayList<>();
		double floor = BSplineParamLsq.numericalFloor(quarter.reference().data(),
				BSplineParamLsqConstants.V1);
		results.add(service().approximate(quarter.id(), 3, floor / 2, 128,
				BSplineFitMonitor.NONE));
		results.add(service().approximate(quarter.id(), 3, proposal(quarter), 128, () -> true));
		results.add(service().approximate(quarter.id(), 3, 1e-9, 8, BSplineFitMonitor.NONE));
		results.add(service(new DxfReferenceConversionService.CreationHook() {
			@Override
			public void afterObjectsCreated(List<GeoElement> created) {
				throw new IllegalStateException("injected creation failure");
			}
		}).approximate(quarter.id(), 3, proposal(quarter), 128, BSplineFitMonitor.NONE));
		results.add(service(new DxfReferenceConversionService.CreationHook() {
			@Override
			public boolean forceSelfCheckFailure() {
				return true;
			}
		}).approximate(quarter.id(), 3, proposal(quarter), 128, BSplineFitMonitor.NONE));
		results.add(service().convert(DxfReferenceId.mint(random, id -> false)));
		results.add(new DxfReferenceConversionService(getKernel(), null, report,
				DxfReferenceConversionService.CreationHook.NONE).convert(quarter.id()));
		DxfConversionCause[] expected = {DxfConversionCause.TOLERANCE_BELOW_NUMERICAL_FLOOR,
			DxfConversionCause.CANCELLED, DxfConversionCause.TOLERANCE_NOT_REACHED_POINT_LIMIT,
			DxfConversionCause.CONSTRUCTION_REJECTED, DxfConversionCause.PERSISTENCE_NOT_EXACT,
			DxfConversionCause.REFERENCE_UNAVAILABLE, DxfConversionCause.STORE_UNAVAILABLE};
		for (int i = 0; i < expected.length; i++) {
			DxfConversionResult result = results.get(i);
			assertFalse(result.isSuccess());
			assertEquals(expected[i], result.getCause(), result.toString());
			assertNull(result.getCurveLabel());
			assertEquals(before, getConstruction().getCurrentUndoXML(false).toString(),
					"construction and XML unchanged after " + expected[i]);
		}
		assertTrue(getApp().isSaved(), "the document is not marked modified");
		assertSame(storeBefore, snapshot, "the reference and the store are unchanged (SEP-7)");
		BSplineFitResult limited = results.get(2).getFit();
		assertNotNull(limited);
		assertTrue(limited.bestIndicator() > 0 && limited.bestIndicatorControlPoints() > 0,
				"the best indicator and its point count are reported");
		assertEquals(expected.length, report.entries().size(), "session report, in memory");
		getKernel().undo();
		assertEquals(DxfReferenceResolver.State.NO_CEDG_REPRESENTATION, state(quarter));

		reload();
		assertFalse(getApp().getXML().contains("approximationProvenance"),
				"nothing of a failure survives save and reopen");
	}

	@Test
	void sessionReportKeepsTheLastHundredEntries() {
		DxfStoredReference quarter = store(DxfTestFiles.quarter()).get(0);
		for (int i = 0; i < DxfConversionSessionReport.CAPACITY + 5; i++) {
			service().approximate(quarter.id(), 0, 1e-3, 128, BSplineFitMonitor.NONE);
		}
		assertEquals(DxfConversionSessionReport.CAPACITY, report.entries().size());
		report.clear();
		assertTrue(report.entries().isEmpty());
	}

	@Test
	void sep8TheConstructionDoesNotDependOnTheReference() {
		DxfStoredReference cubic = store(DxfTestFiles.cubic()).get(0);
		DxfConversionResult result = service().convert(cubic.id());
		assertTrue(result.isSuccess(), result::toString);
		String digest = inspect(result).getCurrentDefinitionDigest();
		snapshot = DxfReferenceStoreSnapshot.EMPTY;
		assertTrue(lookup(result.getCurveLabel()).isDefined());
		assertEquals(digest, inspect(result).getCurrentDefinitionDigest(),
				"removing the reference changes nothing in the construction");
		assertEquals(1, namingCount(cubic), "the block still names it (orphan provenance)");
		for (GeoElement input : lookup(result.getCurveLabel()).getParentAlgorithm().getInput()) {
			assertTrue(input.isAuxiliaryObject(), "inputs are auxiliary objects");
		}
	}
}
