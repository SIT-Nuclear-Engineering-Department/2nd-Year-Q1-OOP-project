package energy;

/** Calculates energy (kWh) and cost, using the price and days from the settings. */
public class EnergyCalculator {
	private Settings settings;

	public EnergyCalculator(Settings settings) {
		this.settings = settings;
	}

	public double dailyEnergy(Equipment item) {
		return item.getPowerRating() * item.getQuantity() * item.getHoursPerDay() * item.getUsageFactor() / 100 / 1000;
	}

	/** Daily energy of all equipment of one type. */
	public double typeDailyEnergy(Lab lab, EquipmentType type) {
		double total = 0;
		for (int i = 0; i < lab.getCount(); i++) {
			if (lab.getEquipment(i).getType() == type) {
				total += dailyEnergy(lab.getEquipment(i));
			}
		}
		return total;
	}
