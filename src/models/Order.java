package models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//Single delivery order placed by a customer
public class Order {

	private final String orderId;
	private final Customer customer;
	
	//Array list declarartion
	private final List<OrderItem> items = new ArrayList<>();   
	
	private final LocalDate orderDate;
	private final LocalDate deliveryDate;
	private final DeliveryTimeSlot timeSlot;
	private OrderStatus status;
	private Invoice invoice;                                   

	//Constructor 
	public Order(String orderId, Customer customer, LocalDate deliveryDate,
			DeliveryTimeSlot timeSlot) {
		this.orderId = orderId;
		this.customer = customer;
		//Order date will be today
		this.orderDate = LocalDate.now();
		this.deliveryDate = deliveryDate;
		this.timeSlot = timeSlot;
		this.status = OrderStatus.PENDING;
	}

	//Adds a product line to the order
	public void addItem(OrderItem item) {
		items.add(item);
	}


	//Cancel the order if it's possible with current status
	public boolean cancel() {
		if (status.isCancellable()) {
			status = OrderStatus.CANCELLED;
			return true;
		}
		return false;
	}

	//Getters and setters
	public String getOrderId() {
		return orderId;
	}

	public Customer getCustomer() {
		return customer;
	}

	//getting order Items
	public List<OrderItem> getItems() {
		return Collections.unmodifiableList(items);
	}

	public LocalDate getOrderDate() {
		return orderDate;
	}

	public LocalDate getDeliveryDate() {
		return deliveryDate;
	}

	public DeliveryTimeSlot getTimeSlot() {
		return timeSlot;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}

	public Invoice getInvoice() {
		return invoice;
	}

	public void setInvoice(Invoice invoice) {
		this.invoice = invoice;
	}

	//Printing format order summary
	@Override
	public String toString() {
		return String.format("%-8s Ordered: %s  Delivery: %s (%s)  Items: %d  Status: %s",
				orderId, orderDate, deliveryDate, timeSlot, items.size(), status);
	}
}