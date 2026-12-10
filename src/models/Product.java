	package models;

public class Product {

	//If the stock was below 10, it will consider as low stock
	public static final int LOW_STOCK_THRESHOLD = 10;

	//productId is must be unique
	private final String productId;      
	private String productName;
	private Category category;
	private double unitPrice;
	private int stockQuantity;
	private StockStatus stockStatus;

	//Constructor 
	public Product(String productId, String productName, Category category,
			double unitPrice, int stockQuantity) {
		this.productId = productId;
		this.productName = productName;
		this.category = category;
		this.unitPrice = unitPrice;
		setStockQuantity(stockQuantity);
	}

	//Updates the product quantity 
	public void setStockQuantity(int stockQuantity) {
		this.stockQuantity = stockQuantity;
		if (stockQuantity <= 0) {
			this.stockStatus = StockStatus.OUT_OF_STOCK;
		} else if (stockQuantity <= LOW_STOCK_THRESHOLD) {
			this.stockStatus = StockStatus.LOW_STOCK;
		} else {
			this.stockStatus = StockStatus.IN_STOCK;
		}
	}


	//Getters and setters
	public String getProductId() {
		return productId;
	}

	public String getProductName() {
		return productName;
	}


	public Category getCategory() {
		return category;
	}


	public double getUnitPrice() {
		return unitPrice;
	}
	
	//Admin can override the status manually 
	public void setStockStatus(StockStatus stockStatus) {
		this.stockStatus = stockStatus;
	}
	
	public void setProductName(String productName) {
		this.productName = productName;
	}

	public void setUnitPrice(double unitPrice) {
		this.unitPrice = unitPrice;
	}
	
	public void setCategory(Category category) {
		this.category = category;
	}

	public int getStockQuantity() {
		return stockQuantity;
	}

	public StockStatus getStockStatus() {
		return stockStatus;
	}

	//Products console printing format
	@Override
	public String toString() {
		return String.format("%-8s %-22s %-22s LKR %9.2f  Qty: %-5d %s",
				productId, productName, category, unitPrice, stockQuantity, stockStatus);
	}
}