package models;


public class OrderItem {

	private final Product product;
	private final int quantity;
	private final double unitPrice;

	//Constructor
	public OrderItem(Product product, int quantity) {
		this.product = product;
		this.quantity = quantity;
		this.unitPrice = product.getUnitPrice();
	}

	// calculating total = Unit Price x Quantity
	public double getLineTotal() {
		return unitPrice * quantity;
	}

	public Category getCategory() {
		return product.getCategory();
	}

	//Getters
	public Product getProduct() {
		return product;
	}

	public int getQuantity() {
		return quantity;
	}

	public double getUnitPrice() {
		return unitPrice;
	}
}