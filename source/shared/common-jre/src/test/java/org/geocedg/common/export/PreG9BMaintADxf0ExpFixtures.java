/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfImportLimits;
import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.DxfReferenceExportPreference;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshotProvider;
import org.geocedg.common.importer.dxf.DxfSplineReader;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP test fixtures: hand-written source DXF files read by the approved
 * GeoCeDG reader into admitted records (the only way a record exists), stored references with
 * synthetic identifiers, and a mutable read-only store provider. Fixture values only.
 */
public final class PreG9BMaintADxf0ExpFixtures {

	/** Quarter-circle weight {@code sqrt(2)/2}. */
	public static final double W = Math.sqrt(0.5);

	private PreG9BMaintADxf0ExpFixtures() {
	}

	/** Source SPLINE description written as DXF text with explicit tokens. */
	public static final class Source {
		final int degree;
		final String[] knots;
		final String[] xs;
		final String[] ys;
		String[] weights;
		int flags = 8;
		String handle = "2A";
		String layer = "REF";
		String zValue = "0.0";
		String insUnits = "4";
		String[] extra = {};

		Source(int degree, String[] knots, String[] xs, String[] ys) {
			this.degree = degree;
			this.knots = knots;
			this.xs = xs;
			this.ys = ys;
		}

		/**
		 * @param values weights as tokens; sets flag 4
		 * @return this
		 */
		public Source weights(String... values) {
			weights = values;
			flags |= 4;
			return this;
		}

		/**
		 * @param values unit weights written without flag 4
		 * @return this
		 */
		public Source unitWeightsWithoutFlag(String... values) {
			weights = values;
			return this;
		}

		/**
		 * @param value code-70 flags
		 * @return this
		 */
		public Source flags(int value) {
			flags = value;
			return this;
		}

		/**
		 * @param value entity handle as read (provenance only)
		 * @return this
		 */
		public Source handle(String value) {
			handle = value;
			return this;
		}

		/**
		 * @param value layer as read (provenance only)
		 * @return this
		 */
		public Source layer(String value) {
			layer = value;
			return this;
		}

		/**
		 * @param value plane z token
		 * @return this
		 */
		public Source z(String value) {
			zValue = value;
			return this;
		}

		/**
		 * @param pairs extra code/value lines inside the entity (code, value, ...)
		 * @return this
		 */
		public Source extra(String... pairs) {
			extra = pairs;
			return this;
		}

		String text() {
			StringBuilder dxf = new StringBuilder();
			pair(dxf, 0, "SECTION");
			pair(dxf, 2, "HEADER");
			pair(dxf, 9, "$ACADVER");
			pair(dxf, 1, "AC1015");
			pair(dxf, 9, "$INSUNITS");
			pair(dxf, 70, insUnits);
			pair(dxf, 0, "ENDSEC");
			pair(dxf, 0, "SECTION");
			pair(dxf, 2, "ENTITIES");
			pair(dxf, 0, "SPLINE");
			pair(dxf, 5, handle);
			pair(dxf, 100, "AcDbEntity");
			pair(dxf, 8, layer);
			pair(dxf, 100, "AcDbSpline");
			for (int i = 0; i + 1 < extra.length; i += 2) {
				dxf.append(extra[i]).append('\n').append(extra[i + 1]).append('\n');
			}
			pair(dxf, 70, Integer.toString(flags));
			pair(dxf, 71, Integer.toString(degree));
			pair(dxf, 72, Integer.toString(knots.length));
			pair(dxf, 73, Integer.toString(xs.length));
			pair(dxf, 74, "0");
			for (String knot : knots) {
				pair(dxf, 40, knot);
			}
			if (weights != null) {
				for (String weight : weights) {
					pair(dxf, 41, weight);
				}
			}
			for (int i = 0; i < xs.length; i++) {
				pair(dxf, 10, xs[i]);
				pair(dxf, 20, ys[i]);
				pair(dxf, 30, zValue);
			}
			pair(dxf, 0, "ENDSEC");
			pair(dxf, 0, "EOF");
			return dxf.toString();
		}

		private static void pair(StringBuilder dxf, int code, String value) {
			dxf.append(code).append('\n').append(value).append('\n');
		}
	}

	/**
	 * @param degree degree
	 * @param knots knot values
	 * @param xs control-point x
	 * @param ys control-point y
	 * @return source description with {@code Double.toString} tokens
	 */
	public static Source source(int degree, double[] knots, double[] xs, double[] ys) {
		return new Source(degree, tokens(knots), tokens(xs), tokens(ys));
	}

	/**
	 * @param values values
	 * @return {@code Double.toString} tokens
	 */
	public static String[] tokens(double... values) {
		String[] result = new String[values.length];
		for (int i = 0; i < values.length; i++) {
			result[i] = Double.toString(values[i]);
		}
		return result;
	}

	/**
	 * Reads a source file with the approved reader.
	 *
	 * @param source one-entity source
	 * @param fileName file name recorded as provenance
	 * @param transform import transformation
	 * @return the admitted record
	 */
	public static DxfSplineReference read(Source source, String fileName,
			DxfAffineTransform transform) {
		DxfImportReport report = DxfSplineReader.read(
				source.text().getBytes(StandardCharsets.ISO_8859_1), fileName, transform, "mm",
				DxfImportLimits.DEFAULT);
		if (report.fileCause() != null || report.records().size() != 1) {
			throw new IllegalArgumentException("fixture not admitted: " + report.fileCause()
					+ (report.rejected().isEmpty() ? "" : " " + report.rejected().get(0).cause()));
		}
		return report.records().get(0);
	}

	/**
	 * @param source one-entity source
	 * @return the admitted record, identity transformation
	 */
	public static DxfSplineReference read(Source source) {
		return read(source, "plan.dxf", DxfAffineTransform.IDENTITY);
	}

	/**
	 * Re-imports an exported DXF with the GeoCeDG reader (not an independent reader).
	 *
	 * @param dxfText exported text
	 * @return every admitted record, in file order
	 */
	public static List<DxfSplineReference> reimport(String dxfText) {
		DxfImportReport report = DxfSplineReader.read(
				dxfText.getBytes(StandardCharsets.US_ASCII), "export.dxf",
				DxfAffineTransform.IDENTITY, "mm", DxfImportLimits.DEFAULT);
		if (report.fileCause() != null) {
			throw new IllegalArgumentException("export not readable: " + report.fileCause());
		}
		if (!report.rejected().isEmpty()) {
			throw new IllegalArgumentException("export entities rejected: " + report.rejected());
		}
		return report.records();
	}

	/**
	 * @param n small ordinal
	 * @return a synthetic 32-hex identifier
	 */
	public static DxfReferenceId id(int n) {
		DxfReferenceId id = DxfReferenceId.parse(String.format(Locale.ROOT, "%032x", n + 0xa0));
		if (id == null) {
			throw new IllegalStateException();
		}
		return id;
	}

	/**
	 * @param n identifier ordinal
	 * @param record admitted record
	 * @return a visible stored reference with preference AUTO
	 */
	public static DxfStoredReference stored(int n, DxfSplineReference record) {
		return DxfStoredReference.admitted(id(n), record);
	}

	/**
	 * @param n identifier ordinal
	 * @param record admitted record
	 * @param preference persistent preference
	 * @return stored reference with that preference
	 */
	public static DxfStoredReference stored(int n, DxfSplineReference record,
			DxfReferenceExportPreference preference) {
		return DxfStoredReference.admitted(id(n), record).withExportPreference(preference);
	}

	/** Mutable read-only provider: a new snapshot instance after every change. */
	public static final class Store implements DxfReferenceStoreSnapshotProvider {
		private DxfReferenceStoreSnapshot snapshot = DxfReferenceStoreSnapshot.EMPTY;
		private int snapshots;

		/**
		 * @param references stored references in list order
		 * @return this
		 */
		public Store set(DxfStoredReference... references) {
			snapshot = DxfReferenceStoreSnapshot.of(new ArrayList<>(Arrays.asList(references)));
			return this;
		}

		@Override
		public DxfReferenceStoreSnapshot snapshot() {
			snapshots++;
			return snapshot;
		}

		/** @return number of snapshot reads */
		public int snapshotReads() {
			return snapshots;
		}
	}

	// ------------------------------------------------------------------ golden sources

	/** @return cubic polynomial, implicit unit weights, one interior knot */
	public static Source polynomialCubic() {
		return source(3, new double[] {0, 0, 0, 0, 0.5, 1, 1, 1, 1},
				new double[] {0, 1, 2, 3, 4}, new double[] {0, 2, -1, 2, 0}).handle("C1");
	}

	/** @return polynomial with explicit unit weights (flag 4 as read) */
	public static Source polynomialExplicitUnit() {
		return source(2, new double[] {0, 0, 0, 1, 1, 1}, new double[] {1, 1, 0},
				new double[] {0, 1, 5}).weights("1", "1.0", "1").handle("U1");
	}

	/** @return rational with equal weights different from 1 */
	public static Source rationalEqualWeights() {
		return source(2, new double[] {0, 0, 0, 1, 1, 1}, new double[] {1, 1, 0},
				new double[] {0, 1, 4}).weights("3", "3", "3").handle("E1");
	}

	/** @return rational quarter of the unit circle */
	public static Source quarter() {
		return source(2, new double[] {0, 0, 0, 1, 1, 1}, new double[] {1, 1, 0},
				new double[] {0, 1, 1}).weights(tokens(1, W, 1)).handle("Q1");
	}

	/** @return rational half of the unit circle with a double interior knot */
	public static Source half() {
		return source(2, new double[] {0, 0, 0, 1, 1, 2, 2, 2}, new double[] {1, 1, 0, -1, -1},
				new double[] {0, 1, 1, 1, 0}).weights(tokens(1, W, 1, W, 1)).handle("H1");
	}

	/** @return rational full unit circle, exactly closed, four double knots */
	public static Source fullCircle() {
		return source(2, new double[] {0, 0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 4},
				new double[] {1, 1, 0, -1, -1, -1, 0, 1, 1},
				new double[] {0, 1, 1, 1, 0, -1, -1, -1, 0})
				.weights(tokens(1, W, 1, W, 1, W, 1, W, 1)).handle("F1");
	}

	/** @return rational with weight ratio {@code 10^6} */
	public static Source ratioMillion() {
		return source(2, new double[] {0, 0, 0, 1, 1, 1}, new double[] {0, 1, 2},
				new double[] {0, 1, 0}).weights("1", "1000000.0", "1").handle("R6");
	}

	/**
	 * @param degree degree 1 to 7
	 * @return clamped polynomial of that degree with one interior knot of multiplicity
	 *         {@code degree} (C^0 there) and a closed control polygon
	 */
	public static Source degree(int degree) {
		int n = 2 * degree;
		double[] knots = new double[n + degree + 2];
		for (int i = 0; i < knots.length; i++) {
			knots[i] = i <= degree ? 0 : i >= n + 1 ? 2 : 1;
		}
		double[] xs = new double[n + 1];
		double[] ys = new double[n + 1];
		for (int i = 0; i <= n; i++) {
			double angle = 2 * Math.PI * i / n;
			xs[i] = i == n ? 1.0 : Math.cos(angle) * (1 + 0.125 * i);
			ys[i] = i == n ? 0.0 : Math.sin(angle) * (1 + 0.125 * i);
		}
		xs[0] = 1.0;
		ys[0] = 0.0;
		return source(degree, knots, xs, ys).handle("D" + degree);
	}
}
