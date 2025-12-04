package com.cdac.cb.controller.postgres;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import com.cdac.cb.model.postgres.HistoryOfSentMailsResponseDto;
import com.cdac.cb.model.postgres.MailAlerts;
import com.cdac.cb.service.postgres.MailAlertsService;

@RestController
//@CrossOrigin
@RequestMapping(path = "/operator")

public class MailAlertsController {
	
	@Autowired
	MailAlertsService mailAlertsService;
	
	
	
	
	
	// Mail alerts for late revival code request
	@PostMapping(value = "/mailAlertsForLateRevivalCodeRequest")
	public ResponseEntity<?> mailAlertsForLateRevivalCodeRequestHandler(@RequestParam Integer requestId) {
				
		List<MailAlerts> l  = mailAlertsService.mailAlertsForLateRevivalCodeRequest(requestId);
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
	}
	
	
	
	
	// History of Sent Mails  			ss
	// /historyOfSentMails
	@GetMapping(value = "/historyOfSentMails")
	public ResponseEntity<?> historyOfSentMailsHandler() {
																									
																				
		System.out.println("Inside controller S : historyOfSentMailsHandler()");							 
		List<HistoryOfSentMailsResponseDto> l  = mailAlertsService.historyOfSentMails(); 
		System.out.println("Inside controller E : historyOfSentMailsHandler()");
																
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																										
	}
	
	
	
	
	// Detials of mail sent history for specific request 			ss
	// /detailsOfMailSentHistoryForSpecificRequest
	@GetMapping(value = "/detailsOfMailSentHistoryForSpecificRequest")
		public ResponseEntity<?> detailsOfMailSentHistoryForSpecificRequestHandler(@RequestParam int shutdownRequestId) {
																										
																					
			System.out.println("Inside controller S : detailsOfMailSentHistoryForSpecificRequestHandler()");							
			List<MailAlerts> l  = mailAlertsService.detailsOfMailSentHistoryForSpecificRequest(shutdownRequestId); 
			System.out.println("Inside controller E : detailsOfMailSentHistoryForSpecificRequestHandler()");
																	
			if(l.size()>0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																											
		}
	
	
	
	
	
	
	
	
}
