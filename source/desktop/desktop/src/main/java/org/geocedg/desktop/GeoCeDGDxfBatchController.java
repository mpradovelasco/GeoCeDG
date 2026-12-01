/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import javax.annotation.CheckForNull;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.DxfReferenceStoreException;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.approximation.DxfConversionOffer;
import org.geocedg.common.importer.dxf.batch.DxfBatchCause;
import org.geocedg.common.importer.dxf.batch.DxfBatchComputation;
import org.geocedg.common.importer.dxf.batch.DxfBatchEntity;
import org.geocedg.common.importer.dxf.batch.DxfBatchEstimate;
import org.geocedg.common.importer.dxf.batch.DxfBatchOptions;
import org.geocedg.common.main.feature.RuntimeFeatureService;
import org.geocedg.common.math.bspline.BSplineExactConversion;
import org.geogebra.common.util.debug.Log;

/**
 * The composite document transaction of one DXF batch with constructions
 * ({@code cedg-dxf-batch-import/v1} sections 5 and 12): the user-interface state machine of
 * section 5.3 with its transaction token, the pure worker of step 3, the preparation slices of
 * step 4 in the auxiliary host, step 5, the recovery archive, {@code E_begin}, the confirmation
 * slices with provisional objects, the final phase and the certified restoration. Every
 * document event runs on the event thread and carries the token; an event whose token is not
 * current, or whose transaction is terminal, is discarded.
 */
final class GeoCeDGDxfBatchController {

	/** User-interface states (section 5.3). */
	enum State {
		/** steps 1 to 5 */
		PROCESSING,
		/** the estimate is shown; the user accepts or cancels */
		AWAITING_ACCEPTANCE,
		/** step 4 slices in the auxiliary host */
		PREPARING,
		/** step 6 slices: provisional objects */
		CONFIRMING,
		/** restoration after a Cancel or a failure */
		RESTORING,
		/** the final phase */
		FINALIZING,
		/** terminal: the batch is confirmed */
		COMPLETED,
		/** terminal: cancelled, nothing changed */
		CANCELLED,
		/** terminal: refused before any mutation */
		REFUSED,
		/** terminal: a global failure, rolled back */
		ROLLED_BACK;

		boolean isTerminal() {
			return this == COMPLETED || this == CANCELLED || this == REFUSED || this == ROLLED_BACK;
		}
	}

	/** Interface ports (dialogs in the product, recorders in the tests). */
	interface Ui {
		/**
		 * @param app document
		 * @param estimate the estimate (DB-32 contents)
		 * @param again whether a later estimate exceeds the accepted upper bound
		 * @return whether the user accepts
		 */
		boolean accept(AppGeoCeDG app, DxfBatchEstimate estimate, boolean again);

		/**
		 * @param app document
		 * @param controller the batch, whose {@link #requestCancel} the Cancel button calls
		 * @return the progress presentation
		 */
		Progress open(AppGeoCeDG app, GeoCeDGDxfBatchController controller);

		/**
		 * @param app document
		 * @param controller the terminal batch (report)
		 */
		void result(AppGeoCeDG app, GeoCeDGDxfBatchController controller);

		/**
		 * @param app document
		 * @param text answer to a Cancel during the final phase or after the end
		 */
		void notice(AppGeoCeDG app, String text);
	}

	/** Progress presentation. */
	interface Progress {
		/**
		 * @param state current state
		 * @param done entities done in the current step
		 * @param total entities of the current step
		 */
		void show(State state, int done, int total);

		/**
		 * The remaining-time estimate of the confirmation (section 5.3, {@code CONFIRMING}),
		 * given before the {@link #show} of the same slice.
		 *
		 * @param seconds projected remaining seconds of the confirmation
		 */
		default void remaining(double seconds) {
			// a presentation without the estimate ignores it
		}

		/** Closes the presentation (terminal state). */
		void close();
	}

	private static final AtomicLong GENERATION = new AtomicLong();
	/** Initial slice budget (experimental target, calibrated in the product: DB-25a). */
	static final long DEFAULT_SLICE_NANOS = TimeUnit.MILLISECONDS.toNanos(100);
	private static final int STORE_DEFERRAL_MS = 300;
	/**
	 * Confirmation slices whose rate never enters a projection (DB-32). I1 calibration in a real
	 * window: the first slices run cold code and absorb compilation pauses, so a projection
	 * from them overshot the measured confirmation by up to 2.7 times and asked again for
	 * nothing.
	 */
	static final int WARM_UP_SLICES = 2;
	/** Slices over which the rate of the confirmation is measured for its projection. */
	static final int RATE_WINDOW_SLICES = 3;
	/** Attempts to post the result of the recovery verification (O1-B). */
	private static final int DELIVERY_ATTEMPTS = 10;

	private final AppGeoCeDG app;
	private final DxfImportReport report;
	private final DxfBatchOptions options;
	private final Ui ui;
	private final GeoCeDGDxfBatchTransaction.Faults faults;
	private final long sliceNanos;
	private final CountDownLatch terminal = new CountDownLatch(1);
	private final AtomicBoolean cancel = new AtomicBoolean();
	private final List<String> log = Collections.synchronizedList(new ArrayList<>());
	private final Map<String, long[]> timings = new LinkedHashMap<>();

	private volatile State state = State.PROCESSING;
	private volatile long token;
	private DxfBatchCause cause;
	private String detail;
	private Progress progress;
	private DxfBatchEstimate accepted;
	private GeoCeDGDxfReferenceSession.BatchCandidate candidate;
	private DxfBatchComputation computation;
	private GeoCeDGDxfBatchPreparation preparation;
	private GeoCeDGDxfBatchTransaction transaction;
	private boolean animationWasRunning;
	/** Whether the batch was refused because a Construction Protocol playback runs. */
	private boolean playbackRefused;
	private boolean storeDeferred;
	private volatile GeoCeDGRecoveryVerifier.Outcome recoveryOutcome;
	/** The thread of the recovery verification (O1-B), or null. */
	private volatile Thread verificationWorker;
	/** Whether the result of the recovery verification was handled (event thread). */
	private boolean recoveryHandled;
	/** Whether the verification thread posted its result. */
	private final AtomicBoolean recoveryPosted = new AtomicBoolean();
	private String unit;
	private boolean locusAllowed;
	private long confirmationStart;
	/** the acceptance, moved forward by the time later questions were shown (DB-32) */
	private long acceptedAt;
	/** ends of the latest confirmation slices after the warm-up: {nanoTime, created objects} */
	private final ArrayDeque<long[]> rateWindow = new ArrayDeque<>();
	private int confirmationSlices;
	/** the estimate that refused the batch for memory (section 15.2: the counts) */
	private DxfBatchEstimate refusedEstimate;
	/** the store rejection that refused the batch (section 15.2: the counts) */
	private DxfReferenceStoreException storeRejection;
	/** the references-only import offered by a memory refusal (section 15.2) */
	private Runnable referencesOnly;
	/** the reference store at the start (section 7: the notice SAME_DATA_AS_REFERENCE) */
	private DxfReferenceStoreSnapshot storeBefore;
	private final long started = System.nanoTime();

	/**
	 * @param app live document
	 * @param report the read DXF (step 1)
	 * @param options batch options, mode {@code REFERENCES_AND_CONSTRUCTIONS}
	 * @param ui interface ports
	 * @param faults fault seam (tests)
	 * @param sliceNanos slice budget
	 */
	GeoCeDGDxfBatchController(AppGeoCeDG app, DxfImportReport report, DxfBatchOptions options,
			Ui ui, GeoCeDGDxfBatchTransaction.Faults faults, long sliceNanos) {
		this.app = Objects.requireNonNull(app, "app");
		this.report = Objects.requireNonNull(report, "report");
		this.options = Objects.requireNonNull(options, "options");
		this.ui = Objects.requireNonNull(ui, "ui");
		this.faults = Objects.requireNonNull(faults, "faults");
		this.sliceNanos = sliceNanos;
	}

	// ------------------------------------------------ accessors (report and tests)

	/** @return current state */
	State state() {
		return state;
	}

	/** @return the terminal cause, or null */
	@CheckForNull DxfBatchCause cause() {
		return cause;
	}

	/** @return a diagnostic detail of the terminal state, or null */
	@CheckForNull String detail() {
		return detail;
	}

	/** @return the read report of step 1 */
	DxfImportReport importReport() {
		return report;
	}

	/** @return the options */
	DxfBatchOptions options() {
		return options;
	}

	/** @return the entities after step 3, or an empty list */
	List<DxfBatchEntity> entities() {
		return computation == null ? List.of() : computation.entities();
	}

	/** @return the transaction once accepted, or null (tests) */
	@CheckForNull GeoCeDGDxfBatchTransaction transaction() {
		return transaction;
	}

	/** @return the preparation (tests) */
	@CheckForNull GeoCeDGDxfBatchPreparation preparation() {
		return preparation;
	}

	/** @return the reference store before the batch, or null before the start (section 7) */
	@CheckForNull DxfReferenceStoreSnapshot storeBefore() {
		return storeBefore;
	}

	/** @return the references the batch adds, or an empty list before step 2 */
	List<DxfStoredReference> addedReferences() {
		return candidate == null ? List.of() : candidate.added();
	}

	/** @return the estimate that refused the batch for memory, or null (section 15.2) */
	@CheckForNull DxfBatchEstimate refusedEstimate() {
		return refusedEstimate;
	}

	/** @return whether the batch was refused because a Construction Protocol playback runs */
	boolean refusedForPlayback() {
		return playbackRefused;
	}

	/** @return the store rejection that refused the batch, or null (section 15.2) */
	@CheckForNull DxfReferenceStoreException storeRejection() {
		return storeRejection;
	}

	/**
	 * Section 15.2: a batch above the memory limit is refused with the offer "references only";
	 * the import flow gives the references-only import of the same file here.
	 *
	 * @param importReferencesOnly the references-only import of the same report
	 */
	void offerReferencesOnly(Runnable importReferencesOnly) {
		referencesOnly = Objects.requireNonNull(importReferencesOnly, "importReferencesOnly");
	}

	/**
	 * @return the references-only import offered by a memory refusal, or null when the
	 *         terminal state offers none (a store or string limit refuses the references-only
	 *         import as well: only a split of the file is offered)
	 */
	@CheckForNull Runnable referencesOnlyOffer() {
		return state == State.REFUSED && cause == DxfBatchCause.BATCH_MEMORY_LIMIT_EXCEEDED
				? referencesOnly : null;
	}

	/** @return elapsed milliseconds since the start of the batch */
	long elapsedMillis() {
		return (System.nanoTime() - started) / 1_000_000;
	}

	/** @return the trace of discarded events and decisions */
	List<String> log() {
		synchronized (log) {
			return new ArrayList<>(log);
		}
	}

	/**
	 * Section 12.9 and BT-59: every bounded event without Cancel is measured and counted.
	 *
	 * @return one line per event kind: {@code name|count|max ms|total ms}
	 */
	List<String> timings() {
		List<String> out = new ArrayList<>();
		synchronized (timings) {
			for (Map.Entry<String, long[]> entry : timings.entrySet()) {
				long[] value = entry.getValue();
				out.add(entry.getKey() + "|" + value[0] + "|" + millis(value[1]) + "|"
						+ millis(value[2]));
			}
		}
		return out;
	}

	private static String millis(long nanos) {
		return String.format(Locale.ROOT, "%.1f", nanos / 1e6);
	}

	private void timed(String event, long startNanos) {
		long nanos = System.nanoTime() - startNanos;
		synchronized (timings) {
			long[] value = timings.computeIfAbsent(event, key -> new long[3]);
			value[0]++;
			value[1] = Math.max(value[1], nanos);
			value[2] += nanos;
		}
	}

	/**
	 * @param seconds wait limit
	 * @return whether a terminal state was reached
	 * @throws InterruptedException if interrupted
	 */
	boolean awaitTerminal(long seconds) throws InterruptedException {
		return terminal.await(seconds, TimeUnit.SECONDS);
	}

	// ------------------------------------------------ steps 1 and 1b

	/** Starts the batch on the event thread: estimate, acceptance, then the worker. */
	void start() {
		if (GeoCeDGDxfBatchGuard.isOpen(app) || app.isDocumentLocked()) {
			refuse(DxfBatchCause.BATCH_DOCUMENT_CHANGED, "another operation holds the document");
			return;
		}
		if (!RuntimeFeatureService.mayCreateLocusV2(app.getKernel().getConstruction())) {
			refuse(DxfBatchCause.CONSTRUCTION_MODE_UNAVAILABLE, null);
			return;
		}
		if (app.getGuiManager() instanceof GuiManagerGeoCeDG gui
				&& gui.isConstructionProtocolPlaybackRunning()) {
			// section 5.3: playback is suspended from the acceptance; the inherited player
			// cannot be paused from outside, so the batch is refused while it runs (I1, N3).
			// In practice the playback captures the window's events, so the menu entry is
			// unreachable then; this is the defence for every other start. The result tells the
			// user to stop the playback and import again (author decision 2.1 of 2026-12-01).
			playbackRefused = true;
			refuse(DxfBatchCause.BATCH_DOCUMENT_CHANGED, "construction protocol playback running");
			return;
		}
		List<DxfSplineReference> records = report.records();
		if (records.isEmpty()) {
			refuse(DxfBatchCause.NO_ADMITTED_REFERENCES, null);
			return;
		}
		unit = GeoCeDGDxfReferenceImport.documentUnit(app);
		locusAllowed = true;
		storeBefore = app.getDxfReferenceSession().snapshot();
		DxfBatchEstimate estimate = upperBound(records);
		if (estimate.exceedsMemory()) {
			refusedEstimate = estimate;
			refuse(DxfBatchCause.BATCH_MEMORY_LIMIT_EXCEEDED, null);
			return;
		}
		state = State.AWAITING_ACCEPTANCE;
		if (!ui.accept(app, estimate, false)) {
			finish(State.CANCELLED, DxfBatchCause.CANCELLED, "at the acceptance dialog");
			return;
		}
		accepted = estimate;
		acceptedAt = System.nanoTime();
		long generation = GENERATION.incrementAndGet();
		if (!GeoCeDGDxfBatchGuard.open(app, generation)) {
			// another batch opened on this document while the acceptance dialog was shown
			refuse(DxfBatchCause.BATCH_DOCUMENT_CHANGED, "another operation holds the document");
			return;
		}
		token = generation;
		state = State.PROCESSING;
		try {
			startAccepted(records);
		} catch (RuntimeException | Error failure) {
			// once the guard is open every failure reaches a terminal state, so that the
			// guard, the suspended animations and the progress dialog are released (gate
			// review F2: a resource error in the candidate, the digest or the thread start)
			unexpected(failure);
		}
	}

	private void startAccepted(List<DxfSplineReference> records) {
		faults.afterGuardOpened();
		// from the acceptance: animations, playback and timers suspended (section 5.3)
		animationWasRunning = app.getKernel().getAnimationManager().isRunning();
		if (animationWasRunning) {
			app.getKernel().getAnimationManager().stopAnimation();
		}
		try {
			// step 2: the minting authority of reference ids mints the batch's ids
			candidate = app.getDxfReferenceSession().prepareBatchCandidate(records,
					undo().retainedReferenceIds(), app.referenceStorePolicy());
		} catch (DxfReferenceStoreException rejection) {
			storeRejection = rejection;
			finish(State.REFUSED, "STRING_TOO_LONG".equals(rejection.storeCause().name())
					? DxfBatchCause.STRING_TOO_LONG : DxfBatchCause.STORE_BUDGET_EXCEEDED,
					rejection.getMessage());
			return;
		}
		transaction = new GeoCeDGDxfBatchTransaction(app, candidate, faults);
		progress = ui.open(app, this);
		progress.show(State.PROCESSING, 0, records.size());
		long myToken = token;
		Thread worker = new Thread(() -> compute(myToken), "geocedg-dxf-batch-" + myToken);
		worker.setDaemon(true);
		worker.start();
	}

	private GeoCeDGUndoManager undo() {
		return (GeoCeDGUndoManager) app.getKernel().getConstruction().getUndoManager();
	}

	private DxfBatchEstimate upperBound(List<DxfSplineReference> records) {
		int conversions = 0;
		int approximations = 0;
		int kept = 0;
		long objects = 0;
		long fewest = 0;
		for (DxfSplineReference record : records) {
			DxfConversionOffer offer = DxfConversionOffer.of(record);
			if (offer == DxfConversionOffer.CONVERT) {
				conversions++;
				objects += record.data().controlPointCount() + 4L;
				fewest += record.data().controlPointCount() + 4L;
			} else if (offer == DxfConversionOffer.APPROXIMATE && options.approximation()) {
				approximations++;
				objects += options.pointLimit() + 4L;
				// a fit of degree p has at least p + 1 control points (section 15.1)
				fewest += options.degree() + 1L + 4L;
			} else {
				kept++;
			}
		}
		double[] range = GeoCeDGDxfBatchDialogs.toleranceRange(report, options);
		return estimate(new DxfBatchEstimate.Counts(records.size(), report.rejected().size(),
				conversions, approximations, kept, fewest, objects, conversions + approximations,
				documentObjects(), false, range[0], range[1]));
	}

	private DxfBatchEstimate exact(DxfBatchComputation done) {
		int conversions = 0;
		int approximations = 0;
		int kept = 0;
		double low = Double.NaN;
		double high = Double.NaN;
		for (DxfBatchEntity entity : done.entities()) {
			if (entity.isConstructible() && entity.fit() == null) {
				conversions++;
			} else if (entity.isConstructible()) {
				approximations++;
				low = Double.isNaN(low) ? entity.tolerance() : Math.min(low, entity.tolerance());
				high = Double.isNaN(high) ? entity.tolerance() : Math.max(high, entity.tolerance());
			} else {
				kept++;
			}
		}
		return estimate(new DxfBatchEstimate.Counts(done.entities().size(),
				report.rejected().size(), conversions, approximations, kept, done.objectCount(),
				conversions + approximations, documentObjects(), true, low, high));
	}

	private DxfBatchEstimate estimate(DxfBatchEstimate.Counts counts) {
		Runtime runtime = Runtime.getRuntime();
		long available = runtime.maxMemory() - (runtime.totalMemory() - runtime.freeMemory());
		return DxfBatchEstimate.of(counts, faults.availableMemory(available));
	}

	private long documentObjects() {
		return app.getKernel().getConstruction().getGeoSetConstructionOrder().size();
	}

	// ------------------------------------------------ step 3 (worker, pure)

	private void compute(long myToken) {
		Runnable next;
		long start = System.nanoTime();
		try {
			DxfBatchComputation done = DxfBatchComputation.compute(candidate.added(), options,
					cancel::get);
			long took = System.nanoTime() - start;
			timed("computation", start);
			next = () -> computed(done, took);
		} catch (RuntimeException | Error failure) {
			next = () -> unexpected(failure);
		}
		// a failure to post (lack of memory) is retried, as for the recovery verification
		postRetrying(myToken, next);
	}

	private void computed(DxfBatchComputation done, long nanos) {
		computation = done;
		if (accepted.isApproximationTimeUnpredictable()) {
			// the accepted range said the time of the approximations is not included: it is not
			// counted as modelled work when the duration is projected again (DB-32)
			acceptedAt += nanos;
		}
		if (done.isCancelled() || cancel.get()) {
			finish(State.CANCELLED, DxfBatchCause.CANCELLED, "during the computation");
			return;
		}
		if (!reaccept(exact(done))) {
			return;
		}
		state = State.PREPARING;
		long start = System.nanoTime();
		preparation = new GeoCeDGDxfBatchPreparation(app, done.constructible(),
				faults::beforePrepare, faults.preparationHook());
		preparation.open(candidate);
		timed("helper.create", start);
		progress.show(State.PREPARING, 0, preparation.total());
		post(token, this::prepareSlice);
	}

	/** DB-32: a later estimate above the accepted upper bound asks again. */
	private boolean reaccept(DxfBatchEstimate later) {
		if (!later.exceeds(accepted)) {
			return true;
		}
		State previous = state;
		state = State.AWAITING_ACCEPTANCE;
		boolean yes;
		long asking = System.nanoTime();
		try {
			yes = ui.accept(app, later, true);
		} finally {
			state = previous;
			// the time the question was shown is not work of the batch
			acceptedAt += System.nanoTime() - asking;
		}
		if (!yes) {
			if (transaction != null && state == State.CONFIRMING) {
				return false;
			}
			closePreparation();
			finish(State.CANCELLED, DxfBatchCause.CANCELLED, "at the new acceptance");
			return false;
		}
		accepted = later;
		return true;
	}

	// ------------------------------------------------ step 4 (event thread, helper)

	private void prepareSlice() {
		if (cancel.get()) {
			closePreparation();
			finish(State.CANCELLED, DxfBatchCause.CANCELLED, "during the preparation");
			return;
		}
		long start = System.nanoTime();
		boolean done = preparation.slice(sliceNanos);
		timed("preparation.slice", start);
		progress.show(State.PREPARING, preparation.prepared(), preparation.total());
		post(token, done ? this::validate : this::prepareSlice);
	}

	private void closePreparation() {
		if (preparation != null) {
			preparation.close();
		}
	}

	// ------------------------------------------------ step 5 and the recovery archive

	private void validate() {
		long start = System.nanoTime();
		closePreparation();
		timed("helper.release", start);
		if (cancel.get()) {
			finish(State.CANCELLED, DxfBatchCause.CANCELLED, "after the preparation");
			return;
		}
		List<DxfBatchEntity> constructible = computation.constructible();
		faults.beforeValidation(constructible);
		for (DxfBatchEntity entity : constructible) {
			if (entity.definitionDigest() == null || entity.block() == null
					|| entity.block().isEmpty()
					|| entity.objectCount() != entity.data().controlPointCount() + 4) {
				finish(State.REFUSED, DxfBatchCause.BATCH_VALIDATION_FAILED,
						"entity " + entity.ordinal());
				return;
			}
			if (BSplineExactConversion.countNegativeZeros(entity.data()) != 0) {
				finish(State.REFUSED, DxfBatchCause.BATCH_VALIDATION_FAILED,
						"negative zero in entity " + entity.ordinal());
				return;
			}
		}
		DxfBatchEstimate refined = exact(computation);
		if (refined.exceedsMemory()) {
			refusedEstimate = refined;
			finish(State.REFUSED, DxfBatchCause.BATCH_MEMORY_LIMIT_EXCEEDED, null);
			return;
		}
		if (!reaccept(refined)) {
			return;
		}
		transaction.setEntities(constructible);
		progress.show(State.PROCESSING, 0, 0);
		post(token, this::captureRecovery);
	}

	/**
	 * Section 12.4 (O1-B, author decision of 2026-11-30): the recovery archive is written in
	 * this event and verified by the native preflight of a separate JVM, on a worker thread;
	 * the dialog shows the preparation of the recovery copy with Cancel available and the
	 * interface stays responsive. Any outcome but an accepted archive refuses the batch before
	 * any mutation; a Cancel ends the separate JVM and the batch.
	 */
	private void captureRecovery() {
		if (cancel.get()) {
			finish(State.CANCELLED, DxfBatchCause.CANCELLED, "before the recovery archive");
			return;
		}
		long start = System.nanoTime();
		GeoCeDGDxfBatchTransaction.RecoveryArchive archive;
		try {
			// unique across processes: the private directory is the binding, the id its label
			archive = transaction.writeRecovery("dxf-batch-" + token + "-" + UUID.randomUUID());
		} catch (GeoCeDGDxfBatchTransaction.BatchFailure failure) {
			finish(State.REFUSED, failure.cause(), failure.getMessage());
			return;
		} finally {
			timed("recovery.write", start);
		}
		progress.show(State.PROCESSING, 0, 0);
		long myToken = token;
		long verification = System.nanoTime();
		Thread worker = new Thread(() -> {
			Runnable next;
			try {
				GeoCeDGRecoveryVerifier.Outcome outcome = transaction.verifyRecovery(archive,
						cancel::get);
				// the digest of the bytes is checked again off the event thread (only an
				// accepted archive needs it: a Cancel is not delayed by it)
				String digest = outcome.valid() ? GeoCeDGExpertWorker.sha256(archive.bytes())
						: "";
				next = () -> recoveryVerified(archive, outcome, digest, verification);
			} catch (RuntimeException failure) {
				// every verification failure is an outcome: anything else failed the launch
				GeoCeDGRecoveryVerifier.Outcome launch = GeoCeDGRecoveryVerifier.Outcome.of(
						GeoCeDGRecoveryVerifier.Kind.LAUNCH_FAILED, String.valueOf(failure),
						-1, 0);
				next = () -> recoveryVerified(archive, launch, "", verification);
			} catch (Error failure) {
				// an error of this process (a resource error is BATCH_RESOURCE_EXHAUSTED):
				// refused before any mutation
				next = () -> unexpected(failure);
			}
			deliver(myToken, next);
		}, "dxf-batch-recovery-verification");
		worker.setDaemon(true);
		verificationWorker = worker;
		worker.start();
	}

	/**
	 * Posts the result of a worker thread; a failure to post (lack of memory) is retried, so
	 * that the batch still reaches its terminal state and releases the guard.
	 */
	private void deliver(long myToken, Runnable body) {
		if (postRetrying(myToken, body)) {
			recoveryPosted.set(true);
		}
	}

	/**
	 * Posts the result of a worker thread, retrying a failure to post (lack of memory).
	 *
	 * @return whether the result was posted
	 */
	private boolean postRetrying(long myToken, Runnable body) {
		for (int attempt = 1; attempt <= DELIVERY_ATTEMPTS; attempt++) {
			try {
				post(myToken, body);
				return true;
			} catch (RuntimeException | Error failure) {
				Log.error("DXF batch: a worker result was not posted: " + failure);
			}
			try {
				Thread.sleep(200);
			} catch (InterruptedException interrupted) {
				Thread.currentThread().interrupt();
				return false;
			}
		}
		return false;
	}

	private void recoveryVerified(GeoCeDGDxfBatchTransaction.RecoveryArchive archive,
			GeoCeDGRecoveryVerifier.Outcome outcome, String bytesDigest,
			long verificationStart) {
		if (recoveryHandled) {
			// a result posted twice (a retried post that had been queued) is handled once
			log.add("repeated recovery verification result discarded");
			return;
		}
		recoveryHandled = true;
		timed("recovery.verify", verificationStart);
		recoveryOutcome = outcome;
		log.add("recovery verification " + outcome.kind() + " wall " + outcome.wallMillis()
				+ " ms, startup " + outcome.startupMillis() + " ms, verify "
				+ outcome.verifyMillis() + " ms, heap peak " + outcome.heapPeakBytes()
				+ " B, cancel " + outcome.cancelMillis() + " ms, exit " + outcome.exitCode());
		if (outcome.kind() == GeoCeDGRecoveryVerifier.Kind.CANCELLED || cancel.get()) {
			finish(State.CANCELLED, DxfBatchCause.CANCELLED, "during the recovery verification");
			return;
		}
		try {
			transaction.acceptRecovery(archive, outcome, bytesDigest);
		} catch (GeoCeDGDxfBatchTransaction.BatchFailure failure) {
			finish(State.REFUSED, failure.cause(), failure.getMessage());
			return;
		}
		post(token, this::begin);
	}

	/** @return the outcome of the recovery verification, or null (tests, report) */
	@CheckForNull GeoCeDGRecoveryVerifier.Outcome recoveryOutcome() {
		return recoveryOutcome;
	}

	// ------------------------------------------------ E_begin and the confirmation

	private void begin() {
		if (cancel.get()) {
			releaseRecovery();
			finish(State.CANCELLED, DxfBatchCause.CANCELLED, "before the confirmation");
			return;
		}
		boolean unitUnchanged = Objects.equals(unit, GeoCeDGDxfReferenceImport.documentUnit(app))
				&& locusAllowed == RuntimeFeatureService.mayCreateLocusV2(
						app.getKernel().getConstruction());
		GeoCeDGDxfBatchTransaction.Barrier barrier;
		long start = System.nanoTime();
		try {
			barrier = transaction.begin(unitUnchanged);
		} catch (GeoCeDGDxfBatchTransaction.BatchFailure failure) {
			releaseRecovery();
			finish(State.REFUSED, failure.cause(), failure.getMessage());
			return;
		} finally {
			timed("E_begin", start);
		}
		if (barrier == GeoCeDGDxfBatchTransaction.Barrier.STORE_PENDING) {
			if (!storeDeferred) {
				// DB-29: one deferral after a bounded wait, then refusal before any mutation
				storeDeferred = true;
				long myToken = token;
				Timer timer = new Timer(STORE_DEFERRAL_MS, event -> post(myToken, this::begin));
				timer.setRepeats(false);
				timer.start();
				return;
			}
			releaseRecovery();
			finish(State.REFUSED, DxfBatchCause.BATCH_STORE_PENDING, null);
			return;
		}
		state = State.CONFIRMING;
		confirmationStart = System.nanoTime();
		progress.show(State.CONFIRMING, 0, transaction.total());
		post(token, this::confirmSlice);
	}

	private void releaseRecovery() {
		try {
			transaction.rollback();
		} catch (GeoCeDGDxfBatchTransaction.BatchFailure impossible) {
			Log.debug(impossible);
		}
	}

	private void confirmSlice() {
		if (cancel.get()) {
			restore(DxfBatchCause.CANCELLED, "during the confirmation");
			return;
		}
		boolean done;
		long start = System.nanoTime();
		try {
			done = transaction.slice(sliceNanos);
		} catch (GeoCeDGDxfBatchTransaction.BatchFailure failure) {
			restore(failure.cause(), failure.getMessage());
			return;
		} finally {
			timed("confirmation.slice", start);
		}
		confirmationSlices++;
		if (confirmationSlices >= WARM_UP_SLICES) {
			rateWindow.addLast(new long[] {System.nanoTime(), transaction.createdObjects()});
			if (rateWindow.size() > RATE_WINDOW_SLICES + 1) {
				rateWindow.removeFirst();
			}
		}
		int created = transaction.created();
		if (created > 0) {
			// section 5.3 CONFIRMING: the remaining-time estimate, from the measured slices
			progress.remaining(remainingConfirmation());
		}
		progress.show(State.CONFIRMING, created, transaction.total());
		if (!done && rateWindow.size() > RATE_WINDOW_SLICES && !remainingTimeAccepted()) {
			restore(DxfBatchCause.CANCELLED, "at the new acceptance during the confirmation");
			return;
		}
		if (done && cancel.get()) {
			// defensive: a Cancel registered while the last slice ran (only the controller's own
			// hooks can do that; a user's click or dismissal is a separate event processed after
			// the slice, in FINALIZING, and answered 'use Undo'): never shown as finalizing
			restore(DxfBatchCause.CANCELLED, "during the last slice");
			return;
		}
		if (done) {
			state = State.FINALIZING;
			// the final phase counts the created objects of the divided refresh (decision S6)
			progress.show(State.FINALIZING, 0, transaction.createdObjects());
			post(token, this::finalPhase);
		} else {
			post(token, this::confirmSlice);
		}
	}

	/**
	 * The remaining duration of the confirmation, seconds: the model's shape scaled by the rate
	 * measured over the latest slices after the warm-up; before that rate exists, proportional
	 * to the entities created so far.
	 */
	private double remainingConfirmation() {
		int created = transaction.created();
		if (rateWindow.size() > RATE_WINDOW_SLICES) {
			long[] first = rateWindow.getFirst();
			long[] last = rateWindow.getLast();
			long objects = last[1] - first[1];
			if (objects > 0) {
				return DxfBatchEstimate.remainingConfirmationSeconds(last[1],
						transaction.totalObjects(), transaction.total(),
						accepted.counts().documentObjectCount(),
						(last[0] - first[0]) / 1e6 / objects, (first[1] + last[1]) / 2.0);
			}
		}
		double elapsed = (System.nanoTime() - confirmationStart) / 1e9;
		return created == 0 ? 0 : elapsed * (transaction.total() - created) / created;
	}

	/**
	 * DB-32 during the confirmation: the projected duration of the batch (the time worked
	 * since the acceptance, the remaining confirmation and the modelled final phase) against
	 * the upper bound of the accepted range, from the first slice whose rate is measured.
	 */
	private boolean remainingTimeAccepted() {
		long now = System.nanoTime();
		double projected = (now - acceptedAt) / 1e9 + remainingConfirmation()
				+ accepted.afterConfirmationSeconds();
		if (projected <= accepted.highSeconds()) {
			return true;
		}
		state = State.AWAITING_ACCEPTANCE;
		DxfBatchEstimate later = accepted.withAcceptedProjection(projected);
		boolean yes;
		long asking = System.nanoTime();
		try {
			yes = ui.accept(app, later, true);
		} finally {
			state = State.CONFIRMING;
			// the time the question was shown is not work of the batch
			long shown = System.nanoTime() - asking;
			acceptedAt += shown;
			confirmationStart += shown;
			for (long[] end : rateWindow) {
				end[0] += shown;
			}
		}
		if (yes) {
			accepted = later;
		}
		log.add("remaining-time estimate " + projected + " s asked again: " + yes);
		return yes;
	}

	private void finalPhase() {
		if (cancel.get()) {
			// defensive: a Cancel registered before the final phase event (see confirmSlice);
			// a user's request in FINALIZING is answered 'use Undo' and sets nothing
			restore(DxfBatchCause.CANCELLED, "before the final phase");
			return;
		}
		GeoCeDGDxfBatchCompanion companion = new GeoCeDGDxfBatchCompanion(
				app.getDxfReferenceSession(), app::referenceStorePolicy,
				// a refused Redo is reported after the Undo manager's monitor is released: a
				// modal notice shown under it would block every store (gate review F8)
				refusal -> SwingUtilities.invokeLater(() -> ui.notice(app,
						app.layerText("DxfBatch.Redo." + refusal))),
				candidate.added());
		long start = System.nanoTime();
		try {
			transaction.finish(companion);
		} catch (GeoCeDGDxfBatchTransaction.BatchFailure failure) {
			timed("E_final", start);
			restore(failure.cause(), failure.getMessage());
			return;
		}
		timed("E_final", start);
		// the refresh after the critical section is its own bounded event (section 12.9)
		post(token, this::refreshAfterLinearization);
	}

	/**
	 * Section 12.5 step 3: the refresh after the critical section, divided into bounded slices
	 * by decision S6 (each measured, BT-59); success is declared after the last one (section
	 * 5). The slice budget is half the confirmation budget, so that a slice with its last
	 * group stays within the section 12.9 criterion.
	 */
	private void refreshAfterLinearization() {
		long start = System.nanoTime();
		boolean done;
		try {
			done = transaction.refreshSlice(sliceNanos / 2);
		} finally {
			timed("refresh.slice", start);
		}
		progress.show(State.FINALIZING, transaction.refreshedObjects(),
				transaction.createdObjects());
		if (done) {
			RuntimeException refresh = transaction.attachRefreshFailure();
			if (refresh == null) {
				finish(State.COMPLETED, null, null);
			} else {
				// BT-50 c: the batch stays confirmed and the refresh failure is reported
				finish(State.COMPLETED, DxfBatchCause.BATCH_INTERNAL_ERROR,
						"refresh of the Undo actions after the linearization point: " + refresh);
			}
		} else {
			post(token, this::refreshAfterLinearization);
		}
	}

	private void restore(DxfBatchCause why, @CheckForNull String text) {
		state = State.RESTORING;
		// once RESTORING is set the certified restoration always runs (review of the gate,
		// R1): a failure of the presentation does not stop it, and when its event cannot be
		// posted it runs at once
		try {
			// repainted before the restoration starts
			progress.show(State.RESTORING, 0, 0);
		} catch (RuntimeException | Error display) {
			Log.error("DXF batch: the restoring state was not shown: " + display);
		}
		Runnable restoration = () -> runRestoration(why, text);
		try {
			post(token, restoration);
		} catch (RuntimeException | Error notPosted) {
			Log.error("DXF batch: the restoration runs at once: " + notPosted);
			restoration.run();
		}
	}

	private void runRestoration(DxfBatchCause why, @CheckForNull String text) {
		long start = System.nanoTime();
		try {
			transaction.rollback();
			timed("E_rollback", start);
			finish(why == DxfBatchCause.CANCELLED ? State.CANCELLED : State.ROLLED_BACK, why, text);
		} catch (GeoCeDGDxfBatchTransaction.BatchFailure failure) {
			timed("E_rollback", start);
			finish(State.ROLLED_BACK, DxfBatchCause.BATCH_RESTORATION_FAILED, failure.getMessage());
		}
	}

	// ------------------------------------------------ cancellation, token, terminal

	/** The Cancel button, a dismissal of the dialog or Escape: an event-thread request. */
	void requestCancel() {
		if (state == State.FINALIZING || state.isTerminal()) {
			ui.notice(app, app.layerText(state == State.FINALIZING ? "DxfBatch.Finalizing.UseUndo"
					: "DxfBatch.Finished.UseUndo"));
			return;
		}
		if (state == State.RESTORING) {
			return;
		}
		cancel.set(true);
		log.add("cancel requested in " + state);
		if (verificationWorker != null && !recoveryHandled) {
			endIfVerificationLost(true);
		}
	}

	/**
	 * O1-B: after a Cancel during the recovery verification, if the verification thread ended
	 * without posting its result (lack of memory), nothing else would read the Cancel: the
	 * batch ends as cancelled. Nothing was mutated. While the thread lives, this is checked
	 * again until a result is handled or the thread is gone.
	 */
	private void endIfVerificationLost(boolean first) {
		if (recoveryHandled || state.isTerminal()) {
			return;
		}
		Thread worker = verificationWorker;
		if (!worker.isAlive() && !recoveryPosted.get()) {
			finish(State.CANCELLED, DxfBatchCause.CANCELLED,
					"the recovery verification ended without a result");
		} else if (worker.isAlive() || first) {
			Timer again = new Timer(250, event -> endIfVerificationLost(false));
			again.setRepeats(false);
			again.start();
		}
	}

	private void post(long myToken, Runnable body) {
		SwingUtilities.invokeLater(() -> {
			// the per-document generation (section 5.3): an event of a batch that is no
			// longer the document's open batch is discarded
			if (myToken != token || !GeoCeDGDxfBatchGuard.isCurrent(app, myToken)) {
				log.add("stale event discarded " + myToken + "/" + token);
				return;
			}
			if (state.isTerminal()) {
				log.add("event after the terminal state discarded");
				return;
			}
			try {
				body.run();
			} catch (RuntimeException | Error failure) {
				unexpected(failure);
			}
		});
	}

	private void unexpected(Throwable failure) {
		Log.error("DXF batch: unexpected failure " + failure);
		DxfBatchCause why = failure instanceof VirtualMachineError
				? DxfBatchCause.BATCH_RESOURCE_EXHAUSTED : DxfBatchCause.BATCH_INTERNAL_ERROR;
		if (transaction != null && transaction.isLinearized()) {
			// after the linearization point nothing fails the transaction: never a rollback;
			// the batch is confirmed and Undo reverts it; the failure is reported with its
			// cause, never hidden (section 12.5 step 3, BT-50 c). What the refresh slices did
			// not do is attempted once, undivided (decision S6). Whatever else fails here,
			// even a resource error, the terminal state is always reached, so that the guard
			// and the progress dialog are released.
			try {
				transaction.completeAfterLinearization();
				if (!transaction.isRefreshed()) {
					transaction.refreshRemainder();
				}
			} catch (RuntimeException | Error secondary) {
				Log.error("DXF batch: after the linearization point: " + secondary);
			} finally {
				finish(State.COMPLETED, why, "after the linearization point: " + failure);
			}
			return;
		}
		if (state == State.RESTORING) {
			if (transaction != null && transaction.isBegun()
					&& !transaction.isRollbackEntered()) {
				// RESTORING was set but its restoration never started: it runs now, so that
				// the end is always the certified restoration or the last resort (R1)
				runRestoration(why, String.valueOf(failure));
				return;
			}
			// a failure of the restoration itself (an error that escaped its last resort): the
			// document is never declared unchanged and the recovery archive is kept (section
			// 12.8; second review of the gate, N2)
			finish(State.ROLLED_BACK, DxfBatchCause.BATCH_RESTORATION_FAILED,
					"restoration: " + failure);
			return;
		}
		if (transaction != null && transaction.isBegun()) {
			// the history is detached: whatever the interface state, only the certified
			// restoration may end the batch (gate review F6)
			restore(why, String.valueOf(failure));
			return;
		}
		try {
			closePreparation();
			if (transaction != null) {
				releaseRecovery();
			}
		} catch (RuntimeException | Error secondary) {
			Log.error("DXF batch: while refusing: " + secondary);
		} finally {
			// nothing was mutated: refused, and the guard is always released
			finish(State.REFUSED, why, String.valueOf(failure));
		}
	}

	private void refuse(DxfBatchCause why, @CheckForNull String text) {
		finish(State.REFUSED, why, text);
	}

	private void finish(State end, @CheckForNull DxfBatchCause why, @CheckForNull String text) {
		state = end;
		cause = why;
		detail = text;
		closePreparation();
		if (animationWasRunning) {
			animationWasRunning = false;
			app.getKernel().getAnimationManager().startAnimation();
		}
		GeoCeDGDxfBatchGuard.close(app, token);
		if (progress != null) {
			progress.close();
		}
		log.add("terminal " + end + " " + why + " after "
				+ (System.nanoTime() - started) / 1_000_000 + " ms");
		try {
			// section 14: one summary line goes to the A-DXF1 session report (memory only)
			app.getDxfConversion().getReport()
					.addSummary(GeoCeDGDxfBatchDialogs.sessionLine(app, this));
		} catch (RuntimeException failure) {
			// the report is informative: a failure here never changes the terminal state
			log.add("session report line not recorded: " + failure);
		}
		terminal.countDown();
		ui.result(app, this);
	}

	/** @return a fresh token value (tests: a stale transaction) */
	static long currentGeneration() {
		return GENERATION.get();
	}
}
