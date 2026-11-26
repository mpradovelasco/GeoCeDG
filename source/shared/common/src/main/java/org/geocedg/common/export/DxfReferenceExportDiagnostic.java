/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * One diagnostic of the reference population ({@code cedg-reference-export/v1} sections 5.2,
 * 6.4, 6.5, 7.2 and 10): its code, the reference or construction it concerns and, for a
 * value-level diagnostic, the field kind, index and value. Diagnostics are reports; none of
 * them is a fidelity of the construction outcomes.
 */
public final class DxfReferenceExportDiagnostic {

	/** Diagnostic codes of section 10; the constant names are the written tokens. */
	public enum Code {
		/** The reference is validly represented by an exact conversion (state 2). */
		REPRESENTED_BY_EXACT_CONVERSION,
		/** The reference is validly represented by an approximation (state 3). */
		REPRESENTED_BY_APPROXIMATION,
		/** A related construction exists whose definition changed (state 4, D-R1-6). */
		RELATED_CONSTRUCTION_MODIFIED,
		/** A validly represented reference is included by a user choice (section 7.1). */
		DUPLICATE_REPRESENTATION,
		/** A construction names the reference without a resolvable association (case 8). */
		ASSOCIATION_UNRESOLVABLE,
		/** A construction block names a reference absent from the store (case 8). */
		ORPHAN_REFERENCE_PROVENANCE,
		/** Another reference of the store has identical data (case 7, informative). */
		SAME_DATA_AS_REFERENCE,
		/** The reference participates in the export area by the conservative hull rule. */
		PARTICIPATION_CONSERVATIVE,
		/** A written token would carry a three-digit exponent (section 5.2, RX-D19). */
		EXPONENT_NOT_PORTABLE,
		/** A written token does not parse back to the record value (section 5.2). */
		WRITE_ROUND_TRIP_FAILED,
		/**
		 * The reference lies outside the experimental AutoCAD 2026 interoperability envelope
		 * (section 12.4, amendment RX-A1); a non-blocking warning.
		 */
		AUTOCAD_ENVELOPE_EXCEEDED
	}

	/** Kind of a numeric field written from the record data (section 5.2 item 1). */
	public enum FieldKind {
		/** Control-point {@code x} (codes 10). */
		CONTROL_POINT_X,
		/** Control-point {@code y} (codes 20). */
		CONTROL_POINT_Y,
		/** Knot (codes 40). */
		KNOT,
		/** Weight (codes 41). */
		WEIGHT
	}

	/** One offending value: field kind, index, value and the token the writer would emit. */
	public static final class Value {
		private final FieldKind fieldKind;
		private final int index;
		private final double value;
		private final String token;

		/**
		 * @param fieldKind field kind
		 * @param index zero-based index within that field kind
		 * @param value record value
		 * @param token decimal token the writer would emit
		 */
		public Value(FieldKind fieldKind, int index, double value, String token) {
			this.fieldKind = Objects.requireNonNull(fieldKind, "fieldKind");
			this.index = index;
			this.value = value;
			this.token = Objects.requireNonNull(token, "token");
		}

		/** @return field kind */
		public FieldKind getFieldKind() {
			return fieldKind;
		}

		/** @return zero-based index within the field kind */
		public int getIndex() {
			return index;
		}

		/** @return record value */
		public double getValue() {
			return value;
		}

		/** @return token the writer would emit */
		public String getToken() {
			return token;
		}

		@Override
		public String toString() {
			return fieldKind + "[" + index + "]=" + token;
		}
	}

	private final Code code;
	private final String referenceId;
	private final DxfReferenceResolver.ConstructionProvenance construction;
	private final String relatedReferenceId;
	private final Value value;
	private final String message;
	private final List<DxfReferenceAutoCadEnvelope.Violation> envelopeViolations;

	private DxfReferenceExportDiagnostic(Code code, String referenceId,
			DxfReferenceResolver.ConstructionProvenance construction, String relatedReferenceId,
			Value value, String message) {
		this(code, referenceId, construction, relatedReferenceId, value, message,
				Collections.emptyList());
	}

	private DxfReferenceExportDiagnostic(Code code, String referenceId,
			DxfReferenceResolver.ConstructionProvenance construction, String relatedReferenceId,
			Value value, String message,
			List<DxfReferenceAutoCadEnvelope.Violation> envelopeViolations) {
		this.code = Objects.requireNonNull(code, "code");
		this.referenceId = referenceId;
		this.construction = construction;
		this.relatedReferenceId = relatedReferenceId;
		this.value = value;
		this.message = Objects.requireNonNull(message, "message");
		this.envelopeViolations = Collections.unmodifiableList(envelopeViolations);
	}

	/**
	 * @param referenceId reference outside the envelope
	 * @param violations first offending datum of every exceeded condition
	 * @return the non-blocking warning {@link Code#AUTOCAD_ENVELOPE_EXCEEDED}
	 */
	static DxfReferenceExportDiagnostic envelope(String referenceId,
			List<DxfReferenceAutoCadEnvelope.Violation> violations) {
		return new DxfReferenceExportDiagnostic(Code.AUTOCAD_ENVELOPE_EXCEEDED, referenceId,
				null, null, null, DxfReferenceAutoCadEnvelope.message(violations), violations);
	}

	/**
	 * @return the exceeded envelope conditions of an {@link Code#AUTOCAD_ENVELOPE_EXCEEDED}
	 *         warning, else empty
	 */
	public List<DxfReferenceAutoCadEnvelope.Violation> getEnvelopeViolations() {
		return envelopeViolations;
	}

	/**
	 * @param code code
	 * @param referenceId reference concerned
	 * @param message explanation
	 * @return reference-level diagnostic
	 */
	static DxfReferenceExportDiagnostic ofReference(Code code, String referenceId,
			String message) {
		return new DxfReferenceExportDiagnostic(code, referenceId, null, null, null, message);
	}

	/**
	 * @param code code
	 * @param referenceId reference concerned
	 * @param construction construction concerned
	 * @param message explanation
	 * @return diagnostic naming a construction
	 */
	static DxfReferenceExportDiagnostic ofConstruction(Code code, String referenceId,
			DxfReferenceResolver.ConstructionProvenance construction, String message) {
		return new DxfReferenceExportDiagnostic(code, referenceId, construction, null, null,
				message);
	}

	/**
	 * @param referenceId reference concerned
	 * @param otherReferenceId reference with identical data
	 * @return informative same-data diagnostic
	 */
	static DxfReferenceExportDiagnostic sameData(String referenceId, String otherReferenceId) {
		return new DxfReferenceExportDiagnostic(Code.SAME_DATA_AS_REFERENCE, referenceId, null,
				otherReferenceId, null, "Reference " + otherReferenceId
						+ " has identical data; both are distinct references.");
	}

	/**
	 * @param code {@link Code#EXPONENT_NOT_PORTABLE} or {@link Code#WRITE_ROUND_TRIP_FAILED}
	 * @param referenceId reference concerned
	 * @param value offending value
	 * @param message explanation
	 * @return value-level diagnostic
	 */
	static DxfReferenceExportDiagnostic ofValue(Code code, String referenceId, Value value,
			String message) {
		return new DxfReferenceExportDiagnostic(code, referenceId, null, null,
				Objects.requireNonNull(value, "value"), message);
	}

	/** @return code */
	public Code getCode() {
		return code;
	}

	/** @return reference concerned, or null for a construction-only diagnostic */
	public String getReferenceId() {
		return referenceId;
	}

	/** @return construction concerned, or null */
	public DxfReferenceResolver.ConstructionProvenance getConstruction() {
		return construction;
	}

	/** @return reference with identical data, or null */
	public String getRelatedReferenceId() {
		return relatedReferenceId;
	}

	/** @return offending value, or null */
	public Value getValue() {
		return value;
	}

	/** @return explanation */
	public String getMessage() {
		return message;
	}

	@Override
	public String toString() {
		return code + (referenceId == null ? "" : " " + referenceId)
				+ (value == null ? "" : " " + value) + ": " + message;
	}
}
