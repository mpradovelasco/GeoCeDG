/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfImportLimits;
import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.DxfSplineReader;

/**
 * Deterministic DXF corpus of the DXF batch tests, ported from the S0-R3 probes
 * ({@code cedg-dxf-batch-import/v1} section 17): polynomial splines (exact conversion), rational
 * splines with equal weights (exact conversion), rational splines with unequal weights
 * (approximation expected to succeed), rational splines with wild weights and many spans
 * (approximation expected to fail by tolerance) and splines with more than 128 points (neither).
 */
final class GeoCeDGDxfBatchTestCorpus {

	/** Corpus classes. */
	enum Kind {
		/** polynomial: exact conversion */
		P,
		/** rational, equal weights: exact conversion */
		EW,
		/** rational, unequal weights: approximation succeeds */
		RA,
		/** rational, wild weights: approximation fails by tolerance */
		RJ,
		/** more than 128 points: kept as a reference */
		NA
	}

	/** One entity class: kind, degree, control points. */
	record Spec(Kind kind, int degree, int points) {
	}

	static final Spec P6 = new Spec(Kind.P, 3, 6);
	static final Spec EW12 = new Spec(Kind.EW, 3, 12);
	static final Spec RA8 = new Spec(Kind.RA, 2, 8);
	static final Spec RJ100 = new Spec(Kind.RJ, 3, 100);
	static final Spec NA200 = new Spec(Kind.NA, 3, 200);

	private static final String[] HEADER = {"0", "SECTION", "2", "HEADER", "9", "$ACADVER", "1",
		"AC1015", "9", "$INSUNITS", "70", "4", "0", "ENDSEC", "0", "SECTION", "2", "ENTITIES"};

	private GeoCeDGDxfBatchTestCorpus() {
	}

	/**
	 * @param specs entity classes, in file order
	 * @param prefix handle prefix
	 * @return the DXF text
	 */
	static String dxf(List<Spec> specs, String prefix) {
		StringBuilder text = new StringBuilder();
		lines(text, List.of(HEADER));
		for (int i = 0; i < specs.size(); i++) {
			double dx = 250.0 * (i % 40);
			double dy = 20.0 * (i / 40);
			entity(text, specs.get(i), prefix + Integer.toHexString(0x1000 + i)
					.toUpperCase(Locale.ROOT), dx, dy, 1_000_003L * i + 17);
		}
		lines(text, List.of("0", "ENDSEC", "0", "EOF"));
		return text.toString();
	}

	/**
	 * @param app document (construction unit)
	 * @param specs entity classes
	 * @param prefix handle prefix
	 * @return the read report, identity transform
	 */
	static DxfImportReport read(AppGeoCeDG app, List<Spec> specs, String prefix) {
		return DxfSplineReader.read(dxf(specs, prefix).getBytes(StandardCharsets.US_ASCII),
				prefix + ".dxf", DxfAffineTransform.IDENTITY,
				GeoCeDGDxfReferenceImport.documentUnit(app), DxfImportLimits.DEFAULT);
	}

	/**
	 * @param count number of entities
	 * @param spec entity class
	 * @return {@code count} copies of the class
	 */
	static List<Spec> repeat(int count, Spec spec) {
		List<Spec> out = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			out.add(spec);
		}
		return out;
	}

	private static void lines(StringBuilder text, List<String> groups) {
		for (String group : groups) {
			text.append(group).append('\n');
		}
	}

	private static void entity(StringBuilder text, Spec spec, String handle, double dx, double dy,
			long seed) {
		Random random = new Random(seed);
		int q = spec.degree();
		int c = spec.points();
		boolean rational = spec.kind() != Kind.P;
		List<String> g = new ArrayList<>(List.of("0", "SPLINE", "5", handle, "8",
				"L" + spec.kind(), "70", rational ? "12" : "8", "71", Integer.toString(q), "72",
				Integer.toString(c + q + 1), "73", Integer.toString(c)));
		int interior = c - q - 1;
		for (int i = 0; i <= q; i++) {
			g.add("40");
			g.add("0");
		}
		for (int i = 1; i <= interior; i++) {
			g.add("40");
			g.add(Double.toString((double) i / (interior + 1)));
		}
		for (int i = 0; i <= q; i++) {
			g.add("40");
			g.add("1");
		}
		if (rational) {
			for (int i = 0; i < c; i++) {
				double w = switch (spec.kind()) {
				case EW -> 2.0;
				case RA -> (i % 2 == 0) ? 1.0 : 0.7071067811865476;
				case RJ -> Math.exp((random.nextDouble() * 2 - 1) * Math.log(50));
				default -> 0.5 + random.nextDouble();
				};
				g.add("41");
				g.add(Double.toString(w));
			}
		}
		double amplitude = spec.kind() == Kind.RJ ? 6.0 : 1.5;
		for (int i = 0; i < c; i++) {
			double x = dx + i * (spec.kind() == Kind.RJ ? 0.3 : 1.0);
			double y = dy + ((i % 2 == 0) ? 0 : amplitude)
					+ (spec.kind() == Kind.RJ ? random.nextDouble() * amplitude : 0.0);
			g.add("10");
			g.add(Double.toString(x));
			g.add("20");
			g.add(Double.toString(y));
			g.add("30");
			g.add("0");
		}
		lines(text, g);
	}
}
