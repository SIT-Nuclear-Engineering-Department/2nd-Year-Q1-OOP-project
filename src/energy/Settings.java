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

	public int getDaysPerMonth() {
		return daysPerMonth;
	}

	public boolean setLabName(String labName) {
		if (labName == null || labName.trim().isEmpty()) {
			return false;
		}
		this.labName = labName.trim();
		return true;
	}

	public boolean setRatePerKwh(double ratePerKwh) {
		if (!(ratePerKwh > 0 && ratePerKwh <= 1000000)) {
			return false;
		}
		this.ratePerKwh = ratePerKwh;
		return true;
	}

	public boolean setDaysPerMonth(int daysPerMonth) {
		if (daysPerMonth < 1 || daysPerMonth > 31) {
			return false;
		}
		this.daysPerMonth = daysPerMonth;
		return true;
	}

	/** True when a report can be calculated. */
	public boolean isComplete() {
		return ratePerKwh > 0 && daysPerMonth > 0;
	}
}
