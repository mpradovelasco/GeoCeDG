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
	/**
	 * RX-A2 (C1): smallest end-point distance of an open reference, the binary64 value of
	 * {@code 1.0E-8}; AutoCAD 2026 inferred closure only up to about {@code 2.4e-10}.
	 */
	public static final double MIN_CLOSURE_GAP = 1.0E-8;
	/**
	 * RX-A2 (C2): smallest knot span width relative to the larger magnitude of its two knots,
	 * the binary64 value of {@code 1.0E-2}.
	 */
	public static final double MIN_RELATIVE_SPAN = 1.0E-2;
	private static final BigDecimal MIN_SPAN_EXACT = new BigDecimal(MIN_SPAN);
	private static final BigDecimal MIN_CLOSURE_GAP_SQUARED =
			new BigDecimal(MIN_CLOSURE_GAP).pow(2);
	private static final BigDecimal MIN_RELATIVE_SPAN_EXACT = new BigDecimal(MIN_RELATIVE_SPAN);

	/** Exceeded condition; the constant names are the written tokens. */
	public enum Condition {
		/** An effective weight below {@link #MIN_WEIGHT}. */
		WEIGHT_BELOW_ENVELOPE,
		/** A control-point coordinate of magnitude above {@link #MAX_COORDINATE}. */
		COORDINATE_ABOVE_ENVELOPE,
		/** A knot span narrower than {@link #MIN_SPAN} (exact difference of the knots). */
		KNOT_SPAN_BELOW_ENVELOPE,
		/**
		 * RX-A2 (C1): the end points of an open reference closer than
		 * {@link #MIN_CLOSURE_GAP}; risk: inferred closure.
		 */
		CLOSURE_GAP_BELOW_ENVELOPE,
		/**
		 * RX-A2 (C2): a knot span narrower than {@link #MIN_RELATIVE_SPAN} times the larger
		 * magnitude of its two knots; risk: geometric deviation.
		 */
		RELATIVE_SPAN_BELOW_ENVELOPE;

		/** @return the concrete risk of this condition (section 12.4 item 4) */
		public String getRisk() {
			switch (this) {
			case CLOSURE_GAP_BELOW_ENVELOPE:
				return "Inferred closure: AutoCAD may treat this open spline as closed.";
			case RELATIVE_SPAN_BELOW_ENVELOPE:
				return "Geometric deviation: AutoCAD may evaluate this spline with a "
						+ "significant geometric deviation (a knot span is narrow relative to "
						+ "the magnitude of its knots).";
			default:
				return "AutoCAD may reject this spline or the whole drawing, stop responding "
						+ "while opening it, or significantly change its geometry.";
			}
		}
	}

	/** First offending datum of one exceeded condition. */
	public static final class Violation {
		private final Condition condition;
		private final FieldKind fieldKind;
		private final int index;
		private final double value;
		private final double scale;

		Violation(Condition condition, FieldKind fieldKind, int index, double value) {
			this(condition, fieldKind, index, value, Double.NaN);
		}

		Violation(Condition condition, FieldKind fieldKind, int index, double value,
				double scale) {
			this.condition = Objects.requireNonNull(condition, "condition");
			this.fieldKind = Objects.requireNonNull(fieldKind, "fieldKind");
			this.index = index;
			this.value = value;
			this.scale = scale;
		}

		/**
		 * @return for {@link Condition#RELATIVE_SPAN_BELOW_ENVELOPE}, the larger magnitude of
		 *         the two knots of the span; otherwise NaN
		 */
		public double getScale() {
			return scale;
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
	 * @param violations exceeded conditions
	 * @return the warning of section 12.4 item 4 followed by the concrete risk of each
	 *         relative condition (RX-A2)
	 */
	public static String message(List<Violation> violations) {
		StringBuilder text = new StringBuilder(WARNING);
		for (Violation violation : violations) {
			if (violation.getCondition() == Condition.CLOSURE_GAP_BELOW_ENVELOPE
					|| violation.getCondition() == Condition.RELATIVE_SPAN_BELOW_ENVELOPE) {
				text.append(' ').append(violation.getCondition().getRisk());
			}
		}
		return text.toString();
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
		// RX-A2 (C1): exact Euclidean distance of the binary64 end points of an open reference
		int last = data.controlPointCount() - 1;
		BigDecimal dx = new BigDecimal(data.x(last)).subtract(new BigDecimal(data.x(0)));
		BigDecimal dy = new BigDecimal(data.y(last)).subtract(new BigDecimal(data.y(0)));
		BigDecimal squared = dx.multiply(dx).add(dy.multiply(dy));
		if (squared.signum() != 0 && squared.compareTo(MIN_CLOSURE_GAP_SQUARED) < 0) {
			violations.add(new Violation(Condition.CLOSURE_GAP_BELOW_ENVELOPE,
					FieldKind.CONTROL_POINT_X, last, Math.hypot(data.x(last) - data.x(0),
							data.y(last) - data.y(0))));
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
		// RX-A2 (C2): span width relative to the larger magnitude of its knots, exactly
		for (int i = 0; i + 1 < data.knotCount(); i++) {
			double lower = data.knot(i);
			double upper = data.knot(i + 1);
			if (lower < upper) {
				double magnitude = Math.max(Math.abs(lower), Math.abs(upper));
				BigDecimal width = new BigDecimal(upper).subtract(new BigDecimal(lower));
				if (width.compareTo(new BigDecimal(magnitude).multiply(MIN_RELATIVE_SPAN_EXACT))
						< 0) {
					violations.add(new Violation(Condition.RELATIVE_SPAN_BELOW_ENVELOPE,
							FieldKind.KNOT, i, upper - lower, magnitude));
					break;
				}
			}
		}
		return Collections.unmodifiableList(violations);
	}
}
