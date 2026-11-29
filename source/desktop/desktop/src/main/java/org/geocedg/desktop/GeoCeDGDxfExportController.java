/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.awt.Component;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

import org.geocedg.common.export.ApproximationEvidence.Guarantee;
import org.geocedg.common.export.DxfEncodingResult;
import org.geocedg.common.export.DxfReferenceAutoCadEnvelope;
import org.geocedg.common.export.DxfReferenceExportDiagnostic;
import org.geocedg.common.export.DxfReferenceExportItem;
import org.geocedg.common.export.DxfReferenceExportRequest;
import org.geocedg.common.export.DxfReferencePopulation;
import org.geocedg.common.export.DxfReferenceResolver;
import org.geocedg.common.export.G9X1GeometryExportAdapter;
import org.geocedg.common.export.GeometryExportArea;
import org.geocedg.common.export.GeometryExportContext;
import org.geocedg.common.export.GeometryExportModel;
import org.geocedg.common.export.GeometryExportModel.Diagnostic;
import org.geocedg.common.export.GeometryExportModel.SelectionMode;
import org.geocedg.common.export.GeometryExportPreflight;
import org.geocedg.common.export.GeometryExportRequest;
import org.geocedg.common.export.GeometryExportRequest.SemanticDomain;
import org.geocedg.common.export.GeometryExportService;
import org.geocedg.common.importer.dxf.DxfReferenceId;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshotProvider;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.kernel.units.UnitState;
import org.geocedg.desktop.export.DxfExportPreflightPresentation;
import org.geocedg.desktop.export.DxfExportPreflightPresentation.Destination;
import org.geocedg.desktop.export.DxfFidelityManifestWriter;
import org.geocedg.desktop.export.DxfPairedOutputWriter;
import org.geocedg.desktop.export.DxfPairedOutputWriter.CollisionPolicy;
import org.geocedg.desktop.export.DxfPreparedOutput;
import org.geocedg.desktop.export.DxfReportPane;
import org.geocedg.desktop.export.DxfWriteException;
import org.geocedg.desktop.export.DxfWriteResult;
import org.geocedg.desktop.export.ExportArea;
import org.geogebra.common.kernel.Construction;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.desktop.main.AppD;

/** Desktop request, preflight, and safe-output boundary for DXF export. */
final class GeoCeDGDxfExportController {

	private static final String COMPLETE = "Complete 2D geometric construction";
	private static final String SELECTION = "Current selection";
	private static final String DEFAULT_TOLERANCE = "0.001";
	private static final String DEFAULT_DXF_FILE_NAME = "geocedg-export.dxf";
	/**
	 * PRE-G9B-MAINT-A-DXF0-EXP: the check box of {@code cedg-reference-export/v1} 11. Since
	 * PRE-G9B-MAINT-INTEROP-UX-R1 the visible texts of the reference option come from the
	 * product profile ({@code localized_text}, EN/ES); these constants are the English ones.
	 */
	static final String INCLUDE_REFERENCES = english("DxfReferenceExport.Include");
	/** Component name of the check box (tests and accessibility). */
	static final String INCLUDE_REFERENCES_NAME = "geocedg.dxf.references.include";
	/** Component name of the Review button. */
	static final String REVIEW_REFERENCES_NAME = "geocedg.dxf.references.review";
	/** Component name of the one-line summary. */
	static final String REFERENCES_SUMMARY_NAME = "geocedg.dxf.references.summary";
	static final String REVIEW = english("DxfReferenceExport.Review");
	static final String REVIEW_TITLE = english("DxfReferenceExport.ReviewTitle");
	static final String NOTICE_SPLINE = english("DxfReferenceExport.NoticeSpline");
	static final String NOTICE_SIDECAR = english("DxfReferenceExport.NoticeSidecar");
	static final String EMPTY_BOTH_POPULATIONS = english("DxfReferenceExport.EmptyBoth");
	private final AppD app;
	private final GeometryExportService service;
	private final DxfFidelityManifestWriter manifestWriter;
	private final DxfPairedOutputWriter outputWriter;
	private final DxfReferenceStoreSnapshotProvider referenceStore;

	GeoCeDGDxfExportController(AppD app) {
		this(app, new GeometryExportService());
	}

	GeoCeDGDxfExportController(AppD app, GeometryExportService service) {
		this(app, service, null, null, documentStore(app));
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-EXP STAGE 2: the read-only store of the open document
	 * ({@code cedg-reference-store/v1}), owned by the GeoCeDG application; other hosts have
	 * none and offer no reference option.
	 *
	 * @param app application
	 * @return the document store provider, or null
	 */
	static DxfReferenceStoreSnapshotProvider documentStore(AppD app) {
		return app instanceof AppGeoCeDG ? ((AppGeoCeDG) app).getDxfReferenceSession() : null;
	}

	GeoCeDGDxfExportController(AppD app, GeometryExportService service,
			DxfFidelityManifestWriter manifestWriter,
			DxfPairedOutputWriter outputWriter) {
		this(app, service, manifestWriter, outputWriter, null);
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-EXP: controller with the read-only store of the open document
	 * ({@code cedg-reference-export/v1} section 8 item 1). Without a store, or with an empty
	 * one, the dialog offers no reference option and every export is the approved one.
	 *
	 * @param app application
	 * @param service export service
	 * @param manifestWriter sidecar writer, or null for the default
	 * @param outputWriter paired writer, or null for the default
	 * @param referenceStore read-only store of the document, or null
	 */
	GeoCeDGDxfExportController(AppD app, GeometryExportService service,
			DxfFidelityManifestWriter manifestWriter, DxfPairedOutputWriter outputWriter,
			DxfReferenceStoreSnapshotProvider referenceStore) {
		this.app = app;
		this.service = service;
		this.manifestWriter = manifestWriter;
		this.outputWriter = outputWriter;
		this.referenceStore = referenceStore;
	}

	/** Run G5 by default and the explicit G9X1 flow only when opted in. */
	void showExportDialog() {
		if (!isExtendedDxfEnabled()) {
			showLegacyExportDialog();
			return;
		}
		showExtendedExportDialog();
	}

	private boolean isExtendedDxfEnabled() {
		return DxfExportPreflightPresentation.isExtendedDxfEnabled(
				app.getConfig());
	}

	private void showExtendedExportDialog() {
		Component parent = app.getMainComponent();
		RequestChoice choice = chooseRequest(parent);
		if (choice == null) {
			return;
		}
		List<GeoElement> sources = choice.sources;

		try {
			GeometryExportPreflight preflight = choice.references == null
					? service.preflight(sources, choice.selectionMode, choice.request,
							this::exportContext)
					: service.preflight(sources, choice.selectionMode, choice.request,
							this::exportContext, choice.references);
			DxfReferencePopulation references = preflight.getReferences();
			if (sources.isEmpty() && (references == null
					|| references.getWrittenCount() == 0
							&& references.getNotWritableCount() == 0)) {
				// cedg-reference-export/v1 section 9.1: a references-only operation with
				// no included writable reference ends here, stating both populations
				showError(text(language(), "DxfReferenceExport.EmptyBoth")
						+ (references == null ? ""
								: "\n\n" + referencesText(references, language())));
				return;
			}
			DxfExportPreflightPresentation presentation =
					DxfExportPreflightPresentation.from(preflight);
			Destination destination = presentation.requestDestination(
					new SwingDestinationPort(parent, references));
			if (destination == null) {
				return;
			}

			DxfEncodingResult encoding = service.encode(preflight);
			DxfPreparedOutput output = manifestWriter().prepare(preflight, encoding);
			CollisionPolicy collisionPolicy = destination.isReplaceExisting()
					? CollisionPolicy.REPLACE_EXISTING
					: CollisionPolicy.FAIL_IF_EXISTS;
			DxfWriteResult result = outputWriter().write(destination.getDxfPath(),
					output, collisionPolicy);
			showSuccess(preflight, presentation, result);
		} catch (DxfWriteException exception) {
			showError("DXF publication failed at " + exception.getStage()
					+ "; rollback complete=" + exception.isRollbackComplete()
					+ ": " + exception.getMessage());
		} catch (RuntimeException exception) {
			showError("DXF export failed before publication: "
					+ exception.getMessage());
		}
	}

	/**
	 * PRE-G9B-R6-plus-C: the document unit state, the persistent hidden layers
	 * (DQ-C2) and the export area of the active 2D Graphics view (DQ-C13).
	 * Resolved at preflight and again on every currentness check.
	 *
	 * @return current DXF export context
	 */
	GeometryExportContext exportContext() {
		Construction construction = app.getKernel().getConstruction();
		UnitState state = construction.getUnitSystem() == null ? UnitState.EMPTY
				: construction.getUnitSystem().getState();
		return GeometryExportContext.of(state, app.getDocumentHiddenLayers(),
				exportArea());
	}

	private GeometryExportArea exportArea() {
		if (!(app instanceof AppGeoCeDG)) {
			return null;
		}
		ExportArea area = ((AppGeoCeDG) app).resolveActiveExportArea();
		if (area == null) {
			return null;
		}
		switch (area.getSource()) {
		case MANUAL:
			return GeometryExportArea.explicit(GeometryExportArea.Producer.MANUAL,
					area.getXmin(), area.getXmax(), area.getYmin(), area.getYmax(),
					area.getSourceViewId());
		case ISO_A_SELECTION:
			return GeometryExportArea.explicit(GeometryExportArea.Producer.ISO_A_SELECTION,
					area.getXmin(), area.getXmax(), area.getYmin(), area.getYmax(),
					area.getSourceViewId());
		case ISO_A_BORDER:
			return GeometryExportArea.explicit(GeometryExportArea.Producer.ISO_A_BORDER,
					area.getXmin(), area.getXmax(), area.getYmin(), area.getYmax(),
					area.getSourceViewId());
		case EXPORT_POINTS_EXPLICIT:
			return GeometryExportArea.explicit(
					GeometryExportArea.Producer.EXPORT_POINTS_EXPLICIT, area.getXmin(),
					area.getXmax(), area.getYmin(), area.getYmax(),
					area.getSourceViewId());
		case EXPORT_POINTS_AUTOMATIC:
			return GeometryExportArea.explicit(
					GeometryExportArea.Producer.EXPORT_POINTS_AUTOMATIC,
					area.getXmin(), area.getXmax(), area.getYmin(), area.getYmax(),
					area.getSourceViewId());
		case VISIBLE_VIEWPORT:
		default:
			// DQ-C13: the zoom-dependent fallback is no DXF boundary
			return GeometryExportArea.visibleViewportFallback();
		}
	}

	/**
	 * PRE-G9B-R6-plus-C (C-UX-2): the file name the Save dialog proposes. It only
	 * suggests a name; the document, its file and Save / Save As are untouched.
	 *
	 * @return proposed DXF file name for the current document
	 */
	String defaultDxfFileName() {
		return defaultDxfFileName(app.getCurrentFile());
	}

	/**
	 * @param documentFile file of the current document, or null
	 * @return the document file name with the extension .dxf, or the generic
	 *         name when the document has no usable file name
	 */
	static String defaultDxfFileName(File documentFile) {
		if (documentFile != null) {
			String name = documentFile.getName();
			int dot = name.lastIndexOf('.');
			String stem = dot > 0 ? name.substring(0, dot) : name;
			if (!stem.isBlank()) {
				return stem + ".dxf";
			}
		}
		return DEFAULT_DXF_FILE_NAME;
	}

	/**
	 * @param context export context
	 * @return coordinate and unit statement of the dialogs and reports
	 */
	static String unitsText(GeometryExportContext context) {
		switch (context.getUnit()) {
		case MM:
		case CM:
		case M:
			return "Cartesian 2D world / " + context.getUnit().getToken()
					+ " ($INSUNITS " + context.getUnit().getInsunitsCode()
					+ "); coordinates unchanged";
		case USM:
			return "Cartesian 2D world / usm (custom unit, "
					+ context.getCanonicalMetresPerUnit()
					+ " m per unit; $INSUNITS 0; physical meaning only in the "
					+ "mandatory sidecar); coordinates unchanged";
		case UNITLESS:
		default:
			return "Cartesian 2D world / UNITLESS";
		}
	}

	private DxfFidelityManifestWriter manifestWriter() {
		return manifestWriter == null
				? new DxfFidelityManifestWriter() : manifestWriter;
	}

	private DxfPairedOutputWriter outputWriter() {
		return outputWriter == null ? new DxfPairedOutputWriter() : outputWriter;
	}

	private void showLegacyExportDialog() {
		Component parent = app.getMainComponent();
		JComboBox<String> mode = new JComboBox<>(
				new String[] {COMPLETE, SELECTION});
		JPanel panel = new JPanel();
		panel.add(new JLabel("Objects:"));
		panel.add(mode);
		int decision = JOptionPane.showConfirmDialog(parent, panel,
				"GeoCeDG DXF export", JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE);
		if (decision != JOptionPane.OK_OPTION) {
			return;
		}

		SelectionMode selectionMode = mode.getSelectedIndex() == 0
				? SelectionMode.COMPLETE_CONSTRUCTION
				: SelectionMode.CURRENT_SELECTION;
		Collection<GeoElement> sources = source(selectionMode);
		if (sources.isEmpty()) {
			showError("The selected export population is empty.");
			return;
		}

		GeometryExportModel model = service.createModel(sources, selectionMode,
				exportContext());
		if (model.getTargetUnit() == GeometryExportModel.Unit.USM) {
			// DQ-C11: usm needs the mandatory paired sidecar of the extended flow
			showError("The construction unit usm needs the mandatory paired "
					+ "fidelity sidecar of the extended DXF export, which is "
					+ "disabled; nothing was written.");
			return;
		}
		if (model.getEntities().isEmpty()) {
			showDiagnostics(model, "No supported 2D entity can be exported.",
					JOptionPane.ERROR_MESSAGE);
			return;
		}
		if (!model.getDiagnostics().isEmpty()) {
			int proceed = showDiagnostics(model,
					"Some objects are not exportable. Continue with supported entities?",
					JOptionPane.WARNING_MESSAGE);
			if (proceed != JOptionPane.OK_OPTION) {
				return;
			}
		}

		File target = chooseLegacyTarget(parent);
		if (target == null) {
			return;
		}
		try {
			Files.write(target.toPath(), service.exportDxf(model)
					.getBytes(StandardCharsets.US_ASCII));
			JOptionPane.showMessageDialog(parent,
					"DXF written: " + target.getAbsolutePath() + "\nEntities: "
							+ model.getEntities().size() + "\nSkipped: "
							+ model.getDiagnostics().size()
							+ "\nOutside the export area: "
							+ model.getAreaExclusions().size()
							+ "\nCoordinates / units: "
							+ unitsText(model.getContext()),
					"GeoCeDG DXF export", JOptionPane.INFORMATION_MESSAGE);
		} catch (IOException | RuntimeException exception) {
			showError("DXF export failed: " + exception.getMessage());
		}
	}

	private File chooseLegacyTarget(Component parent) {
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Export GeoCeDG 2D geometry as DXF");
		chooser.setFileFilter(new FileNameExtensionFilter("DXF drawing (*.dxf)",
				"dxf"));
		chooser.setSelectedFile(new File(defaultDxfFileName()));
		if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
			return null;
		}
		File selected = chooser.getSelectedFile();
		if (!selected.getName().toLowerCase().endsWith(".dxf")) {
			selected = new File(selected.getParentFile(),
					selected.getName() + ".dxf");
		}
		if (selected.exists()) {
			int overwrite = JOptionPane.showConfirmDialog(parent,
					"Replace existing file?\n" + selected.getAbsolutePath(),
					"GeoCeDG DXF export", JOptionPane.YES_NO_OPTION,
					JOptionPane.WARNING_MESSAGE);
			if (overwrite != JOptionPane.YES_OPTION) {
				return null;
			}
		}
		return selected;
	}

	private int showDiagnostics(GeometryExportModel model, String heading,
			int messageType) {
		List<String> lines = new ArrayList<>();
		for (Diagnostic diagnostic : model.getDiagnostics()) {
			lines.add(diagnostic.getSourceId() + " [" + diagnostic.getCode()
					+ "]: " + diagnostic.getMessage());
		}
		Object[] content = {heading,
				new DxfReportPane(String.join("\n", lines), 9, 72)};
		if (messageType == JOptionPane.ERROR_MESSAGE) {
			JOptionPane.showMessageDialog(app.getMainComponent(), content,
					"GeoCeDG DXF export", messageType);
			return JOptionPane.CANCEL_OPTION;
		}
		return JOptionPane.showConfirmDialog(app.getMainComponent(), content,
				"GeoCeDG DXF export", JOptionPane.OK_CANCEL_OPTION, messageType);
	}

	private RequestChoice chooseRequest(Component parent) {
		JComboBox<String> mode = new JComboBox<>(
				new String[] {COMPLETE, SELECTION});
		JTextField tolerance = new JTextField(DEFAULT_TOLERANCE, 12);
		JCheckBox allowApproximation = new JCheckBox(
				"Approved typed curve approximation", true);
		JTextField domains = new JTextField("", 24);
		JTextField evaluations = new JTextField(Long.toString(
				GeometryExportRequest.DEFAULT_MAXIMUM_EVALUATIONS), 12);
		JTextField depth = new JTextField(Integer.toString(
				GeometryExportRequest.DEFAULT_MAXIMUM_DEPTH), 12);
		JTextField componentVertices = new JTextField(Integer.toString(
				GeometryExportRequest.DEFAULT_MAXIMUM_VERTICES_PER_COMPONENT), 12);
		JTextField totalVertices = new JTextField(Integer.toString(
				GeometryExportRequest.DEFAULT_MAXIMUM_TOTAL_VERTICES), 12);
		JCheckBox sidecar = new JCheckBox(
				"Request manifest even for all-exact output", false);

		JPanel panel = new JPanel(new GridLayout(0, 2, 8, 5));
		panel.add(new JLabel("Objects:"));
		panel.add(mode);
		panel.add(new JLabel("Model-coordinate tolerance:"));
		panel.add(tolerance);
		panel.add(new JLabel("Approximation:"));
		panel.add(allowApproximation);
		panel.add(new JLabel(
				"Closed domains (start:end or source@branch:start:end; ...):"));
		panel.add(domains);
		panel.add(new JLabel("Allowed evidence:"));
		panel.add(new JLabel("ESTIMATED_ERROR"));
		panel.add(new JLabel("Maximum evaluations:"));
		panel.add(evaluations);
		panel.add(new JLabel("Maximum dyadic depth:"));
		panel.add(depth);
		panel.add(new JLabel("Maximum vertices/component:"));
		panel.add(componentVertices);
		panel.add(new JLabel("Maximum total vertices:"));
		panel.add(totalVertices);
		panel.add(new JLabel("Coordinates / units:"));
		panel.add(new JLabel(unitsText(exportContext())));
		panel.add(new JLabel("Partial output:"));
		panel.add(new JLabel("Disabled (strict complete request)"));
		panel.add(new JLabel("Sidecar:"));
		panel.add(sidecar);
		// PRE-G9B-MAINT-A-DXF0-EXP (section 11): the option exists only when the document
		// has references, off by default
		ReferenceOption referenceOption = hasReferences() ? new ReferenceOption(panel) : null;

		while (true) {
			int decision = JOptionPane.showConfirmDialog(parent, panel,
					"GeoCeDG extended DXF export", JOptionPane.OK_CANCEL_OPTION,
					JOptionPane.PLAIN_MESSAGE);
			if (decision != JOptionPane.OK_OPTION) {
				return null;
			}
			try {
				SelectionMode selectionMode = mode.getSelectedIndex() == 0
						? SelectionMode.COMPLETE_CONSTRUCTION
						: SelectionMode.CURRENT_SELECTION;
				List<GeoElement> sources = source(selectionMode);
				DxfReferenceExportRequest references = referenceOption == null ? null
						: referenceOption.request();
				// section 9.1: with the option on, an empty construction population goes on
				// to the preflight; with it off the guard is exactly the approved one
				if (sources.isEmpty() && references == null) {
					showError("The selected export population is empty.");
					continue;
				}
				GeometryExportRequest request = request(tolerance.getText(),
						allowApproximation.isSelected(), domains.getText(),
						evaluations.getText(), depth.getText(),
						componentVertices.getText(), totalVertices.getText(),
						sidecar.isSelected(), sources);
				return new RequestChoice(selectionMode, request, sources, references);
			} catch (IllegalArgumentException exception) {
				showError("Invalid DXF export request: " + exception.getMessage());
			}
		}
	}

	private static GeometryExportRequest request(String tolerance,
			boolean approximationAllowed, String domains, String evaluations,
			String depth, String componentVertices, String totalVertices,
			boolean sidecarRequested, List<GeoElement> sources) {
		GeometryExportRequest.Builder builder = GeometryExportRequest
				.builder(parsePositiveDouble(tolerance, "Tolerance"))
				.allowedGuarantees(EnumSet.of(Guarantee.ESTIMATED_ERROR))
				.maximumEvaluations(parsePositiveLong(evaluations,
						"Maximum evaluations"))
				.maximumDepth(parseNonNegativeInt(depth, "Maximum depth"))
				.maximumVerticesPerComponent(parsePositiveInt(componentVertices,
						"Maximum vertices per component"))
				.maximumTotalVertices(parsePositiveInt(totalVertices,
						"Maximum total vertices"))
				.allowApproximation(approximationAllowed)
				.allowPartialOutput(false)
				.requestSidecar(sidecarRequested);
		addDomains(builder, domains, sources);
		return builder.build();
	}

	private static void addDomains(GeometryExportRequest.Builder builder,
			String text, List<GeoElement> sources) {
		if (text == null || text.trim().isEmpty()) {
			return;
		}
		String[] tokens = text.split(";", -1);
		for (int index = 0; index < tokens.length; index++) {
			String token = tokens[index].trim();
			int endSeparator = token.lastIndexOf(':');
			int startSeparator = token.lastIndexOf(':', endSeparator - 1);
			if (token.isEmpty() || endSeparator <= 0
					|| endSeparator == token.length() - 1) {
				throw new IllegalArgumentException(
						"Domains use start:end or source@branch:start:end");
			}
			String startText = startSeparator < 0
					? token.substring(0, endSeparator)
					: token.substring(startSeparator + 1, endSeparator);
			double start = parseFiniteDouble(startText, "Domain start");
			double end = parseFiniteDouble(token.substring(endSeparator + 1),
					"Domain end");
			String domainKey = "desktop-domain-" + index;
			if (startSeparator < 0) {
				builder.addDefaultSemanticDomain(new SemanticDomain(domainKey,
						start, end, true, true));
				continue;
			}
			String sourceAndBranch = token.substring(0, startSeparator).trim();
			int branchSeparator = sourceAndBranch.lastIndexOf('@');
			if (branchSeparator <= 0
					|| branchSeparator == sourceAndBranch.length() - 1) {
				throw new IllegalArgumentException(
						"Source domains require source@branch:start:end");
			}
			String sourceId = resolveSourceId(
					sourceAndBranch.substring(0, branchSeparator).trim(), sources);
			String branchKey = sourceAndBranch.substring(branchSeparator + 1)
					.trim();
			builder.addSourceSemanticDomain(sourceId, new SemanticDomain(branchKey,
					domainKey, start, end, true, true));
		}
	}

	private static String resolveSourceId(String reference,
			List<GeoElement> sources) {
		if (reference.isEmpty()) {
			throw new IllegalArgumentException("Domain source is required");
		}
		for (int index = 0; index < sources.size(); index++) {
			String sourceId = G9X1GeometryExportAdapter.requestSourceId(
					sources.get(index), index);
			if (reference.equals(sourceId)) {
				return sourceId;
			}
		}
		String labelMatch = null;
		for (int index = 0; index < sources.size(); index++) {
			GeoElement source = sources.get(index);
			if (reference.equals(source.getLabelSimple())) {
				if (labelMatch != null) {
					throw new IllegalArgumentException(
							"Domain source label is ambiguous: " + reference);
				}
				labelMatch = G9X1GeometryExportAdapter.requestSourceId(source, index);
			}
		}
		if (labelMatch == null) {
			throw new IllegalArgumentException(
					"Domain source is not in the selected population: " + reference);
		}
		return labelMatch;
	}

	private static double parsePositiveDouble(String value, String name) {
		double parsed = parseFiniteDouble(value, name);
		if (parsed <= 0) {
			throw new IllegalArgumentException(name + " must be positive");
		}
		return parsed;
	}

	private static double parseFiniteDouble(String value, String name) {
		try {
			double parsed = Double.parseDouble(value.trim());
			if (!Double.isFinite(parsed)) {
				throw new NumberFormatException();
			}
			return parsed;
		} catch (NumberFormatException | NullPointerException exception) {
			throw new IllegalArgumentException(name + " must be finite", exception);
		}
	}

	private static long parsePositiveLong(String value, String name) {
		try {
			long parsed = Long.parseLong(value.trim());
			if (parsed < 1) {
				throw new NumberFormatException();
			}
			return parsed;
		} catch (NumberFormatException | NullPointerException exception) {
			throw new IllegalArgumentException(name + " must be positive", exception);
		}
	}

	private static int parsePositiveInt(String value, String name) {
		int parsed = parseNonNegativeInt(value, name);
		if (parsed < 1) {
			throw new IllegalArgumentException(name + " must be positive");
		}
		return parsed;
	}

	private static int parseNonNegativeInt(String value, String name) {
		try {
			int parsed = Integer.parseInt(value.trim());
			if (parsed < 0) {
				throw new NumberFormatException();
			}
			return parsed;
		} catch (NumberFormatException | NullPointerException exception) {
			throw new IllegalArgumentException(
					name + " must be a non-negative integer", exception);
		}
	}

	private boolean hasReferences() {
		if (referenceStore == null) {
			return false;
		}
		DxfReferenceStoreSnapshot snapshot = referenceStore.snapshot();
		return snapshot != null && !snapshot.isEmpty();
	}

	private List<GeoElement> source(SelectionMode selectionMode) {
		if (selectionMode == SelectionMode.CURRENT_SELECTION) {
			return new ArrayList<>(app.getSelectionManager().getSelectedGeos());
		}
		return new ArrayList<>(app.getKernel().getConstruction()
				.getGeoSetConstructionOrder());
	}

	private void showSuccess(GeometryExportPreflight preflight,
			DxfExportPreflightPresentation presentation, DxfWriteResult result) {
		StringBuilder message = new StringBuilder();
		message.append("DXF written: ").append(result.getDxfPath())
				.append("\nExact components: ")
				.append(preflight.getExactCount())
				.append("\nApproximate components: ")
				.append(preflight.getApproximateCount())
				.append("\nHidden sources: ").append(preflight.getHiddenCount())
				.append("\nOutside geometric population: ")
				.append(preflight.getExcludedPopulationCount())
				.append("\nOutside the export area: ")
				.append(preflight.getOutsideExportAreaCount())
				.append("\nExport area: ")
				.append(presentation.getAreaText())
				.append("\nHidden layers (DXF layers OFF): ")
				.append(presentation.getHiddenLayersText())
				.append("\nCoordinates / units: ")
				.append(unitsText(preflight.getModel().getContext()))
				.append("\nDXF SHA-256: ").append(result.getDxfSha256());
		if (result.getManifestPath() != null) {
			message.append("\nFidelity sidecar: ")
					.append(result.getManifestPath());
		} else {
			message.append("\nFidelity sidecar: not required (all exact)");
		}
		if (preflight.getApproximateCount() > 0) {
			message.append('\n').append(
					presentation.getCompletionEvidenceText());
		}
		if (preflight.getReferences() != null) {
			message.append("\n\n").append(referencesText(preflight.getReferences(),
					language()));
		}
		JOptionPane.showMessageDialog(app.getMainComponent(),
				new DxfReportPane(message.toString(), 18, 72),
				"GeoCeDG DXF export", JOptionPane.INFORMATION_MESSAGE);
	}

	private void showError(String message) {
		JOptionPane.showMessageDialog(app.getMainComponent(), message,
				"GeoCeDG DXF export", JOptionPane.ERROR_MESSAGE);
	}

	private final class SwingDestinationPort
			implements DxfExportPreflightPresentation.DestinationPort {
		private final Component parent;
		private final DxfReferencePopulation references;

		private SwingDestinationPort(Component parent, DxfReferencePopulation references) {
			this.parent = parent;
			this.references = references;
		}

		@Override
		public boolean presentPreflight(
				DxfExportPreflightPresentation presentation) {
			String details = presentation.getSummaryText() + "\n\n"
					+ presentation.getApproximationEvidenceText() + "\n\n"
					+ presentation.getWarningsText();
			if (references != null) {
				// cedg-reference-export/v1 sections 7.3 and 11: counts, exclusions and the
				// cause of a rejection are part of the operation report
				details += "\n\n" + referencesText(references, language());
			}
			Object[] content = {
					"Preflight completed before destination selection.",
					new DxfReportPane(details, 22, 88)
			};
			if (!presentation.isWritable()) {
				JOptionPane.showMessageDialog(parent, content,
						"GeoCeDG DXF preflight rejected",
						JOptionPane.ERROR_MESSAGE);
				return false;
			}
			return JOptionPane.showConfirmDialog(parent, content,
					"GeoCeDG DXF preflight", JOptionPane.OK_CANCEL_OPTION,
					JOptionPane.INFORMATION_MESSAGE) == JOptionPane.OK_OPTION;
		}

		@Override
		public boolean confirmApproximateExport(
				DxfExportPreflightPresentation presentation) {
			Object[] content = {
					"This DXF contains explicit approximate geometry.",
					"The approximation is export-only and does not alter CeDG geometry.",
					"A hash-bound fidelity sidecar is mandatory.",
					new DxfReportPane(
							presentation.getApproximationEvidenceText(), 12, 72),
					"Continue to destination selection?"
			};
			return JOptionPane.showConfirmDialog(parent, content,
					"Confirm approximate DXF export", JOptionPane.YES_NO_OPTION,
					JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
		}

		@Override
		public void reportStaleSource(
				DxfExportPreflightPresentation presentation) {
			showError("STALE_SOURCE_REVISION: the construction changed after "
					+ "preflight; choose the export request again.");
		}

		@Override
		public Destination chooseDestination(
				DxfExportPreflightPresentation presentation) {
			JFileChooser chooser = new JFileChooser();
			chooser.setDialogTitle("Export GeoCeDG 2D geometry as DXF");
			chooser.setFileFilter(new FileNameExtensionFilter(
					"DXF drawing (*.dxf)", "dxf"));
			chooser.setSelectedFile(new File(defaultDxfFileName()));
			if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
				return null;
			}
			File selected = chooser.getSelectedFile();
			if (!selected.getName().toLowerCase(java.util.Locale.ROOT)
					.endsWith(".dxf")) {
				selected = new File(selected.getParentFile(),
						selected.getName() + ".dxf");
			}
			Path dxfPath = selected.toPath().toAbsolutePath().normalize();
			Path manifestPath = DxfPairedOutputWriter.manifestPath(dxfPath);
			boolean collision = Files.exists(dxfPath) || Files.exists(manifestPath);
			if (!collision) {
				return new Destination(dxfPath, false);
			}
			String collisionText = "Replace occupied DXF/sidecar destinations?\n"
					+ dxfPath + "\n" + manifestPath;
			int overwrite = JOptionPane.showConfirmDialog(parent, collisionText,
					"GeoCeDG DXF export", JOptionPane.YES_NO_OPTION,
					JOptionPane.WARNING_MESSAGE);
			return overwrite == JOptionPane.YES_OPTION
					? new Destination(dxfPath, true) : null;
		}
	}

	private static final class RequestChoice {
		private final SelectionMode selectionMode;
		private final GeometryExportRequest request;
		private final List<GeoElement> sources;
		private final DxfReferenceExportRequest references;

		private RequestChoice(SelectionMode selectionMode,
				GeometryExportRequest request, List<GeoElement> sources,
				DxfReferenceExportRequest references) {
			this.selectionMode = selectionMode;
			this.request = request;
			this.sources = new ArrayList<>(sources);
			this.references = references;
		}
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-EXP: the report of the reference population
	 * ({@code cedg-reference-export/v1} sections 7.3, 9 and 11): counts, each reference with
	 * its state and disposition, the cause of a rejection with field kind, index and value,
	 * and the notices.
	 *
	 * @param references reference population of a preflight
	 * @return plain text
	 */
	static String referencesText(DxfReferencePopulation references) {
		return referencesText(references, "en");
	}

	/**
	 * PRE-G9B-MAINT-INTEROP-UX-R1: the same report in the product language; only the
	 * presentation words are localized, every code, identifier, count and diagnostic message
	 * is unchanged.
	 *
	 * @param references reference population of a preflight
	 * @param language product language
	 * @return plain text
	 */
	static String referencesText(DxfReferencePopulation references, String language) {
		StringBuilder text = new StringBuilder(text(language,
				"DxfReferenceExport.Report.Title", DxfReferenceExportRequest.POLICY))
				.append("\n  ").append(text(language, "DxfReferenceExport.Report.Written"))
				.append(references.getWrittenCount())
				.append("\n  ").append(text(language, "DxfReferenceExport.Report.NotWritable"))
				.append(references.getNotWritableCount())
				.append("\n  ").append(text(language, "DxfReferenceExport.Report.Represented"))
				.append(references.getExcludedRepresentedCount())
				.append("\n  ").append(text(language, "DxfReferenceExport.Report.ByUser"))
				.append(references.getExcludedByUserCount())
				.append("\n  ").append(text(language, "DxfReferenceExport.Report.ByPreference"))
				.append(references.getExcludedByPreferenceCount())
				.append("\n  ").append(text(language, "DxfReferenceExport.Report.OutsideArea"))
				.append(references.getOutsideExportAreaCount());
		if (references.getSituation() == DxfReferencePopulation.Situation.REJECTED) {
			text.append('\n').append(text(language, "DxfReferenceExport.Report.Rejected"));
		}
		for (DxfReferenceExportItem item : references.getItems()) {
			DxfReferenceResolver.Resolution resolution = item.getResolution();
			text.append("\n- ").append(referenceName(item.getReference())).append(" [")
					.append(item.getReferenceId()).append("]: ")
					.append(stateLabel(resolution.getUnderlyingState(), language));
			if (resolution.getSelection() != DxfReferenceResolver.Selection.DEFAULT) {
				text.append(", ").append(resolution.getSelection());
			}
			text.append(" -> ").append(item.getDisposition());
			if (item.getExclusionReason() != null) {
				text.append(' ').append(item.getExclusionReason());
			}
			if (item.getNotWritableReason() != null) {
				text.append(' ').append(item.getNotWritableReason());
			}
			if (item.isHidden()) {
				text.append(text(language, "DxfReferenceExport.Report.Hidden"));
			}
			Object cause = item.getNotWritableReason() == null
					? DxfReferenceExportItem.NotWritableReason.EXPONENT_NOT_PORTABLE
					: item.getNotWritableReason();
			for (DxfReferenceExportDiagnostic.Value value : item.getOffendingValues()) {
				text.append("\n    ").append(cause).append(": ").append(value.getFieldKind())
						.append('[').append(value.getIndex()).append("] = ")
						.append(value.getToken());
			}
			if (item.isOutsideAutoCadEnvelope()) {
				// cedg-reference-export/v1 section 12.4 item 4: non-blocking warning
				text.append("\n    ").append(envelopeText(item.getEnvelopeViolations(),
						language));
			}
		}
		for (DxfReferenceExportDiagnostic diagnostic : references.getDiagnostics()) {
			switch (diagnostic.getCode()) {
			case RELATED_CONSTRUCTION_MODIFIED:
			case DUPLICATE_REPRESENTATION:
			case ASSOCIATION_UNRESOLVABLE:
			case ORPHAN_REFERENCE_PROVENANCE:
			case SAME_DATA_AS_REFERENCE:
			case PARTICIPATION_CONSERVATIVE:
				text.append("\n  ").append(diagnostic.getCode()).append(' ')
						.append(diagnostic.getReferenceId())
						.append(diagnostic.getConstruction() == null ? ""
								: " (" + diagnostic.getConstruction().getLabel() + ")")
						.append(": ").append(diagnostic.getMessage());
				break;
			default:
				break;
			}
		}
		text.append('\n').append(text(language, "DxfReferenceExport.NoticeSpline"))
				.append('\n').append(text(language, "DxfReferenceExport.NoticeSidecar"));
		return text.toString();
	}

	/**
	 * @param violations exceeded conditions of the experimental AutoCAD envelope
	 * @return the warning of {@code cedg-reference-export/v1} section 12.4 item 4 with the
	 *         exceeded conditions
	 */
	static String envelopeText(List<DxfReferenceAutoCadEnvelope.Violation> violations) {
		return envelopeText(violations, "en");
	}

	/**
	 * PRE-G9B-MAINT-INTEROP-UX-R1: the warning of section 12.4 item 4 rendered in the product
	 * language. The code and the exceeded conditions are unchanged; in English the text is
	 * that of {@link DxfReferenceAutoCadEnvelope#message(List)}, which the sidecar keeps.
	 *
	 * @param violations exceeded conditions of the experimental AutoCAD envelope
	 * @param language product language
	 * @return the warning with the exceeded conditions
	 */
	static String envelopeText(List<DxfReferenceAutoCadEnvelope.Violation> violations,
			String language) {
		StringBuilder text = new StringBuilder(
				DxfReferenceExportDiagnostic.Code.AUTOCAD_ENVELOPE_EXCEEDED.name()).append(" (");
		for (int i = 0; i < violations.size(); i++) {
			DxfReferenceAutoCadEnvelope.Violation violation = violations.get(i);
			text.append(i == 0 ? "" : "; ").append(violation.getCondition()).append(' ')
					.append(violation.getFieldKind()).append('[').append(violation.getIndex())
					.append("] = ").append(violation.getValue());
		}
		return text.append("): ").append(envelopeMessage(violations, language)).toString();
	}

	/**
	 * @param violations exceeded conditions
	 * @param language product language
	 * @return the localized text of {@link DxfReferenceAutoCadEnvelope#message(List)}; in
	 *         English that method itself, the single source of the text the sidecar keeps
	 */
	static String envelopeMessage(List<DxfReferenceAutoCadEnvelope.Violation> violations,
			String language) {
		if (!"es".equals(language)) {
			return DxfReferenceAutoCadEnvelope.message(violations);
		}
		StringBuilder text = new StringBuilder(text(language,
				"DxfReferenceExport.Envelope.Warning"));
		for (DxfReferenceAutoCadEnvelope.Violation violation : violations) {
			DxfReferenceAutoCadEnvelope.Condition condition = violation.getCondition();
			if (condition == DxfReferenceAutoCadEnvelope.Condition.CLOSURE_GAP_BELOW_ENVELOPE
					|| condition
					== DxfReferenceAutoCadEnvelope.Condition.RELATIVE_SPAN_BELOW_ENVELOPE) {
				text.append(' ').append(text(language,
						"DxfReferenceExport.Envelope.Risk." + condition.name()));
			}
		}
		return text.toString();
	}

	/**
	 * @param state resolved state
	 * @return the label of section 11
	 */
	static String stateLabel(DxfReferenceResolver.State state) {
		return stateLabel(state, "en");
	}

	/**
	 * @param state resolved state
	 * @param language product language
	 * @return the label of section 11, the same as the reference manager's state
	 */
	static String stateLabel(DxfReferenceResolver.State state, String language) {
		// an underlying state is never USER_CHOICE; it keeps the previous default label
		DxfReferenceResolver.State shown = state == DxfReferenceResolver.State.USER_CHOICE
				? DxfReferenceResolver.State.NO_CEDG_REPRESENTATION : state;
		return text(language, "DxfConversion.State." + shown.name());
	}

	/**
	 * PRE-G9B-MAINT-INTEROP-UX-R1: a text of the product profile ({@code localized_text}) with
	 * its {@code %0}, {@code %1}... arguments, as {@code AppGeoCeDG.layerText}.
	 *
	 * @param language product language; any language but Spanish reads English
	 * @param key text key
	 * @param arguments arguments
	 * @return the text
	 */
	static String text(String language, String key, Object... arguments) {
		String text = GeoCeDGProfile.getText(key, language);
		for (int i = 0; i < arguments.length && i < 10; i++) {
			text = text.replace("%" + i, String.valueOf(arguments[i]));
		}
		return text;
	}

	private static String english(String key) {
		return text("en", key);
	}

	private String language() {
		return app.getLocale().getLanguage();
	}

	/**
	 * @param stored stored reference
	 * @return the user's name, or the name derived from provenance (never an identity)
	 */
	static String referenceName(DxfStoredReference stored) {
		return GeoCeDGDxfReferenceText.displayName(stored);
	}

	/**
	 * @param resolution resolution of every stored reference
	 * @return the one line of section 11: how many are included and how many are already
	 *         represented and not duplicated
	 */
	static String referencesSummary(DxfReferenceResolver.Result resolution) {
		return referencesSummary(resolution, "en");
	}

	/**
	 * @param resolution resolution of every stored reference
	 * @param language product language
	 * @return the one line of section 11 in the product language
	 */
	static String referencesSummary(DxfReferenceResolver.Result resolution, String language) {
		int included = 0;
		int represented = 0;
		for (DxfReferenceResolver.Resolution reference : resolution.getResolutions()) {
			if (reference.isIncluded()) {
				included++;
			} else if (reference.getUnderlyingState().isRepresented()) {
				represented++;
			}
		}
		return text(language, "DxfReferenceExport.Summary", included, represented);
	}

	/**
	 * The reference part of the request dialog: present only when the document has
	 * references; its toggles apply to the operation (decision RX-D10).
	 */
	private final class ReferenceOption {
		private final String language = language();
		private final JCheckBox include = new JCheckBox(
				text(language, "DxfReferenceExport.Include"), false);
		private final JLabel summary = new JLabel();
		private final JButton review = new JButton(text(language, "DxfReferenceExport.Review"));
		private final Map<DxfReferenceId, Boolean> choices = new LinkedHashMap<>();

		private ReferenceOption(JPanel panel) {
			include.setName(INCLUDE_REFERENCES_NAME);
			summary.setName(REFERENCES_SUMMARY_NAME);
			review.setName(REVIEW_REFERENCES_NAME);
			panel.add(new JLabel(text(language, "DxfReferenceExport.Option")));
			panel.add(include);
			panel.add(summary);
			panel.add(review);
			JLabel spline = new JLabel(text(language, "DxfReferenceExport.NoticeSpline"));
			JLabel sidecar = new JLabel(text(language, "DxfReferenceExport.NoticeSidecar"));
			panel.add(spline);
			panel.add(sidecar);
			include.addItemListener(event -> refresh(spline, sidecar));
			review.addActionListener(event -> {
				review(panel);
				refresh(spline, sidecar);
			});
			refresh(spline, sidecar);
		}

		private void refresh(JLabel spline, JLabel sidecar) {
			boolean on = include.isSelected();
			summary.setVisible(on);
			review.setVisible(on);
			spline.setVisible(on);
			sidecar.setVisible(on);
			if (on) {
				summary.setText(referencesSummary(resolve(choices), language));
			}
		}

		private DxfReferenceResolver.Result resolve(Map<DxfReferenceId, Boolean> operation) {
			return DxfReferenceResolver.resolve(referenceStore.snapshot(),
					DxfReferenceResolver.observe(app.getKernel().getConstruction()),
					operation);
		}

		private void review(Component parent) {
			final DxfReferenceResolver.Result defaults = resolve(null);
			DxfReferenceResolver.Result current = resolve(choices);
			String[] columns = new String[5];
			String[] columnKeys = {"Name", "Nature", "State", "Include", "Notes"};
			for (int i = 0; i < columns.length; i++) {
				columns[i] = text(language, "DxfReferenceExport.Column." + columnKeys[i]);
			}
			DefaultTableModel model = new DefaultTableModel(columns, 0) {
				private static final long serialVersionUID = 1L;

				@Override
				public Class<?> getColumnClass(int column) {
					return column == 3 ? Boolean.class : String.class;
				}

				@Override
				public boolean isCellEditable(int row, int column) {
					return column == 3;
				}
			};
			boolean modifiedNotice = false;
			List<String> envelopeNotices = new ArrayList<>();
			for (DxfReferenceResolver.Resolution resolution : current.getResolutions()) {
				DxfStoredReference stored = resolution.getReference();
				String notes = resolution.getSameDataReferenceIds().isEmpty() ? ""
						: text(language, "DxfReferenceExport.SameData", String.join(", ",
								resolution.getSameDataReferenceIds()));
				List<DxfReferenceAutoCadEnvelope.Violation> violations =
						DxfReferenceAutoCadEnvelope.check(stored.reference().data());
				if (!violations.isEmpty()) {
					// section 12.4 item 4: non-blocking, the Include default is unchanged
					notes = (notes.isEmpty() ? "" : notes + "; ")
							+ text(language, "DxfReferenceExport.OutsideEnvelope");
					envelopeNotices.add(referenceName(stored) + ": "
							+ envelopeText(violations, language));
				}
				if (resolution.getUnderlyingState()
						== DxfReferenceResolver.State.RELATED_CONSTRUCTION_MODIFIED) {
					modifiedNotice = true;
				}
				model.addRow(new Object[] {referenceName(stored),
					stored.reference().nature().name(),
					stateLabel(resolution.getUnderlyingState(), language), resolution.isIncluded(),
					notes});
			}
			JTable table = new JTable(model);
			table.setName("geocedg.dxf.references.table");
			List<Object> content = new ArrayList<>();
			content.add(new JScrollPane(table));
			if (modifiedNotice) {
				content.add(text(language, "DxfReferenceExport.ModifiedNotice"));
			}
			if (!envelopeNotices.isEmpty()) {
				content.add(new DxfReportPane(String.join("\n", envelopeNotices), 6, 72));
			}
			content.add(text(language, "DxfReferenceExport.ChoicesNotice"));
			if (JOptionPane.showConfirmDialog(parent, content.toArray(),
					text(language, "DxfReferenceExport.ReviewTitle"),
					JOptionPane.OK_CANCEL_OPTION,
					JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
				return;
			}
			if (table.isEditing()) {
				table.getCellEditor().stopCellEditing();
			}
			choices.clear();
			List<DxfReferenceResolver.Resolution> rows = defaults.getResolutions();
			for (int row = 0; row < rows.size(); row++) {
				boolean chosen = Boolean.TRUE.equals(model.getValueAt(row, 3));
				if (chosen != rows.get(row).isIncluded()) {
					choices.put(rows.get(row).getReference().id(), chosen);
				}
			}
		}

		private DxfReferenceExportRequest request() {
			if (!include.isSelected()) {
				return null;
			}
			return DxfReferenceExportRequest.of(referenceStore,
					app.getKernel().getConstruction(), choices,
					GeoCeDGDxfReferencePainter.REFERENCE_COLOR.getARGB() & 0xffffff);
		}
	}
}
