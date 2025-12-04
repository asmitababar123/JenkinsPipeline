package com.cdac.cb.jwt.entity;

import java.util.ArrayList;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JwtResponse {

//	private User user;
	private String username;
	private String jwtToken;
	private boolean otpVerificationStatus; 
	private ArrayList<String> roles;
	
	
}
