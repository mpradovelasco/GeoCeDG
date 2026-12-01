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
		DxfBatchEstimate raised = estimate.withAcceptedProjection(estimate.highSeconds() * 10);
		assertTrue(raised.highSeconds() > estimate.highSeconds());
		assertEquals(DxfBatchEstimate.HIGH_FACTOR * estimate.highSeconds() * 10,
				raised.highSeconds(), 1e-9, "widened like the range");
		// I1, S5: a new acceptance carries its projection and the bound accepted before
		assertTrue(Double.isNaN(estimate.projectedSeconds()));
		assertTrue(Double.isNaN(estimate.previousHighSeconds()));
		assertEquals(estimate.highSeconds() * 10, raised.projectedSeconds());
		assertEquals(estimate.highSeconds(), raised.previousHighSeconds());
		assertTrue(estimate.afterConfirmationSeconds() > 0
				&& estimate.afterConfirmationSeconds() < estimate.lowSeconds());
	}

	/**
	 * BT-35 (I1 calibration in a real product window, candidate report section 9): every
	 * measured duration of a whole batch, those that fitted the model and those kept out of
	 * the fit, lies in the range the estimate shows; the predicted Undo/Redo latency is within
	 * the measured spread. Rows: batch objects, curves, document objects, seconds.
	 */
	@Test
	void theCalibratedRangeContainsTheRealWindowMeasurements() {
		double[][] durations = {
				// fitted: polynomial P6 references into an empty document
				{500, 50, 0, 3.170}, {500, 50, 0, 3.281}, {1000, 100, 0, 4.139},
				{2000, 200, 0, 5.672}, {2000, 200, 0, 5.578}, {4000, 400, 0, 9.228},
				{4000, 400, 0, 9.196}, {8000, 800, 0, 19.536}, {8000, 800, 0, 19.959},
				{16000, 1600, 0, 60.289},
				// fitted: into documents of points and dependent circles; mixes with fits
				{2000, 200, 2000, 7.171}, {2000, 200, 5000, 8.945}, {4000, 400, 10000, 17.562},
				{1000, 100, 20000, 18.351}, {5702, 200, 0, 9.027}, {2848, 100, 0, 5.733},
				{5702, 200, 5000, 13.876},
				// not fitted: documents built object by object (a warmer process)
				{2000, 200, 2000, 7.907}, {11448, 400, 2000, 23.891},
				// out of sample
				{750, 75, 0, 3.824}, {1500, 150, 0, 4.716}, {3000, 300, 0, 7.358},
				{6000, 600, 0, 14.355}, {12000, 1200, 0, 36.660}, {3000, 300, 3000, 9.488},
				{1500, 150, 15000, 14.972}, {8600, 300, 0, 13.879}, {4300, 150, 8000, 13.921},
				// out of sample, with the re-acceptance against the accepted upper bound
				{500, 50, 0, 3.238}, {750, 75, 0, 3.504}, {1000, 100, 0, 3.904},
				{1500, 150, 0, 4.991}, {2500, 250, 0, 6.638}, {2848, 100, 0, 5.687}};
		for (double[] row : durations) {
			DxfBatchEstimate estimate = DxfBatchEstimate.of(new DxfBatchEstimate.Counts(
					(int) row[1], 0, (int) row[1], 0, 0, (long) row[0], (int) row[1],
					(long) row[2], true, Double.NaN, Double.NaN), Long.MAX_VALUE / 4);
			String where = java.util.Arrays.toString(row) + " in [" + estimate.lowSeconds()
					+ ", " + estimate.highSeconds() + "]";
			assertTrue(estimate.lowSeconds() <= row[3] && row[3] <= estimate.highSeconds(),
					where);
		}
		// later Undo or Redo of the resulting document: document objects, batch objects, the
		// slower of the measured Undo and Redo
		double[][] reloads = {{0, 16000, 9.437}, {0, 12000, 6.504}, {2000, 2000, 2.659},
				{5000, 2000, 6.142}, {10000, 4000, 14.796}, {20000, 1000, 31.667},
				{3000, 3000, 4.211}, {15000, 1500, 22.029}, {8000, 4300, 11.276}};
		for (double[] row : reloads) {
			double predicted = DxfBatchEstimate.of(new DxfBatchEstimate.Counts(1, 0, 1, 0, 0,
					(long) row[1], 1, (long) row[0], true, Double.NaN, Double.NaN),
					Long.MAX_VALUE / 4).undoRedoSeconds();
			double ratio = row[2] / predicted;
			assertTrue(ratio > 0.8 && ratio < 1.25, java.util.Arrays.toString(row) + " ratio "
					+ ratio);
		}
	}

	/**
	 * Section 15.2 (I1, candidate report section 9.3): the S0-R3 memory model checked against
	 * the minimum heap in the product window. Where the batch, its Undo and its Redo did not all
	 * complete, the admission refuses with the heap the batch measured as available; where they
	 * completed, the prediction is at least the available heap of the smallest heap that
	 * sufficed (so any smaller heap of the measured grid is refused); with the product's default
	 * heap no calibration batch is refused.
	 */
	@Test
	void theMemoryAdmissionRefusesWhereTheWindowRanOutOfHeap() {
		long mib = 1L << 20;
		// batch objects, document objects, available MiB at the estimate
		long[][] incomplete = {{1000, 20000, 29}};
		long[][] sufficient = {{8000, 0, 81}, {16000, 0, 151}, {1000, 20000, 42}};
		for (long[] row : incomplete) {
			assertTrue(memory(row[0], row[1], row[2] * mib).exceedsMemory(),
					java.util.Arrays.toString(row));
		}
		for (long[] row : sufficient) {
			DxfBatchEstimate estimate = memory(row[0], row[1], row[2] * mib);
			assertTrue(estimate.predictedPeakBytes() >= row[2] * mib,
					java.util.Arrays.toString(row) + " predicted "
							+ (estimate.predictedPeakBytes() / mib) + " MiB");
			assertFalse(memory(row[0], row[1], 7900 * mib).exceedsMemory(),
					"default heap: " + java.util.Arrays.toString(row));
		}
	}

	/**
	 * DB-32 during the confirmation (I1, candidate report section 9.2): the remaining duration
	 * follows the model's growth scaled by the measured rate. On two recorded real-window
	 * confirmations, measured over three slices around a fifth of the entities, it projects the
	 * end within 20 percent (14 percent low and 0.5 percent high), where the proportional
	 * projection said 38 percent of the 16 000-object confirmation.
	 */
	@Test
	void theConfirmationProjectionFollowsTheModelsGrowth() {
		assertEquals(0.0, DxfBatchEstimate.remainingConfirmationSeconds(500, 500, 50, 0, 1, 250));
		// a measured rate equal to the model's gives the model's remaining duration
		double model = DxfBatchEstimate.A_MS + 2 * DxfBatchEstimate.B_MS * 50 / 500.0 * 100;
		assertEquals((DxfBatchEstimate.A_MS * 400
				+ DxfBatchEstimate.B_MS * 50 / 500.0 * (500.0 * 500 - 100 * 100)) / 1000,
				DxfBatchEstimate.remainingConfirmationSeconds(100, 500, 50, 0, model, 100), 1e-12);
		// {objects, curves, window start (entities, ms), window end (entities, ms), measured end}
		double[][] recorded = {{16000, 1600, 280, 1995, 320, 2321, 30585},
				{12000, 1200, 199, 1455, 243, 1783, 17099}};
		for (double[] row : recorded) {
			double rate = (row[5] - row[3]) / (10 * (row[4] - row[2]));
			double end = row[5] / 1000 + DxfBatchEstimate.remainingConfirmationSeconds(
					10 * row[4], row[0], (int) row[1], 0, rate, 10 * (row[2] + row[4]) / 2);
			double ratio = end / (row[6] / 1000);
			assertTrue(ratio > 0.8 && ratio < 1.2, java.util.Arrays.toString(row) + " " + ratio);
		}
		double proportional = 2321.0 * 1600 / 320 / 30585;
		assertTrue(proportional < 0.4, "proportional " + proportional);
	}

	private static DxfBatchEstimate memory(long batchObjects, long documentObjects,
			long available) {
		return DxfBatchEstimate.of(new DxfBatchEstimate.Counts(1, 0, 1, 0, 0, batchObjects,
				(int) (batchObjects / 10), documentObjects, true, Double.NaN, Double.NaN),
				available);
	}

	/**
	 * Section 15.1 before the fits: the range spans the fewest control points of each
	 * approximation and the point limit, so it is wider than with either count alone.
	 */
	@Test
	void unknownApproximationsWidenTheRangeBetweenTheirBounds() {
		DxfBatchEstimate.Counts upper = new DxfBatchEstimate.Counts(300, 0, 100, 200, 0,
				1000 + 200 * 132L, 300, 0, false, 1e-4, 2e-4);
		DxfBatchEstimate.Counts bounded = new DxfBatchEstimate.Counts(300, 0, 100, 200, 0,
				1000 + 200 * 8L, 1000 + 200 * 132L, 300, 0, false, 1e-4, 2e-4);
		DxfBatchEstimate wide = DxfBatchEstimate.of(bounded, Long.MAX_VALUE / 4);
		DxfBatchEstimate high = DxfBatchEstimate.of(upper, Long.MAX_VALUE / 4);
		assertTrue(wide.lowSeconds() < high.lowSeconds(), "lower end from the fewest points");
		assertEquals(high.highSeconds(), wide.highSeconds(), "upper end from the point limit");
		assertEquals(high.predictedPeakBytes(), wide.predictedPeakBytes(),
				"the memory admission keeps the upper bound");
		assertTrue(wide.isApproximationTimeUnpredictable());
	}
}
