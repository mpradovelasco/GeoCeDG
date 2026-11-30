/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import static org.geocedg.desktop.GeoCeDGDxfBatchTestCorpus.P6;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.awt.EventQueue;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;

import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;

import org.geocedg.common.importer.dxf.batch.DxfBatchEntity;
import org.geogebra.common.kernel.geos.GeoElement;
import org.geogebra.desktop.gui.app.GeoGebraFrame;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/**
 * Level W of the I0 -> I1 gate on the real routes (contract {@code cedg-dxf-batch-import/v1}
 * section 18.1, DB-34; gate review F1, BT-70, SMK-9 sequence run technically): the batch is
 * started from the real menu entry through the real file chooser, transform, mode and
 * acceptance dialogs; while the auxiliary host prepares (step 4) and while provisional objects
 * exist, the document routes are tried through the real event queue (shortcuts of this and of
 * a second window, closing the window) and directly (menu items, window close, exit and
 * exitFrame, drops on the Graphics view and on the frame); Cancel is clicked at the start,
 * during the confirmation, at the last slice and during the final phase; after a completion,
 * Undo and Redo run through their menu items, Save through its menu item, and the saved file
 * is reopened through the Open menu item in a second real window. The test fails, and never
 * skips, without a display.
 */
@ExtendWith({G9U1TestApp.Lifecycle.class,
		PreG9BR6PlusD1DocumentUnitsTest.EmptyUnitPreferences.class,
		PreG9BR6PlusD1DocumentUnitsTest.DesktopLogger.class})
class GeoCeDGDxfBatchRoutesWindowTest {
	private static final String PREFIX = "DXFR|";

	@TempDir
	Path dir;

	/** Child-process scenario in the real windows. */
	public static final class Driver {
		private static final long WAIT_MS = 60_000;
		/** Entities of the scenario file: long enough phases for every route (about 24 s each). */
		static final int ENTITIES = 60;

		private Driver() {
		}

		static void report(String key, Object value) {
			System.out.println(PREFIX + key + "|" + value);
			System.out.flush();
		}

		static <T> T edt(Callable<T> action) throws Exception {
			AtomicReference<T> result = new AtomicReference<>();
			AtomicReference<Exception> failure = new AtomicReference<>();
			CountDownLatch done = new CountDownLatch(1);
			SwingUtilities.invokeLater(() -> {
				try {
					result.set(action.call());
				} catch (Exception thrown) {
					failure.set(thrown);
				} finally {
					done.countDown();
				}
			});
			if (!done.await(120, TimeUnit.SECONDS)) {
				report("error", "EDT step timed out: " + diagnostics());
				Runtime.getRuntime().halt(4);
			}
			if (failure.get() != null) {
				throw failure.get();
			}
			return result.get();
		}

		/** The batch of the running scenario (diagnostics). */
		static volatile GeoCeDGDxfBatchController current;

		/** Reports the state after one route step: batch state, guard, frames. */
		static void probe(String tag, String step, AppGeoCeDG app) {
			GeoCeDGDxfBatchController batch = current;
			report(tag + ".step." + step, "open=" + GeoCeDGDxfBatchGuard.isOpen(app) + " state="
					+ (batch == null ? "none" : batch.state() + "/" + batch.cause()) + " frames="
					+ GeoGebraFrame.getInstances().size());
		}

		/** @return the showing windows and the event thread's stack, for a blocked step */
		static String diagnostics() {
			GeoCeDGDxfBatchController batch = current;
			StringBuilder out = new StringBuilder(batch == null ? "" : "batch " + batch.state()
					+ "/" + batch.cause() + " " + batch.detail() + " log " + batch.log() + "; ");
			out.append("windows: ");
			for (Window window : Window.getWindows()) {
				if (window.isShowing()) {
					out.append(window.getClass().getSimpleName()).append('[')
							.append(window instanceof java.awt.Dialog shown ? shown.getTitle()
									: window instanceof java.awt.Frame frame ? frame.getTitle()
									: "").append("] ");
				}
			}
			for (Map.Entry<Thread, StackTraceElement[]> entry : Thread.getAllStackTraces()
					.entrySet()) {
				if (entry.getKey().getName().startsWith("AWT-EventQueue")) {
					out.append(" EDT: ");
					StackTraceElement[] stack = entry.getValue();
					for (int i = 0; i < Math.min(40, stack.length); i++) {
						out.append(stack[i]).append(" < ");
					}
				}
			}
			return out.toString();
		}

		/** Waits for a showing dialog that satisfies the predicate. */
		static JDialog dialog(String what, Predicate<JDialog> test) throws Exception {
			long until = System.currentTimeMillis() + WAIT_MS;
			while (System.currentTimeMillis() < until) {
				JDialog found = edt(() -> {
					for (Window window : Window.getWindows()) {
						if (window instanceof JDialog candidate && candidate.isShowing()
								&& test.test(candidate)) {
							return candidate;
						}
					}
					return null;
				});
				if (found != null) {
					return found;
				}
				Thread.sleep(30);
			}
			report("error", "no dialog: " + what);
			Runtime.getRuntime().halt(6);
			return null;
		}

		static <T extends Component> T find(Container root, Class<T> type, Predicate<T> test) {
			for (Component child : root.getComponents()) {
				if (type.isInstance(child) && test.test(type.cast(child))) {
					return type.cast(child);
				}
				if (child instanceof Container container) {
					T inner = find(container, type, test);
					if (inner != null) {
						return inner;
					}
				}
			}
			return null;
		}

		static boolean has(JDialog dialog, Class<? extends Component> type) {
			return find(dialog.getContentPane(), type, any -> true) != null;
		}

		static JButton button(JDialog dialog, String text) {
			return find(dialog.getContentPane(), JButton.class, b -> text.equals(b.getText()));
		}

		/** Clicks a real button of a modal dialog from outside its nested event loop. */
		static void click(AbstractButton button) {
			SwingUtilities.invokeLater(button::doClick);
		}

		/**
		 * A real mouse click on a component: pressed, released and clicked posted to the
		 * system event queue (an enabled button fires its action; a disabled one fires none
		 * but its mouse listeners still receive the click).
		 */
		static void postClick(Component target) {
			EventQueue queue = Toolkit.getDefaultToolkit().getSystemEventQueue();
			int x = Math.max(1, target.getWidth() / 2);
			int y = Math.max(1, target.getHeight() / 2);
			long now = System.currentTimeMillis();
			queue.postEvent(new java.awt.event.MouseEvent(target,
					java.awt.event.MouseEvent.MOUSE_PRESSED, now,
					java.awt.event.InputEvent.BUTTON1_DOWN_MASK, x, y, 1, false,
					java.awt.event.MouseEvent.BUTTON1));
			queue.postEvent(new java.awt.event.MouseEvent(target,
					java.awt.event.MouseEvent.MOUSE_RELEASED, now, 0, x, y, 1, false,
					java.awt.event.MouseEvent.BUTTON1));
			queue.postEvent(new java.awt.event.MouseEvent(target,
					java.awt.event.MouseEvent.MOUSE_CLICKED, now, 0, x, y, 1, false,
					java.awt.event.MouseEvent.BUTTON1));
		}

		static JMenuItem menuItem(GeoGebraFrame frame, String id) throws Exception {
			return edt(() -> {
				JMenuBar bar = frame.getJMenuBar();
				for (int i = 0; i < bar.getMenuCount(); i++) {
					JMenuItem item = item(bar.getMenu(i), id);
					if (item != null) {
						return item;
					}
				}
				return null;
			});
		}

		private static JMenuItem item(JMenu menu, String id) {
			if (menu == null) {
				return null;
			}
			for (Component child : menu.getMenuComponents()) {
				if (child instanceof JMenu sub) {
					JMenuItem inner = item(sub, id);
					if (inner != null) {
						return inner;
					}
				} else if (child instanceof JMenuItem item
						&& id.equals(item.getClientProperty(GeoCeDGActionRegistry.ACTION_ID))) {
					return item;
				}
			}
			return null;
		}

		static JDialog progressDialog(AppGeoCeDG app) throws Exception {
			return edt(() -> {
				for (Window window : Window.getWindows()) {
					if (window instanceof JDialog dialog && dialog.isShowing()
							&& app.layerText("DxfBatch.Title").equals(dialog.getTitle())
							&& has(dialog, JProgressBar.class)) {
						return dialog;
					}
				}
				return null;
			});
		}

		/**
		 * Dismisses every message dialog (JOptionPane) that is shown while it is not paused:
		 * the batch's result and notices, and the visible reasons of refused routes. Paused
		 * while the scenario drives the import dialogs itself. Never waits on the event thread,
		 * whose nested loop is the one of the dialog being dismissed.
		 */
		static final class Dismisser implements Runnable {
			final AppGeoCeDG app;
			final List<String> dismissed = new ArrayList<>();
			volatile boolean stop;
			volatile boolean paused;

			Dismisser(AppGeoCeDG app) {
				this.app = app;
			}

			int count() {
				synchronized (dismissed) {
					return dismissed.size();
				}
			}

			@Override
			public void run() {
				String close = app.layerText("DxfReference.Close");
				while (!stop) {
					try {
						dismissShown(close);
					} catch (RuntimeException racing) {
						// a dialog changed while it was read off the event thread: next round
					}
					PreG9BR6PlusF3Fixtures.sleep(50);
				}
			}

			private void dismissShown(String close) {
				if (paused) {
					return;
				}
				for (Window window : Window.getWindows()) {
					if (window instanceof JDialog dialog && dialog.isShowing()
							&& !has(dialog, JProgressBar.class)
							&& dialog.getRootPane().getClientProperty("dismissed") == null) {
						JOptionPane pane = find(dialog.getContentPane(), JOptionPane.class,
								any -> true);
						// the real new acceptance (DB-32) when the confirmation runs slower
						// than estimated: the user continues
						JButton button = button(dialog, app.layerText("DxfBatch.Continue"));
						if (button == null) {
							button = button(dialog, close);
						}
						if (button == null) {
							button = button(dialog, "OK");
						}
						if (pane != null && button != null && button.isShowing()) {
							synchronized (dismissed) {
								dismissed.add(dialog.getTitle() + ": " + text(pane.getMessage())
										.replace('\n', ' '));
							}
							dialog.getRootPane().putClientProperty("dismissed", true);
							click(button);
						}
					}
				}
			}
		}

		/** @return the text a message shows (a string, or the text areas and labels of a pane) */
		static String text(Object message) {
			if (message instanceof Container container) {
				StringBuilder out = new StringBuilder();
				collect(container, out);
				return out.toString();
			}
			return String.valueOf(message);
		}

		private static void collect(Container container, StringBuilder out) {
			for (Component child : container.getComponents()) {
				if (child instanceof javax.swing.text.JTextComponent area) {
					out.append(area.getText()).append(' ');
				} else if (child instanceof javax.swing.JLabel label) {
					out.append(label.getText()).append(' ');
				}
				if (child instanceof Container inner) {
					collect(inner, out);
				}
			}
		}

		/** The fault seam of the real-window run: slow steps and Cancel clicks at given moments. */
		static final class Faults implements GeoCeDGDxfBatchTransaction.Faults {
			volatile int prepareSleep;
			volatile int createSleep;
			volatile int cancelAtCreate = -1;
			volatile boolean cancelBeforeRecord;
			/** Dismiss the progress dialog (its close route) instead of clicking Cancel. */
			volatile boolean closeInsteadOfClick;
			volatile JButton cancelButton;
			volatile JDialog progressDialog;
			volatile Boolean cancelEnabledInFinal;

			private void cancelNow() {
				if (closeInsteadOfClick && progressDialog != null) {
					// the window close button of the progress dialog: a Cancel request
					Toolkit.getDefaultToolkit().getSystemEventQueue().postEvent(
							new WindowEvent(progressDialog, WindowEvent.WINDOW_CLOSING));
				} else if (cancelButton != null) {
					// a real mouse click on the Cancel button
					postClick(cancelButton);
				}
			}

			@Override
			public void beforePrepare(int index) {
				PreG9BR6PlusF3Fixtures.sleep(prepareSleep);
			}

			@Override
			public void beforeCreate(int index) {
				PreG9BR6PlusF3Fixtures.sleep(createSleep);
				if (index == cancelAtCreate) {
					// the user cancels while this slice runs
					cancelNow();
				}
			}

			@Override
			public void beforeRecord() {
				if (cancelBeforeRecord) {
					// the Cancel button is disabled during the final phase (section 5.3)
					cancelEnabledInFinal = cancelButton == null ? null : cancelButton.isEnabled();
					// the user dismisses the dialog while the final phase runs
					cancelNow();
				}
			}
		}

		static String digest(AppGeoCeDG app) throws Exception {
			return edt(() -> GeoCeDGDxfBatchI0Test.sha(app.getKernel().getConstruction()
					.getCurrentUndoXML(false).toString()));
		}

		/**
		 * Starts a batch from the real menu entry through the real file chooser, transform,
		 * mode and acceptance dialogs.
		 */
		static GeoCeDGDxfBatchController startViaMenu(GeoGebraFrame frame, AppGeoCeDG app,
				File dxf, Faults faults, Dismisser dismisser) throws Exception {
			// the scenario answers the import dialogs itself
			dismisser.paused = true;
			final GeoCeDGDxfBatchController before = app.getDxfReferenceImport().lastBatch();
			current = null;
			JMenuItem entry = menuItem(frame, "import.dxf-reference");
			click(entry);
			JDialog chooserDialog = dialog("DXF chooser", d -> has(d, JFileChooser.class));
			edt(() -> {
				JFileChooser chooser = find(chooserDialog.getContentPane(), JFileChooser.class,
						any -> true);
				chooser.setSelectedFile(dxf);
				chooser.approveSelection();
				return null;
			});
			JDialog transform = dialog("transform", d -> has(d, JOptionPane.class)
					&& find(d.getContentPane(), JRadioButton.class, r -> app.layerText(
							"DxfReference.Transform.Identity").equals(r.getText())) != null);
			click(button(transform, "OK"));
			JDialog mode = dialog("mode", d -> app.layerText("DxfBatch.Mode.Title")
					.equals(d.getTitle()));
			edt(() -> {
				find(mode.getContentPane(), JRadioButton.class, r -> app.layerText(
						"DxfBatch.Mode.Constructions").equals(r.getText())).doClick();
				return null;
			});
			click(button(mode, "OK"));
			JDialog acceptance = dialog("acceptance", d -> app.layerText(
					"DxfBatch.Estimate.Title").equals(d.getTitle()));
			report("acceptanceText", edt(() -> String.valueOf(find(acceptance.getContentPane(),
					javax.swing.JTextArea.class, any -> true).getText()).replace('\n', ' ')));
			JDialog progress = null;
			click(button(acceptance, app.layerText("DxfBatch.Import")));
			long until = System.currentTimeMillis() + WAIT_MS;
			GeoCeDGDxfBatchController started = null;
			while (System.currentTimeMillis() < until && (started == null || progress == null)) {
				started = app.getDxfReferenceImport().lastBatch();
				if (started == before) {
					started = null;
				}
				progress = progressDialog(app);
				Thread.sleep(10);
			}
			if (started == null || progress == null) {
				report("error", "the batch did not start from the menu");
				Runtime.getRuntime().halt(7);
			}
			JDialog shown = progress;
			faults.cancelButton = edt(() -> button(shown, app.layerText("DxfBatch.Cancel")));
			faults.progressDialog = shown;
			dismisser.paused = false;
			current = started;
			return started;
		}

		static void awaitState(GeoCeDGDxfBatchController controller,
				GeoCeDGDxfBatchController.State state, int created) throws Exception {
			long until = System.currentTimeMillis() + WAIT_MS;
			while (System.currentTimeMillis() < until && (controller.state() != state
					|| (state == GeoCeDGDxfBatchController.State.CONFIRMING
							&& controller.transaction().created() < created))) {
				Thread.sleep(10);
			}
		}

		/**
		 * Every document route of the batch document, tried while the batch holds it.
		 *
		 * @return one line per route with its observed effect
		 */
		static List<String> routes(String tag, GeoGebraFrame frame, AppGeoCeDG app,
				GeoGebraFrame other, AppGeoCeDG otherApp, File saved, List<String> messages,
				Dismisser dismisser)
				throws Exception {
			List<String> lines = new ArrayList<>();
			final long savedModified = saved.lastModified();
			final int frames = edt(() -> GeoGebraFrame.getInstances().size());
			final int otherObjects = edt(() -> otherApp.getKernel().getConstruction()
					.getGeoSetConstructionOrder().size());
			int messagesBefore;
			synchronized (messages) {
				messagesBefore = messages.size();
			}
			int dialogsBefore = dismisser.count();
			// shortcuts of this window and of the second one through the real event queue
			EventQueue queue = Toolkit.getDefaultToolkit().getSystemEventQueue();
			int[][] keys = {{KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK},
					{KeyEvent.VK_Z, KeyEvent.CTRL_DOWN_MASK},
					{KeyEvent.VK_Y, KeyEvent.CTRL_DOWN_MASK},
					{KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK},
					{KeyEvent.VK_A, KeyEvent.CTRL_DOWN_MASK},
					{KeyEvent.VK_C, KeyEvent.CTRL_DOWN_MASK}, {KeyEvent.VK_DELETE, 0}};
			// (Escape is not posted here: the focus manager retargets key events to the focus
			// owner, the modal progress dialog, where Escape is the Cancel of the batch;
			// that route is asserted by GeoCeDGDxfBatchWindowTest)
			for (GeoGebraFrame target : List.of(frame, other)) {
				for (int[] key : keys) {
					queue.postEvent(new KeyEvent(target.getRootPane(), KeyEvent.KEY_PRESSED,
							System.currentTimeMillis(), key[1], key[0], KeyEvent.CHAR_UNDEFINED));
				}
			}
			Thread.sleep(300);
			lines.add(tag + ".openAfterKeys|" + GeoCeDGDxfBatchGuard.isOpen(app));
			probe(tag, "keys", app);
			// closing the window through the event queue and directly
			queue.postEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING));
			Thread.sleep(300);
			probe(tag, "postedClosing", app);
			edt(() -> {
				frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING));
				return null;
			});
			probe(tag, "dispatchedClosing", app);
			// the document menu items, as a programmatic trigger that modality does not filter
			for (String id : List.of("document.save", "document.save-as",
					"document.open", "document.new", "document.close",
					"edit.undo", "edit.redo", "export.picture",
					"import.dxf-reference")) {
				JMenuItem item = menuItem(frame, id);
				edt(() -> {
					if (item != null) {
						item.doClick(0);
					}
					return null;
				});
				lines.add(tag + ".menu." + id + "|" + (item != null));
				probe(tag, "menu." + id, app);
			}
			// exit and exitFrame, and the drops on the Graphics view and on the frame
			edt(() -> {
				app.exit();
				return null;
			});
			probe(tag, "exit", app);
			edt(() -> {
				app.exitFrame();
				return null;
			});
			probe(tag, "exitFrame", app);
			JComponent panel = edt(() -> app.getEuclidianView1().getJPanel());
			boolean textDrop = edt(() -> panel.getTransferHandler().importData(panel,
					new StringSelection("dropped during the batch")));
			lines.add(tag + ".canImport|" + edt(() -> panel.getTransferHandler().canImport(panel,
					new DataFlavor[] {DataFlavor.stringFlavor})));
			Transferable files = new Transferable() {
				@Override
				public DataFlavor[] getTransferDataFlavors() {
					return new DataFlavor[] {DataFlavor.javaFileListFlavor};
				}

				@Override
				public boolean isDataFlavorSupported(DataFlavor flavor) {
					return DataFlavor.javaFileListFlavor.equals(flavor);
				}

				@Override
				public Object getTransferData(DataFlavor flavor) {
					return List.of(saved);
				}
			};
			// the listener of this window's drop target (the static one of GeoGebraFrame is
			// the last frame created: the second window or the hidden helper)
			boolean fileDrop = edt(() -> {
				java.lang.reflect.Field listener = java.awt.dnd.DropTarget.class
						.getDeclaredField("dtListener");
				listener.setAccessible(true);
				return ((org.geogebra.desktop.gui.FileDropTargetListener) listener.get(
						frame.getDropTarget())).handleFileDrop(files);
			});
			Thread.sleep(300);
			lines.add(tag + ".textDrop|" + textDrop);
			lines.add(tag + ".fileDrop|" + fileDrop);
			lines.add(tag + ".windowShowing|" + edt(frame::isShowing));
			int framesAfter = edt(() -> GeoGebraFrame.getInstances().size());
			lines.add(tag + ".framesUnchanged|" + (frames == framesAfter));
			lines.add(tag + ".frames|" + frames + "->" + framesAfter + " " + edt(() -> {
				List<String> names = new ArrayList<>();
				for (GeoGebraFrame instance : GeoGebraFrame.getInstances()) {
					names.add(instance.getTitle() + (instance.isShowing() ? "" : "(hidden)"));
				}
				return names;
			}));
			// the inherited frame listener accepts a file drop and hands it to doOpenFiles,
			// whose guard refuses it: the effect is checked (same document, same file)
			lines.add(tag + ".fileDropReplaced|" + edt(() -> frame.getApplication() != app
					|| !saved.equals(app.getCurrentFile())));
			lines.add(tag + ".fileUnchanged|" + (saved.lastModified() == savedModified));
			lines.add(tag + ".guardOpen|" + GeoCeDGDxfBatchGuard.isOpen(app));
			lines.add(tag + ".otherDocumentUnchanged|" + (otherObjects == edt(() -> otherApp
					.getKernel().getConstruction().getGeoSetConstructionOrder().size())));
			synchronized (messages) {
				lines.add(tag + ".refusalMessages|" + (messages.size() - messagesBefore
						+ dismisser.count() - dialogsBefore));
			}
			return lines;
		}

		/**
		 * @param args settings file, work directory
		 */
		public static void main(String[] args) {
			try {
				run(args);
			} catch (Throwable failure) {
				// a failed step ends the child at once (never a hang until the parent's limit)
				report("error", failure);
				failure.printStackTrace();
				Runtime.getRuntime().halt(9);
			}
		}

		private static void run(String[] args) throws Exception {
			File work = new File(args[1]);
			GeoCeDG.main(new String[] {"--settingsfile=" + args[0], "--language=en"});
			GeoGebraFrame frame = null;
			long deadline = System.currentTimeMillis() + 90000;
			while (frame == null && System.currentTimeMillis() < deadline) {
				if (GeoGebraFrame.getInstanceCount() > 0) {
					GeoGebraFrame first = GeoGebraFrame.getInstances().get(0);
					if (first.isShowing() && first.getApplication() != null
							&& !first.getApplication().isIniting()) {
						frame = first;
					}
				}
				Thread.sleep(100);
			}
			if (frame == null) {
				report("error", "no window");
				Runtime.getRuntime().halt(5);
			}
			GeoGebraFrame window = frame;
			AppGeoCeDG app = (AppGeoCeDG) window.getApplication();
			List<String> messages = new ArrayList<>();
			app.setInsertionMessageSink(message -> {
				synchronized (messages) {
					messages.add(message);
				}
			});
			File saved = new File(work, "routes.cedg");
			edt(() -> {
				G9U1TestApp.eval(app, "f(x)=x^2");
				G9U1TestApp.eval(app, "A=(1,1)");
				PreG9BR6PlusF3Fixtures.baseline(app);
				// preparation of the scenario: the document has a file, so that the Save menu
				// item later writes it without a chooser
				app.saveGeoGebraFile(saved);
				app.setCurrentFile(saved);
				app.setSaved();
				return null;
			});
			// a second real window (BT-70: routes of another window)
			edt(() -> {
				app.createNewWindow();
				return null;
			});
			GeoGebraFrame other = null;
			deadline = System.currentTimeMillis() + 60000;
			while (other == null && System.currentTimeMillis() < deadline) {
				for (GeoGebraFrame candidate : GeoGebraFrame.getInstances()) {
					if (candidate != window && candidate.isShowing()
							&& candidate.getApplication() != null
							&& !candidate.getApplication().isIniting()) {
						other = candidate;
					}
				}
				Thread.sleep(100);
			}
			if (other == null) {
				report("error", "no second window");
				Runtime.getRuntime().halt(5);
			}
			GeoGebraFrame second = other;
			final AppGeoCeDG otherApp = (AppGeoCeDG) second.getApplication();
			report("windows", GeoGebraFrame.getInstances().size());
			File dxf = new File(work, "routes.dxf");
			Files.writeString(dxf.toPath(), GeoCeDGDxfBatchTestCorpus.dxf(
					GeoCeDGDxfBatchTestCorpus.repeat(ENTITIES, P6), "T"),
					StandardCharsets.US_ASCII);
			Faults faults = new Faults();
			Dismisser dismisser = new Dismisser(app);
			Thread dismissing = new Thread(dismisser, "dxf-batch-w-dismisser");
			dismissing.setDaemon(true);
			dismissing.start();
			edt(() -> {
				app.getDxfReferenceImport().setBatchPorts(GeoCeDGDxfBatchDialogs::askOptions,
						GeoCeDGDxfBatchDialogs.SWING, faults,
						GeoCeDGDxfBatchController.DEFAULT_SLICE_NANOS);
				return null;
			});
			// the user works in the document's window: it is the active instance before the batch
			edt(() -> {
				window.toFront();
				window.windowGainedFocus(null);
				return null;
			});
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			final GeoCeDGDxfBatchI0Test.State before = GeoCeDGDxfBatchI0Test.State.of(app);
			report("activeIsDocument", GeoGebraFrame.getActiveInstance() == window);
			GeoCeDGDxfBatchWindowTest.Driver.Sampler sampler =
					new GeoCeDGDxfBatchWindowTest.Driver.Sampler();
			Thread sampling = new Thread(sampler, "dxf-batch-w-sampler");
			sampling.setDaemon(true);
			sampling.start();

			// ---- A: routes while the helper prepares and while provisional objects exist;
			// Cancel clicked in the middle of the confirmation
			// long enough for every route to be tried within each phase (about 24 s each)
			faults.prepareSleep = 400;
			faults.createSleep = 400;
			GeoCeDGDxfBatchController a = startViaMenu(window, app, dxf, faults, dismisser);
			awaitState(a, GeoCeDGDxfBatchController.State.PREPARING, 0);
			report("a.preparing", a.state());
			report("a.helperFrames", edt(() -> GeoGebraFrame.getInstances().size()));
			String preparingDigest = digest(app);
			for (String line : routes("prep", window, app, second, otherApp, saved, messages,
					dismisser)) {
				report(line.substring(0, line.indexOf('|')), line.substring(line.indexOf('|') + 1));
			}
			report("prep.nothingPublished", preparingDigest.equals(digest(app)));
			report("prep.stillPreparing", a.state());
			faults.prepareSleep = 0;
			awaitState(a, GeoCeDGDxfBatchController.State.CONFIRMING, 6);
			report("a.confirming", a.state());
			JDialog progress = progressDialog(app);
			report("a.progressText", edt(() -> find(progress.getContentPane(),
					javax.swing.JLabel.class, any -> true).getText()));
			for (String line : routes("conf", window, app, second, otherApp, saved, messages,
					dismisser)) {
				report(line.substring(0, line.indexOf('|')), line.substring(line.indexOf('|') + 1));
			}
			report("conf.stillConfirming", a.state());
			postClick(faults.cancelButton);
			report("a.terminal", a.awaitTerminal(120));
			report("a.state", a.state() + "/" + a.cause());
			report("a.latency", sampler.summary());
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			Thread.sleep(300);
			report("a.diff", before.diff(GeoCeDGDxfBatchI0Test.State.of(app)));

			// ---- B: Cancel clicked as soon as the progress dialog shows
			faults.createSleep = 0;
			GeoCeDGDxfBatchController b = startViaMenu(window, app, dxf, faults, dismisser);
			postClick(faults.cancelButton);
			report("b.terminal", b.awaitTerminal(120));
			report("b.state", b.state() + "/" + b.cause());
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			Thread.sleep(300);
			report("b.diff", before.diff(GeoCeDGDxfBatchI0Test.State.of(app)));

			// ---- C: Cancel clicked near the end, processed between two slices: rollback
			faults.createSleep = 30;
			faults.cancelAtCreate = ENTITIES - 10;
			GeoCeDGDxfBatchController c = startViaMenu(window, app, dxf, faults, dismisser);
			report("c.terminal", c.awaitTerminal(120));
			report("c.state", c.state() + "/" + c.cause());
			report("c.log", c.log().stream().filter(l -> l.startsWith("terminal")
					|| l.startsWith("cancel")).toList());
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			Thread.sleep(300);
			report("c.diff", before.diff(GeoCeDGDxfBatchI0Test.State.of(app)));
			report("c.activeIsDocument", GeoGebraFrame.getActiveInstance() == window);

			// ---- C2: Cancel clicked while the last slice runs: processed after it, in
			// FINALIZING (BT-7, «click queued just before E_final»): completed, use Undo
			int noticesBefore = dismisser.count();
			// a real click on the Cancel button while the last slice runs: processed after it,
			// when the button is disabled (Cancel removed), and still answered (BT-7, N1)
			faults.cancelAtCreate = ENTITIES - 1;
			GeoCeDGDxfBatchController c2 = startViaMenu(window, app, dxf, faults, dismisser);
			report("c2.terminal", c2.awaitTerminal(120));
			report("c2.state", c2.state() + "/" + c2.cause());
			report("c2.log", c2.log().stream().filter(l -> l.startsWith("terminal")
					|| l.startsWith("cancel")).toList());
			faults.cancelAtCreate = -1;
			faults.createSleep = 0;
			Thread.sleep(500);
			synchronized (dismisser.dismissed) {
				report("c2.notices", dismisser.dismissed.subList(noticesBefore,
						dismisser.dismissed.size()));
			}
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			// reverted by Undo through its menu item; D then prunes this Redo state
			JMenuItem undoC2 = menuItem(window, "edit.undo");
			edt(() -> {
				undoC2.doClick(0);
				return null;
			});
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			report("c2.undoneReferences", app.getDxfReferenceSession().size());

			// ---- D: Cancel clicked during the final phase: the batch completes, Undo is offered
			int noticesD = dismisser.count();
			faults.cancelBeforeRecord = true;
			GeoCeDGDxfBatchController d = startViaMenu(window, app, dxf, faults, dismisser);
			report("d.terminal", d.awaitTerminal(120));
			report("d.state", d.state() + "/" + d.cause());
			faults.cancelBeforeRecord = false;
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			Thread.sleep(500);
			synchronized (dismisser.dismissed) {
				report("d.notices", dismisser.dismissed.subList(noticesD,
						dismisser.dismissed.size()));
			}
			report("d.cancelEnabledInFinal", faults.cancelEnabledInFinal);
			GeoCeDGDxfBatchI0Test.State committed = GeoCeDGDxfBatchI0Test.State.of(app);
			report("d.oneUndoStep", committed.commandCount() == before.commandCount() + 1);
			report("d.references", app.getDxfReferenceSession().size());

			// ---- E: Undo and Redo through their menu items, Save through its menu item, and
			// the reopening of the saved file through the Open menu item of the second window
			JMenuItem edit_undo = menuItem(window, "edit.undo");
			edt(() -> {
				edit_undo.doClick(0);
				return null;
			});
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			GeoCeDGDxfBatchI0Test.State undone = GeoCeDGDxfBatchI0Test.State.of(app);
			report("e.undoConstruction", before.fields().get("constructionXml")
					.equals(undone.fields().get("constructionXml")));
			report("e.undoReferences", app.getDxfReferenceSession().size());
			JMenuItem edit_redo = menuItem(window, "edit.redo");
			edt(() -> {
				edit_redo.doClick(0);
				return null;
			});
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			GeoCeDGDxfBatchI0Test.State redone = GeoCeDGDxfBatchI0Test.State.of(app);
			report("e.redoConstruction", committed.fields().get("constructionXml")
					.equals(redone.fields().get("constructionXml")));
			report("e.redoReferences", app.getDxfReferenceSession().size());
			long savedBefore = saved.lastModified();
			Thread.sleep(1100);
			JMenuItem document_save = menuItem(window, "document.save");
			edt(() -> {
				document_save.doClick(0);
				return null;
			});
			PreG9BR6PlusF3Fixtures.awaitQuiescent(app);
			report("e.savedByMenu", saved.lastModified() != savedBefore);
			report("e.savedFlag", edt(app::isSaved));
			File reopen = new File(work, "reopen.cedg");
			Files.copy(saved.toPath(), reopen.toPath(), StandardCopyOption.REPLACE_EXISTING);
			click(menuItem(second, "document.open"));
			JDialog openDialog = dialog("open chooser", dd -> has(dd, JFileChooser.class));
			edt(() -> {
				JFileChooser chooser = find(openDialog.getContentPane(), JFileChooser.class,
						any -> true);
				chooser.setSelectedFiles(new File[] {reopen});
				chooser.approveSelection();
				return null;
			});
			AppGeoCeDG reopened = null;
			deadline = System.currentTimeMillis() + 60000;
			while (reopened == null && System.currentTimeMillis() < deadline) {
				for (GeoGebraFrame candidate : GeoGebraFrame.getInstances()) {
					if (candidate.getApplication() != null && reopen.equals(
							candidate.getApplication().getCurrentFile())
							&& !candidate.getApplication().isIniting()) {
						reopened = (AppGeoCeDG) candidate.getApplication();
					}
				}
				Thread.sleep(100);
			}
			AppGeoCeDG loaded = reopened;
			report("e.reopened", loaded != null && loaded != app);
			if (loaded != null) {
				report("e.reopenedCurves", edt(() -> {
					int curves = 0;
					for (DxfBatchEntity entity : d.entities()) {
						GeoElement curve = entity.curveLabel() == null ? null
								: loaded.getKernel().lookupLabel(entity.curveLabel());
						if (curve != null && curve.isDefined()) {
							curves++;
						}
					}
					return curves;
				}));
				report("e.reopenedReferences", loaded.getDxfReferenceSession().size());
				// the reopened construction is the confirmed one (second review, N8)
				String savedDigest = digest(app);
				report("e.reopenedConstructionEqual", savedDigest.equals(digest(loaded)));
			}
			report("e.curvesExpected", d.entities().stream()
					.filter(entity -> entity.curveLabel() != null).count());
			// negative control of the drop route: without a batch the same handler accepts a
			// text (the inherited import itself needs the real mouse position over the view)
			JComponent graphics = edt(() -> app.getEuclidianView1().getJPanel());
			report("f.canImportWithoutBatch", edt(() -> graphics.getTransferHandler().canImport(
					graphics, new DataFlavor[] {DataFlavor.stringFlavor})));
			sampler.stop.set(true);
			dismisser.stop = true;
			report("done", true);
			Runtime.getRuntime().halt(0);
		}
	}

	private Map<String, String> runChild() throws Exception {
		String java = ProcessHandle.current().info().command().orElse("java");
		List<String> command = new ArrayList<>();
		command.add(java);
		for (String argument : ManagementFactory.getRuntimeMXBean().getInputArguments()) {
			if (!argument.startsWith("-agentlib") && !argument.startsWith("-javaagent")
					&& !argument.startsWith("-Djava.security.manager")) {
				command.add(argument);
			}
		}
		command.add("--add-opens");
		command.add("java.desktop/java.awt=ALL-UNNAMED");
		// the drop listener of a window's drop target (frame drop route)
		command.add("--add-opens");
		command.add("java.desktop/java.awt.dnd=ALL-UNNAMED");
		command.add("-cp");
		command.add(System.getProperty("java.class.path"));
		command.add(Driver.class.getName());
		command.add(dir.resolve("settings-dxf-batch-routes.properties").toString());
		command.add(dir.toString());
		Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
		Map<String, String> report = new LinkedHashMap<>();
		StringBuilder transcript = new StringBuilder();
		Thread reader = new Thread(() -> {
			try (BufferedReader in = new BufferedReader(new InputStreamReader(
					process.getInputStream(), StandardCharsets.UTF_8))) {
				String line;
				while ((line = in.readLine()) != null) {
					synchronized (transcript) {
						transcript.append(line).append('\n');
					}
					if (line.startsWith(PREFIX)) {
						String[] parts = line.split("\\|", 3);
						synchronized (report) {
							report.put(parts[1], parts.length > 2 ? parts[2] : "");
						}
					}
				}
			} catch (java.io.IOException ignored) {
				// process ended
			}
		});
		reader.start();
		boolean ended = process.waitFor(480, TimeUnit.SECONDS);
		if (!ended) {
			process.destroyForcibly();
		}
		reader.join(10000);
		synchronized (report) {
			report.put("ended", String.valueOf(ended));
			synchronized (transcript) {
				report.put("transcriptTail", transcript.length() > 6000
						? transcript.substring(transcript.length() - 6000) : transcript.toString());
			}
			return report;
		}
	}

	private static long field(String summary, int index) {
		return Long.parseLong(summary.split("\\|")[index]);
	}

	@Test
	void theRealRoutesOfTheDocumentAreGuardedAndUndoSaveAndReopenWork() throws Exception {
		// level W fails, never skips, without a display
		assertFalse(GraphicsEnvironment.isHeadless(), "level W needs a display");
		Map<String, String> r = runChild();
		System.out.println("DXF batch routes level W report: " + r);
		assertEquals("true", r.get("done"), r.toString());
		assertEquals("2", r.get("windows"), "two real document windows");
		// started from the real menu entry through the real dialogs; estimate shown
		assertTrue(r.get("acceptanceText").contains(String.valueOf(Driver.ENTITIES)),
				r.get("acceptanceText"));
		// routes while the helper prepares (step 4) and while provisional objects exist
		assertEquals("PREPARING", r.get("a.preparing"));
		assertEquals("PREPARING", r.get("prep.stillPreparing"), "routes tried while preparing");
		assertEquals("true", r.get("prep.nothingPublished"), "nothing published in step 4");
		assertEquals("CONFIRMING", r.get("a.confirming"));
		assertEquals("CONFIRMING", r.get("conf.stillConfirming"), "routes tried while confirming");
		assertTrue(r.get("a.progressText").contains("provisional")
				|| r.get("a.progressText").contains("/"), r.get("a.progressText"));
		for (String tag : List.of("prep", "conf")) {
			for (String id : List.of("document.save", "document.save-as",
					"document.open", "edit.undo", "edit.redo")) {
				assertEquals("true", r.get(tag + ".menu." + id), tag + " menu item " + id);
			}
			assertEquals("true", r.get(tag + ".openAfterKeys"), tag + ": no shortcut ended it");
			assertEquals("false", r.get(tag + ".textDrop"), tag + ": text drop refused");
			assertEquals("false", r.get(tag + ".canImport"), tag + ": no flavour accepted");
			assertEquals("false", r.get(tag + ".fileDropReplaced"), tag + ": file drop refused");
			assertEquals("true", r.get(tag + ".windowShowing"), tag + ": window not closed");
			assertEquals("true", r.get(tag + ".framesUnchanged"),
					tag + ": no window opened " + r.get(tag + ".frames"));
			assertEquals("true", r.get(tag + ".fileUnchanged"), tag + ": nothing saved");
			assertEquals("true", r.get(tag + ".guardOpen"), tag + ": the batch held the document");
			assertEquals("true", r.get(tag + ".otherDocumentUnchanged"),
					tag + ": the second window's shortcuts did not act");
			assertTrue(Integer.parseInt(r.get(tag + ".refusalMessages")) >= 3,
					tag + ": visible refusals " + r.get(tag + ".refusalMessages"));
		}
		// Cancel in the middle, at the start and at the last slice: complete restoration
		assertEquals("CANCELLED/CANCELLED", r.get("a.state"));
		assertEquals("[]", r.get("a.diff"));
		assertEquals("CANCELLED/CANCELLED", r.get("b.state"));
		assertEquals("[]", r.get("b.diff"));
		assertEquals("CANCELLED/CANCELLED", r.get("c.state"), r.get("c.log"));
		assertEquals("[]", r.get("c.diff"));
		assertEquals("true", r.get("activeIsDocument"));
		assertEquals("true", r.get("c.activeIsDocument"), "the live document is active again");
		// a click queued during the last slice is processed in FINALIZING (BT-7)
		assertEquals("COMPLETED/null", r.get("c2.state"), r.get("c2.log"));
		assertTrue(r.get("c2.notices").contains("use Undo to revert it"), r.get("c2.notices"));
		assertEquals("0", r.get("c2.undoneReferences"));
		// Cancel during the final phase: completed, and the user is told to use Undo
		assertEquals("COMPLETED/null", r.get("d.state"));
		assertTrue(r.get("d.notices").contains("use Undo to revert it"), r.get("d.notices"));
		assertEquals("false", r.get("d.cancelEnabledInFinal"),
				"no active Cancel in the final phase");
		assertEquals("true", r.get("d.oneUndoStep"));
		assertEquals(String.valueOf(Driver.ENTITIES), r.get("d.references"));
		// responsive during the confirmation (samples|p99|max, ms): bounded by the slices
		assertTrue(field(r.get("a.latency"), 0) > 20, r.get("a.latency"));
		assertTrue(field(r.get("a.latency"), 2) < 1000, r.get("a.latency"));
		// Undo and Redo through their menu items; Save through its menu item; reopening
		assertEquals("true", r.get("e.undoConstruction"));
		assertEquals("0", r.get("e.undoReferences"));
		assertEquals("true", r.get("e.redoConstruction"));
		assertEquals(String.valueOf(Driver.ENTITIES), r.get("e.redoReferences"));
		assertEquals("true", r.get("e.savedByMenu"));
		assertEquals("true", r.get("e.savedFlag"));
		assertEquals("true", r.get("e.reopened"), "reopened in a real window");
		assertEquals(r.get("e.curvesExpected"), r.get("e.reopenedCurves"));
		assertEquals(String.valueOf(Driver.ENTITIES), r.get("e.reopenedReferences"));
		assertEquals("true", r.get("e.reopenedConstructionEqual"), "reopened = confirmed");
		// negative control: the guarded drop route accepts a text outside a batch
		assertEquals("true", r.get("f.canImportWithoutBatch"));
	}
}
