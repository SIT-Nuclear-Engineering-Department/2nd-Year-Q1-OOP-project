package energy;

import java.util.Locale;
import java.util.Scanner;

/**
 * Reads one line at a time and checks that numbers really are numbers,
 * so typing letters never crashes the program.
 */
public class InputReader {
	private Scanner keyboard = new Scanner(System.in);

	public String readLine(String prompt) {
		System.out.print(prompt);
		if (!keyboard.hasNextLine()) {
			System.out.println();
			System.out.println("Input closed. Goodbye.");
			System.exit(0);
		}
		return keyboard.nextLine().trim();
	}

	public int readInt(String prompt) {
		while (true) {
			Scanner line = new Scanner(readLine(prompt));
			line.useLocale(Locale.US);
			if (line.hasNextInt()) {
				int value = line.nextInt();
				if (!line.hasNext()) {
					return value;
				}
			}
			System.out.println("Please enter a whole number.");
		}
	}

	public double readDouble(String prompt) {
		while (true) {
			String text = readLine(prompt);
			double value = parseDouble(text);
			if (!Double.isNaN(value)) {
				return value;
			}
			System.out.println("Please enter a number.");
		}
	}

	/** Like readDouble, but an empty line gives the default value. */
	public double readDouble(String prompt, double defaultValue) {
		while (true) {
			String text = readLine(prompt);
			if (text.isEmpty()) {
				return defaultValue;
			}
			double value = parseDouble(text);
			if (!Double.isNaN(value)) {
				return value;
			}
			System.out.println("Please enter a number.");
		}
	}

	/** Returns NaN when the text is not a normal number. */
	private double parseDouble(String text) {
		Scanner line = new Scanner(text);
		line.useLocale(Locale.US);
		if (line.hasNextDouble()) {
			double value = line.nextDouble();
			if (!line.hasNext() && Double.isFinite(value)) {
				return value;
			}
		}
		return Double.NaN;
	}
}
