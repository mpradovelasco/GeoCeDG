/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Deterministic DXF text plus actual neutral-entity handle mappings. */
public final class DxfEncodingResult {

	/** Actual DXF identity assigned to one neutral entity. */
	public static final class EntityEncoding {
		private final String neutralEntityId;
		private final String handle;
		private final String entityType;

		/**
		 * @param neutralEntityId neutral export entity identifier
		 * @param handle actual hexadecimal DXF handle
		 * @param entityType actual DXF entity type
		 */
		EntityEncoding(String neutralEntityId, String handle,
				String entityType) {
			this.neutralEntityId = requireText(neutralEntityId,
					"neutral entity id");
			this.handle = requireText(handle, "DXF handle");
			this.entityType = requireText(entityType, "DXF entity type");
		}

		public String getNeutralEntityId() {
			return neutralEntityId;
		}

		public String getHandle() {
			return handle;
		}

		public String getEntityType() {
			return entityType;
		}
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-EXP ({@code cedg-reference-export/v1} section 8 item 4): actual
	 * DXF identity of one written imported reference, reported separately from the neutral
	 * entities.
	 */
	public static final class ReferenceEncoding {
		private final String referenceId;
		private final String handle;
		private final String entityType;

		ReferenceEncoding(String referenceId, String handle, String entityType) {
			this.referenceId = requireText(referenceId, "reference id");
			this.handle = requireText(handle, "DXF handle");
			this.entityType = requireText(entityType, "DXF entity type");
		}

		/** @return 32-hex reference identifier */
		public String getReferenceId() {
			return referenceId;
		}

		/** @return actual hexadecimal DXF handle */
		public String getHandle() {
			return handle;
		}

		/** @return actual DXF entity type ({@code SPLINE}) */
		public String getEntityType() {
			return entityType;
		}
	}

	private final String dxfText;
	private final Map<String, EntityEncoding> encodedEntities;
	private final GeometryExportModel sourceModel;
	private final DxfReferencePopulation sourceReferences;
	private final Map<String, ReferenceEncoding> encodedReferences;

	/**
	 * @param dxfText complete deterministic DXF text
	 * @param encodedEntities mappings in emitted entity order
	 */
	DxfEncodingResult(GeometryExportModel sourceModel, String dxfText,
			Map<String, EntityEncoding> encodedEntities) {
		this(sourceModel, dxfText, encodedEntities, null, new LinkedHashMap<>());
	}

	/**
	 * @param sourceModel encoded neutral model
	 * @param dxfText complete deterministic DXF text
	 * @param encodedEntities neutral mappings in emitted entity order
	 * @param sourceReferences encoded reference population, or null with the option off
	 * @param encodedReferences reference mappings in emitted order, keyed by reference id
	 */
	DxfEncodingResult(GeometryExportModel sourceModel, String dxfText,
			Map<String, EntityEncoding> encodedEntities,
			DxfReferencePopulation sourceReferences,
			Map<String, ReferenceEncoding> encodedReferences) {
		this.sourceReferences = sourceReferences;
		if (encodedReferences == null
				|| sourceReferences == null && !encodedReferences.isEmpty()) {
			throw new IllegalArgumentException("Reference mappings need their population");
		}
		LinkedHashMap<String, ReferenceEncoding> references = new LinkedHashMap<>();
		for (Map.Entry<String, ReferenceEncoding> entry : encodedReferences.entrySet()) {
			ReferenceEncoding value = require(entry.getValue(), "reference encoding");
			if (!value.getReferenceId().equals(entry.getKey())) {
				throw new IllegalArgumentException(
						"Reference mapping key does not match its reference id");
			}
			references.put(entry.getKey(), value);
		}
		this.encodedReferences = Collections.unmodifiableMap(references);
		this.sourceModel = require(sourceModel, "source export model");
		if (dxfText == null || dxfText.isEmpty()) {
			throw new IllegalArgumentException("DXF text is required");
		}
		if (encodedEntities == null) {
			throw new IllegalArgumentException("DXF entity mappings are required");
		}
		LinkedHashMap<String, EntityEncoding> copy = new LinkedHashMap<>();
		for (Map.Entry<String, EntityEncoding> entry : encodedEntities.entrySet()) {
			String key = requireText(entry.getKey(), "neutral entity id");
			EntityEncoding value = require(entry.getValue(), "entity encoding");
			if (!key.equals(value.getNeutralEntityId())) {
				throw new IllegalArgumentException(
						"DXF mapping key does not match its neutral entity id");
			}
			copy.put(key, value);
		}
		this.dxfText = dxfText;
		this.encodedEntities = Collections.unmodifiableMap(copy);
	}

	public String getDxfText() {
		return dxfText;
	}

	public Map<String, EntityEncoding> getEncodedEntities() {
		return encodedEntities;
	}

	/**
	 * @param model model presented to a controlled manifest boundary
	 * @return whether this encoding was produced from that exact immutable model
	 */
	public boolean isEncodingOf(GeometryExportModel model) {
		return sourceModel == model;
	}

	/**
	 * @param model model presented to a controlled manifest boundary
	 * @param references reference population of the same preflight, or null
	 * @return whether this encoding was produced from exactly those immutable inputs
	 */
	public boolean isEncodingOf(GeometryExportModel model, DxfReferencePopulation references) {
		return sourceModel == model && sourceReferences == references;
	}

	/**
	 * @return written references in emitted order, keyed by reference id; empty with the
	 *         option off or when none is written
	 */
	public Map<String, ReferenceEncoding> getEncodedReferences() {
		return encodedReferences;
	}

	/**
	 * @param referenceId 32-hex reference identifier
	 * @return actual encoding, or null when the reference was not written
	 */
	public ReferenceEncoding getReferenceEncoding(String referenceId) {
		return encodedReferences.get(referenceId);
	}

	/**
	 * @param neutralEntityId neutral entity identifier
	 * @return actual encoding, or null when the entity was not emitted
	 */
	public EntityEncoding getEncoding(String neutralEntityId) {
		return encodedEntities.get(neutralEntityId);
	}

	private static String requireText(String value, String name) {
		if (value == null || value.trim().isEmpty()) {
			throw new IllegalArgumentException(name + " is required");
		}
		return value;
	}

	private static <T> T require(T value, String name) {
		if (value == null) {
			throw new IllegalArgumentException(name + " is required");
		}
		return value;
	}
}
