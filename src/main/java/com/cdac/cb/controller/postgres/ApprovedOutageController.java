package com.cdac.cb.controller.postgres;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import javax.servlet.http.HttpServletRequest;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.cdac.cb.dto.oracle.GetOutageTagFromOracleDTO;
import com.cdac.cb.dto.postgres.AcTransmissionLineCircuitDto;
import com.cdac.cb.dto.postgres.ApprovedVSActualDelayRequest;
import com.cdac.cb.dto.postgres.AssociatedOwnersListDto;
import com.cdac.cb.dto.postgres.BayDto;
import com.cdac.cb.dto.postgres.ConsolidatedRevivalRequestsViewDto;
import com.cdac.cb.dto.postgres.CreateApprovedOutageCodeDto;
import com.cdac.cb.dto.postgres.CreateConsentDetailsDto;
import com.cdac.cb.dto.postgres.CreateRevivalOutageCodeDto;
import com.cdac.cb.dto.postgres.CustomReportsGenUnitResultDto;
import com.cdac.cb.dto.postgres.DenyCodeGenerationOfApprovedOutageRequestDto;
import com.cdac.cb.dto.postgres.DenyCodeGenerationOfApprovedRevivalRequestDto;
import com.cdac.cb.dto.postgres.ElementAvailabilityReportDto;
import com.cdac.cb.dto.postgres.ElementTripSummaryDto;
import com.cdac.cb.dto.postgres.ErrorResponse;
import com.cdac.cb.dto.postgres.FetchPlannedOutageDTO;
import com.cdac.cb.dto.postgres.ForListOfSubmittedConsentDetailsDto;
import com.cdac.cb.dto.postgres.GetCountPendingTotalRevivalDTO;
import com.cdac.cb.dto.postgres.HistoryOfCancelledOutageRequestDto;
import com.cdac.cb.dto.postgres.HistoryOfCancelledRevivalRequestDto;
import com.cdac.cb.dto.postgres.IssuedOutageCodesForPushToOracleOutputDto;
import com.cdac.cb.dto.postgres.IssuedOutageCodesResponseDto;
import com.cdac.cb.dto.postgres.ListOfRequestedForOutageCodeCancellationDto;
import com.cdac.cb.dto.postgres.ListOfRequestedForRevivalCodeCancellationDto;
import com.cdac.cb.dto.postgres.MisApprovedVsAvailedDto;
import com.cdac.cb.dto.postgres.MonthlyCodeDistributionDTO;
import com.cdac.cb.dto.postgres.MultipleExecutionDto;
import com.cdac.cb.dto.postgres.MultipleExecutionRevivalDto;
import com.cdac.cb.dto.postgres.RegionalSummaryReportDetailsDto;
import com.cdac.cb.dto.postgres.RegionalSummaryReportDto;
import com.cdac.cb.dto.postgres.ReviewAndUpdateOutageExecutionTimeDto;
import com.cdac.cb.dto.postgres.ReviewAndUpdateRevivalExecutionTimeDto;
import com.cdac.cb.dto.postgres.ShiftWiseReportDto;
import com.cdac.cb.dto.postgres.ShowAllIssuedCodesDto;
import com.cdac.cb.dto.postgres.StatsForApprovedOutageTableDto;
import com.cdac.cb.dto.postgres.StatsForApprovedRevivalTableDto;
import com.cdac.cb.dto.postgres.ViewAllCancelledCodesDto;
import com.cdac.cb.dto.postgres.ViewBetweenDatesDto;
import com.cdac.cb.dto.postgres.ViewIssuedViolationCodeDto;
import com.cdac.cb.dto.postgres.ViewOutageRequestConsentEntitiesDTO;
import com.cdac.cb.dto.postgres.ViewReceivedRequestsAndAllFunctionalitiesDto;
import com.cdac.cb.dto.postgres.ViewReceivedRequestsForApprovedRevivalCodeGenerationDto;
import com.cdac.cb.dto.postgres.ViewRequestedOutageAndRevivalConsentsDto;
import com.cdac.cb.jwt.Dto.ApprovedOutageHistogramDTO;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.model.postgres.ApprovedOutageRequests;
import com.cdac.cb.model.postgres.ConsentMapping;
import com.cdac.cb.repository.oracle.OracleRepo;
import com.cdac.cb.repository.postgres.ApprovedOutageRepo;
import com.cdac.cb.repository.postgres.o.AcTransmissionLineCircuitRepo;
import com.cdac.cb.repository.postgres.o.BayRepo;
import com.cdac.cb.repository.postgres.o.BusReactorRepo;
import com.cdac.cb.repository.postgres.o.BusRepo;
import com.cdac.cb.repository.postgres.o.FscRepo;
import com.cdac.cb.repository.postgres.o.GeneratingUnitRepo;
import com.cdac.cb.repository.postgres.o.HvdcLineCircuitRepo;
import com.cdac.cb.repository.postgres.o.HvdcPoleRepo;
import com.cdac.cb.repository.postgres.o.LineReactorRepo;
import com.cdac.cb.repository.postgres.o.TcscRepo;
import com.cdac.cb.repository.postgres.o.TransformerRepo;
import com.cdac.cb.service.postgres.ApprovedOutageService;
import com.cdac.cb.service.postgres.GeneralMailService;

import lombok.extern.slf4j.Slf4j;



@RestController
@CrossOrigin
@Slf4j
@RequestMapping(path = "/operator")
public class ApprovedOutageController {
	
	
	
	@Autowired 
	ApprovedOutageService approvedOutageService;
	@Autowired
	OracleRepo oracleRepo;
	private static final String SECRET_KEY = "Shubham";
	@Autowired
	JwtUtil jwtUtil;
	
	public static String jwtToken = null;
	
	
//	private static final Logger log = LoggerFactory.getLogger(ApprovedOutageController.class);
	
	//ResponseEntity<?> wildcard datatype changed by AVK from ? to method return-type
	
	//AVK
	//Fetch shutdown tags from Oracle
	@GetMapping("/getApprovedOutageTagsOpr")
	public ResponseEntity<List<GetOutageTagFromOracleDTO>> getApprovedOutageTagsHandler(@RequestParam Integer shutdownRequestId)
	{
		List<GetOutageTagFromOracleDTO> res=null;
		
		res=approvedOutageService.getApprovedOutageTags(shutdownRequestId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
	}
	
	//AVK
	//Fetch daily approved outages from Oracle according to today's date
	@GetMapping("/insertDailyApprovedOutagesInPGDB")
	public ResponseEntity<?> insertDailyApprovedOutagesInPGDBHandler()
	{      
		System.out.println("Inside controller ... /insertDailyApprovedOutagesInPGDB");
		
		int rowsAffected=0;
		ErrorResponse errorResponse=null;
		
		System.out.println("Calling service ... insertDailyApprovedOutagesInPGDB");
		rowsAffected=approvedOutageService.insertDailyApprovedOutagesInPGDB();
		System.out.println("Service call done, now returning results to FE ...");
		
		if(rowsAffected>0)
		{
			System.out.println("Daily approved outages fetched successfully ...");
			System.out.println("Exiting controller ... /insertDailyApprovedOutagesInPGDB");
			return new ResponseEntity<>(rowsAffected, HttpStatus.ACCEPTED);
		}
		else if(rowsAffected==-5)
		{
			errorResponse=new ErrorResponse("Error in fetching daily planned outage data from Oracle.", rowsAffected);
			System.out.println("Exiting controller ... /insertDailyApprovedOutagesInPGDB");
			return new ResponseEntity<>(errorResponse, HttpStatus.LOOP_DETECTED);
		}
		else if(rowsAffected==-6)
		{
			errorResponse=new ErrorResponse("Error in inserting daily planned outage data into PostgreSQL.", rowsAffected);
			System.out.println("Exiting controller ... /insertDailyApprovedOutagesInPGDB");
			return new ResponseEntity<>(errorResponse, HttpStatus.VARIANT_ALSO_NEGOTIATES);
		}
		else if(rowsAffected==-7)
		{
			errorResponse=new ErrorResponse("Daily approved outages are either already added or "
					+ "not present for today.", rowsAffected);
			System.out.println("Exiting controller ... /insertDailyApprovedOutagesInPGDB");
			return new ResponseEntity<>(errorResponse, HttpStatus.NETWORK_AUTHENTICATION_REQUIRED);
		}
		//condition added for 0 rows insertion (RM)
		else if(rowsAffected==0)
		{
			 errorResponse = new ErrorResponse("Daily approved outages are either already added or "
						+ "not present for today.", rowsAffected);
			    return new ResponseEntity<>(errorResponse, HttpStatus.NETWORK_AUTHENTICATION_REQUIRED);
		}
		else
		{
			errorResponse=new ErrorResponse ("Server error, please try after some time ...", rowsAffected);
			System.out.println("Exiting controller ... /insertDailyApprovedOutagesInPGDB");
			return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	
	
	
	
	
	
	
	
	
	
	// show list of requested Approved Outages     ss
	@GetMapping(value = "/requestedApprovedOutagesList")
	public ResponseEntity<?> requestedApprovedOutagesListHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
							
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
		System.out.println("Inside controller S : /requestedApprovedOutagesList ");	
		log.info("{} [ {} ] Inside controller S : /requestedApprovedOutagesList ",httpS.getRemoteAddr(),username);
		List<ApprovedOutageRequests> l  = approvedOutageService.requestedApprovedOutagesList(); 
		System.out.println("Inside controller E : /requestedApprovedOutagesList ");
		log.info("{} [ {} ] Inside controller E : /requestedApprovedOutagesList ",httpS.getRemoteAddr(),username);
		
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
								
	}
	
	
	

	
	// View button(EYE BUTTON) for more details about request		ss
	@GetMapping(value = "/requestedApprovedOutagesListView")
	public ResponseEntity<ApprovedOutageRequests> requestedApprovedOutagesListViewHandler(@RequestParam int shutdownRequestId, HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
		log.info("{} [ {} ] Entered controller : /requestedApprovedOutagesList ",httpS.getRemoteAddr(),username);
		System.out.println("Entered controller : /requestedApprovedOutagesList ");
		ApprovedOutageRequests l  = approvedOutageService.requestedApprovedOutagesListView(shutdownRequestId); 
		log.info("{} [ {} ] Exited controller : /requestedApprovedOutagesList ",httpS.getRemoteAddr(),username);
		System.out.println("Exited controller : /requestedApprovedOutagesList");
		
		if(l!=null)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
								
	}
	
	
	
	// View History of Issued Approved outage codes
	@GetMapping(value = "/historyOfIssuedApprovedOutageCodes")
	public ResponseEntity<?> historyOfIssuedApprovedOutageCodesHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
		
		log.info("{} [ {} ] Entered controller : /historyOfIssuedApprovedOutageCodes ",httpS.getRemoteAddr(),username);
		List<FetchPlannedOutageDTO> l  = approvedOutageService.historyOfIssuedApprovedOutageCodes();
		log.info("{} [ {} ] Exited controller : /historyOfIssuedApprovedOutageCodes ",httpS.getRemoteAddr(),username);

		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
	}
	
	
	
	
	
		// Denied Approved outages History
		@GetMapping(value = "/deniedApprovedOutagesHistory")
		public ResponseEntity<?> deniedApprovedOutagesHistoryHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
				
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			
			
			
			log.info("{} [ {} ] Entered controller : /deniedApprovedOutagesHistory ",httpS.getRemoteAddr(),username);
			List<ApprovedOutageRequests> l  = approvedOutageService.deniedApprovedOutagesHistory();
			log.info("{} [ {} ] Exited controller : /deniedApprovedOutagesHistory ",httpS.getRemoteAddr(),username);

			if(l.size()>0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
		}
		
		
	
		// View all requests with status and grid codes
				@GetMapping(value = "/viewAllRequestsWithStatusAndGridCodes")
				public ResponseEntity<?> viewAllRequestsWithStatusAndGridCodesHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
						
					// Extracting ip and username
					System.out.println("===ip : "+httpS.getRemoteAddr());
					if (token.startsWith("Bearer ")) {
			            token = token.substring(7);
			        }
					String username = jwtUtil.getUsernameFromToken(token);
					System.out.println("UserName = "+username);
					// **************************
					
					
					
					log.info("{} [ {} ] Entered controller : /viewAllRequestsWithStatusAndGridCodes ",httpS.getRemoteAddr(),username);
					List<ApprovedOutageRequests> l  = approvedOutageService.viewAllRequestsWithStatusAndGridCodes();
					log.info("{} [ {} ] Exited controller : /viewAllRequestsWithStatusAndGridCodes ",httpS.getRemoteAddr(),username);

					if(l.size()>0)
						return new ResponseEntity<>(l,HttpStatus.OK);
					else
						return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
				}
				
				
	
				// Show eligible requests for update outage timing
				@GetMapping(value = "/showEligibleRequestsForUpdateOutageTiming")
				public ResponseEntity<?> showEligibleRequestsForUpdateOutageTimingHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
							
					// Extracting ip and username
					System.out.println("===ip : "+httpS.getRemoteAddr());
					if (token.startsWith("Bearer ")) {
			            token = token.substring(7);
			        }
					String username = jwtUtil.getUsernameFromToken(token);
					System.out.println("UserName = "+username);
					// **************************
					
					
					
					log.info("{} [ {} ] Entered controller : /showEligibleRequestsForUpdateOutageTiming ",httpS.getRemoteAddr(),username);
					List<ApprovedOutageRequests> l  = approvedOutageService.showEligibleRequestsForUpdateOutageTiming();
					log.info("{} [ {} ] Exited controller : /showEligibleRequestsForUpdateOutageTiming ",httpS.getRemoteAddr(),username);

					if(l.size()>0)
						return new ResponseEntity<>(l,HttpStatus.OK);
					else
						return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
				}
				
				
				
				
				// View received requests for approved revival code generation
				@GetMapping(value = "/viewReceivedRequestsForApprovedRevivalCodeGeneration")
				public ResponseEntity<?> viewReceivedRequestsForApprovedRevivalCodeGenerationHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
						
					// Extracting ip and username
					System.out.println("===ip : "+httpS.getRemoteAddr());
					if (token.startsWith("Bearer ")) {
			            token = token.substring(7);
			        }
					String username = jwtUtil.getUsernameFromToken(token);
					System.out.println("UserName = "+username);
					// **************************
					
					
					
					log.info("{} [ {} ] Entered controller : /viewReceivedRequestsForApprovedRevivalCodeGeneration ",httpS.getRemoteAddr(),username);
//					List<ApprovedOutageRequests> l  = approvedOutageService.viewReceivedRequestsForApprovedRevivalCodeGeneration();
					List<ViewReceivedRequestsForApprovedRevivalCodeGenerationDto> l  = approvedOutageService.viewReceivedRequestsForApprovedRevivalCodeGeneration();
					log.info("{} [ {} ] Exited controller : /viewReceivedRequestsForApprovedRevivalCodeGeneration ",httpS.getRemoteAddr(),username);
					if(l.size()>0)
						return new ResponseEntity<>(l,HttpStatus.OK);
					else
						return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
				}
				
				
				// View button for more details about request
				@GetMapping(value = "/viewButtonForMoreDetailsAboutRequest")
				public ResponseEntity<?> viewButtonForMoreDetailsAboutRequestHandler(@RequestParam int shutdownRequestId,HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
					
					// Extracting ip and username
					System.out.println("===ip : "+httpS.getRemoteAddr());
					if (token.startsWith("Bearer ")) {
			            token = token.substring(7);
			        }
					String username = jwtUtil.getUsernameFromToken(token);
					System.out.println("UserName = "+username);
					// **************************
					
					
					
					log.info("{} [ {} ] Entered controller : /viewButtonForMoreDetailsAboutRequest ",httpS.getRemoteAddr(),username);
					List<ApprovedOutageRequests> l  = approvedOutageService.viewButtonForMoreDetailsAboutRequest(shutdownRequestId);
					log.info("{} [ {} ] Exited controller : /viewButtonForMoreDetailsAboutRequest ",httpS.getRemoteAddr(),username);
					if(l.size()>0)
						return new ResponseEntity<>(l,HttpStatus.OK);
					else
						return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
				}
				
				
				
				// Create revival outage code
				// /createRevivalOutageCode
				@PutMapping(value = "/createRevivalOutageCode")
//				public ResponseEntity<?> createRevivalOutageCodeHandler(@RequestBody CreateRevivalOutageCodeDto requestbody, HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
					public ResponseEntity<Object> createRevivalOutageCodeHandler(@RequestParam int shutdown_request_id, @RequestParam String other_ldc_codes_revival,
																			@RequestParam(required = false) String operatorsRemark,
																			@RequestParam(required = false)  MultipartFile revivalFile, HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
							
					// Extracting ip and username
					System.out.println("===ip : "+httpS.getRemoteAddr());
					if (token.startsWith("Bearer ")) {
			            token = token.substring(7);
			        }
					String username = jwtUtil.getUsernameFromToken(token);
					System.out.println("UserName = "+username);
					// **************************
					
					log.info("{} [ {} ] Entered controller : /createRevivalOutageCode ",httpS.getRemoteAddr(),username);
					System.out.println("REVIVAL FILE UPLOADED ... : "+revivalFile);
					System.out.println("shutdownRequestId = "+shutdown_request_id);
					System.out.println("operatorsRemark = "+operatorsRemark);
					
					int rowsUpdated = 0;
					ErrorResponse errorResponse=null;//AVK
					try {
						
						rowsUpdated  = approvedOutageService.createRevivalOutageCode(shutdown_request_id,operatorsRemark,revivalFile,other_ldc_codes_revival,username);
						log.info("{} [ {} ] Exited controller : /createRevivalOutageCode ",httpS.getRemoteAddr(),username);
						
						if(rowsUpdated>0)
							return new ResponseEntity<>("Revived Successfully"+rowsUpdated,HttpStatus.OK);
						else
							return new ResponseEntity<>("No rows were updated...Element might already be revived..! ",HttpStatus.NOT_MODIFIED);
						
					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("Exception Caught at Controller level: /createRevivalOutageCode ");
						System.out.println("Exception message = "+e.getMessage());
						System.out.println("Exception STACK TRACE, e = "+e.getStackTrace());
						errorResponse=new ErrorResponse(e.getMessage(), rowsUpdated);
						return new ResponseEntity<>(errorResponse, HttpStatus.BANDWIDTH_LIMIT_EXCEEDED);//AVK
						//return new ResponseEntity<>("No rows were updated...Element might already be revived..! ,Exception message  = "+e.getMessage(),HttpStatus.NOT_FOUND);
					}


//					if(rowsUpdated>0)
//						return new ResponseEntity<>(rowsUpdated,HttpStatus.OK);
//					else
//						return new ResponseEntity<>("No rows were updated...Element might already be revived..! ",HttpStatus.NOT_FOUND);
					
					
					
					
				}
				
				
				
				
				
				//History of Issued Approved revival codes
				@GetMapping(value = "/historyOfIssuedApprovedRevivalCodes")
				public ResponseEntity<?> historyOfIssuedApprovedRevivalCodesHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
						
					// Extracting ip and username
					System.out.println("===ip : "+httpS.getRemoteAddr());
					if (token.startsWith("Bearer ")) {
			            token = token.substring(7);
			        }
					String username = jwtUtil.getUsernameFromToken(token);
					System.out.println("UserName = "+username);
					// **************************
					
					
					log.info("{} [ {} ] Entered controller : /historyOfIssuedApprovedRevivalCodes ",httpS.getRemoteAddr(),username);
					List<ApprovedOutageRequests> l  = approvedOutageService.historyOfIssuedApprovedRevivalCodes();
					log.info("{} [ {} ] Exited controller : /historyOfIssuedApprovedRevivalCodes ",httpS.getRemoteAddr(),username);

					if(l.size()>0)
						return new ResponseEntity<>(l,HttpStatus.OK);
					else
						return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
				}
				
				
				
				
				// Created by SA , commented by ss
				// No longer required as query updated and new Api Created
//				// Deny code generation of approved revival request
//				@GetMapping(value = "/denyCodeGenerationOfApprovedRevivalRequest")
//				public ResponseEntity<?> denyCodeGenerationOfApprovedRevivalRequestHandler() {
//							
//					List<ApprovedOutageRequests> l  = approvedOutageService.denyCodeGenerationOfApprovedRevivalRequest();
//					if(l.size()>0)
//						return new ResponseEntity<>(l,HttpStatus.OK);
//					else
//						return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
//				}
				
				
				// Denied Approved revival History
				@GetMapping(value = "/deniedApprovedRevivalHistory")
				public ResponseEntity<?> deniedApprovedRevivalHistoryHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
						
					// Extracting ip and username
					System.out.println("===ip : "+httpS.getRemoteAddr());
					if (token.startsWith("Bearer ")) {
			            token = token.substring(7);
			        }
					String username = jwtUtil.getUsernameFromToken(token);
					System.out.println("UserName = "+username);
					// **************************
					
					
					log.info("{} [ {} ] Entered controller : /deniedApprovedRevivalHistory ",httpS.getRemoteAddr(),username);
					List<ApprovedOutageRequests> l  = approvedOutageService.deniedApprovedRevivalHistory();
					log.info("{} [ {} ] Exited controller : /deniedApprovedRevivalHistory ",httpS.getRemoteAddr(),username);

					if(l.size()>0)
						return new ResponseEntity<>(l,HttpStatus.OK);
					else
						return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
				}
				
	
	
	
				// Eligible for Mail Alerts for late revival code requests
				@GetMapping(value = "/eligibleForMailAlertsForLateRevivalCodeRequests")
				public ResponseEntity<?> eligibleForMailAlertsForLateRevivalCodeRequestsHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
						
					// Extracting ip and username
					System.out.println("===ip : "+httpS.getRemoteAddr());
					if (token.startsWith("Bearer ")) {
			            token = token.substring(7);
			        }
					String username = jwtUtil.getUsernameFromToken(token);
					System.out.println("UserName = "+username);
					// **************************
					
					log.info("{} [ {} ] Entered controller : /eligibleForMailAlertsForLateRevivalCodeRequests ",httpS.getRemoteAddr(),username);
					List<ApprovedOutageRequests> l  = approvedOutageService.eligibleForMailAlertsForLateRevivalCodeRequests();
					log.info("{} [ {} ] Exited controller : /eligibleForMailAlertsForLateRevivalCodeRequests ",httpS.getRemoteAddr(),username);

					if(l.size()>0)
						return new ResponseEntity<>(l,HttpStatus.OK);
					else
						return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
				}
				
				
				
				
				// Show History of updated outages Timings
				@GetMapping(value = "/showHistoryOfUpdatedOutagesTimings")
				public ResponseEntity<?> showHistoryOfUpdatedOutagesTimingsHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
						
					// Extracting ip and username
					System.out.println("===ip : "+httpS.getRemoteAddr());
					if (token.startsWith("Bearer ")) {
			            token = token.substring(7);
			        }
					String username = jwtUtil.getUsernameFromToken(token);
					System.out.println("UserName = "+username);
					// **************************
					
					log.info("{} [ {} ] Entered controller : /showHistoryOfUpdatedOutagesTimings ",httpS.getRemoteAddr(),username);
					List<ApprovedOutageRequests> l  = approvedOutageService.showHistoryOfUpdatedOutagesTimings();
					log.info("{} [ {} ] Exited controller : /showHistoryOfUpdatedOutagesTimings ",httpS.getRemoteAddr(),username);

					if(l.size()>0)
						return new ResponseEntity<>(l,HttpStatus.OK);
					else
						return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
				}
				
				
				// Show History of updated revival Timings
				@GetMapping(value = "/showHistoryOfUpdatedRevivalTimings")
				public ResponseEntity<?> showHistoryOfUpdatedRevivalTimingsHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
						
					// Extracting ip and username
					System.out.println("===ip : "+httpS.getRemoteAddr());
					if (token.startsWith("Bearer ")) {
			            token = token.substring(7);
			        }
					String username = jwtUtil.getUsernameFromToken(token);
					System.out.println("UserName = "+username);
					// **************************
					
					log.info("{} [ {} ] Entered controller : /showHistoryOfUpdatedRevivalTimings ",httpS.getRemoteAddr(),username);
					List<ApprovedOutageRequests> l  = approvedOutageService.showHistoryOfUpdatedRevivalTimings();
					log.info("{} [ {} ] Exited controller : /showHistoryOfUpdatedRevivalTimings ",httpS.getRemoteAddr(),username);

					if(l.size()>0)
						return new ResponseEntity<>(l,HttpStatus.OK);
					else
						return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
				}
	
	
				
				
				
		// Outage Request Consent + Remarks 			ss
		// /viewOutageRequestConsentEntities
		@GetMapping(value = "/viewOutageRequestConsentEntities")
		public ResponseEntity<List<ViewOutageRequestConsentEntitiesDTO>> viewOutageRequestConsentEntitiesHandler(@RequestParam int shutdownRequestId, HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
//			public ResponseEntity<?> viewOutageRequestConsentEntitiesHandler() {
				
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			
					
			System.out.println("Entered controller : /viewOutageRequestConsentEntities  ");		
			log.info("{} [ {} ] Entered controller : /viewOutageRequestConsentEntities ",httpS.getRemoteAddr(),username);
//			List<OwnerDetails> l  = approvedOutageService.viewOutageRequestConsentEntities(); 
//			List<OwnerDetails> l  = approvedOutageService.viewOutageRequestConsentEntities(shutdownRequestId); 
			List<ViewOutageRequestConsentEntitiesDTO> l  = approvedOutageService.viewOutageRequestConsentEntities(shutdownRequestId); 
			log.info("{} [ {} ] Exited controller : /viewOutageRequestConsentEntities ",httpS.getRemoteAddr(),username);
			System.out.println("Exited controller : /viewOutageRequestConsentEntities ");
					
			if(l.size()>0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
											
		}
	
	
		
		
		
		
		
		@Autowired
		GeneralMailService generalMailService;
		
		
		// Outage Request Consent + Remarks 			ss
		// /insertOutageRequestConsentEntities
		@PostMapping(value = "/insertOutageRequestConsentEntities")
//		public ResponseEntity<?> insertOutageRequestConsentEntitiesHandler(@RequestBody CreateConsentDetailsDto createConsentDetailsDto,  HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
		public ResponseEntity<String> insertOutageRequestConsentEntitiesHandler(@RequestParam int requestId,
																			@RequestParam int requestedBy,
																			@RequestParam int[] requestedUserId,
																			@RequestParam String comment,
																			@RequestParam(required = false) MultipartFile commentFile,
																			HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
			
			
//			MultipartFile commentFile = null;
			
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
			
			
			System.out.println("Entered controller : /insertOutageRequestConsentEntities === "+ createConsentDetailsDto);	
			log.info("{} [ {} ] Entered controller : /insertOutageRequestConsentEntities : input = {} ",httpS.getRemoteAddr(),username,createConsentDetailsDto);
			
			
			System.out.println("COMMENT FILE UPLOADED : "+commentFile);
			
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
			
			
			
			
			
			
			// if userId array is not Empty
			if(createConsentDetailsDto.getRequestedUserId().length!=0) {
				
				// insertion in CONSENT_MAPPING TABLE
				//.................................................................................
				// following line is to map st --- op (if already exist then skip else add new mapping)
				insertedStatus = approvedOutageService.insertOutageRequestConsentEntities(createConsentDetailsDto); 
				
				
				// Updation of cb_request_status_id in approved_outage_request	
				statusUpdatedAfterInsertion = approvedOutageService.statusUpdatedAfterInsertion(createConsentDetailsDto.getRequestId());
				
				
				//.................................................................................	
					
				
				
				
				
					
				// insertion in SUBMITTED CONSENT MAPPING TABLE 
				//..................................................................................
				{
					
					submittedConsentDetailsInsertStatus = approvedOutageService.insertSubmittedConsentDetailsByOperator(createConsentDetailsDto,commentFile);
//					log.info("{} [ {} ] in Api '/insertOutageRequestConsentEntities'  Either 'insertedStatus' or 'statusUpdatedAfterInsertion' returned false ",httpS.getRemoteAddr(),username);

				} 

				//.....................................................................................
					
				
				
				// sending mail  ========  start
					try {
						System.out.println("SENDING MAIL [Approved Outage CONSENT]....");
						
						// extract mail id start
						ArrayList<String> sentToList = new ArrayList<>();
						List<String> returnValue = new ArrayList<>();
						
						try {
							
						//Actual extraction of email-id using requestedUserId
							sentToList = approvedOutageRepo.extractEmailIdFromUserIds(requestedUserId);
							System.out.println("OUTAGE Consent email will be sent to Follwoing Email Ids : = "+ sentToList);
						// extract mail id end
						
						// extract elementName from shutdownRequestId  === start
							String elementName = " ";
						 	try {
								elementName = approvedOutageRepo.getElementNameRepo(requestId);
								System.out.println("Extracted element name for shutdownRequestId = "+requestId+" , elementName = "+elementName);
							} catch (Exception e) {
								// TODO: handle exception
								System.out.println("Exception Occured while extracting elementName from shutdown requestId ... line 687");
								e.printStackTrace();
							}
						// extract elementName from shutdownRequestId  === end
							
							String mailSubject = "WRLDC : Outage Consent Requested";
							String mailBody = "OUTAGE Consent has been requested from WRLDC for shutdownRequestId = "+requestId+" , elementName = "+elementName;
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
						System.out.println("Exception Sending [Consent Outage] mail ");
						e.printStackTrace();
						
					}
					
					// sending mail ========  end

				
				
				
				
				
				
				
				
			}else {
				return new ResponseEntity<>("Please Select atleast one Stakeholder ... ",HttpStatus.PRECONDITION_REQUIRED);
			}
//			else {
//				
//				// CHECKING IN CONSENT_MAPPING TABLE
//				//.....................................................................................
//				
//				List<ConsentMapping>  res = approvedOutageService.checkingConsentMappingTableForARequestId(createConsentDetailsDto.getRequestId());
//				
//				//.....................................................................................
//				
//				
//				
//				if(res.size()>0) {
//					
//					// insertion in SUBMITTED CONSENT MAPPING TABLE 
//					//..................................................................................
//
//						submittedConsentDetailsInsertStatus = approvedOutageService.insertSubmittedConsentDetailsByOperator(createConsentDetailsDto,commentFile);
//						
//					//..................................................................................
//				}
//				
//				
//				
//			}
			
				
				
				
			System.out.println("Exited controller : /insertOutageRequestConsentEntities");
			log.info("{} [ {} ] Exited controller : /insertOutageRequestConsentEntities ",httpS.getRemoteAddr(),username);
			return new ResponseEntity<>("OUTAGE : Consent Requested Successfully .... ",HttpStatus.CREATED);

//			if((insertedStatus==true && statusUpdatedAfterInsertion == true) && submittedConsentDetailsInsertStatus == true )
//				return new ResponseEntity<>(insertedStatus,HttpStatus.CREATED);
//			else
//				return new ResponseEntity<>(insertedStatus,HttpStatus.NOT_MODIFIED);
			
													
		}
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		// Create approved outage code 			ss
		// /createApprovedOutageCode
		@PutMapping(value = "/createApprovedOutageCode")
//		public ResponseEntity<?> createApprovedOutageCodeHandler(@RequestBody CreateApprovedOutageCodeDto createApprovedOutageCodeDto,   HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			public ResponseEntity<Object> createApprovedOutageCodeHandler(@RequestParam int shutdownRequestId,
					@RequestParam int cbOutageTagId,//AVK
																	@RequestParam(required = false) String operatorsRemark,
																	@RequestParam(required = false) String cbOutageTag,
																	@RequestParam(required = false) String cbOtherLdcCodes,
																	@RequestParam(required = false) MultipartFile outageFile,HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
				
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			
			
			
									
			System.out.println("Entered controller : createApprovedOutageCodeHandler() "+shutdownRequestId+"  "+operatorsRemark+"  "+outageFile+" "+cbOutageTag+" "+cbOtherLdcCodes);							

			log.info("{} [ {} ] Entered controller : createApprovedOutageCodeHandler() shutdownRequestId = "+shutdownRequestId+" , operatorsRemark = "+operatorsRemark+" , outageFile = "+outageFile+" , cbOutageTag = "+cbOutageTag+" , cbOtherLdcCodes = "+cbOtherLdcCodes,httpS.getRemoteAddr(),username);
			
			System.out.println("OUTAGE FILE UPLOADED   ... : "+outageFile);	
			log.info("{} [ {} ] OUTAGE FILE UPLOADED   ... : "+outageFile,httpS.getRemoteAddr(),username);

			
//			int  rowsAffected  = approvedOutageService.createApprovedOutageCode(createApprovedOutageCodeDto); AVK 
			int  rowsAffected  = approvedOutageService.createApprovedOutageCode(shutdownRequestId,operatorsRemark,outageFile,cbOutageTag,cbOutageTagId,cbOtherLdcCodes,username); 
			System.out.println("Exited controller : createApprovedOutageCodeHandler()");
			log.info("{} [ {} ] Exited controller : /createApprovedOutageCode ",httpS.getRemoteAddr(),username);
									
			if(rowsAffected>0)
				return new ResponseEntity<>(rowsAffected,HttpStatus.CREATED);
			else
				return new ResponseEntity<>("No Rows were updated ...!(Element might be already OUT...!)",HttpStatus.NOT_MODIFIED);
															
		}
		
		
		
		// ss
		// Deny code generation of approved outage request 			ss
		// /denyCodeGenerationOfApprovedOutageRequest
		@PutMapping(value = "/denyCodeGenerationOfApprovedOutageRequest")
		public ResponseEntity<?> denyCodeGenerationOfApprovedOutageRequestHandler(@RequestBody DenyCodeGenerationOfApprovedOutageRequestDto denyCodeGenerationOfApprovedOutageRequestDto, HttpServletRequest httpS, @RequestHeader("Authorization") String token  ) {
			
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
				
			
			//System.out.println("Entered controller : denyCodeGenerationOfApprovedOutageRequestHandler() "+ denyCodeGenerationOfApprovedOutageRequestDto.toString());	
			log.info("{} [ {} ] Entered controller : /denyCodeGenerationOfApprovedOutageRequest, Input :{}",httpS.getRemoteAddr(),username,denyCodeGenerationOfApprovedOutageRequestDto);

			int  rowsAffected = 0;
			
			if(denyCodeGenerationOfApprovedOutageRequestDto.getReRequestEligible()==0) {
				// permanently denied rerequest = 0
				rowsAffected  = approvedOutageService.denyCodeGenerationOfApprovedOutageRequest(denyCodeGenerationOfApprovedOutageRequestDto); 
				
			}else if(denyCodeGenerationOfApprovedOutageRequestDto.getReRequestEligible()==1){
				rowsAffected  = approvedOutageService.makingEligibleForRequest(denyCodeGenerationOfApprovedOutageRequestDto.getShutdownRequestId());
			}else {
				rowsAffected = -1;
				System.out.println("The 'reRequestEligible' column recieved value other than 0 or 1 that is : "+denyCodeGenerationOfApprovedOutageRequestDto.getReRequestEligible());
				log.info("{} [ {} ] The 'reRequestEligible' column recieved value other than 0 or 1 that is : {} ",httpS.getRemoteAddr(),username,denyCodeGenerationOfApprovedOutageRequestDto.getReRequestEligible());

			}
			
			
			System.out.println("Exited controller : denyCodeGenerationOfApprovedOutageRequestHandler()");
			log.info("{} [ {} ] Exited controller : /denyCodeGenerationOfApprovedOutageRequest ",httpS.getRemoteAddr(),username);

											
			if(rowsAffected>0)
				return new ResponseEntity<>(rowsAffected,HttpStatus.CREATED);
			else
				return new ResponseEntity<>(rowsAffected,HttpStatus.NOT_MODIFIED);
																	
		}
		
		
		
		// Review and update outage execution time 			ss
		//  4.2 /reviewAndUpdateOutageExecutionTime
		@PutMapping(value = "/reviewAndUpdateOutageExecutionTime")
		public ResponseEntity<?> reviewAndUpdateOutageExecutionTimeHandler(@RequestBody ReviewAndUpdateOutageExecutionTimeDto reviewAndUpdateOutageExecutionTimeDto, HttpServletRequest httpS, @RequestHeader("Authorization") String token  ) {
																		
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************	
			
			ErrorResponse errorResponse=null;
			
			System.out.println("Entered controller : reviewAndUpdateOutageExecutionTimeHandler()=======: "+reviewAndUpdateOutageExecutionTimeDto.toString());							
			log.info("{} [ {} ] Entered controller : /reviewAndUpdateOutageExecutionTime, Input :{}",httpS.getRemoteAddr(),username,reviewAndUpdateOutageExecutionTimeDto);
			int  rowsAffected  = approvedOutageService.reviewAndUpdateOutageExecutionTime(reviewAndUpdateOutageExecutionTimeDto,username); 
			System.out.println("Exited controller : reviewAndUpdateOutageExecutionTimeHandler()");
			log.info("{} [ {} ] Exited controller : /reviewAndUpdateOutageExecutionTime ",httpS.getRemoteAddr(),username);

													
			if(rowsAffected>0)
				return new ResponseEntity<>(rowsAffected,HttpStatus.CREATED);
			else if(rowsAffected==-1)
			{
				errorResponse=new ErrorResponse("Execution time should not be future and after issue time.", rowsAffected);
				return new ResponseEntity<>(errorResponse,HttpStatus.NOT_MODIFIED);
			}
			else
				return new ResponseEntity<>(rowsAffected,HttpStatus.INTERNAL_SERVER_ERROR);
																			
		}
		
	
	
		// Show eligible requests for update revival timing 			ss
		// /showEligibleRequestsForUpdateRevivalTiming    
		@GetMapping(value = "/showEligibleRequestsForUpdateRevivalTiming")
		public ResponseEntity<?> showEligibleRequestsForUpdateRevivalTimingHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
																				
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************	
			
			
			System.out.println("Entered controller : showEligibleRequestsForUpdateRevivalTimingHandler()");							
			log.info("{} [ {} ] Entered controller : /showEligibleRequestsForUpdateRevivalTiming ",httpS.getRemoteAddr(),username);
			List<ApprovedOutageRequests> l  = approvedOutageService.showEligibleRequestsForUpdateRevivalTiming(); 
			System.out.println("Exited controller : showEligibleRequestsForUpdateRevivalTimingHandler()");
			log.info("{} [ {} ] Exited controller : /showEligibleRequestsForUpdateRevivalTiming ",httpS.getRemoteAddr(),username);

															
			if(l.size()>0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																					
		}
	
		
		
		
		
		
		// For list of submitted consent details 			ss
		// /forListofSubmittedConsentDetails    
		@GetMapping(value = "/forListofSubmittedConsentDetails")
		public ResponseEntity<?> forListofSubmittedConsentDetailsHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
																						
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			
			System.out.println("Entered controller : /forListofSubmittedConsentDetails");							
			log.info("{} [ {} ] Entered controller : /forListofSubmittedConsentDetails ",httpS.getRemoteAddr(),username);
			List<ForListOfSubmittedConsentDetailsDto> l  = approvedOutageService.forListofSubmittedConsentDetails(); 
			System.out.println("Exited controller : /forListofSubmittedConsentDetails");
			log.info("{} [ {} ] Exited controller : /forListofSubmittedConsentDetails ",httpS.getRemoteAddr(),username);

																	
			if(l.size()>0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																							
		}
		
		
		
		
		
		
		
		
		
		
	
	
		
		// Review and update revival execution time 			ss
		// /reviewAndUpdateRevivalExecutionTime
		@PutMapping(value = "/reviewAndUpdateRevivalExecutionTime")
		public ResponseEntity<?> reviewAndUpdateRevivalExecutionTimeHandler(@RequestBody ReviewAndUpdateRevivalExecutionTimeDto reviewAndUpdateRevivalExecutionTimeDto, HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
				
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			ErrorResponse errorResponse=null;
																	
			System.out.println("Entered controller : reviewAndUpdateRevivalExecutionTimeHandler()");							
			log.info("{} [ {} ] Entered controller : /reviewAndUpdateRevivalExecutionTime : input : {} ",httpS.getRemoteAddr(),username,reviewAndUpdateRevivalExecutionTimeDto.toString());
			int  rowsAffected  = approvedOutageService.reviewAndUpdateRevivalExecutionTime(reviewAndUpdateRevivalExecutionTimeDto,username); 
			System.out.println("Exited controller : reviewAndUpdateRevivalExecutionTimeHandler()");
			log.info("{} [ {} ] Exited controller : /reviewAndUpdateRevivalExecutionTime ",httpS.getRemoteAddr(),username);

													
			if(rowsAffected>0)
				return new ResponseEntity<>(rowsAffected,HttpStatus.CREATED);
			else if(rowsAffected==-1)
			{
				errorResponse=new ErrorResponse("Execution time should not be future and after issue time.", rowsAffected);
				return new ResponseEntity<>(errorResponse,HttpStatus.NOT_IMPLEMENTED);
			}
			else
				return new ResponseEntity<>(rowsAffected,HttpStatus.INTERNAL_SERVER_ERROR);
																							
		}
		
		
		
		
		// NOT IN USE, AS NEW APPROACH USED... in ORACLE CONTROLLER
		// Api with same name is present in Oracle Controller , refer to that
		// Push outage date and Time to Reporting Software Database 			ss
		// /pushOutageDateAndTimeToReportingSoftwareDatabase
//		@PutMapping(value = "/pushOutageDateAndTimeToReportingSoftwareDatabase")
//		public ResponseEntity<?> pushOutageDateAndTimeToReportingSoftwareDatabaseHandler(@RequestParam int shutdownRequestId) {
//																								
//																			
//			System.out.println("Inside controller S : pushOutageDateAndTimeToReportingSoftwareDatabaseHandler()");							
//			int  rowsAffected  = approvedOutageService.pushOutageDateAndTimeToReportingSoftwareDatabase(shutdownRequestId); 
//			System.out.println("Inside controller E : pushOutageDateAndTimeToReportingSoftwareDatabaseHandler()");
//															
//			if(rowsAffected>0)
//				return new ResponseEntity<>(rowsAffected,HttpStatus.CREATED);
//			else
//				return new ResponseEntity<>(rowsAffected,HttpStatus.NOT_MODIFIED);
//																									
//		}
		
		
		
		// NOT IN USE AS NEW ONE CREATED in ORACLE CONTROLLER
		// Push revival date and Time to Reporting Software Database 			ss
		// /pushRevivalDateAndTimeToReportingSoftwareDatabase
//		@PutMapping(value = "/pushRevivalDateAndTimeToReportingSoftwareDatabase")
//		public ResponseEntity<?> pushRevivalDateAndTimeToReportingSoftwareDatabaseHandler(@RequestParam int shutdownRequestId) {
//																										
//																					
//			System.out.println("Inside controller S : pushRevivalDateAndTimeToReportingSoftwareDatabaseHandler()");							
//			int  rowsAffected  = approvedOutageService.pushRevivalDateAndTimeToReportingSoftwareDatabase(shutdownRequestId); 
//			System.out.println("Inside controller E : pushRevivalDateAndTimeToReportingSoftwareDatabaseHandler()");
//																	
//			if(rowsAffected>0)
//				return new ResponseEntity<>(rowsAffected,HttpStatus.CREATED);
//			else
//				return new ResponseEntity<>(rowsAffected,HttpStatus.NOT_MODIFIED);
//																											
//		}
		
		
		
		
		// testing 
//		@Autowired
//		testingRepo test;
//		
//		
//		@GetMapping(value = "/test")
//		public ResponseEntity<?> pHandler() {
//																										
//			
//			System.out.println("Inside controller S : pHandler()");							
//			List<ConsentMapping> testData  = test.findAll(); 
//			System.out.println("Inside controller E : pHandler()");
//																	
//			if(testData.size()>0)
//				return new ResponseEntity<>(testData,HttpStatus.CREATED);
//			else
//				return new ResponseEntity<>(testData,HttpStatus.NOT_MODIFIED);
//																											
//		}
		
		
		
		
		// Deny code generation of approved revival request 			ss
		// /denyCodeGenerationOfApprovedRevivalRequest
		@PutMapping(value = "/denyCodeGenerationOfApprovedRevivalRequest")
		public ResponseEntity<Integer> denyCodeGenerationOfApprovedRevivalRequestHandler(@RequestBody DenyCodeGenerationOfApprovedRevivalRequestDto denyCodeGenerationOfApprovedRevivalRequestDto, HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
																												
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			
			System.out.println("Entered controller : denyCodeGenerationOfApprovedRevivalRequestHandler()");							
			log.info("{} [ {} ] Entered controller : /denyCodeGenerationOfApprovedRevivalRequest : input : {} ",httpS.getRemoteAddr(),username,denyCodeGenerationOfApprovedRevivalRequestDto);

			int  rowsAffected  = approvedOutageService.denyCodeGenerationOfApprovedRevivalRequest(denyCodeGenerationOfApprovedRevivalRequestDto,username); 
			System.out.println("Exited controller : denyCodeGenerationOfApprovedRevivalRequestHandler()");
			log.info("{} [ {} ] Exited controller : /denyCodeGenerationOfApprovedRevivalRequest ",httpS.getRemoteAddr(),username);

																			
			if(rowsAffected>0)
				return new ResponseEntity<>(rowsAffected,HttpStatus.CREATED);
			else
				return new ResponseEntity<>(rowsAffected,HttpStatus.NOT_MODIFIED);
																													
		}
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		// /associatedOwnersList
					@Autowired
					private AcTransmissionLineCircuitRepo acTransmissionLineCircuitRepo;
					@Autowired
					private BayRepo bayRepo;
					
					@Autowired
					private BusReactorRepo busReactorRepo;
					
					
					@Autowired
					private BusRepo busRepo;
					
					
					@Autowired
					private FscRepo fscRepo;
					
					@Autowired
					private GeneratingUnitRepo generatingUnitRepo;
					
					@Autowired
					private HvdcLineCircuitRepo hvdcLineCircuitRepo;
					
					@Autowired
					private HvdcPoleRepo hvdcPoleRepo;
					
					@Autowired
					private LineReactorRepo lineReactorRepo;
					
					@Autowired
					private TcscRepo tcscRepo;
					
					
					@Autowired
					private TransformerRepo transformerRepo;
					
					@Autowired
					private ApprovedOutageRepo approvedOutageRepo;
					
					
					@GetMapping(value = "/associatedOwnersList")
//					ResponseEntity<?> associatedOwnersListHandler(@RequestBody AssociatedOwnersListRequestDto associatedOwnersListRequestDto ) {
						ResponseEntity<?> associatedOwnersListHandler(@RequestParam int requestId, HttpServletRequest httpS, @RequestHeader("Authorization") String token ) {
							
						// Extracting ip and username
						System.out.println("===ip : "+httpS.getRemoteAddr());
						if (token.startsWith("Bearer ")) {
				            token = token.substring(7);
				        }
						String username = jwtUtil.getUsernameFromToken(token);
						System.out.println("UserName = "+username);
						// **************************
						
																																	
						System.out.println("Entered controller : associatedOwnersListHandler() ");
						log.info("{} [ {} ] Entered controller : /associatedOwnersList : input : {} ",httpS.getRemoteAddr(),username,requestId);

																																		
//						List<AcTransmissionLineCircuit> l  = acTransmissionLineCircuitRepo.historyOfSentMailsRepo1(); 
//						List<Object[]> l  = acTransmissionLineCircuitRepo.historyOfSentMailsRepo1(); 
						
						ApprovedOutageRequests approvedOutageRequests = approvedOutageRepo.associatedOwnersR(requestId);
						
						
						String elementType = approvedOutageRequests.getElementtype();
						String elementName = approvedOutageRequests.getElement_name();
						
						System.out.println("element type = "+elementType);
						log.info("{} [ {} ] element type = {} ",httpS.getRemoteAddr(),username,elementType);

						System.out.println("element name = "+elementName);
						log.info("{} [ {} ] element name = {} ",httpS.getRemoteAddr(),username,elementName);

						
						
						List<AssociatedOwnersListDto> l = new ArrayList<>();
						//String elementType = associatedOwnersListRequestDto.getElementType();
						
						
						
						
						
//						String elementType = associatedOwnersListRequestDto.getElementType();
						
						
						switch (elementType) {
						case "AC_TRANSMISSION_LINE_CIRCUIT":{
							
//							l  = acTransmissionLineCircuitRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
							l  = acTransmissionLineCircuitRepo.associatedOwnersR(elementName);
							
							break;
						}
						case "Bay":{
							
//							l  = bayRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
							l  = bayRepo.associatedOwnersR(elementName);
							
							break;
						}
						case "ASSOCIATE_SUBSTATION":{
							
//							l  = busRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
							l  = busRepo.associatedOwnersR(elementName);
							
							break;
						}
						case "BUS REACTOR":{
							
//							l  = busReactorRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
							l  = busReactorRepo.associatedOwnersR(elementName);
							
							break;
						}
						case "FSC":{
							
//							l  = fscRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
							l  = fscRepo.associatedOwnersR(elementName);

							
							break;
						}
						case "GENERATING_STATION":{
							
//							l  = generatingUnitRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
							l  = generatingUnitRepo.associatedOwnersR(elementName);

							
							break;
						}
						case "HVDC_LINE":{
							
//							l  = hvdcLineCircuitRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
							l  = hvdcLineCircuitRepo.associatedOwnersR(elementName);

							
							break;
						}
						case "HVDC POLE":{
							
//							l  = hvdcPoleRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
							l  = hvdcPoleRepo.associatedOwnersR(elementName);

							
							break;
						}
						case "LINE_REACTOR":{
							
//							l  = lineReactorRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
							l  = lineReactorRepo.associatedOwnersR(elementName);

							
							break;
						}
						case "TRANSFORMER":{
							
//							l  = transformerRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
							l  = transformerRepo.associatedOwnersR(elementName);

							
							break;
						}
						case "STATCOM":{
							
//							l  = tcscRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
//							l  = tcscRepo.associatedOwnersR(elementName);

							
							break;
						}
						case "TCSC":{
							
//							l  = tcscRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
//							l  = tcscRepo.associatedOwnersR(elementName);

							
							break;
						}
						case "MSR":{
							
//							l  = tcscRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
//							l  = tcscRepo.associatedOwnersR(elementName);

							
							break;
						}
						case "MSC":{
							
//							l  = tcscRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
//							l  = tcscRepo.associatedOwnersR(elementName);

							
							break;
						}
						
						
						
						default:
							
							System.out.println("Invalid Element Type Entered... in associatedOwnersListHandler()"+elementType);
							log.info("{} [ {} ] Invalid Element Type Entered... in associatedOwnersListHandler(), elementType = {} ",httpS.getRemoteAddr(),username,elementType);

							break;
						}
						
						
						
						
						
						
						
//						List<AssociatedOwnersListDto> l  = test.associatedOwnersR("765KV/400KV JABALPUR-ICT-1"); 
																														
						System.out.println("Exited controller : associatedOwnersListHandler() ");
						log.info("{} [ {} ] Exited controller : /associatedOwnersList ",httpS.getRemoteAddr(),username);

						if(l.size()>0)
							return new ResponseEntity<>(l,HttpStatus.OK);
						else
							return new ResponseEntity<>(l,HttpStatus.NO_CONTENT);//AVK
																																		
					}
		
		//AVK
		//Cancel approved outage code
		@PutMapping(value="/cancellationOfOutageCode")
		public ResponseEntity<Integer> cancellationOfOutageCodeHandler
		(
				@RequestParam Integer shutdown_request_id,
				@RequestParam int re_request_flag
		)
		{
			int rowsAffected=0;
			
			System.out.println("Controller entry ... /cancellationOfOutageCode");							
			rowsAffected=approvedOutageService.cancellationOfOutageCode(shutdown_request_id, re_request_flag);
			System.out.println("Controller exit ... /cancellationOfOutageCode");
																									
			if(rowsAffected>0)
				return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
			else
				return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
		}
		
		//AVK
		//Cancel approved revival code
		@PutMapping(value="/cancellationOfRevivalCode")
		public ResponseEntity<Integer> cancellationOfRevivalCodeHandler
		(
				@RequestParam Integer shutdown_request_id
		)
		{
			int rowsAffected=0;
			
			System.out.println("Controller entry ... /cancellationOfRevivalCode");
			rowsAffected=approvedOutageService.cancellationOfRevivalCode(shutdown_request_id); 
			System.out.println("Controller exit ... /cancellationOfRevivalCode");
			
			if(rowsAffected>0)
				return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
			else
				return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
		}
		
		
		
		
		
		
		
		
		// cancellation of outage code  			ss
		// /cancellationOfOutageCode
		/*@PutMapping(value = "/cancellationOfOutageCode")
		public ResponseEntity<?> cancellationOfOutageCodeHandler(@RequestParam int shutdownRequestId, HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
				
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
																										
			System.out.println("Entered controller : cancellationOfOutageCodeHandler()");							
			log.info("{} [ {} ] Entered controller : /cancellationOfOutageCode, input : {} ",httpS.getRemoteAddr(),username, shutdownRequestId);

			int  rowsAffected  = approvedOutageService.cancellationOfOutageCode(shutdownRequestId); 
			System.out.println("Exited controller : cancellationOfOutageCodeHandler()");
			log.info("{} [ {} ] Exited controller : /cancellationOfOutageCode ",httpS.getRemoteAddr(),username);

																						
			if(rowsAffected>0)
				return new ResponseEntity<>(rowsAffected,HttpStatus.CREATED);
			else
				return new ResponseEntity<>(rowsAffected,HttpStatus.NOT_MODIFIED);
																																
		}		
		
		

		
		// cancellation of revival code  			ss
		// /cancellationOfRevivalCode
		@PutMapping(value = "/cancellationOfRevivalCode")
		public ResponseEntity<?> cancellationOfRevivalCodeHandler(@RequestParam int shutdownRequestId,  HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
				
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
																										
			System.out.println("Entered controller : cancellationOfRevivalCodeHandler()");							
			log.info("{} [ {} ] Entered controller : /cancellationOfRevivalCode, input : {} ",httpS.getRemoteAddr(),username, shutdownRequestId);

			int  rowsAffected  = approvedOutageService.cancellationOfRevivalCode(shutdownRequestId); 
			System.out.println("Exited controller : cancellationOfRevivalCodeHandler()");
			log.info("{} [ {} ] Exited controller : /cancellationOfRevivalCode ",httpS.getRemoteAddr(),username);

																						
			if(rowsAffected>0)
				return new ResponseEntity<>(rowsAffected,HttpStatus.CREATED);
			else
				return new ResponseEntity<>(rowsAffected,HttpStatus.NOT_MODIFIED);
																																
		}*/
		
		
		
		
		
		
		
		// Statistics for Approved Outage Table
		@GetMapping(value = "/statsForApprovedOutageTable")
		public ResponseEntity<?> statsForApprovedOutageTableHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			
			System.out.println("Entered Controller..   statsForApprovedOutageTableHandler()");
			log.info("{} [ {} ] Entered controller : /statsForApprovedOutageTable",httpS.getRemoteAddr(),username);
			StatsForApprovedOutageTableDto l  = approvedOutageService.statsForApprovedOutageTable();
			System.out.println("Exited Controller..   statsForApprovedOutageTableHandler()");
			log.info("{} [ {} ] Exited controller : /statsForApprovedOutageTable",httpS.getRemoteAddr(),username);

			if(l != null)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
		}
		
		
	
		// Statistics for Approved Revival Table
		@GetMapping(value = "/statsForApprovedRevivalTable")
		public ResponseEntity<?> statsForApprovedRevivalTableHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			System.out.println("Entered Controller..   statsForApprovedRevivalTableHandler()");		
			log.info("{} [ {} ] Entered controller : /statsForApprovedOutageTable",httpS.getRemoteAddr(),username);
			GetCountPendingTotalRevivalDTO l  = approvedOutageService.getCountPendingTotalRevival();
			log.info("{} [ {} ] Exited controller : /statsForApprovedOutageTable",httpS.getRemoteAddr(),username);
			System.out.println("Exited Controller..   statsForApprovedRevivalTableHandler()");
			if(l != null)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
		}
		
		
		
		
		
		
		// List of Requested for outage code cancellation
		@GetMapping(value = "/listOfRequestedForOutageCodeCancellation")
		public ResponseEntity<?> listOfRequestedForOutageCodeCancellationHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			System.out.println("Entered Controller..   listOfRequestedForOutageCodeCancellationHandler()");		
			log.info("{} [ {} ] Entered controller : /listOfRequestedForOutageCodeCancellation",httpS.getRemoteAddr(),username);
			List<ListOfRequestedForOutageCodeCancellationDto> l  = approvedOutageService.listOfRequestedForOutageCodeCancellation();
			System.out.println("Exited Controller..   listOfRequestedForOutageCodeCancellationHandler()");
			log.info("{} [ {} ] Exited controller : /listOfRequestedForOutageCodeCancellation",httpS.getRemoteAddr(),username);

			if(l.size() > 0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
		}
		
		
		
		
		
		// List of Requested for revival code cancellation
		@GetMapping(value = "/listOfRequestedForRevivalCodeCancellation")
		public ResponseEntity<?> listOfRequestedForRevivalCodeCancellationHandler( HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			System.out.println("Entered Controller..   listOfRequestedForRevivalCodeCancellationHandler()");		
			log.info("{} [ {} ] Entered controller : /listOfRequestedForRevivalCodeCancellation",httpS.getRemoteAddr(),username);
			List<ListOfRequestedForRevivalCodeCancellationDto> l  = approvedOutageService.listOfRequestedForRevivalCodeCancellation();
			System.out.println("Exited Controller..   listOfRequestedForRevivalCodeCancellationHandler()");
			log.info("{} [ {} ] Exited controller : /listOfRequestedForRevivalCodeCancellation",httpS.getRemoteAddr(),username);

			if(l.size() > 0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
		}
		
		
		
		
		
		
		// History of cancelled outage request
		@GetMapping(value = "/historyOfCancelledOutageRequest")
		public ResponseEntity<?> historyOfCancelledOutageRequestHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			System.out.println("Entered Controller..   historyOfCancelledOutageRequestHandler()");		
			log.info("{} [ {} ] Entered controller : /historyOfCancelledOutageRequest",httpS.getRemoteAddr(),username);
			List<HistoryOfCancelledOutageRequestDto> l  = approvedOutageService.historyOfCancelledOutageRequest();
			System.out.println("Exited Controller..   historyOfCancelledOutageRequestHandler()");
			log.info("{} [ {} ] Exited controller : /historyOfCancelledOutageRequest",httpS.getRemoteAddr(),username);

			if(l.size() > 0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
		}
		
		
		
		
		// History of cancelled Revival request
		@GetMapping(value = "/historyOfCancelledRevivalRequest")
		public ResponseEntity<?> historyOfCancelledRevivalRequestHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			System.out.println("Entered Controller..   historyOfCancelledRevivalRequestHandler()");		
			log.info("{} [ {} ] Entered controller : /historyOfCancelledRevivalRequest",httpS.getRemoteAddr(),username);
			List<HistoryOfCancelledRevivalRequestDto> l  = approvedOutageService.historyOfCancelledRevivalRequest();
			System.out.println("Exited Controller..   historyOfCancelledRevivalRequestHandler()");
			log.info("{} [ {} ] Exited controller : /historyOfCancelledRevivalRequest",httpS.getRemoteAddr(),username);

			if(l.size() > 0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
		}
		
		
		
		
		
		
		// View received requests and all functionalities
		@GetMapping(value = "/viewReceivedRequestsAndAllFunctionalities")
		public ResponseEntity<?> viewReceivedRequestsAndAllFunctionalitiesHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			System.out.println("Entered Controller..   /viewReceivedRequestsAndAllFunctionalities");		
			log.info("{} [ {} ] Entered controller : /viewReceivedRequestsAndAllFunctionalities",httpS.getRemoteAddr(),username);
			List<ViewReceivedRequestsAndAllFunctionalitiesDto> l  = approvedOutageService.viewReceivedRequestsAndAllFunctionalities();
			System.out.println("Exited Controller..   /viewReceivedRequestsAndAllFunctionalities");
			log.info("{} [ {} ] Exited controller : /viewReceivedRequestsAndAllFunctionalities",httpS.getRemoteAddr(),username);

			if(l.size() > 0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
		}
		
		
		
		
		
		
		
		
		
		
		
		// View requested outage and revival consents
		@GetMapping(value = "/viewRequestedOutageAndRevivalConsents")
		public ResponseEntity<?> viewRequestedOutageAndRevivalConsentsHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);

			// **************************
			
			System.out.println("Entered Controller..   /viewRequestedOutageAndRevivalConsents");		
			log.info("{} [ {} ] Entered controller : /viewRequestedOutageAndRevivalConsents",httpS.getRemoteAddr(),username);
			List<ViewRequestedOutageAndRevivalConsentsDto> l  = approvedOutageService.viewRequestedOutageAndRevivalConsents();
			System.out.println("Exited Controller..   /viewRequestedOutageAndRevivalConsents");
			log.info("{} [ {} ] Exited controller : /viewRequestedOutageAndRevivalConsents",httpS.getRemoteAddr(),username);

			if(l.size() > 0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
		}
		
		
		
		
		
		
		
		
		
		
		// initializer Api     ss
		@GetMapping(value = "/initializerApi")
		public ResponseEntity<?> initializerApiHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
								
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			
			System.out.println("token  = "+token);
			jwtToken = token;
			System.out.println("jwtToken  = "+jwtToken);
			// **************************
			
			System.out.println("Inside controller S : /initializerApi ");	
			log.info("{} [ {} ] Inside controller S : /initializerApi ",httpS.getRemoteAddr(),username);
			 
			System.out.println("Inside controller E : /initializerApi ");
			log.info("{} [ {} ] Inside controller E : /initializerApi ",httpS.getRemoteAddr(),username);
			
			
			return new ResponseEntity<>("Initializer api called successfully",HttpStatus.OK);
			
									
		}
		
		
		
		
		
		
		
		
		
		// Consolidated_revival_requests_view
		@GetMapping(value = "/consolidatedRevivalRequestsView")
		public ResponseEntity<?> consolidatedRevivalRequestsViewHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
					
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
			    token = token.substring(7);
			}
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);

			// **************************
					
			System.out.println("Entered Controller..   /consolidatedRevivalRequestsView");		
			log.info("{} [ {} ] Entered controller : /consolidatedRevivalRequestsView",httpS.getRemoteAddr(),username);
			List<ConsolidatedRevivalRequestsViewDto> l  = approvedOutageService.consolidatedRevivalRequestsView();
			System.out.println("Exited Controller..   /consolidatedRevivalRequestsView");
			log.info("{} [ {} ] Exited controller : /consolidatedRevivalRequestsView",httpS.getRemoteAddr(),username);

			
			
			if(l.size() > 0)
				return new ResponseEntity<>(l,HttpStatus.OK);
			else
				return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
		}
				
		
		
		
		
		
		// Issued Outage Codes To Push Data to Oracle
		// /issuedOutageCodesForPushToOracle
		@GetMapping(value = "/issuedOutageCodesForPushToOracle")
		public ResponseEntity<?> issuedOutageCodesHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			System.out.println("Entering Controller : /issuedOutageCodesForPushToOracle ");
			List<IssuedOutageCodesForPushToOracleOutputDto> res = approvedOutageService.issuedOutageCodesForPushToOracle(username); 
			System.out.println("Exiting Controller : /issuedOutageCodesForPushToOracle ");
			if(res.size()>0)
				return new ResponseEntity<>(res,HttpStatus.OK);
			else
				return new ResponseEntity<>(res,HttpStatus.NOT_FOUND);
			
		}
		
		
		
		
		
		
		
		// /multipleOutageExecutionOpr  Outage
		@PutMapping(value = "/multipleOutageExecutionOpr")
		public ResponseEntity<Boolean> multipleExecutionHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestBody MultipleExecutionDto multipleExecutionDto ) {
		
			
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
	        token = token.substring(7);
	    }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************	
			
		System.out.println("Inside controller S  .. multipleOutageExecutionOpr ");
		System.out.println("Data From FE   "+multipleExecutionDto.toString());

		boolean res = approvedOutageService.multipleOutageExecutionOpr(multipleExecutionDto,username); 
		System.out.println("Inside controller E  .. multipleOutageExecutionOpr ");
		
		
		if(res==true)
			return new ResponseEntity<>(res,HttpStatus.OK);
		else
			return new ResponseEntity<>(res,HttpStatus.NOT_MODIFIED);
		
		}
		
		
		
		
		
		
		
		
		
		// Operator
		// /multipleExecutionRevivalOpr    Revival
		@PutMapping(value = "/multipleExecutionRevivalOpr")
		public ResponseEntity<Boolean> multipleExecutionRevivalOprHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestBody MultipleExecutionRevivalDto multipleExecutionRevivalDto ) {
		
			
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
	        token = token.substring(7);
	    }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************	
			
		System.out.println("Inside controller S  .. /multipleExecutionRevivalOpr ");
		System.out.println("Data From FE   "+multipleExecutionRevivalDto.toString().toString());

		boolean res = approvedOutageService.multipleExecutionRevivalOpr(multipleExecutionRevivalDto,username); 
		System.out.println("Inside controller E  .. /multipleExecutionRevivalOpr ");
		
		
		if(res==true)
			return new ResponseEntity<>(res,HttpStatus.OK);
		else
			return new ResponseEntity<>(res,HttpStatus.NOT_MODIFIED);
		
		}
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		// 15.1 - View Issued Codes
		// /viewIssuedCodes
		@GetMapping(value = "/viewIssuedCodes")
		public ResponseEntity<?> viewIssuedCodesHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			System.out.println("Entering Controller : /viewIssuedCodes ");
			List<IssuedOutageCodesResponseDto> res = approvedOutageService.viewIssuedCodes(username); 
			System.out.println("Exiting Controller : /viewIssuedCodes ");
			if(res.size()>0)
				return new ResponseEntity<>(res,HttpStatus.OK);
			else
				return new ResponseEntity<>(res,HttpStatus.NOT_FOUND);
			
		}
		
		
		
		
		
		
		
		
		// 1.3 - view Issued of violation message
		// /viewIssuedViolationCode
		@GetMapping(value = "/viewIssuedViolationCode")
		public ResponseEntity<?> viewIssuedViolationCodeHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			System.out.println("Entering Controller : /viewIssuedViolationCode ");
			List<ViewIssuedViolationCodeDto> res = approvedOutageService.viewIssuedViolationCode(); 
			System.out.println("Exiting Controller : /viewIssuedViolationCode ");
			if(res.size()>0)
				return new ResponseEntity<>(res,HttpStatus.OK);
			else
				return new ResponseEntity<>(res,HttpStatus.NOT_FOUND);
			
		}
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		//********************************************************************************************
		@GetMapping(value = "/getElementsWithTheirOwners")
		ResponseEntity<?> getElementsWithTheirOwnersHandler( HttpServletRequest httpS,
				@RequestHeader("Authorization") String token,
				@RequestParam String elementType) {
				
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
																														
			System.out.println("Entered controller : getElementsWithTheirOwners() ");
			log.info("{} [ {} ] Entered controller : /getElementsWithTheirOwners : input : {} ",httpS.getRemoteAddr(),username,elementType);
			
			List<AcTransmissionLineCircuitDto> acTransmissionLine = new LinkedList<>();
			List<BayDto> bay = new LinkedList<>();
//			List<AcTransmissionLineCircuitDto> acTransmissionLine = new LinkedList<>();
//			List<AcTransmissionLineCircuitDto> acTransmissionLine = new LinkedList<>();
//			List<AcTransmissionLineCircuitDto> acTransmissionLine = new LinkedList<>();
//			List<AcTransmissionLineCircuitDto> acTransmissionLine = new LinkedList<>();
//			List<AcTransmissionLineCircuitDto> acTransmissionLine = new LinkedList<>();
//			List<AcTransmissionLineCircuitDto> acTransmissionLine = new LinkedList<>();
//			List<AcTransmissionLineCircuitDto> acTransmissionLine = new LinkedList<>();
//			List<AcTransmissionLineCircuitDto> acTransmissionLine = new LinkedList<>();
//			List<AcTransmissionLineCircuitDto> acTransmissionLine = new LinkedList<>();

			
			
			switch (elementType) {
			case "AC_TRANSMISSION_LINE_CIRCUIT":{
				
//				l  = acTransmissionLineCircuitRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());
				acTransmissionLine  = oracleRepo.acTransmissionLineCircuit();
				
				break;
			}
			case "Bay":{
				
				bay  = oracleRepo.bayRepo();
				
				break;
			}
			case "ASSOCIATE_SUBSTATION":{
				
//				l  = busRepo.associatedOwnersR(elementName);
				
				break;
			}
			case "BUS REACTOR":{
				
//				l  = busReactorRepo.associatedOwnersR(elementName);
				
				break;
			}
			case "FSC":{
				
//				l  = fscRepo.associatedOwnersR(elementName);

				
				break;
			}
			case "GENERATING_STATION":{
				
//				l  = generatingUnitRepo.associatedOwnersR(elementName);

				
				break;
			}
			case "HVDC_LINE":{
				
//				l  = hvdcLineCircuitRepo.associatedOwnersR(elementName);

				
				break;
			}
			case "HVDC POLE":{
				
//				l  = hvdcPoleRepo.associatedOwnersR(elementName);

				
				break;
			}
			case "LINE_REACTOR":{
				
//				l  = lineReactorRepo.associatedOwnersR(elementName);

				
				break;
			}
			case "TRANSFORMER":{
				
//				l  = transformerRepo.associatedOwnersR(elementName);

				
				break;
			}
			case "STATCOM":{
				
//				l  = tcscRepo.associatedOwnersR(associatedOwnersListRequestDto.getElementName());

				
				break;
			}
			case "TCSC":{
				
//				l  = tcscRepo.associatedOwnersR(elementName);

				
				break;
			}
			case "MSR":{
				
//				l  = tcscRepo.associatedOwnersR(elementName);

				
				break;
			}
			case "MSC":{
				
//				l  = tcscRepo.associatedOwnersR(elementName);

				
				break;
			}
			
			
			
			default:
				
				System.out.println("Invalid Element Type Entered... in associatedOwnersListHandler()"+elementType);
				log.info("{} [ {} ] Invalid Element Type Entered... in associatedOwnersListHandler(), elementType = {} ",httpS.getRemoteAddr(),username,elementType);

				break;
			}
			
			
			
			
			
			
			
//			List<AssociatedOwnersListDto> l  = test.associatedOwnersR("765KV/400KV JABALPUR-ICT-1"); 
																											
			System.out.println("Exited controller : associatedOwnersListHandler() ");
			log.info("{} [ {} ] Exited controller : /associatedOwnersList ",httpS.getRemoteAddr(),username);

			if(acTransmissionLine.size()>0)
				return new ResponseEntity<>(acTransmissionLine,HttpStatus.OK);
			else
				return new ResponseEntity<>("No data found",HttpStatus.NOT_FOUND);
																															
		}

		//********************************************************************************************
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		//17.1 get all approved outages (all dates full postgres)
		// /getAllApprovedOutages
		@GetMapping(value = "/getAllApprovedOutages")
		public ResponseEntity<?> getAllApprovedOutagesHandler( HttpServletRequest httpS,
				@RequestHeader("Authorization") String token) {
			
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			
			

			System.out.println("Inside controller S");
			List<ViewBetweenDatesDto> res = new ArrayList<>();
			try {
				
				res = approvedOutageService.getAllApprovedOutages(); 

				
			}catch(NoSuchElementException n) {
				return new ResponseEntity<>("No Data available ... Code : 204",HttpStatus.NO_CONTENT);
			}
			catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
				return new ResponseEntity<>("Something went wrong... Code : 500",HttpStatus.INTERNAL_SERVER_ERROR);

			}
			System.out.println("Inside controller E");
			return new ResponseEntity<>(res,HttpStatus.OK);
			
		}
		
		
		
			
		
		
		
		
		
		
		//17.2 get all approved outages of two particular dates
		// /viewBetweenDates
		@GetMapping(value = "/viewBetweenDates")
		public ResponseEntity<?> viewBetweenDatesHandler(@RequestParam("firstInputDateStr") String firstInputDateStr , @RequestParam("secondInputDateStr") String secondInputDateStr, HttpServletRequest httpS,
				@RequestHeader("Authorization") String token) {
			
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			
			

			System.out.println("Inside controller S");
			List<ViewBetweenDatesDto> res = new ArrayList<>();
			try {

	            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	            LocalDate firstInputDate = LocalDate.parse(firstInputDateStr, formatter);
	            LocalDate secondInputDate = LocalDate.parse(secondInputDateStr, formatter);

	            System.out.println("Converted dates are: " + firstInputDate + " and " + secondInputDate);
				System.out.println("Date Type : "+firstInputDate.getClass());
				
				
				
				res = approvedOutageService.viewBetweenDates(firstInputDate, secondInputDate); 
//				System.out.println(" Data extracted Element Name: "+res.size());
//				System.out.println(" Data extracted Element Name: "+res.get(0).getElement_name());
				
			}catch(Exception e) {
				e.printStackTrace();
				return new ResponseEntity<>("No Data available ... Code : 204",HttpStatus.NO_CONTENT);
			}
			/*catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
				return new ResponseEntity<>("Something went wrong... Code : 500",HttpStatus.INTERNAL_SERVER_ERROR);

			}AVK*/
			System.out.println("Inside controller E");
			return new ResponseEntity<>(res,HttpStatus.OK);
			
		}
		
		
		
		
		
		
		
		
		
		
		//18.1 get files uploaded while issuing code(Outage/Revival)
		// /getIssuedCodeFile
		@GetMapping(value = "/getIssuedCodeFile")
		public ResponseEntity<?> getIssuedCodeFileHandler( HttpServletRequest httpS,
				@RequestHeader("Authorization") String token,
				@RequestParam int shutdownRequestId,
				@RequestParam int outageType) {
			
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			
			

			System.out.println("Inside controller S : ........ /getIssuedCodeFile");
			byte[] gFile = null;
			HttpHeaders headers=new HttpHeaders();
			
			try {
				
				gFile = approvedOutageService.getIssuedCodeFile(shutdownRequestId, outageType); 
				headers.add("Content-Disposition", "attachment; filename=gFile.pdf");

				
			}catch(NoSuchElementException n) {
				return new ResponseEntity<>("No File available ... Code : 204",HttpStatus.NO_CONTENT);
			}
			catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
				return new ResponseEntity<>("Something went wrong... Code : 500",HttpStatus.INTERNAL_SERVER_ERROR);

			}
			System.out.println("Inside controller E: ........ /getIssuedCodeFile");
			return new ResponseEntity<>(gFile, headers, HttpStatus.OK);
			
		}
		
		
		
		
		
		
		
		
		
		
		
		
		
		//18.2 Extracting outage and revival files for consent
		// /getConsentFile
		@GetMapping(value = "/getConsentFile")
		public ResponseEntity<?> getConsentFileHandler( HttpServletRequest httpS,
														@RequestHeader("Authorization") String token,
														@RequestParam int requestId,
														@RequestParam int chatId) {
													
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			
			

			System.out.println("Inside controller S : ........ /getConsentFile");
			byte[] conFile = null;
			HttpHeaders headers=new HttpHeaders();
			
			try {
				
				conFile = approvedOutageService.getConsentFile(requestId, chatId); 
				headers.add("Content-Disposition", "attachment; filename=ConsentFile.pdf");

				
			}catch(NoSuchElementException n) {
				return new ResponseEntity<>("No File available ... Code : 204",HttpStatus.NO_CONTENT);
			}
			catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
				return new ResponseEntity<>("Something went wrong... Code : 500",HttpStatus.INTERNAL_SERVER_ERROR);

			}
			System.out.println("Inside controller E: ........ /getConsentFile");
			return new ResponseEntity<>(conFile, headers, HttpStatus.OK);
			
		}
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		//19.1 get all issued codes between two particular dates
		// /viewBetweenDatesInIssuedCodes
		@GetMapping(value = "/viewBetweenDatesInIssuedCodes")
		public ResponseEntity<?> viewBetweenDatesInIssuedCodesHandler(@RequestParam("firstInputDateStr") String firstInputDateStr , @RequestParam("secondInputDateStr") String secondInputDateStr, HttpServletRequest httpS,
				@RequestHeader("Authorization") String token) {
			
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			
			

			System.out.println("Inside controller S .... /viewBetweenDatesInIssuedCodes");
			List<IssuedOutageCodesResponseDto> res = new ArrayList<>();
			try {

	            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	            LocalDate firstInputDate = LocalDate.parse(firstInputDateStr, formatter);
	            LocalDate secondInputDate = LocalDate.parse(secondInputDateStr, formatter);

	            System.out.println("Converted dates are: " + firstInputDate + " and " + secondInputDate);
				System.out.println("Date Type : "+firstInputDate.getClass());
				
				
				
				res = approvedOutageService.viewBetweenDatesInIssuedCodes(firstInputDate, secondInputDate); 

				
			}catch(NoSuchElementException n) {
				return new ResponseEntity<>("No Data available ... Code : 204",HttpStatus.NO_CONTENT);
			}
			catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
				return new ResponseEntity<>("Something went wrong... Code : 500",HttpStatus.INTERNAL_SERVER_ERROR);

			}
			System.out.println("Inside controller E .... /viewBetweenDatesInIssuedCodes");
			return new ResponseEntity<>(res,HttpStatus.OK);
			
		}
		
		
		
		
		
		
		
		
		
	
		// view all the cancelled codes
		// /viewAllCancelledCodes
		@GetMapping(value = "/viewAllCancelledCodes")
		public ResponseEntity<?> viewAllCancelledCodesHandler( HttpServletRequest httpS,
				@RequestHeader("Authorization") String token) {
			
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			
			

			System.out.println("Inside controller S .... /viewAllCancelledCodes");
			List<ViewAllCancelledCodesDto> res = new ArrayList<>();
			try {

				
				res = approvedOutageService.viewAllCancelledCodes(); 

				
			}catch(NoSuchElementException n) {
				return new ResponseEntity<>("No Data available ... Code : 204",HttpStatus.NO_CONTENT);
			}
			catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
				return new ResponseEntity<>("Something went wrong... Code : 500",HttpStatus.INTERNAL_SERVER_ERROR);

			}
			System.out.println("Inside controller E .... /viewAllCancelledCodes");
			return new ResponseEntity<>(res,HttpStatus.OK);
			
		}
		
		
		
		
		
		
		
		
		
		
		
		
		// show All ISSUED CODES
		// /showAllIssuedCodes
		@GetMapping(value = "/showAllIssuedCodes")
		public ResponseEntity<?> showAllIssuedCodesHandler( HttpServletRequest httpS,
				@RequestHeader("Authorization") String token) {
			
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			
			

			System.out.println("Inside controller S .... /showAllIssuedCodes");
			List<ShowAllIssuedCodesDto> res = new ArrayList<>();
			try {

				
				res = approvedOutageService.showAllIssuedCodes(); 

				
			}catch(NoSuchElementException n) {
				return new ResponseEntity<>("No Data available ... Code : 204",HttpStatus.NO_CONTENT);
			}
			catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
				return new ResponseEntity<>("Something went wrong... Code : 500",HttpStatus.INTERNAL_SERVER_ERROR);

			}
			System.out.println("Inside controller E .... /showAllIssuedCodes");
			return new ResponseEntity<>(res,HttpStatus.OK);
			
		}
		
		
		
		
		
		
		
		
		
		
		// cancel outage code suomoto
		// /cancelOutageCodeSuomoto
		@PutMapping(value = "/cancelOutageCodeSuomoto")
		public ResponseEntity<?> cancelOutageCodeSuomotoHandler( @RequestParam int shutdownRequestId, HttpServletRequest httpS,
				@RequestHeader("Authorization") String token) {
			
			
			// Extracting ip and username
			System.out.println("===ip : "+httpS.getRemoteAddr());
			if (token.startsWith("Bearer ")) {
	            token = token.substring(7);
	        }
			String username = jwtUtil.getUsernameFromToken(token);
			System.out.println("UserName = "+username);
			// **************************
			
			
			

			System.out.println("Inside controller S .... /cancelOutageCodeSuomoto");
			int rowsAffected = -1;
			
			try {
				
				rowsAffected = approvedOutageService.cancelOutageCodeSuomoto(shutdownRequestId); 
				
			}
			catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
			}
			
			System.out.println("Inside controller E .... /cancelOutageCodeSuomoto");
			
			if(rowsAffected > 0)
				return new ResponseEntity<>("Successfully Cancelled Outage Code, rowsAffected = "+rowsAffected,HttpStatus.OK);
			else
				return new ResponseEntity<>("Something went wrong... ",HttpStatus.INTERNAL_SERVER_ERROR);
			
		}
		
		// controller for approved vs availed histogram (RM)
		@PostMapping("/approvedvsavailedHistogram")
		public ResponseEntity<?> getMonthlyOutageData(@RequestBody MisApprovedVsAvailedDto request) {
		    try {
		        List<ApprovedOutageHistogramDTO> result =
		                approvedOutageService.getHistogramData(request.getMonthNumber(), request.getRequestingAgencies());
		        return ResponseEntity.ok(result);
		    } catch (IllegalArgumentException e) {
		        return ResponseEntity
		                .badRequest()
		                .body("Invalid input: " + e.getMessage());
		    } catch (Exception e) {
		        return ResponseEntity
		                .status(HttpStatus.INTERNAL_SERVER_ERROR)
		                .body("Error fetching outage data: " + e.getMessage());
		    }
		}


		 
		 //controller for monthly code distribution(RM)
		 @GetMapping("/monthlyCodeDistribution")
		    public ResponseEntity<?> getMonthlyCodeDistribution(@RequestParam("monthNumber") int monthNumber) {
		        try {
		            List<MonthlyCodeDistributionDTO> result = approvedOutageService.getMonthlyCodeDistribution(monthNumber);
		            return ResponseEntity.ok(result);
		        } catch (IllegalArgumentException e) {
		            return ResponseEntity.badRequest().body("Invalid input: " + e.getMessage());
		        } catch (Exception e) {
		            return ResponseEntity.status(500).body("Error fetching code distribution: " + e.getMessage());
		        }
		    }
		//approved vs actual duration report(RM)
		 @PostMapping("/approvedVsActualDelay")
		    public ResponseEntity<?> getApprovedVsActualDelay(@RequestBody ApprovedVSActualDelayRequest request) {
		        try {
		            List<Map<String, Object>> results = approvedOutageService.getApprovedVsActualDelay(
		                    request.getFromDate(),
		                    request.getToDate(),
		                    request.getElementTypes(),
		                    request.getRequesterIds()
		            );
		            return ResponseEntity.ok(results);
		        } catch (IllegalArgumentException e) {
		            return ResponseEntity.badRequest().body("Invalid input: " + e.getMessage());
		        } catch (Exception e) {
		            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
		                    .body("Failed to fetch delay data: " + e.getMessage());
		        }
		    }
		
		//Daily shift wise report for transmission elements(RM)
		 @PostMapping("/dailyShiftWiseReport")
		 public ResponseEntity<?> getShiftWiseOutageReport(@RequestBody ShiftWiseReportDto request) {
		     try {
		         List<Map<String, Object>> reportList = approvedOutageService.getOutageReportByShift(
		                 request.getStartDate(),
		                 request.getEndDate(),
		                 request.getShift().toUpperCase()
		         );
		         return ResponseEntity.ok(reportList);
		     } catch (Exception e) {
		         return ResponseEntity
		                 .status(HttpStatus.INTERNAL_SERVER_ERROR)
		                 .body("Failed to fetch report: " + e.getMessage());
		     }
		 }
		 
		 //shift wise report for generating elements
		 @PostMapping("/dailyShiftWiseReportGeneratingElements")
		 public ResponseEntity<?> getShiftWiseOutageReportGeneratingElements(@RequestBody ShiftWiseReportDto request) {
		     try {
		         List<CustomReportsGenUnitResultDto> reportList = approvedOutageService.getOutageReportByShiftGeneeratingElements(
		                 request.getStartDate(),
		                 request.getEndDate(),
		                 request.getShift().toUpperCase()
		         );
		         return ResponseEntity.ok(reportList);
		     } catch (Exception e) {
		         return ResponseEntity
		                 .status(HttpStatus.INTERNAL_SERVER_ERROR)
		                 .body("Failed to fetch report: " + e.getMessage());
		     }
		 }
		 
		 //Element availability report controller(RM)
		 @PostMapping("/elementAvailabilityReport")
		 public ResponseEntity<?> getElementAvailabilityReport(@RequestBody ElementAvailabilityReportDto request) {
			 try {
				 List<Map<String, Object>> reportList = approvedOutageService.getElementAvailabilityReport(
		                 request.getStartDate(),
		                 request.getEndDate(),  
		                 request.getElementType(),
		                 //request.getElementId(),
		                 request.getRequesterIds()
		         );
		         return ResponseEntity.ok(reportList);
				 
				 
		 }catch(Exception e) {
			 return ResponseEntity
	                 .status(HttpStatus.INTERNAL_SERVER_ERROR)
	                 .body("Failed to fetch report: " + e.getMessage());
		 }
		 }
		
		 //Regional Summary Report
		 @GetMapping("/regionalSummaryReport")
		 public ResponseEntity<RegionalSummaryReportDto> regionalSummaryReport(@RequestParam String targetDatetime) {
			   // Logger logger = LoggerFactory.getLogger(OutageSummaryController.class);

			    try {
			    	RegionalSummaryReportDto summary = approvedOutageService.fetchRegionalSummaryReport(targetDatetime);
			        return ResponseEntity.ok(summary);
			    } catch (Exception e) {
			        e.printStackTrace();

			        // Optionally return a custom error response structure
			        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
			                .body(null);  // You could also return a custom error DTO here
			    }
		 }
		 
		 //Regional Summary Report view Details(RM)
		 @GetMapping("/regionalSummaryReportViewDetails")
		 public ResponseEntity<List<RegionalSummaryReportDetailsDto>> regionalSummaryReportDetails(@RequestParam String targetDatetime) {
			 try {
				List< RegionalSummaryReportDetailsDto>  summary = approvedOutageService.fetchRegionalSummaryReportDetails(targetDatetime);
			        return ResponseEntity.ok(summary);
				 
			 }catch(Exception e) {
				 e.printStackTrace();
				 
				 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
			                .body(null);
			 }
		 }
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
	
	
	

}
