package energy;

import java.io.File;
import java.io.IOException;
import java.util.Scanner;

/**
 * Checks the calculations against values worked out by hand, and checks validation and saving.
 * Run it with Run As, Java Application. Every line should say PASS.
 */
public class EnergyTest {
	private static int failed = 0;

	public static void main(String[] args) throws IOException {
		Lab lab = new Lab(5, 3);
		lab.getSettings().setRatePerKwh(2);
		lab.getSettings().setDaysPerMonth(26);
		EnergyCalculator calculator = new EnergyCalculator(lab.getSettings());

		EquipmentType computer = type("Computer", 150);
		EquipmentType monitor = type("Monitor", 30);
		check("register types", lab.addType(computer) && lab.addType(monitor));
		check("reject duplicate type", !lab.addType(type("computer", 1)));

		Equipment pcs = item("C1", computer, 20, 8);
		lab.add(pcs);
		same("daily energy", 24, calculator.dailyEnergy(pcs));
		same("monthly energy", 624, calculator.monthlyEnergy(24));
		same("yearly energy", 7488, calculator.yearlyEnergy(24));
		same("daily cost", 48, calculator.cost(24));
		same("monthly cost", 1248, calculator.cost(624));
		same("yearly cost", 14976, calculator.cost(7488));

		Equipment screens = item("M1", monitor, 20, 8);
		screens.setUsageFactor(50);
		lab.add(screens);
		same("usage factor halves energy", 2.4, calculator.dailyEnergy(screens));
		same("computer subtotal", 24, calculator.typeDailyEnergy(lab, computer));
		same("monitor subtotal", 2.4, calculator.typeDailyEnergy(lab, monitor));
		same("laboratory total", 26.4, calculator.totalDailyEnergy(lab));
		same("computer share", 24 / 26.4 * 100, calculator.share(lab, 24));
		check("highest consumer", calculator.highestConsumer(lab) == pcs);
		check("types ranked", calculator.rankedTypes(lab)[0] == computer);

		check("reject negative power", !pcs.setPowerRating(-5));
		check("reject zero quantity", !pcs.setQuantity(0));
		check("reject negative hours", !pcs.setHoursPerDay(-1));
		check("reject more than 24 hours", !pcs.setHoursPerDay(25));
		check("reject usage above 100", !pcs.setUsageFactor(101));
		check("reject not-a-number", !pcs.setPowerRating(Double.NaN));
		check("reject empty name", !pcs.setName("   "));
		check("reject empty ID", !pcs.setId(""));
		check("find duplicate ID", lab.indexOfId("c1") >= 0);
		check("type in use stays", !lab.removeTypeAt(0));
		lab.add(item("C2", computer, 1, 1));
		check("full list rejects more", !lab.add(item("C3", computer, 1, 1)));

		same("savings for all equipment", 6.75, calculator.savedDailyEnergy(lab, null, 2));
		same("savings for one type", 6.15, calculator.savedDailyEnergy(lab, computer, 2));
		same("savings never exceed use", calculator.totalDailyEnergy(lab),
				calculator.savedDailyEnergy(lab, null, 24));
		check("warn about a large share", calculator.warnings(lab).contains("C1 group"));
		check("no power warning at default", !calculator.warnings(lab).contains("above the usual"));
		pcs.setPowerRating(250);
		check("warn about high power", calculator.warnings(lab).contains("above the usual"));
		pcs.setPowerRating(150);

		File file = File.createTempFile("lab-test", ".txt");
		DataStore store = new DataStore(file.getPath());
		check("save", store.save(lab));
		Lab loaded = new Lab(5, 3);
		check("load", store.load(loaded));
		check("loaded counts", loaded.getTypeCount() == 2 && loaded.getCount() == 3);
		check("loaded settings",
				loaded.getSettings().getRatePerKwh() == 2 && loaded.getSettings().getDaysPerMonth() == 26);
		same("loaded total", calculator.totalDailyEnergy(lab), calculator.totalDailyEnergy(loaded));

		File csv = File.createTempFile("lab-report", ".csv");
		check("export CSV", new ReportExporter(calculator).writeCsv(lab, csv));
		String last = "";
		try (Scanner in = new Scanner(csv, "UTF-8")) {
			while (in.hasNextLine()) {
				last = in.nextLine();
			}
		}
		check("CSV total row", last.startsWith("\"\",\"\",\"TOTAL\",100.0,26.55,53.10"));

		file.delete();
		csv.delete();
		System.out.println(failed == 0 ? "All checks passed." : failed + " check(s) FAILED.");
	}

	private static EquipmentType type(String name, double power) {
		EquipmentType type = new EquipmentType();
		type.setName(name);
		type.setDefaultPower(power);
		return type;
	}

	private static Equipment item(String id, EquipmentType type, int quantity, double hours) {
		Equipment item = new Equipment();
		item.setId(id);
		item.setName(id + " group");
		item.setType(type);
		item.setPowerRating(type.getDefaultPower());
		item.setQuantity(quantity);
		item.setHoursPerDay(hours);
		return item;
	}

	private static void same(String name, double expected, double actual) {
		check(name, Math.abs(expected - actual) < 0.000001);
	}

	private static void check(String name, boolean passed) {
		System.out.println((passed ? "PASS  " : "FAIL  ") + name);
		if (!passed) {
			failed++;
		}
	}
}
