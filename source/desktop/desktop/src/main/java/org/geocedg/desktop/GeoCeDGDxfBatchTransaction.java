/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.annotation.CheckForNull;

import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.approximation.DxfConversionSessionReport;
import org.geocedg.common.importer.dxf.approximation.DxfReferenceConversionService;
import org.geocedg.common.importer.dxf.batch.DxfBatchCause;
import org.geocedg.common.importer.dxf.batch.DxfBatchEntity;
import org.geocedg.common.kernel.bspline.BSplineProvenanceApplicability;
import org.geocedg.common.kernel.bspline.BSplineProvenanceInspection;
import org.geocedg.common.kernel.sheet.AlgoIsoABorder;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geogebra.common.euclidian.EuclidianView;
import org.geogebra.common.gui.view.consprotocol.ConstructionProtocolView;
import org.geogebra.common.kernel.Kernel;
import org.geogebra.common.kernel.arithmetic.NumberValue;
import org.geogebra.common.kernel.geos.GProperty;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.main.undo.UndoCommand;
import org.geogebra.common.plugin.EuclidianStyleConstants;
import org.geogebra.common.util.debug.Log;
import org.geogebra.desktop.gui.view.consprotocol.ConstructionProtocolViewD;
import org.geogebra.desktop.main.undo.UndoManagerD.PreparedUndoBaseline;

/**
 * The confirmation of one DXF batch in the live document ({@code cedg-dxf-batch-import/v1}
 * sections 12.4 to 12.12, ADR 0046 decisions 2, 2a, 5, 6 and 9): the verified recovery archive
 * of the end of step 5, {@code E_begin} (freshness, generation barrier, temporary baseline,
 * certificate, suspensions), the confirmation slices with provisional objects, the final phase
 * whose critical section ends at the linearization point, and the certified restoration after
 * a Cancel or a failure. Every method runs on the event thread, inside one event of the
 * transaction; the controller posts them with the transaction token.
 */
final class GeoCeDGDxfBatchTransaction {

	/** Fault-injection seam of the tests; production uses {@link #NONE}. */
	interface Faults {
		/** No injection. */
		Faults NONE = new Faults() {
		};

		/** @param index entity index; called before each live creation */
		default void beforeCreate(int index) {
			// no injection
		}

		/** @return whether the verification of entity {@code index} is reported failed */
		default boolean failVerification(int index) {
			return false;
		}

		/** Called inside the monitor before the synchronous record. */
		default void beforeRecord() throws IOException {
			// no injection
		}

		/** Called inside the monitor after the re-check, before the splice. */
		default void beforeSplice() {
			// no injection
		}

		/** Called after the linearization point and the store swap, before the resumption. */
		default void afterLinearization() {
			// no injection
		}

		/** Called at the start of the refresh after the critical section. */
		default void beforeRefresh() {
			// no injection
		}

		/**
		 * @return how the separate verifier JVM is started (O1-B), or null for the product
		 */
		default @CheckForNull GeoCeDGRecoveryVerifier.Launch recoveryLaunch() {
			return null;
		}

		/**
		 * Called before each group of the divided refresh (decision S6).
		 *
		 * @param firstObject index of the first created object of the group
		 */
		default void beforeRefreshGroup(int firstObject) {
			// no injection
		}

		/** Called before the restoration load. */
		default void beforeRestoration() {
			// no injection
		}

		/** Called before the restoration certificate is checked. */
		default void beforeCertificate() {
			// no injection
		}

		/**
		 * Called before each substep of the restoration (BT-33): {@code load},
		 * {@code closingBaseline}, {@code attach}, {@code store}, {@code session}.
		 *
		 * @param substep the substep about to run
		 */
		default void beforeRestorationStep(String substep) {
			// no injection
		}

		/** Called by the controller once the guard is open, before anything else (F2). */
		default void afterGuardOpened() {
			// no injection
		}

		/** @param index entity index; called before each preparation in the helper (step 4) */
		default void beforePrepare(int index) {
			// no injection
		}

		/** Called between two confirmation slices, before the freshness check (BT-67). */
		default void betweenSlices() {
			// no injection
		}

		/**
		 * Called inside the monitor right after the linearization point and the companion's
		 * registration, before the cleanup of the temporary commands (gate review F7).
		 */
		default void afterSplice() {
			// no injection
		}

		/**
		 * I1 (BT-10, BT-26): the creation hook of the step-4 preparation in the auxiliary
		 * host; called for every prepared entity in file order.
		 *
		 * @return the hook of the service of the auxiliary host
		 */
		default DxfReferenceConversionService.CreationHook preparationHook() {
			return DxfReferenceConversionService.CreationHook.NONE;
		}

		/**
		 * I1 (BT-11): called before the global validation of step 5.
		 *
		 * @param constructible the prepared entities
		 */
		default void beforeValidation(List<DxfBatchEntity> constructible) {
			// no injection
		}

		/**
		 * I1 (BT-28): the memory available to an estimate, as measured in the process.
		 *
		 * @param measured the measured available bytes
		 * @return the bytes the estimate compares with its predicted peak
		 */
		default long availableMemory(long measured) {
			return measured;
		}

		/** I1 (BT-33): called while the recovery archive is written. */
		default void beforeRecoveryWrite() {
			// no injection
		}

		/**
		 * I1 (BT-50 c): called inside the attachment of the final history, once the history is
		 * installed, where the inherited refresh of the Undo and Redo actions runs.
		 */
		default void afterAttachInstall() {
			// no injection
		}
	}

	/** A typed global failure of the transaction. */
	static final class BatchFailure extends Exception {
		private static final long serialVersionUID = 1L;
		private final DxfBatchCause cause;

		BatchFailure(DxfBatchCause cause, String detail, @CheckForNull Throwable origin) {
			super(cause + ": " + detail, origin);
			this.cause = cause;
		}

		DxfBatchCause cause() {
			return cause;
		}
	}

	/** Undo capacity of the inherited manager (prefix pruned like any new step). */
	private static final int CAPACITY = 100;
	/** Objects per group of the divided refresh after the linearization point (S6). */
	static final int REFRESH_GROUP = 32;
	/** Share of the line opacity kept by a provisional object. */
	private static final float PROVISIONAL_OPACITY = 0.45f;

	private final AppGeoCeDG app;
	private final GeoCeDGUndoManager undo;
	private final GeoCeDGDxfReferenceSession.BatchCandidate candidate;
	private List<DxfBatchEntity> entities = List.of();
	private final Faults faults;
	private final DxfReferenceConversionService liveService;

	// freshness, captured at the acceptance after the suspension of animations and timers
	private final String acceptedDigest;
	private final long acceptedActivity;

	// end of step 5
	private GeoCeDGRecoverySnapshot recovery;
	private final List<GeoCeDGDxfBatchColorIsolation.Outcome> colourOutcomes = new ArrayList<>();

	// E_begin
	private GeoCeDGDocumentInsertion.Certificate certificate;
	private GeoCeDGDocumentInsertion.HistoryRecord history;
	private GeoCeDGUndoManager.HeldHistory held;
	private UndoCommand baseline;
	private long begunActivity;
	private String uuid;
	private String tube;
	private File file;
	private boolean saved;
	private List<String> selection;
	private int mode;
	private int activeView;
	private int step;
	private boolean scriptsBlocked;
	private int maxLayer;
	private String parallelLabel;
	private String perpendicularLabel;
	private boolean begun;
	private boolean rollbackEntered;
	private int begunObjects;
	private boolean linearized;
	private RuntimeException attachRefreshFailure;
	/** the animation-step objects of the construction defaults at E_begin (null: unset) */
	private final Map<GeoElement, NumberValue> defaultSteps = new IdentityHashMap<>();
	private boolean companionRegistered;
	private boolean published;
	private boolean undoWasActive;
	private @CheckForNull String linkedSheetLabel;
	private int linkedSheetView;
	private boolean protocolNotifications;

	// slices
	private int next;
	private final List<GeoElement> created = new ArrayList<>();
	private final Map<GeoElement, int[]> provisional = new IdentityHashMap<>();
	/** the objects of the construction at E_begin and their labels (freshness, N5) */
	private final Map<GeoElement, String> begunLabels = new IdentityHashMap<>();
	private UndoCommand batchCommand;
	private @CheckForNull GeoCeDGDxfBatchCompanion companion;
	private final List<UndoCommand> pendingDeletes = new ArrayList<>();

	// refresh after the linearization point (decision S6)
	private int refreshed;
	private boolean refreshStarted;
	private boolean refreshEnded;

	/**
	 * Created at the acceptance, after the suspension of animations and timers: the freshness
	 * values are captured here (section 5.3).
	 *
	 * @param app live document
	 * @param candidate prepared store candidate (its base is the live snapshot)
	 * @param faults fault seam
	 */
	GeoCeDGDxfBatchTransaction(AppGeoCeDG app, GeoCeDGDxfReferenceSession.BatchCandidate candidate,
			Faults faults) {
		this.app = Objects.requireNonNull(app, "app");
		this.undo = (GeoCeDGUndoManager) app.getKernel().getConstruction().getUndoManager();
		this.candidate = Objects.requireNonNull(candidate, "candidate");
		this.faults = Objects.requireNonNull(faults, "faults");
		this.liveService = new DxfReferenceConversionService(app.getKernel(),
				app.getDxfReferenceSession(), new DxfConversionSessionReport(),
				DxfReferenceConversionService.CreationHook.NONE);
		this.acceptedDigest = constructionDigest(app);
		this.acceptedActivity = undo.getHistoryActivity();
	}

	/** @param prepared the prepared entities to create, in file order (after step 5) */
	void setEntities(List<DxfBatchEntity> prepared) {
		entities = List.copyOf(prepared);
	}

	/** @return digest of the live construction XML (freshness) */
	static String constructionDigest(AppGeoCeDG app) {
		return sha256(app.getKernel().getConstruction().getCurrentUndoXML(false).toString());
	}

	private static String sha256(String text) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
					.digest(text.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException impossible) {
			throw new IllegalStateException(impossible);
		}
	}

	// ------------------------------------------------ end of step 5: recovery archive

	/**
	 * The recovery archive written by the live process, before its verification (O1-B).
	 *
	 * @param operationId operation id
	 * @param bytes archive bytes
	 * @param liveId identity of the live document
	 * @param currentFile current file
	 * @param saved saved flag
	 * @param request verification request of these bytes
	 */
	record RecoveryArchive(String operationId, byte[] bytes, String liveId, File currentFile,
			boolean saved, GeoCeDGRecoveryVerifier.Request request) {
	}

	/**
	 * Section 12.4 (O1-B, author decision of 2026-11-30): writes the recovery archive of the
	 * prior document in the current event of the event thread, before any mutation. Nothing is
	 * loaded in this process; its native verification runs in a separate JVM
	 * ({@link #verifyRecovery}).
	 *
	 * @param operationId operation id of the archive
	 * @return the written archive
	 * @throws BatchFailure {@code BATCH_RECOVERY_SNAPSHOT_FAILED}; nothing was mutated
	 */
	RecoveryArchive writeRecovery(String operationId) throws BatchFailure {
		try {
			faults.beforeRecoveryWrite();
			byte[] bytes = GeoCeDGRecoverySnapshot.write(app);
			return new RecoveryArchive(operationId, bytes, app.getUniqueId(),
					app.getCurrentFile(), app.isSaved(), GeoCeDGRecoveryVerifier.Request.of(
							operationId, bytes, (AppConfigGeoCeDG) app.getConfig()));
		} catch (GeoCeDGRecoverySnapshot.SnapshotException | RuntimeException failure) {
			throw new BatchFailure(DxfBatchCause.BATCH_RECOVERY_SNAPSHOT_FAILED,
					"recovery archive", failure);
		}
	}

	/**
	 * O1-B: the native verification of the written archive in a separate JVM. Runs on a worker
	 * thread, never on the event thread, and never touches the document or the state of this
	 * process.
	 *
	 * @param archive written archive
	 * @param cancelled the batch Cancel
	 * @return the outcome
	 */
	GeoCeDGRecoveryVerifier.Outcome verifyRecovery(RecoveryArchive archive,
			BooleanSupplier cancelled) {
		GeoCeDGRecoveryVerifier.Launch launch = faults.recoveryLaunch();
		return GeoCeDGRecoveryVerifier.verify(archive.bytes(), archive.request(), cancelled,
				launch == null ? GeoCeDGRecoveryVerifier.PRODUCT : launch);
	}

	/**
	 * O1-B, on the event thread: the archive becomes the verified recovery snapshot only when
	 * the separate JVM accepted exactly its bytes (the digest it echoed is the digest of the
	 * request, and the bytes still have that digest) and the archive carries the live identity.
	 *
	 * @param archive written archive
	 * @param outcome verification outcome
	 * @param bytesDigest SHA-256 of the archive bytes after the verification
	 * @throws BatchFailure {@code BATCH_RECOVERY_SNAPSHOT_FAILED}; nothing was mutated
	 */
	void acceptRecovery(RecoveryArchive archive, GeoCeDGRecoveryVerifier.Outcome outcome,
			String bytesDigest) throws BatchFailure {
		if (!outcome.valid() || !Objects.equals(outcome.documentId(), archive.liveId())
				|| !archive.request().archiveSha256().equals(bytesDigest)) {
			throw new BatchFailure(DxfBatchCause.BATCH_RECOVERY_SNAPSHOT_FAILED,
					"recovery archive " + outcome.kind() + " " + outcome.detail(), null);
		}
		try {
			recovery = GeoCeDGRecoverySnapshot.externallyVerified(archive.operationId(),
					archive.bytes(), archive.liveId(), archive.currentFile(), archive.saved());
		} catch (GeoCeDGRecoverySnapshot.SnapshotException failure) {
			throw new BatchFailure(DxfBatchCause.BATCH_RECOVERY_SNAPSHOT_FAILED,
					"recovery archive", failure);
		}
	}

	// ------------------------------------------------ E_begin

	/** Result of the barrier: begun, or a pending store (deferral or refusal, DB-29). */
	enum Barrier { BEGUN, STORE_PENDING }

	/**
	 * Section 12.5 step 1: freshness, generation barrier, temporary baseline, certificate,
	 * session capture and suspensions.
	 *
	 * @param unitUnchanged whether the construction unit and the Locus V2 permission are as at
	 *            the start of the batch
	 * @return BEGUN, or STORE_PENDING (nothing was mutated)
	 * @throws BatchFailure {@code BATCH_DOCUMENT_CHANGED}; nothing was mutated
	 */
	Barrier begin(boolean unitUnchanged) throws BatchFailure {
		if (!unitUnchanged || !acceptedDigest.equals(constructionDigest(app))
				|| undo.getHistoryActivity() != acceptedActivity
				|| app.getDxfReferenceSession().snapshot() != candidate.base()) {
			throw new BatchFailure(DxfBatchCause.BATCH_DOCUMENT_CHANGED, "freshness", null);
		}
		GeoCeDGDocumentInsertion.Certificate before = GeoCeDGDocumentInsertion.Certificate.of(app);
		requireRecoveryMatches(before);
		synchronized (undo) {
			if (undo.isDegraded() || !undo.isQuiescent()) {
				return Barrier.STORE_PENDING;
			}
			// the session state and the prior values of the suspensions are read once the
			// history is quiescent and before it is detached (pure reads): from here on the
			// rollback can always restore them (review of the gate, F5 and N4)
			captureSession(before);
			history = GeoCeDGDocumentInsertion.HistoryRecord.of(undo);
			held = undo.detach();
			try (PreparedUndoBaseline prepared = undo.prepareUndoBaseline()) {
				undo.commitUndoBaseline(prepared);
			} catch (IOException | RuntimeException | Error failure) {
				List<UndoCommand> temporary = undo.getCommands();
				undo.attach(held.getCommands(), held.getCursor());
				for (UndoCommand command : temporary) {
					command.delete();
				}
				throw new BatchFailure(failure instanceof VirtualMachineError
						? DxfBatchCause.BATCH_RESOURCE_EXHAUSTED
						: DxfBatchCause.BATCH_CONFIRMATION_FAILED, "temporary baseline", failure);
			}
			baseline = undo.getCommands().get(0);
			begunActivity = undo.getHistoryActivity();
			// from here on a rollback restores the temporary baseline and re-attaches the
			// original history, whatever fails next (F5 of the gate review)
			begun = true;
		}
		begunObjects = app.getKernel().getConstruction().getGeoSetConstructionOrder().size();
		begunLabels.clear();
		for (GeoElement geo : app.getKernel().getConstruction().getGeoSetConstructionOrder()) {
			begunLabels.put(geo, geo.getLabelSimple());
		}
		// suspensions until the end of the final phase or of the restoration; the prior
		// values were captured above and are restored, never forced (section 12.7)
		Kernel kernel = app.getKernel();
		kernel.setUndoActive(false);
		kernel.setNotifyConstructionProtocolViewAboutAddRemoveActive(false);
		app.getEventDispatcher().disableListeners();
		app.setBlockUpdateScripts(true);
		return Barrier.BEGUN;
	}

	private void captureSession(GeoCeDGDocumentInsertion.Certificate before) {
		certificate = before;
		// I1 (matrix section 0, archive entries): a creation copies the visual style of a
		// construction default, and the inherited lazy getter of the animation step then
		// materializes the default's step, which changes geogebra_defaults2d.xml ("1" while
		// unset, "0.1" once materialized); the reload of the restoration keeps the defaults,
		// so their step objects are captured here and put back by the restoration
		defaultSteps.clear();
		for (Map.Entry<Integer, GeoElement> entry : app.getKernel().getConstruction()
				.getConstructionDefaults().getDefaultGeos()) {
			defaultSteps.put(entry.getValue(), entry.getValue().getAnimationStepObject());
		}
		uuid = app.getUniqueId();
		tube = app.getTubeId();
		file = app.getCurrentFile();
		saved = app.isSaved();
		selection = new ArrayList<>();
		for (GeoElement geo : app.getSelectionManager().getSelectedGeos()) {
			selection.add(geo.getLabelSimple());
		}
		mode = app.getMode();
		EuclidianView view = app.getActiveEuclidianView();
		activeView = view == null ? -1 : view.getViewID();
		step = app.getKernel().getConstructionStep();
		scriptsBlocked = app.isBlockUpdateScripts();
		maxLayer = app.getMaxLayerUsed();
		GeoCeDGLineReferenceMemory memory = referenceMemory();
		parallelLabel = label(memory == null ? null
				: memory.peek(GeoCeDGLineReferenceMemory.Slot.PARALLEL));
		perpendicularLabel = label(memory == null ? null
				: memory.peek(GeoCeDGLineReferenceMemory.Slot.PERPENDICULAR));
		// the ISO-A sheet link, re-resolved by label after a restoration (section 12.8)
		linkedSheetLabel = linkedSheetLabel();
		linkedSheetView = app.getExportAreaSession().getLinkedViewId();
		undoWasActive = app.getKernel().isUndoActive();
		protocolNotifications = app.getKernel()
				.isNotifyConstructionProtocolViewAboutAddRemoveActive();
	}

	/** @return whether the restoration of a begun transaction was entered */
	boolean isRollbackEntered() {
		return rollbackEntered;
	}

	/** @return whether {@code E_begin} detached the history (a rollback is then required) */
	boolean isBegun() {
		return begun;
	}

	private void requireRecoveryMatches(GeoCeDGDocumentInsertion.Certificate before)
			throws BatchFailure {
		if (recovery == null) {
			throw new BatchFailure(DxfBatchCause.BATCH_RECOVERY_SNAPSHOT_FAILED, "no archive",
					null);
		}
		try {
			byte[] archive = recovery.getArchive();
			String id = GeoCeDGRecoverySnapshot.documentId(archive);
			String xml = mainXml(archive);
			if (!Objects.equals(id, before.uuid) || xml == null
					|| !GeoCeDGDocumentInsertion.Certificate.normalize(xml).equals(before.xml)) {
				throw new BatchFailure(DxfBatchCause.BATCH_DOCUMENT_CHANGED,
						"the recovery archive no longer matches the document", null);
			}
		} catch (GeoCeDGRecoverySnapshot.SnapshotException | IOException failure) {
			throw new BatchFailure(DxfBatchCause.BATCH_RECOVERY_SNAPSHOT_FAILED, "archive",
					failure);
		}
	}

	private static @CheckForNull String mainXml(byte[] archive) throws IOException {
		try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(archive))) {
			ZipEntry entry;
			while ((entry = zip.getNextEntry()) != null) {
				if ("geogebra.xml".equals(entry.getName())) {
					return new String(zip.readAllBytes(), StandardCharsets.UTF_8);
				}
			}
			return null;
		}
	}

	// ------------------------------------------------ E_slice

	/**
	 * Section 12.5 step 2: creates prepared entities in the live document by route R2 until
	 * the slice budget is reached, each verified bit for bit against its preparation, with the
	 * self-check repeated on the live objects; the objects are provisional and distinguished.
	 *
	 * @param budgetNanos slice budget
	 * @return whether every entity is created
	 * @throws BatchFailure {@code BATCH_INTEGRITY_FAILED} or {@code BATCH_DOCUMENT_CHANGED}
	 */
	boolean slice(long budgetNanos) throws BatchFailure {
		faults.betweenSlices();
		requireUnchangedBetweenSlices();
		long start = System.nanoTime();
		while (next < entities.size()) {
			DxfBatchEntity entity = entities.get(next);
			faults.beforeCreate(next);
			DxfReferenceConversionService.BatchCreation creation = liveService.createForBatch(
					entity.stored(), entity.data(), entity.fit());
			created.addAll(creation.getCreated());
			GeoElement curve = creation.getCurve();
			if (!creation.isSuccess() || curve == null || faults.failVerification(next)
					// the exact object count of the estimate and the admission (N_b, section 9)
					|| creation.getCreated().size() != entity.objectCount()
					|| !Objects.equals(creation.getDefinitionDigest(), entity.definitionDigest())
					|| !Objects.equals(creation.getBlock(), entity.block())
					|| !curve.isDefined()
					|| BSplineProvenanceInspection.ofElement(curve).getApplicability()
							!= BSplineProvenanceApplicability.APPLICABLE) {
				throw new BatchFailure(DxfBatchCause.BATCH_INTEGRITY_FAILED,
						"entity " + entity.ordinal() + " " + creation.getCause() + " "
								+ creation.getDetail(), null);
			}
			markProvisional(creation.getCreated());
			entity.confirmed(curve.getLabelSimple());
			next++;
			if (System.nanoTime() - start >= budgetNanos) {
				break;
			}
		}
		app.getKernel().notifyRepaint();
		return next >= entities.size();
	}

	/** @return entities created so far */
	int created() {
		return next;
	}

	/** @return entities to create */
	int total() {
		return entities.size();
	}

	/**
	 * Freshness between slices (section 12.9, BT-67): the history activity, the store and the
	 * construction's objects must be those of {@code E_begin}, the same instances with the same
	 * labels, plus the batch's own creations. The count catches an addition or a removal made
	 * while kernel Undo is off (which the history activity does not see; gate review F4); the
	 * identities and labels catch a change that keeps the count, such as a redefinition that
	 * replaces an object or a rename (gate review N5). A change of a value that keeps the
	 * instance and the label is left to the closed route inventory (section 12.11).
	 */
	private void requireUnchangedBetweenSlices() throws BatchFailure {
		if (undo.getHistoryActivity() != begunActivity
				|| app.getDxfReferenceSession().snapshot() != candidate.base()) {
			throw new BatchFailure(DxfBatchCause.BATCH_DOCUMENT_CHANGED, "between slices", null);
		}
		int objects = app.getKernel().getConstruction().getGeoSetConstructionOrder().size();
		if (objects != begunObjects + created.size()) {
			throw new BatchFailure(DxfBatchCause.BATCH_DOCUMENT_CHANGED, "between slices: "
					+ objects + " objects, expected " + (begunObjects + created.size()), null);
		}
		for (GeoElement geo : app.getKernel().getConstruction().getGeoSetConstructionOrder()) {
			if (begunLabels.containsKey(geo)) {
				if (!Objects.equals(begunLabels.get(geo), geo.getLabelSimple())) {
					throw new BatchFailure(DxfBatchCause.BATCH_DOCUMENT_CHANGED,
							"between slices: " + begunLabels.get(geo) + " renamed", null);
				}
			} else if (!provisional.containsKey(geo)) {
				throw new BatchFailure(DxfBatchCause.BATCH_DOCUMENT_CHANGED,
						"between slices: " + geo.getLabelSimple() + " is not of the document"
								+ " or of the batch", null);
			}
		}
	}

	/** Visual distinction of the provisional objects (section 12.11), set at creation. */
	private void markProvisional(List<GeoElement> objects) {
		for (GeoElement geo : objects) {
			provisional.put(geo, new int[] {geo.getLineType(), geo.getLineOpacity()});
			geo.setLineType(EuclidianStyleConstants.LINE_TYPE_DASHED_SHORT);
			geo.setLineOpacity(Math.round(PROVISIONAL_OPACITY * geo.getLineOpacity()));
			// drawables cache their stroke: the display-only views are told once per object
			geo.updateVisualStyle(GProperty.LINE_STYLE);
		}
	}

	/** Definitive appearance before the record, without a per-object view notification. */
	private void removeProvisionalAppearance() {
		for (Map.Entry<GeoElement, int[]> entry : provisional.entrySet()) {
			entry.getKey().setLineType(entry.getValue()[0]);
			entry.getKey().setLineOpacity(entry.getValue()[1]);
		}
		provisional.clear();
	}

	/** @return whether the given object is a provisional object of this batch */
	boolean isProvisional(GeoElement geo) {
		return provisional.containsKey(geo);
	}

	// ------------------------------------------------ E_final

	/**
	 * Section 12.5 step 3: the final phase. Its critical section is minimal by content: the
	 * appearance reset, then in one hold of the manager's monitor the synchronous record, its
	 * verification, the quiescence re-check and the splice (linearization point), every
	 * temporary command outside the final history deleted, the companion registered; after
	 * the monitor the store swap, the identity, the modified flag and the resumptions.
	 *
	 * @param companion the batch's companion
	 * @throws BatchFailure {@code BATCH_CONFIRMATION_FAILED} before the linearization point
	 */
	void finish(GeoCeDGDxfBatchCompanion companion) throws BatchFailure {
		requireUnchangedBetweenSlices();
		removeProvisionalAppearance();
		synchronized (undo) {
			try {
				faults.beforeRecord();
				batchCommand = undo.storeBatchCommand();
			} catch (IOException | RuntimeException failure) {
				throw new BatchFailure(DxfBatchCause.BATCH_CONFIRMATION_FAILED, "record", failure);
			}
			List<UndoCommand> temporary = undo.getCommands();
			if (temporary.size() != 2 || temporary.get(0) != baseline
					|| temporary.get(1) != batchCommand) {
				throw new BatchFailure(DxfBatchCause.BATCH_CONFIRMATION_FAILED,
						"temporary history " + temporary.size(), null);
			}
			if (!undo.isQuiescent()) {
				throw new BatchFailure(DxfBatchCause.BATCH_CONFIRMATION_FAILED,
						"store pending at the linearization point", null);
			}
			faults.beforeSplice();
			// ---- linearization point
			List<UndoCommand> result = new ArrayList<>(held.getPrefix());
			result.add(batchCommand);
			List<UndoCommand> pruned = new ArrayList<>();
			while (result.size() > CAPACITY) {
				pruned.add(result.remove(0));
			}
			RuntimeException refresh = undo.attach(result, result.size(),
					faults::afterAttachInstall);
			linearized = true;
			// BT-50 c: the batch stays confirmed; the controller reports the refresh failure
			attachRefreshFailure = refresh;
			// the companion first: an error in the cleanup below never leaves the batch
			// command without it (gate review F7)
			this.companion = companion;
			undo.registerBatchCompanion(batchCommand, companion);
			companionRegistered = true;
			if (refresh != null) {
				Log.debug(refresh);
			}
			for (UndoCommand command : temporary) {
				if (!result.contains(command)) {
					pendingDeletes.add(command);
				}
			}
			pendingDeletes.addAll(pruned);
			pendingDeletes.addAll(held.getRedo());
			faults.afterSplice();
			deletePending();
		}
		publish();
		faults.afterLinearization();
		resume();
		if (recovery != null) {
			recovery.release();
		}
	}

	/** Deletes the temporary, pruned and Redo commands outside the final history (G3). */
	private void deletePending() {
		while (!pendingDeletes.isEmpty()) {
			UndoCommand command = pendingDeletes.remove(pendingDeletes.size() - 1);
			try {
				command.delete();
			} catch (RuntimeException failure) {
				Log.error("DXF batch: an Undo state was not deleted: " + failure);
			}
		}
	}

	/** After the monitor: the store swap, the identity and the modified flag (once). */
	private void publish() {
		app.getDxfReferenceSession().publishBatch(candidate);
		published = true;
		app.setUniqueId(uuid);
		app.setUnsaved();
	}

	/** @return the batch command after the linearization point, or null */
	@CheckForNull UndoCommand batchCommand() {
		return batchCommand;
	}

	/**
	 * @return whether the linearization point was passed: the batch is confirmed, nothing
	 *         may roll it back and Undo is the way to revert it (section 12.5 step 3)
	 */
	boolean isLinearized() {
		return linearized;
	}

	/**
	 * @return the failure of the inherited refresh of the Undo and Redo actions after the
	 *         final history was attached, or null; the batch stays confirmed (BT-50 c)
	 */
	@CheckForNull RuntimeException attachRefreshFailure() {
		return attachRefreshFailure;
	}

	/**
	 * Section 12.5 step 3: an unexpected failure after the linearization point cannot fail
	 * the transaction; every suspension still held is resumed and the recovery archive is
	 * released. Never a rollback.
	 */
	void completeAfterLinearization() {
		// what the final phase did not reach is completed first: the batch command always has
		// its companion and the store its batch references (gate review F7)
		if (!companionRegistered && companion != null && batchCommand != null) {
			synchronized (undo) {
				undo.registerBatchCompanion(batchCommand, companion);
			}
			companionRegistered = true;
		}
		if (!published) {
			publish();
		}
		synchronized (undo) {
			deletePending();
		}
		if (begun) {
			resume();
		}
		if (recovery != null) {
			recovery.release();
		}
	}

	/**
	 * Section 12.5 step 3 and BT-59, after the critical section, divided by decision S6: one
	 * bounded slice of the refresh. For the next created objects, in creation order and in
	 * groups of at most {@value #REFRESH_GROUP}, the views receive the definitive appearance
	 * (set without notification in the critical section) and the Construction Protocol, which
	 * was not notified of the additions during the transaction (B8, section 12.11), receives
	 * their rows through {@code ConstructionTableDataD.addRows}, which computes only the added
	 * rows. Groups follow while the budget lasts, at least one per slice; no limit is put on
	 * the size of the batch. Nothing is done for the Protocol when its view was never created;
	 * a detached view rebuilds its rows when it is attached.
	 *
	 * @param budgetNanos slice budget
	 * @return whether every created object is refreshed (repaint and navigation bars done)
	 */
	boolean refreshSlice(long budgetNanos) {
		if (!refreshStarted) {
			refreshStarted = true;
			faults.beforeRefresh();
		}
		long start = System.nanoTime();
		ConstructionProtocolViewD protocol = protocolView();
		do {
			faults.beforeRefreshGroup(refreshed);
			int to = Math.min(created.size(), refreshed + REFRESH_GROUP);
			List<GeoElement> group = created.subList(refreshed, to);
			for (GeoElement geo : group) {
				if (geo.isLabelSet()) {
					geo.updateVisualStyle(GProperty.LINE_STYLE);
				}
			}
			if (protocol != null) {
				((ConstructionProtocolViewD.ConstructionTableDataD) protocol.getData())
						.addRows(group);
			}
			refreshed = to;
		} while (refreshed < created.size() && System.nanoTime() - start < budgetNanos);
		if (refreshed < created.size()) {
			return false;
		}
		endRefresh();
		return true;
	}

	/**
	 * Section 12.5 step 3 after a failure after the linearization point (decision S6), once
	 * and undivided (a failure path): the created objects not yet refreshed receive the
	 * definitive appearance, and the Construction Protocol is rebuilt from the construction
	 * (the inherited {@code initView}), its table state reset to the rebuilt rows and every
	 * row updated, which also repairs the rows of an interrupted slice.
	 */
	void refreshRemainder() {
		if (!refreshStarted) {
			refreshStarted = true;
			faults.beforeRefresh();
		}
		for (int i = refreshed; i < created.size(); i++) {
			GeoElement geo = created.get(i);
			if (geo.isLabelSet()) {
				geo.updateVisualStyle(GProperty.LINE_STYLE);
			}
		}
		refreshed = created.size();
		ConstructionProtocolViewD protocol = protocolView();
		if (protocol != null) {
			rebuildProtocol(protocol);
		}
		endRefresh();
	}

	/**
	 * The repair of {@link #refreshRemainder()}: the rows are rebuilt from the construction
	 * (the inherited {@code initView}, which does not announce the removal of the previous
	 * rows), the table state is reset to them, every row is updated, and the selection follows
	 * the construction step again, as when the view is attached.
	 *
	 * @param protocol the Desktop Construction Protocol
	 */
	static void rebuildProtocol(ConstructionProtocolViewD protocol) {
		ConstructionProtocolViewD.ConstructionTableDataD data =
				(ConstructionProtocolViewD.ConstructionTableDataD) protocol.getData();
		data.initView();
		data.getImpl().fireTableDataChanged();
		data.updateAll();
		protocol.scrollToConstructionStep();
	}

	/** @return whether the refresh after the linearization point is complete */
	boolean isRefreshed() {
		return refreshed == created.size() && refreshEnded;
	}

	/** @return created objects whose refresh is done */
	int refreshedObjects() {
		return refreshed;
	}

	/** @return objects created by the batch */
	int createdObjects() {
		return created.size();
	}

	/** @return objects the confirmation creates in all (the exact count of section 15.1) */
	long totalObjects() {
		long sum = 0;
		for (DxfBatchEntity entity : entities) {
			sum += entity.objectCount();
		}
		return sum;
	}

	private void endRefresh() {
		app.getKernel().notifyRepaint();
		if (app.getGuiManager() instanceof GuiManagerGeoCeDG gui) {
			gui.updateNavBars();
		}
		refreshEnded = true;
	}

	private @CheckForNull ConstructionProtocolViewD protocolView() {
		if (!(app.getGuiManager() instanceof GuiManagerGeoCeDG gui)) {
			return null;
		}
		ConstructionProtocolView view = gui.existingConstructionProtocolView();
		return view instanceof ConstructionProtocolViewD desktop ? desktop : null;
	}

	// ------------------------------------------------ E_rollback

	/**
	 * Section 12.8: restores the complete prior state from the temporary baseline and
	 * certifies it before the end is declared; with any failure, the last resort.
	 *
	 * @throws BatchFailure {@code BATCH_RESTORATION_FAILED} (last resort entered)
	 */
	void rollback() throws BatchFailure {
		if (!begun) {
			releaseRecovery();
			return;
		}
		rollbackEntered = true;
		try {
			faults.beforeRestoration();
			faults.beforeRestorationStep("load");
			GeoCeDGDxfBatchColorIsolation.run(app, () -> undo.restoreBatchBaseline(baseline),
					colourOutcomes::add);
			app.getEventDispatcher().disableListeners();
			synchronized (undo) {
				List<UndoCommand> temporary = undo.getCommands();
				faults.beforeRestorationStep("closingBaseline");
				try (PreparedUndoBaseline closing = undo.prepareUndoBaseline()) {
					undo.commitUndoBaseline(closing);
				}
				temporary.addAll(undo.getCommands());
				faults.beforeRestorationStep("attach");
				RuntimeException refresh = undo.attach(held.getCommands(), held.getCursor());
				if (refresh != null) {
					Log.debug(refresh);
				}
				for (UndoCommand command : temporary) {
					if (!held.getCommands().contains(command)) {
						command.delete();
					}
				}
			}
			provisional.clear();
			restoreSession();
			// the suspensions are lifted with their captured values first: the document XML
			// of the certificate carries the script blocking (its scripting element)
			resume();
			faults.beforeCertificate();
			String mismatch = certify();
			if (mismatch != null) {
				throw new IllegalStateException("restoration certificate: " + mismatch);
			}
			releaseRecovery();
		} catch (Exception | Error failure) {
			// the resumption and the last resort always run, even when a second error occurs
			// here (review R5)
			try {
				Log.error("DXF batch: restoration not completed or not certified: " + failure);
			} finally {
				try {
					if (begun) {
						// the Insert File isolation captures and restores the session state
						resume();
					}
				} finally {
					lastResort();
				}
			}
			throw new BatchFailure(DxfBatchCause.BATCH_RESTORATION_FAILED, "restoration", failure);
		}
	}

	private void restoreSession() {
		faults.beforeRestorationStep("store");
		app.getDxfReferenceSession().install(candidate.base());
		faults.beforeRestorationStep("session");
		app.setUniqueId(uuid);
		app.setTubeId(tube);
		if (!Objects.equals(app.getCurrentFile(), file)) {
			app.setCurrentFile(file);
		}
		app.getSelectionManager().clearSelectedGeos(false);
		for (String name : selection) {
			GeoElement geo = app.getKernel().lookupLabel(name);
			if (geo != null) {
				app.getSelectionManager().addSelectedGeo(geo, false, false);
			}
		}
		app.setMode(mode);
		if (activeView >= 0) {
			app.setActiveView(activeView);
		}
		app.getKernel().setConstructionStep(step);
		app.restoreMaxLayerUsed(maxLayer);
		for (Map.Entry<GeoElement, NumberValue> entry : defaultSteps.entrySet()) {
			if (entry.getKey().getAnimationStepObject() != entry.getValue()) {
				entry.getKey().setAnimationStep(entry.getValue());
			}
		}
		GeoCeDGLineReferenceMemory memory = referenceMemory();
		if (memory != null) {
			rememberByLabel(memory, GeoCeDGLineReferenceMemory.Slot.PARALLEL, parallelLabel);
			rememberByLabel(memory, GeoCeDGLineReferenceMemory.Slot.PERPENDICULAR,
					perpendicularLabel);
		}
		relinkSheet();
		if (saved) {
			app.setSaved();
		} else {
			app.setUnsaved();
		}
	}

	/**
	 * Section 12.8: the native reload rebuilds every object, so the ISO-A sheet link held by
	 * the export area session is stale; it is re-resolved by the label of the paper captured
	 * at {@code E_begin}, without any prompt.
	 */
	private void relinkSheet() {
		if (linkedSheetLabel == null) {
			return;
		}
		GeoElement paper = app.getKernel().lookupLabel(linkedSheetLabel);
		AlgoIsoABorder border = paper == null ? null : AlgoIsoABorder.ownerOf(paper);
		if (border != null) {
			// a live link is kept even for an undefined sheet, as before the reload
			app.getExportAreaSession().relinkIsoABorder(linkedSheetView, border);
		}
	}

	private @CheckForNull String linkedSheetLabel() {
		AlgoIsoABorder linked = app.getLinkedIsoABorder();
		return linked == null || linked.getPaper() == null ? null
				: linked.getPaper().getLabelSimple();
	}

	private void rememberByLabel(GeoCeDGLineReferenceMemory memory,
			GeoCeDGLineReferenceMemory.Slot slot, @CheckForNull String name) {
		GeoElement geo = name == null ? null : app.getKernel().lookupLabel(name);
		if (geo != null) {
			memory.remember(slot, geo);
		}
	}

	/**
	 * The restoration certificate (section 12.8): the serializable checks of the Insert File
	 * certificate, the store, the history and the session state; never object identity.
	 *
	 * @return the first differences, or null
	 */
	@CheckForNull String certify() {
		List<String> differences = new ArrayList<>(certificate.serializableDifferences(
				GeoCeDGDocumentInsertion.Certificate.of(app)));
		if (app.getDxfReferenceSession().snapshot() != candidate.base()) {
			differences.add("store");
		}
		String historyMismatch = history.mismatch(undo, held);
		if (historyMismatch != null) {
			differences.add("history " + historyMismatch);
		}
		List<String> nowSelected = new ArrayList<>();
		for (GeoElement geo : app.getSelectionManager().getSelectedGeos()) {
			nowSelected.add(geo.getLabelSimple());
		}
		if (!nowSelected.equals(selection)) {
			differences.add("selection");
		}
		if (app.getMode() != mode) {
			differences.add("mode");
		}
		if (app.getKernel().getConstructionStep() != step) {
			differences.add("construction protocol step");
		}
		if (app.getMaxLayerUsed() != maxLayer) {
			differences.add("highest layer used");
		}
		EuclidianView view = app.getActiveEuclidianView();
		if ((view == null ? -1 : view.getViewID()) != activeView) {
			differences.add("active view");
		}
		if (!Objects.equals(linkedSheetLabel(), linkedSheetLabel)) {
			differences.add("ISO-A sheet link");
		}
		GeoCeDGLineReferenceMemory memory = referenceMemory();
		if (memory != null && (!Objects.equals(parallelLabel,
				label(memory.peek(GeoCeDGLineReferenceMemory.Slot.PARALLEL)))
				|| !Objects.equals(perpendicularLabel,
						label(memory.peek(GeoCeDGLineReferenceMemory.Slot.PERPENDICULAR))))) {
			differences.add("line-reference memory");
		}
		return differences.isEmpty() ? null : String.join("; ", differences);
	}

	private void lastResort() {
		try {
			if (recovery != null) {
				recovery.retainForIsolation();
				GeoCeDGUndoManager.HeldHistory keptAside = null;
				synchronized (undo) {
					if (undo.getCommands().isEmpty() || undo.getCommands().get(0) == baseline) {
						keptAside = held;
					}
				}
				app.getInsertionIsolation().enter(recovery, app.layerText("DxfBatch.Title"),
						keptAside);
			}
		} catch (RuntimeException | Error failure) {
			Log.error("DXF batch: the last resort could not be entered: " + failure);
		}
	}

	private void releaseRecovery() {
		if (recovery != null) {
			recovery.release();
			recovery = null;
		}
	}

	/** Resumes every suspension of {@code E_begin} with the values captured there. */
	private void resume() {
		Kernel kernel = app.getKernel();
		app.setBlockUpdateScripts(scriptsBlocked);
		app.getEventDispatcher().enableListeners();
		kernel.setNotifyConstructionProtocolViewAboutAddRemoveActive(protocolNotifications);
		kernel.setUndoActive(undoWasActive);
		begun = false;
		// the objects of E_begin are not retained beyond the batch
		begunLabels.clear();
	}

	/** @return the colour-index outcomes of every load the transaction performed */
	List<GeoCeDGDxfBatchColorIsolation.Outcome> colourOutcomes() {
		return List.copyOf(colourOutcomes);
	}

	/** @return the store base of the batch (tests) */
	DxfReferenceStoreSnapshot base() {
		return candidate.base();
	}

	private @CheckForNull GeoCeDGLineReferenceMemory referenceMemory() {
		if (app.getActiveEuclidianView() != null && app.getActiveEuclidianView()
				.getEuclidianController() instanceof GeoCeDGEuclidianController controller) {
			return controller.getReferenceMemory();
		}
		return null;
	}

	private static @CheckForNull String label(@CheckForNull GeoElement geo) {
		return geo == null ? null : geo.getLabelSimple();
	}
}
