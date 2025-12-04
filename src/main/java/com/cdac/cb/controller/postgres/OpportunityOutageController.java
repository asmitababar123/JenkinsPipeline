package com.cdac.cb.controller.postgres;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.cb.dto.postgres.CheckTheOpportunitiesTakenOnParticularPlannedRequestDto;
import com.cdac.cb.dto.postgres.DenyOpportunityOutageCodeRequestDto;
import com.cdac.cb.dto.postgres.DenyOpportunityReturnCodeRequestDto;
import com.cdac.cb.dto.postgres.DropdownToShowAllTheUsersOpportunityDto;
import com.cdac.cb.dto.postgres.DropdownToShowAllTheUsersOpportunityRevivalDto;
import com.cdac.cb.dto.postgres.EyeButtonForDetailsForOpportunityRequestIdOppDto;
import com.cdac.cb.dto.postgres.InputInsertNewRequestingStakeholderDetailsOpportunityDto;
import com.cdac.cb.dto.postgres.InsertNewRequestingStakeholderDetailsOpportunityRevivalDto;
import com.cdac.cb.dto.postgres.ShowReceivedRequestsDto;
import com.cdac.cb.dto.postgres.ShowingTheCancelledDeniedRequestsOpportunityDto;
import com.cdac.cb.dto.postgres.ShowingTheConsentRequestedRequestsOpportunityDto;
import com.cdac.cb.dto.postgres.ShowingThePushedDataToOracleRequestsOpportunityDto;
import com.cdac.cb.dto.postgres.UpdateOpportunityOutageExecutionTimingDto;
import com.cdac.cb.dto.postgres.UpdateOpportunityReturnExecutionTimingDto;
import com.cdac.cb.dto.postgres.ViewAllGridCodeExecutionTimeDto;
import com.cdac.cb.dto.postgres.ViewAllRequestsOpportunityOutputDto;
import com.cdac.cb.dto.postgres.ViewButtonForMoreDetailsAboutRequestDto;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.service.postgres.OpportunityOutageService;


@RestController
@RequestMapping(path = "/operator")
public class OpportunityOutageController {

	//private static final String SECRET_KEY = "Shubham";
	@Autowired
	JwtUtil jwtUtil;
	@Autowired
	OpportunityOutageService opportunityOutageService;
	
	
	
	
	
	
	
	
	// 1.1 - show received requests
	// /showReceivedRequests
	@GetMapping(value = "/showReceivedRequests")
	public ResponseEntity<?> showReceivedRequestsHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
						
		//ResponseEntity<?> wildcard datatype changed by AVK from ? to method return-type
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
																				
		System.out.println("Inside controller Start.. : /showReceivedRequests ");
																					
		List<ShowReceivedRequestsDto> l  = opportunityOutageService.showReceivedRequests(); 
																	
		System.out.println("Inside controller End..   : /showReceivedRequests ");
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																					
	}
	
	
	
	
	
	
	
	
	
	// 1.2 - Showing the consent requested requests
	// /showingTheConsentRequestedRequestsOpportunity
	@GetMapping(value = "/showingTheConsentRequestedRequestsOpportunity")
	public ResponseEntity<?> showingTheConsentRequestedRequestsOpportunityHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
						
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
																				
		System.out.println("Inside controller Start.. : /showingTheConsentRequestedRequestsOpportunity ");
																					
		List<ShowingTheConsentRequestedRequestsOpportunityDto> l  = opportunityOutageService.showingTheConsentRequestedRequestsOpportunity(); 
																	
		System.out.println("Inside controller End..   : /showingTheConsentRequestedRequestsOpportunity ");
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																					
	}
	
	
	//AVK
	//Cancel opportunity code
	@PutMapping("/cancelOpportunityCode")
	public ResponseEntity<Integer> cancelOpportunityCodeHandler
	(
			@RequestParam Integer opportunity_request_id
	)
	{
		System.out.println("Controller entry ... cancelOpportunityCode");
		
		int rowsAffected=0;
		
		rowsAffected=opportunityOutageService.cancelOpportunityCode(opportunity_request_id);
		
		if(rowsAffected>0)
			return new ResponseEntity<Integer>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<Integer>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//AVK
	//Cancel opportunity return code
	@PutMapping("/cancelOpportunityReturnCode")
	public ResponseEntity<Integer> cancelOpportunityReturnCodeHandler
	(
			@RequestParam Integer opportunity_request_id
	)
	{
		int rowsAffected=0;
		
		rowsAffected=opportunityOutageService.cancelOpportunityReturnCode(opportunity_request_id);
		
		if(rowsAffected>0)
			return new ResponseEntity<Integer>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<Integer>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	
	// 1.3 - Showing the Cancelled/denied requests
	// /showingTheCancelledDeniedRequestsOpportunity
	@GetMapping(value = "/showingTheCancelledDeniedRequestsOpportunity")
	public ResponseEntity<?> showingTheCancelledDeniedRequestsOpportunityHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
						
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
																				
		System.out.println("Inside controller Start.. : /showingTheCancelledDeniedRequestsOpportunity ");
																					
		List<ShowingTheCancelledDeniedRequestsOpportunityDto> l  = opportunityOutageService.showingTheCancelledDeniedRequestsOpportunity(); 
																	
		System.out.println("Inside controller End..   : /showingTheCancelledDeniedRequestsOpportunity ");
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																					
	}
	
	
	
	
	
	
	
	// 1.4 - Showing the Pushed data to oracle requests
	// /showingThePushedDataToOracleRequestsOpportunity
	@GetMapping(value = "/showingThePushedDataToOracleRequestsOpportunity")
	public ResponseEntity<?> showingThePushedDataToOracleRequestsOpportunityHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
						
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
																				
		System.out.println("Inside controller Start.. : /showingThePushedDataToOracleRequestsOpportunity ");
																					
		List<ShowingThePushedDataToOracleRequestsOpportunityDto> l  = opportunityOutageService.showingThePushedDataToOracleRequestsOpportunity(); 
																	
		System.out.println("Inside controller End..   : /showingThePushedDataToOracleRequestsOpportunity ");
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																					
	}
	
	
	
	
	
	
	// 2.1 - Request outage consent from stakeholders   [ --Previosly consent requested stakeholder ]
	// /previouslyConsentRequestedStakeholderOpportunity
	@GetMapping(value = "/previouslyConsentRequestedStakeholderOpportunity")
	public ResponseEntity<?> previouslyConsentRequestedStakeholderOpportunityHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestParam Integer requestId) {
						
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
																				
		System.out.println("Inside controller Start.. : /previouslyConsentRequestedStakeholderOpportunity ");
																					
		List<String> l  = opportunityOutageService.previouslyConsentRequestedStakeholderOpportunity(requestId); 
																	
		System.out.println("Inside controller End..   : /previouslyConsentRequestedStakeholderOpportunity ");
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																					
	}
	
	
	
	
	// 2.2 - Request revival consent from stakeholders   [ --Previosly consent requested stakeholder ]
	// /previouslyConsentRequestedStakeholderOpportunityRevival
	@GetMapping(value = "/previouslyConsentRequestedStakeholderOpportunityRevival")
	public ResponseEntity<?> previouslyConsentRequestedStakeholderOpportunityRevivalHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestParam Integer requestId) {
						
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
																				
		System.out.println("Inside controller Start.. : /previouslyConsentRequestedStakeholderOpportunityRevival ");
																					
		List<String> l  = opportunityOutageService.previouslyConsentRequestedStakeholderOpportunityRevival(requestId); 
																	
		System.out.println("Inside controller End..   : /previouslyConsentRequestedStakeholderOpportunityRevival ");
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																					
	}
	

	
	
	
	
	
	
	
	
	
	
	
	
	
	// 2.1 - Request outage consent from stakeholders   [ --Dropdown - To show the all users ]
	// /dropdownToShowAllTheUsersOpportunity
	@GetMapping(value = "/dropdownToShowAllTheUsersOpportunity")
	public ResponseEntity<?> dropdownToShowAllTheUsersOpportunityHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestParam Integer requestId) {
						
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
																				
		System.out.println("Inside controller Start.. : /dropdownToShowAllTheUsersOpportunity ");
																					
		List<DropdownToShowAllTheUsersOpportunityDto> l  = opportunityOutageService.dropdownToShowAllTheUsersOpportunity(requestId); 
																	
		System.out.println("Inside controller End..   : /dropdownToShowAllTheUsersOpportunity ");
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																					
	}
	
	
	
	
	
	
	// 2.2 - Request revival consent from stakeholders   [ --Dropdown - To show the all users ]
	// /dropdownToShowAllTheUsersOpportunityRevival
	@GetMapping(value = "/dropdownToShowAllTheUsersOpportunityRevival")
	public ResponseEntity<?> dropdownToShowAllTheUsersOpportunityRevivalHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestParam Integer requestId) {
						
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
																				
		System.out.println("Inside controller Start.. : /dropdownToShowAllTheUsersOpportunityRevival ");
																					
		List<DropdownToShowAllTheUsersOpportunityRevivalDto> l  = opportunityOutageService.dropdownToShowAllTheUsersOpportunityRevival(requestId); 
																	
		System.out.println("Inside controller End..   : /dropdownToShowAllTheUsersOpportunityRevival ");
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																					
	}
	

	
	
	
	
	
	
	
	
	
	
	
	
	
	// 2.1 - Request outage consent from stakeholders   [ --insert new requesting stakeholder details ]
	//													[ --update request status in opportunity table ]
	//													[ --insert comment from operator side  ]
	// /insertNewRequestingStakeholderDetailsOpportunity
	@PutMapping(value = "/insertNewRequestingStakeholderDetailsOpportunity")
//	public ResponseEntity<?> insertNewRequestingStakeholderDetailsOpportunityHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestBody InputInsertNewRequestingStakeholderDetailsOpportunityDto inputInsertNewRequestingStakeholderDetailsOpportunityDto) {
		public ResponseEntity<Integer> insertNewRequestingStakeholderDetailsOpportunityHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token,
				@RequestParam Integer requestId, @RequestParam String[] consentUserNames, @RequestParam String comment) {
						
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
		System.out.println("INPUTS: ");														
		System.out.println("opportunity requestId = "+requestId); 
		System.out.println("consentUserNames = "+consentUserNames[0]); 
		System.out.println("comment = "+comment); 
		System.out.println("Inside controller Start.. : /insertNewRequestingStakeholderDetailsOpportunity ");
																					
//		boolean res  = opportunityOutageService.insertNewRequestingStakeholderDetailsOpportunity(inputInsertNewRequestingStakeholderDetailsOpportunityDto,username); 
		int res  = opportunityOutageService.insertNewRequestingStakeholderDetailsOpportunityEMR(requestId, consentUserNames, comment,username);
		 
																	
		System.out.println("Inside controller End..   : /insertNewRequestingStakeholderDetailsOpportunity ");
		if(res > 0)
			return new ResponseEntity<>(res,HttpStatus.OK);
		else
			return new ResponseEntity<>(res,HttpStatus.NOT_MODIFIED);
																					
	}
	
	
	
	
	
	
	
	// 2.2 - Request revival consent from stakeholders   [ --insert new requesting stakeholder details ]
	//													[ --update request status in opportunity table ]
	//													[ --insert comment from operator side  ]
	// /insertNewRequestingStakeholderDetailsOpportunityRevival
	@PutMapping(value = "/insertNewRequestingStakeholderDetailsOpportunityRevival")
//	public ResponseEntity<?> insertNewRequestingStakeholderDetailsOpportunityRevivalHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestBody InsertNewRequestingStakeholderDetailsOpportunityRevivalDto insertNewRequestingStakeholderDetailsOpportunityRevivalDto) {
	public ResponseEntity<Integer> insertNewRequestingStakeholderDetailsOpportunityRevivalHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token,
			@RequestParam Integer opportunityRequestId, @RequestParam String[] consentUserNames, @RequestParam String comments) {
						
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
																				
		System.out.println("Inside controller Start.. : /insertNewRequestingStakeholderDetailsOpportunityRevival ");
		System.out.println("INPUTS: ");																			
		System.out.println("opportunityRequestId = "+opportunityRequestId);																			
		System.out.println("consentUserNames = "+consentUserNames);																			
		System.out.println("comments = "+comments);																			
		
//		boolean res  = opportunityOutageService.insertNewRequestingStakeholderDetailsOpportunityRevival(insertNewRequestingStakeholderDetailsOpportunityRevivalDto,username); 
		int res  = opportunityOutageService.opportunityRevivalService(opportunityRequestId,consentUserNames,comments,username); 
																	
		System.out.println("Inside controller End..   : /insertNewRequestingStakeholderDetailsOpportunityRevival ");
		if(res>0)
			return new ResponseEntity<>(res,HttpStatus.OK);
		else
			return new ResponseEntity<>(res,HttpStatus.NOT_MODIFIED);
																					
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
		// 2.3 - Create opportunity outage code
		// /createOpportunityOutageCode
		@PutMapping(value = "/createOpportunityOutageCode")
		public ResponseEntity<String> createOpportunityOutageCodeHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestParam Integer opportunityRequestId,
				@RequestParam String opportunity_code_issue_operator_remarks) {
							
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
																					
			System.out.println("Inside controller Start.. : /createOpportunityOutageCode ");
																						
			int rowsAffected  = opportunityOutageService.createOpportunityOutageCode(opportunityRequestId,username,opportunity_code_issue_operator_remarks); 
																		
			System.out.println("Inside controller End..   : /createOpportunityOutageCode ");
			if(rowsAffected >0)
				return new ResponseEntity<>("rowsAffected = "+rowsAffected,HttpStatus.OK);
			else
				return new ResponseEntity<>("rowsAffected = "+rowsAffected,HttpStatus.NOT_MODIFIED);
																						
		}
	
	
	
	
	
	
		
		// 2.4 - Create Opportunity return code
		// /createOpportunityReturnCode
		@PutMapping(value = "/createOpportunityReturnCode")
		public ResponseEntity<String> createOpportunityReturnCodeHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestParam Integer opportunityRequestId) {
							
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
																					
			System.out.println("Inside controller Start.. : /createOpportunityReturnCode ");
																						
			int rowsAffected  = opportunityOutageService.createOpportunityReturnCode(opportunityRequestId,username); 
																		
			System.out.println("Inside controller End..   : /createOpportunityReturnCode ");
			if(rowsAffected >0)
				return new ResponseEntity<>("rowsAffected = "+rowsAffected,HttpStatus.OK);
			else
				return new ResponseEntity<>("rowsAffected = "+rowsAffected,HttpStatus.NOT_MODIFIED);
																						
		}
		
		
		
		
		
		
		
		
		// 2.5 - Deny opportunity outage code request
		// /denyOpportunityOutageCodeRequest
		@PutMapping(value = "/denyOpportunityOutageCodeRequest")
		public ResponseEntity<?> denyOpportunityOutageCodeRequestHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestBody DenyOpportunityOutageCodeRequestDto denyOpportunityOutageCodeRequestDto) {
							
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
																					
			System.out.println("Inside controller Start.. : /denyOpportunityOutageCodeRequest ");
																						
			int rowsAffected  = opportunityOutageService.denyOpportunityOutageCodeRequest(denyOpportunityOutageCodeRequestDto); 
																		
			System.out.println("Inside controller End..   : /denyOpportunityOutageCodeRequest ");
			if(rowsAffected >0)
				return new ResponseEntity<>("rowsAffected = "+rowsAffected,HttpStatus.OK);
			else
				return new ResponseEntity<>("rowsAffected = "+rowsAffected,HttpStatus.NOT_MODIFIED);
																						
		}
		
		
		
		
		
		
		
		
		
		// 2.6 - Deny Opportunity return code request
		// /denyOpportunityReturnCodeRequest
		@PutMapping(value = "/denyOpportunityReturnCodeRequest")
		public ResponseEntity<?> denyOpportunityReturnCodeRequestHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestBody DenyOpportunityReturnCodeRequestDto denyOpportunityReturnCodeRequestDto) {
							
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
																					
			System.out.println("Inside controller Start.. : /denyOpportunityReturnCodeRequest ");
																						
			int rowsAffected  = opportunityOutageService.denyOpportunityReturnCodeRequest(denyOpportunityReturnCodeRequestDto); 
																		
			System.out.println("Inside controller End..   : /denyOpportunityReturnCodeRequest ");
			if(rowsAffected >0)
				return new ResponseEntity<>("rowsAffected = "+rowsAffected,HttpStatus.OK);
			else
				return new ResponseEntity<>("rowsAffected = "+rowsAffected,HttpStatus.NOT_MODIFIED);
																						
		}
		
		
		
		
		
		
		
		
		
		
		
		
		// 2.7 - Update opportunity outage execution timing
		// /updateOpportunityOutageExecutionTiming
		@PutMapping(value = "/updateOpportunityOutageExecutionTiming")
		public ResponseEntity<String> updateOpportunityOutageExecutionTimingHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestBody UpdateOpportunityOutageExecutionTimingDto updateOpportunityOutageExecutionTimingDto) {
							
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
																					
			System.out.println("Inside controller Start.. : /updateOpportunityOutageExecutionTiming ");
			System.out.println("INPUTS : "+updateOpportunityOutageExecutionTimingDto.toString());
																						
			int rowsAffected  = opportunityOutageService.updateOpportunityOutageExecutionTiming(updateOpportunityOutageExecutionTimingDto); 
																		
			System.out.println("Inside controller End..   : /updateOpportunityOutageExecutionTiming ");
			if(rowsAffected >0)
				return new ResponseEntity<>("rowsAffected = "+rowsAffected,HttpStatus.OK);
			else
				return new ResponseEntity<>("rowsAffected = "+rowsAffected,HttpStatus.NOT_MODIFIED);
																						
		}
		
		
		
		
		
		
		
		
		
		// 2.8 - Update opportunity return execution timing
		// /updateOpportunityReturnExecutionTiming
		@PutMapping(value = "/updateOpportunityReturnExecutionTiming")
		public ResponseEntity<String> updateOpportunityReturnExecutionTimingHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestBody UpdateOpportunityReturnExecutionTimingDto updateOpportunityReturnExecutionTimingDto) {
							
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
																					
			System.out.println("Inside controller Start.. : /updateOpportunityReturnExecutionTiming ");
																						
			int rowsAffected  = opportunityOutageService.updateOpportunityReturnExecutionTiming(updateOpportunityReturnExecutionTimingDto); 
																		
			System.out.println("Inside controller End..   : /updateOpportunityReturnExecutionTiming ");
			if(rowsAffected >0)
				return new ResponseEntity<>("rowsAffected = "+rowsAffected,HttpStatus.OK);
			else
				return new ResponseEntity<>("rowsAffected = "+rowsAffected,HttpStatus.NOT_MODIFIED);
																						
		}
		
		
		
		
		
		
		
		
		
		
		
		// 2.9 - View all Grid Code execution time
		// /viewAllGridCodeExecutionTime
		@GetMapping(value = "/viewAllGridCodeExecutionTime")
		public ResponseEntity<?> viewAllGridCodeExecutionTimeHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
							
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
																					
			System.out.println("Inside controller Start.. : /viewAllGridCodeExecutionTime ");
																						
			List<ViewAllGridCodeExecutionTimeDto> l  = opportunityOutageService.viewAllGridCodeExecutionTime(); 
																		
			System.out.println("Inside controller End..   : /viewAllGridCodeExecutionTime ");
			if(l.size()>0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																						
		}
		
		
		
		
		
		
		// 12.1 - Check the opportunities taken on particular planned request
		// /checkTheOpportunitiesTakenOnParticularPlannedRequest
		@GetMapping(value = "/checkTheOpportunitiesTakenOnParticularPlannedRequest")
		public ResponseEntity<?> checkTheOpportunitiesTakenOnParticularPlannedRequestHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestParam Integer availingOpportunityRequestId) {
							
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
																					
			System.out.println("Inside controller Start.. : /checkTheOpportunitiesTakenOnParticularPlannedRequest ");
																						
			List<CheckTheOpportunitiesTakenOnParticularPlannedRequestDto> l  = opportunityOutageService.checkTheOpportunitiesTakenOnParticularPlannedRequest(availingOpportunityRequestId); 
																		
			System.out.println("Inside controller End..   : /checkTheOpportunitiesTakenOnParticularPlannedRequest ");
			if(l.size()>0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																						
		}
		
	
	
		
		
		
		
		
		
		
		// 3.1 - View all Requests   
		// /viewAllRequestsOpportunity
		@GetMapping(value = "/viewAllRequestsOpportunity")
		public ResponseEntity<?> viewAllRequestsOpportunityHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
							
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
																					
			System.out.println("Inside controller Start.. : /viewAllRequestsOpportunity ");
																						
			List<ViewAllRequestsOpportunityOutputDto> l  = opportunityOutageService.viewAllRequestsOpportunity(); 
																		
			System.out.println("Inside controller End..   : /viewAllRequestsOpportunity ");
			if(l.size()>0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																						
		}
	
	
	
	
		
		
		
		
		// 4.1 - View button for more details about request  
		// /viewButtonForMoreDetailsAboutRequestOpp
		@GetMapping(value = "/viewButtonForMoreDetailsAboutRequestOpp")
		public ResponseEntity<List<ViewButtonForMoreDetailsAboutRequestDto>> viewButtonForMoreDetailsAboutRequestOppHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestParam Integer opportunityRequestId) {
							
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
																					
			System.out.println("Inside controller Start.. : /viewButtonForMoreDetailsAboutRequestOpp ");
																						
			List<ViewButtonForMoreDetailsAboutRequestDto> l  = opportunityOutageService.viewButtonForMoreDetailsAboutRequestOpp(opportunityRequestId); 
																		
			System.out.println("Inside controller End..   : /viewButtonForMoreDetailsAboutRequestOpp ");
			if(l.size()>0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																						
		}
	
	
	
	
	
	
	
		
		
		
		
		// eye button for more details for opportunity request id   
		// /eyeButtonForDetailsForOpportunityRequestIdOpp
		@GetMapping(value = "/eyeButtonForDetailsForOpportunityRequestIdOpp")
		public ResponseEntity<?> eyeButtonForDetailsForOpportunityRequestIdOppHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestParam Integer opportunityRequestId) {
							
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
																					
			System.out.println("Inside controller Start.. : /eyeButtonForDetailsForOpportunityRequestIdOpp ");
																						
			EyeButtonForDetailsForOpportunityRequestIdOppDto l  = opportunityOutageService.eyeButtonForDetailsForOpportunityRequestIdOpp(opportunityRequestId); 
																		
			System.out.println("Inside controller End..   : /eyeButtonForDetailsForOpportunityRequestIdOpp ");
			if(l != null)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																						
		}
		
		
		
		
		
		
		
		
		
		
		
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
