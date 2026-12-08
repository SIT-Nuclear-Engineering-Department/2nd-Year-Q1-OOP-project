package energy;

/** The laboratory: its settings, registered types and equipment records. */
public class Lab {
	private Settings settings = new Settings();
	private EquipmentType[] types;
	private int typeCount;
	private Equipment[] equipment;
	private int count; // number of equipment records currently stored

	public Lab(int typeCapacity, int equipmentCapacity) {
		this.types = new EquipmentType[typeCapacity];
		this.equipment = new Equipment[equipmentCapacity];
	}

	public Settings getSettings() {
		return settings;
	}

	// ----- equipment types -----

	public int getTypeCount() {
		return typeCount;
	}

	public int getTypeCapacity() {
		return types.length;
	}
