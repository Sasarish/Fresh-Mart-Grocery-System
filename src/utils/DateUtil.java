package utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

//Helper methods for reading and checking delivery dates
public class DateUtil {
	
	// constructor
	private DateUtil() {
	}

	//Configured Date format 
	private static final DateTimeFormatter DATE_FORMAT =
			DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

	//Converts text to a LocalDate
	public static LocalDate parseDate(String text) {
		try {
			return LocalDate.parse(text.trim(), DATE_FORMAT);
		} catch (DateTimeParseException e) {
			return null;
		}
	}

	//Checks the delivery date should be after today not within same day
	public static boolean isValidDeliveryDate(LocalDate date) {
		return date != null && date.isAfter(LocalDate.now());
	}

	//Suggesting earliest delivery date
	public static LocalDate earliestDeliveryDate() {
		return LocalDate.now().plusDays(1);
	}
}