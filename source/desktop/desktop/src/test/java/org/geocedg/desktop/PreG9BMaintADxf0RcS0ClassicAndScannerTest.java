/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.G9U1TestApp.eval;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.STORE_ENTRY;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.XML_ENTRY;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.entryNames;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.withEntry;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0Fixtures.withStore;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0OpenRoutesTest.archiveOf;
import static org.geocedg.desktop.PreG9BMaintADxf0RcS0OpenRoutesTest.externalImages;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.geocedg.common.importer.dxf.DxfAffineTransform;
import org.geocedg.common.importer.dxf.DxfDiagnostic;
import org.geocedg.common.importer.dxf.DxfImportLimits;
import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStoreCodec;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfSplineReader;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.math.bspline.BSplineCanonicalEncoding;
import org.geocedg.common.math.bspline.BSplineData;
import org.geogebra.common.kernel.Kernel;
import org.geogebra.common.kernel.geos.GeoAngle;
import org.geogebra.common.main.HTML5Export;
import org.geogebra.desktop.CommandLineArguments;
import org.geogebra.desktop.geogebra3D.App3D;
import org.geogebra.desktop.gui.view.consprotocol.ConstructionProtocolViewD;
import org.geogebra.desktop.io.DocumentArchivePreflight;
import org.geogebra.desktop.main.AppD;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * {@code cedg-reference-store/v1} section 14 with the fixture entry: the fixture against the
 * importer and the codec, the GeoCeDG reader and writer with the entry, C-3 (GeoCeDG Classic
 * on every save route) and C-5 (expert inspection, angle-mode check of Insert File, expert
 * worker, recovery snapshot).
 *
 * <p>Written by PRE-G9B-MAINT-A-DXF0-RC-S0 to pin the behaviour before the store existed
 * (its report stays the historical record). PRE-G9B-MAINT-A-DXF0-RC turned the pins its
 * implementation changes into regression tests of the contract: GeoCeDG reads the entry into
 * the store and writes it back byte for byte (RC-S0: empty image, dropped on save, F1/F3);
 * Classic preserves it opaquely on every save route (section 7.2; RC-S0: silent loss, C-3);
 * the scanners recognize and validate it under the policy (section 5.3; RC-S0: refused at any
 * size, C-5), and the angle-mode check no longer lets an invalid store before the XML end as
 * ORDINARY (OBS-RC-S0-2, for the store; the generic case of another large entry is kept as it
 * was).</p>
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class PreG9BMaintADxf0RcS0ClassicAndScannerTest {
	private static final String PHANTOM_IMAGE = "geocedg_references.png";
	private static final int FOUR_MIB = 4 * 1024 * 1024;
	private static final int EIGHT_MIB = 8 * 1024 * 1024;

	@TempDir
	Path temporary;

	// ------------------------------------------------------------------ fixture

	/**
	 * The synthetic entry is the section 5.1 form of a real import of its DXF: every value,
	 * the provenance, the counter of section 5.2 item 12 and both digests, which the
	 * canonical encoding recomputes.
	 */
	@Test
	void theFixtureEntryIsTheStoredFormOfARealImport() throws Exception {
		DxfImportReport report = DxfSplineReader.read(PreG9BMaintADxf0RcS0Fixtures.dxfBytes(),
				PreG9BMaintADxf0RcS0Fixtures.DXF_BASE_NAME, DxfAffineTransform.IDENTITY,
				PreG9BMaintADxf0RcS0Fixtures.DOCUMENT_UNIT, DxfImportLimits.DEFAULT);
		assertNull(report.fileCause());
		assertEquals(1, report.records().size());
		DxfSplineReference record = report.records().get(0);
		assertNull(record.normal(), "no 210/220/230 group: normalGroups=\"none\"");
		BSplineData source = record.sourceData();
		BSplineData data = record.data();
		PreG9BMaintADxf0RcS0Fixtures.Reference imported =
				new PreG9BMaintADxf0RcS0Fixtures.Reference(
						PreG9BMaintADxf0RcS0Fixtures.REFERENCE_ID, record.file().fileSha256(),
						record.file().fileBaseName(), record.file().acadVersion(),
						record.file().insUnits(), record.file().documentUnit(), record.handle(),
						record.layer(), record.ordinal(), record.planeZ(),
						record.rationalFlagSet(), source.explicitWeights() != null,
						record.transform().coefficients(), source.degree(), source.knots(),
						source.xs(), source.ys(), source.explicitWeights(), data.xs(), data.ys(),
						record.sourceDigest(), record.dataDigest(),
						record.diagnostics().stream().map(DxfDiagnostic::name).toList(),
						record.unrecognizedCodes());
		assertEquals(PreG9BMaintADxf0RcS0Fixtures.storeXml(List.of(imported)),
				PreG9BMaintADxf0RcS0Fixtures.storeXml(List.of(
						PreG9BMaintADxf0RcS0Fixtures.quarterCircle())));
		assertEquals(BSplineCanonicalEncoding.digestHex(DxfSplineReference.CONTRACT, source),
				PreG9BMaintADxf0RcS0Fixtures.SOURCE_DIGEST);
		assertEquals(BSplineCanonicalEncoding.digestHex(DxfSplineReference.CONTRACT, data),
				PreG9BMaintADxf0RcS0Fixtures.DATA_DIGEST);
		assertEquals(28, PreG9BMaintADxf0RcS0Fixtures.values(imported));
		String xml = new String(PreG9BMaintADxf0RcS0Fixtures.storeBytes(), StandardCharsets.UTF_8);
		assertTrue(xml.contains(" count=\"1\" values=\"28\""), xml);
		// Pinned bytes; the isolated 1.2.2 probe builds the same containers from this class.
		assertEquals(FIXTURE_STORE_SHA256,
				PreG9BMaintADxf0RcS0Fixtures.sha256(PreG9BMaintADxf0RcS0Fixtures.storeBytes()));
		assertEquals(FIXTURE_DOCUMENT_SHA256, PreG9BMaintADxf0RcS0Fixtures.sha256(
				PreG9BMaintADxf0RcS0Fixtures.minimalDocument(true)));
		assertEquals(List.of(STORE_ENTRY, XML_ENTRY),
				entryNames(PreG9BMaintADxf0RcS0Fixtures.minimalDocument(true)));
		// RC: the codec writes exactly the fixture bytes for that record and identifier
		assertArrayEquals(PreG9BMaintADxf0RcS0Fixtures.storeBytes(),
				DxfReferenceStoreCodec.toBytes(DxfReferenceStoreSnapshot.of(List.of(
						DxfStoredReference.admitted(DxfReferenceId.parse(
								PreG9BMaintADxf0RcS0Fixtures.REFERENCE_ID), record)))));
	}

	static final String FIXTURE_STORE_SHA256 =
			"95fb7bd48971392b869f9e1e72fcce662b0958f1232f713c543ee6435f787296";
	static final String FIXTURE_DOCUMENT_SHA256 =
			"d4f25ee01e0f3335528ac75dae422e8b102118a4f64650204aa4d7b47581d091";

	// ---------------------------------------------- current GeoCeDG reader and writer

	/**
	 * RC (sections 4, 7, 13): the preflight validates the entry, both native-open extensions
	 * open the document with its store, the entry is no image, and every save route writes it
	 * back byte for byte before the construction XML. RC-S0 pinned the empty image (F1) and
	 * the loss on save (F3).
	 */
	@Test
	void geoCeDGOpensTheEntryIntoTheStoreAndWritesItBack() throws Exception {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "T=(7,7)");
		byte[] base = archiveOf(author);
		byte[] archive = withStore(base);
		assertTrue(DocumentArchivePreflight.validate(archive, author.createDocumentPreflightConfig()));
		for (String extension : new String[] {".cedg", ".ggb"}) {
			Path file = temporary.resolve("geocedg-store" + extension);
			Files.write(file, archive);
			externalImages().remove(PHANTOM_IMAGE);
			AppGeoCeDG app = G9U1TestApp.create();
			assertTrue(app.loadFile(file.toFile(), false), extension);
			assertNotNull(app.getKernel().lookupLabel("T"));
			assertEquals(1, app.getDxfReferenceSession().size());
			assertNull(externalImages().get(PHANTOM_IMAGE), extension);
			assertTrue(app.isSaved());
			assertArrayEquals(archive, Files.readAllBytes(file), "the file is only read");
			Path saved = temporary.resolve("geocedg-resaved" + extension.replace('.', '-')
					+ ".cedg");
			assertTrue(((GuiManagerGeoCeDG) app.getGuiManager()).saveAsTo(saved.toFile()));
			List<String> names = entryNames(Files.readAllBytes(saved));
			assertEquals(names.indexOf(XML_ENTRY) - 1, names.indexOf(STORE_ENTRY),
					"the store right before the construction XML");
			assertEquals(writerInventory(app, true), names,
					"the re-saved inventory is the writer's own, thumbnail included");
			assertArrayEquals(PreG9BMaintADxf0RcS0Fixtures.storeBytes(),
					PreG9BMaintADxf0RcS0Fixtures.entries(Files.readAllBytes(saved))
							.get(STORE_ENTRY), "byte-identical entry after reopen and save");
			assertTrue(entryNames(app.getGgbApi().getGGBfile()).contains(STORE_ENTRY));
			assertTrue(entryNames(Base64.getDecoder().decode(app.getGgbApi().getBase64()))
					.contains(STORE_ENTRY));
		}
	}

	// ------------------------------------------------------------------ C-3 Classic

	/**
	 * C-3 and section 7.2 (decision RC-D4): GeoCeDG Classic opens a document carrying the
	 * entry by both extensions and writes the entry back unchanged on every save route, all
	 * of which call the single writer; GeoCeDG reopens the Classic save with its store. RC-S0
	 * pinned the silent loss on every route. New drops the bytes with the document.
	 */
	@Test
	void classicPreservesTheEntryOpaquelyOnEverySaveRoute() throws Exception {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "T=(7,7)");
		byte[] archive = withStore(archiveOf(author));
		for (String extension : new String[] {".cedg", ".ggb"}) {
			Path file = temporary.resolve("classic-store" + extension);
			Files.write(file, archive);
			externalImages().remove(PHANTOM_IMAGE);
			AppD classic = classic();
			assertTrue(classic.loadFile(file.toFile(), false), extension);
			assertNotNull(classic.getKernel().lookupLabel("T"), extension);
			assertNull(externalImages().get(PHANTOM_IMAGE), extension);
			classicEval(classic, "U=(8,8)");

			List<String> writer = writerInventory(classic, false);
			List<String> writerWithThumbnail = writerInventory(classic, true);
			assertTrue(writer.contains(STORE_ENTRY));
			Map<String, List<String>> routes = new LinkedHashMap<>();
			Path save = temporary.resolve("classic-save" + extension.replace('.', '-') + ".cedg");
			assertTrue(classic.saveGeoGebraFile(save.toFile()), "Save .cedg");
			routes.put("Save .cedg", entryNames(Files.readAllBytes(save)));
			Path saveAs = temporary.resolve("classic-save-as" + extension.replace('.', '-')
					+ ".cedg");
			assertTrue(classic.saveGeoGebraFile(saveAs.toFile()), "Save As .cedg");
			routes.put("Save As .cedg", entryNames(Files.readAllBytes(saveAs)));
			Path ggb = temporary.resolve("classic-save" + extension.replace('.', '-') + ".ggb");
			assertTrue(classic.saveGeoGebraFile(ggb.toFile()), "Save .ggb");
			routes.put("Save .ggb", entryNames(Files.readAllBytes(ggb)));
			routes.put("getBase64(false)", entryNames(Base64.getDecoder().decode(
					classic.getGgbApi().getBase64(false))));
			routes.put("getBase64(true)", entryNames(Base64.getDecoder().decode(
					classic.getGgbApi().getBase64(true))));
			routes.put("getGGBfile", entryNames(classic.getGgbApi().getGGBfile()));
			routes.put("HTML5Export", entryNames(htmlBase64(HTML5Export.getFullString(classic))));
			StringBuilder protocolHtml = new StringBuilder();
			assertTrue(ConstructionProtocolViewD.appendBase64(classic, protocolHtml));
			routes.put("ConstructionProtocolViewD.appendBase64",
					entryNames(Base64.getDecoder().decode(protocolHtml.toString())));
			for (Map.Entry<String, List<String>> route : routes.entrySet()) {
				assertTrue(route.getValue().contains(STORE_ENTRY), route.getKey());
				boolean thumbnail = route.getKey().startsWith("Save")
						|| route.getKey().equals("getBase64(true)")
						|| route.getKey().equals("getGGBfile");
				assertEquals(thumbnail ? writerWithThumbnail : writer, route.getValue(),
						route.getKey() + " writes the writer's inventory");
			}
			assertArrayEquals(PreG9BMaintADxf0RcS0Fixtures.storeBytes(),
					PreG9BMaintADxf0RcS0Fixtures.entries(Files.readAllBytes(save)).get(STORE_ENTRY),
					"the opaque bytes are written back unchanged");
			// GeoCeDG reopens the Classic save with its store.
			AppGeoCeDG reopened = G9U1TestApp.create();
			assertTrue(reopened.loadFile(save.toFile(), false));
			assertNotNull(reopened.getKernel().lookupLabel("U"));
			assertEquals(PreG9BMaintADxf0RcS0Fixtures.REFERENCE_ID, reopened
					.getDxfReferenceSession().entries().get(0).id().hex());
			// New drops the opaque bytes with the rest of the document
			classic.setSaved();
			classic.fileNew();
			assertFalse(writerInventory(classic, false).contains(STORE_ENTRY), "New");
		}
	}

	/**
	 * C-3: the Classic native-open capture writes with the same writer and the restore
	 * rereads it; a failed Open in Classic restores the document the user had, its opaque
	 * store bytes included (section 7.2).
	 */
	@Test
	void classicNativeOpenCaptureUsesTheSameWriterAndRestoresOnFailure() throws Exception {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "T=(7,7)");
		Path file = temporary.resolve("classic-target.cedg");
		Files.write(file, withStore(archiveOf(author)));
		AppD classic = classic();
		Path own = temporary.resolve("classic-own.cedg");
		AppGeoCeDG ownAuthor = G9U1TestApp.create();
		eval(ownAuthor, "A=(1,2)");
		Files.write(own, withStore(archiveOf(ownAuthor)));
		assertTrue(classic.loadFile(own.toFile(), false));
		String before = PreG9BMaintADxf0RcS0OpenRoutesTest.constructionSection(classic.getXML());
		classic.getKernel().setUserStopsLoading(true);
		assertFalse(classic.loadFile(file.toFile(), false));
		assertEquals(before,
				PreG9BMaintADxf0RcS0OpenRoutesTest.constructionSection(classic.getXML()));
		assertNull(classic.getKernel().lookupLabel("T"));
		assertTrue(writerInventory(classic, false).contains(STORE_ENTRY),
				"the restored document keeps its opaque store");
	}

	/**
	 * Section 7.2: an entry that exceeds the budget or a safety limit makes Classic refuse to
	 * open the document, so that nothing can be lost afterwards.
	 */
	@Test
	void classicRefusesAnEntryAboveTheBudgetOrASafetyLimit() throws Exception {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "T=(7,7)");
		byte[] base = archiveOf(author);
		String store = new String(PreG9BMaintADxf0RcS0Fixtures.storeBytes(),
				StandardCharsets.UTF_8);
		for (String bad : new String[] {store.replace("count=\"1\"", "count=\"10001\""),
			store.replace("layer=\"REF\"", "layer=\"" + "x".repeat(1025) + "\"")}) {
			Path file = temporary.resolve("classic-bad-" + bad.length() + ".cedg");
			Files.write(file, withEntry(base, STORE_ENTRY, bad.getBytes(StandardCharsets.UTF_8)));
			AppD classic = classic();
			classicEval(classic, "A=(1,2)");
			assertFalse(classic.loadFile(file.toFile(), false));
			assertNotNull(classic.getKernel().lookupLabel("A"), "the previous document stays");
			assertNull(classic.getKernel().lookupLabel("T"));
		}
	}

	// ------------------------------------------------------------------ C-5 current

	/**
	 * C-5 (section 5.3): the expert inspection gate recognizes the entry and validates it
	 * under the policy; a valid store is document content that is not transported, so source
	 * and receiver stay loadable; an invalid one is a finding, never the 4 MiB refusal. RC-S0
	 * pinned the refusal of any store as an unknown resource.
	 */
	@Test
	void expertInspectionRecognizesAndValidatesTheStore() throws Exception {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "T=(7,7)");
		byte[] base = archiveOf(author);
		var plain = GeoCeDGInspectionArchive.inspect(base);
		assertTrue(plain.findings().isEmpty(), String.valueOf(plain.findings()));
		assertTrue(plain.loadable());

		var small = GeoCeDGInspectionArchive.inspect(withStore(base));
		assertTrue(small.loadable(), String.valueOf(small.findings()));
		assertTrue(small.findings().isEmpty());
		assertEquals(GeoCeDGInspectionArchive.Disposition.OMITTED_TRANSPORT, small.entries()
				.stream().filter(entry -> STORE_ENTRY.equals(entry.name())).findFirst()
				.orElseThrow().disposition());

		var invalid = GeoCeDGInspectionArchive.inspect(withEntry(base, STORE_ENTRY,
				padded(FOUR_MIB + 1)));
		assertEquals(List.of(new GeoCeDGInspectionArchive.Finding(
				GeoCeDGInspectionArchive.Code.INVALID_XML, STORE_ENTRY,
				"Reference store rejected: MALFORMED_STORE")), invalid.findings());
		assertFalse(invalid.loadable());

		// The receiver gate inspects the live archive, which now carries the store.
		assertTrue(GeoCeDGInspectionArchive.inspect(archiveOf(author)).loadable());
		assertTrue(GeoCeDGInspectionArchive.inspect(withStore(archiveOf(author))).loadable(),
				"a receiver that wrote the store stays loadable");
	}

	/**
	 * C-5 (section 5.3): the angle-mode source check of Insert File validates the store
	 * wherever it stands; a valid store changes no classification (RC-S0 pinned the refusal
	 * of an adaptable source), and an invalid store is refused even before the XML
	 * (OBS-RC-S0-2 fixed for the store). Another entry above 4 MiB placed before the XML is
	 * the separate pre-existing debt and keeps its pinned outcome.
	 */
	@Test
	void angleModeSourceCheckValidatesTheStoreWhereverItStands() throws Exception {
		AppGeoCeDG plain = G9U1TestApp.create();
		eval(plain, "T=(7,7)");
		var ordinary = GeoCeDGAngularSourceArchive.inspect(withStore(archiveOf(plain)),
				Kernel.ANGLE_RADIANT);
		assertEquals(GeoCeDGAngularSourceArchive.Status.ORDINARY, ordinary.status());

		AppGeoCeDG slider = G9U1TestApp.create();
		slider.getKernel().setAngleUnit(Kernel.ANGLE_DEGREE);
		GeoAngle angle = (GeoAngle) eval(slider, "theta=47°");
		angle.setEuclidianVisible(true);
		angle.setIntervalMin(0);
		angle.setIntervalMax(2);
		angle.setAutoStep(false);
		angle.setAnimationStep(0.015625);
		eval(slider, "s=sin(theta)");
		byte[] base = archiveOf(slider);
		var adaptable = GeoCeDGAngularSourceArchive.inspect(base, Kernel.ANGLE_RADIANT);
		assertEquals(GeoCeDGAngularSourceArchive.Status.ADAPTABLE, adaptable.status(),
				String.valueOf(adaptable.findings()));
		var withValidStore = GeoCeDGAngularSourceArchive.inspect(withStore(base),
				Kernel.ANGLE_RADIANT);
		assertEquals(GeoCeDGAngularSourceArchive.Status.ADAPTABLE, withValidStore.status(),
				String.valueOf(withValidStore.findings()));
		// An invalid store placed before geogebra.xml, where the writer puts it, is refused;
		// the scan never classifies the source ORDINARY because of it.
		var early = GeoCeDGAngularSourceArchive.inspect(withEntry(base, STORE_ENTRY,
				padded(FOUR_MIB + 1)), Kernel.ANGLE_RADIANT);
		assertEquals(GeoCeDGAngularSourceArchive.Status.REJECTED, early.status());
		assertEquals(List.of(GeoCeDGAngularSourceArchive.Refusal.INVALID),
				early.findings().stream().map(GeoCeDGAngularSourceArchive.Finding::cause)
						.distinct().toList());
		var plainInvalid = GeoCeDGAngularSourceArchive.inspect(withEntry(archiveOf(plain),
				STORE_ENTRY, padded(FOUR_MIB + 1)), Kernel.ANGLE_RADIANT);
		assertEquals(GeoCeDGAngularSourceArchive.Status.REJECTED, plainInvalid.status());
		var earlyResource = GeoCeDGAngularSourceArchive.inspect(withEntry(base, "large.png",
				padded(FOUR_MIB + 1)), Kernel.ANGLE_RADIANT);
		assertEquals(GeoCeDGAngularSourceArchive.Status.ORDINARY, earlyResource.status());
		Map<String, byte[]> late = new LinkedHashMap<>(PreG9BMaintADxf0RcS0Fixtures.entries(base));
		late.put(STORE_ENTRY, padded(FOUR_MIB + 1));
		var after = GeoCeDGAngularSourceArchive.inspect(PreG9BMaintADxf0RcS0Fixtures.zip(late),
				Kernel.ANGLE_RADIANT);
		assertEquals(GeoCeDGAngularSourceArchive.Status.REJECTED, after.status());
		assertEquals(List.of(GeoCeDGAngularSourceArchive.Refusal.INVALID),
				after.findings().stream().map(GeoCeDGAngularSourceArchive.Finding::cause)
						.distinct().toList());
	}

	/**
	 * C-5 (section 5.3): the expert worker's own inspection no longer reports the store of the
	 * source or of the receiver as an unevaluated resource, and its transport cap is raised by
	 * the store budget. RC-S0 pinned the RESOURCE diagnostics and the 8 MiB cap.
	 */
	@Test
	void expertWorkerRecognizesTheStoreAndRaisesItsCapByTheBudget() throws Exception {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "T=(7,7)");
		AppGeoCeDG receiverApp = G9U1TestApp.create();
		eval(receiverApp, "R=(1,1)");
		Path source = temporary.resolve("worker-source.cedg");
		Files.write(source, withStore(archiveOf(author)));
		Path receiver = temporary.resolve("worker-receiver.cedg");
		Files.write(receiver, withStore(archiveOf(receiverApp)));
		AtomicReference<GeoCeDGInspectionResult> result = new AtomicReference<>();
		onEdt(() -> result.set(new GeoCeDGExpertInspection().inspect(source, receiver)));
		assertTrue(result.get().diagnostics().stream().noneMatch(d -> d.detail() != null
				&& d.detail().contains(STORE_ENTRY)), String.valueOf(result.get().diagnostics()));

		Path large = temporary.resolve("worker-large.cedg");
		Files.write(large, storedArchive(archiveOf(author), EIGHT_MIB));
		assertTrue(Files.size(large) > EIGHT_MIB);
		assertTrue(GeoCeDGInspectionArchive.archiveLimit() > Files.size(large));
		assertEquals(Files.size(large), GeoCeDGExpertWorker.readBounded(large,
				GeoCeDGInspectionArchive.archiveLimit()).length, "no 8 MiB refusal");
		var captured = GeoCeDGInspectionArchive.capture(large);
		assertFalse(captured.loadable(), "random bytes are no valid store");
		assertEquals(List.of(GeoCeDGInspectionArchive.Code.INVALID_XML), codes(captured));
	}

	/**
	 * C-5 (sections 5.3, 7): the live document opened from a file with the entry holds its
	 * store, so the recovery snapshot, its copy and the staged receiver carry the entry, and
	 * the verification validates it under the policy (no 4 MiB cap; an invalid store fails).
	 * RC-S0 pinned that the snapshot omitted the entry and accepted any bytes.
	 */
	@Test
	void recoverySnapshotCarriesAndValidatesTheStore() throws Exception {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "T=(7,7)");
		Path file = temporary.resolve("snapshot-store.cedg");
		Files.write(file, withStore(archiveOf(author)));
		AppGeoCeDG app = G9U1TestApp.create();
		assertTrue(app.loadFile(file.toFile(), false));
		GeoCeDGRecoverySnapshot snapshot = GeoCeDGRecoverySnapshot.capture(app, "rc-s0");
		byte[] held = snapshot.getArchive();
		assertTrue(entryNames(held).contains(STORE_ENTRY), "the live document holds its store");
		GeoCeDGRecoverySnapshot.verify(held, app, app.getUniqueId());
		byte[] withoutStore = archiveOf(author);
		assertThrows(GeoCeDGRecoverySnapshot.SnapshotException.class,
				() -> GeoCeDGRecoverySnapshot.verify(withEntry(withoutStore, STORE_ENTRY,
						padded(10 * 1024 * 1024)), app, author.getUniqueId()));
		Path copy = temporary.resolve("snapshot-copy.cedg");
		snapshot.writeCopy(copy, app);
		assertTrue(entryNames(Files.readAllBytes(copy)).contains(STORE_ENTRY));
		snapshot.release();
		Path staged = temporary.resolve("live-staged.cedg");
		onEdt(() -> {
			try (var live = GeoCeDGLiveInspectionSnapshot.capture(app)) {
				live.stageReceiver(staged);
			}
		});
		assertTrue(entryNames(Files.readAllBytes(staged)).contains(STORE_ENTRY));
	}

	// ------------------------------------------------------------------ harness

	private static AppD classic() {
		AppD app = G9U1TestApp.withoutWindowDispatcher(
				new App3D(new CommandLineArguments(new String[] {"--silent"}), new JPanel()));
		app.setErrorDialogsActive(false);
		return app;
	}

	private static void classicEval(AppD app, String command) {
		assertNotNull(app.getKernel().getAlgebraProcessor().processAlgebraCommand(command, false),
				command);
	}

	private static List<String> writerInventory(AppD app, boolean thumbnail) throws IOException {
		java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
		app.getXMLio().writeGeoGebraFile(bytes, thumbnail);
		return entryNames(bytes.toByteArray());
	}

	private static byte[] htmlBase64(String html) {
		String marker = "\"ggbBase64\":\"";
		int start = html.indexOf(marker) + marker.length();
		return Base64.getDecoder().decode(html.substring(start, html.indexOf('"', start)));
	}

	private static List<GeoCeDGInspectionArchive.Code> codes(
			GeoCeDGInspectionArchive.Inspection inspection) {
		return inspection.findings().stream().map(GeoCeDGInspectionArchive.Finding::code).toList();
	}

	/** A store-like payload of exactly the given size; compressible, so the ZIP stays small. */
	private static byte[] padded(int size) {
		byte[] prefix = PreG9BMaintADxf0RcS0Fixtures.storeBytes();
		byte[] content = new byte[size];
		Arrays.fill(content, (byte) ' ');
		System.arraycopy(prefix, 0, content, 0, Math.min(prefix.length, size));
		return content;
	}

	/** An archive whose store entry is STORED random bytes, so the file exceeds the size. */
	private static byte[] storedArchive(byte[] base, int size) throws IOException {
		byte[] random = new byte[size];
		new Random(20261126L).nextBytes(random);
		Map<String, byte[]> entries = PreG9BMaintADxf0RcS0Fixtures.entries(base);
		java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
		try (java.util.zip.ZipOutputStream zip = new java.util.zip.ZipOutputStream(bytes)) {
			zip.setLevel(java.util.zip.Deflater.NO_COMPRESSION);
			for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
				if (XML_ENTRY.equals(entry.getKey())) {
					zip.putNextEntry(new java.util.zip.ZipEntry(STORE_ENTRY));
					zip.write(random);
					zip.closeEntry();
				}
				zip.putNextEntry(new java.util.zip.ZipEntry(entry.getKey()));
				zip.write(entry.getValue());
				zip.closeEntry();
			}
		}
		return bytes.toByteArray();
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
}
