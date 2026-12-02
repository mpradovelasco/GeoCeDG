/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.batch.DxfBatchEntity;
import org.geocedg.common.importer.dxf.batch.DxfBatchOutcome;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * GeoCeDG 1.2.4, DT-2, case V-9 of the Gate A dossier: the automatic batch import
 * ({@code cedg-dxf-batch-import/v1}) of authentic AutoCAD 2026 files, started from the file on
 * disk through the same flow as the menu. With the published 1.2.3 reader these files had no
 * admitted reference (C1, X3) or lost two of their three splines (G), so the batch could not
 * start or could not take them (Gate A dossier section 6; the 1.2.3 reproduction is part of the
 * validation evidence). With amendment A-DT2-1 the batch runs and creates the constructions.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class GeoCeDG124Dt2BatchDesktopTest {
	private static final long ONE_ENTITY = 1L;
	private static final Path ACAD = repositoryRoot().resolve(Path.of("source", "shared",
			"common-jre", "src", "test", "resources", "org", "geocedg", "common", "importer",
			"dxf", "acad-2026"));
	private static final String C1_ORIGINAL_DATA_DIGEST =
			"5285b7741b79b7025c407d094454edf28866204794c045b9099d0b4a576945ac";

	private static Path repositoryRoot() {
		Path current = Path.of(System.getProperty("user.dir")).toAbsolutePath();
		while (current != null && !Files.isRegularFile(current.resolve("AGENTS.md"))) {
			current = current.getParent();
		}
		if (current == null) {
			throw new IllegalStateException("Repository root is unavailable");
		}
		return current;
	}

	/** Runs the menu flow on one authentic file with the batch mode chosen. */
	private static GeoCeDGDxfBatchController batch(AppGeoCeDG app, Path dir, String name)
			throws Exception {
		Path file = dir.resolve(name);
		Files.write(file, Files.readAllBytes(ACAD.resolve(name)));
		GeoCeDGDxfReferenceImport flow = new GeoCeDGDxfReferenceImport(app);
		List<String> shown = new CopyOnWriteArrayList<>();
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			flow.setPorts(owner -> null, (owner, preview) -> DxfAffineTransform.IDENTITY,
					(owner, title, text, details) -> shown.add(text), owner -> {
					});
			flow.setBatchPorts((owner, report) -> GeoCeDGDxfBatchI0Test.constructions(),
					new GeoCeDGDxfBatchI0Test.RecordingUi(),
					GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
			flow.importFile(file.toFile());
		});
		GeoCeDGDxfBatchController controller = flow.lastBatch();
		assertNotNull(controller, "a batch starts for " + name + "; reader report: " + shown);
		assertTrue(controller.awaitTerminal(180), controller.log().toString());
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
		});
		GeoCeDGDxfBatchI0Test.awaitNoPendingStore(app);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state(),
				controller.log().toString());
		assertNull(controller.cause());
		return controller;
	}

	@Test
	void autoCadSavedCircleRunsAsABatchAndKeepsTheOriginalData(@TempDir Path dir)
			throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live();
		GeoCeDGDxfBatchController controller = batch(app, dir,
				"dt2-c1-circle9-flag13.acad2026-dxfout.dxf");
		assertEquals(1, controller.entities().size());
		DxfBatchEntity circle = controller.entities().get(0);
		assertEquals(DxfBatchOutcome.APPROXIMATED, circle.outcome(),
				"a rational circle has no exact polynomial form; the batch approximates it");
		List<DxfStoredReference> stored = app.getDxfReferenceSession().entries();
		assertEquals(1, stored.size());
		assertEquals(C1_ORIGINAL_DATA_DIGEST, stored.get(0).reference().dataDigest());
	}

	@Test
	void autoCadSavedAndCreatedPolynomialSplinesAreConvertedExactly(@TempDir Path dir)
			throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live();
		List<DxfBatchOutcome> outcomes = new ArrayList<>();
		for (String name : List.of("dt2-x3-poly3-c1seam-flag9.acad2026-dxfout.dxf",
				"dt2-g-acad-created-closed.acad2026-dxfout.dxf")) {
			for (DxfBatchEntity entity : batch(app, dir, name).entities()) {
				outcomes.add(entity.outcome());
			}
		}
		assertEquals(List.of(DxfBatchOutcome.CONVERTED, DxfBatchOutcome.CONVERTED,
				DxfBatchOutcome.CONVERTED, DxfBatchOutcome.CONVERTED), outcomes,
				"X3, and the three closed cubics of G (the container, G3 and G5)");
		assertEquals(4, app.getDxfReferenceSession().size());
	}
}
