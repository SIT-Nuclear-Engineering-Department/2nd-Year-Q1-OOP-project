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
