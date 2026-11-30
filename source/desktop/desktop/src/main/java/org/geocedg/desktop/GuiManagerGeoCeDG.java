/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Point;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;

import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geocedg.common.kernel.geos.GeoLocusV2;
import org.geocedg.common.main.feature.RuntimeFeatureService;
import org.geogebra.common.euclidian.EuclidianConstants;
import org.geogebra.common.awt.GPoint;
import org.geogebra.common.euclidian.EuclidianController;
import org.geogebra.common.euclidian.EuclidianView;
import org.geogebra.common.gui.view.consprotocol.ConstructionProtocolNavigation;
import org.geogebra.common.gui.view.consprotocol.ConstructionProtocolView;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.main.MyError.Errors;
import org.geogebra.common.main.settings.EuclidianSettings;
import org.geogebra.common.plugin.EventType;
import org.geogebra.common.util.FileExtensions;
import org.geogebra.desktop.euclidian.EuclidianStyleBarD;
import org.geogebra.desktop.euclidian.EuclidianViewD;
import org.geogebra.desktop.euclidianND.EuclidianViewInterfaceD;
import org.geogebra.desktop.geogebra3D.euclidianFor3D.EuclidianControllerFor3DD;
import org.geogebra.desktop.geogebra3D.euclidianFor3D.EuclidianViewFor3DD;
import org.geogebra.desktop.geogebra3D.gui.GuiManager3D;
import org.geogebra.desktop.gui.ContextMenuChooseGeoD;
import org.geogebra.desktop.gui.app.FileExtensionFilter;
import org.geogebra.desktop.gui.dialog.DialogManagerD;
import org.geogebra.desktop.gui.menubar.GeoGebraMenuBar;
import org.geogebra.desktop.gui.toolbar.ToolbarContainer;
import org.geogebra.desktop.gui.util.GeoGebraFileChooser;
import org.geogebra.desktop.gui.view.algebra.AlgebraControllerD;
import org.geogebra.desktop.gui.view.algebra.AlgebraViewD;
import org.geogebra.desktop.gui.view.properties.PropertiesViewD;
import org.geogebra.desktop.main.AppD;

/** GeoCeDG GUI manager preserving all inherited 3D/Desktop behavior. */
final class GuiManagerGeoCeDG extends GuiManager3D {
	private GeoCeDGActionRegistry actionRegistry;
	private GeoCeDGWorkspaceController workspaceController;
	private ArrayList<GeoElement> contextGeos;
	private JComponent referencePointPanel;
	private ConstructionProtocolView constructionProtocol;

	GuiManagerGeoCeDG(AppD app) {
		super(app);
		app.getEventDispatcher().addEventListener(event -> {
			if (event.type == EventType.UNDO || event.type == EventType.REDO) {
				refreshAngleUnitPreferences();
			}
		});
	}

	void refreshAngleUnitPreferences() {
		if (!SwingUtilities.isEventDispatchThread()) {
			// Read the effective unit when the refresh runs, even after another replacement.
			SwingUtilities.invokeLater(this::refreshAngleUnitPreferences);
		} else if (hasPropertiesView()) {
			((PropertiesViewD) getPropertiesView()).refreshAngleUnit();
		}
	}

	/** M08-S only: retain the native AlgebraInputD and its existing layout. */
	@Override
	public JComponent getAlgebraInput() {
		JComponent input = super.getAlgebraInput();
		if (getApp().showAlgebraInput() && referencePointPanel != null
				&& referencePointPanel.getParent() != input) {
			input.add(referencePointPanel, BorderLayout.NORTH);
			input.revalidate();
			input.repaint();
		}
		return input;
	}

	/** The point-tool controls also exist when a document hides its input bar. */
	void refreshReferencePointPanel() {
		if (referencePointPanel == null) { return; }
		if (getApp().showAlgebraInput()) { getAlgebraInput(); }
		else if (getApp() instanceof AppGeoCeDG product) {
			product.mountReferencePointPanel(referencePointPanel);
		}
	}

	void setReferencePointPanel(JComponent panel) {
		if (referencePointPanel != null) { removeReferencePointPanel(referencePointPanel); }
		referencePointPanel = panel;
		refreshReferencePointPanel();
	}

	void removeReferencePointPanel(JComponent panel) {
		if (referencePointPanel != panel) { return; }
		referencePointPanel = null;
		if (panel.getParent() != null) {
			var parent = panel.getParent();
			parent.remove(panel);
			parent.revalidate();
			parent.repaint();
		}
	}

	boolean isReferencePointPanelComponent(Component component) {
		return referencePointPanel != null && component != null
				&& (component == referencePointPanel
						|| SwingUtilities.isDescendingFrom(component, referencePointPanel));
	}

	@Override
	protected GeoGebraMenuBar newMenuBar() {
		if (GeoCeDGProfile.isLegacyFallback()) {
			return new GeoGebraMenuBar(getApp(),
					(org.geogebra.desktop.gui.layout.LayoutD) getLayout()) {
				private static final long serialVersionUID = 1L;

				@Override
				public void initMenubar() {
					super.initMenubar();
					JMenu diagnostic = new JMenu("GeoCeDG v1");
					diagnostic.setToolTipText(GeoCeDGProfile.getFallbackDiagnostic(
							getApp().getLocale().getLanguage()));
					diagnostic.getAccessibleContext().setAccessibleDescription(
							diagnostic.getToolTipText());
					diagnostic.setEnabled(false);
					add(diagnostic);
				}
			};
		}
		return new GeoCeDGMenuBar(getApp());
	}

	GeoCeDGActionRegistry getActionRegistry() {
		if (actionRegistry == null) {
			actionRegistry = new GeoCeDGActionRegistry(getApp());
		}
		return actionRegistry;
	}

	@Override
	public ConstructionProtocolView getConstructionProtocolView() {
		ConstructionProtocolView view = super.getConstructionProtocolView();
		constructionProtocol = view;
		return view;
	}

	/**
	 * DXF-BATCH ({@code cedg-dxf-batch-import/v1} section 12.5 step 3): the Construction
	 * Protocol is refreshed after the linearization point only if its view exists; this
	 * accessor never creates it.
	 *
	 * @return the Construction Protocol view if it was ever created, else null
	 */
	ConstructionProtocolView existingConstructionProtocolView() {
		return constructionProtocol;
	}

	/**
	 * DXF-BATCH ({@code cedg-dxf-batch-import/v1} section 5.3, I1 review N3): the navigation
	 * bars are the GeoCeDG subclass whose playback state the batch reads; registered with the
	 * Construction Protocol view exactly as the inherited factory does.
	 */
	@Override
	protected ConstructionProtocolNavigation newConstructionProtocolNavigation(int viewID) {
		GeoCeDGConstructionProtocolNavigation navigation =
				new GeoCeDGConstructionProtocolNavigation(getApp(), viewID);
		if (constructionProtocol != null) {
			navigation.register(constructionProtocol);
		}
		return navigation;
	}

	/** @return whether a Construction Protocol playback of this document runs */
	boolean isConstructionProtocolPlaybackRunning() {
		Collection<ConstructionProtocolNavigation> bars = getAllCPNavigations();
		if (bars != null) {
			for (ConstructionProtocolNavigation bar : bars) {
				if (bar instanceof GeoCeDGConstructionProtocolNavigation navigation
						&& navigation.isPlaybackRunning()) {
					return true;
				}
			}
		}
		return false;
	}

	GeoCeDGWorkspaceController getWorkspaceController() {
		if (workspaceController == null) {
			workspaceController = new GeoCeDGWorkspaceController(getApp(), getActionRegistry());
		}
		return workspaceController;
	}

	@Override
	protected ToolbarContainer newToolbarContainer() {
		if (GeoCeDGProfile.isLegacyFallback()) {
			return super.newToolbarContainer();
		}
		return new GeoCeDGToolbarContainer(getApp(), getWorkspaceController());
	}

	@Override
	protected AlgebraViewD newAlgebraView(AlgebraControllerD controller) {
		return new GeoCeDGAlgebraView(controller, (AppGeoCeDG) getApp());
	}

	@Override
	protected EuclidianViewD newEuclidianView(boolean[] showAxis, boolean showGrid,
			int viewId) {
		// PRE-G9B-R6-plus-F4-A: Graphics 2 as inherited, with the GeoCeDG style bar
		return new Graphics2View(new EuclidianControllerFor3DD(kernel), showAxis,
				showGrid, viewId, getApp().getSettings().getEuclidian(viewId));
	}

	/** The inherited Graphics 2 view; only its style-bar factory differs. */
	private static final class Graphics2View extends EuclidianViewFor3DD {
		Graphics2View(EuclidianController controller, boolean[] showAxis,
				boolean showGrid, int viewId, EuclidianSettings settings) {
			super(controller, showAxis, showGrid, viewId, settings);
			// the drop route consults the central transaction guard (section 12.11)
			getJPanel().setTransferHandler(new GeoCeDGEuclidianViewTransferHandler(this));
		}

		@Override
		protected EuclidianStyleBarD newEuclidianStyleBar() {
			return new GeoCeDGEuclidianStyleBar(this);
		}
	}

	@Override
	public void showPopupMenu(ArrayList<GeoElement> geos, Component invoker, GPoint p) {
		contextGeos = geos;
		try {
			super.showPopupMenu(geos, invoker, p);
		} finally {
			contextGeos = null;
		}
	}

	@Override
	protected void decorateProductContextMenu(JPopupMenu menu) {
		decorateProductContextMenu(menu, contextGeos);
	}

	/**
	 * @param menu already constructed host popup
	 * @param geos the objects the popup was opened for, or null
	 */
	void decorateProductContextMenu(JPopupMenu menu, Collection<GeoElement> geos) {
		if (GeoCeDGProfile.isLegacyFallback()) {
			return;
		}
		JPopupMenu projection = getWorkspaceController().createContextMenu();
		JMenu product = new JMenu("GeoCeDG");
		while (projection.getComponentCount() > 0) {
			product.add(projection.getComponent(0));
		}
		menu.addSeparator();
		// POST-E2-P4: the explicit offset conversion of the semantic dimension whose
		// outputs the object context menu was opened for
		JMenuItem offset = new GeoCeDGDimensionOffsetConversion(getApp())
				.menuItem(geos);
		if (offset != null) {
			menu.add(offset);
		}
		JMenuItem reference = referencePointMenuItem(geos);
		if (reference != null) { menu.add(reference); }
		menu.add(product);
	}

	/** Discoverable selection of the existing reference-placement flow. */
	JMenuItem referencePointMenuItem(Collection<GeoElement> geos) {
		if (geos == null || geos.size() != 1 || GeoCeDGProfile.isLegacyFallback()) { return null; }
		GeoElement source = geos.iterator().next();
		var active = getApp().getActiveEuclidianView();
		if (source == null || !source.isDefined()
				|| active == null || !(active.getEuclidianController()
						instanceof GeoCeDGEuclidianController)
				|| !(source instanceof GeoLocusV2
						? RuntimeFeatureService.mayCreateLocusV2(source.getConstruction())
						: GeoCeDGNativePointPlacement.supports(source))) { return null; }
		boolean spanish = "es".equals(getApp().getLocale().getLanguage());
		JMenuItem item = new JMenuItem(spanish ? "Crear punto desde referencia Q"
				: "Create point from reference Q");
		item.setName("geocedg-point-from-reference");
		item.addActionListener(event -> {
			if (getApp().getActiveEuclidianView().getEuclidianController()
					instanceof GeoCeDGEuclidianController controller
					&& source.getConstruction() == getApp().getKernel().getConstruction()
					&& source.isDefined() && source.getConstruction().getGeoSetConstructionOrder().contains(source)) {
				getApp().setMode(EuclidianConstants.MODE_POINT);
				controller.referencePointTool().startFromReference(source);
			}
		});
		return item;
	}

	/**
	 * POST-E2-P4 follow-up: a right click in the Graphics View always opens the inherited
	 * chooser menu, even for a single object, and that menu is not decorated. When the
	 * menu is opened for outputs of one native dimension it gains the same offset action
	 * as the object menu; every other context keeps the inherited chooser unchanged.
	 */
	@Override
	public void showPopupChooseGeo(ArrayList<GeoElement> selectedGeos,
			ArrayList<GeoElement> geos, EuclidianView view, GPoint p) {
		JMenuItem offset = chooseGeoOffsetItem(selectedGeos);
		JMenuItem reference = referencePointMenuItem(selectedGeos);
		if (offset == null && reference == null) {
			super.showPopupChooseGeo(selectedGeos, geos, view, p);
			return;
		}
		getApp().getActiveEuclidianView().resetMode();
		Component invoker = ((EuclidianViewInterfaceD) view).getJPanel();
		Point screenPos = invoker.isShowing() ? invoker.getLocationOnScreen()
				: new Point(0, 0);
		screenPos.translate(p.x, p.y);
		JPopupMenu menu = new ContextMenuChooseGeoD(getApp(), view, selectedGeos, geos,
				screenPos, p).getWrappedPopup();
		menu.addSeparator();
		if (offset != null) { menu.add(offset); }
		if (reference != null) { menu.add(reference); }
		showContextMenu(menu, invoker, p);
	}

	/**
	 * @param selectedGeos objects the Graphics View menu is opened for
	 * @return the offset action of their native dimension, or null
	 */
	JMenuItem chooseGeoOffsetItem(Collection<GeoElement> selectedGeos) {
		if (GeoCeDGProfile.isLegacyFallback()) {
			return null;
		}
		return new GeoCeDGDimensionOffsetConversion(getApp()).menuItem(selectedGeos);
	}

	/**
	 * @param menu menu to show
	 * @param invoker Graphics View panel
	 * @param p position in the panel
	 */
	void showContextMenu(JPopupMenu menu, Component invoker, GPoint p) {
		menu.show(invoker, p.x, p.y);
	}

	@Override
	protected FileExtensions[] getDocumentOpenExtensions() {
		return GeoCeDGDocumentPolicy.documentOpenExtensions();
	}

	@Override
	protected String getDocumentOpenDescription() {
		return AppConfigGeoCeDG.APPLICATION_NAME + " " + getLocalization().getMenu("Files");
	}

	/**
	 * PRE-G9B-R6-plus-F3 GeoCeDG Open (A1, OFF-B, F-1): the inherited save prompt, then
	 * the shared chooser with exactly one filter, the document filter; Insert File and
	 * Apply Styles are separate File -> Insert actions and OFF is not offered. Each
	 * selection resolves by {@link GeoCeDGDocumentPolicy#resolveOpenName}; an OFF or
	 * unresolved name is refused with a message. Cancel does nothing. The v1 fallback
	 * keeps the inherited dialog.
	 */
	@Override
	public void openFile(File file) {
		if (GeoCeDGProfile.isLegacyFallback()) {
			super.openFile(file);
			return;
		}
		if (!(getApp().isSaved() || getApp().saveCurrentFile())) {
			return;
		}
		((DialogManagerD) getDialogManager()).initFileChooser();
		GeoGebraFileChooser chooser = ((DialogManagerD) getDialogManager()).getFileChooser();
		chooser.setMode(GeoGebraFileChooser.MODE_GEOGEBRA);
		chooser.setCurrentDirectory(getApp().getCurrentPath());
		chooser.setMultiSelectionEnabled(true);
		chooser.setSelectedFile(file != null ? file : getApp().getCurrentFile());
		chooser.resetChoosableFileFilters();
		FileExtensionFilter documents = new FileExtensionFilter();
		for (FileExtensions extension : getDocumentOpenExtensions()) {
			documents.addExtension(extension);
		}
		documents.addExtension(FileExtensions.GEOGEBRA_TOOL);
		documents.addExtension(FileExtensions.HTML);
		documents.addExtension(FileExtensions.HTM);
		documents.setDescription(getDocumentOpenDescription());
		chooser.addChoosableFileFilter(documents);
		chooser.setFileFilter(documents);
		File[] selected = null;
		try {
			if (chooser.showOpenDialog(getApp().getMainComponent())
					== JFileChooser.APPROVE_OPTION) {
				selected = chooser.getSelectedFiles();
				if (selected == null || selected.length == 0) {
					selected = new File[] {chooser.getSelectedFile()};
				}
			}
		} finally {
			chooser.setMultiSelectionEnabled(false);
		}
		openResolved(selected);
	}

	/**
	 * @param selected chooser selection, or null after cancellation
	 * @return the files passed to the inherited open (refusals shown)
	 */
	List<File> openResolved(File[] selected) {
		List<File> resolved = new ArrayList<>();
		if (selected == null) {
			return resolved;
		}
		for (File candidate : selected) {
			if (candidate == null) {
				continue;
			}
			File file = GeoCeDGDocumentPolicy.resolveOpenName(candidate);
			if (file == null) {
				refuseOpen(candidate);
			} else {
				resolved.add(file);
			}
		}
		if (!resolved.isEmpty()) {
			super.doOpenFiles(resolved.toArray(new File[0]), true);
		}
		return resolved;
	}

	private void refuseOpen(File file) {
		AppGeoCeDG app = (AppGeoCeDG) getApp();
		app.showInsertionMessage(GeoCeDGDocumentPolicy.isOff(file)
				? app.layerText("Open.Reject.Off", file.getName())
				: app.layerText("Open.Reject.NotFound", file.getName()));
	}

	/**
	 * Every caller (chooser, file drop, recent list) refuses OFF files in the GeoCeDG
	 * UI, and nothing opens over an isolated drawing (P7). The v1 fallback is inherited.
	 */
	@Override
	public synchronized void doOpenFiles(File[] files, boolean allowOpeningInThisInstance) {
		if (GeoCeDGProfile.isLegacyFallback() || files == null) {
			super.doOpenFiles(files, allowOpeningInThisInstance);
			return;
		}
		AppGeoCeDG app = (AppGeoCeDG) getApp();
		if (app.isDocumentLocked()) {
			app.showInsertionMessage(app.documentLockText());
			return;
		}
		List<File> accepted = new ArrayList<>();
		for (File file : files) {
			if (GeoCeDGDocumentPolicy.isOff(file)) {
				refuseOpen(file);
			} else {
				accepted.add(file);
			}
		}
		if (!accepted.isEmpty()) {
			super.doOpenFiles(accepted.toArray(new File[0]), allowOpeningInThisInstance);
		}
	}

	@Override
	public boolean save() {
		if (((AppGeoCeDG) getApp()).isDocumentLocked()) {
			((AppGeoCeDG) getApp()).showInsertionMessage(
					((AppGeoCeDG) getApp()).documentLockText());
			return false;
		}
		getApp().setWaitCursor();
		getDialogManager().closeAll();
		File currentFile = getApp().getCurrentFile();
		boolean success;
		if (((AppGeoCeDG) getApp()).requiresExpertSaveAs()
				|| GeoCeDGDocumentPolicy.requiresNativeSaveAs(currentFile)
				|| !currentFile.canWrite()) {
			success = saveAs();
		} else {
			success = getApp().saveGeoGebraFile(currentFile);
		}
		getApp().setDefaultCursor();
		return success;
	}

	@Override
	public boolean saveAs() {
		if (((AppGeoCeDG) getApp()).isDocumentLocked()) {
			((AppGeoCeDG) getApp()).showInsertionMessage(
					((AppGeoCeDG) getApp()).documentLockText());
			return false;
		}
		getApp().needThumbnailFor3D();
		AppGeoCeDG app = (AppGeoCeDG) getApp();
		File suggestion = app.requiresExpertSaveAs() ? app.expertSaveSuggestion()
				: GeoCeDGDocumentPolicy.nativeSuggestion(app.getCurrentFile());
		File file = showSaveDialog(FileExtensions.GEOCEDG, suggestion,
				AppConfigGeoCeDG.APPLICATION_NAME + " "
						+ getLocalization().getMenu("Files"), true, false);
		return saveAsTo(file);
	}

	/**
	 * Completes a native Save As after target selection. Keeping this seam free
	 * of chooser UI lets the document-state transition be verified directly.
	 *
	 * @param file selected native target, or {@code null} after cancellation
	 * @return whether a complete native document was published
	 */
	boolean saveAsTo(File file) {
		if (file == null) {
			return false;
		}
		boolean success = ((AppGeoCeDG) getApp()).saveNativeAs(file);
		if (success) {
			getApp().setCurrentFile(file);
		}
		return success;
	}

	@Override
	public File showSaveDialog(FileExtensions extension, File selectedFile,
			String description, boolean promptOverwrite, boolean dirsOnly) {
		if (!FileExtensions.GEOCEDG.equals(extension)) {
			return super.showSaveDialog(extension, selectedFile, description,
					promptOverwrite, dirsOnly);
		}
		File suggestion = selectedFile;
		while (true) {
			File target = super.showSaveDialog(extension, suggestion, description,
					promptOverwrite, dirsOnly);
			if (target == null) {
				return target;
			}
			File normalized = GeoCeDGDocumentPolicy.normalizeNativeSuffix(target);
			if (!normalized.getName().equals(target.getName())) {
				suggestion = normalized;
				continue;
			}
			if (!GeoCeDGDocumentPolicy.hasConflictingSuffix(target)) {
				return target;
			}
			getApp().showError(Errors.InvalidInput, target.getName());
			suggestion = GeoCeDGDocumentPolicy.nativeSuggestion(target);
		}
	}
}
