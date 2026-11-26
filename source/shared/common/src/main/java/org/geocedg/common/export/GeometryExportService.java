/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import java.util.Collection;

import org.geocedg.common.export.GeometryExportModel.SelectionMode;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geogebra.common.kernel.geos.GeoElement;

/** Reusable application service for neutral-model and DXF export. */
public final class GeometryExportService {

	private final GeoElementGeometryExportAdapter adapter;
	private final G9X1GeometryExportAdapter extendedAdapter;
	private final DxfExporter dxfExporter;
	private final DxfReferenceExportAdapter referenceAdapter;

	/** Create the default G5 service. */
	public GeometryExportService() {
		this(new GeoElementGeometryExportAdapter(),
				new G9X1GeometryExportAdapter(), new DxfExporter());
	}

	GeometryExportService(GeoElementGeometryExportAdapter adapter,
			DxfExporter dxfExporter) {
		this(adapter, new G9X1GeometryExportAdapter(), dxfExporter);
	}

	GeometryExportService(GeoElementGeometryExportAdapter adapter,
			G9X1GeometryExportAdapter extendedAdapter, DxfExporter dxfExporter) {
		if (adapter == null || extendedAdapter == null || dxfExporter == null) {
			throw new IllegalArgumentException("Export services are required");
		}
		this.adapter = adapter;
		this.extendedAdapter = extendedAdapter;
		this.dxfExporter = dxfExporter;
		this.referenceAdapter = new DxfReferenceExportAdapter(
				dxfExporter.referenceWriter());
	}

	/**
	 * @param geos already selected source population
	 * @param selectionMode population provenance
	 * @return immutable neutral model
	 */
	public GeometryExportModel createModel(Collection<GeoElement> geos,
			SelectionMode selectionMode) {
		return adapter.adapt(geos, selectionMode);
	}

	/**
	 * PRE-G9B-R6-plus-C: exact model with an explicit document export context.
	 *
	 * @param geos already selected source population
	 * @param selectionMode population provenance
	 * @param context unit state, hidden layers and export area
	 * @return immutable neutral model
	 */
	public GeometryExportModel createModel(Collection<GeoElement> geos,
			SelectionMode selectionMode, GeometryExportContext context) {
		return adapter.adapt(geos, selectionMode, context);
	}

	/**
	 * PRE-G9B-R6-plus-C: strict preflight with an explicit document export
	 * context, resolved again on every currentness check.
	 *
	 * @param geos ordered requested source population
	 * @param selectionMode population provenance
	 * @param request explicit approximation and work policy
	 * @param contextSource unit state, hidden layers and export area
	 * @return immutable complete-request preflight
	 */
	public GeometryExportPreflight preflight(Collection<GeoElement> geos,
			SelectionMode selectionMode, GeometryExportRequest request,
			GeometryExportContext.Source contextSource) {
		return extendedAdapter.preflight(geos, selectionMode, request,
				contextSource);
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-EXP ({@code cedg-reference-export/v1} sections 8 and 9): the
	 * strict construction preflight plus, with the reference option, the separate reference
	 * population resolved from the store snapshot and the construction's provenance blocks.
	 * Without the option, or when the store is empty, the result is the approved preflight.
	 *
	 * @param geos ordered requested source population; may be empty with the option
	 * @param selectionMode population provenance
	 * @param request explicit approximation and work policy
	 * @param contextSource unit state, hidden layers and export area
	 * @param references the reference option, or null when it is off
	 * @return immutable complete-request preflight
	 */
	public GeometryExportPreflight preflight(Collection<GeoElement> geos,
			SelectionMode selectionMode, GeometryExportRequest request,
			GeometryExportContext.Source contextSource,
			DxfReferenceExportRequest references) {
		GeometryExportPreflight construction = preflight(geos, selectionMode, request,
				contextSource);
		if (references == null) {
			return construction;
		}
		DxfReferenceStoreSnapshot snapshot = references.getStore().snapshot();
		if (snapshot == null || snapshot.isEmpty()) {
			return construction;
		}
		return construction.withReferences(referenceAdapter.adapt(references, snapshot,
				construction.getModel().getContext()));
	}

	/**
	 * Performs the explicit G9X1 fidelity classification before destination
	 * selection or serialization. The legacy G5 API remains exact-only.
	 *
	 * @param geos ordered requested source population
	 * @param selectionMode population provenance
	 * @param request explicit approximation and work policy
	 * @return immutable complete-request preflight
	 */
	public GeometryExportPreflight preflight(Collection<GeoElement> geos,
			SelectionMode selectionMode, GeometryExportRequest request) {
		return extendedAdapter.preflight(geos, selectionMode, request);
	}

	/**
	 * @param model neutral model
	 * @return deterministic ASCII DXF
	 */
	public String exportDxf(GeometryExportModel model) {
		if (model != null && model.getModelVersion() >= 2) {
			throw new IllegalArgumentException(
					"G9X1 output requires its validated preflight path");
		}
		return dxfExporter.export(model);
	}

	/**
	 * Revalidates a strict preflight and encodes it without file-system access.
	 *
	 * @param preflight previously completed G9X1 preflight
	 * @return deterministic DXF text and actual entity-handle mappings
	 */
	public DxfEncodingResult encode(GeometryExportPreflight preflight) {
		if (preflight == null) {
			throw new IllegalArgumentException("Export preflight is required");
		}
		GeometryExportModel model = preflight.requireWritableCurrentModel();
		return preflight.getReferences() == null ? dxfExporter.encode(model)
				: dxfExporter.encode(model, preflight.getReferences());
	}
}
