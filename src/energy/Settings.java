package energy;

/** The core settings that the report depends on: lab name, price and working days. */
public class Settings {
	private String labName = "Computer Lab";
	private double ratePerKwh; // 0 until the user sets it
	private int daysPerMonth; // 0 until the user sets it

	public String getLabName() {
		return labName;
	}

	public double getRatePerKwh() {
		return ratePerKwh;
	}
