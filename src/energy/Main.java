package energy;

import java.io.File;

/**
 * Shows the menus and connects the other classes.
 * Order of use: settings, then equipment types, then equipment, then the report.
 */
public class Main {
	private static final int TYPE_CAPACITY = 20;
	private static final int CAPACITY = 50;

	private static InputReader input = new InputReader();
	private static DataStore store = new DataStore(DataStore.DEFAULT_FILE);
	private static Lab lab = store.open(TYPE_CAPACITY, CAPACITY);
	private static TypeManager types = new TypeManager(lab, input);
	private static EquipmentManager equipment = new EquipmentManager(lab, input, types);

	public static void main(String[] args) {
		System.out.println(store.getMessage());
		boolean running = true;
		while (running) {
			System.out.println();
			System.out.println("=== Computer Lab Energy Usage Estimator ===");
			System.out.println("1. Settings");
			System.out.println("2. Equipment types");
			System.out.println("3. Equipment");
			System.out.println("4. Energy report");
			System.out.println("5. Savings calculator");
			System.out.println("0. Exit");

			int choice = input.readInt("Choose an option: ");
			switch (choice) {
			case 1:
				editSettings();
				save();
				break;
			case 2:
				typeMenu();
				break;
			case 3:
				equipmentMenu();
				break;
			case 4:
				showReport();
				break;
			case 5:
				showSavings();
				break;
			case 0:
				running = false;
				System.out.println("Goodbye.");
				break;
			default:
				System.out.println("Please choose a number from the menu.");
			}
		}
	}

	/** Keeps the file up to date after every change. */
	private static void save() {
		if (!store.save(lab)) {
			System.out.println("Warning: the data could not be saved.");
		}
	}

	private static void editSettings() {
		Settings settings = lab.getSettings();
		System.out.println("Current lab name: " + settings.getLabName());
		String name = input.readLine("Lab name (Enter to keep): ");
		if (!name.isEmpty()) {
			settings.setLabName(name);
		}
		while (!settings.setRatePerKwh(input.readDouble("Electricity rate per kWh (ETB): "))) {
			System.out.println("The rate must be more than 0.");
		}
		while (!settings.setDaysPerMonth(input.readInt("Operating days per month: "))) {
			System.out.println("Days must be from 1 to 31.");
		}
		System.out.println("Settings saved.");
	}

	private static void typeMenu() {
		while (true) {
			System.out.println();
			System.out.println("--- Equipment types ---");
			System.out.println("1. Register  2. View  3. Update  4. Remove  0. Back");
			switch (input.readInt("Choose an option: ")) {
			case 1:
				types.add();
				save();
				break;
			case 2:
				types.viewAll();
				break;
			case 3:
				types.update();
				save();
				break;
			case 4:
				types.remove();
				save();
				break;
			case 0:
				return;
			default:
				System.out.println("Please choose a number from the menu.");
			}
		}
	}

	private static void equipmentMenu() {
		while (true) {
			System.out.println();
			System.out.println("--- Equipment ---");
			System.out.println("1. Add  2. View  3. Search  4. Update  5. Remove  0. Back");
			switch (input.readInt("Choose an option: ")) {
			case 1:
				equipment.add();
				save();
				break;
			case 2:
				equipment.viewAll();
				break;
			case 3:
				equipment.search();
				break;
			case 4:
				equipment.update();
				save();
				break;
			case 5:
				equipment.remove();
				save();
				break;
			case 0:
				return;
			default:
				System.out.println("Please choose a number from the menu.");
			}
		}
	}

	private static void showSavings() {
		if (!lab.getSettings().isComplete() || lab.getCount() == 0) {
			System.out.println("Fill in the settings and add equipment first.");
			return;
		}
		types.viewAll();
		int number = input.readInt("Type number, or 0 for all equipment: ");
		if (number < 0 || number > lab.getTypeCount()) {
			System.out.println("Choose a number from the list.");
			return;
		}
		double hours = input.readDouble("Hours less per day: ");
		if (!(hours > 0 && hours <= 24)) {
			System.out.println("Hours must be more than 0 and at most 24.");
			return;
		}
		EquipmentType type = number == 0 ? null : lab.getType(number - 1);
		System.out.println();
		System.out.print(new EnergyCalculator(lab.getSettings()).savingsText(lab, type, hours));
	}

	private static void showReport() {
		if (!lab.getSettings().isComplete()) {
			System.out.println("Fill in the settings first (option 1).");
		} else if (lab.getCount() == 0) {
			System.out.println("Add some equipment first.");
		} else {
			EnergyCalculator calculator = new EnergyCalculator(lab.getSettings());
			calculator.printReport(lab);
			if (input.readLine("Save this report as a CSV file? (y/n): ").equalsIgnoreCase("y")) {
				File file = new File("energy-report.csv");
				if (file.exists() && !input.readLine("Replace the old " + file.getName() + "? (y/n): ")
						.equalsIgnoreCase("y")) {
					System.out.println("Nothing was saved.");
				} else if (new ReportExporter(calculator).writeCsv(lab, file)) {
					System.out.println("Saved to " + file.getAbsolutePath());
				} else {
					System.out.println("The file could not be saved.");
				}
			}
		}
	}
}
