/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.approximation.DxfConversionCause;
import org.geocedg.common.importer.dxf.approximation.DxfConversionResult;
import org.geocedg.common.kernel.bspline.BSplineProvenanceApplicability;
import org.geocedg.common.kernel.bspline.BSplineProvenanceInspection;
import org.geocedg.common.math.bspline.BSplineFitMonitor;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.geos.GeoPoint;
import org.geogebra.desktop.main.undo.UndoManagerD;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * PRE-G9B-MAINT-A-DXF1 in the Desktop product ({@code dxf-spline-approximation.md} sections 9,
 * 13 and 14; matrix AP-1, AP-2, AP-3, AP-4, AP-6, AP-8, AP-10, SEP-7, SEP-8): references
 * imported into the document store and converted or approximated through the reference
 * manager controller (dialog, progress and messages replaced by ports), the proposal of
 * author decision AX-D6, the short state of a reference, the inspector text and advanced
 * report, the removal count of RC-22, one Undo step through the asynchronous Undo store, save
 * and reopen, a failed attempt leaving no trace, and the in-memory session report discarded
 * with the document.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class PreG9BMaintADxf1DesktopTest {

	@TempDir
	Path temporary;

	private final List<String> shown = new ArrayList<>();
	private final AtomicReference<GeoCeDGDxfConversion.Proposal> proposal =
			new AtomicReference<>();

	/** Imports the RC fixture (Q1 rational quarter, C1 polynomial cubic, N1 segment). */
	private void importReferences(AppGeoCeDG app) throws Exception {
		Path dxf = temporary.resolve("dxf1-references.dxf");
		Files.writeString(dxf, PreG9BMaintADxf0RcDesktopTest.dxf(), StandardCharsets.US_ASCII);
		app.getDxfReferenceImport().setPorts(host -> dxf.toFile(),
				(host, preview) -> DxfAffineTransform.IDENTITY,
				(host, title, text, details) -> { }, host -> { });
		assertNotNull(app.getDxfReferenceImport().importFile(dxf.toFile()));
	}

	/** Ports: the dialog accepts the proposal (or the given tolerance), progress is direct. */
	private void ports(AppGeoCeDG app, int degree, Double tolerance, boolean cancel) {
		app.getDxfConversion().setPorts((host, stored, offered) -> {
			proposal.set(offered);
			return new GeoCeDGDxfConversion.Parameters(degree,
					tolerance == null ? offered.tolerance : tolerance, 128);
		}, (host, job) -> job.apply(cancel ? () -> true : BSplineFitMonitor.NONE),
				(host, title, text, details) -> shown.add(text + "\n" + details));
	}

	private static DxfStoredReference reference(AppGeoCeDG app, String handle) {
		for (DxfStoredReference stored : app.getDxfReferenceSession().entries()) {
			if (stored.reference().handle().equals(handle)) {
				return stored;
			}
		}
		throw new AssertionError("no reference " + handle);
	}

	private static String constructionSection(AppGeoCeDG app) {
		return PreG9BMaintADxf0RcS0OpenRoutesTest.constructionSection(app.getXML());
	}

	@Test
	void ap1Ap4ConversionStateInspectorUndoAndRemovalCount() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		importReferences(app);
		UndoManagerD undo = PreG9BR6PlusA1LayerWorkspaceTest.undo(app);
		PreG9BR6PlusA1LayerWorkspaceTest.baseline(undo);
		ports(app, 3, null, false);
		DxfStoredReference cubic = reference(app, "C1");
		assertEquals("No CeDG representation", GeoCeDGDxfConversionText.state(app, cubic));
		DxfReferenceStoreSnapshot store = app.getDxfReferenceSession().snapshot();
		DxfConversionResult result = app.getDxfConversion().convert(cubic);
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertTrue(result.isSuccess(), result::toString);
		assertTrue(shown.get(0).startsWith("Exact conversion created"), shown.get(0));
		assertSame(store, app.getDxfReferenceSession().snapshot(), "the store is not written");
		assertEquals("Converted", GeoCeDGDxfConversionText.state(app, cubic));
		assertEquals(1, app.getDxfReferenceSession().derivedConstructionCount(cubic.id()),
				"RC-22: the removal confirmation names the derived construction");
		GeoElement curve = app.getKernel().lookupLabel(result.getCurveLabel());
		String inspector = GeoCeDGDefinitionInspector.inspectionText(app, curve);
		assertTrue(inspector.contains("Exact conversion of a DXF reference."), inspector);
		assertTrue(inspector.contains("Advanced report"), inspector);
		GeoPoint control = (GeoPoint) curve.getParentAlgorithm().getInput(0)
				.getParentAlgorithm().getInput(2);
		control.setCoords(control.getInhomX() + 0.5, control.getInhomY(), 1);
		control.updateCascade();
		PreG9BR6PlusF3Fixtures.store(app);
		assertEquals("Related construction modified",
				GeoCeDGDxfConversionText.state(app, cubic));
		inspector = GeoCeDGDefinitionInspector.inspectionText(app,
				app.getKernel().lookupLabel(result.getCurveLabel()));
		assertTrue(inspector.contains("Not applicable to the current definition"), inspector);
		undo.undo();
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertEquals("Converted", GeoCeDGDxfConversionText.state(app, cubic),
				"Undo restores applicability");
		undo.undo();
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertNull(app.getKernel().lookupLabel(result.getCurveLabel()),
				"one Undo step removes the creation");
		assertEquals("No CeDG representation", GeoCeDGDxfConversionText.state(app, cubic));
		undo.redo();
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertEquals("Converted", GeoCeDGDxfConversionText.state(app, cubic),
				"Redo restores the creation with its block");
	}

	@Test
	void ap2Ap6ApproximationWithTheAxD6ProposalPersists() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		importReferences(app);
		ports(app, 3, null, false);
		DxfStoredReference quarter = reference(app, "Q1");
		DxfConversionResult result = app.getDxfConversion().approximate(quarter);
		assertNotNull(result);
		assertTrue(result.isSuccess(), result::toString);
		assertEquals(Math.sqrt(2) * 1e-5, proposal.get().tolerance, 0.0,
				"AX-D6: max(10^-5 * D, 2 * eps_floor)");
		assertFalse(proposal.get().floorDecides);
		assertTrue(shown.get(0).contains("estimated on a held-out verification set"),
				shown.get(0));
		assertEquals("Approximated", GeoCeDGDxfConversionText.state(app, quarter));
		String inspector = GeoCeDGDefinitionInspector.inspectionText(app,
				app.getKernel().lookupLabel(result.getCurveLabel()));
		assertTrue(inspector.contains("Approximation of a DXF reference"), inspector);
		assertTrue(inspector.contains("Measures concern the approximation, not the reference."));
		Path file = temporary.resolve("approximated.cedg");
		assertTrue(app.saveGeoGebraFile(file.toFile()));
		AppGeoCeDG reopened = G9U1TestApp.create();
		assertTrue(reopened.loadFile(file.toFile(), false));
		DxfStoredReference again = reference(reopened, "Q1");
		assertEquals(quarter.id(), again.id());
		assertEquals("Approximated", GeoCeDGDxfConversionText.state(reopened, again));
		BSplineProvenanceInspection inspection = BSplineProvenanceInspection.ofElement(
				reopened.getKernel().lookupLabel(result.getCurveLabel()));
		assertEquals(BSplineProvenanceApplicability.APPLICABLE, inspection.getApplicability());
		assertTrue(reopened.getDxfConversion().getReport().entries().isEmpty(),
				"the session report is not saved");
	}

	@Test
	void ap3Ap8Sep7FailedAttemptsLeaveNoTrace() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		importReferences(app);
		app.setSaved();
		final String before = constructionSection(app);
		final DxfReferenceStoreSnapshot store = app.getDxfReferenceSession().snapshot();
		DxfStoredReference quarter = reference(app, "Q1");
		ports(app, 3, null, true);
		DxfConversionResult cancelled = app.getDxfConversion().approximate(quarter);
		assertEquals(DxfConversionCause.CANCELLED, cancelled.getCause());
		ports(app, 3, 1e-14, false);
		DxfConversionResult floor = app.getDxfConversion().approximate(quarter);
		assertEquals(DxfConversionCause.TOLERANCE_BELOW_NUMERICAL_FLOOR, floor.getCause());
		ports(app, 3, Double.NaN, false);
		assertEquals(DxfConversionCause.TOLERANCE_INVALID,
				app.getDxfConversion().approximate(quarter).getCause());
		assertEquals(DxfConversionCause.NOT_OFFERED,
				app.getDxfConversion().convert(quarter).getCause());
		assertEquals(before, constructionSection(app), "nothing created");
		assertTrue(app.isSaved(), "the document is not marked modified");
		assertSame(store, app.getDxfReferenceSession().snapshot(), "SEP-7: store unchanged");
		assertEquals("No CeDG representation", GeoCeDGDxfConversionText.state(app, quarter));
		assertTrue(shown.get(0).startsWith("Nothing was created (CANCELLED)"), shown.get(0));
		assertEquals(4, app.getDxfConversion().getReport().entries().size());
		String report = GeoCeDGDxfConversionText.sessionReport(app,
				app.getDxfConversion().getReport().entries());
		assertTrue(report.contains("TOLERANCE_BELOW_NUMERICAL_FLOOR"), report);
		assertTrue(app.clearConstruction(), "New on a saved document");
		assertTrue(app.getDxfConversion().getReport().entries().isEmpty(),
				"the session report is discarded with the document");
	}
}
