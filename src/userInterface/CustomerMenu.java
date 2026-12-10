package userInterface;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import models.Category;
import models.Customer;
import models.DeliveryTimeSlot;
import models.Order;
import models.Product;
import services.CustomerService;
import services.OrderService;
import services.ProductService;
import utils.DateUtil;
import utils.InputValidator;

//Console menu for a logged-in customer
public class CustomerMenu {

	private final Scanner scanner;
	private final Customer customer;                 
	private final ProductService productService;
	private final CustomerService customerService;
	private final OrderService orderService;

	//Constructor
	public CustomerMenu(Scanner scanner, Customer customer, ProductService productService,
			CustomerService customerService, OrderService orderService) {
		this.scanner = scanner;
		this.customer = customer;
		this.productService = productService;
		this.customerService = customerService;
		this.orderService = orderService;
	}

	//Main loop of the customer menu - returns when the customer logs out
	public void show() {
		boolean running = true;
		while (running) {
			ConsoleHelper.printTitle("CUSTOMER MENU - Welcome, " + customer.getFullName());
			System.out.println("  1. Browse products by category");
			System.out.println("  2. Search products (name or ID)");
			System.out.println("  3. Place a delivery order");
			System.out.println("  4. View order history");
			System.out.println("  5. View an invoice");
			System.out.println("  6. Cancel an order");
			System.out.println("  7. My account");
			System.out.println("  0. Logout");
			int choice = InputValidator.readInt(scanner, "Enter choice: ", 0, 7);

			try {
				switch (choice) {
				case 1: browseByCategory(); break;
				case 2: searchProducts(); break;
				case 3: placeOrder(); break;
				case 4: viewOrderHistory(); break;
				case 5: viewInvoice(); break;
				case 6: cancelOrder(); break;
				case 7: manageAccount(); break;
				case 0: running = false; break;
				default: break;
				}
			} catch (IllegalArgumentException e) {
				ConsoleHelper.printError(e.getMessage());
			}
		}
	}

	// Browsing and searching 

	//Print products by category
	private void browseByCategory() {
		ConsoleHelper.printTitle("BROWSE PRODUCTS");
		Category category = ConsoleHelper.chooseFromList(scanner, "Select category:", Category.values());
		ConsoleHelper.printProducts(productService.getProductsByCategory(category));
	}

	//Search products by name or id with optional category filter
	private void searchProducts() {
		ConsoleHelper.printTitle("SEARCH PRODUCTS");
		String keyword = InputValidator.readNonEmpty(scanner, "Enter product name or ID: ");

		//Optional filter with category
		List<Product> results;
		if (ConsoleHelper.confirm(scanner, "Search inside one category only?")) {
			Category category = ConsoleHelper.chooseFromList(scanner, "Select category:", Category.values());
			results = productService.searchProducts(keyword, category);
		} else {
			results = productService.searchProducts(keyword);
		}
		ConsoleHelper.printProducts(results);
	}

	//Placing an order

	//Placing order
	private void placeOrder() {
		Map<Product, Integer> cart = new LinkedHashMap<>();
		boolean ordering = true;
		while (ordering) {
			ConsoleHelper.printTitle("PLACE ORDER - Items in cart: " + cart.size());
			System.out.println("  1. Add product to cart");
			System.out.println("  2. View cart");
			System.out.println("  3. Remove product from cart");
			System.out.println("  4. Checkout");
			System.out.println("  0. Cancel and go back");
			int choice = InputValidator.readInt(scanner, "Enter choice: ", 0, 4);

			switch (choice) {
			case 1: addToCart(cart); break;
			case 2: viewCart(cart); break;
			case 3: removeFromCart(cart); break;
			case 4:
				//Leave the cart menu only when the order was placed successfully
				if (checkout(cart)) {
					ordering = false;
				}
				break;
			case 0: ordering = false; break;
			default: break;
			}
		}
	}

	//Adding products to cart
	private void addToCart(Map<Product, Integer> cart) {
		String id = InputValidator.readNonEmpty(scanner, "Product ID: ");
		Product product = productService.findById(id);
		if (product == null) {
			ConsoleHelper.printError("No product found with ID " + id + ".");
			return;
		}
		if (!product.getStockStatus().isOrderable()) {
			ConsoleHelper.printError(product.getProductName() + " is " + product.getStockStatus()
					+ " and cannot be ordered.");
			return;
		}
		else {
			int available = product.getStockQuantity();
			int alreadyInCart = cart.getOrDefault(product, 0);
			int quantity = InputValidator.readInt(scanner,"Quantity (available: " + available + "): ", 1, available);
			if (alreadyInCart + quantity > available) {
				ConsoleHelper.printError("You already have " + alreadyInCart
						+ " in your cart; only " + available + " are available in total.");
				return;
			}
			else {
				cart.put(product, alreadyInCart + quantity);
				ConsoleHelper.printSuccess(quantity + " x " + product.getProductName() + " added to cart.");
			}
		}
	}

	//view own cart
	private void viewCart(Map<Product, Integer> cart) {
		if (cart.isEmpty()) {
			System.out.println("  Your cart is empty.");
			return;
		}
		else {
			System.out.println(String.format("%-8s %-22s %12s %5s %14s",
					"ID", "Product", "Unit Price", "Qty", "Line Total"));
			System.out.println("-".repeat(65));
			double total = 0;
			for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
				Product product = entry.getKey();
				int quantity = entry.getValue();
				double lineTotal = product.getUnitPrice() * quantity;
				total += lineTotal;
				System.out.println(String.format("%-8s %-22s %12.2f %5d %14.2f",
						product.getProductId(), product.getProductName(),
						product.getUnitPrice(), quantity, lineTotal));
			}
			System.out.println("-".repeat(65));
			System.out.println(String.format("%-50s LKR %10.2f", "Product total (before discount, delivery and tax)", total));
		};
	}

	//Remove product from the cart
	private void removeFromCart(Map<Product, Integer> cart) {
		if (cart.isEmpty()) {
			System.out.println("  Your cart is empty.");
			return;
		}
		else {
			String id = InputValidator.readNonEmpty(scanner, "Product ID to remove: ");
			Product product = productService.findById(id);
			if (product != null && cart.remove(product) != null) {
				ConsoleHelper.printSuccess(product.getProductName() + " removed from cart.");
			} else {
				ConsoleHelper.printError("That product is not in your cart.");
			}
		}
	}

	//Asks for the delivery date and slot, then places the order.
	private boolean checkout(Map<Product, Integer> cart) {
		if (cart.isEmpty()) {
			ConsoleHelper.printError("Your cart is empty. Add at least one product first.");
			return false;
		}
		else {
			viewCart(cart);
			LocalDate deliveryDate = askForDeliveryDate();
			DeliveryTimeSlot timeSlot = ConsoleHelper.chooseFromList(scanner,
					"Select delivery time slot:", DeliveryTimeSlot.values());

			System.out.println("  Delivery to: " + customer.getDeliveryAddress());
			if (!ConsoleHelper.confirm(scanner, "Confirm and place this order?")) {
				System.out.println("  Order not placed.");
				return false;
			}
			else {
				try {
					Order order = orderService.placeOrder(customer, cart, deliveryDate, timeSlot);
					ConsoleHelper.printSuccess("Order " + order.getOrderId() + " placed. Your invoice:");
					order.getInvoice().display();
					return true;
				} catch (IllegalArgumentException e) {
					ConsoleHelper.printError(e.getMessage());
					return false;
				}
			}
		}
	}

	//Keeps asking until a valid delivery date 
	private LocalDate askForDeliveryDate() {
		while (true) {
			String text = InputValidator.readNonEmpty(scanner,
					"Delivery date (yyyy-MM-dd, earliest " + DateUtil.earliestDeliveryDate() + "): ");
			LocalDate date = DateUtil.parseDate(text);
			if (date == null) {
				ConsoleHelper.printError("Invalid date. Use the format yyyy-MM-dd (e.g. 2026-12-05).");
			} else if (!DateUtil.isValidDeliveryDate(date)) {
				ConsoleHelper.printError("Same-day or past delivery is not allowed.");
			} else {
				return date;
			}
		}
	}

	//Order history, invoice, cancellation 
	private void viewOrderHistory() {
		ConsoleHelper.printTitle("MY ORDER HISTORY");
		List<Order> history = orderService.getOrdersByCustomer(customer.getNic());
		if (history.isEmpty()) {
			System.out.println("  You have not placed any orders yet.");
			return;
		}
		else {
			for (Order order : history) {
				System.out.println(order);
			}
		}
	}

	//View a single invoice details by invoice id
	private void viewInvoice() {
		ConsoleHelper.printTitle("VIEW INVOICE");
		String orderId = InputValidator.readNonEmpty(scanner, "Order ID: ");
		Order order = orderService.findById(orderId);
		//An order will show only to the customer who owns it
		if (order == null || !order.getCustomer().getNic().equals(customer.getNic())) {
			ConsoleHelper.printError("No order found with ID " + orderId + " on your account.");
			return;
		}
		else {
			order.getInvoice().display();
		}
	}

	//Cancel order
	private void cancelOrder() {
		ConsoleHelper.printTitle("CANCEL AN ORDER");
		viewOrderHistory();
		if (orderService.getOrdersByCustomer(customer.getNic()).isEmpty()) {
			return;
		}
		String orderId = InputValidator.readNonEmpty(scanner, "Order ID to cancel: ");
		if (ConsoleHelper.confirm(scanner, "Cancel order " + orderId.toUpperCase() + "?")) {
			orderService.cancelOrder(orderId, customer);
			ConsoleHelper.printSuccess("Order " + orderId.toUpperCase() + " has been cancelled.");
		}
	}

	
	// Account maintain

	private void manageAccount() {
		ConsoleHelper.printTitle("MY ACCOUNT");
		System.out.println("  NIC     : " + customer.getNic());
		System.out.println("  Name    : " + customer.getFullName());
		System.out.println("  Contact : " + customer.getContactNumber());
		System.out.println("  Address : " + customer.getDeliveryAddress());
		System.out.println("  Email   : " + customer.getEmail());

		if (ConsoleHelper.confirm(scanner, "Do you want to update your details?")) {
			String name = ConsoleHelper.readName(scanner, "New full name: ");
			String contact = ConsoleHelper.readContactNumber(scanner, "New contact number: ");
			String address = ConsoleHelper.readAddress(scanner, "New delivery address: ");
			String email = ConsoleHelper.readEmail(scanner, "New email: ");
			customerService.updateCustomer(customer.getNic(), name, contact, address, email);
			ConsoleHelper.printSuccess("Your account has been updated.");
		}
	}
}