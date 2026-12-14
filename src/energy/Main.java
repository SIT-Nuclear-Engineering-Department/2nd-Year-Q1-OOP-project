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
