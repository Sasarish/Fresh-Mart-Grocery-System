package services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.Map;

import models.Category;
import models.Invoice;
import models.Order;
import models.OrderItem;
import utils.IdGenerator;

//Calculates the final bill following 
public class BillingService {

	//Discount applies only if order value > 10000 
	public static final double DISCOUNT_THRESHOLD = 10000.0;

	//Getting subtotal
	public Map<Category, Double> getSubtotalsByCategory(Order order) {
		Map<Category, Double> subtotals = new EnumMap<>(Category.class);
		for (OrderItem item : order.getItems()) {
			subtotals.merge(item.getCategory(), item.getLineTotal(), Double::sum);
		}
		return subtotals;
	}

	//Creating invoice for an order
	public Invoice generateInvoice(Order order) {
		Map<Category, Double> subtotals = getSubtotalsByCategory(order);

		//Step 1: product total = sum of (unit price x quantity)
		double productTotal = 0;
		for (double subtotal : subtotals.values()) {
			productTotal += subtotal;
		}

		//Step 2: discount (only if the order value exceeds the threshold)
		//Step 4: tax (calculated on the amount left after the discount)
		double discount = 0;
		double tax = 0;
		for (Map.Entry<Category, Double> entry : subtotals.entrySet()) {
			Category category = entry.getKey();
			double subtotal = entry.getValue();
			double categoryDiscount = calculateDiscount(category, subtotal, productTotal);
			discount += categoryDiscount;
			tax += (subtotal - categoryDiscount) * category.getTaxRate();
		}

		//Step 3: delivery fee
		double deliveryFee = calculateDeliveryFee(subtotals);

		//Step 5: final payable amount 
		productTotal = round(productTotal);
		discount = round(discount);
		tax = round(tax);
		double finalAmount = round(productTotal - discount + deliveryFee + tax);

		return new Invoice(IdGenerator.nextInvoiceId(), order, productTotal,
				discount, deliveryFee, tax, finalAmount);
	}

	//Apply discount if applicable
	private double calculateDiscount(Category category, double subtotal, double productTotal) {
		if (productTotal > DISCOUNT_THRESHOLD) {
			return subtotal * category.getDiscountRate();
		}
		return 0;
	}

	//One delivery fee per order
	private double calculateDeliveryFee(Map<Category, Double> subtotals) {
		double highestFee = 0;
		for (Category category : subtotals.keySet()) {
			highestFee = Math.max(highestFee, category.getDeliveryFee());
		}
		return highestFee;
	}

	//Rounds money to 2 decimal places 
	private double round(double amount) {
		return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP).doubleValue();
	}
}