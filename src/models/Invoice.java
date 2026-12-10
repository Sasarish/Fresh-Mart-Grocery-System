package models;

import java.time.LocalDate;

//The bill for single order
public class Invoice {

	private final String invoiceId;
	private final Order order;
	private final LocalDate issueDate;
	private final double productTotal;     
	private final double discountAmount;  
	private final double deliveryFee;
	private final double taxAmount;
	private final double finalAmount;      

	//Constructor
	public Invoice(String invoiceId, Order order, double productTotal, double discountAmount,
			double deliveryFee, double taxAmount, double finalAmount) {
		this.invoiceId = invoiceId;
		this.order = order;
		this.issueDate = LocalDate.now();
		this.productTotal = productTotal;
		this.discountAmount = discountAmount;
		this.deliveryFee = deliveryFee;
		this.taxAmount = taxAmount;
		this.finalAmount = finalAmount;
	}

	//Prints the full invoice
	public void display() {
		Customer customer = order.getCustomer();
		String line = "=".repeat(78);

		System.out.println(line);
		System.out.println("                         FRESHMART - INVOICE");
		System.out.println(line);
		System.out.println("Invoice No : " + invoiceId + "        Date: " + issueDate);
		System.out.println("Order No   : " + order.getOrderId());
		System.out.println("Delivery   : " + order.getDeliveryDate() + " (" + order.getTimeSlot() + ")");
		System.out.println("-".repeat(78));
		System.out.println("CUSTOMER DETAILS");
		System.out.println("Name    : " + customer.getFullName());
		System.out.println("NIC     : " + customer.getNic());
		System.out.println("Contact : " + customer.getContactNumber());
		System.out.println("Email   : " + customer.getEmail());
		System.out.println("Address : " + customer.getDeliveryAddress());
		System.out.println("-".repeat(78));
		System.out.printf("%-8s %-20s %-20s %10s %5s%n",
				"ID", "Product", "Category", "Unit Price", "Qty");
		for (OrderItem item : order.getItems()) {
			Product p = item.getProduct();
			System.out.printf("%-8s %-20s %-20s %10.2f %5d%n",
					p.getProductId(), p.getProductName(), p.getCategory(),
					item.getUnitPrice(), item.getQuantity());
		}
		System.out.println("-".repeat(78));
		System.out.printf("%-60s LKR %10.2f%n", "Product total", productTotal);
		
		double shownDiscount = (discountAmount == 0) ? 0.0 : -discountAmount;
		System.out.printf("%-60s LKR %10.2f%n", "Discount applied", shownDiscount);		
		
		System.out.printf("%-60s LKR %10.2f%n", "Delivery fee", deliveryFee);
		System.out.printf("%-60s LKR %10.2f%n", "Tax added", taxAmount);
		System.out.println("-".repeat(78));
		System.out.printf("%-60s LKR %10.2f%n", "FINAL PAYABLE AMOUNT", finalAmount);
		System.out.println(line);
	}

	//Getters 
	public String getInvoiceId() {
		return invoiceId;
	}

	public Order getOrder() {
		return order;
	}

	public LocalDate getIssueDate() {
		return issueDate;
	}

	public double getProductTotal() {
		return productTotal;
	}

	public double getDiscountAmount() {
		return discountAmount;
	}

	public double getDeliveryFee() {
		return deliveryFee;
	}

	public double getTaxAmount() {
		return taxAmount;
	}

	public double getFinalAmount() {
		return finalAmount;
	}
}