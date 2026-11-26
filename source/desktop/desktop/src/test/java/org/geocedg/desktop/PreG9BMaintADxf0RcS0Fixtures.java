/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * PRE-G9B-MAINT-A-DXF0-RC-S0 fixtures: a synthetic {@code geocedg_references.xml} entry
 * written in the form of {@code cedg-reference-store/v1} section 5, and deterministic
 * archives that carry it. The class uses only the Java platform, so that the scratch probe
 * of an isolated GeoCeDG 1.2.2 image builds byte-identical containers from it.
 *
 * <p>The entry holds one reference: the rational quarter circle of the A-DXF0 fixtures
 * (degree 2, three control points, explicit weights, identity transformation, no plane
 * normal groups), so it declares {@code count="1"} and {@code values="28"}
 * ({@code K + (4 + e) c + 7 + g = 6 + 15 + 7 + 0}). The current product does not read the
 * entry; its consistency with a real import is checked separately against the importer.</p>
 */
final class PreG9BMaintADxf0RcS0Fixtures {
	static final String STORE_ENTRY = "geocedg_references.xml";
	static final String XML_ENTRY = "geogebra.xml";
	static final String STORE_CONTRACT = "cedg-reference-store/v1";
	static final String DXF_BASE_NAME = "rc-s0-quarter.dxf";
	static final String DOCUMENT_UNIT = "mm";
	/** A fixed 128-bit identifier; in the product it would be minted at admission. */
	static final String REFERENCE_ID = "6f1c2a9e4b7d40e8a3c5f29d1e8b7a64";
	static final String SOURCE_DIGEST =
			"03f40ea16fc6af5087134ec358d6312485820b7163c587bbac0efa24c37c7b6f";
	static final String DATA_DIGEST =
			"03f40ea16fc6af5087134ec358d6312485820b7163c587bbac0efa24c37c7b6f";
	static final double W = 0.7071067811865476;
	private static final LocalDateTime ENTRY_TIME = LocalDateTime.of(2026, 1, 1, 0, 0);

	private PreG9BMaintADxf0RcS0Fixtures() {
	}

	/** One stored reference, as the fields of section 5.1 list it. */
	record Reference(String id, String fileSha256, String baseName, String acadVersion,
			Integer insUnits, String documentUnit, String handle, String layer, int ordinal,
			double planeZ, boolean rationalFlag, boolean explicitWeights, double[] coefficients,
			int degree, double[] knots, double[] x, double[] y, double[] w, double[] dataX,
			double[] dataY, String sourceDigest, String dataDigest,
			List<String> diagnosticCodes, List<Integer> unrecognized) {
	}

	/** @return ASCII DXF with only the quarter circle Q1 of the A-DXF0 Desktop fixture */
	static String dxf() {
		String[] lines = {"0", "SECTION", "2", "HEADER", "9", "$ACADVER", "1", "AC1015", "9",
			"$INSUNITS", "70", "4", "0", "ENDSEC", "0", "SECTION", "2", "ENTITIES",
			"0", "SPLINE", "5", "Q1", "8", "REF", "70", "12", "71", "2", "72", "6", "73", "3",
			"40", "0.0", "40", "0.0", "40", "0.0", "40", "1.0", "40", "1.0", "40", "1.0",
			"41", "1.0", "41", Double.toString(W), "41", "1.0",
			"10", "1.0", "20", "0.0", "30", "0.0", "10", "1.0", "20", "1.0", "30", "0.0",
			"10", "0.0", "20", "1.0", "30", "0.0",
			"0", "ENDSEC", "0", "EOF"};
		StringBuilder text = new StringBuilder();
		for (String line : lines) {
			text.append(line).append('\n');
		}
		return text.toString();
	}

	static byte[] dxfBytes() {
		return dxf().getBytes(StandardCharsets.US_ASCII);
	}

	/** @return the stored form of the quarter circle Q1 imported with the identity */
	static Reference quarterCircle() {
		double[] knots = {0, 0, 0, 1, 1, 1};
		double[] x = {1, 1, 0};
		double[] y = {0, 1, 1};
		return new Reference(REFERENCE_ID, sha256(dxfBytes()), DXF_BASE_NAME, "AC1015", 4,
				DOCUMENT_UNIT, "Q1", "REF", 1, 0.0, true, true, new double[] {1, 0, 0, 1, 0, 0},
				2, knots, x, y, new double[] {1, W, 1}, x.clone(), y.clone(), SOURCE_DIGEST,
				DATA_DIGEST, List.of(), List.of());
	}

	/** Section 5.2 item 12: {@code v_r = K_r + (4 + e_r) c_r + 7 + g_r}; no normal groups. */
	static int values(Reference reference) {
		int controlPoints = reference.x().length;
		return reference.knots().length + (4 + (reference.explicitWeights() ? 1 : 0))
				* controlPoints + 7;
	}

	/** @return the entry text: no indentation, no text between elements (section 5.1) */
	static String storeXml(List<Reference> references) {
		int values = references.stream().mapToInt(PreG9BMaintADxf0RcS0Fixtures::values).sum();
		StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
				.append("<geocedgReferenceStore contract=\"").append(STORE_CONTRACT)
				.append("\" count=\"").append(references.size()).append("\" values=\"")
				.append(values).append("\">");
		for (Reference r : references) {
			xml.append("<reference id=\"").append(r.id())
					.append("\" record=\"dxf-spline-reference/v1\" visible=\"true\""
							+ " export=\"AUTO\">")
					.append("<file sha256=\"").append(r.fileSha256()).append("\" baseName=\"")
					.append(r.baseName()).append("\" acadVersion=\"").append(r.acadVersion())
					.append('"');
			if (r.insUnits() != null) {
				xml.append(" insUnits=\"").append(r.insUnits()).append('"');
			}
			xml.append(" documentUnit=\"").append(r.documentUnit()).append("\"/>")
					.append("<entity handle=\"").append(r.handle()).append("\" layer=\"")
					.append(r.layer()).append("\" ordinal=\"").append(r.ordinal())
					.append("\" planeZ=\"").append(hex(r.planeZ()))
					.append("\" normalGroups=\"none\"/>")
					.append("<representation rationalFlag=\"")
					.append(r.rationalFlag() ? "SET" : "CLEAR").append("\" weights=\"")
					.append(r.explicitWeights() ? "EXPLICIT" : "IMPLICIT").append("\"/>")
					.append("<transform coefficients=\"").append(hex(r.coefficients()))
					.append("\"/>")
					.append("<source degree=\"").append(r.degree()).append("\" controlPoints=\"")
					.append(r.x().length).append("\" knots=\"").append(hex(r.knots()))
					.append("\" x=\"").append(hex(r.x())).append("\" y=\"").append(hex(r.y()))
					.append('"');
			if (r.explicitWeights()) {
				xml.append(" w=\"").append(hex(r.w())).append('"');
			}
			xml.append("/>")
					.append("<data x=\"").append(hex(r.dataX())).append("\" y=\"")
					.append(hex(r.dataY())).append("\"/>")
					.append("<digests source=\"").append(r.sourceDigest()).append("\" data=\"")
					.append(r.dataDigest()).append("\"/>");
			if (!r.diagnosticCodes().isEmpty()) {
				xml.append("<diagnostics codes=\"").append(String.join(" ", r.diagnosticCodes()))
						.append('"');
				if (!r.unrecognized().isEmpty()) {
					xml.append(" unrecognized=\"").append(String.join(" ", r.unrecognized()
							.stream().map(String::valueOf).toList())).append('"');
				}
				xml.append("/>");
			}
			xml.append("</reference>");
		}
		return xml.append("</geocedgReferenceStore>").toString();
	}

	/** @return the fixture entry: one quarter circle */
	static byte[] storeBytes() {
		return storeXml(List.of(quarterCircle())).getBytes(StandardCharsets.UTF_8);
	}

	/** Section 5.2 item 2: 16 lowercase hex digits of the raw bits, one space apart. */
	static String hex(double... values) {
		List<String> parts = new ArrayList<>();
		for (double value : values) {
			parts.add(String.format(Locale.ROOT, "%016x", Double.doubleToRawLongBits(value)));
		}
		return String.join(" ", parts);
	}

	/**
	 * Rewrites an archive with one more entry placed right before {@code geogebra.xml}, as
	 * the writer of section 13 would place it; every other entry keeps its bytes and order.
	 */
	static byte[] withEntry(byte[] archive, String name, byte[] content) throws IOException {
		Map<String, byte[]> entries = entries(archive);
		if (entries.containsKey(name) || !entries.containsKey(XML_ENTRY)) {
			throw new IOException("Unexpected archive inventory " + entries.keySet());
		}
		Map<String, byte[]> result = new LinkedHashMap<>();
		for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
			if (XML_ENTRY.equals(entry.getKey())) {
				result.put(name, content);
			}
			result.put(entry.getKey(), entry.getValue());
		}
		return zip(result);
	}

	static byte[] withStore(byte[] archive) throws IOException {
		return withEntry(archive, STORE_ENTRY, storeBytes());
	}

	/** @return a hand-written document with one free point A=(1, 2) */
	static String minimalXml() {
		return "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
				+ "<geogebra format=\"5.0\" app=\"classic\" platform=\"d\">\n"
				+ "<construction title=\"\" author=\"\" date=\"\">\n"
				+ "<element type=\"point\" label=\"A\">\n"
				+ "\t<show object=\"true\" label=\"true\"/>\n"
				+ "\t<coords x=\"1.0\" y=\"2.0\" z=\"1.0\"/>\n"
				+ "</element>\n"
				+ "</construction>\n"
				+ "</geogebra>\n";
	}

	/** @return the minimal document, with the store entry before its XML when asked */
	static byte[] minimalDocument(boolean withStore) throws IOException {
		Map<String, byte[]> entries = new LinkedHashMap<>();
		if (withStore) {
			entries.put(STORE_ENTRY, storeBytes());
		}
		entries.put(XML_ENTRY, minimalXml().getBytes(StandardCharsets.UTF_8));
		return zip(entries);
	}

	/** @return a deterministic DEFLATED archive with a fixed modification time */
	static byte[] zip(Map<String, byte[]> entries) throws IOException {
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
			for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
				ZipEntry part = new ZipEntry(entry.getKey());
				part.setTimeLocal(ENTRY_TIME);
				zip.putNextEntry(part);
				zip.write(entry.getValue());
				zip.closeEntry();
			}
		}
		return bytes.toByteArray();
	}

	/** @return the entries of an archive in order, with their content */
	static Map<String, byte[]> entries(byte[] archive) throws IOException {
		Map<String, byte[]> entries = new LinkedHashMap<>();
		try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(archive))) {
			for (ZipEntry entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
				if (entries.put(entry.getName(), zip.readAllBytes()) != null) {
					throw new IOException("Duplicate entry " + entry.getName());
				}
			}
		}
		return entries;
	}

	static List<String> entryNames(byte[] archive) throws IOException {
		return List.copyOf(entries(archive).keySet());
	}

	static String sha256(byte[] bytes) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
		} catch (NoSuchAlgorithmException impossible) {
			throw new IllegalStateException(impossible);
		}
	}
}
