package energy;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/** An overview: four key figures, a chart by equipment type and the warnings. */
public class DashboardPanel extends JPanel {
	private static final long serialVersionUID = 1L;

	private transient Lab lab;
	private transient EnergyCalculator calculator;

	private JLabel daily = figure();
	private JLabel monthly = figure();
	private JLabel monthlyCost = figure();
	private JLabel items = figure();
	private BarChart chart = new BarChart();
	private JTextArea warnings = new JTextArea(6, 40);

	public DashboardPanel(Lab lab, EnergyCalculator calculator) {
		super(new BorderLayout(0, 10));
		this.lab = lab;
		this.calculator = calculator;
		JPanel figures = new JPanel(new GridLayout(1, 4, 10, 0));
		figures.add(card("Daily energy", daily));
		figures.add(card("Monthly energy", monthly));
		figures.add(card("Monthly cost", monthlyCost));
		figures.add(card("Equipment items", items));

		warnings.setEditable(false);
		JPanel chartBox = titled("Daily kWh by equipment type", chart);
		JPanel warningBox = titled("Warnings", new JScrollPane(warnings));

		add(figures, BorderLayout.NORTH);
		add(chartBox, BorderLayout.CENTER);
		add(warningBox, BorderLayout.SOUTH);
		refresh();
	}
