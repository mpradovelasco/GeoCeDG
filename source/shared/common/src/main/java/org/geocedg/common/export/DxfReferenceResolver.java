/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.geocedg.common.importer.dxf.DxfReferenceExportPreference;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance;
import org.geocedg.common.kernel.bspline.BSplineProvenanceApplicability;
import org.geocedg.common.kernel.bspline.BSplineProvenanceBlock;
import org.geocedg.common.kernel.bspline.BSplineProvenanceInspection;
import org.geogebra.common.kernel.Construction;
import org.geogebra.common.kernel.geos.GeoElement;

/**
 * Resolver of {@code cedg-reference-export/v1} section 6: the state and default inclusion of
 * every stored reference, computed at each export from the current {@code Construction} and
 * the store snapshot. A reference and a construction are associated only by the explicit
 * {@code referenceId} of the passive provenance block (section 6.1); the recorded
 * {@code referenceDataSha256} is only a consistency check on an association that identifier
 * already established, and applicability decides whether the construction is current
 * (section 6.3). Coordinates, labels, handles, indices, proximity and order never associate
 * anything. The reading is informative: it decides only the inclusion of a reference and never
 * the export of a construction, adds no dependency and stores no state.
 */
public final class DxfReferenceResolver {

	/** Resolved states of section 6.4, in the order in which they are decided. */
	public enum State {
		/** The user included or excluded the reference, in the operation or by preference. */
		USER_CHOICE,
		/** A defined construction with an applicable exact-conversion block represents it. */
		REPRESENTED_EXACT,
		/** A defined construction with an applicable approximation block represents it. */
		REPRESENTED_APPROXIMATION,
		/** Related constructions exist, none represents it, one changed its definition. */
		RELATED_CONSTRUCTION_MODIFIED,
		/** A construction names it with a block that is not interpretable or not consistent. */
		ASSOCIATION_UNRESOLVED,
		/** None of the above. */
		NO_CEDG_REPRESENTATION;

		/** @return whether the reference is included by default with the option on (7.1) */
		public boolean isIncludedByDefault() {
			return this != REPRESENTED_EXACT && this != REPRESENTED_APPROXIMATION;
		}

		/** @return whether a construction validly represents the reference */
		public boolean isRepresented() {
			return this == REPRESENTED_EXACT || this == REPRESENTED_APPROXIMATION;
		}
	}

	/** Who decided the inclusion of one reference in this operation. */
	public enum Selection {
		/** The default of section 7.1 for the underlying state. */
		DEFAULT,
		/** Included by the user in this operation. */
		USER_INCLUDED,
		/** Excluded by the user in this operation. */
		USER_EXCLUDED,
		/** Included by the persistent preference {@code INCLUDE}. */
		PREFERENCE_INCLUDED,
		/** Excluded by the persistent preference {@code EXCLUDE}. */
		PREFERENCE_EXCLUDED;

		/** @return whether this selection includes the reference */
		public boolean isInclusion() {
			return this == USER_INCLUDED || this == PREFERENCE_INCLUDED;
		}
	}

	/**
	 * Immutable observation of one native {@code BSpline} output that carries a provenance
	 * block: the attributes the resolver may read (section 6.2 item 1) and the identity of the
	 * construction for reports only. Two observations are equal when every read attribute and
	 * the reported identity are equal; the staleness check of the export compares them.
	 */
	public static final class ConstructionProvenance {
		private final String sourceId;
		private final String label;
		private final boolean defined;
		private final BSplineProvenanceBlock.Status status;
		private final String namedReferenceId;
		private final BSplineApproximationProvenance.Operation operation;
		private final String referenceDataSha256;
		private final BSplineProvenanceApplicability applicability;

		private ConstructionProvenance(String sourceId, String label, boolean defined,
				BSplineProvenanceBlock block, BSplineProvenanceApplicability applicability) {
			this.sourceId = Objects.requireNonNull(sourceId, "sourceId");
			this.label = label;
			this.defined = defined;
			this.status = block.getStatus();
			this.namedReferenceId = block.getNamedReferenceId();
			BSplineApproximationProvenance provenance = block.getProvenance();
			this.operation = provenance == null ? null : provenance.getOperation();
			this.referenceDataSha256 = provenance == null ? null
					: provenance.getReferenceDataSha256();
			this.applicability = applicability;
		}

		/**
		 * @param sourceId export source identifier of the construction (reports only)
		 * @param label construction label (reports only), or null
		 * @param defined whether the construction and its current revision are defined
		 * @param block parsed provenance block; must be present
		 * @param applicability applicability of the block at the current revision
		 * @return observation
		 */
		public static ConstructionProvenance of(String sourceId, String label, boolean defined,
				BSplineProvenanceBlock block, BSplineProvenanceApplicability applicability) {
			if (block == null || !block.isPresent()) {
				throw new IllegalArgumentException("A provenance block is required");
			}
			return new ConstructionProvenance(sourceId, label, defined, block, applicability);
		}

		/** @return export source identifier of the construction (reports only) */
		public String getSourceId() {
			return sourceId;
		}

		/** @return construction label (reports only), or null */
		public String getLabel() {
			return label;
		}

		/** @return whether the construction and its current revision are defined */
		public boolean isDefined() {
			return defined;
		}

		/** @return whether the block satisfies its grammar */
		public boolean isInterpretable() {
			return status == BSplineProvenanceBlock.Status.INTERPRETABLE;
		}

		/** @return reference named by the block, or null when it names none */
		public String getNamedReferenceId() {
			return namedReferenceId;
		}

		/** @return recorded operation, or null when the block is not interpretable */
		public BSplineApproximationProvenance.Operation getOperation() {
			return operation;
		}

		/** @return recorded reference data digest, or null when not interpretable */
		public String getReferenceDataSha256() {
			return referenceDataSha256;
		}

		/** @return applicability at the current revision */
		public BSplineProvenanceApplicability getApplicability() {
			return applicability;
		}

		@Override
		public boolean equals(Object other) {
			if (this == other) {
				return true;
			}
			if (!(other instanceof ConstructionProvenance)) {
				return false;
			}
			ConstructionProvenance that = (ConstructionProvenance) other;
			return defined == that.defined && sourceId.equals(that.sourceId)
					&& Objects.equals(label, that.label) && status == that.status
					&& Objects.equals(namedReferenceId, that.namedReferenceId)
					&& operation == that.operation
					&& Objects.equals(referenceDataSha256, that.referenceDataSha256)
					&& applicability == that.applicability;
		}

		@Override
		public int hashCode() {
			return Objects.hash(sourceId, label, defined, status, namedReferenceId, operation,
					referenceDataSha256, applicability);
		}

		@Override
		public String toString() {
			return "ConstructionProvenance[" + sourceId + " names " + namedReferenceId + " "
					+ status + " " + operation + " " + applicability
					+ (defined ? "" : " undefined") + "]";
		}
	}

	/** Resolution of one stored reference (sections 6.4 and 7.1). */
	public static final class Resolution {
		private final DxfStoredReference reference;
		private final State underlyingState;
		private final Selection selection;
		private final boolean included;
		private final List<ConstructionProvenance> representing;
		private final List<ConstructionProvenance> related;
		private final List<ConstructionProvenance> unresolved;
		private final List<DxfReferenceExportDiagnostic.Code> diagnostics;
		private final List<String> sameDataReferenceIds;

		private Resolution(DxfStoredReference reference, State underlyingState,
				Selection selection, boolean included, List<ConstructionProvenance> representing,
				List<ConstructionProvenance> related, List<ConstructionProvenance> unresolved,
				List<DxfReferenceExportDiagnostic.Code> diagnostics,
				List<String> sameDataReferenceIds) {
			this.reference = reference;
			this.underlyingState = underlyingState;
			this.selection = selection;
			this.included = included;
			this.representing = Collections.unmodifiableList(representing);
			this.related = Collections.unmodifiableList(related);
			this.unresolved = Collections.unmodifiableList(unresolved);
			this.diagnostics = Collections.unmodifiableList(diagnostics);
			this.sameDataReferenceIds = Collections.unmodifiableList(sameDataReferenceIds);
		}

		/** @return the stored reference */
		public DxfStoredReference getReference() {
			return reference;
		}

		/** @return {@link State#USER_CHOICE} when the user decided, else the underlying state */
		public State getState() {
			return selection == Selection.DEFAULT ? underlyingState : State.USER_CHOICE;
		}

		/** @return the state below the user choice, always reported (section 6.4) */
		public State getUnderlyingState() {
			return underlyingState;
		}

		/** @return who decided the inclusion */
		public Selection getSelection() {
			return selection;
		}

		/** @return whether the reference is included in this operation */
		public boolean isIncluded() {
			return included;
		}

		/** @return defined constructions that validly represent the reference */
		public List<ConstructionProvenance> getRepresenting() {
			return representing;
		}

		/** @return related constructions whose definition changed (state 4) */
		public List<ConstructionProvenance> getRelatedModified() {
			return related;
		}

		/** @return constructions naming the reference without a resolvable association */
		public List<ConstructionProvenance> getUnresolved() {
			return unresolved;
		}

		/** @return diagnostic codes of the reference, in a fixed order */
		public List<DxfReferenceExportDiagnostic.Code> getDiagnostics() {
			return diagnostics;
		}

		/** @return other references of the store with identical data (informative, RX-D15) */
		public List<String> getSameDataReferenceIds() {
			return sameDataReferenceIds;
		}
	}

	/** Complete resolution of one store snapshot against one construction observation. */
	public static final class Result {
		private final List<Resolution> resolutions;
		private final List<ConstructionProvenance> orphans;

		private Result(List<Resolution> resolutions, List<ConstructionProvenance> orphans) {
			this.resolutions = Collections.unmodifiableList(resolutions);
			this.orphans = Collections.unmodifiableList(orphans);
		}

		/** @return one resolution per stored reference, in store list order */
		public List<Resolution> getResolutions() {
			return resolutions;
		}

		/**
		 * @return constructions whose block names a reference absent from the store
		 *         ({@code ORPHAN_REFERENCE_PROVENANCE}); they affect no reference
		 */
		public List<ConstructionProvenance> getOrphans() {
			return orphans;
		}
	}

	private DxfReferenceResolver() {
	}

	/**
	 * Reads, without changing anything, the provenance blocks of the native {@code BSpline}
	 * outputs of a construction, in construction order. Elements without a block are not
	 * observed.
	 *
	 * @param construction current construction
	 * @return immutable observations
	 */
	public static List<ConstructionProvenance> observe(Construction construction) {
		List<ConstructionProvenance> observations = new ArrayList<>();
		if (construction == null) {
			return Collections.unmodifiableList(observations);
		}
		for (GeoElement geo : construction.getGeoSetConstructionOrder()) {
			BSplineProvenanceInspection inspection = BSplineProvenanceInspection.ofElement(geo);
			if (inspection == null || !inspection.hasBlock()) {
				continue;
			}
			boolean defined = geo.isDefined() && inspection.isRevisionDefined();
			observations.add(ConstructionProvenance.of(
					SemanticCurveExportAdapter2D.requestSourceId(geo,
							geo.getConstructionIndex()),
					geo.getLabelSimple(), defined, inspection.getBlock(),
					inspection.getApplicability()));
		}
		return Collections.unmodifiableList(observations);
	}

	/**
	 * Resolves every stored reference (sections 6.3 to 6.5 and 7.1).
	 *
	 * @param snapshot store snapshot
	 * @param observations provenance observations of the current construction
	 * @param operationChoices inclusions chosen by the user for this operation only
	 * @return resolution of every reference and the orphan constructions
	 */
	public static Result resolve(DxfReferenceStoreSnapshot snapshot,
			List<ConstructionProvenance> observations,
			Map<DxfReferenceId, Boolean> operationChoices) {
		Objects.requireNonNull(snapshot, "snapshot");
		Objects.requireNonNull(observations, "observations");
		Map<DxfReferenceId, Boolean> choices = operationChoices == null
				? Collections.emptyMap() : operationChoices;
		Map<String, List<String>> byDataDigest = new LinkedHashMap<>();
		for (DxfStoredReference stored : snapshot.references()) {
			byDataDigest.computeIfAbsent(stored.reference().dataDigest(),
					key -> new ArrayList<>()).add(stored.id().hex());
		}
		List<Resolution> resolutions = new ArrayList<>();
		for (DxfStoredReference stored : snapshot.references()) {
			resolutions.add(resolveOne(stored, observations, choices.get(stored.id()),
					byDataDigest.get(stored.reference().dataDigest())));
		}
		List<ConstructionProvenance> orphans = new ArrayList<>();
		for (ConstructionProvenance observation : observations) {
			String named = observation.getNamedReferenceId();
			if (named == null) {
				continue;
			}
			DxfReferenceId id = DxfReferenceId.parse(named);
			if (id == null || snapshot.find(id) == null) {
				orphans.add(observation);
			}
		}
		return new Result(resolutions, orphans);
	}

	private static Resolution resolveOne(DxfStoredReference stored,
			List<ConstructionProvenance> observations, Boolean operationChoice,
			List<String> sameDataGroup) {
		String referenceId = stored.id().hex();
		String dataDigest = stored.reference().dataDigest();
		List<ConstructionProvenance> exact = new ArrayList<>();
		List<ConstructionProvenance> approximation = new ArrayList<>();
		List<ConstructionProvenance> modified = new ArrayList<>();
		List<ConstructionProvenance> unresolved = new ArrayList<>();
		boolean anyMember = false;
		for (ConstructionProvenance observation : observations) {
			// an undefined construction writes nothing and counts as absent (case 5)
			if (!observation.isDefined()
					|| !referenceId.equals(observation.getNamedReferenceId())) {
				continue;
			}
			if (!observation.isInterpretable()) {
				unresolved.add(observation);
				continue;
			}
			anyMember = true;
			BSplineProvenanceApplicability applicability = observation.getApplicability();
			boolean digestMatches = dataDigest.equals(observation.getReferenceDataSha256());
			if (applicability == BSplineProvenanceApplicability.APPLICABLE && digestMatches) {
				if (observation.getOperation()
						== BSplineApproximationProvenance.Operation.EXACT_CONVERSION) {
					exact.add(observation);
				} else {
					approximation.add(observation);
				}
			} else if (applicability
					== BSplineProvenanceApplicability.NOT_APPLICABLE_DEFINITION_CHANGED) {
				modified.add(observation);
			} else if (!digestMatches) {
				unresolved.add(observation);
			}
		}
		State underlying;
		List<ConstructionProvenance> representing = new ArrayList<>();
		if (!exact.isEmpty()) {
			underlying = State.REPRESENTED_EXACT;
			representing.addAll(exact);
		} else if (!approximation.isEmpty()) {
			underlying = State.REPRESENTED_APPROXIMATION;
			representing.addAll(approximation);
		} else if (anyMember && !modified.isEmpty()) {
			underlying = State.RELATED_CONSTRUCTION_MODIFIED;
		} else if (!unresolved.isEmpty()) {
			underlying = State.ASSOCIATION_UNRESOLVED;
		} else {
			underlying = State.NO_CEDG_REPRESENTATION;
		}
		if (underlying != State.RELATED_CONSTRUCTION_MODIFIED) {
			modified.clear();
		}
		if (underlying != State.ASSOCIATION_UNRESOLVED) {
			unresolved.clear();
		}

		Selection selection;
		boolean included;
		if (operationChoice != null) {
			included = operationChoice;
			selection = included ? Selection.USER_INCLUDED : Selection.USER_EXCLUDED;
		} else if (stored.exportPreference() == DxfReferenceExportPreference.INCLUDE) {
			included = true;
			selection = Selection.PREFERENCE_INCLUDED;
		} else if (stored.exportPreference() == DxfReferenceExportPreference.EXCLUDE) {
			included = false;
			selection = Selection.PREFERENCE_EXCLUDED;
		} else {
			included = underlying.isIncludedByDefault();
			selection = Selection.DEFAULT;
		}

		List<DxfReferenceExportDiagnostic.Code> diagnostics = new ArrayList<>();
		switch (underlying) {
		case REPRESENTED_EXACT:
			diagnostics.add(DxfReferenceExportDiagnostic.Code.REPRESENTED_BY_EXACT_CONVERSION);
			break;
		case REPRESENTED_APPROXIMATION:
			diagnostics.add(DxfReferenceExportDiagnostic.Code.REPRESENTED_BY_APPROXIMATION);
			break;
		case RELATED_CONSTRUCTION_MODIFIED:
			diagnostics.add(DxfReferenceExportDiagnostic.Code.RELATED_CONSTRUCTION_MODIFIED);
			break;
		case ASSOCIATION_UNRESOLVED:
			diagnostics.add(DxfReferenceExportDiagnostic.Code.ASSOCIATION_UNRESOLVABLE);
			break;
		default:
			break;
		}
		if (included && underlying.isRepresented()) {
			diagnostics.add(DxfReferenceExportDiagnostic.Code.DUPLICATE_REPRESENTATION);
		}
		List<String> sameData = new ArrayList<>();
		for (String other : sameDataGroup) {
			if (!other.equals(referenceId)) {
				sameData.add(other);
			}
		}
		if (!sameData.isEmpty()) {
			diagnostics.add(DxfReferenceExportDiagnostic.Code.SAME_DATA_AS_REFERENCE);
		}
		return new Resolution(stored, underlying, selection, included, representing, modified,
				unresolved, diagnostics, sameData);
	}
}
