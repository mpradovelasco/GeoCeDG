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
import org.geocedg.common.importer.dxf.DxfSplineReader;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.math.bspline.BSplineCanonicalEncoding;
import org.geocedg.common.math.bspline.BSplineData;
import org.geogebra.common.kernel.Kernel;
import org.geogebra.common.kernel.geos.GeoAngle;
import org.geogebra.common.main.HTML5Export;
import org.geogebra.desktop.CommandLineArguments;
import org.geogebra.desktop.geogebra3D.App3D;
import org.geogebra.desktop.gui.MyImageD;
import org.geogebra.desktop.gui.view.consprotocol.ConstructionProtocolViewD;
import org.geogebra.desktop.io.DocumentArchivePreflight;
import org.geogebra.desktop.main.AppD;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * PRE-G9B-MAINT-A-DXF0-RC-S0, characterization of {@code cedg-reference-store/v1} section 14
 * on the unchanged product: the fixture entry against the importer, the current GeoCeDG
 * reader and writer with the entry (facts F1, F3), C-3 (GeoCeDG Classic on every save
 * route) and the current-behaviour part of C-5 (expert inspection, angle-mode check of
 * Insert File, expert worker, recovery snapshot). Today's behaviour is pinned, not the
 * behaviour the store contract requires from its implementation.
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
	}

	static final String FIXTURE_STORE_SHA256 =
			"95fb7bd48971392b869f9e1e72fcce662b0958f1232f713c543ee6435f787296";
	static final String FIXTURE_DOCUMENT_SHA256 =
			"d4f25ee01e0f3335528ac75dae422e8b102118a4f64650204aa4d7b47581d091";

	// ---------------------------------------------- current GeoCeDG reader and writer

	/**
	 * F1 and F3 today in GeoCeDG: the preflight accepts the entry, both native-open
	 * extensions open the document, the entry becomes an empty image and nothing of it is
	 * written by any save route.
	 */
	@Test
	void geoCeDGOpensTheEntryAsAnEmptyImageAndNeverWritesItBack() throws Exception {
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
			assertTrue(app.getDxfReferenceSession().isEmpty());
			Object phantom = externalImages().get(PHANTOM_IMAGE);
			assertTrue(phantom instanceof MyImageD, extension);
			assertNull(((MyImageD) phantom).getImage());
			assertTrue(app.isSaved());
			assertArrayEquals(archive, Files.readAllBytes(file), "the file is only read");
			Path saved = temporary.resolve("geocedg-resaved" + extension.replace('.', '-')
					+ ".cedg");
			assertTrue(((GuiManagerGeoCeDG) app.getGuiManager()).saveAsTo(saved.toFile()));
			assertFalse(entryNames(Files.readAllBytes(saved)).contains(STORE_ENTRY));
			assertEquals(writerInventory(app, true), entryNames(Files.readAllBytes(saved)),
					"the re-saved inventory is the writer's own, thumbnail included");
			assertFalse(entryNames(app.getGgbApi().getGGBfile()).contains(STORE_ENTRY));
			assertFalse(entryNames(Base64.getDecoder().decode(app.getGgbApi().getBase64()))
					.contains(STORE_ENTRY));
		}
	}

	// ------------------------------------------------------------------ C-3 Classic

	/**
	 * C-3: GeoCeDG Classic opens a document carrying the entry by both extensions and loses
	 * the entry silently on every save route. Every route writes the same inventory as
	 * {@code MyXMLioJre.writeGeoGebraFile(OutputStream, boolean)}, the single writer they call.
	 */
	@Test
	void classicOpensTheEntryAndDropsItOnEverySaveRoute() throws Exception {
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
			assertTrue(externalImages().get(PHANTOM_IMAGE) instanceof MyImageD, extension);
			classicEval(classic, "U=(8,8)");

			List<String> writer = writerInventory(classic, false);
			List<String> writerWithThumbnail = writerInventory(classic, true);
			assertFalse(writer.contains(STORE_ENTRY));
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
				assertFalse(route.getValue().contains(STORE_ENTRY), route.getKey());
				boolean thumbnail = route.getKey().startsWith("Save")
						|| route.getKey().equals("getBase64(true)")
						|| route.getKey().equals("getGGBfile");
				assertEquals(thumbnail ? writerWithThumbnail : writer, route.getValue(),
						route.getKey() + " writes the writer's inventory");
			}
			// GeoCeDG reopens the Classic save without any store entry: the loss is silent.
			AppGeoCeDG reopened = G9U1TestApp.create();
			assertTrue(reopened.loadFile(save.toFile(), false));
			assertNotNull(reopened.getKernel().lookupLabel("U"));
			assertFalse(entryNames(Files.readAllBytes(save)).contains(STORE_ENTRY));
		}
	}

	/**
	 * C-3: the Classic native-open capture writes with the same writer and the restore
	 * rereads it; a failed Open in Classic restores the document the user had.
	 */
	@Test
	void classicNativeOpenCaptureUsesTheSameWriterAndRestoresOnFailure() throws Exception {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "T=(7,7)");
		Path file = temporary.resolve("classic-target.cedg");
		Files.write(file, withStore(archiveOf(author)));
		AppD classic = classic();
		classicEval(classic, "A=(1,2)");
		String before = PreG9BMaintADxf0RcS0OpenRoutesTest.constructionSection(classic.getXML());
		classic.getKernel().setUserStopsLoading(true);
		assertFalse(classic.loadFile(file.toFile(), false));
		assertEquals(before,
				PreG9BMaintADxf0RcS0OpenRoutesTest.constructionSection(classic.getXML()));
		assertNull(classic.getKernel().lookupLabel("T"));
	}

	// ------------------------------------------------------------------ C-5 current

	/**
	 * C-5, expert inspection gate: the entry is an unknown resource, so a source or a
	 * receiver archive that carries it is static-only, never loadable, whatever its size;
	 * above 4 MiB the entry cap reports first.
	 */
	@Test
	void expertInspectionRefusesAnyStoreEntry() throws Exception {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "T=(7,7)");
		byte[] base = archiveOf(author);
		var plain = GeoCeDGInspectionArchive.inspect(base);
		assertTrue(plain.findings().isEmpty(), String.valueOf(plain.findings()));
		assertTrue(plain.loadable());

		var small = GeoCeDGInspectionArchive.inspect(withStore(base));
		assertFalse(small.loadable());
		assertEquals(List.of(new GeoCeDGInspectionArchive.Finding(
				GeoCeDGInspectionArchive.Code.RESOURCE, STORE_ENTRY,
				"Resource decoder is outside the pilot")), small.findings());
		assertEquals(GeoCeDGInspectionArchive.Disposition.STATIC_ONLY, small.entries().stream()
				.filter(entry -> STORE_ENTRY.equals(entry.name())).findFirst().orElseThrow()
				.disposition());

		var atCap = GeoCeDGInspectionArchive.inspect(withEntry(base, STORE_ENTRY,
				padded(FOUR_MIB)));
		assertEquals(List.of(GeoCeDGInspectionArchive.Code.RESOURCE), codes(atCap));
		var aboveCap = GeoCeDGInspectionArchive.inspect(withEntry(base, STORE_ENTRY,
				padded(FOUR_MIB + 1)));
		assertEquals(List.of(new GeoCeDGInspectionArchive.Finding(
				GeoCeDGInspectionArchive.Code.LIMIT_EXCEEDED, STORE_ENTRY,
				"Expanded byte limit")), aboveCap.findings());
		assertFalse(aboveCap.loadable());

		// The receiver gate inspects the live archive: today it never carries the entry.
		assertTrue(GeoCeDGInspectionArchive.inspect(archiveOf(author)).loadable());
		assertFalse(GeoCeDGInspectionArchive.inspect(withStore(archiveOf(author))).loadable(),
				"a receiver that wrote the entry would be refused");
	}

	/**
	 * C-5, angle-mode source check of Insert File: a source without an angle slider is
	 * ordinary whatever its entries; with an angle slider in another mode the entry turns an
	 * adaptable source into a refusal; above 4 MiB the outcome depends on the entry order.
	 */
	@Test
	void angleModeSourceCheckRefusesTheEntryOnlyForAngleSliderSources() throws Exception {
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
		var refused = GeoCeDGAngularSourceArchive.inspect(withStore(base), Kernel.ANGLE_RADIANT);
		assertEquals(GeoCeDGAngularSourceArchive.Status.REJECTED, refused.status());
		assertEquals(List.of(new GeoCeDGAngularSourceArchive.Finding(
				GeoCeDGAngularSourceArchive.Refusal.UNDETERMINED, "")), refused.findings(),
				"the refusal does not name the entry");
		// Above 4 MiB the scan stops at the entry. Placed before geogebra.xml, where the
		// writer of section 13 puts it, the construction is never scanned, no angle slider
		// is seen and the mixed-mode source is classified ORDINARY (pre-existing: any large
		// entry before the XML does the same); placed after it, the source is refused.
		var early = GeoCeDGAngularSourceArchive.inspect(withEntry(base, STORE_ENTRY,
				padded(FOUR_MIB + 1)), Kernel.ANGLE_RADIANT);
		assertEquals(GeoCeDGAngularSourceArchive.Status.ORDINARY, early.status());
		var earlyResource = GeoCeDGAngularSourceArchive.inspect(withEntry(base, "large.png",
				padded(FOUR_MIB + 1)), Kernel.ANGLE_RADIANT);
		assertEquals(GeoCeDGAngularSourceArchive.Status.ORDINARY, earlyResource.status());
		Map<String, byte[]> late = new LinkedHashMap<>(PreG9BMaintADxf0RcS0Fixtures.entries(base));
		late.put(STORE_ENTRY, padded(FOUR_MIB + 1));
		var after = GeoCeDGAngularSourceArchive.inspect(PreG9BMaintADxf0RcS0Fixtures.zip(late),
				Kernel.ANGLE_RADIANT);
		assertEquals(GeoCeDGAngularSourceArchive.Status.REJECTED, after.status());
		assertEquals(List.of(GeoCeDGAngularSourceArchive.Refusal.UNDETERMINED),
				after.findings().stream().map(GeoCeDGAngularSourceArchive.Finding::cause)
						.distinct().toList());
	}

	/**
	 * C-5, expert worker: the worker's own inspection reports the entry of the source and
	 * of the receiver as an unevaluated resource and loads neither; the worker transport
	 * refuses a source file above 8 MiB before any inspection.
	 */
	@Test
	void expertWorkerReportsTheEntryAndCapsTheSourceAtEightMiB() throws Exception {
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
		List<GeoCeDGInspectionResult.Diagnostic> resources = result.get().diagnostics().stream()
				.filter(d -> "RESOURCE".equals(d.code())).toList();
		assertEquals(List.of(
				new GeoCeDGInspectionResult.Diagnostic(GeoCeDGInspectionResult.Phase.SOURCE,
						GeoCeDGInspectionResult.Status.NOT_EVALUATED, "RESOURCE",
						STORE_ENTRY + " Resource decoder is outside the pilot"),
				new GeoCeDGInspectionResult.Diagnostic(GeoCeDGInspectionResult.Phase.RECEIVER,
						GeoCeDGInspectionResult.Status.NOT_EVALUATED, "RESOURCE",
						STORE_ENTRY + " Resource decoder is outside the pilot")), resources);
		assertEquals(GeoCeDGInspectionResult.AdmissionState.NOT_EVALUATED,
				result.get().admission().state());
		assertTrue(result.get().stages().stream().allMatch(stage -> stage.objects().isEmpty()),
				"neither document was loaded");

		Path large = temporary.resolve("worker-large.cedg");
		Files.write(large, storedArchive(archiveOf(author), EIGHT_MIB));
		assertTrue(Files.size(large) > EIGHT_MIB);
		IOException capped = assertThrows(IOException.class,
				() -> GeoCeDGExpertWorker.readBounded(large, GeoCeDGInspectionArchive.MAX_ARCHIVE_BYTES));
		assertTrue(capped.getMessage().contains("size limit"), capped.getMessage());
		assertThrows(IOException.class, () -> GeoCeDGInspectionArchive.capture(large));
	}

	/**
	 * C-5, recovery snapshot: the live document opened from a file with the entry never
	 * holds it, so the snapshot accepts and omits it; a snapshot that carries an entry of
	 * any size, 10 MiB included, passes its preflight verification (no 4 MiB cap).
	 */
	@Test
	void recoverySnapshotAcceptsTheEntryWithoutACap() throws Exception {
		AppGeoCeDG author = G9U1TestApp.create();
		eval(author, "T=(7,7)");
		Path file = temporary.resolve("snapshot-store.cedg");
		Files.write(file, withStore(archiveOf(author)));
		AppGeoCeDG app = G9U1TestApp.create();
		assertTrue(app.loadFile(file.toFile(), false));
		GeoCeDGRecoverySnapshot snapshot = GeoCeDGRecoverySnapshot.capture(app, "rc-s0");
		byte[] held = snapshot.getArchive();
		assertFalse(entryNames(held).contains(STORE_ENTRY), "the live document lost the entry");
		GeoCeDGRecoverySnapshot.verify(withStore(held), app, app.getUniqueId());
		GeoCeDGRecoverySnapshot.verify(withEntry(held, STORE_ENTRY, padded(10 * 1024 * 1024)),
				app, app.getUniqueId());
		Path copy = temporary.resolve("snapshot-copy.cedg");
		snapshot.writeCopy(copy, app);
		assertFalse(entryNames(Files.readAllBytes(copy)).contains(STORE_ENTRY));
		snapshot.release();
		Path staged = temporary.resolve("live-staged.cedg");
		onEdt(() -> {
			try (var live = GeoCeDGLiveInspectionSnapshot.capture(app)) {
				live.stageReceiver(staged);
			}
		});
		assertFalse(entryNames(Files.readAllBytes(staged)).contains(STORE_ENTRY));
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
