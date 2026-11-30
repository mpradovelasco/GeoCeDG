/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf.approximation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.annotation.CheckForNull;

import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshotProvider;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.kernel.algos.AlgoBSpline;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.Operation;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance.SourceNature;
import org.geocedg.common.kernel.bspline.BSplineDefinition2D;
import org.geocedg.common.kernel.bspline.BSplinePersistenceSelfCheck;
import org.geocedg.common.kernel.bspline.BSplineProvenanceFactory;
import org.geocedg.common.kernel.bspline.BSplineReferenceProvenance;
import org.geocedg.common.main.feature.RuntimeFeatureService;
import org.geocedg.common.math.bspline.BSplineData;
import org.geocedg.common.math.bspline.BSplineExactConversion;
import org.geocedg.common.math.bspline.BSplineFitMonitor;
import org.geocedg.common.math.bspline.BSplineFitResult;
import org.geocedg.common.math.bspline.BSplineParamLsq;
import org.geocedg.common.math.bspline.BSplineParamLsqConstants;
import org.geogebra.common.kernel.Construction;
import org.geogebra.common.kernel.Kernel;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.geos.GeoPoint;
import org.geogebra.common.kernel.kernelND.GeoElementND;
import org.geogebra.common.main.App;
import org.geogebra.common.main.error.ErrorHelper;
import org.geogebra.common.util.debug.Log;

/**
 * Creation service of {@code dxf-spline-approximation/v1} (sections 3, 4, 5, 9, 12 and 13), an
 * adapter outside the geometric kernel: it reads one reference of the document store by its
 * identifier (decision AX-D1), converts it exactly or approximates it with the pure library,
 * and creates a new, independent {@code BSpline} construction through the exact creation
 * route R2 characterized by MAINT-A-DXF1-S0 (free points set by value, one knot list written
 * with shortest decimals, an integer degree literal, {@code -0.0} replaced by {@code +0.0}
 * before creation), attaches the provenance block with the family factory and runs the
 * persistence self-check before storing one Undo step.
 *
 * <p><b>Atomicity.</b> On any failure nothing remains: the created objects are removed, the
 * construction XML is checked against its state before the operation (and restored from it if
 * a removal left a trace), the saved state of the document is restored, no Undo step is
 * stored, the reference and the store are unchanged, and nothing is persisted; the typed
 * cause is returned and added to the in-memory session report.</p>
 *
 * <p><b>Threads.</b> {@link #compute} is pure and may run on any thread with cancellation and
 * the work limit; every method that touches the construction must run where the construction
 * is mutated (the event thread in Desktop).</p>
 *
 * <p>The service never writes to the store and never makes the new construction depend on
 * the reference: the reference stays an independent external datum.</p>
 */
public final class DxfReferenceConversionService {

	/** Test seam for failure injection at creation (AP-8); production uses {@link #NONE}. */
	public interface CreationHook {
		/** No injection. */
		CreationHook NONE = new CreationHook() {
		};

		/**
		 * Called after the objects are created and before the block is attached.
		 *
		 * @param created objects of the creation step
		 */
		default void afterObjectsCreated(List<GeoElement> created) {
			// no injection
		}

		/** @return whether the self-check must be reported as failed */
		default boolean forceSelfCheckFailure() {
			return false;
		}
	}

	/** A reference ready for the pure computation, or the typed failure of its lookup. */
	public static final class Prepared {
		private final DxfStoredReference stored;
		private final DxfConversionResult failure;

		private Prepared(DxfStoredReference stored, DxfConversionResult failure) {
			this.stored = stored;
			this.failure = failure;
		}

		/** @return the stored reference, or null when the lookup failed */
		public @CheckForNull DxfStoredReference getStored() {
			return stored;
		}

		/** @return the typed failure of the lookup, or null */
		public @CheckForNull DxfConversionResult getFailure() {
			return failure;
		}
	}

	private final Kernel kernel;
	private final DxfReferenceStoreSnapshotProvider store;
	private final DxfConversionSessionReport report;
	private final CreationHook hook;

	/**
	 * @param kernel kernel of the document
	 * @param store document store, or null when the document has none
	 * @param report session report of the document
	 * @param hook creation hook ({@link CreationHook#NONE} in production)
	 */
	public DxfReferenceConversionService(Kernel kernel,
			@CheckForNull DxfReferenceStoreSnapshotProvider store,
			DxfConversionSessionReport report, CreationHook hook) {
		this.kernel = Objects.requireNonNull(kernel, "kernel");
		this.store = store;
		this.report = Objects.requireNonNull(report, "report");
		this.hook = Objects.requireNonNull(hook, "hook");
	}

	/**
	 * Exact conversion {@code exact-conversion/v1} of a stored reference, created at once.
	 *
	 * @param id reference identifier
	 * @return the created curve or the typed cause
	 */
	public DxfConversionResult convert(DxfReferenceId id) {
		Prepared prepared = prepare(id, Operation.EXACT_CONVERSION);
		if (prepared.failure != null) {
			return record(prepared.failure);
		}
		BSplineExactConversion conversion = BSplineExactConversion.convert(
				prepared.stored.reference().data());
		if (!conversion.isConverted()) {
			return record(DxfConversionResult.failure(id.hex(), Operation.EXACT_CONVERSION,
					DxfConversionCause.NOT_OFFERED, null, conversion.status().name()));
		}
		return record(create(prepared.stored, Operation.EXACT_CONVERSION, conversion.data(),
				null, conversion.negativeZerosReplaced()));
	}

	/**
	 * First step of an approximation: looks the reference up and checks the offer.
	 *
	 * @param id reference identifier
	 * @return the reference to compute, or the typed failure (also recorded)
	 */
	public Prepared prepareApproximation(DxfReferenceId id) {
		Prepared prepared = prepare(id, Operation.APPROXIMATION);
		if (prepared.failure != null) {
			record(prepared.failure);
		}
		return prepared;
	}

	/**
	 * Pure step of an approximation with the fixed constants
	 * ({@link BSplineParamLsqConstants#V1}); any thread.
	 *
	 * @param reference the reference read by {@link #prepareApproximation}
	 * @param degree degree {@code q}
	 * @param tolerance tolerance {@code epsilon}
	 * @param pointLimit point limit {@code N_A}
	 * @param monitor cancellation and progress
	 * @return the result of the method
	 */
	public static BSplineFitResult compute(DxfSplineReference reference, int degree,
			double tolerance, int pointLimit, BSplineFitMonitor monitor) {
		return BSplineParamLsq.approximate(reference.data(), degree, tolerance, pointLimit,
				BSplineParamLsqConstants.V1, monitor);
	}

	/**
	 * Last step of an approximation: creates the construction from a successful result, or
	 * records the typed cause of a failed one. The reference is looked up again, so a
	 * reference removed meanwhile gives {@link DxfConversionCause#REFERENCE_UNAVAILABLE}.
	 *
	 * @param id reference identifier
	 * @param fit result of {@link #compute} on the data of that reference
	 * @return the created curve or the typed cause
	 */
	public DxfConversionResult completeApproximation(DxfReferenceId id, BSplineFitResult fit) {
		Prepared prepared = prepare(id, Operation.APPROXIMATION);
		if (prepared.failure != null) {
			return record(prepared.failure);
		}
		if (!fit.isSuccess()) {
			return record(DxfConversionResult.failure(id.hex(), Operation.APPROXIMATION,
					DxfConversionCause.of(fit.outcome()), fit, null));
		}
		BSplineData data = BSplineExactConversion.withoutNegativeZeros(fit.approximation());
		return record(create(prepared.stored, Operation.APPROXIMATION, data, fit,
				BSplineExactConversion.countNegativeZeros(fit.approximation())));
	}

	/**
	 * The three steps on the calling thread (tests and batch use).
	 *
	 * @param id reference identifier
	 * @param degree degree {@code q}
	 * @param tolerance tolerance {@code epsilon}
	 * @param pointLimit point limit {@code N_A}
	 * @param monitor cancellation and progress
	 * @return the created curve or the typed cause
	 */
	public DxfConversionResult approximate(DxfReferenceId id, int degree, double tolerance,
			int pointLimit, BSplineFitMonitor monitor) {
		Prepared prepared = prepareApproximation(id);
		if (prepared.failure != null) {
			return prepared.failure;
		}
		return completeApproximation(id, compute(prepared.stored.reference(), degree,
				tolerance, pointLimit, monitor));
	}

	/** @return the session report of the document */
	public DxfConversionSessionReport getReport() {
		return report;
	}

	/**
	 * Result of the additive batch-creation mode ({@code cedg-dxf-batch-import/v1} section 12.5,
	 * amendment B-AX-1): the route R2 objects with their block, created and self-checked in the
	 * construction of this service's kernel, without the per-entity XML capture, Undo store or
	 * live rollback of the manual operation. On failure the created objects are reported so that
	 * the caller (the batch transaction) removes them or rolls the whole batch back.
	 */
	public static final class BatchCreation {
		private final DxfConversionCause cause;
		private final String detail;
		private final List<GeoElement> created;
		private final AlgoBSpline algorithm;
		private final String digest;
		private final List<Map.Entry<String, String>> block;

		private BatchCreation(@CheckForNull DxfConversionCause cause, @CheckForNull String detail,
				List<GeoElement> created, @CheckForNull AlgoBSpline algorithm,
				@CheckForNull String digest, @CheckForNull List<Map.Entry<String, String>> block) {
			this.cause = cause;
			this.detail = detail;
			this.created = Collections.unmodifiableList(new ArrayList<>(created));
			this.algorithm = algorithm;
			this.digest = digest;
			this.block = block == null ? null : List.copyOf(block);
		}

		/** @return whether the construction was created, verified and self-checked */
		public boolean isSuccess() {
			return cause == null;
		}

		/** @return the typed cause of a failure, or null */
		public @CheckForNull DxfConversionCause getCause() {
			return cause;
		}

		/** @return a diagnostic detail, or null */
		public @CheckForNull String getDetail() {
			return detail;
		}

		/** @return every object created, in creation order (also on failure) */
		public List<GeoElement> getCreated() {
			return created;
		}

		/** @return the curve, or null on failure */
		public @CheckForNull GeoElement getCurve() {
			return algorithm == null ? null : algorithm.getOutput(0);
		}

		/** @return the definition digest, or null on failure */
		public @CheckForNull String getDefinitionDigest() {
			return digest;
		}

		/** @return the attached provenance block, or null on failure */
		public @CheckForNull List<Map.Entry<String, String>> getBlock() {
			return block;
		}
	}

	/**
	 * Additive batch-creation mode (amendment B-AX-1): route R2, the provenance block and the
	 * persistence self-check of section 12.3, in the construction of this service's kernel and
	 * on its event thread. No construction XML is captured, no Undo step is stored and nothing
	 * is rolled back here; nothing is recorded in the session report. The manual operations
	 * above are unchanged.
	 *
	 * @param stored the reference (its id, record and provenance)
	 * @param data exact data to create (conversion, or fit result without {@code -0.0})
	 * @param fit the fit of an approximation, or null for an exact conversion
	 * @return the creation, successful or with its typed cause and created objects
	 */
	public BatchCreation createForBatch(DxfStoredReference stored, BSplineData data,
			@CheckForNull BSplineFitResult fit) {
		Objects.requireNonNull(stored, "stored");
		Objects.requireNonNull(data, "data");
		Operation operation = fit == null ? Operation.EXACT_CONVERSION : Operation.APPROXIMATION;
		Construction construction = kernel.getConstruction();
		List<GeoElement> created = new ArrayList<>();
		try {
			AlgoBSpline algorithm = buildRouteR2(construction, data, created);
			hook.afterObjectsCreated(Collections.unmodifiableList(created));
			BSplineDefinition2D definition = algorithm.getCapturedDefinition();
			if (definition == null || !definition.isValid()) {
				return new BatchCreation(DxfConversionCause.CONSTRUCTION_REJECTED,
						"undefined revision", created, null, null, null);
			}
			String difference = differs(data, definition.getData());
			if (difference != null) {
				return new BatchCreation(DxfConversionCause.CONSTRUCTION_REJECTED, difference,
						created, null, null, null);
			}
			String digest = definition.getDefinitionDigestHex();
			BSplineReferenceProvenance provenance = provenance(stored);
			List<Map.Entry<String, String>> block = operation == Operation.EXACT_CONVERSION
					? BSplineProvenanceFactory.exactConversion(provenance, digest)
					: BSplineProvenanceFactory.approximation(provenance, digest, fit,
							BSplineParamLsqConstants.V1);
			BSplineProvenanceFactory.attach(algorithm, block);
			BSplinePersistenceSelfCheck.Report check = BSplinePersistenceSelfCheck.check(
					algorithm, created, data, block);
			if (!check.isExact() || hook.forceSelfCheckFailure()) {
				return new BatchCreation(DxfConversionCause.PERSISTENCE_NOT_EXACT,
						check.isExact() ? "self-check failure injected" : check.getDifference(),
						created, null, null, null);
			}
			return new BatchCreation(null, null, created, algorithm, digest, block);
		} catch (RuntimeException failure) {
			Log.debug("DXF batch creation failed: " + failure);
			return new BatchCreation(DxfConversionCause.CONSTRUCTION_REJECTED,
					String.valueOf(failure), created, null, null, null);
		}
	}

	/**
	 * Removes the objects of one failed batch creation from this service's construction, in
	 * reverse creation order (atomicity of one prepared entity in the auxiliary host).
	 *
	 * @param creation a creation of {@link #createForBatch}
	 */
	public void removeBatchObjects(BatchCreation creation) {
		Construction construction = kernel.getConstruction();
		List<GeoElement> created = creation.getCreated();
		for (int i = created.size() - 1; i >= 0; i--) {
			GeoElement geo = created.get(i);
			if (geo.isLabelSet() && geo.getConstruction() == construction) {
				geo.remove();
			}
		}
	}

	private DxfConversionResult record(DxfConversionResult result) {
		report.add(result);
		return result;
	}

	private Prepared prepare(DxfReferenceId id, Operation operation) {
		Objects.requireNonNull(id, "id");
		if (store == null) {
			return new Prepared(null, DxfConversionResult.failure(id.hex(), operation,
					DxfConversionCause.STORE_UNAVAILABLE, null, null));
		}
		DxfStoredReference stored = store.find(id);
		if (stored == null) {
			return new Prepared(null, DxfConversionResult.failure(id.hex(), operation,
					DxfConversionCause.REFERENCE_UNAVAILABLE, null, null));
		}
		DxfConversionOffer offer = DxfConversionOffer.of(stored.reference());
		DxfConversionOffer required = operation == Operation.EXACT_CONVERSION
				? DxfConversionOffer.CONVERT : DxfConversionOffer.APPROXIMATE;
		if (offer != required
				|| !RuntimeFeatureService.mayCreateLocusV2(kernel.getConstruction())) {
			return new Prepared(null, DxfConversionResult.failure(id.hex(), operation,
					DxfConversionCause.NOT_OFFERED, null, offer.name()));
		}
		return new Prepared(stored, null);
	}

	/** Route R2, block, self-check and one Undo step; everything or nothing. */
	private DxfConversionResult create(DxfStoredReference stored, Operation operation,
			BSplineData data, @CheckForNull BSplineFitResult fit, int negativeZeros) {
		String id = stored.id().hex();
		Construction construction = kernel.getConstruction();
		App app = kernel.getApplication();
		String before = construction.getCurrentUndoXML(false).toString();
		boolean saved = app.isSaved();
		List<GeoElement> created = new ArrayList<>();
		try {
			AlgoBSpline algorithm = buildRouteR2(construction, data, created);
			hook.afterObjectsCreated(Collections.unmodifiableList(created));
			BSplineDefinition2D definition = algorithm.getCapturedDefinition();
			if (definition == null || !definition.isValid()) {
				return rollback(construction, app, before, saved, created, id, operation,
						DxfConversionCause.CONSTRUCTION_REJECTED, fit, "undefined revision");
			}
			String difference = differs(data, definition.getData());
			if (difference != null) {
				return rollback(construction, app, before, saved, created, id, operation,
						DxfConversionCause.CONSTRUCTION_REJECTED, fit, difference);
			}
			BSplineReferenceProvenance provenance = provenance(stored);
			String digest = definition.getDefinitionDigestHex();
			List<Map.Entry<String, String>> block = operation == Operation.EXACT_CONVERSION
					? BSplineProvenanceFactory.exactConversion(provenance, digest)
					: BSplineProvenanceFactory.approximation(provenance, digest, fit,
							BSplineParamLsqConstants.V1);
			BSplineProvenanceFactory.attach(algorithm, block);
			BSplinePersistenceSelfCheck.Report check = BSplinePersistenceSelfCheck.check(
					algorithm, created, data, block);
			if (!check.isExact() || hook.forceSelfCheckFailure()) {
				return rollback(construction, app, before, saved, created, id, operation,
						DxfConversionCause.PERSISTENCE_NOT_EXACT, fit, check.isExact()
								? "self-check failure injected" : check.getDifference());
			}
			kernel.storeUndoInfo();
			return DxfConversionResult.success(id, operation,
					algorithm.getOutput(0).getLabelSimple(), fit, negativeZeros);
		} catch (RuntimeException failure) {
			Log.debug("DXF conversion: creation failed, rolled back: " + failure);
			return rollback(construction, app, before, saved, created, id, operation,
					DxfConversionCause.CONSTRUCTION_REJECTED, fit, String.valueOf(failure));
		}
	}

	/**
	 * Route R2 of MAINT-A-DXF1-S0: free points set by value with labels, one independent knot
	 * list whose text is the shortest round-trip decimal of each knot, and the command with an
	 * integer degree literal. The inputs are auxiliary objects.
	 */
	private AlgoBSpline buildRouteR2(Construction construction, BSplineData data,
			List<GeoElement> created) {
		StringBuilder points = new StringBuilder();
		for (int i = 0; i < data.controlPointCount(); i++) {
			GeoPoint point = new GeoPoint(construction, data.x(i), data.y(i), 1.0);
			point.setLabel(construction.getIndexLabel("P"));
			point.setAuxiliaryObject(true);
			created.add(point);
			points.append(i == 0 ? "" : ",").append(point.getLabelSimple());
		}
		StringBuilder knots = new StringBuilder();
		for (double knot : data.knots()) {
			knots.append(knots.length() == 0 ? "" : ",").append(Double.toString(knot));
		}
		String knotLabel = construction.getIndexLabel("K");
		GeoElementND[] list = kernel.getAlgebraProcessor().processAlgebraCommandNoExceptionHandling(
				knotLabel + "={" + knots + "}", false, ErrorHelper.silent(), false, null);
		if (list == null || list.length != 1) {
			throw new IllegalStateException("knot list not created");
		}
		GeoElement knotList = list[0].toGeoElement();
		knotList.setAuxiliaryObject(true);
		created.add(knotList);
		String curveLabel = construction.getIndexLabel("b");
		GeoElementND[] curve = kernel.getAlgebraProcessor()
				.processAlgebraCommandNoExceptionHandling(curveLabel + "=BSpline({" + points
						+ "}," + data.degree() + "," + knotLabel + ")", false,
						ErrorHelper.silent(), false, null);
		if (curve == null || curve.length != 1
				|| !(curve[0].getParentAlgorithm() instanceof AlgoBSpline)) {
			throw new IllegalStateException("BSpline not created");
		}
		AlgoBSpline algorithm = (AlgoBSpline) curve[0].getParentAlgorithm();
		for (GeoElement input : algorithm.getInput()) {
			if (!created.contains(input)) {
				input.setAuxiliaryObject(true);
				created.add(input);
			}
		}
		created.add(algorithm.getOutput(0));
		return algorithm;
	}

	private static BSplineReferenceProvenance provenance(DxfStoredReference stored) {
		DxfSplineReference reference = stored.reference();
		return new BSplineReferenceProvenance(stored.id().hex(),
				SourceNature.valueOf(reference.nature().name()), reference.sourceDigest(),
				reference.dataDigest(), reference.file().fileSha256(),
				reference.file().fileBaseName(), reference.handle(), reference.layer(),
				reference.transform().coefficients());
	}

	private static @CheckForNull String differs(BSplineData expected, BSplineData actual) {
		if (expected.degree() != actual.degree()
				|| expected.controlPointCount() != actual.controlPointCount()
				|| expected.knotCount() != actual.knotCount()) {
			return "structure differs after creation";
		}
		for (int i = 0; i < expected.knotCount(); i++) {
			if (Double.doubleToRawLongBits(expected.knot(i))
					!= Double.doubleToRawLongBits(actual.knot(i))) {
				return "knot " + i + " differs after creation";
			}
		}
		for (int i = 0; i < expected.controlPointCount(); i++) {
			if (Double.doubleToRawLongBits(expected.x(i))
					!= Double.doubleToRawLongBits(actual.x(i))
					|| Double.doubleToRawLongBits(expected.y(i))
					!= Double.doubleToRawLongBits(actual.y(i))) {
				return "control point " + i + " differs after creation";
			}
		}
		return null;
	}

	private DxfConversionResult rollback(Construction construction, App app, String before,
			boolean saved, List<GeoElement> created, String id, Operation operation,
			DxfConversionCause cause, @CheckForNull BSplineFitResult fit,
			@CheckForNull String detail) {
		for (int i = created.size() - 1; i >= 0; i--) {
			GeoElement geo = created.get(i);
			if (geo.isLabelSet() && geo.getConstruction() == construction) {
				geo.remove();
			}
		}
		if (!construction.getCurrentUndoXML(false).toString().equals(before)) {
			try {
				construction.getXMLio().processXMLString(before, true, false);
			} catch (Exception restore) {
				Log.error("DXF conversion rollback could not restore the construction: "
						+ restore);
			}
		}
		if (saved) {
			app.setSaved();
		}
		kernel.notifyRepaint();
		return DxfConversionResult.failure(id, operation, cause, fit, detail);
	}
}
