package energy;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** Shows what would be saved by using equipment for fewer hours. Nothing is changed. */
public class SavingsPanel extends JPanel {
	private static final long serialVersionUID = 1L;
	private static final String ALL = "All equipment";

	private transient Lab lab;
	private transient EnergyCalculator calculator;

	private JComboBox<String> typeBox = new JComboBox<>();
	private JTextField hoursField = new JTextField("2", 5);
	private JTextArea result = new JTextArea();

	public SavingsPanel(Lab lab, EnergyCalculator calculator) {
		super(new BorderLayout(0, 8));
		this.lab = lab;
		this.calculator = calculator;
		setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

		JButton button = new JButton("Calculate savings");
		button.addActionListener(e -> calculate());

		JPanel inputs = new JPanel(new FlowLayout(FlowLayout.LEFT));
		inputs.add(new JLabel("Equipment:"));
		inputs.add(typeBox);
		inputs.add(new JLabel("Hours less per day:"));
		inputs.add(hoursField);
		inputs.add(button);

		result.setEditable(false);
		add(inputs, BorderLayout.NORTH);
		add(new JScrollPane(result), BorderLayout.CENTER);
		refresh();
	}

	/** Reloads the list of types and clears the old answer. */
	public void refresh() {
		typeBox.removeAllItems();
		typeBox.addItem(ALL);
		for (int i = 0; i < lab.getTypeCount(); i++) {
			typeBox.addItem(lab.getType(i).getName());
		}
		result.setText("");
	}

	private void calculate() {
		double hours;
		try {
			hours = Double.parseDouble(hoursField.getText().trim());
		} catch (NumberFormatException e) {
			hours = -1;
		}
		if (!(hours > 0 && hours <= 24)) {
			result.setText("Enter the hours as a number above 0 and at most 24.");
		} else if (!lab.getSettings().isComplete()) {
			result.setText("Save the settings first.");
		} else {
			int index = lab.indexOfType((String) typeBox.getSelectedItem());
			EquipmentType type = typeBox.getSelectedIndex() == 0 ? null : lab.getType(index);
			result.setText(calculator.savingsText(lab, type, hours));
		}
	}
}
