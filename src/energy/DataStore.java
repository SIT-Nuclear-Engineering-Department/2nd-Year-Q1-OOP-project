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

	/** Fills an empty lab from the file. Returns false when the file cannot be read or is damaged. */
	public boolean load(Lab lab) {
		try (Scanner in = new Scanner(file, "UTF-8")) {
			while (in.hasNextLine()) {
				String[] part = in.nextLine().split("\t", -1);
				if (part[0].equals("SETTINGS")) {
					Settings settings = lab.getSettings();
					settings.setLabName(part[1]);
					// These stay empty (0) until the user has entered them.
					settings.setRatePerKwh(Double.parseDouble(part[2]));
					settings.setDaysPerMonth(Integer.parseInt(part[3]));
				} else if (part[0].equals("TYPE")) {
					EquipmentType type = new EquipmentType();
					if (!(type.setName(part[1]) && type.setDefaultPower(Double.parseDouble(part[2]))
							&& lab.addType(type))) {
						return false;
					}
				} else if (part[0].equals("EQUIPMENT")) {
					int typeIndex = lab.indexOfType(part[3]);
					Equipment item = new Equipment();
					if (typeIndex < 0 || lab.indexOfId(part[1]) >= 0
							|| !(item.setId(part[1]) && item.setName(part[2]) && item.setType(lab.getType(typeIndex))
									&& item.setPowerRating(Double.parseDouble(part[4]))
									&& item.setQuantity(Integer.parseInt(part[5]))
									&& item.setHoursPerDay(Double.parseDouble(part[6]))
									&& item.setUsageFactor(Double.parseDouble(part[7])) && lab.add(item))) {
						return false;
					}
				} else {
					return false;
				}
			}
			return in.ioException() == null;
		} catch (IOException | NumberFormatException | ArrayIndexOutOfBoundsException e) {
			return false;
		}
	}

	/**
	 * Returns the saved laboratory, or one with sample data the first time.
	 * A damaged file is kept as a .bak copy. getMessage() says what happened.
	 */
	public Lab open(int typeCapacity, int equipmentCapacity) {
		Lab lab = new Lab(typeCapacity, equipmentCapacity);
		if (!exists()) {
			SampleData.load(lab);
			message = "Sample equipment is loaded. Your changes will be saved.";
		} else if (load(lab)) {
			message = "Saved data loaded.";
		} else {
			File backup = new File(file.getPath() + ".bak");
			backup.delete();
			file.renameTo(backup);
			lab = new Lab(typeCapacity, equipmentCapacity);
			SampleData.load(lab);
			message = "The saved file was damaged and was kept as " + backup.getName() + ". Sample data is loaded.";
		}
		return lab;
	}

	public String getMessage() {
		return message;
	}

	private void writeLine(PrintWriter out, String... values) {
		for (int i = 0; i < values.length; i++) {
			if (i > 0) {
				out.print('\t');
			}
			out.print(values[i].replace('\t', ' '));
		}
		out.println();
	}
}
