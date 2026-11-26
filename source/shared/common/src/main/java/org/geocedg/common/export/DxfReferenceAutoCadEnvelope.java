/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.geocedg.common.export.DxfReferenceExportDiagnostic.FieldKind;
import org.geocedg.common.math.bspline.BSplineData;

/**
 * Experimental AutoCAD 2026 interoperability envelope of {@code cedg-reference-export/v1}
 * section 12.4 (amendment RX-A1, author decision D-EXP-1): the conditions under which the
 * conformance evidence was obtained with AutoCAD Core Console 2026 ({@code ACADVER} 25.1). It
 * is not a universal guarantee, it is not extrapolated to other AutoCAD versions, and being
 * inside it is no claim that AutoCAD admits or evaluates every such curve correctly. A
 * reference outside it is written unchanged and only carries the non-blocking warning
 * {@code AUTOCAD_ENVELOPE_EXCEEDED}; nothing here changes any written value.
 */
public final class DxfReferenceAutoCadEnvelope {

	/** Reader version of the evidence. */
	public static final String READER = "AutoCAD 2026 (ACADVER 25.1)";
	/** Smallest tested effective weight: the binary64 value of the token {@code 1.0E-8}. */
	public static final double MIN_WEIGHT = 1.0E-8;
	/** Largest tested coordinate magnitude: the binary64 value of {@code 1.0E70}. */
	public static final double MAX_COORDINATE = 1.0E70;
	/** Smallest tested knot span width: the binary64 value of {@code 1.0E-8}. */
	public static final double MIN_SPAN = 1.0E-8;
	/** Required warning text of section 12.4 item 4. */
	public static final String WARNING = "Outside the tested AutoCAD 2026 interoperability "
			+ "envelope (weights >= 1.0E-8, |coordinates| <= 1.0E70, knot spans >= 1.0E-8): "
			+ "AutoCAD may reject this spline or the whole drawing, stop responding while "
			+ "opening it, or significantly change its geometry. The reference is written "
			+ "unchanged with its imported definition.";
	private static final BigDecimal MIN_SPAN_EXACT = new BigDecimal(MIN_SPAN);

	/** Exceeded condition; the constant names are the written tokens. */
	public enum Condition {
		/** An effective weight below {@link #MIN_WEIGHT}. */
		WEIGHT_BELOW_ENVELOPE,
		/** A control-point coordinate of magnitude above {@link #MAX_COORDINATE}. */
		COORDINATE_ABOVE_ENVELOPE,
		/** A knot span narrower than {@link #MIN_SPAN} (exact difference of the knots). */
		KNOT_SPAN_BELOW_ENVELOPE
	}

	/** First offending datum of one exceeded condition. */
	public static final class Violation {
		private final Condition condition;
		private final FieldKind fieldKind;
		private final int index;
		private final double value;

		Violation(Condition condition, FieldKind fieldKind, int index, double value) {
			this.condition = Objects.requireNonNull(condition, "condition");
			this.fieldKind = Objects.requireNonNull(fieldKind, "fieldKind");
			this.index = index;
			this.value = value;
		}

		/** @return exceeded condition */
		public Condition getCondition() {
			return condition;
		}

		/** @return field kind of the offending datum ({@code KNOT} for a span) */
		public FieldKind getFieldKind() {
			return fieldKind;
		}

		/**
		 * @return index of the offending value; for a span, the index {@code i} of its first
		 *         knot {@code u_i}
		 */
		public int getIndex() {
			return index;
		}

		/**
		 * @return the offending weight or coordinate; for a span, its width
		 *         {@code u_{i+1} - u_i} rounded to binary64 (the comparison is exact)
		 */
		public double getValue() {
			return value;
		}

		@Override
		public String toString() {
			return condition + " " + fieldKind + "[" + index + "] " + value;
		}
	}

	private DxfReferenceAutoCadEnvelope() {
	}

	/**
	 * @param data record data as written
	 * @return the first offending datum of every exceeded condition, in the order of
	 *         {@link Condition}; empty inside the envelope
	 */
	public static List<Violation> check(BSplineData data) {
		List<Violation> violations = new ArrayList<>();
		for (int i = 0; i < data.controlPointCount(); i++) {
			if (data.weight(i) < MIN_WEIGHT) {
				violations.add(new Violation(Condition.WEIGHT_BELOW_ENVELOPE, FieldKind.WEIGHT,
						i, data.weight(i)));
				break;
			}
		}
		Violation coordinate = null;
		for (int i = 0; i < data.controlPointCount() && coordinate == null; i++) {
			if (Math.abs(data.x(i)) > MAX_COORDINATE) {
				coordinate = new Violation(Condition.COORDINATE_ABOVE_ENVELOPE,
						FieldKind.CONTROL_POINT_X, i, data.x(i));
			} else if (Math.abs(data.y(i)) > MAX_COORDINATE) {
				coordinate = new Violation(Condition.COORDINATE_ABOVE_ENVELOPE,
						FieldKind.CONTROL_POINT_Y, i, data.y(i));
			}
		}
		if (coordinate != null) {
			violations.add(coordinate);
		}
		for (int i = 0; i + 1 < data.knotCount(); i++) {
			double lower = data.knot(i);
			double upper = data.knot(i + 1);
			if (lower < upper && new BigDecimal(upper).subtract(new BigDecimal(lower))
					.compareTo(MIN_SPAN_EXACT) < 0) {
				violations.add(new Violation(Condition.KNOT_SPAN_BELOW_ENVELOPE,
						FieldKind.KNOT, i, upper - lower));
				break;
			}
		}
		return Collections.unmodifiableList(violations);
	}
}
