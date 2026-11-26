/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.kernel.bspline;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Interpreted content of one passive provenance block {@code approximationProvenance
 * version="1"} ({@code dxf-spline-approximation.md} section 10.1). Instances exist only for a
 * block that satisfies the whole grammar; they are produced by
 * {@link BSplineProvenanceBlock#parse(List)} and are immutable.
 *
 * <p>The content is passive (section 10.2 and {@code bspline-2d.md} section 10.5): no value is
 * a DAG input, an identity, an evaluation datum or an input of metrics, intersections or the
 * geometric export of the construction. It may be read informatively only to present the
 * state of a conversion or approximation and by the disposition resolver of
 * {@code cedg-reference-export/v1}. The applicability state is never stored in the block; it
 * is computed at each revision by {@link BSplineProvenanceApplicability}.</p>
 *
 * <p>Reals are returned as the binary64 values whose raw bit patterns were written; strings
 * are returned decoded: XML entities by the document reader, and the code-point escape of
 * {@code cedg-reference-store/v1} section 5.2 (a backslash, the letter u and one to six
 * uppercase hexadecimal digits in braces) by the parser.</p>
 */
public final class BSplineApproximationProvenance {
	/** Attribute {@code version}. */
	public static final String VERSION = "version";
	/** Attribute {@code operation}. */
	public static final String OPERATION = "operation";
	/** Attribute {@code method}. */
	public static final String METHOD = "method";
	/** Attribute {@code sourceContract}. */
	public static final String SOURCE_CONTRACT = "sourceContract";
	/** Attribute {@code storeContract}. */
	public static final String STORE_CONTRACT = "storeContract";
	/** Attribute {@code referenceId}. */
	public static final String REFERENCE_ID = "referenceId";
	/** Attribute {@code sourceNature}. */
	public static final String SOURCE_NATURE = "sourceNature";
	/** Attribute {@code sourceDataSha256}. */
	public static final String SOURCE_DATA_SHA256 = "sourceDataSha256";
	/** Attribute {@code referenceDataSha256}. */
	public static final String REFERENCE_DATA_SHA256 = "referenceDataSha256";
	/** Attribute {@code sourceFileSha256}. */
	public static final String SOURCE_FILE_SHA256 = "sourceFileSha256";
	/** Attribute {@code sourceFileName}. */
	public static final String SOURCE_FILE_NAME = "sourceFileName";
	/** Attribute {@code sourceEntityHandle}. */
	public static final String SOURCE_ENTITY_HANDLE = "sourceEntityHandle";
	/** Attribute {@code sourceEntityLayer}. */
	public static final String SOURCE_ENTITY_LAYER = "sourceEntityLayer";
	/** Attribute {@code transform}. */
	public static final String TRANSFORM = "transform";
	/** Attribute {@code definitionDigest}. */
	public static final String DEFINITION_DIGEST = "definitionDigest";
	/** Attribute {@code degree} (approximation). */
	public static final String DEGREE = "degree";
	/** Attribute {@code controlPoints} (approximation). */
	public static final String CONTROL_POINTS = "controlPoints";
	/** Attribute {@code pointLimit} (approximation). */
	public static final String POINT_LIMIT = "pointLimit";
	/** Attribute {@code rounds} (approximation). */
	public static final String ROUNDS = "rounds";
	/** Attribute {@code tolerance} (approximation). */
	public static final String TOLERANCE = "tolerance";
	/** Attribute {@code constantsVersion} (approximation). */
	public static final String CONSTANTS_VERSION = "constantsVersion";
	/** Attribute {@code knotStrategy} (approximation). */
	public static final String KNOT_STRATEGY = "knotStrategy";
	/** Attribute {@code sampleRule} (approximation). */
	public static final String SAMPLE_RULE = "sampleRule";
	/** Attribute {@code refinementRule} (approximation). */
	public static final String REFINEMENT_RULE = "refinementRule";
	/** Attribute {@code verificationRule} (approximation). */
	public static final String VERIFICATION_RULE = "verificationRule";
	/** Attribute {@code residualMax} (approximation). */
	public static final String RESIDUAL_MAX = "residualMax";
	/** Attribute {@code residualRms} (approximation). */
	public static final String RESIDUAL_RMS = "residualRms";
	/** Attribute {@code errorEstimate} (approximation). */
	public static final String ERROR_ESTIMATE = "errorEstimate";
	/** Attribute {@code conditionEstimate} (approximation). */
	public static final String CONDITION_ESTIMATE = "conditionEstimate";
	/** Attribute {@code boundStatus} (approximation). */
	public static final String BOUND_STATUS = "boundStatus";
	/** Attribute {@code certifiedBound} (approximation, only when certified). */
	public static final String CERTIFIED_BOUND = "certifiedBound";

	/** Attributes present in every block, in the written order of section 10.1. */
	public static final List<String> COMMON_ATTRIBUTES = Collections.unmodifiableList(
			Arrays.asList(VERSION, OPERATION, METHOD, SOURCE_CONTRACT, STORE_CONTRACT,
					REFERENCE_ID, SOURCE_NATURE, SOURCE_DATA_SHA256, REFERENCE_DATA_SHA256,
					SOURCE_FILE_SHA256, SOURCE_FILE_NAME, SOURCE_ENTITY_HANDLE,
					SOURCE_ENTITY_LAYER, TRANSFORM, DEFINITION_DIGEST));
	/**
	 * Attributes that follow {@link #COMMON_ATTRIBUTES} in an approximation block, in the
	 * written order; {@link #CERTIFIED_BOUND} follows them only when the bound is certified.
	 */
	public static final List<String> APPROXIMATION_ATTRIBUTES = Collections.unmodifiableList(
			Arrays.asList(DEGREE, CONTROL_POINTS, POINT_LIMIT, ROUNDS, TOLERANCE,
					CONSTANTS_VERSION, KNOT_STRATEGY, SAMPLE_RULE, REFINEMENT_RULE,
					VERIFICATION_RULE, RESIDUAL_MAX, RESIDUAL_RMS, ERROR_ESTIMATE,
					CONDITION_ESTIMATE, BOUND_STATUS));

	/** Fixed value of {@code version}. */
	public static final String VERSION_1 = BSplineContractXml.PROVENANCE_VERSION_1;
	/** Method identifier of an exact conversion (section 4). */
	public static final String METHOD_EXACT_CONVERSION = "exact-conversion/v1";
	/** Method identifier of an approximation (section 5). */
	public static final String METHOD_PARAMETRIC_LSQ = "bspline-param-lsq/v1";
	/** Fixed value of {@code sourceContract}. */
	public static final String SOURCE_CONTRACT_V1 = "dxf-spline-reference/v1";
	/** Fixed value of {@code storeContract}. */
	public static final String STORE_CONTRACT_V1 = "cedg-reference-store/v1";
	/** Fixed value of {@code constantsVersion} (section 8). */
	public static final String CONSTANTS_VERSION_V1 = "bspline-param-lsq-constants/v1";
	/** Fixed value of {@code knotStrategy}. */
	public static final String KNOT_STRATEGY_V1 = "source-knots-bisection/v1";
	/** Fixed value of {@code sampleRule}. */
	public static final String SAMPLE_RULE_V1 = "uniform-2q2/v1";
	/** Fixed value of {@code refinementRule}. */
	public static final String REFINEMENT_RULE_V1 = "midgrid-4q4/v1";
	/** Fixed value of {@code verificationRule}. */
	public static final String VERIFICATION_RULE_V1 = "heldout-midgrid-8q8-golden40/v1";
	/** Number of coefficients {@code a b c d e f} of {@code transform}. */
	public static final int TRANSFORM_COEFFICIENTS = 6;

	/** Value of {@code operation}. */
	public enum Operation {
		/** Exact conversion, method {@code exact-conversion/v1}; no measure. */
		EXACT_CONVERSION(METHOD_EXACT_CONVERSION),
		/** Approximation, method {@code bspline-param-lsq/v1}; measures recorded. */
		APPROXIMATION(METHOD_PARAMETRIC_LSQ);

		private final String method;

		Operation(String method) {
			this.method = method;
		}

		/** @return the only method identifier admitted with this operation */
		public String method() {
			return method;
		}
	}

	/** Value of {@code sourceNature} ({@code dxf-spline-reference.md} section 3). */
	public enum SourceNature {
		/** Polynomial reference. */
		POLYNOMIAL,
		/** Rational flag with all weights exactly equal. */
		RATIONAL_EQUAL_WEIGHTS,
		/** Rational reference; never exactly convertible in v1. */
		RATIONAL
	}

	/** Value of {@code boundStatus} (section 7.2). */
	public enum BoundStatus {
		/** A certified bound was computed; {@code certifiedBound} is present. */
		CERTIFIED,
		/** No bound was computed (the only status written by MAINT-A-DXF1). */
		NOT_COMPUTED,
		/** The preconditions of the bound failed. */
		BOUND_PRECONDITION_FAILED,
		/** The work budget ended before any bound was completed. */
		BOUND_NOT_COMPUTED_WORK_LIMIT
	}

	/** Parameters and measures recorded by an approximation block. */
	public static final class Approximation {
		private final int degree;
		private final int controlPoints;
		private final int pointLimit;
		private final int rounds;
		private final double tolerance;
		private final double residualMax;
		private final double residualRms;
		private final double errorEstimate;
		private final double conditionEstimate;
		private final BoundStatus boundStatus;
		private final double certifiedBound;

		Approximation(int degree, int controlPoints, int pointLimit, int rounds,
				double tolerance, double residualMax, double residualRms, double errorEstimate,
				double conditionEstimate, BoundStatus boundStatus, double certifiedBound) {
			this.degree = degree;
			this.controlPoints = controlPoints;
			this.pointLimit = pointLimit;
			this.rounds = rounds;
			this.tolerance = tolerance;
			this.residualMax = residualMax;
			this.residualRms = residualRms;
			this.errorEstimate = errorEstimate;
			this.conditionEstimate = conditionEstimate;
			this.boundStatus = boundStatus;
			this.certifiedBound = certifiedBound;
		}

		/** @return degree {@code q} of the approximation */
		public int getDegree() {
			return degree;
		}

		/** @return number of control points {@code m + 1} */
		public int getControlPoints() {
			return controlPoints;
		}

		/** @return point limit {@code N_A} */
		public int getPointLimit() {
			return pointLimit;
		}

		/** @return rounds performed */
		public int getRounds() {
			return rounds;
		}

		/** @return tolerance {@code epsilon}, model units of the document */
		public double getTolerance() {
			return tolerance;
		}

		/** @return constants version, always {@link #CONSTANTS_VERSION_V1} */
		public String getConstantsVersion() {
			return CONSTANTS_VERSION_V1;
		}

		/** @return sample residual maximum, grade {@code SAMPLE_RESIDUAL} */
		public double getResidualMax() {
			return residualMax;
		}

		/** @return sample residual root mean square, grade {@code SAMPLE_RESIDUAL} */
		public double getResidualRms() {
			return residualRms;
		}

		/** @return held-out numerical estimate, grade {@code ESTIMATED} (never a bound) */
		public double getErrorEstimate() {
			return errorEstimate;
		}

		/** @return diagnostic condition estimate of section 5.6 (never a guarantee) */
		public double getConditionEstimate() {
			return conditionEstimate;
		}

		/** @return status of the certified bound */
		public BoundStatus getBoundStatus() {
			return boundStatus;
		}

		/** @return whether a certified bound is recorded */
		public boolean hasCertifiedBound() {
			return boundStatus == BoundStatus.CERTIFIED;
		}

		/** @return certified bound {@code B}, or NaN when {@link #hasCertifiedBound()} is false */
		public double getCertifiedBound() {
			return certifiedBound;
		}
	}

	private final Operation operation;
	private final String referenceId;
	private final SourceNature sourceNature;
	private final String sourceDataSha256;
	private final String referenceDataSha256;
	private final String sourceFileSha256;
	private final String sourceFileName;
	private final String sourceEntityHandle;
	private final String sourceEntityLayer;
	private final double[] transform;
	private final String definitionDigest;
	private final Approximation approximation;

	BSplineApproximationProvenance(Operation operation, String referenceId,
			SourceNature sourceNature, String sourceDataSha256, String referenceDataSha256,
			String sourceFileSha256, String sourceFileName, String sourceEntityHandle,
			String sourceEntityLayer, double[] transform, String definitionDigest,
			Approximation approximation) {
		this.operation = operation;
		this.referenceId = referenceId;
		this.sourceNature = sourceNature;
		this.sourceDataSha256 = sourceDataSha256;
		this.referenceDataSha256 = referenceDataSha256;
		this.sourceFileSha256 = sourceFileSha256;
		this.sourceFileName = sourceFileName;
		this.sourceEntityHandle = sourceEntityHandle;
		this.sourceEntityLayer = sourceEntityLayer;
		this.transform = transform.clone();
		this.definitionDigest = definitionDigest;
		this.approximation = approximation;
	}

	/** @return recorded operation */
	public Operation getOperation() {
		return operation;
	}

	/** @return method identifier, the one bound to {@link #getOperation()} */
	public String getMethod() {
		return operation.method();
	}

	/** @return whether the block records an exact conversion */
	public boolean isExactConversion() {
		return operation == Operation.EXACT_CONVERSION;
	}

	/**
	 * @return store identifier of the reference: 32 lowercase hexadecimal digits, the written
	 *         form of {@code cedg-reference-store/v1} section 6
	 */
	public String getReferenceId() {
		return referenceId;
	}

	/** @return nature of the source reference */
	public SourceNature getSourceNature() {
		return sourceNature;
	}

	/** @return the record's {@code sourceDigest}, 64 lowercase hexadecimal digits */
	public String getSourceDataSha256() {
		return sourceDataSha256;
	}

	/** @return the record's {@code dataDigest}, 64 lowercase hexadecimal digits */
	public String getReferenceDataSha256() {
		return referenceDataSha256;
	}

	/** @return digest of the source file, 64 lowercase hexadecimal digits */
	public String getSourceFileSha256() {
		return sourceFileSha256;
	}

	/** @return decoded base name of the source file (provenance, never identity) */
	public String getSourceFileName() {
		return sourceFileName;
	}

	/** @return decoded entity handle (provenance, never identity) */
	public String getSourceEntityHandle() {
		return sourceEntityHandle;
	}

	/** @return decoded entity layer (provenance, never identity) */
	public String getSourceEntityLayer() {
		return sourceEntityLayer;
	}

	/** @return a copy of the six coefficients {@code a b c d e f} of the transformation */
	public double[] getTransform() {
		return transform.clone();
	}

	/**
	 * @return SHA-256 of the created definition ({@code bspline-2d.md} section 12.3), 64
	 *         lowercase hexadecimal digits, recorded at creation
	 */
	public String getDefinitionDigest() {
		return definitionDigest;
	}

	/** @return parameters and measures of an approximation, or null for an exact conversion */
	public Approximation getApproximation() {
		return approximation;
	}
}
