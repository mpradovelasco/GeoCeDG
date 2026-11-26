/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.geocedg.common.importer.dxf.DxfStoredReference;

/**
 * Immutable reference-export item ({@code cedg-reference-export/v1} section 8 item 2): one
 * stored reference with its resolution, its export-area participation and its typed
 * disposition. It is never a {@link GeometryExportModel.Entity} and never enters the neutral
 * model. Three dispositions are distinct: written as {@code SPLINE} with fidelity
 * {@code REFERENCE_DEFINITION}, excluded and documented, and included but not writable, which
 * rejects the whole operation (section 7.3).
 */
public final class DxfReferenceExportItem {

	/** Fidelity class of a written reference (section 5); a separate axis. */
	public static final String FIDELITY = "REFERENCE_DEFINITION";

	/** Typed disposition of one reference in the operation. */
	public enum Disposition {
		/** Included, participating and writable: written as one {@code SPLINE}. */
		WRITTEN,
		/** Excluded, with its cause recorded in the sidecar (situation B of section 10). */
		EXCLUDED,
		/** Included but not writable: the operation is rejected (situation C). */
		NOT_WRITABLE
	}

	/** Cause of an exclusion (section 10); the constant names are the written tokens. */
	public enum ExclusionReason {
		/** Validly represented by an exact conversion, excluded by default. */
		REPRESENTED_BY_EXACT_CONVERSION,
		/** Validly represented by an approximation, excluded by default. */
		REPRESENTED_BY_APPROXIMATION,
		/** Excluded by the user in this operation. */
		USER_EXCLUDED,
		/** Excluded by the persistent preference. */
		PREFERENCE_EXCLUDED,
		/** Proved disjoint from the explicit export area; never blocks. */
		OUTSIDE_EXPORT_AREA
	}

	/** Cause of a {@link Disposition#NOT_WRITABLE} reference (section 5.2). */
	public enum NotWritableReason {
		/** A token would carry a three-digit exponent (RX-D19). */
		EXPONENT_NOT_PORTABLE,
		/** A written token does not parse back to the record value. */
		WRITE_ROUND_TRIP_FAILED
	}

	/** Participation in the explicit export area (section 7.2). */
	public enum AreaParticipation {
		/** No explicit area, or the control polygon lies inside it. */
		PARTICIPATES,
		/** Not proved disjoint, possibly over-included ({@code PARTICIPATION_CONSERVATIVE}). */
		PARTICIPATES_CONSERVATIVE,
		/** The control-polygon hull is proved disjoint from the closed area. */
		OUTSIDE_EXPORT_AREA,
		/** Not evaluated because the reference is excluded before the area. */
		NOT_EVALUATED
	}

	private final DxfReferenceResolver.Resolution resolution;
	private final Disposition disposition;
	private final ExclusionReason exclusionReason;
	private final NotWritableReason notWritableReason;
	private final AreaParticipation areaParticipation;
	private final List<DxfReferenceExportDiagnostic.Value> offendingValues;
	private final List<DxfReferenceAutoCadEnvelope.Violation> envelopeViolations;

	DxfReferenceExportItem(DxfReferenceResolver.Resolution resolution, Disposition disposition,
			ExclusionReason exclusionReason, NotWritableReason notWritableReason,
			AreaParticipation areaParticipation,
			List<DxfReferenceExportDiagnostic.Value> offendingValues) {
		this(resolution, disposition, exclusionReason, notWritableReason, areaParticipation,
				offendingValues, DxfReferenceAutoCadEnvelope.check(
						resolution.getReference().reference().data()));
	}

	private DxfReferenceExportItem(DxfReferenceResolver.Resolution resolution,
			Disposition disposition, ExclusionReason exclusionReason,
			NotWritableReason notWritableReason, AreaParticipation areaParticipation,
			List<DxfReferenceExportDiagnostic.Value> offendingValues,
			List<DxfReferenceAutoCadEnvelope.Violation> envelopeViolations) {
		this.envelopeViolations = envelopeViolations;
		this.resolution = Objects.requireNonNull(resolution, "resolution");
		this.disposition = Objects.requireNonNull(disposition, "disposition");
		if ((disposition == Disposition.EXCLUDED) != (exclusionReason != null)
				|| (disposition == Disposition.NOT_WRITABLE) != (notWritableReason != null)) {
			throw new IllegalArgumentException("Disposition and cause disagree");
		}
		this.exclusionReason = exclusionReason;
		this.notWritableReason = notWritableReason;
		this.areaParticipation = Objects.requireNonNull(areaParticipation, "area");
		this.offendingValues = Collections.unmodifiableList(offendingValues);
	}

	/** @return the resolution of section 6 */
	public DxfReferenceResolver.Resolution getResolution() {
		return resolution;
	}

	/** @return the stored reference */
	public DxfStoredReference getReference() {
		return resolution.getReference();
	}

	/** @return the 32-hex reference identifier */
	public String getReferenceId() {
		return resolution.getReference().id().hex();
	}

	/** @return whether the reference is hidden in the document (written with 60 = 1) */
	public boolean isHidden() {
		return !resolution.getReference().visible();
	}

	/** @return typed disposition */
	public Disposition getDisposition() {
		return disposition;
	}

	/** @return exclusion cause, or null unless excluded */
	public ExclusionReason getExclusionReason() {
		return exclusionReason;
	}

	/** @return not-writable cause, or null unless not writable */
	public NotWritableReason getNotWritableReason() {
		return notWritableReason;
	}

	/** @return export-area participation */
	public AreaParticipation getAreaParticipation() {
		return areaParticipation;
	}

	/**
	 * @return the values with a non-portable token or a failed round trip: the cause of a
	 *         not-writable reference, or the kept diagnostic of a reference excluded by the
	 *         user (section 5.2 item 2); empty otherwise
	 */
	public List<DxfReferenceExportDiagnostic.Value> getOffendingValues() {
		return offendingValues;
	}

	/**
	 * Section 12.4 (amendment RX-A1): the exceeded conditions of the experimental AutoCAD 2026
	 * interoperability envelope, for every reference whatever its disposition. A non-empty
	 * list is a non-blocking warning only: it never changes the disposition or the written
	 * values.
	 *
	 * @return first offending datum of every exceeded condition; empty inside the envelope
	 */
	public List<DxfReferenceAutoCadEnvelope.Violation> getEnvelopeViolations() {
		return envelopeViolations;
	}

	/** @return whether the reference lies outside the experimental AutoCAD envelope */
	public boolean isOutsideAutoCadEnvelope() {
		return !envelopeViolations.isEmpty();
	}

	@Override
	public String toString() {
		return "DxfReferenceExportItem[" + getReferenceId() + " " + disposition
				+ (exclusionReason == null ? "" : " " + exclusionReason)
				+ (notWritableReason == null ? "" : " " + notWritableReason) + " "
				+ resolution.getState() + "/" + resolution.getUnderlyingState() + "]";
	}
}
