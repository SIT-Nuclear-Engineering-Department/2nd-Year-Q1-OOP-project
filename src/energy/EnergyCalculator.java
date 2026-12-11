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

	/** The types that have equipment, ordered from the most energy to the least. */
	public EquipmentType[] rankedTypes(Lab lab) {
		int used = 0;
		for (int i = 0; i < lab.getTypeCount(); i++) {
			if (lab.isTypeInUse(lab.getType(i))) {
				used++;
			}
		}
		EquipmentType[] ranked = new EquipmentType[used];
		int next = 0;
		for (int i = 0; i < lab.getTypeCount(); i++) {
			if (lab.isTypeInUse(lab.getType(i))) {
				ranked[next] = lab.getType(i);
				next++;
			}
		}
		// Selection sort: move the biggest remaining type to the front.
		for (int i = 0; i < ranked.length - 1; i++) {
			int biggest = i;
			for (int j = i + 1; j < ranked.length; j++) {
				if (typeDailyEnergy(lab, ranked[j]) > typeDailyEnergy(lab, ranked[biggest])) {
					biggest = j;
				}
			}
			EquipmentType temp = ranked[i];
			ranked[i] = ranked[biggest];
			ranked[biggest] = temp;
		}
		return ranked;
	}

	/** The highest consumer and the comparison of types, as text. */
	public String summary(Lab lab) {
		Equipment highest = highestConsumer(lab);
		if (highest == null) {
			return "";
		}
		String text = String.format("Highest consumer: %s (%s), %,.2f kWh a day, %.1f%% of the total%n",
				highest.getName(), highest.getId(), dailyEnergy(highest), share(lab, dailyEnergy(highest)));
		text += String.format("Equipment types, highest first:%n");
		EquipmentType[] ranked = rankedTypes(lab);
		for (int i = 0; i < ranked.length; i++) {
			double daily = typeDailyEnergy(lab, ranked[i]);
			text += String.format("  %d. %s: %,.2f kWh a day (%.1f%%)%n", i + 1, ranked[i].getName(), daily,
					share(lab, daily));
		}
		return text;
	}

	/**
	 * Points out unusual use: much more power than usual for the type, very long hours,
	 * or one record taking a large part of the total. One warning per line.
	 */
	public String warnings(Lab lab) {
		String text = "";
		for (int i = 0; i < lab.getCount(); i++) {
			Equipment item = lab.getEquipment(i);
			String who = item.getName() + " (" + item.getId() + ")";
			if (item.getPowerRating() > item.getType().getDefaultPower() * 1.25) {
				text += String.format("%s: %,.0f W each, more than 25%% above the usual %,.0f W%n", who,
						item.getPowerRating(), item.getType().getDefaultPower());
			}
			if (item.getHoursPerDay() > 12) {
				text += String.format("%s: runs %.1f hours a day, more than 12%n", who, item.getHoursPerDay());
			}
			double share = share(lab, dailyEnergy(item));
			if (lab.getCount() > 1 && share >= 30) {
				text += String.format("%s: uses %.1f%% of the laboratory total%n", who, share);
			}
		}
		return text;
	}

	/**
	 * Daily energy saved by running equipment for fewer hours.
	 * A null type means all equipment. A record cannot save more hours than it runs.
	 */
	public double savedDailyEnergy(Lab lab, EquipmentType type, double hoursLess) {
		double saved = 0;
		for (int i = 0; i < lab.getCount(); i++) {
			Equipment item = lab.getEquipment(i);
			if (type == null || item.getType() == type) {
				double hours = Math.min(hoursLess, item.getHoursPerDay());
				saved += dailyEnergy(item) * hours / item.getHoursPerDay();
			}
		}
		return saved;
	}

	/** The savings per day, month and year, as text. */
	public String savingsText(Lab lab, EquipmentType type, double hoursLess) {
		double daily = savedDailyEnergy(lab, type, hoursLess);
		String what = type == null ? "all equipment" : type.getName();
		String text = String.format("Using %s for %.1f hour(s) less each day would save:%n%n", what, hoursLess);
		text += String.format("  Daily    %,12.2f kWh   ETB %,14.2f%n", daily, cost(daily));
		text += String.format("  Monthly  %,12.2f kWh   ETB %,14.2f%n", monthlyEnergy(daily),
				cost(monthlyEnergy(daily)));
		text += String.format("  Yearly   %,12.2f kWh   ETB %,14.2f%n", yearlyEnergy(daily),
				cost(yearlyEnergy(daily)));
		text += String.format("%nThat is %.1f%% of the laboratory total.%n", share(lab, daily));
		return text;
	}

	/** Prints the report, grouped by equipment type. */
	public void printReport(Lab lab) {
		System.out.println();
		System.out.println("===== ENERGY USAGE REPORT: " + settings.getLabName() + " =====");
		System.out.printf("Rate per kWh: ETB %,.2f   Operating days per month: %d%n", settings.getRatePerKwh(),
				settings.getDaysPerMonth());

		for (int t = 0; t < lab.getTypeCount(); t++) {
			EquipmentType type = lab.getType(t);
			if (!lab.isTypeInUse(type)) {
				continue;
			}
			System.out.println();
			System.out.println("=== " + type.getName() + " ===");
			for (int i = 0; i < lab.getCount(); i++) {
				Equipment item = lab.getEquipment(i);
				if (item.getType() == type) {
					System.out.printf("[%s] %s  (%d x %,.1f W, %.1f h/day, %.0f%% usage)%n", item.getId(),
							item.getName(), item.getQuantity(), item.getPowerRating(), item.getHoursPerDay(),
							item.getUsageFactor());
					printPeriods(dailyEnergy(item));
				}
			}
			double daily = typeDailyEnergy(lab, type);
			System.out.printf("Subtotal for %s (%.1f%% of the total):%n", type.getName(), share(lab, daily));
			printPeriods(daily);
		}

		System.out.println();
		System.out.println("----- TOTAL FOR THE LABORATORY -----");
		printPeriods(totalDailyEnergy(lab));
		System.out.println();
		System.out.print(summary(lab));
		String warnings = warnings(lab);
		if (!warnings.isEmpty()) {
			System.out.println();
			System.out.println("Warnings:");
			System.out.print(warnings);
		}
	}

	private void printPeriods(double dailyKwh) {
		printLine("Daily", dailyKwh);
		printLine("Monthly", monthlyEnergy(dailyKwh));
		printLine("Yearly", yearlyEnergy(dailyKwh));
	}

	private void printLine(String period, double kwh) {
		System.out.printf("  %-8s %,14.2f kWh   cost ETB %,14.2f%n", period, kwh, cost(kwh));
	}
}
