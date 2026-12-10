package models;


public abstract class User {

	private String fullName;
	private String contactNumber;
	private String email;

	//Constructor
	public User(String fullName, String contactNumber, String email) {
		this.fullName = fullName;
		this.contactNumber = contactNumber;
		this.email = email;
	}

	//Abstract method used to make sure every child class should overRide
	public abstract Role getRole();

	//Getters and setters
	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getContactNumber() {
		return contactNumber;
	}

	public void setContactNumber(String contactNumber) {
		this.contactNumber = contactNumber;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
}