/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.kernel.bspline;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.Approximation;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.BoundStatus;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.Operation;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.SourceNature;

/**
 * Typed, read-only parse of the passive provenance block of one {@code BSpline}
 * ({@code dxf-spline-approximation.md} sections 10.1 and 10.3; {@code bspline-2d.md} section
 * 10.5). MAINT-A-DXF1-M: the parser reads the ordered attribute list that the family reader
 * of MAINT-A2 keeps ({@link BSplineContractXml.PersistedContract}) and never changes it, never
 * writes a block and never touches the construction.
 *
 * <p>The strict grammar of {@code version="1"}: exactly the attributes of section 10.1 for
 * the recorded operation, each once and in the written order; fixed identifiers with their
 * exact values; 32 (reference id) or 64 (digests) lowercase hexadecimal digits; reals as the
 * 16 lowercase hexadecimal digits of the raw binary64 bit pattern, finite; integers in
 * canonical decimal; strings with the code-point escape of {@code cedg-reference-store/v1}
 * section 5.2 and no other backslash sequence. Interpretation choices where section 10.1 is
 * silent (written order is part of validity; consistency of operation, method and nature;
 * value ranges of section 8; measures not above the tolerance, since only a success writes a
 * block) are documented on {@link Defect}.</p>
 *
 * <p>Outcomes: {@link Status#ABSENT}; {@link Status#INTERPRETABLE} with a
 * {@link BSplineApproximationProvenance}; {@link Status#NOT_INTERPRETABLE} with the first
 * {@link Defect} in a deterministic order (section 10.3: the object loads and the block is kept
 * unchanged); {@link Status#UNSUPPORTED_VERSION} for a block whose {@code version} is missing
 * or not {@code 1}, which the family reader already rejects fail-closed, so a live
 * construction never holds one. A block that is not interpretable may still name a reference
 * ({@link #getNamedReferenceId()}, {@code cedg-reference-export/v1} section 6.3).</p>
 */
public final class BSplineProvenanceBlock {
	/** Parse outcome. */
	public enum Status {
		/** The family element carries no provenance block. */
		ABSENT,
		/** The block satisfies the grammar {@code version="1"}. */
		INTERPRETABLE,
		/** A {@code version="1"} block that violates section 10.1 (section 10.3). */
		NOT_INTERPRETABLE,
		/** {@code version} missing or not {@code 1}; fail-closed at document reading. */
		UNSUPPORTED_VERSION
	}

	/** First violation of section 10.1 found, in the order of the checks below. */
	public enum Defect {
		/** An attribute name occurs more than once. */
		DUPLICATED_ATTRIBUTE,
		/**
		 * A name outside the grammar, or an attribute of the other operation (for example a
		 * measure in an exact conversion, or {@code certifiedBound} without a certified
		 * status).
		 */
		UNKNOWN_ATTRIBUTE,
		/** An attribute required for the recorded operation and bound status is missing. */
		MISSING_ATTRIBUTE,
		/** All attributes are present but not in the written order of section 10.1. */
		ATTRIBUTE_ORDER,
		/** A value that does not have its lexical form or lies outside its range. */
		ILLEGIBLE_VALUE,
		/**
		 * Legible values that contradict each other: the method of the other operation, an
		 * exact conversion of a {@code RATIONAL} source (section 4.1), more control points than
		 * the point limit, or a sample residual or estimate above the tolerance (a block is
		 * written only on success, section 5.8).
		 */
		INCONSISTENT_VALUES
	}

	private static final int REFERENCE_ID_LENGTH = 32;
	private static final int DIGEST_LENGTH = 64;
	private static final int BITS_LENGTH = 16;
	private static final int MAX_CODE_POINT_DIGITS = 6;
	private static final int MAX_INTEGER_DIGITS = 9;
	private static final BSplineProvenanceBlock ABSENT_BLOCK = new BSplineProvenanceBlock(
			Status.ABSENT, Collections.emptyList(), null, null, null, null);

	private final Status status;
	private final List<Map.Entry<String, String>> attributes;
	private final BSplineApproximationProvenance provenance;
	private final String namedReferenceId;
	private final Defect defect;
	private final String defectAttribute;

	private BSplineProvenanceBlock(Status status, List<Map.Entry<String, String>> attributes,
			BSplineApproximationProvenance provenance, String namedReferenceId, Defect defect,
			String defectAttribute) {
		this.status = status;
		this.attributes = attributes;
		this.provenance = provenance;
		this.namedReferenceId = namedReferenceId;
		this.defect = defect;
		this.defectAttribute = defectAttribute;
	}

	/** @return the outcome for a family element without provenance block */
	public static BSplineProvenanceBlock absent() {
		return ABSENT_BLOCK;
	}

	/**
	 * Parses the block kept by a persisted family contract.
	 *
	 * @param contract contract read or written for a command, or null
	 * @return {@link Status#ABSENT} when there is no contract or no block, else the parse of
	 *         its ordered attributes
	 */
	public static BSplineProvenanceBlock of(BSplineContractXml.PersistedContract contract) {
		if (contract == null || !contract.hasApproximationProvenance()) {
			return ABSENT_BLOCK;
		}
		return parse(contract.getApproximationProvenanceAttributes());
	}

	/**
	 * Parses one block from its attributes in document order, with values already decoded
	 * from XML entities. Total: never throws for any content.
	 *
	 * @param attributes ordered (name, value) attributes of the block; duplicates allowed
	 * @return typed outcome, never {@link Status#ABSENT}
	 */
	public static BSplineProvenanceBlock parse(
			List<? extends Map.Entry<String, String>> attributes) {
		Objects.requireNonNull(attributes, "attributes");
		List<Map.Entry<String, String>> copy = new ArrayList<>(attributes.size());
		for (Map.Entry<String, String> attribute : attributes) {
			copy.add(new AbstractMap.SimpleImmutableEntry<>(
					Objects.requireNonNull(attribute.getKey(), "attribute name"),
					Objects.requireNonNull(attribute.getValue(), "attribute value")));
		}
		return new Parser(Collections.unmodifiableList(copy)).run();
	}

	/** @return parse outcome */
	public Status getStatus() {
		return status;
	}

	/** @return whether a block is present, whatever its state */
	public boolean isPresent() {
		return status != Status.ABSENT;
	}

	/** @return whether the block satisfies the grammar */
	public boolean isInterpretable() {
		return status == Status.INTERPRETABLE;
	}

	/** @return interpreted content, or null unless {@link #isInterpretable()} */
	public BSplineApproximationProvenance getProvenance() {
		return provenance;
	}

	/**
	 * Reference named by the block (export section 6.3): the value of its single
	 * {@code referenceId} attribute when that value is 32 lowercase hexadecimal digits, also
	 * when the rest of the block is not interpretable.
	 *
	 * @return 32 lowercase hexadecimal digits, or null when the block names no reference
	 */
	public String getNamedReferenceId() {
		return namedReferenceId;
	}

	/** @return first defect of a block that is not interpretable, else null */
	public Defect getDefect() {
		return defect;
	}

	/** @return attribute at which the defect or the version rejection was found, else null */
	public String getDefectAttribute() {
		return defectAttribute;
	}

	/** @return the parsed attributes in document order (empty when absent) */
	public List<Map.Entry<String, String>> getAttributes() {
		return attributes;
	}

	@Override
	public String toString() {
		return "BSplineProvenanceBlock[" + status
				+ (defect == null ? "" : " " + defect + " at " + defectAttribute)
				+ (namedReferenceId == null ? "" : " names " + namedReferenceId) + "]";
	}

	/** Thrown internally to stop at the first defect; never escapes {@link #parse}. */
	private static final class Rejection extends Exception {
		private static final long serialVersionUID = 1L;
		private final Defect defect;
		private final String attribute;

		Rejection(Defect defect, String attribute) {
			super(null, null, false, false);
			this.defect = defect;
			this.attribute = attribute;
		}
	}

	private static final class Parser {
		private final List<Map.Entry<String, String>> attributes;
		private final Map<String, String> values = new HashMap<>();

		Parser(List<Map.Entry<String, String>> attributes) {
			this.attributes = attributes;
		}

		BSplineProvenanceBlock run() {
			String version = firstValue(BSplineApproximationProvenance.VERSION);
			if (!BSplineApproximationProvenance.VERSION_1.equals(version)) {
				return new BSplineProvenanceBlock(Status.UNSUPPORTED_VERSION, attributes, null,
						null, null, BSplineApproximationProvenance.VERSION);
			}
			String named = namedReferenceId();
			try {
				BSplineApproximationProvenance provenance = interpret();
				return new BSplineProvenanceBlock(Status.INTERPRETABLE, attributes, provenance,
						named, null, null);
			} catch (Rejection rejection) {
				return new BSplineProvenanceBlock(Status.NOT_INTERPRETABLE, attributes, null,
						named, rejection.defect, rejection.attribute);
			}
		}

		private String firstValue(String name) {
			for (Map.Entry<String, String> attribute : attributes) {
				if (name.equals(attribute.getKey())) {
					return attribute.getValue();
				}
			}
			return null;
		}

		private String namedReferenceId() {
			String found = null;
			for (Map.Entry<String, String> attribute : attributes) {
				if (BSplineApproximationProvenance.REFERENCE_ID.equals(attribute.getKey())) {
					if (found != null) {
						return null;
					}
					found = attribute.getValue();
				}
			}
			return found != null && isLowerHex(found, REFERENCE_ID_LENGTH) ? found : null;
		}

		private BSplineApproximationProvenance interpret() throws Rejection {
			Set<String> seen = new HashSet<>();
			for (Map.Entry<String, String> attribute : attributes) {
				String name = attribute.getKey();
				if (!seen.add(name)) {
					throw new Rejection(Defect.DUPLICATED_ATTRIBUTE, name);
				}
				if (!isGrammarName(name)) {
					throw new Rejection(Defect.UNKNOWN_ATTRIBUTE, name);
				}
				values.put(name, attribute.getValue());
			}
			Operation operation = enumValue(Operation.class,
					BSplineApproximationProvenance.OPERATION);
			List<String> expected = new ArrayList<>(
					BSplineApproximationProvenance.COMMON_ATTRIBUTES);
			BoundStatus boundStatus = null;
			if (operation == Operation.APPROXIMATION) {
				expected.addAll(BSplineApproximationProvenance.APPROXIMATION_ATTRIBUTES);
				boundStatus = enumValue(BoundStatus.class,
						BSplineApproximationProvenance.BOUND_STATUS);
				if (boundStatus == BoundStatus.CERTIFIED) {
					expected.add(BSplineApproximationProvenance.CERTIFIED_BOUND);
				}
			}
			for (Map.Entry<String, String> attribute : attributes) {
				if (!expected.contains(attribute.getKey())) {
					throw new Rejection(Defect.UNKNOWN_ATTRIBUTE, attribute.getKey());
				}
			}
			for (String name : expected) {
				if (!values.containsKey(name)) {
					throw new Rejection(Defect.MISSING_ATTRIBUTE, name);
				}
			}
			for (int index = 0; index < expected.size(); index++) {
				if (!expected.get(index).equals(attributes.get(index).getKey())) {
					throw new Rejection(Defect.ATTRIBUTE_ORDER, expected.get(index));
				}
			}
			return interpretValues(operation, boundStatus);
		}

		private BSplineApproximationProvenance interpretValues(Operation operation,
				BoundStatus boundStatus) throws Rejection {
			final String method = values.get(BSplineApproximationProvenance.METHOD);
			if (!method.equals(operation.method())) {
				boolean other = BSplineApproximationProvenance.METHOD_EXACT_CONVERSION
						.equals(method)
						|| BSplineApproximationProvenance.METHOD_PARAMETRIC_LSQ.equals(method);
				throw new Rejection(other ? Defect.INCONSISTENT_VALUES : Defect.ILLEGIBLE_VALUE,
						BSplineApproximationProvenance.METHOD);
			}
			fixed(BSplineApproximationProvenance.SOURCE_CONTRACT,
					BSplineApproximationProvenance.SOURCE_CONTRACT_V1);
			fixed(BSplineApproximationProvenance.STORE_CONTRACT,
					BSplineApproximationProvenance.STORE_CONTRACT_V1);
			final String referenceId = hex(BSplineApproximationProvenance.REFERENCE_ID,
					REFERENCE_ID_LENGTH);
			final SourceNature nature = enumValue(SourceNature.class,
					BSplineApproximationProvenance.SOURCE_NATURE);
			final String sourceData = hex(BSplineApproximationProvenance.SOURCE_DATA_SHA256,
					DIGEST_LENGTH);
			final String referenceData = hex(BSplineApproximationProvenance.REFERENCE_DATA_SHA256,
					DIGEST_LENGTH);
			final String sourceFile = hex(BSplineApproximationProvenance.SOURCE_FILE_SHA256,
					DIGEST_LENGTH);
			final String fileName = text(BSplineApproximationProvenance.SOURCE_FILE_NAME);
			final String handle = text(BSplineApproximationProvenance.SOURCE_ENTITY_HANDLE);
			final String layer = text(BSplineApproximationProvenance.SOURCE_ENTITY_LAYER);
			final double[] transform = transform();
			final String definitionDigest = hex(BSplineApproximationProvenance.DEFINITION_DIGEST,
					DIGEST_LENGTH);
			final Approximation approximation = operation == Operation.APPROXIMATION
					? approximation(boundStatus) : null;
			if (operation == Operation.EXACT_CONVERSION && nature == SourceNature.RATIONAL) {
				throw new Rejection(Defect.INCONSISTENT_VALUES,
						BSplineApproximationProvenance.SOURCE_NATURE);
			}
			return new BSplineApproximationProvenance(operation, referenceId, nature,
					sourceData, referenceData, sourceFile, fileName, handle, layer, transform,
					definitionDigest, approximation);
		}

		private Approximation approximation(BoundStatus boundStatus) throws Rejection {
			final int maxDegree = BSplineDefinition2D.LIMITS.maxDegree();
			final int maxPoints = BSplineDefinition2D.LIMITS.maxControlPoints();
			final int degree = integer(BSplineApproximationProvenance.DEGREE, 1, maxDegree);
			final int controlPoints = integer(BSplineApproximationProvenance.CONTROL_POINTS,
					degree + 1, maxPoints);
			final int pointLimit = integer(BSplineApproximationProvenance.POINT_LIMIT, degree + 1,
					maxPoints);
			final int rounds = integer(BSplineApproximationProvenance.ROUNDS, 1, Integer.MAX_VALUE);
			final double tolerance = real(BSplineApproximationProvenance.TOLERANCE);
			if (!(tolerance > 0)) {
				throw illegible(BSplineApproximationProvenance.TOLERANCE);
			}
			fixed(BSplineApproximationProvenance.CONSTANTS_VERSION,
					BSplineApproximationProvenance.CONSTANTS_VERSION_V1);
			fixed(BSplineApproximationProvenance.KNOT_STRATEGY,
					BSplineApproximationProvenance.KNOT_STRATEGY_V1);
			fixed(BSplineApproximationProvenance.SAMPLE_RULE,
					BSplineApproximationProvenance.SAMPLE_RULE_V1);
			fixed(BSplineApproximationProvenance.REFINEMENT_RULE,
					BSplineApproximationProvenance.REFINEMENT_RULE_V1);
			fixed(BSplineApproximationProvenance.VERIFICATION_RULE,
					BSplineApproximationProvenance.VERIFICATION_RULE_V1);
			final double residualMax = measure(BSplineApproximationProvenance.RESIDUAL_MAX);
			final double residualRms = measure(BSplineApproximationProvenance.RESIDUAL_RMS);
			final double errorEstimate = measure(BSplineApproximationProvenance.ERROR_ESTIMATE);
			final double condition = real(BSplineApproximationProvenance.CONDITION_ESTIMATE);
			if (!(condition >= 1)) {
				throw illegible(BSplineApproximationProvenance.CONDITION_ESTIMATE);
			}
			double bound = Double.NaN;
			if (boundStatus == BoundStatus.CERTIFIED) {
				bound = measure(BSplineApproximationProvenance.CERTIFIED_BOUND);
			}
			if (controlPoints > pointLimit) {
				throw new Rejection(Defect.INCONSISTENT_VALUES,
						BSplineApproximationProvenance.CONTROL_POINTS);
			}
			if (residualMax > tolerance) {
				throw new Rejection(Defect.INCONSISTENT_VALUES,
						BSplineApproximationProvenance.RESIDUAL_MAX);
			}
			if (errorEstimate > tolerance) {
				throw new Rejection(Defect.INCONSISTENT_VALUES,
						BSplineApproximationProvenance.ERROR_ESTIMATE);
			}
			return new Approximation(degree, controlPoints, pointLimit, rounds, tolerance,
					residualMax, residualRms, errorEstimate, condition, boundStatus, bound);
		}

		private void fixed(String name, String expected) throws Rejection {
			if (!expected.equals(values.get(name))) {
				throw illegible(name);
			}
		}

		private <E extends Enum<E>> E enumValue(Class<E> type, String name) throws Rejection {
			String value = values.get(name);
			if (value == null) {
				throw new Rejection(Defect.MISSING_ATTRIBUTE, name);
			}
			for (E constant : type.getEnumConstants()) {
				if (constant.name().equals(value)) {
					return constant;
				}
			}
			throw illegible(name);
		}

		private String hex(String name, int length) throws Rejection {
			String value = values.get(name);
			if (!isLowerHex(value, length)) {
				throw illegible(name);
			}
			return value;
		}

		private String text(String name) throws Rejection {
			String decoded = decodeEscapes(values.get(name));
			if (decoded == null) {
				throw illegible(name);
			}
			return decoded;
		}

		private double[] transform() throws Rejection {
			String value = values.get(BSplineApproximationProvenance.TRANSFORM);
			int count = BSplineApproximationProvenance.TRANSFORM_COEFFICIENTS;
			if (value.length() != count * (BITS_LENGTH + 1) - 1) {
				throw illegible(BSplineApproximationProvenance.TRANSFORM);
			}
			double[] coefficients = new double[count];
			for (int index = 0; index < count; index++) {
				int start = index * (BITS_LENGTH + 1);
				if (index > 0 && value.charAt(start - 1) != ' ') {
					throw illegible(BSplineApproximationProvenance.TRANSFORM);
				}
				Double coefficient = bits(value.substring(start, start + BITS_LENGTH));
				if (coefficient == null) {
					throw illegible(BSplineApproximationProvenance.TRANSFORM);
				}
				coefficients[index] = coefficient;
			}
			return coefficients;
		}

		private double real(String name) throws Rejection {
			Double value = bits(values.get(name));
			if (value == null) {
				throw illegible(name);
			}
			return value;
		}

		private double measure(String name) throws Rejection {
			double value = real(name);
			if (!(value >= 0)) {
				throw illegible(name);
			}
			return value;
		}

		private int integer(String name, int min, int max) throws Rejection {
			String value = values.get(name);
			int length = value.length();
			if (length == 0 || length > MAX_INTEGER_DIGITS
					|| value.charAt(0) == '0' && length > 1) {
				throw illegible(name);
			}
			int result = 0;
			for (int index = 0; index < length; index++) {
				char c = value.charAt(index);
				if (c < '0' || c > '9') {
					throw illegible(name);
				}
				result = 10 * result + (c - '0');
			}
			if (result < min || result > max) {
				throw illegible(name);
			}
			return result;
		}

		private static Rejection illegible(String name) {
			return new Rejection(Defect.ILLEGIBLE_VALUE, name);
		}
	}

	private static boolean isGrammarName(String name) {
		return BSplineApproximationProvenance.COMMON_ATTRIBUTES.contains(name)
				|| BSplineApproximationProvenance.APPROXIMATION_ATTRIBUTES.contains(name)
				|| BSplineApproximationProvenance.CERTIFIED_BOUND.equals(name);
	}

	/**
	 * @param value candidate text
	 * @param length required length
	 * @return whether the text is exactly that many lowercase hexadecimal digits
	 */
	static boolean isLowerHex(String value, int length) {
		if (value == null || value.length() != length) {
			return false;
		}
		for (int index = 0; index < length; index++) {
			if (hexDigit(value.charAt(index)) < 0) {
				return false;
			}
		}
		return true;
	}

	private static int hexDigit(char c) {
		if (c >= '0' && c <= '9') {
			return c - '0';
		}
		return c >= 'a' && c <= 'f' ? c - 'a' + 10 : -1;
	}

	/**
	 * @param value 16 lowercase hexadecimal digits of a raw bit pattern
	 * @return the finite binary64 value with that pattern, or null when the text is not that
	 *         form or the value is not finite
	 */
	static Double bits(String value) {
		if (!isLowerHex(value, BITS_LENGTH)) {
			return null;
		}
		long pattern = 0;
		for (int index = 0; index < BITS_LENGTH; index++) {
			pattern = (pattern << 4) | hexDigit(value.charAt(index));
		}
		double result = Double.longBitsToDouble(pattern);
		return Double.isFinite(result) ? result : null;
	}

	/**
	 * Decodes the code-point escape of {@code cedg-reference-store/v1} section 5.2: a
	 * backslash, the letter u, an opening brace, one to six uppercase hexadecimal digits of a
	 * code point not above U+10FFFF, and a closing brace. Any other backslash sequence is
	 * rejected.
	 *
	 * @param value text with XML entities already decoded
	 * @return decoded text, or null when an escape is malformed
	 */
	static String decodeEscapes(String value) {
		if (value.indexOf('\\') < 0) {
			return value;
		}
		StringBuilder decoded = new StringBuilder(value.length());
		int index = 0;
		while (index < value.length()) {
			char c = value.charAt(index);
			if (c != '\\') {
				decoded.append(c);
				index++;
				continue;
			}
			if (index + 2 >= value.length() || value.charAt(index + 1) != 'u'
					|| value.charAt(index + 2) != '{') {
				return null;
			}
			int close = value.indexOf('}', index + 3);
			int digits = close - (index + 3);
			if (close < 0 || digits < 1 || digits > MAX_CODE_POINT_DIGITS) {
				return null;
			}
			int codePoint = 0;
			for (int at = index + 3; at < close; at++) {
				char digit = value.charAt(at);
				int nibble = digit >= '0' && digit <= '9' ? digit - '0'
						: digit >= 'A' && digit <= 'F' ? digit - 'A' + 10 : -1;
				if (nibble < 0) {
					return null;
				}
				codePoint = 16 * codePoint + nibble;
			}
			if (codePoint > Character.MAX_CODE_POINT) {
				return null;
			}
			decoded.appendCodePoint(codePoint);
			index = close + 1;
		}
		return decoded.toString();
	}
}
