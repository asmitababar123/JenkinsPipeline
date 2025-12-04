package com.cdac.cb.controller.postgres;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.cdac.cb.dto.postgres.ApprovedOutageChats;
import com.cdac.cb.dto.postgres.CreateConsentDetailsDto;
import com.cdac.cb.dto.postgres.RevivalRequestConsentRemarksOwnerMappingDTO;
import com.cdac.cb.dto.postgres.ViewConsentForRequestDTO;
import com.cdac.cb.dto.postgres.ViewRequestedConsentsDTO;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.model.postgres.ConsentMapping;
import com.cdac.cb.model.postgres.SubmittedConsentDetails;
import com.cdac.cb.repository.postgres.ApprovedOutageRepo;
import com.cdac.cb.service.postgres.ApprovedOutageService;
import com.cdac.cb.service.postgres.ConsentDetailsService;
import com.cdac.cb.service.postgres.GeneralMailService;

@RestController
//@CrossOrigin
@RequestMapping(path = "/operator")
public class ConsentDetailsController {

	@Autowired
	private ConsentDetailsService consentDetailsService;
	
	@Autowired
	private ApprovedOutageService approvedOutageService;
	
	@Autowired
	private ApprovedOutageRepo approvedOutageRepo;
	
	@Autowired
	JwtUtil jwtUtil;
	
	//ResponseEntity<?> wildcard datatype changed by AVK from ? to method return-type
	//Revival Request Consent + Remarks			ss
	@GetMapping(value = "/revivalRequestConsentRemarksOwnerMapping")
//	public ResponseEntity<?> revivalRequestConsentRemarksOwnerMappingHandler(@RequestParam int shutdownRequestId) {
		public ResponseEntity<?> revivalRequestConsentRemarksOwnerMappingHandler(@RequestParam int shutdownRequestId ) {
		
		System.out.println("Inside controller S : revivalRequestConsentRemarksOwnerMappingHandler()");
//		List<OwnerDetails> l  = approvedOutageService.revivalRequestConsentRemarksOwnerMapping(shutdownRequestId);
		List<RevivalRequestConsentRemarksOwnerMappingDTO> l  = approvedOutageService.revivalRequestConsentRemarksOwnerMapping(shutdownRequestId);
		System.out.println("Inside controller E : revivalRequestConsentRemarksOwnerMappingHandler()");
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
	}
	
	
	
	
	
	
	
	
	
	
	@Autowired
	GeneralMailService generalMailService;
	
	
	
	
	//Revival Request Consent + Remarks			ss
	// /revivalRequestConsentRemarksInsertDetails
	@PostMapping(value = "/revivalRequestConsentRemarksInsertDetails")
//	public ResponseEntity<?> revivalRequestConsentRemarksInsertDetailsHandler(@RequestBody CreateConsentDetailsDto createConsentDetailsDto, HttpServletRequest httpS, @RequestHeader("Authorization") String token  ) {
	public ResponseEntity<String> revivalRequestConsentRemarksInsertDetailsHandler(@RequestParam int requestId,
																		@RequestParam int requestedBy,
																		@RequestParam int[] requestedUserId,
																		@RequestParam String comment,
																		@RequestParam(required = false) MultipartFile commentFile,
																		HttpServletRequest httpS, @RequestHeader("Authorization") String token) {															
		
		
		System.out.println("COMMENT FILE  uploaded  : "+commentFile);
		
		CreateConsentDetailsDto createConsentDetailsDto = new CreateConsentDetailsDto();
		createConsentDetailsDto.setRequestId(requestId);
		createConsentDetailsDto.setRequestedBy(requestedBy);
		createConsentDetailsDto.setRequestedUserId(requestedUserId);
		createConsentDetailsDto.setComment(comment);
		
		
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
		
		
		boolean insertedStatus = false;
		boolean statusUpdatedAfterInsertion = false;
		boolean submittedConsentDetailsInsertStatus = false;
		
		
		//---------------------- extracting userid ---------------------
		int userId = -1;
		try {
			if(username.equals("WRLDC")) username = "wrldc";
			userId = approvedOutageRepo.getUserIdRepo(username);

		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception extracting userId .... for username = "+username);
			e.printStackTrace();
		}
		
		createConsentDetailsDto.setRequestedBy(userId);
		//---------------------- extracting userid ---------------------
		
		
		
		
		
		
		
		System.out.println("Inside controller S : revivalRequestConsentRemarksInsertDetailsHandler() === "+ createConsentDetailsDto);
		
		
		// if ownerId array is not Empty
		if(createConsentDetailsDto.getRequestedUserId().length!=0) {
						
			// insertion in CONSENT_MAPPING TABLE
			//.................................................................................
			// following line is to map st --- op (if already exist then skip else add new mapping)
			insertedStatus = consentDetailsService.revivalRequestConsentRemarksInsertDetails(createConsentDetailsDto); 
						
			
			// Updation of cb_request_status_id in approved_outage_request				
			statusUpdatedAfterInsertion = approvedOutageService.updateStatusAfterInsertionOfRevivalRequestService(createConsentDetailsDto.getRequestId());

			//.................................................................................	
							
						
						
						
						
							
			// insertion in SUBMITTED CONSENT MAPPING TABLE 
			//..................................................................................
			{
							
				submittedConsentDetailsInsertStatus = approvedOutageService.insertSubmittedConsentDetailsByOperatorRevival(createConsentDetailsDto,commentFile);
							
			}
			//.....................................................................................
			
			

 
 							
				// sending mail  ========  start
					try {
						System.out.println("SENDING MAIL [Approved Revival CONSENT]....");
						
						// extract mail id start
						ArrayList<String> sentToList = new ArrayList<>();
						List<String> returnValue = new ArrayList<>();
						
						try {
							
						//Actual extraction of email-id using requestedUserId
							sentToList = approvedOutageRepo.extractEmailIdFromUserIds(requestedUserId);
							System.out.println("REVIVAL Consent email will be sent to Follwoing Email Ids : = "+ sentToList);
						// extract mail id end
						
						// extract elementName from shutdownRequestId  === start
							String elementName = " ";
						 	try {
								elementName = approvedOutageRepo.getElementNameRepo(requestId);
								System.out.println("Extracted element name for shutdownRequestId = "+requestId+" , elementName = "+elementName);
							} catch (Exception e) {
								// TODO: handle exception
								System.out.println("Exception Occured while extracting elementName from shutdownRequestId ... line 186");
								e.printStackTrace();
							}
						// extract elementName from shutdownRequestId  === end
							
							String mailSubject = "WRLDC : REVIVAL Consent Requested";
							String mailBody = "REVIVAL Consent has been requested from WRLDC for shutdownRequestId = "+requestId+" , elementName = "+elementName;
							returnValue = generalMailService.emailService(mailSubject, mailBody, sentToList);
							
							// we can print returnValue to check who got the mail(same list as sentToList)
							System.out.println("Printing email ids who received email notification Sucessfully ... \n"+returnValue);
							
						} catch (Exception e) {
							// TODO: handle exception
							System.out.println("Exception occured while extracting email id at /insertOutageRequestConsentEntities ");
							e.printStackTrace();
						}
						
						
						

						
					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("Exception Sending [Consent REVIVAL] mail ");
						e.printStackTrace();
						
					}
					
					// sending mail ========  end

 			
 
			
			
			
			
			
			
			
			
			
			
			
			
			
			
			
			
							
						
		}else {
			return new ResponseEntity<>("Please Select atleast one Stakeholder ... ",HttpStatus.PRECONDITION_REQUIRED);
		}
//		else {
//			
//			// CHECKING IN CONSENT_MAPPING TABLE
//			//.....................................................................................
//			
//			List<ConsentMapping>  res = approvedOutageService.checkingConsentMappingTableForARequestId(createConsentDetailsDto.getRequestId());
//			
//			//.....................................................................................
//			
//			
//			
//			if(res.size()>0) {
//				
//				// insertion in SUBMITTED CONSENT MAPPING TABLE 
//				//..................................................................................
//
//					submittedConsentDetailsInsertStatus = approvedOutageService.insertSubmittedConsentDetailsByOperatorRevival(createConsentDetailsDto,commentFile);
//					
//				//..................................................................................
//			}
//			
//			
//			
//		}
		
		
		
		
		
		
		
		
		System.out.println("Inside controller E : revivalRequestConsentRemarksInsertDetails()");
		return new ResponseEntity<>("REVIVAL : Consent Requested Successfully .... ",HttpStatus.CREATED);
		
//		if((insertedStatus==true && statusUpdatedAfterInsertion == true) && submittedConsentDetailsInsertStatus == true )
//			return new ResponseEntity<>(insertedStatus,HttpStatus.CREATED);
//		else
//			return new ResponseEntity<>(insertedStatus,HttpStatus.NOT_MODIFIED);
		
		
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	//View received consents			ss
	@GetMapping(value = "/viewReceivedConsents")
	public ResponseEntity<?> viewReceivedConsentsHandler(@RequestParam int shutdownRequestId) {
					
		System.out.println(" == "+shutdownRequestId);
		List<SubmittedConsentDetails> l  = consentDetailsService.viewReceivedConsents(shutdownRequestId);
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
	}
	
	
	
	
	//View requested consents			ss
	// /viewRequestedConsents
	@GetMapping(value = "/viewRequestedConsents")
	public ResponseEntity<?> viewRequestedConsentsHandler(@RequestParam int shutdownRequestId) {
						
		List<ViewRequestedConsentsDTO> l  = consentDetailsService.viewRequestedConsents(shutdownRequestId);
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
	}
	
	
	
	
	
	
	
	
	//View Consent for request			ss
	// /viewConsentsForRequest
	@GetMapping(value = "/viewConsentsForRequest")
	public ResponseEntity<List<ViewConsentForRequestDTO>> viewConsentsForRequestHandler(@RequestParam int shutdownRequestId) {
							
		System.out.println(" shutdownRequestId controller = "+shutdownRequestId);
		List<ViewConsentForRequestDTO> l  = consentDetailsService.viewConsentsForRequest(shutdownRequestId);
//		List<SubmittedConsentDetails> l  = consentDetailsService.viewConsentsForRequest(shutdownRequestId);
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NO_CONTENT);//AVK
	}
	
	
	
	
	
	
	
	
	
	
	
	// printing chats			ss
	// /printChats
	@GetMapping(value = "/printChats")
	public ResponseEntity<?> printChatsHandler(@RequestBody ApprovedOutageChats approvedOutageChats) {
							
		System.out.println(" shutdownRequestId controller = "+approvedOutageChats.toString());
		boolean status  = consentDetailsService.printChats(approvedOutageChats);
//		List<SubmittedConsentDetails> l  = consentDetailsService.viewConsentsForRequest(shutdownRequestId);
		if(status==true)
			return new ResponseEntity<>("downloaded...",HttpStatus.OK);
		else
			return new ResponseEntity<>("status returned false...",HttpStatus.NOT_FOUND);
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
