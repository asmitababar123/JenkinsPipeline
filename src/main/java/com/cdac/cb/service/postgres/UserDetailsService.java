package com.cdac.cb.service.postgres;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdac.cb.model.postgres.UserDetails;
import com.cdac.cb.repository.postgres.UserDetailsRepo;

@Service
public class UserDetailsService {

	
	@Autowired
	private UserDetailsRepo userDetailsRepo;
	
	
	
	
	
	// /detailsOfUsernameMail
	public List<UserDetails> detailsOfUsernameMail(int shutdownRequestId) {
		// TODO Auto-generated method stub
		
		System.out.println("Entered Service layer : detailsOfUsernameMail()");
		List<UserDetails> l = new ArrayList<>();
		
		try {
			l = userDetailsRepo.detailsOfUsernameMailRepo(shutdownRequestId);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______ : detailsOfUsernameMail()");
			e.printStackTrace();
			
		}
		
		return l;
		
		
		
	}


	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
