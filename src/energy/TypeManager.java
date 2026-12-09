package energy;

/** Registers, views, updates and removes equipment types. */
public class TypeManager {
	private Lab lab;
	private InputReader input;

	public TypeManager(Lab lab, InputReader input) {
		this.lab = lab;
		this.input = input;
	}

	public void add() {
		if (lab.isTypeListFull()) {
			System.out.println("The type list is full (" + lab.getTypeCapacity() + " types).");
			return;
		}
		EquipmentType type = new EquipmentType();
		askName(type);
		askPower(type);
		lab.addType(type);
		System.out.println("Type registered.");
	}

	public void viewAll() {
		if (lab.getTypeCount() == 0) {
			System.out.println("No equipment types are registered yet.");
			return;
		}
		System.out.printf("%-4s %-20s %18s%n", "No.", "Type", "Default power (W)");
		for (int i = 0; i < lab.getTypeCount(); i++) {
			System.out.printf("%-4d %-20s %18.1f%n", i + 1, lab.getType(i).getName(), lab.getType(i).getDefaultPower());
		}
	}

	/** Shows the types and returns the chosen one. There must be at least one. */
	public EquipmentType choose() {
		viewAll();
		while (true) {
			int number = input.readInt("Type number: ");
			if (number >= 1 && number <= lab.getTypeCount()) {
				return lab.getType(number - 1);
			}
			System.out.println("Choose a number from the list.");
		}
	}

	/** A new default is used for new equipment. Existing records keep their power. */
	public void update() {
		if (lab.getTypeCount() == 0) {
			viewAll();
			return;
		}
		EquipmentType type = choose();
		System.out.println("1. Name  2. Default power");
		switch (input.readInt("What do you want to change? ")) {
		case 1:
			askName(type);
			break;
		case 2:
			askPower(type);
			break;
		default:
			System.out.println("Invalid choice. Nothing was changed.");
			return;
		}
		System.out.println("Type updated.");
	}
