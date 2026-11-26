/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.export.PreG9BMaintADxf0ExpDesktopFixtures.id;
import static org.geocedg.desktop.export.PreG9BMaintADxf0ExpDesktopFixtures.record;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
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

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import org.geocedg.common.export.GeometryExportService;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.desktop.export.DxfPairedOutputWriter;
import org.geocedg.desktop.export.PreG9BMaintADxf0ExpDesktopFixtures;
import org.geocedg.desktop.export.PreG9BMaintADxf0ExpDesktopFixtures.Store;
import org.geogebra.desktop.CommandLineArguments;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.invocation.InvocationOnMock;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP, {@code cedg-reference-export/v1} sections 9.1 and 11, STAGE 1 with
 * an injected read-only store (the document store is wired when MAINT-A-DXF0-RC is integrated):
 * the option exists only in the extended paired-output flow and only with references; with the
 * option on, an empty construction population reaches the preflight and writes a DXF with only
 * the reference and its sidecar; with the option off, and in the legacy G5 flow, the empty
 * population guard, its message and its timing are the approved ones (RX-15 (e) on the
 * controller); the Review dialog changes the inclusion of this operation only.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class PreG9BMaintADxf0ExpControllerTest {

	private static final String EXTENDED_TITLE = "GeoCeDG extended DXF export";
	private static final String PREFLIGHT_TITLE = "GeoCeDG DXF preflight";
	private static final String EMPTY = "The selected export population is empty.";

	@TempDir
	Path temporary;

	private static Store quarterStore() {
		return new Store().set(DxfStoredReference.admitted(id(1),
				record(PreG9BMaintADxf0ExpDesktopFixtures.QUARTER, "q.dxf")));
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

	private static Object message(InvocationOnMock invocation) {
		return invocation.getArgument(1);
	}

	private static String title(InvocationOnMock invocation) {
		return invocation.getArgument(2);
	}

	@Test
	void optionOnEmptyPopulationReachesThePreflightAndWritesOnlyTheReference()
			throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		GeoCeDGDxfExportController controller = new GeoCeDGDxfExportController(app,
				new GeometryExportService(), null, null, quarterStore());
		List<String> titles = new ArrayList<>();
		List<String> summaries = new ArrayList<>();
		File target = temporary.resolve("only-references.dxf").toFile();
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
							JCheckBox include = find(message(invocation), JCheckBox.class,
									GeoCeDGDxfExportController.INCLUDE_REFERENCES_NAME);
							assertNotNull(include, "the option is offered");
							assertFalse(include.isSelected(), "off by default");
							include.setSelected(true);
							summaries.add(find(message(invocation), JLabel.class,
									GeoCeDGDxfExportController.REFERENCES_SUMMARY_NAME)
									.getText());
						}
						return JOptionPane.OK_OPTION;
					});
			controller.showExportDialog();
			dialogs.verify(() -> JOptionPane.showMessageDialog(any(), contains(EMPTY), any(),
					anyInt()), never());
		}
		assertEquals(List.of(EXTENDED_TITLE, PREFLIGHT_TITLE), titles);
		assertEquals(List.of("1 will be included · 0 are already represented by "
				+ "constructions and are not duplicated"), summaries);
		String dxf = Files.readString(target.toPath(), StandardCharsets.US_ASCII);
		assertTrue(dxf.contains("\r\n0\r\nSPLINE\r\n5\r\n100\r\n"), dxf);
		assertFalse(dxf.contains("LWPOLYLINE"));
		String sidecar = Files.readString(DxfPairedOutputWriter.manifestPath(target.toPath()),
				StandardCharsets.UTF_8);
		assertTrue(sidecar.contains("\"schema_version\":4,"));
		assertTrue(sidecar.contains("\"situation\":\"WRITTEN\""));
	}

	@Test
	void optionOffKeepsTheApprovedEmptyPopulationGuard() {
		AppGeoCeDG app = G9U1TestApp.create();
		GeoCeDGDxfExportController controller = new GeoCeDGDxfExportController(app,
				new GeometryExportService(), null, null, quarterStore());
		List<String> titles = new ArrayList<>();
		try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class)) {
			dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(),
					anyInt(), anyInt())).thenAnswer(invocation -> {
						titles.add(title(invocation));
						return titles.size() == 1 ? JOptionPane.OK_OPTION
								: JOptionPane.CANCEL_OPTION;
					});
			controller.showExportDialog();
			dialogs.verify(() -> JOptionPane.showMessageDialog(any(), any(), any(),
					anyInt()));
			dialogs.verify(() -> JOptionPane.showMessageDialog(any(), contains(EMPTY),
					any(), anyInt()));
		}
		assertEquals(List.of(EXTENDED_TITLE, EXTENDED_TITLE), titles,
				"the request dialog reopens, as approved; no preflight");
	}

	@Test
	void noReferencesMeansNoOption() {
		AppGeoCeDG app = G9U1TestApp.create();
		List<Object> panels = new ArrayList<>();
		for (GeoCeDGDxfExportController controller : new GeoCeDGDxfExportController[] {
			new GeoCeDGDxfExportController(app),
			new GeoCeDGDxfExportController(app, new GeometryExportService(), null, null,
					new Store())}) {
			try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class)) {
				dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(),
						anyInt(), anyInt())).thenAnswer(invocation -> {
							panels.add(message(invocation));
							return JOptionPane.CANCEL_OPTION;
						});
				controller.showExportDialog();
			}
		}
		assertEquals(2, panels.size());
		for (Object panel : panels) {
			assertNull(find(panel, JCheckBox.class,
					GeoCeDGDxfExportController.INCLUDE_REFERENCES_NAME));
		}
	}

	@Test
	void legacyFlowOffersNoOptionAndKeepsItsGuard() {
		AppGeoCeDG app = G9U1TestApp.withoutWindowDispatcher(new AppGeoCeDG(
				new CommandLineArguments(new String[] {"--silent",
					"--enableExtendedDxf=false"}), new JPanel()));
		app.setErrorDialogsActive(false);
		GeoCeDGDxfExportController controller = new GeoCeDGDxfExportController(app,
				new GeometryExportService(), null, null, quarterStore());
		List<Object> panels = new ArrayList<>();
		try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class)) {
			dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(),
					anyInt(), anyInt())).thenAnswer(invocation -> {
						panels.add(message(invocation));
						return JOptionPane.OK_OPTION;
					});
			controller.showExportDialog();
			dialogs.verify(() -> JOptionPane.showMessageDialog(any(), contains(EMPTY),
					any(), anyInt()));
		}
		assertEquals(1, panels.size());
		assertNull(find(panels.get(0), JCheckBox.class,
				GeoCeDGDxfExportController.INCLUDE_REFERENCES_NAME));
	}

	@Test
	void referencesOnlyWithNothingIncludedStatesBothPopulations() {
		AppGeoCeDG app = G9U1TestApp.create();
		GeoCeDGDxfExportController controller = new GeoCeDGDxfExportController(app,
				new GeometryExportService(), null, null, quarterStore());
		List<String> titles = new ArrayList<>();
		try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class)) {
			dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(),
					anyInt(), anyInt())).thenAnswer(invocation -> {
						titles.add(title(invocation));
						if (EXTENDED_TITLE.equals(title(invocation))) {
							find(message(invocation), JCheckBox.class,
									GeoCeDGDxfExportController.INCLUDE_REFERENCES_NAME)
									.setSelected(true);
							find(message(invocation), JButton.class,
									GeoCeDGDxfExportController.REVIEW_REFERENCES_NAME)
									.doClick();
							return JOptionPane.OK_OPTION;
						}
						if (GeoCeDGDxfExportController.REVIEW_TITLE.equals(
								title(invocation))) {
							Object[] content = (Object[]) message(invocation);
							JTable table = (JTable) ((JScrollPane) content[0]).getViewport()
									.getView();
							assertEquals(Boolean.TRUE, table.getValueAt(0, 3));
							assertEquals("No CeDG representation", table.getValueAt(0, 2));
							table.setValueAt(Boolean.FALSE, 0, 3);
							return JOptionPane.OK_OPTION;
						}
						return JOptionPane.CANCEL_OPTION;
					});
			controller.showExportDialog();
			dialogs.verify(() -> JOptionPane.showMessageDialog(any(), contains(
					GeoCeDGDxfExportController.EMPTY_BOTH_POPULATIONS), any(), anyInt()));
		}
		assertEquals(List.of(EXTENDED_TITLE, GeoCeDGDxfExportController.REVIEW_TITLE),
				titles, "no preflight dialog, no destination");
	}

	@Test
	void rx20ReviewShowsTheEnvelopeWarningWithoutChangingTheInclusion() {
		AppGeoCeDG app = G9U1TestApp.create();
		Store store = new Store().set(DxfStoredReference.admitted(id(1), record(
				PreG9BMaintADxf0ExpDesktopFixtures.QUARTER_TINY_WEIGHTS, "t.dxf")));
		GeoCeDGDxfExportController controller = new GeoCeDGDxfExportController(app,
				new GeometryExportService(), null, null, store);
		List<String> notices = new ArrayList<>();
		try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class)) {
			dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(),
					anyInt(), anyInt())).thenAnswer(invocation -> {
						if (EXTENDED_TITLE.equals(title(invocation))) {
							find(message(invocation), JCheckBox.class,
									GeoCeDGDxfExportController.INCLUDE_REFERENCES_NAME)
									.setSelected(true);
							find(message(invocation), JButton.class,
									GeoCeDGDxfExportController.REVIEW_REFERENCES_NAME)
									.doClick();
							return JOptionPane.CANCEL_OPTION;
						}
						Object[] content = (Object[]) message(invocation);
						JTable table = (JTable) ((JScrollPane) content[0]).getViewport()
								.getView();
						assertEquals(Boolean.TRUE, table.getValueAt(0, 3), "still included");
						notices.add(String.valueOf(table.getValueAt(0, 4)));
						notices.add(find(content[1], javax.swing.text.JTextComponent.class,
								null).getText());
						return JOptionPane.CANCEL_OPTION;
					});
			controller.showExportDialog();
		}
		assertEquals("Outside the tested AutoCAD 2026 envelope", notices.get(0));
		assertTrue(notices.get(1).contains("AUTOCAD_ENVELOPE_EXCEEDED (WEIGHT_BELOW_ENVELOPE "
				+ "WEIGHT[0] = 1.0E-9)"), notices.get(1));
		assertTrue(notices.get(1).contains("AutoCAD may reject this spline or the whole "
				+ "drawing, stop responding while opening it, or significantly change its "
				+ "geometry"), notices.get(1));
	}

	@Test
	void aNotWritableReferenceIsRejectedWithItsCause() {
		AppGeoCeDG app = G9U1TestApp.create();
		Store store = new Store().set(DxfStoredReference.admitted(id(1),
				record(PreG9BMaintADxf0ExpDesktopFixtures.SUBNORMAL, "e.dxf")));
		GeoCeDGDxfExportController controller = new GeoCeDGDxfExportController(app,
				new GeometryExportService(), null, null, store);
		List<Object> rejected = new ArrayList<>();
		try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class)) {
			dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(),
					anyInt(), anyInt())).thenAnswer(invocation -> {
						find(message(invocation), JCheckBox.class,
								GeoCeDGDxfExportController.INCLUDE_REFERENCES_NAME)
								.setSelected(true);
						return JOptionPane.OK_OPTION;
					});
			dialogs.when(() -> JOptionPane.showMessageDialog(any(), any(), anyString(),
					anyInt())).thenAnswer(invocation -> {
						rejected.add(message(invocation));
						return null;
					});
			controller.showExportDialog();
		}
		assertEquals(1, rejected.size());
		String text = String.valueOf(find(((Object[]) rejected.get(0))[1],
				javax.swing.text.JTextComponent.class, null).getText());
		assertTrue(text.contains("REJECTED"), text);
		assertTrue(text.contains("EXPONENT_NOT_PORTABLE: CONTROL_POINT_X[0] = 4.9E-324"), text);
	}
}
