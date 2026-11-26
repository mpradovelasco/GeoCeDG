/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.read;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.source;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.stored;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.Source;
import org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.Store;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geogebra.common.AppCommonFactory;
import org.geogebra.common.BaseUnitTest;
import org.geogebra.common.jre.headless.AppCommon;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP external conformance fixtures ({@code cedg-reference-export/v1}
 * sections 12.1 to 12.3, RX-16, RX-17): the golden files are produced by the product exporter
 * (references-only exports) and pinned by SHA-256 in
 * {@code geocedg/validation/export/dxf-reference-export/fixtures.sha256}. With the system
 * property {@code geocedg.exp.fixtures.out} (or the environment variable
 * {@code GEOCEDG_EXP_FIXTURES_OUT}) the files are also written to that directory, for
 * the AutoCAD Core Console and ezdxf scripts under {@code tools/conformance/}; those readers
 * are external validation tools, never product dependencies.
 */
class PreG9BMaintADxf0ExpConformanceFixturesTest extends BaseUnitTest {

	private static final Path TABLE = Paths.get("..", "..", "..", "geocedg", "validation",
			"export", "dxf-reference-export", "fixtures.sha256");
	private final GeometryExportService service = new GeometryExportService();

	@Override
	public AppCommon createAppCommon() {
		return AppCommonFactory.create(new AppConfigGeoCeDG(true));
	}

	private String export(List<DxfStoredReference> references) {
		GeometryExportPreflight preflight = PreG9BMaintADxf0ExpTestSupport.preflight(service,
				Collections.emptyList(), GeometryExportContext.UNSPECIFIED,
				new Store().set(references.toArray(new DxfStoredReference[0])),
				getConstruction(), Collections.emptyMap());
		assertTrue(preflight.isWritable());
		assertEquals(references.size(), preflight.getReferences().getWrittenCount());
		return service.encode(preflight).getDxfText();
	}

	private String exportOne(Source source) {
		List<DxfStoredReference> one = new ArrayList<>();
		one.add(stored(1, read(source)));
		return export(one);
	}

	/** Random value with a two-digit exponent token: sign, 17 digits, exponent in range. */
	private static double decade(Random random, int minExponent, int maxExponent) {
		while (true) {
			StringBuilder digits = new StringBuilder();
			digits.append(1 + random.nextInt(9)).append('.');
			for (int i = 0; i < 16; i++) {
				digits.append(random.nextInt(10));
			}
			int exponent = minExponent + random.nextInt(maxExponent - minExponent + 1);
			double value = Double.parseDouble((random.nextBoolean() ? "-" : "") + digits + "E"
					+ exponent);
			if (!DxfReferenceSplineWriter.hasThreeDigitExponent(Double.toString(value))) {
				return value;
			}
		}
	}

	private Map<String, String> fixtures() {
		Map<String, String> files = new LinkedHashMap<>();
		files.put("rx2-poly-cubic", exportOne(PreG9BMaintADxf0ExpFixtures.polynomialCubic()));
		files.put("rx2-poly-explicit-unit",
				exportOne(PreG9BMaintADxf0ExpFixtures.polynomialExplicitUnit()));
		files.put("rx2-rational-equal-weights",
				exportOne(PreG9BMaintADxf0ExpFixtures.rationalEqualWeights()));
		files.put("rx2-rational-quarter", exportOne(PreG9BMaintADxf0ExpFixtures.quarter()));
		files.put("rx2-rational-half", exportOne(PreG9BMaintADxf0ExpFixtures.half()));
		files.put("rx2-rational-full-circle",
				exportOne(PreG9BMaintADxf0ExpFixtures.fullCircle()));
		files.put("rx2-rational-ratio-1e6",
				exportOne(PreG9BMaintADxf0ExpFixtures.ratioMillion()));
		for (int degree = 1; degree <= 7; degree++) {
			files.put("rx2-degree-" + degree,
					exportOne(PreG9BMaintADxf0ExpFixtures.degree(degree)));
		}
		files.put("rx4-extremes", exportOne(source(1,
				new double[] {0, 0, 0.1, 0.30000000000000004, 0.7, 0.9, 1, 1},
				new double[] {-0.0, 1.0E-99, -1.0E-99, Math.nextDown(1.0E100),
					-Math.nextDown(1.0E100), 0.1 + 0.2},
				new double[] {0.0, 2.2250738585072014E-99, 123456789.12345678, -0.0,
					Math.nextUp(1.0), 1.7976931348623157E99})));
		Random random = new Random(20261126L);
		List<DxfStoredReference> coordinates = new ArrayList<>();
		for (int r = 0; r < 30; r++) {
			int n = 30;
			double[] knots = new double[n + 3];
			double[] xs = new double[n + 1];
			double[] ys = new double[n + 1];
			for (int i = 0; i < knots.length; i++) {
				knots[i] = Math.max(0, Math.min(n, i - 1));
			}
			for (int i = 0; i <= n; i++) {
				xs[i] = decade(random, -99, 99);
				ys[i] = decade(random, -99, 99);
			}
			coordinates.add(stored(100 + r, read(source(1, knots, xs, ys).handle("S" + r))));
		}
		files.put("rx16-sweep-coordinates", export(coordinates));
		List<DxfStoredReference> knotSweep = new ArrayList<>();
		for (int r = 0; r < 10; r++) {
			int n = 20;
			double[] interior = new double[n - 1];
			for (int i = 0; i < interior.length; i++) {
				interior[i] = Math.abs(decade(random, -99, 99));
			}
			java.util.Arrays.sort(interior);
			double[] knots = new double[n + 3];
			knots[0] = 0;
			knots[1] = 0;
			for (int i = 0; i < interior.length; i++) {
				knots[i + 2] = interior[i];
			}
			double end = Math.nextUp(interior[interior.length - 1]) * 2;
			knots[n + 1] = end;
			knots[n + 2] = end;
			double[] xs = new double[n + 1];
			double[] ys = new double[n + 1];
			for (int i = 0; i <= n; i++) {
				xs[i] = i;
				ys[i] = (i % 3) - 1;
			}
			knotSweep.add(stored(200 + r, read(source(1, knots, xs, ys).handle("K" + r))));
		}
		files.put("rx16-sweep-knots", export(knotSweep));
		List<DxfStoredReference> weightSweep = new ArrayList<>();
		for (int r = 0; r < 10; r++) {
			int n = 10;
			double[] knots = new double[n + 4];
			for (int i = 0; i < knots.length; i++) {
				knots[i] = Math.max(0, Math.min(n - 1, i - 2));
			}
			double[] xs = new double[n + 1];
			double[] ys = new double[n + 1];
			String[] weights = new String[n + 1];
			int scale = -50 + random.nextInt(96);
			for (int i = 0; i <= n; i++) {
				xs[i] = Math.cos(i * 0.5) * (1 + i);
				ys[i] = Math.sin(i * 0.5) * (1 + i);
				// import predicate 12: max w / min w <= 10^6 within one reference
				weights[i] = Double.toString(Math.abs(decade(random, scale, scale + 4)));
			}
			weightSweep.add(stored(300 + r, read(source(2, knots, xs, ys).weights(weights)
					.handle("W" + r))));
		}
		files.put("rx16-sweep-weights", export(weightSweep));
		// RX-A1 (section 12.4): random sweeps inside the experimental AutoCAD envelope; the
		// three sweeps above are the adversarial fixtures outside it
		List<DxfStoredReference> coordinatesInside = new ArrayList<>();
		for (int r = 0; r < 30; r++) {
			int n = 30;
			double[] knots = new double[n + 3];
			double[] xs = new double[n + 1];
			double[] ys = new double[n + 1];
			for (int i = 0; i < knots.length; i++) {
				knots[i] = Math.max(0, Math.min(n, i - 1));
			}
			for (int i = 0; i <= n; i++) {
				xs[i] = decade(random, -99, 69);
				ys[i] = decade(random, -99, 69);
			}
			coordinatesInside.add(stored(400 + r, read(source(1, knots, xs, ys)
					.handle("SE" + r))));
		}
		files.put("rx16-envelope-sweep-coordinates", export(coordinatesInside));
		List<DxfStoredReference> knotsInside = new ArrayList<>();
		for (int r = 0; r < 10; r++) {
			int n = 20;
			double[] knots = new double[n + 3];
			double cumulative = 0;
			for (int i = 2; i <= n + 1; i++) {
				// gaps of at least 1.0E-7 keep every rounded span width above 1.0E-8
				cumulative += Math.abs(decade(random, -7, 2));
				knots[i] = cumulative;
			}
			knots[n + 2] = knots[n + 1];
			double[] xs = new double[n + 1];
			double[] ys = new double[n + 1];
			for (int i = 0; i <= n; i++) {
				xs[i] = i;
				ys[i] = (i % 3) - 1;
			}
			knotsInside.add(stored(500 + r, read(source(1, knots, xs, ys).handle("KE" + r))));
		}
		files.put("rx16-envelope-sweep-knots", export(knotsInside));
		List<DxfStoredReference> weightsInside = new ArrayList<>();
		for (int r = 0; r < 10; r++) {
			int n = 10;
			double[] knots = new double[n + 4];
			for (int i = 0; i < knots.length; i++) {
				knots[i] = Math.max(0, Math.min(n - 1, i - 2));
			}
			double[] xs = new double[n + 1];
			double[] ys = new double[n + 1];
			String[] weights = new String[n + 1];
			int scale = -8 + random.nextInt(55);
			for (int i = 0; i <= n; i++) {
				xs[i] = Math.cos(i * 0.5) * (1 + i);
				ys[i] = Math.sin(i * 0.5) * (1 + i);
				weights[i] = Double.toString(Math.abs(decade(random, scale, scale + 4)));
			}
			weightsInside.add(stored(600 + r, read(source(2, knots, xs, ys).weights(weights)
					.handle("WE" + r))));
		}
		files.put("rx16-envelope-sweep-weights", export(weightsInside));
		// the weights sweep is inside the envelope; the coordinates and knots sweeps revealed
		// the RX-A2 relative conditions and stay negative evidence: under RX-A2 each holds
		// references outside (C1, C2), never reclassified as conformant
		assertEnvelope(files.get("rx16-envelope-sweep-weights"), true);
		assertSomeOutside(files.get("rx16-envelope-sweep-coordinates"),
				DxfReferenceAutoCadEnvelope.Condition.CLOSURE_GAP_BELOW_ENVELOPE);
		assertSomeOutside(files.get("rx16-envelope-sweep-knots"),
				DxfReferenceAutoCadEnvelope.Condition.RELATIVE_SPAN_BELOW_ENVELOPE);
		return files;
	}

	private static void assertEnvelope(String text, boolean inside) {
		for (org.geocedg.common.importer.dxf.DxfSplineReference record
				: PreG9BMaintADxf0ExpFixtures.reimport(text)) {
			assertEquals(inside, DxfReferenceAutoCadEnvelope.check(record.sourceData())
					.isEmpty(), record.handle());
		}
	}

	private static void assertSomeOutside(String text,
			DxfReferenceAutoCadEnvelope.Condition condition) {
		boolean found = false;
		for (org.geocedg.common.importer.dxf.DxfSplineReference record
				: PreG9BMaintADxf0ExpFixtures.reimport(text)) {
			for (DxfReferenceAutoCadEnvelope.Violation violation
					: DxfReferenceAutoCadEnvelope.check(record.sourceData())) {
				found |= violation.getCondition() == condition;
			}
		}
		assertTrue(found, condition.name());
	}

	private static String sha256(String text) {
		try {
			StringBuilder hex = new StringBuilder();
			for (byte value : MessageDigest.getInstance("SHA-256")
					.digest(text.getBytes(StandardCharsets.US_ASCII))) {
				hex.append(String.format(Locale.ROOT, "%02x", value & 0xff));
			}
			return hex.toString();
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException(exception);
		}
	}

	@Test
	void goldenFixturesAreTheProductExporterOutputPinnedBySha256() throws IOException {
		Map<String, String> files = fixtures();
		StringBuilder table = new StringBuilder();
		for (Map.Entry<String, String> file : files.entrySet()) {
			assertFalse(file.getValue().isEmpty());
			table.append(sha256(file.getValue())).append("  ").append(file.getKey())
					.append(".dxf\n");
		}
		String out = System.getProperty("geocedg.exp.fixtures.out",
				System.getenv("GEOCEDG_EXP_FIXTURES_OUT"));
		if (out != null && !out.isEmpty()) {
			Path directory = Paths.get(out);
			Files.createDirectories(directory);
			for (Map.Entry<String, String> file : files.entrySet()) {
				Files.write(directory.resolve(file.getKey() + ".dxf"),
						file.getValue().getBytes(StandardCharsets.US_ASCII));
			}
			Files.write(directory.resolve("fixtures.sha256"),
					table.toString().getBytes(StandardCharsets.US_ASCII));
		}
		List<String> pinned = new ArrayList<>();
		for (String line : Files.readAllLines(TABLE, StandardCharsets.US_ASCII)) {
			if (!line.trim().isEmpty() && !line.startsWith("#")) {
				pinned.add(line.trim());
			}
		}
		List<String> produced = new ArrayList<>();
		for (String line : table.toString().split("\n")) {
			produced.add(line.trim());
		}
		assertEquals(pinned, produced, "java.version " + System.getProperty("java.version"));
	}
}
