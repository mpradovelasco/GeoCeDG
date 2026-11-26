/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.export;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.geocedg.common.export.DxfReferenceExportDiagnostic.Code;
import org.geocedg.common.export.DxfReferenceExportItem.AreaParticipation;
import org.geocedg.common.export.DxfReferenceExportItem.Disposition;
import org.geocedg.common.export.DxfReferenceExportItem.ExclusionReason;
import org.geocedg.common.export.DxfReferenceExportItem.NotWritableReason;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.math.bspline.BSplineData;
import org.geogebra.common.kernel.Construction;

/**
 * Separate read-only reference adapter ({@code cedg-reference-export/v1} section 8 item 2):
 * maps the records of one store snapshot to immutable reference-export items, beside the
 * construction adapters and without changing them. It runs the resolver of section 6 on the
 * snapshot and the construction's provenance blocks, applies the inclusion policy of section
 * 7, the conservative export-area rule of section 7.2 and the writability checks of section
 * 5.2. It reads the store and the construction only; it mutates nothing.
 */
final class DxfReferenceExportAdapter {

	private final DxfReferenceSplineWriter writer;

	/**
	 * @param writer the exporter's reference writer, so that the checks use the tokens the
	 *            exporter will write
	 */
	DxfReferenceExportAdapter(DxfReferenceSplineWriter writer) {
		this.writer = Objects.requireNonNull(writer, "writer");
	}

	/**
	 * @param request the reference option
	 * @param snapshot store snapshot taken for this operation
	 * @param context export context resolved by the construction preflight
	 * @return the reference population with its currentness guard
	 */
	DxfReferencePopulation adapt(DxfReferenceExportRequest request,
			DxfReferenceStoreSnapshot snapshot, GeometryExportContext context) {
		Construction construction = request.getConstruction();
		List<DxfReferenceResolver.ConstructionProvenance> observations =
				DxfReferenceResolver.observe(construction);
		DxfReferenceResolver.Result result = DxfReferenceResolver.resolve(snapshot,
				observations, request.getOperationChoices());
		GeometryExportArea area = context.hasAreaBoundary() ? context.getArea() : null;
		List<DxfReferenceExportItem> items = new ArrayList<>();
		List<DxfReferenceExportDiagnostic> diagnostics = new ArrayList<>();
		for (DxfReferenceResolver.Resolution resolution : result.getResolutions()) {
			DxfReferenceExportItem item = item(resolution, area);
			items.add(item);
			diagnostics.addAll(diagnostics(item));
		}
		for (DxfReferenceResolver.ConstructionProvenance orphan : result.getOrphans()) {
			diagnostics.add(DxfReferenceExportDiagnostic.ofConstruction(
					Code.ORPHAN_REFERENCE_PROVENANCE, orphan.getNamedReferenceId(), orphan,
					"The provenance block names a reference that is not in the store; "
							+ "the construction is exported normally."));
		}
		DxfReferenceStoreSnapshot captured = snapshot;
		return new DxfReferencePopulation(request, snapshot, items, diagnostics,
				() -> request.getStore().snapshot() == captured
						&& DxfReferenceResolver.observe(construction).equals(observations));
	}

	private DxfReferenceExportItem item(DxfReferenceResolver.Resolution resolution,
			GeometryExportArea area) {
		BSplineData data = resolution.getReference().reference().data();
		if (!resolution.isIncluded()) {
			ExclusionReason reason = exclusionReason(resolution);
			List<DxfReferenceExportDiagnostic.Value> kept = Collections.emptyList();
			if (reason == ExclusionReason.USER_EXCLUDED) {
				// section 5.2 item 2: a user exclusion keeps the EXPONENT_NOT_PORTABLE
				// diagnostic; not extended to exclusions for other causes (R4)
				kept = writer.nonPortableValues(data);
			}
			return new DxfReferenceExportItem(resolution, Disposition.EXCLUDED, reason, null,
					AreaParticipation.NOT_EVALUATED, kept);
		}
		AreaParticipation participation = participation(data, area);
		if (participation == AreaParticipation.OUTSIDE_EXPORT_AREA) {
			return new DxfReferenceExportItem(resolution, Disposition.EXCLUDED,
					ExclusionReason.OUTSIDE_EXPORT_AREA, null, participation,
					Collections.emptyList());
		}
		List<DxfReferenceExportDiagnostic.Value> nonPortable = writer.nonPortableValues(data);
		if (!nonPortable.isEmpty()) {
			return new DxfReferenceExportItem(resolution, Disposition.NOT_WRITABLE, null,
					NotWritableReason.EXPONENT_NOT_PORTABLE, participation, nonPortable);
		}
		List<DxfReferenceExportDiagnostic.Value> failures = writer.roundTripFailures(data);
		if (!failures.isEmpty()) {
			return new DxfReferenceExportItem(resolution, Disposition.NOT_WRITABLE, null,
					NotWritableReason.WRITE_ROUND_TRIP_FAILED, participation, failures);
		}
		return new DxfReferenceExportItem(resolution, Disposition.WRITTEN, null, null,
				participation, Collections.emptyList());
	}

	private static ExclusionReason exclusionReason(DxfReferenceResolver.Resolution resolution) {
		switch (resolution.getSelection()) {
		case USER_EXCLUDED:
			return ExclusionReason.USER_EXCLUDED;
		case PREFERENCE_EXCLUDED:
			return ExclusionReason.PREFERENCE_EXCLUDED;
		default:
			return resolution.getUnderlyingState() == DxfReferenceResolver.State.REPRESENTED_EXACT
					? ExclusionReason.REPRESENTED_BY_EXACT_CONVERSION
					: ExclusionReason.REPRESENTED_BY_APPROXIMATION;
		}
	}

	private static List<DxfReferenceExportDiagnostic> diagnostics(DxfReferenceExportItem item) {
		List<DxfReferenceExportDiagnostic> result = new ArrayList<>();
		DxfReferenceResolver.Resolution resolution = item.getResolution();
		String id = item.getReferenceId();
		for (Code code : resolution.getDiagnostics()) {
			switch (code) {
			case REPRESENTED_BY_EXACT_CONVERSION:
			case REPRESENTED_BY_APPROXIMATION:
				for (DxfReferenceResolver.ConstructionProvenance source
						: resolution.getRepresenting()) {
					result.add(DxfReferenceExportDiagnostic.ofConstruction(code, id, source,
							"Validly represented by this construction, exported from the "
									+ "construction by its approved route."));
				}
				break;
			case RELATED_CONSTRUCTION_MODIFIED:
				for (DxfReferenceResolver.ConstructionProvenance source
						: resolution.getRelatedModified()) {
					result.add(DxfReferenceExportDiagnostic.ofConstruction(code, id, source,
							"A modified construction derived from this reference exists and "
									+ "will also be exported."));
				}
				break;
			case ASSOCIATION_UNRESOLVABLE:
				for (DxfReferenceResolver.ConstructionProvenance source
						: resolution.getUnresolved()) {
					result.add(DxfReferenceExportDiagnostic.ofConstruction(code, id, source,
							"A construction names this reference but its provenance is not "
									+ "interpretable or not consistent with the reference "
									+ "data; not resolved automatically."));
				}
				break;
			case DUPLICATE_REPRESENTATION:
				result.add(DxfReferenceExportDiagnostic.ofReference(code, id,
						"Included by a user choice although a construction validly "
								+ "represents it: both are written."));
				break;
			case SAME_DATA_AS_REFERENCE:
				for (String other : resolution.getSameDataReferenceIds()) {
					result.add(DxfReferenceExportDiagnostic.sameData(id, other));
				}
				break;
			default:
				break;
			}
		}
		if (item.getAreaParticipation() == AreaParticipation.PARTICIPATES_CONSERVATIVE) {
			result.add(DxfReferenceExportDiagnostic.ofReference(
					Code.PARTICIPATION_CONSERVATIVE, id, "Not proved disjoint from the export "
							+ "area by its control-polygon hull: written whole, never clipped; "
							+ "possible over-inclusion."));
		}
		if (item.isOutsideAutoCadEnvelope()) {
			// section 12.4 item 4 (amendment RX-A1): non-blocking, data written unchanged
			result.add(DxfReferenceExportDiagnostic.envelope(id, item.getEnvelopeViolations()));
		}
		Code valueCode = item.getNotWritableReason()
				== NotWritableReason.WRITE_ROUND_TRIP_FAILED ? Code.WRITE_ROUND_TRIP_FAILED
						: Code.EXPONENT_NOT_PORTABLE;
		for (DxfReferenceExportDiagnostic.Value value : item.getOffendingValues()) {
			result.add(DxfReferenceExportDiagnostic.ofValue(valueCode, id, value,
					valueCode == Code.EXPONENT_NOT_PORTABLE
							? "The token would carry a three-digit exponent, which AutoCAD "
									+ "truncates; never rewritten or replaced."
							: "The written token does not parse back to the record value."));
		}
		return result;
	}

	/**
	 * Section 7.2: a reference is left out only when the convex hull of its control polygon is
	 * proved disjoint from the closed area by exact predicates; the curve lies in that hull by
	 * positive weights and partition of unity.
	 *
	 * @param data record data
	 * @param area explicit export area, or null
	 * @return participation
	 */
	static AreaParticipation participation(BSplineData data, GeometryExportArea area) {
		if (area == null || !area.isBoundary()) {
			return AreaParticipation.PARTICIPATES;
		}
		double xmin = area.getXmin();
		double xmax = area.getXmax();
		double ymin = area.getYmin();
		double ymax = area.getYmax();
		int count = data.controlPointCount();
		boolean allInside = true;
		boolean allLeft = true;
		boolean allRight = true;
		boolean allBelow = true;
		boolean allAbove = true;
		for (int i = 0; i < count; i++) {
			double x = data.x(i);
			double y = data.y(i);
			allInside &= x >= xmin && x <= xmax && y >= ymin && y <= ymax;
			allLeft &= x < xmin;
			allRight &= x > xmax;
			allBelow &= y < ymin;
			allAbove &= y > ymax;
		}
		if (allInside) {
			return AreaParticipation.PARTICIPATES;
		}
		if (allLeft || allRight || allBelow || allAbove
				|| hullSeparated(data, xmin, xmax, ymin, ymax)) {
			return AreaParticipation.OUTSIDE_EXPORT_AREA;
		}
		return AreaParticipation.PARTICIPATES_CONSERVATIVE;
	}

	// Exact separating-edge test: some edge of the convex hull of the control points has all
	// four corners of the area strictly on its outer side. Orientations are computed exactly
	// with BigDecimal from the binary64 coordinates.
	private static boolean hullSeparated(BSplineData data, double xmin, double xmax,
			double ymin, double ymax) {
		List<double[]> hull = convexHull(data);
		if (hull.size() < 2) {
			return false;
		}
		double[][] corners = {{xmin, ymin}, {xmax, ymin}, {xmax, ymax}, {xmin, ymax}};
		for (int i = 0; i < hull.size(); i++) {
			double[] a = hull.get(i);
			double[] b = hull.get((i + 1) % hull.size());
			boolean separated = true;
			for (double[] corner : corners) {
				if (orientation(a, b, corner) >= 0) {
					separated = false;
					break;
				}
			}
			if (separated) {
				return true;
			}
		}
		return false;
	}

	// Counter-clockwise hull by the monotone chain with exact orientations.
	private static List<double[]> convexHull(BSplineData data) {
		int count = data.controlPointCount();
		double[][] points = new double[count][];
		for (int i = 0; i < count; i++) {
			points[i] = new double[] {data.x(i), data.y(i)};
		}
		Arrays.sort(points, (p, q) -> p[0] != q[0] ? Double.compare(p[0], q[0])
				: Double.compare(p[1], q[1]));
		List<double[]> unique = new ArrayList<>();
		for (double[] point : points) {
			if (unique.isEmpty() || !sameCoordinates(unique.get(unique.size() - 1), point)) {
				unique.add(point);
			}
		}
		if (unique.size() < 3) {
			return unique;
		}
		List<double[]> lower = new ArrayList<>();
		for (double[] point : unique) {
			while (lower.size() >= 2 && orientation(lower.get(lower.size() - 2),
					lower.get(lower.size() - 1), point) <= 0) {
				lower.remove(lower.size() - 1);
			}
			lower.add(point);
		}
		List<double[]> upper = new ArrayList<>();
		for (int i = unique.size() - 1; i >= 0; i--) {
			double[] point = unique.get(i);
			while (upper.size() >= 2 && orientation(upper.get(upper.size() - 2),
					upper.get(upper.size() - 1), point) <= 0) {
				upper.remove(upper.size() - 1);
			}
			upper.add(point);
		}
		lower.remove(lower.size() - 1);
		upper.remove(upper.size() - 1);
		lower.addAll(upper);
		return lower;
	}

	private static boolean sameCoordinates(double[] p, double[] q) {
		return p[0] == q[0] && p[1] == q[1];
	}

	/**
	 * @param a first point
	 * @param b second point
	 * @param c tested point
	 * @return the exact sign of {@code (b - a) x (c - a)}
	 */
	static int orientation(double[] a, double[] b, double[] c) {
		BigDecimal ax = new BigDecimal(a[0]);
		BigDecimal ay = new BigDecimal(a[1]);
		BigDecimal cross = new BigDecimal(b[0]).subtract(ax)
				.multiply(new BigDecimal(c[1]).subtract(ay))
				.subtract(new BigDecimal(b[1]).subtract(ay)
						.multiply(new BigDecimal(c[0]).subtract(ax)));
		return cross.signum();
	}
}
