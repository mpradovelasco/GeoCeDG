/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.kernel.bspline;

import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.DATA_DIGEST;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.FILE_DIGEST;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.FILE_NAME;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.LAYER;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.OTHER_DIGEST;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.REFERENCE_ID;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.SOURCE_DIGEST;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.TRANSFORM;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.approximation;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.bits;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.exact;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.set;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.with;
import static org.geocedg.common.kernel.bspline.PreG9BMaintADxf1ProvenanceFixtures.without;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.Approximation;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.BoundStatus;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.Operation;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.SourceNature;
import org.geocedg.common.kernel.bspline.BSplineProvenanceBlock.Defect;
import org.geocedg.common.kernel.bspline.BSplineProvenanceBlock.Status;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF1-M: the strict read-only parser of the provenance block
 * {@code approximationProvenance version="1"} ({@code dxf-spline-approximation.md} sections
 * 10.1 and 10.3; AP-9 at parser level): complete exact and approximation blocks read bit for
 * bit, typed outcomes for an absent block, an unsupported version and every class of grammar
 * violation, the reference still named by a block that is not interpretable, and totality.
 */
public class PreG9BMaintADxf1ProvenanceParserTest {
	private static final String DIGEST = OTHER_DIGEST;

	private static BSplineProvenanceBlock parse(List<Map.Entry<String, String>> attributes) {
		return BSplineProvenanceBlock.parse(attributes);
	}

	private static void assertDefect(BSplineProvenanceBlock block, Defect defect,
			String attribute, String context) {
		assertEquals(Status.NOT_INTERPRETABLE, block.getStatus(), context);
		assertFalse(block.isInterpretable(), context);
		assertNull(block.getProvenance(), context);
		assertEquals(defect, block.getDefect(), context);
		assertEquals(attribute, block.getDefectAttribute(), context);
	}

	@Test
	void exactConversionBlockIsReadBitForBit() {
		BSplineProvenanceBlock block = parse(exact(DIGEST));
		assertEquals(Status.INTERPRETABLE, block.getStatus(), block.toString());
		assertTrue(block.isPresent());
		assertNull(block.getDefect());
		assertNull(block.getDefectAttribute());
		assertEquals(REFERENCE_ID, block.getNamedReferenceId());
		assertEquals(15, block.getAttributes().size());
		BSplineApproximationProvenance provenance = block.getProvenance();
		assertEquals(Operation.EXACT_CONVERSION, provenance.getOperation());
		assertTrue(provenance.isExactConversion());
		assertEquals("exact-conversion/v1", provenance.getMethod());
		assertEquals(REFERENCE_ID, provenance.getReferenceId());
		assertEquals(SourceNature.RATIONAL_EQUAL_WEIGHTS, provenance.getSourceNature());
		assertEquals(SOURCE_DIGEST, provenance.getSourceDataSha256());
		assertEquals(DATA_DIGEST, provenance.getReferenceDataSha256());
		assertEquals(FILE_DIGEST, provenance.getSourceFileSha256());
		assertEquals(FILE_NAME, provenance.getSourceFileName());
		assertEquals("2A", provenance.getSourceEntityHandle());
		assertEquals(LAYER, provenance.getSourceEntityLayer());
		assertEquals(DIGEST, provenance.getDefinitionDigest());
		assertNull(provenance.getApproximation());
		double[] transform = provenance.getTransform();
		assertEquals(TRANSFORM.length, transform.length);
		for (int index = 0; index < TRANSFORM.length; index++) {
			assertEquals(Double.doubleToRawLongBits(TRANSFORM[index]),
					Double.doubleToRawLongBits(transform[index]), "coefficient " + index);
		}
		assertEquals(Long.MIN_VALUE, Double.doubleToRawLongBits(transform[1]),
				"-0.0 keeps its sign");
		transform[0] = 7;
		assertEquals(1.0, provenance.getTransform()[0], 0.0, "defensive copy");
	}

	@Test
	void approximationBlockWithoutBoundIsRead() {
		BSplineProvenanceBlock block = parse(approximation(DIGEST, "NOT_COMPUTED"));
		assertEquals(Status.INTERPRETABLE, block.getStatus(), block.toString());
		assertEquals(30, block.getAttributes().size());
		BSplineApproximationProvenance provenance = block.getProvenance();
		assertEquals(Operation.APPROXIMATION, provenance.getOperation());
		assertFalse(provenance.isExactConversion());
		assertEquals("bspline-param-lsq/v1", provenance.getMethod());
		assertEquals(SourceNature.RATIONAL, provenance.getSourceNature());
		Approximation approximation = provenance.getApproximation();
		assertEquals(3, approximation.getDegree());
		assertEquals(19, approximation.getControlPoints());
		assertEquals(128, approximation.getPointLimit());
		assertEquals(4, approximation.getRounds());
		assertEquals("bspline-param-lsq-constants/v1", approximation.getConstantsVersion());
		assertEquals(bits(PreG9BMaintADxf1ProvenanceFixtures.TOLERANCE),
				bits(approximation.getTolerance()));
		assertEquals(bits(PreG9BMaintADxf1ProvenanceFixtures.RESIDUAL_MAX),
				bits(approximation.getResidualMax()));
		assertEquals(bits(PreG9BMaintADxf1ProvenanceFixtures.RESIDUAL_RMS),
				bits(approximation.getResidualRms()));
		assertEquals(bits(PreG9BMaintADxf1ProvenanceFixtures.ERROR_ESTIMATE),
				bits(approximation.getErrorEstimate()));
		assertEquals(bits(PreG9BMaintADxf1ProvenanceFixtures.CONDITION),
				bits(approximation.getConditionEstimate()));
		assertEquals(BoundStatus.NOT_COMPUTED, approximation.getBoundStatus());
		assertFalse(approximation.hasCertifiedBound());
		assertTrue(Double.isNaN(approximation.getCertifiedBound()));
	}

	@Test
	void certifiedApproximationCarriesItsBound() {
		BSplineProvenanceBlock block = parse(approximation(DIGEST, "CERTIFIED"));
		assertEquals(Status.INTERPRETABLE, block.getStatus(), block.toString());
		assertEquals(31, block.getAttributes().size());
		Approximation approximation = block.getProvenance().getApproximation();
		assertTrue(approximation.hasCertifiedBound());
		assertEquals(bits(PreG9BMaintADxf1ProvenanceFixtures.BOUND),
				bits(approximation.getCertifiedBound()));
		for (String status : new String[] {"BOUND_PRECONDITION_FAILED",
				"BOUND_NOT_COMPUTED_WORK_LIMIT"}) {
			assertTrue(parse(approximation(DIGEST, status)).isInterpretable(), status);
		}
	}

	@Test
	void absentBlockIsTyped() {
		assertSame(BSplineProvenanceBlock.absent(), BSplineProvenanceBlock.of(null));
		BSplineProvenanceBlock absent = BSplineProvenanceBlock.of(
				BSplineContractXml.PersistedContract.of(BSplineContractXml.KNOTS_EXPLICIT));
		assertEquals(Status.ABSENT, absent.getStatus());
		assertFalse(absent.isPresent());
		assertTrue(absent.getAttributes().isEmpty());
		assertNull(absent.getNamedReferenceId());
		assertNull(BSplineProvenanceApplicability.of(absent, DIGEST));
		assertNull(BSplineProvenanceApplicability.of(null, DIGEST));
	}

	@Test
	void versionOtherThanOneIsUnsupported() {
		List<List<Map.Entry<String, String>>> cases = new ArrayList<>();
		cases.add(without(exact(DIGEST), "version"));
		cases.add(set(exact(DIGEST), "version", "2"));
		cases.add(set(exact(DIGEST), "version", "01"));
		cases.add(set(exact(DIGEST), "version", ""));
		cases.add(Collections.emptyList());
		for (List<Map.Entry<String, String>> attributes : cases) {
			BSplineProvenanceBlock block = parse(attributes);
			assertEquals(Status.UNSUPPORTED_VERSION, block.getStatus(), attributes.toString());
			assertTrue(block.isPresent());
			assertNull(block.getProvenance());
			assertNull(block.getNamedReferenceId());
			assertEquals("version", block.getDefectAttribute());
			assertEquals(BSplineProvenanceApplicability.NOT_INTERPRETABLE,
					BSplineProvenanceApplicability.of(block, DIGEST));
		}
		assertDefect(parse(with(exact(DIGEST), "version", "2")), Defect.DUPLICATED_ATTRIBUTE,
				"version", "a second version after version 1");
	}

	@Test
	void everyMissingAttributeIsNotInterpretableAndTheReferenceStaysNamed() {
		List<Map.Entry<String, String>> full = approximation(DIGEST, "CERTIFIED");
		for (Map.Entry<String, String> attribute : full) {
			String name = attribute.getKey();
			if ("version".equals(name)) {
				continue;
			}
			BSplineProvenanceBlock block = parse(without(full, name));
			assertDefect(block, Defect.MISSING_ATTRIBUTE, name, "without " + name);
			assertEquals("referenceId".equals(name) ? null : REFERENCE_ID,
					block.getNamedReferenceId(), "without " + name);
		}
		for (Map.Entry<String, String> attribute : exact(DIGEST)) {
			if (!"version".equals(attribute.getKey())) {
				assertDefect(parse(without(exact(DIGEST), attribute.getKey())),
						Defect.MISSING_ATTRIBUTE, attribute.getKey(), "exact without "
								+ attribute.getKey());
			}
		}
	}

	@Test
	void unknownDuplicatedAndMisorderedAttributes() {
		assertDefect(parse(with(exact(DIGEST), "extra", "x")), Defect.UNKNOWN_ATTRIBUTE,
				"extra", "unknown name");
		assertDefect(parse(with(exact(DIGEST), "sourceFileName", "x.dxf")),
				Defect.DUPLICATED_ATTRIBUTE, "sourceFileName", "duplicate");
		assertDefect(parse(with(exact(DIGEST), "degree", "3")), Defect.UNKNOWN_ATTRIBUTE,
				"degree", "a measure in an exact conversion");
		assertDefect(parse(with(approximation(DIGEST, "NOT_COMPUTED"), "certifiedBound",
				bits(1e-6))), Defect.UNKNOWN_ATTRIBUTE, "certifiedBound",
				"a bound without CERTIFIED");
		List<Map.Entry<String, String>> swapped = exact(DIGEST);
		Collections.swap(swapped, 7, 8);
		BSplineProvenanceBlock block = parse(swapped);
		assertDefect(block, Defect.ATTRIBUTE_ORDER, "sourceDataSha256", "swapped digests");
		assertEquals(REFERENCE_ID, block.getNamedReferenceId());
		List<Map.Entry<String, String>> versionLast = exact(DIGEST);
		versionLast.add(versionLast.remove(0));
		assertDefect(parse(versionLast), Defect.ATTRIBUTE_ORDER, "version", "version last");
		BSplineProvenanceBlock twice = parse(with(exact(DIGEST), "referenceId", REFERENCE_ID));
		assertDefect(twice, Defect.DUPLICATED_ATTRIBUTE, "referenceId", "two referenceId");
		assertNull(twice.getNamedReferenceId(), "two referenceId attributes name no reference");
	}

	/** One illegible or inconsistent value on an otherwise complete block. */
	private static void assertValue(List<Map.Entry<String, String>> base, String name,
			String value, Defect defect, String attribute) {
		BSplineProvenanceBlock block = parse(set(new ArrayList<>(base), name, value));
		assertDefect(block, defect, attribute, name + "=" + value);
	}

	@Test
	void illegibleValuesAreTyped() {
		List<Map.Entry<String, String>> exact = exact(DIGEST);
		final List<Map.Entry<String, String>> approx = approximation(DIGEST, "NOT_COMPUTED");
		Defect illegible = Defect.ILLEGIBLE_VALUE;
		String upper = "0123456789ABCDEF0123456789abcdef";
		assertValue(exact, "referenceId", upper, illegible, "referenceId");
		assertNull(parse(set(exact(DIGEST), "referenceId", upper)).getNamedReferenceId());
		assertValue(exact, "referenceId", REFERENCE_ID.substring(1), illegible, "referenceId");
		assertValue(exact, "sourceDataSha256", SOURCE_DIGEST.substring(1), illegible,
				"sourceDataSha256");
		assertValue(exact, "referenceDataSha256", DATA_DIGEST.replace('2', 'A'), illegible,
				"referenceDataSha256");
		assertTrue(parse(set(exact(DIGEST), "referenceDataSha256", DATA_DIGEST.replace('2',
				'a'))).isInterpretable(), "lowercase letters are legible");
		assertValue(exact, "sourceFileSha256", FILE_DIGEST + "0", illegible,
				"sourceFileSha256");
		assertValue(exact, "definitionDigest", "g" + DIGEST.substring(1), illegible,
				"definitionDigest");
		assertValue(exact, "operation", "exact_conversion", illegible, "operation");
		assertValue(exact, "method", "exact-conversion/v2", illegible, "method");
		assertValue(exact, "method", "bspline-param-lsq/v1", Defect.INCONSISTENT_VALUES,
				"method");
		assertValue(approx, "method", "exact-conversion/v1", Defect.INCONSISTENT_VALUES,
				"method");
		assertValue(exact, "sourceContract", "dxf-spline-reference/v2", illegible,
				"sourceContract");
		assertValue(exact, "storeContract", "cedg-reference-store/v2", illegible,
				"storeContract");
		assertValue(exact, "sourceNature", "Rational", illegible, "sourceNature");
		assertValue(exact, "sourceNature", "RATIONAL", Defect.INCONSISTENT_VALUES,
				"sourceNature");
		String transform = PreG9BMaintADxf1ProvenanceFixtures.transformText(TRANSFORM);
		for (String bad : new String[] {transform.substring(17), transform + " ",
				transform.replace(' ', '\t'), transform.toUpperCase(),
				transform.replaceFirst(" ", "  ").substring(0, transform.length()),
				transform.replace(bits(2.5), "7ff8000000000000"),
				transform.replace(bits(2.5), "7ff0000000000000"), ""}) {
			assertValue(exact, "transform", bad, illegible, "transform");
		}
		for (String bad : new String[] {"a\\nb", "a\\u{}b", "a\\u{1234567}", "a\\u{5c}",
				"a\\u{110000}", "a\\u{5C", "a\\", "a\\U{5C}", "\\u{G}"}) {
			assertValue(exact, "sourceFileName", bad, illegible, "sourceFileName");
			assertValue(exact, "sourceEntityHandle", bad, illegible, "sourceEntityHandle");
			assertValue(exact, "sourceEntityLayer", bad, illegible, "sourceEntityLayer");
		}
		for (String bad : new String[] {"0", "8", "03", "+3", "3.0", "", " 3", "-1"}) {
			assertValue(approx, "degree", bad, illegible, "degree");
		}
		assertValue(approx, "controlPoints", "3", illegible, "controlPoints");
		assertValue(approx, "controlPoints", "129", illegible, "controlPoints");
		assertValue(approx, "pointLimit", "129", illegible, "pointLimit");
		assertValue(approx, "pointLimit", "1e2", illegible, "pointLimit");
		assertValue(approx, "pointLimit", "18", Defect.INCONSISTENT_VALUES, "controlPoints");
		assertValue(approx, "rounds", "0", illegible, "rounds");
		assertValue(approx, "rounds", "9999999999", illegible, "rounds");
		for (String bad : new String[] {bits(0), bits(-0.0), bits(-1e-6), "7ff8000000000000",
				"7ff0000000000000", "3ff", bits(1e-6).toUpperCase()}) {
			assertValue(approx, "tolerance", bad, illegible, "tolerance");
		}
		assertValue(approx, "residualMax", bits(-1e-9), illegible, "residualMax");
		assertValue(approx, "residualRms", "fff0000000000000", illegible, "residualRms");
		assertValue(approx, "errorEstimate", "7ff8000000000001", illegible, "errorEstimate");
		assertValue(approx, "conditionEstimate", bits(0.5), illegible, "conditionEstimate");
		assertValue(approx, "residualMax", bits(2e-6), Defect.INCONSISTENT_VALUES,
				"residualMax");
		assertValue(approx, "errorEstimate", bits(2e-6), Defect.INCONSISTENT_VALUES,
				"errorEstimate");
		assertValue(approx, "constantsVersion", "bspline-param-lsq-constants/v2", illegible,
				"constantsVersion");
		assertValue(approx, "knotStrategy", "x", illegible, "knotStrategy");
		assertValue(approx, "sampleRule", "x", illegible, "sampleRule");
		assertValue(approx, "refinementRule", "x", illegible, "refinementRule");
		assertValue(approx, "verificationRule", "x", illegible, "verificationRule");
		assertValue(approx, "boundStatus", "CERTIFIED_LATER", illegible, "boundStatus");
		assertDefect(parse(approximation(DIGEST, "CERTIFIED").subList(0, 30)),
				Defect.MISSING_ATTRIBUTE, "certifiedBound", "CERTIFIED without its bound");
		assertValue(approximation(DIGEST, "CERTIFIED"), "certifiedBound", bits(-1),
				illegible, "certifiedBound");
	}

	@Test
	void measuresAtTheToleranceAndZeroAreLegible() {
		List<Map.Entry<String, String>> approx = approximation(DIGEST, "NOT_COMPUTED");
		String tolerance = bits(PreG9BMaintADxf1ProvenanceFixtures.TOLERANCE);
		set(approx, "residualMax", tolerance);
		set(approx, "errorEstimate", tolerance);
		set(approx, "residualRms", bits(0));
		set(approx, "conditionEstimate", bits(1));
		set(approx, "degree", "7");
		set(approx, "controlPoints", "8");
		set(approx, "pointLimit", "8");
		set(approx, "rounds", "1");
		assertTrue(parse(approx).isInterpretable(), parse(approx).toString());
	}

	@Test
	void codePointEscapesDecodeExactlyTheStoreForm() {
		assertEquals("plain", BSplineProvenanceBlock.decodeEscapes("plain"));
		assertEquals("\\", BSplineProvenanceBlock.decodeEscapes("\\u{5C}"));
		assertEquals("a\u0000b", BSplineProvenanceBlock.decodeEscapes("a\\u{0}b"));
		assertEquals("\u001f", BSplineProvenanceBlock.decodeEscapes("\\u{1F}"));
		// the single store rule (DxfReferenceStoreCodec) accepts only the canonical escape:
		// no leading zeros, and characters XML carries (a surrogate pair included) unescaped
		assertNull(BSplineProvenanceBlock.decodeEscapes("\\u{00001F}"));
		assertNull(BSplineProvenanceBlock.decodeEscapes("\\u{1F600}"));
		assertNull(BSplineProvenanceBlock.decodeEscapes("\\u{41}"));
		assertEquals("a\tb😀",
				BSplineProvenanceBlock.decodeEscapes("a\\u{9}b😀"));
		assertEquals("\ud800", BSplineProvenanceBlock.decodeEscapes("\\u{D800}"),
				"a lone surrogate of a Java string");
		assertNull(BSplineProvenanceBlock.bits("7ff8000000000000"));
		assertEquals(Long.MIN_VALUE, Double.doubleToRawLongBits(
				BSplineProvenanceBlock.bits("8000000000000000")));
		assertEquals(Double.MIN_VALUE, BSplineProvenanceBlock.bits("0000000000000001"), 0.0);
	}

	@Test
	void parserIsTotalAndCopiesItsInput() {
		List<Map.Entry<String, String>> base = approximation(DIGEST, "CERTIFIED");
		String[] junk = {"", " ", "\\", "\\u{", "zz", "-1", "1", "NaN", "\u0000",
				"0000000000000000", "ffffffffffffffff"};
		for (Map.Entry<String, String> attribute : base) {
			for (String value : junk) {
				BSplineProvenanceBlock block = parse(set(new ArrayList<>(base),
						attribute.getKey(), value));
				assertNotEquals(Status.ABSENT, block.getStatus(), attribute.getKey() + "=" + value);
			}
		}
		List<Map.Entry<String, String>> input = exact(DIGEST);
		BSplineProvenanceBlock block = parse(input);
		input.clear();
		assertEquals(15, block.getAttributes().size());
		assertTrue(block.isInterpretable());
	}
}
