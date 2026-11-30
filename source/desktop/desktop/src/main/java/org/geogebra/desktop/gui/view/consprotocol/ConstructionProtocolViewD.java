/*
 * GeoGebra - Dynamic Mathematics for Everyone
 * Copyright (c) GeoGebra GmbH, Altenbergerstr. 69, 4040 Linz, Austria
 * https://www.geogebra.org
 * 
 * This file is licensed by GeoGebra GmbH under the EUPL 1.2 licence and
 * may be used under the EUPL 1.2 in compatible projects (see Article 5
 * and the Appendix of EUPL 1.2 for details).
 * You may obtain a copy of the licence at:
 * https://interoperable-europe.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 * 
 * Note: The overall GeoGebra software package is free to use for
 * non-commercial purposes only.
 * See https://www.geogebra.org/license for full licensing details
 */

package org.geogebra.desktop.gui.view.consprotocol;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.HeadlessException;
import java.awt.Insets;
import java.awt.Point;
import java.awt.dnd.DragSource;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTable.PrintMode;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.TableColumnModelEvent;
import javax.swing.event.TableColumnModelListener;
import javax.swing.event.TableModelEvent;
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import javax.swing.text.View;

import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geogebra.common.awt.GPoint;
import org.geogebra.common.gui.SetLabels;
import org.geogebra.common.gui.view.consprotocol.ConstructionProtocolView;
import org.geogebra.common.jre.util.Base64;
import org.geogebra.common.kernel.Construction;
import org.geogebra.common.kernel.StringTemplate;
import org.geogebra.common.kernel.algos.ConstructionElement;
import org.geogebra.common.kernel.cas.AlgoDependentCasCell;
import org.geogebra.common.kernel.geos.GProperty;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.common.kernel.kernelND.GeoElementND;
import org.geogebra.common.main.App;
import org.geogebra.common.main.GeoGebraColorConstants;
import org.geogebra.common.main.settings.AbstractSettings;
import org.geogebra.common.main.settings.ConstructionProtocolSettings;
import org.geogebra.common.main.settings.SettingListener;
import org.geogebra.common.util.FileExtensions;
import org.geogebra.common.util.debug.Log;
import org.geogebra.desktop.awt.GColorD;
import org.geogebra.desktop.euclidian.event.MouseEventUtil;
import org.geogebra.desktop.export.ConstructionProtocolExportDialogD;
import org.geogebra.desktop.gui.GuiManagerD;
import org.geogebra.desktop.gui.TitlePanel;
import org.geogebra.desktop.gui.view.algebra.InputPanelD;
import org.geogebra.desktop.javax.swing.GImageIconD;
import org.geogebra.desktop.main.AppD;
import org.geogebra.desktop.main.LocalizationD;
import org.geogebra.desktop.util.GuiResourcesD;
import org.geogebra.editor.share.util.Unicode;

public class ConstructionProtocolViewD extends ConstructionProtocolView
		implements Printable, SettingListener<ConstructionProtocolSettings>, SetLabels {

	static Color COLOR_STEP_HIGHLIGHT = AppD.COLOR_SELECTION;
	private static final Color COLOR_DRAG_HIGHLIGHT = new Color(250, 250, 200);
	private static final Color COLOR_DROP_HIGHLIGHT = Color.lightGray;
	/** Event budget and group of the divided measurement of every row (GeoCeDG S6). */
	private static final long ROW_HEIGHT_SLICE_MILLIS = 50;
	private static final int ROW_HEIGHT_GROUP = 32;

	/**
	 * Presentation role of the protocol content surface. A product preset may define
	 * {@code GeoCeDG.presentation.panelBackground}; otherwise the inherited white surface
	 * is kept, so upstream Classic is unaffected.
	 *
	 * @return effective protocol content background
	 */
	public static Color panelBackground() {
		Color themed = UIManager.getColor("GeoCeDG.presentation.panelBackground");
		return themed == null ? Color.white : themed;
	}

	protected JTable table;
	// public JPanel cpPanel;

	private final TableColumn[] tableColumns;
	private final boolean sizeRowsToContent;
	private boolean rowHeightUpdatePending;
	/** Next row of a pending measurement of every row (GeoCeDG DXF-BATCH S6). */
	private int rowHeightUpdateNext;

	// private AbstractAction printPreviewAction, exportHtmlAction;

	// for drag & drop
	private boolean dragging = false;
	int dragIndex = -1; // dragged construction index
	private int dropIndex = -1;

	// public ConstructionProtocolNavigationD protNavBar; // navigation bar of
	// protocol window
	private final ConstructionProtocolViewD view = this;
	protected JScrollPane scrollPane;
	private ConstructionProtocolStyleBar helperBar;
	private AbstractAction exportHtmlAction;
	private AbstractAction printPreviewAction;
	private final LocalizationD loc;

	/**
	 * @param app application
	 */
	public ConstructionProtocolViewD(final AppD app) {
		super(app);
		this.loc = app.getLocalization();
		sizeRowsToContent = app.getConfig() instanceof AppConfigGeoCeDG;
		data = new ConstructionTableDataD(this);
		useColors = true;
		addIcons = false;

		table = new JTable() {
			@Override
			public void updateUI() {
				super.updateUI();
				// The look and feel may clear the per-row heights. During
				// JTable construction the protocol renderers are not installed.
				if (sizeRowsToContent && table == this) {
					updateRowHeights(0, getRowCount() - 1);
				}
			}
		};
		table.setAutoCreateColumnsFromModel(false);
		table.setModel(((ConstructionTableDataD) data).getImpl());
		table.setRowSelectionAllowed(true);
		table.setGridColor(Color.lightGray);
		table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

		// header
		JTableHeader header = table.getTableHeader();
		// header.setUpdateTableInRealTime(true);
		header.setReorderingAllowed(false);

		// init model
		ConstructionTableCellRenderer renderer;
		HeaderRenderer headerRend = new HeaderRenderer();
		tableColumns = new TableColumn[data.columns.length];

		for (int k = 0; k < data.columns.length; k++) {
			renderer = new ConstructionTableCellRenderer();
			renderer.setHorizontalAlignment(data.columns[k].getAlignment());
			tableColumns[k] = new TableColumn(k,
					data.columns[k].getPreferredWidth(), renderer, null);
			tableColumns[k].setMinWidth(data.columns[k].getMinWidth());
			tableColumns[k].setHeaderRenderer(headerRend);
			if (data.columns[k].getInitShow()) {
				table.addColumn(tableColumns[k]);
			}
			if ("Caption".equals(data.columns[k].getTitle())) {
				tableColumns[k]
						.setCellEditor(new ConstructionTableCellEditor());
			}
		}
		// first column "No." should have fixed width
		tableColumns[0].setMaxWidth(tableColumns[0].getMinWidth());

		table.getColumnModel().addColumnModelListener(
				((ConstructionTableDataD) data).new ColumnMovementListener());
		if (sizeRowsToContent) {
			table.addPropertyChangeListener("font", event ->
					updateRowHeights(0, table.getRowCount() - 1));
		}

		scrollPane = new JScrollPane(table);
		scrollPane.getViewport().setBackground(panelBackground());
		// cpPanel.add(scrollPane, BorderLayout.CENTER);

		// clicking
		ConstructionMouseListener ml = new ConstructionMouseListener();
		table.addMouseListener(ml);
		table.addMouseMotionListener(ml);
		header.addMouseListener(ml); // double clicking, right-click menu
		scrollPane.addMouseListener(ml); // right-click menu

		// keys
		ConstructionKeyListener keyListener = new ConstructionKeyListener();
		table.addKeyListener(keyListener);

		app.getGuiManager().registerConstructionProtocolView(this);

		// navigation bar
		// protNavBar = new ConstructionProtocolNavigationD(app);
		// protNavBar.register(this);
		// protNavBar.setPlayButtonVisible(false);
		// protNavBar.setConsProtButtonVisible(false);
		// this.cpPanel.add(protNavBar.getImpl(), BorderLayout.SOUTH);
		// org.geogebra.desktop.util.Util.addKeyListenerToAll(protNavBar.getImpl(),
		// keyListener);

		initGUI();
		initActions();

		ConstructionProtocolSettings cps = app.getSettings()
				.getConstructionProtocol();
		settingsChanged(cps);
		cps.addListener(this);

	}

	public App getApp() {
		return app;
	}

	public JScrollPane getCpPanel() {
		return scrollPane;
	}

	public AppD getApplication() {
		return (AppD) app;
	}

	/**
	 * Unregister navbar from step updates
	 * @param nb navigation bar
	 */
	public void unregisterNavigationBar(ConstructionProtocolNavigationD nb) {
		navigationBars.remove(nb);
		data.detachView(); // only done if there are no more navigation bars
	}

	protected void repaintScrollpane() {
		scrollPane.repaint();
	}

	private void updateRowHeights(int firstRow, int lastRow) {
		if (firstRow > lastRow || table.getFont() == null) {
			return;
		}
		// Keep the inherited two-line reading space, using the actual font
		// metrics. Expand only when a visible renderer needs more room.
		int minimum = 2 * table.getFontMetrics(table.getFont()).getHeight();
		for (int row = firstRow; row <= lastRow; row++) {
			int height = minimum;
			for (int column = 0; column < table.getColumnCount(); column++) {
				height = Math.max(height, getPreferredCellHeight(row, column));
			}
			height += table.getRowMargin();
			if (table.getRowHeight(row) != height) {
				table.setRowHeight(row, height);
			}
		}
	}

	private int getPreferredCellHeight(int row, int column) {
		Component cell = table.prepareRenderer(table.getCellRenderer(row, column), row, column);
		if (cell instanceof JLabel label
				&& label.getClientProperty(BasicHTML.propertyKey) instanceof View html) {
			Insets insets = label.getInsets();
			int width = table.getCellRect(row, column, false).width - insets.left - insets.right;
			html.setSize(Math.max(1, width), 0);
			return (int) Math.ceil(html.getPreferredSpan(View.Y_AXIS)) + insets.top + insets.bottom;
		}
		return cell.getPreferredSize().height;
	}

	private void scheduleRowHeightUpdate() {
		// A Swing layout pass can change several column widths in succession; a change while
		// the rows are being measured again restarts the measurement from the first row.
		if (sizeRowsToContent) {
			rowHeightUpdateNext = 0;
			if (!rowHeightUpdatePending) {
				rowHeightUpdatePending = true;
				SwingUtilities.invokeLater(this::continueRowHeightUpdate);
			}
		}
	}

	/**
	 * GeoCeDG DXF-BATCH S6: the measurement of every row after a column change is divided into
	 * events of about {@value #ROW_HEIGHT_SLICE_MILLIS} ms, so that a long protocol (for
	 * instance when the step numbers gain a digit and widen the first column) never blocks the
	 * event thread for long; the final heights are those of one complete measurement. Rows
	 * added meanwhile are measured when added; a removal meanwhile updates every row
	 * (inherited {@code remove}).
	 */
	private void continueRowHeightUpdate() {
		long end = System.nanoTime() + ROW_HEIGHT_SLICE_MILLIS * 1_000_000L;
		boolean again = false;
		try {
			int count = table.getRowCount();
			while (rowHeightUpdateNext < count) {
				int last = Math.min(count - 1, rowHeightUpdateNext + ROW_HEIGHT_GROUP - 1);
				updateRowHeights(rowHeightUpdateNext, last);
				rowHeightUpdateNext = last + 1;
				if (System.nanoTime() >= end) {
					break;
				}
			}
			again = rowHeightUpdateNext < table.getRowCount();
		} finally {
			// a failed measurement ends the chain, so that the next column change starts one
			if (again) {
				SwingUtilities.invokeLater(this::continueRowHeightUpdate);
			} else {
				rowHeightUpdatePending = false;
			}
		}
	}

	/**
	 * inits GUI with labels of current language
	 */
	public void initGUI() {
		scrollPane.setFont(((AppD) app).getConstructionProtocolFont());
		getStyleBar().setLabels();
		// set header values (language may have changed)
		for (int k = 0; k < tableColumns.length; k++) {
			tableColumns[k]
					.setHeaderValue(data.columns[k].getTranslatedTitle());
		}
		table.updateUI();
		table.setFont(((AppD) app).getConstructionProtocolFont());
		table.getTableHeader().setFont(((AppD) app).getConstructionProtocolFont());
		data.updateAll();
		getStyleBar().reinit();
	}

	/**
	 * @param flag whether to use colors
	 */
	public void setUseColors(boolean flag) {
		useColors = flag;
		data.updateAll();
	}

	/**
	 * Update the view.
	 */
	public void update() {
		data.updateAll();
	}

	public TableColumn[] getTableColumns() {
		return tableColumns;
	}

	public boolean getUseColors() {
		return useColors;
	}

	/**
	 * @param col column
	 * @return whether column is in the model
	 */
	public boolean isColumnInModel(TableColumn col) {
		boolean ret = false;
		TableColumnModel model = table.getColumnModel();
		int size = model.getColumnCount();
		for (int i = 0; i < size; ++i) {
			if (model.getColumn(i) == col) {
				ret = true;
				break;
			}
		}
		return ret;
	}

	/**
	 * shows this dialog centered on screen
	 */
	public void setVisible(boolean flag) {
		if (flag) {
			data.attachView();
		} else {
			data.detachView();
		}
		scrollPane.setVisible(flag);
	}

	@Override
	public void scrollToConstructionStep() {
		int rowCount = table.getRowCount();
		if (rowCount == 0) {
			return;
		}

		int step = kernel.getConstructionStep();
		int row = 0;
		for (int i = Math.max(step, 0); i < rowCount; i++) {
			if (data.getConstructionIndex(i) <= step) {
				row = i;
			} else {
				break;
			}
		}

		table.setRowSelectionInterval(row, row);
		table.repaint();
	}

	public JTable getTable() {
		return table;
	}

	public AbstractAction getExportHtmlAction() {
		return exportHtmlAction;
	}

	public AbstractAction getPrintPreviewAction() {
		return printPreviewAction;
	}

	/**
	 * @return The style bar for this view.
	 */
	public ConstructionProtocolStyleBar getStyleBar() {
		if (helperBar == null) {
			helperBar = newConstructionProtocolHelperBar();
		}

		return helperBar;
	}

	/**
	 * @return new Construction Protocol style bar
	 */
	protected ConstructionProtocolStyleBar newConstructionProtocolHelperBar() {
		return new ConstructionProtocolStyleBar(this, (AppD) app);
	}

	private void initActions() {

		exportHtmlAction = new AbstractAction(loc.getMenu("ExportAsWebpage")
				+ " (" + FileExtensions.HTML + ") ...") {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				app.setWaitCursor();

				Thread runner = new Thread(() -> {
					JDialog d = new ConstructionProtocolExportDialogD(view);
					d.setVisible(true);
				});
				runner.start();

				app.setDefaultCursor();
			}
		};

		printPreviewAction = new AbstractAction(
				loc.getMenu("Print") + Unicode.ELLIPSIS, ((AppD) app)
						.getScaledIcon(GuiResourcesD.DOCUMENT_PRINT_PREVIEW)) {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				app.setWaitCursor();

				Thread runner = new Thread() {
					@Override
					public void run() {

						try {
							Construction cons = app.getKernel()
									.getConstruction();
							getTable().print(JTable.PrintMode.FIT_WIDTH,
									new MessageFormat(tableHeader(cons)),
									new MessageFormat("{0}"), // page numbering
									/* showPrintDialog */true, /* attr */null,
									/* interactive */true /* , */
							/* service *//* null */);
							// service must be omitted for Java version 1.5.0
						} catch (HeadlessException | PrinterException ex) {
							Log.debug(ex);
						}

					}

					// This may be too long. FIXME
					private String tableHeader(Construction cons) {

						TitlePanel tp = new TitlePanel((AppD) app);
						String author = tp.loadAuthor();
						String title = cons.getTitle();
						String date = tp.configureDate(cons.getDate());

						if ("".equals(title)) {
							title = loc.getMenu("UntitledConstruction");
						}
						if ("".equals(author)) {
							return title + " (" + date + ")";
						}
						return author + ": " + title + " (" + date + ")";

					}
				};
				runner.start();

				app.setDefaultCursor();
			}
		};

	}

	class ConstructionKeyListener extends KeyAdapter {
		@Override
		public void keyPressed(KeyEvent event) {
			// SPECIAL KEYS
			int keyCode = event.getKeyCode();
			switch (keyCode) {
			default:
				// do nothing
				break;
			case KeyEvent.VK_DELETE:
				ConstructionElement ce = kernel
						.getConstructionElement(kernel.getConstructionStep());
				if (ce != null) {
					ce.remove();
					app.storeUndoInfo();
				}
				break;

			case KeyEvent.VK_UP:
			case KeyEvent.VK_RIGHT:
				previousStep();
				scrollToConstructionStep();
				break;

			case KeyEvent.VK_DOWN:
			case KeyEvent.VK_LEFT:
				nextStep();
				scrollToConstructionStep();
				break;

			case KeyEvent.VK_HOME:
			case KeyEvent.VK_PAGE_UP:
				setConstructionStep(-1);
				scrollToConstructionStep();
				break;

			case KeyEvent.VK_END:
			case KeyEvent.VK_PAGE_DOWN:
				setConstructionStep(kernel.getLastConstructionStep());
				scrollToConstructionStep();
				break;
			}
		}
	}

	class ConstructionMouseListener
			implements MouseListener, MouseMotionListener {

		// smallest and largest possible construction index for dragging
		private int minIndex;
		private int maxIndex;

		@Override
		public void mouseClicked(MouseEvent e) {
			Object ob = e.getSource();
			if (ob == table) {
				Point origin = e.getPoint();
				GPoint mouseCoords = new GPoint(e.getPoint().x, e.getPoint().y);
				int row = table.rowAtPoint(origin);
				if (row < 0) {
					return;
				}

				// right click
				if (MouseEventUtil.isRightClick(e)) {
					GeoElement geo = ((ConstructionTableDataD) data)
							.getGeoElement(row);
					ArrayList<GeoElement> temp = new ArrayList<>();
					temp.add(geo);
					((GuiManagerD) app.getGuiManager()).showPopupMenu(temp,
							table, mouseCoords);
				} else { // left click

					if (e.getClickCount() == 1) {

						// click on breakpoint column?
						int column = table.columnAtPoint(origin);
						String colName = table.getColumnName(column);

						// if ("Breakpoint".equals(colName)) {
						if ("H".equals(colName)) {
							RowData rd = data.getRow(row);
							GeoElement geo = rd.getGeo();
							boolean newVal = !geo.isConsProtocolBreakpoint();
							geo.setConsProtocolBreakpoint(newVal);

							// update only current row
							rd.updateAll();

							if (kernel.getConstruction().showOnlyBreakpoints()
									&& !newVal) {
								data.remove(geo);
							}

							/*
							 * // update geo and all siblings GeoElement []
							 * siblings = geo.getSiblings(); if (siblings !=
							 * null) { data.updateAll(); } else { // update only
							 * current row rd.updateAll(); }
							 * 
							 * // no longer a breakpoint: hide it if
							 * (kernel.showOnlyBreakpoints() && !newVal) { if
							 * (siblings == null) data.remove(geo); else { for
							 * (int i=0; i < siblings.length; i++) {
							 * data.remove(siblings[i]); } } }
							 */
						}
					}

					// double click
					if (e.getClickCount() == 2) {
						data.setConstructionStepForRow(row);
						table.repaint();
					}
				}
			} else if (ob == table.getTableHeader()
					&& (e.getClickCount() == 2)) {
				setConstructionStep(-1);
				table.repaint();
			} else {
				if ((e.getClickCount() == 1) && (MouseEventUtil.isRightClick(e))
						&& ((ob == table.getTableHeader()) || (ob == scrollPane))) {
					ConstructionProtocolContextMenu contextMenu =
							new ConstructionProtocolContextMenu(
									(AppD) app);
					contextMenu.show(view.scrollPane, e.getPoint().x,
							e.getPoint().y);

				}
			}
		}

		@Override
		public void mousePressed(MouseEvent e) {
			if (e.getSource() != table) {
				return;
			}
			int row = table.rowAtPoint(e.getPoint());
			if (row >= 0) { // init drag
				GeoElement geo = ((ConstructionTableDataD) data)
						.getGeoElement(row);
				dragIndex = geo.getConstructionIndex();
				minIndex = geo.getMinConstructionIndex();
				maxIndex = geo.getMaxConstructionIndex();
			}
		}

		@Override
		public void mouseReleased(MouseEvent e) {
			if (e.getSource() != table) {
				return;
			}
			if (!dragging) {
				table.repaint();
				return;
			}
			// drop
			int row = table.rowAtPoint(e.getPoint());
			if (row >= 0) {
				dropIndex = data.getConstructionIndex(row);
				boolean kernelChanged = ((ConstructionTableDataD) data)
						.moveInConstructionList(dragIndex, dropIndex);
				if (kernelChanged) {
					app.storeUndoInfo();
				}
			}
			// reinit vars
			dragging = false;
			dragIndex = -1;
			dropIndex = -1;
			table.setCursor(Cursor.getDefaultCursor());
			table.repaint();
		}

		@Override
		public void mouseDragged(MouseEvent e) {
			if (e.getSource() != table || dragIndex == -1) {
				return;
			}

			int row = table.rowAtPoint(e.getPoint());
			int index = (row < 0) ? -1 : data.getConstructionIndex(row);
			// drop possible
			if (minIndex <= index && index <= maxIndex) {
				table.setCursor(DragSource.DefaultMoveDrop);
			}
			// drop impossible
			else {
				table.setCursor(DragSource.DefaultMoveNoDrop);
			}

			if (index != dropIndex) {
				dragging = true;
				dropIndex = index;
				table.repaint();
			}
		}

		@Override
		public void mouseMoved(MouseEvent e) {
			// do nothing
		}

		@Override
		public void mouseEntered(MouseEvent e) {
			// do nothing
		}

		@Override
		public void mouseExited(MouseEvent arg0) {
			// do nothing
		}
	}

	public class ColumnKeeper implements ActionListener {
		protected TableColumn column;
		protected ColumnData colData;

		private final boolean isBreakPointColumn;

		/**
		 * @param column column
		 * @param colData data
		 */
		public ColumnKeeper(TableColumn column, ColumnData colData) {
			this.column = column;
			this.colData = colData;

			isBreakPointColumn = colData.getTitle().equals("Breakpoint");
		}

		@Override
		public void actionPerformed(ActionEvent e) {
			// JCheckBoxMenuItem item = (JCheckBoxMenuItem) e.getSource();
			TableColumnModel model = table.getColumnModel();

			if (!colData.isVisible()) {
				colData.setVisible(true);
				model.addColumn(column);
				// column is added at right end of model
				// move column to its default place
				int lastPos = model.getColumnCount() - 1;
				int pos = data.getColumnNumber(colData);
				if (pos >= 0 && pos < lastPos) {
					model.moveColumn(lastPos, pos);
				}
				scrollPane.setSize(
						scrollPane.getWidth() + column.getPreferredWidth(),
						scrollPane.getHeight());

				// show breakPointColumn => show all lines
				if (isBreakPointColumn) {
					kernel.getConstruction().setShowOnlyBreakpoints(false);
					// cbShowOnlyBreakpoints.setSelected(false);
				}
			} else {
				colData.setVisible(false);
				model.removeColumn(column);
			}
			table.tableChanged(new TableModelEvent(
					((ConstructionTableDataD) data).getImpl()));

			// reinit view to update possible breakpoint changes
			data.initView();
			SwingUtilities.updateComponentTreeUI(view.scrollPane);
			// make sure row heights fit icons
			data.updateAll();
		}
	}

	class ConstructionTableCellEditor extends AbstractCellEditor
			implements TableCellEditor {

		private static final long serialVersionUID = 1L;

		InputPanelD inputPanel;
		GeoElement geo;

		@Override
		public boolean stopCellEditing() {
			super.stopCellEditing();
			// data.updateAll();
			return true;
		}

		@Override
		public Object getCellEditorValue() {
			return inputPanel.getText();
		}

		@Override
		public Component getTableCellEditorComponent(JTable table1,
				Object value, boolean isSelected, int rowIndex,
				int columnIndex) {

			geo = ((ConstructionTableDataD) data).getGeoElement(rowIndex);
			String val = geo
					.getCaptionDescription(StringTemplate.defaultTemplate);
			inputPanel = new InputPanelD("", (AppD) app, 20, false);
			inputPanel.setText(val);
			inputPanel.setEnabled(true);
			inputPanel.setVisible(true);
			return inputPanel;
		}

	}

	class ConstructionTableCellRenderer extends DefaultTableCellRenderer {

		/**
		 * 
		 */
		private static final long serialVersionUID = -9165858653728142643L;

		private JCheckBox cbTemp = new JCheckBox();

		public ConstructionTableCellRenderer() {
			setOpaque(true);
			setVerticalAlignment(TOP);
		}

		@Override
		public Component getTableCellRendererComponent(JTable table1,
				Object value, boolean isSelected, boolean hasFocus, int row,
				int column) {

			// Boolean value: show as checkbox
			boolean isBoolean = value instanceof Boolean;

			boolean isImage = value instanceof Icon;

			Component comp;

			if (isBoolean) {
				comp = cbTemp;
			} else {
				comp = this;
			}

			int step = kernel.getConstructionStep();
			RowData rd = data.getRow(row);
			int index = rd.getGeo().getConstructionIndex();
			if (useColors) {
				comp.setForeground(
						GColorD.getAwtColor(rd.getGeo().getAlgebraColor()));
			} else {
				comp.setForeground(Color.black);
			}

			if (index == step) { // current construction step background color
				comp.setBackground(COLOR_STEP_HIGHLIGHT);
			} else if (index < step) {
				comp.setBackground(panelBackground());
			} else {
				comp.setForeground(Color.gray);
				comp.setBackground(panelBackground());
			}

			// set background color
			if (dragging) {
				if (index == dragIndex) { // drag & drop background color
					comp.setBackground(COLOR_DRAG_HIGHLIGHT);
				} else if (index == dropIndex) { // drag & drop background color
					comp.setBackground(COLOR_DROP_HIGHLIGHT);
				}
			}

			comp.setFont(table1.getFont());

			if (isBoolean) {
				cbTemp.setSelected((Boolean) value);
				cbTemp.setEnabled(true);
				return cbTemp;
			}
			if (isImage) {
				setIcon((Icon) value);
				return this;
			}
			if (sizeRowsToContent) {
				setIcon(null);
			}
			setText(value == null ? "" : value.toString());
			return this;

		}
	}

	class HeaderRenderer extends JLabel implements TableCellRenderer {
		/**
		 * 
		 */
		private static final long serialVersionUID = 8149210120003929698L;

		public HeaderRenderer() {
			setOpaque(true);
			// setForeground(UIManager.getColor("TableHeader.foreground"));
			// setBackground(UIManager.getColor("TableHeader.background"));
			// setBorder(UIManager.getBorder("TableHeader.cellBorder"));
			// better for Macs?
			setForeground(Color.black);
			setBackground(GColorD.getAwtColor(
					GeoGebraColorConstants.TABLE_BACKGROUND_COLOR_HEADER));
			// setBorder(BorderFactory.createBevelBorder(0));
			setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, GColorD
					.getAwtColor(GeoGebraColorConstants.TABLE_GRID_COLOR)));

		}

		@Override
		public Component getTableCellRendererComponent(JTable table,
				Object value, boolean isSelected, boolean hasFocus, int row,
				int column) {
			setFont(table.getFont());
			setText((value == null) ? "" : " " + value.toString());

			if ((row == -1) && (column == 0)) { // No. column header
				int width_header = getPreferredSize().width + 2;
				int width_numbers = 25;

				if (data.getRowCount() > 0) {
					TableCellRenderer r = table
							.getCellRenderer(data.getRowCount() - 1, 0);
					Component c = r.getTableCellRendererComponent(table,
							((ConstructionTableDataD) data)
									.getValueAt(data.getRowCount() - 1, 0),
							false, false, data.getRowCount() - 1, 0);
					// width = Math.max(width, c.getPreferredSize().width +2);
					width_numbers = Math.max(width_numbers,
							c.getPreferredSize().width + 2);
				}

				// tableColumns[0].setMaxWidth(width);
				tableColumns[0].setMinWidth(width_numbers);
				tableColumns[0]
						.setMaxWidth(Math.max(width_numbers, width_header));
				// tableColumns[0].setPreferredWidth(width);
			}

			return this;
		}
	}

	public class ConstructionTableDataD extends ConstructionTableData {

		protected ConstructionProtocolTableModel ctDataImpl;
		protected ConstructionTableData ctData = this;

		/**
		 * @param gui UI
		 */
		public ConstructionTableDataD(SetLabels gui) {
			super(gui);
			ctDataImpl = new ConstructionProtocolTableModel();
			// rowList = new ArrayList<RowData>();
			// geoMap = new HashMap<GeoElement, RowData>();
		}

		public AbstractTableModel getImpl() {
			return ctDataImpl;
		}

		boolean moveInConstructionList(int fromIndex, int toIndex) {
			// kernel.detach(this);
			boolean changed = kernel.moveInConstructionList(fromIndex, toIndex);
			// kernel.attach(this);

			// reorder rows in this view
			ConstructionElement ce = kernel.getConstructionElement(toIndex);
			GeoElementND[] geos = ce.getGeoElements();
			for (int i = 0; i < geos.length; ++i) {
				remove(geos[i].toGeoElement());
				add(geos[i].toGeoElement());
			}
			return changed;
		}

		protected GeoElement getGeoElement(int row) {
			return rowList.get(row).getGeo();
		}

		@Override
		public void repaintView() {
			repaintScrollpane();
		}

		/**
		 * @param nRow row
		 * @param nCol column
		 * @return value
		 */
		public Object getValueAt(int nRow, int nCol) {
			if (nRow < 0 || nRow >= getRowCount()) {
				return "";
			}
			switch (nCol) {
			case 0:
				return rowList.get(nRow).getIndex() + "";
			case 1:
				return rowList.get(nRow).getName();
			case 2:
				GImageIconD toolbarIcon = (GImageIconD) rowList.get(nRow)
						.getToolbarIcon();
				return (toolbarIcon == null) ? null : toolbarIcon.getImpl();
			case 3:
				return rowList.get(nRow).getDescription();
			case 4:
				return rowList.get(nRow).getDefinition();
			case 5:
				return rowList.get(nRow).getAlgebra();
			case 7:
				return rowList.get(nRow).getCPVisible();
			case 6:
				return rowList.get(nRow).getCaption();
			}
			return "";
		}

		@Override
		public void updateAll() {
			if (isNotifyUpdateCalled()) {
				return;
			}
			int size = rowList.size();

			int legacyIconHeight = !sizeRowsToContent && isColumnInModel(tableColumns[1]) ? 33 : 0;
			for (int i = 0; i < size; ++i) {
				RowData row = rowList.get(i);
				row.updateAll();
				if (!sizeRowsToContent) {
					table.setRowHeight(i, legacyRowHeight(row, legacyIconHeight));
				}
			}
			fireTableRowsUpdated(0, size - 1);
		}

		/**
		 * GeoCeDG (DXF-BATCH, decision S6): adds the rows of construction elements this view
		 * was not notified about and updates only the rows it adds, so that a large addition
		 * can be divided into bounded calls (the inherited {@link #endBatchUpdate()} updates
		 * every row). Rows are placed as by {@link #add(GeoElement)}, before the first row whose
		 * construction index is greater; the elements are sorted by construction index, so one
		 * forward pass over the rows finds every place, whether the rows are ordered or not
		 * (CAS twin rows are placed by an adjusted index). Each run of added rows is inserted
		 * and announced to the table at once; row and step numbers are then renumbered from the
		 * first added row, and the added rows are updated and sized as {@link #updateAll()}
		 * does, together with the row after each run, whose toolbar icon depends on its
		 * predecessor. No other row is recomputed. Elements already shown, without label, no
		 * longer in the construction or hidden by the breakpoint filter are skipped; an element
		 * that is a CAS cell or tied to one makes the call one inherited batched addition. A
		 * detached view, or one being rebuilt, is left unchanged: attaching or rebuilding gives
		 * it every row. The inherited batch state is not used: kernel batches are synchronous,
		 * so none is open while this is called from its own event.
		 *
		 * @param geos elements, in construction order
		 * @return number of rows added
		 */
		public int addRows(List<GeoElement> geos) {
			if (!isViewAttached || isNotifyUpdateCalled()) {
				return 0;
			}
			boolean onlyBreakpoints = kernel.getConstruction().showOnlyBreakpoints();
			IdentityHashMap<GeoElement, Boolean> seen = new IdentityHashMap<>();
			List<RowData> rows = new ArrayList<>();
			for (GeoElement geo : geos) {
				if (geo.isGeoCasCell() || geo.getCorrespondingCasCell() != null
						|| geo.getParentAlgorithm() instanceof AlgoDependentCasCell) {
					return addThroughBatch(geos);
				}
				if (geo.isLabelSet() && geo.getConstructionIndex() >= 0
						&& !geoMap.containsKey(geo) && seen.put(geo, Boolean.TRUE) == null
						&& !(onlyBreakpoints && !geo.isConsProtocolBreakpoint())) {
					// content before any change of the table
					rows.add(new RowData(geo, !app.isHTML5Applet()));
				}
			}
			if (rows.isEmpty()) {
				return 0;
			}
			// stable: equal construction indices keep the order of the elements
			rows.sort(Comparator.comparingInt(row -> row.getGeo().getConstructionIndex()));
			// the linear scan of add for each element, in one pass: rows before the place of an
			// element have an index not greater than it, hence than the next elements
			int count = rows.size();
			int[] positions = new int[count];
			int pos = 0;
			int existing = rowList.size();
			for (int k = 0; k < count; k++) {
				int index = rows.get(k).getGeo().getConstructionIndex();
				while (pos < existing
						&& index >= rowList.get(pos).getGeo().getConstructionIndex()) {
					pos++;
				}
				positions[k] = pos;
			}
			// each run, in ascending order, at its position plus the rows added before it
			int start = 0;
			while (start < count) {
				int stop = runEnd(positions, start);
				int from = positions[start] + start;
				List<RowData> run = rows.subList(start, stop);
				rowList.addAll(from, run);
				for (RowData row : run) {
					geoMap.put(row.getGeo(), row);
				}
				fireTableRowsInserted(from, from + run.size() - 1);
				start = stop;
			}
			int size = rowList.size();
			for (int i = positions[0]; i < size; i++) {
				rowList.get(i).setRowNumber(i);
			}
			numberStepsFrom(positions[0]);
			int legacyIconHeight = !sizeRowsToContent && isColumnInModel(tableColumns[1]) ? 33 : 0;
			start = 0;
			while (start < count) {
				int stop = runEnd(positions, start);
				int from = positions[start] + start;
				int last = Math.min(positions[start] + stop, size - 1);
				for (int i = from; i <= last; i++) {
					RowData row = rowList.get(i);
					row.updateAll();
					if (!sizeRowsToContent) {
						table.setRowHeight(i, legacyRowHeight(row, legacyIconHeight));
					}
				}
				fireTableRowsUpdated(from, last);
				start = stop;
			}
			updateNavBarsAndRepaint();
			return count;
		}

		private int addThroughBatch(List<GeoElement> geos) {
			int before = rowList.size();
			startBatchUpdate();
			try {
				for (GeoElement geo : geos) {
					add(geo);
				}
			} finally {
				endBatchUpdate();
			}
			return rowList.size() - before;
		}

		private int runEnd(int[] positions, int start) {
			int stop = start + 1;
			while (stop < positions.length && positions[stop] == positions[start]) {
				stop++;
			}
			return stop;
		}

		/** Step numbers from {@code first}, continuing those of the rows before it. */
		private void numberStepsFrom(int first) {
			int lastIndex = -1;
			int step = 0;
			if (first > 0) {
				RowData previous = rowList.get(first - 1);
				lastIndex = previous.getGeo().getConstructionIndex();
				step = previous.getIndex();
			}
			int size = rowList.size();
			for (int i = first; i < size; i++) {
				RowData row = rowList.get(i);
				int index = row.getGeo().getConstructionIndex();
				if (index != lastIndex) {
					lastIndex = index;
					step++;
				}
				row.setIndex(step);
			}
		}

		private int legacyRowHeight(RowData row, int legacyIconHeight) {
			int legacyTextHeight = table.getFont().getSize() * 2
					+ (row.getIncludesIndex() ? 16 : 12);
			return Math.max(legacyTextHeight, legacyIconHeight);
		}

		@Override
		protected void fireTableRowsUpdated(int rowNumber, int rowNumber2) {
			if (!sizeRowsToContent) {
				ctDataImpl.fireTableRowsUpdated(rowNumber, rowNumber2);
				return;
			}
			// A new row can be updated before endBatchUpdate assigns its number.
			// Swing treats -1 as a structure change, not as a pending row.
			int firstRow = Math.max(0, rowNumber);
			int lastRow = Math.min(rowNumber2, getRowCount() - 1);
			if (firstRow <= lastRow) {
				ctDataImpl.fireTableRowsUpdated(firstRow, lastRow);
				updateRowHeights(firstRow, lastRow);
			}
		}

		@Override
		final public void updateVisualStyle(GeoElement geo, GProperty prop) {
			update(geo);
		}

		@Override
		final public void updateAuxiliaryObject(GeoElement geo) {
			// update(geo);
		}

		private class ColumnMovementListener
				implements TableColumnModelListener {

			@Override
			public void columnAdded(TableColumnModelEvent e) {
				columnsCount++;
				scheduleRowHeightUpdate();
			}

			@Override
			public void columnRemoved(TableColumnModelEvent e) {
				columnsCount--;
				scheduleRowHeightUpdate();
			}

			@Override
			public void columnMarginChanged(ChangeEvent e) {
				scheduleRowHeightUpdate();
			}

			@Override
			public void columnMoved(TableColumnModelEvent e) {
				// only handle removed / added
			}

			@Override
			public void columnSelectionChanged(ListSelectionEvent e) {
				// only handle removed / added
			}
		}

		@Override
		public void reset() {
			table.repaint();
		}

		/**
		 * @param value new value
		 * @param row row
		 * @param col column
		 */
		public void setValueAt(Object value, int row, int col) {
			if ((this.columns[col].getTitle()).equals("Caption")) {
				data.getRow(row).getGeo().setCaption(value.toString());
				data.getRow(row).getGeo().update();
				// updateAll();
				kernel.notifyRepaint();
			}
		}

		@Override
		public int getViewID() {
			return App.VIEW_CONSTRUCTION_PROTOCOL;
		}

		@Override
		public boolean hasFocus() {
			return false;
		}

		public class ConstructionProtocolTableModel extends AbstractTableModel {

			@Override
			public int getRowCount() {
				return ctData.getRowCount();
			}

			@Override
			public Object getValueAt(int nRow, int nCol) {
				return ((ConstructionTableDataD) ctData).getValueAt(nRow, nCol);
			}

			@Override
			public int getColumnCount() {
				return ctData.getColumnCount();
			}

			@Override
			public boolean isCellEditable(int nRow, int nCol) {
				return ctData.isCellEditable(nCol);
			}

			@Override
			public void setValueAt(Object value, int row, int col) {
				((ConstructionTableDataD) ctData).setValueAt(value, row, col);
			}

		}

		@Override
		public void fireTableRowsDeleted(int firstRow, int lastRow) {
			ctDataImpl.fireTableRowsDeleted(firstRow, lastRow);
		}

		@Override
		public void fireTableRowsInserted(int firstRow, int lastRow) {
			ctDataImpl.fireTableRowsInserted(firstRow, lastRow);
		}

	}

	/************
	 * PRINTING *
	 ************/

	@Override
	public int print(Graphics graphics, PageFormat pageFormat, int pageIndex0)
			throws PrinterException {

		int pageIndex = ((AppD) kernel.getApplication()).getPrintPreview()
				.adjustIndex(pageIndex0);

		if (!isViewAttached) {
			data.clearView();
			data.notifyAddAll(kernel.getConstruction().getStep());

			JFrame tempFrame = new JFrame();
			tempFrame.add(this.scrollPane);
			tempFrame.pack();
		}
		int r = table.getPrintable(PrintMode.FIT_WIDTH, null, null)
				.print(graphics, pageFormat, pageIndex);

		return r;
	}

	/* -- HTML EXPORT -- */

	/**
	 * @param app
	 *            app
	 * @param sb
	 *            sb
	 * @return .ggb file encoded as base64 string
	 */
	public static boolean appendBase64(AppD app, StringBuilder sb) {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		try {
			app.getXMLio().writeGeoGebraFile(baos, false);
			sb.append(Base64.encodeToString(baos.toByteArray(), false));
		} catch (IOException e) {
			Log.debug(e);
			return false;
		}
		return true;
	}

	/*
	 * public void add(GeoElement geo) { // TODO Auto-generated method stub }
	 * 
	 * public void remove(GeoElement geo) { // TODO Auto-generated method stub }
	 * 
	 * public void rename(GeoElement geo) { // TODO Auto-generated method stub }
	 * 
	 * public void update(GeoElement geo) { // TODO Auto-generated method stub
	 * data.update(geo); }
	 * 
	 * public void updateAuxiliaryObject(GeoElement geo) { // TODO
	 * Auto-generated method stub }
	 * 
	 * public void repaintView() { // TODO Auto-generated method stub
	 * data.repaintView(); }
	 * 
	 * public void reset() { // TODO Auto-generated method stub }
	 * 
	 * public void clearView() { // TODO Auto-generated method stub }
	 * 
	 * public void setMode(int mode) { // TODO Auto-generated method stub }
	 * 
	 * public void attachView() { kernel.notifyAddAll(this);
	 * kernel.attach(this); }
	 */

	@Override
	public void settingsChanged(ConstructionProtocolSettings settings) {
		boolean[] gcv = settings.getColsVisibility();
		if (gcv != null) {
			if (gcv.length > 0) {
				setColsVisibility(gcv);
			}
		}

		update();
		getData().initView();
		repaintScrollpane();
	}

	private void setColsVisibility(boolean[] colsVisibility) {
		TableColumnModel model = table.getColumnModel();

		int k = Math.min(colsVisibility.length, data.columns.length);

		for (int i = 0; i < k; i++) {
			TableColumn column = getTableColumns()[i];
			model.removeColumn(column);
			if (colsVisibility[i]) {
				model.addColumn(column);
			}
			// else {
			// model.removeColumn(column);
			// }

			data.columns[i].setVisible(colsVisibility[i]);
		}
	}

	@Override
	public void setLabels() {
		this.initGUI();
	}

	/**
	 * @return columns
	 */
	public ArrayList<Columns> getColumns() {
		int n = table.getColumnModel().getColumnCount();
		ArrayList<Columns> columns = new ArrayList<>();

		for (int i = 0; i < n; i++) {
			TableColumn col = table.getColumnModel().getColumn(i);
			columns.add(Columns.lookUp(col.getHeaderValue() + "", loc));
		}

		return columns;

	}

}
