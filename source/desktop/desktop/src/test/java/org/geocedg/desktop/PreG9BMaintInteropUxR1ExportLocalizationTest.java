/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.export.PreG9BMaintADxf0ExpDesktopFixtures.id;
import static org.geocedg.desktop.export.PreG9BMaintADxf0ExpDesktopFixtures.record;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.text.JTextComponent;

import org.geocedg.common.export.DxfReferenceAutoCadEnvelope;
import org.geocedg.common.export.DxfReferenceResolver;
import org.geocedg.common.export.GeometryExportService;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.desktop.export.DxfPairedOutputWriter;
import org.geocedg.desktop.export.PreG9BMaintADxf0ExpDesktopFixtures;
import org.geocedg.desktop.export.PreG9BMaintADxf0ExpDesktopFixtures.Store;
import org.geogebra.common.move.ggtapi.models.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.invocation.InvocationOnMock;

/**
 * PRE-G9B-MAINT-INTEROP-UX-R1 (author instruction of 2026-11-27, Encargo A section 6.2, debt
 * D2): the visible texts of the imported-reference option of the DXF export («Include
 * imported DXF references», the summary line, «Review…» and its window, the notices, the
 * references-only message and the reference part of the report) come from the product
 * profile in English and Spanish. English is byte-identical to the texts approved by
 * {@code cedg-reference-export/v1} sections 11 and 12.4 item 4 (the sidecar keeps the English
 * warning of {@link DxfReferenceAutoCadEnvelope#message(List)}); codes, conditions, counts,
 * identifiers and inclusion semantics do not change with the language.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class PreG9BMaintInteropUxR1ExportLocalizationTest {

	private static final String EXTENDED_TITLE = "GeoCeDG extended DXF export";
	/** Open polynomial spline with ends 5.0E-9 apart and the narrow span [100, 100.5]. */
	private static final String RELATIVE_RISK = "0\nSPLINE\n5\n2D\n100\nAcDbEntity\n8\nPLANO\n"
			+ "100\nAcDbSpline\n70\n8\n71\n2\n72\n8\n73\n5\n74\n0\n40\n0\n40\n0\n40\n0\n"
			+ "40\n100\n40\n100.5\n40\n200\n40\n200\n40\n200\n"
			+ "10\n0\n20\n0\n30\n0\n10\n1\n20\n1\n30\n0\n10\n2\n20\n0\n30\n0\n"
			+ "10\n3\n20\n1\n30\n0\n10\n5.0E-9\n20\n0\n30\n0\n";

	/** Degree-1 polynomial spline with the coordinate 1.0E71, above the envelope. */
	private static final String HUGE_COORDINATE = "0\nSPLINE\n5\n2E\n100\nAcDbEntity\n8\n"
			+ "PLANO\n100\nAcDbSpline\n70\n8\n71\n1\n72\n4\n73\n2\n74\n0\n40\n0\n40\n0\n40\n1\n"
			+ "40\n1\n10\n1.0E71\n20\n0\n30\n0\n10\n1\n20\n1\n30\n0\n";
	private static final String PREFLIGHT_TITLE = "GeoCeDG DXF preflight";

	@TempDir
	Path temporary;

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

	private static List<String> labels(Object root) {
		List<String> texts = new ArrayList<>();
		if (root instanceof JLabel label) {
			texts.add(label.getText());
		}
		if (root instanceof Container container) {
			for (Component child : container.getComponents()) {
				texts.addAll(labels(child));
			}
		}
		return texts;
	}

	private static Object message(InvocationOnMock invocation) {
		return invocation.getArgument(1);
	}

	private static String title(InvocationOnMock invocation) {
		return invocation.getArgument(2);
	}

	private static List<DxfReferenceAutoCadEnvelope.Violation> violations(String entity) {
		return DxfReferenceAutoCadEnvelope.check(record(entity, "v.dxf").data());
	}

	@Test
	void englishTextsAreTheApprovedOnesAndSpanishHasItsOwn() throws Exception {
		assertEquals("Include imported DXF references",
				GeoCeDGDxfExportController.INCLUDE_REFERENCES);
		assertEquals("Review…", GeoCeDGDxfExportController.REVIEW);
		assertEquals("Review imported DXF references", GeoCeDGDxfExportController.REVIEW_TITLE);
		assertEquals("References are written as SPLINE with their imported definition; they "
				+ "are not CeDG geometry.", GeoCeDGDxfExportController.NOTICE_SPLINE);
		assertEquals("A sidecar file will be created.", GeoCeDGDxfExportController.NOTICE_SIDECAR);
		assertEquals("The selected export population is empty and no imported DXF reference "
				+ "is included and writable; nothing was written.",
				GeoCeDGDxfExportController.EMPTY_BOTH_POPULATIONS);
		String[][] states = {{"REPRESENTED_EXACT", "Converted", "Convertida"},
			{"REPRESENTED_APPROXIMATION", "Approximated", "Aproximada"},
			{"RELATED_CONSTRUCTION_MODIFIED", "Related construction modified",
				"Construcción relacionada modificada"},
			{"ASSOCIATION_UNRESOLVED", "Association unresolved", "Asociación sin resolver"},
			{"NO_CEDG_REPRESENTATION", "No CeDG representation", "Sin representación CeDG"},
			{"USER_CHOICE", "No CeDG representation", "Sin representación CeDG"}};
		for (String[] state : states) {
			DxfReferenceResolver.State value = DxfReferenceResolver.State.valueOf(state[0]);
			assertEquals(state[1], GeoCeDGDxfExportController.stateLabel(value));
			assertEquals(state[2], GeoCeDGDxfExportController.stateLabel(value, "es"));
		}
		// the English warning is the one of the shared envelope (section 12.4 item 4), which
		// the sidecar keeps; Spanish is a rendering of the same warning and risks
		for (String entity : new String[] {PreG9BMaintADxf0ExpDesktopFixtures
				.QUARTER_TINY_WEIGHTS, RELATIVE_RISK, HUGE_COORDINATE}) {
			List<DxfReferenceAutoCadEnvelope.Violation> violations = violations(entity);
			assertFalse(violations.isEmpty());
			assertEquals(DxfReferenceAutoCadEnvelope.message(violations),
					GeoCeDGDxfExportController.envelopeMessage(violations, "en"));
			// the English profile texts are the canonical pair of the shared source
			StringBuilder canonical = new StringBuilder(GeoCeDGProfile.getText(
					"DxfReferenceExport.Envelope.Warning", "en"));
			for (DxfReferenceAutoCadEnvelope.Violation violation : violations) {
				DxfReferenceAutoCadEnvelope.Condition condition = violation.getCondition();
				if (condition == DxfReferenceAutoCadEnvelope.Condition
						.CLOSURE_GAP_BELOW_ENVELOPE || condition
						== DxfReferenceAutoCadEnvelope.Condition.RELATIVE_SPAN_BELOW_ENVELOPE) {
					canonical.append(' ').append(GeoCeDGProfile.getText(
							"DxfReferenceExport.Envelope.Risk." + condition.name(), "en"));
				}
			}
			assertEquals(DxfReferenceAutoCadEnvelope.message(violations), canonical.toString());
			String spanish = GeoCeDGDxfExportController.envelopeText(violations, "es");
			String english = GeoCeDGDxfExportController.envelopeText(violations);
			assertEquals(english.substring(0, english.indexOf("): ") + 3),
					spanish.substring(0, spanish.indexOf("): ") + 3),
					"code and exceeded conditions do not depend on the language");
			assertTrue(spanish.contains("Fuera de la envolvente de interoperabilidad ensayada "
					+ "con AutoCAD 2026"), spanish);
		}
		String relative = GeoCeDGDxfExportController.envelopeText(violations(RELATIVE_RISK),
				"es");
		assertTrue(relative.contains("CLOSURE_GAP_BELOW_ENVELOPE CONTROL_POINT_X[4] = 5.0E-9; "
				+ "RELATIVE_SPAN_BELOW_ENVELOPE KNOT[3] = 0.5"), relative);
		assertTrue(relative.contains("Cierre inferido: AutoCAD puede tratar esta spline "
				+ "abierta como cerrada."), relative);
		assertTrue(relative.contains("Desviación geométrica:"), relative);
		String coordinate = GeoCeDGDxfExportController.envelopeText(
				violations(HUGE_COORDINATE), "es");
		assertTrue(coordinate.contains("COORDINATE_ABOVE_ENVELOPE CONTROL_POINT_X[0] = 1.0E71"),
				coordinate);
		assertFalse(coordinate.contains("Cierre inferido"), "no relative risk: " + coordinate);
		// every reference-export text has a Spanish edition of its own
		JSONObject texts = GeoCeDGProfile.getCatalog().getJSONObject("localized_text");
		int count = 0;
		for (Iterator<String> keys = texts.keys(); keys.hasNext();) {
			String key = keys.next();
			if (key.startsWith("DxfReferenceExport.")) {
				count++;
				String en = GeoCeDGProfile.getText(key, "en");
				String es = GeoCeDGProfile.getText(key, "es");
				assertFalse(es.isBlank(), key);
				assertNotEquals(en, es, key);
			}
		}
		assertEquals(29, count, "reference-export texts");
	}

	@Test
	void theOptionAndTheReviewWindowAreSpanishInSpanish() {
		AppGeoCeDG app = G9U1TestApp.create();
		Store store = new Store().set(DxfStoredReference.admitted(id(1), record(
				PreG9BMaintADxf0ExpDesktopFixtures.QUARTER_TINY_WEIGHTS, "t.dxf")));
		GeoCeDGDxfExportController controller = new GeoCeDGDxfExportController(app,
				new GeometryExportService(), null, null, store);
		List<String> seen = new ArrayList<>();
		try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class)) {
			app.setLanguage(new Locale("es"));
			dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(),
					anyInt(), anyInt())).thenAnswer(invocation -> {
						if (EXTENDED_TITLE.equals(title(invocation))) {
							JCheckBox include = find(message(invocation), JCheckBox.class,
									GeoCeDGDxfExportController.INCLUDE_REFERENCES_NAME);
							assertNotNull(include, "the option is offered");
							assertEquals("Incluir las referencias DXF importadas",
									include.getText());
							assertFalse(include.isSelected(), "off by default");
							List<String> texts = labels(message(invocation));
							assertTrue(texts.contains("Referencias DXF importadas:"),
									texts.toString());
							include.setSelected(true);
							JLabel summary = find(message(invocation), JLabel.class,
									GeoCeDGDxfExportController.REFERENCES_SUMMARY_NAME);
							assertEquals("Se incluirán 1 · 0 ya están "
									+ "representadas por construcciones y no se duplican",
									summary.getText());
							texts = labels(message(invocation));
							assertTrue(texts.contains("Las referencias se escriben como SPLINE "
									+ "con su definición importada; no son geometría "
									+ "CeDG."), texts.toString());
							assertTrue(texts.contains("Se creará un archivo sidecar."),
									texts.toString());
							JButton review = find(message(invocation), JButton.class,
									GeoCeDGDxfExportController.REVIEW_REFERENCES_NAME);
							assertEquals("Revisar…", review.getText());
							review.doClick();
							return JOptionPane.CANCEL_OPTION;
						}
						seen.add(title(invocation));
						Object[] content = (Object[]) message(invocation);
						JTable table = (JTable) ((JScrollPane) content[0]).getViewport()
								.getView();
						List<String> columns = new ArrayList<>();
						for (int i = 0; i < table.getColumnCount(); i++) {
							columns.add(table.getColumnName(i));
						}
						assertEquals(List.of("Nombre", "Naturaleza", "Estado", "Incluir",
								"Notas"), columns);
						assertEquals("RATIONAL", table.getValueAt(0, 1), "nature stays a code");
						assertEquals("Sin representación CeDG", table.getValueAt(0, 2));
						assertEquals(Boolean.TRUE, table.getValueAt(0, 3), "still included");
						assertEquals("Fuera de la envolvente ensayada con AutoCAD 2026",
								table.getValueAt(0, 4));
						String warning = find(content[1], JTextComponent.class, null).getText();
						assertTrue(warning.contains("AUTOCAD_ENVELOPE_EXCEEDED "
								+ "(WEIGHT_BELOW_ENVELOPE WEIGHT[0] = 1.0E-9)"), warning);
						assertTrue(warning.contains("AutoCAD puede rechazar esta spline o el "
								+ "dibujo completo"), warning);
						assertEquals("Las elecciones valen solo para esta exportación; la "
								+ "preferencia duradera se fija en el gestor de referencias.",
								content[content.length - 1]);
						return JOptionPane.CANCEL_OPTION;
					});
			controller.showExportDialog();
		} finally {
			app.setLanguage(Locale.ENGLISH);
		}
		assertEquals(List.of("Revisar las referencias DXF importadas"), seen);
	}

	/**
	 * D-UX-1: within each product language the warning shown by Review… is the one of the
	 * report; in English it is also the text the sidecar writes.
	 */
	@Test
	void theWarningIsIdenticalInReviewAndInTheReportWithinEachLanguage() {
		for (String language : new String[] {"en", "es"}) {
			AppGeoCeDG app = G9U1TestApp.create();
			DxfStoredReference stored = DxfStoredReference.admitted(id(1), record(
					PreG9BMaintADxf0ExpDesktopFixtures.QUARTER_TINY_WEIGHTS, "t.dxf"));
			Store store = new Store().set(stored);
			GeoCeDGDxfExportController controller = new GeoCeDGDxfExportController(app,
					new GeometryExportService(), null, null, store);
			List<String> review = new ArrayList<>();
			List<String> report = new ArrayList<>();
			try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class)) {
				app.setLanguage(new Locale(language));
				dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(),
						anyInt(), anyInt())).thenAnswer(invocation -> {
							if (EXTENDED_TITLE.equals(title(invocation))) {
								find(message(invocation), JCheckBox.class,
										GeoCeDGDxfExportController.INCLUDE_REFERENCES_NAME)
										.setSelected(true);
								find(message(invocation), JButton.class,
										GeoCeDGDxfExportController.REVIEW_REFERENCES_NAME)
										.doClick();
								return JOptionPane.OK_OPTION;
							}
							Object[] content = (Object[]) message(invocation);
							if (PREFLIGHT_TITLE.equals(title(invocation))) {
								report.add(find(content[1], JTextComponent.class, null)
										.getText());
								return JOptionPane.CANCEL_OPTION;
							}
							review.add(find(content[1], JTextComponent.class, null).getText());
							return JOptionPane.OK_OPTION;
						});
				controller.showExportDialog();
			} finally {
				app.setLanguage(Locale.ENGLISH);
			}
			assertEquals(1, review.size(), language);
			assertEquals(1, report.size(), language + ": the preflight report was shown");
			List<DxfReferenceAutoCadEnvelope.Violation> violations =
					DxfReferenceAutoCadEnvelope.check(stored.reference().data());
			String warning = GeoCeDGDxfExportController.envelopeText(violations, language);
			assertEquals(GeoCeDGDxfReferenceText.displayName(stored) + ": " + warning,
					review.get(0), language);
			assertTrue(report.get(0).contains("\n    " + warning), language + ": " + report);
			if ("en".equals(language)) {
				assertTrue(warning.endsWith("): " + DxfReferenceAutoCadEnvelope.message(
						violations)), "the English text is the sidecar's");
			} else {
				assertFalse(warning.contains(DxfReferenceAutoCadEnvelope.WARNING), warning);
			}
		}
	}

	/**
	 * D-UX-1b (author decision of 2026-11-29): the persisted sidecar keeps its canonical
	 * English representation. The same export request on the same document, once with the
	 * product in English and once in Spanish, writes byte-identical DXF and sidecar files as
	 * the exporter produced them (no normalization), while the report shown to the user
	 * follows the product language.
	 */
	@Test
	void theProductLanguageDoesNotChangeTheWrittenDxfOrSidecarBytes() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		DxfStoredReference stored = DxfStoredReference.admitted(id(1), record(
				PreG9BMaintADxf0ExpDesktopFixtures.QUARTER_TINY_WEIGHTS, "t.dxf"));
		Store store = new Store().set(stored);
		GeoCeDGDxfExportController controller = new GeoCeDGDxfExportController(app,
				new GeometryExportService(), null, null, store);
		List<DxfReferenceAutoCadEnvelope.Violation> violations =
				DxfReferenceAutoCadEnvelope.check(stored.reference().data());
		String[] languages = {"en", "es"};
		byte[][] dxf = new byte[2][];
		byte[][] sidecar = new byte[2][];
		for (int i = 0; i < languages.length; i++) {
			String language = languages[i];
			File target = Files.createDirectories(temporary.resolve(language))
					.resolve("same-request.dxf").toFile();
			List<String> reports = new ArrayList<>();
			try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class);
					MockedConstruction<JFileChooser> choosers = mockConstruction(
							JFileChooser.class, (chooser, context) -> {
								when(chooser.showSaveDialog(any())).thenReturn(
										JFileChooser.APPROVE_OPTION);
								when(chooser.getSelectedFile()).thenReturn(target);
							})) {
				app.setLanguage(new Locale(language));
				dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(),
						anyInt(), anyInt())).thenAnswer(invocation -> {
							if (EXTENDED_TITLE.equals(title(invocation))) {
								find(message(invocation), JCheckBox.class,
										GeoCeDGDxfExportController.INCLUDE_REFERENCES_NAME)
										.setSelected(true);
							}
							return JOptionPane.OK_OPTION;
						});
				dialogs.when(() -> JOptionPane.showMessageDialog(any(), any(), anyString(),
						anyInt())).thenAnswer(invocation -> {
							reports.add(find(message(invocation), JTextComponent.class, null)
									.getText());
							return null;
						});
				controller.showExportDialog();
			} finally {
				app.setLanguage(Locale.ENGLISH);
			}
			assertEquals(1, reports.size(), language + ": the export report was shown");
			assertTrue(reports.get(0).contains(GeoCeDGDxfExportController.envelopeText(
					violations, language)), language + ": " + reports.get(0));
			dxf[i] = Files.readAllBytes(target.toPath());
			sidecar[i] = Files.readAllBytes(DxfPairedOutputWriter.manifestPath(
					target.toPath()));
		}
		String english = new String(sidecar[0], StandardCharsets.UTF_8);
		assertTrue(english.contains("\"warning\":\"Outside the tested AutoCAD 2026 "
				+ "interoperability envelope"), "the sidecar keeps the canonical English warning");
		assertTrue(english.contains("AutoCAD may reject this spline or the whole drawing, stop "
				+ "responding while opening it, or significantly change its geometry."), english);
		assertFalse(english.contains(GeoCeDGProfile.getText(
				"DxfReferenceExport.Envelope.Warning", "es")), "no Spanish text is persisted");
		assertTrue(Arrays.equals(dxf[0], dxf[1]), "DXF bytes do not depend on the language");
		assertTrue(Arrays.equals(sidecar[0], sidecar[1]),
				"sidecar bytes do not depend on the language");
	}

	@Test
	void theReferencesOnlyMessageAndItsReportAreSpanishInSpanish() {
		AppGeoCeDG app = G9U1TestApp.create();
		Store store = new Store().set(DxfStoredReference.admitted(id(1),
				record(PreG9BMaintADxf0ExpDesktopFixtures.QUARTER, "q.dxf")));
		GeoCeDGDxfExportController controller = new GeoCeDGDxfExportController(app,
				new GeometryExportService(), null, null, store);
		List<Object> errors = new ArrayList<>();
		try (MockedStatic<JOptionPane> dialogs = mockStatic(JOptionPane.class)) {
			app.setLanguage(new Locale("es"));
			dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), anyString(),
					anyInt(), anyInt())).thenAnswer(invocation -> {
						if (EXTENDED_TITLE.equals(title(invocation))) {
							find(message(invocation), JCheckBox.class,
									GeoCeDGDxfExportController.INCLUDE_REFERENCES_NAME)
									.setSelected(true);
							find(message(invocation), JButton.class,
									GeoCeDGDxfExportController.REVIEW_REFERENCES_NAME)
									.doClick();
							return JOptionPane.OK_OPTION;
						}
						Object[] content = (Object[]) message(invocation);
						((JTable) ((JScrollPane) content[0]).getViewport().getView())
								.setValueAt(Boolean.FALSE, 0, 3);
						return JOptionPane.OK_OPTION;
					});
			dialogs.when(() -> JOptionPane.showMessageDialog(any(), any(), anyString(),
					anyInt())).thenAnswer(invocation -> {
						errors.add(message(invocation));
						return null;
					});
			controller.showExportDialog();
		} finally {
			app.setLanguage(Locale.ENGLISH);
		}
		assertEquals(1, errors.size(), errors.toString());
		String text = String.valueOf(errors.get(0));
		assertTrue(text.startsWith("La población de exportación seleccionada está "
				+ "vacía y no se incluye ninguna referencia DXF importada que se pueda "
				+ "escribir; no se ha escrito nada."), text);
		assertTrue(text.contains("Referencias DXF importadas ("), text);
		assertTrue(text.contains("incluidas y escritas como SPLINE: 0"), text);
		assertTrue(text.contains("excluidas por el usuario: 1"), text);
		assertTrue(text.contains("USER_EXCLUDED"), "codes are unchanged: " + text);
		assertTrue(text.endsWith("Se creará un archivo sidecar."), text);
	}
}
