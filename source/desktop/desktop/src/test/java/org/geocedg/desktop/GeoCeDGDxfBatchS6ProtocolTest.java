/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.P6;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.swing.JTable;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;

import org.geocedg.common.importer.dxf.batch.DxfBatchCause;
import org.geogebra.common.gui.view.consprotocol.ConstructionProtocolView;
import org.geogebra.common.kernel.Kernel;
import org.geogebra.common.kernel.geos.GeoCasCell;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.desktop.gui.view.consprotocol.ConstructionProtocolViewD;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Decision S6 of the author (2026-11-30) at level D: the refresh of the Construction Protocol
 * after the linearization point of a DXF batch is incremental and divided. The rows added by
 * {@code ConstructionTableDataD.addRows} equal those of the inherited complete update
 * (numbering, order, content, toolbar icons, heights, selection and navigation), only the
 * added rows and the row after them are updated, and the divided refresh of a real batch
 * keeps the Protocol coherent between slices.
 */
@ExtendWith(G9U1TestApp.Lifecycle.class)
class GeoCeDGDxfBatchS6ProtocolTest {
	private static final int TOOLBAR_ICON = 2;
	// subscripted names never collide with the automatic labels of the intersections, whose
	// two points share one construction step
	private static final String[] PRIOR = {"A_1=(1,2)", "B_1=(3,4)", "s=Segment(A_1,B_1)",
			"c=Circle(A_1,2)", "l=Line(A_1,(0,5))", "Intersect(c,l)", "Q_9=(5,1)"};
	private static final String[] BATCH = {"D_3=(2,2)", "E_2=(4,4)", "t=Segment(D_3,E_2)",
			"d=Circle(D_3,1)", "m=Line(D_3,E_2)", "Intersect(d,m)", "F_4=Midpoint(t)",
			"u=Segment(F_4,Q_9)", "G_5=(7,7)"};
	/** A batch inserted after an earlier step references nothing after that step. */
	private static final String[] MIDDLE = {"D_3=(2,2)", "E_2=(4,4)", "t=Segment(D_3,E_2)",
			"d=Circle(D_3,1)", "m=Line(D_3,E_2)", "Intersect(d,m)", "F_4=Midpoint(t)",
			"u=Segment(F_4,A_1)", "G_5=(7,7)"};

	/** An attached protocol with the toolbar-icon column shown (icons affect heights). */
	private static ConstructionProtocolViewD protocol(AppGeoCeDG app) {
		ConstructionProtocolViewD protocol =
				(ConstructionProtocolViewD) app.getGuiManager().getConstructionProtocolView();
		protocol.getData().attachView();
		if (protocol.getTable().convertColumnIndexToView(TOOLBAR_ICON) < 0) {
			protocol.new ColumnKeeper(protocol.getTableColumns()[TOOLBAR_ICON],
					protocol.getData().columns[TOOLBAR_ICON]).actionPerformed(null);
		}
		return protocol;
	}

	private static AppGeoCeDG document(String... commands) {
		AppGeoCeDG app = G9U1TestApp.create();
		for (String command : commands) {
			G9U1TestApp.eval(app, command);
		}
		return app;
	}

	/**
	 * Creates objects the Protocol is not notified about, as in the batch transaction.
	 *
	 * @return the created objects in construction order
	 */
	private static List<GeoElement> createUnnotified(AppGeoCeDG app, String... commands) {
		Kernel kernel = app.getKernel();
		Set<GeoElement> before = new HashSet<>(
				kernel.getConstruction().getGeoSetConstructionOrder());
		boolean prior = kernel.isNotifyConstructionProtocolViewAboutAddRemoveActive();
		kernel.setNotifyConstructionProtocolViewAboutAddRemoveActive(false);
		try {
			for (String command : commands) {
				G9U1TestApp.eval(app, command);
			}
		} finally {
			kernel.setNotifyConstructionProtocolViewAboutAddRemoveActive(prior);
		}
		List<GeoElement> created = new ArrayList<>();
		for (GeoElement geo : kernel.getConstruction().getGeoSetConstructionOrder()) {
			if (!before.contains(geo)) {
				created.add(geo);
			}
		}
		return created;
	}

	/** The inherited complete update: one batched addition and the update of every row. */
	private static void inherited(ConstructionProtocolViewD protocol, List<GeoElement> geos) {
		ConstructionProtocolView.ConstructionTableData data = protocol.getData();
		data.startBatchUpdate();
		for (GeoElement geo : geos) {
			data.add(geo);
		}
		data.endBatchUpdate();
	}

	static ConstructionProtocolViewD.ConstructionTableDataD data(
			ConstructionProtocolViewD protocol) {
		return (ConstructionProtocolViewD.ConstructionTableDataD) protocol.getData();
	}

	private static void incremental(ConstructionProtocolViewD protocol, List<GeoElement> geos,
			int group) {
		for (int from = 0; from < geos.size(); from += group) {
			data(protocol).addRows(geos.subList(from, Math.min(geos.size(), from + group)));
		}
	}

	/**
	 * Everything the Protocol presents: rows, numbering, content, icons, heights, steps. The
	 * extent is the table's own sum of row heights: a row the table was not told about has no
	 * height there.
	 */
	static List<String> snapshot(ConstructionProtocolViewD protocol) {
		JTable table = protocol.getTable();
		ConstructionProtocolView.ConstructionTableData data = protocol.getData();
		List<String> out = new ArrayList<>();
		out.add("rows " + data.getRowCount() + " extent " + table.getPreferredSize().height);
		for (int i = 0; i < data.getRowCount(); i++) {
			ConstructionProtocolView.RowData row = data.getRow(i);
			out.add(i + "|" + row.getGeo().getLabelSimple() + "|" + row.getRowNumber() + "|"
					+ row.getIndex() + "|" + row.getName() + "|" + row.getAlgebra() + "|"
					+ row.getDescription() + "|" + row.getDefinition() + "|" + row.getCaption()
					+ "|" + row.getIncludesIndex() + "|" + row.getCPVisible() + "|icon "
					+ (row.getToolbarIcon() != null) + "|height " + table.getRowHeight(i));
		}
		out.add("selection " + Arrays.toString(table.getSelectedRows()) + " lead "
				+ table.getSelectionModel().getLeadSelectionIndex() + " anchor "
				+ table.getSelectionModel().getAnchorSelectionIndex());
		out.add("steps " + protocol.getCurrentStepNumber() + "/" + protocol.getLastStepNumber());
		return out;
	}

	/**
	 * The rows as a rebuild from the construction and a complete update show them; the
	 * selection is left out, because the inherited rebuild reinserts every row into the table.
	 */
	private static List<String> rebuilt(ConstructionProtocolViewD protocol) {
		protocol.getData().initView();
		protocol.getData().updateAll();
		return withoutSelection(snapshot(protocol));
	}

	private static List<String> withoutSelection(List<String> snapshot) {
		List<String> out = new ArrayList<>(snapshot);
		out.removeIf(line -> line.startsWith("selection "));
		return out;
	}

	private static List<String> recorded(ConstructionProtocolViewD protocol,
			List<String> events) {
		TableModelListener listener = event -> events.add(event.getType() + ":"
				+ event.getFirstRow() + "-" + event.getLastRow());
		protocol.getTable().getModel().addTableModelListener(listener);
		return events;
	}

	/**
	 * Conditions 5 and 7: appended rows, in groups of 1, 4 and all, equal the inherited
	 * complete update of the same document, and neither a complete update nor a rebuild
	 * changes anything afterwards.
	 */
	@Test
	void appendedRowsEqualTheInheritedCompleteUpdate() throws Exception {
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			AppGeoCeDG reference = document(PRIOR);
			ConstructionProtocolViewD expected = protocol(reference);
			inherited(expected, createUnnotified(reference, BATCH));
			List<String> wanted = snapshot(expected);
			for (int group : new int[] {1, 4, Integer.MAX_VALUE}) {
				AppGeoCeDG app = document(PRIOR);
				ConstructionProtocolViewD protocol = protocol(app);
				List<GeoElement> batch = createUnnotified(app, BATCH);
				incremental(protocol, batch, Math.min(group, batch.size()));
				assertEquals(wanted, snapshot(protocol), "groups of " + group);
				protocol.getData().updateAll();
				assertEquals(wanted, snapshot(protocol), "a complete update changes nothing");
				assertEquals(withoutSelection(wanted), rebuilt(protocol),
						"a rebuild changes nothing");
			}
			return null;
		});
	}

	/**
	 * Condition 5 with the construction step in the middle: the batch is inserted after the
	 * step, the following rows are renumbered and the row after the inserted run gets its
	 * toolbar icon again; the selection and the navigation equal the inherited update.
	 */
	@Test
	void aMiddleInsertionEqualsTheInheritedCompleteUpdate() throws Exception {
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			AppGeoCeDG reference = document(PRIOR);
			ConstructionProtocolViewD expected = protocol(reference);
			expected.setConstructionStep(3);
			expected.getTable().setRowSelectionInterval(5, 5);
			inherited(expected, createUnnotified(reference, MIDDLE));
			List<String> wanted = snapshot(expected);
			AppGeoCeDG app = document(PRIOR);
			ConstructionProtocolViewD protocol = protocol(app);
			protocol.setConstructionStep(3);
			protocol.getTable().setRowSelectionInterval(5, 5);
			List<GeoElement> batch = createUnnotified(app, MIDDLE);
			int firstNew = batch.get(0).getConstructionIndex();
			assertTrue(firstNew < app.getKernel().getLastConstructionStep(),
					"the batch is inserted before existing objects");
			List<String> events = recorded(protocol, new CopyOnWriteArrayList<>());
			incremental(protocol, batch, 4);
			assertEquals(wanted, snapshot(protocol));
			assertEquals(withoutSelection(wanted), rebuilt(protocol), "a rebuild changes nothing");
			assertTrue(!events.isEmpty());
			return null;
		});
	}

	/**
	 * Condition 4: adding rows never updates the other rows. Every table event of
	 * {@code addRows} is the insertion of the added run or the update of that run and the row
	 * after it; none covers the whole table.
	 */
	@Test
	void onlyTheAddedRowsAndTheRowAfterThemAreUpdated() throws Exception {
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			// appended
			AppGeoCeDG app = document(PRIOR);
			ConstructionProtocolViewD protocol = protocol(app);
			int prior = protocol.getData().getRowCount();
			List<GeoElement> batch = createUnnotified(app, BATCH);
			// an existing row made stale without notification: only a recomputation shows it
			ConstructionProtocolView.RowData first = protocol.getData().getRow(0);
			String shown = first.getCaption();
			first.getGeo().setCaption("changed without notification");
			List<String> events = recorded(protocol, new CopyOnWriteArrayList<>());
			data(protocol).addRows(batch);
			int added = protocol.getData().getRowCount() - prior;
			assertEquals(List.of(TableModelEvent.INSERT + ":" + prior + "-" + (prior + added - 1),
					TableModelEvent.UPDATE + ":" + prior + "-" + (prior + added - 1)), events);
			assertEquals(shown, first.getCaption(), "an existing row is not recomputed");
			protocol.getData().updateAll();
			assertNotEquals(shown, first.getCaption(), "a complete update recomputes it");
			// in the middle: the run and the row after it
			AppGeoCeDG middle = document(PRIOR);
			ConstructionProtocolViewD inner = protocol(middle);
			inner.setConstructionStep(3);
			List<GeoElement> inserted = createUnnotified(middle, MIDDLE);
			List<String> innerEvents = recorded(inner, new CopyOnWriteArrayList<>());
			int count = data(inner).addRows(inserted);
			int from = -1;
			for (int i = 0; i < inner.getData().getRowCount(); i++) {
				if (inner.getData().getRow(i).getGeo() == inserted.get(0)) {
					from = i;
					break;
				}
			}
			assertTrue(from > 0 && from + count < inner.getData().getRowCount(),
					"inserted between existing rows: " + from);
			assertEquals(List.of(TableModelEvent.INSERT + ":" + from + "-" + (from + count - 1),
					TableModelEvent.UPDATE + ":" + from + "-" + (from + count)), innerEvents);
			return null;
		});
	}

	/**
	 * The skipped cases of {@code addRows}: rows already shown, objects no longer in the
	 * construction, the breakpoint filter, and a detached view (rebuilt when attached).
	 */
	@Test
	void shownRemovedFilteredAndDetachedCases() throws Exception {
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			AppGeoCeDG app = document(PRIOR);
			ConstructionProtocolViewD protocol = protocol(app);
			List<GeoElement> batch = createUnnotified(app, BATCH);
			GeoElement removed = batch.get(batch.size() - 1);
			removed.remove();
			int prior = protocol.getData().getRowCount();
			int count = data(protocol).addRows(batch);
			assertEquals(batch.size() - 1, count, "a removed object gets no row");
			assertEquals(0, data(protocol).addRows(batch), "rows already shown");
			assertEquals(prior + count, protocol.getData().getRowCount());
			List<String> shown = snapshot(protocol);
			assertEquals(withoutSelection(shown), rebuilt(protocol));

			AppGeoCeDG filtered = document(PRIOR);
			ConstructionProtocolViewD breakpoints = protocol(filtered);
			filtered.getKernel().getConstruction().setShowOnlyBreakpoints(true);
			breakpoints.getData().initView();
			int before = breakpoints.getData().getRowCount();
			List<GeoElement> marked = createUnnotified(filtered, BATCH);
			// a free point: its breakpoint flag is its own
			marked.get(0).setConsProtocolBreakpoint(true);
			assertEquals(1, data(breakpoints).addRows(marked), "only the breakpoint");
			List<String> only = snapshot(breakpoints);
			assertEquals(before + 1, breakpoints.getData().getRowCount());
			assertEquals(withoutSelection(only), rebuilt(breakpoints));

			AppGeoCeDG detached = document(PRIOR);
			ConstructionProtocolViewD hidden =
					(ConstructionProtocolViewD) detached.getGuiManager()
							.getConstructionProtocolView();
			// the view detaches (and clears its rows) only without registered navigation
			// bars; the GeoCeDG window registers them, so they are set aside here
			hidden.getData().attachView();
			java.lang.reflect.Field bars =
					ConstructionProtocolView.class.getDeclaredField("navigationBars");
			bars.setAccessible(true);
			List<?> registered = (List<?>) bars.get(hidden);
			List<Object> saved = new ArrayList<>(registered);
			registered.clear();
			hidden.getData().detachView();
			assertEquals(0, hidden.getData().getRowCount(), "precondition: detached");
			List<GeoElement> unseen = createUnnotified(detached, BATCH);
			assertEquals(0, data(hidden).addRows(unseen), "a detached view is unchanged");
			assertEquals(0, hidden.getData().getRowCount());
			@SuppressWarnings("unchecked")
			List<Object> restored = (List<Object>) registered;
			restored.addAll(saved);
			hidden.getData().attachView();
			assertEquals(PRIOR.length + unseen.size() + 1, hidden.getData().getRowCount(),
					"attaching rebuilds every row (Intersect gives two points)");
			return null;
		});
	}

	/**
	 * One call with two runs at different places (one in the middle, one at the end): the
	 * runs are inserted in ascending order at their positions plus the rows added before them,
	 * and the result equals the inherited complete update.
	 */
	@Test
	void twoRunsInOneCallEqualTheInheritedCompleteUpdate() throws Exception {
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			List<String> wanted = null;
			for (boolean divided : new boolean[] {false, true}) {
				AppGeoCeDG app = document(PRIOR);
				ConstructionProtocolViewD protocol = protocol(app);
				protocol.setConstructionStep(3);
				List<GeoElement> geos = new ArrayList<>(
						createUnnotified(app, "X_1=(9,1)", "X_2=(9,2)"));
				protocol.lastStep();
				geos.addAll(createUnnotified(app, "Y_1=(9,3)", "y=Segment(X_1,Y_1)"));
				if (!divided) {
					inherited(protocol, geos);
					wanted = snapshot(protocol);
					continue;
				}
				List<String> events = recorded(protocol, new CopyOnWriteArrayList<>());
				assertEquals(geos.size(), data(protocol).addRows(geos));
				assertEquals(2, events.stream().filter(event -> event.startsWith(
						TableModelEvent.INSERT + ":")).count(), "two runs: " + events);
				assertEquals(wanted, snapshot(protocol));
				assertEquals(withoutSelection(wanted), rebuilt(protocol));
			}
			return null;
		});
	}

	/**
	 * The Classic sizing ({@code sizeRowsToContent == false}, not used by GeoCeDG): the added
	 * rows get the heights of the inherited complete update.
	 */
	@Test
	void classicSizingOfTheAddedRowsEqualsTheInheritedUpdate() throws Exception {
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			List<String> wanted = null;
			for (boolean divided : new boolean[] {false, true}) {
				AppGeoCeDG app = document(PRIOR);
				ConstructionProtocolViewD classic = (ConstructionProtocolViewD) app
						.getGuiManager().getConstructionProtocolView();
				java.lang.reflect.Field sizing =
						ConstructionProtocolViewD.class.getDeclaredField("sizeRowsToContent");
				sizing.setAccessible(true);
				sizing.setBoolean(classic, false);
				ConstructionProtocolViewD protocol = protocol(app);
				protocol.getData().updateAll();
				List<GeoElement> batch = createUnnotified(app, BATCH);
				if (divided) {
					incremental(protocol, batch, 4);
					assertEquals(wanted, snapshot(protocol));
				} else {
					inherited(protocol, batch);
					wanted = snapshot(protocol);
				}
			}
			return null;
		});
	}

	/**
	 * Review S2: rows that are not ordered by construction index (as the dimension offset
	 * conversion leaves them, moving an element in the construction without moving its row)
	 * receive a middle insertion exactly where the linear scan of the inherited {@code add}
	 * puts it.
	 */
	@Test
	void unorderedRowsReceiveTheRowsWhereTheInheritedScanPutsThem() throws Exception {
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			List<String> wanted = null;
			for (boolean divided : new boolean[] {false, true}) {
				AppGeoCeDG app = document(PRIOR);
				ConstructionProtocolViewD protocol = protocol(app);
				GeoElement moved = G9U1TestApp.eval(app, "n_9=5");
				assertTrue(app.getKernel().getConstruction().moveInConstructionList(moved, 1));
				ConstructionProtocolView.ConstructionTableData rows = protocol.getData();
				int last = rows.getRowCount() - 1;
				assertTrue(rows.getRow(last).getGeo() == moved && rows.getRow(last).getGeo()
						.getConstructionIndex() < rows.getRow(last - 1).getGeo()
						.getConstructionIndex(), "precondition: the rows are not ordered");
				protocol.setConstructionStep(3);
				List<GeoElement> batch = createUnnotified(app, MIDDLE);
				if (divided) {
					incremental(protocol, batch, 4);
					assertEquals(wanted, snapshot(protocol));
				} else {
					inherited(protocol, batch);
					wanted = snapshot(protocol);
				}
			}
			return null;
		});
	}

	/**
	 * With a CAS cell in the construction (twin rows are placed by an adjusted index), the
	 * rows are placed by the same scan as the inherited {@code add}: a middle insertion equals
	 * the inherited complete update.
	 */
	@Test
	void withACasCellTheRowsArePlacedByTheInheritedScan() throws Exception {
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			List<String> wanted = null;
			for (boolean divided : new boolean[] {false, true}) {
				AppGeoCeDG app = document(PRIOR);
				ConstructionProtocolViewD protocol = protocol(app);
				app.getKernel().getConstruction().addToConstructionList(
						new GeoCasCell(app.getKernel().getConstruction()), false);
				assertTrue(app.getKernel().getConstruction().getLastCasCell() != null);
				protocol.setConstructionStep(3);
				List<GeoElement> batch = createUnnotified(app, MIDDLE);
				if (divided) {
					incremental(protocol, batch, 4);
					assertEquals(wanted, snapshot(protocol));
				} else {
					inherited(protocol, batch);
					wanted = snapshot(protocol);
				}
			}
			return null;
		});
	}

	/**
	 * Review M2: after a column change (as when the step numbers gain a digit and widen the
	 * first column) every row is measured again in bounded events; a second change while that
	 * runs restarts it; the final heights equal one complete measurement.
	 */
	@Test
	void aColumnChangeMeasuresEveryRowAgainInBoundedEvents() throws Exception {
		ConstructionProtocolViewD protocol = PreG9BR6PlusF3Fixtures.onEdt(() -> {
			AppGeoCeDG app = document(PRIOR);
			ConstructionProtocolViewD shown = protocol(app);
			List<GeoElement> many = createUnnotified(app, manyCommands(2000));
			for (int i = 0; i < many.size(); i += 3) {
				many.get(i).setCaption("caption " + i + " long enough to wrap in a narrow column");
			}
			data(shown).addRows(many);
			return shown;
		});
		java.lang.reflect.Field pending =
				ConstructionProtocolViewD.class.getDeclaredField("rowHeightUpdatePending");
		pending.setAccessible(true);
		int caption = 6;
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			protocol.getTable().setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
			protocol.getTableColumns()[caption].setWidth(90);
			return null;
		});
		// after the first divided event the measurement is still running; a second change
		// restarts it
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			assertTrue(pending.getBoolean(protocol), "divided into several events");
			protocol.getTableColumns()[caption].setWidth(70);
			return null;
		});
		int events = 0;
		while (PreG9BR6PlusF3Fixtures.onEdt(() -> pending.getBoolean(protocol)) && events < 10000) {
			events++;
		}
		assertTrue(events < 10000, "the divided measurement ends");
		List<String> divided = PreG9BR6PlusF3Fixtures.onEdt(() -> snapshot(protocol));
		List<String> complete = PreG9BR6PlusF3Fixtures.onEdt(() -> {
			protocol.getData().updateAll();
			return snapshot(protocol);
		});
		assertEquals(complete, divided);
	}

	private static String[] manyCommands(int count) {
		String[] commands = new String[count];
		for (int i = 0; i < count; i++) {
			commands[i] = "M_{" + i + "}=(" + i + ",1)";
		}
		return commands;
	}

	/**
	 * Review S1: the repair of the failure path restores a Protocol left inconsistent by an
	 * interrupted addition (a row in the list that is neither mapped nor announced to the
	 * table): the rows, the table state and every height equal a rebuild.
	 */
	@Test
	void theRepairRebuildRestoresAnInterruptedAddition() throws Exception {
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			AppGeoCeDG app = document(PRIOR);
			ConstructionProtocolViewD protocol = protocol(app);
			List<GeoElement> batch = createUnnotified(app, BATCH);
			protocol.getData().getrowList().add(protocol.new RowData(batch.get(0), true));
			GeoCeDGDxfBatchTransaction.rebuildProtocol(protocol);
			assertEquals(null, coherence(protocol));
			assertEquals(PRIOR.length + 1 + batch.size(), protocol.getData().getRowCount());
			List<String> repaired = snapshot(protocol);
			assertEquals(withoutSelection(repaired), rebuilt(protocol));
			return null;
		});
	}

	/**
	 * Conditions 5 and 8 with a real batch divided into one group per slice: between slices
	 * the Protocol shows a coherent prefix of the batch (ordered rows, consecutive row
	 * numbers, step numbers of the construction, table and model in agreement), and the end
	 * equals a rebuild and a complete update.
	 */
	@Test
	void theDividedRefreshIsCoherentBetweenSlices() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)", "B=(2,3)", "s=Segment(A,B)");
		ConstructionProtocolViewD protocol = PreG9BR6PlusF3Fixtures.onEdt(() -> protocol(app));
		List<String> incoherent = new CopyOnWriteArrayList<>();
		List<Integer> finalizing = new CopyOnWriteArrayList<>();
		GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
		ui.onShow = (state, done) -> {
			if (state == GeoCeDGDxfBatchController.State.FINALIZING) {
				finalizing.add(done);
				String problem = coherence(protocol);
				if (problem != null) {
					incoherent.add(done + ": " + problem);
				}
			}
		};
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app,
				GeoCeDGDxfBatchTestCorpus.repeat(12, P6), "S", ui,
				GeoCeDGDxfBatchTransaction.Faults.NONE, 2L);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state(),
				String.valueOf(controller.detail()));
		assertEquals(List.of(), incoherent);
		assertTrue(finalizing.size() > 3, "divided into slices: " + finalizing);
		String slices = "refresh.slice|" + (finalizing.size() - 1) + "|";
		assertTrue(controller.timings().stream().anyMatch(line -> line.startsWith(slices)),
				controller.timings().toString());
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			List<String> shown = snapshot(protocol);
			protocol.getData().updateAll();
			assertEquals(shown, snapshot(protocol), "a complete update changes nothing");
			assertEquals(withoutSelection(shown), rebuilt(protocol), "a rebuild changes nothing");
			return null;
		});
	}

	/**
	 * A failure in the middle of the divided refresh: the batch stays confirmed, the failure is
	 * reported with its cause, and the remainder is completed once through the inherited
	 * complete update, so that the Protocol equals a rebuild.
	 */
	@Test
	void aFailureBetweenSlicesCompletesTheProtocolOnce() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		ConstructionProtocolViewD protocol = PreG9BR6PlusF3Fixtures.onEdt(() -> protocol(app));
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app,
				GeoCeDGDxfBatchTestCorpus.repeat(12, P6), "F",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void beforeRefreshGroup(int firstObject) {
						if (firstObject == 2 * GeoCeDGDxfBatchTransaction.REFRESH_GROUP) {
							throw new IllegalStateException("injected in the third group");
						}
					}
				}, 2L);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		assertEquals(DxfBatchCause.BATCH_INTERNAL_ERROR, controller.cause());
		assertTrue(controller.transaction().isRefreshed());
		PreG9BR6PlusF3Fixtures.onEdt(() -> {
			List<String> shown = snapshot(protocol);
			assertEquals(withoutSelection(shown), rebuilt(protocol), "the Protocol is complete");
			return null;
		});
	}

	/** @return a description of the first incoherence of the shown rows, or null */
	private static String coherence(ConstructionProtocolViewD protocol) {
		ConstructionProtocolView.ConstructionTableData data = protocol.getData();
		if (protocol.getTable().getRowCount() != data.getRowCount()) {
			return "table " + protocol.getTable().getRowCount() + " model " + data.getRowCount();
		}
		int lastIndex = -1;
		int step = 0;
		for (int i = 0; i < data.getRowCount(); i++) {
			ConstructionProtocolView.RowData row = data.getRow(i);
			int index = row.getGeo().getConstructionIndex();
			if (index < lastIndex) {
				return "order at " + i;
			}
			if (index != lastIndex) {
				step++;
				lastIndex = index;
			}
			if (row.getRowNumber() != i || row.getIndex() != step) {
				return "numbers at " + i + ": " + row.getRowNumber() + "/" + row.getIndex();
			}
			if (protocol.getTable().getRowHeight(i) <= 0) {
				return "height at " + i;
			}
		}
		return null;
	}
}
