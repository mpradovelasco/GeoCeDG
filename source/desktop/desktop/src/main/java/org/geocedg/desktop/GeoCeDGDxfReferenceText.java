/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.geocedg.common.importer.dxf.DxfDiagnostic;
import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.DxfReferenceExportPreference;
import org.geocedg.common.importer.dxf.DxfReferenceStoreCodec;
import org.geocedg.common.importer.dxf.DxfReferenceStoreException;
import org.geocedg.common.importer.dxf.DxfReferenceStorePolicy;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfRejectedEntity;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.DxfTessellation;
import org.geocedg.common.math.bspline.BSplineInteriorKnot;

/**
 * Deterministic EN/ES texts of the DXF import report (contract section 15) and of the
 * read-only reference inspector (section 10). Typed causes, natures and diagnostics are shown
 * by their contract identifiers; numbers are the exact binary64 values in shortest
 * round-trip form. Nothing here claims exactness with respect to the decimal text of the
 * file or of the render.
 */
final class GeoCeDGDxfReferenceText {

	private GeoCeDGDxfReferenceText() {
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-R1: recognizable name of a reference: its DXF layer and entity
	 * handle as read, which is how the drawing names it. Never an identity (contract section 9).
	 */
	static String displayName(DxfSplineReference record) {
		return record.layer() + " \u00b7 " + record.handle();
	}

	/** @return the localized geometric nature of a record (contract section 3) */
	static String natureLabel(AppGeoCeDG app, DxfSplineReference record) {
		return app.layerText("DxfReference.Nature." + record.nature().name());
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-RC: the name the user gave, or the name derived from provenance
	 * (store contract section 5.2 item 8). Never an identity nor an association.
	 */
	static String displayName(DxfStoredReference stored) {
		return stored.name() != null ? stored.name() : displayName(stored.reference());
	}

	/**
	 * @return one compact line of the manager: name, file, nature, visibility and a
	 *         preference other than the default
	 */
	static String listLine(AppGeoCeDG app, DxfStoredReference stored) {
		DxfSplineReference record = stored.reference();
		return displayName(stored) + " (" + record.file().fileBaseName() + ") \u2014 "
				+ natureLabel(app, record) + (stored.visible() ? ""
						: " (" + app.layerText("DxfReference.Hidden") + ")")
				+ (stored.exportPreference() == DxfReferenceExportPreference.AUTO ? ""
						: " [" + exportLabel(app, stored.exportPreference()) + "]");
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-RC (store contract section 7, decision RC-D5): the confirmation of
	 * a removal; when live constructions name the reference it says that they remain.
	 */
	static String removeConfirmation(AppGeoCeDG app, DxfStoredReference stored, int derived) {
		String text = app.layerText("DxfReference.Remove.Confirm", displayName(stored));
		return derived <= 0 ? text
				: text + "\n" + app.layerText("DxfReference.Remove.Derived",
						Integer.toString(derived));
	}

	/** @return the localized persistent export preference */
	static String exportLabel(AppGeoCeDG app, DxfReferenceExportPreference preference) {
		return app.layerText("DxfReference.Export." + preference.name());
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-RC (store contract section 6): equal data digests only produce the
	 * informative notice {@code SAME_DATA_AS_REFERENCE}; references are never merged.
	 *
	 * @param before the store before the import
	 * @param added references the import added
	 * @return notice lines, each starting with a line break, or an empty text
	 */
	static String sameDataNotices(AppGeoCeDG app, DxfReferenceStoreSnapshot before,
			List<DxfStoredReference> added) {
		Map<String, DxfStoredReference> byDigest = new HashMap<>();
		for (DxfStoredReference stored : before.references()) {
			byDigest.putIfAbsent(stored.reference().dataDigest(), stored);
		}
		StringBuilder text = new StringBuilder();
		for (DxfStoredReference stored : added) {
			DxfStoredReference same = byDigest.get(stored.reference().dataDigest());
			if (same != null) {
				text.append('\n').append(app.layerText("DxfReference.SameData",
						displayName(stored), displayName(same)));
			}
		}
		return text.toString();
	}

	/**
	 * @param rejection typed rejection of the whole import
	 * @return the import summary with the reason nothing was imported
	 */
	static String importRejected(AppGeoCeDG app, DxfImportReport report,
			DxfReferenceStoreException rejection) {
		StringBuilder text = new StringBuilder(app.layerText("DxfReference.Report.FileName",
				report.file().fileBaseName())).append('\n');
		text.append(app.layerText("DxfReference.ImportRejected."
				+ rejection.storeCause().name(), rejection.location()));
		if (rejection.policy() != null) {
			text.append('\n').append(budget(app, rejection));
		}
		return text.toString();
	}

	/** @return the required values of a budget rejection and how to raise the budget */
	static String budget(AppGeoCeDG app, DxfReferenceStoreException rejection) {
		DxfReferenceStorePolicy policy = rejection.policy();
		return app.layerText("DxfReference.LoadError.Budget",
				known(rejection.requiredReferences()), known(rejection.requiredValues()),
				known(rejection.requiredBytes()), Integer.toString(policy.maxReferences()),
				Long.toString(policy.maxValues()), Long.toString(policy.maxEntryBytes()),
				DxfReferenceStorePolicy.CONFIGURATION_KEY);
	}

	private static String known(long value) {
		return value < 0 ? "-" : Long.toString(value);
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-R1: the ordinary import report: file name, admitted references by
	 * name and nature, and brief notices. Hashes, versions, counts by type, transformation,
	 * structural data, rejection causes and diagnostics are in {@link #report}, shown on
	 * request.
	 */
	static String summary(AppGeoCeDG app, DxfImportReport report) {
		StringBuilder text = new StringBuilder();
		text.append(app.layerText("DxfReference.Report.FileName", report.file().fileBaseName()))
				.append('\n');
		if (report.fileCause() != null) {
			text.append(app.layerText("DxfReference.Report.FileRejected",
					report.fileCause().name())).append('\n');
		}
		text.append(app.layerText("DxfReference.Report.Admitted",
				Integer.toString(report.records().size()))).append('\n');
		int notices = report.diagnostics().size();
		for (DxfSplineReference record : report.records()) {
			text.append("  ").append(displayName(record)).append(" \u2014 ")
					.append(natureLabel(app, record)).append('\n');
			notices += record.diagnostics().size();
		}
		if (report.file().unitsDiffer()) {
			text.append(app.layerText("DxfReference.Transform.UnitsDiffer")).append('\n');
		}
		if (!report.rejected().isEmpty()) {
			text.append(app.layerText("DxfReference.Report.RejectedSummary",
					Integer.toString(report.rejected().size()))).append('\n');
		}
		if (notices > 0) {
			text.append(app.layerText("DxfReference.Report.NoticesSummary",
					Integer.toString(notices))).append('\n');
		}
		return text.toString().trim();
	}

	static String report(AppGeoCeDG app, DxfImportReport report) {
		StringBuilder text = new StringBuilder();
		text.append(app.layerText("DxfReference.Report.File", report.file().fileBaseName(),
				report.file().fileSha256().isEmpty() ? "-" : report.file().fileSha256()))
				.append('\n');
		text.append(app.layerText("DxfReference.Report.Version", report.file().acadVersion()))
				.append('\n');
		text.append(units(app, report)).append('\n');
		if (report.fileCause() != null) {
			text.append(app.layerText("DxfReference.Report.FileRejected",
					report.fileCause().name())).append('\n');
		}
		StringBuilder counts = new StringBuilder();
		for (Map.Entry<String, Integer> entry : report.entityCounts().entrySet()) {
			if (counts.length() > 0) {
				counts.append(", ");
			}
			counts.append(entry.getKey()).append(" ").append(entry.getValue());
		}
		text.append(app.layerText("DxfReference.Report.Counts",
				counts.length() == 0 ? "-" : counts.toString())).append('\n');
		text.append(app.layerText("DxfReference.Report.Transform",
				report.transform().toString())).append('\n');
		text.append(app.layerText("DxfReference.Report.Admitted",
				Integer.toString(report.records().size()))).append('\n');
		for (DxfSplineReference record : report.records()) {
			text.append("  #").append(record.ordinal()).append(' ').append(record.handle())
					.append(" [").append(record.layer()).append("] ")
					.append(record.nature().name()).append(", p=")
					.append(record.data().degree()).append(", n+1=")
					.append(record.data().controlPointCount()).append(record.isExactlyClosed()
							? ", EXACTLY_CLOSED" : ", OPEN").append(diagnostics(record))
					.append('\n');
		}
		text.append(app.layerText("DxfReference.Report.Rejected",
				Integer.toString(report.rejected().size()))).append('\n');
		for (DxfRejectedEntity rejected : report.rejected()) {
			text.append("  ").append(rejected.section()).append(" #")
					.append(rejected.ordinal()).append(' ').append(rejected.handle())
					.append(" [").append(rejected.layer()).append("] ")
					.append(rejected.cause().name()).append('\n');
		}
		for (DxfDiagnostic diagnostic : report.diagnostics()) {
			text.append(app.layerText("DxfReference.Report.Diagnostic", diagnostic.name()))
					.append('\n');
		}
		text.append(app.layerText("DxfReference.Report.NoClaim"));
		return text.toString();
	}

	private static String units(AppGeoCeDG app, DxfImportReport report) {
		String units = app.layerText("DxfReference.Transform.Units",
				report.file().insUnitsName(), report.file().documentUnit());
		return report.file().unitsDiffer()
				? units + " " + app.layerText("DxfReference.Transform.UnitsDiffer") : units;
	}

	private static String diagnostics(DxfSplineReference record) {
		if (record.diagnostics().isEmpty()) {
			return "";
		}
		StringBuilder text = new StringBuilder(" {");
		boolean first = true;
		for (DxfDiagnostic diagnostic : record.diagnostics()) {
			text.append(first ? "" : ", ").append(diagnostic.name());
			first = false;
		}
		return text.append('}').toString();
	}

	static String inspector(AppGeoCeDG app, DxfStoredReference stored,
			DxfReferenceStoreSnapshot store) {
		DxfSplineReference record = stored.reference();
		StringBuilder text = new StringBuilder();
		text.append(app.layerText("DxfReference.ReadOnlyState")).append('\n');
		// PRE-G9B-MAINT-A-DXF0-R1: what identifies and manages the reference first
		line(app, text, "Name", displayName(stored) + " (" + record.file().fileBaseName() + ")");
		line(app, text, "Nature", natureLabel(app, record));
		line(app, text, "Visible", app.layerText(stored.visible() ? "DxfReference.Yes"
				: "DxfReference.No"));
		line(app, text, "Export", exportLabel(app, stored.exportPreference()));
		text.append('\n').append(app.layerText("DxfReference.DetailsTitle")).append('\n');
		// PRE-G9B-MAINT-A-DXF0-RC (store contract sections 6, 5.2 item 11 and 5.3)
		line(app, text, "Identifier", stored.id().hex());
		line(app, text, "NormalGroups", normalGroups(record));
		DxfReferenceStoreCodec.Usage usage = DxfReferenceStoreCodec.usage(store);
		DxfReferenceStorePolicy policy = app.referenceStorePolicy();
		line(app, text, "Budget", usage.references() + " / " + policy.maxReferences() + ", "
				+ usage.values() + " / " + policy.maxValues() + ", " + usage.bytes() + " / "
				+ policy.maxEntryBytes());
		line(app, text, "Contract", record.contract() + ", " + record.nature().name());
		line(app, text, "Representation", (record.rationalFlagSet() ? "SET" : "CLEAR") + ", "
				+ record.weightProvenance().name());
		line(app, text, "Degree", Integer.toString(record.data().degree()));
		line(app, text, "ControlPoints", Integer.toString(record.data().controlPointCount()));
		line(app, text, "Domain", "[" + record.domainStart() + ", " + record.domainEnd() + "]");
		line(app, text, "Closure", record.isExactlyClosed() ? "EXACTLY_CLOSED" : "OPEN");
		StringBuilder continuity = new StringBuilder();
		for (BSplineInteriorKnot knot : record.continuity()) {
			continuity.append(continuity.length() == 0 ? "" : ", ").append("u=")
					.append(knot.value()).append(": C^").append(knot.continuityOrder());
		}
		line(app, text, "Continuity", continuity.length() == 0 ? "-" : continuity.toString());
		line(app, text, "File", record.file().fileBaseName() + " SHA-256 "
				+ record.file().fileSha256());
		line(app, text, "Version", record.file().acadVersion());
		line(app, text, "Entity", "#" + record.ordinal() + " " + record.handle() + " ["
				+ record.layer() + "]");
		line(app, text, "Units", record.file().insUnitsName() + " / "
				+ record.file().documentUnit());
		line(app, text, "Plane", "z = " + record.planeZ());
		line(app, text, "Transform", record.transform().toString());
		line(app, text, "SourceDigest", record.sourceDigest());
		line(app, text, "DataDigest", record.dataDigest());
		line(app, text, "Diagnostics", record.diagnostics().isEmpty() ? "-"
				: diagnostics(record).trim());
		DxfTessellation render = record.tessellation();
		line(app, text, "Render", app.layerText("DxfReference.Inspector.RenderValue",
				Integer.toString(render.size()), Double.toString(render.tolerance()),
				render.isComplete() ? "COMPLETE" : "INCOMPLETE"));
		text.append(app.layerText("DxfReference.Inspector.Authority"));
		return text.toString();
	}

	/**
	 * @return the recorded groups 210/220/230 with their values, and the effective normal
	 *         derived from them (store contract section 5.2 item 11)
	 */
	static String normalGroups(DxfSplineReference record) {
		StringBuilder text = new StringBuilder();
		for (int group : record.normalGroups()) {
			text.append(text.length() == 0 ? "" : ", ").append(group).append("=")
					.append(record.normalGroupValue(group));
		}
		double[] effective = record.effectiveNormal();
		return (text.length() == 0 ? "none" : text.toString()) + " / (" + effective[0] + ", "
				+ effective[1] + ", " + effective[2] + ")";
	}

	private static void line(AppGeoCeDG app, StringBuilder text, String field, String value) {
		text.append(app.layerText("DxfReference.Inspector." + field)).append(": ").append(value)
				.append('\n');
	}
}
