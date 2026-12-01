/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.batch;

/**
 * Estimate and memory admission of {@code cedg-dxf-batch-import/v1} (sections 5.3, 12.9 and
 * 15.2; author decision DB-32). Pure: every input is explicit.
 *
 * <p>The duration model is the I1 calibration in a real product window on the reference
 * workstation (BT-35, BT-59; candidate report, section 9): one term per step of the batch,
 * each fitted by least squares on the measured steps of a fresh product process, with
 * {@code N_b} the batch objects, {@code n_c} the curves and {@code N_0} the objects of the
 * receiving document. Fixed costs (auxiliary host, recovery archive and its verification in a
 * separate process, critical section) dominate a small batch; the confirmation
 * {@code a * N_b + b * n_c * N_b + c * n_c * N_0} and the preparation dominate a large one. The
 * range is widened to at least the out-of-sample spread. It is an estimate, never a guarantee,
 * and never a cause of refusal; the time of the approximations is not modelled, so their
 * presence makes the estimate state that part as not reliably predictable instead of
 * inventing a figure.</p>
 *
 * <p>The memory admission refuses only when the predicted transient peak, widened by the
 * measured margin, does not fit in the heap available to the application: no fixed fraction
 * of the heap and no numeric object limit (DB-12 as corrected in N2). The S0-R3 peak model is
 * kept: in the product window it refused every measured case whose batch, Undo or Redo could
 * not complete, with a wide margin (candidate report, section 9.3).</p>
 */
public final class DxfBatchEstimate {

	/** Creation and release of the auxiliary host, recovery-archive write, E_begin, ms. */
	public static final double FIXED_MS = 440;
	/** Preparation in the auxiliary host: fixed part, ms. */
	public static final double PREPARATION_FIXED_MS = 260;
	/** Preparation per batch object, ms. */
	public static final double PREPARATION_A_MS = 0.123;
	/** Preparation per curve and batch object, ms. */
	public static final double PREPARATION_B_MS = 8.1e-4;
	/** Confirmation in the window (creation and self-check): fixed part, ms. */
	public static final double CONFIRMATION_FIXED_MS = 320;
	/** Confirmation per batch object, ms. */
	public static final double A_MS = 0.349;
	/** Confirmation per curve and batch object, ms. */
	public static final double B_MS = 8.3e-4;
	/** Confirmation per curve and document object, ms. */
	public static final double C_MS = 3.3e-4;
	/** Verification of the recovery archive in a separate process: start, ms. */
	public static final double VERIFICATION_FIXED_MS = 1490;
	/** Verification of the recovery archive per document object, ms. */
	public static final double VERIFICATION_MS_PER_OBJECT = 0.57;
	/** Synchronous Undo record of the critical section: fixed part, ms. */
	public static final double RECORD_FIXED_MS = 20;
	/** Synchronous Undo record per resulting object, ms. */
	public static final double RECORD_MS_PER_OBJECT = 0.0104;
	/** Divided refresh of the views and the Construction Protocol: fixed part, ms. */
	public static final double REFRESH_FIXED_MS = 145;
	/** Divided refresh per batch object, ms. */
	public static final double REFRESH_MS_PER_OBJECT = 0.30;
	/** Events between the steps and the slices: fixed part, ms. */
	public static final double SCHEDULING_FIXED_MS = 138;
	/** Events between the steps and the slices per resulting object, ms. */
	public static final double SCHEDULING_MS_PER_OBJECT = 0.067;
	/**
	 * Native reload (each later Undo or Redo) per document object, ms, calibrated on documents
	 * of points and dependent circles; it grows with the document by
	 * {@link #DOCUMENT_RELOAD_GROWTH_MS} per object and simpler objects reload faster.
	 */
	public static final double DOCUMENT_RELOAD_MS = 0.90;
	/** Growth of the per-object reload cost of the document per document object, ms. */
	public static final double DOCUMENT_RELOAD_GROWTH_MS = 2.7e-5;
	/** Native reload per batch object, ms. */
	public static final double BATCH_RELOAD_MS = 0.45;
	/** Growth of the per-object reload cost of the batch per batch object, ms. */
	public static final double BATCH_RELOAD_GROWTH_MS = 9e-6;
	/** Lower factor of the range (out-of-sample spread, widened). */
	public static final double LOW_FACTOR = 0.8;
	/** Upper factor of the range (out-of-sample spread, widened). */
	public static final double HIGH_FACTOR = 1.3;
	/** Live heap per document object, bytes (S0-R3). */
	public static final long RETAINED_BYTES_PER_OBJECT = 4608;
	/** Transient peak of a native load relative to the retained heap (S0-R3: 3.6 to 3.8). */
	public static final double LOAD_PEAK_FACTOR = 3.8;
	/** Measured margin of the model (largest out-of-sample ratio, 1.20). */
	public static final double MEMORY_MARGIN = 1.2;

	/** Counts known before any mutation. */
	public static final class Counts {
		final int admitted;
		final int notAdmitted;
		final int conversions;
		final int approximations;
		final int keptOnly;
		final long batchObjects;
		final int curves;
		final long documentObjects;
		final boolean approximationsComputed;
		final double toleranceLow;
		final double toleranceHigh;
		final long batchObjectsLow;

		/**
		 * Counts whose batch objects are known exactly, or whose lower bound is the upper one.
		 *
		 * @param admitted admitted references
		 * @param notAdmitted entities not admitted by the reader
		 * @param conversions predicted exact conversions
		 * @param approximations predicted approximations
		 * @param keptOnly entities that stay references only
		 * @param batchObjects resulting batch objects {@code N_b} (upper bound before step 3)
		 * @param curves resulting curves {@code n_c}
		 * @param documentObjects objects of the receiving document {@code N_0}
		 * @param approximationsComputed whether the fits are already known (after step 3)
		 * @param toleranceLow smallest per-reference tolerance, model units (NaN: none)
		 * @param toleranceHigh largest per-reference tolerance, model units (NaN: none)
		 */
		public Counts(int admitted, int notAdmitted, int conversions, int approximations,
				int keptOnly, long batchObjects, int curves, long documentObjects,
				boolean approximationsComputed, double toleranceLow, double toleranceHigh) {
			this(admitted, notAdmitted, conversions, approximations, keptOnly, batchObjects,
					batchObjects, curves, documentObjects, approximationsComputed, toleranceLow,
					toleranceHigh);
		}

		/**
		 * @param admitted admitted references
		 * @param notAdmitted entities not admitted by the reader
		 * @param conversions predicted exact conversions
		 * @param approximations predicted approximations
		 * @param keptOnly entities that stay references only
		 * @param batchObjectsLow lower bound of the resulting batch objects (before step 3, each
		 *            approximation counted with the fewest control points of its degree)
		 * @param batchObjects resulting batch objects {@code N_b} (upper bound before step 3)
		 * @param curves resulting curves {@code n_c}
		 * @param documentObjects objects of the receiving document {@code N_0}
		 * @param approximationsComputed whether the fits are already known (after step 3)
		 * @param toleranceLow smallest per-reference tolerance, model units (NaN: none)
		 * @param toleranceHigh largest per-reference tolerance, model units (NaN: none)
		 */
		public Counts(int admitted, int notAdmitted, int conversions, int approximations,
				int keptOnly, long batchObjectsLow, long batchObjects, int curves,
				long documentObjects, boolean approximationsComputed, double toleranceLow,
				double toleranceHigh) {
			this.batchObjectsLow = Math.min(batchObjectsLow, batchObjects);
			this.admitted = admitted;
			this.notAdmitted = notAdmitted;
			this.conversions = conversions;
			this.approximations = approximations;
			this.keptOnly = keptOnly;
			this.batchObjects = batchObjects;
			this.curves = curves;
			this.documentObjects = documentObjects;
			this.approximationsComputed = approximationsComputed;
			this.toleranceLow = toleranceLow;
			this.toleranceHigh = toleranceHigh;
		}

		/** @return admitted references */
		public int admittedCount() {
			return admitted;
		}

		/** @return entities not admitted by the reader */
		public int notAdmittedCount() {
			return notAdmitted;
		}

		/** @return predicted exact conversions */
		public int conversionCount() {
			return conversions;
		}

		/** @return predicted approximations */
		public int approximationCount() {
			return approximations;
		}

		/** @return entities that stay references only */
		public int keptCount() {
			return keptOnly;
		}

		/** @return resulting batch objects */
		public long batchObjectCount() {
			return batchObjects;
		}

		/** @return objects of the receiving document */
		public long documentObjectCount() {
			return documentObjects;
		}

		/** @return smallest per-reference tolerance, model units (NaN: none) */
		public double toleranceLow() {
			return toleranceLow;
		}

		/** @return largest per-reference tolerance, model units (NaN: none) */
		public double toleranceHigh() {
			return toleranceHigh;
		}
	}

	private final Counts counts;
	private final double lowSeconds;
	private final double highSeconds;
	private final double afterConfirmationSeconds;
	private final boolean approximationTimeUnpredictable;
	private final double undoRedoSeconds;
	private final long predictedPeakBytes;
	private final long availableBytes;
	private final double projectedSeconds;
	private final double previousHighSeconds;

	private DxfBatchEstimate(Counts counts, double lowSeconds, double highSeconds,
			double afterConfirmationSeconds, boolean approximationTimeUnpredictable,
			double undoRedoSeconds, long predictedPeakBytes, long availableBytes,
			double projectedSeconds, double previousHighSeconds) {
		this.counts = counts;
		this.lowSeconds = lowSeconds;
		this.highSeconds = highSeconds;
		this.afterConfirmationSeconds = afterConfirmationSeconds;
		this.approximationTimeUnpredictable = approximationTimeUnpredictable;
		this.undoRedoSeconds = undoRedoSeconds;
		this.predictedPeakBytes = predictedPeakBytes;
		this.availableBytes = availableBytes;
		this.projectedSeconds = projectedSeconds;
		this.previousHighSeconds = previousHighSeconds;
	}

	/**
	 * DB-32 during the confirmation: the user accepted a projected duration of the whole batch
	 * above the upper bound accepted before.
	 *
	 * @param projected the projected duration of the batch, seconds
	 * @return an estimate equal to this one with its upper bound raised to the accepted
	 *         projection, widened like the range
	 */
	public DxfBatchEstimate withAcceptedProjection(double projected) {
		return new DxfBatchEstimate(counts, Math.max(lowSeconds, LOW_FACTOR * projected),
				Math.max(highSeconds, HIGH_FACTOR * projected), afterConfirmationSeconds,
				approximationTimeUnpredictable, undoRedoSeconds, predictedPeakBytes,
				availableBytes, projected, highSeconds);
	}

	/**
	 * @return the projected duration of the batch that made the user be asked again during
	 *         the confirmation (DB-32), or NaN for an estimate made before the confirmation
	 */
	public double projectedSeconds() {
		return projectedSeconds;
	}

	/**
	 * @return the upper bound the user had accepted before this new acceptance, or NaN for an
	 *         estimate made before the confirmation
	 */
	public double previousHighSeconds() {
		return previousHighSeconds;
	}

	/**
	 * @return the modelled duration of the steps after the confirmation (Undo record and
	 *         divided refresh), seconds: the part of a projection made during the confirmation
	 *         that has not run yet besides the confirmation itself
	 */
	public double afterConfirmationSeconds() {
		return afterConfirmationSeconds;
	}

	/**
	 * @param counts counts known before any mutation
	 * @param availableHeapBytes heap still available to the application
	 * @return the estimate
	 */
	public static DxfBatchEstimate of(Counts counts, long availableHeapBytes) {
		double nb = counts.batchObjects;
		double n0 = counts.documentObjects;
		boolean unpredictable = counts.approximations > 0 && !counts.approximationsComputed;
		double undoRedo = (n0 * (DOCUMENT_RELOAD_MS + DOCUMENT_RELOAD_GROWTH_MS * n0)
				+ nb * (BATCH_RELOAD_MS + BATCH_RELOAD_GROWTH_MS * nb)) / 1000.0;
		// the S0-R3 model, checked in the product window against the minimum heap at which the
		// batch, its Undo and its Redo complete: it refused every measured case that could not
		// complete and is conservative by 2 to 12 times (candidate report, section 9.3)
		long resulting = counts.documentObjects + counts.batchObjects;
		long peak = (long) Math.ceil(RETAINED_BYTES_PER_OBJECT * (double) resulting
				* LOAD_PEAK_FACTOR * MEMORY_MARGIN)
				+ RETAINED_BYTES_PER_OBJECT * counts.documentObjects;
		// before the fits the objects of an approximation lie between the fewest control
		// points of its degree and the point limit: the range spans both bounds
		return new DxfBatchEstimate(counts,
				LOW_FACTOR * totalMillis(counts.batchObjectsLow, counts) / 1000.0,
				HIGH_FACTOR * totalMillis(nb, counts) / 1000.0, finalMillis(nb, counts) / 1000.0,
				unpredictable, undoRedo, peak, availableHeapBytes, Double.NaN, Double.NaN);
	}

	/**
	 * The remaining duration of the confirmation (section 5.3 {@code CONFIRMING}, DB-32): the
	 * shape of the model, in which the cost of each created object grows with the objects
	 * created before it (the {@code b * n_c * N_b} term), scaled by the cost per object measured
	 * over the latest slices. A proportional projection from the start of the confirmation
	 * underestimates a large confirmation (2.6 times at a fifth of 16 000 objects in the I1
	 * calibration) and overestimates its cold first slices.
	 *
	 * @param createdObjects batch objects created so far
	 * @param totalObjects batch objects of the confirmation
	 * @param curves curves of the confirmation
	 * @param documentObjects objects of the receiving document
	 * @param measuredMsPerObject cost per object measured over the latest slices, ms
	 * @param measuredAtObjects batch objects created at the middle of that measurement
	 * @return projected remaining duration of the confirmation, seconds
	 */
	public static double remainingConfirmationSeconds(double createdObjects, double totalObjects,
			int curves, long documentObjects, double measuredMsPerObject,
			double measuredAtObjects) {
		if (totalObjects <= 0 || createdObjects >= totalObjects) {
			return 0;
		}
		double x = Math.max(0, createdObjects);
		double growth = 2 * B_MS * curves / totalObjects;
		double document = C_MS * curves * (double) documentObjects / totalObjects;
		double modelled = A_MS + growth * Math.max(0, measuredAtObjects) + document;
		double remaining = (A_MS + document) * (totalObjects - x)
				+ growth / 2 * (totalObjects * totalObjects - x * x);
		return measuredMsPerObject / modelled * remaining / 1000.0;
	}

	/** Undo record and divided refresh after the confirmation, ms. */
	private static double finalMillis(double nb, Counts counts) {
		return RECORD_FIXED_MS + RECORD_MS_PER_OBJECT * (counts.documentObjects + nb)
				+ REFRESH_FIXED_MS + REFRESH_MS_PER_OBJECT * nb;
	}

	/** The modelled duration of the whole batch for {@code nb} batch objects, ms. */
	private static double totalMillis(double nb, Counts counts) {
		double nc = counts.curves;
		double n0 = counts.documentObjects;
		double preparationMs = PREPARATION_FIXED_MS + PREPARATION_A_MS * nb
				+ PREPARATION_B_MS * nc * nb;
		double confirmationMs = CONFIRMATION_FIXED_MS + A_MS * nb + B_MS * nc * nb
				+ C_MS * nc * n0;
		double recoveryMs = VERIFICATION_FIXED_MS + VERIFICATION_MS_PER_OBJECT * n0;
		double otherMs = FIXED_MS + SCHEDULING_FIXED_MS + SCHEDULING_MS_PER_OBJECT * (n0 + nb);
		return preparationMs + confirmationMs + recoveryMs + finalMillis(nb, counts) + otherMs;
	}

	/** @return counts */
	public Counts counts() {
		return counts;
	}

	/** @return lower end of the duration range, seconds (modelled parts only) */
	public double lowSeconds() {
		return lowSeconds;
	}

	/** @return upper end of the duration range, seconds (modelled parts only) */
	public double highSeconds() {
		return highSeconds;
	}

	/** @return whether the time of the approximations cannot be predicted reliably */
	public boolean isApproximationTimeUnpredictable() {
		return approximationTimeUnpredictable;
	}

	/** @return predicted latency of each later Undo or Redo of the resulting document, seconds */
	public double undoRedoSeconds() {
		return undoRedoSeconds;
	}

	/** @return predicted transient peak, bytes, widened by the margin */
	public long predictedPeakBytes() {
		return predictedPeakBytes;
	}

	/** @return heap available when the estimate was made, bytes */
	public long availableBytes() {
		return availableBytes;
	}

	/** @return whether the memory admission refuses the batch before any mutation */
	public boolean exceedsMemory() {
		return predictedPeakBytes > availableBytes;
	}

	/** @return whether a memory warning is shown (margin smaller than the prediction) */
	public boolean memoryWarning() {
		return !exceedsMemory() && predictedPeakBytes * 2 > availableBytes;
	}

	/**
	 * DB-32: a later estimate above the accepted upper bound asks again.
	 *
	 * @param accepted the estimate the user accepted
	 * @return whether this estimate exceeds its upper bound
	 */
	public boolean exceeds(DxfBatchEstimate accepted) {
		return highSeconds > accepted.highSeconds
				|| approximationTimeUnpredictable && !accepted.approximationTimeUnpredictable;
	}
}
