package services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import models.Category;
import models.Customer;
import models.DeliveryTimeSlot;
import models.Invoice;
import models.Order;
import models.OrderItem;
import models.OrderStatus;
import models.Product;
import utils.DateUtil;
import utils.IdGenerator;

//Handling the order
public class OrderService {

	//Order declaration
	private final Map<String, Order> orders = new LinkedHashMap<>();

	private final BillingService billingService;

	//Constructor
	public OrderService(BillingService billingService) {
		this.billingService = billingService;
	}



	//Create a order
	public Order placeOrder(Customer customer, Map<Product, Integer> cart,
			LocalDate deliveryDate, DeliveryTimeSlot timeSlot) {

		//Checks an order must contain at least one product
		if (cart == null || cart.isEmpty()) {
			throw new IllegalArgumentException("An order must contain at least one product.");
		}
		//Checks delivery date and time slot must be chosen and single day delivery is not allowed
		if (timeSlot == null) {
			throw new IllegalArgumentException("A delivery time slot must be selected.");
		}
		if (!DateUtil.isValidDeliveryDate(deliveryDate)) {
			throw new IllegalArgumentException(
					"Same-day or past delivery is not allowed. Earliest date: "
							+ DateUtil.earliestDeliveryDate());
		}

		//Checking stock availability of selected products
		for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
			Product product = entry.getKey();
			int quantity = entry.getValue();
			if (quantity <= 0) {
				throw new IllegalArgumentException("Quantity must be at least 1 for " + product.getProductName() + ".");
			}
			if (!product.getStockStatus().isOrderable()) {
				throw new IllegalArgumentException(product.getProductName()
						+ " is " + product.getStockStatus() + " and cannot be ordered.");
			}
			if (quantity > product.getStockQuantity()) {
				throw new IllegalArgumentException("Only " + product.getStockQuantity()
						+ " units of " + product.getProductName() + " are available.");
			}
		}

		//Checks each category in the order must reach its minimum order value 
		Map<Category, Double> subtotals = new EnumMap<>(Category.class);
		for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
			Product product = entry.getKey();
			subtotals.merge(product.getCategory(), product.getUnitPrice() * entry.getValue(), Double::sum);
		}
		for (Map.Entry<Category, Double> entry : subtotals.entrySet()) {
			Category category = entry.getKey();
			if (entry.getValue() < category.getMinimumOrderValue()) {
				throw new IllegalArgumentException(String.format(
						"%s items total LKR %.2f, but the minimum order value for %s is LKR %.2f.",
						category, entry.getValue(), category, category.getMinimumOrderValue()));
			}
		}

		//Create the order 
		Order order = new Order(IdGenerator.nextOrderId(), customer, deliveryDate, timeSlot);
		for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
			order.addItem(new OrderItem(entry.getKey(), entry.getValue()));
		}

		//If All rules passed, then reduce the stock, create the invoice and save the order
		for (OrderItem item : order.getItems()) {
			Product product = item.getProduct();
			product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
		}
		Invoice invoice = billingService.generateInvoice(order);
		order.setInvoice(invoice);
		orders.put(order.getOrderId(), order);
		return order;
	}

	//Cancels an order
	public void cancelOrder(String orderId, Customer customer) {
		Order order = findById(orderId);
		if (order == null || !order.getCustomer().getNic().equals(customer.getNic())) {
			throw new IllegalArgumentException("No order found with ID " + orderId + " on your account.");
		}
		if (!order.cancel()) {
			throw new IllegalArgumentException("Order " + orderId + " is " + order.getStatus()
					+ " and can no longer be cancelled.");
		}
		//Restocking the cancelled products
		for (OrderItem item : order.getItems()) {
			Product product = item.getProduct();
			product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
		}
	}

	//Update the order status
	public void updateOrderStatus(String orderId, OrderStatus newStatus) {
		Order order = findById(orderId);
		if (order == null) {
			throw new IllegalArgumentException("No order found with ID: " + orderId);
		}
		if (order.getStatus() == OrderStatus.CANCELLED) {
			throw new IllegalArgumentException("A cancelled order cannot be updated.");
		}
		//The status can only move forward through the life cycle
		if (newStatus.ordinal() <= order.getStatus().ordinal()) {
			throw new IllegalArgumentException("Order " + order.getOrderId() + " is already "
					+ order.getStatus() + ". The status can only move forward.");
		}
		order.setStatus(newStatus);
	}

	//Search an order by ID 
	public Order findById(String orderId) {
		if (orderId == null) {
			return null;
		}
		else {
			return orders.get(orderId.trim().toUpperCase());
		}
	}

	//Search order history of single customer by nic
	public List<Order> getOrdersByCustomer(String nic) {
		List<Order> history = new ArrayList<>();
		for (Order order : orders.values()) {
			if (order.getCustomer().getNic().equals(nic)) {
				history.add(order);
			}
		}
		return history;
	}

	//All orders
	public List<Order> getAllOrders() {
		return new ArrayList<>(orders.values());
	}
}