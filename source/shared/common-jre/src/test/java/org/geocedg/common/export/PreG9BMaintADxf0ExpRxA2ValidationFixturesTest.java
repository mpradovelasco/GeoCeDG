/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.read;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.source;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.stored;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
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
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geogebra.common.AppCommonFactory;
import org.geogebra.common.BaseUnitTest;
import org.geogebra.common.jre.headless.AppCommon;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP, author decision RX-A2: independent validation fixtures of the two
 * proposed relative conditions of the experimental AutoCAD 2026 envelope, written and pinned by
 * SHA-256 BEFORE AutoCAD runs on them. They are built by the product exporter from synthetic
 * records with fresh seeds (the discovery sweeps replaced tokens in golden files), so the
 * thresholds are not fitted to the samples that revealed the phenomena.
 *
 * <p>Proposed conditions (thresholds from the discovery sweeps with a safety margin):</p>
 * <ul>
 * <li>C1 (inferred closure): an open reference (end points different in binary64) has an
 * end-point distance of at least {@code 1.0E-8}; closure was inferred only for distances up to
 * {@code 1.2e-10} at curve sizes up to {@code 1e3}, never above, whatever the curve size, the
 * coordinate magnitude or the gap relative to either (factor 86 below the threshold);</li>
 * <li>C2 (narrow spans): every non-empty knot span has a width of at least {@code 1.0E-2} times
 * the larger magnitude of its two knots; geometric failures appeared only for widths up to
 * {@code 1.0E-4} times that magnitude and only with a knot read up to 2 ulp off; the bound
 * {@code 4 ulp / w <= 1e-12} gives {@code 8.9e-4}; translating the knots changes the result,
 * scaling them does not, and the domain width is not explanatory.</li>
 * </ul>
 *
 * <p>Pass criteria for every fixture inside (absolute RX-A1 conditions and C1 and C2): AUDIT
 * clean, no inferred closure (code 70 and {@code vlax-curve-isClosed} unchanged), every value
 * within 4 ulp, structure of section 12.3 item 3, geometry within {@code 1e-12} relative to the
 * largest control-point magnitude. Fixtures outside are recorded as documented reader
 * limitations, positive or negative, never as PASS. The separation is robust only if every
 * inside fixture passes.</p>
 */
class PreG9BMaintADxf0ExpRxA2ValidationFixturesTest extends BaseUnitTest {

	static final double CLOSURE_GAP = 1.0E-8;
	static final double SPAN_RATIO = 1.0E-2;
	private static final Path TABLE = Paths.get("..", "..", "..", "geocedg", "validation",
			"export", "dxf-reference-export", "rx-a2-validation-fixtures.sha256");
	private final GeometryExportService service = new GeometryExportService();

	@Override
	public AppCommon createAppCommon() {
		return AppCommonFactory.create(new AppConfigGeoCeDG(true));
	}

	/** Case with its expected side of the proposed envelope. */
	private static final class Case {
		final String name;
		final Source source;
		final String expected;

		Case(String name, Source source, String expected) {
			this.name = name;
			this.source = source;
			this.expected = expected;
		}
	}

	private static double sev(Random random) {
		// a 17-significant-digit factor in [1, 2): exercises the decimal parse of the reader
		return Double.parseDouble("1." + String.format(Locale.ROOT, "%016d",
				Math.floorMod(random.nextLong(), 10_000_000_000_000_000L)));
	}

	/** Open degree-3 polynomial curve of a given size and offset with an end gap of length g. */
	private static Source closureCase(Random random, double size, double offset, double gap,
			int degree) {
		int n = 6;
		double[] xs = new double[n + 1];
		double[] ys = new double[n + 1];
		for (int i = 0; i < n; i++) {
			double angle = 2 * Math.PI * i / n;
			xs[i] = offset + size * Math.cos(angle) * (0.8 + 0.4 * random.nextDouble());
			ys[i] = offset + size * Math.sin(angle) * (0.8 + 0.4 * random.nextDouble());
		}
		double direction = 2 * Math.PI * random.nextDouble();
		// the binary64 end point is rounded: grow the requested gap by tiny steps until the
		// exact distance is not below it (a boundary case stays on its side)
		double requested = gap;
		BigDecimal target = new BigDecimal(gap).multiply(new BigDecimal(gap));
		for (int attempt = 0; attempt < 200; attempt++) {
			xs[n] = xs[0] + requested * Math.cos(direction);
			ys[n] = ys[0] + requested * Math.sin(direction);
			BigDecimal dx = new BigDecimal(xs[n]).subtract(new BigDecimal(xs[0]));
			BigDecimal dy = new BigDecimal(ys[n]).subtract(new BigDecimal(ys[0]));
			if (dx.multiply(dx).add(dy.multiply(dy)).compareTo(target) >= 0) {
				break;
			}
			requested *= 1.0001;
		}
		double[] knots = new double[n + degree + 2];
		for (int i = 0; i < knots.length; i++) {
			knots[i] = Math.max(0, Math.min(n - degree + 1, i - degree));
		}
		return source(degree, knots, xs, ys);
	}

	/** Degree-p open curve whose knots have spans of a given ratio at a given magnitude. */
	private static Source spanCase(Random random, double magnitude, double ratio, int degree,
			double translate, double scale) {
		int n = 8;
		double[] interior = new double[n - degree];
		double first = magnitude * sev(random);
		double u = first;
		for (int i = 0; i < interior.length; i++) {
			// alternate narrow spans whose width over the larger knot is exactly about r, and
			// wide spans; r stays on the requested side of the ratio
			double r = ratio * (1.0 + 0.1 * random.nextDouble());
			double width = i % 2 == 0 ? r * u / (1 - r) : u * 0.3 + 1;
			u = u + width;
			interior[i] = u;
		}
		double start = first - (first * 0.5 + 1);
		double end = u + Math.abs(u) * 0.3 + 1;
		double[] knots = new double[n + degree + 2];
		for (int i = 0; i < knots.length; i++) {
			double value = i <= degree ? start : i >= n + 1 ? end : interior[i - degree - 1];
			knots[i] = value * scale + translate;
		}
		double[] xs = new double[n + 1];
		double[] ys = new double[n + 1];
		for (int i = 0; i <= n; i++) {
			xs[i] = i + random.nextDouble();
			ys[i] = (i % 3) - 1 + random.nextDouble();
		}
		return source(degree, knots, xs, ys);
	}

	/** Test-side evaluation of the proposed C1 and C2 on the written record (exact). */
	static List<String> proposedConditions(DxfSplineReference record) {
		List<String> outside = new ArrayList<>();
		org.geocedg.common.math.bspline.BSplineData data = record.data();
		int last = data.controlPointCount() - 1;
		BigDecimal dx = new BigDecimal(data.x(last)).subtract(new BigDecimal(data.x(0)));
		BigDecimal dy = new BigDecimal(data.y(last)).subtract(new BigDecimal(data.y(0)));
		BigDecimal squared = dx.multiply(dx).add(dy.multiply(dy));
		boolean open = squared.signum() != 0;
		BigDecimal gap = new BigDecimal(CLOSURE_GAP);
		if (open && squared.compareTo(gap.multiply(gap)) < 0) {
			outside.add("CLOSURE_GAP_BELOW_ENVELOPE");
		}
		for (int i = 0; i + 1 < data.knotCount(); i++) {
			double a = data.knot(i);
			double b = data.knot(i + 1);
			if (a < b) {
				BigDecimal width = new BigDecimal(b).subtract(new BigDecimal(a));
				BigDecimal magnitude = new BigDecimal(Math.max(Math.abs(a), Math.abs(b)));
				if (width.compareTo(magnitude.multiply(new BigDecimal(SPAN_RATIO))) < 0) {
					outside.add("RELATIVE_SPAN_BELOW_ENVELOPE");
					break;
				}
			}
		}
		for (DxfReferenceAutoCadEnvelope.Violation violation
				: DxfReferenceAutoCadEnvelope.check(data)) {
			// the absolute RX-A1 conditions only: the pinned manifest predates the product
			// implementation of C1 and C2, which proposedConditions mirrors independently
			DxfReferenceAutoCadEnvelope.Condition condition = violation.getCondition();
			if (condition != DxfReferenceAutoCadEnvelope.Condition.CLOSURE_GAP_BELOW_ENVELOPE
					&& condition != DxfReferenceAutoCadEnvelope.Condition
							.RELATIVE_SPAN_BELOW_ENVELOPE) {
				outside.add("ABSOLUTE_ENVELOPE");
				break;
			}
		}
		return outside;
	}

	private List<Case> cases() {
		List<Case> cases = new ArrayList<>();
		Random random = new Random(0x5EED_A2L);
		int id = 0;
		// C1: closure, inside (gap >= 1e-8) and just outside
		double[] sizes = {1e-6, 1e-3, 1.0, 1e3, 1e6};
		double[] offsets = {0.0, 7.3, 1e4};
		double[] insideGaps = {1.0E-8, 1.1e-8, 2e-8, 1e-7};
		double[] outsideGaps = {9.0e-9, 5e-9, 1e-9, 2e-10, 5e-11};
		for (double size : sizes) {
			for (double offset : offsets) {
				for (double gap : insideGaps) {
					cases.add(new Case(String.format(Locale.ROOT, "v1-%03d", id++),
							closureCase(random, size, offset, gap, 2 + (id % 2)), "inside"));
				}
				for (double gap : outsideGaps) {
					cases.add(new Case(String.format(Locale.ROOT, "v2-%03d", id++),
							closureCase(random, size, offset, gap, 2 + (id % 2)), "outside"));
				}
			}
		}
		// C2: spans, inside (ratio >= 1e-2) with translated and scaled twins, and outside
		double[] magnitudes = {1.0, 37.5, 1e3, 1e5, 1e7};
		double[] insideRatios = {1.0E-2, 1.5e-2, 5e-2, 0.2};
		double[] outsideRatios = {9.0e-3, 1e-3, 1e-4, 1e-6};
		for (double magnitude : magnitudes) {
			for (int degree = 1; degree <= 3; degree++) {
				for (double ratio : insideRatios) {
					long seed = random.nextLong();
					cases.add(new Case(String.format(Locale.ROOT, "v3-%03d", id++),
							spanCase(new Random(seed), magnitude, ratio * 1.01, degree, 0, 1),
							"inside"));
					cases.add(new Case(String.format(Locale.ROOT, "v3-%03d-scaled", id++),
							spanCase(new Random(seed), magnitude, ratio * 1.01, degree, 0, 64),
							"inside"));
					cases.add(new Case(String.format(Locale.ROOT, "v3-%03d-translated", id++),
							spanCase(new Random(seed), magnitude, ratio * 1.01, degree,
									magnitude * 0.25, 1), "computed"));
				}
				for (double ratio : outsideRatios) {
					long seed = random.nextLong();
					cases.add(new Case(String.format(Locale.ROOT, "v4-%03d", id++),
							spanCase(new Random(seed), magnitude, ratio, degree, 0, 1),
							"outside"));
					cases.add(new Case(String.format(Locale.ROOT, "v4-%03d-translated", id++),
							spanCase(new Random(seed), magnitude, ratio, degree,
									magnitude * 100, 1), "outside"));
				}
			}
		}
		// adversarial combinations of the absolute and relative conditions
		Source boundaryAll = closureCase(random, 1.0, 0.0, 1.0E-8, 2)
				.weights("1.0E-8", "2.0E-8", "1.5E-8", "1.0E-8", "1.2E-8", "1.0E-8", "1.0E-8");
		cases.add(new Case("v5-boundary-weights-gap", boundaryAll, "inside"));
		cases.add(new Case("v5-huge-coordinates-gap", closureCase(random, 1e60, 1e69, 1e55, 3),
				"inside"));
		cases.add(new Case("v5-offset-span-magnitude", spanCase(random, 1e7, 1.2e-2, 3, 0, 1),
				"inside"));
		cases.add(new Case("v6-weight-outside-only", closureCase(random, 1.0, 0.0, 1e-6, 2)
				.weights("1.0E-9", "1.0E-9", "1.0E-9", "1.0E-9", "1.0E-9", "1.0E-9", "1.0E-9"),
				"outside"));
		cases.add(new Case("v6-gap-outside-span-inside", closureCase(random, 1e3, 1e4, 3e-9, 3),
				"outside"));
		cases.add(new Case("v6-span-outside-gap-inside", spanCase(random, 1e5, 5e-4, 2, 0, 1),
				"outside"));
		return cases;
	}

	private String export(DxfStoredReference reference) {
		GeometryExportPreflight preflight = PreG9BMaintADxf0ExpTestSupport.preflight(service,
				Collections.emptyList(), GeometryExportContext.UNSPECIFIED,
				new Store().set(reference), getConstruction(), Collections.emptyMap());
		assertTrue(preflight.isWritable());
		return service.encode(preflight).getDxfText();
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
	void validationFixturesArePinnedBeforeAutoCadRuns() throws IOException {
		Map<String, String> files = new LinkedHashMap<>();
		StringBuilder manifest = new StringBuilder("{\n");
		int inside = 0;
		for (Case c : cases()) {
			DxfSplineReference record = read(c.source);
			List<String> conditions = proposedConditions(record);
			String side = conditions.isEmpty() ? "inside" : "outside";
			// the product implementation of C1 and C2 agrees with this independent mirror
			List<String> relative = new ArrayList<>(conditions);
			relative.remove("ABSOLUTE_ENVELOPE");
			List<String> product = new ArrayList<>();
			for (DxfReferenceAutoCadEnvelope.Violation violation
					: DxfReferenceAutoCadEnvelope.check(record.data())) {
				if (violation.getCondition() == DxfReferenceAutoCadEnvelope.Condition
						.CLOSURE_GAP_BELOW_ENVELOPE || violation.getCondition()
						== DxfReferenceAutoCadEnvelope.Condition.RELATIVE_SPAN_BELOW_ENVELOPE) {
					product.add(violation.getCondition().name());
				}
			}
			assertEquals(relative, product, c.name);
			if (!"computed".equals(c.expected)) {
				assertEquals(c.expected, side, c.name + " " + conditions);
			}
			inside += "inside".equals(side) ? 1 : 0;
			files.put(c.name, export(stored(1, record)));
			manifest.append("  \"").append(c.name).append(".dxf\": {\"side\": \"").append(side)
					.append("\", \"conditions\": \"").append(String.join(" ", conditions))
					.append("\"},\n");
		}
		manifest.setLength(manifest.length() - 2);
		manifest.append("\n}\n");
		assertTrue(inside >= 150, "inside cases " + inside);
		StringBuilder table = new StringBuilder();
		for (Map.Entry<String, String> file : files.entrySet()) {
			table.append(sha256(file.getValue())).append("  ").append(file.getKey())
					.append(".dxf\n");
		}
		table.append(sha256(manifest.toString())).append("  manifest.json\n");
		String out = System.getProperty("geocedg.exp.rxa2.out",
				System.getenv("GEOCEDG_EXP_RXA2_OUT"));
		if (out != null && !out.isEmpty()) {
			Path directory = Paths.get(out);
			Files.createDirectories(directory);
			for (Map.Entry<String, String> file : files.entrySet()) {
				Files.write(directory.resolve(file.getKey() + ".dxf"),
						file.getValue().getBytes(StandardCharsets.US_ASCII));
			}
			Files.write(directory.resolve("manifest.json"),
					manifest.toString().getBytes(StandardCharsets.US_ASCII));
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
