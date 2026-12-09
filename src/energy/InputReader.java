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
