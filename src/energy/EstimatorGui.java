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
