package energy;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;

/** Writes the energy report to a CSV file, which Excel and Google Sheets can open. */
public class ReportExporter {
	private EnergyCalculator calculator;

	public ReportExporter(EnergyCalculator calculator) {
		this.calculator = calculator;
	}

	/** Returns false when the file could not be written. */
	public boolean writeCsv(Lab lab, File file) {
		try (PrintWriter out = new PrintWriter(file, "UTF-8")) {
			out.println("Type,ID,Name,Share %,Daily kWh,Daily cost (ETB),Monthly kWh,Monthly cost (ETB),"
					+ "Yearly kWh,Yearly cost (ETB)");
			for (int t = 0; t < lab.getTypeCount(); t++) {
				EquipmentType type = lab.getType(t);
				if (!lab.isTypeInUse(type)) {
					continue;
				}
				for (int i = 0; i < lab.getCount(); i++) {
					Equipment item = lab.getEquipment(i);
					if (item.getType() == type) {
						writeRow(out, lab, type.getName(), item.getId(), item.getName(), calculator.dailyEnergy(item));
					}
				}
				writeRow(out, lab, type.getName(), "", "Subtotal", calculator.typeDailyEnergy(lab, type));
			}
			writeRow(out, lab, "", "", "TOTAL", calculator.totalDailyEnergy(lab));
			return !out.checkError();
		} catch (IOException e) {
			return false;
		}
	}

	private void writeRow(PrintWriter out, Lab lab, String type, String id, String name, double daily) {
		double monthly = calculator.monthlyEnergy(daily);
		double yearly = calculator.yearlyEnergy(daily);
		out.printf(Locale.US, "%s,%s,%s,%.1f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f%n", text(type), text(id), text(name),
				calculator.share(lab, daily), daily, calculator.cost(daily), monthly, calculator.cost(monthly), yearly,
				calculator.cost(yearly));
	}

	/** Quotes a value, and stops a spreadsheet from running it as a formula. */
	private String text(String value) {
		if (!value.isEmpty() && "=+-@".indexOf(value.charAt(0)) >= 0) {
			value = "'" + value;
		}
		return "\"" + value.replace("\"", "\"\"") + "\"";
	}
}
