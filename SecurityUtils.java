/******************************************************************************
*	Security Utility Class for Online Banking System                          *
*	Provides common security functions for input validation and output encoding*
*******************************************************************************/

package com.mishra;

public class SecurityUtils {
	
	public static String encodeHtml(String input) {
		if (input == null) {
			return "";
		}
		StringBuilder encoded = new StringBuilder();
		for (char c : input.toCharArray()) {
			switch (c) {
				case '<':
					encoded.append("&lt;");
					break;
				case '>':
					encoded.append("&gt;");
					break;
				case '&':
					encoded.append("&amp;");
					break;
				case '"':
					encoded.append("&quot;");
					break;
				case '\'':
					encoded.append("&#x27;");
					break;
				case '/':
					encoded.append("&#x2F;");
					break;
				default:
					encoded.append(c);
			}
		}
		return encoded.toString();
	}
	
	public static boolean isValidUsername(String username) {
		if (username == null || username.trim().isEmpty()) {
			return false;
		}
		if (username.length() > 50 || username.length() < 3) {
			return false;
		}
		return username.matches("^[a-zA-Z0-9@._-]+$");
	}
	
	public static boolean isValidPassword(String password) {
		if (password == null || password.isEmpty()) {
			return false;
		}
		if (password.length() < 8 || password.length() > 50) {
			return false;
		}
		return true;
	}
	
	public static boolean isValidAmount(String amount) {
		if (amount == null || amount.trim().isEmpty()) {
			return false;
		}
		try {
			float value = Float.parseFloat(amount);
			return value > 0 && value < 1000000000;
		} catch (NumberFormatException e) {
			return false;
		}
	}
	
	public static boolean isValidAccountNumber(String accountNumber) {
		if (accountNumber == null || accountNumber.trim().isEmpty()) {
			return false;
		}
		if (accountNumber.length() > 50) {
			return false;
		}
		return accountNumber.matches("^[a-zA-Z0-9-]+$");
	}
	
	public static boolean isValidDate(String date) {
		if (date == null || date.trim().isEmpty()) {
			return false;
		}
		return date.matches("^\\d{4}-\\d{2}-\\d{2}$");
	}
	
	public static boolean isValidName(String name) {
		if (name == null || name.trim().isEmpty()) {
			return false;
		}
		if (name.length() > 100 || name.length() < 1) {
			return false;
		}
		return name.matches("^[a-zA-Z\\s'-]+$");
	}
}
