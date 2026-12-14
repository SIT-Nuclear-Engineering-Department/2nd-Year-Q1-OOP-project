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
