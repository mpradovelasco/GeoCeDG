/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

import javax.annotation.CheckForNull;

import org.geocedg.common.math.bspline.BSplineCanonicalEncoding;
import org.geocedg.common.math.bspline.BSplineData;
import org.geocedg.common.math.bspline.BSplineLimits;
import org.geocedg.common.math.bspline.BSplineValidation;
import org.geocedg.common.math.bspline.BSplineWeightMode;

/**
 * Codec of the archive entry {@code geocedg_references.xml} ({@code cedg-reference-store/v1},
 * specification {@code geocedg/specs/import/reference-store.md}). Pure and deterministic: no
 * file, no construction or kernel type, no mutable static state.
 *
 * <ul>
 * <li>The writer produces the canonical form of section 5.1 (no text between elements,
 * attributes in the written order, binary64 bit patterns of section 5.2 item 2, strings
 * escaped by section 5.2 item 6) and the {@code values} counter of section 5.2 item 12.</li>
 * <li>The reader is incremental (section 5.3 kind 3): it parses the inflating stream through
 * a byte counter that stops at {@code maxEntryBytes} plus one, bounds every attribute while
 * it is read, checks the declared {@code count} and {@code values} against the budget before
 * anything else is read, counts decoded values in one running counter and validates every
 * reference by section 9 (predicates, transformation bit for bit, digests, unique ids). One
 * invalid record rejects the whole store.</li>
 * <li>The opaque pass of GeoCeDG Classic (section 7.2) applies only the byte-level subset of
 * kind 3 and returns the bytes unchanged.</li>
 * </ul>
 */
public final class DxfReferenceStoreCodec {

	/** The record contract of every reference (section 7 of the contract table). */
	public static final String RECORD = DxfSplineReference.CONTRACT;

	/** Exact XML declaration of the entry (section 5.1). */
	static final String PROLOG = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>";
	private static final byte[] PROLOG_BYTES = PROLOG.getBytes(StandardCharsets.US_ASCII);
	private static final String ROOT = "geocedgReferenceStore";
	private static final String REFERENCE = "reference";
	private static final String NONE = "none";
	private static final int[] NORMAL_GROUPS = {210, 220, 230};
	private static final int MAX_NAME_BYTES = 32;
	private static final int MAX_ATTRIBUTES = 8;
	private static final int BUFFER_BYTES = 8192;
	private static final BSplineLimits LIMITS = BSplineLimits.of(DxfImportLimits.P_MAX_IMPORT,
			DxfImportLimits.N_MAX_IMPORT);
	/**
	 * Diagnostic codes a stored record may carry (section 5.2 item 10): those of the record,
	 * never the derived render notice nor the report-level notices.
	 */
	private static final Set<DxfDiagnostic> RECORD_CODES = EnumSet.of(
			DxfDiagnostic.RATIONAL_FLAG_WITH_IMPLICIT_UNIT_WEIGHTS,
			DxfDiagnostic.EXPLICIT_UNIT_WEIGHTS_WITHOUT_RATIONAL_FLAG,
			DxfDiagnostic.CLOSED_FLAG_CONTRADICTED, DxfDiagnostic.UNRECOGNIZED_GROUP_CODES,
			DxfDiagnostic.FIT_POINTS_IGNORED, DxfDiagnostic.TOLERANCES_IGNORED,
			DxfDiagnostic.TANGENTS_IGNORED, DxfDiagnostic.NORMAL_RECORDED);
	private static final char[] HEX = "0123456789abcdef".toCharArray();

	private DxfReferenceStoreCodec() {
	}

	/**
	 * Resource use of one store (section 5.3): what the budget is checked against.
	 *
	 * @param references number of references
	 * @param values serialized binary64 values (section 5.2 item 12)
	 * @param bytes exact entry bytes; 0 for the empty store, which writes no entry
	 */
	public record Usage(int references, long values, long bytes) {

		/**
		 * @param policy station budget
		 * @return whether the store is within it
		 */
		public boolean within(DxfReferenceStorePolicy policy) {
			return policy.admitsReferences(references) && policy.admitsValues(values)
					&& policy.admitsEntryBytes(bytes);
		}

		/**
		 * @param policy station budget
		 * @throws DxfReferenceStoreException {@code STORE_BUDGET_EXCEEDED} with the required
		 *             values when the store is above it
		 */
		public void require(DxfReferenceStorePolicy policy) throws DxfReferenceStoreException {
			if (!within(policy)) {
				throw DxfReferenceStoreException.budget("store", references, values, bytes,
						policy);
			}
		}
	}

	// ------------------------------------------------------------------ counter and usage

	/**
	 * Section 5.2 item 12: {@code v_r = K_r + (4 + e_r) c_r + 7 + g_r}.
	 *
	 * @param reference import record
	 * @return serialized binary64 values of the reference
	 */
	public static long values(DxfSplineReference reference) {
		BSplineData source = reference.sourceData();
		int c = source.controlPointCount();
		int knots = c + source.degree() + 1;
		int explicit = source.weightMode() == BSplineWeightMode.EXPLICIT ? 1 : 0;
		return knots + (4L + explicit) * c + 7 + reference.normalGroups().size();
	}

	/**
	 * @param snapshot store
	 * @return its references, values and exact entry bytes
	 */
	public static Usage usage(DxfReferenceStoreSnapshot snapshot) {
		long values = 0;
		for (DxfStoredReference stored : snapshot.references()) {
			values += values(stored.reference());
		}
		if (snapshot.isEmpty()) {
			return new Usage(0, 0, 0);
		}
		CountingOutput counter = new CountingOutput();
		try {
			write(snapshot, counter);
		} catch (IOException impossible) {
			throw new IllegalStateException(impossible);
		}
		return new Usage(snapshot.size(), values, counter.count);
	}

	// ------------------------------------------------------------------ strings

	/**
	 * Section 5.2 item 6: the escaped form of a string attribute. XML special characters
	 * become the four entities {@code &amp; &lt; &gt; &quot;}; a character that XML 1.0
	 * cannot carry in an attribute (every control below U+0020, U+FFFE, U+FFFF, an unpaired
	 * surrogate) and the backslash become {@code \}{@code u{H...}} with one to six uppercase
	 * hexadecimal digits.
	 *
	 * @param text string
	 * @return its escaped form
	 */
	public static String escape(String text) {
		String escaped = escapeCodePoints(text);
		StringBuilder out = new StringBuilder(escaped.length() + 8);
		for (int i = 0; i < escaped.length(); i++) {
			char c = escaped.charAt(i);
			if (c == '&') {
				out.append("&amp;");
			} else if (c == '<') {
				out.append("&lt;");
			} else if (c == '>') {
				out.append("&gt;");
			} else if (c == '"') {
				out.append("&quot;");
			} else {
				out.append(c);
			}
		}
		return out.toString();
	}

	private static boolean needsCodePointEscape(char c) {
		return c < 0x20 || c == '\\' || c == 0xFFFE || c == 0xFFFF
				|| Character.isSurrogate(c);
	}

	/**
	 * Section 5.2 item 6, the code-point part only (XML entities are left to the XML writer):
	 * the backslash and every character XML 1.0 cannot carry in an attribute become a
	 * backslash, the letter u and one to six uppercase hexadecimal digits in braces. The single
	 * implementation of the rule, shared by the store and by the provenance block of
	 * {@code dxf-spline-approximation/v1} section 10.1 (PRE-G9B-MAINT-A-DXF1).
	 *
	 * @param text decoded string
	 * @return its canonical code-point escaped form
	 */
	public static String escapeCodePoints(String text) {
		StringBuilder out = new StringBuilder(text.length());
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (Character.isHighSurrogate(c) && i + 1 < text.length()
					&& Character.isLowSurrogate(text.charAt(i + 1))) {
				out.append(c).append(text.charAt(i + 1));
				i++;
			} else if (needsCodePointEscape(c)) {
				out.append('\\').append('u').append('{')
						.append(Integer.toHexString(c).toUpperCase(Locale.ROOT)).append('}');
			} else {
				out.append(c);
			}
		}
		return out.toString();
	}

	/**
	 * Strict reading of {@link #escapeCodePoints(String)}: only that escape is accepted, every
	 * other backslash sequence is refused, and the text must be the canonical escape of its
	 * value (PRE-G9B-MAINT-A-DXF1: single implementation shared with the provenance block).
	 *
	 * @param text code-point escaped string, XML entities already decoded
	 * @return the decoded string, or null when the escape is invalid or not canonical
	 */
	public static @CheckForNull String decodeCodePoints(String text) {
		StringBuilder decoded = new StringBuilder(text.length());
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (c != '\\') {
				decoded.append(c);
				continue;
			}
			int close = text.indexOf('}', i);
			if (!text.startsWith("\\u{", i) || close < 0 || close - i - 3 < 1
					|| close - i - 3 > 6) {
				return null;
			}
			int codePoint = 0;
			for (int j = i + 3; j < close; j++) {
				char h = text.charAt(j);
				int digit = h >= '0' && h <= '9' ? h - '0'
						: h >= 'A' && h <= 'F' ? h - 'A' + 10 : -1;
				if (digit < 0) {
					return null;
				}
				codePoint = codePoint * 16 + digit;
			}
			if (codePoint > Character.MAX_CODE_POINT) {
				return null;
			}
			decoded.appendCodePoint(codePoint);
			i = close;
		}
		String result = decoded.toString();
		return escapeCodePoints(result).equals(text) ? result : null;
	}

	/**
	 * @param text string
	 * @return UTF-8 bytes of its escaped form (section 5.2 item 6)
	 */
	public static int escapedLength(String text) {
		return escape(text).getBytes(StandardCharsets.UTF_8).length;
	}

	/**
	 * Section 5.2 item 6: a string longer than 1024 bytes after escaping is refused, never
	 * truncated.
	 *
	 * @param field attribute name, for the message
	 * @param text string
	 * @throws DxfReferenceStoreException {@code STRING_TOO_LONG}
	 */
	public static void requireStringLength(String field, String text)
			throws DxfReferenceStoreException {
		int length = escapedLength(text);
		if (length > DxfReferenceStorePolicy.STRING_MAX_BYTES) {
			throw new DxfReferenceStoreException(DxfReferenceStoreCause.STRING_TOO_LONG, field,
					length + " bytes after escaping");
		}
	}

	/**
	 * Checks every provenance string of an import record before it enters a store.
	 *
	 * @param reference import record
	 * @throws DxfReferenceStoreException {@code STRING_TOO_LONG}
	 */
	public static void requireStoredStrings(DxfSplineReference reference)
			throws DxfReferenceStoreException {
		requireStringLength("baseName", reference.file().fileBaseName());
		requireStringLength("acadVersion", reference.file().acadVersion());
		requireStringLength("documentUnit", reference.file().documentUnit());
		requireStringLength("handle", reference.handle());
		requireStringLength("layer", reference.layer());
	}

	// ------------------------------------------------------------------ writer

	/**
	 * Writes the canonical entry of a non-empty store (sections 5.1 and 5.2). The same store
	 * always gives the same bytes; nothing depends on time.
	 *
	 * @param snapshot store; an empty store has no entry (section 5.4)
	 * @param output destination, not closed
	 * @throws IOException on write failure
	 * @throws IllegalArgumentException for an empty store
	 */
	public static void write(DxfReferenceStoreSnapshot snapshot, OutputStream output)
			throws IOException {
		if (snapshot.isEmpty()) {
			throw new IllegalArgumentException("an empty store writes no entry");
		}
		Writer out = new Writer(output);
		long values = 0;
		for (DxfStoredReference stored : snapshot.references()) {
			values += values(stored.reference());
		}
		out.ascii(PROLOG).ascii("<").ascii(ROOT);
		out.attribute("contract", DxfReferenceStoreSnapshot.CONTRACT);
		out.attribute("count", Integer.toString(snapshot.size()));
		out.attribute("values", Long.toString(values));
		out.ascii(">");
		for (DxfStoredReference stored : snapshot.references()) {
			writeReference(out, stored);
		}
		out.ascii("</").ascii(ROOT).ascii(">");
		out.flush();
	}

	/**
	 * @param snapshot non-empty store
	 * @return its entry bytes
	 */
	public static byte[] toBytes(DxfReferenceStoreSnapshot snapshot) {
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		try {
			write(snapshot, bytes);
		} catch (IOException impossible) {
			throw new IllegalStateException(impossible);
		}
		return bytes.toByteArray();
	}

	private static void writeReference(Writer out, DxfStoredReference stored)
			throws IOException {
		DxfSplineReference r = stored.reference();
		BSplineData source = r.sourceData();
		final boolean explicit = source.weightMode()
				== BSplineWeightMode.EXPLICIT;
		out.ascii("<").ascii(REFERENCE);
		out.attribute("id", stored.id().hex());
		out.attribute("record", RECORD);
		out.attribute("visible", stored.visible() ? "true" : "false");
		out.attribute("export", stored.exportPreference().name());
		out.ascii(">");
		if (stored.name() != null) {
			out.ascii("<name");
			out.string("text", stored.name());
			out.ascii("/>");
		}
		out.ascii("<file");
		out.attribute("sha256", r.file().fileSha256());
		out.string("baseName", r.file().fileBaseName());
		out.string("acadVersion", r.file().acadVersion());
		if (r.file().insUnits() != null) {
			out.attribute("insUnits", Integer.toString(r.file().insUnits()));
		}
		out.string("documentUnit", r.file().documentUnit());
		out.ascii("/>");
		out.ascii("<entity");
		out.string("handle", r.handle());
		out.string("layer", r.layer());
		out.attribute("ordinal", Integer.toString(r.ordinal()));
		out.numbers("planeZ", new double[] {r.planeZ()});
		List<Integer> groups = r.normalGroups();
		if (groups.isEmpty()) {
			out.attribute("normalGroups", NONE);
		} else {
			StringBuilder list = new StringBuilder();
			double[] normal = new double[groups.size()];
			for (int i = 0; i < groups.size(); i++) {
				list.append(i == 0 ? "" : " ").append(groups.get(i));
				normal[i] = r.normalGroupValue(groups.get(i));
			}
			out.attribute("normalGroups", list.toString());
			out.numbers("normal", normal);
		}
		out.ascii("/>");
		out.ascii("<representation");
		out.attribute("rationalFlag", r.rationalFlagSet() ? "SET" : "CLEAR");
		out.attribute("weights", explicit ? "EXPLICIT" : "IMPLICIT_UNIT");
		out.ascii("/>");
		out.ascii("<transform");
		out.numbers("coefficients", r.transform().coefficients());
		out.ascii("/>");
		int c = source.controlPointCount();
		out.ascii("<source");
		out.attribute("degree", Integer.toString(source.degree()));
		out.attribute("controlPoints", Integer.toString(c));
		out.numbers("knots", source.knots());
		double[] x = new double[c];
		double[] y = new double[c];
		double[] w = explicit ? new double[c] : null;
		double[] dx = new double[c];
		double[] dy = new double[c];
		BSplineData data = r.data();
		for (int i = 0; i < c; i++) {
			x[i] = source.x(i);
			y[i] = source.y(i);
			if (w != null) {
				w[i] = source.weight(i);
			}
			dx[i] = data.x(i);
			dy[i] = data.y(i);
		}
		out.numbers("x", x);
		out.numbers("y", y);
		if (w != null) {
			out.numbers("w", w);
		}
		out.ascii("/>");
		out.ascii("<data");
		out.numbers("x", dx);
		out.numbers("y", dy);
		out.ascii("/>");
		out.ascii("<digests");
		out.attribute("source", r.sourceDigest());
		out.attribute("data", r.dataDigest());
		out.ascii("/>");
		StringBuilder codes = new StringBuilder();
		for (DxfDiagnostic diagnostic : DxfDiagnostic.values()) {
			if (RECORD_CODES.contains(diagnostic) && r.diagnostics().contains(diagnostic)) {
				codes.append(codes.length() == 0 ? "" : " ").append(diagnostic.name());
			}
		}
		if (codes.length() > 0) {
			out.ascii("<diagnostics");
			out.attribute("codes", codes.toString());
			if (!r.unrecognizedCodes().isEmpty()) {
				StringBuilder list = new StringBuilder();
				for (int code : r.unrecognizedCodes()) {
					list.append(list.length() == 0 ? "" : " ").append(code);
				}
				out.attribute("unrecognized", list.toString());
			}
			out.ascii("/>");
		}
		out.ascii("</").ascii(REFERENCE).ascii(">");
	}

	/** Buffered UTF-8 writer of the canonical form. */
	private static final class Writer {
		private final OutputStream output;
		private final byte[] buffer = new byte[BUFFER_BYTES];
		private int size;

		Writer(OutputStream output) {
			this.output = output;
		}

		Writer ascii(String text) throws IOException {
			for (int i = 0; i < text.length(); i++) {
				put((byte) text.charAt(i));
			}
			return this;
		}

		void attribute(String name, String asciiValue) throws IOException {
			put((byte) ' ');
			ascii(name);
			put((byte) '=');
			put((byte) '"');
			ascii(asciiValue);
			put((byte) '"');
		}

		void string(String name, String value) throws IOException {
			put((byte) ' ');
			ascii(name);
			put((byte) '=');
			put((byte) '"');
			byte[] bytes = escape(value).getBytes(StandardCharsets.UTF_8);
			for (byte b : bytes) {
				put(b);
			}
			put((byte) '"');
		}

		void numbers(String name, double[] values) throws IOException {
			put((byte) ' ');
			ascii(name);
			put((byte) '=');
			put((byte) '"');
			for (int i = 0; i < values.length; i++) {
				if (i > 0) {
					put((byte) ' ');
				}
				long bits = Double.doubleToRawLongBits(values[i]);
				for (int shift = 60; shift >= 0; shift -= 4) {
					put((byte) HEX[(int) (bits >>> shift) & 0xF]);
				}
			}
			put((byte) '"');
		}

		private void put(byte b) throws IOException {
			if (size == buffer.length) {
				output.write(buffer, 0, size);
				size = 0;
			}
			buffer[size++] = b;
		}

		void flush() throws IOException {
			output.write(buffer, 0, size);
			size = 0;
			output.flush();
		}
	}

	/** Byte counter used to measure the exact entry size. */
	private static final class CountingOutput extends OutputStream {
		long count;

		@Override
		public void write(int b) {
			count++;
		}

		@Override
		public void write(byte[] bytes, int offset, int length) {
			count += length;
		}
	}

	// ------------------------------------------------------------------ reader

	private enum Mode {
		LOAD, VALIDATE, OPAQUE
	}

	/**
	 * Reads, validates and builds a store for the live document; tessellations are computed
	 * here, once (section 5.3).
	 *
	 * @param input the inflating entry stream, read to its end and not closed
	 * @param policy station budget
	 * @param limits import limits (the tessellation work limit)
	 * @return the store in list order
	 * @throws IOException when the stream fails
	 * @throws DxfReferenceStoreException with the typed cause of section 10
	 */
	public static DxfReferenceStoreSnapshot load(InputStream input,
			DxfReferenceStorePolicy policy, DxfImportLimits limits)
			throws IOException, DxfReferenceStoreException {
		Reader reader = new Reader(input, policy, Mode.LOAD, Objects.requireNonNull(limits));
		reader.run();
		return DxfReferenceStoreSnapshot.of(reader.loaded);
	}

	/**
	 * Validates a store completely (sections 5 and 9) without building records or
	 * tessellations: the form of the disposable preflights.
	 *
	 * @param input the inflating entry stream, read to its end and not closed
	 * @param policy station budget
	 * @return the number of references
	 * @throws IOException when the stream fails
	 * @throws DxfReferenceStoreException with the typed cause of section 10
	 */
	public static int validate(InputStream input, DxfReferenceStorePolicy policy)
			throws IOException, DxfReferenceStoreException {
		Reader reader = new Reader(input, policy, Mode.VALIDATE, DxfImportLimits.DEFAULT);
		reader.run();
		return reader.references;
	}

	/**
	 * The opaque reading of GeoCeDG Classic (section 7.2): the bounded read with its byte
	 * counter, the root's declared {@code count} and {@code values} against the budget and the
	 * per-attribute bounds; no value is decoded and no record is validated.
	 *
	 * @param input the inflating entry stream, read to its end and not closed
	 * @param policy station budget
	 * @return the entry bytes, unchanged
	 * @throws IOException when the stream fails
	 * @throws DxfReferenceStoreException {@code STORE_BUDGET_EXCEEDED} or
	 *             {@code MALFORMED_STORE} when a safety limit is violated
	 */
	public static byte[] readOpaque(InputStream input, DxfReferenceStorePolicy policy)
			throws IOException, DxfReferenceStoreException {
		Reader reader = new Reader(input, policy, Mode.OPAQUE, DxfImportLimits.DEFAULT);
		reader.run();
		return reader.copy();
	}

	/** One parsed tag of the restricted grammar. */
	private static final class Tag {
		String name;
		boolean end;
		boolean selfClosing;
		final List<String> names = new ArrayList<>(MAX_ATTRIBUTES);
		final List<String> values = new ArrayList<>(MAX_ATTRIBUTES);

		@CheckForNull String value(String attribute) {
			int index = names.indexOf(attribute);
			return index < 0 ? null : values.get(index);
		}
	}

	/** Incremental reader over the bytes of one entry. */
	private static final class Reader {
		private final InputStream input;
		private final DxfReferenceStorePolicy policy;
		private final Mode mode;
		private final DxfImportLimits limits;
		private final byte[] buffer = new byte[BUFFER_BYTES];
		private int position;
		private int filled;
		private long consumed;
		private byte[] copy;
		private int copied;
		private long declaredCount;
		private long declaredValues;
		private long values;
		private int references;
		private final Set<DxfReferenceId> ids = new HashSet<>();
		final List<DxfStoredReference> loaded = new ArrayList<>();

		Reader(InputStream input, DxfReferenceStorePolicy policy, Mode mode,
				DxfImportLimits limits) {
			this.input = Objects.requireNonNull(input, "input");
			this.policy = Objects.requireNonNull(policy, "policy");
			this.mode = mode;
			this.limits = limits;
			if (mode == Mode.OPAQUE) {
				copy = new byte[BUFFER_BYTES];
			}
		}

		byte[] copy() {
			return Arrays.copyOf(copy, copied);
		}

		void run() throws IOException, DxfReferenceStoreException {
			for (byte expected : PROLOG_BYTES) {
				if (next() != expected) {
					throw malformed("prolog", "the entry must start with the XML declaration");
				}
			}
			Tag root = tag("root");
			if (root.end || root.selfClosing || !ROOT.equals(root.name)) {
				throw malformed("root", "expected <" + ROOT + ">");
			}
			readRoot(root);
			while (true) {
				Tag tag = tag("reference " + (references + 1));
				if (tag.end) {
					if (!ROOT.equals(tag.name)) {
						throw malformed("root", "unexpected </" + tag.name + ">");
					}
					break;
				}
				if (mode == Mode.OPAQUE) {
					skipElement(tag, 1);
					continue;
				}
				if (!REFERENCE.equals(tag.name) || tag.selfClosing) {
					throw malformed("reference " + (references + 1), "expected <reference>");
				}
				references++;
				if (references > declaredCount) {
					throw malformed("reference " + references, "more references than count");
				}
				readReference(tag);
			}
			if (peek() >= 0) {
				throw malformed("end", "bytes after the root element");
			}
			if (mode != Mode.OPAQUE && (references != declaredCount
					|| values != declaredValues)) {
				throw malformed("end", "declared count " + declaredCount + " and values "
						+ declaredValues + " differ from the content " + references + " and "
						+ values);
			}
		}

		private void readRoot(Tag root) throws DxfReferenceStoreException {
			String contract = root.value("contract");
			if (mode != Mode.OPAQUE) {
				if (contract == null) {
					throw malformed("root", "missing contract");
				}
				if (!DxfReferenceStoreSnapshot.CONTRACT.equals(contract)) {
					throw new DxfReferenceStoreException(
							DxfReferenceStoreCause.UNSUPPORTED_STORE_VERSION, "root",
							"contract " + contract);
				}
				requireAttributes(root, "root", "contract", "count", "values");
			}
			declaredCount = canonicalLong(root.value("count"), "root count", 0);
			declaredValues = canonicalLong(root.value("values"), "root values", 0);
			if (!policy.admitsReferences(declaredCount) || !policy.admitsValues(declaredValues)) {
				throw DxfReferenceStoreException.budget("root", declaredCount, declaredValues,
						DxfReferenceStoreException.UNKNOWN, policy);
			}
		}

		/** Opaque mode: skips one element and its children within the depth bound. */
		private void skipElement(Tag open, int depth) throws IOException,
				DxfReferenceStoreException {
			if (open.selfClosing) {
				return;
			}
			if (depth > 3) {
				throw malformed("element", "nesting too deep");
			}
			while (true) {
				Tag tag = tag("element");
				if (tag.end) {
					if (!tag.name.equals(open.name)) {
						throw malformed("element", "unbalanced </" + tag.name + ">");
					}
					return;
				}
				skipElement(tag, depth + 1);
			}
		}

		// ----------------------------------------------------------- one reference

		private void readReference(Tag open) throws IOException, DxfReferenceStoreException {
			String where = "reference " + references;
			requireAttributes(open, where, "id", "record", "visible", "export");
			DxfReferenceId id = DxfReferenceId.parse(open.value("id"));
			if (id == null) {
				throw malformed(where, "id is not 32 lowercase hexadecimal digits");
			}
			if (!RECORD.equals(open.value("record"))) {
				throw malformed(where, "record " + open.value("record"));
			}
			final boolean visible = bool(open.value("visible"), where + " visible");
			final DxfReferenceExportPreference export = exportPreference(open.value("export"),
					where);
			Tag name = null;
			Tag file = null;
			Tag entity = null;
			Tag representation = null;
			Tag transform = null;
			Tag source = null;
			Tag data = null;
			Tag digests = null;
			Tag diagnostics = null;
			while (true) {
				Tag child = tag(where);
				if (child.end) {
					if (!REFERENCE.equals(child.name)) {
						throw malformed(where, "unexpected </" + child.name + ">");
					}
					break;
				}
				if (!child.selfClosing) {
					throw malformed(where, "<" + child.name + "> must be empty");
				}
				switch (child.name) {
				case "name" -> name = once(name, child, where);
				case "file" -> file = once(file, child, where);
				case "entity" -> entity = once(entity, child, where);
				case "representation" -> representation = once(representation, child, where);
				case "transform" -> transform = once(transform, child, where);
				case "source" -> source = once(source, child, where);
				case "data" -> data = once(data, child, where);
				case "digests" -> digests = once(digests, child, where);
				case "diagnostics" -> diagnostics = once(diagnostics, child, where);
				default -> throw malformed(where, "unknown element <" + child.name + ">");
				}
			}
			if (file == null || entity == null || representation == null || transform == null
					|| source == null || data == null || digests == null) {
				throw malformed(where, "missing element");
			}
			// grammar and list lengths (sections 5.1, 5.2)
			String userName = null;
			if (name != null) {
				requireAttributes(name, where + " name", "text");
				userName = string(name.value("text"), where + " name text");
			}
			if (file.value("insUnits") == null) {
				requireAttributes(file, where + " file", "sha256", "baseName", "acadVersion",
						"documentUnit");
			} else {
				requireAttributes(file, where + " file", "sha256", "baseName", "acadVersion",
						"insUnits", "documentUnit");
			}
			final String fileSha = hexDigest(file.value("sha256"), where + " file sha256");
			String baseName = string(file.value("baseName"), where + " baseName");
			if (baseName.indexOf('/') >= 0 || baseName.indexOf('\\') >= 0) {
				throw malformed(where, "baseName carries a path");
			}
			final String acadVersion = string(file.value("acadVersion"), where + " acadVersion");
			final Integer insUnits = file.value("insUnits") == null ? null
					: (int) canonicalSigned(file.value("insUnits"), where + " insUnits");
			final String documentUnit = string(file.value("documentUnit"), where + " documentUnit");
			String groupsText = entity.value("normalGroups");
			if (groupsText != null && !NONE.equals(groupsText)) {
				requireAttributes(entity, where + " entity", "handle", "layer", "ordinal",
						"planeZ", "normalGroups", "normal");
			} else {
				requireAttributes(entity, where + " entity", "handle", "layer", "ordinal",
						"planeZ", "normalGroups");
			}
			final String handle = string(entity.value("handle"), where + " handle");
			final String layer = string(entity.value("layer"), where + " layer");
			long ordinal = canonicalLong(entity.value("ordinal"), where + " ordinal", 1);
			if (ordinal > Integer.MAX_VALUE) {
				throw malformed(where, "ordinal out of range");
			}
			final double planeZ = numbers(entity.value("planeZ"), 1, where + " planeZ")[0];
			boolean[] present = normalGroups(groupsText, where);
			int g = 0;
			for (boolean p : present) {
				g += p ? 1 : 0;
			}
			final double[] normalValues = g == 0 ? new double[0]
					: numbers(entity.value("normal"), g, where + " normal");
			requireAttributes(representation, where + " representation", "rationalFlag",
					"weights");
			final boolean rationalFlag = token(representation.value("rationalFlag"), "SET", "CLEAR",
					where + " rationalFlag");
			boolean explicit = token(representation.value("weights"), "EXPLICIT",
					"IMPLICIT_UNIT", where + " weights");
			requireAttributes(transform, where + " transform", "coefficients");
			final double[] coefficients = numbers(transform.value("coefficients"), 6,
					where + " coefficients");
			if (explicit) {
				requireAttributes(source, where + " source", "degree", "controlPoints", "knots",
						"x", "y", "w");
			} else {
				requireAttributes(source, where + " source", "degree", "controlPoints", "knots",
						"x", "y");
			}
			long degree = canonicalLong(source.value("degree"), where + " degree", 0);
			long controlPoints = canonicalLong(source.value("controlPoints"),
					where + " controlPoints", 0);
			double[] knots = numbers(source.value("knots"), controlPoints + degree + 1,
					where + " knots");
			double[] x = numbers(source.value("x"), controlPoints, where + " source x");
			double[] y = numbers(source.value("y"), controlPoints, where + " source y");
			double[] w = explicit ? numbers(source.value("w"), controlPoints, where + " w")
					: null;
			requireAttributes(data, where + " data", "x", "y");
			double[] dataX = numbers(data.value("x"), controlPoints, where + " data x");
			double[] dataY = numbers(data.value("y"), controlPoints, where + " data y");
			requireAttributes(digests, where + " digests", "source", "data");
			final String sourceDigest = hexDigest(digests.value("source"),
					where + " source digest");
			final String dataDigest = hexDigest(digests.value("data"), where + " data digest");
			EnumSet<DxfDiagnostic> codes = EnumSet.noneOf(DxfDiagnostic.class);
			List<Integer> unrecognized = new ArrayList<>();
			if (diagnostics != null) {
				if (diagnostics.value("unrecognized") == null) {
					requireAttributes(diagnostics, where + " diagnostics", "codes");
				} else {
					requireAttributes(diagnostics, where + " diagnostics", "codes",
							"unrecognized");
					unrecognized = unrecognizedCodes(diagnostics.value("unrecognized"), where);
				}
				codes = diagnosticCodes(diagnostics.value("codes"), where);
			}
			if (codes.contains(DxfDiagnostic.NORMAL_RECORDED) != (g > 0)) {
				throw malformed(where, "NORMAL_RECORDED must be present iff a normal group is");
			}
			if (codes.contains(DxfDiagnostic.UNRECOGNIZED_GROUP_CODES)
					!= !unrecognized.isEmpty()) {
				throw malformed(where,
						"UNRECOGNIZED_GROUP_CODES must be present iff codes are listed");
			}
			if (mode == Mode.OPAQUE) {
				return;
			}
			// section 9 item 3: data predicates of the import
			BSplineData sourceData = admissible(degree, controlPoints, knots, x, y, w,
					rationalFlag, where);
			// section 9 item 4: T(source) bit for bit
			DxfAffineTransform t = DxfAffineTransform.of(coefficients[0], coefficients[1],
					coefficients[2], coefficients[3], coefficients[4], coefficients[5]);
			if (t == null) {
				throw new DxfReferenceStoreException(DxfReferenceStoreCause.TRANSFORM_MISMATCH,
						where, "the transformation is singular or not finite");
			}
			int c = (int) controlPoints;
			double[] tx = new double[c];
			double[] ty = new double[c];
			for (int i = 0; i < c; i++) {
				tx[i] = t.applyX(x[i], y[i]);
				ty[i] = t.applyY(x[i], y[i]);
				if (Double.doubleToRawLongBits(tx[i]) != Double.doubleToRawLongBits(dataX[i])
						|| Double.doubleToRawLongBits(ty[i])
								!= Double.doubleToRawLongBits(dataY[i])) {
					throw new DxfReferenceStoreException(
							DxfReferenceStoreCause.TRANSFORM_MISMATCH, where + " point " + i,
							"stored data differ from T(source)");
				}
			}
			BSplineValidation transformed = BSplineData.validate((int) degree, knots, tx, ty, w,
					LIMITS);
			if (!transformed.isValid()) {
				throw new DxfReferenceStoreException(DxfReferenceStoreCause.TRANSFORM_MISMATCH,
						where, "transformed data invalid: " + transformed.cause());
			}
			BSplineData transformedData = transformed.data();
			// section 9 item 5: digests recomputed, never trusted
			if (!BSplineCanonicalEncoding.digestHex(RECORD, sourceData).equals(sourceDigest)) {
				throw new DxfReferenceStoreException(DxfReferenceStoreCause.DIGEST_MISMATCH,
						where, "source digest");
			}
			if (!BSplineCanonicalEncoding.digestHex(RECORD, transformedData).equals(dataDigest)) {
				throw new DxfReferenceStoreException(DxfReferenceStoreCause.DIGEST_MISMATCH,
						where, "data digest");
			}
			// section 9 item 6
			if (!ids.add(id)) {
				throw new DxfReferenceStoreException(DxfReferenceStoreCause.DUPLICATE_ID, where,
						"id " + id);
			}
			if (mode == Mode.LOAD) {
				double[] normal = null;
				if (g > 0) {
					normal = new double[3];
					int next = 0;
					for (int axis = 0; axis < 3; axis++) {
						if (present[axis]) {
							normal[axis] = normalValues[next++];
						}
					}
				}
				DxfNature nature = !sourceData.allWeightsEqual() ? DxfNature.RATIONAL
						: sourceData.allWeightsUnit() ? DxfNature.POLYNOMIAL
								: DxfNature.RATIONAL_EQUAL_WEIGHTS;
				BSplineData evaluation = transformedData.polynomialEquivalent();
				DxfTessellation tessellation = DxfTessellation.of(
						evaluation == null ? transformedData : evaluation,
						limits.renderMaxEvaluations());
				Set<DxfDiagnostic> recordDiagnostics = EnumSet.copyOf(codes.isEmpty()
						? EnumSet.noneOf(DxfDiagnostic.class) : codes);
				if (!tessellation.isComplete()) {
					recordDiagnostics.add(DxfDiagnostic.RENDER_INCOMPLETE);
				}
				DxfFileProvenance provenance = new DxfFileProvenance(fileSha, baseName,
						acadVersion, insUnits, documentUnit);
				DxfSplineReference record = new DxfSplineReference(nature, rationalFlag,
						sourceData, planeZ, t, transformedData, provenance, handle, layer,
						(int) ordinal, normal, present, recordDiagnostics, unrecognized,
						tessellation);
				loaded.add(DxfStoredReference.of(id, record, userName, visible, export));
			}
		}

		private BSplineData admissible(long degree, long controlPoints, double[] knots,
				double[] x, double[] y, @CheckForNull double[] w, boolean rationalFlag,
				String where) throws DxfReferenceStoreException {
			if (degree < 1 || degree > DxfImportLimits.P_MAX_IMPORT
					|| controlPoints < degree + 1
					|| controlPoints > DxfImportLimits.N_MAX_IMPORT) {
				throw inadmissible(where, "degree or control point count out of range");
			}
			BSplineValidation structure = BSplineData.validate((int) degree, knots, x, y, null,
					LIMITS);
			if (!structure.isValid()) {
				throw inadmissible(where, String.valueOf(structure.cause()));
			}
			if (w != null) {
				double min = Double.POSITIVE_INFINITY;
				double max = 0;
				for (double weight : w) {
					if (!rationalFlag && weight != 1.0) {
						throw inadmissible(where, "non-unit weights without the rational flag");
					}
					if (!(weight > 0.0)) {
						throw inadmissible(where, "nonpositive weight");
					}
					min = Math.min(min, weight);
					max = Math.max(max, weight);
				}
				if (max / min > DxfImportLimits.W_RATIO_MAX) {
					throw inadmissible(where, "weight ratio out of range");
				}
			}
			BSplineValidation full = BSplineData.validate((int) degree, knots, x, y, w, LIMITS);
			if (!full.isValid()) {
				throw inadmissible(where, String.valueOf(full.cause()));
			}
			return full.data();
		}

		// ----------------------------------------------------------- value decoding

		private double[] numbers(@CheckForNull String text, long expected, String where)
				throws DxfReferenceStoreException {
			if (text == null) {
				throw malformed(where, "missing list");
			}
			if (expected < 1 || expected > DxfReferenceStorePolicy.MAX_KNOTS_PER_REFERENCE
					|| text.length() != 17 * expected - 1) {
				throw malformed(where, "list length differs from " + expected + " values");
			}
			int k = (int) expected;
			values += k;
			if (values > declaredValues) {
				throw malformed(where, "more values than declared");
			}
			double[] result = new double[k];
			for (int i = 0; i < k; i++) {
				int start = 17 * i;
				if (i > 0 && text.charAt(start - 1) != ' ') {
					throw malformed(where, "values must be separated by one space");
				}
				long bits = 0;
				for (int j = 0; j < 16; j++) {
					char ch = text.charAt(start + j);
					int digit = ch >= '0' && ch <= '9' ? ch - '0'
							: ch >= 'a' && ch <= 'f' ? ch - 'a' + 10 : -1;
					if (digit < 0) {
						throw malformed(where, "not 16 lowercase hexadecimal digits");
					}
					bits = bits << 4 | digit;
				}
				double value = Double.longBitsToDouble(bits);
				if (!Double.isFinite(value)) {
					throw malformed(where, "non-finite bit pattern");
				}
				result[i] = value;
			}
			return result;
		}

		private boolean[] normalGroups(@CheckForNull String text, String where)
				throws DxfReferenceStoreException {
			boolean[] present = new boolean[3];
			if (text == null) {
				throw malformed(where, "missing normalGroups");
			}
			if (NONE.equals(text)) {
				return present;
			}
			String[] parts = text.split(" ", -1);
			int previous = 0;
			for (String part : parts) {
				int group = -1;
				for (int axis = 0; axis < 3; axis++) {
					if (Integer.toString(NORMAL_GROUPS[axis]).equals(part)) {
						group = axis;
					}
				}
				if (group < 0 || NORMAL_GROUPS[group] <= previous) {
					throw malformed(where, "normalGroups " + text);
				}
				present[group] = true;
				previous = NORMAL_GROUPS[group];
			}
			return present;
		}

		private EnumSet<DxfDiagnostic> diagnosticCodes(@CheckForNull String text, String where)
				throws DxfReferenceStoreException {
			EnumSet<DxfDiagnostic> codes = EnumSet.noneOf(DxfDiagnostic.class);
			if (text == null || text.isEmpty()) {
				throw malformed(where, "empty diagnostics codes");
			}
			int previous = -1;
			for (String part : text.split(" ", -1)) {
				DxfDiagnostic code = null;
				for (DxfDiagnostic candidate : RECORD_CODES) {
					if (candidate.name().equals(part)) {
						code = candidate;
					}
				}
				if (code == null || code.ordinal() <= previous) {
					throw malformed(where, "diagnostics code " + part);
				}
				codes.add(code);
				previous = code.ordinal();
			}
			return codes;
		}

		private List<Integer> unrecognizedCodes(String text, String where)
				throws DxfReferenceStoreException {
			List<Integer> codes = new ArrayList<>();
			long previous = -1;
			for (String part : text.split(" ", -1)) {
				long code = canonicalLong(part, where + " unrecognized", 0);
				if (code > 1071 || code <= previous) {
					throw malformed(where, "unrecognized code " + part);
				}
				codes.add((int) code);
				previous = code;
			}
			if (codes.size() > DxfReferenceStorePolicy.UNRECOGNIZED_CODES_MAX_COUNT) {
				throw malformed(where, "too many unrecognized codes");
			}
			return codes;
		}

		private String string(@CheckForNull String text, String where)
				throws DxfReferenceStoreException {
			if (text == null) {
				throw malformed(where, "missing string");
			}
			String result = decodeCodePoints(text);
			if (result == null) {
				// only the escape of section 5.2 item 6, in canonical form (the stored text is
				// exactly the escape of its value)
				throw malformed(where, "invalid backslash sequence or non-canonical escape");
			}
			return result;
		}

		private String hexDigest(@CheckForNull String text, String where)
				throws DxfReferenceStoreException {
			if (text == null || text.length() != 64) {
				throw malformed(where, "not 64 lowercase hexadecimal digits");
			}
			for (int i = 0; i < 64; i++) {
				char c = text.charAt(i);
				if (!(c >= '0' && c <= '9' || c >= 'a' && c <= 'f')) {
					throw malformed(where, "not 64 lowercase hexadecimal digits");
				}
			}
			return text;
		}

		private long canonicalLong(@CheckForNull String text, String where, long minimum)
				throws DxfReferenceStoreException {
			if (text == null || text.isEmpty() || text.length() > 18
					|| text.length() > 1 && text.charAt(0) == '0') {
				throw malformed(where, "not a canonical decimal integer");
			}
			long value = 0;
			for (int i = 0; i < text.length(); i++) {
				char c = text.charAt(i);
				if (c < '0' || c > '9') {
					throw malformed(where, "not a canonical decimal integer");
				}
				value = value * 10 + (c - '0');
			}
			if (value < minimum) {
				throw malformed(where, "integer below " + minimum);
			}
			return value;
		}

		private long canonicalSigned(String text, String where)
				throws DxfReferenceStoreException {
			boolean negative = text.startsWith("-");
			long magnitude = canonicalLong(negative ? text.substring(1) : text, where, 0);
			if (negative && magnitude == 0 || magnitude > Integer.MAX_VALUE) {
				throw malformed(where, "not a canonical decimal integer");
			}
			return negative ? -magnitude : magnitude;
		}

		private boolean bool(@CheckForNull String text, String where)
				throws DxfReferenceStoreException {
			return token(text, "true", "false", where);
		}

		private boolean token(@CheckForNull String text, String yes, String no, String where)
				throws DxfReferenceStoreException {
			if (yes.equals(text)) {
				return true;
			}
			if (no.equals(text)) {
				return false;
			}
			throw malformed(where, "expected " + yes + " or " + no);
		}

		private DxfReferenceExportPreference exportPreference(@CheckForNull String text,
				String where) throws DxfReferenceStoreException {
			for (DxfReferenceExportPreference preference : DxfReferenceExportPreference
					.values()) {
				if (preference.name().equals(text)) {
					return preference;
				}
			}
			throw malformed(where, "export " + text);
		}

		private void requireAttributes(Tag tag, String where, String... expected)
				throws DxfReferenceStoreException {
			if (tag.names.size() != expected.length) {
				throw malformed(where, "attributes " + tag.names + " differ from "
						+ Arrays.toString(expected));
			}
			for (String name : expected) {
				if (!tag.names.contains(name)) {
					throw malformed(where, "missing attribute " + name);
				}
			}
		}

		private Tag once(@CheckForNull Tag previous, Tag child, String where)
				throws DxfReferenceStoreException {
			if (previous != null) {
				throw malformed(where, "duplicated <" + child.name + ">");
			}
			return child;
		}

		// ----------------------------------------------------------- lexical level

		/** Reads one tag; no byte other than a tag may appear between elements. */
		private Tag tag(String where) throws IOException, DxfReferenceStoreException {
			if (next() != '<') {
				throw malformed(where, "text, comment or end of entry where a tag is expected");
			}
			Tag tag = new Tag();
			int first = peek();
			if (first == '/') {
				next();
				tag.end = true;
				tag.name = name(where);
				if (next() != '>') {
					throw malformed(where, "invalid end tag");
				}
				return tag;
			}
			tag.name = name(where);
			while (true) {
				int b = next();
				if (b == '>') {
					return tag;
				}
				if (b == '/') {
					if (next() != '>') {
						throw malformed(where, "invalid empty tag");
					}
					tag.selfClosing = true;
					return tag;
				}
				if (b != ' ') {
					throw malformed(where, "invalid tag syntax");
				}
				String attribute = name(where);
				if (next() != '=' || next() != '"') {
					throw malformed(where, "invalid attribute syntax");
				}
				if (tag.names.contains(attribute)) {
					throw malformed(where, "duplicated attribute " + attribute);
				}
				if (tag.names.size() == MAX_ATTRIBUTES) {
					throw malformed(where, "too many attributes");
				}
				tag.names.add(attribute);
				tag.values.add(value(attribute, where));
			}
		}

		private String name(String where) throws IOException, DxfReferenceStoreException {
			StringBuilder name = new StringBuilder();
			while (true) {
				int b = peek();
				if (b >= 'a' && b <= 'z' || b >= 'A' && b <= 'Z' || name.length() > 0
						&& b >= '0' && b <= '9') {
					if (name.length() == MAX_NAME_BYTES) {
						throw malformed(where, "name too long");
					}
					name.append((char) next());
				} else {
					break;
				}
			}
			if (name.length() == 0) {
				throw malformed(where, "missing name");
			}
			return name.toString();
		}

		/** Reads one quoted value within its bound (section 5.3 kind 3), entities decoded. */
		private String value(String attribute, String where)
				throws IOException, DxfReferenceStoreException {
			int bound = bound(attribute);
			byte[] raw = new byte[Math.min(bound, 256)];
			int length = 0;
			while (true) {
				int b = next();
				if (b == '"') {
					break;
				}
				if (b < 0x20 || b == '<') {
					throw malformed(where, "invalid character in attribute " + attribute);
				}
				if (length == bound) {
					throw malformed(where, "attribute " + attribute + " beyond its bound of "
							+ bound + " bytes");
				}
				if (length == raw.length) {
					raw = Arrays.copyOf(raw, Math.min(bound, raw.length * 2));
				}
				raw[length++] = (byte) b;
			}
			String text;
			try {
				text = StandardCharsets.UTF_8.newDecoder()
						.onMalformedInput(CodingErrorAction.REPORT)
						.onUnmappableCharacter(CodingErrorAction.REPORT)
						.decode(ByteBuffer.wrap(raw, 0, length)).toString();
			} catch (CharacterCodingException invalid) {
				throw malformed(where, "invalid UTF-8 in attribute " + attribute);
			}
			if (text.indexOf('&') < 0) {
				if (text.indexOf('>') >= 0) {
					throw malformed(where, "unescaped > in attribute " + attribute);
				}
				return text;
			}
			StringBuilder decoded = new StringBuilder(text.length());
			for (int i = 0; i < text.length(); i++) {
				char c = text.charAt(i);
				if (c == '>') {
					throw malformed(where, "unescaped > in attribute " + attribute);
				}
				if (c != '&') {
					decoded.append(c);
				} else if (text.startsWith("&amp;", i)) {
					decoded.append('&');
					i += 4;
				} else if (text.startsWith("&lt;", i)) {
					decoded.append('<');
					i += 3;
				} else if (text.startsWith("&gt;", i)) {
					decoded.append('>');
					i += 3;
				} else if (text.startsWith("&quot;", i)) {
					decoded.append('"');
					i += 5;
				} else {
					throw malformed(where, "invalid entity in attribute " + attribute);
				}
			}
			return decoded.toString();
		}

		private int bound(String attribute) {
			switch (attribute) {
			case "knots":
			case "x":
			case "y":
			case "w":
			case "coefficients":
			case "normal":
				return DxfReferenceStorePolicy.NUMERIC_LIST_MAX_BYTES;
			case "text":
			case "baseName":
			case "handle":
			case "layer":
			case "acadVersion":
			case "documentUnit":
				return DxfReferenceStorePolicy.STRING_MAX_BYTES;
			case "codes":
				return DxfReferenceStorePolicy.DIAGNOSTIC_CODES_MAX_BYTES;
			case "unrecognized":
				return DxfReferenceStorePolicy.UNRECOGNIZED_CODES_MAX_BYTES;
			default:
				return DxfReferenceStorePolicy.OTHER_ATTRIBUTE_MAX_BYTES;
			}
		}

		private int peek() throws IOException, DxfReferenceStoreException {
			if (position == filled && !fill()) {
				return -1;
			}
			return buffer[position] & 0xFF;
		}

		private int next() throws IOException, DxfReferenceStoreException {
			if (position == filled && !fill()) {
				return -1;
			}
			return buffer[position++] & 0xFF;
		}

		/** The byte counter of section 5.3 kind 3: stops at maxEntryBytes plus one. */
		private boolean fill() throws IOException, DxfReferenceStoreException {
			long allowed = policy.maxEntryBytes() + 1 - consumed;
			int request = (int) Math.min(buffer.length, Math.max(allowed, 1));
			int read = input.read(buffer, 0, request);
			if (read <= 0) {
				if (read == 0) {
					throw new IOException("stream returned no bytes");
				}
				return false;
			}
			consumed += read;
			if (consumed > policy.maxEntryBytes()) {
				throw DxfReferenceStoreException.budget("entry bytes", declaredCount,
						declaredValues, consumed, policy);
			}
			if (copy != null) {
				if (copied + read > copy.length) {
					copy = Arrays.copyOf(copy, (int) Math.min(policy.maxEntryBytes(),
							Math.max((long) copy.length * 2, (long) copied + read)));
				}
				System.arraycopy(buffer, 0, copy, copied, read);
				copied += read;
			}
			position = 0;
			filled = read;
			return true;
		}

		private DxfReferenceStoreException malformed(String where, String detail) {
			return new DxfReferenceStoreException(DxfReferenceStoreCause.MALFORMED_STORE, where,
					detail);
		}

		private DxfReferenceStoreException inadmissible(String where, String detail) {
			return new DxfReferenceStoreException(DxfReferenceStoreCause.INADMISSIBLE_RECORD,
					where, detail);
		}
	}
}
