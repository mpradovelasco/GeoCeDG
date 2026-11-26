/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.G9U1TestApp.eval;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.STORE_ENTRY;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.withStore;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.io.File;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.kernel.layers.HiddenLayerSet;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geogebra.common.jre.io.MyXMLioJre;
import org.geogebra.desktop.CommandLineArguments;
import org.geogebra.desktop.gui.FileDropTargetListener;
import org.geogebra.desktop.gui.GuiManagerD;
import org.geogebra.desktop.gui.MyImageD;
import org.geogebra.desktop.gui.menubar.LoadFileListener;
import org.geogebra.desktop.main.AppD;
import org.geogebra.desktop.main.LocalizationD;
import org.geogebra.desktop.main.undo.UndoManagerD;
import org.geogebra.desktop.util.ImageManagerD;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import com.sun.net.httpserver.HttpServer;

/**
 * PRE-G9B-MAINT-A-DXF0-RC-S0, C-1 of {@code cedg-reference-store/v1} section 14: every
 * document route of section 7.1, characterized on the unchanged product with a document
 * that carries the {@code geocedg_references.xml} entry and with a failure injected after the
 * archive entries were read. The session store {@code R-a} stands for the future document
 * store: today it is cleared exactly where a committed transition resets the document
 * session, so its survival or loss shows where a prepared store could be committed.
 *
 * <p>These tests pin today's behaviour; they make no product change and assert nothing the
 * store contract would require from the implementation.</p>
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class PreG9BMaintADxf0RcS0OpenRoutesTest {
	/** The phantom image the current reader registers for the unknown entry (fact F1). */
	private static final String PHANTOM_IMAGE = "geocedg_references.png";

	@TempDir
	Path temporary;

	/** Routes of section 7.1 that replace the live document from an archive or XML. */
	enum Route {
		FILE_OPEN_CEDG(true), FILE_OPEN_GGB(true), RECENT(true), FILE_DROP(true),
		HTTP_DROP(true), API_OPEN_FILE(true), RESET_WITH_FILE(true), HTML_FILE_NAME(true),
		HTML_EMBEDDED_BASE64(false), API_SET_BASE64(false), LOAD_URL_ARCHIVE_BYTES(false),
		API_CLEARING_SET_XML(false);

		/** whether the route runs inside the native capture, preflight and restore today */
		final boolean transactional;

		Route(boolean transactional) {
			this.transactional = transactional;
		}

		boolean readsArchive() {
			return this != API_CLEARING_SET_XML;
		}
	}

	/** The live document: points A and B, two session references, saved to its file. */
	private record Live(AppGeoCeDG app, Path file) {
	}

	/** Observable document state a route may replace or must leave alone. */
	private record State(String construction,
			List<GeoCeDGDxfReferenceSession.Entry> references, File currentFile,
			boolean saved) {
		static State of(AppGeoCeDG app) {
			return new State(constructionSection(app.getXML()),
					app.getDxfReferenceSession().entries(), app.getCurrentFile(), app.isSaved());
		}
	}

	// ------------------------------------------------------------------ C-1, routes

	/**
	 * A failure injected into the live parse, after the archive loop read the store entry:
	 * transactional routes restore construction, file and saved state and never reach the
	 * session reset, so the references survive; the routes without a transaction (F8) lose
	 * the construction while the references survive, paired with an empty document.
	 */
	@ParameterizedTest
	@EnumSource(Route.class)
	void aFailureAfterTheEntryWasReadNeverReachesTheSessionReset(Route route)
			throws Exception {
		Live live = live();
		AppGeoCeDG app = live.app();
		Target target = target(live, route);
		State before = State.of(app);
		assertEquals(2, before.references().size());
		assertTrue(before.saved(), "importing references does not mark the document modified");
		externalImages().remove(PHANTOM_IMAGE);

		app.getKernel().setUserStopsLoading(true);
		Object result = run(route, app, target);
		assertFalse(app.getKernel().userStopsLoading(), route + ": the injected failure fired");

		State after = State.of(app);
		assertReferencesUnchanged(before, after, route.name());
		if (route.transactional) {
			assertEquals(before.construction(), after.construction(), route + ": restored");
			assertEquals(before.currentFile(), after.currentFile(), route.name());
			assertEquals(before.saved(), after.saved(), route.name());
		} else {
			assertNull(app.getKernel().lookupLabel("A"), route + ": construction lost (F8)");
			assertNull(app.getKernel().lookupLabel("T"), route + ": nothing loaded");
			assertNull(after.currentFile(), route + ": the current file was reset");
		}
		if (route == Route.LOAD_URL_ARCHIVE_BYTES) {
			assertEquals(Boolean.TRUE, result, "loadURL reports success for any UEs payload");
		}
		if (route.readsArchive()) {
			Object phantom = externalImages().get(PHANTOM_IMAGE);
			assertTrue(phantom instanceof MyImageD, route + ": the entry reached loadBitmap");
			assertNull(((MyImageD) phantom).getImage(), "an empty image is registered (F1)");
		}
	}

	/** The same routes without a failure: every one commits through the session reset. */
	@ParameterizedTest
	@EnumSource(Route.class)
	void aSuccessfulRouteReplacesTheDocumentAndClearsTheReferences(Route route)
			throws Exception {
		Live live = live();
		AppGeoCeDG app = live.app();
		Target target = target(live, route);
		run(route, app, target);
		assertTrue(app.getDxfReferenceSession().isEmpty(), route + ": session reset ran");
		String expected = route == Route.RESET_WITH_FILE ? "A" : "T";
		assertNotNull(app.getKernel().lookupLabel(expected), route + ": document replaced");
		if (route != Route.RESET_WITH_FILE) {
			assertNull(app.getKernel().lookupLabel("A"), route.name());
		}
		if (route.readsArchive()) {
			assertFalse(app.getXML().contains("geocedgReferenceStore"), route.name());
			assertFalse(entryNames(app).contains(STORE_ENTRY),
					route + ": the live writer never writes the entry back (F3)");
		}
	}

	/**
	 * F9: a clearing {@code setXML} that is not a document change (tool creation reload,
	 * preference reload) commits the document presentation but never resets the session.
	 */
	@Test
	void aNonApiClearingSetXmlCommitsTheDocumentButLeavesTheReferences() throws Exception {
		AppGeoCeDG app = live().app();
		State before = State.of(app);
		int[] commits = {0};
		app.getLayerWorkspace().addListener(() -> commits[0]++);
		app.setXML(app.getXML(), true);
		assertEquals(1, commits[0], "commitLoadedDocument ran for the reload");
		assertReferencesUnchanged(before, State.of(app), "tool-creation reload");
		assertNotNull(app.getKernel().lookupLabel("A"));
	}

	/**
	 * The startup document is read inside the host constructor, before the session store
	 * exists; a command-line document carrying the entry opens, and a {@code base64://}
	 * startup archive that fails after the entry was read ends in a blank document.
	 */
	@Test
	void startupReadsTheEntryBeforeTheSessionExistsAndAFailedStartupEndsBlank()
			throws Exception {
		Path file = temporary.resolve("startup.cedg");
		Files.write(file, withStore(archiveOf(author("S=(5,5)"))));
		externalImages().remove(PHANTOM_IMAGE);
		AppGeoCeDG started = G9U1TestApp.withoutWindowDispatcher(new AppGeoCeDG(
				new CommandLineArguments(new String[] {"--silent", file.toString()}),
				new JPanel()));
		started.setErrorDialogsActive(false);
		assertNotNull(started.getKernel().lookupLabel("S"));
		assertTrue(started.getDxfReferenceSession().isEmpty());
		assertTrue(externalImages().get(PHANTOM_IMAGE) instanceof MyImageD);

		byte[] broken = PreG9BMaintADxf0RcS0Fixtures.withEntry(
				PreG9BMaintADxf0RcS0Fixtures.zip(Map.of(PreG9BMaintADxf0RcS0Fixtures.XML_ENTRY,
						"<geogebra format=\"5.0\"><construction>".getBytes(
								StandardCharsets.UTF_8))), STORE_ENTRY,
				PreG9BMaintADxf0RcS0Fixtures.storeBytes());
		AppGeoCeDG failed = G9U1TestApp.withoutWindowDispatcher(new AppGeoCeDG(
				new CommandLineArguments(new String[] {"--silent",
					"base64://" + Base64.getEncoder().encodeToString(broken)}),
				new JPanel()));
		failed.setErrorDialogsActive(false);
		assertTrue(failed.getKernel().getConstruction().getGeoSetConstructionOrder().isEmpty());
		assertTrue(failed.getDxfReferenceSession().isEmpty());
	}

	/**
	 * F12 and section 8 today: the references are not save-relevant, so New, Reset without a
	 * file and Close clear them without a save prompt when the construction is saved, and an
	 * empty construction stays "saved" even after {@code setUnsaved}.
	 */
	@Test
	void newResetAndCloseClearTheReferencesWithoutAPromptWhenTheConstructionIsSaved()
			throws Exception {
		try (MockedStatic<JOptionPane> pane = Mockito.mockStatic(JOptionPane.class)) {
			AppGeoCeDG created = live().app();
			assertTrue(created.isSaved());
			created.fileNew();
			assertTrue(created.getDxfReferenceSession().isEmpty(), "New");
			AppGeoCeDG reset = live().app();
			reset.setCurrentFile(null);
			reset.reset();
			assertTrue(reset.getDxfReferenceSession().isEmpty(), "Reset without a file");
			assertNull(reset.getKernel().lookupLabel("A"));
			AppGeoCeDG closed = live().app();
			closed.closeWithoutSavePrompt();
			assertTrue(closed.getDxfReferenceSession().isEmpty(), "Close");
			pane.verifyNoInteractions();
		}
		AppGeoCeDG empty = G9U1TestApp.create();
		importReferences(empty);
		empty.setUnsaved();
		assertTrue(empty.isSaved(), "an empty construction with references counts as saved");
	}

	/**
	 * Insert File reads the source in hidden helpers and never clears or replaces the
	 * receiver; a failure after the insertion commit recovers the receiver without touching
	 * its references.
	 */
	@Test
	void insertFileNeverTouchesTheReceiverReferences() throws Exception {
		Live live = live();
		AppGeoCeDG app = live.app();
		Path source = temporary.resolve("insert-source.cedg");
		Files.write(source, withStore(archiveOf(author("T=(7,7)"))));
		UndoManagerD undo = PreG9BR6PlusA1LayerWorkspaceTest.undo(app);
		PreG9BR6PlusA1LayerWorkspaceTest.baseline(undo);
		State before = State.of(app);
		AtomicReference<GeoCeDGDocumentInsertion.Result> inserted = new AtomicReference<>();
		onEdt(() -> inserted.set(app.getDocumentInsertion().insert(source.toFile())));
		assertEquals(GeoCeDGDocumentInsertion.Outcome.INSERTED, inserted.get().getOutcome(),
				String.valueOf(inserted.get().getMessage()));
		assertNotNull(app.getKernel().lookupLabel("T"));
		assertReferencesUnchanged(before, State.of(app), "Insert File");

		Live failing = live();
		AppGeoCeDG receiver = failing.app();
		PreG9BR6PlusA1LayerWorkspaceTest.baseline(PreG9BR6PlusA1LayerWorkspaceTest.undo(receiver));
		State failingBefore = State.of(receiver);
		receiver.getDocumentInsertion().setFaults(new GeoCeDGDocumentInsertion.Faults() {
			@Override
			public void afterCommit() {
				throw new IllegalStateException("injected failure after the insertion commit");
			}
		});
		AtomicReference<GeoCeDGDocumentInsertion.Result> recovered = new AtomicReference<>();
		onEdt(() -> recovered.set(receiver.getDocumentInsertion().insert(source.toFile())));
		assertFalse(recovered.get().getOutcome() == GeoCeDGDocumentInsertion.Outcome.INSERTED);
		assertFalse(recovered.get().getOutcome()
				== GeoCeDGDocumentInsertion.Outcome.SERIOUS_RECOVERY_FAILURE);
		assertNull(receiver.getKernel().lookupLabel("T"), "the insertion was recovered");
		assertReferencesUnchanged(failingBefore, State.of(receiver), "Insert File recovery");
	}

	/**
	 * Native restore and the clipboard-image recovery re-read a full archive with the
	 * native reader: the parse report of that reread reaches the host, no commit consumes
	 * it, and the references stay. A pending store slot would need the clearing of section
	 * 7.1 item 1.
	 */
	@Test
	void aRestoreOrRecoveryRereadReportsAParseThatNoCommitConsumes() throws Exception {
		Live live = live();
		AppGeoCeDG app = live.app();
		Path target = temporary.resolve("api-target.cedg");
		Files.write(target, withStore(archiveOf(author("T=(7,7)"))));
		State before = State.of(app);
		assertNull(parsedHiddenLayers(app), "no pending report before the route");
		app.getKernel().setUserStopsLoading(true);
		app.getGgbApi().openFile(target.toUri().toString());
		assertNotNull(parsedHiddenLayers(app),
				"the restore of the failed API open left a report no commit consumed");
		assertReferencesUnchanged(before, State.of(app), "API openFile restore");

		byte[] snapshot = withStore(GeoCeDGExpertIntegrity.nativeArchive(app));
		setParsedHiddenLayers(app, null);
		((MyXMLioJre) app.getXMLio()).readNativeZipFromInputStream(
				new java.io.ByteArrayInputStream(snapshot));
		assertNotNull(parsedHiddenLayers(app), "the recovery reread reported a parse");
		assertReferencesUnchanged(before, State.of(app), "recovery reread");
		assertEquals(before.construction(), constructionSection(app.getXML()));
	}

	/**
	 * Hook order of the native transaction after the whole parse (F7): a failure in the
	 * last fallible hook restores the captured archive, whose reread reports again, and the
	 * commit hook never runs; outside the transaction (F8) a failure in the replacement
	 * commit leaves the replaced construction in place.
	 */
	@Test
	void hooksAfterTheWholeParseOrderTheCommitAfterTheProtectedBlock() throws Exception {
		Path target = temporary.resolve("hooks-target.cedg");
		byte[] archive = withStore(archiveOf(author("T=(7,7)")));
		Files.write(target, archive);

		HookRecordingApp host = new HookRecordingApp();
		host.getKernel().getAlgebraProcessor().processAlgebraCommand("A=(1,2)", false);
		host.failBaseline = true;
		assertFalse(host.loadFile(target.toFile(), false));
		assertEquals(List.of("parsed", "baseline-failed", "parsed"), host.events(),
				"the restore reread reports a parse; no commit");
		assertNotNull(host.getKernel().lookupLabel("A"));
		assertNull(host.getKernel().lookupLabel("T"));
		host.events().clear();
		assertTrue(host.loadFile(target.toFile(), false));
		assertEquals(List.of("parsed", "baseline", "native-commit"), host.events());

		HookRecordingApp transport = new HookRecordingApp();
		transport.getKernel().getAlgebraProcessor().processAlgebraCommand("A=(1,2)", false);
		transport.failReplacementCommit = true;
		transport.getGgbApi().setBase64(Base64.getEncoder().encodeToString(archive));
		assertEquals(List.of("parsed", "replacement-commit-failed"), transport.events());
		assertNull(transport.getKernel().lookupLabel("A"), "no restore outside the transaction");
		assertNotNull(transport.getKernel().lookupLabel("T"),
				"the replaced construction stays after a failed commit");
		assertNull(transport.getCurrentFile());
	}

	// ------------------------------------------------------------------ harness

	/** Everything a route needs, prepared before the live state is recorded. */
	private record Target(Path cedg, Path ggb, Path htmlBase64, Path htmlFileName,
			String base64, String xml) {
	}

	private Target target(Live live, Route route) throws Exception {
		AppGeoCeDG author = author("T=(7,7)");
		byte[] archive = withStore(archiveOf(author));
		Path cedg = temporary.resolve("target-store.cedg");
		Path ggb = temporary.resolve("target-store.ggb");
		Files.write(cedg, archive);
		Files.write(ggb, archive);
		String base64 = Base64.getEncoder().encodeToString(archive);
		Path htmlBase64 = temporary.resolve("target-base64.html");
		Files.writeString(htmlBase64, "<html><body><param name='ggbBase64' value='" + base64
				+ "'/></body></html>");
		Path htmlFileName = temporary.resolve("target-file-name.html");
		Files.writeString(htmlFileName, "<html><body><article class='ggb'"
				+ " data-param-filename='target-store.cedg'></article></body></html>");
		if (route == Route.RESET_WITH_FILE) {
			Files.write(live.file(), withStore(Files.readAllBytes(live.file())));
		}
		return new Target(cedg, ggb, htmlBase64, htmlFileName, base64, author.getXML());
	}

	private Object run(Route route, AppGeoCeDG app, Target target) throws Exception {
		switch (route) {
		case FILE_OPEN_CEDG:
			return app.loadFile(target.cedg().toFile(), false);
		case FILE_OPEN_GGB:
			return app.loadFile(target.ggb().toFile(), false);
		case RECENT:
			new LoadFileListener(app, target.cedg().toFile()).actionPerformed(null);
			return null;
		case FILE_DROP:
			return new FileDropTargetListener(app).handleFileDrop(
					transferable(DataFlavor.javaFileListFlavor, List.of(target.cedg().toFile())));
		case HTTP_DROP:
			return httpDrop(app, Files.readAllBytes(target.cedg()));
		case API_OPEN_FILE:
			app.getGgbApi().openFile(target.cedg().toUri().toString());
			return null;
		case RESET_WITH_FILE:
			app.reset();
			return null;
		case HTML_FILE_NAME:
			return app.loadBase64File(target.htmlFileName().toFile());
		case HTML_EMBEDDED_BASE64:
			return app.loadBase64File(target.htmlBase64().toFile());
		case API_SET_BASE64:
			app.getGgbApi().setBase64(target.base64());
			return null;
		case LOAD_URL_ARCHIVE_BYTES:
			return ((GuiManagerD) app.getGuiManager()).loadURL(target.base64(), true);
		case API_CLEARING_SET_XML:
			app.getGgbApi().setXML(target.xml());
			return null;
		default:
			throw new IllegalArgumentException(route.name());
		}
	}

	/** http(s) drop: the URI list goes to loadURL before any save prompt. */
	private static Object httpDrop(AppGeoCeDG app, byte[] body) throws Exception {
		HttpServer server = HttpServer.create(new InetSocketAddress(
				InetAddress.getLoopbackAddress(), 0), 0);
		server.createContext("/", exchange -> {
			exchange.sendResponseHeaders(200, body.length);
			try (OutputStream output = exchange.getResponseBody()) {
				output.write(body);
			}
		});
		server.start();
		try {
			String uri = "http://127.0.0.1:" + server.getAddress().getPort()
					+ "/target-store.cedg";
			return new FileDropTargetListener(app).handleFileDrop(
					transferable(GuiManagerD.uriListFlavor, uri + "\r\n"));
		} finally {
			server.stop(0);
		}
	}

	private static Transferable transferable(DataFlavor flavor, Object data) {
		return new Transferable() {
			@Override
			public DataFlavor[] getTransferDataFlavors() {
				return new DataFlavor[] {flavor};
			}

			@Override
			public boolean isDataFlavorSupported(DataFlavor candidate) {
				return flavor.equals(candidate);
			}

			@Override
			public Object getTransferData(DataFlavor candidate) {
				return data;
			}
		};
	}

	private Live live() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		app.setLocale(Locale.ENGLISH);
		eval(app, "A=(1,2)");
		eval(app, "B=(3,4)");
		Path file = temporary.resolve("live-" + System.nanoTime() + ".cedg");
		assertTrue(((GuiManagerGeoCeDG) app.getGuiManager()).saveAsTo(file.toFile()));
		importReferences(app);
		return new Live(app, file);
	}

	/** Imports the quarter circle twice through the real import action. */
	private void importReferences(AppGeoCeDG app) throws Exception {
		Path dxf = temporary.resolve(PreG9BMaintADxf0RcS0Fixtures.DXF_BASE_NAME);
		Files.write(dxf, PreG9BMaintADxf0RcS0Fixtures.dxfBytes());
		List<String> shown = new ArrayList<>();
		app.getDxfReferenceImport().setPorts(host -> dxf.toFile(),
				(host, preview) -> DxfAffineTransform.IDENTITY,
				(host, title, text, details) -> shown.add(title), host -> { });
		int size = app.getDxfReferenceSession().size();
		assertNotNull(app.getDxfReferenceImport().importFile(dxf.toFile()));
		assertNotNull(app.getDxfReferenceImport().importFile(dxf.toFile()));
		assertEquals(size + 2, app.getDxfReferenceSession().size());
	}

	private static AppGeoCeDG author(String command) {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, command);
		return author;
	}

	static byte[] archiveOf(AppGeoCeDG app) throws Exception {
		return GeoCeDGExpertIntegrity.nativeArchive(app);
	}

	private static List<String> entryNames(AppGeoCeDG app) throws Exception {
		return PreG9BMaintADxf0RcS0Fixtures.entryNames(archiveOf(app));
	}

	private static void assertReferencesUnchanged(State before, State after, String route) {
		assertEquals(before.references().size(), after.references().size(), route);
		for (int i = 0; i < before.references().size(); i++) {
			assertSame(before.references().get(i), after.references().get(i), route);
		}
	}

	static String constructionSection(String documentXml) {
		int start = documentXml.indexOf("<construction");
		int end = documentXml.indexOf("</construction>") + "</construction>".length();
		assertTrue(start >= 0 && end > start, "a construction section");
		return documentXml.substring(start, end);
	}

	@SuppressWarnings("unchecked")
	static Map<String, Object> externalImages() throws Exception {
		Field table = ImageManagerD.class.getDeclaredField("externalImageTable");
		table.setAccessible(true);
		return (Map<String, Object>) table.get(null);
	}

	private static Object parsedHiddenLayers(AppGeoCeDG app) throws Exception {
		Field field = AppGeoCeDG.class.getDeclaredField("parsedHiddenLayers");
		field.setAccessible(true);
		return field.get(app);
	}

	private static void setParsedHiddenLayers(AppGeoCeDG app, HiddenLayerSet value)
			throws Exception {
		Field field = AppGeoCeDG.class.getDeclaredField("parsedHiddenLayers");
		field.setAccessible(true);
		field.set(app, value);
	}

	private interface Checked {
		void run() throws Exception;
	}

	private static void onEdt(Checked action) throws Exception {
		AtomicReference<Throwable> failure = new AtomicReference<>();
		SwingUtilities.invokeAndWait(() -> {
			try {
				action.run();
			} catch (Throwable problem) {
				failure.set(problem);
			}
		});
		if (failure.get() != null) {
			throw new AssertionError(failure.get());
		}
	}

	/** A GeoCeDG-configured host that records the document hooks in order. */
	private static final class HookRecordingApp extends AppD {
		// No field initializers: the host constructor already parses XML.
		private boolean failBaseline;
		private boolean failReplacementCommit;
		private List<String> events;

		private HookRecordingApp() {
			super(new CommandLineArguments(new String[] {"--silent"}), null, new JPanel(),
					true, new LocalizationD(3), new AppConfigGeoCeDG(true));
			setErrorDialogsActive(false);
			G9U1TestApp.withoutWindowDispatcher(this);
			events().clear();
		}

		List<String> events() {
			if (events == null) {
				events = new ArrayList<>();
			}
			return events;
		}

		@Override
		public void documentHiddenLayersParsed(HiddenLayerSet hiddenLayers) {
			events().add("parsed");
		}

		@Override
		protected void beforeNativeUndoBaselineCommit() {
			if (failBaseline) {
				failBaseline = false;
				events().add("baseline-failed");
				throw new SecurityException("injected failure after the whole parse");
			}
			events().add("baseline");
		}

		@Override
		protected void nativeDocumentLoadCommitted() {
			events().add("native-commit");
		}

		@Override
		public void documentReplacementCommitted() {
			if (failReplacementCommit) {
				failReplacementCommit = false;
				events().add("replacement-commit-failed");
				throw new IllegalStateException("injected failure in the replacement commit");
			}
			events().add("replacement-commit");
		}
	}
}
