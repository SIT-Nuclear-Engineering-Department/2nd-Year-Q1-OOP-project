package energy;

/** A registered kind of equipment, such as Computer, with its usual power rating. */
public class EquipmentType {
	private String name;
	private double defaultPower; // watts, for one unit

	public String getName() {
		return name;
	}

	public double getDefaultPower() {
		return defaultPower;
	}

	public boolean setName(String name) {
		if (name == null || name.trim().isEmpty()) {
			return false;
		}
		this.name = name.trim();
		return true;
	}

	public boolean setDefaultPower(double defaultPower) {
		if (!(defaultPower > 0 && defaultPower <= 100000)) {
			return false;
		}
		this.defaultPower = defaultPower;
		return true;
	}

	/** Used by the drop-down list in the window. */
	@Override
	public String toString() {
		return name;
	}
}
