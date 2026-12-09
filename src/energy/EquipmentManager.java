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
