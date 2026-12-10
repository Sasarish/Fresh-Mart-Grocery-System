package models;

//The four product categories.
public enum Category {
	//                       name                   deliveryFee  minOrderValue  discountRate  taxRate
	VEGETABLES            ("Vegetables",            300.0,       2000.0,        0.05,         0.05),
	FRUITS                ("Fruits",                350.0,       2500.0,        0.05,         0.05),
	DAIRY                 ("Dairy",                 400.0,       3000.0,        0.08,         0.08),
	HOUSEHOLD_ESSENTIALS  ("Household Essentials",  500.0,       4000.0,        0.10,         0.10);

	private final String displayName;
	private final double deliveryFee;
	private final double minimumOrderValue;
	private final double discountRate;
	private final double taxRate;

	//Constructor
	Category(String displayName, double deliveryFee, double minimumOrderValue,
			double discountRate, double taxRate) {
		this.displayName = displayName;
		this.deliveryFee = deliveryFee;
		this.minimumOrderValue = minimumOrderValue;
		this.discountRate = discountRate;
		this.taxRate = taxRate;
	}

	//Getter functions
	public String getDisplayName() {
		return displayName;
	}

	public double getDeliveryFee() {
		return deliveryFee;
	}

	public double getMinimumOrderValue() {
		return minimumOrderValue;
	}

	public double getDiscountRate() {
		return discountRate;
	}

	public double getTaxRate() {
		return taxRate;
	}

	//Console printing of the category
	@Override
	public String toString() {
		return displayName;
	}
}
