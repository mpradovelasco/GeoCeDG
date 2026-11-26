/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.kernel.bspline;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.geocedg.common.kernel.algos.AlgoBSpline;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.BoundStatus;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.Operation;
import org.geocedg.common.math.bspline.BSplineFitResult;
import org.geocedg.common.math.bspline.BSplineParamLsq;
import org.geocedg.common.math.bspline.BSplineParamLsqConstants;

/**
 * GeoCeDG-owned factory of the passive provenance block {@code approximationProvenance
 * version="1"} ({@code dxf-spline-approximation.md} sections 10.1 and 13.1, decision AX-D13;
 * {@code bspline-2d.md} section 10.5). It writes the attributes in the order of section 10.1,
 * reals as the 16 lowercase hexadecimal digits of their raw bit pattern, strings with the
 * code-point escape of {@code cedg-reference-store/v1} section 5.2 for the backslash and for
 * every character XML 1.0 cannot carry, and checks every block it builds by parsing it back
 * with {@link BSplineProvenanceBlock}: a block that would not be interpretable is never
 * produced. The family element grammar, the reader and the writer are unchanged; the block is
 * attached to a new {@code BSpline} through {@link BSplineContractXml.PersistedContract}.
 *
 * <p>An approximation block names the constant set {@link BSplineParamLsqConstants#VERSION};
 * its values are candidates pending the author's decision (section 8), so a block built from
 * them is conforming only after that decision. A measurement variant of the constants never
 * produces a block. MAINT-A-DXF1 computes no certified bound: {@code boundStatus} is always
 * {@code NOT_COMPUTED}.</p>
 */
public final class BSplineProvenanceFactory {

	private BSplineProvenanceFactory() {
	}

	/**
	 * @param reference provenance of the reference
	 * @param definitionDigest digest of the created definition, taken from the family after
	 *            creation
	 * @return ordered attributes of an exact-conversion block
	 * @throws IllegalArgumentException when the block would not be interpretable (for example
	 *             a {@code RATIONAL} source or an illegible digest)
	 */
	public static List<Map.Entry<String, String>> exactConversion(
			BSplineReferenceProvenance reference, String definitionDigest) {
		List<Map.Entry<String, String>> attributes = common(Operation.EXACT_CONVERSION,
				reference, definitionDigest);
		return checked(attributes);
	}

	/**
	 * @param reference provenance of the reference
	 * @param definitionDigest digest of the created definition, taken from the family after
	 *            creation
	 * @param result successful result of {@code bspline-param-lsq/v1}
	 * @param constants the constant set of the run; must be the candidate set of the label
	 * @return ordered attributes of an approximation block (30 attributes)
	 * @throws IllegalArgumentException when the result is not a success, the constants are a
	 *             measurement variant, or the block would not be interpretable
	 */
	public static List<Map.Entry<String, String>> approximation(
			BSplineReferenceProvenance reference, String definitionDigest,
			BSplineFitResult result, BSplineParamLsqConstants constants) {
		if (!result.isSuccess() || result.approximation() == null) {
			throw new IllegalArgumentException("only a successful approximation is recorded: "
					+ result.outcome());
		}
		if (!constants.isCandidateV1()) {
			throw new IllegalArgumentException("a measurement variant of the constants "
					+ "never produces a block");
		}
		List<Map.Entry<String, String>> attributes = common(Operation.APPROXIMATION,
				reference, definitionDigest);
		put(attributes, BSplineApproximationProvenance.DEGREE,
				Integer.toString(result.degree()));
		put(attributes, BSplineApproximationProvenance.CONTROL_POINTS,
				Integer.toString(result.approximation().controlPointCount()));
		put(attributes, BSplineApproximationProvenance.POINT_LIMIT,
				Integer.toString(result.pointLimit()));
		put(attributes, BSplineApproximationProvenance.ROUNDS,
				Integer.toString(result.rounds()));
		put(attributes, BSplineApproximationProvenance.TOLERANCE, bits(result.tolerance()));
		put(attributes, BSplineApproximationProvenance.CONSTANTS_VERSION,
				BSplineParamLsqConstants.VERSION);
		put(attributes, BSplineApproximationProvenance.KNOT_STRATEGY,
				BSplineParamLsq.KNOT_STRATEGY);
		put(attributes, BSplineApproximationProvenance.SAMPLE_RULE, BSplineParamLsq.SAMPLE_RULE);
		put(attributes, BSplineApproximationProvenance.REFINEMENT_RULE,
				BSplineParamLsq.REFINEMENT_RULE);
		put(attributes, BSplineApproximationProvenance.VERIFICATION_RULE,
				BSplineParamLsq.VERIFICATION_RULE);
		put(attributes, BSplineApproximationProvenance.RESIDUAL_MAX, bits(result.residualMax()));
		put(attributes, BSplineApproximationProvenance.RESIDUAL_RMS, bits(result.residualRms()));
		put(attributes, BSplineApproximationProvenance.ERROR_ESTIMATE,
				bits(result.errorEstimate()));
		put(attributes, BSplineApproximationProvenance.CONDITION_ESTIMATE,
				bits(result.conditionEstimate()));
		put(attributes, BSplineApproximationProvenance.BOUND_STATUS,
				BoundStatus.NOT_COMPUTED.name());
		return checked(attributes);
	}

	/**
	 * Attaches a block to a {@code BSpline} that the creation service has just built, before
	 * the Undo step is stored. The knot rule of the command is kept.
	 *
	 * @param algorithm the new command
	 * @param attributes a block built by this factory
	 */
	public static void attach(AlgoBSpline algorithm,
			List<? extends Map.Entry<String, String>> attributes) {
		algorithm.restorePersistedContract(algorithm.getPersistedContract()
				.withApproximationProvenance(attributes));
	}

	/**
	 * Code-point escape of {@code cedg-reference-store/v1} section 5.2: the backslash and
	 * every code point outside the XML 1.0 {@code Char} production (a lone surrogate
	 * included) become a backslash, the letter u and the uppercase hexadecimal code point in
	 * braces; everything else is kept and XML-escaped later by the document writer.
	 *
	 * @param value decoded text
	 * @return escaped text
	 */
	public static String escape(String value) {
		StringBuilder out = new StringBuilder(value.length());
		int index = 0;
		while (index < value.length()) {
			int codePoint = value.codePointAt(index);
			if (codePoint == '\\' || !isXmlChar(codePoint)) {
				out.append('\\').append('u').append('{')
						.append(Integer.toHexString(codePoint).toUpperCase(Locale.ROOT))
						.append('}');
			} else {
				out.appendCodePoint(codePoint);
			}
			index += Character.charCount(codePoint);
		}
		return out.toString();
	}

	private static boolean isXmlChar(int c) {
		return c == 0x9 || c == 0xA || c == 0xD || c >= 0x20 && c <= 0xD7FF
				|| c >= 0xE000 && c <= 0xFFFD || c >= 0x10000 && c <= 0x10FFFF;
	}

	/**
	 * @param value binary64 value
	 * @return 16 lowercase hexadecimal digits of its raw bit pattern
	 */
	public static String bits(double value) {
		String hex = Long.toHexString(Double.doubleToRawLongBits(value));
		return "0000000000000000".substring(hex.length()) + hex;
	}

	private static List<Map.Entry<String, String>> common(Operation operation,
			BSplineReferenceProvenance reference, String definitionDigest) {
		Objects.requireNonNull(reference, "reference");
		List<Map.Entry<String, String>> attributes = new ArrayList<>();
		put(attributes, BSplineApproximationProvenance.VERSION,
				BSplineApproximationProvenance.VERSION_1);
		put(attributes, BSplineApproximationProvenance.OPERATION, operation.name());
		put(attributes, BSplineApproximationProvenance.METHOD, operation.method());
		put(attributes, BSplineApproximationProvenance.SOURCE_CONTRACT,
				BSplineApproximationProvenance.SOURCE_CONTRACT_V1);
		put(attributes, BSplineApproximationProvenance.STORE_CONTRACT,
				BSplineApproximationProvenance.STORE_CONTRACT_V1);
		put(attributes, BSplineApproximationProvenance.REFERENCE_ID, reference.getReferenceId());
		put(attributes, BSplineApproximationProvenance.SOURCE_NATURE,
				reference.getNature().name());
		put(attributes, BSplineApproximationProvenance.SOURCE_DATA_SHA256,
				reference.getSourceDataSha256());
		put(attributes, BSplineApproximationProvenance.REFERENCE_DATA_SHA256,
				reference.getReferenceDataSha256());
		put(attributes, BSplineApproximationProvenance.SOURCE_FILE_SHA256,
				reference.getSourceFileSha256());
		put(attributes, BSplineApproximationProvenance.SOURCE_FILE_NAME,
				escape(reference.getSourceFileName()));
		put(attributes, BSplineApproximationProvenance.SOURCE_ENTITY_HANDLE,
				escape(reference.getSourceEntityHandle()));
		put(attributes, BSplineApproximationProvenance.SOURCE_ENTITY_LAYER,
				escape(reference.getSourceEntityLayer()));
		StringBuilder transform = new StringBuilder();
		for (double coefficient : reference.getTransform()) {
			transform.append(transform.length() == 0 ? "" : " ").append(bits(coefficient));
		}
		put(attributes, BSplineApproximationProvenance.TRANSFORM, transform.toString());
		put(attributes, BSplineApproximationProvenance.DEFINITION_DIGEST,
				Objects.requireNonNull(definitionDigest, "definitionDigest"));
		return attributes;
	}

	private static void put(List<Map.Entry<String, String>> attributes, String name,
			String value) {
		attributes.add(new AbstractMap.SimpleImmutableEntry<>(name, value));
	}

	private static List<Map.Entry<String, String>> checked(
			List<Map.Entry<String, String>> attributes) {
		BSplineProvenanceBlock block = BSplineProvenanceBlock.parse(attributes);
		if (!block.isInterpretable()) {
			throw new IllegalArgumentException("the block would not be interpretable: "
					+ block);
		}
		return Collections.unmodifiableList(attributes);
	}
}
