/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.annotation.CheckForNull;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfFileProvenance;
import org.geocedg.common.importer.dxf.DxfImportLimits;
import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.DxfReferenceExportPreference;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStoreException;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfSplineReader;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.batch.DxfBatchOptions;
import org.geocedg.common.kernel.units.UnitState;
import org.geocedg.common.kernel.units.UnitToken;

/**
 * PRE-G9B-MAINT-A-DXF0 action "Import DXF reference...": chooser, units and transformation
 * dialog, read-only import, report, and the reference manager. The DXF file is opened for
 * reading only. Nothing here touches {@code Construction}, its XML or its Undo history; since
 * PRE-G9B-MAINT-A-DXF0-RC the records go to the document store R-c, saved with the document.
 */
final class GeoCeDGDxfReferenceImport {

	/** Chooses the DXF file; {@code null} on cancellation. */
	interface Chooser {
		@CheckForNull File choose(AppGeoCeDG app);
	}

	/** Asks the explicit transformation after showing the units; {@code null} cancels. */
	interface TransformPrompt {
		@CheckForNull DxfAffineTransform ask(AppGeoCeDG app, DxfImportReport preview);
	}

	/**
	 * Shows a read-only text (report, inspector, messages): a compact text for ordinary use and,
	 * when present, a details text shown only on request (PRE-G9B-MAINT-A-DXF0-R1).
	 */
	interface Presenter {
		void show(AppGeoCeDG app, String title, String text, @CheckForNull String details);
	}

	/** Opens the reference manager. */
	interface Manager {
		void open(AppGeoCeDG app);
	}

	/**
	 * DXF-BATCH (DB-13): the mode choice after the transformation dialog, references only
	 * preselected; {@code null} cancels.
	 */
	interface ModePrompt {
		@CheckForNull DxfBatchOptions ask(AppGeoCeDG app, DxfImportReport report);
	}

	private final AppGeoCeDG app;
	private Chooser chooser = GeoCeDGDxfReferenceDialogs::chooseFile;
	private TransformPrompt transformPrompt = GeoCeDGDxfReferenceDialogs::askTransform;
	private Presenter presenter = GeoCeDGDxfReferenceDialogs::showText;
	private Manager manager = GeoCeDGDxfReferenceDialogs::openManager;
	private ModePrompt modePrompt = GeoCeDGDxfBatchDialogs::askOptions;
	private GeoCeDGDxfBatchController.Ui batchUi = GeoCeDGDxfBatchDialogs.SWING;
	private GeoCeDGDxfBatchTransaction.Faults batchFaults = GeoCeDGDxfBatchTransaction.Faults.NONE;
	private long sliceNanos = GeoCeDGDxfBatchController.DEFAULT_SLICE_NANOS;
	private GeoCeDGDxfBatchController lastBatch;

	GeoCeDGDxfReferenceImport(AppGeoCeDG app) {
		this.app = app;
	}

	/**
	 * Test seam of the DXF batch: mode prompt, interface ports, faults and slice budget.
	 *
	 * @param prompt mode prompt
	 * @param ui batch interface ports
	 * @param faults fault seam
	 * @param slice slice budget in nanoseconds
	 */
	void setBatchPorts(ModePrompt prompt, GeoCeDGDxfBatchController.Ui ui,
			GeoCeDGDxfBatchTransaction.Faults faults, long slice) {
		this.modePrompt = prompt;
		this.batchUi = ui;
		this.batchFaults = faults;
		this.sliceNanos = slice;
	}

	/** @return the last batch started from this flow, or null (tests) */
	@CheckForNull GeoCeDGDxfBatchController lastBatch() {
		return lastBatch;
	}

	void setPorts(Chooser chooser, TransformPrompt prompt, Presenter presenter,
			Manager manager) {
		this.chooser = chooser;
		this.transformPrompt = prompt;
		this.presenter = presenter;
		this.manager = manager;
		// the injected flow keeps the existing import: references only, no mode dialog
		this.modePrompt = (owner, report) -> DxfBatchOptions.defaults();
	}

	/**
	 * The menu action: import one file; afterwards (or when the chooser is cancelled while
	 * references exist) open the reference manager.
	 */
	void run() {
		File file = chooser.choose(app);
		GeoCeDGDxfBatchController before = lastBatch;
		if (file != null) {
			importFile(file);
		}
		if (lastBatch != before) {
			// a DXF batch runs as its own transaction: the manager is offered by its result
			return;
		}
		if (!app.getDxfReferenceSession().isEmpty()) {
			manager.open(app);
		}
	}

	/**
	 * PRE-G9B-MAINT-INTEROP-UX-R1 action "Manage DXF references...": opens the same reference
	 * manager for the current document, with or without references and without importing a
	 * file. Opening only reads the store and the construction.
	 */
	void manage() {
		manager.open(app);
	}

	/**
	 * Imports one file into the document store.
	 *
	 * @param file DXF file, only read
	 * @return the report shown to the user, or {@code null} when cancelled or unreadable
	 */
	@CheckForNull DxfImportReport importFile(File file) {
		String unit = documentUnit(app);
		DxfImportReport preview;
		byte[] bytes = null;
		try {
			Path path = file.toPath();
			if (Files.size(path) > DxfImportLimits.FILE_BYTES_MAX) {
				preview = DxfSplineReader.oversized(file.getName(), DxfAffineTransform.IDENTITY,
						unit);
			} else {
				bytes = Files.readAllBytes(path);
				preview = DxfSplineReader.read(bytes, file.getName(), DxfAffineTransform.IDENTITY,
						unit, DxfImportLimits.DEFAULT);
			}
		} catch (IOException exception) {
			presenter.show(app, app.layerText("DxfReference.Report.Title"),
					app.layerText("DxfReference.ReadFailed", file.getName(),
							String.valueOf(exception.getMessage())), null);
			return null;
		}
		if (preview.fileCause() != null || preview.records().isEmpty()) {
			presenter.show(app, app.layerText("DxfReference.Report.Title"),
					GeoCeDGDxfReferenceText.summary(app, preview),
					GeoCeDGDxfReferenceText.report(app, preview));
			return preview;
		}
		DxfAffineTransform transform = transformPrompt.ask(app, preview);
		if (transform == null) {
			return null;
		}
		DxfImportReport report = transform.isIdentity() ? preview
				: DxfSplineReader.read(bytes, file.getName(), transform, unit,
						DxfImportLimits.DEFAULT);
		// DXF-BATCH (cedg-dxf-batch-import/v1 section 6.1, DB-13): the mode choice; the
		// references-only mode is exactly the import below
		DxfBatchOptions options = modePrompt.ask(app, report);
		if (options == null) {
			return null;
		}
		if (options.mode() == DxfBatchOptions.Mode.REFERENCES_AND_CONSTRUCTIONS) {
			lastBatch = new GeoCeDGDxfBatchController(app, report, options, batchUi, batchFaults,
					sliceNanos);
			// section 15.2: a batch refused for memory offers the references-only import
			lastBatch.offerReferencesOnly(() -> importReferencesOnly(report));
			lastBatch.start();
			return report;
		}
		importReferencesOnly(report);
		return report;
	}

	/**
	 * The references-only import of a read and transformed file (DXF-BATCH mode
	 * {@code REFERENCES_ONLY}, exactly the PRE-G9B-MAINT-A-DXF0-RC import).
	 *
	 * @param report the read and transformed file
	 */
	void importReferencesOnly(DxfImportReport report) {
		// PRE-G9B-MAINT-A-DXF0-RC (cedg-reference-store/v1 sections 5.3, 6, 7): new ids, the
		// whole import checked against the string limit and the budget, rejected as a whole
		DxfReferenceStoreSnapshot before = app.getDxfReferenceSession().snapshot();
		List<DxfStoredReference> added;
		try {
			added = app.getDxfReferenceSession().addAll(report.records(),
					app.referenceStorePolicy());
		} catch (DxfReferenceStoreException rejection) {
			presenter.show(app, app.layerText("DxfReference.Report.Title"),
					GeoCeDGDxfReferenceText.importRejected(app, report, rejection),
					GeoCeDGDxfReferenceText.report(app, report));
			return;
		}
		presenter.show(app, app.layerText("DxfReference.Report.Title"),
				GeoCeDGDxfReferenceText.summary(app, report)
						+ GeoCeDGDxfReferenceText.sameDataNotices(app, before, added),
				GeoCeDGDxfReferenceText.report(app, report));
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-RC: renames a reference by identifier (store contract section 5.2
	 * items 6 and 8); {@code null} returns to the name derived from provenance.
	 *
	 * @return {@code null} when done, otherwise the localized refusal (nothing changed)
	 */
	static @CheckForNull String rename(AppGeoCeDG app, DxfReferenceId id, @CheckForNull String name) {
		try {
			app.getDxfReferenceSession().rename(id, name, app.referenceStorePolicy());
			return null;
		} catch (DxfReferenceStoreException rejection) {
			return refusal(app, rejection);
		}
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-RC: sets the persistent export preference by identifier (store
	 * contract section 5.2 item 7).
	 *
	 * @return {@code null} when done, otherwise the localized refusal (nothing changed)
	 */
	static @CheckForNull String setExportPreference(AppGeoCeDG app, DxfReferenceId id,
			DxfReferenceExportPreference preference) {
		try {
			app.getDxfReferenceSession().setExportPreference(id, preference,
					app.referenceStorePolicy());
			return null;
		} catch (DxfReferenceStoreException rejection) {
			return refusal(app, rejection);
		}
	}

	private static String refusal(AppGeoCeDG app, DxfReferenceStoreException rejection) {
		String text = app.layerText("DxfReference.ChangeRejected." + rejection.storeCause().name());
		return rejection.policy() == null ? text
				: text + "\n" + GeoCeDGDxfReferenceText.budget(app, rejection);
	}

	/** @return the document construction unit token, or {@code UNSPECIFIED_MODEL_UNIT} */
	static String documentUnit(AppGeoCeDG app) {
		UnitState state = app.getDocumentUnits().getState();
		UnitToken unit = state == null ? null : state.effectiveConstructionUnit();
		return unit == null ? DxfFileProvenance.UNSPECIFIED_MODEL_UNIT : unit.token();
	}

	Presenter presenter() {
		return presenter;
	}
}
