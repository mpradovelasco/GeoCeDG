/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.util.List;

import org.geocedg.common.export.DxfReferenceResolver;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.approximation.DxfConversionResult;
import org.geocedg.common.importer.dxf.approximation.DxfConversionSessionReport;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.Approximation;
import org.geocedg.common.kernel.bspline.BSplineProvenanceApplicability;
import org.geocedg.common.kernel.bspline.BSplineProvenanceInspection;
import org.geocedg.common.math.bspline.BSplineFitResult;
import org.geocedg.common.math.bspline.BSplineParamLsq;
import org.geocedg.common.math.bspline.BSplineParamLsqConstants;
import org.geogebra.common.kernel.geos.GeoElement;

/**
 * PRE-G9B-MAINT-A-DXF1 texts of the conversion and approximation of DXF references
 * ({@code dxf-spline-approximation.md} section 14): compact by default, with the advanced
 * report on demand. Every state comes from an informative read of the passive provenance
 * block and of the store; no text ever presents a measure as a current guarantee outside
 * {@code APPLICABLE}, and the measures always concern the construction, never the reference.
 */
final class GeoCeDGDxfConversionText {

	private GeoCeDGDxfConversionText() {
	}

	/**
	 * The short state of a reference for the manager list, from the single resolver of
	 * {@code cedg-reference-export/v1} sections 6.3 and 6.4 ({@link DxfReferenceResolver}),
	 * without the user's export choice (its underlying state).
	 *
	 * @return the localized state
	 */
	static String state(AppGeoCeDG app, DxfStoredReference stored) {
		DxfReferenceResolver.State state = DxfReferenceResolver.State.NO_CEDG_REPRESENTATION;
		for (DxfReferenceResolver.Resolution resolution : DxfReferenceResolver.resolve(
				app.getDxfReferenceSession().snapshot(),
				DxfReferenceResolver.observe(app.getKernel().getConstruction()), null)
				.getResolutions()) {
			if (resolution.getReference().id().equals(stored.id())) {
				state = resolution.getUnderlyingState();
			}
		}
		return app.layerText("DxfConversion.State." + state.name());
	}

	/**
	 * Removal confirmation of {@code cedg-reference-store/v1} section 7 (RC-22): the live
	 * constructions whose provenance block names the reference, interpretable or not, as
	 * observed by the resolver.
	 *
	 * @param app application
	 * @param referenceId store identifier
	 * @return number of constructions naming it
	 */
	static int namingCount(AppGeoCeDG app, String referenceId) {
		int count = 0;
		for (DxfReferenceResolver.ConstructionProvenance observation
				: DxfReferenceResolver.observe(app.getKernel().getConstruction())) {
			count += referenceId.equals(observation.getNamedReferenceId()) ? 1 : 0;
		}
		return count;
	}

	/** @return the one-line result of an operation */
	static String resultLine(AppGeoCeDG app, DxfConversionResult result) {
		if (!result.isSuccess()) {
			return app.layerText("DxfConversion.Result.Failed", result.getCause().name());
		}
		if (result.getFit() == null) {
			return app.layerText("DxfConversion.Result.Converted", result.getCurveLabel());
		}
		return app.layerText("DxfConversion.Result.Approximated", result.getCurveLabel(),
				Double.toString(result.getFit().tolerance()));
	}

	/** @return the details of an operation result (cause, measures or best indicator) */
	static String resultDetails(AppGeoCeDG app, DxfConversionResult result) {
		StringBuilder text = new StringBuilder();
		text.append(app.layerText("DxfConversion.Report.Operation",
				result.getOperation().name(), result.getOperation().method())).append('\n');
		text.append(app.layerText("DxfConversion.Report.ReferenceId", result.getReferenceId()))
				.append('\n');
		BSplineFitResult fit = result.getFit();
		if (!result.isSuccess()) {
			text.append(app.layerText("DxfConversion.Report.Cause", result.getCause().name(),
					result.getCause().category().name())).append('\n');
			if (fit != null && fit.rounds() > 0) {
				text.append(app.layerText("DxfConversion.Report.Failure",
						Double.toString(fit.bestIndicator()),
						Integer.toString(fit.bestIndicatorControlPoints()),
						Integer.toString(fit.rounds()), Long.toString(fit.evaluations())))
						.append('\n');
			}
			if (result.getDetail() != null) {
				text.append(result.getDetail()).append('\n');
			}
			return text.append(app.layerText("DxfConversion.Report.NothingCreated")).toString();
		}
		if (result.getNegativeZerosReplaced() > 0) {
			text.append(app.layerText("DxfConversion.Report.NegativeZeros",
					Integer.toString(result.getNegativeZerosReplaced()))).append('\n');
		}
		if (fit != null) {
			appendFit(app, text, fit);
		}
		return text.toString();
	}

	private static void appendFit(AppGeoCeDG app, StringBuilder text, BSplineFitResult fit) {
		text.append(app.layerText("DxfConversion.Report.Parameters",
				Integer.toString(fit.degree()), Integer.toString(fit.controlPoints()),
				Integer.toString(fit.pointLimit()), Integer.toString(fit.rounds()),
				Double.toString(fit.tolerance()))).append('\n');
		text.append(app.layerText("DxfConversion.Report.Measures",
				Double.toString(fit.residualMax()), Double.toString(fit.residualRms()),
				Double.toString(fit.errorEstimate()), Double.toString(fit.conditionEstimate()),
				"NOT_COMPUTED")).append('\n');
		text.append(app.layerText("DxfConversion.Report.Work", Long.toString(fit.evaluations()),
				Double.toString(fit.numericalFloor()))).append('\n');
	}

	/**
	 * Compact state of a converted or approximated construction for the inspector, followed
	 * by its advanced report; outside {@code APPLICABLE} the measures appear only as history
	 * under "not applicable to the current definition".
	 *
	 * @return the text, or an empty text for an object without provenance block
	 */
	static String constructionDetails(AppGeoCeDG app, GeoElement geo) {
		BSplineProvenanceInspection inspection = BSplineProvenanceInspection.ofElement(geo);
		if (inspection == null || !inspection.hasBlock()) {
			return "";
		}
		StringBuilder text = new StringBuilder();
		BSplineApproximationProvenance provenance = inspection.getProvenance();
		BSplineProvenanceApplicability applicability = inspection.getApplicability();
		if (provenance == null) {
			return text.append(app.layerText("DxfConversion.Inspector.NotInterpretable"))
					.append('\n').toString();
		}
		Approximation measures = provenance.getApproximation();
		text.append(measures == null ? app.layerText("DxfConversion.Inspector.Exact")
				: app.layerText("DxfConversion.Inspector.Approximation",
						Double.toString(measures.getTolerance()))).append('\n');
		if (applicability != BSplineProvenanceApplicability.APPLICABLE) {
			text.append(app.layerText("DxfConversion.Inspector.NotApplicable",
					provenance.getReferenceId())).append('\n');
		} else if (measures != null) {
			text.append(app.layerText("DxfConversion.Inspector.Warning")).append('\n');
		}
		text.append('\n').append(app.layerText("DxfConversion.Report.Title")).append('\n');
		text.append(app.layerText("DxfConversion.Report.Applicability", app.layerText(
				"DxfConversion.Applicability." + applicability.name()))).append('\n');
		if (applicability != BSplineProvenanceApplicability.APPLICABLE) {
			text.append(app.layerText("DxfConversion.Report.NotApplicable")).append('\n');
		}
		text.append(app.layerText("DxfConversion.Report.Operation",
				provenance.getOperation().name(), provenance.getMethod())).append('\n');
		text.append(app.layerText("DxfConversion.Report.ReferenceId", provenance.getReferenceId()))
				.append('\n');
		text.append(app.layerText("DxfConversion.Report.Source", provenance.getSourceFileName(),
				provenance.getSourceFileSha256(), provenance.getSourceEntityHandle(),
				provenance.getSourceEntityLayer(), provenance.getSourceNature().name()))
				.append('\n');
		text.append(app.layerText("DxfConversion.Report.Digests",
				provenance.getReferenceDataSha256(), provenance.getDefinitionDigest()))
				.append('\n');
		if (measures != null) {
			text.append(app.layerText("DxfConversion.Report.Parameters",
					Integer.toString(measures.getDegree()),
					Integer.toString(measures.getControlPoints()),
					Integer.toString(measures.getPointLimit()),
					Integer.toString(measures.getRounds()),
					Double.toString(measures.getTolerance()))).append('\n');
			text.append(app.layerText("DxfConversion.Report.Measures",
					Double.toString(measures.getResidualMax()),
					Double.toString(measures.getResidualRms()),
					Double.toString(measures.getErrorEstimate()),
					Double.toString(measures.getConditionEstimate()),
					measures.getBoundStatus().name())).append('\n');
			text.append(app.layerText("DxfConversion.Report.Rules",
					BSplineParamLsqConstants.VERSION,
					BSplineParamLsq.KNOT_STRATEGY, BSplineParamLsq.SAMPLE_RULE,
					BSplineParamLsq.REFINEMENT_RULE, BSplineParamLsq.VERIFICATION_RULE))
					.append('\n');
		}
		return text.toString();
	}

	/** @return the session report of reference operations, newest last */
	static String sessionReport(AppGeoCeDG app, List<DxfConversionResult> entries) {
		if (entries.isEmpty()) {
			return app.layerText("DxfConversion.Report.Empty");
		}
		StringBuilder text = new StringBuilder(app.layerText("DxfConversion.Report.SessionHint"))
				.append('\n');
		int index = 1;
		for (DxfConversionResult entry : entries) {
			text.append('\n').append(index++).append(". ").append(resultLine(app, entry))
					.append('\n').append(resultDetails(app, entry)).append('\n');
		}
		return text.toString();
	}

	/**
	 * The session report with the one summary line of each DXF batch import
	 * ({@code cedg-dxf-batch-import/v1} section 14) among the operation results.
	 *
	 * @param app document (texts)
	 * @param items items of the session report, oldest first
	 * @return the session report
	 */
	static String sessionReportItems(AppGeoCeDG app, List<DxfConversionSessionReport.Item> items) {
		if (items.isEmpty()) {
			return app.layerText("DxfConversion.Report.Empty");
		}
		StringBuilder text = new StringBuilder(app.layerText("DxfConversion.Report.SessionHint"))
				.append('\n');
		int index = 1;
		for (DxfConversionSessionReport.Item item : items) {
			DxfConversionResult entry = item.result();
			text.append('\n').append(index++).append(". ");
			if (entry == null) {
				text.append(item.summary()).append('\n');
			} else {
				text.append(resultLine(app, entry)).append('\n')
						.append(resultDetails(app, entry)).append('\n');
			}
		}
		return text.toString();
	}
}
