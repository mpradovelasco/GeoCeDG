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
import java.util.Locale;

import javax.annotation.CheckForNull;
import javax.swing.AbstractAction;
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

import org.geocedg.common.importer.dxf.DxfImportReport;
import org.geocedg.common.importer.dxf.DxfSplineReference;
import org.geocedg.common.importer.dxf.approximation.DxfConversionCause;
import org.geocedg.common.importer.dxf.approximation.DxfConversionOffer;
import org.geocedg.common.importer.dxf.batch.DxfBatchEntity;
import org.geocedg.common.importer.dxf.batch.DxfBatchEstimate;
import org.geocedg.common.importer.dxf.batch.DxfBatchOptions;
import org.geocedg.common.importer.dxf.batch.DxfBatchOutcome;
import org.geocedg.common.importer.dxf.batch.DxfBatchTolerance;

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
		while (true) {
			int answer = JOptionPane.showConfirmDialog(app.getMainComponent(), panel,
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
		if (!Double.isNaN(estimate.projectedConfirmationSeconds())) {
			return app.layerText("DxfBatch.Estimate.Again.Confirmation",
					format(estimate.projectedConfirmationSeconds()),
					format(estimate.previousConfirmationHighSeconds()));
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
		return new GeoCeDGDxfBatchController.Progress() {
			@Override
			public void show(GeoCeDGDxfBatchController.State state, int done, int total) {
				label.setText(progressText(app, state, done, total));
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

	// ------------------------------------------------ result

	@Override
	public void result(AppGeoCeDG app, GeoCeDGDxfBatchController controller) {
		GeoCeDGDxfReferenceDialogs.showText(app, app.layerText("DxfBatch.Title"),
				summary(app, controller), details(app, controller));
	}

	@Override
	public void notice(AppGeoCeDG app, String text) {
		JOptionPane.showMessageDialog(app.getMainComponent(), text,
				app.layerText("DxfBatch.Title"), JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * @param app document (texts)
	 * @param controller terminal batch
	 * @return the compact result (section 14)
	 */
	static String summary(AppGeoCeDG app, GeoCeDGDxfBatchController controller) {
		String cause = controller.cause() == null ? "" : controller.cause().name();
		String head = switch (controller.state()) {
		case COMPLETED -> controller.cause() == null
				? app.layerText("DxfBatch.Result.Completed")
				: app.layerText("DxfBatch.Result.CompletedWithError", cause);
		case CANCELLED -> app.layerText("DxfBatch.Result.Cancelled");
		case REFUSED -> app.layerText("DxfBatch.Result.Refused", cause);
		default -> "BATCH_RESTORATION_FAILED".equals(cause)
				? app.layerText("DxfBatch.Result.Serious", cause)
				: app.layerText("DxfBatch.Result.RolledBack", cause);
		};
		int converted = 0;
		int approximated = 0;
		int kept = 0;
		for (DxfBatchEntity entity : controller.entities()) {
			if (entity.outcome() == DxfBatchOutcome.CONVERTED) {
				converted++;
			} else if (entity.outcome() == DxfBatchOutcome.APPROXIMATED) {
				approximated++;
			} else {
				kept++;
			}
		}
		if (controller.state() != GeoCeDGDxfBatchController.State.COMPLETED) {
			return head;
		}
		return head + "\n" + app.layerText("DxfBatch.Result.Counts", s(converted),
				s(approximated), s(kept),
				s(controller.importReport().rejected().size()));
	}

	/**
	 * @param app document (texts)
	 * @param controller terminal batch
	 * @return per-entity details (section 14); never "certified" for an estimate
	 */
	static String details(AppGeoCeDG app, GeoCeDGDxfBatchController controller) {
		StringBuilder text = new StringBuilder();
		text.append(controller.options()).append('\n');
		if (controller.detail() != null) {
			text.append(controller.detail()).append('\n');
		}
		for (DxfBatchEntity entity : controller.entities()) {
			text.append('#').append(entity.ordinal()).append(' ')
					.append(entity.stored().reference().handle()).append(' ')
					.append(entity.stored().reference().layer()).append(' ')
					.append(entity.outcome());
			if (entity.cause() != null) {
				text.append(' ').append(entity.cause());
			}
			if (entity.curveLabel() != null) {
				text.append(' ').append(entity.curveLabel());
			}
			if (entity.fit() != null && entity.fit().isSuccess()) {
				text.append(String.format(Locale.ROOT,
						" q=%d eps=%.6g floorDecides=%b rounds=%d points=%d residualMax=%.6g"
								+ " (SAMPLE_RESIDUAL) errorEstimate=%.6g (ESTIMATED)"
								+ " boundStatus=NOT_COMPUTED",
						entity.fit().degree(), entity.tolerance(), entity.floorDecides(),
						entity.fit().rounds(), entity.fit().controlPoints(),
						entity.fit().residualMax(), entity.fit().errorEstimate()));
			} else if (entity.negativeZeros() > 0) {
				text.append(" -0.0 replaced: ").append(entity.negativeZeros());
			}
			text.append('\n');
		}
		return text.toString();
	}
}
