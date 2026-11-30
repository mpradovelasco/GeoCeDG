/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.batch;

/**
 * Estimate and memory admission of {@code cedg-dxf-batch-import/v1} (sections 5.3, 12.9 and
 * 15.2; author decision DB-32). Pure: every input is explicit.
 *
 * <p>The duration model is that measured in S0-R3 on one workstation (creation
 * {@code a * N_b + b * n_c * N_b + c * n_c * N_0}, self-check +15 percent, native load of a
 * document about {@link #LOAD_MS_PER_OBJECT} ms per object, Undo record about
 * {@link #RECORD_MS_PER_OBJECT} ms per object), widened to at least the out-of-sample spread.
 * It is an estimate, never a guarantee, and never a cause of refusal; the time of the
 * approximations is not modelled, so their presence makes the estimate state that part as
 * not reliably predictable instead of inventing a figure. The source of the coefficients is
 * reported so that the interface can say whether the product calibration is still pending.</p>
 *
 * <p>The memory admission refuses only when the predicted transient peak, widened by the
 * measured margin, does not fit in the heap available to the application: no fixed fraction
 * of the heap and no numeric object limit (DB-12 as corrected in N2).</p>
 */
public final class DxfBatchEstimate {

	/** S0-R3 creation coefficient per object, milliseconds. */
	public static final double A_MS = 0.168;
	/** S0-R3 creation coefficient per curve and batch object, milliseconds. */
	public static final double B_MS = 8.9e-4;
	/** S0-R3 creation coefficient per curve and document object, milliseconds. */
	public static final double C_MS = 1.87e-3;
	/** Self-check share of the creation. */
	public static final double SELF_CHECK_FACTOR = 1.15;
	/** Native load of a document per object (S0-R3 Undo and Redo of large documents). */
	public static final double LOAD_MS_PER_OBJECT = 0.45;
	/** Synchronous Undo record per object (S0-R3). */
	public static final double RECORD_MS_PER_OBJECT = 0.015;
	/** Lower factor of the range (out-of-sample spread 0.84, widened). */
	public static final double LOW_FACTOR = 0.8;
	/** Upper factor of the range (out-of-sample spread 1.20, widened). */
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

		/**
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
	private final double confirmationHighSeconds;
	private final boolean approximationTimeUnpredictable;
	private final double undoRedoSeconds;
	private final long predictedPeakBytes;
	private final long availableBytes;
	private final double projectedConfirmationSeconds;
	private final double previousConfirmationHighSeconds;

	private DxfBatchEstimate(Counts counts, double lowSeconds, double highSeconds,
			double confirmationHighSeconds, boolean approximationTimeUnpredictable,
			double undoRedoSeconds, long predictedPeakBytes, long availableBytes,
			double projectedConfirmationSeconds, double previousConfirmationHighSeconds) {
		this.counts = counts;
		this.lowSeconds = lowSeconds;
		this.highSeconds = highSeconds;
		this.confirmationHighSeconds = confirmationHighSeconds;
		this.approximationTimeUnpredictable = approximationTimeUnpredictable;
		this.undoRedoSeconds = undoRedoSeconds;
		this.predictedPeakBytes = predictedPeakBytes;
		this.availableBytes = availableBytes;
		this.projectedConfirmationSeconds = projectedConfirmationSeconds;
		this.previousConfirmationHighSeconds = previousConfirmationHighSeconds;
	}

	/**
	 * @param projectedSeconds a projection made during the confirmation
	 * @return an estimate equal to this one with its confirmation bound raised to the
	 *         accepted projection (DB-32: the user accepted it)
	 */
	public DxfBatchEstimate withAcceptedConfirmation(double projectedSeconds) {
		double bound = Math.max(confirmationHighSeconds, HIGH_FACTOR * projectedSeconds);
		return new DxfBatchEstimate(counts, lowSeconds, Math.max(highSeconds, bound), bound,
				approximationTimeUnpredictable, undoRedoSeconds, predictedPeakBytes,
				availableBytes, projectedSeconds, confirmationHighSeconds);
	}

	/**
	 * @return the projected duration of the confirmation that made the user be asked again
	 *         during it (DB-32), or NaN for an estimate made before the confirmation
	 */
	public double projectedConfirmationSeconds() {
		return projectedConfirmationSeconds;
	}

	/**
	 * @return the upper bound of the confirmation the user had accepted before this new
	 *         acceptance, or NaN for an estimate made before the confirmation
	 */
	public double previousConfirmationHighSeconds() {
		return previousConfirmationHighSeconds;
	}

	/** @return upper end of the confirmation part of the range, seconds */
	public double confirmationHighSeconds() {
		return confirmationHighSeconds;
	}

	/**
	 * @param counts counts known before any mutation
	 * @param availableHeapBytes heap still available to the application
	 * @return the estimate
	 */
	public static DxfBatchEstimate of(Counts counts, long availableHeapBytes) {
		double nb = counts.batchObjects;
		double nc = counts.curves;
		double n0 = counts.documentObjects;
		double preparationMs = (A_MS * nb + B_MS * nc * nb) * SELF_CHECK_FACTOR;
		double confirmationMs = (A_MS * nb + B_MS * nc * nb + C_MS * nc * n0) * SELF_CHECK_FACTOR;
		double recoveryMs = LOAD_MS_PER_OBJECT * n0;
		double finalMs = RECORD_MS_PER_OBJECT * (n0 + nb);
		double totalMs = preparationMs + confirmationMs + recoveryMs + finalMs;
		boolean unpredictable = counts.approximations > 0 && !counts.approximationsComputed;
		double undoRedo = LOAD_MS_PER_OBJECT * (n0 + nb) / 1000.0;
		long resulting = counts.documentObjects + counts.batchObjects;
		long peak = (long) Math.ceil(RETAINED_BYTES_PER_OBJECT * (double) resulting
				* LOAD_PEAK_FACTOR * MEMORY_MARGIN)
				+ RETAINED_BYTES_PER_OBJECT * counts.documentObjects;
		return new DxfBatchEstimate(counts, LOW_FACTOR * totalMs / 1000.0,
				HIGH_FACTOR * totalMs / 1000.0, HIGH_FACTOR * confirmationMs / 1000.0,
				unpredictable, undoRedo, peak, availableHeapBytes, Double.NaN, Double.NaN);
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
