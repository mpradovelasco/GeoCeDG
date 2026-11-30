/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JFrame;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import org.geocedg.common.export.PhysicalExportScale;
import org.geocedg.common.importer.dxf.DxfReferenceStoreException;
import org.geocedg.common.importer.dxf.DxfReferenceStoreHost;
import org.geocedg.common.importer.dxf.DxfReferenceStorePolicy;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.kernel.bspline.BSplineContractException;
import org.geocedg.common.kernel.layers.HiddenLayerMetadataException;
import org.geocedg.common.kernel.layers.HiddenLayerSet;
import org.geocedg.common.kernel.locus.constructive.AuthorityPolicyAdoption;
import org.geocedg.common.kernel.sheet.AlgoIsoABorder;
import org.geocedg.common.kernel.sheet.IsoASheet;
import org.geocedg.common.kernel.units.DocumentUnitSystem;
import org.geocedg.common.kernel.units.UnitDocumentOperations;
import org.geocedg.common.kernel.units.UnitMetadataException;
import org.geocedg.common.kernel.units.UnitState;
import org.geocedg.common.kernel.units.UnitToken;
import org.geocedg.common.main.feature.RuntimeFeatureService;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geocedg.desktop.export.DrawingScale;
import org.geocedg.desktop.export.DrawingScaleHolder;
import org.geocedg.desktop.export.ExportArea;
import org.geocedg.desktop.export.ExportAreaSession;
import org.geocedg.desktop.export.ExportAreaUnavailableException;
import org.geocedg.desktop.export.ExportPresentationOverlay;
import org.geocedg.desktop.export.ExportScalePresentation;
import org.geocedg.desktop.export.ExportViewport;
import org.geocedg.desktop.export.GeoCeDGGeoGebraToAsymptote;
import org.geocedg.desktop.export.GeoCeDGGeoGebraToPgf;
import org.geocedg.desktop.export.GeoCeDGGeoGebraToPstricks;
import org.geocedg.desktop.export.PictureExportRoute;
import org.geocedg.desktop.export.PictureExportService;
import org.geocedg.desktop.resources.GeoCeDGBrandingResource;
import org.geogebra.common.awt.GBufferedImage;
import org.geogebra.common.awt.GColor;
import org.geogebra.common.awt.GGraphics2D;
import org.geogebra.common.awt.MyImage;
import org.geogebra.common.euclidian.EuclidianController;
import org.geogebra.common.euclidian.EuclidianView;
import org.geogebra.common.export.pstricks.GeoGebraExport;
import org.geogebra.common.io.layout.Perspective;
import org.geogebra.common.kernel.Construction;
import org.geogebra.common.kernel.Kernel;
import org.geogebra.common.kernel.ModeSetter;
import org.geogebra.common.kernel.commands.Commands;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.geos.GeoPoint;
import org.geogebra.common.main.App;
import org.geogebra.common.main.AppConfig;
import org.geogebra.common.main.MyError.Errors;
import org.geogebra.common.main.OptionType;
import org.geogebra.common.main.settings.FontSettings;
import org.geogebra.common.plugin.Event;
import org.geogebra.common.plugin.EventDispatcher;
import org.geogebra.common.plugin.ScriptManager;
import org.geogebra.common.util.AsyncOperation;
import org.geogebra.common.util.FileExtensions;
import org.geogebra.common.util.debug.Log;
import org.geogebra.desktop.CommandLineArguments;
import org.geogebra.desktop.awt.GBufferedImageD;
import org.geogebra.desktop.export.pstricks.ExportGraphicsFactoryD;
import org.geogebra.desktop.geogebra3D.App3D;
import org.geogebra.desktop.gui.GuiManagerD;
import org.geogebra.desktop.gui.MyImageD;
import org.geogebra.desktop.gui.app.GeoGebraFrame;
import org.geogebra.desktop.gui.dialog.options.OptionPanelD;
import org.geogebra.desktop.gui.inputbar.AlgebraInputD;
import org.geogebra.desktop.gui.inputbar.InputBarHelpPanelD;
import org.geogebra.desktop.gui.menubar.GeoGebraMenuBar;
import org.geogebra.desktop.gui.util.ImageSelection;
import org.geogebra.desktop.gui.view.consprotocol.ConstructionProtocolNavigationD;
import org.geogebra.desktop.gui.view.consprotocol.ConstructionProtocolViewD;
import org.geogebra.desktop.main.AppD;
import org.geogebra.desktop.main.AppD.UpstreamExportEntry;
import org.geogebra.desktop.main.GeoGebraPortablePreferences;
import org.geogebra.desktop.main.GeoGebraPreferencesD;
import org.geogebra.desktop.main.GlobalKeyDispatcherD;
import org.geogebra.desktop.main.undo.UndoManagerD;
import org.geogebra.desktop.plugin.ScriptManagerD;
import org.geogebra.desktop.util.CopyPasteD;
import org.geogebra.editor.share.util.KeyCodes;

/**
 * Desktop application instance bound to the GeoCeDG product profile.
 */
public final class AppGeoCeDG extends App3D implements DrawingScaleHolder,
		DxfReferenceStoreHost {
	private static final Pattern TEXT_ARGUMENT = Pattern.compile("%[0-9]");

	private GeoCeDGPresentationPreferences presentationPreferences;
	private GeoCeDGThemePreference themePreference;
	/**
	 * PRE-G9B-R6-plus-A-1 session layer state. Views created inside the host
	 * constructor may create it early (no field initializer), but it takes part
	 * in object creation only once the product constructor has finished.
	 */
	private GeoCeDGLayerWorkspace layerWorkspace;
	private boolean layerWorkspaceActive;
	/**
	 * PRE-G9B-R6-plus-A-2 (DQ-A2-6): hidden set reported by the last completed document
	 * parse, committed only by a document transition. A startup file is parsed inside
	 * the host constructor, so these fields have no initializer.
	 */
	private HiddenLayerSet parsedHiddenLayers;
	private boolean documentTransitionCommitted;
	private GeoCeDGStatusBar statusBar;
	/** PRE-G9B-R6-plus-F2-R1 activation behaviour; lazy (host constructor first). */
	private GeoCeDGToolActivation toolActivation;
	private GeoCeDGWorkingLayerChooser layerChooser;
	/**
	 * PRE-G9B-R6-plus-B session export area and the single picture service; created
	 * lazily because views created inside the host constructor may paint first.
	 */
	private ExportAreaSession exportAreaSession;
	private GeoCeDGDxfReferenceSession dxfReferenceSession;
	private GeoCeDGDxfReferenceImport dxfReferenceImport;
	private GeoCeDGDxfConversion dxfConversion;
	/**
	 * PRE-G9B-MAINT-A-DXF0-RC (cedg-reference-store/v1 section 7.1): the store prepared by the
	 * last successful document archive read, installed only by a committed document
	 * transition. A startup file is read inside the host constructor, so these fields have
	 * no initializer.
	 */
	private DxfReferenceStoreSnapshot preparedReferenceStore;
	private boolean archiveBytesRoute;
	private boolean apiDocumentParseCompleted;

	private PictureExportService pictureExportService;
	private GeoCeDGExportAreaPrompt exportAreaPrompt = GeoCeDGExportAreaPrompt.dialog();
	private GeoCeDGIsoABorderPrompt isoABorderPrompt = GeoCeDGIsoABorderPrompt.swing();
	private GeoCeDGIsoABorderTool isoABorderTool;
	private Runnable dxfShortcutAction = () -> runProfileAction("export.dxf-2d");
	/**
	 * PRE-G9B-R6-plus-D1: whether the host constructor left a blank document. It is set
	 * inside the host constructor, so it has no field initializer.
	 */
	private boolean blankStartupDocument;
	private boolean documentUnitsActive;
	private boolean insideFileNew;
	private boolean clearedInFileNew;
	private GeoCeDGCopyPaste unitCopyPaste;
	private GeoCeDGDocumentUnitsPrompt documentUnitsPrompt = GeoCeDGDocumentUnitsPrompt.dialog();
	private GeoCeDGConstructiveAdoptionPrompt constructiveAdoptionPrompt =
			GeoCeDGConstructiveAdoptionPrompt.dialog();
	private Consumer<String> unitLoadErrorSink;
	/**
	 * PRE-G9B-R6-plus-C (DQ-C7) session engineering drawing scale of this window;
	 * null means 1:1. It is reset only at the successful-transition events E1-E6,
	 * which may run inside the host constructor, so it has no field initializer.
	 */
	private DrawingScale drawingScale;
	private ArrayList<Runnable> drawingScaleListeners;
	private boolean apiDocumentReplacement;
	/**
	 * PRE-G9B-R6-plus-G-R1: whether a GeoCeDG Open route (loadExistingFile,
	 * loadXML(String), loadBase64File) is running, and whether its transition has
	 * already reset the document session. No field initializer: the host constructor
	 * may load a startup file first.
	 */
	private boolean openRouteRunning;
	private boolean documentSessionReset;
	private GeoCeDGExportScalePresentation exportScalePresentation;
	/**
	 * PRE-G9B-R6-plus-F1 orientation-cue user preference and the controls that show it;
	 * created lazily because views created inside the host constructor may paint first.
	 */
	private GeoCeDGOrientationCuePreference orientationCuePreference;
	private ArrayList<Runnable> orientationCueListeners;
	/**
	 * PRE-G9B-R6-plus-F3: whether this instance is a hidden Insert File / Apply Styles
	 * helper (never published to the recent-file list), and the lazily created
	 * operations of a document window. No field initializer: the host constructor runs
	 * first.
	 */
	private boolean insertionHelper;
	/** PRE-G9B-R6-plus-F3-R1: the application window that was active before this helper */
	private GeoGebraFrame activeWindowBeforeHelper;
	private GeoCeDGDocumentInsertion documentInsertion;
	private GeoCeDGClipboardImageInsertion clipboardImageInsertion;
	// No initializer: the inherited App constructor can create the script manager.
	private volatile ClipboardLibraryScope clipboardLibraryRecovery;
	private GeoCeDGStyleApplication styleApplication;
	private GeoCeDGInsertionIsolation insertionIsolation;
	private GeoCeDGInsertionSourceChooser insertionSourceChooser;
	private Consumer<String> insertionMessageSink;
	private boolean expertInsertionEnabled;
	private GeoCeDGExpertSaveState expertSaveState;

	/**
	 * @param args command line arguments
	 * @param frame product frame
	 */
	public AppGeoCeDG(CommandLineArguments args, JFrame frame) {
		this(args, frame, createConfig(args));
	}

	private AppGeoCeDG(CommandLineArguments args, JFrame frame,
			AppConfigGeoCeDG config) {
		super(args, frame, config);
		expertInsertionEnabled = expertInsertionRequested(args);
		bindFeatureService(config);
		initializeLayerWorkspace();
		initializePresentationTheme();
		initializePresentationPreferences();
		initializeDocumentUnits(true);
	}

	/**
	 * @param args command line arguments
	 * @param component parent component
	 */
	public AppGeoCeDG(CommandLineArguments args, Container component) {
		this(args, component, createConfig(args), true);
	}

	private AppGeoCeDG(CommandLineArguments args, Container component,
			AppConfigGeoCeDG config, boolean newDocumentDefaults) {
		super(args, component, config);
		expertInsertionEnabled = expertInsertionRequested(args);
		bindFeatureService(config);
		initializeLayerWorkspace();
		initializePresentationTheme();
		initializePresentationPreferences();
		initializeDocumentUnits(newDocumentDefaults);
	}

	// ----------------------------------------------------- PRE-G9B-R6-plus-D1 units

	private void initializeDocumentUnits(boolean newDocumentDefaults) {
		getKernel().getConstruction().getUnitSystem().addListener(this::unitStateChanged);
		documentUnitsActive = true;
		if (newDocumentDefaults && blankStartupDocument) {
			applyNewDocumentUnitDefaults();
		}
	}

	@Override
	protected void recordStartupDocument(boolean blankDocument) {
		blankStartupDocument = blankDocument;
	}

	/** @return the shared unit-state owner of the document construction */
	DocumentUnitSystem getDocumentUnits() {
		return getKernel().getConstruction().getUnitSystem();
	}

	/**
	 * Applies the new-document defaults to a new blank document (section 10): no undo
	 * point, the document stays saved and the undo baseline includes them. With an
	 * unspecified construction default and the dimension unit suffix shown the state
	 * stays EMPTY and nothing else happens; since unit-system v1.1 the default "suffix
	 * hidden" policy of new documents is applied in the same way.
	 */
	void applyNewDocumentUnitDefaults() {
		if (!documentUnitsActive) {
			return;
		}
		UnitState defaults = new GeoCeDGUnitPreferences().newDocumentState();
		if (defaults.isEmpty() || !getDocumentUnits().replace(defaults)) {
			return;
		}
		if (getKernel().isUndoActive() && getKernel().getConstruction()
				.getUndoManager() instanceof UndoManagerD undo) {
			try (UndoManagerD.PreparedUndoBaseline baseline = undo.prepareUndoBaseline()) {
				undo.commitUndoBaseline(baseline);
			} catch (IOException e) {
				Log.debug("unit defaults: undo baseline not retaken: " + e.getMessage());
			}
		}
		setSaved();
	}

	private void unitStateChanged() {
		if (statusBar == null) {
			return;
		}
		if (SwingUtilities.isEventDispatchThread()) {
			statusBar.updateText();
		} else {
			SwingUtilities.invokeLater(statusBar::updateText);
		}
	}

	/** Opens the single Document Units dialog through its profile action. */
	void openDocumentUnits() {
		if (getGuiManager() instanceof GuiManagerGeoCeDG) {
			runProfileAction("document.units");
		} else {
			editDocumentUnits();
		}
	}

	/**
	 * The {@code document.units} action: one dialog, one validated combined operation,
	 * one undo point when the state changes (sections 4.3 and 7.1).
	 *
	 * @return whether the document state changed
	 */
	boolean editDocumentUnits() {
		UnitState current = getDocumentUnits().getState();
		GeoCeDGDocumentUnits.Request request = documentUnitsPrompt.ask(this,
				GeoCeDGDocumentUnits.fromState(current));
		if (request == null) {
			return false;
		}
		GeoCeDGDocumentUnits.Result result = GeoCeDGDocumentUnits.validate(request, current);
		if (!result.isValid()) {
			JOptionPane.showMessageDialog(getMainComponent(), layerText(result.errorKey),
					layerText("Units.Dialog.Title"), JOptionPane.WARNING_MESSAGE);
			return false;
		}
		return UnitDocumentOperations.commit(this, result.state);
	}

	void setDocumentUnitsPrompt(GeoCeDGDocumentUnitsPrompt prompt) {
		documentUnitsPrompt = prompt;
	}

	/**
	 * PRE-G9B-CU3 explicit adoption event of {@code constructive-authority/v1}
	 * ({@code locus-v2-constructive-authority.md} section 4), offered when a form of
	 * {@code CU3} is refused in a document governed by the legacy policy: the impact report is
	 * computed without applying anything, and only an accepted offer applies the adoption, one
	 * atomic operation. It belongs to the explicit input transaction that offered it, whose
	 * caller stores the one undo point of the transaction.
	 *
	 * @return whether the document is governed by the constructive authority afterwards
	 */
	boolean offerConstructiveAdoption() {
		Construction construction = getKernel().getConstruction();
		if (AuthorityPolicyAdoption.isConstructive(construction)) {
			return true;
		}
		if (!constructiveAdoptionPrompt.ask(this,
				AuthorityPolicyAdoption.report(construction))) {
			return false;
		}
		AuthorityPolicyAdoption.adoptWithinTransaction(construction);
		return true;
	}

	void setConstructiveAdoptionPrompt(GeoCeDGConstructiveAdoptionPrompt prompt) {
		constructiveAdoptionPrompt = prompt;
	}

	@Override
	public CopyPasteD getCopyPaste() {
		if (unitCopyPaste == null) {
			unitCopyPaste = new GeoCeDGCopyPaste(this);
		}
		return unitCopyPaste;
	}

	/**
	 * After a successful paste from this window's buffer: a non-blocking notice when
	 * both documents are physical with different metre factors (section 11). The paste
	 * itself never depends on it.
	 *
	 * @param source provenance of the buffer, or {@code null} when unavailable
	 * @param target target application
	 */
	void unitPasteCompleted(UnitState source, App target) {
		GeoCeDGStatusBar bar = getStatusBar();
		bar.clearPasteNotice();
		UnitState targetState = target.getKernel().getConstruction().getUnitSystem()
				.getState();
		if (source == null || !source.isPhysical() || !targetState.isPhysical()
				|| UnitState.samePhysicalMeaning(source, targetState)) {
			return;
		}
		bar.showPasteNotice(layerText("Units.PasteNotice", describeConstructionUnit(source),
				describeConstructionUnit(targetState)));
	}

	private static String describeConstructionUnit(UnitState state) {
		UnitToken unit = state.effectiveConstructionUnit();
		return unit == UnitToken.USM ? state.symbolOf(unit) + " (1 usm = "
				+ state.getUsm().canonicalFactor() + " m)" : unit.token();
	}

	@Override
	protected void showDocumentLoadFailure(String fileName, Throwable failure) {
		String message = metadataLoadErrorText(failure, fileName);
		if (message == null) {
			super.showDocumentLoadFailure(fileName, failure);
			return;
		}
		showUnitLoadError(message);
	}

	@Override
	protected void showXMLLoadFailure(Exception failure) {
		String message = metadataLoadErrorText(failure,
				layerText("Units.LoadError.Document"));
		if (message == null) {
			super.showXMLLoadFailure(failure);
			return;
		}
		showUnitLoadError(message);
	}

	/**
	 * @param failure load failure
	 * @param documentName file or document name
	 * @return the localized message naming a fail-closed unit (DQ-D1-4) or hidden-layer
	 *         (DQ-A2-4) metadata defect, or null for any other failure
	 */
	private String metadataLoadErrorText(Throwable failure, String documentName) {
		// PRE-G9B-MAINT-A-DXF0-RC (cedg-reference-store/v1 section 10): a store rejection
		DxfReferenceStoreException store = DxfReferenceStoreException.find(failure);
		if (store != null) {
			return referenceStoreLoadErrorText(store, documentName);
		}
		UnitMetadataException units = UnitMetadataException.find(failure);
		if (units != null) {
			return unitLoadErrorText(units, documentName);
		}
		// PRE-G9B-MAINT-A2: a BSpline family-contract rejection names its typed cause.
		BSplineContractException bspline = BSplineContractException.find(failure);
		if (bspline != null) {
			return layerText("BSpline.LoadError." + bspline.getCode().name(), documentName);
		}
		HiddenLayerMetadataException layers = HiddenLayerMetadataException.find(failure);
		return layers == null ? null : hiddenLayerLoadErrorText(layers, documentName);
	}

	/**
	 * @param rejection hidden-layer metadata rejection
	 * @param documentName file or document name
	 * @return the localized message naming the defect (DQ-A2-4)
	 */
	String hiddenLayerLoadErrorText(HiddenLayerMetadataException rejection,
			String documentName) {
		return layerText("Workspace.Layer.LoadError." + rejection.getCode().name(), documentName,
				Integer.toString(getLayerWorkspace().getMaxLayer()));
	}

	/**
	 * @param rejection store rejection
	 * @param documentName file or document name
	 * @return the localized message naming the typed cause and, for a budget rejection, the
	 *         required values and how to raise the budget
	 */
	String referenceStoreLoadErrorText(DxfReferenceStoreException rejection,
			String documentName) {
		String message = layerText("DxfReference.LoadError." + rejection.storeCause().name(),
				documentName);
		DxfReferenceStorePolicy policy = rejection.policy();
		if (policy != null) {
			message += "\n" + layerText("DxfReference.LoadError.Budget",
					known(rejection.requiredReferences()), known(rejection.requiredValues()),
					known(rejection.requiredBytes()), Integer.toString(policy.maxReferences()),
					Long.toString(policy.maxValues()), Long.toString(policy.maxEntryBytes()),
					DxfReferenceStorePolicy.CONFIGURATION_KEY);
		}
		return message;
	}

	private static String known(long value) {
		return value < 0 ? "-" : Long.toString(value);
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-RC (decision RC-D6): Insert File never transfers references; an
	 * informative notice states how many were not inserted.
	 *
	 * @param count references of the source document
	 */
	void referencesNotInsertedNotice(int count) {
		if (count <= 0) {
			return;
		}
		GeoCeDGStatusBar bar = getStatusBar();
		String text = layerText("DxfReference.NotInserted", Integer.toString(count));
		String current = bar.pasteNoticeText();
		bar.showPasteNotice(current.isEmpty() ? text : current + " " + text);
	}

	private void showUnitLoadError(String message) {
		if (unitLoadErrorSink != null) {
			unitLoadErrorSink.accept(message);
		} else {
			showErrorDialog(message);
		}
	}

	void setUnitLoadErrorSink(Consumer<String> sink) {
		unitLoadErrorSink = sink;
	}

	/**
	 * @param rejection unit-metadata rejection
	 * @param documentName file or document name
	 * @return the localized message naming the defect (DQ-D1-4)
	 */
	String unitLoadErrorText(UnitMetadataException rejection, String documentName) {
		return layerText("Units.LoadError." + rejection.getCode().name(), documentName);
	}

	@Override
	public OptionPanelD newProductNewDocumentUnitsPanel() {
		return new GeoCeDGNewDocumentUnitsPanel(this, new GeoCeDGUnitPreferences());
	}

	@Override
	public OptionPanelD newProductDimensionPresentationPanel() {
		return new GeoCeDGDimensionPresentationPanel(this, new GeoCeDGDimensionPreferences(),
				new GeoCeDGUnitPreferences());
	}

	private void initializeLayerWorkspace() {
		GeoCeDGLayerWorkspace workspace = getLayerWorkspace();
		// A document opened by the host constructor initializes the workspace from its
		// own persisted hidden set (DQ-A2-6); a blank startup document has none.
		workspace.commitOpenedDocument(blankStartupDocument || parsedHiddenLayers == null
				? HiddenLayerSet.EMPTY : parsedHiddenLayers);
		parsedHiddenLayers = null;
		// PRE-G9B-MAINT-A-DXF0-RC (section 7.1 row 2): the first document's store
		getDxfReferenceSession().install(blankStartupDocument || preparedReferenceStore == null
				? DxfReferenceStoreSnapshot.EMPTY : preparedReferenceStore);
		preparedReferenceStore = null;
		clearDxfConversionReport();
		layerChooser = GeoCeDGWorkingLayerChooser.dialog(this);
		workspace.addListener(() -> {
			// Presentation: repaint the views; this never marks the document changed.
			getKernel().notifyRepaint();
			if (statusBar != null) {
				statusBar.updateText();
			}
		});
		// DQ-A2-2: a user edit of the persisted hidden set is persistent but not
		// undoable: the document becomes unsaved and no undo point is stored.
		workspace.setPersistedSetEditListener(this::setUnsaved);
		layerWorkspaceActive = true;
		refreshAngleUnitPreferences();
	}

	/** PRE-G9B-R6-plus-A-2 (DQ-A2-3): the persisted set of the full document XML. */
	@Override
	public HiddenLayerSet getDocumentHiddenLayers() {
		return layerWorkspace == null ? HiddenLayerSet.EMPTY
				: layerWorkspace.getHiddenLayerSet();
	}

	/** PRE-G9B-R6-plus-A-2 (DQ-A2-6): recorded only; a document transition commits it. */
	@Override
	public void documentHiddenLayersParsed(HiddenLayerSet hiddenLayers) {
		parsedHiddenLayers = hiddenLayers;
	}

	/** PRE-G9B-R6-plus-A-2 (DQ-A2-2): a non-empty hidden set is save-relevant. */
	@Override
	protected boolean hasSaveRelevantDocumentPresentation() {
		// PRE-G9B-MAINT-A-DXF0-RC (cedg-reference-store/v1 section 8): a non-empty store too
		return layerWorkspace != null && !layerWorkspace.getHiddenLayers().isEmpty()
				|| dxfReferenceSession != null && !dxfReferenceSession.isEmpty();
	}

	/** Committed native-document load transaction: every .cedg/.ggb Open route. */
	@Override
	protected void nativeDocumentLoadCommitted() {
		if (layerWorkspaceActive) {
			commitLoadedDocument();
		}
		// PRE-G9B-R6-plus-C (DQ-C7) E2: a committed native Open
		resetDrawingScale();
		if (layerWorkspaceActive) {
			// PRE-G9B-R6-plus-G-R1 (AQ-X2, DQ-A2-6): every committed native Open, the API
			// file and URL routes included, starts a new export-area session; an
			// archive-bytes route (PRE-G9B-MAINT-A-DXF0-RC) is transport like before
			resetDocumentSession(!archiveBytesRoute || openRouteRunning);
		}
	}

	/**
	 * A successful full-document replacement outside the native transaction (Base64
	 * archive, non-native file or URL stream): the document's own hidden set replaces
	 * the workspace set (DQ-A2-6). Startup files commit in initializeLayerWorkspace;
	 * inside runDocumentLoad this commit is the transition's only one.
	 */
	@Override
	public void documentReplacementCommitted() {
		if (layerWorkspaceActive) {
			commitLoadedDocument();
		}
		// PRE-G9B-R6-plus-C (DQ-C7) E3: a committed non-native replacement
		resetDrawingScale();
		if (layerWorkspaceActive) {
			// PRE-G9B-R6-plus-G-R1: the export area resets only when an Open route runs
			// this replacement (File > Open of .html, DQ-F3-2); Base64 is transport
			resetDocumentSession(openRouteRunning);
		}
	}

	/**
	 * Runs a document-replacing load (DQ-A2-6). The reported set is cleared first;
	 * after success the document's persisted hidden set replaces the workspace set,
	 * which a failure leaves exactly as it was.
	 */
	private boolean runDocumentLoad(GeoCeDGLayerWorkspace.DocumentTransition load) {
		parsedHiddenLayers = null;
		preparedReferenceStore = null;
		documentTransitionCommitted = false;
		boolean loaded = layerWorkspace.runDocumentTransition(load);
		if (loaded && !documentTransitionCommitted) {
			commitLoadedDocument();
		}
		parsedHiddenLayers = null;
		if (loaded) {
			// PRE-G9B-R6-plus-C (DQ-C7) E4: a successful document load
			resetDrawingScale();
		}
		return loaded;
	}

	private void commitLoadedDocument() {
		HiddenLayerSet persisted = parsedHiddenLayers == null ? HiddenLayerSet.EMPTY
				: parsedHiddenLayers;
		parsedHiddenLayers = null;
		documentTransitionCommitted = true;
		layerWorkspace.commitOpenedDocument(persisted);
		refreshAngleUnitPreferences();
	}

	private void refreshAngleUnitPreferences() {
		if (getGuiManager() instanceof GuiManagerGeoCeDG manager) {
			manager.refreshAngleUnitPreferences();
		}
	}

	/**
	 * PRE-G9B-R6-plus-G-R1: the session reset of one committed document transition. The
	 * previous document's paste notice clears on every transition (DQ-D1-9); its export
	 * area - MANUAL rectangle, explicit producer, overlay and ISO A link - resets only on
	 * an Open route (AQ-X2). A notice can only be visible on an existing status bar.
	 *
	 * @param openRoute whether the transition is an approved Open
	 */
	private void resetDocumentSession(boolean openRoute) {
		documentSessionReset = true;
		closeControlLayout();
		clearExpertSaveState();
		// PRE-G9B-MAINT-A-DXF0-RC (section 7.1 item 2): the committed transition installs the
		// prepared store by a non-throwing swap; a route without an archive installs none
		installPreparedReferenceStore();
		if (openRoute) {
			getExportAreaSession().resetForDocument();
		}
		if (statusBar != null) {
			statusBar.clearPasteNotice();
			statusBar.clearPointInteractionNotice();
		}
	}

	/** PRE-G9B-MAINT-A-DXF0-RC: New, Reset without file and Close clear the store. */
	private void clearDxfReferences() {
		preparedReferenceStore = null;
		if (dxfReferenceSession != null) {
			dxfReferenceSession.clear();
		}
		clearDxfConversionReport();
	}

	private void installPreparedReferenceStore() {
		DxfReferenceStoreSnapshot store = preparedReferenceStore;
		preparedReferenceStore = null;
		getDxfReferenceSession().install(store == null ? DxfReferenceStoreSnapshot.EMPTY
				: store);
		clearDxfConversionReport();
	}

	/**
	 * PRE-G9B-MAINT-A-DXF1 ({@code dxf-spline-approximation.md} section 9): the session report
	 * of reference operations is discarded with the document.
	 */
	private void clearDxfConversionReport() {
		if (dxfConversion != null) {
			dxfConversion.clear();
		}
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-RC (cedg-reference-store/v1 section 7.1 item 1): the pending slot of
	 * the reading operation; the live store is untouched.
	 */
	@Override
	public void referenceStorePrepared(DxfReferenceStoreSnapshot store) {
		preparedReferenceStore = store;
	}

	@Override
	public DxfReferenceStoreSnapshot referenceStoreToWrite() {
		return dxfReferenceSession == null ? DxfReferenceStoreSnapshot.EMPTY
				: dxfReferenceSession.snapshot();
	}

	/**
	 * PRE-G9B-MAINT-A-DXF0-RC (section 7.1 row 3): archive bytes load like a native open;
	 * the transition is transport and keeps the export area unless an Open route runs it.
	 */
	@Override
	public boolean loadArchiveBytes(byte[] archive, boolean reportFailure) {
		boolean outer = archiveBytesRoute;
		archiveBytesRoute = true;
		preparedReferenceStore = null;
		try {
			return super.loadArchiveBytes(archive, reportFailure);
		} finally {
			archiveBytesRoute = outer;
			preparedReferenceStore = null;
		}
	}

	@Override
	protected boolean loadsArchiveBytesNatively() {
		return true;
	}

	void closeControlLayout() {
		if (getEuclidianView1() instanceof GeoCeDGEuclidianView view) {
			view.closeControlLayout();
		}
	}

	void openControlLayout() {
		if (getEuclidianView1() instanceof GeoCeDGEuclidianView view) {
			view.controlLayoutWorkspace().open();
		}
	}

	/**
	 * PRE-G9B-R6-plus-G-R1: runs a GeoCeDG Open route. Its committed transition resets
	 * the document session exactly once: at the commit event when the route reaches one,
	 * otherwise after the route succeeded. A failed route resets nothing.
	 *
	 * @param route the load
	 * @return whether the route succeeded
	 */
	private boolean runOpenRoute(BooleanSupplier route) {
		boolean outerRunning = openRouteRunning;
		boolean outerReset = documentSessionReset;
		if (!outerRunning && !insertionHelper
				&& GeoGebraPreferencesD.getPref() instanceof GeoGebraPortablePreferences portable) {
			portable.rememberGeoCeDGObjectPreferences(this);
		}
		openRouteRunning = true;
		documentSessionReset = false;
		preparedReferenceStore = null;
		boolean opened = false;
		try {
			opened = route.getAsBoolean();
			if (opened && !documentSessionReset) {
				resetDocumentSession(true);
			}
			return opened;
		} finally {
			openRouteRunning = outerRunning;
			documentSessionReset = outerReset || opened;
			preparedReferenceStore = null;
		}
	}

	/**
	 * A clearing {@code setXML} replaces the document (it resets the current file):
	 * when its document parse completed, the parsed hidden set is committed
	 * (DQ-A2-6); a non-clearing merge never commits.
	 */
	@Override
	public void setXML(String xml, boolean clearAll) {
		if (!clearAll || !layerWorkspaceActive) {
			super.setXML(xml, clearAll);
			return;
		}
		parsedHiddenLayers = null;
		preparedReferenceStore = null;
		super.setXML(xml, clearAll);
		if (parsedHiddenLayers != null) {
			commitLoadedDocument();
			if (apiDocumentReplacement) {
				apiDocumentParseCompleted = true;
				// PRE-G9B-R6-plus-C (DQ-C7) E5: the API document replacement whose
				// parse completed; a tool-replacement reload carries no marker
				resetDrawingScale();
				// PRE-G9B-R6-plus-G-R1 (DQ-D1-9): the paste notice clears; the export
				// area of an API setXML has no approved contract (SC-05) and is kept
				resetDocumentSession(false);
			}
		}
	}

	/**
	 * PRE-G9B-R6-plus-C (DQ-C7) E5: marks the API's full-document {@code setXML};
	 * the reset happens only when {@link #setXML(String, boolean)} observes the
	 * completed document parse.
	 */
	@Override
	public void runApiDocumentReplacement(Runnable replacement) {
		boolean outer = apiDocumentReplacement;
		boolean outerCompleted = apiDocumentParseCompleted;
		apiDocumentReplacement = true;
		apiDocumentParseCompleted = false;
		preparedReferenceStore = null;
		try {
			if (!layerWorkspaceActive) {
				replacement.run();
				return;
			}
			// PRE-G9B-MAINT-A-DXF0-RC (cedg-reference-store/v1 section 7.1 row 4): the API
			// clearing setXML runs inside the native capture and restore; on success the
			// session reset installs an empty store, on failure construction, file and
			// saved state are restored and the live store never changed
			runCapturedDocumentReplacement(() -> {
				replacement.run();
				return apiDocumentParseCompleted;
			});
		} finally {
			apiDocumentReplacement = outer;
			apiDocumentParseCompleted = outerCompleted;
			preparedReferenceStore = null;
		}
	}

	/**
	 * PRE-G9B-R6-plus-C (DQ-C7) E6: a reset that reloads the current file relies
	 * on that load's own transition (E2/E4); a reset to a blank document resets
	 * the drawing scale at the completed reset boundary.
	 */
	@Override
	public void reset() {
		if (getCurrentFile() != null) {
			super.reset();
			return;
		}
		if (clearConstruction()) {
			resetDrawingScale();
		}
	}

	/** @return session engineering drawing scale of this window (DQ-C7) */
	@Override
	public DrawingScale getDrawingScale() {
		return drawingScale == null ? DrawingScale.ONE_TO_ONE : drawingScale;
	}

	/**
	 * Export interpretation only: no undo point, no modified flag, never written
	 * to the document or the preferences.
	 *
	 * @param scale new session drawing scale
	 */
	@Override
	public void setDrawingScale(DrawingScale scale) {
		if (scale == null) {
			throw new IllegalArgumentException("A drawing scale is required");
		}
		if (scale.equals(getDrawingScale())) {
			return;
		}
		drawingScale = scale;
		if (drawingScaleListeners != null) {
			for (Runnable listener : new ArrayList<>(drawingScaleListeners)) {
				listener.run();
			}
		}
	}

	/**
	 * @param listener presentation listener of export dialogs
	 */
	@Override
	public void addDrawingScaleListener(Runnable listener) {
		if (drawingScaleListeners == null) {
			drawingScaleListeners = new ArrayList<>();
		}
		drawingScaleListeners.add(listener);
	}

	/**
	 * @param listener presentation listener to remove
	 */
	@Override
	public void removeDrawingScaleListener(Runnable listener) {
		if (drawingScaleListeners != null) {
			drawingScaleListeners.remove(listener);
		}
	}

	private void resetDrawingScale() {
		setDrawingScale(DrawingScale.ONE_TO_ONE);
	}

	/**
	 * PRE-G9B-R6-plus-C (C4): {@code fb(effC) * 100 * a / b} with the document's
	 * effective construction unit and this window's drawing scale; NaN without a
	 * construction unit.
	 */
	@Override
	public double getPhysicalExportScale() {
		Construction construction = getKernel().getConstruction();
		UnitState state = construction.getUnitSystem() == null ? UnitState.EMPTY
				: construction.getUnitSystem().getState();
		DrawingScale scale = getDrawingScale();
		return PhysicalExportScale.centimetresPerUnit(state, scale.getNumerator(),
				scale.getDenominator());
	}

	/** @return PRE-G9B-R6-plus-C product scale presentation of export dialogs */
	@Override
	public ExportScalePresentation getExportScalePresentation() {
		if (exportScalePresentation == null) {
			exportScalePresentation = new GeoCeDGExportScalePresentation(this);
		}
		return exportScalePresentation;
	}

	/** @return PRE-G9B-R6-plus-A-1 session layer workspace */
	GeoCeDGLayerWorkspace getLayerWorkspace() {
		if (layerWorkspace == null) {
			layerWorkspace = new GeoCeDGLayerWorkspace(getKernel());
		}
		return layerWorkspace;
	}

	@Override
	public int getLayerForNewObject(Construction construction, int upstreamLayer) {
		return layerWorkspaceActive
				? layerWorkspace.layerForNewObject(construction, upstreamLayer)
				: upstreamLayer;
	}

	@Override
	public boolean isLayerShown(int layer) {
		return layerWorkspace == null || layerWorkspace.isLayerShown(layer);
	}

	/**
	 * @return PRE-G9B-MAINT-A-DXF0-RC document store R-c of imported DXF references; never
	 *         part of the construction, its XML or its Undo history
	 */
	GeoCeDGDxfReferenceSession getDxfReferenceSession() {
		if (dxfReferenceSession == null) {
			dxfReferenceSession = new GeoCeDGDxfReferenceSession();
			dxfReferenceSession.addListener(() -> getKernel().notifyRepaint());
			// PRE-G9B-MAINT-A-DXF0-RC (section 8): every store change marks the document
			// modified; no Undo step is stored
			dxfReferenceSession.addModificationListener(this::setUnsaved);
			// PRE-G9B-MAINT-A-DXF1: the removal confirmation names the live constructions
			// whose provenance block names the reference (store section 7, RC-22)
			dxfReferenceSession.setDerivedConstructions(id -> GeoCeDGDxfConversionText
					.namingCount(this, id.hex()));
		}
		return dxfReferenceSession;
	}

	/** @return PRE-G9B-MAINT-A-DXF1 conversion and approximation controller of this window */
	GeoCeDGDxfConversion getDxfConversion() {
		if (dxfConversion == null) {
			dxfConversion = new GeoCeDGDxfConversion(this);
		}
		return dxfConversion;
	}

	/** @return PRE-G9B-MAINT-A-DXF0 import controller of this document window */
	GeoCeDGDxfReferenceImport getDxfReferenceImport() {
		if (dxfReferenceImport == null) {
			dxfReferenceImport = new GeoCeDGDxfReferenceImport(this);
		}
		return dxfReferenceImport;
	}

	/** @return PRE-G9B-MAINT-A-DXF0-RC station budget of the reference store (section 5.3) */
	DxfReferenceStorePolicy referenceStorePolicy() {
		return ((AppConfigGeoCeDG) getConfig()).getReferenceStorePolicy();
	}

	/** File -> Import DXF reference... (import.dxf-reference). */
	void importDxfReferenceAction() {
		getDxfReferenceImport().run();
	}

	/**
	 * File -> Insert -> Manage DXF References... (import.dxf-reference-manager,
	 * PRE-G9B-MAINT-INTEROP-UX-R1): opens the existing reference manager of this document.
	 */
	void manageDxfReferencesAction() {
		getDxfReferenceImport().manage();
	}

	/** @return PRE-G9B-R6-plus-B session export-area authority */
	ExportAreaSession getExportAreaSession() {
		if (exportAreaSession == null) {
			exportAreaSession = new ExportAreaSession(getKernel());
			// presentation only: the overlay repaints, the document never changes
			exportAreaSession.addListener(() -> getKernel().notifyRepaint());
			// PRE-G9B-R6-plus-E3: the sheet segment follows links, losses and choices
			exportAreaSession.addListener(this::updateSheetStatus);
		}
		return exportAreaSession;
	}

	/** @return PRE-G9B-R6-plus-B single picture-export service */
	PictureExportService getPictureExportService() {
		if (pictureExportService == null) {
			pictureExportService = new PictureExportService(this, getExportAreaSession(),
					AppGeoCeDG::copyToSystemClipboard);
			// PRE-G9B-MAINT-A-DXF0-R1: picture outputs of Graphics 1 present the visible
			// session references as the live view does; Graphics 2 stays without them
			pictureExportService.setPresentationOverlay(new ExportPresentationOverlay() {
				@Override
				public boolean hasContent(EuclidianView source) {
					return source.getViewID() == VIEW_EUCLIDIAN
							&& GeoCeDGDxfReferencePainter.hasVisible(dxfReferenceSession);
				}

				@Override
				public void paint(EuclidianView source, ExportViewport viewport,
						GGraphics2D graphics) {
					if (hasContent(source)) {
						GeoCeDGDxfReferencePainter.paint(dxfReferenceSession, viewport,
								graphics, viewport.getPhysicalStyleScale());
					}
				}
			});
		}
		return pictureExportService;
	}

	@Override
	public PictureExportRoute getPictureExportRoute() {
		return getPictureExportService();
	}

	@Override
	public double getExportFrameWidth(EuclidianView view) {
		PictureExportService service = getPictureExportService();
		if (!service.handles(view)) {
			return super.getExportFrameWidth(view);
		}
		ExportArea area = service.resolve(view);
		return area == null ? 0 : area.pixelWidth(view.getXscale());
	}

	@Override
	public double getExportFrameHeight(EuclidianView view) {
		PictureExportService service = getPictureExportService();
		if (!service.handles(view)) {
			return super.getExportFrameHeight(view);
		}
		ExportArea area = service.resolve(view);
		return area == null ? 0 : area.pixelHeight(view.getYscale());
	}

	/**
	 * PRE-G9B-R6-plus-C (DQ-C13): the export area of the active 2D Graphics view,
	 * else of Graphics 1, as consumed by the DXF export context.
	 *
	 * @return resolved export area, or null when none can be resolved
	 */
	ExportArea resolveActiveExportArea() {
		EuclidianView view = getActiveEuclidianView();
		if (!getPictureExportService().handles(view)) {
			view = getEuclidianView1();
		}
		return getExportAreaSession().resolve(view);
	}

	/**
	 * PRE-G9B-R6-plus-C (DQ-C13): the LaTeX exporters start from the export area
	 * of the active 2D Graphics view; the selection rectangle is never read.
	 */
	@Override
	public double[] getExportAreaWorldBounds(EuclidianView view) {
		if (view == null) {
			return null;
		}
		ExportArea area = getPictureExportService().handles(view)
				? getExportAreaSession().resolve(view) : null;
		if (area == null) {
			return new double[] {view.getXmin(), view.getXmax(), view.getYmin(),
					view.getYmax()};
		}
		return new double[] {area.getXmin(), area.getXmax(), area.getYmin(),
				area.getYmax()};
	}

	/**
	 * PRE-G9B-R6-plus-C (DQ-C13): a LaTeX bound edit that forms a valid rectangle
	 * defines the MANUAL export area of the view; the selection rectangle is
	 * never written.
	 */
	@Override
	public boolean exportAreaBoundsEdited(EuclidianView view, double xmin,
			double xmax, double ymin, double ymax) {
		if (view != null && getPictureExportService().handles(view)) {
			ExportArea current = getExportAreaSession().resolve(view);
			if (current == null || current.getXmin() != xmin
					|| current.getXmax() != xmax || current.getYmin() != ymin
					|| current.getYmax() != ymax) {
				getExportAreaSession().defineManual(view.getViewID(), xmin, xmax,
						ymin, ymax);
			}
		}
		return true;
	}

	@Override
	public void newGeoGebraToPstricks(AsyncOperation<GeoGebraExport> callback) {
		callback.callback(new GeoCeDGGeoGebraToPstricks(this,
				new ExportGraphicsFactoryD()));
	}

	@Override
	public void newGeoGebraToPgf(AsyncOperation<GeoGebraExport> callback) {
		callback.callback(new GeoCeDGGeoGebraToPgf(this, new ExportGraphicsFactoryD()));
	}

	@Override
	public void newGeoGebraToAsymptote(AsyncOperation<GeoGebraExport> callback) {
		callback.callback(new GeoCeDGGeoGebraToAsymptote(this,
				new ExportGraphicsFactoryD()));
	}

	/** Animated GIF/WebM stay outside this generation (AQ-X4, AQ-X5, DQ-B1). */
	@Override
	public boolean isAnimatedExportAvailable() {
		return false;
	}

	/**
	 * Worksheet upload, Animated GIF, STL, Collada and Collada HTML are never
	 * offered, also in the v1 fallback (AQ-X3, DQ-B2).
	 */
	@Override
	public boolean isUpstreamExportEntryAvailable(UpstreamExportEntry entry) {
		return false;
	}

	/**
	 * The Save preview of a pending picture export is rendered by the picture
	 * service from the current export area and hidden layers; the native
	 * document Save keeps the host preview.
	 */
	@Override
	public MyImage getSavePreviewImage(FileExtensions extension, double maxX,
			double maxY) {
		EuclidianView view = getActiveEuclidianView();
		PictureExportService service = getPictureExportService();
		if (isPictureExtension(extension) && service.handles(view)) {
			GBufferedImage image = service.previewImage(view, maxX, maxY);
			return image == null ? null
					: new MyImageD(GBufferedImageD.getAwtBufferedImage(image));
		}
		return super.getSavePreviewImage(extension, maxX, maxY);
	}

	private static boolean isPictureExtension(FileExtensions extension) {
		return FileExtensions.PNG.equals(extension) || FileExtensions.PDF.equals(extension)
				|| FileExtensions.SVG.equals(extension) || FileExtensions.EMF.equals(extension);
	}

	/** The graphics clipboard is a consumer of the picture service (AQ-X4, DQ-B6). */
	@Override
	public void copyGraphicsViewToClipboard(EuclidianView copyView) {
		if (isDocumentLocked()) {
			// P7: no export of the uncertified drawing
			return;
		}
		PictureExportService service = getPictureExportService();
		if (!service.handles(copyView)) {
			super.copyGraphicsViewToClipboard(copyView);
			return;
		}
		getSelectionManager().clearSelectedGeos(true, false);
		updateSelection(false);
		try {
			if (!service.copyToClipboard(copyView)) {
				showError(Errors.SaveFileFailed);
			}
		} catch (ExportAreaUnavailableException e) {
			showError(Errors.SaveFileFailed);
		}
	}

	private static void copyToSystemClipboard(BufferedImage image) {
		Toolkit.getDefaultToolkit().getSystemClipboard()
				.setContents(new ImageSelection(image), null);
	}

	/** File action: defines and activates the MANUAL producer for Graphics 1. */
	void defineManualExportArea() {
		EuclidianView view = getEuclidianView1();
		ExportArea current = getExportAreaSession().resolve(view);
		ExportArea visible = ExportAreaSession.visibleViewportOf(view);
		double[] initial = current == null ? new double[] { -1, 1, -1, 1 }
				: GeoCeDGExportAreaPrompt.bounds(current);
		double[] chosen;
		try {
			chosen = exportAreaPrompt.ask(this, initial,
					visible == null ? initial : GeoCeDGExportAreaPrompt.bounds(visible));
		} catch (NumberFormatException e) {
			exportAreaMessage("ExportArea.Invalid");
			return;
		}
		if (chosen != null && !getExportAreaSession().defineManual(view.getViewID(),
				chosen[0], chosen[1], chosen[2], chosen[3])) {
			exportAreaMessage("ExportArea.Invalid");
		}
	}

	/** @return whether Export_1/Export_2 were activated explicitly */
	boolean useExportPointsArea() {
		return getExportAreaSession().useExportPoints(getEuclidianView1().getViewID());
	}

	void toggleExportAreaOverlay() {
		getExportAreaSession().setOverlayShown(!getExportAreaSession().isOverlayShown());
	}

	boolean isExportAreaOverlayShown() {
		return exportAreaSession != null && exportAreaSession.isOverlayShown();
	}

	// ------------------------------------------- PRE-G9B-R6-plus-F1 orientation cue

	private GeoCeDGOrientationCuePreference orientationCuePreference() {
		if (orientationCuePreference == null) {
			orientationCuePreference = new GeoCeDGOrientationCuePreference();
		}
		return orientationCuePreference;
	}

	/** @return whether the orientation cue is shown in Graphics View 1 (default OFF) */
	boolean isOrientationCueShown() {
		return orientationCuePreference().isShown();
	}

	/**
	 * Sets the global orientation-cue preference shared by the menu action and the
	 * Layout &amp; Presentation control. Presentation only: the construction, the
	 * document, its saved state and the undo history never change.
	 *
	 * @param shown whether the cue is shown
	 */
	void setOrientationCueShown(boolean shown) {
		orientationCuePreference().setShown(shown);
		orientationCueChanged();
		for (GeoGebraFrame frame : new ArrayList<>(GeoGebraFrame.getInstances())) {
			if (frame.getApplication() instanceof AppGeoCeDG other && other != this) {
				other.orientationCuePreference().reload();
				other.orientationCueChanged();
			}
		}
	}

	void toggleOrientationCue() {
		setOrientationCueShown(!isOrientationCueShown());
	}

	/** @param listener notified after every change of the orientation-cue preference */
	void addOrientationCueListener(Runnable listener) {
		if (orientationCueListeners == null) {
			orientationCueListeners = new ArrayList<>();
		}
		orientationCueListeners.add(listener);
	}

	private void orientationCueChanged() {
		if (orientationCueListeners != null) {
			new ArrayList<>(orientationCueListeners).forEach(Runnable::run);
		}
		if (getGuiManager() instanceof GuiManagerGeoCeDG manager) {
			manager.getActionRegistry().refresh();
		}
		getEuclidianView1().repaintView();
	}

	void clearExportArea() {
		getExportAreaSession().clear();
	}

	void setExportAreaPrompt(GeoCeDGExportAreaPrompt prompt) {
		exportAreaPrompt = prompt;
	}

	// ------------------------------------------------ PRE-G9B-R6-plus-E3 ISO A sheets

	/** @return the interaction of the ISO A sheet tool (injectable in tests) */
	GeoCeDGIsoABorderPrompt getIsoABorderPrompt() {
		return isoABorderPrompt;
	}

	void setIsoABorderPrompt(GeoCeDGIsoABorderPrompt prompt) {
		isoABorderPrompt = prompt;
	}

	/** @return the ISO A sheet tool orchestrator of this window */
	GeoCeDGIsoABorderTool getIsoABorderTool() {
		if (isoABorderTool == null) {
			isoABorderTool = new GeoCeDGIsoABorderTool(this);
		}
		return isoABorderTool;
	}

	/** @return the construction unit as shown in dialogs */
	String getExportScalePresentationText() {
		return new GeoCeDGExportScalePresentation(this).constructionUnitText();
	}

	/**
	 * Derived, never stored (DQ-E3-6, DQ-E3-12): the sheet against the current unit and
	 * this window's session drawing scale.
	 *
	 * @param border sheet
	 * @return both coherence states
	 */
	IsoASheet.Coherence sheetCoherence(AlgoIsoABorder border) {
		UnitState state = getDocumentUnits().getState();
		DrawingScale scale = getDrawingScale();
		return border.coherence(state.effectiveConstructionMetresPerUnit(),
				scale.getNumerator(), scale.getDenominator());
	}

	/**
	 * @param border sheet
	 * @param coherence its coherence
	 * @return the localized discrepancy message in the current unit and scale
	 */
	String sheetCoherenceMessage(AlgoIsoABorder border, IsoASheet.Coherence coherence) {
		String sheet = sheetName(border);
		StringBuilder message = new StringBuilder();
		switch (coherence.getPhysical()) {
		case COHERENT:
			message.append(layerText("IsoA.Coherence.Coherent", sheet,
					millimetres(coherence.getNominalWidthMm()),
					millimetres(coherence.getNominalHeightMm())));
			break;
		case INCOHERENT:
			message.append(layerText("IsoA.Coherence.Incoherent", sheet,
					millimetres(coherence.getNominalWidthMm()),
					millimetres(coherence.getNominalHeightMm()),
					millimetres(coherence.getEffectiveWidthMm()),
					millimetres(coherence.getEffectiveHeightMm())));
			break;
		case NOT_DETERMINABLE:
		default:
			message.append(layerText("IsoA.Coherence.NotDeterminable", sheet));
			break;
		}
		if (coherence.getScale() == IsoASheet.ScaleCoherence.DIFFERENT) {
			message.append('\n').append(layerText("IsoA.Coherence.ScaleDifferent",
					sheetScale(border), getDrawingScale().toString()));
		} else if (coherence.getScale() == IsoASheet.ScaleCoherence.MATCH
				&& coherence.getPhysical() == IsoASheet.PhysicalCoherence.INCOHERENT) {
			message.append('\n').append(layerText("IsoA.Coherence.UnitCause"));
		}
		return message.toString();
	}

	/** @return the captured gcd-normal scale of a sheet, or "?" */
	static String sheetScale(AlgoIsoABorder border) {
		double a = border.getScaleNumerator();
		double b = border.getScaleDenominator();
		if (!IsoASheet.isScaleTerm(a) || !IsoASheet.isScaleTerm(b)) {
			return "?";
		}
		return DrawingScale.of((long) a, (long) b).toString();
	}

	private static String sheetName(AlgoIsoABorder border) {
		return border.getLabelText().isDefined() ? border.getLabelText().getTextString()
				: "?";
	}

	/**
	 * @param value millimetres
	 * @return an integer, or up to three decimals, locale-independent
	 */
	static String millimetres(double value) {
		if (!Double.isFinite(value)) {
			return "?";
		}
		if (Math.abs(value - Math.rint(value)) < 1E-9) {
			return Long.toString((long) Math.rint(value));
		}
		return new BigDecimal(value).setScale(3, RoundingMode.HALF_EVEN)
				.stripTrailingZeros().toPlainString();
	}

	/**
	 * Explicit activation of a sheet as the ISO_A_BORDER producer (DQ-E3-8), followed
	 * at once by the activation warning when the page is not the nominal ISO size
	 * (DQ-E3-12). Never changes the scale without the user's choice.
	 *
	 * @param border sheet
	 * @return whether it became the export area
	 */
	boolean activateIsoABorder(AlgoIsoABorder border) {
		if (!getExportAreaSession().useIsoABorder(getEuclidianView1().getViewID(), border)) {
			isoABorderPrompt.inform(this, layerText("IsoA.Use.Undefined"),
					layerText("IsoA.Activate.Title"), null);
			return false;
		}
		IsoASheet.Coherence coherence = sheetCoherence(border);
		if (coherence.getPhysical() != IsoASheet.PhysicalCoherence.COHERENT) {
			boolean applicable = coherence.getScale() == IsoASheet.ScaleCoherence.DIFFERENT;
			if (isoABorderPrompt.inform(this, sheetCoherenceMessage(border, coherence),
					layerText("IsoA.Coherence.Title"),
					applicable ? layerText("IsoA.Coherence.UseScale") : null)) {
				useSheetScale();
			}
		}
		updateSheetStatus();
		return true;
	}

	/**
	 * "Use sheet scale" (DQ-E3-12): sets only the session drawing scale to the linked
	 * sheet's captured scale, after explicit activation; geometry is unchanged. Both
	 * coherence states are re-evaluated and a remaining mismatch is reported.
	 *
	 * @return whether the scale was changed
	 */
	boolean useSheetScale() {
		AlgoIsoABorder border = getExportAreaSession().getLinkedBorder();
		if (border == null || sheetCoherence(border).getScale()
				!= IsoASheet.ScaleCoherence.DIFFERENT) {
			return false;
		}
		setDrawingScale(DrawingScale.of((long) border.getScaleNumerator(),
				(long) border.getScaleDenominator()));
		IsoASheet.Coherence after = sheetCoherence(border);
		if (after.getPhysical() != IsoASheet.PhysicalCoherence.COHERENT) {
			isoABorderPrompt.inform(this, sheetCoherenceMessage(border, after),
					layerText("IsoA.Coherence.Title"), null);
		}
		updateSheetStatus();
		return true;
	}

	/** File action: links the sheet of the single selected object (any output). */
	void useSelectedIsoABorder() {
		List<GeoElement> selected = getSelectionManager().getSelectedGeos();
		AlgoIsoABorder border = selected.size() == 1
				? AlgoIsoABorder.ownerOf(selected.get(0)) : null;
		if (border == null) {
			isoABorderPrompt.inform(this, layerText("IsoA.Use.NoBorder"),
					layerText("IsoA.Activate.Title"), null);
			return;
		}
		activateIsoABorder(border);
	}

	/**
	 * File action {@code export.area.iso-a} (DQ-E3-10): an ISO A sized area at the
	 * current session scale and unit, computed once with the shared helper; the corner
	 * is copied from a single selected point, never linked.
	 *
	 * @return whether an area was defined
	 */
	boolean defineIsoASelection() {
		if (!getIsoABorderTool().checkUnit()) {
			return false;
		}
		double x = 0;
		double y = 0;
		List<GeoElement> selected = getSelectionManager().getSelectedGeos();
		if (selected.size() == 1 && selected.get(0) instanceof GeoPoint point
				&& point.isDefined() && point.isFinite()) {
			x = point.getInhomX();
			y = point.getInhomY();
		}
		GeoCeDGIsoABorderPrompt.SelectionRequest request = isoABorderPrompt.askSelection(this,
				new GeoCeDGIsoABorderPrompt.SelectionRequest(x, y,
						GeoCeDGIsoABorderTool.DEFAULT_INDEX, true));
		if (request == null) {
			return false;
		}
		double u = IsoASheet.captureUnitFactor(
				getDocumentUnits().getState().effectiveConstructionMetresPerUnit());
		DrawingScale scale = getDrawingScale();
		boolean valid = IsoASheet.isIndex(request.index()) && Double.isFinite(request.x())
				&& Double.isFinite(request.y());
		if (valid) {
			double width = IsoASheet.conv(IsoASheet.paperWidthMm(request.index(),
					request.landscape()), scale.getNumerator(), scale.getDenominator(), u);
			double height = IsoASheet.conv(IsoASheet.paperHeightMm(request.index(),
					request.landscape()), scale.getNumerator(), scale.getDenominator(), u);
			valid = getExportAreaSession().defineIsoASelection(
					getEuclidianView1().getViewID(), request.x(), request.x() + width,
					request.y() - height, request.y());
		}
		if (!valid) {
			isoABorderPrompt.inform(this, layerText("IsoA.Selection.Invalid"),
					layerText("IsoA.Selection.Title"), null);
		}
		updateSheetStatus();
		return valid;
	}

	/** @return the linked sheet while its link is live, else null */
	AlgoIsoABorder getLinkedIsoABorder() {
		return getExportAreaSession().getLinkedBorder();
	}

	private void updateSheetStatus() {
		if (statusBar != null) {
			statusBar.updateText();
		}
	}

	void setDxfShortcutAction(Runnable action) {
		dxfShortcutAction = action;
	}

	private void exportAreaMessage(String key) {
		JOptionPane.showMessageDialog(getMainComponent(),
				GeoCeDGProfile.getText(key, getLocale().getLanguage()),
				GeoCeDGProfile.getText("ExportArea.Define.Title", getLocale().getLanguage()),
				JOptionPane.WARNING_MESSAGE);
	}

	private void runProfileAction(String actionId) {
		if (getGuiManager() instanceof GuiManagerGeoCeDG manager) {
			manager.getActionRegistry().get(actionId).actionPerformed(
					new ActionEvent(this, 0, actionId));
		}
	}

	/**
	 * Opens the bounded layer chooser and applies an explicit choice; a hidden
	 * layer named here is shown and becomes the working layer (AQ-L7).
	 *
	 * @return whether a layer was chosen
	 */
	boolean chooseWorkingLayer() {
		Integer chosen = layerChooser.choose(layerWorkspace.getWorkingLayer());
		if (chosen == null) {
			return false;
		}
		layerWorkspace.setWorkingLayer(chosen);
		return true;
	}

	void setWorkingLayerChooser(GeoCeDGWorkingLayerChooser chooser) {
		layerChooser = chooser;
	}

	/** @return the status bar, created once and reattached by every panel rebuild */
	GeoCeDGStatusBar getStatusBar() {
		if (statusBar == null) {
			statusBar = new GeoCeDGStatusBar(this);
			// POST-E2-P1-R2 smoke follow-up C: one registration for the bar's lifetime,
			// which is this window's; panel rebuilds reattach the same bar
			addDrawingScaleListener(this::drawingScaleChanged);
		}
		return statusBar;
	}

	void showPointInteractionNotice(String text) {
		getStatusBar().showPointInteractionNotice(text);
	}

	void clearPointInteractionNotice() {
		if (statusBar != null) { statusBar.clearPointInteractionNotice(); }
	}

	/**
	 * Presentation only, on the thread that changed the scale, like the layer
	 * workspace listener: a reset or load that changes it refreshes the bar in order
	 * with the rest of its own GUI update, never concurrently on another thread.
	 */
	private void drawingScaleChanged() {
		if (statusBar != null) {
			statusBar.updateText();
		}
	}

	/** @return registered drawing-scale presentation listeners (lifecycle tests) */
	int getDrawingScaleListenerCount() {
		return drawingScaleListeners == null ? 0 : drawingScaleListeners.size();
	}

	/**
	 * @param key GeoCeDG text key
	 * @param arguments values for %0, %1, ...
	 * @return product text in the current language
	 */
	String layerText(String key, String... arguments) {
		String text = GeoCeDGProfile.getText(key, getLocale().getLanguage());
		return TEXT_ARGUMENT.matcher(text).replaceAll(match -> {
			String placeholder = match.group();
			int index = placeholder.charAt(1) - '0';
			return index < arguments.length ? Matcher.quoteReplacement(arguments[index]) : placeholder;
		});
	}

	@Override
	public JPanel buildApplicationPanel() {
		JPanel panel = super.buildApplicationPanel();
		// The SOUTH slot of the returned panel is free in the host layout and is
		// not cleared by updateApplicationLayout, which only rebuilds side panels.
		if (isUsingFullGui()) {
			panel.add(getStatusBar(), BorderLayout.SOUTH);
		}
		return panel;
	}

	/** Keep contextual point controls independent of the optional Algebra input bar. */
	@Override
	public void updateApplicationLayout() {
		super.updateApplicationLayout();
		if (getGuiManager() instanceof GuiManagerGeoCeDG gui) {
			gui.refreshReferencePointPanel();
		}
	}

	/** Product context row; this does not change the document's view preferences. */
	void mountReferencePointPanel(JComponent panel) {
		if (southPanel != null && panel.getParent() != southPanel) {
			southPanel.add(panel, BorderLayout.SOUTH);
			southPanel.revalidate();
			southPanel.repaint();
		}
	}

	@Override
	public void fileNew() {
		insideFileNew = true;
		clearedInFileNew = false;
		try {
			super.fileNew();
		} finally {
			insideFileNew = false;
		}
		// after the host reapplied the preferences XML, itself a clearing load
		if (clearedInFileNew) {
			applyNewDocumentUnitDefaults();
			// The completed New - cleared construction, reset layer workspace, host
			// preference reload, plane views and new-document defaults - is the saved
			// baseline: automatic initialization is no user edit. The preference reload
			// alone leaves the flag cleared and may register a used type, e.g. a saved
			// <tableview> (OBS-R6PLUS-NEW-DOCUMENT-PREFERENCE-NUMERIC-SAVE-PROMPT,
			// pre-existing). A cancelled or failed New never gets here.
			setSaved();
			// PRE-G9B-R6-plus-C (DQ-C7) E1: a completed New
			resetDrawingScale();
			refreshAngleUnitPreferences();
		}
	}

	@Override
	public boolean clearConstruction() {
		boolean cleared = super.clearConstruction();
		if (cleared) {
			clearExpertSaveState();
			clearDxfReferences();
		}
		if (cleared) { clearPointInteractionNotice(); }
		if (cleared && layerWorkspaceActive) {
			layerWorkspace.resetForNewDocument();
			getExportAreaSession().resetForDocument();
		}
		if (cleared && documentUnitsActive) {
			getStatusBar().clearPasteNotice();
			if (insideFileNew) {
				clearedInFileNew = true;
			} else {
				// reset without a current file, openURL: a new blank document too
				applyNewDocumentUnitDefaults();
			}
		}
		return cleared;
	}

	@Override
	public boolean loadExistingFile(File file, boolean isMacroFile) {
		if (isMacroFile || !layerWorkspaceActive) {
			// Startup files load inside the host constructor, before the session
			// workspace exists; it then starts from that document below.
			return super.loadExistingFile(file, isMacroFile);
		}
		return runOpenRoute(() -> runDocumentLoad(() -> super.loadExistingFile(file, false)));
	}

	@Override
	public boolean loadXML(String xml) {
		if (!layerWorkspaceActive) {
			return super.loadXML(xml);
		}
		return runOpenRoute(() -> runDocumentLoad(() -> super.loadXML(xml)));
	}

	/**
	 * PRE-G9B-R6-plus-G-R1 (DQ-F3-2): File &gt; Open and the file drop of an
	 * {@code .html}/{@code .htm} page are Open routes; the page's archive commits through
	 * {@link #documentReplacementCommitted()} or {@link #nativeDocumentLoadCommitted()}.
	 */
	@Override
	public boolean loadBase64File(File file) {
		if (!layerWorkspaceActive) {
			return super.loadBase64File(file);
		}
		return runOpenRoute(() -> super.loadBase64File(file));
	}

	@Override
	public Perspective getTmpPerspective() {
		Perspective loadedPerspective = super.getTmpPerspective();
		return loadedPerspective == null
				? GeoCeDGWorkspaceController.loadInitialPerspective() : loadedPerspective;
	}

	/** @return whether a loaded document supplied its own presentation layout */
	public boolean hasDocumentPerspective() {
		return super.getTmpPerspective() != null;
	}

	/**
	 * DXF batch: the document is never closed in a provisional state; exit is refused while a
	 * batch of any document is open ({@code cedg-dxf-batch-import/v1} section 12.11). With the
	 * saved flag unchanged the inherited exit reaches {@link #exitFrame} without the save
	 * prompt, so both are guarded.
	 */
	@Override
	public void exit() {
		if (GeoCeDGDxfBatchGuard.isAnyOpen()) {
			showInsertionMessage(layerText("DxfBatch.Busy"));
			return;
		}
		super.exit();
	}

	@Override
	protected void exitFrame() {
		if (GeoCeDGDxfBatchGuard.isOpen(this)) {
			showInsertionMessage(layerText("DxfBatch.Busy"));
			return;
		}
		clearDxfReferences();
		GeoCeDGWorkspaceController.saveCurrentLayout(this);
		super.exitFrame();
	}

	@Override
	public void createNewWindow() {
		GeoCeDGFrame.createNewWindow(cmdArgs.getGlobalArguments());
	}

	@Override
	public GeoGebraFrame createNewWindow(CommandLineArguments arguments) {
		return GeoCeDGFrame.createNewWindow(arguments);
	}

	@Override
	protected AppD newAppForTemplateOrInsertFile() {
		AppConfigGeoCeDG config = (AppConfigGeoCeDG) getConfig();
		// A hidden helper is replaced by the loaded file at once: no new-document defaults.
		return new AppGeoCeDG(new CommandLineArguments(null), new JPanel(),
				new AppConfigGeoCeDG(config.getRuntimeFeatureService()
						.isLocusV2CreationEnabled(), config.getRuntimeFeatureService()
								.isExtendedDxfEnabled()), false);
	}

	// ------------------------------------------------------- PRE-G9B-R6-plus-F3

	/**
	 * PRE-G9B-R6-plus-F3 (G6): the GeoCeDG undo manager of every document. Stateless:
	 * it may run inside the host constructor and reads no field of this class.
	 */
	@Override
	public UndoManagerD getUndoManager(Construction cons) {
		return new GeoCeDGUndoManager(cons);
	}

	/**
	 * @return a hidden helper with the runtime features of this window that never
	 *         publishes its file to the recent-file list (H-1)
	 */
	AppGeoCeDG newInsertionHelper() {
		GeoGebraFrame active = GeoGebraFrame.getActiveInstance();
		AppGeoCeDG helper = (AppGeoCeDG) newAppForTemplateOrInsertFile();
		helper.insertionHelper = true;
		helper.activeWindowBeforeHelper = active;
		helper.setErrorDialogsActive(false);
		return helper;
	}

	/**
	 * Releases a hidden helper after every outcome (H-3): animation stopped, AWT and
	 * keyboard registrations removed, its frame (if any) disposed.
	 *
	 * @param helper helper or null
	 */
	void releaseInsertionHelper(AppGeoCeDG helper) {
		if (helper == null) {
			return;
		}
		try {
			helper.getKernel().getAnimationManager().stopAnimation();
		} catch (RuntimeException failure) {
			Log.debug(failure);
		}
		try {
			// every dock manager the helper registered (a layout may be rebuilt by a load)
			for (java.awt.event.AWTEventListener registered : Toolkit.getDefaultToolkit()
					.getAWTEventListeners()) {
				java.awt.event.AWTEventListener listener =
						registered instanceof java.awt.event.AWTEventListenerProxy proxy
								? proxy.getListener() : registered;
				if (listener instanceof org.geogebra.desktop.gui.layout.DockManagerD manager
						&& manager.getLayout().getApplication() == helper) {
					Toolkit.getDefaultToolkit().removeAWTEventListener(manager);
				}
			}
		} catch (RuntimeException failure) {
			Log.debug(failure);
		}
		try {
			java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager()
					.removeKeyEventDispatcher(helper);
		} catch (RuntimeException failure) {
			Log.debug(failure);
		}
		try {
			unregisterHelperWindows(helper);
		} catch (RuntimeException failure) {
			Log.debug(failure);
		}
		// no window may claim the source document of a released helper
		helper.currentFile = null;
	}

	/**
	 * PRE-G9B-R6-plus-F3-R1 (author smoke SF-F3-2 to SF-F3-4): building a helper with its
	 * GUI creates and registers a hidden {@link GeoGebraFrame} in the static application
	 * window list. Left there, it claimed the inserted source for Open Recent, added "(1)"
	 * to the title of a new document and kept closing the last visible window from ever
	 * reaching the application exit. As the inherited {@code AppD.insertFile} does with its
	 * helper, every window registered for the helper is disposed (which only unregisters a
	 * never-shown frame); the window that was active before the helper existed becomes
	 * active again. Legitimate windows are never touched.
	 *
	 * @param helper released helper
	 */
	private static void unregisterHelperWindows(AppGeoCeDG helper) {
		for (GeoGebraFrame window : new ArrayList<>(GeoGebraFrame.getInstances())) {
			if (window.getApplication() == helper) {
				window.dispose();
			}
		}
		GeoGebraFrame previous = helper.activeWindowBeforeHelper;
		helper.activeWindowBeforeHelper = null;
		GeoGebraFrame active = GeoGebraFrame.getActiveInstance();
		if (previous != null && (active == null || active.getApplication() == helper)
				&& GeoGebraFrame.getInstances().contains(previous)) {
			previous.windowGainedFocus(null);
		}
	}

	/** H-1: a helper sets its current file without publishing it to the recent list. */
	@Override
	public void setCurrentFile(File file) {
		if (insertionHelper) {
			currentFile = file;
			if (file != null) {
				currentPath = file.getParentFile();
			}
			return;
		}
		super.setCurrentFile(file);
	}

	/** @return whether this instance is a hidden insertion helper */
	boolean isInsertionHelper() {
		return insertionHelper;
	}

	GeoCeDGDocumentInsertion getDocumentInsertion() {
		if (documentInsertion == null) {
			documentInsertion = new GeoCeDGDocumentInsertion(this);
		}
		return documentInsertion;
	}

	GeoCeDGClipboardImageInsertion getClipboardImageInsertion() {
		if (clipboardImageInsertion == null) {
			clipboardImageInsertion = new GeoCeDGClipboardImageInsertion(this);
		}
		return clipboardImageInsertion;
	}

	/** Product-owned manager; native behavior remains outside the narrow recovery scope. */
	@Override
	public ScriptManager newScriptManager() {
		return new ClipboardScripts(this);
	}

	enum ClipboardCallbackState { OBJECT_LISTENERS, FOREIGN_MANAGER }

	/** Does not initialize ScriptManager or its lazy per-object maps. */
	ClipboardCallbackState clipboardImageCallbackState() {
		if (!hasScriptManager()) {
			return null;
		}
		if (!(getScriptManager() instanceof ClipboardScripts scripts)) {
			return ClipboardCallbackState.FOREIGN_MANAGER;
		}
		return scripts.hasObjectListeners() ? ClipboardCallbackState.OBJECT_LISTENERS : null;
	}

	private static final class ClipboardScripts extends ScriptManagerD {
		ClipboardScripts(AppGeoCeDG app) {
			super(app);
		}

		boolean hasObjectListeners() {
			return (updateListenerMap != null && !updateListenerMap.isEmpty())
					|| (clickListenerMap != null && !clickListenerMap.isEmpty());
		}

		@Override public void setGlobalScript() {
			if (!((AppGeoCeDG) app).preservesClipboardLibrary(this)) { super.setGlobalScript(); }
		}

		@Override public void clearGlobalObjects() {
			if (!((AppGeoCeDG) app).preservesClipboardLibrary(this)) { super.clearGlobalObjects(); }
		}
	}

	/**
	 * R13: only the direct, same-document IMAGE recovery reader owns this scope.
	 * The native private Rhino scope is neither inspected nor copied: suppressing
	 * its two replacement/clearing methods retains its exact reference or lazy null.
	 */
	ClipboardLibraryScope beginClipboardLibraryRecovery(Construction expected, String documentId) {
		if (!SwingUtilities.isEventDispatchThread()) {
			throw new IllegalStateException("Clipboard library recovery requires EDT");
		}
		if (expected != getKernel().getConstruction() || documentId == null
				|| !documentId.equals(getUniqueId())) {
			throw new IllegalStateException("CLIPBOARD_LIBRARY_OWNER_CHANGED");
		}
		ScriptManager manager = hasScriptManager() ? getScriptManager() : null;
		if (manager != null && !(manager instanceof ClipboardScripts)) {
			throw new IllegalStateException("CLIPBOARD_LIBRARY_MANAGER_CHANGED");
		}
		ClipboardLibraryScope parent = clipboardLibraryRecovery;
		if (parent != null) { parent.requireCurrentOwner(); }
		ClipboardLibraryScope scope = new ClipboardLibraryScope(this, expected, documentId, manager, parent);
		clipboardLibraryRecovery = scope;
		return scope;
	}

	private boolean preservesClipboardLibrary(ClipboardScripts manager) {
		ClipboardLibraryScope scope = clipboardLibraryRecovery;
		if (scope == null) { return false; }
		scope.requireCurrentOwner();
		if (!hasScriptManager() || getScriptManager() != manager) {
			throw new IllegalStateException("CLIPBOARD_LIBRARY_MANAGER_CHANGED");
		}
		return true;
	}

	static final class ClipboardLibraryScope implements AutoCloseable {
		private final AppGeoCeDG owner;
		private final Construction construction;
		private final String documentId;
		private final ScriptManager previousManager;
		private final ClipboardLibraryScope parent;
		private boolean closed;

		private ClipboardLibraryScope(AppGeoCeDG owner, Construction construction, String documentId,
				ScriptManager previousManager, ClipboardLibraryScope parent) {
			this.owner = owner; this.construction = construction; this.documentId = documentId;
			this.previousManager = previousManager; this.parent = parent;
		}

		private void requireCurrentOwner() {
			if (!SwingUtilities.isEventDispatchThread()) {
				throw new IllegalStateException("Clipboard library recovery requires EDT");
			}
			if (owner.getKernel().getConstruction() != construction
					|| !documentId.equals(owner.getUniqueId())) {
				throw new IllegalStateException("CLIPBOARD_LIBRARY_OWNER_CHANGED");
			}
			ScriptManager current = owner.hasScriptManager() ? owner.getScriptManager() : null;
			if ((current != null && !(current instanceof ClipboardScripts))
					|| (previousManager != null && current != previousManager)) {
				throw new IllegalStateException("CLIPBOARD_LIBRARY_MANAGER_CHANGED");
			}
		}

		@Override public void close() {
			if (closed) { return; }
			if (!SwingUtilities.isEventDispatchThread()) {
				throw new IllegalStateException("Clipboard library recovery requires EDT");
			}
			if (owner.clipboardLibraryRecovery != this) {
				throw new IllegalStateException("Clipboard library scopes must close in LIFO order");
			}
			try { requireCurrentOwner(); }
			finally { owner.clipboardLibraryRecovery = parent; closed = true; }
		}
	}

	/** Native defaults outside the lexical image transaction, including host startup. */
	@Override
	protected EventDispatcher newEventDispatcher() {
		return new ClipboardEvents(this);
	}

	ClipboardEventScope silenceClipboardEvents() {
		if (!(getEventDispatcher() instanceof ClipboardEvents events)) {
			throw new IllegalStateException("The document has no owned clipboard event scope");
		}
		return events.silence();
	}

	/** The native readers may enable listeners internally; depth still forbids dispatch. */
	private static final class ClipboardEvents extends EventDispatcher {
		private volatile int silenceDepth;
		private boolean previousEnabled;

		ClipboardEvents(AppGeoCeDG app) {
			super(app); // No access to fields initialized after the inherited App constructor.
		}

		ClipboardEventScope silence() {
			if (silenceDepth++ == 0) {
				previousEnabled = listenersEnabled;
				// Native ScriptManager.reset distinguishes Undo from a new document
				// through this flag; suppressing dispatch alone would lose listeners.
				listenersEnabled = false;
			}
			return new ClipboardEventScope(this);
		}

		@Override
		public void enableListeners() {
			if (silenceDepth == 0) {
				super.enableListeners();
			}
		}

		@Override
		public void dispatchEvent(Event event) {
			if (silenceDepth == 0) {
				super.dispatchEvent(event);
			}
		}

		void release() {
			if (silenceDepth <= 0) {
				throw new IllegalStateException("Clipboard event scope is not active");
			}
			if (--silenceDepth == 0) {
				listenersEnabled = previousEnabled;
			}
		}
	}

	static final class ClipboardEventScope implements AutoCloseable {
		private final ClipboardEvents owner;
		private boolean closed;

		private ClipboardEventScope(ClipboardEvents owner) {
			this.owner = owner;
		}

		@Override
		public void close() {
			if (!closed) {
				closed = true;
				owner.release();
			}
		}
	}

	private static boolean expertInsertionRequested(CommandLineArguments args) {
		boolean enabledByDefault = GeoCeDGProfile.isFeatureEnabledByDefault(
				GeoCeDGExpertReview.FEATURE_ID);
		return args == null ? enabledByDefault
				: args.getBooleanValue(GeoCeDGExpertReview.ARGUMENT, enabledByDefault);
	}

	boolean isExpertInsertionEnabled() {
		return expertInsertionEnabled && !insertionHelper;
	}

	void expertInsertionAction() {
		if (isExpertInsertionEnabled() && !isInsertionIsolated()) {
			new GeoCeDGExpertReview(this).start();
		}
	}

	void recordExpertInsertion(File source, org.geogebra.common.main.undo.UndoCommand step) {
		recordExpertInsertion(source, source, step);
	}

	void recordExpertInsertion(File source, File resolvedSource,
			org.geogebra.common.main.undo.UndoCommand step) {
		if (expertSaveState == null) {
			expertSaveState = new GeoCeDGExpertSaveState(
					(GeoCeDGUndoManager) getKernel().getConstruction().getUndoManager(),
					this::setUnsaved);
		}
		expertSaveState.add(step, source, resolvedSource, getCurrentFile());
	}

	private void clearExpertSaveState() {
		if (expertSaveState != null) {
			expertSaveState.close();
			expertSaveState = null;
		}
	}

	boolean requiresExpertSaveAs() {
		return expertSaveState != null && expertSaveState.isPending();
	}

	File expertSaveSuggestion() {
		return GeoCeDGDocumentPolicy.expertCopySuggestion(getCurrentFile(),
				layerText("Insert.Expert.SaveSuffix"));
	}

	GeoCeDGStyleApplication getStyleApplication() {
		if (styleApplication == null) {
			styleApplication = new GeoCeDGStyleApplication(this);
		}
		return styleApplication;
	}

	GeoCeDGInsertionIsolation getInsertionIsolation() {
		if (insertionIsolation == null) {
			insertionIsolation = new GeoCeDGInsertionIsolation(this);
		}
		return insertionIsolation;
	}

	/** @return whether a serious insertion failure isolated this drawing (P7) */
	boolean isInsertionIsolated() {
		return insertionIsolation != null && insertionIsolation.isActive();
	}

	/**
	 * The central guard of the document operations: refused while a serious insertion
	 * failure isolates the drawing (P7) or while a DXF batch transaction of this document is
	 * open ({@code cedg-dxf-batch-import/v1} section 12.11).
	 *
	 * @return whether document operations are refused now
	 */
	boolean isDocumentLocked() {
		return isInsertionIsolated() || GeoCeDGDxfBatchGuard.isOpen(this);
	}

	/** @return the visible reason of a refused document operation */
	String documentLockText() {
		return isInsertionIsolated() ? layerText("Insert.Isolation.Refused")
				: layerText("DxfBatch.Busy");
	}

	GeoCeDGInsertionSourceChooser getInsertionSourceChooser() {
		if (insertionSourceChooser == null) {
			insertionSourceChooser = GeoCeDGInsertionSourceChooser.swing();
		}
		return insertionSourceChooser;
	}

	void setInsertionSourceChooser(GeoCeDGInsertionSourceChooser chooser) {
		insertionSourceChooser = chooser;
	}

	void setInsertionMessageSink(Consumer<String> sink) {
		insertionMessageSink = sink;
	}

	/** @param text Insert File, Apply Styles or Open message (P6) */
	void showInsertionMessage(String text) {
		if (insertionMessageSink != null) {
			insertionMessageSink.accept(text);
		} else {
			JOptionPane.showMessageDialog(getMainComponent(), text,
					layerText("Insert.Title"), JOptionPane.WARNING_MESSAGE);
		}
	}

	/** File -> Insert -> Image from clipboard; the chooser runs before native acquisition. */
	void insertClipboardImageAction() {
		GeoCeDGDocumentInsertion.Result result = getClipboardImageInsertion().insert();
		if (result != null && result.getMessage() != null && result.getOutcome()
				!= GeoCeDGDocumentInsertion.Outcome.SERIOUS_RECOVERY_FAILURE) {
			showInsertionMessage(result.getMessage());
		}
	}

	/** File -> Insert -> Insert File... (document.insert-file). */
	void insertFileAction() {
		File chosen = getInsertionSourceChooser().choose(this, "Insert.Chooser.InsertTitle");
		if (chosen == null) {
			return;
		}
		GeoCeDGDocumentInsertion.Result result = getDocumentInsertion().insert(
				GeoCeDGDocumentPolicy.resolveInsertionName(chosen), this::confirmAngularInsertion);
		// the isolation dialog itself shows the serious-failure message
		if (result.getMessage() != null && result.getOutcome()
				!= GeoCeDGDocumentInsertion.Outcome.SERIOUS_RECOVERY_FAILURE) {
			showInsertionMessage(result.getMessage());
		}
	}

	private boolean confirmAngularInsertion(GeoCeDGDocumentInsertion.AngularPreview preview) {
		StringBuilder message = new StringBuilder(layerText("Insert.Angle.Confirmation",
				preview.sourceName(), angleModeName(preview.sourceMode()), angleModeName(preview.targetMode())));
		for (GeoCeDGDocumentInsertion.AngularSample sample : preview.samples()) {
			message.append('\n').append(sample.label()).append("   ").append(sample.original())
					.append(" → ").append(sample.adapted());
		}
		if (!preview.dynamicTexts().isEmpty()) {
			message.append("\n\n").append(layerText("Insert.Angle.DynamicTexts"));
			for (GeoCeDGDocumentInsertion.AngularSample sample : preview.dynamicTexts()) {
				message.append('\n').append(sample.label()).append("   ").append(sample.original())
						.append(" → ").append(sample.adapted());
			}
		}
		JTextArea details = new JTextArea(message.toString(), 10, 60);
		details.setEditable(false);
		details.setLineWrap(true);
		details.setWrapStyleWord(true);
		details.setCaretPosition(0);
		Object[] choices = {layerText("Insert.Angle.Accept"), getLocalization().getMenu("Cancel")};
		return JOptionPane.showOptionDialog(getMainComponent(), new JScrollPane(details),
				layerText("Insert.Title"), JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE,
				null, choices, choices[1]) == 0;
	}

	private String angleModeName(int mode) {
		return getLocalization().getMenu(switch (mode) {
			case Kernel.ANGLE_DEGREE -> "Degree";
			case Kernel.ANGLE_RADIANT -> "Radiant";
			case Kernel.ANGLE_DEGREES_MINUTES_SECONDS -> "DegreesMinutesSeconds";
			default -> throw new IllegalArgumentException("Unrecognized angular display mode");
		});
	}

	/** File -> Insert -> Apply Styles... (document.apply-styles). */
	void applyStylesAction() {
		File chosen = getInsertionSourceChooser().choose(this, "Insert.Chooser.StylesTitle");
		if (chosen == null) {
			return;
		}
		GeoCeDGStyleApplication.Result result = getStyleApplication().apply(
				GeoCeDGDocumentPolicy.resolveInsertionName(chosen));
		if (result.getMessage() != null) {
			showInsertionMessage(result.getMessage());
		}
	}

	/**
	 * P7 isolation: no inherited save-changes prompt may write the uncertified drawing;
	 * every prompt route (New, Open, Open Recent, file drop, window close, next file)
	 * is refused while isolated.
	 */
	@Override
	public boolean saveCurrentFile() {
		if (isDocumentLocked()) {
			return false;
		}
		return super.saveCurrentFile();
	}

	/**
	 * P7 isolation: the dialog keys stay with the dialog; no global key handling. The same
	 * holds for every GeoCeDG dispatcher of the process (every window and every hidden helper)
	 * while a DXF batch of any document is open: no shortcut acts, and the inherited Escape
	 * handling, which hides any dialog, never reaches the batch's progress dialog, whose own
	 * Escape binding is a Cancel ({@code cedg-dxf-batch-import/v1} section 12.11).
	 */
	@Override
	public boolean dispatchKeyEvent(KeyEvent event) {
		if (isInsertionIsolated() || GeoCeDGDxfBatchGuard.isAnyOpen()) {
			return false;
		}
		return GeoCeDGArgumentDialog.dispatchKey(event) || GeoCeDGGuideSearch.dispatchKey(event)
				|| GeoCeDGControlLayoutWorkspace.dispatchKey(event)
				|| super.dispatchKeyEvent(event);
	}

	/**
	 * P7 Close exit: closes the window without the inherited save prompt (the
	 * uncertified drawing is discarded, never written). A window-less host discards the
	 * drawing for a new blank document instead.
	 */
	void closeWithoutSavePrompt() {
		// getFrame() would create a frame lazily: look at the existing window only
		if (SwingUtilities.getWindowAncestor(getMainComponent()) instanceof GeoGebraFrame) {
			exitFrame();
			return;
		}
		getKernel().clearConstruction(true);
		getKernel().initUndoInfo();
		setCurrentFile(null);
		setSaved();
		clearDxfReferences();
	}

	@Override
	public EuclidianController newEuclidianController(Kernel kernel) {
		return new GeoCeDGEuclidianController(kernel);
	}

	/** @return the F2-R1 Parallel/Perpendicular activation behaviour of this window */
	GeoCeDGToolActivation getToolActivation() {
		if (toolActivation == null) {
			toolActivation = new GeoCeDGToolActivation();
		}
		return toolActivation;
	}

	/**
	 * PRE-G9B-R6-plus-F2-R1 (Option O1, decision record v1.3 section 7): the
	 * single-argument entry is the activation request of the toolbar button, the menu
	 * and action registry, user tools and scripting ({@code GgbAPI.setMode}); unmarked,
	 * it is a genuine NORMAL request, also for the active tool. A marked Ctrl toolbar
	 * activation, an enclosing explicit request and host synchronization keep
	 * precedence. Direct two-argument calls stay host synchronization.
	 */
	@Override
	public void setMode(int mode) {
		getToolActivation().runAsSingleArgumentRequest(() -> super.setMode(mode));
	}

	/**
	 * PRE-G9B-R6-plus-F2-R1: every mode activation passes here, including same-mode
	 * activations that never reach the controller; the behaviour is resolved first
	 * (authoring-memory.md section 11).
	 */
	@Override
	public void setMode(int mode, ModeSetter m) {
		EuclidianView view = getEuclidianView1();
		if (view != null && view.getEuclidianController() instanceof GeoCeDGEuclidianController
				controller) {
			GeoCeDGToolActivation.Outcome outcome = getToolActivation().resolve(mode,
					view.getMode());
			if (outcome.sameModeBehaviourChange()) {
				controller.cancelPartialGesture(mode);
			}
		}
		super.setMode(mode, m);
		refreshToolMemoryStatus();
	}

	/**
	 * PRE-G9B-R6-plus-F2-R1 (DQ-F2R1-3): the inherited language change switches to Move;
	 * here that switch is host synchronization, and an active Parallel/Perpendicular
	 * tool is restored with its behaviour unless a genuine activation intervened.
	 */
	@Override
	public void setLanguage(Locale locale) {
		EuclidianView view = getEuclidianView1();
		GeoCeDGToolActivation activation = getToolActivation();
		GeoCeDGToolActivation.Snapshot snapshot = view == null ? null
				: activation.snapshot(view.getMode());
		activation.runAsHostSynchronization(() -> super.setLanguage(locale));
		if (snapshot != null && view.getMode() != snapshot.mode
				&& activation.noGenuineActivationSince(snapshot)) {
			activation.runAsRestore(snapshot, () -> setMode(snapshot.mode));
		}
		refreshToolMemoryStatus();
	}

	void refreshToolMemoryStatus() {
		if (statusBar != null) {
			statusBar.updateToolMemory();
		}
	}

	@Override
	protected EuclidianView newEuclidianView(boolean[] showAxes, boolean showGrid) {
		return new GeoCeDGEuclidianView(getEuclidianController(), showAxes,
				showGrid, 1, getSettings().getEuclidian(1));
	}

	@Override
	public void setLocale(Locale locale) {
		// Product language policy only; never remove the upstream locale corpus.
		super.setLocale(locale != null && "es".equals(locale.getLanguage())
				? Locale.forLanguageTag("es") : Locale.ENGLISH);
		if (statusBar != null) {
			statusBar.updateText();
		}
	}

	/**
	 * Input Help visibility stays user-controlled: choosing a tool never calls this. When
	 * the user shows Input Help while a SplineV2 tool is active, it selects the SplineV2
	 * syntax, whichever menu, contextual help or input-bar button asked. PRE-G9B-R5-B:
	 * the entry is selected by its command identity, the authority of the canonical tree.
	 */
	@Override
	public void setShowInputHelpPanel(boolean isVisible) {
		super.setShowInputHelpPanel(isVisible);
		if (isVisible && GeoCeDGSplineV2Authoring.handles(getMode())) {
			GuiManagerD gui = (GuiManagerD) getGuiManager();
			((InputBarHelpPanelD) gui.getInputHelpPanel()).focusCommand(
					Commands.SplineV2.name());
			((AlgebraInputD) gui.getAlgebraInput()).getTextField().setToolTipText(
					GeoCeDGProfile.getText("Workspace.SplineHelp", getLocale().getLanguage()));
		}
	}

	@Override
	protected Image getFrameIcon() {
		return getInternalImage(getFrameIconResource());
	}

	static GeoCeDGBrandingResource getFrameIconResource() {
		return GeoCeDGBrandingResource.APPLICATION_ICON;
	}

	@Override
	protected void showPerspectivePopup() {
		// Construction already has its declarative workspace. Do not cover startup
		// with the inherited Classic perspective chooser; explicit Classic stays separate.
	}

	@Override
	protected GuiManagerD newGuiManager() {
		return new GuiManagerGeoCeDG(this);
	}

	@Override
	public int getGUIFontSize() {
		FontSettings fonts = getSettings().getFontSettings();
		return fonts.getGuiFontSize() == -1
				? getDefaultSettings().getAppFontSize() : fonts.getGuiFontSize();
	}

	@Override
	public void setGUIFontSize(int size) {
		if (presentationPreferences == null) {
			super.setGUIFontSize(size);
			return;
		}
		setPresentationSize(GeoCeDGPresentationPreferences.Category.GENERAL_UI_FONT,
				size == -1 ? GeoCeDGPresentationPreferences.freshDefault(
						GeoCeDGPresentationPreferences.Category.GENERAL_UI_FONT) : size);
	}

	@Override
	public void setFontSize(int points, boolean update) {
		super.setFontSize(points, update);
		if (presentationPreferences != null) {
			reapplyToolbarIconSize();
		}
	}

	@Override
	public Font getMenuFont() {
		return presentationFont(GeoCeDGPresentationPreferences.Category.MENU_FONT,
				super.getMenuFont());
	}

	@Override
	public Font getAlgebraFont() {
		return presentationFont(GeoCeDGPresentationPreferences.Category.ALGEBRA_FONT,
				super.getAlgebraFont());
	}

	@Override
	public Font getConstructionProtocolFont() {
		return presentationFont(
				GeoCeDGPresentationPreferences.Category.CONSTRUCTION_PROTOCOL_FONT,
				super.getConstructionProtocolFont());
	}

	@Override
	public int getEuclidianViewFontSize() {
		return presentationPreferences == null ? super.getEuclidianViewFontSize()
				: presentationPreferences.get(
						GeoCeDGPresentationPreferences.Category.GRAPHICS_FONT);
	}

	@Override
	public int getToolbarIconSize() {
		return presentationPreferences == null ? super.getToolbarIconSize()
				: presentationPreferences.get(
						GeoCeDGPresentationPreferences.Category.TOOLBAR_ICON);
	}

	@Override
	public OptionPanelD newProductPresentationOptionsPanel() {
		return presentationPreferences == null ? null
				: new GeoCeDGPresentationOptionsPanel(this);
	}

	@Override
	public boolean productOwnsPresentationSizing() {
		return presentationPreferences != null;
	}

	@Override
	public OptionPanelD newProductPresentationThemePanel() {
		return themePreference == null ? null : new GeoCeDGThemeOptionsPanel(this);
	}

	@Override
	public String getProductOptionTypeTitle(OptionType type) {
		if (type != OptionType.LAYOUT || themePreference == null) {
			return null;
		}
		return GeoCeDGProfile.getText("Presentation.LayoutTab", getLocale().getLanguage());
	}

	/**
	 * Supplies the application presentation background of a Graphics view.
	 *
	 * <p>The returned color is painted only. It never reaches
	 * {@code EuclidianSettings}, the document XML or the preferences XML, so selecting a
	 * theme cannot rewrite {@code bgColor} in a {@code .cedg} or {@code .ggb} file. A
	 * document whose background differs from the application default background role keeps
	 * its own explicitly chosen color.
	 */
	@Override
	public GColor getPresentationBackground(GColor documentBackground) {
		GeoCeDGPresentationTheme theme = getPresentationTheme();
		if (theme == null || theme.palette() == null) {
			return null;
		}
		return GColor.WHITE.equals(documentBackground) ? theme.palette().canvasColor() : null;
	}

	GeoCeDGPresentationTheme getPresentationTheme() {
		return themePreference == null ? GeoCeDGPresentationTheme.DEFAULT_THEME
				: themePreference.get();
	}

	void setPresentationTheme(GeoCeDGPresentationTheme theme) {
		themePreference.set(theme);
		refreshPresentationTheme();
	}

	int getPresentationSize(GeoCeDGPresentationPreferences.Category category) {
		return presentationPreferences.get(category);
	}

	void setPresentationSize(GeoCeDGPresentationPreferences.Category category,
			int size) {
		presentationPreferences.set(category, size);
		refreshPresentation(category);
	}

	private Font presentationFont(GeoCeDGPresentationPreferences.Category category,
			Font inherited) {
		return presentationPreferences == null ? inherited
				: inherited.deriveFont((float) presentationPreferences.get(category));
	}

	private void initializePresentationPreferences() {
		presentationPreferences = new GeoCeDGPresentationPreferences(
				new GeoCeDGPresentationPreferences.InheritedValues(
						getGUIFontSize(), getGUIFontSize(), super.getToolbarIconSize(),
						getPlainFont().getSize(), getPlainFont().getSize(), getFontSize()));
		applyGeneralUIFontSize();
		reapplyToolbarIconSize();
		getEuclidianView1().updateFonts();
		if (getGuiManager() != null) {
			((GuiManagerD) getGuiManager()).updateFonts();
		}
	}

	private void initializePresentationTheme() {
		themePreference = new GeoCeDGThemePreference();
		GeoCeDGThemeInstaller.applyRoles(themePreference.get());
	}

	@Override
	protected void updateComponentTreeUI() {
		// The inherited startup path builds menus and toolbars before this instance exists,
		// so reassert the roles before the ordinary Desktop component-tree refresh.
		GeoCeDGThemeInstaller.applyRoles(getPresentationTheme());
		super.updateComponentTreeUI();
	}

	private void refreshPresentationTheme() {
		GeoCeDGThemeInstaller.install(getPresentationTheme());
		GuiManagerD manager = getGuiManager() == null ? null : (GuiManagerD) getGuiManager();
		if (manager != null) {
			// Rebuild the seams that explicitly paint a presentation role on creation.
			manager.updateToolbar();
			if (manager.isUsingConstructionProtocol()) {
				((ConstructionProtocolViewD) manager.getConstructionProtocolView()).initGUI();
			}
		}
		repaintPresentationViews();
	}

	private void repaintPresentationViews() {
		if (getEuclidianView1() != null) {
			getEuclidianView1().updateBackground();
		}
		if (hasEuclidianView2EitherShowingOrNot(1)) {
			getEuclidianView2(1).updateBackground();
		}
	}

	private void reapplyToolbarIconSize() {
		getImageManager().setMaxIconSize(getToolbarIconSize());
		if (getGuiManager() != null) {
			((GuiManagerD) getGuiManager()).updateToolbar();
		}
	}

	private void refreshPresentation(GeoCeDGPresentationPreferences.Category category) {
		GuiManagerD manager = getGuiManager() == null ? null
				: (GuiManagerD) getGuiManager();
		switch (category) {
		case GENERAL_UI_FONT:
			applyGeneralUIFontSize();
			if (manager != null) {
				manager.updateFonts();
			}
			break;
		case MENU_FONT:
			if (manager != null && manager.getMenuBar() instanceof GeoGebraMenuBar menuBar) {
				menuBar.updateFonts();
			}
			break;
		case TOOLBAR_ICON:
			getImageManager().setMaxIconSize(getPresentationSize(category));
			if (manager != null) {
				manager.updateToolbar();
			}
			break;
		case ALGEBRA_FONT:
			if (manager != null) {
				manager.getAlgebraView().updateFonts();
			}
			break;
		case CONSTRUCTION_PROTOCOL_FONT:
			if (manager != null && manager.isUsingConstructionProtocol()) {
				((ConstructionProtocolViewD) manager.getConstructionProtocolView()).initGUI();
				if (manager.getCPNavigationIfExists()
						instanceof ConstructionProtocolNavigationD navigation) {
					navigation.initGUI();
				}
			}
			break;
		case GRAPHICS_FONT:
			getEuclidianView1().updateFonts();
			if (hasEuclidianView2EitherShowingOrNot(1)) {
				getEuclidianView2(1).updateFonts();
			}
			break;
		default:
			throw new IllegalStateException("Unhandled presentation category " + category);
		}
	}

	private void applyGeneralUIFontSize() {
		int size = getPresentationSize(
				GeoCeDGPresentationPreferences.Category.GENERAL_UI_FONT);
		getFontSettingsUpdater().setGUIFontSizeAndUpdate(size);
		getFontManager().setFontSize(size);
		getImageManager().setMaxIconSize(getToolbarIconSize());
	}

	@Override
	protected GlobalKeyDispatcherD newGlobalKeyDispatcher() {
		return new GlobalKeyDispatcherD(this) {
			private final GeoCeDGEuclidianStyleBar.PopupEscape popupEscape =
					new GeoCeDGEuclidianStyleBar.PopupEscape(AppGeoCeDG.this);

			@Override
			public boolean dispatchKeyEvent(KeyEvent event) {
				if (popupEscape.dispatch(event)) {
					return true;
				}
				// Inline M08-S controls own their Swing keys; arrows/Enter/Space must
				// not reach global geometry shortcuts while choosing an address.
				if (getGuiManager() instanceof GuiManagerGeoCeDG gui
						&& gui.isReferencePointPanelComponent(event.getComponent())) {
					return false;
				}
				return super.dispatchKeyEvent(event);
			}

			@Override
			public boolean handleGeneralKeys(KeyEvent event) {
				if (event.getKeyCode() == KeyEvent.VK_ESCAPE
						&& getActiveEuclidianView() != null
						&& getActiveEuclidianView().getEuclidianController()
								instanceof GeoCeDGEuclidianController) {
					GeoCeDGEuclidianController controller =
							(GeoCeDGEuclidianController) getActiveEuclidianView()
									.getEuclidianController();
					if (getActiveEuclidianView() instanceof GeoCeDGEuclidianView view) {
						var workspace = view.controlLayoutWorkspace();
						if (workspace != null && workspace.cancelGesture()) {
							return true;
						}
					}
					controller.cancelReferencePoint();
					if (controller.isZoomWindowActive()) {
						controller.cancelZoomWindow();
					}
				}
				return super.handleGeneralKeys(event);
			}

			/**
			 * PRE-G9B-R6-plus-B hidden export routes (AQ-X3): U opens the Picture
			 * surface and C copies through the picture service (both reach the same
			 * service through the host handling and the copy override); W and M are
			 * consumed without action; D runs only the GeoCeDG DXF action, so the
			 * host branch never writes selectionAllowed or slider fixing; B keeps
			 * the host Base64 document copy.
			 */
			@Override
			protected boolean handleCtrlKey(KeyCodes key, boolean isShiftDown,
					boolean fromSpreadsheet, boolean fromEuclidianView) {
				if (isShiftDown) {
					switch (key) {
					case W:
					case M:
						return true;
					case D:
						dxfShortcutAction.run();
						return true;
					default:
						break;
					}
				}
				return super.handleCtrlKey(key, isShiftDown, fromSpreadsheet,
						fromEuclidianView);
			}
		};
	}

	@Override
	public boolean saveGeoGebraFile(File file) {
		return saveNativeDocument(file, false);
	}

	boolean saveNativeAs(File file) {
		return requiresExpertSaveAs() ? saveNativeDocument(file, true) : saveGeoGebraFile(file);
	}

	private boolean saveNativeDocument(File file, boolean saveAs) {
		if (isDocumentLocked()) {
			// P7: the uncertified drawing is never written; DXF batch: no partial persistence
			showInsertionMessage(documentLockText());
			return false;
		}
		if (!GeoCeDGDocumentPolicy.isNative(file)) {
			showError(Errors.InvalidInput, file == null ? "" : file.getName());
			return false;
		}
		boolean expert = requiresExpertSaveAs();
		if (expert && (!saveAs || !expertSaveState.isDistinctTarget(file))) {
			showInsertionMessage(layerText("Insert.Expert.NewPath"));
			return false;
		}
		boolean saved = super.saveGeoGebraFile(file);
		if (saved && expert) {
			expertSaveState.savedCopy();
		}
		return saved;
	}

	@Override
	protected AppConfig createDocumentPreflightConfig() {
		AppConfigGeoCeDG config = (AppConfigGeoCeDG) getConfig();
		return documentPreflightConfig(config.getRuntimeFeatureService()
				.isLocusV2CreationEnabled(), config.getRuntimeFeatureService()
						.isExtendedDxfEnabled(), config.getReferenceStorePolicy());
	}

	/**
	 * The fresh product configuration of a document preflight, from the values of the live
	 * configuration it depends on; also used by the separate recovery-archive verifier JVM
	 * (DXF-BATCH O1-B), so that both build it the same way.
	 *
	 * @param locusV2CreationEnabled runtime feature of the live configuration
	 * @param extendedDxfEnabled runtime feature of the live configuration
	 * @param referenceStorePolicy store budget of the live configuration
	 * @return a new preflight configuration
	 */
	static AppConfigGeoCeDG documentPreflightConfig(boolean locusV2CreationEnabled,
			boolean extendedDxfEnabled, DxfReferenceStorePolicy referenceStorePolicy) {
		AppConfigGeoCeDG preflight = new AppConfigGeoCeDG(locusV2CreationEnabled,
				extendedDxfEnabled);
		// PRE-G9B-MAINT-A-DXF0-RC: the preflight applies the same station budget
		preflight.setReferenceStorePolicy(referenceStorePolicy);
		return preflight;
	}

	/**
	 * Resolves the runtime feature policy for one GeoCeDG launch.
	 *
	 * <p>PRE-G9B-P1 promoted both surfaces to product defaults. The historical
	 * arguments remain accepted compatibility syntax and keep working as explicit
	 * diagnostic overrides in both directions, so {@code --enableLocusV2=false}
	 * still starts GeoCeDG without the Locus V2 creation surface. Neither argument
	 * changes durable identity, serialization or geometric meaning.
	 */
	private static AppConfigGeoCeDG createConfig(CommandLineArguments args) {
		AppConfigGeoCeDG config = new AppConfigGeoCeDG(
				args == null ? AppConfigGeoCeDG.DEFAULT_LOCUS_V2_CREATION_ENABLED
						: args.getBooleanValue(RuntimeFeatureService.LOCUS_V2_ARGUMENT,
								AppConfigGeoCeDG.DEFAULT_LOCUS_V2_CREATION_ENABLED),
				args == null ? AppConfigGeoCeDG.DEFAULT_EXTENDED_DXF_ENABLED
						: args.getBooleanValue(RuntimeFeatureService.EXTENDED_DXF_ARGUMENT,
								AppConfigGeoCeDG.DEFAULT_EXTENDED_DXF_ENABLED));
		// PRE-G9B-MAINT-A-DXF0-RC (cedg-reference-store/v1 section 5.3): the station budget
		config.setReferenceStorePolicy(GeoCeDGDxfReferenceSession.stationPolicy());
		return config;
	}

	private void bindFeatureService(AppConfigGeoCeDG config) {
		config.getRuntimeFeatureService().bindPreservationContext(
				() -> getKernel().getConstruction().isFileLoading());
		getKernel().setDocumentMacroCommandAuthorityEnabled(true);
		getKernel().getAlgebraProcessor().setSpatialRedefineAssessmentHandler(
				new GeoCeDGSpatialRedefineFrontend(this));
	}

	@Override
	protected boolean isAdditionalTransactionalDocument(FileExtensions extension) {
		return FileExtensions.GEOGEBRA.equals(extension);
	}

	@Override
	protected void prepareNativeDocumentAppearance() {
		// PRE-G9B-MAINT-A-DXF0-RC (section 7.1 item 1): every native load starts empty-handed
		preparedReferenceStore = null;
		if (GeoGebraPreferencesD.getPref() instanceof GeoGebraPortablePreferences portable) {
			setLabelingStyle(portable.getFactoryLabelingStyle(this).getValue());
		}
	}

	@Override
	protected void applyNativeDocumentPreferenceFallback() {
		if (!insertionHelper && !getXMLio().hasDocumentLabelingStyle()
				&& GeoGebraPreferencesD.getPref() instanceof GeoGebraPortablePreferences portable) {
			setLabelingStyle(portable.getGeoCeDGLabelingStyle(this).getValue());
		}
	}

	void setSpatialRedefinePresentation(
			GeoCeDGSpatialRedefineFrontend.Presentation presentation) {
		getKernel().getAlgebraProcessor().setSpatialRedefineAssessmentHandler(
				new GeoCeDGSpatialRedefineFrontend(presentation));
	}

	@Override
	public byte[] getMacroFileAsByteArray() {
		// This host hook is consumed only by Save Settings. Never install all
		// document-local macros implicitly as application-wide startup tools.
		// Native document writing and explicit Tool Manager GGT export are separate.
		try {
			ByteArrayOutputStream output = new ByteArrayOutputStream();
			getXMLio().writeMacroStream(output, new ArrayList<>(), new ArrayList<>());
			return output.toByteArray();
		} catch (IOException exception) {
			throw new IllegalStateException("Cannot create empty tool-preference snapshot",
					exception);
		}
	}

	@Override
	public void loadMacroFileFromByteArray(byte[] bytes, boolean removeOldMacros) {
		if (!removeOldMacros) {
			// Explicit host Tool Manager dependency loading is document-local.
			super.loadMacroFileFromByteArray(bytes, false);
		}
		// The true branch is exclusively inherited startup preference loading.
		// Explicit installation lives in the isolated GeoCeDG user-tool library.
	}
}
