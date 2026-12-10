package utils;

import java.util.Scanner;
import java.util.regex.Pattern;

//Validation of user inut
public class InputValidator {


	private static final Pattern NIC_PATTERN = Pattern.compile("^(\\d{9}[VvXx]|\\d{12})$");
	private static final Pattern PHONE_PATTERN = Pattern.compile("^0\\d{9}$");
	private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
	private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z .']{1,}$");

	//Constructor
	private InputValidator() {
	}

	//NIC validation
	public static boolean isValidNic(String nic) {
		return nic != null && NIC_PATTERN.matcher(nic.trim()).matches();
	}

	//Contact number validation
	public static boolean isValidContactNumber(String number) {
		return number != null && PHONE_PATTERN.matcher(number.trim()).matches();
	}

	//email validation
	public static boolean isValidEmail(String email) {
		return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
	}

	//Name validation
	public static boolean isValidName(String name) {
		return name != null && NAME_PATTERN.matcher(name.trim()).matches();
	}

	//Address validation
	public static boolean isValidAddress(String address) {
		return address != null && address.trim().length() >= 5;
	}

	//The input will keep repeat until system getting valid input from the customer
	
	//Reads a non-empty line of text
	public static String readNonEmpty(Scanner scanner, String prompt) {
		while (true) {
			System.out.print(prompt);
			String input = scanner.nextLine().trim();
			if (!input.isEmpty()) {
				return input;
			}
			System.out.println("  Input cannot be empty. Please try again.");
		}
	}

	//Reads a whole number between minimum and maximum
	public static int readInt(Scanner scanner, String prompt, int min, int max) {
		while (true) {
			System.out.print(prompt);
			String input = scanner.nextLine().trim();
			try {
				int value = Integer.parseInt(input);
				if (value >= min && value <= max) {
					return value;
				}
				else {
					System.out.println("  Please enter a number between " + min + " and " + max + ".");
				}
			} catch (NumberFormatException e) {
				System.out.println("  Invalid input. Please enter a whole number.");
			}
		}
	}

	//Reads a decimal number that must be greater than zero
	public static double readPositiveDouble(Scanner scanner, String prompt) {
		while (true) {
			System.out.print(prompt);
			String input = scanner.nextLine().trim();
			try {
				double value = Double.parseDouble(input);
				if (value > 0) {
					return value;
				}
				else {
					System.out.println("  Value must be greater than zero.");
				}
			} catch (NumberFormatException e) {
				System.out.println("  Invalid input. Please enter a number (e.g. 250.50).");
			}
		}
	}
}