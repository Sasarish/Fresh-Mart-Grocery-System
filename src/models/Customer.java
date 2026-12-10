package models;


public class Customer extends User {

	//NIC must be unique
	private final String nic;
	private String deliveryAddress;

	//Constructor
	public Customer(String nic, String fullName, String contactNumber,
			String deliveryAddress, String email) {
		super(fullName, contactNumber, email);
		this.nic = nic;
		this.deliveryAddress = deliveryAddress;
	}

	//Overrides the abstract method declared in parent class (User.java)
	@Override
	public Role getRole() {
		return Role.CUSTOMER;
	}

	//Getter and setter 
	public String getNic() {
		return nic;
	}

	public String getDeliveryAddress() {
		return deliveryAddress;
	}

	public void setDeliveryAddress(String deliveryAddress) {
		this.deliveryAddress = deliveryAddress;
	}

	//Console printing format of the customer
	@Override
	public String toString() {
		return getFullName() + " (NIC: " + nic + ")";
	}
}