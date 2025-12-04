package com.cdac.cb.jwt.jwtConfiguration;

import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Component;

@Component
public class Encryption {
	
	
	// used to encrypt OTP
	public String encryptString(String input) {
		try {
			String hashedString = BCrypt.hashpw(input, BCrypt.gensalt());
			return hashedString;
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at encryptString...");
			return null;
		}
		
		
	}
	
}

