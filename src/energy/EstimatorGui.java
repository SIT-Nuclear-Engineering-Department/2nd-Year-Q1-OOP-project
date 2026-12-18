package energy;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;

/** The window version of the estimator. It uses the same classes as the console version. */
public class EstimatorGui extends JFrame {
	private static final long serialVersionUID = 1L;
	private static final int TYPE_CAPACITY = 20;
	private static final int CAPACITY = 50;

	private DataStore store;
	private Lab lab;
	private EnergyCalculator calculator;

	private JTextField labNameField = new JTextField();
	private JTextField typeNameField = new JTextField(14);
	private JTextField typePowerField = new JTextField(6);
	private JComboBox<EquipmentType> typeBox = new JComboBox<>();

	private JTextField idField = new JTextField();
	private JTextField nameField = new JTextField();
	private JTextField powerField = new JTextField();
	private JTextField quantityField = new JTextField();
	private JTextField hoursField = new JTextField();
	private JTextField usageField = new JTextField("100");
	private JTextField searchField = new JTextField(14);
	private JTextField rateField = new JTextField(8);
	private JTextField daysField = new JTextField(4);

	private DefaultTableModel typeModel = readOnlyModel("Type", "Default power (W)");
	private JTable typeTable = new JTable(typeModel);
	private DefaultTableModel equipmentModel = readOnlyModel("ID", "Type", "Name", "Power (W)", "Quantity", "Hours/day",
			"Usage %");
	private DefaultTableModel reportModel = readOnlyModel("Equipment", "Share %", "Daily kWh", "Daily ETB",
			"Monthly kWh", "Monthly ETB", "Yearly kWh", "Yearly ETB");
	private JTable equipmentTable = new JTable(equipmentModel);

	private CardLayout cards = new CardLayout();
	private JPanel pages = new JPanel(cards);
	private JPanel menu = new JPanel(new GridLayout(0, 1, 0, 4));
	private JLabel pageTitle = new JLabel();
	private DashboardPanel dashboard;
	private SavingsPanel savings;

	private JLabel reportHeading = new JLabel(" ");
	private JTextArea summaryArea = new JTextArea(6, 40);
	private JLabel status = new JLabel();

	public EstimatorGui() {
		this(DataStore.DEFAULT_FILE);
	}

	public EstimatorGui(String dataFile) {
		super("Computer Lab Energy Usage Estimator");
		store = new DataStore(dataFile);
		lab = store.open(TYPE_CAPACITY, CAPACITY);
		calculator = new EnergyCalculator(lab.getSettings());
		showSettings();

		dashboard = new DashboardPanel(lab, calculator);
		savings = new SavingsPanel(lab, calculator);
		addPage("Dashboard", dashboard);
		addPage("Settings", buildSettingsTab());
		addPage("Equipment types", buildTypesTab());
		addPage("Equipment", buildEquipmentTab());
		addPage("Energy report", buildReportTab());
		addPage("Savings", savings);

		JPanel main = new JPanel(new BorderLayout(0, 14));
		main.setBackground(Theme.BACKGROUND);
		main.setBorder(BorderFactory.createEmptyBorder(18, 20, 10, 20));
		pageTitle.setFont(pageTitle.getFont().deriveFont(Font.BOLD, 22f));
		pageTitle.setForeground(Theme.TEXT);
		status.setForeground(Theme.MUTED);
		main.add(pageTitle, BorderLayout.NORTH);
		main.add(pages, BorderLayout.CENTER);
		main.add(status, BorderLayout.SOUTH);
		Theme.style(pages);

		add(buildSidebar(), BorderLayout.WEST);
		add(main, BorderLayout.CENTER);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(1200, 740);
		setMinimumSize(new Dimension(1100, 660));
		setLocationRelativeTo(null);

		typesChanged();
		dashboard.refresh();
		showPage("Dashboard");
		status.setText(store.getMessage());
	}

	/** Puts the saved settings into the form. */
	private void showSettings() {
		Settings settings = lab.getSettings();
		labNameField.setText(settings.getLabName());
		if (settings.getRatePerKwh() > 0) {
			rateField.setText(String.valueOf(settings.getRatePerKwh()));
		}
		if (settings.getDaysPerMonth() > 0) {
			daysField.setText(String.valueOf(settings.getDaysPerMonth()));
		}
		setTitle("Computer Lab Energy Usage Estimator - " + settings.getLabName());
	}

	/** Writes everything to the file after a change. */
	private void save(String message) {
		status.setText(store.save(lab) ? message : "Warning: the data could not be saved.");
	}

	/** Adds a page and its button in the sidebar. */
	private void addPage(String name, JPanel page) {
		Theme.card(page);
		pages.add(page, name);

		JButton button = new JButton(name);
		button.setUI(new BasicButtonUI());
		button.setHorizontalAlignment(SwingConstants.LEFT);
		button.setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 18));
		button.setFocusPainted(false);
		button.setOpaque(true);
		button.addActionListener(e -> showPage(name));
		menu.add(button);
	}

	private void showPage(String name) {
		// These two pages read the latest data each time they are opened.
		if (name.equals("Dashboard")) {
			dashboard.refresh();
		} else if (name.equals("Savings")) {
			savings.refresh();
		}
		cards.show(pages, name);
		status.setText(" "); // an old message does not belong to the new page
		pageTitle.setText(name);
		for (int i = 0; i < menu.getComponentCount(); i++) {
			JButton button = (JButton) menu.getComponent(i);
			boolean current = button.getText().equals(name);
			button.setBackground(current ? Theme.ACCENT : Theme.SIDEBAR);
			button.setForeground(current ? Color.WHITE : new Color(198, 208, 224));
		}
	}

	private JPanel buildSidebar() {
		JLabel title = new JLabel("<html>Computer Lab<br>Energy Estimator</html>");
		title.setFont(title.getFont().deriveFont(Font.BOLD, 17f));
		title.setForeground(Color.WHITE);
		title.setBorder(BorderFactory.createEmptyBorder(22, 18, 26, 18));

		menu.setOpaque(false);
		JPanel top = new JPanel(new BorderLayout());
		top.setOpaque(false);
		top.add(title, BorderLayout.NORTH);
		top.add(menu, BorderLayout.CENTER);

		JPanel sidebar = new JPanel(new BorderLayout());
		sidebar.setBackground(Theme.SIDEBAR);
		sidebar.setPreferredSize(new Dimension(205, 0));
		sidebar.add(top, BorderLayout.NORTH);
		return sidebar;
	}

	private JPanel buildSettingsTab() {
		JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
		form.add(new JLabel("Lab name"));
		form.add(labNameField);
		form.add(new JLabel("Electricity rate per kWh (ETB)"));
		form.add(rateField);
		form.add(new JLabel("Operating days per month"));
		form.add(daysField);

		JButton saveButton = new JButton("Save settings");
		saveButton.addActionListener(e -> saveSettings());
		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
		buttons.add(saveButton);

		JPanel box = new JPanel(new BorderLayout(0, 8));
		box.add(form, BorderLayout.NORTH);
		box.add(buttons, BorderLayout.SOUTH);

		JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		panel.add(box);
		return panel;
	}

	private JPanel buildTypesTab() {
		JButton addButton = new JButton("Register");
		JButton updateButton = new JButton("Update selected");
		JButton removeButton = new JButton("Remove selected");
		addButton.addActionListener(e -> addType());
		updateButton.addActionListener(e -> updateType());
		removeButton.addActionListener(e -> removeType());

		JPanel inputs = new JPanel(new FlowLayout(FlowLayout.LEFT));
		inputs.add(new JLabel("Type name:"));
		inputs.add(typeNameField);
		inputs.add(new JLabel("Default power (W):"));
		inputs.add(typePowerField);
		inputs.add(addButton);
		inputs.add(updateButton);
		inputs.add(removeButton);

		typeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		typeTable.getSelectionModel().addListSelectionListener(e -> fillTypeForm());

		JPanel panel = new JPanel(new BorderLayout(0, 8));
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
		panel.add(inputs, BorderLayout.NORTH);
		panel.add(new JScrollPane(typeTable), BorderLayout.CENTER);
		return panel;
	}

	private JPanel buildEquipmentTab() {
		JPanel form = new JPanel(new GridLayout(2, 7, 8, 4));
		form.add(new JLabel("Type"));
		form.add(new JLabel("ID"));
		form.add(new JLabel("Name"));
		form.add(new JLabel("Power (W) each"));
		form.add(new JLabel("Quantity"));
		form.add(new JLabel("Hours per day"));
		form.add(new JLabel("Usage (%)"));
		form.add(typeBox);
		form.add(idField);
		form.add(nameField);
		form.add(powerField);
		form.add(quantityField);
		form.add(hoursField);
		form.add(usageField);

		JButton addButton = new JButton("Add");
		JButton updateButton = new JButton("Update selected");
		JButton removeButton = new JButton("Remove selected");
		JButton clearButton = new JButton("Clear form");
		JButton searchButton = new JButton("Search");
		addButton.addActionListener(e -> addRecord());
		updateButton.addActionListener(e -> updateRecord());
		removeButton.addActionListener(e -> removeRecord());
		clearButton.addActionListener(e -> clearForm());
		searchButton.addActionListener(e -> search());
		searchField.addActionListener(e -> search());
		typeBox.addActionListener(e -> useDefaultPower());

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
		buttons.add(addButton);
		buttons.add(updateButton);
		buttons.add(removeButton);
		buttons.add(clearButton);

		JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		searchRow.add(new JLabel("Find:"));
		searchRow.add(searchField);
		searchRow.add(searchButton);

		JPanel actions = new JPanel(new BorderLayout());
		actions.add(buttons, BorderLayout.WEST);
		actions.add(searchRow, BorderLayout.EAST);

		JPanel top = new JPanel(new BorderLayout(0, 6));
		top.add(form, BorderLayout.NORTH);
		top.add(actions, BorderLayout.SOUTH);

		equipmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		equipmentTable.getSelectionModel().addListSelectionListener(e -> fillForm());

		JPanel panel = new JPanel(new BorderLayout(0, 8));
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
		panel.add(top, BorderLayout.NORTH);
		panel.add(new JScrollPane(equipmentTable), BorderLayout.CENTER);
		return panel;
	}

	private JPanel buildReportTab() {
		JButton reportButton = new JButton("Generate report");
		reportButton.addActionListener(e -> generateReport());

		JPanel inputs = new JPanel(new FlowLayout(FlowLayout.LEFT));
		inputs.add(reportButton);
		JButton exportButton = new JButton("Export CSV");
		exportButton.addActionListener(e -> exportCsv());
		inputs.add(exportButton);
		inputs.add(reportHeading);

		JTable reportTable = new JTable(reportModel);
		reportTable.setFont(reportTable.getFont().deriveFont(Font.PLAIN));
		reportTable.getColumnModel().getColumn(0).setPreferredWidth(170); // room for long type names

		JPanel panel = new JPanel(new BorderLayout(0, 8));
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
		panel.add(inputs, BorderLayout.NORTH);
		panel.add(new JScrollPane(reportTable), BorderLayout.CENTER);
		summaryArea.setEditable(false);
		panel.add(new JScrollPane(summaryArea), BorderLayout.SOUTH);
		return panel;
	}

	private void saveSettings() {
		// Check all three values before saving any of them.
		Settings checked = new Settings();
		if (!checked.setLabName(labNameField.getText())) {
			status.setText("The lab name cannot be empty.");
		} else if (!checked.setRatePerKwh(parseNumber(rateField))) {
			status.setText("The rate must be a number above 0.");
		} else if (!checked.setDaysPerMonth(parseWholeNumber(daysField))) {
			status.setText("Days must be a whole number from 1 to 31.");
		} else {
			Settings settings = lab.getSettings();
			settings.setLabName(checked.getLabName());
			settings.setRatePerKwh(checked.getRatePerKwh());
			settings.setDaysPerMonth(checked.getDaysPerMonth());
			reportModel.setRowCount(0);
			reportHeading.setText(" ");
			summaryArea.setText("");
			setTitle("Computer Lab Energy Usage Estimator - " + settings.getLabName());
			save("Settings saved.");
		}
	}

	private void addType() {
		if (lab.isTypeListFull()) {
			status.setText("The type list is full (" + lab.getTypeCapacity() + " types).");
			return;
		}
		EquipmentType type = readTypeForm(-1);
		if (type != null) {
			lab.addType(type);
			typesChanged();
			save("Registered " + type.getName() + ".");
		}
	}

	private void updateType() {
		int row = typeTable.getSelectedRow();
		if (row < 0) {
			status.setText("Click a type in the table first.");
			return;
		}
		EquipmentType changed = readTypeForm(row);
		if (changed != null) {
			lab.getType(row).setName(changed.getName());
			lab.getType(row).setDefaultPower(changed.getDefaultPower());
			typesChanged();
			save("Updated " + changed.getName() + ".");
		}
	}

	private void removeType() {
		int row = typeTable.getSelectedRow();
		if (row < 0) {
			status.setText("Click a type in the table first.");
			return;
		}
		String name = lab.getType(row).getName();
		if (lab.removeTypeAt(row)) {
			typesChanged();
			save("Removed " + name + ".");
		} else {
			status.setText("Equipment still uses " + name + ". Remove or change that equipment first.");
		}
	}

	/** editingRow is the row being updated, or -1 when registering. */
	private EquipmentType readTypeForm(int editingRow) {
		EquipmentType type = new EquipmentType();
		int same = lab.indexOfType(typeNameField.getText());

		if (!type.setName(typeNameField.getText())) {
			status.setText("The type name cannot be empty.");
		} else if (same >= 0 && same != editingRow) {
			status.setText("That type is already registered.");
		} else if (!type.setDefaultPower(parseNumber(typePowerField))) {
			status.setText("Power must be a number above 0 and at most 100000 W.");
		} else {
			return type;
		}
		return null;
	}

	private void fillTypeForm() {
		int row = typeTable.getSelectedRow();
		if (row >= 0 && row < lab.getTypeCount()) {
			typeNameField.setText(lab.getType(row).getName());
			typePowerField.setText(String.valueOf(lab.getType(row).getDefaultPower()));
		}
	}

	/** Redraws the type table, the drop-down list and the tables that show type names. */
	private void typesChanged() {
		typeModel.setRowCount(0);
		typeBox.removeAllItems();
		for (int i = 0; i < lab.getTypeCount(); i++) {
			EquipmentType type = lab.getType(i);
			typeModel.addRow(new Object[] { type.getName(), type.getDefaultPower() });
			typeBox.addItem(type);
		}
		typeNameField.setText("");
		typePowerField.setText("");
		dataChanged();
		clearForm();
	}

	/** Choosing a type fills in its usual power, which the user can still change. */
	private void useDefaultPower() {
		EquipmentType type = (EquipmentType) typeBox.getSelectedItem();
		if (type != null) {
			powerField.setText(String.valueOf(type.getDefaultPower()));
		}
	}

	private void addRecord() {
		if (lab.getTypeCount() == 0) {
			status.setText("Register an equipment type first.");
			return;
		}
		if (lab.isFull()) {
			status.setText("The equipment list is full (" + lab.getCapacity() + " records).");
			return;
		}
		Equipment item = readForm(-1);
		if (item != null) {
			lab.add(item);
			dataChanged();
			clearForm();
			save("Added " + item.getName() + ".");
		}
	}

	private void updateRecord() {
		int row = equipmentTable.getSelectedRow();
		if (row < 0) {
			status.setText("Click a record in the table first.");
			return;
		}
		Equipment changed = readForm(row);
		if (changed != null) {
			Equipment item = lab.getEquipment(row);
			item.setId(changed.getId());
			item.setType(changed.getType());
			item.setName(changed.getName());
			item.setPowerRating(changed.getPowerRating());
			item.setQuantity(changed.getQuantity());
			item.setHoursPerDay(changed.getHoursPerDay());
			item.setUsageFactor(changed.getUsageFactor());
			dataChanged();
			equipmentTable.setRowSelectionInterval(row, row);
			save("Updated " + item.getName() + ".");
		}
	}

	private void removeRecord() {
		int row = equipmentTable.getSelectedRow();
		if (row < 0) {
			status.setText("Click a record in the table first.");
			return;
		}
		String name = lab.getEquipment(row).getName();
		lab.removeAt(row);
		dataChanged();
		clearForm();
		save("Removed " + name + ".");
	}

	/**
	 * Builds a record from the form. Returns null and shows why if a value is wrong.
	 * editingRow is the row being updated, or -1 when adding.
	 */
	private Equipment readForm(int editingRow) {
		Equipment item = new Equipment();
		int sameId = lab.indexOfId(idField.getText());

		if (!item.setType((EquipmentType) typeBox.getSelectedItem())) {
			status.setText("Choose an equipment type.");
		} else if (!item.setId(idField.getText())) {
			status.setText("The ID cannot be empty.");
		} else if (sameId >= 0 && sameId != editingRow) {
			status.setText("That ID is already used.");
		} else if (!item.setName(nameField.getText())) {
			status.setText("The name cannot be empty.");
		} else if (!item.setPowerRating(parseNumber(powerField))) {
			status.setText("Power must be a number above 0 and at most 100000 W.");
		} else if (!item.setQuantity(parseWholeNumber(quantityField))) {
			status.setText("Quantity must be a whole number from 1 to 10000.");
		} else if (!item.setHoursPerDay(parseNumber(hoursField))) {
			status.setText("Hours must be a number above 0 and at most 24.");
		} else if (!item.setUsageFactor(parseNumber(usageField))) {
			status.setText("Usage must be a number above 0 and at most 100.");
		} else {
			return item;
		}
		return null;
	}

	/** Returns -1, which every setter rejects, when the text is not a number. */
	private double parseNumber(JTextField field) {
		try {
			double value = Double.parseDouble(field.getText().trim());
			return Double.isFinite(value) ? value : -1;
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	private int parseWholeNumber(JTextField field) {
		try {
			return Integer.parseInt(field.getText().trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	private void search() {
		String term = searchField.getText().trim();
		for (int i = 0; i < lab.getCount(); i++) {
			Equipment item = lab.getEquipment(i);
			if (item.getId().equalsIgnoreCase(term) || item.getName().equalsIgnoreCase(term)
					|| item.getType().getName().equalsIgnoreCase(term)) {
				equipmentTable.setRowSelectionInterval(i, i);
				equipmentTable.scrollRectToVisible(equipmentTable.getCellRect(i, 0, true));
				status.setText("Found " + item.getName() + ".");
				return;
			}
		}
		equipmentTable.clearSelection();
		status.setText("No matching record.");
	}

	private void generateReport() {
		reportModel.setRowCount(0);
		if (!lab.getSettings().isComplete()) {
			status.setText("Save the settings first.");
		} else if (lab.getCount() == 0) {
			status.setText("Add some equipment first.");
		} else {
			for (int t = 0; t < lab.getTypeCount(); t++) {
				EquipmentType type = lab.getType(t);
				if (!lab.isTypeInUse(type)) {
					continue;
				}
				for (int i = 0; i < lab.getCount(); i++) {
					Equipment item = lab.getEquipment(i);
					if (item.getType() == type) {
						addReportRow(item.getName() + " (" + item.getId() + ")", calculator.dailyEnergy(item));
					}
				}
				addReportRow("Subtotal: " + type.getName(), calculator.typeDailyEnergy(lab, type));
			}
			addReportRow("TOTAL", calculator.totalDailyEnergy(lab));
			Settings settings = lab.getSettings();
			summaryArea.setText(calculator.summary(lab));
			summaryArea.setCaretPosition(0);
			reportHeading.setText(String.format("%s: rate ETB %,.2f per kWh, %d days per month", settings.getLabName(),
					settings.getRatePerKwh(), settings.getDaysPerMonth()));
			status.setText("Report for " + lab.getSettings().getLabName() + " generated.");
		}
	}

	private void exportCsv() {
		if (reportModel.getRowCount() == 0) {
			status.setText("Generate the report first.");
			return;
		}
		JFileChooser chooser = new JFileChooser();
		chooser.setSelectedFile(new File("energy-report.csv"));
		if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
			return;
		}
		File file = chooser.getSelectedFile();
		if (file.exists() && JOptionPane.showConfirmDialog(this, "Replace " + file.getName() + "?", "Export CSV",
				JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
			return;
		}
		boolean saved = new ReportExporter(calculator).writeCsv(lab, file);
		status.setText(saved ? "Report saved to " + file.getAbsolutePath() : "The file could not be saved.");
	}

	private void addReportRow(String label, double daily) {
		double monthly = calculator.monthlyEnergy(daily);
		double yearly = calculator.yearlyEnergy(daily);
		reportModel.addRow(new Object[] { label, String.format("%.1f", calculator.share(lab, daily)), format(daily), format(calculator.cost(daily)), format(monthly),
				format(calculator.cost(monthly)), format(yearly), format(calculator.cost(yearly)) });
	}

	private String format(double value) {
		return String.format("%,.2f", value);
	}

	/** Redraws the equipment table and clears the old report, which is now out of date. */
	private void dataChanged() {
		equipmentModel.setRowCount(0);
		for (int i = 0; i < lab.getCount(); i++) {
			Equipment item = lab.getEquipment(i);
			equipmentModel.addRow(new Object[] { item.getId(), item.getType().getName(), item.getName(), item.getPowerRating(),
					item.getQuantity(), item.getHoursPerDay(), item.getUsageFactor() });
		}
		reportModel.setRowCount(0);
		reportHeading.setText(" ");
		summaryArea.setText("");
	}

	private void fillForm() {
		int row = equipmentTable.getSelectedRow();
		if (row < 0 || row >= lab.getCount()) {
			return;
		}
		Equipment item = lab.getEquipment(row);
		typeBox.setSelectedItem(item.getType()); // first, so the record's own power wins
		idField.setText(item.getId());
		nameField.setText(item.getName());
		powerField.setText(String.valueOf(item.getPowerRating()));
		quantityField.setText(String.valueOf(item.getQuantity()));
		hoursField.setText(String.valueOf(item.getHoursPerDay()));
		usageField.setText(String.valueOf(item.getUsageFactor()));
	}

	private void clearForm() {
		equipmentTable.clearSelection();
		idField.setText("");
		nameField.setText("");
		useDefaultPower();
		if (typeBox.getItemCount() == 0) {
			powerField.setText("");
		}
		quantityField.setText("");
		hoursField.setText("");
		usageField.setText("100");
	}

	private static DefaultTableModel readOnlyModel(String... columns) {
		return new DefaultTableModel(columns, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			Theme.apply();
			new EstimatorGui().setVisible(true);
		});
	}
}
