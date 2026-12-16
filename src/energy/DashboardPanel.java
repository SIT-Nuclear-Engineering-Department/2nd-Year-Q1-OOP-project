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

	/** Reads the current data again. */
	public void refresh() {
		double total = calculator.totalDailyEnergy(lab);
		boolean daysSet = lab.getSettings().getDaysPerMonth() > 0;
		boolean settingsSet = lab.getSettings().isComplete();

		daily.setText(String.format("%,.2f kWh", total));
		monthly.setText(daysSet ? String.format("%,.2f kWh", calculator.monthlyEnergy(total)) : "Set days");
		monthlyCost.setText(settingsSet
				? String.format("ETB %,.2f", calculator.cost(calculator.monthlyEnergy(total)))
				: "Set settings");

		int devices = 0;
		for (int i = 0; i < lab.getCount(); i++) {
			devices += lab.getEquipment(i).getQuantity();
		}
		items.setText(lab.getCount() + " records, " + devices + " units");

		EquipmentType[] ranked = calculator.rankedTypes(lab);
		String[] names = new String[ranked.length];
		double[] values = new double[ranked.length];
		for (int i = 0; i < ranked.length; i++) {
			names[i] = ranked[i].getName();
			values[i] = calculator.typeDailyEnergy(lab, ranked[i]);
		}
		chart.setData(names, values);

		String text = calculator.warnings(lab);
		warnings.setText(text.isEmpty() ? "No warnings." : text);
		warnings.setCaretPosition(0);
	}
