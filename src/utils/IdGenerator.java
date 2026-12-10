package utils;

//Generating unique Id for product, orders and invoices
public class IdGenerator {

	private static int productCounter = 0;
	private static int orderCounter = 0;
	private static int invoiceCounter = 0;

	
	private IdGenerator() {
	}

	//ID generator for product
	public static String nextProductId() {
		productCounter++;
		return String.format("P%03d", productCounter);
	}

	//ID generator for Order
	public static String nextOrderId() {
		orderCounter++;
		return String.format("O%03d", orderCounter);
	}

	//ID generator for Invoice
	public static String nextInvoiceId() {
		invoiceCounter++;
		return String.format("INV%03d", invoiceCounter);
	}
}