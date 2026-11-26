/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop.export;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfImportLimits;
import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshotProvider;
import org.geocedg.common.importer.dxf.DxfSplineReader;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP Desktop test fixtures: admitted records read from hand-written
 * source DXF text by the approved reader, synthetic identifiers and a read-only store provider
 * injected into the controller until the real store of the document is wired. Fixture values
 * only.
 */
public final class PreG9BMaintADxf0ExpDesktopFixtures {

	/** Quarter of the unit circle as a rational SPLINE (weights 1, sqrt(2)/2, 1). */
	public static final String QUARTER = "0\nSPLINE\n5\n2A\n100\nAcDbEntity\n8\nPLANO\n"
			+ "100\nAcDbSpline\n70\n12\n71\n2\n72\n6\n73\n3\n74\n0\n40\n0\n40\n0\n40\n0\n"
			+ "40\n1\n40\n1\n40\n1\n41\n1\n41\n" + Math.sqrt(0.5) + "\n41\n1\n"
			+ "10\n1\n20\n0\n30\n0\n10\n1\n20\n1\n30\n0\n10\n0\n20\n1\n30\n0\n";
	/** Degree-1 SPLINE whose first x has a three-digit exponent (RX-19). */
	public static final String SUBNORMAL = "0\nSPLINE\n5\n2B\n100\nAcDbEntity\n8\nPLANO\n"
			+ "100\nAcDbSpline\n70\n8\n71\n1\n72\n4\n73\n2\n74\n0\n40\n0\n40\n0\n40\n1\n40\n1\n"
			+ "10\n4.9E-324\n20\n0\n30\n0\n10\n1\n20\n1\n30\n0\n";

	/** The quarter with weights scaled by 1.0E-9: outside the AutoCAD envelope (RX-A1). */
	public static final String QUARTER_TINY_WEIGHTS = QUARTER
			.replace("41\n1\n41\n" + Math.sqrt(0.5) + "\n41\n1\n",
					"41\n1.0E-9\n41\n" + Math.sqrt(0.5) + "E-9\n41\n1.0E-9\n")
			.replace("5\n2A\n", "5\n2C\n");

	private PreG9BMaintADxf0ExpDesktopFixtures() {
	}

	/**
	 * @param entity SPLINE entity text with LF lines
	 * @param layerName non-ASCII-capable file name recorded as provenance
	 * @return the admitted record
	 */
	public static DxfSplineReference record(String entity, String layerName) {
		String text = fileText(entity);
		DxfImportReport report = DxfSplineReader.read(
				text.getBytes(StandardCharsets.ISO_8859_1), layerName,
				DxfAffineTransform.IDENTITY, "mm", DxfImportLimits.DEFAULT);
		if (report.fileCause() != null || report.records().size() != 1) {
			throw new IllegalArgumentException("fixture not admitted " + report.rejected());
		}
		return report.records().get(0);
	}

	/**
	 * @param entities SPLINE entity texts with LF lines
	 * @return a complete source DXF file (AC1015, millimetres)
	 */
	public static String fileText(String... entities) {
		return "0\nSECTION\n2\nHEADER\n9\n$ACADVER\n1\nAC1015\n9\n$INSUNITS\n70\n4\n"
				+ "0\nENDSEC\n0\nSECTION\n2\nENTITIES\n" + String.join("", entities)
				+ "0\nENDSEC\n0\nEOF\n";
	}

	/**
	 * @param n small ordinal
	 * @return synthetic identifier
	 */
	public static DxfReferenceId id(int n) {
		return DxfReferenceId.parse(String.format(Locale.ROOT, "%032x", n + 0xb0));
	}

	/** Read-only provider with a replaceable snapshot. */
	public static final class Store implements DxfReferenceStoreSnapshotProvider {
		private DxfReferenceStoreSnapshot snapshot = DxfReferenceStoreSnapshot.EMPTY;

		/**
		 * @param references stored references in list order
		 * @return this
		 */
		public Store set(DxfStoredReference... references) {
			snapshot = DxfReferenceStoreSnapshot.of(Arrays.asList(references));
			return this;
		}

		@Override
		public DxfReferenceStoreSnapshot snapshot() {
			return snapshot;
		}
	}
}
