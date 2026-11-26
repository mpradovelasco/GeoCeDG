/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.geocedg.common.export.GeometryExportModel.SelectionMode;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geogebra.common.kernel.Construction;
import org.geogebra.common.kernel.geos.GeoElement;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP shared test helpers: the strict request, a preflight with the
 * reference option through the public service overload, and a reader of the code pairs of the
 * written {@code SPLINE} entities.
 */
public final class PreG9BMaintADxf0ExpTestSupport {

	/** The reference presentation color used by the tests. */
	public static final int COLOR = 0x963caa;

	private PreG9BMaintADxf0ExpTestSupport() {
	}

	/** @return the strict extended request of the Desktop dialog defaults */
	public static GeometryExportRequest request() {
		return GeometryExportRequest.builder(0.001).allowApproximation(true)
				.allowPartialOutput(false).build();
	}

	/**
	 * @param service export service
	 * @param sources construction population, possibly empty
	 * @param context export context
	 * @param store store provider, or null for the option off
	 * @param construction construction read by the resolver
	 * @param choices per-operation inclusions
	 * @return preflight
	 */
	public static GeometryExportPreflight preflight(GeometryExportService service,
			Collection<GeoElement> sources, GeometryExportContext context,
			PreG9BMaintADxf0ExpFixtures.Store store, Construction construction,
			Map<DxfReferenceId, Boolean> choices) {
		return service.preflight(new ArrayList<>(sources), SelectionMode.COMPLETE_CONSTRUCTION,
				request(), () -> context, store == null ? null
						: DxfReferenceExportRequest.of(store, construction, choices, COLOR));
	}

	/** One written entity as ordered code pairs. */
	public static final class Pairs {
		public final List<Integer> codes = new ArrayList<>();
		public final List<String> values = new ArrayList<>();

		/**
		 * @param code group code
		 * @return every value of that code, in order
		 */
		public List<String> all(int code) {
			List<String> result = new ArrayList<>();
			for (int i = 0; i < codes.size(); i++) {
				if (codes.get(i) == code) {
					result.add(values.get(i));
				}
			}
			return result;
		}

		/**
		 * @param code group code
		 * @return the first value of that code, or null
		 */
		public String first(int code) {
			List<String> values = all(code);
			return values.isEmpty() ? null : values.get(0);
		}
	}

	/**
	 * @param text DXF text with CRLF records
	 * @param type entity type
	 * @return the entities of that type in the ENTITIES section, in order
	 */
	public static List<Pairs> entities(String text, String type) {
		String[] records = text.split("\r\n", -1);
		List<Pairs> result = new ArrayList<>();
		boolean inEntities = false;
		Pairs current = null;
		for (int i = 0; i + 1 < records.length; i += 2) {
			int code = Integer.parseInt(records[i].trim());
			String value = records[i + 1];
			if (code == 2 && "ENTITIES".equals(value)) {
				inEntities = true;
				continue;
			}
			if (!inEntities) {
				continue;
			}
			if (code == 0) {
				current = null;
				if ("ENDSEC".equals(value)) {
					break;
				}
				if (type.equals(value)) {
					current = new Pairs();
					result.add(current);
				}
			}
			if (current != null) {
				current.codes.add(code);
				current.values.add(value);
			}
		}
		return result;
	}

	/**
	 * @param text DXF text
	 * @return the layer names of the LAYER table, in order
	 */
	public static List<String> layerTable(String text) {
		String[] records = text.split("\r\n", -1);
		List<String> layers = new ArrayList<>();
		boolean inLayer = false;
		for (int i = 0; i + 1 < records.length; i += 2) {
			String code = records[i].trim();
			String value = records[i + 1];
			if ("0".equals(code)) {
				inLayer = "LAYER".equals(value);
			} else if (inLayer && "2".equals(code)) {
				layers.add(value);
			}
		}
		return layers;
	}

	/**
	 * @param text DXF text
	 * @return the header value of {@code $HANDSEED}
	 */
	public static String handseed(String text) {
		String[] records = text.split("\r\n", -1);
		for (int i = 0; i + 3 < records.length; i += 2) {
			if ("9".equals(records[i]) && "$HANDSEED".equals(records[i + 1])) {
				return records[i + 3];
			}
		}
		return null;
	}
}
