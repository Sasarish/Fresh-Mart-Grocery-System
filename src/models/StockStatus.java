package models;

//Stock status of a product
public enum StockStatus {
	IN_STOCK("In Stock"),
	LOW_STOCK("Low Stock"),
	OUT_OF_STOCK("Out of Stock");

	private final String displayName;

	StockStatus(String displayName) {
		this.displayName = displayName;
	}

	//	//This function will make sure that, products must be in stock in order to create a order
	public boolean isOrderable() {
		return this == IN_STOCK;
	}

	@Override
	public String toString() {
		return displayName;
	}
}
