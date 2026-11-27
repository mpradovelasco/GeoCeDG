/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.awt.Image;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

import org.geocedg.common.main.feature.RuntimeFeatureService;
import org.geocedg.desktop.GeoCeDGProfile.ActionDefinition;
import org.geocedg.desktop.resources.GeoCeDGToolImageResource;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.geos.GeoPoint;
import org.geogebra.common.main.App;
import org.geogebra.common.main.OptionType;
import org.geogebra.common.main.settings.AlgebraStyle;
import org.geogebra.desktop.export.pstricks.AsymptoteFrame;
import org.geogebra.desktop.export.pstricks.PgfFrame;
import org.geogebra.desktop.export.pstricks.PstricksFrame;
import org.geogebra.desktop.gui.GuiManagerD;
import org.geogebra.desktop.gui.menubar.GeoGebraMenuBar;
import org.geogebra.desktop.gui.menubar.LoadFileListener;
import org.geogebra.desktop.gui.view.properties.PropertiesViewD;
import org.geogebra.desktop.main.AppD;

/** Host adapters for one declarative action catalog; never a geometry/identity authority. */
public final class GeoCeDGActionRegistry {

	/** Stable action ID carried by all Swing projections. */
	public static final String ACTION_ID = "geocedg.action.id";
	private static final Set<String> TARGETS = Set.of(
			"host.edit.undo", "host.edit.redo", "host.context.animation-toggle",
			"geocedg.result.inspect", "geocedg.result.markers.toggle",
			"geocedg.result.materialize-selected", "geocedg.result.materialize-multiple",
			"geocedg.result.materialize-all", "geocedg.result.auto-materialize-initial.toggle",
			"cedg-dihedral-procedures", "host.view.axes-toggle",
			"host.view.grid-toggle", "geocedg.navigation.zoom-window",
			"geocedg.navigation.zoom-factor-in",
			"geocedg.navigation.zoom-factor-out",
			"host.view.standard-view", "host.view.show-all-objects", "host.document.new",
			"host.document.open", "host.document.open-recent", "host.document.save",
			"host.document.save-as", "host.document.print-preview", "host.document.close",
			"host.view.algebra-input", "host.tools.manage", "host.properties.scripting-tab",
			"cedg.laboratory.legacy", "geocedg.export.dxf.dialog", "host.help.input",
			"host.help.command-list", "geocedg.help.contextual-action", "geocedg.help.user-guide",
			"host.help.keyboard-shortcuts", "geocedg.help.about", "geocedg.classic",
			"geocedg.language.selector", "host.view.construction-protocol",
			"host.view.construction-protocol-navigation",
			"host.preference.global-properties",
			"geocedg.inspect.definition", "geocedg.semantic-curve.inspect-definition",
			"host.preference.algebra-style.VALUE", "host.preference.algebra-style.DESCRIPTION",
			"host.preference.algebra-style.DEFINITION", "host.export.picture",
			"host.export.pstricks", "host.export.pgf", "host.export.asymptote",
			"geocedg.export.area.define-rectangle", "geocedg.export.area.use-export-points",
			"geocedg.export.area.show", "geocedg.export.area.clear",
			"geocedg.export.area.iso-a", "geocedg.export.area.use-iso-a-border",
			"geocedg.document.units", "geocedg.presentation.orientation-cue",
			"geocedg.presentation.control-layout",
			"geocedg.document.insert-file", "geocedg.document.apply-styles",
			"geocedg.document.insert-expert", "geocedg.document.insert-clipboard-image",
			"geocedg.import.dxf-reference", "geocedg.import.dxf-reference-manager");

	private final AppD app;
	private final Map<String, Action> actions = new LinkedHashMap<>();
	private final GeoCeDGNavigationShortcutPreferences navigationShortcuts;
	/** One reusable guide window; reopening after a language change reloads it. */
	private GeoCeDGGuideWindow guideWindow;

	/** @param app GeoCeDG application, not Classic */
	public GeoCeDGActionRegistry(AppD app) {
		this.app = app;
		for (ActionDefinition definition : GeoCeDGProfile.getActions()) {
			if (definition.mode() == null && !TARGETS.contains(definition.target())) {
				throw new IllegalStateException("Unbound profile target " + definition.target());
			}
			Action action = new AbstractAction() {
				private static final long serialVersionUID = 1L;

				@Override
				public void actionPerformed(ActionEvent event) {
					invoke(definition.id(), event);
				}
			};
			action.putValue(ACTION_ID, definition.id());
			GeoCeDGToolImageResource artwork = GeoCeDGToolImageResource
					.forIconKey(definition.iconKey());
			if (artwork != null) {
				Image image = artwork.renderImage();
				if (image != null) {
					action.putValue(Action.SMALL_ICON,
							app.getImageManager().getResponsiveScaledIcon(image, 20));
					action.putValue(Action.LARGE_ICON_KEY,
							app.getImageManager().getResponsiveScaledIcon(image, 32));
				}
			}
			if ("geocedg.export.dxf.dialog".equals(definition.target())) {
				action.putValue(Action.ACCELERATOR_KEY, GeoCeDGMenuBar.DXF_ACTION_ACCELERATOR);
			}
			actions.put(definition.id(), action);
		}
		navigationShortcuts = new GeoCeDGNavigationShortcutPreferences(this);
		controller().addZoomWindowStateListener(event ->
				setZoomWindowSelected(Boolean.TRUE.equals(event.getNewValue())));
		refresh();
	}

	AppD getApp() {
		return app;
	}

	GeoCeDGNavigationShortcutPreferences getNavigationShortcuts() {
		return navigationShortcuts;
	}

	/**
	 * @param id stable action ID
	 * @return shared Swing action
	 */
	public Action get(String id) {
		Action result = actions.get(id);
		if (result == null) {
			throw new IllegalArgumentException("Unknown profile action " + id);
		}
		return result;
	}

	/** @return exact stable catalog IDs */
	public Set<String> ids() {
		return Set.copyOf(actions.keySet());
	}

	boolean isMenuActionVisible(String id) {
		ActionDefinition action = GeoCeDGProfile.getAction(id);
		return !action.features().contains(GeoCeDGExpertReview.FEATURE_ID)
				|| app instanceof AppGeoCeDG geoCeDG && geoCeDG.isExpertInsertionEnabled();
	}

	/** Refresh names, availability and checked state from current host authority. */
	public void refresh() {
		for (ActionDefinition definition : GeoCeDGProfile.getActions()) {
			Action action = get(definition.id());
			String name;
			if (definition.presentationNameKey() != null) {
				name = text(definition.presentationNameKey());
			} else {
				name = definition.mode() == null ? text(definition.textKey() + ".name")
						: app.getToolName(definition.mode());
			}
			String reason = unavailableReason(definition);
			String shortHelp = definition.mode() == null
					? text(definition.textKey() + ".short_help")
					: app.getToolHelp(definition.mode());
			String longHelp = definition.mode() == null
					? text(definition.textKey() + ".long_help") : GeoCeDGTooltips.plain(shortHelp);
			action.putValue(Action.NAME, name);
			// A tool help with explicit line breaks is shown as a multi-line tooltip (U2-R1-2).
			action.putValue(Action.SHORT_DESCRIPTION, reason != null ? reason
					: definition.mode() == null ? shortHelp : GeoCeDGTooltips.explicit(shortHelp));
			action.putValue(Action.LONG_DESCRIPTION, longHelp);
			action.setEnabled(reason == null);
			action.putValue(Action.SELECTED_KEY, checked(definition.target()));
		}
	}

	/**
	 * @param id action
	 * @return localized reason or null when currently available
	 */
	public String unavailableReason(String id) {
		return unavailableReason(GeoCeDGProfile.getAction(id));
	}

	private String unavailableReason(ActionDefinition definition) {
		if (app instanceof AppGeoCeDG geoCeDG && geoCeDG.isInsertionIsolated()) {
			// PRE-G9B-R6-plus-F3 P7: only the isolation dialog's exits are available
			return text("Insert.Isolation.Refused");
		}
		if ("gated-g9u2".equals(definition.availability())) {
			return text("GeoCeDG.Workspace.Unavailable.G9U2");
		}
		if (!isMenuActionVisible(definition.id())) {
			return text("Action.Unavailable.Feature");
		}
		if (definition.features().contains(RuntimeFeatureService.LOCUS_V2_FEATURE_ID)
				&& !RuntimeFeatureService.mayCreateLocusV2(app.getKernel().getConstruction())) {
			return text("Action.Unavailable.Feature");
		}
		String target = definition.target();
		if (target.startsWith("geocedg.navigation.zoom-")
				&& app.getActiveEuclidianView() != app.getEuclidianView1()) {
			return text("Action.Unavailable.PrimaryView");
		}
		if (target.startsWith("geocedg.result.materialize-")
				&& !controller().hasEligibleIntersectionSolutions()) {
			return text("Action.Unavailable.Result");
		}
		if ("geocedg.result.materialize-multiple".equals(target)
				&& !controller().hasSelectedIntersectionSolutions(false)) {
			return text("Action.Unavailable.Selection");
		}
		if ((target.contains("inspect.definition") || target.contains("inspect-definition")
				|| "host.properties.scripting-tab".equals(target))
				&& app.getSelectionManager().getSelectedGeos().size() != 1) {
			return text("Action.Unavailable.Selection");
		}
		if ("host.context.animation-toggle".equals(target)
				&& app.getSelectionManager().getSelectedGeos().stream()
				.noneMatch(GeoElement::isAnimatable)) {
			return text("Action.Unavailable.Selection");
		}
		if ("host.document.open-recent".equals(target) && AppD.getFileListSize() == 0) {
			return text("Action.Unavailable.NoFiles");
		}
		if (isIsoAUnitGated(definition) && app instanceof AppGeoCeDG geoCeDG) {
			return geoCeDG.getIsoABorderTool().unavailableReason();
		}
		return null;
	}

	/** The PRE-G9B-R6-plus-E3 actions behind the document-unit gate (DQ-E3-7). */
	private static boolean isIsoAUnitGated(ActionDefinition definition) {
		return "geocedg.export.area.iso-a".equals(definition.target())
				|| (definition.mode() != null
						&& GeoCeDGIsoABorderTool.handles(definition.mode()));
	}

	/**
	 * @param id exact declared action
	 * @param event initiating frontend event
	 */
	public void invoke(String id, ActionEvent event) {
		ActionDefinition definition = GeoCeDGProfile.getAction(id);
		String reason = unavailableReason(definition);
		if (reason != null) {
			if (isIsoAUnitGated(definition) && app instanceof AppGeoCeDG geoCeDG) {
				// the reason with the Document Units route of design section 12
				geoCeDG.getIsoABorderTool().checkUnit();
			} else {
				message(reason);
			}
			return;
		}
		if (definition.mode() != null) {
			if (GeoCeDGIsoABorderTool.handles(definition.mode())
					&& app instanceof AppGeoCeDG geoCeDG && startIsoABorder(geoCeDG)) {
				return;
			}
			app.setActiveView(App.VIEW_EUCLIDIAN);
			app.setMode(definition.mode());
			return;
		}
		execute(definition.target(), event);
		refresh();
	}

	/**
	 * PRE-G9B-R6-plus-E3 ISO A Border menu action: the unit gate first (DQ-E3-7); a
	 * single preselected point is used at once with one undo point, otherwise the
	 * one-shot mode starts and waits for the click.
	 *
	 * @param geoCeDG application
	 * @return whether the action is complete without entering the mode
	 */
	private static boolean startIsoABorder(AppGeoCeDG geoCeDG) {
		if (!geoCeDG.getIsoABorderTool().checkUnit()) {
			return true;
		}
		List<GeoElement> selected = geoCeDG.getSelectionManager().getSelectedGeos();
		if (selected.size() == 1 && selected.get(0) instanceof GeoPoint point) {
			geoCeDG.getSelectionManager().clearSelectedGeos();
			if (geoCeDG.getIsoABorderTool().create(point, false) != null) {
				geoCeDG.storeUndoInfo();
			}
			return true;
		}
		return false;
	}

	private void execute(String target, ActionEvent event) {
		GuiManagerD gui = (GuiManagerD) app.getGuiManager();
		switch (target) {
		case "host.edit.undo":
			gui.getUndoAction().actionPerformed(event);
			break;
		case "host.edit.redo":
			gui.getRedoAction().actionPerformed(event);
			break;
		case "host.context.animation-toggle":
			toggleAnimation();
			break;
		case "geocedg.result.inspect":
			controller().inspectRichResultSelection();
			break;
		case "geocedg.result.markers.toggle":
			controller().setIntersectionMarkersVisible(
				!controller().isIntersectionMarkersVisible());
			break;
		case "geocedg.result.materialize-selected":
			controller().materializeSelectedIntersectionSolution();
			break;
		case "geocedg.result.materialize-multiple":
			controller().materializeSelectedIntersectionSolutions();
			break;
		case "geocedg.result.materialize-all":
			controller().materializeAllEligibleIntersectionSolutions();
			break;
		case "geocedg.result.auto-materialize-initial.toggle":
			controller().setAutoMaterializeIntersectionSolutions(
					!controller().isAutoMaterializeIntersectionSolutions());
			break;
		case "cedg-dihedral-procedures":
			message(text("GeoCeDG.Workspace.Unavailable.G9U2"));
			break;
		case "host.view.axes-toggle":
			gui.getShowAxesAction().actionPerformed(event);
			break;
		case "host.view.grid-toggle":
			gui.getShowGridAction().actionPerformed(event);
			break;
		case "geocedg.navigation.zoom-window":
			activateZoomWindowFromPresentation();
			break;
		case "geocedg.navigation.zoom-factor-in":
			controller().zoomByFactor(navigationShortcuts.getFactor());
			break;
		case "geocedg.navigation.zoom-factor-out":
			controller().zoomByFactor(1 / navigationShortcuts.getFactor());
			break;
		case "host.view.standard-view":
			app.setStandardView();
			break;
		case "host.view.show-all-objects":
			app.setViewShowAllObjects();
			break;
		case "host.document.new":
			app.fileNew();
			break;
		case "host.document.open":
			gui.openFile();
			break;
		case "host.document.open-recent":
			openRecent(event);
			break;
		case "host.document.save":
			gui.save();
			break;
		case "geocedg.document.insert-file":
			((AppGeoCeDG) app).insertFileAction();
			break;
		case "geocedg.document.insert-clipboard-image":
			((AppGeoCeDG) app).insertClipboardImageAction();
			break;
		case "geocedg.document.insert-expert":
			((AppGeoCeDG) app).expertInsertionAction();
			break;
		case "geocedg.document.apply-styles":
			((AppGeoCeDG) app).applyStylesAction();
			break;
		case "host.document.save-as":
			gui.saveAs();
			break;
		case "host.document.print-preview":
			GeoGebraMenuBar.showPrintPreview(app);
			break;
		case "host.document.close":
			app.exit();
			break;
		case "host.view.algebra-input":
			app.setShowAlgebraInput(!app.showAlgebraInput(), true);
			break;
		case "host.tools.manage":
			GeoCeDGUserTools.showManager(app);
			break;
		case "host.properties.scripting-tab":
			app.getDialogManager()
					.showPropertiesDialog(app.getSelectionManager().getSelectedGeos());
			if (!((PropertiesViewD) gui.getPropertiesView()).showScriptingTab()) {
				message(text("Workspace.Scripting"));
			}
			break;
		case "cedg.laboratory.legacy":
			openDiagnostic(true);
			break;
		case "geocedg.export.dxf.dialog":
			new GeoCeDGDxfExportController(app).showExportDialog();
			break;
		case "geocedg.import.dxf-reference":
			// PRE-G9B-MAINT-A-DXF0: read-only session references, never construction objects
			((AppGeoCeDG) app).importDxfReferenceAction();
			break;
		case "geocedg.import.dxf-reference-manager":
			// PRE-G9B-MAINT-INTEROP-UX-R1: the existing manager, with no import and no mutation
			((AppGeoCeDG) app).manageDxfReferencesAction();
			break;
		case "host.export.picture":
			gui.showGraphicExport();
			break;
		case "host.export.pstricks":
			app.newGeoGebraToPstricks(PstricksFrame::new);
			break;
		case "host.export.pgf":
			app.newGeoGebraToPgf(PgfFrame::new);
			break;
		case "host.export.asymptote":
			app.newGeoGebraToAsymptote(AsymptoteFrame::new);
			break;
		case "geocedg.export.area.define-rectangle":
			((AppGeoCeDG) app).defineManualExportArea();
			break;
		case "geocedg.export.area.use-export-points":
			if (!((AppGeoCeDG) app).useExportPointsArea()) {
				message(text("ExportArea.ExportPointsUnavailable"));
			}
			break;
		case "geocedg.export.area.show":
			((AppGeoCeDG) app).toggleExportAreaOverlay();
			break;
		case "geocedg.presentation.orientation-cue":
			((AppGeoCeDG) app).toggleOrientationCue();
			break;
		case "geocedg.presentation.control-layout":
			((AppGeoCeDG) app).openControlLayout();
			break;
		case "geocedg.export.area.clear":
			((AppGeoCeDG) app).clearExportArea();
			break;
		case "geocedg.export.area.iso-a":
			((AppGeoCeDG) app).defineIsoASelection();
			break;
		case "geocedg.export.area.use-iso-a-border":
			((AppGeoCeDG) app).useSelectedIsoABorder();
			break;
		case "geocedg.document.units":
			((AppGeoCeDG) app).editDocumentUnits();
			break;
		case "host.help.input":
		case "host.help.command-list":
			app.setShowAlgebraInput(true, true);
			gui.getInputHelpPanel();
			app.setShowInputHelpPanel(true);
			break;
		case "geocedg.help.contextual-action":
			if (GeoCeDGSplineV2Authoring.handles(app.getMode())) {
				// AppGeoCeDG selects the existing SplineV2 syntax in this Input Help.
				app.setShowAlgebraInput(true, true);
				gui.getInputHelpPanel();
				app.setShowInputHelpPanel(true);
			}
			message(app.getToolName(app.getMode()) + "\n" + app.getToolHelp(app.getMode()));
			break;
		case "geocedg.help.user-guide":
			showUserGuide();
			break;
		case "host.help.keyboard-shortcuts":
			message(text("Workspace.Shortcuts"));
			break;
		case "geocedg.help.about":
			// the same read-only text dialog, sized for the PM-7 content
			showReadOnlyText(aboutText(), 22, 64);
			break;
		case "geocedg.classic":
			openDiagnostic(false);
			break;
		case "geocedg.language.selector":
			chooseLanguage();
			break;
		case "host.view.construction-protocol":
			toggleView(App.VIEW_CONSTRUCTION_PROTOCOL);
			break;
		case "host.view.construction-protocol-navigation":
			app.toggleShowConstructionProtocolNavigation(App.VIEW_EUCLIDIAN);
			break;
		case "host.preference.global-properties":
			app.getDialogManager().showPropertiesDialog(OptionType.GLOBAL, null);
			break;
		case "geocedg.inspect.definition":
		case "geocedg.semantic-curve.inspect-definition":
			GeoCeDGDefinitionInspector.show(app,
					app.getSelectionManager().getSelectedGeos().get(0));
			break;
		case "host.preference.algebra-style.VALUE":
			setAlgebraStyle(AlgebraStyle.VALUE);
			break;
		case "host.preference.algebra-style.DESCRIPTION":
			setAlgebraStyle(AlgebraStyle.DESCRIPTION);
			break;
		case "host.preference.algebra-style.DEFINITION":
			setAlgebraStyle(AlgebraStyle.DEFINITION);
			break;
		default:
			throw new IllegalStateException("Unbound action target " + target);
		}
	}

	private void activateZoomWindowFromPresentation() {
		GeoCeDGEuclidianController activeController = controller();
		// Presentation focus makes the preceding canvas cursor context stale. The
		// controller establishes Move first and then arms synchronously, so its own
		// preparation cannot later cancel the interactive tool.
		activeController.invalidateNavigationCursorContext();
		activeController.activateZoomWindow();
	}

	private void setZoomWindowSelected(boolean selected) {
		Action action = actions.get("navigation.zoom-window");
		if (action != null) {
			action.putValue(Action.SELECTED_KEY, selected);
		}
	}

	private Boolean checked(String target) {
		switch (target) {
		case "host.view.axes-toggle":
			return app.getEuclidianView1().getShowXaxis();
		case "host.view.grid-toggle":
			return app.getEuclidianView1().getShowGrid();
		case "host.view.algebra-input":
			return app.showAlgebraInput();
		case "host.view.construction-protocol":
			return app.getGuiManager().showView(App.VIEW_CONSTRUCTION_PROTOCOL);
		case "host.view.construction-protocol-navigation":
			return app.showConsProtNavigation(App.VIEW_EUCLIDIAN);
		case "geocedg.result.markers.toggle":
			return controller().isIntersectionMarkersVisible();
		case "geocedg.result.auto-materialize-initial.toggle":
			return controller().isAutoMaterializeIntersectionSolutions();
		case "geocedg.navigation.zoom-window":
			return controller().isZoomWindowActive();
		case "geocedg.export.area.show":
			return ((AppGeoCeDG) app).isExportAreaOverlayShown();
		case "geocedg.presentation.orientation-cue":
			return ((AppGeoCeDG) app).isOrientationCueShown();
		case "host.preference.algebra-style.VALUE":
			return app.getSettings().getAlgebra().getStyle() == AlgebraStyle.VALUE;
		case "host.preference.algebra-style.DESCRIPTION":
			return app.getSettings().getAlgebra().getStyle() == AlgebraStyle.DESCRIPTION;
		case "host.preference.algebra-style.DEFINITION":
			return app.getSettings().getAlgebra().getStyle() == AlgebraStyle.DEFINITION;
		default:
			return null;
		}
	}

	private void toggleView(int id) {
		app.getGuiManager().setShowView(!app.getGuiManager().showView(id), id);
	}

	private void setAlgebraStyle(AlgebraStyle style) {
		app.getSettings().getAlgebra().setStyle(style);
	}

	private void toggleAnimation() {
		for (GeoElement geo : app.getSelectionManager().getSelectedGeos()) {
			if (geo.isAnimatable()) {
				geo.setAnimating(!geo.isAnimating());
			}
		}
		app.getKernel().getAnimationManager().startAnimation();
		app.storeUndoInfo();
	}

	private void chooseLanguage() {
		Object choice = JOptionPane.showInputDialog(app.getMainComponent(),
				text("Menu.Help"), "GeoCeDG", JOptionPane.PLAIN_MESSAGE, null,
				new String[] {"English", "Espa\u00f1ol"},
				"es".equals(app.getLocale().getLanguage()) ? "Espa\u00f1ol" : "English");
		if (choice != null) {
			// PRE-G9B-R5-B-R1: the host language change, not the bare locale setter, so that
			// labels, Input Help and the command tables change language together. The
			// document content does not change, so an unmodified document stays saved.
			boolean saved = app.isSaved();
			app.setLanguage("Espa\u00f1ol".equals(choice) ? new Locale("es") : Locale.ENGLISH);
			if (saved) {
				app.setSaved();
			}
		}
	}

	private void openRecent(ActionEvent event) {
		List<File> files = new ArrayList<>();
		for (int i = 0; i < AppD.getFileListSize(); i++) {
			File file = AppD.getFromFileList(i);
			if (file != null) {
				files.add(file);
			}
		}
		Object choice = JOptionPane.showInputDialog(app.getMainComponent(),
				text("Menu.File"), "GeoCeDG", JOptionPane.PLAIN_MESSAGE, null,
				files.toArray(), files.isEmpty() ? null : files.get(0));
		if (choice instanceof File) {
			new LoadFileListener(app, (File) choice).actionPerformed(event);
		}
	}

	private void openDiagnostic(boolean laboratory) {
		File resource = null;
		if (laboratory) {
			JFileChooser chooser = new JFileChooser();
			chooser.setDialogTitle(text("Workspace.Laboratory"));
			chooser.setAcceptAllFileFilterUsed(false);
			chooser.setFileFilter(new FileNameExtensionFilter("GGB / GGT", "ggb", "ggt"));
			if (chooser.showOpenDialog(app.getMainComponent()) != JFileChooser.APPROVE_OPTION) {
				return;
			}
			resource = chooser.getSelectedFile();
			if (JOptionPane.showConfirmDialog(app.getMainComponent(),
					text("Workspace.LaboratoryWarning"), text("Workspace.Laboratory"),
					JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
				return;
			}
		}
		launchDiagnostic(laboratory, resource);
	}

	/**
	 * Starts the separate diagnostic Classic process (PRE-G9B-R6-plus-E1-X1). The
	 * active document is never passed; the only resource is the explicit file of
	 * the Laboratory, validated before anything is started.
	 *
	 * @param laboratory true for the Legacy laboratory, false for Open Classic
	 * @param resource explicit user-selected GGB/GGT file, or null
	 */
	void launchDiagnostic(boolean laboratory, File resource) {
		try {
			Path preferences = GeoCeDGClassicDiagnosticLaunch.preferences(
					GeoCeDG.getDefaultPreferencesFile().getParent(), laboratory);
			Files.createDirectories(preferences.getParent());
			GeoCeDGClassicDiagnosticLaunch.processBuilder(
					GeoCeDGClassicDiagnosticLaunch.command(
							GeoCeDGClassicDiagnosticLaunch.Environment.current(),
							preferences, resource)).start();
		} catch (IOException exception) {
			message(text("Action.Unavailable.Failed") + "\n" + exception.getMessage());
		}
	}

	/**
	 * Presentation-only selection of the packaged user-guide edition. English is
	 * the declared product fallback, so any language other than Spanish reads the
	 * English edition. This chooses a document; it never touches the kernel,
	 * geometry, dependency graph, serialization or semantic identity.
	 *
	 * @param language active product language
	 * @return packaged resource path of the matching guide edition
	 */
	static String userGuideResource(String language) {
		return "/org/geocedg/desktop/geocedg_user_guide_"
				+ ("es".equals(language) ? "es" : "en") + ".md";
	}

	/**
	 * Reads the packaged edition selected by the active product language.
	 *
	 * @param language active product language
	 * @return the tracked Markdown source of that edition
	 * @throws IOException if the guide is not packaged or cannot be read
	 */
	static String readUserGuide(String language) throws IOException {
		String resource = userGuideResource(language);
		try (InputStream stream =
				GeoCeDGActionRegistry.class.getResourceAsStream(resource)) {
			if (stream == null) {
				throw new IOException("Packaged GeoCeDG guide is missing: " + resource);
			}
			return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	private void showUserGuide() {
		try {
			String language = app.getLocale().getLanguage();
			String markdown = readUserGuide(language);
			if (guideWindow == null) {
				guideWindow = new GeoCeDGGuideWindow(app.getMainComponent(),
						app.getPlainFont());
			}
			String title = GeoCeDGGuideRenderer.title(markdown);
			// One parse yields the document and the navigation outline it derives.
			guideWindow.show(GeoCeDGGuideRenderer.render(markdown),
					title.isEmpty() ? text("geocedg.help.UserGuide.name") : title, language);
		} catch (IOException exception) {
			message(text("Action.Unavailable.Failed") + "\n" + exception.getMessage());
		}
	}

	private GeoCeDGEuclidianController controller() {
		return (GeoCeDGEuclidianController) app.getEuclidianView1().getEuclidianController();
	}

	String text(String key) {
		return GeoCeDGProfile.getText(key, app.getLocale().getLanguage());
	}

	/** PRE-G9B-R6-plus-G (PM-6, PM-7): GeoCeDG-owned About content; Classic keeps its own. */
	String aboutText() {
		return GeoCeDGAboutText.compose(app.getLocale().getLanguage(),
				GeoCeDGProductInfo.provenance(), GeoCeDGDistributionCondition.current());
	}

	private void message(String text) {
		showReadOnlyText(text, 8, 54);
	}

	private void showReadOnlyText(String text, int rows, int columns) {
		JTextArea area = new JTextArea(text, rows, columns);
		area.setEditable(false);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setFont(app.getPlainFont());
		area.setCaretPosition(0);
		JScrollPane scroll = new JScrollPane(area);
		scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		JOptionPane.showMessageDialog(app.getMainComponent(), scroll,
				GeoCeDGProductInfo.applicationTitle(), JOptionPane.INFORMATION_MESSAGE);
	}
}
