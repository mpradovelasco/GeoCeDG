/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.DoubleFunction;

import org.geocedg.common.export.DxfReferenceExportDiagnostic.FieldKind;
import org.geocedg.common.export.DxfReferenceExportDiagnostic.Value;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.math.bspline.BSplineData;

/**
 * Planar {@code SPLINE} mapping of one imported reference ({@code cedg-reference-export/v1}
 * section 4), written from the record data, never from a tessellation, plus the two checks of
 * section 5.2: the token rule {@code EXPONENT_NOT_PORTABLE} before writing and the write
 * round-trip check of every written real. The data are written unchanged: no renormalization,
 * trimming, reversal, inverse transformation or scaling.
 */
final class DxfReferenceSplineWriter {

	/** Fixed ASCII layer of written references (decision RX-D7). */
	static final String LAYER = "GEOCEDG_REF";
	/** Entity type of a written reference. */
	static final String ENTITY_TYPE = "SPLINE";
	/** Record contract written into the comment and the sidecar. */
	static final String RECORD_CONTRACT = DxfSplineReference.CONTRACT;
	private static final int FLAG_CLOSED = 1;
	private static final int FLAG_RATIONAL = 4;
	private static final int FLAG_PLANAR = 8;

	/** Sink of one code pair in the exporter's pair stream. */
	interface PairSink {
		/**
		 * @param code group code
		 * @param value formatted value
		 */
		void pair(int code, String value);
	}

	private final DoubleFunction<String> realFormat;

	/**
	 * @param realFormat formatter of every real written from data; the exporter passes its
	 *            own pair formatter
	 */
	DxfReferenceSplineWriter(DoubleFunction<String> realFormat) {
		this.realFormat = Objects.requireNonNull(realFormat, "realFormat");
	}

	/**
	 * @param value record value
	 * @return the decimal token the writer emits for it
	 */
	String token(double value) {
		return realFormat.apply(value);
	}

	/**
	 * @param data record data
	 * @return whether effective weights are written (some weight differs from 1, RX-D3)
	 */
	static boolean weightsWritten(BSplineData data) {
		return !data.allWeightsUnit();
	}

	/**
	 * @param data record data
	 * @return whether {@code P_0 == P_n} under binary64 (flag 1, never periodic)
	 */
	static boolean closedFlag(BSplineData data) {
		return data.isExactlyClosed();
	}

	/**
	 * @param data record data
	 * @return code 70: 8, plus 4 with written weights, plus 1 on exact closure
	 */
	static int flags(BSplineData data) {
		return FLAG_PLANAR | (weightsWritten(data) ? FLAG_RATIONAL : 0)
				| (closedFlag(data) ? FLAG_CLOSED : 0);
	}

	/**
	 * @param referenceHex identifier of the reference
	 * @return the ASCII traceability comment of the entity (code 999)
	 */
	static String comment(String referenceHex) {
		return "GeoCeDG imported reference " + referenceHex + " (" + RECORD_CONTRACT
				+ "); not CeDG construction geometry";
	}

	/**
	 * Every real written from data, in a fixed order: knots, then for each control point
	 * {@code x}, {@code y} and, when written, the weight. The fixed fields ({@code z = 0},
	 * the normal) are not data and are not listed.
	 *
	 * @param data record data
	 * @param format token formatter
	 * @return values with their field kind and index
	 */
	static List<Value> dataValues(BSplineData data, DoubleFunction<String> format) {
		List<Value> values = new ArrayList<>();
		for (int i = 0; i < data.knotCount(); i++) {
			values.add(value(FieldKind.KNOT, i, data.knot(i), format));
		}
		boolean weights = weightsWritten(data);
		for (int i = 0; i < data.controlPointCount(); i++) {
			values.add(value(FieldKind.CONTROL_POINT_X, i, data.x(i), format));
			values.add(value(FieldKind.CONTROL_POINT_Y, i, data.y(i), format));
			if (weights) {
				values.add(value(FieldKind.WEIGHT, i, data.weight(i), format));
			}
		}
		return values;
	}

	private static Value value(FieldKind kind, int index, double value,
			DoubleFunction<String> format) {
		return new Value(kind, index, value, format.apply(value));
	}

	/**
	 * Token rule of section 5.2 (RX-D19): a value is not portable when the token the writer
	 * would emit has an exponent of three digits, whatever the sign of the exponent or of the
	 * value.
	 *
	 * @param data record data
	 * @return the non-portable values, empty when every token is portable
	 */
	List<Value> nonPortableValues(BSplineData data) {
		List<Value> offending = new ArrayList<>();
		for (Value value : dataValues(data, realFormat)) {
			if (hasThreeDigitExponent(value.getToken())) {
				offending.add(value);
			}
		}
		return offending;
	}

	/**
	 * @param token decimal token
	 * @return whether its exponent has three or more digits
	 */
	static boolean hasThreeDigitExponent(String token) {
		int exponent = Math.max(token.indexOf('E'), token.indexOf('e'));
		if (exponent < 0) {
			return false;
		}
		int start = exponent + 1;
		if (start < token.length()
				&& (token.charAt(start) == '-' || token.charAt(start) == '+')) {
			start++;
		}
		return token.length() - start >= 3;
	}

	/**
	 * Write round-trip check (section 5.2): every token that would be written parses back,
	 * by the nearest-binary64 rule, to the record value under {@code ==}.
	 *
	 * @param data record data
	 * @return values whose token does not parse back, empty when the check holds
	 */
	List<Value> roundTripFailures(BSplineData data) {
		List<Value> failures = new ArrayList<>();
		for (Value value : dataValues(data, realFormat)) {
			if (!parsesBackTo(value.getToken(), value.getValue())) {
				failures.add(value);
			}
		}
		return failures;
	}

	private static boolean parsesBackTo(String token, double value) {
		try {
			return Double.parseDouble(token) == value;
		} catch (NumberFormatException exception) {
			return false;
		}
	}

	/**
	 * Writes the entity of section 4 in its fixed group order.
	 *
	 * @param out pair sink
	 * @param item admitted reference item
	 * @param handle entity handle
	 * @param trueColor presentation color (code 420)
	 */
	void write(PairSink out, DxfReferenceExportItem item, String handle, int trueColor) {
		final BSplineData data = item.getReference().reference().data();
		out.pair(0, ENTITY_TYPE);
		out.pair(5, handle);
		out.pair(100, "AcDbEntity");
		out.pair(8, LAYER);
		out.pair(420, Integer.toString(trueColor));
		out.pair(999, comment(item.getReferenceId()));
		if (item.isHidden()) {
			out.pair(60, "1");
		}
		out.pair(100, "AcDbSpline");
		out.pair(210, DxfExporter.formatReal(0.0));
		out.pair(220, DxfExporter.formatReal(0.0));
		out.pair(230, DxfExporter.formatReal(1.0));
		out.pair(70, Integer.toString(flags(data)));
		out.pair(71, Integer.toString(data.degree()));
		out.pair(72, Integer.toString(data.knotCount()));
		out.pair(73, Integer.toString(data.controlPointCount()));
		out.pair(74, "0");
		for (int i = 0; i < data.knotCount(); i++) {
			out.pair(40, token(data.knot(i)));
		}
		boolean weights = weightsWritten(data);
		for (int i = 0; i < data.controlPointCount(); i++) {
			out.pair(10, token(data.x(i)));
			out.pair(20, token(data.y(i)));
			out.pair(30, DxfExporter.formatReal(0.0));
			if (weights) {
				out.pair(41, token(data.weight(i)));
			}
		}
	}

	/**
	 * Re-reads one written entity from the code pairs that follow its {@code 0 SPLINE}
	 * record and compares every data value with the record (section 5.2), together with the
	 * structure of section 4 that the definition depends on.
	 *
	 * @param codes group codes of the entity, starting at its {@code 0}
	 * @param values values aligned with {@code codes}
	 * @param data record data
	 * @return null when the written entity denotes the record exactly, else the first defect
	 */
	static String verifyWritten(List<Integer> codes, List<String> values, BSplineData data) {
		List<Double> knots = new ArrayList<>();
		List<Double> xs = new ArrayList<>();
		List<Double> ys = new ArrayList<>();
		List<Double> ws = new ArrayList<>();
		Integer flags = null;
		Integer degree = null;
		try {
			for (int i = 0; i < codes.size(); i++) {
				String value = values.get(i);
				switch (codes.get(i)) {
				case 70:
					flags = Integer.valueOf(value);
					break;
				case 71:
					degree = Integer.valueOf(value);
					break;
				case 40:
					knots.add(Double.parseDouble(value));
					break;
				case 10:
					xs.add(Double.parseDouble(value));
					break;
				case 20:
					ys.add(Double.parseDouble(value));
					break;
				case 41:
					ws.add(Double.parseDouble(value));
					break;
				default:
					break;
				}
			}
		} catch (NumberFormatException exception) {
			return "unparsable written value: " + exception.getMessage();
		}
		if (flags == null || flags != flags(data)) {
			return "flags";
		}
		if (degree == null || degree != data.degree()) {
			return "degree";
		}
		if (knots.size() != data.knotCount() || xs.size() != data.controlPointCount()
				|| ys.size() != data.controlPointCount()) {
			return "counts";
		}
		for (int i = 0; i < knots.size(); i++) {
			if (knots.get(i) != data.knot(i)) {
				return "knot " + i;
			}
		}
		for (int i = 0; i < xs.size(); i++) {
			if (xs.get(i) != data.x(i) || ys.get(i) != data.y(i)) {
				return "control point " + i;
			}
		}
		if (weightsWritten(data)) {
			if (ws.size() != data.controlPointCount()) {
				return "weight count";
			}
			for (int i = 0; i < ws.size(); i++) {
				if (ws.get(i) != data.weight(i)) {
					return "weight " + i;
				}
			}
		} else if (!ws.isEmpty()) {
			return "unexpected weights";
		}
		return null;
	}
}
