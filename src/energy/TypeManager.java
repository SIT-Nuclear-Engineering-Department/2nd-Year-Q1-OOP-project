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
