package com.cdac.cb.jwt.controller;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.cb.jwt.Dto.LoginErrorResponseDTO;
import com.cdac.cb.jwt.entity.AuthenticateJwtResponse;
import com.cdac.cb.jwt.entity.JwtOtpRequest;
import com.cdac.cb.jwt.entity.JwtRequest;
import com.cdac.cb.jwt.entity.JwtResponse;
import com.cdac.cb.jwt.service.JwtService;




// OPERATOR




@RestController
@CrossOrigin
public class JwtController {

	
	@Autowired
	JwtService jwtService;
	
	
	
	@PostMapping("/verifyOtp")
	public ResponseEntity<Object> createJwtToken(@RequestBody JwtOtpRequest jwtOtpRequest) throws Exception{
		
		JwtResponse jwtResponse =  jwtService.createJwtToken(jwtOtpRequest);
		String username = jwtOtpRequest.getUsername();
		
		// This jsonResponse is sent only when jwtResponse is null
		String jsonResponseWrongOTP = "{\"username\": \"" + username + "\", \"message\": \"Wrong OTP Detected...\"}";
		String jsonResponseException = "{\"username\": \"" + username + "\", \"message\": \"Something went wrong...\"}";
		
		if(jwtResponse.getUsername()==null
				&& jwtResponse.getJwtToken().equalsIgnoreCase("No JWT Token Generated as OTP Invaild...")
				&& jwtResponse.isOtpVerificationStatus()==false) {

			return ResponseEntity
				    .status(HttpStatus.NOT_ACCEPTABLE)
				    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
				    .body(jsonResponseWrongOTP);
		}else if(jwtResponse.getUsername()==null
				&& jwtResponse.getJwtToken().equalsIgnoreCase("Exception Occured at createJwtToken()...")
				&& jwtResponse.isOtpVerificationStatus()==false) {
			
			return ResponseEntity
				    .status(HttpStatus.INTERNAL_SERVER_ERROR)
				    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
				    .body(jsonResponseException);
		}
		else {
			return new ResponseEntity<>(jwtResponse,HttpStatus.OK);
		}
		
	}
	
	
	@PostMapping("/login")
	public ResponseEntity<Object> authenticateUserPasswordHandler(@RequestBody JwtRequest jwtRequest) throws Exception{
		

		
		LoginErrorResponseDTO loginErrorResponse=null;
		
		System.out.println("jwtRequest "+jwtRequest);
		AuthenticateJwtResponse authenticateJwtResponse = jwtService.authenticateUserPassword(jwtRequest);
		if(authenticateJwtResponse.getAuthenticationMessage().equalsIgnoreCase("User Authenticated Successfully...")
				&& authenticateJwtResponse.getEmailSent()==true)
			return new ResponseEntity<>(authenticateJwtResponse,HttpStatus.OK);
		
		//else if(authenticateJwtResponse.getAuthenticationMessage().equalsIgnoreCase("User authentication failure...")
		else if(authenticateJwtResponse.getAuthenticationMessage().equalsIgnoreCase("Invalid username or password.")//AVK
				&& authenticateJwtResponse.getEmailSent()==false) {				
			loginErrorResponse=new LoginErrorResponseDTO(authenticateJwtResponse.getAuthenticationMessage(),
					authenticateJwtResponse.getUsername(), authenticateJwtResponse.getUser_active_status(),
					authenticateJwtResponse.getLogin_attempt());//AVK
				//return new ResponseEntity<>("Invalid Username...",HttpStatus.UNAUTHORIZED);
			//return new ResponseEntity<>(loginErrorResponse,HttpStatus.UNAUTHORIZED);//AVK
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(loginErrorResponse);//AVK
			}
		else if(authenticateJwtResponse.getAuthenticationMessage().equalsIgnoreCase("User is Inactive Contact Admin !")
				&& authenticateJwtResponse.getEmailSent()==false) {
			loginErrorResponse=new LoginErrorResponseDTO(authenticateJwtResponse.getAuthenticationMessage(),
					authenticateJwtResponse.getUsername(), authenticateJwtResponse.getUser_active_status(),
					authenticateJwtResponse.getLogin_attempt());//AVK
			//return new ResponseEntity<>("User is Inactive Contact Admin !",HttpStatus.UNAUTHORIZED);
			//return new ResponseEntity<>(loginErrorResponse,HttpStatus.FORBIDDEN);//AVK
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(loginErrorResponse);//AVK
		}
		
		else
			//return new ResponseEntity<>("Something Went Wrong... Internal Server error...",HttpStatus.INTERNAL_SERVER_ERROR);
			//AVK
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something Went Wrong... Internal Server error...");
		
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}

