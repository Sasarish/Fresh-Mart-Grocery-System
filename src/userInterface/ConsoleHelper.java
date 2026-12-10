package userInterface;

import java.util.List;
import java.util.Scanner;

import models.Product;
import utils.InputValidator;

//Shared common console helpers used by Main, AdminMenu and CustomerMenu
public class ConsoleHelper {

	//Constructor
	private ConsoleHelper() {
	}

	//Messages and layout

	public static void printTitle(String title) {
		System.out.println();
		//Repeat "=" 70 times
		System.out.println("=".repeat(70));
		System.out.println("  " + title);
		System.out.println("=".repeat(70));
	}

	public static void printSuccess(String message) {
		System.out.println("  [SUCCESS] " + message);
	}

	public static void printError(String message) {
		System.out.println("  [ERROR] " + message);
	}

	//Prints a list of products as a table with a header row
	public static void printProducts(List<Product> products) {
		if (products.isEmpty()) {
			System.out.println("  No products found.");
			return;
		}
		System.out.println(String.format("%-8s %-22s %-22s %13s  %-10s %s",
				"ID", "Product", "Category", "Unit Price", "Stock", "Status"));
		System.out.println("-".repeat(95));
		for (Product product : products) {
			System.out.println(product);
		}
	}

	//Choices

	//Choosing list (enum)
	public static <T> T chooseFromList(Scanner scanner, String title, T[] options) {
		System.out.println(title);
		for (int i = 0; i < options.length; i++) {
			System.out.println("  " + (i + 1) + ". " + options[i]);
		}
		int choice = InputValidator.readInt(scanner, "Enter choice: ", 1, options.length);
		return options[choice - 1];
	}

	//Asks a yes/no question
	public static boolean confirm(Scanner scanner, String question) {
		while (true) {
			System.out.print(question + " (Y/N): ");
			String answer = scanner.nextLine().trim().toUpperCase();
			if (answer.equals("Y")) {
				return true;
			}
			if (answer.equals("N")) {
				return false;
			}
			else {
				System.out.println("  Please enter Y or N.");
			}
		}
	}

	//Validated text input - Keeps asks until get valid input

	public static String readNic(Scanner scanner, String prompt) {
		while (true) {
			String nic = InputValidator.readNonEmpty(scanner, prompt);
			if (InputValidator.isValidNic(nic)) {
				return nic;
			}
			else {
				printError("Invalid NIC. Use 9 digits + V/X (e.g. 912345678V) or 12 digits.");
			}
		}
	}

	public static String readName(Scanner scanner, String prompt) {
		while (true) {
			String name = InputValidator.readNonEmpty(scanner, prompt);
			if (InputValidator.isValidName(name)) {
				return name;
			}
			else {
				printError("Name must contain letters only (at least 2 characters).");
			}
		}
	}

	public static String readContactNumber(Scanner scanner, String prompt) {
		while (true) {
			String number = InputValidator.readNonEmpty(scanner, prompt);
			if (InputValidator.isValidContactNumber(number)) {
				return number;
			}
			else {
				printError("Enter 10 digits starting with 0 (e.g. 0771234567).");
			}		
		}
	}

	public static String readAddress(Scanner scanner, String prompt) {
		while (true) {
			String address = InputValidator.readNonEmpty(scanner, prompt);
			if (InputValidator.isValidAddress(address)) {
				return address;
			}
			else {
				printError("Address must be at least 5 characters long.");
			}
		}
	}

	public static String readEmail(Scanner scanner, String prompt) {
		while (true) {
			String email = InputValidator.readNonEmpty(scanner, prompt);
			if (InputValidator.isValidEmail(email)) {
				return email;
			}
			else {
				printError("Enter a valid email address (e.g. name@example.com).");
			}
		}
	}
}