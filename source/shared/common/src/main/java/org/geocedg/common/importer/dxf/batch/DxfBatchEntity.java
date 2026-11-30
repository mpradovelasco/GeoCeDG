/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.batch;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.annotation.CheckForNull;

import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.approximation.DxfConversionCause;
import org.geocedg.common.importer.dxf.approximation.DxfConversionOffer;
import org.geocedg.common.math.bspline.BSplineData;
import org.geocedg.common.math.bspline.BSplineFitResult;

/**
 * One admitted entity of a batch of {@code cedg-dxf-batch-import/v1} through the steps of
 * section 5.1. It is filled in order by the steps (classification and computation, preparation,
 * confirmation), each step handing it to the next through the event queue, never concurrently.
 * It carries no identity of its own: the reference id is the stored record's, minted by the
 * document store (section 7); file order is a processing order only.
 */
public final class DxfBatchEntity {

	private final int ordinal;
	private final DxfStoredReference stored;
	private final DxfConversionOffer offer;
	private DxfBatchOutcome outcome;
	private DxfConversionCause cause;
	private String detail;
	private BSplineData data;
	private BSplineFitResult fit;
	private double tolerance = Double.NaN;
	private boolean floorDecides;
	private int negativeZeros;
	private String definitionDigest;
	private List<Map.Entry<String, String>> block;
	private String curveLabel;

	/**
	 * @param ordinal position among the admitted records (file order)
	 * @param stored the reference with the id minted for this batch
	 * @param offer classification of the existing offer
	 */
	public DxfBatchEntity(int ordinal, DxfStoredReference stored, DxfConversionOffer offer) {
		this.ordinal = ordinal;
		this.stored = Objects.requireNonNull(stored, "stored");
		this.offer = Objects.requireNonNull(offer, "offer");
	}

	/** @return position among the admitted records */
	public int ordinal() {
		return ordinal;
	}

	/** @return the stored reference of the batch */
	public DxfStoredReference stored() {
		return stored;
	}

	/** @return the offer */
	public DxfConversionOffer offer() {
		return offer;
	}

	/** @return the outcome so far, or null before classification */
	public @CheckForNull DxfBatchOutcome outcome() {
		return outcome;
	}

	/** @return the typed per-entity cause of a kept reference, or null */
	public @CheckForNull DxfConversionCause cause() {
		return cause;
	}

	/** @return a diagnostic detail, or null */
	public @CheckForNull String detail() {
		return detail;
	}

	/** @return the exact data to create (conversions and successful fits), or null */
	public @CheckForNull BSplineData data() {
		return data;
	}

	/** @return the fit of an approximation, or null */
	public @CheckForNull BSplineFitResult fit() {
		return fit;
	}

	/** @return the effective tolerance of an approximation (NaN otherwise) */
	public double tolerance() {
		return tolerance;
	}

	/** @return whether the floor term decided the tolerance */
	public boolean floorDecides() {
		return floorDecides;
	}

	/** @return number of {@code -0.0} replaced by {@code +0.0} */
	public int negativeZeros() {
		return negativeZeros;
	}

	/** @return the definition digest of the prepared construction, or null */
	public @CheckForNull String definitionDigest() {
		return definitionDigest;
	}

	/** @return the provenance block of the prepared construction, or null */
	public @CheckForNull List<Map.Entry<String, String>> block() {
		return block;
	}

	/** @return the label of the confirmed curve, or null */
	public @CheckForNull String curveLabel() {
		return curveLabel;
	}

	/** @return whether the entity is to be created in the live document */
	public boolean isConstructible() {
		return outcome != null && outcome.hasConstruction() && data != null;
	}

	/**
	 * @return the number of objects route R2 creates for this entity: its control points and
	 *         four others (knot list, promoted point list, promoted degree, curve); 0 when no
	 *         construction (section 15.1)
	 */
	public int objectCount() {
		return isConstructible() ? data.controlPointCount() + 4 : 0;
	}

	/**
	 * Step 3: exact data to create.
	 *
	 * @param result outcome CONVERTED or APPROXIMATED
	 * @param exact data
	 * @param approximation fit (approximations) or null
	 * @param zeros number of {@code -0.0} replaced
	 */
	public void computed(DxfBatchOutcome result, BSplineData exact,
			@CheckForNull BSplineFitResult approximation, int zeros) {
		outcome = Objects.requireNonNull(result, "result");
		data = Objects.requireNonNull(exact, "exact");
		fit = approximation;
		negativeZeros = zeros;
	}

	/**
	 * @param value effective tolerance
	 * @param decides whether the floor decided it
	 */
	public void tolerance(double value, boolean decides) {
		tolerance = value;
		floorDecides = decides;
	}

	/**
	 * A reference kept without construction.
	 *
	 * @param result a KEPT outcome
	 * @param typed cause or null
	 * @param text detail or null
	 * @param approximation the failed fit, or null
	 */
	public void kept(DxfBatchOutcome result, @CheckForNull DxfConversionCause typed,
			@CheckForNull String text, @CheckForNull BSplineFitResult approximation) {
		if (result.hasConstruction()) {
			throw new IllegalArgumentException("not a kept outcome: " + result);
		}
		outcome = result;
		cause = typed;
		detail = text;
		fit = approximation;
		data = null;
	}

	/**
	 * Step 4: the verified preparation in the auxiliary host.
	 *
	 * @param digest definition digest
	 * @param preparedBlock provenance block
	 */
	public void prepared(String digest, List<Map.Entry<String, String>> preparedBlock) {
		definitionDigest = Objects.requireNonNull(digest, "digest");
		block = List.copyOf(preparedBlock);
	}

	/** @param label the confirmed curve's label (step 6) */
	public void confirmed(String label) {
		curveLabel = label;
	}
}
