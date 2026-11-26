/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.G9U1TestApp.eval;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.STORE_ENTRY;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.entryNames;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfImportLimits;
import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStoreCodec;
import org.geocedg.common.importer.dxf.DxfReferenceStorePolicy;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfSplineReader;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geogebra.common.kernel.Kernel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * PRE-G9B-MAINT-A-DXF0-RC: the budget part of C-5 and RC-23 at the initial budget of
 * {@code cedg-reference-store/v1} section 5.3 (10 000 references, 1 500 000 values). A store
 * at the budget opens in the product, and the expert inspection gate, the angle-mode source
 * check, the expert worker transport and the recovery snapshot recognize and validate it
 * under the policy, without the 4 MiB refusal; one value above it is rejected with the
 * required values and accepted after an explicit increase. The full Open, Save and Reopen
 * cycle with its heap measurements is the C-4 harness, outside the JUnit suite.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class PreG9BMaintADxf0RcBudgetTest {
	private static final int REFERENCES = 10_000;

	@TempDir
	Path temporary;

	/** A degree-1 spline with 28 control points and {@code groups} normal groups. */
	static DxfSplineReference record(int groups) {
		StringBuilder dxf = new StringBuilder();
		String[] head = {"0", "SECTION", "2", "HEADER", "9", "$ACADVER", "1", "AC1015", "0",
			"ENDSEC", "0", "SECTION", "2", "ENTITIES", "0", "SPLINE", "5", "B1", "8", "BUDGET"};
		for (String line : head) {
			dxf.append(line).append('\n');
		}
		int[] codes = {230, 220, 210};
		for (int g = 0; g < groups; g++) {
			dxf.append(codes[g]).append("\n1.0\n");
		}
		int c = 28;
		dxf.append("70\n8\n71\n1\n72\n").append(c + 2).append("\n73\n").append(c)
				.append("\n74\n0\n");
		dxf.append("40\n0\n");
		for (int i = 0; i < c; i++) {
			dxf.append("40\n").append(i).append('\n');
		}
		dxf.append("40\n").append(c - 1).append('\n');
		for (int i = 0; i < c; i++) {
			dxf.append("10\n").append(i).append("\n20\n").append(i % 3).append("\n30\n0\n");
		}
		dxf.append("0\nENDSEC\n0\nEOF\n");
		DxfImportReport report = DxfSplineReader.read(dxf.toString().getBytes(
				StandardCharsets.US_ASCII), "budget.dxf", DxfAffineTransform.IDENTITY, "mm",
				DxfImportLimits.DEFAULT);
		assertNull(report.fileCause());
		return report.records().get(0);
	}

	/** 10 000 references of 150 values: exactly 1 500 000 values (section 5.2 item 12). */
	static DxfReferenceStoreSnapshot atBudget(int extraValues) {
		DxfSplineReference typical = record(1);
		assertEquals(150, DxfReferenceStoreCodec.values(typical));
		SecureRandom random = new SecureRandom();
		Set<DxfReferenceId> used = new HashSet<>();
		List<DxfStoredReference> stored = new ArrayList<>(REFERENCES);
		for (int i = 0; i < REFERENCES; i++) {
			DxfSplineReference reference = typical;
			if (extraValues == 1 && i == 0) {
				reference = record(0);
			} else if (extraValues == 1 && i == 1) {
				reference = record(3);
			}
			DxfReferenceId id = DxfReferenceId.mint(random, used::contains);
			used.add(id);
			stored.add(DxfStoredReference.admitted(id, reference));
		}
		return DxfReferenceStoreSnapshot.of(stored);
	}

	private Path documentWith(DxfReferenceStoreSnapshot store, String name) {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "T=(7,7)");
		author.getDxfReferenceSession().install(store);
		Path file = temporary.resolve(name);
		assertTrue(author.saveGeoGebraFile(file.toFile()), name);
		author.getDxfReferenceSession().clear();
		return file;
	}

	@Test
	void c5AStoreAtTheBudgetOpensAndEveryScannerValidatesIt() throws Exception {
		DxfReferenceStoreSnapshot store = atBudget(0);
		DxfReferenceStoreCodec.Usage usage = DxfReferenceStoreCodec.usage(store);
		assertEquals(REFERENCES, usage.references());
		assertEquals(1_500_000L, usage.values());
		assertTrue(usage.within(DxfReferenceStorePolicy.INITIAL), usage.toString());
		assertTrue(usage.bytes() > 4L * 1024 * 1024, "far above the former 4 MiB entry cap");
		Path file = documentWith(store, "c5-at-budget.cedg");
		byte[] archive = Files.readAllBytes(file);
		assertTrue(entryNames(archive).contains(STORE_ENTRY));

		// expert inspection gate: recognized, validated, not transported, loadable
		var inspection = GeoCeDGInspectionArchive.inspect(archive);
		assertTrue(inspection.loadable(), String.valueOf(inspection.findings()));
		assertEquals(GeoCeDGInspectionArchive.Disposition.OMITTED_TRANSPORT,
				inspection.entries().stream().filter(e -> STORE_ENTRY.equals(e.name()))
						.findFirst().orElseThrow().disposition());
		assertEquals(usage.bytes(), inspection.entries().stream()
				.filter(e -> STORE_ENTRY.equals(e.name())).findFirst().orElseThrow()
				.expandedBytes());
		assertTrue(GeoCeDGInspectionArchive.capture(file).loadable());
		// angle-mode source check of Insert File
		var angular = GeoCeDGAngularSourceArchive.inspect(archive, Kernel.ANGLE_RADIANT);
		assertEquals(GeoCeDGAngularSourceArchive.Status.ORDINARY, angular.status(),
				String.valueOf(angular.findings()));
		// expert worker transport
		assertEquals(archive.length, GeoCeDGExpertWorker.readBounded(file,
				GeoCeDGInspectionArchive.archiveLimit()).length);

		// the product opens it, and the recovery snapshot carries and validates it
		AppGeoCeDG app = G9U1TestApp.create();
		assertTrue(app.loadFile(file.toFile(), false));
		assertEquals(REFERENCES, app.getDxfReferenceSession().size());
		assertNotNull(app.getKernel().lookupLabel("T"));
		GeoCeDGRecoverySnapshot snapshot = GeoCeDGRecoverySnapshot.capture(app, "c5-budget");
		assertTrue(entryNames(snapshot.getArchive()).contains(STORE_ENTRY));
		snapshot.release();
		// the receiver gate inspects the live archive with the store
		assertTrue(GeoCeDGExpertIntegrity.receiverResources(app).containsKey(STORE_ENTRY));
		app.getDxfReferenceSession().clear();
	}

	@Test
	void rc23OneValueAboveTheBudgetIsRejectedAndAcceptedAfterAnIncrease() throws Exception {
		DxfReferenceStoreSnapshot over = atBudget(1);
		assertEquals(1_500_001L, DxfReferenceStoreCodec.usage(over).values());
		Path file;
		try (AutoCloseable seam = GeoCeDGDxfReferenceSession.useStationPolicyForTesting(
				DxfReferenceStorePolicy.of(REFERENCES, 1_500_001L))) {
			file = documentWith(over, "rc23-over-budget.cedg");
		}
		final byte[] onDisk = Files.readAllBytes(file);
		AppGeoCeDG app = G9U1TestApp.create();
		eval(app, "A=(1,2)");
		List<String> messages = new ArrayList<>();
		app.setUnitLoadErrorSink(messages::add);
		assertFalse(app.loadFile(file.toFile(), false));
		assertNotNull(app.getKernel().lookupLabel("A"), "the previous document stays");
		assertTrue(app.getDxfReferenceSession().isEmpty());
		assertEquals(1, messages.size());
		assertTrue(messages.get(0).contains("Required: 10000 references, 1500001 values"),
				messages.get(0));
		assertTrue(java.util.Arrays.equals(onDisk, Files.readAllBytes(file)), "never altered");
		assertFalse(GeoCeDGInspectionArchive.inspect(onDisk).loadable(),
				"the scanners apply the same policy");
		AppGeoCeDG raised;
		try (AutoCloseable seam = GeoCeDGDxfReferenceSession.useStationPolicyForTesting(
				DxfReferenceStorePolicy.resolve("10000,1500001", null))) {
			raised = G9U1TestApp.create();
		}
		assertTrue(raised.loadFile(file.toFile(), false), "after an explicit increase");
		assertEquals(REFERENCES, raised.getDxfReferenceSession().size());
		raised.getDxfReferenceSession().clear();
	}
}
