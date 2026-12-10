package services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import models.Category;
import models.Product;
import models.StockStatus;
import utils.IdGenerator;

//Stores and manages every product (CRUD operations)
public class ProductService {

	
	private final Map<String, Product> products = new TreeMap<>();

	// Admin functions

	//Add a new product. 
	public Product addProduct(String name, Category category, double unitPrice, int stockQuantity) {
		validateProductDetails(name, category, unitPrice);
		if (stockQuantity < 0) {
			throw new IllegalArgumentException("Stock quantity cannot be negative.");
		}
		else {
			Product product = new Product(IdGenerator.nextProductId(), name.trim(), category,
					unitPrice, stockQuantity);
			products.put(product.getProductId(), product);
			return product;
		}
	}

	//Update a product
	public void updateProduct(String productId, String name, Category category, double unitPrice) {
		Product product = getProductOrThrow(productId);
		validateProductDetails(name, category, unitPrice);
		product.setProductName(name.trim());
		product.setCategory(category);
		product.setUnitPrice(unitPrice);
	}

	//Delete a product 
	public void removeProduct(String productId) {
		Product product = getProductOrThrow(productId);
		products.remove(product.getProductId());
	}

	//Updates the product stock quantity
	public void updateStockQuantity(String productId, int newQuantity) {
		if (newQuantity < 0) {
			throw new IllegalArgumentException("Stock quantity cannot be negative.");
		}
		else {
			getProductOrThrow(productId).setStockQuantity(newQuantity);
		}
	}

	//Admin Manually overrides the stock status
	public void updateStockStatus(String productId, StockStatus status) {
		Product product = getProductOrThrow(productId);
		//A product with no stock cannot be marked as available
		if (product.getStockQuantity() <= 0 && status != StockStatus.OUT_OF_STOCK) {
			throw new IllegalArgumentException("Stock quantity is 0. Update the stock quantity first.");
		}
		product.setStockStatus(status);
	}

	// Customer functions 

	//Search a product by ID 
	public Product findById(String productId) {
		if (productId == null) {
			return null;
		}
		else {
			return products.get(productId.trim().toUpperCase());
		}
	}

	//Search a product by name and ID
	public List<Product> searchProducts(String keyword) {
		List<Product> matches = new ArrayList<>();
		if (keyword == null || keyword.trim().isEmpty()) {
			return matches;
		}
		else {
			String search = keyword.trim().toLowerCase();
			for (Product product : products.values()) {
				boolean idMatches = product.getProductId().equalsIgnoreCase(search);
				boolean nameMatches = product.getProductName().toLowerCase().contains(search);
				if (idMatches || nameMatches) {
					matches.add(product);
				}
			}
			return matches;
		}
	}
	
	//Overloaded searchProducts function with additional parameter (Category)
	public List<Product> searchProducts(String keyword, Category category) {
		List<Product> result = new ArrayList<>();
		for (Product product : searchProducts(keyword)) {
			if (product.getCategory() == category) {
				result.add(product);
			}
		}
		return result;
	}
	

	//Search all products by category
	public List<Product> getProductsByCategory(Category category) {
		List<Product> result = new ArrayList<>();
		for (Product product : products.values()) {
			if (product.getCategory() == category) {
				result.add(product);
			}
		}
		return result;
	
	}

	//get all products
	public List<Product> getAllProducts() {
		return new ArrayList<>(products.values());
	}

	// Sample data

	public void loadSampleProducts() {
		//Vegetables
		addProduct("Carrots 1kg",             Category.VEGETABLES, 320.00, 50);
		addProduct("Tomatoes 1kg",            Category.VEGETABLES, 450.00, 40);
		addProduct("Green Beans 1kg",         Category.VEGETABLES, 520.00, 5);    
		//Fruits
		addProduct("Bananas 1kg",             Category.FRUITS, 380.00, 60);
		addProduct("Red Apples 1kg",          Category.FRUITS, 950.00, 30);
		addProduct("Papaya 1kg",              Category.FRUITS, 420.00, 0);        
		//Dairy products
		addProduct("Fresh Milk 1L",           Category.DAIRY, 480.00, 40);
		addProduct("Cheddar Cheese 200g",     Category.DAIRY, 1250.00, 20);
		addProduct("Yoghurt 500g",            Category.DAIRY, 390.00, 8);         
		//Household Essentials
		addProduct("Dishwash Liquid 500ml",   Category.HOUSEHOLD_ESSENTIALS, 650.00, 35);
		addProduct("Laundry Detergent 1kg",   Category.HOUSEHOLD_ESSENTIALS, 1450.00, 25);
		addProduct("Toilet Paper 4 Pack",     Category.HOUSEHOLD_ESSENTIALS, 780.00, 45);
	}

	//  helpers

	//Finds a product or throws an error with a clear message
	private Product getProductOrThrow(String productId) {
		Product product = findById(productId);
		if (product == null) {
			throw new IllegalArgumentException("No product found with ID: " + productId);
		}
		else {
			return product;
		}
	}

	//Validating the product details
	private void validateProductDetails(String name, Category category, double unitPrice) {
		if (name == null || name.trim().isEmpty()) {
			throw new IllegalArgumentException("Product name cannot be empty.");
		}
		if (category == null) {
			throw new IllegalArgumentException("A category must be selected.");
		}
		if (unitPrice <= 0) {
			throw new IllegalArgumentException("Unit price must be greater than zero.");
		}
	}
}