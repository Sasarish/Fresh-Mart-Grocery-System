package models;

// Delivery order status
public enum OrderStatus {
	PENDING("Pending"),
	CONFIRMED("Confirmed"),
	PACKED("Packed"),
	OUT_FOR_DELIVERY("Out for Delivery"),
	DELIVERED("Delivered"),
	CANCELLED("Cancelled");

	private final String displayName;

	//Condtructor
	OrderStatus(String displayName) {
		this.displayName = displayName;
	}

	//Function will make sure order can be cancelled before Order status = OUT_FOR_DELIVERY
	public boolean isCancellable() {
		return this.ordinal() < OUT_FOR_DELIVERY.ordinal();
	}

	@Override
	public String toString() {
		return displayName;
	}
}
