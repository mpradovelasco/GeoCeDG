/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import javax.annotation.CheckForNull;
import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.DxfReferenceStoreException;
import org.geocedg.common.importer.dxf.DxfReferenceStoreSnapshot;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.approximation.DxfConversionCause;
import org.geocedg.common.importer.dxf.approximation.DxfConversionOffer;
import org.geocedg.common.importer.dxf.batch.DxfBatchEntity;
import org.geocedg.common.importer.dxf.batch.DxfBatchEstimate;
import org.geocedg.common.importer.dxf.batch.DxfBatchOptions;
import org.geocedg.common.importer.dxf.batch.DxfBatchOutcome;
import org.geocedg.common.importer.dxf.batch.DxfBatchTolerance;
import org.geocedg.common.kernel.bspline.BSplineApproximationProvenance;
import org.geocedg.common.math.bspline.BSplineFitResult;

/**
 * Swing projections of the DXF batch import ({@code cedg-dxf-batch-import/v1} section 16):
 * mode and options, estimate and acceptance (DB-32), the application-modal progress dialog with
 * Cancel (Escape and the close button are a Cancel, never a hide, section 12.11) and the
 * result. Texts come from the product profile. Thin by design: the behaviour lives in
 * {@link GeoCeDGDxfBatchController}.
 */
final class GeoCeDGDxfBatchDialogs implements GeoCeDGDxfBatchController.Ui {

	/** The production ports. */
	static final GeoCeDGDxfBatchDialogs SWING = new GeoCeDGDxfBatchDialogs();

	private GeoCeDGDxfBatchDialogs() {
	}

	/**
	 * Mode choice of the existing "Import DXF reference..." flow (DB-13), references only
	 * preselected, with the options of section 6.2.
	 *
	 * @param app document
	 * @param report the read file
	 * @return the options, or null when cancelled
	 */
	static @CheckForNull DxfBatchOptions askOptions(AppGeoCeDG app, DxfImportReport report) {
		DxfBatchOptions defaults = DxfBatchOptions.defaults();
		JPanel panel = new JPanel(new GridLayout(0, 1, 2, 2));
		JRadioButton referencesOnly = new JRadioButton(
				app.layerText("DxfBatch.Mode.ReferencesOnly"), true);
		JRadioButton constructions = new JRadioButton(app.layerText("DxfBatch.Mode.Constructions"));
		ButtonGroup modes = new ButtonGroup();
		modes.add(referencesOnly);
		modes.add(constructions);
		JCheckBox approximation = new JCheckBox(app.layerText("DxfBatch.Option.Approximation"),
				defaults.approximation());
		JTextField degree = new JTextField(String.valueOf(defaults.degree()), 4);
		JTextField pointLimit = new JTextField(String.valueOf(defaults.pointLimit()), 5);
		JRadioButton relative = new JRadioButton(app.layerText("DxfBatch.Option.Relative"), true);
		JRadioButton absolute = new JRadioButton(app.layerText("DxfBatch.Option.Absolute"));
		ButtonGroup tolerances = new ButtonGroup();
		tolerances.add(relative);
		tolerances.add(absolute);
		JTextField factor = new JTextField(Double.toString(defaults.relativeFactor()), 10);
		JTextField epsilon = new JTextField("", 10);
		panel.add(referencesOnly);
		panel.add(constructions);
		panel.add(approximation);
		panel.add(row(app.layerText("DxfBatch.Option.Degree"), degree));
		panel.add(row(app.layerText("DxfBatch.Option.PointLimit"), pointLimit));
		panel.add(row(relative, factor));
		panel.add(row(absolute, epsilon));
		// section 16: a preview of the counts, of the range of the eps_r and of the resource
		// policy use, updated with every change of the options
		JTextArea preview = new JTextArea(5, 56);
		preview.setEditable(false);
		preview.setLineWrap(true);
		preview.setWrapStyleWord(true);
		preview.setFont(app.getPlainFont());
		Runnable update = () -> {
			DxfBatchOptions shown = defaults.withMode(
					DxfBatchOptions.Mode.REFERENCES_AND_CONSTRUCTIONS);
			DxfConversionCause invalid;
			try {
				shown = shown.withApproximation(approximation.isSelected())
						.withDegree(Integer.parseInt(degree.getText().trim()))
						.withPointLimit(Integer.parseInt(pointLimit.getText().trim()));
				shown = relative.isSelected()
						? shown.withRelativeTolerance(Double.parseDouble(factor.getText().trim()))
						: shown.withAbsoluteTolerance(Double.parseDouble(epsilon.getText().trim()));
				invalid = shown.invalidCause();
			} catch (NumberFormatException exception) {
				invalid = DxfConversionCause.TOLERANCE_INVALID;
			}
			preview.setText(constructions.isSelected()
					? invalid == null ? optionsPreview(app, report, shown)
							: app.layerText("DxfBatch.Option.Invalid", invalid.name())
					: app.layerText("DxfBatch.Preview.ReferencesOnly", s(report.records().size()),
							s(report.rejected().size())));
		};
		DocumentListener changed = new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent event) {
				update.run();
			}

			@Override
			public void removeUpdate(DocumentEvent event) {
				update.run();
			}

			@Override
			public void changedUpdate(DocumentEvent event) {
				update.run();
			}
		};
		for (JTextField field : new JTextField[] {degree, pointLimit, factor, epsilon}) {
			field.getDocument().addDocumentListener(changed);
		}
		for (AbstractButton button : new AbstractButton[] {referencesOnly, constructions,
				approximation, relative, absolute}) {
			button.addItemListener(event -> update.run());
		}
		update.run();
		JPanel content = new JPanel(new BorderLayout(0, 8));
		content.add(panel, BorderLayout.CENTER);
		content.add(new JScrollPane(preview), BorderLayout.SOUTH);
		while (true) {
			int answer = JOptionPane.showConfirmDialog(app.getMainComponent(), content,
					app.layerText("DxfBatch.Mode.Title"), JOptionPane.OK_CANCEL_OPTION,
					JOptionPane.PLAIN_MESSAGE);
			if (answer != JOptionPane.OK_OPTION) {
				return null;
			}
			DxfBatchOptions chosen = defaults.withMode(constructions.isSelected()
					? DxfBatchOptions.Mode.REFERENCES_AND_CONSTRUCTIONS
					: DxfBatchOptions.Mode.REFERENCES_ONLY);
			if (chosen.mode() == DxfBatchOptions.Mode.REFERENCES_ONLY) {
				return chosen;
			}
			DxfConversionCause invalid;
			try {
				chosen = chosen.withApproximation(approximation.isSelected())
						.withDegree(Integer.parseInt(degree.getText().trim()))
						.withPointLimit(Integer.parseInt(pointLimit.getText().trim()));
				chosen = relative.isSelected()
						? chosen.withRelativeTolerance(Double.parseDouble(factor.getText().trim()))
						: chosen.withAbsoluteTolerance(
								Double.parseDouble(epsilon.getText().trim()));
				invalid = chosen.invalidCause();
			} catch (NumberFormatException exception) {
				invalid = DxfConversionCause.TOLERANCE_INVALID;
			}
			if (invalid == null) {
				return chosen;
			}
			JOptionPane.showMessageDialog(app.getMainComponent(),
					app.layerText("DxfBatch.Option.Invalid", invalid.name()),
					app.layerText("DxfBatch.Mode.Title"), JOptionPane.WARNING_MESSAGE);
		}
	}

	/**
	 * Section 16: the preview of the options dialog, from the read file only (nothing is
	 * computed or changed): the counts by predicted outcome, the range of the per-reference
	 * tolerances in model units and the use of the resource policy (the upper bound of the
	 * CeDG objects and the resulting document size, the reference store against its budget).
	 *
	 * @param app document
	 * @param report the read and transformed file
	 * @param options valid options of mode {@code REFERENCES_AND_CONSTRUCTIONS}
	 * @return the preview text
	 */
	static String optionsPreview(AppGeoCeDG app, DxfImportReport report, DxfBatchOptions options) {
		int conversions = 0;
		int approximations = 0;
		int kept = 0;
		long objects = 0;
		for (DxfSplineReference record : report.records()) {
			DxfConversionOffer offer = DxfConversionOffer.of(record);
			if (offer == DxfConversionOffer.CONVERT) {
				conversions++;
				objects += record.data().controlPointCount() + 4L;
			} else if (offer == DxfConversionOffer.APPROXIMATE && options.approximation()) {
				approximations++;
				objects += options.pointLimit() + 4L;
			} else {
				kept++;
			}
		}
		double[] range = toleranceRange(report, options);
		long document = app.getKernel().getConstruction().getGeoSetConstructionOrder().size();
		int stored = app.getDxfReferenceSession().size();
		StringBuilder text = new StringBuilder();
		text.append(app.layerText("DxfBatch.Preview.Counts", s(report.records().size()),
				s(report.rejected().size()), s(conversions), s(approximations), s(kept)))
				.append('\n');
		if (approximations > 0) {
			text.append(app.layerText("DxfBatch.Preview.Tolerances", format(range[0]),
					format(range[1]))).append('\n');
		}
		text.append(app.layerText("DxfBatch.Preview.Resources", s(objects), s(document + objects),
				s(stored + report.records().size()),
				s(app.referenceStorePolicy().maxReferences())));
		return text.toString();
	}

	private static JPanel row(String label, JComponent field) {
		return row(new JLabel(label), field);
	}

	private static JPanel row(JComponent label, JComponent field) {
		JPanel row = new JPanel(new BorderLayout(6, 0));
		row.add(label, BorderLayout.CENTER);
		row.add(field, BorderLayout.EAST);
		return row;
	}

	// ------------------------------------------------ estimate and acceptance (DB-32)

	@Override
	public boolean accept(AppGeoCeDG app, DxfBatchEstimate estimate, boolean again) {
		String text = again ? againText(app, estimate) + "\n\n" + estimateText(app, estimate, null)
				: estimateText(app, estimate, null);
		JTextArea area = new JTextArea(text, Math.min(16, 4 + text.split("\n").length), 64);
		area.setEditable(false);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setFont(app.getPlainFont());
		String go = app.layerText(again ? "DxfBatch.Continue" : "DxfBatch.Import");
		String cancel = app.layerText("DxfBatch.Cancel");
		Object[] options = {go, cancel};
		int answer = JOptionPane.showOptionDialog(app.getMainComponent(), new JScrollPane(area),
				app.layerText("DxfBatch.Estimate.Title"), JOptionPane.DEFAULT_OPTION,
				again ? JOptionPane.WARNING_MESSAGE : JOptionPane.QUESTION_MESSAGE, null, options,
				cancel);
		return answer == 0;
	}

	/**
	 * Why the user is asked again (DB-32, I1 item S5): during the confirmation, the projected
	 * duration of the confirmation against the bound the user accepted; after the preparation,
	 * the refined estimate exceeding the accepted one.
	 *
	 * @param app document (texts)
	 * @param estimate the later estimate
	 * @return the reason
	 */
	static String againText(AppGeoCeDG app, DxfBatchEstimate estimate) {
		if (!Double.isNaN(estimate.projectedSeconds())) {
			return app.layerText("DxfBatch.Estimate.Again.Confirmation",
					format(estimate.projectedSeconds()),
					format(estimate.previousHighSeconds()));
		}
		return app.layerText("DxfBatch.Estimate.Again.Exact");
	}

	/**
	 * The contents of the acceptance state of section 5.3 (DB-32).
	 *
	 * @param app document (texts)
	 * @param estimate estimate
	 * @param report the read file (tolerance range), or null
	 * @return the text
	 */
	static String estimateText(AppGeoCeDG app, DxfBatchEstimate estimate,
			@CheckForNull DxfImportReport report) {
		DxfBatchEstimate.Counts c = estimate.counts();
		StringBuilder text = new StringBuilder();
		text.append(app.layerText("DxfBatch.Estimate.References", s(c.admittedCount()),
				s(c.notAdmittedCount()))).append('\n');
		text.append(app.layerText("DxfBatch.Estimate.Conversions", s(c.conversionCount())))
				.append('\n');
		text.append(app.layerText("DxfBatch.Estimate.Approximations", s(c.approximationCount()),
				format(c.toleranceLow()), format(c.toleranceHigh()))).append('\n');
		text.append(app.layerText("DxfBatch.Estimate.Kept", s(c.keptCount()))).append('\n');
		text.append(app.layerText("DxfBatch.Estimate.Objects", s(c.batchObjectCount()),
				s(c.documentObjectCount()))).append('\n');
		text.append(app.layerText("DxfBatch.Estimate.UndoRedo",
				format(estimate.undoRedoSeconds()))).append('\n');
		text.append(app.layerText("DxfBatch.Estimate.Duration", format(estimate.lowSeconds()),
				format(estimate.highSeconds()))).append('\n');
		if (estimate.isApproximationTimeUnpredictable()) {
			text.append(app.layerText("DxfBatch.Estimate.Unpredictable")).append('\n');
		}
		if (estimate.memoryWarning()) {
			text.append(app.layerText("DxfBatch.Estimate.Memory",
					s(estimate.predictedPeakBytes() >> 20), s(estimate.availableBytes() >> 20)))
					.append('\n');
		}
		text.append(app.layerText("DxfBatch.Estimate.Guarantees"));
		return text.toString();
	}

	private static String s(long value) {
		return Long.toString(value);
	}

	private static String format(double value) {
		if (!Double.isFinite(value)) {
			return "-";
		}
		return String.format(Locale.ROOT, value >= 100 || value == 0 ? "%.0f" : "%.3g", value);
	}

	/**
	 * Range of the per-reference tolerances of the predicted approximations (section 6.3).
	 *
	 * @param report the read file
	 * @param options options
	 * @return {low, high}, NaN when no approximation is predicted
	 */
	static double[] toleranceRange(DxfImportReport report, DxfBatchOptions options) {
		double low = Double.POSITIVE_INFINITY;
		double high = Double.NEGATIVE_INFINITY;
		if (options.approximation()) {
			for (DxfSplineReference record : report.records()) {
				if (DxfConversionOffer.of(record) == DxfConversionOffer.APPROXIMATE) {
					DxfBatchTolerance tolerance = DxfBatchTolerance.of(record.data(), options);
					if (tolerance.failure() == null) {
						low = Math.min(low, tolerance.tolerance());
						high = Math.max(high, tolerance.tolerance());
					}
				}
			}
		}
		return low > high ? new double[] {Double.NaN, Double.NaN} : new double[] {low, high};
	}

	// ------------------------------------------------ progress

	@Override
	public GeoCeDGDxfBatchController.Progress open(AppGeoCeDG app,
			GeoCeDGDxfBatchController controller) {
		JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(app.getMainComponent()),
				app.layerText("DxfBatch.Title"), Dialog.ModalityType.APPLICATION_MODAL);
		dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		JLabel label = new JLabel(app.layerText("DxfBatch.Processing"));
		JProgressBar bar = new JProgressBar();
		bar.setIndeterminate(true);
		JButton cancel = new JButton(app.layerText("DxfBatch.Cancel"));
		cancel.addActionListener(event -> controller.requestCancel());
		// Cancel is removed during the final phase and the restoration (the button is disabled
		// and cancels nothing), but a click on it is still answered (section 5.3, BT-7): the
		// controller replies 'finalizing / finished; use Undo'. A disabled button receives the
		// mouse events but fires no action (second review of the gate, N1).
		cancel.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent event) {
				if (!cancel.isEnabled()) {
					controller.requestCancel();
				}
			}
		});
		JPanel panel = new JPanel(new BorderLayout(8, 8));
		panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		panel.add(label, BorderLayout.NORTH);
		panel.add(bar, BorderLayout.CENTER);
		panel.add(cancel, BorderLayout.SOUTH);
		dialog.setContentPane(panel);
		// Escape and the close button are a Cancel, never a hide (section 12.11)
		panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
				KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "dxf-batch-cancel");
		panel.getActionMap().put("dxf-batch-cancel", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent event) {
				controller.requestCancel();
			}
		});
		dialog.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent event) {
				controller.requestCancel();
			}
		});
		dialog.setSize(560, 150);
		dialog.setLocationRelativeTo(app.getMainComponent());
		boolean[] closed = new boolean[1];
		SwingUtilities.invokeLater(() -> {
			if (!closed[0]) {
				dialog.setVisible(true);
			}
		});
		double[] remaining = {Double.NaN};
		return new GeoCeDGDxfBatchController.Progress() {
			@Override
			public void remaining(double seconds) {
				remaining[0] = seconds;
			}

			@Override
			public void show(GeoCeDGDxfBatchController.State state, int done, int total) {
				label.setText(state == GeoCeDGDxfBatchController.State.CONFIRMING
						? confirmingText(app, done, total, remaining[0])
						: progressText(app, state, done, total));
				bar.setIndeterminate(total <= 0);
				if (total > 0) {
					bar.setMaximum(total);
					bar.setValue(done);
				}
				cancel.setEnabled(state != GeoCeDGDxfBatchController.State.RESTORING
						&& state != GeoCeDGDxfBatchController.State.FINALIZING);
				if (state == GeoCeDGDxfBatchController.State.RESTORING
						|| state == GeoCeDGDxfBatchController.State.FINALIZING) {
					// repainted before the restoration or the final phase starts
					panel.paintImmediately(panel.getBounds());
				}
			}

			@Override
			public void close() {
				closed[0] = true;
				dialog.dispose();
			}
		};
	}

	/**
	 * @param app document (texts)
	 * @param state state
	 * @param done done
	 * @param total total
	 * @return the progress text of section 5.3
	 */
	static String progressText(AppGeoCeDG app, GeoCeDGDxfBatchController.State state, int done,
			int total) {
		return switch (state) {
		case PREPARING -> app.layerText("DxfBatch.Preparing", s(done), s(total));
		case CONFIRMING -> app.layerText("DxfBatch.Confirming", s(done), s(total));
		case FINALIZING -> app.layerText("DxfBatch.Finalizing");
		case RESTORING -> app.layerText("DxfBatch.Restoring");
		case AWAITING_ACCEPTANCE -> app.layerText("DxfBatch.Estimate.Title");
		default -> total > 0 ? app.layerText("DxfBatch.Processing")
				: app.layerText("DxfBatch.Recovery");
		};
	}

	/**
	 * Section 5.3 {@code CONFIRMING}: "Import in progress - provisional changes", the progress
	 * and the remaining-time estimate (an estimate, never a guarantee).
	 *
	 * @param app document (texts)
	 * @param done entities confirmed
	 * @param total entities to confirm
	 * @param remainingSeconds projected remaining seconds, NaN when not yet measured
	 * @return the progress text
	 */
	static String confirmingText(AppGeoCeDG app, int done, int total, double remainingSeconds) {
		String text = progressText(app, GeoCeDGDxfBatchController.State.CONFIRMING, done, total);
		return Double.isFinite(remainingSeconds) ? text + " \u2014 " + app.layerText(
				"DxfBatch.Confirming.Remaining", format(remainingSeconds)) : text;
	}

	// ------------------------------------------------ result

	/**
	 * Section 16: the summary per outcome, with Details..., Open reference manager and Close;
	 * a batch refused for memory also offers the references-only import (section 15.2).
	 */
	@Override
	public void result(AppGeoCeDG app, GeoCeDGDxfBatchController controller) {
		String title = app.layerText("DxfBatch.Title");
		String text = summary(app, controller);
		String details = details(app, controller);
		Runnable referencesOnly = controller.referencesOnlyOffer();
		String detailsLabel = app.layerText("DxfReference.Inspect");
		String referencesOnlyLabel = app.layerText("DxfBatch.Result.ImportReferencesOnly");
		String managerLabel = app.layerText("DxfBatch.Result.OpenManager");
		String closeLabel = app.layerText("DxfReference.Close");
		Object[] options = referencesOnly == null
				? new Object[] {detailsLabel, managerLabel, closeLabel}
				: new Object[] {detailsLabel, referencesOnlyLabel, managerLabel, closeLabel};
		while (true) {
			JTextArea area = new JTextArea(text, Math.min(14, Math.max(3,
					text.split("\n").length + 1)), 64);
			area.setEditable(false);
			area.setLineWrap(true);
			area.setWrapStyleWord(true);
			area.setFont(app.getPlainFont());
			int answer = JOptionPane.showOptionDialog(app.getMainComponent(),
					new JScrollPane(area), title, JOptionPane.DEFAULT_OPTION,
					controller.state() == GeoCeDGDxfBatchController.State.COMPLETED
							? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE,
					null, options, closeLabel);
			Object chosen = answer < 0 ? closeLabel : options[answer];
			if (chosen == detailsLabel) {
				GeoCeDGDxfReferenceDialogs.showText(app,
						title + " - " + app.layerText("DxfReference.DetailsTitle"), details);
				continue;
			}
			if (chosen == referencesOnlyLabel) {
				referencesOnly.run();
			} else if (chosen == managerLabel) {
				GeoCeDGDxfReferenceDialogs.openManager(app);
			}
			return;
		}
	}

	@Override
	public void notice(AppGeoCeDG app, String text) {
		JOptionPane.showMessageDialog(app.getMainComponent(), text,
				app.layerText("DxfBatch.Title"), JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * @param app document (texts)
	 * @param controller terminal batch
	 * @return the compact result (section 14); a refusal above a hard or memory limit states
	 *         the counts and the offer "references only" or a split of the file (section 15.2)
	 */
	static String summary(AppGeoCeDG app, GeoCeDGDxfBatchController controller) {
		StringBuilder text = new StringBuilder(head(app, controller));
		if (controller.state() == GeoCeDGDxfBatchController.State.REFUSED) {
			if (controller.refusedForPlayback()) {
				// author decision 2.1 of 2026-12-01: say how to retry
				text.append('\n').append(app.layerText("DxfBatch.Refused.Playback"));
			}
			DxfBatchEstimate refused = controller.refusedEstimate();
			if (refused != null) {
				DxfBatchEstimate.Counts c = refused.counts();
				text.append('\n').append(app.layerText("DxfBatch.Refused.Memory",
						s(c.admittedCount()), s(c.batchObjectCount()),
						s(c.documentObjectCount()), s(refused.predictedPeakBytes() >> 20),
						s(refused.availableBytes() >> 20)));
				text.append('\n').append(app.layerText("DxfBatch.Refused.Offer.ReferencesOnly"));
			}
			DxfReferenceStoreException rejection = controller.storeRejection();
			if (rejection != null) {
				text.append('\n').append(GeoCeDGDxfReferenceText.importRejected(app,
						controller.importReport(), rejection));
				text.append('\n').append(app.layerText("DxfBatch.Refused.Offer.Split"));
			}
			return text.toString();
		}
		if (controller.state() != GeoCeDGDxfBatchController.State.COMPLETED) {
			return text.toString();
		}
		int[] counts = outcomeCounts(controller);
		text.append('\n').append(app.layerText("DxfBatch.Result.Counts", s(counts[0]),
				s(counts[1]), s(counts[2]), s(controller.importReport().rejected().size())));
		// section 7: equal data digests produce only the notice SAME_DATA_AS_REFERENCE
		DxfReferenceStoreSnapshot before = controller.storeBefore();
		if (before != null) {
			text.append(GeoCeDGDxfReferenceText.sameDataNotices(app, before,
					controller.addedReferences()));
		}
		return text.toString();
	}

	private static String head(AppGeoCeDG app, GeoCeDGDxfBatchController controller) {
		String cause = controller.cause() == null ? "" : controller.cause().name();
		return switch (controller.state()) {
		case COMPLETED -> controller.cause() == null
				? app.layerText("DxfBatch.Result.Completed")
				: app.layerText("DxfBatch.Result.CompletedWithError", cause);
		case CANCELLED -> app.layerText("DxfBatch.Result.Cancelled");
		case REFUSED -> app.layerText("DxfBatch.Result.Refused", cause);
		default -> "BATCH_RESTORATION_FAILED".equals(cause)
				? app.layerText("DxfBatch.Result.Serious", cause)
				: app.layerText("DxfBatch.Result.RolledBack", cause);
		};
	}

	/** @return {converted, approximated, kept as references} */
	private static int[] outcomeCounts(GeoCeDGDxfBatchController controller) {
		int[] counts = new int[3];
		for (DxfBatchEntity entity : controller.entities()) {
			if (entity.outcome() == DxfBatchOutcome.CONVERTED) {
				counts[0]++;
			} else if (entity.outcome() == DxfBatchOutcome.APPROXIMATED) {
				counts[1]++;
			} else {
				counts[2]++;
			}
		}
		return counts;
	}

	/**
	 * Section 14: the one summary line of the batch in the A-DXF1 session report.
	 *
	 * @param app document (texts)
	 * @param controller terminal batch
	 * @return the line
	 */
	static String sessionLine(AppGeoCeDG app, GeoCeDGDxfBatchController controller) {
		int[] counts = outcomeCounts(controller);
		return app.layerText("DxfBatch.Session.Line",
				controller.importReport().file().fileBaseName(),
				head(app, controller).replace('\n', ' '), s(counts[0]), s(counts[1]),
				s(counts[2]));
	}

	/**
	 * @param app document (texts)
	 * @param controller terminal batch
	 * @return the details of section 14 in the language of the document: the aggregate
	 *         (provenance and import report, mode and parameters, counts by outcome and cause,
	 *         terminal state and cause, elapsed time per step) and every entity; a measure is
	 *         an estimate, never "certified"
	 */
	static String details(AppGeoCeDG app, GeoCeDGDxfBatchController controller) {
		StringBuilder text = new StringBuilder();
		DxfBatchOptions options = controller.options();
		text.append(app.layerText("DxfBatch.Report.Terminal", head(app, controller),
				controller.state().name(),
				controller.cause() == null ? "-" : controller.cause().name())).append('\n');
		if (controller.detail() != null) {
			text.append(app.layerText("DxfBatch.Report.Detail", controller.detail()))
					.append('\n');
		}
		text.append(app.layerText("DxfBatch.Report.Options",
				app.layerText(options.mode() == DxfBatchOptions.Mode.REFERENCES_ONLY
						? "DxfBatch.Mode.ReferencesOnly" : "DxfBatch.Mode.Constructions"),
				app.layerText(options.approximation() ? "DxfBatch.Report.On"
						: "DxfBatch.Report.Off"),
				s(options.degree()), s(options.pointLimit()),
				options.toleranceMode() == DxfBatchOptions.ToleranceMode.RELATIVE
						? app.layerText("DxfBatch.Report.Tolerance.Relative",
								Double.toString(options.relativeFactor()))
						: app.layerText("DxfBatch.Report.Tolerance.Absolute",
								Double.toString(options.absoluteTolerance())))).append('\n');
		Map<DxfBatchOutcome, Integer> byOutcome = new EnumMap<>(DxfBatchOutcome.class);
		Map<String, Integer> byCause = new TreeMap<>();
		for (DxfBatchEntity entity : controller.entities()) {
			if (entity.outcome() != null) {
				byOutcome.merge(entity.outcome(), 1, Integer::sum);
			}
			if (entity.cause() != null) {
				byCause.merge(entity.cause().name(), 1, Integer::sum);
			}
		}
		StringBuilder outcomes = new StringBuilder();
		for (Map.Entry<DxfBatchOutcome, Integer> entry : byOutcome.entrySet()) {
			outcomes.append(outcomes.length() == 0 ? "" : "; ")
					.append(app.layerText("DxfBatch.Outcome." + entry.getKey().name()))
					.append(": ").append(entry.getValue());
		}
		StringBuilder causes = new StringBuilder();
		for (Map.Entry<String, Integer> entry : byCause.entrySet()) {
			causes.append(causes.length() == 0 ? "" : "; ").append(entry.getKey()).append(": ")
					.append(entry.getValue());
		}
		text.append(app.layerText("DxfBatch.Report.Outcomes",
				outcomes.length() == 0 ? "-" : outcomes.toString(),
				s(controller.importReport().rejected().size()))).append('\n');
		text.append(app.layerText("DxfBatch.Report.Causes",
				causes.length() == 0 ? "-" : causes.toString())).append('\n');
		text.append(app.layerText("DxfBatch.Report.Elapsed", s(controller.elapsedMillis())))
				.append('\n');
		for (String line : controller.timings()) {
			String[] part = line.split("\\|");
			text.append("  ").append(app.layerText("DxfBatch.Report.Step",
					app.layerText("DxfBatch.Step." + part[0]), part[1], part[3], part[2]))
					.append('\n');
		}
		for (DxfBatchEntity entity : controller.entities()) {
			text.append('\n').append(entityDetails(app, entity));
		}
		text.append('\n').append(app.layerText("DxfBatch.Report.Import")).append('\n')
				.append(GeoCeDGDxfReferenceText.report(app, controller.importReport()));
		return text.toString();
	}

	private static String entityDetails(AppGeoCeDG app, DxfBatchEntity entity) {
		StringBuilder text = new StringBuilder();
		DxfStoredReference stored = entity.stored();
		text.append(app.layerText("DxfBatch.Report.Entity", s(entity.ordinal()),
				stored.reference().handle(), stored.reference().layer(),
				entity.outcome() == null ? "-"
						: app.layerText("DxfBatch.Outcome." + entity.outcome().name())))
				.append('\n');
		text.append("  ").append(app.layerText("DxfBatch.Report.Reference", stored.id().hex(),
				GeoCeDGDxfReferenceText.displayName(stored))).append('\n');
		if (entity.cause() != null) {
			text.append("  ").append(app.layerText("DxfConversion.Report.Cause",
					entity.cause().name(), entity.cause().category().name())).append('\n');
		}
		if (entity.curveLabel() == null) {
			return text.toString();
		}
		BSplineFitResult fit = entity.fit();
		BSplineApproximationProvenance.Operation operation = fit == null
				? BSplineApproximationProvenance.Operation.EXACT_CONVERSION
				: BSplineApproximationProvenance.Operation.APPROXIMATION;
		text.append("  ").append(app.layerText("DxfBatch.Report.Construction",
				entity.curveLabel())).append('\n');
		text.append("  ").append(app.layerText("DxfConversion.Report.Operation",
				operation.name(), operation.method())).append('\n');
		if (fit == null) {
			text.append("  ").append(app.layerText("DxfConversion.Report.NegativeZeros",
					s(entity.negativeZeros()))).append('\n');
			return text.toString();
		}
		text.append("  ").append(app.layerText("DxfBatch.Report.Tolerance",
				Double.toString(entity.tolerance()), Boolean.toString(entity.floorDecides())))
				.append('\n');
		text.append("  ").append(app.layerText("DxfConversion.Report.Parameters",
				s(fit.degree()), s(fit.controlPoints()), s(fit.pointLimit()), s(fit.rounds()),
				Double.toString(fit.tolerance()))).append('\n');
		text.append("  ").append(app.layerText("DxfConversion.Report.Measures",
				Double.toString(fit.residualMax()), Double.toString(fit.residualRms()),
				Double.toString(fit.errorEstimate()), Double.toString(fit.conditionEstimate()),
				"NOT_COMPUTED")).append('\n');
		return text.toString();
	}
}
