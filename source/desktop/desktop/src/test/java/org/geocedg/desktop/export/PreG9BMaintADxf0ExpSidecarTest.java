/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop.export;

import static org.geocedg.desktop.export.PreG9BMaintADxf0ExpDesktopFixtures.id;
import static org.geocedg.desktop.export.PreG9BMaintADxf0ExpDesktopFixtures.record;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.geocedg.common.export.DxfEncodingResult;
import org.geocedg.common.export.DxfReferenceExportRequest;
import org.geocedg.common.export.GeometryExportContext;
import org.geocedg.common.export.GeometryExportModel.SelectionMode;
import org.geocedg.common.export.GeometryExportPreflight;
import org.geocedg.common.export.GeometryExportRequest;
import org.geocedg.common.export.GeometryExportService;
import org.geocedg.common.importer.dxf.DxfReferenceExportPreference;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geocedg.desktop.export.DxfPairedOutputWriter.CollisionPolicy;
import org.geocedg.desktop.export.PreG9BMaintADxf0ExpDesktopFixtures.Store;
import org.geogebra.common.AppCommonFactory;
import org.geogebra.common.BaseUnitTest;
import org.geogebra.common.jre.headless.AppCommon;
import org.geogebra.common.kernel.geos.GeoElement;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP, {@code cedg-reference-export/v1} section 10: the sidecar schema
 * version 4 with the section {@code external_references} in situations A and B, paired with
 * the DXF by its SHA-256 and published with rollback, the validator counting construction and
 * reference entities separately, no DXF and no sidecar in situation C, and version 3 unchanged
 * with the option off (RX-11, RX-12 at the sidecar boundary).
 */
class PreG9BMaintADxf0ExpSidecarTest extends BaseUnitTest {

	private final GeometryExportService service = new GeometryExportService();
	private final DxfFidelityManifestWriter writer = new DxfFidelityManifestWriter(
			PreG9BMaintADxf0ExpByteIdentityCases.PROVENANCE);
	@TempDir
	Path temporary;

	@Override
	public AppCommon createAppCommon() {
		return AppCommonFactory.create(new AppConfigGeoCeDG(true));
	}

	private GeometryExportPreflight preflight(Collection<GeoElement> sources, Store store,
			Map<DxfReferenceId, Boolean> choices) {
		return service.preflight(new ArrayList<>(sources), SelectionMode.COMPLETE_CONSTRUCTION,
				GeometryExportRequest.builder(0.001).build(),
				() -> GeometryExportContext.UNSPECIFIED, store == null ? null
						: DxfReferenceExportRequest.of(store, getConstruction(), choices,
								0x963caa));
	}

	private static String sidecar(DxfPreparedOutput output) {
		return new String(output.getManifest().getBytes(), StandardCharsets.UTF_8);
	}

	private static void assertContains(String text, String expected) {
		assertTrue(text.contains(expected), expected + "\n" + text);
	}

	@Test
	void situationAWritesTheReferenceWithItsDefinitionProvenanceAndFidelity() throws Exception {
		DxfStoredReference quarter = DxfStoredReference.admitted(id(1),
				record(PreG9BMaintADxf0ExpDesktopFixtures.QUARTER, "pláné.dxf"))
				.withName("Arco árbol");
		GeometryExportPreflight preflight = preflight(Collections.emptyList(),
				new Store().set(quarter), Collections.emptyMap());
		assertTrue(preflight.isWritable());
		DxfEncodingResult encoding = service.encode(preflight);
		DxfPreparedOutput output = writer.prepare(preflight, encoding);
		assertTrue(output.hasManifest(), "situation A: sidecar mandatory");
		String text = sidecar(output);
		assertTrue(text.startsWith("{\"schema\":\"org.geocedg.dxf.fidelity-manifest\","
				+ "\"schema_version\":4,"), text);
		assertContains(text, "\"sha256\":\"" + output.getDxfSha256() + "\"");
		assertContains(text, "\"external_references\":{\"policy\":\"cedg-reference-export/v1\","
				+ "\"store_contract\":\"cedg-reference-store/v1\",\"record_contract\":"
				+ "\"dxf-spline-reference/v1\",\"option\":\"on\",\"situation\":\"WRITTEN\","
				+ "\"fidelity_class\":\"reference_definition\",\"layer\":\"GEOCEDG_REF\",");
		assertContains(text, "\"counts\":{\"stored\":1,\"included\":1,\"written\":1,"
				+ "\"not_writable\":0,\"excluded_represented\":0,\"excluded_by_user\":0,"
				+ "\"excluded_by_preference\":0,\"outside_export_area\":0,"
				+ "\"construction_entities\":0}");
		assertContains(text, "\"written\":[{\"reference_id\":\"" + id(1).hex()
				+ "\",\"name\":\"Arco árbol\",\"record_contract\":\"dxf-spline-reference/v1\","
				+ "\"nature\":\"RATIONAL\",\"state\":\"NO_CEDG_REPRESENTATION\","
				+ "\"underlying_state\":\"NO_CEDG_REPRESENTATION\",\"selection\":\"DEFAULT\","
				+ "\"fidelity\":\"reference_definition\",\"dxf_handle\":\"100\","
				+ "\"entity_type\":\"SPLINE\",\"layer\":\"GEOCEDG_REF\",\"hidden\":false,"
				+ "\"area_participation\":\"PARTICIPATES\",\"weights_written\":true,"
				+ "\"closed_flag\":false,\"representation\":{\"rational_flag_as_read\":true,"
				+ "\"weight_provenance\":\"EXPLICIT\"},\"definition\":{\"degree\":2,");
		assertContains(text, "\"knots\":[0.0,0.0,0.0,1.0,1.0,1.0],\"control_points\":[[1.0,0.0],"
				+ "[1.0,1.0],[0.0,1.0]],\"weights\":[1.0," + Math.sqrt(0.5) + ",1.0]}");
		assertContains(text, "\"file_base_name\":\"pláné.dxf\"");
		assertContains(text, "\"source_entity_handle\":\"2A\",\"source_entity_layer\":"
				+ "\"PLANO\",\"source_entity_ordinal\":1,\"source_insunits\":4,");
		assertContains(text, "\"document_unit_at_import\":\"mm\",\"source_plane_z\":0.0,"
				+ "\"transform\":[1.0,0.0,0.0,1.0,0.0,0.0],\"transform_identity\":true,");
		assertContains(text, "\"data_digest\":\"" + quarter.reference().dataDigest() + "\"");
		assertContains(text, "\"excluded\":[],\"diagnostics\":[]}");
		// the DXF is ASCII, the sidecar keeps the original strings
		for (byte value : output.getDxfBytes()) {
			assertTrue(value >= 0);
		}
		// paired publication with the hash link
		Path dxf = temporary.resolve("refs.dxf");
		DxfWriteResult result = new DxfPairedOutputWriter().write(dxf, output,
				CollisionPolicy.FAIL_IF_EXISTS);
		assertArrayEquals(output.getDxfBytes(), Files.readAllBytes(dxf));
		assertArrayEquals(output.getManifest().getBytes(),
				Files.readAllBytes(result.getManifestPath()));
	}

	@Test
	void rx20TheEnvelopeWarningIsInTheSidecarOfWrittenReferencesOnly() {
		assertTrue(PreG9BMaintADxf0ExpDesktopFixtures.QUARTER_TINY_WEIGHTS.contains("1.0E-9"));
		DxfStoredReference outside = DxfStoredReference.admitted(id(1),
				record(PreG9BMaintADxf0ExpDesktopFixtures.QUARTER_TINY_WEIGHTS, "t.dxf"));
		DxfStoredReference outsideExcluded = DxfStoredReference.admitted(id(3),
				record(PreG9BMaintADxf0ExpDesktopFixtures.QUARTER_TINY_WEIGHTS, "u.dxf"))
				.withExportPreference(DxfReferenceExportPreference.EXCLUDE);
		DxfStoredReference inside = DxfStoredReference.admitted(id(2),
				record(PreG9BMaintADxf0ExpDesktopFixtures.QUARTER, "q.dxf"));
		GeometryExportPreflight preflight = preflight(Collections.emptyList(),
				new Store().set(outside, outsideExcluded, inside), Collections.emptyMap());
		assertTrue(preflight.isWritable());
		DxfPreparedOutput output = writer.prepare(preflight, service.encode(preflight));
		String text = sidecar(output);
		assertContains(text, "\"diagnostics\":[\"SAME_DATA_AS_REFERENCE\","
				+ "\"AUTOCAD_ENVELOPE_EXCEEDED\"],\"autocad_envelope\":{\"reader\":"
				+ "\"AutoCAD 2026 (ACADVER 25.1)\",\"status\":\"experimental, not a universal "
				+ "guarantee\",\"inside\":false,\"conditions\":[{\"condition\":"
				+ "\"WEIGHT_BELOW_ENVELOPE\",\"field_kind\":\"weight\",\"index\":0,"
				+ "\"value\":1.0E-9,\"risk\":\"AutoCAD may reject this spline or the whole "
				+ "drawing, stop responding while opening it, or significantly change its "
				+ "geometry.\"}],\"warning\":\"Outside the tested AutoCAD 2026 "
				+ "interoperability envelope");
		assertContains(text, "AutoCAD may reject this spline or the whole drawing, stop "
				+ "responding while opening it, or significantly change its geometry.");
		assertContains(text, "\"autocad_envelope\":{\"reader\":\"AutoCAD 2026 (ACADVER 25.1)\","
				+ "\"status\":\"experimental, not a universal guarantee\",\"inside\":true,"
				+ "\"conditions\":[],\"warning\":null}");
		int warnings = text.split("\\{\"code\":\"AUTOCAD_ENVELOPE_EXCEEDED\"", -1).length - 1;
		assertEquals(1, warnings, "only the written reference carries it in the sidecar");
		assertContains(text, "{\"code\":\"AUTOCAD_ENVELOPE_EXCEEDED\",\"reference_id\":\""
				+ id(1).hex() + "\"");
		String dxf = new String(output.getDxfBytes(), StandardCharsets.US_ASCII);
		assertContains(dxf, "\r\n41\r\n1.0E-9\r\n");
		assertFalse(dxf.contains("ENVELOPE"));
	}

	@Test
	void situationBRecordsEveryExclusionAndItsCause() {
		GeoElement segment = add("s=Segment((0,0),(1,1))");
		DxfStoredReference userExcluded = DxfStoredReference.admitted(id(1),
				record(PreG9BMaintADxf0ExpDesktopFixtures.SUBNORMAL, "e.dxf"));
		DxfStoredReference preference = DxfStoredReference.admitted(id(2),
				record(PreG9BMaintADxf0ExpDesktopFixtures.QUARTER, "q.dxf"))
				.withExportPreference(DxfReferenceExportPreference.EXCLUDE);
		Map<DxfReferenceId, Boolean> choices = new LinkedHashMap<>();
		choices.put(id(1), false);
		GeometryExportPreflight preflight = preflight(Arrays.asList(segment),
				new Store().set(userExcluded, preference), choices);
		assertTrue(preflight.isWritable());
		assertTrue(preflight.isSidecarRequired(), "situation B: sidecar mandatory");
		DxfPreparedOutput output = writer.prepare(preflight, service.encode(preflight));
		String text = sidecar(output);
		assertContains(text, "\"schema_version\":4,");
		assertContains(text, "\"situation\":\"EXCLUDED_DOCUMENTED\"");
		assertContains(text, "\"written\":[],\"excluded\":[{\"reference_id\":\"" + id(1).hex()
				+ "\",\"name\":null,\"state\":\"USER_CHOICE\",\"underlying_state\":"
				+ "\"NO_CEDG_REPRESENTATION\",\"selection\":\"USER_EXCLUDED\",\"reason\":"
				+ "\"USER_EXCLUDED\",");
		assertContains(text, "\"exponent_not_portable\":[{\"field_kind\":\"control_point_x\","
				+ "\"index\":0,\"value\":4.9E-324,\"token\":\"4.9E-324\"}]");
		assertContains(text, "\"selection\":\"PREFERENCE_EXCLUDED\",\"reason\":"
				+ "\"PREFERENCE_EXCLUDED\",");
		assertContains(text, "{\"code\":\"EXPONENT_NOT_PORTABLE\",\"reference_id\":\""
				+ id(1).hex() + "\",\"construction_source\":null,\"related_reference_id\":null,"
				+ "\"value\":{\"field_kind\":\"control_point_x\",\"index\":0,\"value\":4.9E-324,"
				+ "\"token\":\"4.9E-324\"}");
		assertFalse(new String(output.getDxfBytes(), StandardCharsets.US_ASCII)
				.contains("SPLINE"));
	}

	@Test
	void situationCWritesNothing() throws Exception {
		DxfStoredReference notWritable = DxfStoredReference.admitted(id(1),
				record(PreG9BMaintADxf0ExpDesktopFixtures.SUBNORMAL, "e.dxf"));
		GeoElement segment = add("s=Segment((0,0),(1,1))");
		GeometryExportPreflight preflight = preflight(Arrays.asList(segment),
				new Store().set(notWritable), Collections.emptyMap());
		assertFalse(preflight.isWritable());
		assertThrows(IllegalStateException.class, () -> service.encode(preflight));
		GeometryExportPreflight completed = preflight(Arrays.asList(segment), null, null);
		DxfEncodingResult unrelated = service.encode(completed);
		assertThrows(IllegalStateException.class, () -> writer.prepare(preflight, unrelated));
		try (java.util.stream.Stream<Path> files = Files.list(temporary)) {
			assertEquals(0, files.count(), "no DXF and no sidecar");
		}
	}

	@Test
	void theValidatorBindsTheEncodingToItsReferencePopulation() {
		Store store = new Store().set(DxfStoredReference.admitted(id(1),
				record(PreG9BMaintADxf0ExpDesktopFixtures.QUARTER, "q.dxf")));
		GeometryExportPreflight first = preflight(Collections.emptyList(), store,
				Collections.emptyMap());
		GeometryExportPreflight second = preflight(Collections.emptyList(), store,
				Collections.emptyMap());
		DxfEncodingResult encoding = service.encode(first);
		assertThrows(IllegalArgumentException.class, () -> writer.prepare(second, encoding));
		assertTrue(writer.prepare(first, encoding).hasManifest());
	}

	@Test
	void optionOffKeepsSchemaVersionThree() {
		GeoElement segment = add("s=Segment((0,0),(1,1))");
		GeometryExportPreflight off = service.preflight(new ArrayList<>(List.of(segment)),
				SelectionMode.COMPLETE_CONSTRUCTION, GeometryExportRequest.builder(0.001)
						.requestSidecar(true).build(), () -> GeometryExportContext.UNSPECIFIED);
		String text = sidecar(writer.prepare(off, service.encode(off)));
		assertContains(text, "\"schema_version\":3,");
		assertFalse(text.contains("external_references"));
		GeometryExportPreflight empty = service.preflight(new ArrayList<>(List.of(segment)),
				SelectionMode.COMPLETE_CONSTRUCTION, GeometryExportRequest.builder(0.001)
						.requestSidecar(true).build(), () -> GeometryExportContext.UNSPECIFIED,
				DxfReferenceExportRequest.of(new Store(), getConstruction(), null, 0));
		assertEquals(text, sidecar(writer.prepare(empty, service.encode(empty))),
				"no reference in the document: the approved sidecar");
	}
}
