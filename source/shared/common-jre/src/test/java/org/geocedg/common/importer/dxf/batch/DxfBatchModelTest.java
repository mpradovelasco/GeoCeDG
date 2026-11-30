/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.batch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfFileProvenance;
import org.geocedg.common.importer.dxf.DxfImportLimits;
import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfSplineReader;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.approximation.DxfConversionCause;
import org.geocedg.common.importer.dxf.approximation.DxfConversionOffer;
import org.geocedg.common.math.bspline.BSplineData;
import org.geocedg.common.math.bspline.BSplineFitMonitor;
import org.geocedg.common.math.bspline.BSplineParamLsq;
import org.geocedg.common.math.bspline.BSplineParamLsqConstants;
import org.junit.jupiter.api.Test;

/**
 * Pure batch model of {@code cedg-dxf-batch-import/v1} (sections 6, 9, 12.9, 15): options,
 * effective tolerance (BT-24), classification and exact object count (BT-28), and the estimate
 * with its uncertainty and memory admission (BT-55, BT-66).
 */
class DxfBatchModelTest {

	private static final String HEADER = "0\nSECTION\n2\nHEADER\n9\n$ACADVER\n1\nAC1015\n9\n"
			+ "$INSUNITS\n70\n4\n0\nENDSEC\n0\nSECTION\n2\nENTITIES\n";

	/** A clamped uniform spline; weights null for a polynomial one. */
	private static String spline(String handle, int q, int c, double[] weights, double dx) {
		StringBuilder s = new StringBuilder();
		s.append("0\nSPLINE\n5\n").append(handle).append("\n8\nL0\n70\n")
				.append(weights == null ? 8 : 12).append("\n71\n").append(q).append("\n72\n")
				.append(c + q + 1).append("\n73\n").append(c).append('\n');
		int interior = c - q - 1;
		for (int i = 0; i <= q; i++) {
			s.append("40\n0\n");
		}
		for (int i = 1; i <= interior; i++) {
			s.append("40\n").append((double) i / (interior + 1)).append('\n');
		}
		for (int i = 0; i <= q; i++) {
			s.append("40\n1\n");
		}
		if (weights != null) {
			for (int i = 0; i < c; i++) {
				s.append("41\n").append(weights[i % weights.length]).append('\n');
			}
		}
		for (int i = 0; i < c; i++) {
			s.append("10\n").append(dx + i).append("\n20\n").append(i % 2 == 0 ? 0 : 1.5)
					.append("\n30\n0\n");
		}
		return s.toString();
	}

	private static DxfImportReport read(String entities) {
		String text = HEADER + entities + "0\nENDSEC\n0\nEOF\n";
		return DxfSplineReader.read(text.getBytes(StandardCharsets.US_ASCII), "model.dxf",
				DxfAffineTransform.IDENTITY, DxfFileProvenance.UNSPECIFIED_MODEL_UNIT,
				DxfImportLimits.DEFAULT);
	}

	private static List<DxfStoredReference> stored(DxfImportReport report) {
		SecureRandom random = new SecureRandom();
		Set<DxfReferenceId> used = new HashSet<>();
		List<DxfStoredReference> out = new ArrayList<>();
		for (DxfSplineReference record : report.records()) {
			DxfReferenceId id = DxfReferenceId.mint(random, used::contains);
			used.add(id);
			out.add(DxfStoredReference.admitted(id, record));
		}
		return out;
	}

	private static final double[] UNEQUAL = {1.0, 0.7071067811865476};

	@Test
	void relativeToleranceWithTheDefaultFactorIsTheAxD6ProposalBitForBit() {
		DxfImportReport report = read(spline("A1", 3, 6, null, 0)
				+ spline("A2", 2, 8, UNEQUAL, 300) + spline("A3", 3, 40, UNEQUAL, 900));
		DxfBatchOptions options = DxfBatchOptions.defaults().withApproximation(true);
		for (DxfSplineReference record : report.records()) {
			BSplineData data = record.data();
			DxfBatchTolerance tolerance = DxfBatchTolerance.of(data, options);
			assertNull(tolerance.failure());
			assertEquals(Double.doubleToRawLongBits(BSplineParamLsq.proposedTolerance(data,
					BSplineParamLsqConstants.V1)), Double.doubleToRawLongBits(tolerance.tolerance()));
			assertEquals(BSplineParamLsq.floorDecidesProposal(data, BSplineParamLsqConstants.V1),
					tolerance.floorDecides());
		}
		BSplineData first = report.records().get(0).data();
		double edited = DxfBatchTolerance.of(first, options.withRelativeTolerance(1e-3))
				.tolerance();
		assertEquals(Math.max(1e-3 * BSplineParamLsq.controlPolygonDiagonal(first),
				BSplineParamLsqConstants.V1.proposalFloorMultiple()
						* BSplineParamLsq.numericalFloor(first, BSplineParamLsqConstants.V1)),
				edited, 0.0);
	}

	@Test
	void absoluteToleranceIsCheckedAgainstTheFloor() {
		BSplineData data = read(spline("B1", 3, 6, null, 0)).records().get(0).data();
		DxfBatchOptions options = DxfBatchOptions.defaults().withApproximation(true);
		assertEquals(DxfConversionCause.TOLERANCE_BELOW_NUMERICAL_FLOOR,
				DxfBatchTolerance.of(data, options.withAbsoluteTolerance(1e-300)).failure());
		assertEquals(DxfConversionCause.TOLERANCE_INVALID,
				DxfBatchTolerance.of(data, options.withAbsoluteTolerance(Double.NaN)).failure());
		assertNull(DxfBatchTolerance.of(data, options.withAbsoluteTolerance(1e-3)).failure());
	}

	@Test
	void optionsAreValidatedBeforeRunning() {
		DxfBatchOptions defaults = DxfBatchOptions.defaults();
		assertEquals(DxfBatchOptions.Mode.REFERENCES_ONLY, defaults.mode());
		assertFalse(defaults.approximation(), "approximation off by default (DB-19)");
		assertEquals(3, defaults.degree());
		assertEquals(128, defaults.pointLimit());
		assertNull(defaults.invalidCause());
		DxfBatchOptions on = defaults.withApproximation(true);
		assertNull(on.invalidCause());
		assertEquals(DxfConversionCause.DEGREE_OUT_OF_RANGE, on.withDegree(0).invalidCause());
		assertEquals(DxfConversionCause.DEGREE_OUT_OF_RANGE, on.withDegree(8).invalidCause());
		assertEquals(DxfConversionCause.POINT_LIMIT_INVALID, on.withPointLimit(3).invalidCause());
		assertEquals(DxfConversionCause.POINT_LIMIT_INVALID, on.withPointLimit(129).invalidCause());
		assertEquals(DxfConversionCause.TOLERANCE_INVALID,
				on.withRelativeTolerance(0).invalidCause());
	}

	@Test
	void computationClassifiesAndCountsTheObjectsExactly() {
		DxfImportReport report = read(spline("C1", 3, 6, null, 0) + spline("C2", 3, 9, null, 300)
				+ spline("C3", 2, 8, UNEQUAL, 600));
		List<DxfStoredReference> added = stored(report);
		assertEquals(DxfConversionOffer.APPROXIMATE, DxfConversionOffer.of(
				added.get(2).reference()));
		DxfBatchComputation off = DxfBatchComputation.compute(added,
				DxfBatchOptions.defaults().withMode(DxfBatchOptions.Mode.REFERENCES_AND_CONSTRUCTIONS),
				BSplineFitMonitor.NONE);
		assertFalse(off.isCancelled());
		assertEquals(DxfBatchOutcome.CONVERTED, off.entities().get(0).outcome());
		assertEquals(DxfBatchOutcome.KEPT_APPROXIMATION_DISABLED, off.entities().get(2).outcome());
		assertEquals((6 + 4) + (9 + 4), off.objectCount(), "N_b = sum (c_i + 4)");
		DxfBatchComputation on = DxfBatchComputation.compute(added,
				DxfBatchOptions.defaults().withApproximation(true), BSplineFitMonitor.NONE);
		DxfBatchEntity approximated = on.entities().get(2);
		assertEquals(DxfBatchOutcome.APPROXIMATED, approximated.outcome());
		assertEquals(approximated.data().controlPointCount() + 4, approximated.objectCount());
		assertTrue(approximated.fit().residualMax() <= approximated.tolerance());
		assertTrue(approximated.fit().errorEstimate() <= approximated.tolerance());
		assertEquals(3, on.constructible().size());
	}

	@Test
	void computationStopsWhenCancelled() {
		DxfImportReport report = read(spline("D1", 3, 6, null, 0) + spline("D2", 3, 6, null, 300));
		DxfBatchComputation cancelled = DxfBatchComputation.compute(stored(report),
				DxfBatchOptions.defaults().withApproximation(true), () -> true);
		assertTrue(cancelled.isCancelled());
	}

	@Test
	void theEstimateStatesItsUncertaintyAndAdmitsMemoryOnly() {
		DxfBatchEstimate.Counts known = new DxfBatchEstimate.Counts(10, 1, 10, 0, 0, 100, 10, 5,
				true, Double.NaN, Double.NaN);
		DxfBatchEstimate estimate = DxfBatchEstimate.of(known, Long.MAX_VALUE / 4);
		assertFalse(estimate.isApproximationTimeUnpredictable());
		assertTrue(estimate.lowSeconds() > 0 && estimate.lowSeconds() < estimate.highSeconds());
		assertFalse(estimate.exceedsMemory(), "a duration is never a cause of refusal");
		DxfBatchEstimate.Counts unknown = new DxfBatchEstimate.Counts(10, 0, 5, 5, 0, 700, 10, 5,
				false, 1e-4, 2e-4);
		assertTrue(DxfBatchEstimate.of(unknown, Long.MAX_VALUE / 4)
				.isApproximationTimeUnpredictable(), "no invented figure for the fits");
		assertTrue(DxfBatchEstimate.of(known, 1).exceedsMemory(), "memory admission");
		DxfBatchEstimate bigger = DxfBatchEstimate.of(new DxfBatchEstimate.Counts(10, 0, 10, 0, 0,
				10_000, 10, 5_000, true, Double.NaN, Double.NaN), Long.MAX_VALUE / 4);
		assertTrue(bigger.exceeds(estimate), "a later estimate above the accepted bound");
		assertFalse(estimate.exceeds(bigger));
		DxfBatchEstimate raised = estimate.withAcceptedConfirmation(
				estimate.confirmationHighSeconds() * 10);
		assertTrue(raised.confirmationHighSeconds() > estimate.confirmationHighSeconds());
		// I1, S5: a new acceptance carries its projection and the bound accepted before
		assertTrue(Double.isNaN(estimate.projectedConfirmationSeconds()));
		assertTrue(Double.isNaN(estimate.previousConfirmationHighSeconds()));
		assertEquals(estimate.confirmationHighSeconds() * 10, raised.projectedConfirmationSeconds());
		assertEquals(estimate.confirmationHighSeconds(), raised.previousConfirmationHighSeconds());
	}
}
