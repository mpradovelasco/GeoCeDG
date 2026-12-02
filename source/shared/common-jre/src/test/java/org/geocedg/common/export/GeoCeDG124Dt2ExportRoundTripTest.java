/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.reimport;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.stored;
import static org.geocedg.common.export.PreG9BMaintADxf0ExpTestSupport.preflight;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.geocedg.common.export.PreG9BMaintADxf0ExpFixtures.Store;
import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfFileProvenance;
import org.geocedg.common.importer.dxf.DxfImportLimits;
import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.DxfSplineReader;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geocedg.common.math.bspline.BSplineData;
import org.geogebra.common.AppCommonFactory;
import org.geogebra.common.BaseUnitTest;
import org.geogebra.common.jre.headless.AppCommon;
import org.junit.jupiter.api.Test;

/**
 * GeoCeDG 1.2.4, DT-2 (Gate A dossier section 10, V-1 and export): a reference admitted from an
 * AutoCAD file with flag 2 is exported with the flags that {@code cedg-reference-export/v1}
 * defines (never flag 2), and its re-import gives the same data. The GeoCeDG -> AutoCAD ->
 * GeoCeDG cycle that DT-2 broke now closes on the same curve.
 */
class GeoCeDG124Dt2ExportRoundTripTest extends BaseUnitTest {

	private static final String DIRECTORY = "/org/geocedg/common/importer/dxf/acad-2026/";

	private final GeometryExportService service = new GeometryExportService();

	@Override
	public AppCommon createAppCommon() {
		return AppCommonFactory.create(new AppConfigGeoCeDG(true));
	}

	private static List<DxfSplineReference> authentic(String name) throws IOException {
		byte[] bytes;
		try (InputStream input = GeoCeDG124Dt2ExportRoundTripTest.class
				.getResourceAsStream(DIRECTORY + name)) {
			assertNotNull(input, name);
			bytes = input.readAllBytes();
		}
		DxfImportReport report = DxfSplineReader.read(bytes, name, DxfAffineTransform.IDENTITY,
				DxfFileProvenance.UNSPECIFIED_MODEL_UNIT, DxfImportLimits.DEFAULT);
		assertEquals(List.of(), report.rejected(), name);
		return report.records();
	}

	/** @return the group-70 value of every SPLINE entity of an exported text, in order */
	private static List<Integer> splineFlags(String dxfText) {
		String[] lines = dxfText.replace("\r", "").split("\n");
		List<Integer> flags = new ArrayList<>();
		boolean inSpline = false;
		for (int i = 0; i + 1 < lines.length; i += 2) {
			int code = Integer.parseInt(lines[i].trim());
			String value = lines[i + 1].trim();
			if (code == 0) {
				inSpline = "SPLINE".equals(value);
			} else if (inSpline && code == 70) {
				flags.add(Integer.parseInt(value));
			}
		}
		return flags;
	}

	private static void assertSameData(BSplineData expected, BSplineData actual) {
		assertEquals(expected.degree(), actual.degree());
		assertArrayEquals(expected.knots(), actual.knots());
		assertArrayEquals(expected.xs(), actual.xs());
		assertArrayEquals(expected.ys(), actual.ys());
		for (int i = 0; i < expected.controlPointCount(); i++) {
			assertEquals(Double.doubleToRawLongBits(expected.weight(i)),
					Double.doubleToRawLongBits(actual.weight(i)), "w " + i);
		}
	}

	private void assertCycle(String file, int expectedFlags) throws IOException {
		for (DxfSplineReference record : authentic(file)) {
			GeometryExportPreflight prepared = preflight(service, Collections.emptyList(),
					GeometryExportContext.UNSPECIFIED, new Store().set(stored(1, record)),
					getConstruction(), Collections.emptyMap());
			assertTrue(prepared.isWritable(), file);
			String text = service.encode(prepared).getDxfText();
			List<Integer> flags = splineFlags(text);
			assertEquals(1, flags.size());
			assertEquals(0, flags.get(0) & 2, "the exporter never writes flag 2");
			assertEquals(expectedFlags, (int) flags.get(0), file);
			List<DxfSplineReference> again = reimport(text);
			assertEquals(1, again.size());
			assertEquals(record.dataDigest(), again.get(0).dataDigest(), file);
			assertSameData(record.data(), again.get(0).sourceData());
		}
	}

	@Test
	void autoCadSavedCircleIsExportedAsAClosedRationalSplineAndReimportedUnchanged()
			throws IOException {
		assertCycle("dt2-c1-circle9-flag13.acad2026-dxfout.dxf", 13);
	}

	@Test
	void autoCadSavedPolynomialAndCreatedSplinesAreExportedAsClosedPolynomials()
			throws IOException {
		assertCycle("dt2-x3-poly3-c1seam-flag9.acad2026-dxfout.dxf", 9);
		assertCycle("dt2-g-acad-created-closed.acad2026-dxfout.dxf", 9);
	}
}
