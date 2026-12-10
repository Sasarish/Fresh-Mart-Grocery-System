package userInterface;

import java.util.List;
import java.util.Scanner;

import models.Category;
import models.Order;
import models.OrderStatus;
import models.Product;
import models.StockStatus;
import services.OrderService;
import services.ProductService;
import utils.InputValidator;

//Console menu for the admin
public class AdminMenu {

	private final Scanner scanner;
	private final ProductService productService;
	private final OrderService orderService;

	//Only the customer can cancel their own order
	private static final OrderStatus[] SETTABLE_STATUSES = {
			OrderStatus.PENDING, OrderStatus.CONFIRMED, OrderStatus.PACKED,
			OrderStatus.OUT_FOR_DELIVERY, OrderStatus.DELIVERED };

	//Constructor
	public AdminMenu(Scanner scanner, ProductService productService, OrderService orderService) {
		this.scanner = scanner;
		this.productService = productService;
		this.orderService = orderService;
	}

	//Main menu loop of the admin menu. returns when the admin logs out
	public void show() {
		boolean running = true;
		while (running) {
			ConsoleHelper.printTitle("ADMIN MENU");
			System.out.println("  1. Add product");
			System.out.println("  2. Update product details");
			System.out.println("  3. Remove product");
			System.out.println("  4. Update stock quantity");
			System.out.println("  5. Update stock status");
			System.out.println("  6. View inventory by category");
			System.out.println("  7. View all products");
			System.out.println("  8. View all orders");
			System.out.println("  9. Update order status");
			System.out.println("  0. Logout");
			int choice = InputValidator.readInt(scanner, "Enter choice: ", 0, 9);

			
			try {
				switch (choice) {
				case 1: addProduct(); break;
				case 2: updateProduct(); break;
				case 3: removeProduct(); break;
				case 4: updateStockQuantity(); break;
				case 5: updateStockStatus(); break;
				case 6: viewInventoryByCategory(); break;
				case 7: ConsoleHelper.printProducts(productService.getAllProducts()); break;
				case 8: viewAllOrders(); break;
				case 9: updateOrderStatus(); break;
				case 0: running = false; break;
				default: break;
				}
			} catch (IllegalArgumentException e) {
				ConsoleHelper.printError(e.getMessage());
			}
		}
	}

	//Menu actions

	//Adding new product
	private void addProduct() {
		ConsoleHelper.printTitle("ADD PRODUCT");
		String name = InputValidator.readNonEmpty(scanner, "Product name: ");
		Category category = ConsoleHelper.chooseFromList(scanner, "Select category:", Category.values());
		double price = InputValidator.readPositiveDouble(scanner, "Unit price (LKR): ");
		int quantity = InputValidator.readInt(scanner, "Opening stock quantity: ", 0, 100000);

		Product product = productService.addProduct(name, category, price, quantity);
		ConsoleHelper.printSuccess("Product added with ID " + product.getProductId() + ".");
	}

	//Update product
	private void updateProduct() {
		ConsoleHelper.printTitle("UPDATE PRODUCT");
		Product product = askForProduct();
		System.out.println("  Current details: " + product);
		System.out.println("  Enter the new details:");
		String name = InputValidator.readNonEmpty(scanner, "Product name: ");
		Category category = ConsoleHelper.chooseFromList(scanner, "Select category:", Category.values());
		double price = InputValidator.readPositiveDouble(scanner, "Unit price (LKR): ");

		productService.updateProduct(product.getProductId(), name, category, price);
		ConsoleHelper.printSuccess("Product " + product.getProductId() + " updated.");
	}

	//Delete product
	private void removeProduct() {
		ConsoleHelper.printTitle("REMOVE PRODUCT");
		Product product = askForProduct();
		System.out.println("  " + product);
		if (ConsoleHelper.confirm(scanner, "Are you sure you want to remove this product?")) {
			productService.removeProduct(product.getProductId());
			ConsoleHelper.printSuccess("Product removed.");
		} else {
			System.out.println("  Removal cancelled.");
		}
	}
	
    //Update product stock
	private void updateStockQuantity() {
		ConsoleHelper.printTitle("UPDATE STOCK QUANTITY");
		Product product = askForProduct();
		System.out.println("  Current stock: " + product.getStockQuantity() + " (" + product.getStockStatus() + ")");
		int quantity = InputValidator.readInt(scanner, "New stock quantity: ", 0, 100000);

		productService.updateStockQuantity(product.getProductId(), quantity);
		ConsoleHelper.printSuccess("Stock updated. Status is now " + product.getStockStatus() + ".");
	}

	//update stock status
	private void updateStockStatus() {
		ConsoleHelper.printTitle("UPDATE STOCK STATUS");
		Product product = askForProduct();
		System.out.println("  Current status: " + product.getStockStatus());
		StockStatus status = ConsoleHelper.chooseFromList(scanner, "Select new status:", StockStatus.values());

		productService.updateStockStatus(product.getProductId(), status);
		ConsoleHelper.printSuccess("Status updated to " + status + ".");
	}

	//Print products by category
	private void viewInventoryByCategory() {
		ConsoleHelper.printTitle("INVENTORY BY CATEGORY");
		Category category = ConsoleHelper.chooseFromList(scanner, "Select category:", Category.values());
		ConsoleHelper.printProducts(productService.getProductsByCategory(category));
	}

	//Print all orders
	private void viewAllOrders() {
		ConsoleHelper.printTitle("ALL ORDERS");
		List<Order> orders = orderService.getAllOrders();
		if (orders.isEmpty()) {
			System.out.println("  No orders have been placed yet.");
			return;
		}
		for (Order order : orders) {
			System.out.println(order + "  Customer: " + order.getCustomer());
		}
	}

	//Update an order status
	private void updateOrderStatus() {
		ConsoleHelper.printTitle("UPDATE ORDER STATUS");
		String orderId = InputValidator.readNonEmpty(scanner, "Order ID: ");
		Order order = orderService.findById(orderId);
		if (order == null) {
			ConsoleHelper.printError("No order found with ID " + orderId + ".");
			return;
		}
		else {
			System.out.println("  " + order);
			OrderStatus status = ConsoleHelper.chooseFromList(scanner, "Select new status:", SETTABLE_STATUSES);

			orderService.updateOrderStatus(order.getOrderId(), status);
			ConsoleHelper.printSuccess("Order " + order.getOrderId() + " is now " + status + ".");
		};
	}

	//Helper

	//Finding product throgh id from user until getting existing product id
	private Product askForProduct() {
		while (true) {
			String id = InputValidator.readNonEmpty(scanner, "Product ID (e.g. P001): ");
			Product product = productService.findById(id);
			if (product != null) {
				return product;
			}
			else {
				ConsoleHelper.printError("No product found with ID " + id + ". Try again.");
			}
		}
	}
}