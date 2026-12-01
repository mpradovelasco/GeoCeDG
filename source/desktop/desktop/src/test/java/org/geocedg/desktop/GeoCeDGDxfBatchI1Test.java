/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.GeoCeDGDxfBatchI0Test.SMALL;
import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.P6;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfImportLimits;
import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.DxfReferenceStorePolicy;
import org.geocedg.common.importer.dxf.DxfSplineReader;
import org.geocedg.common.importer.dxf.approximation.DxfConversionCause;
import org.geocedg.common.importer.dxf.approximation.DxfConversionSessionReport;
import org.geocedg.common.importer.dxf.approximation.DxfReferenceConversionService;
import org.geocedg.common.importer.dxf.batch.DxfBatchCause;
import org.geocedg.common.importer.dxf.batch.DxfBatchEntity;
import org.geocedg.common.importer.dxf.batch.DxfBatchEstimate;
import org.geocedg.common.importer.dxf.batch.DxfBatchOutcome;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geogebra.common.gui.view.consprotocol.ConstructionProtocolNavigation;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.main.App;
import org.geogebra.common.plugin.EventListener;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * PRE-G9B-MAINT-A-DXF-BATCH I1 (contract {@code cedg-dxf-batch-import/v1}), level D: the items the
 * I0 reviews assigned to I1 — Construction Protocol playback (N3, section 5.3) and the reason and
 * projection of a new acceptance (S5, DB-32) — and the cases the coverage audit of I1 found
 * partial or absent: the report (BT-17, BT-31, section 14), the refusals with their counts and
 * offers (BT-21, BT-25, BT-28, section 15.2), the injected failures of steps 4 and 5, of the
 * recovery archive and of the refresh after the linearization point (BT-10, BT-11, BT-26, BT-33,
 * BT-50), nothing partial during the preparation (BT-47) and the oracle repeated after a later
 * action, an Undo and a Redo (matrix section 0).
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class GeoCeDGDxfBatchI1Test {
	private static final long ONE_ENTITY = 1L;

	/**
	 * N3: while a Construction Protocol playback runs the batch is refused before anything is
	 * shown or changed (the inherited player cannot be paused from outside); the navigation bars
	 * of a GeoCeDG document are the GeoCeDG subclass that exposes the playback state.
	 */
	@Test
	void aRunningPlaybackRefusesTheBatchBeforeAnyChange() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		ConstructionProtocolNavigation navigation = PreG9BR6PlusF3Fixtures.onEdt(
				() -> app.getGuiManager().getConstructionProtocolNavigation(App.VIEW_EUCLIDIAN));
		assertTrue(navigation instanceof GeoCeDGConstructionProtocolNavigation,
				String.valueOf(navigation));
		GeoCeDGConstructionProtocolNavigation bar =
				(GeoCeDGConstructionProtocolNavigation) navigation;
		assertFalse(bar.isPlaybackRunning());
		GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		setPlaying(bar, true);
		try {
			GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
			GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app, SMALL, "PB", ui,
					GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
			assertEquals(GeoCeDGDxfBatchController.State.REFUSED, controller.state());
			assertEquals(DxfBatchCause.BATCH_DOCUMENT_CHANGED, controller.cause());
			assertTrue(String.valueOf(controller.detail()).contains("playback"),
					String.valueOf(controller.detail()));
			assertEquals(0, ui.asks.get(), "refused before the estimate is shown");
			// author decision 2.1 of 2026-12-01: the result asks to stop the playback and retry
			assertTrue(controller.refusedForPlayback());
			String playback = app.layerText("DxfBatch.Refused.Playback");
			assertNotEquals("DxfBatch.Refused.Playback", playback, "localized text");
			String summary = PreG9BR6PlusF3Fixtures.onEdt(
					() -> GeoCeDGDxfBatchDialogs.summary(app, controller));
			assertTrue(summary.contains(playback), summary);
		} finally {
			setPlaying(bar, false);
		}
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		assertEquals(List.of(), before.diff(after));
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
		// without the playback the same batch runs
		GeoCeDGDxfBatchController normal = GeoCeDGDxfBatchI0Test.run(app, List.of(P6), "PN",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), GeoCeDGDxfBatchTransaction.Faults.NONE,
				ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, normal.state());
		assertFalse(normal.refusedForPlayback());
	}

	/**
	 * S5 (DB-32): a new acceptance during the confirmation carries the projected duration of
	 * the confirmation and the bound the user had accepted, and the dialog states them.
	 */
	@Test
	void aNewAcceptanceStatesItsReasonAndProjection() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live();
		GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app,
				GeoCeDGDxfBatchTestCorpus.repeat(30, P6), "S5", ui, slowConfirmation(),
				ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		assertTrue(ui.again.get() >= 1, "asked again: " + controller.log());
		DxfBatchEstimate first = ui.estimates.get(0);
		assertTrue(Double.isNaN(first.projectedSeconds()),
				"the first estimate is not a re-acceptance");
		DxfBatchEstimate later = ui.estimates.get(ui.estimates.size() - 1);
		assertFalse(Double.isNaN(later.projectedSeconds()));
		assertTrue(later.projectedSeconds() > later.previousHighSeconds(),
				"projected above the accepted bound");
		String reason = PreG9BR6PlusF3Fixtures.onEdt(
				() -> GeoCeDGDxfBatchDialogs.againText(app, later));
		assertTrue(reason.startsWith("The import is taking longer than accepted"), reason);
		assertFalse(reason.contains("%"), "both values substituted: " + reason);
	}

	/**
	 * BT-55: Cancel at a new acceptance during the confirmation leads to the complete rollback,
	 * and the oracle holds again after a later action, an Undo and a Redo (matrix section 0).
	 */
	@Test
	void cancelAtANewAcceptanceRestoresTheDocument() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)", "c=Circle(A,2)");
		GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
		ui.answerAgain = false;
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app,
				GeoCeDGDxfBatchTestCorpus.repeat(30, P6), "NA", ui, slowConfirmation(),
				ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.CANCELLED, controller.state(),
				controller.log().toString());
		assertTrue(ui.again.get() >= 1);
		assertTrue(ui.states.contains("RESTORING:0/0") || ui.states.stream()
				.anyMatch(state -> state.startsWith("RESTORING")), ui.states.toString());
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchI0Test.assertCompleteRestoration(before, after, controller);
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
		assertStableAfterLaterActionUndoAndRedo(app, before);
	}

	// ------------------------------------------------ report (section 14)

	/**
	 * BT-31, BT-17, section 14: the result states every entity (reference id and display name,
	 * outcome, cause, operation, parameters and measures as estimates), the aggregate (mode and
	 * parameters, counts by outcome and cause, terminal state, elapsed time per step, the import
	 * report) in English and Spanish, the notice SAME_DATA_AS_REFERENCE for equal data, and one
	 * summary line in the in-memory session report.
	 */
	@Test
	void theReportStatesEveryEntityInBothLanguagesWithOneSessionLine() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live();
		DxfImportReport earlier = PreG9BR6PlusF3Fixtures.onEdt(
				() -> GeoCeDGDxfBatchTestCorpus.read(app, List.of(P6), "SD"));
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getDxfReferenceSession().addAll(
				earlier.records(), app.referenceStorePolicy()));
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app, SMALL, "RP",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), GeoCeDGDxfBatchTransaction.Faults.NONE,
				ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		String summary = PreG9BR6PlusF3Fixtures.onEdt(
				() -> GeoCeDGDxfBatchDialogs.summary(app, controller));
		assertTrue(summary.startsWith("Import completed."), summary);
		assertTrue(summary.contains("Converted: 4. Approximated: 1. Kept as references: 2."),
				summary);
		assertEquals(1, occurrences(summary, "SAME_DATA_AS_REFERENCE"),
				"only the entity with the data of the earlier reference: " + summary);
		String details = PreG9BR6PlusF3Fixtures.onEdt(
				() -> GeoCeDGDxfBatchDialogs.details(app, controller));
		for (DxfBatchEntity entity : controller.entities()) {
			assertTrue(details.contains(entity.stored().id().hex()), "reference id");
			assertTrue(details.contains(GeoCeDGDxfReferenceText.displayName(entity.stored())),
					"display name");
			if (entity.curveLabel() != null) {
				assertTrue(details.contains("Construction: curve " + entity.curveLabel()));
			}
			if (entity.cause() != null) {
				assertTrue(details.contains("Cause: " + entity.cause().name()));
			}
		}
		for (String expected : List.of("Operation: EXACT_CONVERSION", "Operation: APPROXIMATION",
				"Point limit N_A: 128", "converted exactly: 4", "approximated: 1",
				"kept as a reference after a failure: 1", "Held-out estimate (ESTIMATED)",
				"Certified bound: NOT_COMPUTED", "Elapsed time (informative)",
				"confirmation slices (step 6)", "Terminal state: COMPLETED",
				"Import report of the file:")) {
			assertTrue(details.contains(expected), expected + " in\n" + details);
		}
		assertFalse(details.matches("(?s).*%[0-9].*"), "every argument substituted");
		String spanish = PreG9BR6PlusF3Fixtures.onEdt(() -> {
			app.setLanguage(Locale.forLanguageTag("es"));
			try {
				return GeoCeDGDxfBatchDialogs.summary(app, controller) + "\n"
						+ GeoCeDGDxfBatchDialogs.details(app, controller);
			} finally {
				app.setLanguage(Locale.ENGLISH);
			}
		});
		for (String expected : List.of("Importación completada.", "convertida de forma exacta: 4",
				"Tiempo transcurrido (informativo)", "porciones de confirmación (paso 6)",
				"Estado final: COMPLETED")) {
			assertTrue(spanish.contains(expected), expected + " in\n" + spanish);
		}
		assertFalse(spanish.matches("(?s).*%[0-9].*"), "every argument substituted");
		List<DxfConversionSessionReport.Item> items = app.getDxfConversion().getReport().items();
		List<String> lines = new ArrayList<>();
		for (DxfConversionSessionReport.Item item : items) {
			if (item.summary() != null) {
				lines.add(item.summary());
			}
		}
		assertEquals(1, lines.size(), "one summary line: " + lines);
		assertTrue(lines.get(0).contains("Import completed.") && lines.get(0).contains("RP"),
				lines.get(0));
		assertTrue(PreG9BR6PlusF3Fixtures.onEdt(() -> GeoCeDGDxfConversionText
				.sessionReportItems(app, items)).contains(lines.get(0)));
		// kept in memory only: the line lives in the A-DXF1 session report, which is never
		// saved and is discarded with the document (PreG9BMaintADxf1DesktopTest)
	}

	// ------------------------------------------------ refusals (section 15.2)

	/**
	 * BT-28, section 15.2, through the menu flow: a batch whose predicted memory is not
	 * available is refused before any change, with the counts and the offer «references only»,
	 * which imports the references of the same file.
	 */
	@Test
	void aMemoryRefusalStatesItsCountsAndOffersTheReferencesOnlyImport(@TempDir Path dir)
			throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		Path file = dir.resolve("memory.dxf");
		Files.writeString(file, GeoCeDGDxfBatchTestCorpus.dxf(SMALL, "MM"),
				StandardCharsets.US_ASCII);
		GeoCeDGDxfReferenceImport flow = new GeoCeDGDxfReferenceImport(app);
		List<String> shown = new CopyOnWriteArrayList<>();
		GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			flow.setPorts(owner -> null, (owner, preview) -> DxfAffineTransform.IDENTITY,
					(owner, title, text, details) -> shown.add(text), owner -> {
					});
			flow.setBatchPorts((owner, report) -> GeoCeDGDxfBatchI0Test.constructions(), ui,
					new GeoCeDGDxfBatchTransaction.Faults() {
						@Override
						public long availableMemory(long measured) {
							return 1;
						}
					}, ONE_ENTITY);
			flow.importFile(file.toFile());
		});
		GeoCeDGDxfBatchController controller = flow.lastBatch();
		assertNotNull(controller);
		assertEquals(GeoCeDGDxfBatchController.State.REFUSED, controller.state());
		assertEquals(DxfBatchCause.BATCH_MEMORY_LIMIT_EXCEEDED, controller.cause());
		assertEquals(0, ui.asks.get(), "refused before the acceptance");
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		assertEquals(List.of(), before.diff(after));
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
		String summary = PreG9BR6PlusF3Fixtures.onEdt(
				() -> GeoCeDGDxfBatchDialogs.summary(app, controller));
		for (String expected : List.of("Import refused (BATCH_MEMORY_LIMIT_EXCEEDED)",
				"7 admitted references", "available 0 MiB", "import the references only",
				"split the file")) {
			assertTrue(summary.contains(expected), expected + " in " + summary);
		}
		Runnable offer = controller.referencesOnlyOffer();
		assertNotNull(offer, "the references-only import is offered");
		PreG9BR6PlusF3Fixtures.onEdt(offer::run);
		assertEquals(SMALL.size(), app.getDxfReferenceSession().size());
		assertEquals(before.fields().get("constructionXml"),
				GeoCeDGDxfBatchI0Test.State.of(app).fields().get("constructionXml"),
				"references only: no construction");
		assertEquals(1, shown.size(), "the references-only report: " + shown);
	}

	/**
	 * BT-28 at step 5: the exact estimate refuses with nothing published; the auxiliary host
	 * is released and the counts are the exact ones.
	 */
	@Test
	void aMemoryRefusalAfterThePreparationChangesNothing() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		final GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		AtomicBoolean low = new AtomicBoolean();
		GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
		ui.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.PREPARING) {
				low.set(true);
			}
		};
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app, SMALL, "M5", ui,
				new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public long availableMemory(long measured) {
						return low.get() ? 1 : measured;
					}
				}, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.REFUSED, controller.state());
		assertEquals(DxfBatchCause.BATCH_MEMORY_LIMIT_EXCEEDED, controller.cause());
		assertFalse(controller.preparation().isOpen(), "helper released");
		assertNotNull(controller.refusedEstimate());
		assertEquals(controller.entities().stream().filter(DxfBatchEntity::isConstructible)
				.mapToLong(DxfBatchEntity::objectCount).sum(),
				controller.refusedEstimate().counts().batchObjectCount(), "the exact count");
		assertNull(controller.referencesOnlyOffer(), "no offer outside the import flow");
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchI0Test.assertCompleteRestoration(before, after, controller);
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
	}

	/**
	 * BT-21, section 15.2: a text of the drawing longer than 1 024 bytes and a store budget
	 * exceeded refuse the whole batch (never a prefix) with the rejection's counts and the offer
	 * to split the file (the references-only import would be refused for the same reason).
	 */
	@Test
	void aStringOrStoreLimitRefusesTheWholeBatchWithTheSplitOffer() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		final GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		String plain = GeoCeDGDxfBatchTestCorpus.dxf(List.of(P6, P6), "ST");
		String text = plain.replace("5\nST1000\n", "5\n" + "H".repeat(1025) + "\n");
		assertNotEquals(plain, text);
		DxfImportReport longText = PreG9BR6PlusF3Fixtures.onEdt(() -> DxfSplineReader.read(
				text.getBytes(StandardCharsets.US_ASCII), "st.dxf", DxfAffineTransform.IDENTITY,
				GeoCeDGDxfReferenceImport.documentUnit(app), DxfImportLimits.DEFAULT));
		assertEquals(2, longText.records().size(), "the reader admits; the store refuses");
		GeoCeDGDxfBatchController strings = start(app, longText,
				new GeoCeDGDxfBatchI0Test.RecordingUi(), GeoCeDGDxfBatchTransaction.Faults.NONE);
		assertEquals(GeoCeDGDxfBatchController.State.REFUSED, strings.state());
		assertEquals(DxfBatchCause.STRING_TOO_LONG, strings.cause());
		assertNotNull(strings.storeRejection());
		assertNull(strings.referencesOnlyOffer());
		String stringSummary = PreG9BR6PlusF3Fixtures.onEdt(
				() -> GeoCeDGDxfBatchDialogs.summary(app, strings));
		assertTrue(stringSummary.contains("STRING_TOO_LONG")
				&& stringSummary.contains("split the file"), stringSummary);
		AppConfigGeoCeDG config = (AppConfigGeoCeDG) app.getConfig();
		DxfReferenceStorePolicy previous = config.getReferenceStorePolicy();
		config.setReferenceStorePolicy(DxfReferenceStorePolicy.of(1, previous.maxValues()));
		try {
			GeoCeDGDxfBatchController budget = GeoCeDGDxfBatchI0Test.run(app, List.of(P6, P6),
					"SB", new GeoCeDGDxfBatchI0Test.RecordingUi(),
					GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
			assertEquals(GeoCeDGDxfBatchController.State.REFUSED, budget.state());
			assertEquals(DxfBatchCause.STORE_BUDGET_EXCEEDED, budget.cause());
			String budgetSummary = PreG9BR6PlusF3Fixtures.onEdt(
					() -> GeoCeDGDxfBatchDialogs.summary(app, budget));
			assertTrue(budgetSummary.contains("STORE_BUDGET_EXCEEDED")
					&& budgetSummary.contains("split the file"), budgetSummary);
		} finally {
			config.setReferenceStorePolicy(previous);
		}
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		assertEquals(List.of(), before.diff(after), "nothing admitted, no prefix");
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
	}

	/**
	 * BT-25: a file without admitted references. From the menu the reader's report is shown
	 * and no batch starts (the mode choice is never asked); a direct start is refused with
	 * {@code NO_ADMITTED_REFERENCES}. Nothing changes in either case.
	 */
	@Test
	void aFileWithoutAdmittedReferencesStartsNoBatch(@TempDir Path dir) throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		final GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		String empty = GeoCeDGDxfBatchTestCorpus.dxf(List.of(), "NO");
		Path file = dir.resolve("empty.dxf");
		Files.writeString(file, empty, StandardCharsets.US_ASCII);
		GeoCeDGDxfReferenceImport flow = new GeoCeDGDxfReferenceImport(app);
		List<String> shown = new CopyOnWriteArrayList<>();
		AtomicInteger modeAsked = new AtomicInteger();
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			flow.setPorts(owner -> null, (owner, preview) -> DxfAffineTransform.IDENTITY,
					(owner, title, text, details) -> shown.add(text), owner -> {
					});
			flow.setBatchPorts((owner, report) -> {
				modeAsked.incrementAndGet();
				return GeoCeDGDxfBatchI0Test.constructions();
			}, new GeoCeDGDxfBatchI0Test.RecordingUi(), GeoCeDGDxfBatchTransaction.Faults.NONE,
					ONE_ENTITY);
			flow.importFile(file.toFile());
		});
		assertNull(flow.lastBatch(), "no batch from the menu");
		assertEquals(0, modeAsked.get());
		assertEquals(1, shown.size(), "the reader's report");
		DxfImportReport none = PreG9BR6PlusF3Fixtures.onEdt(() -> DxfSplineReader.read(
				empty.getBytes(StandardCharsets.US_ASCII), "empty.dxf",
				DxfAffineTransform.IDENTITY, GeoCeDGDxfReferenceImport.documentUnit(app),
				DxfImportLimits.DEFAULT));
		GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
		GeoCeDGDxfBatchController direct = start(app, none, ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE);
		assertEquals(GeoCeDGDxfBatchController.State.REFUSED, direct.state());
		assertEquals(DxfBatchCause.NO_ADMITTED_REFERENCES, direct.cause());
		assertEquals(0, ui.asks.get());
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		assertEquals(List.of(), before.diff(after));
	}

	// ------------------------------------------------ injected failures

	/**
	 * BT-10, BT-26 (section 11.1): a persistence self-check failure and a rejected creation
	 * injected into the step-4 preparation keep those references with their typed cause;
	 * nothing of theirs reaches the live document and the other entities are confirmed.
	 * BT-47: nothing partial during the preparation — no document event, no store change and
	 * no Undo command in the live document before the confirmation.
	 */
	@Test
	void perEntityPreparationFailuresKeepTheReferenceAndTheBatchContinues() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		int objectsBefore = (Integer) before.fields().get("geos");
		AtomicInteger storeChanges = new AtomicInteger();
		AtomicInteger events = new AtomicInteger();
		AtomicBoolean confirming = new AtomicBoolean();
		List<String> partial = new CopyOnWriteArrayList<>();
		List<String> eventTypes = new CopyOnWriteArrayList<>();
		EventListener observer = event -> {
			if (!confirming.get()) {
				events.incrementAndGet();
				eventTypes.add(String.valueOf(event.type));
			}
		};
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			app.getDxfReferenceSession().addListener(() -> {
				if (!confirming.get()) {
					storeChanges.incrementAndGet();
				}
			});
			app.getEventDispatcher().addEventListener(observer);
		});
		GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
		ui.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.CONFIRMING) {
				confirming.set(true);
			} else if (!confirming.get()) {
				int objects = app.getKernel().getConstruction().getGeoSetConstructionOrder()
						.size();
				int commands = PreG9BR6PlusF3Fixtures.undo(app).getCommands().size();
				if (objects != objectsBefore || commands != before.commandCount()) {
					partial.add(state + " objects " + objects + " commands " + commands);
				}
			}
		};
		GeoCeDGDxfBatchController controller;
		try {
			controller = GeoCeDGDxfBatchI0Test.run(app, List.of(P6, P6, P6, P6), "PF", ui,
					new GeoCeDGDxfBatchTransaction.Faults() {
						@Override
						public DxfReferenceConversionService.CreationHook preparationHook() {
							return new DxfReferenceConversionService.CreationHook() {
								private int created;

								@Override
								public void afterObjectsCreated(List<GeoElement> objects) {
									created++;
									if (created == 3) {
										throw new IllegalStateException("injected rejection");
									}
								}

								@Override
								public boolean forceSelfCheckFailure() {
									return created == 2;
								}
							};
						}
					}, ONE_ENTITY);
		} finally {
			PreG9BR6PlusF3Fixtures.onEdt(
					() -> app.getEventDispatcher().removeEventListener(observer));
		}
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state(),
				String.valueOf(controller.detail()));
		List<DxfBatchEntity> entities = controller.entities();
		assertEquals(DxfBatchOutcome.CONVERTED, entities.get(0).outcome());
		assertEquals(DxfBatchOutcome.KEPT_AFTER_FAILURE, entities.get(1).outcome());
		assertEquals(DxfConversionCause.PERSISTENCE_NOT_EXACT, entities.get(1).cause());
		assertEquals(DxfBatchOutcome.KEPT_AFTER_FAILURE, entities.get(2).outcome());
		assertEquals(DxfConversionCause.CONSTRUCTION_REJECTED, entities.get(2).cause());
		assertEquals(DxfBatchOutcome.CONVERTED, entities.get(3).outcome());
		assertNull(entities.get(1).curveLabel());
		assertNull(entities.get(2).curveLabel());
		assertEquals(objectsBefore + 2 * (6 + 4), app.getKernel().getConstruction()
				.getGeoSetConstructionOrder().size(), "only the two confirmed constructions");
		assertEquals(4, app.getDxfReferenceSession().size(), "every reference kept");
		assertEquals(List.of(), partial, "nothing partial during the preparation");
		assertEquals(0, storeChanges.get(), "no store change before the confirmation");
		assertEquals(0, events.get(), "no document event before the confirmation: " + eventTypes);
	}

	/** BT-11: a global validation failure of step 5 refuses with nothing published. */
	@Test
	void aGlobalValidationFailureRefusesWithNothingPublished() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app, SMALL, "GV",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void beforeValidation(List<DxfBatchEntity> constructible) {
						DxfBatchEntity first = constructible.get(0);
						// an invalid (empty) provenance block
						first.prepared(first.definitionDigest(), List.of());
					}
				}, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.REFUSED, controller.state());
		assertEquals(DxfBatchCause.BATCH_VALIDATION_FAILED, controller.cause());
		assertFalse(controller.preparation().isOpen(), "helper released");
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchI0Test.assertCompleteRestoration(before, after, controller);
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
	}

	/** BT-33: a failure writing the recovery archive refuses before any mutation. */
	@Test
	void aRecoveryArchiveWriteFailureRefusesBeforeAnyMutation() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app, SMALL, "RW",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void beforeRecoveryWrite() {
						throw new IllegalStateException("injected archive write failure");
					}
				}, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.REFUSED, controller.state());
		assertEquals(DxfBatchCause.BATCH_RECOVERY_SNAPSHOT_FAILED, controller.cause());
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchI0Test.assertCompleteRestoration(before, after, controller);
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
	}

	/**
	 * BT-50 (c): an exception of the refresh that follows the attachment of the final history
	 * keeps the batch confirmed and is reported; Undo reverts the batch.
	 */
	@Test
	void aRefreshFailureAfterTheAttachmentKeepsTheBatchAndIsReported() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app, SMALL, "AR",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void afterAttachInstall() {
						throw new IllegalStateException("injected refresh failure");
					}
				}, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		assertEquals(DxfBatchCause.BATCH_INTERNAL_ERROR, controller.cause());
		assertTrue(String.valueOf(controller.detail()).contains("injected refresh failure"),
				String.valueOf(controller.detail()));
		String summary = PreG9BR6PlusF3Fixtures.onEdt(
				() -> GeoCeDGDxfBatchDialogs.summary(app, controller));
		assertTrue(summary.startsWith("Import completed, but an error occurred"), summary);
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		assertEquals(before.commandCount() + 1, after.commandCount(), "one Undo step");
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().undo());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertEquals(before.fields().get("constructionXml"),
				GeoCeDGDxfBatchI0Test.State.of(app).fields().get("constructionXml"));
		assertEquals(0, app.getDxfReferenceSession().size());
	}

	/**
	 * BT-50 (b), BT-53: a store that lands in the temporary history before the record (the
	 * temporary history is then not [temporary baseline, command]) rolls the batch back from
	 * the temporary baseline: the complete prior state, the oracle repeated after a later
	 * action, an Undo and a Redo.
	 */
	@Test
	void aStoreLandingInTheTemporaryHistoryRollsBackCompletely() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)", "B=(2,3)");
		GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app, SMALL, "TH",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void beforeRecord() throws java.io.IOException {
						PreG9BR6PlusF3Fixtures.undo(app).storeBatchCommand();
					}
				}, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.ROLLED_BACK, controller.state());
		assertEquals(DxfBatchCause.BATCH_CONFIRMATION_FAILED, controller.cause());
		assertTrue(String.valueOf(controller.detail()).contains("temporary history"),
				String.valueOf(controller.detail()));
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		GeoCeDGDxfBatchI0Test.assertCompleteRestoration(before, after, controller);
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
		assertStableAfterLaterActionUndoAndRedo(app, before);
	}

	// ------------------------------------------------ helpers

	/**
	 * Matrix section 0: after the declared state, a later action, its Undo and its Redo behave
	 * as on the prior document: the Undo returns exactly to the prior construction and store,
	 * the Redo to the state after the action.
	 */
	static void assertStableAfterLaterActionUndoAndRedo(AppGeoCeDG app,
			GeoCeDGDxfBatchI0Test.State before) throws Exception {
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			G9U1TestApp.eval(app, "Zlater=(7,7)");
			app.storeUndoInfo();
		});
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		GeoCeDGDxfBatchI0Test.State acted = GeoCeDGDxfBatchI0Test.State.of(app);
		assertEquals(before.commandCount() + 1, acted.commandCount(), "the action is one step");
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().undo());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		GeoCeDGDxfBatchI0Test.State undone = GeoCeDGDxfBatchI0Test.State.of(app);
		// (the automatic colour index is advanced by any native reload, an inherited effect of
		// the Undo itself, so it is not compared here)
		for (String key : List.of("constructionXml", "store", "storeSize", "archive", "cursor")) {
			assertEquals(before.fields().get(key), undone.fields().get(key), "Undo: " + key);
		}
		PreG9BR6PlusF3Fixtures.onEdt(() -> app.getKernel().redo());
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		GeoCeDGDxfBatchI0Test.State redone = GeoCeDGDxfBatchI0Test.State.of(app);
		for (String key : List.of("constructionXml", "storeSize", "cursor")) {
			assertEquals(acted.fields().get(key), redone.fields().get(key), "Redo: " + key);
		}
	}

	/** A confirmation far slower than estimated: every creation sleeps. */
	private static GeoCeDGDxfBatchTransaction.Faults slowConfirmation() {
		return new GeoCeDGDxfBatchTransaction.Faults() {
			@Override
			public void beforeCreate(int index) {
				PreG9BR6PlusF3Fixtures.sleep(150);
			}
		};
	}

	/** Starts a batch of a given report and waits for its terminal state. */
	static GeoCeDGDxfBatchController start(AppGeoCeDG app, DxfImportReport report,
			GeoCeDGDxfBatchI0Test.RecordingUi ui, GeoCeDGDxfBatchTransaction.Faults faults)
			throws Exception {
		GeoCeDGDxfBatchController controller = new GeoCeDGDxfBatchController(app, report,
				GeoCeDGDxfBatchI0Test.constructions(), ui, faults, ONE_ENTITY);
		PreG9BR6PlusF3Fixtures.onEdt(controller::start);
		assertTrue(controller.awaitTerminal(180), controller.log().toString());
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
		});
		GeoCeDGDxfBatchI0Test.awaitNoPendingStore(app);
		return controller;
	}

	private static int occurrences(String text, String part) {
		int count = 0;
		for (int i = text.indexOf(part); i >= 0; i = text.indexOf(part, i + 1)) {
			count++;
		}
		return count;
	}

	private static void setPlaying(ConstructionProtocolNavigation bar, boolean playing)
			throws ReflectiveOperationException {
		java.lang.reflect.Field field = ConstructionProtocolNavigation.class
				.getDeclaredField("isPlaying");
		field.setAccessible(true);
		field.setBoolean(bar, playing);
	}
}
