package energy;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * Saves the settings, types and equipment to a text file and loads them again.
 * Each line starts with SETTINGS, TYPE or EQUIPMENT, and the values are separated by tabs.
 */
public class DataStore {
	public static final String DEFAULT_FILE = "lab-data.txt";

	private File file;
	private String message = "";

	public DataStore(String fileName) {
		this.file = new File(fileName);
	}

	public boolean exists() {
		return file.exists();
	}

	/** Returns false when the file could not be written. */
	public boolean save(Lab lab) {
		// Write a new file first, so a failure cannot damage the old one.
		File temp = new File(file.getPath() + ".tmp");
		try (PrintWriter out = new PrintWriter(temp, "UTF-8")) {
			Settings settings = lab.getSettings();
			writeLine(out, "SETTINGS", settings.getLabName(), "" + settings.getRatePerKwh(),
					"" + settings.getDaysPerMonth());
			for (int i = 0; i < lab.getTypeCount(); i++) {
				EquipmentType type = lab.getType(i);
				writeLine(out, "TYPE", type.getName(), "" + type.getDefaultPower());
			}
			for (int i = 0; i < lab.getCount(); i++) {
				Equipment item = lab.getEquipment(i);
				writeLine(out, "EQUIPMENT", item.getId(), item.getName(), item.getType().getName(),
						"" + item.getPowerRating(), "" + item.getQuantity(), "" + item.getHoursPerDay(),
						"" + item.getUsageFactor());
			}
			if (out.checkError()) {
				return false;
			}
		} catch (IOException e) {
			return false;
		}
		file.delete();
		return temp.renameTo(file);
	}
