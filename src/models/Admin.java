package models;


public class Admin extends User {

	
	private final String username;
	private final String password;

	//Constructor
	public Admin(String fullName, String contactNumber, String email,
			String username, String password) {
		super(fullName, contactNumber, email);
		this.username = username;
		this.password = password;
	}

	//Overrides the abstract method declared in Parent class (User.java)
	@Override
	public Role getRole() {
		return Role.ADMIN;
	}

	//Checks the valid username and password
	public boolean adminLogin(String enteredUsername, String enteredPassword) {
		return username.equals(enteredUsername) && password.equals(enteredPassword);
	}
}