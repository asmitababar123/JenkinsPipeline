package com.cdac.cb.jwt.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticateJwtResponse {
	
	private String username;
	private String authenticationMessage;
	private Boolean emailSent;
	private String user_active_status;//AVK
	private int login_attempt;//AVK
	// otp will be removed from here on deployemnt
//	private String otp;
	
	
	
}