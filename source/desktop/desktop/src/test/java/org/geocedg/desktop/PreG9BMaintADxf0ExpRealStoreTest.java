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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

import java.awt.Component;
import java.awt.Container;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.desktop.export.DxfPairedOutputWriter;
import org.geocedg.desktop.export.PreG9BMaintADxf0ExpDesktopFixtures;
import org.geogebra.desktop.CommandLineArguments;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.invocation.InvocationOnMock;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP STAGE 2, RX-15 (e) ({@code cedg-reference-export/v1} sections 9.1
 * and 11) through the real Desktop controller and the real document store of
 * {@code MAINT-A-DXF0-RC}: references imported by the real import action; an empty
 * {@code GeoElement} population (a document without objects, and an empty selection) in the
 * extended flow with the option on writes a DXF with only the reference and its sidecar; with
 * the option off, and in the legacy G5 flow (which offers no option), the approved message
 * «The selected export population is empty.» is shown at the same point and nothing is
 * written.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class PreG9BMaintADxf0ExpRealStoreTest {

	private static final String EXTENDED_TITLE = "GeoCeDG extended DXF export";
	private static final String EMPTY = "The selected export population is empty.";

	@TempDir
	Path temporary;

	private void importReference(AppGeoCeDG app) throws Exception {
		Path source = temporary.resolve("survey.dxf");
		Files.writeString(source, PreG9BMaintADxf0ExpDesktopFixtures.fileText(
				PreG9BMaintADxf0ExpDesktopFixtures.QUARTER), StandardCharsets.US_ASCII);
		app.getDxfReferenceImport().setPorts(host -> source.toFile(),
				(host, preview) -> DxfAffineTransform.IDENTITY,
				(host, title, text, details) -> { }, host -> { });
		assertNotNull(app.getDxfReferenceImport().importFile(source.toFile()));
		assertEquals(1, app.getDxfReferenceSession().size());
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

	private static String title(InvocationOnMock invocation) {
		return invocation.getArgument(2);
	}

	private void writesOnlyTheReference(AppGeoCeDG app, boolean selection, String fileName)
			throws Exception {
		GeoCeDGDxfExportController controller = new GeoCeDGDxfExportController(app);
		File target = temporary.resolve(fileName).toFile();
		List<String> titles = new ArrayList<>();
		try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class);
				MockedConstruction<JFileChooser> choosers = mockConstruction(
						JFileChooser.class, (chooser, context) -> {
							when(chooser.showSaveDialog(any())).thenReturn(
									JFileChooser.APPROVE_OPTION);
							when(chooser.getSelectedFile()).thenReturn(target);
						})) {
			dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(),
					anyInt(), anyInt())).thenAnswer(invocation -> {
						titles.add(title(invocation));
						if (EXTENDED_TITLE.equals(title(invocation))) {
							Object panel = invocation.getArgument(1);
							if (selection) {
								find(panel, JComboBox.class, null).setSelectedIndex(1);
							}
							find(panel, JCheckBox.class,
									GeoCeDGDxfExportController.INCLUDE_REFERENCES_NAME)
									.setSelected(true);
						}
						return JOptionPane.OK_OPTION;
					});
			controller.showExportDialog();
			dialogs.verify(() -> JOptionPane.showMessageDialog(any(), contains(EMPTY), any(),
					anyInt()), never());
		}
		assertEquals(List.of(EXTENDED_TITLE, "GeoCeDG DXF preflight"), titles);
		String dxf = Files.readString(target.toPath(), StandardCharsets.US_ASCII);
		assertTrue(dxf.contains("\r\n0\r\nSPLINE\r\n5\r\n100\r\n"), dxf);
		for (String type : new String[] {"POINT", "LINE", "CIRCLE", "LWPOLYLINE"}) {
			assertFalse(dxf.contains("\r\n0\r\n" + type + "\r\n"), type);
		}
		String sidecar = Files.readString(DxfPairedOutputWriter.manifestPath(target.toPath()),
				StandardCharsets.UTF_8);
		assertTrue(sidecar.contains("\"schema_version\":4,"));
		assertTrue(sidecar.contains("\"reference_id\":\""
				+ app.getDxfReferenceSession().entries().get(0).id().hex() + "\""));
		assertTrue(sidecar.contains("\"file_base_name\":\"survey.dxf\""));
	}

	@Test
	void extendedFlowOptionOnDocumentWithoutObjects() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		importReference(app);
		assertTrue(app.getKernel().getConstruction().getGeoSetConstructionOrder().isEmpty());
		assertSame(app.getDxfReferenceSession(),
				GeoCeDGDxfExportController.documentStore(app));
		writesOnlyTheReference(app, false, "document.dxf");
	}

	@Test
	void extendedFlowOptionOnEmptySelection() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		G9U1TestApp.eval(app, "A=(1,2)");
		app.getSelectionManager().clearSelectedGeos();
		importReference(app);
		writesOnlyTheReference(app, true, "selection.dxf");
	}

	@Test
	void extendedFlowOptionOffKeepsTheApprovedGuard() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		importReference(app);
		GeoCeDGDxfExportController controller = new GeoCeDGDxfExportController(app);
		List<Object> panels = new ArrayList<>();
		try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class)) {
			dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(),
					anyInt(), anyInt())).thenAnswer(invocation -> {
						panels.add(invocation.getArgument(1));
						return panels.size() == 1 ? JOptionPane.OK_OPTION
								: JOptionPane.CANCEL_OPTION;
					});
			controller.showExportDialog();
			dialogs.verify(() -> JOptionPane.showMessageDialog(any(), contains(EMPTY), any(),
					anyInt()));
		}
		assertEquals(2, panels.size(), "the request dialog reopens; no preflight");
		JCheckBox option = find(panels.get(0), JCheckBox.class,
				GeoCeDGDxfExportController.INCLUDE_REFERENCES_NAME);
		assertNotNull(option, "offered because the document has a reference");
		assertFalse(option.isSelected());
		try (java.util.stream.Stream<Path> files = Files.list(temporary)) {
			assertEquals(1, files.count(), "only the imported source file");
		}
	}

	@Test
	void legacyFlowOffersNoOptionAndKeepsItsGuard() throws Exception {
		AppGeoCeDG app = G9U1TestApp.withoutWindowDispatcher(new AppGeoCeDG(
				new CommandLineArguments(new String[] {"--silent",
					"--enableExtendedDxf=false"}), new JPanel()));
		app.setErrorDialogsActive(false);
		importReference(app);
		List<Object> panels = new ArrayList<>();
		try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class)) {
			dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(),
					anyInt(), anyInt())).thenAnswer(invocation -> {
						panels.add(invocation.getArgument(1));
						return JOptionPane.OK_OPTION;
					});
			new GeoCeDGDxfExportController(app).showExportDialog();
			dialogs.verify(() -> JOptionPane.showMessageDialog(any(), contains(EMPTY), any(),
					anyInt()));
		}
		assertEquals(1, panels.size());
		assertNull(find(panels.get(0), JCheckBox.class,
				GeoCeDGDxfExportController.INCLUDE_REFERENCES_NAME));
	}
}
