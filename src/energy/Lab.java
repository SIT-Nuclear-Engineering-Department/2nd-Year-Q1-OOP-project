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

	public boolean isTypeListFull() {
		return typeCount == types.length;
	}

	public EquipmentType getType(int index) {
		return types[index];
	}

	/** Registers a type. Returns false when the list is full or the name is taken. */
	public boolean addType(EquipmentType type) {
		if (isTypeListFull() || indexOfType(type.getName()) >= 0) {
			return false;
		}
		types[typeCount] = type;
		typeCount++;
		return true;
	}

	/** Returns the position of the type with this name, or -1 if there is none. */
	public int indexOfType(String name) {
		for (int i = 0; i < typeCount; i++) {
			if (types[i].getName().equalsIgnoreCase(name.trim())) {
				return i;
			}
		}
		return -1;
	}

	public boolean isTypeInUse(EquipmentType type) {
		for (int i = 0; i < count; i++) {
			if (equipment[i].getType() == type) {
				return true;
			}
		}
		return false;
	}

	/** Removes a type. Returns false when equipment still uses it. */
	public boolean removeTypeAt(int index) {
		if (isTypeInUse(types[index])) {
			return false;
		}
		for (int i = index; i < typeCount - 1; i++) {
			types[i] = types[i + 1];
		}
		typeCount--;
		types[typeCount] = null;
		return true;
	}

	// ----- equipment records -----

	public int getCount() {
		return count;
	}

	public int getCapacity() {
		return equipment.length;
	}

	public boolean isFull() {
		return count == equipment.length;
	}

	public Equipment getEquipment(int index) {
		return equipment[index];
	}

	/** Adds a record. Returns false when the array is full or the record has no type. */
	public boolean add(Equipment item) {
		if (isFull() || item.getType() == null) {
			return false;
		}
		equipment[count] = item;
		count++;
		return true;
	}

	/** Returns the position of the record with this ID, or -1 if there is none. */
	public int indexOfId(String id) {
		for (int i = 0; i < count; i++) {
			if (equipment[i].getId().equalsIgnoreCase(id.trim())) {
				return i;
			}
		}
		return -1;
	}

	/** Removes a record and moves the later records one place back. */
	public void removeAt(int index) {
		for (int i = index; i < count - 1; i++) {
			equipment[i] = equipment[i + 1];
		}
		count--;
		equipment[count] = null;
	}
}
