/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.GridLayout;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;

import javax.annotation.CheckForNull;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import org.geocedg.common.importer.dxf.DxfStoredReference;
import org.geocedg.common.importer.dxf.approximation.DxfConversionResult;
import org.geocedg.common.importer.dxf.approximation.DxfConversionSessionReport;
import org.geocedg.common.importer.dxf.approximation.DxfReferenceConversionService;
import org.geocedg.common.math.bspline.BSplineData;
import org.geocedg.common.math.bspline.BSplineFitMonitor;
import org.geocedg.common.math.bspline.BSplineFitResult;
import org.geocedg.common.math.bspline.BSplineParamLsq;
import org.geocedg.common.math.bspline.BSplineParamLsqConstants;

/**
 * PRE-G9B-MAINT-A-DXF1 controller of the conversion and approximation of stored DXF
 * references in the Desktop product ({@code dxf-spline-approximation.md} sections 9, 13 and
 * 14): "Convert to B-spline", "Approximate..." with its dialog (degree, tolerance with its
 * visible editable proposal and floor notice, point limit), progress and cancellation off the
 * event thread, the immediate result with Details, and the in-memory session report of the
 * document. The creation itself is done by {@link DxfReferenceConversionService} on the event
 * thread after the pure computation. Ports replace the Swing projections in tests.
 */
final class GeoCeDGDxfConversion {

	/** Parameters chosen in the dialog. */
	static final class Parameters {
		final int degree;
		final double tolerance;
		final int pointLimit;

		Parameters(int degree, double tolerance, int pointLimit) {
			this.degree = degree;
			this.tolerance = tolerance;
			this.pointLimit = pointLimit;
		}
	}

	/** The dialog proposal of section 8 (author decision AX-D6). */
	static final class Proposal {
		final double tolerance;
		final double floor;
		final boolean floorDecides;

		Proposal(double tolerance, double floor, boolean floorDecides) {
			this.tolerance = tolerance;
			this.floor = floor;
			this.floorDecides = floorDecides;
		}

		/** @return whether a usable proposal exists (positive and finite) */
		boolean isAvailable() {
			return tolerance > 0 && Double.isFinite(tolerance);
		}
	}

	/** Asks the parameters; null when the user cancels. */
	interface ParametersPort {
		@CheckForNull Parameters ask(AppGeoCeDG app, DxfStoredReference stored,
				Proposal proposal);
	}

	/** Runs the pure computation with progress and cancellation; returns its result. */
	interface ProgressPort {
		BSplineFitResult run(AppGeoCeDG app, Function<BSplineFitMonitor, BSplineFitResult> job);
	}

	/** Shows a compact text with optional details. */
	interface MessagePort {
		void show(AppGeoCeDG app, String title, String text, @CheckForNull String details);
	}

	private final AppGeoCeDG app;
	private final DxfConversionSessionReport report = new DxfConversionSessionReport();
	private ParametersPort parameters = GeoCeDGDxfConversion::askParameters;
	private ProgressPort progress = GeoCeDGDxfConversion::runWithProgress;
	private MessagePort messages = GeoCeDGDxfReferenceDialogs::showText;

	GeoCeDGDxfConversion(AppGeoCeDG app) {
		this.app = Objects.requireNonNull(app, "app");
	}

	/** Test seam: replaces the Swing projections. */
	void setPorts(ParametersPort parametersPort, ProgressPort progressPort,
			MessagePort messagePort) {
		parameters = Objects.requireNonNull(parametersPort, "parametersPort");
		progress = Objects.requireNonNull(progressPort, "progressPort");
		messages = Objects.requireNonNull(messagePort, "messagePort");
	}

	/** @return session report of the open document (in memory only) */
	DxfConversionSessionReport getReport() {
		return report;
	}

	/** Discards the session report (document transition). */
	void clear() {
		report.clear();
	}

	private DxfReferenceConversionService service() {
		return new DxfReferenceConversionService(app.getKernel(),
				app.getDxfReferenceSession(), report,
				DxfReferenceConversionService.CreationHook.NONE);
	}

	/**
	 * "Convert to B-spline" for one reference; on the event thread.
	 *
	 * @param stored reference chosen in the manager
	 * @return the result shown to the user
	 */
	DxfConversionResult convert(DxfStoredReference stored) {
		return show(service().convert(stored.id()));
	}

	/**
	 * "Approximate..." for one reference; on the event thread. The computation runs through
	 * the progress port, the creation back on the calling thread.
	 *
	 * @param stored reference chosen in the manager
	 * @return the result shown to the user, or null when the dialog was cancelled
	 */
	@CheckForNull DxfConversionResult approximate(DxfStoredReference stored) {
		DxfReferenceConversionService service = service();
		DxfReferenceConversionService.Prepared prepared = service.prepareApproximation(
				stored.id());
		if (prepared.getFailure() != null) {
			return show(prepared.getFailure());
		}
		BSplineData data = prepared.getStored().reference().data();
		BSplineParamLsqConstants constants = BSplineParamLsqConstants.V1;
		Proposal proposal = new Proposal(BSplineParamLsq.proposedTolerance(data, constants),
				BSplineParamLsq.numericalFloor(data, constants),
				BSplineParamLsq.floorDecidesProposal(data, constants));
		Parameters chosen = parameters.ask(app, prepared.getStored(), proposal);
		if (chosen == null) {
			return null;
		}
		BSplineFitResult fit = progress.run(app, monitor -> DxfReferenceConversionService
				.compute(prepared.getStored().reference(), chosen.degree, chosen.tolerance,
						chosen.pointLimit, monitor));
		return show(service.completeApproximation(stored.id(), fit));
	}

	/** Shows the session report of the document. */
	void showReport() {
		messages.show(app, app.layerText("DxfConversion.SessionReport"),
				GeoCeDGDxfConversionText.sessionReportItems(app, report.items()), null);
	}

	private DxfConversionResult show(DxfConversionResult result) {
		messages.show(app, app.layerText("DxfReference.Title"),
				GeoCeDGDxfConversionText.resultLine(app, result),
				GeoCeDGDxfConversionText.resultDetails(app, result));
		return result;
	}

	// ------------------------------------------------------------------ Swing projections

	private static @CheckForNull Parameters askParameters(AppGeoCeDG app,
			DxfStoredReference stored, Proposal proposal) {
		BSplineParamLsqConstants constants = BSplineParamLsqConstants.V1;
		JSpinner degree = new JSpinner(new SpinnerNumberModel(constants.defaultDegree(),
				BSplineParamLsqConstants.MIN_DEGREE, BSplineParamLsqConstants.MAX_DEGREE, 1));
		JTextField tolerance = new JTextField(proposal.isAvailable()
				? Double.toString(proposal.tolerance) : "", 18);
		JSpinner pointLimit = new JSpinner(new SpinnerNumberModel(constants.defaultPointLimit(),
				BSplineParamLsqConstants.MIN_DEGREE + 1, BSplineParamLsqConstants.MAX_POINT_LIMIT,
				1));
		JPanel fields = new JPanel(new GridLayout(0, 2, 6, 4));
		fields.add(new JLabel(app.layerText("DxfConversion.Dialog.Degree")));
		fields.add(degree);
		fields.add(new JLabel(app.layerText("DxfConversion.Dialog.Tolerance")));
		fields.add(tolerance);
		fields.add(new JLabel(app.layerText("DxfConversion.Dialog.PointLimit")));
		fields.add(pointLimit);
		String note = proposal.isAvailable()
				? app.layerText("DxfConversion.Dialog.Proposal",
						Double.toString(proposal.tolerance))
				: app.layerText("DxfConversion.Dialog.NoProposal");
		if (proposal.floorDecides) {
			note += "\n" + app.layerText("DxfConversion.Dialog.FloorNotice",
					Double.toString(proposal.floor));
		}
		JTextArea noteArea = new JTextArea(note, 3, 48);
		noteArea.setEditable(false);
		noteArea.setLineWrap(true);
		noteArea.setWrapStyleWord(true);
		JPanel panel = new JPanel(new BorderLayout(6, 6));
		panel.add(new JLabel(GeoCeDGDxfReferenceText.displayName(stored)), BorderLayout.NORTH);
		panel.add(fields, BorderLayout.CENTER);
		panel.add(noteArea, BorderLayout.SOUTH);
		int answer = JOptionPane.showConfirmDialog(app.getMainComponent(), panel,
				app.layerText("DxfConversion.Dialog.Title"), JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE);
		if (answer != JOptionPane.OK_OPTION) {
			return null;
		}
		double epsilon;
		try {
			epsilon = Double.parseDouble(tolerance.getText().trim());
		} catch (NumberFormatException exception) {
			// an illegible tolerance is refused by the method as TOLERANCE_INVALID
			epsilon = Double.NaN;
		}
		return new Parameters((Integer) degree.getValue(), epsilon,
				(Integer) pointLimit.getValue());
	}

	private static BSplineFitResult runWithProgress(AppGeoCeDG app,
			Function<BSplineFitMonitor, BSplineFitResult> job) {
		AtomicBoolean cancelled = new AtomicBoolean();
		JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(app.getMainComponent()),
				app.layerText("DxfConversion.Progress.Title"),
				Dialog.ModalityType.APPLICATION_MODAL);
		JLabel status = new JLabel(app.layerText("DxfConversion.Progress.Title"));
		JProgressBar bar = new JProgressBar();
		bar.setIndeterminate(true);
		JButton cancel = new JButton(app.layerText("DxfConversion.Cancel"));
		cancel.addActionListener(event -> cancelled.set(true));
		final SwingWorker<BSplineFitResult, String> worker = new SwingWorker<>() {
			@Override
			protected BSplineFitResult doInBackground() {
				return job.apply(new BSplineFitMonitor() {
					@Override
					public boolean isCancelled() {
						return cancelled.get();
					}

					@Override
					public void roundCompleted(int round, int controlPoints, double indicator) {
						publish(app.layerText("DxfConversion.Progress.Round",
								Integer.toString(round), Integer.toString(controlPoints),
								Double.toString(indicator)));
					}
				});
			}

			@Override
			protected void process(List<String> chunks) {
				status.setText(chunks.get(chunks.size() - 1));
			}

			@Override
			protected void done() {
				dialog.dispose();
			}
		};
		JPanel content = new JPanel(new BorderLayout(6, 6));
		content.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		content.add(status, BorderLayout.NORTH);
		content.add(bar, BorderLayout.CENTER);
		content.add(cancel, BorderLayout.SOUTH);
		dialog.setContentPane(content);
		dialog.pack();
		dialog.setLocationRelativeTo(app.getMainComponent());
		worker.execute();
		if (!worker.isDone()) {
			dialog.setVisible(true);
		}
		try {
			return worker.get();
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("approximation interrupted", exception);
		} catch (ExecutionException exception) {
			throw new IllegalStateException("approximation failed", exception.getCause());
		}
	}
}
