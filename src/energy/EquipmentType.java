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
