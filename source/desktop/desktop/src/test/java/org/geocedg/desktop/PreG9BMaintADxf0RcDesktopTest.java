/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.G9U1TestApp.eval;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.STORE_ENTRY;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.XML_ENTRY;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.entries;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.entryNames;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import javax.swing.JOptionPane;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfReferenceExportPreference;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStoreCodec;
import org.geocedg.common.importer.dxf.DxfReferenceStorePolicy;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geogebra.desktop.main.undo.UndoManagerD;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * PRE-G9B-MAINT-A-DXF0-RC: the document store {@code cedg-reference-store/v1} in the Desktop
 * product, matrix cases RC-1 to RC-5, RC-8 to RC-12, RC-15 to RC-23, RC-25 and SEP-5. The
 * codec-level cases are in {@code PreG9BMaintADxf0RcCodecTest}, the routes of section 7.1
 * (C-1), Classic (C-3) and the scanners (C-5) in the converted RC-S0 classes, the budget
 * part of C-5 in {@code PreG9BMaintADxf0RcBudgetTest}.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class PreG9BMaintADxf0RcDesktopTest {
	private static final String W = "0.7071067811865476";

	@TempDir
	Path temporary;

	// ------------------------------------------------------------------ fixtures

	/** Rational quarter circle Q1, polynomial cubic C1 and a spline with groups 210 and 230. */
	static String dxf() {
		StringBuilder text = new StringBuilder();
		String[] header = {"0", "SECTION", "2", "HEADER", "9", "$ACADVER", "1", "AC1015", "9",
			"$INSUNITS", "70", "4", "0", "ENDSEC", "0", "SECTION", "2", "ENTITIES"};
		String[] quarter = {"0", "SPLINE", "5", "Q1", "8", "REF", "70", "12", "71", "2", "72",
			"6", "73", "3", "40", "0.0", "40", "0.0", "40", "0.0", "40", "1.0", "40", "1.0", "40",
			"1.0", "41", "1.0", "41", W, "41", "1.0", "10", "1.0", "20", "0.0", "30", "0.0",
			"10", "1.0", "20", "1.0", "30", "0.0", "10", "0.0", "20", "1.0", "30", "0.0"};
		String[] cubic = {"0", "SPLINE", "5", "C1", "8", "CURVES", "70", "8", "71", "3", "72",
			"9", "73", "5", "40", "0", "40", "0", "40", "0", "40", "0", "40", "0.5", "40", "1",
			"40", "1", "40", "1", "40", "1", "10", "0", "20", "0", "30", "0", "10", "1", "20",
			"2", "30", "0", "10", "2", "20", "-1", "30", "0", "10", "3", "20", "2", "30", "0",
			"10", "4", "20", "0", "30", "0"};
		String[] normal = {"0", "SPLINE", "5", "N1", "8", "REF", "210", "-0.0", "230", "0.5",
			"70", "8", "71", "1", "72", "4", "73", "2", "40", "0", "40", "0", "40", "1", "40",
			"1", "10", "0", "20", "0", "30", "0", "10", "1", "20", "1", "30", "0"};
		for (String[] part : new String[][] {header, quarter, cubic, normal,
			{"0", "ENDSEC", "0", "EOF"}}) {
			for (String line : part) {
				text.append(line).append('\n');
			}
		}
		return text.toString();
	}

	private Path dxfFile() throws Exception {
		Path file = temporary.resolve("rc-references.dxf");
		if (!Files.exists(file)) {
			Files.writeString(file, dxf(), StandardCharsets.US_ASCII);
		}
		return file;
	}

	/** Imports the three references through the real import action; returns the texts shown. */
	private List<String> importReferences(AppGeoCeDG app) throws Exception {
		Path dxf = dxfFile();
		List<String> shown = new ArrayList<>();
		app.getDxfReferenceImport().setPorts(host -> dxf.toFile(),
				(host, preview) -> DxfAffineTransform.IDENTITY,
				(host, title, text, details) -> shown.add(text), host -> { });
		assertNotNull(app.getDxfReferenceImport().importFile(dxf.toFile()));
		return shown;
	}

	private static List<String> ids(AppGeoCeDG app) {
		return app.getDxfReferenceSession().entries().stream().map(e -> e.id().hex()).toList();
	}

	private static DxfReferenceId id(AppGeoCeDG app, int index) {
		return app.getDxfReferenceSession().entries().get(index).id();
	}

	private static byte[] storeEntry(byte[] archive) throws Exception {
		return entries(archive).get(STORE_ENTRY);
	}

	private Path save(AppGeoCeDG app, String name) {
		Path file = temporary.resolve(name);
		assertTrue(app.saveGeoGebraFile(file.toFile()), name);
		return file;
	}

	private static AppGeoCeDG open(Path file) {
		AppGeoCeDG app = G9U1TestApp.create();
		assertTrue(app.loadFile(file.toFile(), false), file.toString());
		return app;
	}

	private static String constructionSection(AppGeoCeDG app) {
		return PreG9BMaintADxf0RcS0OpenRoutesTest.constructionSection(app.getXML());
	}

	// ------------------------------------------------------------------ RC-1, RC-2, RC-3

	@Test
	void rc01AndRc02SaveAndReopenKeepEveryReferenceAndTheEntryBytes() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		eval(app, "A=(1,2)");
		importReferences(app);
		GeoCeDGDxfReferenceSession store = app.getDxfReferenceSession();
		assertEquals(3, store.size());
		store.setVisible(id(app, 1), false);
		assertTrue(GeoCeDGDxfReferenceImport.rename(app, id(app, 0), "South profile") == null);
		assertTrue(GeoCeDGDxfReferenceImport.setExportPreference(app, id(app, 2),
				DxfReferenceExportPreference.EXCLUDE) == null);
		DxfReferenceStoreSnapshot before = store.snapshot();
		Path file = save(app, "rc1.cedg");
		byte[] entry = storeEntry(Files.readAllBytes(file));
		assertArrayEquals(DxfReferenceStoreCodec.toBytes(before), entry);
		List<String> names = entryNames(Files.readAllBytes(file));
		assertEquals(names.indexOf(XML_ENTRY) - 1, names.indexOf(STORE_ENTRY));

		AppGeoCeDG reopened = open(file);
		DxfReferenceStoreSnapshot after = reopened.getDxfReferenceSession().snapshot();
		assertEquals(before.size(), after.size());
		for (int i = 0; i < before.size(); i++) {
			DxfStoredReference e = before.references().get(i);
			DxfStoredReference a = after.references().get(i);
			assertEquals(e.id(), a.id());
			assertEquals(e.name(), a.name());
			assertEquals(e.visible(), a.visible());
			assertSame(e.exportPreference(), a.exportPreference());
			assertEquals(e.reference().sourceDigest(), a.reference().sourceDigest());
			assertEquals(e.reference().dataDigest(), a.reference().dataDigest());
			assertSame(e.reference().nature(), a.reference().nature());
			assertEquals(e.reference().diagnostics(), a.reference().diagnostics());
			assertEquals(e.reference().normalGroups(), a.reference().normalGroups());
			assertEquals(e.reference().tessellation().size(), a.reference().tessellation().size());
			for (int k = 0; k < e.reference().tessellation().size(); k++) {
				assertEquals(Double.doubleToRawLongBits(e.reference().tessellation().x(k)),
						Double.doubleToRawLongBits(a.reference().tessellation().x(k)));
			}
		}
		assertTrue(reopened.isSaved(), "an opened document is saved");
		// RC-2: save, reopen, save: the entry bytes are identical, no timestamp
		Path again = save(reopened, "rc2.cedg");
		assertArrayEquals(entry, storeEntry(Files.readAllBytes(again)));
	}

	@Test
	void rc03AnEmptyStoreWritesNoEntry() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		eval(app, "A=(1,2)");
		Path file = save(app, "rc3.cedg");
		assertFalse(entryNames(Files.readAllBytes(file)).contains(STORE_ENTRY));
		importReferences(app);
		for (DxfStoredReference stored : app.getDxfReferenceSession().entries()) {
			app.getDxfReferenceSession().remove(stored.id());
		}
		assertTrue(app.getDxfReferenceSession().isEmpty());
		Path emptied = save(app, "rc3-emptied.cedg");
		assertEquals(entryNames(Files.readAllBytes(file)),
				entryNames(Files.readAllBytes(emptied)), "the inventory of the base writer");
	}

	// ------------------------------------------------------------------ RC-4

	@Test
	void rc04ExistingDocumentsKeepTheirInventoryAndConstruction() throws Exception {
		Path root = PreG9BCu0Corpus.repositoryRoot();
		List<Path> corpus = new ArrayList<>();
		try (Stream<Path> files = Files.list(root.resolve(
				"models/regression/pre-g9b-r6-plus-c-export-completion/fixtures"))) {
			files.filter(path -> path.toString().endsWith(".cedg")).sorted().forEach(corpus::add);
		}
		corpus.add(root.resolve("source/desktop/desktop/src/test/resources/org/geocedg/desktop/"
				+ "cu7-general-creation/TestM08-S.cedg"));
		assertTrue(corpus.size() >= 5, String.valueOf(corpus));
		for (Path document : corpus) {
			byte[] original = Files.readAllBytes(document);
			for (String name : entryNames(original)) {
				assertFalse(name.startsWith("geocedg_") && !"geocedg_defaults_v2.xml".equals(name),
						document + " carries an unknown GeoCeDG entry " + name);
			}
			AppGeoCeDG app = open(document);
			assertTrue(app.getDxfReferenceSession().isEmpty(), document.toString());
			String construction = constructionSection(app);
			Path saved = save(app, "rc4-" + document.getFileName());
			byte[] resaved = Files.readAllBytes(saved);
			assertFalse(entryNames(resaved).contains(STORE_ENTRY), document.toString());
			AppGeoCeDG reopened = open(saved);
			assertEquals(construction, constructionSection(reopened), document.toString());
			Path second = save(reopened, "rc4-second-" + document.getFileName());
			assertEquals(entryNames(resaved), entryNames(Files.readAllBytes(second)),
					document.toString());
			assertArrayEquals(entries(resaved).get(XML_ENTRY),
					entries(Files.readAllBytes(second)).get(XML_ENTRY), document.toString());
		}
	}

	// ------------------------------------------------------------------ RC-5

	@Test
	void rc05FutureVersionsAndUnknownEntriesFailClosedAndKeepThePreviousDocument()
			throws Exception {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "T=(7,7)");
		byte[] base = GeoCeDGExpertIntegrity.nativeArchive(author);
		String store = new String(PreG9BMaintADxf0RcS0Fixtures.storeBytes(),
				StandardCharsets.UTF_8);
		Map<String, byte[]> cases = new LinkedHashMap<>();
		cases.put("UNSUPPORTED_STORE_VERSION", PreG9BMaintADxf0RcS0Fixtures.withEntry(base,
				STORE_ENTRY, store.replace("cedg-reference-store/v1", "cedg-reference-store/v2")
						.getBytes(StandardCharsets.UTF_8)));
		cases.put("UNKNOWN_GEOCEDG_ENTRY", PreG9BMaintADxf0RcS0Fixtures.withEntry(base,
				"geocedg_future.xml", "<x/>".getBytes(StandardCharsets.UTF_8)));
		String twin = STORE_ENTRY.substring(0, STORE_ENTRY.length() - 1) + "X";
		Map<String, byte[]> twice = new LinkedHashMap<>();
		for (Map.Entry<String, byte[]> part : entries(base).entrySet()) {
			if (XML_ENTRY.equals(part.getKey())) {
				twice.put(STORE_ENTRY, PreG9BMaintADxf0RcS0Fixtures.storeBytes());
				twice.put(twin, PreG9BMaintADxf0RcS0Fixtures.storeBytes());
			}
			twice.put(part.getKey(), part.getValue());
		}
		// the ZIP writer refuses duplicates: rename the twin in both headers (same length)
		byte[] duplicated = replaceAll(PreG9BMaintADxf0RcS0Fixtures.zip(twice),
				twin.getBytes(StandardCharsets.US_ASCII),
				STORE_ENTRY.getBytes(StandardCharsets.US_ASCII));
		cases.put("UNKNOWN_GEOCEDG_ENTRY ", duplicated);
		for (Map.Entry<String, byte[]> item : cases.entrySet()) {
			AppGeoCeDG app = G9U1TestApp.create();
			eval(app, "A=(1,2)");
			importReferences(app);
			save(app, "rc5-own-" + item.getKey().trim() + ".cedg");
			File currentFile = app.getCurrentFile();
			DxfReferenceStoreSnapshot store0 = app.getDxfReferenceSession().snapshot();
			String construction = constructionSection(app);
			List<String> messages = new ArrayList<>();
			app.setUnitLoadErrorSink(messages::add);
			Path target = temporary.resolve("rc5-target-" + item.getKey().trim() + ".cedg");
			Files.write(target, item.getValue());
			assertFalse(app.loadFile(target.toFile(), false), item.getKey());
			assertSame(store0, app.getDxfReferenceSession().snapshot(), item.getKey());
			assertEquals(construction, constructionSection(app), item.getKey());
			assertEquals(currentFile, app.getCurrentFile(), item.getKey());
			assertTrue(app.isSaved(), item.getKey());
			assertArrayEquals(item.getValue(), Files.readAllBytes(target), "file never altered");
			assertEquals(1, messages.size(), item.getKey());
			assertTrue(messages.get(0).contains(item.getKey().trim()), messages.get(0));
			assertTrue(messages.get(0).contains("The previous document is kept"), messages.get(0));
		}
	}

	private static byte[] replaceAll(byte[] data, byte[] from, byte[] to) {
		byte[] copy = data.clone();
		for (int i = 0; i + from.length <= copy.length; i++) {
			boolean match = true;
			for (int j = 0; j < from.length && match; j++) {
				match = copy[i + j] == from[j];
			}
			if (match) {
				System.arraycopy(to, 0, copy, i, to.length);
			}
		}
		return copy;
	}

	// ------------------------------------------------------------------ RC-8, RC-9

	@Test
	void rc08ASaveWithAnInvalidStoreIsRejectedByThePreflight() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		eval(app, "A=(1,2)");
		importReferences(app);
		Path file = save(app, "rc8.cedg");
		byte[] previous = Files.readAllBytes(file);
		DxfStoredReference first = app.getDxfReferenceSession().entries().get(0);
		// a name beyond 1024 bytes cannot come from a rename; installed directly it makes
		// the written entry invalid, so the save preflight rejects the bytes
		app.getDxfReferenceSession().install(DxfReferenceStoreSnapshot.of(List.of(
				first.withName("x".repeat(1025)))));
		final String construction = constructionSection(app);
		assertFalse(app.saveGeoGebraFile(file.toFile()));
		assertArrayEquals(previous, Files.readAllBytes(file), "the previous file is unchanged");
		assertEquals(construction, constructionSection(app));
	}

	@Test
	void rc09StoreOperationsStayOutsideUndo() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		UndoManagerD undo = PreG9BR6PlusA1LayerWorkspaceTest.undo(app);
		PreG9BR6PlusA1LayerWorkspaceTest.baseline(undo);
		eval(app, "A=(0,0)");
		PreG9BR6PlusA1LayerWorkspaceTest.awaitStore(app, undo);
		eval(app, "B=(1,0)");
		PreG9BR6PlusA1LayerWorkspaceTest.awaitStore(app, undo);
		int history = undo.getHistorySize();
		final String construction = constructionSection(app);
		importReferences(app);
		GeoCeDGDxfReferenceSession store = app.getDxfReferenceSession();
		store.setVisible(id(app, 0), false);
		store.setVisible(id(app, 0), true);
		assertTrue(GeoCeDGDxfReferenceImport.rename(app, id(app, 1), "renamed") == null);
		assertTrue(GeoCeDGDxfReferenceImport.setExportPreference(app, id(app, 1),
				DxfReferenceExportPreference.INCLUDE) == null);
		store.remove(id(app, 2));
		assertEquals(history, undo.getHistorySize(), "no Undo step");
		assertEquals(construction, constructionSection(app));
		DxfReferenceStoreSnapshot snapshot = store.snapshot();
		undo.undo();
		assertSame(snapshot, store.snapshot(), "Undo never touches the store");
		undo.redo();
		assertSame(snapshot, store.snapshot(), "Redo never touches the store");
		assertFalse(app.isSaved(), "store operations mark the document modified");
	}

	// ------------------------------------------------------------------ RC-10, RC-11, RC-12

	@Test
	void rc10CopyPasteBetweenDocumentsNeverTransportsReferences() throws Exception {
		AppGeoCeDG source = G9U1TestApp.create();
		eval(source, "Q=(5,5)");
		importReferences(source);
		AppGeoCeDG target = G9U1TestApp.create();
		eval(target, "R=(1,1)");
		importReferences(target);
		DxfReferenceStoreSnapshot sourceStore = source.getDxfReferenceSession().snapshot();
		DxfReferenceStoreSnapshot targetStore = target.getDxfReferenceSession().snapshot();
		((GeoCeDGCopyPaste) target.getCopyPaste()).insertFrom(source, target,
				new LinkedHashSet<>(), false);
		assertNotNull(target.getKernel().lookupLabel("Q"));
		assertSame(sourceStore, source.getDxfReferenceSession().snapshot());
		assertSame(targetStore, target.getDxfReferenceSession().snapshot());
	}

	@Test
	void rc11InsertFileRejectsAFutureStoreAndNeverTransfersReferences() throws Exception {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "T=(7,7)");
		byte[] base = GeoCeDGExpertIntegrity.nativeArchive(author);
		Path future = temporary.resolve("rc11-future.cedg");
		Files.write(future, PreG9BMaintADxf0RcS0Fixtures.withEntry(base, STORE_ENTRY,
				new String(PreG9BMaintADxf0RcS0Fixtures.storeBytes(), StandardCharsets.UTF_8)
						.replace("cedg-reference-store/v1", "cedg-reference-store/v2")
						.getBytes(StandardCharsets.UTF_8)));
		AppGeoCeDG receiver = G9U1TestApp.create();
		eval(receiver, "R=(1,1)");
		importReferences(receiver);
		receiver.setSaved();
		PreG9BR6PlusA1LayerWorkspaceTest.baseline(PreG9BR6PlusA1LayerWorkspaceTest.undo(receiver));
		DxfReferenceStoreSnapshot before = receiver.getDxfReferenceSession().snapshot();
		GeoCeDGDocumentInsertion.Result rejected = PreG9BR6PlusF3Fixtures.insert(receiver,
				future.toFile());
		assertFalse(rejected.getOutcome() == GeoCeDGDocumentInsertion.Outcome.INSERTED);
		assertNull(receiver.getKernel().lookupLabel("T"));
		assertSame(before, receiver.getDxfReferenceSession().snapshot());
	}

	@Test
	void rc12ThePromptCoversAChangeOfTheStoreOnly() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		eval(app, "A=(1,2)");
		Path file = save(app, "rc12.cedg");
		assertTrue(app.isSaved());
		importReferences(app);
		assertFalse(app.isSaved(), "the import marks the document modified");
		DxfReferenceStoreSnapshot before = app.getDxfReferenceSession().snapshot();
		byte[] onDisk = Files.readAllBytes(file);
		try (MockedStatic<JOptionPane> dialogs = Mockito.mockStatic(JOptionPane.class)) {
			dialogs.when(() -> JOptionPane.showOptionDialog(any(), any(), any(), anyInt(),
					anyInt(), any(), any(), any())).thenReturn(2);
			dialogs.when(() -> JOptionPane.showConfirmDialog(any(), any(), any(), anyInt(),
					anyInt(), any())).thenReturn(2);
			assertFalse(app.clearConstruction(), "New is cancelled at the save prompt");
			app.setCurrentFile(null);
			app.reset();
		}
		assertSame(before, app.getDxfReferenceSession().snapshot());
		assertNotNull(app.getKernel().lookupLabel("A"));
		assertArrayEquals(onDisk, Files.readAllBytes(file), "nothing written without saving");
	}

	// ------------------------------------------------------------------ RC-15, RC-16, RC-17

	@Test
	void rc15TheConstructionIsIndependentOfTheStore() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		eval(app, "A=(1,2)");
		eval(app, "B=(3,4)");
		eval(app, "s=Segment(A,B)");
		String construction = constructionSection(app);
		int objects = app.getKernel().getConstruction().getGeoSetConstructionOrder().size();
		importReferences(app);
		assertEquals(construction, constructionSection(app), "construction XML");
		assertFalse(app.getXML().contains("dxf-spline-reference"));
		assertEquals(objects, app.getKernel().getConstruction().getGeoSetConstructionOrder()
				.size(), "no object, no graph node");
		AppGeoCeDG reopened = open(save(app, "rc15.cedg"));
		assertEquals(construction, constructionSection(reopened), "after reopen");
		for (DxfStoredReference stored : reopened.getDxfReferenceSession().entries()) {
			reopened.getDxfReferenceSession().remove(stored.id());
		}
		assertEquals(construction, constructionSection(reopened), "after removal");
	}

	@Test
	void rc16IdentifiersAreFreshForEveryImportAndStableAcrossSaveAs() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		importReferences(app);
		List<String> shown = importReferences(app);
		List<String> ids = ids(app);
		assertEquals(6, ids.size());
		assertEquals(6, new HashSet<>(ids).size(), "two imports of one file: new ids");
		for (String hex : ids) {
			assertTrue(hex.matches("[0-9a-f]{32}"), hex);
		}
		assertEquals(app.getDxfReferenceSession().entries().get(0).reference().dataDigest(),
				app.getDxfReferenceSession().entries().get(3).reference().dataDigest());
		assertTrue(shown.get(0).contains("SAME_DATA_AS_REFERENCE"), shown.get(0));
		Path first = save(app, "rc16-a.cedg");
		Path copy = temporary.resolve("rc16-copy.cedg");
		Files.copy(first, copy);
		Path saveAs = save(open(first), "rc16-b.cedg");
		assertEquals(ids, ids(open(saveAs)), "stable after Save As");
		assertEquals(ids, ids(open(copy)), "stable after a file copy");
	}

	@Test
	void rc17MutationsAreCheckedExactlyAgainstTheBudget() throws Exception {
		DxfReferenceStorePolicy policy = DxfReferenceStorePolicy.of(3, 85);
		AppGeoCeDG app;
		try (AutoCloseable seam = GeoCeDGDxfReferenceSession.useStationPolicyForTesting(policy)) {
			app = G9U1TestApp.create();
		}
		assertEquals(policy, app.referenceStorePolicy());
		importReferences(app);
		assertEquals(3, app.getDxfReferenceSession().size());
		DxfReferenceStoreSnapshot full = app.getDxfReferenceSession().snapshot();
		List<String> shown = importReferences(app);
		assertSame(full, app.getDxfReferenceSession().snapshot(), "rejected as a whole");
		assertTrue(shown.get(0).contains("STORE_BUDGET_EXCEEDED"), shown.get(0));
		assertTrue(shown.get(0).contains("Required: 6 references"), shown.get(0));
		// a rename or a preference change past the byte budget is refused
		long maxBytes = policy.maxEntryBytes();
		long bytes = DxfReferenceStoreCodec.usage(full).bytes();
		long remaining = maxBytes - bytes;
		int index = 0;
		int element = "<name text=\"\"/>".length();
		while (remaining > 0) {
			long take = remaining - element;
			int length = (int) Math.min(DxfReferenceStorePolicy.STRING_MAX_BYTES, take);
			if (take > length && take - length <= element) {
				length -= element + 1;
			}
			assertTrue(length > 0 && index < 3, "budget reachable by renames");
			assertNull(GeoCeDGDxfReferenceImport.rename(app, id(app, index), "n".repeat(length)));
			remaining -= length + element;
			index++;
		}
		assertEquals(maxBytes, DxfReferenceStoreCodec.usage(app.getDxfReferenceSession()
				.snapshot()).bytes(), "exactly at the byte budget");
		DxfReferenceStoreSnapshot atBudget = app.getDxfReferenceSession().snapshot();
		String refusal = GeoCeDGDxfReferenceImport.setExportPreference(app, id(app, 2),
				DxfReferenceExportPreference.INCLUDE);
		assertNotNull(refusal);
		assertTrue(refusal.contains("STORE_BUDGET_EXCEEDED"), refusal);
		assertNotNull(GeoCeDGDxfReferenceImport.rename(app, id(app, 0),
				app.getDxfReferenceSession().entries().get(0).name() + "x"));
		assertSame(atBudget, app.getDxfReferenceSession().snapshot(), "nothing changed");
		Path saved = save(app, "rc17.cedg");
		assertTrue(entryNames(Files.readAllBytes(saved)).contains(STORE_ENTRY), "still savable");
	}

	// ------------------------------------------------------------------ RC-18 to RC-23

	@Test
	void rc18TheApiArchiveRoutesRoundTripTheStore() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		eval(app, "A=(1,2)");
		importReferences(app);
		List<String> ids = ids(app);
		assertTrue(entryNames(app.getGgbApi().getGGBfile()).contains(STORE_ENTRY));
		String base64 = app.getGgbApi().getBase64();
		AppGeoCeDG other = G9U1TestApp.create();
		eval(other, "Z=(9,9)");
		other.getGgbApi().setBase64(base64);
		assertNotNull(other.getKernel().lookupLabel("A"));
		assertEquals(ids, ids(other));
		assertTrue(other.isSaved());
		// a non-API clearing setXML (tool creation, preference reload) leaves the store alone
		DxfReferenceStoreSnapshot store = other.getDxfReferenceSession().snapshot();
		other.setXML(other.getXML(), true);
		assertSame(store, other.getDxfReferenceSession().snapshot());
		// the API clearing setXML installs an empty store with the new construction
		other.getGgbApi().setXML(other.getXML());
		assertTrue(other.getDxfReferenceSession().isEmpty());
		assertNotNull(other.getKernel().lookupLabel("A"));
		// a Base64 archive with a malformed store leaves document and store as they were
		AppGeoCeDG third = G9U1TestApp.create();
		eval(third, "Y=(3,3)");
		importReferences(third);
		DxfReferenceStoreSnapshot thirdStore = third.getDxfReferenceSession().snapshot();
		Map<String, byte[]> parts = new LinkedHashMap<>(entries(Base64.getDecoder()
				.decode(base64)));
		parts.put(STORE_ENTRY, new String(parts.get(STORE_ENTRY), StandardCharsets.UTF_8)
				.replace("count=\"3\"", "count=\"4\"").getBytes(StandardCharsets.UTF_8));
		third.getGgbApi().setBase64(Base64.getEncoder().encodeToString(
				PreG9BMaintADxf0RcS0Fixtures.zip(parts)));
		assertSame(thirdStore, third.getDxfReferenceSession().snapshot());
		assertNotNull(third.getKernel().lookupLabel("Y"));
		assertNull(third.getKernel().lookupLabel("A"));
	}

	@Test
	void rc19AndSep5ReferencesReopenCompleteWithoutTheDxfFile() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		importReferences(app);
		String details = GeoCeDGDxfReferenceText.inspector(app,
				app.getDxfReferenceSession().entries().get(1), app.getDxfReferenceSession()
						.snapshot());
		Path file = save(app, "rc19.cedg");
		Files.delete(dxfFile());
		assertFalse(Files.exists(temporary.resolve("rc-references.dxf")));
		AppGeoCeDG reopened = open(file);
		assertEquals(3, reopened.getDxfReferenceSession().size());
		assertEquals(details, GeoCeDGDxfReferenceText.inspector(reopened,
				reopened.getDxfReferenceSession().entries().get(1),
				reopened.getDxfReferenceSession().snapshot()), "details identical");
	}

	@Test
	void rc20RecoverySnapshotsCarryTheStoreDeterministically() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		eval(app, "A=(1,2)");
		importReferences(app);
		DxfReferenceStoreSnapshot store = app.getDxfReferenceSession().snapshot();
		GeoCeDGRecoverySnapshot first = GeoCeDGRecoverySnapshot.capture(app, "rc20-a");
		GeoCeDGRecoverySnapshot second = GeoCeDGRecoverySnapshot.capture(app, "rc20-b");
		assertArrayEquals(storeEntry(first.getArchive()), storeEntry(second.getArchive()));
		assertSame(store, app.getDxfReferenceSession().snapshot(), "the live store never changed");
		first.release();
		second.release();
	}

	@Test
	void rc21RenameRespectsTheStringLimitAndNeverTruncates() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		importReferences(app);
		DxfReferenceStoreSnapshot before = app.getDxfReferenceSession().snapshot();
		String refusal = GeoCeDGDxfReferenceImport.rename(app, id(app, 0), "&".repeat(205));
		assertNotNull(refusal);
		assertTrue(refusal.contains("STRING_TOO_LONG"), refusal);
		assertSame(before, app.getDxfReferenceSession().snapshot());
		String exact = "\u00e9\\ <" + "a".repeat(1011);
		assertEquals(1024, DxfReferenceStoreCodec.escapedLength(exact));
		assertNull(GeoCeDGDxfReferenceImport.rename(app, id(app, 0), exact));
		AppGeoCeDG reopened = open(save(app, "rc21.cedg"));
		assertEquals(exact, reopened.getDxfReferenceSession().entries().get(0).name());
		assertNull(GeoCeDGDxfReferenceImport.rename(reopened, id(reopened, 0), null));
		assertNull(reopened.getDxfReferenceSession().entries().get(0).name());
	}

	@Test
	void rc22RemovalConfirmationNamesTheDerivedConstructions() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		eval(app, "A=(1,2)");
		importReferences(app);
		DxfStoredReference stored = app.getDxfReferenceSession().entries().get(0);
		String plain = GeoCeDGDxfReferenceText.removeConfirmation(app, stored,
				app.getDxfReferenceSession().derivedConstructionCount(stored.id()));
		assertEquals("Remove the reference REF \u00b7 Q1 from the document? This is not undoable.",
				plain);
		app.getDxfReferenceSession().setDerivedConstructions(reference -> 2);
		String derived = GeoCeDGDxfReferenceText.removeConfirmation(app, stored,
				app.getDxfReferenceSession().derivedConstructionCount(stored.id()));
		assertTrue(derived.endsWith("2 derived constructions will remain."), derived);
		String construction = constructionSection(app);
		assertTrue(app.getDxfReferenceSession().remove(stored.id()));
		assertEquals(construction, constructionSection(app), "constructions remain");
		app.setLanguage(Locale.forLanguageTag("es"));
		try {
			assertTrue(GeoCeDGDxfReferenceText.removeConfirmation(app,
					app.getDxfReferenceSession().entries().get(0), 2)
					.endsWith("Se conservar\u00e1n 2 construcciones derivadas."));
		} finally {
			app.setLanguage(Locale.ENGLISH);
		}
	}

	@Test
	void rc23ABudgetRejectionNamesTheRequiredValuesAndKeepsTheDocument() throws Exception {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "T=(7,7)");
		importReferences(author);
		Path file = save(author, "rc23.cedg");
		byte[] onDisk = Files.readAllBytes(file);
		AppGeoCeDG small;
		try (AutoCloseable seam = GeoCeDGDxfReferenceSession.useStationPolicyForTesting(
				DxfReferenceStorePolicy.of(2, 1_000))) {
			small = G9U1TestApp.create();
		}
		eval(small, "A=(1,2)");
		List<String> messages = new ArrayList<>();
		small.setUnitLoadErrorSink(messages::add);
		String construction = constructionSection(small);
		assertFalse(small.loadFile(file.toFile(), false));
		assertEquals(construction, constructionSection(small), "the previous document stays");
		assertArrayEquals(onDisk, Files.readAllBytes(file), "the file is never altered");
		assertEquals(1, messages.size());
		assertTrue(messages.get(0).contains("STORE_BUDGET_EXCEEDED"), messages.get(0));
		assertTrue(messages.get(0).contains("Required: 3 references"), messages.get(0));
		assertTrue(messages.get(0).contains("cedg.references.store.budget"), messages.get(0));
		AppGeoCeDG raised;
		try (AutoCloseable seam = GeoCeDGDxfReferenceSession.useStationPolicyForTesting(
				DxfReferenceStorePolicy.of(3, 1_000))) {
			raised = G9U1TestApp.create();
		}
		assertTrue(raised.loadFile(file.toFile(), false), "accepted after an explicit increase");
		assertEquals(3, raised.getDxfReferenceSession().size());
	}

	// ------------------------------------------------------------------ RC-25 and texts

	@Test
	void rc25NormalGroupsSurviveSaveReopenAndSecondSave() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		importReferences(app);
		DxfSplineReference normal = app.getDxfReferenceSession().entries().get(2).reference();
		assertEquals(List.of(210, 230), normal.normalGroups());
		Path file = save(app, "rc25.cedg");
		String entry = new String(storeEntry(Files.readAllBytes(file)), StandardCharsets.UTF_8);
		assertTrue(entry.contains("normalGroups=\"210 230\" normal=\"8000000000000000"
				+ " 3fe0000000000000\""), entry);
		AppGeoCeDG reopened = open(file);
		DxfSplineReference again = reopened.getDxfReferenceSession().entries().get(2).reference();
		assertEquals(List.of(210, 230), again.normalGroups());
		assertEquals(Double.doubleToRawLongBits(-0.0),
				Double.doubleToRawLongBits(again.normalGroupValue(210)));
		assertArrayEquals(storeEntry(Files.readAllBytes(file)),
				storeEntry(Files.readAllBytes(save(reopened, "rc25-again.cedg"))));
		String details = GeoCeDGDxfReferenceText.inspector(reopened,
				reopened.getDxfReferenceSession().entries().get(2),
				reopened.getDxfReferenceSession().snapshot());
		assertTrue(details.contains("210=-0.0, 230=0.5 / (-0.0, 0.0, 0.5)"), details);
	}

	@Test
	void theManagerTextsSayTheReferencesAreSaved() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		importReferences(app);
		DxfStoredReference stored = app.getDxfReferenceSession().entries().get(0);
		String inspector = GeoCeDGDxfReferenceText.inspector(app, stored,
				app.getDxfReferenceSession().snapshot());
		assertTrue(inspector.startsWith("Imported reference, read-only; saved in the document"),
				inspector);
		assertTrue(inspector.contains("Identifier in the document: " + stored.id().hex()),
				inspector);
		assertTrue(inspector.contains("DXF export: Automatic"), inspector);
		assertEquals("Read-only references, saved with the document.",
				app.layerText("DxfReference.StoredHint"));
		app.setLanguage(Locale.forLanguageTag("es"));
		try {
			assertTrue(GeoCeDGDxfReferenceText.inspector(app, stored,
					app.getDxfReferenceSession().snapshot()).startsWith(
							"Referencia importada, solo lectura; guardada en el documento"));
		} finally {
			app.setLanguage(Locale.ENGLISH);
		}
	}

	@Test
	void theSnapshotIdentityChangesOnEveryChangeAndOnlyThen() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		GeoCeDGDxfReferenceSession store = app.getDxfReferenceSession();
		assertSame(DxfReferenceStoreSnapshot.EMPTY, store.snapshot());
		importReferences(app);
		DxfReferenceStoreSnapshot first = store.snapshot();
		assertSame(first, store.snapshot(), "unchanged store, same instance");
		assertSame(first.references().get(0), store.find(id(app, 0)));
		store.setVisible(id(app, 0), false);
		DxfReferenceStoreSnapshot second = store.snapshot();
		assertNotSame(first, second);
		assertFalse(store.setVisible(DxfReferenceId.parse("ffffffffffffffffffffffffffffffff"),
				true), "an unknown id changes nothing");
		assertSame(second, store.snapshot());
		assertNull(store.find(DxfReferenceId.parse("ffffffffffffffffffffffffffffffff")));
		Set<Object> seen = new HashSet<>(List.of(first, second));
		assertEquals(2, seen.size());
	}

	@Test
	void theImportReportNamesAnImportRejectedForItsStrings() throws Exception {
		AppGeoCeDG app = G9U1TestApp.create();
		Path dxf = temporary.resolve("rc-long-handle.dxf");
		Files.writeString(dxf, dxf().replace("5\nQ1\n", "5\n" + "H".repeat(1025) + "\n"),
				StandardCharsets.US_ASCII);
		List<String> shown = new ArrayList<>();
		app.getDxfReferenceImport().setPorts(host -> dxf.toFile(),
				(host, preview) -> DxfAffineTransform.IDENTITY,
				(host, title, text, details) -> shown.add(text), host -> { });
		assertNotNull(app.getDxfReferenceImport().importFile(dxf.toFile()));
		assertTrue(app.getDxfReferenceSession().isEmpty(), "rejected as a whole");
		assertTrue(shown.get(0).contains("STRING_TOO_LONG"), shown.get(0));
		assertTrue(app.isSaved(), "a rejected import changes nothing");
		File unused = dxf.toFile();
		assertTrue(unused.exists());
	}
}
