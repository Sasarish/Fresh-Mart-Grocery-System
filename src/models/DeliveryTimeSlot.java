package models;

//Time slots for delivery
public enum DeliveryTimeSlot {
	MORNING_EARLY("8:00 AM - 10:00 AM"),
	MORNING_LATE("10:00 AM - 12:00 PM"),
	AFTERNOON("2:00 PM - 4:00 PM"),
	EVENING("4:00 PM - 6:00 PM");

	private final String label;

	//Constructore
	DeliveryTimeSlot(String label) {
		this.label = label;
	}

	@Override
	public String toString() {
		return label;
	}
}
