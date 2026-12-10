package services;

import java.util.HashMap;
import java.util.Map;

import models.Customer;
import utils.InputValidator;

//Handles customer registration and account maintenance.
public class CustomerService {

	private final Map<String, Customer> customers = new HashMap<>();

	//New customer registration
	public Customer registerCustomer(String nic, String fullName, String contactNumber,
			String deliveryAddress, String email) {
		validateDetails(fullName, contactNumber, deliveryAddress, email);
		if (!InputValidator.isValidNic(nic)) {
			throw new IllegalArgumentException(
					"Invalid NIC. Use 9 digits followed by V/X (e.g. 912345678V) or 12 digits.");
		}
		//Checks the customer is already registered or not with NIC
		String key = nic.trim().toUpperCase();
		if (customers.containsKey(key)) {
			throw new IllegalArgumentException("A customer with this NIC is already registered.");
		}
		else {

			Customer customer = new Customer(key, fullName.trim(), contactNumber.trim(),
					deliveryAddress.trim(), email.trim());
			customers.put(key, customer);
			return customer;
		}
	}

	//Finds a customer by NIC 
	public Customer findByNic(String nic) {
		if (nic == null) {
			return null;
		}
		else {
			return customers.get(nic.trim().toUpperCase());
		}
	}

	//Updates the customer details except NIC
	public void updateCustomer(String nic, String fullName, String contactNumber,
			String deliveryAddress, String email) {
		Customer customer = findByNic(nic);
		if (customer == null) {
			throw new IllegalArgumentException("No customer found with NIC: " + nic);
		}
		validateDetails(fullName, contactNumber, deliveryAddress, email);
		customer.setFullName(fullName.trim());
		customer.setContactNumber(contactNumber.trim());
		customer.setDeliveryAddress(deliveryAddress.trim());
		customer.setEmail(email.trim());
	}

	//Validates the fields shared by registration and update
	private void validateDetails(String fullName, String contactNumber,
			String deliveryAddress, String email) {
		if (!InputValidator.isValidName(fullName)) {
			throw new IllegalArgumentException(
					"Invalid name. Use letters only (at least 2 characters).");
		}
		if (!InputValidator.isValidContactNumber(contactNumber)) {
			throw new IllegalArgumentException(
					"Invalid contact number. Enter 10 digits starting with 0 (e.g. 0771234567).");
		}
		if (!InputValidator.isValidAddress(deliveryAddress)) {
			throw new IllegalArgumentException(
					"Invalid address. It must be at least 5 characters long.");
		}
		if (!InputValidator.isValidEmail(email)) {
			throw new IllegalArgumentException("Invalid email address (e.g. name@example.com).");
		}
	}
}