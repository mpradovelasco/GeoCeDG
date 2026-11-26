/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.awt.Component;
import java.awt.Container;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import org.geocedg.common.export.DxfReferenceExportDiagnostic;
import org.geocedg.common.export.DxfReferenceResolver;
import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.approximation.DxfConversionCause;
import org.geocedg.common.importer.dxf.approximation.DxfConversionResult;
import org.geocedg.common.kernel.algos.AlgoSplineV2;
import org.geocedg.common.kernel.spatial.identity.SpatialRedefineAssessment;
import org.geocedg.common.math.bspline.BSplineFitMonitor;
import org.geocedg.desktop.export.DxfPairedOutputWriter;
import org.geogebra.common.kernel.commands.AlgebraProcessor;
import org.geogebra.common.kernel.commands.EvalInfo;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.geos.GeoPoint;
import org.geogebra.common.main.error.ErrorHelper;
import org.geogebra.common.util.InternalClipboard;
import org.geogebra.desktop.main.undo.UndoManagerD;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

/**
 * PRE-G9B-MAINT-A-DXF1, export cases RX-7 and RX-18 of the A-N2 matrix
 * ({@code cedg-reference-export/v1} sections 6.5 and 6.6) with real derived constructions
 * created by the conversion service and resolved by the single resolver of the export
 * ({@code DxfReferenceResolver}); the export itself runs through the real Desktop controller
 * of {@code MAINT-A-DXF0-EXP} and its sidecar. Every state is recomputed from
 * {@code Construction} and the store at each step; nothing is stored.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class PreG9BMaintADxf1ExportTransitionsTest {
	private static final String EXTENDED_TITLE = "GeoCeDG extended DXF export";

	@TempDir
	Path temporary;

	private int exports;

	private Path dxfFile() throws Exception {
		Path dxf = temporary.resolve("rx-references.dxf");
		if (!Files.exists(dxf)) {
			Files.writeString(dxf, PreG9BMaintADxf0RcDesktopTest.dxf(),
					StandardCharsets.US_ASCII);
		}
		return dxf;
	}

	private void importReferences(AppGeoCeDG app) throws Exception {
		Path dxf = dxfFile();
		app.getDxfReferenceImport().setPorts(host -> dxf.toFile(),
				(host, preview) -> DxfAffineTransform.IDENTITY,
				(host, title, text, details) -> { }, host -> { });
		assertNotNull(app.getDxfReferenceImport().importFile(dxf.toFile()));
	}

	private static void ports(AppGeoCeDG app, double tolerance) {
		app.getDxfConversion().setPorts((host, stored, offered) ->
				new GeoCeDGDxfConversion.Parameters(3, tolerance > 0 ? tolerance
						: offered.tolerance, 128),
				(host, job) -> job.apply(BSplineFitMonitor.NONE),
				(host, title, text, details) -> { });
	}

	private static DxfStoredReference reference(AppGeoCeDG app, String handle) {
		for (DxfStoredReference stored : app.getDxfReferenceSession().entries()) {
			if (stored.reference().handle().equals(handle)) {
				return stored;
			}
		}
		throw new AssertionError("no reference " + handle);
	}

	private static DxfReferenceResolver.Resolution resolution(AppGeoCeDG app,
			DxfStoredReference stored) {
		for (DxfReferenceResolver.Resolution resolution : resolve(app).getResolutions()) {
			if (resolution.getReference().id().equals(stored.id())) {
				return resolution;
			}
		}
		throw new AssertionError("not resolved " + stored.id());
	}

	private static DxfReferenceResolver.Result resolve(AppGeoCeDG app) {
		return DxfReferenceResolver.resolve(app.getDxfReferenceSession().snapshot(),
				DxfReferenceResolver.observe(app.getKernel().getConstruction()), null);
	}

	private static DxfReferenceResolver.State state(AppGeoCeDG app, DxfStoredReference stored) {
		return resolution(app, stored).getState();
	}

	private static <T extends Component> T find(Object root, Class<T> type, String name) {
		if (!(root instanceof Component)) {
			return null;
		}
		Component component = (Component) root;
		if (type.isInstance(component) && (name == null || name.equals(component.getName()))) {
			return type.cast(component);
		}
		if (component instanceof Container) {
			for (Component child : ((Container) component).getComponents()) {
				T found = find(child, type, name);
				if (found != null) {
					return found;
				}
			}
		}
		return null;
	}

	/** Exports with the references option on through the real controller; returns the sidecar. */
	private String export(AppGeoCeDG app) throws Exception {
		File target = temporary.resolve("export-" + (++exports) + ".dxf").toFile();
		try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class);
				MockedConstruction<JFileChooser> choosers = mockConstruction(
						JFileChooser.class, (chooser, context) -> {
							when(chooser.showSaveDialog(any())).thenReturn(
									JFileChooser.APPROVE_OPTION);
							when(chooser.getSelectedFile()).thenReturn(target);
						})) {
			dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(),
					anyInt(), anyInt())).thenAnswer(invocation -> {
						if (EXTENDED_TITLE.equals(invocation.getArgument(2))) {
							find(invocation.getArgument(1), JCheckBox.class,
									GeoCeDGDxfExportController.INCLUDE_REFERENCES_NAME)
									.setSelected(true);
						}
						return JOptionPane.OK_OPTION;
					});
			new GeoCeDGDxfExportController(app).showExportDialog();
		}
		assertTrue(target.exists(), "the DXF was written");
		return Files.readString(DxfPairedOutputWriter.manifestPath(target.toPath()),
				StandardCharsets.UTF_8);
	}

	/** @return the state the sidecar records for one reference */
	private static String sidecarState(String sidecar, DxfStoredReference stored) {
		int at = sidecar.indexOf("\"reference_id\":\"" + stored.id().hex() + "\"");
		assertTrue(at >= 0, sidecar);
		Matcher matcher = Pattern.compile("\"state\":\"([A-Z_]+)\"").matcher(sidecar);
		assertTrue(matcher.find(at), sidecar);
		return matcher.group(1);
	}

	private static int includedCount(String sidecar) {
		Matcher matcher = Pattern.compile("\"included\":(\\d+)").matcher(sidecar);
		assertTrue(matcher.find(), sidecar);
		return Integer.parseInt(matcher.group(1));
	}

	private static void paste(AppGeoCeDG target, String clipboard) {
		int separator = clipboard.indexOf('\n');
		List<String> labels = new ArrayList<>(List.of(clipboard.substring(0, separator)
				.split(" ")));
		InternalClipboard.pasteGeoGebraXMLInternal(target, labels,
				clipboard.substring(separator));
	}

	@Test
	void rx7TransitionsOfSection66WithRealConstructions() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		importReferences(app);
		UndoManagerD undo = PreG9BR6PlusA1LayerWorkspaceTest.undo(app);
		PreG9BR6PlusA1LayerWorkspaceTest.baseline(undo);
		ports(app, 0);
		DxfStoredReference cubic = reference(app, "C1");
		String initial = export(app);
		assertEquals("NO_CEDG_REPRESENTATION", sidecarState(initial, cubic), "import");
		int included = includedCount(initial);

		// A-DXF1 creates a conversion: represented, excluded by default
		DxfConversionResult result = app.getDxfConversion().convert(cubic);
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertTrue(result.isSuccess(), result::toString);
		String converted = export(app);
		assertEquals("REPRESENTED_EXACT", sidecarState(converted, cubic));
		assertEquals(included - 1, includedCount(converted), "the reference is excluded");

		// modify: related construction modified, included again; exact return: represented
		GeoPoint control = (GeoPoint) app.getKernel().lookupLabel(result.getCurveLabel())
				.getParentAlgorithm().getInput(0).getParentAlgorithm().getInput(1);
		double x = control.getInhomX();
		double y = control.getInhomY();
		control.setCoords(x + 0.25, y, 1);
		control.updateCascade();
		PreG9BR6PlusF3Fixtures.store(app);
		String modified = export(app);
		assertEquals("RELATED_CONSTRUCTION_MODIFIED", sidecarState(modified, cubic));
		assertEquals(included, includedCount(modified), "D-R1-6: included");
		control = (GeoPoint) app.getKernel().lookupLabel(control.getLabelSimple());
		control.setCoords(x, y, 1);
		control.updateCascade();
		PreG9BR6PlusF3Fixtures.store(app);
		assertEquals(DxfReferenceResolver.State.REPRESENTED_EXACT, state(app, cubic),
				"an exact return represents it again");

		// Undo of the creation and Redo
		undo.undo();
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		undo.undo();
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		undo.undo();
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertEquals(DxfReferenceResolver.State.NO_CEDG_REPRESENTATION, state(app, cubic),
				"Undo of the creation");
		undo.redo();
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertEquals(DxfReferenceResolver.State.REPRESENTED_EXACT, state(app, cubic), "Redo");

		// copy in the same document: the copy keeps the block and also represents it
		GeoElement curve = app.getKernel().lookupLabel(result.getCurveLabel());
		String clipboard = InternalClipboard.getTextToSave(app,
				Collections.singletonList(curve), text -> text);
		paste(app, clipboard);
		assertEquals(2, GeoCeDGDxfConversionText.namingCount(app, cubic.id().hex()));
		assertEquals(2, resolution(app, cubic).getRepresenting().size());

		// paste into another document: an orphan there, no reference affected
		AppGeoCeDG other = G9U1TestApp.create();
		paste(other, clipboard);
		DxfReferenceResolver.Result elsewhere = resolve(other);
		assertTrue(elsewhere.getResolutions().isEmpty());
		assertEquals(1, elsewhere.getOrphans().size(), "ORPHAN_REFERENCE_PROVENANCE there");

		// delete the original: the copy still represents; redefine the copy into another
		// family: no representation remains
		app.getKernel().lookupLabel(result.getCurveLabel()).remove();
		assertEquals(DxfReferenceResolver.State.REPRESENTED_EXACT, state(app, cubic));
		GeoElement copy = null;
		for (GeoElement geo : app.getKernel().getConstruction().getGeoSetConstructionOrder()) {
			if (geo.getParentAlgorithm() instanceof org.geocedg.common.kernel.algos.AlgoBSpline) {
				copy = geo;
			}
		}
		assertNotNull(copy);
		String list = copy.getParentAlgorithm().getInput(0).getLabelSimple();
		EvalInfo info = new EvalInfo(true, true).withSymbolicMode(
				AlgebraProcessor.getRedefinitionMode(copy, app.getKernel()))
				.withLabelRedefinitionAllowedFor(copy.getLabelSimple()).withSymbolic(true)
				.withSliders(true).withSpatialReplacementOperation();
		String label = copy.getLabelSimple();
		// headless: the explicit replacement is chosen without the modal presentation
		app.setSpatialRedefinePresentation(new GeoCeDGSpatialRedefineFrontend.Presentation() {
			@Override
			public boolean confirmLegacy(SpatialRedefineAssessment assessment) {
				return true;
			}

			@Override
			public void showUnavailable(SpatialRedefineAssessment assessment) {
				throw new AssertionError("unavailable redefine: " + assessment);
			}

			@Override
			public void showStaleAssessment() {
				throw new AssertionError("stale redefine assessment");
			}

			@Override
			public GeoCeDGSpatialRedefineFrontend.ContractChoice chooseContractChange(
					SpatialRedefineAssessment assessment) {
				return GeoCeDGSpatialRedefineFrontend.ContractChoice.EXPLICIT_REPLACEMENT;
			}
		});
		app.getKernel().getAlgebraProcessor().changeGeoElementNoExceptionHandling(copy,
				"SplineV2(" + list + ",3)", info, false, ignored -> { }, ErrorHelper.silent());
		assertTrue(app.getKernel().lookupLabel(label).getParentAlgorithm()
				instanceof AlgoSplineV2);
		assertEquals(DxfReferenceResolver.State.NO_CEDG_REPRESENTATION, state(app, cubic),
				"redefinition into another family drops the block");

		// a new conversion, then remove the reference: the construction becomes an orphan
		DxfConversionResult again = app.getDxfConversion().convert(cubic);
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertTrue(again.isSuccess(), again::toString);
		assertEquals(DxfReferenceResolver.State.REPRESENTED_EXACT, state(app, cubic));

		// save, reopen and Save As keep the recomputed states
		Path file = temporary.resolve("rx7.cedg");
		assertTrue(app.saveGeoGebraFile(file.toFile()));
		AppGeoCeDG reopened = G9U1TestApp.create();
		assertTrue(reopened.loadFile(file.toFile(), false));
		DxfStoredReference reopenedCubic = reference(reopened, "C1");
		assertEquals(DxfReferenceResolver.State.REPRESENTED_EXACT,
				state(reopened, reopenedCubic), "reopen");
		Path saveAs = temporary.resolve("rx7-copy.cedg");
		assertTrue(reopened.saveGeoGebraFile(saveAs.toFile()));
		AppGeoCeDG savedAs = G9U1TestApp.create();
		assertTrue(savedAs.loadFile(saveAs.toFile(), false));
		assertEquals(DxfReferenceResolver.State.REPRESENTED_EXACT,
				state(savedAs, reference(savedAs, "C1")), "Save As");

		// reimport the same file: a new reference r' without representation, never linked by
		// data; r keeps its state
		importReferences(reopened);
		List<DxfReferenceResolver.Resolution> sameHandle = new ArrayList<>();
		for (DxfReferenceResolver.Resolution resolution : resolve(reopened).getResolutions()) {
			if (resolution.getReference().reference().handle().equals("C1")) {
				sameHandle.add(resolution);
			}
		}
		assertEquals(2, sameHandle.size());
		assertEquals(DxfReferenceResolver.State.REPRESENTED_EXACT,
				sameHandle.get(0).getState());
		assertEquals(DxfReferenceResolver.State.NO_CEDG_REPRESENTATION,
				sameHandle.get(1).getState(), "case 7: the reimport is not represented");
		assertTrue(sameHandle.get(1).getDiagnostics().contains(
				DxfReferenceExportDiagnostic.Code.SAME_DATA_AS_REFERENCE));

		// remove the reference: the construction keeps its block and becomes an orphan
		reopened.getDxfReferenceSession().remove(reopenedCubic.id());
		assertTrue(reopened.getKernel().lookupLabel(again.getCurveLabel()).isDefined());
		assertEquals(1, resolve(reopened).getOrphans().size(), "orphan provenance");
	}

	@Test
	void rx18FailedApproximationLeavesNoStateAfterSaveAndReopen() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		importReferences(app);
		DxfStoredReference quarter = reference(app, "Q1");
		ports(app, 1e-14);
		DxfConversionResult failed = app.getDxfConversion().approximate(quarter);
		assertEquals(DxfConversionCause.TOLERANCE_BELOW_NUMERICAL_FLOOR, failed.getCause());
		ports(app, 1e-12);
		DxfConversionResult limited = app.getDxfConversion().approximate(quarter);
		assertTrue(!limited.isSuccess(), limited::toString);
		DxfReferenceStoreSnapshot store = app.getDxfReferenceSession().snapshot();
		assertEquals(DxfReferenceResolver.State.NO_CEDG_REPRESENTATION, state(app, quarter));
		assertTrue(resolution(app, quarter).isIncluded(), "case 6: included by default");
		Path file = temporary.resolve("rx18.cedg");
		assertTrue(app.saveGeoGebraFile(file.toFile()));
		AppGeoCeDG reopened = G9U1TestApp.create();
		assertTrue(reopened.loadFile(file.toFile(), false));
		DxfStoredReference again = reference(reopened, "Q1");
		assertEquals(store.find(quarter.id()).reference().dataDigest(),
				again.reference().dataDigest());
		String sidecar = export(reopened);
		assertEquals("NO_CEDG_REPRESENTATION", sidecarState(sidecar, again),
				"no failure state survives");
		assertTrue(reopened.getDxfConversion().getReport().entries().isEmpty());
	}
}
