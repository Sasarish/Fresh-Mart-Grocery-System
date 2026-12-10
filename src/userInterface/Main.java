package userInterface;

import java.util.Scanner;

import models.Admin;
import models.Customer;
import services.BillingService;
import services.CustomerService;
import services.OrderService;
import services.ProductService;
import utils.InputValidator;

//Entry point of the FreshMart Grocery Delivery System.
public class Main {

	private static final int MAX_LOGIN_ATTEMPTS = 3;

	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in);

		//Create the services 
		ProductService productService = new ProductService();
		CustomerService customerService = new CustomerService();
		BillingService billingService = new BillingService();
		OrderService orderService = new OrderService(billingService);

		//Creating sample data for products, customer and admin
		productService.loadSampleProducts();
		customerService.registerCustomer("912345678V", "Sasarish", "0771234567",
				"No. 12, obeysekara pura , Rajagiriya", "sasarish@example.com");
		Admin admin = new Admin("System Administrator", "0112345678",
				"admin@freshmart.lk", "admin", "admin123");

		boolean running = true;
		while (running) {
			ConsoleHelper.printTitle("FRESHMART GROCERY DELIVERY SYSTEM");
			System.out.println("  1. Admin login");
			System.out.println("  2. Customer login");
			System.out.println("  3. Register as a new customer");
			System.out.println("  0. Exit");
			int choice = InputValidator.readInt(scanner, "Enter choice: ", 0, 3);

			switch (choice) {
			case 1:
				if (adminLogin(scanner, admin)) {
					new AdminMenu(scanner, productService, orderService).show();
				}
				break;
			case 2:
				Customer customer = customerLogin(scanner, customerService);
				if (customer != null) {
					new CustomerMenu(scanner, customer, productService,
							customerService, orderService).show();
				}
				break;
			case 3:
				registerCustomer(scanner, customerService);
				break;
			case 0:
				running = false;
				break;
			default:
				break;
			}
		}
		System.out.println("Thank you for using FreshMart. Goodbye!");
		scanner.close();
	}

	//Allows up to 3 attempts to enter the admin username and password
	private static boolean adminLogin(Scanner scanner, Admin admin) {
		ConsoleHelper.printTitle("ADMIN LOGIN");
		for (int attempt = 1; attempt <= MAX_LOGIN_ATTEMPTS; attempt++) {
			String username = InputValidator.readNonEmpty(scanner, "Username: ");
			String password = InputValidator.readNonEmpty(scanner, "Password: ");
			if (admin.adminLogin(username, password)) {
				ConsoleHelper.printSuccess("Login successful.");
				return true;
			}
			ConsoleHelper.printError("Incorrect username or password. Attempt "
					+ attempt + " of " + MAX_LOGIN_ATTEMPTS + ".");
		}
		ConsoleHelper.printError("Too many failed attempts. Returning to the main menu.");
		return false;
	}

	//Customers log in with their NIC. 
	private static Customer customerLogin(Scanner scanner, CustomerService customerService) {
		ConsoleHelper.printTitle("CUSTOMER LOGIN");
		String nic = InputValidator.readNonEmpty(scanner, "Enter your NIC: ");
		Customer customer = customerService.findByNic(nic);
		if (customer == null) {
			ConsoleHelper.printError("No account found for this NIC. Please register first.");
		}
		return customer;
	}

	//Saving customer the registration details
	private static void registerCustomer(Scanner scanner, CustomerService customerService) {
		ConsoleHelper.printTitle("CUSTOMER REGISTRATION");
		String nic;
		while (true) {
			nic = ConsoleHelper.readNic(scanner, "NIC: ");
			if (customerService.findByNic(nic) == null) {
				break;
			}
			ConsoleHelper.printError("A customer with this NIC is already registered.");
		}
		String name = ConsoleHelper.readName(scanner, "Full name: ");
		String contact = ConsoleHelper.readContactNumber(scanner, "Contact number: ");
		String address = ConsoleHelper.readAddress(scanner, "Delivery address: ");
		String email = ConsoleHelper.readEmail(scanner, "Email address: ");

		customerService.registerCustomer(nic, name, contact, address, email);
		ConsoleHelper.printSuccess("Registration complete. You can now log in with your NIC.");
	}
}