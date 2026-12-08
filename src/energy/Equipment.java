package energy;

/**
 * One equipment record: ID, name, type, power rating, quantity, daily hours and usage factor.
 * The setters return false and keep the old value when the new value is invalid.
 */
public class Equipment {
	private String id;
	private String name;
	private EquipmentType type;
	private double powerRating; // watts, for one unit
	private int quantity;
	private double hoursPerDay;
	private double usageFactor = 100; // percent of the rated power really used

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public EquipmentType getType() {
		return type;
	}

	public double getPowerRating() {
		return powerRating;
	}

	public int getQuantity() {
		return quantity;
	}

	public double getHoursPerDay() {
		return hoursPerDay;
	}

	public double getUsageFactor() {
		return usageFactor;
	}

	public boolean setId(String id) {
		if (id == null || id.trim().isEmpty()) {
			return false;
		}
		this.id = id.trim();
		return true;
	}

	public boolean setName(String name) {
		if (name == null || name.trim().isEmpty()) {
			return false;
		}
		this.name = name.trim();
		return true;
	}

	public boolean setType(EquipmentType type) {
		if (type == null) {
			return false;
		}
		this.type = type;
		return true;
	}

	public boolean setPowerRating(double powerRating) {
		if (!(powerRating > 0 && powerRating <= 100000)) {
			return false;
		}
		this.powerRating = powerRating;
		return true;
	}

	public boolean setQuantity(int quantity) {
		if (quantity <= 0 || quantity > 10000) {
			return false;
		}
		this.quantity = quantity;
		return true;
	}

	public boolean setHoursPerDay(double hoursPerDay) {
		if (!(hoursPerDay > 0 && hoursPerDay <= 24)) {
			return false;
		}
		this.hoursPerDay = hoursPerDay;
		return true;
	}

	public boolean setUsageFactor(double usageFactor) {
		if (!(usageFactor > 0 && usageFactor <= 100)) {
			return false;
		}
		this.usageFactor = usageFactor;
		return true;
	}
}
