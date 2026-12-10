package energy;

/**
 * Starting types and equipment, so the program is not empty when it opens.
 * The values are typical examples, not measurements: change or remove them to match the real lab.
 */
public class SampleData {

	public static void load(Lab lab) {
		EquipmentType computer = addType(lab, "Computer", 150);
		EquipmentType monitor = addType(lab, "Monitor", 30);
		EquipmentType airConditioner = addType(lab, "Air conditioner", 1500);
		EquipmentType light = addType(lab, "Light", 40);
		EquipmentType fan = addType(lab, "Fan", 70);
		EquipmentType printer = addType(lab, "Printer", 300);

		addEquipment(lab, "C1", "Student PCs", computer, 20, 8);
		addEquipment(lab, "M1", "PC screens", monitor, 20, 8);
		addEquipment(lab, "A1", "Room AC", airConditioner, 2, 6);
		addEquipment(lab, "L1", "Ceiling lights", light, 12, 8);
		addEquipment(lab, "F1", "Ceiling fans", fan, 4, 8);
		addEquipment(lab, "P1", "Lab printer", printer, 1, 2);
	}
