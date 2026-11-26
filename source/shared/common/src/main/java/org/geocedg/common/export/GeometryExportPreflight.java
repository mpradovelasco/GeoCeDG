/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.geocedg.common.export.SourceExportOutcome.Fidelity;

/**
 * Immutable result of adapting and classifying one requested export before any
 * destination is selected or written.
 */
public final class GeometryExportPreflight {

	@FunctionalInterface
	interface SourceRevisionGuard {
		/** @return whether the captured source authority is still current */
		boolean isCurrent();
	}

	private final GeometryExportRequest request;
	private final GeometryExportModel model;
	private final List<SourceRevisionGuard> revisionGuards;
	private final int exactCount;
	private final int approximateCount;
	private final int unsupportedCount;
	private final int invalidCount;
	private final int declaredCount;
	private final int hiddenCount;
	private final int excludedPopulationCount;
	private final int incompleteSemanticCoverageCount;
	private final boolean sidecarRequired;
	private final boolean writable;
	private final DxfReferencePopulation references;

	GeometryExportPreflight(GeometryExportRequest request,
			GeometryExportModel model, List<SourceRevisionGuard> revisionGuards) {
		this(request, model, revisionGuards, null);
	}

	// PRE-G9B-MAINT-A-DXF0-EXP (cedg-reference-export/v1 section 9): the preflight with the
	// separate reference population of the option, or without it (null) exactly as the
	// approved rule.
	private GeometryExportPreflight(GeometryExportRequest request,
			GeometryExportModel model, List<SourceRevisionGuard> revisionGuards,
			DxfReferencePopulation references) {
		if (request == null || model == null || revisionGuards == null) {
			throw new IllegalArgumentException(
					"Request, model, and source revision guards are required");
		}
		this.request = request;
		this.model = model;
		this.references = references;
		this.revisionGuards = Collections.unmodifiableList(
				new ArrayList<>(revisionGuards));
		int exact = 0;
		int approximate = 0;
		int unsupported = 0;
		int invalid = 0;
		int declared = 0;
		int incompleteCoverage = 0;
		Set<String> hiddenSources = new LinkedHashSet<>();
		for (SourceExportOutcome outcome : model.getOutcomes()) {
			// PRE-G9B-CU2 (A2.6): a declaration of a Locus V2 component is incompleteness too.
			if (outcome.isIncomplete()) {
				incompleteCoverage++;
			}
			if (!outcome.isVisible()) {
				hiddenSources.add(outcome.getIdentityScope() + ":"
						+ outcome.getSourceId());
			}
			switch (outcome.getFidelity()) {
			case EXACT:
				exact++;
				break;
			case APPROXIMATE:
				approximate++;
				break;
			case UNSUPPORTED:
				unsupported++;
				break;
			case INVALID:
				invalid++;
				break;
			case DECLARED:
				declared++;
				break;
			default:
				throw new IllegalStateException("Unknown export fidelity");
			}
		}
		exactCount = exact;
		approximateCount = approximate;
		unsupportedCount = unsupported;
		invalidCount = invalid;
		declaredCount = declared;
		hiddenCount = hiddenSources.size();
		excludedPopulationCount = (int) model.getDiagnostics().stream()
				.filter(item -> item.getCode()
						== GeometryExportModel.DiagnosticCode
								.OUTSIDE_GEOMETRIC_POPULATION)
				.count();
		incompleteSemanticCoverageCount = incompleteCoverage;
		// PRE-G9B-R6-plus-C (DQ-C11): a usm construction unit makes the paired
		// sidecar mandatory; export-area filtering alone never does (DQ-C13).
		// PRE-G9B-MAINT-A-DXF0-EXP (section 10, RX-D12): with the reference option the
		// sidecar is mandatory in situations A and B; situation C writes nothing.
		sidecarRequired = request.isSidecarRequested()
				|| model.hasFidelityReduction() || incompleteCoverage > 0
				|| model.getTargetUnit() == GeometryExportModel.Unit.USM
				|| references != null;
		// Section 9 (amendment A-GEF-1): writable when the construction contributes an
		// entity or an included reference is writable; an included reference that is not
		// writable rejects the whole strict operation (section 7.3).
		boolean contributes = !model.getEntities().isEmpty()
				|| references != null && references.getWrittenCount() > 0;
		writable = !request.isPartialOutputAllowed()
				&& contributes && unsupported == 0
				&& invalid == 0
				&& (references == null || references.getNotWritableCount() == 0);
	}

	/**
	 * @param population the separate reference population of the option
	 * @return the same construction preflight with the population and its staleness check
	 */
	GeometryExportPreflight withReferences(DxfReferencePopulation population) {
		if (population == null || references != null) {
			throw new IllegalArgumentException("One reference population is required");
		}
		List<SourceRevisionGuard> guards = new ArrayList<>(revisionGuards);
		guards.add(population::isCurrent);
		return new GeometryExportPreflight(request, model, guards, population);
	}

	/**
	 * @return the reference population of the option, or null when the option is off or the
	 *         document has no reference (the approved route, unchanged)
	 */
	public DxfReferencePopulation getReferences() {
		return references;
	}

	public GeometryExportRequest getRequest() {
		return request;
	}

	public GeometryExportModel getModel() {
		return model;
	}

	public int getExactCount() {
		return exactCount;
	}

	public int getApproximateCount() {
		return approximateCount;
	}

	public int getUnsupportedCount() {
		return unsupportedCount;
	}

	public int getInvalidCount() {
		return invalidCount;
	}

	/** @return requested components that will not be emitted */
	public int getOmittedCount() {
		return unsupportedCount + invalidCount;
	}

	/**
	 * @return components declared without a path by contract, such as the point components
	 *         of a Locus V2 (PRE-G9B-CU2, D-CU2-19); never failures and never blocking
	 */
	public int getDeclaredCount() {
		return declaredCount;
	}

	public int getHiddenCount() {
		return hiddenCount;
	}

	/** @return sources excluded before strict geometric preflight */
	public int getExcludedPopulationCount() {
		return excludedPopulationCount;
	}

	/**
	 * @return sources and certified components left out by the explicit export
	 *         area ({@code DQ-C13}); a population count, never a fidelity count
	 */
	public int getOutsideExportAreaCount() {
		return model.getAreaExclusions().size();
	}

	/** @return whether the construction unit is the custom unit usm */
	public boolean isCustomUnit() {
		return model.getTargetUnit() == GeometryExportModel.Unit.USM;
	}

	/** @return emitted components whose source decomposition is not globally known */
	public int getIncompleteSemanticCoverageCount() {
		return incompleteSemanticCoverageCount;
	}

	/** @return whether any output is only a locally certified part of its source */
	public boolean hasIncompleteSemanticCoverage() {
		return incompleteSemanticCoverageCount > 0;
	}

	public boolean isSidecarRequired() {
		return sidecarRequired;
	}

	/**
	 * @return whether strict policy admits the complete request before a
	 *         destination is chosen
	 */
	public boolean isWritable() {
		return writable;
	}

	/** @return whether every source snapshot still matches preflight */
	public boolean isSourceRevisionCurrent() {
		for (SourceRevisionGuard guard : revisionGuards) {
			try {
				if (guard == null || !guard.isCurrent()) {
					return false;
				}
			} catch (RuntimeException exception) {
				return false;
			}
		}
		return true;
	}

	GeometryExportModel requireWritableCurrentModel() {
		if (!writable) {
			throw new IllegalStateException(
					"Strict preflight does not admit the complete export request");
		}
		if (!isSourceRevisionCurrent()) {
			throw new IllegalStateException(
					Fidelity.INVALID + ": STALE_SOURCE_REVISION");
		}
		return model;
	}
}
