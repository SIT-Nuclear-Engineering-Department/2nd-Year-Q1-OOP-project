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

	public double totalDailyEnergy(Lab lab) {
		double total = 0;
		for (int i = 0; i < lab.getCount(); i++) {
			total += dailyEnergy(lab.getEquipment(i));
		}
		return total;
	}

	public double monthlyEnergy(double dailyKwh) {
		return dailyKwh * settings.getDaysPerMonth();
	}

	public double yearlyEnergy(double dailyKwh) {
		return monthlyEnergy(dailyKwh) * 12;
	}

	public double cost(double kwh) {
		return kwh * settings.getRatePerKwh();
	}

	/** How much of the laboratory total this amount is, in percent. */
	public double share(Lab lab, double dailyKwh) {
		double total = totalDailyEnergy(lab);
		return total == 0 ? 0 : dailyKwh / total * 100;
	}

	/** The record that uses the most energy, or null when there is no equipment. */
	public Equipment highestConsumer(Lab lab) {
		Equipment highest = null;
		for (int i = 0; i < lab.getCount(); i++) {
			Equipment item = lab.getEquipment(i);
			if (highest == null || dailyEnergy(item) > dailyEnergy(highest)) {
				highest = item;
			}
		}
		return highest;
	}
