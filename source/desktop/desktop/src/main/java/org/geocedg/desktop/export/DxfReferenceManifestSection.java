/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop.export;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.geocedg.common.export.DxfEncodingResult;
import org.geocedg.common.export.DxfReferenceAutoCadEnvelope;
import org.geocedg.common.export.DxfReferenceExportDiagnostic;
import org.geocedg.common.export.DxfReferenceExportItem;
import org.geocedg.common.export.DxfReferenceExportRequest;
import org.geocedg.common.export.DxfReferencePopulation;
import org.geocedg.common.export.DxfReferenceResolver;
import org.geocedg.common.export.GeometryExportPreflight;
import org.geocedg.common.importer.dxf.DxfFileProvenance;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.math.bspline.BSplineData;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP: the section {@code external_references} of the fidelity sidecar
 * schema version 4 ({@code cedg-reference-export/v1} section 10). It states, for an operation
 * with the reference option on, every written reference with its definition, provenance and
 * fidelity, every excluded reference with its cause, and the diagnostics, because the DXF
 * alone cannot say that an entity is external data, under which transformation, or which
 * references were left out and why. Original layer names, handles and file names appear here
 * only (UTF-8), never in the DXF.
 */
final class DxfReferenceManifestSection {

	private static final String CLAIMS = "Each written SPLINE denotes the binary64 degree, "
			+ "knots, control points (x, y) and effective weights of its record, verified by "
			+ "re-reading every written value (REFERENCE_DEFINITION). It claims nothing about "
			+ "the bytes or decimal text of the original DXF, nothing about how another reader "
			+ "evaluates or draws the entity, and no CeDG authority: references are external "
			+ "data, not CeDG construction geometry, never EXACT or APPROXIMATE construction "
			+ "outcomes.";

	private DxfReferenceManifestSection() {
	}

	/**
	 * @param preflight completed preflight with the reference option on
	 * @param references its reference population
	 * @param encoding validated encoding with the reference handles
	 * @return the section as canonical JSON values
	 */
	static Map<String, Object> section(GeometryExportPreflight preflight,
			DxfReferencePopulation references, DxfEncodingResult encoding) {
		Map<String, Object> value = object();
		value.put("policy", DxfReferenceExportRequest.POLICY);
		value.put("store_contract", DxfReferenceStoreSnapshot.CONTRACT);
		value.put("record_contract", DxfSplineReference.CONTRACT);
		value.put("option", "on");
		value.put("situation", references.getSituation().name());
		value.put("fidelity_class", "reference_definition");
		value.put("layer", "GEOCEDG_REF");
		value.put("coordinates", "model coordinates (record data after the import "
				+ "transformation), written unchanged with z = 0 and normal 0/0/1; no inverse "
				+ "transformation and no scaling");
		value.put("claims", CLAIMS);
		Map<String, Object> counts = object();
		counts.put("stored", references.getItems().size());
		counts.put("included", references.getIncludedCount());
		counts.put("written", references.getWrittenCount());
		counts.put("not_writable", references.getNotWritableCount());
		counts.put("excluded_represented", references.getExcludedRepresentedCount());
		counts.put("excluded_by_user", references.getExcludedByUserCount());
		counts.put("excluded_by_preference", references.getExcludedByPreferenceCount());
		counts.put("outside_export_area", references.getOutsideExportAreaCount());
		counts.put("construction_entities", preflight.getModel().getEntities().size());
		value.put("counts", counts);
		List<Object> written = new ArrayList<>();
		List<Object> excluded = new ArrayList<>();
		for (DxfReferenceExportItem item : references.getItems()) {
			if (item.getDisposition() == DxfReferenceExportItem.Disposition.WRITTEN) {
				written.add(written(item, encoding.getReferenceEncoding(item.getReferenceId())));
			} else if (item.getDisposition() == DxfReferenceExportItem.Disposition.EXCLUDED) {
				excluded.add(excluded(item));
			}
		}
		value.put("written", written);
		value.put("excluded", excluded);
		List<Object> diagnostics = new ArrayList<>();
		java.util.Set<String> writtenIds = new java.util.HashSet<>();
		for (DxfReferenceExportItem item : references.getWrittenItems()) {
			writtenIds.add(item.getReferenceId());
		}
		for (DxfReferenceExportDiagnostic diagnostic : references.getDiagnostics()) {
			// section 12.4 item 4: the envelope warning is in the sidecar for written references
			if (diagnostic.getCode() == DxfReferenceExportDiagnostic.Code
					.AUTOCAD_ENVELOPE_EXCEEDED && !writtenIds.contains(
							diagnostic.getReferenceId())) {
				continue;
			}
			diagnostics.add(diagnostic(diagnostic));
		}
		value.put("diagnostics", diagnostics);
		return value;
	}

	private static Map<String, Object> written(DxfReferenceExportItem item,
			DxfEncodingResult.ReferenceEncoding encoding) {
		if (encoding == null) {
			throw new IllegalArgumentException("A written reference has no DXF handle");
		}
		DxfStoredReference stored = item.getReference();
		DxfSplineReference record = stored.reference();
		BSplineData data = record.data();
		DxfReferenceResolver.Resolution resolution = item.getResolution();
		boolean weightsWritten = !data.allWeightsUnit();
		Map<String, Object> value = object();
		value.put("reference_id", item.getReferenceId());
		value.put("name", stored.name());
		value.put("record_contract", record.contract());
		value.put("nature", record.nature().name());
		value.put("state", resolution.getState().name());
		value.put("underlying_state", resolution.getUnderlyingState().name());
		value.put("selection", resolution.getSelection().name());
		value.put("fidelity", "reference_definition");
		value.put("dxf_handle", encoding.getHandle());
		value.put("entity_type", encoding.getEntityType());
		value.put("layer", "GEOCEDG_REF");
		value.put("hidden", item.isHidden());
		value.put("area_participation", item.getAreaParticipation().name());
		value.put("weights_written", weightsWritten);
		value.put("closed_flag", data.isExactlyClosed());
		Map<String, Object> representation = object();
		representation.put("rational_flag_as_read", record.rationalFlagSet());
		representation.put("weight_provenance", record.weightProvenance().name());
		value.put("representation", representation);
		value.put("definition", definition(data, weightsWritten));
		provenance(value, record);
		value.put("related_construction_sources",
				sources(resolution.getRelatedModified()));
		value.put("representing_construction_sources",
				sources(resolution.getRepresenting()));
		List<Object> codes = codes(resolution.getDiagnostics());
		if (item.isOutsideAutoCadEnvelope()) {
			codes.add(DxfReferenceExportDiagnostic.Code.AUTOCAD_ENVELOPE_EXCEEDED.name());
		}
		value.put("diagnostics", codes);
		value.put("autocad_envelope", envelope(item.getEnvelopeViolations()));
		return value;
	}

	private static Map<String, Object> envelope(
			List<DxfReferenceAutoCadEnvelope.Violation> violations) {
		Map<String, Object> value = object();
		value.put("reader", DxfReferenceAutoCadEnvelope.READER);
		value.put("status", "experimental, not a universal guarantee");
		value.put("inside", violations.isEmpty());
		value.put("conditions", conditions(violations));
		value.put("warning", violations.isEmpty() ? null
				: DxfReferenceAutoCadEnvelope.message(violations));
		return value;
	}

	private static List<Object> conditions(
			List<DxfReferenceAutoCadEnvelope.Violation> violations) {
		List<Object> values = new ArrayList<>();
		for (DxfReferenceAutoCadEnvelope.Violation violation : violations) {
			Map<String, Object> value = object();
			value.put("condition", violation.getCondition().name());
			value.put("field_kind", violation.getFieldKind().name().toLowerCase(Locale.ROOT));
			value.put("index", violation.getIndex());
			value.put("value", violation.getValue());
			if (!Double.isNaN(violation.getScale())) {
				value.put("knot_magnitude", violation.getScale());
			}
			value.put("risk", violation.getCondition().getRisk());
			values.add(value);
		}
		return values;
	}

	private static Map<String, Object> excluded(DxfReferenceExportItem item) {
		DxfReferenceResolver.Resolution resolution = item.getResolution();
		Map<String, Object> value = object();
		value.put("reference_id", item.getReferenceId());
		value.put("name", item.getReference().name());
		value.put("state", resolution.getState().name());
		value.put("underlying_state", resolution.getUnderlyingState().name());
		value.put("selection", resolution.getSelection().name());
		value.put("reason", item.getExclusionReason().name());
		value.put("hidden", item.isHidden());
		value.put("representing_construction_sources", sources(resolution.getRepresenting()));
		value.put("related_construction_sources", sources(resolution.getRelatedModified()));
		value.put("diagnostics", codes(resolution.getDiagnostics()));
		List<Object> nonPortable = new ArrayList<>();
		for (DxfReferenceExportDiagnostic.Value offending : item.getOffendingValues()) {
			nonPortable.add(value(offending));
		}
		value.put("exponent_not_portable", nonPortable);
		provenance(value, item.getReference().reference());
		return value;
	}

	private static void provenance(Map<String, Object> value, DxfSplineReference record) {
		DxfFileProvenance file = record.file();
		value.put("file_sha256", file.fileSha256());
		value.put("file_base_name", file.fileBaseName());
		value.put("source_acad_version", file.acadVersion());
		value.put("source_entity_handle", record.handle());
		value.put("source_entity_layer", record.layer());
		value.put("source_entity_ordinal", record.ordinal());
		value.put("source_insunits", file.insUnits());
		value.put("source_insunits_name", file.insUnitsName());
		value.put("document_unit_at_import", file.documentUnit());
		value.put("source_plane_z", record.planeZ());
		List<Object> transform = new ArrayList<>();
		for (double coefficient : record.transform().coefficients()) {
			transform.add(coefficient);
		}
		value.put("transform", transform);
		value.put("transform_identity", record.transform().isIdentity());
		value.put("source_digest", record.sourceDigest());
		value.put("data_digest", record.dataDigest());
	}

	private static Map<String, Object> definition(BSplineData data, boolean weightsWritten) {
		Map<String, Object> value = object();
		value.put("degree", data.degree());
		value.put("knot_count", data.knotCount());
		value.put("control_point_count", data.controlPointCount());
		value.put("domain_start", data.domainStart());
		value.put("domain_end", data.domainEnd());
		List<Object> knots = new ArrayList<>();
		for (int i = 0; i < data.knotCount(); i++) {
			knots.add(data.knot(i));
		}
		value.put("knots", knots);
		List<Object> points = new ArrayList<>();
		for (int i = 0; i < data.controlPointCount(); i++) {
			List<Object> point = new ArrayList<>();
			point.add(data.x(i));
			point.add(data.y(i));
			points.add(point);
		}
		value.put("control_points", points);
		if (weightsWritten) {
			List<Object> weights = new ArrayList<>();
			for (int i = 0; i < data.controlPointCount(); i++) {
				weights.add(data.weight(i));
			}
			value.put("weights", weights);
		} else {
			value.put("weights", null);
		}
		return value;
	}

	private static List<Object> sources(
			List<DxfReferenceResolver.ConstructionProvenance> constructions) {
		List<Object> values = new ArrayList<>();
		for (DxfReferenceResolver.ConstructionProvenance construction : constructions) {
			values.add(source(construction));
		}
		return values;
	}

	private static Map<String, Object> source(
			DxfReferenceResolver.ConstructionProvenance construction) {
		if (construction == null) {
			return null;
		}
		Map<String, Object> value = object();
		value.put("source_id", construction.getSourceId());
		value.put("source_label", construction.getLabel());
		value.put("defined", construction.isDefined());
		value.put("block_interpretable", construction.isInterpretable());
		value.put("operation", construction.getOperation() == null ? null
				: construction.getOperation().name());
		value.put("applicability", construction.getApplicability() == null ? null
				: construction.getApplicability().name());
		value.put("named_reference_id", construction.getNamedReferenceId());
		return value;
	}

	private static List<Object> codes(List<DxfReferenceExportDiagnostic.Code> codes) {
		List<Object> values = new ArrayList<>();
		for (DxfReferenceExportDiagnostic.Code code : codes) {
			values.add(code.name());
		}
		return values;
	}

	private static Map<String, Object> diagnostic(DxfReferenceExportDiagnostic diagnostic) {
		Map<String, Object> value = object();
		value.put("code", diagnostic.getCode().name());
		value.put("reference_id", diagnostic.getReferenceId());
		value.put("construction_source", source(diagnostic.getConstruction()));
		value.put("related_reference_id", diagnostic.getRelatedReferenceId());
		value.put("value", diagnostic.getValue() == null ? null : value(diagnostic.getValue()));
		if (diagnostic.getCode() == DxfReferenceExportDiagnostic.Code.AUTOCAD_ENVELOPE_EXCEEDED) {
			value.put("reader", DxfReferenceAutoCadEnvelope.READER);
			value.put("conditions", conditions(diagnostic.getEnvelopeViolations()));
		}
		value.put("message", diagnostic.getMessage());
		return value;
	}

	private static Map<String, Object> value(DxfReferenceExportDiagnostic.Value offending) {
		Map<String, Object> value = object();
		value.put("field_kind", offending.getFieldKind().name().toLowerCase(Locale.ROOT));
		value.put("index", offending.getIndex());
		value.put("value", offending.getValue());
		value.put("token", offending.getToken());
		return value;
	}

	private static Map<String, Object> object() {
		return new LinkedHashMap<>();
	}
}
