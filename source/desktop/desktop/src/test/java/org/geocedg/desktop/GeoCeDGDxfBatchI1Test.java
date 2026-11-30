/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.GeoCeDGDxfBatchI0Test.SMALL;
import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.P6;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.geocedg.common.importer.dxf.batch.DxfBatchCause;
import org.geocedg.common.importer.dxf.batch.DxfBatchEstimate;
import org.geogebra.common.gui.view.consprotocol.ConstructionProtocolNavigation;
import org.geogebra.common.main.App;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * PRE-G9B-MAINT-A-DXF-BATCH I1 (contract {@code cedg-dxf-batch-import/v1}), level D: the items the
 * I0 reviews assigned to I1 — Construction Protocol playback (N3, section 5.3) and the reason and
 * projection of a new acceptance (S5, DB-32).
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class GeoCeDGDxfBatchI1Test {
	private static final long ONE_ENTITY = 1L;

	/**
	 * N3: while a Construction Protocol playback runs the batch is refused before anything is
	 * shown or changed (the inherited player cannot be paused from outside); the navigation bars
	 * of a GeoCeDG document are the GeoCeDG subclass that exposes the playback state.
	 */
	@Test
	void aRunningPlaybackRefusesTheBatchBeforeAnyChange() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live("A=(1,1)");
		ConstructionProtocolNavigation navigation = PreG9BR6PlusF3Fixtures.onEdt(
				() -> app.getGuiManager().getConstructionProtocolNavigation(App.VIEW_EUCLIDIAN));
		assertTrue(navigation instanceof GeoCeDGConstructionProtocolNavigation,
				String.valueOf(navigation));
		GeoCeDGConstructionProtocolNavigation bar =
				(GeoCeDGConstructionProtocolNavigation) navigation;
		assertFalse(bar.isPlaybackRunning());
		GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
		setPlaying(bar, true);
		try {
			GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
			GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app, SMALL, "PB", ui,
					GeoCeDGDxfBatchTransaction.Faults.NONE, ONE_ENTITY);
			assertEquals(GeoCeDGDxfBatchController.State.REFUSED, controller.state());
			assertEquals(DxfBatchCause.BATCH_DOCUMENT_CHANGED, controller.cause());
			assertTrue(String.valueOf(controller.detail()).contains("playback"),
					String.valueOf(controller.detail()));
			assertEquals(0, ui.asks.get(), "refused before the estimate is shown");
		} finally {
			setPlaying(bar, false);
		}
		GeoCeDGDxfBatchI0Test.State after = GeoCeDGDxfBatchI0Test.State.of(app);
		assertEquals(List.of(), before.diff(after));
		GeoCeDGDxfBatchI0Test.assertNoProcessResidue(before, after);
		// without the playback the same batch runs
		GeoCeDGDxfBatchController normal = GeoCeDGDxfBatchI0Test.run(app, List.of(P6), "PN",
				new GeoCeDGDxfBatchI0Test.RecordingUi(), GeoCeDGDxfBatchTransaction.Faults.NONE,
				ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, normal.state());
	}

	/**
	 * S5 (DB-32): a new acceptance during the confirmation carries the projected duration of
	 * the confirmation and the bound the user had accepted, and the dialog states them.
	 */
	@Test
	void aNewAcceptanceStatesItsReasonAndProjection() throws Exception {
		AppGeoCeDG app = GeoCeDGDxfBatchI0Test.live();
		GeoCeDGDxfBatchI0Test.RecordingUi ui = new GeoCeDGDxfBatchI0Test.RecordingUi();
		GeoCeDGDxfBatchController controller = GeoCeDGDxfBatchI0Test.run(app,
				GeoCeDGDxfBatchTestCorpus.repeat(30, P6), "S5", ui,
				new GeoCeDGDxfBatchTransaction.Faults() {
					@Override
					public void beforeCreate(int index) {
						// a confirmation far slower than estimated
						PreG9BR6PlusF3Fixtures.sleep(40);
					}
				}, ONE_ENTITY);
		assertEquals(GeoCeDGDxfBatchController.State.COMPLETED, controller.state());
		assertTrue(ui.again.get() >= 1, "asked again: " + controller.log());
		DxfBatchEstimate first = ui.estimates.get(0);
		assertTrue(Double.isNaN(first.projectedConfirmationSeconds()),
				"the first estimate is not a re-acceptance");
		DxfBatchEstimate later = ui.estimates.get(ui.estimates.size() - 1);
		assertFalse(Double.isNaN(later.projectedConfirmationSeconds()));
		assertTrue(later.projectedConfirmationSeconds() > later.previousConfirmationHighSeconds(),
				"projected above the accepted bound");
		String reason = PreG9BR6PlusF3Fixtures.onEdt(
				() -> GeoCeDGDxfBatchDialogs.againText(app, later));
		assertTrue(reason.startsWith("The import is taking longer than accepted"), reason);
		assertFalse(reason.contains("%"), "both values substituted: " + reason);
	}

	private static void setPlaying(ConstructionProtocolNavigation bar, boolean playing)
			throws ReflectiveOperationException {
		java.lang.reflect.Field field = ConstructionProtocolNavigation.class
				.getDeclaredField("isPlaying");
		field.setAccessible(true);
		field.setBoolean(bar, playing);
	}
}
