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
