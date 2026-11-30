/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.batch;

import java.util.ArrayList;
import java.util.List;

import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.approximation.DxfConversionCause;
import org.geocedg.common.importer.dxf.approximation.DxfConversionOffer;
import org.geocedg.common.importer.dxf.approximation.DxfReferenceConversionService;
import org.geocedg.common.math.bspline.BSplineExactConversion;
import org.geocedg.common.math.bspline.BSplineFitMonitor;
import org.geocedg.common.math.bspline.BSplineFitOutcome;
import org.geocedg.common.math.bspline.BSplineFitResult;

/**
 * Step 3 of {@code cedg-dxf-batch-import/v1} (section 12.2): the per-entity classification and
 * the pure computation of exact conversions and approximations, with the existing offer, the
 * existing exact conversion and the approved fitting method. Pure: no kernel, no document, any
 * thread; cancellable at entity or monitor-poll granularity.
 */
public final class DxfBatchComputation {

	private final List<DxfBatchEntity> entities;
	private final boolean cancelled;

	private DxfBatchComputation(List<DxfBatchEntity> entities, boolean cancelled) {
		this.entities = entities;
		this.cancelled = cancelled;
	}

	/**
	 * Classifies every admitted reference and computes its data.
	 *
	 * @param added references of the batch, in file order
	 * @param options batch options
	 * @param monitor cancellation (also passed to each fit)
	 * @return the entities, or a cancelled computation
	 */
	public static DxfBatchComputation compute(List<DxfStoredReference> added,
			DxfBatchOptions options, BSplineFitMonitor monitor) {
		List<DxfBatchEntity> out = new ArrayList<>();
		for (int i = 0; i < added.size(); i++) {
			if (monitor.isCancelled()) {
				return new DxfBatchComputation(out, true);
			}
			DxfStoredReference stored = added.get(i);
			DxfConversionOffer offer = DxfConversionOffer.of(stored.reference());
			DxfBatchEntity entity = new DxfBatchEntity(i, stored, offer);
			if (offer == DxfConversionOffer.CONVERT) {
				BSplineExactConversion conversion = BSplineExactConversion.convert(
						stored.reference().data());
				if (conversion.isConverted()) {
					entity.computed(DxfBatchOutcome.CONVERTED, conversion.data(), null,
							conversion.negativeZerosReplaced());
				} else {
					entity.kept(DxfBatchOutcome.KEPT_AFTER_FAILURE, DxfConversionCause.NOT_OFFERED,
							conversion.status().name(), null);
				}
			} else if (offer == DxfConversionOffer.APPROXIMATE && options.approximation()) {
				DxfBatchTolerance tolerance = DxfBatchTolerance.of(stored.reference().data(),
						options);
				entity.tolerance(tolerance.tolerance(), tolerance.floorDecides());
				if (tolerance.failure() != null) {
					entity.kept(DxfBatchOutcome.KEPT_AFTER_FAILURE, tolerance.failure(), null,
							null);
				} else {
					BSplineFitResult fit = DxfReferenceConversionService.compute(
							stored.reference(), options.degree(), tolerance.tolerance(),
							options.pointLimit(), monitor);
					if (fit.outcome() == BSplineFitOutcome.CANCELLED || monitor.isCancelled()) {
						return new DxfBatchComputation(out, true);
					}
					if (fit.isSuccess()) {
						entity.computed(DxfBatchOutcome.APPROXIMATED,
								BSplineExactConversion.withoutNegativeZeros(fit.approximation()),
								fit,
								BSplineExactConversion.countNegativeZeros(fit.approximation()));
					} else {
						entity.kept(DxfBatchOutcome.KEPT_AFTER_FAILURE,
								DxfConversionCause.of(fit.outcome()), null, fit);
					}
				}
			} else if (offer == DxfConversionOffer.APPROXIMATE) {
				entity.kept(DxfBatchOutcome.KEPT_APPROXIMATION_DISABLED, null, null, null);
			} else {
				entity.kept(DxfBatchOutcome.KEPT_NOT_CONVERTIBLE, null, null, null);
			}
			out.add(entity);
		}
		return new DxfBatchComputation(out, false);
	}

	/** @return the entities in file order */
	public List<DxfBatchEntity> entities() {
		return entities;
	}

	/** @return whether the computation was cancelled */
	public boolean isCancelled() {
		return cancelled;
	}

	/** @return the exact object count {@code N_b = sum (c_i + 4)} (section 15.1) */
	public long objectCount() {
		long total = 0;
		for (DxfBatchEntity entity : entities) {
			total += entity.objectCount();
		}
		return total;
	}

	/** @return the entities that produce a construction, in file order */
	public List<DxfBatchEntity> constructible() {
		List<DxfBatchEntity> out = new ArrayList<>();
		for (DxfBatchEntity entity : entities) {
			if (entity.isConstructible()) {
				out.add(entity);
			}
		}
		return out;
	}
}
