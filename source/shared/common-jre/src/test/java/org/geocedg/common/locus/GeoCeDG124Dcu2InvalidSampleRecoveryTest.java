/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.locus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.function.DoublePredicate;
import java.util.function.DoubleUnaryOperator;

import org.geocedg.common.kernel.algos.AlgoLocusIntersectionV2;
import org.geocedg.common.kernel.geos.GeoLocusIntersectionResult;
import org.geocedg.common.kernel.geos.GeoLocusV2;
import org.geocedg.common.kernel.locus.ExplicitNumericDomainProvider2D;
import org.geocedg.common.kernel.locus.LocusBoundary2D;
import org.geocedg.common.kernel.locus.LocusBoundarySource2D;
import org.geocedg.common.kernel.locus.LocusBranch2D;
import org.geocedg.common.kernel.locus.LocusCoverageCause2D;
import org.geocedg.common.kernel.locus.LocusDriverDomainProvider2D;
import org.geocedg.common.kernel.locus.LocusEvaluationSession2D;
import org.geocedg.common.kernel.locus.LocusEvidenceNature2D;
import org.geocedg.common.kernel.locus.LocusExistenceStructure2D;
import org.geocedg.common.kernel.locus.LocusExistenceStructure2D.ContinuousComponent;
import org.geocedg.common.kernel.locus.LocusExistenceStructure2D.Coverage;
import org.geocedg.common.kernel.locus.LocusExistenceStructure2D.CoverageState;
import org.geocedg.common.kernel.locus.LocusExistenceStructure2D.DomainTopology;
import org.geocedg.common.kernel.locus.LocusExistenceStructure2D.Maximality;
import org.geocedg.common.kernel.locus.LocusInterval2D;
import org.geocedg.common.kernel.locus.LocusLineage2D;
import org.geocedg.common.kernel.locus.LocusPoint2D;
import org.geocedg.common.kernel.locus.LocusQuality2D;
import org.geocedg.common.kernel.locus.LocusSemanticMetadata2D.BranchProperty;
import org.geocedg.common.kernel.locus.LocusSemanticMetadata2D.Orientation;
import org.geocedg.common.kernel.locus.LocusV2Factory;
import org.geocedg.common.kernel.locus.LocusV2Mode;
import org.geocedg.common.kernel.locus.intersection.EvaluatorOnlyIntersectionCapability2D;
import org.geocedg.common.kernel.locus.intersection.IntersectionCapabilityContext2D;
import org.geocedg.common.kernel.locus.intersection.IntersectionDiagnostic2D;
import org.geocedg.common.kernel.locus.intersection.IntersectionSemanticMetadata2D;
import org.geocedg.common.kernel.locus.intersection.IntersectionSemanticMetadata2D.DiagnosticCode;
import org.geocedg.common.kernel.locus.intersection.IntersectionSemanticMetadata2D.GeometryKind;
import org.geocedg.common.kernel.locus.intersection.LocusIntersectionInstrumentation2D;
import org.geocedg.common.kernel.locus.intersection.LocusIntersectionPolicy2D;
import org.geocedg.common.kernel.locus.intersection.LocusIntersectionQuery2D;
import org.geocedg.common.kernel.locus.intersection.LocusIntersectionResult2D;
import org.geocedg.common.kernel.locus.intersection.LocusIntersectionSolution2D;
import org.geocedg.common.kernel.locus.intersection.LocusIntersectionTargets2D;
import org.geocedg.common.kernel.locus.intersection.LocusIntersectionWorkBudget2D;
import org.geocedg.common.kernel.locus.intersection.LocusIntersectionWorkLimitException;
import org.geocedg.common.kernel.spatial.identity.ConstructionGeoRedefineProvider;
import org.geocedg.common.kernel.spatial.identity.EditAuthorityMode;
import org.geocedg.common.kernel.spatial.identity.GeoIdentityRecord;
import org.geocedg.common.kernel.spatial.identity.ProjectionBindingRole;
import org.geocedg.common.kernel.spatial.identity.SpatialIdentityRegistry;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.geos.GeoNumeric;
import org.junit.jupiter.api.Test;

/**
 * GeoCeDG 1.2.4, D-CU2, correction B-1 (author resolution of 2026-12-02): a sample whose locus
 * evaluation failed only computationally inside a certified component no longer acts as a
 * barrier of the isolation; it is replaced, when possible, by a valid sample of the same open
 * interval. Hand-built loci whose evaluator throws inside a small window reproduce the
 * mechanism of D-CU2 (Gate B dossier section 4) and the discriminating cases of the resolution:
 * a recoverable sample, a sign change recovered, a sign change without an admissible root, a
 * jump between components, an uncertified component, a tangency, an exhausted budget, the
 * included and excluded ends, the interior seam with its periodic canonicalization, no
 * duplicates and two roots next to one failed sample. Both isolation capabilities are reached:
 * the extended-target one through the public intersection of an implicit curve, the
 * evaluator-only one through the fallback intersection of a line.
 */
class GeoCeDG124Dcu2InvalidSampleRecoveryTest extends R4ContinuationTestBase {

	private static final String HAND = "dcu2.main";
	private static final LocusInterval2D TURN = new LocusInterval2D(-Math.PI, Math.PI, true,
			false);
	private static final LocusInterval2D SPAN = new LocusInterval2D(0, 4, true, true);
	/** Half width of the computational window around the grid sample at u = 2. */
	private static final double WINDOW = 1E-6;
	private int targets;

	private static LocusBoundary2D boundary(LocusBoundary2D.Kind kind, String side,
			boolean included) {
		return new LocusBoundary2D(kind, new LocusBoundarySource2D("dcu2", "JUMP", side),
				included, LocusEvidenceNature2D.EXACT);
	}

	private static Coverage exists(LocusInterval2D interval) {
		return new Coverage(interval, CoverageState.CERTIFIED_EXISTS,
				LocusCoverageCause2D.PREDICATES_CERTIFIED_TRUE, LocusEvidenceNature2D.EXACT,
				"fixture-exists");
	}

	private static DoublePredicate window(double center, double halfWidth) {
		return parameter -> Math.abs(parameter - center) <= halfWidth;
	}

	private GeoLocusV2 analytic(String identity, LocusDriverDomainProvider2D provider,
			LocusExistenceStructure2D structure, DoublePredicate failing,
			DoubleUnaryOperator x, DoubleUnaryOperator y) {
		LocusBranch2D branch = new LocusBranch2D(HAND, structure.getCanonicalDomain(),
				structure, Orientation.INCREASING, "dcu2/v1", LocusLineage2D.unchanged(),
				provider.isPeriodic() ? EnumSet.of(BranchProperty.FINITE, BranchProperty.PERIODIC)
						: EnumSet.of(BranchProperty.FINITE),
				LocusQuality2D.analyticDoubleSemantic());
		GeoLocusV2 locus = LocusV2Factory.createAnalytic(LocusV2Mode.V2, getConstruction(),
				identity, new GeoNumeric(getConstruction(), 0), provider, List.of(branch),
				(source, current, parameter, session) -> {
					if (failing.test(parameter)) {
						// A computational failure of the evaluator where existence is certified.
						throw new IllegalStateException("dependent point undefined");
					}
					return new LocusPoint2D(x.applyAsDouble(parameter), y.applyAsDouble(parameter));
				}, identity + "/v1");
		getConstruction().addToConstructionList(locus.getParentAlgorithm(), true);
		locus.setLabel("H" + getConstruction().getGeoSetConstructionOrder().size());
		SpatialIdentityRegistry registry = getConstruction().getSpatialIdentityRegistry();
		registry.registerParticipation(locus, new GeoIdentityRecord(
				registry.allocatePersistentGeoId(), "dcu2.test", "LOCUS", "cedg.dcu2.test", 1,
				EditAuthorityMode.PROJECTION_DEFINED, ProjectionBindingRole.DEFINING,
				ConstructionGeoRedefineProvider.STABLE_OUTPUT_ROLE, 1, 0, 0));
		return locus;
	}

	/** The segment u -> (x(u), y(u)) on [0, 4], one component with the given nature. */
	private GeoLocusV2 segment(String identity, LocusEvidenceNature2D nature,
			DoublePredicate failing, DoubleUnaryOperator x, DoubleUnaryOperator y) {
		LocusExistenceStructure2D structure = new LocusExistenceStructure2D(HAND, SPAN,
				DomainTopology.BOUNDED, 0, List.of(exists(SPAN)),
				List.of(ContinuousComponent.interval(SPAN,
						new LocusBoundary2D(LocusBoundary2D.Kind.DOMAIN_END,
								LocusBoundarySource2D.declaredLower(), true,
								LocusEvidenceNature2D.EXACT),
						new LocusBoundary2D(LocusBoundary2D.Kind.DOMAIN_END,
								LocusBoundarySource2D.declaredUpper(), true,
								LocusEvidenceNature2D.EXACT),
						Maximality.ESTABLISHED, nature, "segment/0")),
				Collections.emptyList(), LocusExistenceStructure2D.Completeness.COMPLETE,
				"fixture-hybrid/v1");
		return analytic(identity, new ExplicitNumericDomainProvider2D("dcu2/u/" + identity,
				SPAN, Orientation.INCREASING, false, 1E-14), structure, failing, x, y);
	}

	/**
	 * A full-length open arc of the periodic domain [-pi, pi) with the included start and the
	 * excluded end at canonical 0, traced as x = lifted coordinate: the canonical seam -pi is
	 * interior (lifted pi), like the component of e_2.
	 */
	private GeoLocusV2 openArc(String identity, DoublePredicate failing) {
		ContinuousComponent arc = ContinuousComponent.arc(TURN, 0, 0, true,
				boundary(LocusBoundary2D.Kind.STRUCTURAL_EVENT, "start", true),
				boundary(LocusBoundary2D.Kind.STRUCTURAL_EVENT, "end", false),
				Maximality.ESTABLISHED, LocusEvidenceNature2D.EXACT, "open/0");
		LocusExistenceStructure2D structure = new LocusExistenceStructure2D(HAND, TURN,
				DomainTopology.PERIODIC, 0, List.of(exists(TURN)), List.of(arc),
				Collections.emptyList(), LocusExistenceStructure2D.Completeness.COMPLETE,
				"fixture-hybrid/v1");
		return analytic(identity, new ExplicitNumericDomainProvider2D("dcu2/arc/" + identity,
				TURN, Orientation.INCREASING, true, 1E-14), structure, failing,
				p -> p >= 0 ? p : p + 2 * Math.PI, p -> 0);
	}

	/**
	 * Public intersection with an implicit curve: the extended-target capability. The
	 * expression in one variable is multiplied by a factor without real zeros, so that the
	 * implicit curve has two variables and the same zero set.
	 */
	private LocusIntersectionResult2D implicit(GeoLocusV2 locus, String expression) {
		String label = "I" + (++targets);
		String factor = expression.contains("y") ? "x^2+1" : "y^2+1";
		add(label + "=ImplicitCurve((" + expression + ")*(" + factor + "))");
		GeoLocusIntersectionResult result = add("R" + targets + "=Intersect("
				+ locus.getLabelSimple() + "," + label + ")");
		return result.getIntersectionResult();
	}

	/** Fallback intersection with a line: the evaluator-only capability. */
	private LocusIntersectionResult2D line(GeoLocusV2 locus, String equation) {
		GeoElement target = add("t" + (++targets) + ":" + equation);
		return new AlgoLocusIntersectionV2(getConstruction(), locus, target, "dcu2/pair",
				"dcu2/lineage", "dcu2/target", "dcu2/topology").getResult()
				.getIntersectionResult();
	}

	private static List<Double> parameters(LocusIntersectionResult2D result) {
		return result.getFiniteSolutions().stream()
				.map(solution -> solution.getRevisionEvidence().getSemanticParameter())
				.sorted(Comparator.naturalOrder()).toList();
	}

	private static boolean has(LocusIntersectionResult2D result, DiagnosticCode code) {
		for (IntersectionDiagnostic2D diagnostic : result.getDiagnostics()) {
			if (diagnostic.getCode() == code) {
				return true;
			}
		}
		return false;
	}

	private static void assertNotComplete(LocusIntersectionResult2D result) {
		assertNotEquals(IntersectionSemanticMetadata2D.Completeness.COMPLETE,
				result.getCompletenessEvidence().getCompleteness());
		assertNotEquals(GeometryKind.EMPTY, result.getGeometryKind(),
				"an incomplete search never reports an empty intersection");
	}

	private static void assertRootsAt(LocusIntersectionResult2D result, double... expected) {
		List<Double> found = parameters(result);
		assertEquals(expected.length, found.size(), () -> found + " " + result.getDiagnostics());
		for (int i = 0; i < expected.length; i++) {
			assertEquals(expected[i], found.get(i), 1E-9, found.toString());
		}
	}

	@Test
	void recoverableSampleNoLongerHidesTheRootOfItsGridCell() {
		DoublePredicate never = parameter -> false;
		for (boolean extended : new boolean[] {true, false}) {
			GeoLocusV2 failing = segment("recover-" + extended, LocusEvidenceNature2D.EXACT,
					window(2, WINDOW), u -> u, u -> 0);
			GeoLocusV2 control = segment("control-" + extended, LocusEvidenceNature2D.EXACT,
					never, u -> u, u -> 0);
			LocusIntersectionResult2D recovered = extended ? implicit(failing, "x-2.001")
					: line(failing, "x=2.001");
			LocusIntersectionResult2D reference = extended ? implicit(control, "x-2.001")
					: line(control, "x=2.001");
			assertRootsAt(recovered, 2.001);
			assertRootsAt(reference, 2.001);
			assertTrue(has(recovered, DiagnosticCode.INVALID_SAMPLE_RECOVERED),
					recovered.getDiagnostics().toString());
			assertFalse(has(reference, DiagnosticCode.INVALID_SAMPLE_RECOVERED));
			assertNotComplete(recovered);
		}
	}

	@Test
	void signChangeAcrossTheUnevaluableWindowIsNotARoot() {
		for (boolean extended : new boolean[] {true, false}) {
			GeoLocusV2 failing = segment("inside-" + extended, LocusEvidenceNature2D.EXACT,
					window(2, WINDOW), u -> u, u -> 0);
			// The root u = 2 lies inside the window where no point can be evaluated: the sign
			// change seen across it justifies a new attempt, never a root.
			LocusIntersectionResult2D result = extended ? implicit(failing, "x-2")
					: line(failing, "x=2");
			assertEquals(List.of(), parameters(result), result.getDiagnostics().toString());
			assertNotComplete(result);
		}
	}

	@Test
	void anUncertifiedComponentKeepsItsFailedSampleAsABarrier() {
		GeoLocusV2 failing = segment("uncertified", LocusEvidenceNature2D.EXPLORATORY,
				window(2, WINDOW), u -> u, u -> 0);
		LocusIntersectionResult2D result = implicit(failing, "x-2.001");
		assertFalse(has(result, DiagnosticCode.INVALID_SAMPLE_RECOVERED),
				result.getDiagnostics().toString());
		assertNotComplete(result);
	}

	@Test
	void aJumpBetweenTwoComponentsIsNeverBridged() {
		LocusInterval2D left = new LocusInterval2D(0, 2, true, false);
		LocusInterval2D right = new LocusInterval2D(2, 4, true, true);
		LocusExistenceStructure2D structure = new LocusExistenceStructure2D(HAND, SPAN,
				DomainTopology.BOUNDED, 0, List.of(exists(SPAN)), List.of(
						ContinuousComponent.interval(left, new LocusBoundary2D(
								LocusBoundary2D.Kind.DOMAIN_END,
								LocusBoundarySource2D.declaredLower(), true,
								LocusEvidenceNature2D.EXACT),
								boundary(LocusBoundary2D.Kind.STRUCTURAL_EVENT, "jump-left",
										false),
								Maximality.ESTABLISHED, LocusEvidenceNature2D.EXACT, "left/0"),
						ContinuousComponent.interval(right,
								boundary(LocusBoundary2D.Kind.STRUCTURAL_EVENT, "jump-right",
										true),
								new LocusBoundary2D(LocusBoundary2D.Kind.DOMAIN_END,
										LocusBoundarySource2D.declaredUpper(), true,
										LocusEvidenceNature2D.EXACT),
								Maximality.ESTABLISHED, LocusEvidenceNature2D.EXACT, "right/0")),
				Collections.emptyList(), LocusExistenceStructure2D.Completeness.COMPLETE,
				"fixture-hybrid/v1");
		// x = u on [0, 2) and x = u + 1 on [2, 4]: the line x = 2.5 meets neither piece, and a
		// failure next to the jump must not make the gap look like a sign change.
		GeoLocusV2 jump = analytic("jump", new ExplicitNumericDomainProvider2D("dcu2/u/jump",
				SPAN, Orientation.INCREASING, false, 1E-14), structure,
				window(1.99, 1E-3), u -> u < 2 ? u : u + 1, u -> 0);
		for (LocusIntersectionResult2D result : List.of(implicit(jump, "x-2.5"),
				line(jump, "x=2.5"))) {
			assertEquals(List.of(), parameters(result), result.getDiagnostics().toString());
			assertNotComplete(result);
		}
	}

	@Test
	void tangencyAwayFromTheWindowIsFoundAsBefore() {
		GeoLocusV2 failing = segment("tangent", LocusEvidenceNature2D.EXACT, window(2, WINDOW),
				u -> u, u -> (u - 3) * (u - 3));
		LocusIntersectionResult2D result = implicit(failing, "y");
		assertRootsAt(result, 3);
		LocusIntersectionSolution2D tangent = result.getFiniteSolutions().get(0);
		assertEquals(IntersectionSemanticMetadata2D.ContactClass.TANGENT_ESTABLISHED,
				tangent.getClassification().getContactClass());
	}

	@Test
	void twoRootsNextToOneFailedSampleAreBothRecoveredAndDistinct() {
		DoubleUnaryOperator parabola = u -> (u - 1.995) * (u - 2.005);
		// Without B-1 the two sign changes around the failed sample at u = 2 were never
		// examined: both grid neighbours of the sample are positive.
		GeoLocusV2 failing = segment("two-extended", LocusEvidenceNature2D.EXACT,
				window(2, WINDOW), u -> u, parabola);
		LocusIntersectionResult2D extended = implicit(failing, "y");
		assertRootsAt(extended, 1.995, 2.005);
		assertTrue(has(extended, DiagnosticCode.INVALID_SAMPLE_RECOVERED));
		assertNotComplete(extended);
		// The evaluator-only capability merges candidates whose isolating intervals overlap or
		// touch (its existing deduplication), so two roots in adjacent grid cells give one
		// candidate with or without a failed sample between them. B-1 neither adds nor removes
		// a root there: the recovered result equals the result without the failure, and the
		// coverage stays not established (finding recorded with the D-CU2 validation).
		LocusIntersectionResult2D fallback = line(segment("two-fallback",
				LocusEvidenceNature2D.EXACT, window(2, WINDOW), u -> u, parabola), "y=0");
		LocusIntersectionResult2D control = line(segment("two-control",
				LocusEvidenceNature2D.EXACT, parameter -> false, u -> u, parabola), "y=0");
		List<Double> expected = parameters(control);
		assertFalse(expected.isEmpty());
		assertRootsAt(fallback, expected.stream().mapToDouble(Double::doubleValue).toArray());
		assertTrue(has(fallback, DiagnosticCode.INVALID_SAMPLE_RECOVERED));
		assertNotComplete(fallback);
		assertNotComplete(control);
	}

	@Test
	void interiorSeamRootIsRecoveredOnceAndTheIncludedStartIsNotRepeated() {
		// The window just below the canonical +pi, inside the certified arc, as the C-12
		// window of e_2; its grid neighbour of the middle falls in it.
		DoublePredicate seamWindow = p -> p >= Math.PI - 1E-12 && p < Math.PI;
		GeoLocusV2 arc = openArc("seam", seamWindow);
		LocusIntersectionResult2D seam = implicit(arc, "x-" + Math.PI);
		List<LocusIntersectionSolution2D> roots = seam.getFiniteSolutions();
		assertEquals(1, roots.size(), seam.getDiagnostics().toString());
		assertEquals(Math.PI, roots.get(0).getEvaluatedPoint().getX(), 1E-12);
		assertTrue(has(seam, DiagnosticCode.INVALID_SAMPLE_RECOVERED),
				seam.getDiagnostics().toString());
		assertNotComplete(seam);
		// The included start (x = 0) is one root, never repeated at the excluded end.
		LocusIntersectionResult2D start = implicit(openArc("start", seamWindow), "x");
		assertEquals(1, start.getFiniteSolutions().size(), start.getDiagnostics().toString());
		assertEquals(0, start.getFiniteSolutions().get(0).getEvaluatedPoint().getX(), 1E-12);
	}

	@Test
	void recoveryProbesStayInsideTheOpenIntervalAndOnTheOwnSide() {
		GeoLocusV2 arc = openArc("probes", p -> false);
		LocusInterval2D extent = arc.getSemanticDefinition().getBranch(HAND)
				.getCertifiedContinuousValidComponents().get(0);
		LocusIntersectionPolicy2D policy = LocusIntersectionPolicy2D.initial(
				arc.getSemanticDefinition().getProvider().getProviderId(),
				arc.getSemanticDefinition().getProvider().getParameterDescriptor());
		GeoElement target = add("t" + (++targets) + ":x=1");
		LocusIntersectionQuery2D query = new LocusIntersectionQuery2D("p", "l", "s",
				arc.getSemanticRevision(), "t", 0, "c", policy);
		try (LocusEvaluationSession2D session = LocusEvaluationSession2D.reference()) {
			IntersectionCapabilityContext2D context = new IntersectionCapabilityContext2D(query,
					arc.getSemanticDefinition(), LocusIntersectionTargets2D.capture(target, "t", 0),
					session, new LocusIntersectionInstrumentation2D(policy.getWorkBudget()));
			double end = extent.getUpper();
			double failed = Math.nextDown(Math.nextDown(end));
			List<Double> probes = context.recoveryProbes(HAND, extent, failed, end - 1E-9, end);
			assertFalse(probes.isEmpty());
			assertTrue(probes.size() <= IntersectionCapabilityContext2D.RECOVERY_PROBES_MAX);
			for (double probe : probes) {
				assertTrue(probe > end - 1E-9 && probe < end, Double.toString(probe));
			}
			assertEquals(probes, context.recoveryProbes(HAND, extent, failed, end - 1E-9, end),
					"deterministic");
			// The probes of a sample in the middle of the arc follow the doubling order.
			List<Double> middle = context.recoveryProbes(HAND, extent, 2.0, 1.0, 3.0);
			assertEquals(2.0 + Math.ulp(2.0), middle.get(0));
			assertEquals(2.0 - Math.ulp(2.0), middle.get(1));
			assertEquals(2.0 + 2 * Math.ulp(2.0), middle.get(2));
		}
	}

	@Test
	void anExhaustedBudgetDuringRecoveryIsTypedAndClaimsNothing() {
		GeoLocusV2 failing = segment("budget", LocusEvidenceNature2D.EXACT, window(2, 1E-3),
				u -> u, u -> 0);
		GeoLocusV2 control = segment("budget-control", LocusEvidenceNature2D.EXACT,
				parameter -> false, u -> u, u -> 0);
		for (GeoLocusV2 locus : List.of(control, failing)) {
			LocusIntersectionPolicy2D policy = LocusIntersectionPolicy2D.initial(
					locus.getSemanticDefinition().getProvider().getProviderId(),
					locus.getSemanticDefinition().getProvider().getParameterDescriptor());
			// The grid has 257 samples; the line x = 10 has no root, so no refinement runs.
			LocusIntersectionWorkBudget2D budget = new LocusIntersectionWorkBudget2D(270,
					LocusIntersectionWorkBudget2D.DEFAULT_MAXIMUM_DERIVATIVE_EVALUATIONS,
					LocusIntersectionWorkBudget2D.DEFAULT_MAXIMUM_TARGET_EVALUATIONS,
					LocusIntersectionWorkBudget2D.DEFAULT_MAXIMUM_CANDIDATE_INTERVALS,
					LocusIntersectionWorkBudget2D.DEFAULT_MAXIMUM_ISOLATION_SUBDIVISIONS,
					LocusIntersectionWorkBudget2D.DEFAULT_MAXIMUM_ISOLATION_DEPTH,
					LocusIntersectionWorkBudget2D.DEFAULT_MAXIMUM_REFINEMENT_ITERATIONS,
					LocusIntersectionWorkBudget2D.DEFAULT_MAXIMUM_RESIDUAL_VERIFICATIONS,
					LocusIntersectionWorkBudget2D.DEFAULT_MAXIMUM_CANDIDATES,
					LocusIntersectionWorkBudget2D.DEFAULT_MAXIMUM_CONTINUATION_COMPARISONS,
					LocusIntersectionWorkBudget2D.DEFAULT_MAXIMUM_PUBLISHED_SOLUTIONS,
					LocusIntersectionWorkBudget2D.DEFAULT_MAXIMUM_RETAINED_INDEX_ENTRIES,
					LocusIntersectionWorkBudget2D.DEFAULT_MAXIMUM_RETAINED_TOPOLOGY_EPOCHS);
			GeoElement target = add("t" + (++targets) + ":x=10");
			LocusIntersectionQuery2D query = new LocusIntersectionQuery2D("p", "l", "s",
					locus.getSemanticRevision(), "t", 0, "c", policy);
			try (LocusEvaluationSession2D session = LocusEvaluationSession2D.reference()) {
				IntersectionCapabilityContext2D context = new IntersectionCapabilityContext2D(
						query, locus.getSemanticDefinition(),
						LocusIntersectionTargets2D.capture(target, "t", 0), session,
						new LocusIntersectionInstrumentation2D(budget));
				EvaluatorOnlyIntersectionCapability2D capability =
						new EvaluatorOnlyIntersectionCapability2D();
				if (locus == control) {
					assertEquals(List.of(), capability.isolate(context).getCandidates(),
							"the control fits the budget");
				} else {
					// The recovery probes are charged like any sample: the budget ends the
					// query deterministically, and the solver publishes WORK_LIMIT_REACHED.
					assertThrows(LocusIntersectionWorkLimitException.class,
							() -> capability.isolate(context));
				}
			}
		}
	}
}
