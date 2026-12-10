package energy;

/** Adds, views, searches, updates and removes equipment records. */
public class EquipmentManager {
	private Lab lab;
	private InputReader input;
	private TypeManager types;

	public EquipmentManager(Lab lab, InputReader input, TypeManager types) {
		this.lab = lab;
		this.input = input;
		this.types = types;
	}

	public void add() {
		if (lab.getTypeCount() == 0) {
			System.out.println("Register an equipment type first.");
			return;
		}
		if (lab.isFull()) {
			System.out.println("The equipment list is full (" + lab.getCapacity() + " records).");
			return;
		}

		Equipment item = new Equipment();
		while (true) {
			String id = input.readLine("Equipment ID: ");
			if (lab.indexOfId(id) >= 0) {
				System.out.println("That ID is already used.");
			} else if (item.setId(id)) {
				break;
			} else {
				System.out.println("The ID cannot be empty.");
			}
		}
		item.setType(types.choose());
		askName(item);
		askNewPowerRating(item);
		askQuantity(item);
		askHours(item);
		while (!item.setUsageFactor(input.readDouble("Usage factor in %, Enter for 100: ", 100))) {
			System.out.println("Usage factor must be more than 0 and at most 100.");
		}

		lab.add(item);
		System.out.println("Record added.");
	}

	public void viewAll() {
		if (lab.getCount() == 0) {
			System.out.println("There are no records yet.");
			return;
		}
		printHeader();
		for (int i = 0; i < lab.getCount(); i++) {
			printRow(lab.getEquipment(i));
		}
	}

	/** Finds records whose ID or name matches, ignoring upper and lower case. */
	public void search() {
		String term = input.readLine("Enter an ID, name or type: ");
		boolean found = false;
		for (int i = 0; i < lab.getCount(); i++) {
			Equipment item = lab.getEquipment(i);
			if (item.getId().equalsIgnoreCase(term) || item.getName().equalsIgnoreCase(term)
					|| item.getType().getName().equalsIgnoreCase(term)) {
				if (!found) {
					printHeader();
					found = true;
				}
				printRow(item);
			}
		}
		if (!found) {
			System.out.println("No matching record.");
		}
	}

	public void update() {
		int index = lab.indexOfId(input.readLine("ID of the record to update: "));
		if (index < 0) {
			System.out.println("No record has that ID.");
			return;
		}
		Equipment item = lab.getEquipment(index);

		System.out.println("1. Name  2. Power rating  3. Quantity  4. Hours per day  5. Type  6. Usage factor");
		int choice = input.readInt("What do you want to change? ");
		switch (choice) {
		case 1:
			askName(item);
			break;
		case 2:
			askPowerRating(item);
			break;
		case 3:
			askQuantity(item);
			break;
		case 4:
			askHours(item);
			break;
		case 5:
			item.setType(types.choose());
			break;
		case 6:
			while (!item.setUsageFactor(input.readDouble("Usage factor in %: "))) {
				System.out.println("Usage factor must be more than 0 and at most 100.");
			}
			break;
		default:
			System.out.println("Invalid choice. Nothing was changed.");
			return;
		}
		System.out.println("Record updated.");
	}

	public void remove() {
		int index = lab.indexOfId(input.readLine("ID of the record to remove: "));
		if (index < 0) {
			System.out.println("No record has that ID.");
			return;
		}
		lab.removeAt(index);
		System.out.println("Record removed.");
	}

	private void askName(Equipment item) {
		while (!item.setName(input.readLine("Name: "))) {
			System.out.println("The name cannot be empty.");
		}
	}

	/** Pressing Enter takes the default power of the type. */
	private void askNewPowerRating(Equipment item) {
		double usual = item.getType().getDefaultPower();
		String prompt = String.format("Power rating of one unit (W), Enter for %.1f: ", usual);
		while (!item.setPowerRating(input.readDouble(prompt, usual))) {
			System.out.println("Power must be more than 0 and at most 100000 W.");
		}
	}

	private void askPowerRating(Equipment item) {
		while (!item.setPowerRating(input.readDouble("Power rating of one unit (W): "))) {
			System.out.println("Power must be more than 0 and at most 100000 W.");
		}
	}

	private void askQuantity(Equipment item) {
		while (!item.setQuantity(input.readInt("Quantity: "))) {
			System.out.println("Quantity must be from 1 to 10000.");
		}
	}

	private void askHours(Equipment item) {
		while (!item.setHoursPerDay(input.readDouble("Operating hours per day: "))) {
			System.out.println("Hours must be more than 0 and at most 24.");
		}
	}

	private void printHeader() {
		System.out.printf("%-8s %-16s %-20s %10s %6s %8s %8s%n", "ID", "Type", "Name", "Power (W)", "Qty", "Hours",
				"Usage %");
	}

	private void printRow(Equipment item) {
		System.out.printf("%-8s %-16s %-20s %10.1f %6d %8.1f %8.0f%n", item.getId(), item.getType().getName(), item.getName(),
				item.getPowerRating(), item.getQuantity(), item.getHoursPerDay(), item.getUsageFactor());
	}
}
