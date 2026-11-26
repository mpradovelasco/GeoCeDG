/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop.export;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.geocedg.common.export.DxfEncodingResult;
import org.geocedg.common.export.GeometryExportArea;
import org.geocedg.common.export.GeometryExportContext;
import org.geocedg.common.export.GeometryExportModel.SelectionMode;
import org.geocedg.common.export.GeometryExportPreflight;
import org.geocedg.common.export.GeometryExportRequest;
import org.geocedg.common.export.GeometryExportService;
import org.geocedg.common.kernel.layers.HiddenLayerSet;
import org.geocedg.common.kernel.units.UnitState;
import org.geocedg.common.kernel.units.UnitToken;
import org.geocedg.desktop.export.GeoCeDGBuildProvenance.RepositoryState;
import org.geocedg.desktop.export.GeoCeDGBuildProvenance.ResolutionSource;
import org.geogebra.common.awt.GColor;
import org.geogebra.common.kernel.Construction;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.kernelND.GeoElementND;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP byte identity of the ordinary export (RX-1,
 * {@code cedg-reference-export/v1} section 0): fixed documents and requests whose DXF and
 * sidecar bytes were digested on the base tree, with the base API only, and are pinned by
 * {@code PreG9BMaintADxf0ExpByteIdentityTest}. Deterministic: no persistent random identity
 * (no Locus V2 or BSpline output) enters the population.
 */
final class PreG9BMaintADxf0ExpByteIdentityCases {

	/** Fixed provenance of the pinned sidecars. */
	static final GeoCeDGBuildProvenance PROVENANCE = new GeoCeDGBuildProvenance("test-1.0",
			"0123456789abcdef0123456789abcdef01234567", RepositoryState.CLEAN,
			ResolutionSource.GRADLE_PROPERTY);

	/** One pinned export request. */
	static final class Case {
		final String name;
		final List<GeoElement> sources;
		final SelectionMode mode;
		final GeometryExportRequest request;
		final GeometryExportContext context;

		Case(String name, List<GeoElement> sources, SelectionMode mode,
				GeometryExportRequest request, GeometryExportContext context) {
			this.name = name;
			this.sources = sources;
			this.mode = mode;
			this.request = request;
			this.context = context;
		}
	}

	/** Preflight route under test. */
	interface Route {
		/**
		 * @param service export service
		 * @param exportCase case
		 * @return preflight of the case
		 */
		GeometryExportPreflight preflight(GeometryExportService service, Case exportCase);
	}

	/** The approved route of the base tree. */
	static final Route APPROVED = (service, exportCase) -> service.preflight(exportCase.sources,
			exportCase.mode, exportCase.request, () -> exportCase.context);

	private PreG9BMaintADxf0ExpByteIdentityCases() {
	}

	/**
	 * Builds the pinned document in an empty construction and returns its cases.
	 *
	 * @param construction empty construction of a GeoCeDG application
	 * @param add command evaluator returning the created element
	 * @return cases in a fixed order
	 */
	static List<Case> build(Construction construction, Function<String, GeoElementND> add) {
		GeoElement point = (GeoElement) add.apply("A=(1,2)");
		GeoElement segment = (GeoElement) add.apply("s=Segment((0,0),(3,1))");
		GeoElement circle = (GeoElement) add.apply("c=Circle((0,0),2)");
		GeoElement arc = (GeoElement) add.apply("a=CircularArc((0,0),(2,0),(0,2))");
		GeoElement ellipse = (GeoElement) add.apply("e=Ellipse((0,0),(3,0),4)");
		GeoElement ray = (GeoElement) add.apply("r=Ray((0,0),(1,1))");
		GeoElement line = (GeoElement) add.apply("g:y=0.5x+1");
		GeoElement polygon = (GeoElement) add.apply("poly=Polygon((5,5),(7,5),(6,8))");
		GeoElement hidden = (GeoElement) add.apply("h=Segment((-1,-1),(-2,3))");
		hidden.setEuclidianVisible(false);
		hidden.updateRepaint();
		GeoElement layered = (GeoElement) add.apply("k=Circle((10,10),1)");
		layered.setLayer(2);
		layered.updateRepaint();
		GeoElement function = (GeoElement) add.apply("f(x)=x^2");
		List<GeoElement> exact = Arrays.asList(point, segment, circle, arc, ellipse, ray, line,
				polygon, hidden, layered);
		int shade = 0;
		for (GeoElement geo : construction.getGeoSetConstructionOrder()) {
			// explicit colours: the per-JVM automatic colour index never enters a digest
			geo.setObjColor(GColor.newColor(10 + shade, 200 - shade, 30 + 2 * shade));
			geo.updateRepaint();
			shade += 7;
		}
		List<GeoElement> all = new ArrayList<>(exact);
		all.add(function);
		GeometryExportRequest strict = GeometryExportRequest.builder(0.001)
				.allowApproximation(true).allowPartialOutput(false)
				.addDefaultSemanticDomain(new GeometryExportRequest.SemanticDomain("d", -1, 1,
						true, true)).build();
		GeometryExportRequest sidecar = GeometryExportRequest.builder(0.001)
				.allowApproximation(true).allowPartialOutput(false).requestSidecar(true)
				.build();
		GeometryExportContext unspecified = GeometryExportContext.UNSPECIFIED;
		GeometryExportContext millimetres = GeometryExportContext.of(
				UnitState.of(UnitToken.MM, null, null), HiddenLayerSet.of(2), null);
		GeometryExportContext area = GeometryExportContext.of(UnitState.EMPTY,
				HiddenLayerSet.EMPTY, GeometryExportArea.explicit(
						GeometryExportArea.Producer.MANUAL, -3, 3, -3, 3, 1));
		List<Case> cases = new ArrayList<>();
		cases.add(new Case("exact-complete", exact, SelectionMode.COMPLETE_CONSTRUCTION,
				strict, unspecified));
		cases.add(new Case("exact-sidecar-requested", exact,
				SelectionMode.COMPLETE_CONSTRUCTION, sidecar, unspecified));
		cases.add(new Case("approximate-all", all, SelectionMode.COMPLETE_CONSTRUCTION, strict,
				unspecified));
		cases.add(new Case("selection", Arrays.asList(segment, function),
				SelectionMode.CURRENT_SELECTION, strict, unspecified));
		cases.add(new Case("mm-hidden-layer", exact, SelectionMode.COMPLETE_CONSTRUCTION,
				strict, millimetres));
		cases.add(new Case("export-area", all, SelectionMode.COMPLETE_CONSTRUCTION, strict,
				area));
		return cases;
	}

	/**
	 * @param service export service
	 * @param route preflight route
	 * @param cases pinned cases
	 * @return per case, the SHA-256 of the DXF bytes and of the sidecar bytes ("-" without)
	 */
	static Map<String, String> digests(GeometryExportService service, Route route,
			List<Case> cases) {
		DxfFidelityManifestWriter writer = new DxfFidelityManifestWriter(PROVENANCE);
		Map<String, String> digests = new LinkedHashMap<>();
		for (Case exportCase : cases) {
			GeometryExportPreflight preflight = route.preflight(service, exportCase);
			if (!preflight.isWritable()) {
				digests.put(exportCase.name, "not-writable");
				continue;
			}
			DxfEncodingResult encoding = service.encode(preflight);
			DxfPreparedOutput output = writer.prepare(preflight, encoding);
			digests.put(exportCase.name, sha256(output.getDxfBytes()) + " "
					+ (output.hasManifest() ? sha256(normalized(output.getManifest().getBytes()))
							: "-"));
		}
		return digests;
	}

	/**
	 * @param sidecar sidecar bytes
	 * @return the sidecar with every {@code source_revision} (derived from the random
	 *         {@code geocedgId}s of a fresh construction) set to 0
	 */
	static String normalized(byte[] sidecar) {
		return new String(sidecar, StandardCharsets.UTF_8)
				.replaceAll("\"source_revision\":[0-9]+", "\"source_revision\":0");
	}

	/**
	 * @param bytes bytes
	 * @return lowercase hexadecimal SHA-256
	 */
	static String sha256(byte[] bytes) {
		try {
			StringBuilder text = new StringBuilder();
			for (byte value : MessageDigest.getInstance("SHA-256").digest(bytes)) {
				text.append(String.format("%02x", value & 0xff));
			}
			return text.toString();
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException(exception);
		}
	}

	/**
	 * @param text text
	 * @return UTF-8 SHA-256
	 */
	static String sha256(String text) {
		return sha256(text.getBytes(StandardCharsets.UTF_8));
	}
}
