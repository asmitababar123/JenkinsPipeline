package com.cdac.cb.controller.postgres;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.cb.model.postgres.UserDetails;
import com.cdac.cb.service.postgres.UserDetailsService;

@RestController
//@CrossOrigin
@RequestMapping(path = "/operator")
public class UserDetailsController {
	
	
	@Autowired
	private UserDetailsService userDetailsService;
	
	
	
	// Details of username mail 			ss
	// /detailsOfUsernameMail
	@GetMapping(value = "/detailsOfUsernameMail")
	public ResponseEntity<?> detailsOfUsernameMailHandler(@RequestParam int shutdownRequestId) {
																											
																						
		System.out.println("Inside controller S : detailsOfUsernameMailHandler()");							
		List<UserDetails> l  = userDetailsService.detailsOfUsernameMail(shutdownRequestId); 
		System.out.println("Inside controller E : detailsOfUsernameMailHandler()");
																		
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																												
	}
	
	
	
}
