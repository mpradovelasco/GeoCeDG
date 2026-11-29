/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.G9U1TestApp.eval;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.AbstractButton;
import javax.swing.Action;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.ListModel;
import javax.swing.SwingUtilities;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geogebra.desktop.main.undo.UndoManagerD;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * PRE-G9B-MAINT-INTEROP-UX-R1 (author instruction of 2026-11-27, Encargo A sections 6.1 and
 * 6.5): the visible File &gt; Insert action «Manage DXF References…» opens the existing
 * reference manager of the current document through the real action registry and the real
 * modal window. Covered: the menu placement and its EN/ES names; a document without
 * references (empty state); imported references; references saved and reopened without the
 * DXF file; access independent of an import; rename, show/hide, remove, details and convert
 * through the window opened by the new action; the Spanish window; and that only opening and
 * closing the window changes neither the construction, the store, the Undo history nor the
 * saved state.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class PreG9BMaintInteropUxR1ManagerAccessTest {

	private static final String ACTION = "import.dxf-reference-manager";
	private static final long TIMEOUT_NANOS = 30_000_000_000L;

	@TempDir
	Path temporary;

	// ------------------------------------------------------------------ fixtures

	private Path dxfFile() throws Exception {
		Path file = temporary.resolve("ux-r1-references.dxf");
		if (!Files.exists(file)) {
			Files.writeString(file, PreG9BMaintADxf0RcDesktopTest.dxf(),
					StandardCharsets.US_ASCII);
		}
		return file;
	}

	/**
	 * Real manager window; the chooser fails the test if anything asks for a file, so the
	 * manager is proven independent of an import.
	 */
	private static void realManagerPorts(AppGeoCeDG app) {
		app.getDxfReferenceImport().setPorts(host -> {
			fail("the manager action must not ask for a DXF file");
			return null;
		}, (host, preview) -> DxfAffineTransform.IDENTITY,
				(host, title, text, details) -> { }, GeoCeDGDxfReferenceDialogs::openManager);
	}

	/** Imports the three RC references (Q1, C1, N1) without opening any window. */
	private void importReferences(AppGeoCeDG app) throws Exception {
		Path dxf = dxfFile();
		app.getDxfReferenceImport().setPorts(host -> dxf.toFile(),
				(host, preview) -> DxfAffineTransform.IDENTITY,
				(host, title, text, details) -> { }, host -> { });
		assertNotNull(app.getDxfReferenceImport().importFile(dxf.toFile()));
		assertEquals(3, app.getDxfReferenceSession().size());
	}

	private static GeoCeDGActionRegistry registry(AppGeoCeDG app) {
		return ((GuiManagerGeoCeDG) app.getGuiManager()).getActionRegistry();
	}

	/** Everything that opening the window must leave untouched. */
	private record DocumentState(String construction, DxfReferenceStoreSnapshot store,
			int history, boolean undo, boolean redo, boolean saved, String uniqueId,
			java.io.File currentFile, List<String> selection, int mode) {

		static DocumentState of(AppGeoCeDG app) throws Exception {
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			UndoManagerD undo = PreG9BR6PlusA1LayerWorkspaceTest.undo(app);
			List<String> selection = onEdt(() -> app.getSelectionManager().getSelectedGeos()
					.stream().map(geo -> geo.getLabelSimple()).toList());
			return new DocumentState(
					PreG9BMaintADxf0RcS0OpenRoutesTest.constructionSection(app.getXML()),
					app.getDxfReferenceSession().snapshot(), undo.getHistorySize(),
					undo.undoPossible(), undo.redoPossible(), app.isSaved(), app.getUniqueId(),
					app.getCurrentFile(), selection, app.getMode());
		}
	}

	private static void assertUnchanged(DocumentState before, AppGeoCeDG app) throws Exception {
		DocumentState after = DocumentState.of(app);
		assertEquals(before.uniqueId(), after.uniqueId(), "document identity unchanged");
		assertEquals(before.currentFile(), after.currentFile(), "current file unchanged");
		assertEquals(before.selection(), after.selection(), "selection unchanged");
		assertEquals(before.mode(), after.mode(), "mode unchanged");
		assertEquals(before.construction(), after.construction(), "Construction unchanged");
		assertSame(before.store(), after.store(), "the store is not written");
		assertEquals(before.history(), after.history(), "no Undo point");
		assertEquals(before.undo(), after.undo(), "Undo availability unchanged");
		assertEquals(before.redo(), after.redo(), "Redo availability unchanged");
		assertEquals(before.saved(), after.saved(), "saved state unchanged");
	}

	// ------------------------------------------------------------------ Swing helpers

	private static <T> T onEdt(Callable<T> action) throws Exception {
		AtomicReference<T> result = new AtomicReference<>();
		AtomicReference<Exception> failure = new AtomicReference<>();
		SwingUtilities.invokeAndWait(() -> {
			try {
				result.set(action.call());
			} catch (Exception exception) {
				failure.set(exception);
			}
		});
		if (failure.get() != null) {
			throw failure.get();
		}
		return result.get();
	}

	private static Set<Window> showingWindows() throws Exception {
		return onEdt(() -> {
			Set<Window> windows = Collections.newSetFromMap(new IdentityHashMap<>());
			for (Window window : Window.getWindows()) {
				if (window.isShowing()) {
					windows.add(window);
				}
			}
			return windows;
		});
	}

	/** Waits for a new showing dialog with this title (the modal manager window). */
	private static JDialog awaitDialog(Set<Window> before, String title) throws Exception {
		long deadline = System.nanoTime() + TIMEOUT_NANOS;
		while (System.nanoTime() < deadline) {
			JDialog found = onEdt(() -> {
				for (Window window : Window.getWindows()) {
					if (window instanceof JDialog dialog && dialog.isShowing()
							&& !before.contains(dialog) && title.equals(dialog.getTitle())) {
						return dialog;
					}
				}
				return null;
			});
			if (found != null) {
				Thread.sleep(150);
				return found;
			}
			Thread.sleep(25);
		}
		throw new AssertionError("no window «" + title + "» was shown");
	}

	/** Waits for a new showing option pane (input, confirmation or message). */
	private static JOptionPane awaitOptionPane(Set<Window> before) throws Exception {
		long deadline = System.nanoTime() + TIMEOUT_NANOS;
		while (System.nanoTime() < deadline) {
			JOptionPane found = onEdt(() -> {
				for (Window window : Window.getWindows()) {
					if (window.isShowing() && !before.contains(window)) {
						JOptionPane pane = find(window, JOptionPane.class, null);
						if (pane != null) {
							return pane;
						}
					}
				}
				return null;
			});
			if (found != null) {
				Thread.sleep(150);
				return found;
			}
			Thread.sleep(25);
		}
		throw new AssertionError("no option pane was shown");
	}

	private static <T extends Component> T find(Component root, Class<T> type,
			String text) {
		if (type.isInstance(root) && (text == null
				|| root instanceof AbstractButton button && text.equals(button.getText()))) {
			return type.cast(root);
		}
		if (root instanceof Container container) {
			for (Component child : container.getComponents()) {
				T found = find(child, type, text);
				if (found != null) {
					return found;
				}
			}
		}
		return null;
	}

	private static List<AbstractButton> buttons(Component root) {
		List<AbstractButton> found = new ArrayList<>();
		if (root instanceof AbstractButton button) {
			found.add(button);
		}
		if (root instanceof Container container) {
			for (Component child : container.getComponents()) {
				found.addAll(buttons(child));
			}
		}
		return found;
	}

	/** The open manager window and what it shows. */
	private static final class Manager {
		private final AppGeoCeDG app;
		private final JDialog dialog;

		private Manager(AppGeoCeDG app, JDialog dialog) {
			this.app = app;
			this.dialog = dialog;
		}

		/** Opens the window through the registry, as the menu item does. */
		static Manager open(AppGeoCeDG app) throws Exception {
			Set<Window> before = showingWindows();
			SwingUtilities.invokeLater(() -> registry(app).invoke(ACTION,
					new ActionEvent(app, ActionEvent.ACTION_PERFORMED, ACTION)));
			return new Manager(app, awaitDialog(before, app.layerText("DxfReference.Title")));
		}

		List<String> lines() throws Exception {
			return onEdt(() -> {
				ListModel<?> model = find(dialog, JList.class, null).getModel();
				List<String> lines = new ArrayList<>();
				for (int i = 0; i < model.getSize(); i++) {
					lines.add(String.valueOf(model.getElementAt(i)));
				}
				return lines;
			});
		}

		List<String> buttonTexts() throws Exception {
			return onEdt(() -> buttons(dialog).stream().map(AbstractButton::getText).toList());
		}

		void select(int index) throws Exception {
			onEdt(() -> {
				find(dialog, JList.class, null).setSelectedIndex(index);
				return null;
			});
		}

		/** Clicks a button that opens no other window. */
		void click(String key) throws Exception {
			AbstractButton button = onEdt(() -> find(dialog, AbstractButton.class,
					app.layerText(key)));
			assertNotNull(button, key);
			onEdt(() -> {
				button.doClick();
				return null;
			});
		}

		/** Clicks a button that opens an option pane; returns the pane. */
		JOptionPane clickForPane(String key) throws Exception {
			AbstractButton button = onEdt(() -> find(dialog, AbstractButton.class,
					app.layerText(key)));
			assertNotNull(button, key);
			Set<Window> before = showingWindows();
			SwingUtilities.invokeLater(button::doClick);
			return awaitOptionPane(before);
		}

		void close() throws Exception {
			click("DxfReference.Close");
			long deadline = System.nanoTime() + TIMEOUT_NANOS;
			while (onEdt(dialog::isShowing)) {
				assertTrue(System.nanoTime() < deadline, "the window closes");
				Thread.sleep(25);
			}
			onEdt(() -> null);
		}
	}

	/** Answers an option pane with its first option button (OK), after an optional text. */
	private static void accept(JOptionPane pane, String text) throws Exception {
		onEdt(() -> {
			if (text != null) {
				JTextField field = find(pane, JTextField.class, null);
				assertNotNull(field, "input field");
				field.setText(text);
			}
			List<AbstractButton> options = buttons(pane).stream().filter(button ->
					button.getParent() != null
							&& "OptionPane.buttonArea".equals(button.getParent().getName()))
					.toList();
			assertFalse(options.isEmpty(), "option buttons");
			options.get(0).doClick();
			return null;
		});
		Thread.sleep(100);
		onEdt(() -> null);
	}

	private static String message(JOptionPane pane) throws Exception {
		return onEdt(() -> {
			Object message = pane.getMessage();
			if (message instanceof Component component) {
				javax.swing.text.JTextComponent area = find(component,
						javax.swing.text.JTextComponent.class, null);
				return area == null ? "" : area.getText();
			}
			return String.valueOf(message);
		});
	}

	// ------------------------------------------------------------------ tests

	@Test
	void theActionIsImmediatelyBeforeTheImportInFileInsertInEnglishAndSpanish()
			throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		GeoCeDGActionRegistry registry = registry(app);
		assertTrue(registry.ids().contains(ACTION));
		assertEquals("Manage DXF References…", registry.get(ACTION).getValue(Action.NAME));
		assertEquals("Gestionar referencias DXF…", GeoCeDGProfile.getText(
				"geocedg.action.ManageDxfReferences.name", "es"));
		assertEquals(null, registry.unavailableReason(ACTION), "available without references");
		for (Locale locale : new Locale[] {Locale.ENGLISH, new Locale("es")}) {
			try {
				app.setLanguage(locale);
				onEdt(() -> {
					app.getGuiManager().initMenubar();
					return null;
				});
				List<String> ids = new ArrayList<>();
				List<String> names = new ArrayList<>();
				onEdt(() -> {
					JMenu file = ((GeoCeDGMenuBar) app.getGuiManager().getMenuBar()).getMenu(0);
					for (Component component : file.getMenuComponents()) {
						if (component instanceof JMenu menu && "file-insert".equals(
								menu.getClientProperty("geocedg.presentation.group.id"))) {
							for (Component item : menu.getMenuComponents()) {
								if (item instanceof JMenuItem entry) {
									ids.add(String.valueOf(entry.getClientProperty(
											GeoCeDGActionRegistry.ACTION_ID)));
									names.add(entry.getText());
									if (ACTION.equals(ids.get(ids.size() - 1))) {
										assertFalse(entry.getAccessibleContext()
												.getAccessibleDescription().isBlank());
										assertTrue(entry.isEnabled());
									}
								}
							}
						}
					}
					return null;
				});
				int index = ids.indexOf(ACTION);
				assertTrue(index >= 0, "File > Insert offers the manager: " + ids);
				assertEquals(index + 1, ids.indexOf("import.dxf-reference"),
						"immediately before the import: " + ids);
				assertEquals("import.dxf-reference", ids.get(ids.size() - 1),
						"the import stays the last entry (R1)");
				boolean spanish = "es".equals(locale.getLanguage());
				assertEquals(spanish ? "Gestionar referencias DXF…"
						: "Manage DXF References…", names.get(index));
				assertEquals(spanish ? "Importar referencia DXF…"
						: "Import DXF Reference…", names.get(index + 1));
			} finally {
				app.setLanguage(Locale.ENGLISH);
			}
		}
	}

	@Test
	void aDocumentWithoutReferencesShowsTheEmptyStateAndOpeningChangesNothing()
			throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		eval(app, "A=(1,2)");
		PreG9BR6PlusF3Fixtures.store(app);
		PreG9BR6PlusA1LayerWorkspaceTest.baseline(PreG9BR6PlusA1LayerWorkspaceTest.undo(app));
		app.setSaved();
		realManagerPorts(app);
		DocumentState before = DocumentState.of(app);

		Manager manager = Manager.open(app);
		assertEquals(List.of("No DXF reference in this document."), manager.lines());
		assertTrue(manager.buttonTexts().containsAll(List.of("Import DXF file…",
				"Details…", "Show/Hide", "Rename…", "DXF export…", "Remove",
				"Convert to B-spline", "Approximate…", "Session report", "Close")),
				manager.buttonTexts().toString());
		// with nothing to act on, the operations leave everything as it was
		manager.select(0);
		manager.click("DxfReference.ToggleVisibility");
		manager.click("DxfConversion.Convert");
		manager.close();
		assertUnchanged(before, app);
		assertTrue(app.getDxfReferenceSession().isEmpty());
	}

	@Test
	void importedReferencesAreListedAndOpeningAgainChangesNothing() throws Exception {
		AppGeoCeDG source = G9U1TestApp.create();
		eval(source, "A=(1,2)");
		importReferences(source);
		Path file = temporary.resolve("listed.cedg");
		assertTrue(source.saveGeoGebraFile(file.toFile()));
		// a document opened from its file, with a current file and a selection
		AppGeoCeDG app = G9U1TestApp.create();
		assertTrue(app.loadFile(file.toFile(), false));
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		onEdt(() -> {
			app.getSelectionManager().addSelectedGeo(app.getKernel().lookupLabel("A"));
			return null;
		});
		PreG9BR6PlusF3Fixtures.store(app);
		PreG9BR6PlusA1LayerWorkspaceTest.baseline(PreG9BR6PlusA1LayerWorkspaceTest.undo(app));
		app.setSaved();
		realManagerPorts(app);
		DocumentState before = DocumentState.of(app);
		assertEquals(List.of("A"), before.selection(), "a non-trivial selection is kept");
		assertNotNull(before.currentFile(), "a document with a file");

		for (int round = 0; round < 2; round++) {
			Manager manager = Manager.open(app);
			List<String> lines = manager.lines();
			List<DxfStoredReference> entries = app.getDxfReferenceSession().entries();
			assertEquals(entries.size(), lines.size(), lines.toString());
			for (int i = 0; i < entries.size(); i++) {
				assertTrue(lines.get(i).startsWith(GeoCeDGDxfReferenceText.listLine(app,
						entries.get(i))), lines.get(i));
				assertTrue(lines.get(i).endsWith("No CeDG representation"), lines.get(i));
			}
			manager.close();
			assertUnchanged(before, app);
		}
	}

	@Test
	void savedAndReopenedReferencesAreManagedWithoutTheDxfFile() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		eval(app, "A=(1,2)");
		importReferences(app);
		Path saved = temporary.resolve("ux-r1.cedg");
		assertTrue(app.saveGeoGebraFile(saved.toFile()));
		Files.delete(dxfFile());

		AppGeoCeDG reopened = G9U1TestApp.create();
		assertTrue(reopened.loadFile(saved.toFile(), false));
		PreG9BR6PlusF3Fixtures.awaitQuiescent(reopened);
		assertTrue(reopened.isSaved());
		realManagerPorts(reopened);
		DocumentState before = DocumentState.of(reopened);
		Manager manager = Manager.open(reopened);
		List<String> lines = manager.lines();
		assertEquals(3, lines.size(), lines.toString());
		List<DxfStoredReference> original = app.getDxfReferenceSession().entries();
		for (int i = 0; i < original.size(); i++) {
			assertTrue(lines.get(i).startsWith(GeoCeDGDxfReferenceText.displayName(
					original.get(i))), lines.get(i));
			assertEquals(original.get(i).id(),
					reopened.getDxfReferenceSession().entries().get(i).id());
		}
		manager.close();
		assertUnchanged(before, reopened);
		assertTrue(reopened.isSaved(), "the reopened document stays saved");
	}

	@Test
	void theExistingOperationsWorkFromTheWindowOpenedByTheNewAction() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		eval(app, "A=(1,2)");
		importReferences(app);
		PreG9BR6PlusF3Fixtures.store(app);
		UndoManagerD undo = PreG9BR6PlusA1LayerWorkspaceTest.undo(app);
		PreG9BR6PlusA1LayerWorkspaceTest.baseline(undo);
		app.setSaved();
		realManagerPorts(app);
		List<String> messages = new ArrayList<>();
		// the approximation dialog accepts the proposal; progress runs directly
		app.getDxfConversion().setPorts((host, stored, offered) ->
				new GeoCeDGDxfConversion.Parameters(3, offered.tolerance, 128),
				(host, job) -> job.apply(org.geocedg.common.math.bspline.BSplineFitMonitor.NONE),
				(host, title, text, details) -> messages.add(text));
		String construction = DocumentState.of(app).construction();
		int history = undo.getHistorySize();

		Manager manager = Manager.open(app);
		// Details... (read-only window)
		manager.select(0);
		JOptionPane details = manager.clickForPane("DxfReference.Inspect");
		assertTrue(message(details).contains(app.getDxfReferenceSession().entries().get(0)
				.id().hex()), "the details name the identifier in the document");
		accept(details, null);
		assertTrue(app.isSaved(), "Details changes nothing");
		// Rename...
		manager.select(0);
		accept(manager.clickForPane("DxfReference.Rename"), "South profile");
		assertEquals("South profile", app.getDxfReferenceSession().entries().get(0).name());
		assertTrue(manager.lines().get(0).startsWith("South profile"), manager.lines().get(0));
		assertFalse(app.isSaved(), "a store change marks the document modified");
		// Show/Hide
		manager.select(1);
		manager.click("DxfReference.ToggleVisibility");
		assertFalse(app.getDxfReferenceSession().entries().get(1).visible());
		assertTrue(manager.lines().get(1).contains("(hidden)"), manager.lines().get(1));
		// Remove, with its confirmation
		manager.select(2);
		String removed = app.getDxfReferenceSession().entries().get(2).id().hex();
		JOptionPane confirmation = manager.clickForPane("DxfReference.Remove");
		assertTrue(String.valueOf(confirmation.getMessage()).startsWith(
				"Remove the reference"), String.valueOf(confirmation.getMessage()));
		accept(confirmation, null);
		assertEquals(2, app.getDxfReferenceSession().size());
		assertTrue(app.getDxfReferenceSession().entries().stream()
				.noneMatch(entry -> entry.id().hex().equals(removed)));
		assertEquals(2, manager.lines().size());
		// none of the store operations touched the construction or the Undo history
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertEquals(construction, DocumentState.of(app).construction());
		assertEquals(history, undo.getHistorySize());
		// Convert to B-spline (the polynomial cubic C1) creates one construction
		int cubic = -1;
		for (int i = 0; i < app.getDxfReferenceSession().size(); i++) {
			if ("C1".equals(app.getDxfReferenceSession().entries().get(i).reference()
					.handle())) {
				cubic = i;
			}
		}
		assertTrue(cubic >= 0, "the cubic is still there");
		manager.select(cubic);
		manager.click("DxfConversion.Convert");
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertTrue(messages.get(messages.size() - 1).startsWith("Exact conversion created"),
				messages.toString());
		assertTrue(manager.lines().get(cubic).endsWith("Converted"),
				manager.lines().get(cubic));
		// Approximate... (the rational quarter Q1) creates its approximation
		int quarter = -1;
		for (int i = 0; i < app.getDxfReferenceSession().size(); i++) {
			if ("Q1".equals(app.getDxfReferenceSession().entries().get(i).reference()
					.handle())) {
				quarter = i;
			}
		}
		assertTrue(quarter >= 0, "the rational quarter is still there");
		manager.select(quarter);
		manager.click("DxfConversion.Approximate");
		PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
		assertTrue(messages.get(messages.size() - 1).startsWith("Approximation created"),
				messages.toString());
		assertTrue(manager.lines().get(quarter).endsWith("Approximated"),
				manager.lines().get(quarter));
		manager.close();
	}

	@Test
	void theWindowOpenedByTheActionIsSpanishInSpanish() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		realManagerPorts(app);
		try {
			app.setLanguage(new Locale("es"));
			assertEquals("Gestionar referencias DXF…",
					registry(app).get(ACTION).getValue(Action.NAME));
			Manager manager = Manager.open(app);
			assertEquals("Referencias DXF importadas", onEdt(manager.dialog::getTitle));
			assertEquals(List.of("No hay referencias DXF en este documento."),
					manager.lines());
			assertTrue(manager.buttonTexts().containsAll(List.of("Importar archivo DXF…",
					"Detalles…", "Mostrar/Ocultar", "Renombrar…", "Quitar",
					"Convertir en B-spline", "Aproximar…", "Cerrar")),
					manager.buttonTexts().toString());
			manager.close();
			// the same window in Spanish on a document with references
			importReferences(app);
			realManagerPorts(app);
			DocumentState before = DocumentState.of(app);
			manager = Manager.open(app);
			List<String> lines = manager.lines();
			assertEquals(3, lines.size(), lines.toString());
			for (String line : lines) {
				assertTrue(line.endsWith("Sin representación CeDG"), line);
			}
			manager.close();
			assertUnchanged(before, app);
		} finally {
			app.setLanguage(Locale.ENGLISH);
		}
	}
}
