package com.cdac.cb.controller.postgres;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.cdac.cb.dto.oracle.GetOutageTagFromOracleDTO;
import com.cdac.cb.dto.postgres.BetweenDatesDTO;
import com.cdac.cb.dto.postgres.CommonIssueCodeDTO;
import com.cdac.cb.dto.postgres.CreateEmergencyOutageCodeDto;
import com.cdac.cb.dto.postgres.CustomReportRequest;
import com.cdac.cb.dto.postgres.CustomReportsGenUnitResultDto;
import com.cdac.cb.dto.postgres.CustomReportsResultDto;
import com.cdac.cb.dto.postgres.DashTransEleOutResultDto;
import com.cdac.cb.dto.postgres.DenyEmergencyOutageCodeRequestDto;
import com.cdac.cb.dto.postgres.DownloadEmergencyFileFromHardDiskDTO;
import com.cdac.cb.dto.postgres.ErrorResponse;
import com.cdac.cb.dto.postgres.FetchAllElementsAfterRevivalDTO;
import com.cdac.cb.dto.postgres.FetchAllElementsForRevivalDTO;
import com.cdac.cb.dto.postgres.GetAllRemarksEmergencyDTO;
import com.cdac.cb.dto.postgres.GetConsentCommentsDTO;
import com.cdac.cb.dto.postgres.ListOfCodesWithoutExeTimeEntryDto;
import com.cdac.cb.dto.postgres.ListOfLinesInNonAutoDto;
import com.cdac.cb.dto.postgres.MultipleEmergencyExecutionRevivalDto;
import com.cdac.cb.dto.postgres.MultipleEmergencyOutageExecutionDto;
import com.cdac.cb.dto.postgres.OutageRequestDTO;
import com.cdac.cb.dto.postgres.StatsForEmergencyOutageTableDTO;
import com.cdac.cb.dto.postgres.UpdateEmergencyOutageCodeExecutionTimeDto;
import com.cdac.cb.dto.postgres.UpdateEmergencyRemarksDTO;
import com.cdac.cb.dto.postgres.UpdateEmergencyRevivalExecutionTimeDTO;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.model.postgres.EmergencyOutageRequests;
import com.cdac.cb.repository.postgres.EmergencyOutageRepo;
import com.cdac.cb.service.oracle.EmergencyOracleService;
import com.cdac.cb.service.postgres.EmergencyOutageService;
import com.cdac.cb.dto.postgres.DashElementOutViewDetailsDto;

@RestController
@RequestMapping(path="/operator")
public class EmergencyOutageController
{
	@Autowired
	private EmergencyOutageRepo emergencyOutageRepo;
	
	@Autowired
	private EmergencyOutageService emergencyOutageService;
	
	@Autowired
	private EmergencyOracleService emergencyOracleService;
	
	@Autowired
	private JwtUtil jwtUtil;
	
	//Get shutdown tags for emergency outage
	@GetMapping("/getEmergencyOutageTags")
	public ResponseEntity<List<GetOutageTagFromOracleDTO>> getEmergencyOutageTagsHandler()
	{
		List<GetOutageTagFromOracleDTO> res=null;
		
		res=emergencyOracleService.getEmergencyOutageTags();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Fetch all emergency records (to be used in operator hompage table)
	/*@GetMapping("/getAllEmergencyOutageRequestsForHomepage")
	public ResponseEntity<?> getAllEmergencyOutageRequestsForHomepageHandler()
	{
		List<EmergencyOutageRequests> res=null;
		
		res=emergencyOutageRepo.getAllEmergencyOutageRequestsForHomepageRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Get stats for emergency outage table on operator homepage
	@GetMapping("/getCountPendingRequests")
	public ResponseEntity<StatsForEmergencyOutageTableDTO> getCountPendingRequestsHandler()
	{
		StatsForEmergencyOutageTableDTO getEmergencyRequestCount=null;
		
		getEmergencyRequestCount=emergencyOutageService.getCountPendingRequests();
		
		if(getEmergencyRequestCount!=null)
			return new ResponseEntity<>(getEmergencyRequestCount, HttpStatus.OK);
		else
			return new ResponseEntity<>(getEmergencyRequestCount, HttpStatus.NO_CONTENT);
	}
	
	//Fetch all emergency records (to be used in all tables except homepage)
	@GetMapping("/getAllEmergencyOutageRequests")
	public ResponseEntity<List<EmergencyOutageRequests>> getAllEmergencyOutageRequestsHandler()
	{
		List<EmergencyOutageRequests> res=new ArrayList<>();
		res=emergencyOutageRepo.emergencyOutageRequestsCurrentDateRepo();
		if(res.size()>0)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Fetch all emergency records between input dates
	@PutMapping("/getAllEmergencyRecordsBetweenDates")
	public ResponseEntity<List<EmergencyOutageRequests>> getAllEmergencyRecordsBetweenDatesHandler
	(@RequestBody BetweenDatesDTO betweenDates)
	{
		List<EmergencyOutageRequests> res=null;
		
		res=emergencyOutageService.getAllEmergencyRecordsBetweenDates(betweenDates);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Fetch selected emergency record details (common for all view buttons)
	@GetMapping("/getSelectedEmergencyOutageRequest")
	public ResponseEntity<EmergencyOutageRequests> fetchSelectedEmergencyOutageHandler
	(@RequestParam Integer emergencyRequestId)
	{
		EmergencyOutageRequests res=null;
		res=emergencyOutageService.fetchSelectedEmergencyOutage(emergencyRequestId);
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	/*Get all the details of the selected emergency outage request in the View Issued Codes page
	 * To be marked obsolete and replace by @GetMapping("/getSelectedEmergencyOutageRequest") ...
	 */
	/*@GetMapping("/getSelectedEmergencyOutageViewCodes")
	public ResponseEntity<?> getSelectedEmergencyOutageViewCodesHandler(@RequestParam Integer emergencyRequestId)
	{
		EmergencyOutageRequests res=null;
		
		res=emergencyOutageService.getSelectedEmergencyOutageViewCodes(emergencyRequestId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Get emergency revival stats (not used in FE)
	/*@GetMapping("/getCountPendingRevivals")
	public ResponseEntity<?> getCountPendingRevivalsHandler()
	{
		StatsForEmergencyRevivalTableDTO getEmergencyRequestCount=null;
		
		getEmergencyRequestCount=emergencyOutageService.getCountPendingRevivals();
		
		if(getEmergencyRequestCount!=null)
			return new ResponseEntity<>(getEmergencyRequestCount, HttpStatus.OK);
		else
			return new ResponseEntity<>(getEmergencyRequestCount, HttpStatus.NO_CONTENT);
	}*/
	
	/*Fetch list of pending emergency outage requests
	 * To be marked obsolete and replaced by @GetMapping("/getAllEmergencyOutageRequests")
	 */
	/*@GetMapping("/getAllPendingEmergencyOutageRequests")
	public ResponseEntity<?> getAllPendingEmergencyOutageRequestsHandler()
	{
		List<EmergencyOutageRequests> res=null;
		res=emergencyOutageService.getAllPendingEmergencyOutageRequests();
		if(res.size()>0)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	/*Select one request from the above list
	 * To be marked obsolete and replaced by @GetMapping("/getSelectedEmergencyOutageRequest")
	 */
	/*@GetMapping("/getSelectedPendingEmergencyOutageRequestDetails")
	public ResponseEntity<?> getSelectedPendingEmergencyOutageRequestDetailsHandler(@RequestParam Integer emergencyRequestId)
	{
		EmergencyOutageRequests res=null;
		
		res=emergencyOutageService.getSelectedPendingEmergencyOutageRequestDetails(emergencyRequestId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Download emergency outage image uploaded by stakeholder during new request 
	/*@GetMapping("/downloadEmergencyOutageImage")
	public ResponseEntity<byte[]> downloadEmergencyOutageImage(@RequestParam Integer emergencyRequestId, @RequestParam int
	outageType)
	{
		DownloadEmergencyFileDTO downloadEmergencyFileDTO=null;
		HttpHeaders headers=new HttpHeaders();
		
		downloadEmergencyFileDTO=emergencyOutageService.downloadEmergencyOutageImage(emergencyRequestId, outageType);
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\""+downloadEmergencyFileDTO.getFileName()+"\"");
		
		return new ResponseEntity<>(downloadEmergencyFileDTO.getFile(), headers, HttpStatus.OK);
	}*/
	
	//Issue emergency outage code 
	@PutMapping("/createEmergencyOutageCode")
	public ResponseEntity<Integer> createEmergencyOutageCodeHandler
	(@RequestBody CreateEmergencyOutageCodeDto emOutageDto)
	{
		int rowsAffected=0;
		
		System.out.println("Entered into createEmergencyOutageCodeHandler() in /createEmergencyOutageCode ...");
		
		//Service method call
		System.out.println("Calling service to issue emergency outage code ...");
		rowsAffected=emergencyOutageService.createEmergencyOutageCode(emOutageDto);
		System.out.println("Service call done, returning results to FE ...");
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Deny outage
	@PutMapping("/denyEmergencyOutageCodeRequest")
    public ResponseEntity<Integer> denyEmergencyOutageCodeRequest(@RequestBody DenyEmergencyOutageCodeRequestDto
    denyEmergencyOutageCodeRequestDto)
	{
		int rowsAffected=emergencyOutageService.denyEmergencyOutageCodeRequest(denyEmergencyOutageCodeRequestDto);
 
        if (rowsAffected>0)
            return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
        else
            return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
    }
	
	/*Fetch list of all outage requests that have been denied
	 *   To be marked obsolete and replaced by @GetMapping("/getAllEmergencyOutageRequests")
	 */
	/*@GetMapping("/getDeniedEmergencyOutageRequests")
	public ResponseEntity<?> getDeniedEmergencyOutageRequestsHandler()
	{
		List<EmergencyOutageRequests> res=null;
		res=emergencyOutageService.getDeniedEmergencyOutageRequests();
		if(res.size()>0)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Get the list of users from whom consent is to be taken
	/*@GetMapping("/fetchConsentEntitiesForEmergencyOutageElement")
	public ResponseEntity<?> fetchConsentEntitiesForEmergencyOutageElementHandler(@RequestParam Integer emergencyReqId)
	{
		List<GetConsentEntitiesDTO> listStakeHolders=null;
		
		listStakeHolders=emergencyOutageService.fetchConsentEntitiesForEmergencyOutageElement(emergencyReqId);
		
		if(listStakeHolders.size()>0)
			return new ResponseEntity<>(listStakeHolders, HttpStatus.OK);
		else
			return new ResponseEntity<>(listStakeHolders, HttpStatus.NO_CONTENT);
	}*/
	
	@GetMapping("/downloadFileFromHardDisk")
	public ResponseEntity<Resource> downloadEmergencyConsentFileFromHardDiskHandler
	(@RequestParam Integer emergencyRequestId, @RequestParam int outageType)
	{
		System.out.println("Inside controller ... /downloadFileFromHardDisk");
		
		DownloadEmergencyFileFromHardDiskDTO res=null;
		
		System.out.println("Calling service ... downloadEmergencyConsentFileFromHardDisk");
		res=emergencyOutageService.downloadEmergencyConsentFileFromHardDisk(emergencyRequestId, outageType);
		System.out.println("Service call done, now returning results to FE ...");
		
		if(res!=null)
		{
			System.out.println("File found: "+res.getFileName()+res.getMimeType());
			return ResponseEntity.ok().contentType(MediaType.parseMediaType(res.getMimeType()))
					.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\""+res.getFileName()+"\"")
					.body(res.getFileResource());
		}
		else
		{
			System.out.println("File not found ...");
			return ResponseEntity.notFound().build();
		}
	}
	
	//Ask outage consent to the selected user
	@PostMapping("/askOutageConsentFromSelectedEntities")
	public ResponseEntity<Integer> askConsentFromSelectedEntitiesHendler(@RequestHeader("Authorization") String token,
	@RequestParam Integer emergencyRequestId, @RequestParam String[] consentUserNames, @RequestParam String comments,
	@RequestParam(required=false) MultipartFile consentFile)
	{
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		int rowsAffected=0;
		
		//rowsAffected=emergencyOutageService.askConsentFromSelectedEntities(emergencyRequestId, consentUserNames, comments, consentFile,
		//username);
		
		rowsAffected=emergencyOutageService.dontAskConsentFromSelectedEntities(emergencyRequestId, consentUserNames, comments, consentFile,
		username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Fetch consent comments given by stakeholders on the basis of emergency request ID
	@GetMapping("/getConsentComments")
	public ResponseEntity<List<GetConsentCommentsDTO>> getConsentCommentsHandler(@RequestParam Integer emergencyReqId)
	{
		List<GetConsentCommentsDTO> res=null;
		
		res=emergencyOutageService.getConsentComments(emergencyReqId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Get list of requests for which outage code is issued
	/*@GetMapping("/getListOfRequestsForUpdatingOutageExecutionTime")
	public ResponseEntity<?> getListOfRequestsForUpdatingOutageExecutionTimeHandler()
	{
		List<EmergencyOutageRequests> res=null;
		res=emergencyOutageService.getListOfRequestsForUpdatingOutageExecutionTime();
		if(res.size()>0)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Get the selected request details from the above list
	/*@GetMapping("/getSelectedRequestForUpdatingExecutionTime")
	public ResponseEntity<?> getSelectedRequestForUpdatingExecutionTimeHandler(@RequestParam Integer emergency_request_id)
	{
		EmergencyOutageRequests res=null;
		res=emergencyOutageService.getSelectedRequestForUpdatingExecutionTime(emergency_request_id);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Once outage code is issued stakeholder should enter the date and time when outage will be actually taken
	@PutMapping("/updateEmergencyOutageCodeExecutionTime")
	public ResponseEntity<Integer> updateEmergencyOutageCodeExecutionTimeHandler(@RequestBody
	UpdateEmergencyOutageCodeExecutionTimeDto updateEmOutCodeExecutionTimeDto)
	{
		int rowsAffected=0;
		
		rowsAffected=emergencyOutageService.updateEmergencyOutageCodeExecutionTime(updateEmOutCodeExecutionTimeDto);
		
		if(rowsAffected>0) 
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Fetch the details of elements that are out in Oracle, but no records are present in PostgreSQL
	@GetMapping("/fetchOutElementsFromOracle")
	public ResponseEntity<Integer> fetchOutElementsFromOracleHandler()
	{
		int rowsAffected=0;
		
		System.out.println("Fetching pre-codebook out elements from Oracle ... /fetchOutElementsFromOracle");
		rowsAffected=emergencyOutageService.fetchOutElementsFromOracle();
		System.out.println("Completed fetching pre-codebook out elements from Oracle ... /fetchOutElementsFromOracle");
		
		System.out.println("Returning results to FE ... /fetchOutElementsFromOracle");
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NO_CONTENT);
	}
	
	//Revival page first table
	@GetMapping("/fetchAllElementsEligibleForRevival")
	public ResponseEntity<List<FetchAllElementsForRevivalDTO>> fetchAllElementsForRevivalFirstTableHandler()
	{
		List<FetchAllElementsForRevivalDTO> res=null;
		
		res=emergencyOutageService.fetchAllElementsForRevivalFirstTable();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Revival page second table
	@GetMapping("/revivalPageSecondTable")
	public ResponseEntity<List<FetchAllElementsAfterRevivalDTO>> fetchAllElementsForRevivalSecondTableHandler()
	{
		List<FetchAllElementsAfterRevivalDTO> res=null;
		
		res=emergencyOutageService.fetchAllElementsForRevivalSecondTable();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Revival page second table
	@GetMapping("/revivalPageSecondTableDates")
	public ResponseEntity<List<FetchAllElementsAfterRevivalDTO>> fetchAllElementsForRevivalSecondTableDatesHandler
	(@RequestParam String fromDate, @RequestParam String toDate)
	{
		List<FetchAllElementsAfterRevivalDTO> res=null;
		
		res=emergencyOutageService.fetchAllElementsForRevivalSecondDatesTable(fromDate, toDate);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Fetch list of emergency revival requests that are pending for consent
	/*@GetMapping("/getEmergencyReqsEligibleForRevival")
	public ResponseEntity<?> getElementListEligibleForRevivalHandler()
	{
		List<EmergencyOutageRequests> res=null;
		
		res=emergencyOutageService.getElementListEligibleForRevival();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Select one request from the above list
	/*@GetMapping("/displaySelectedEmergencyRequestForRevival")
	public ResponseEntity<?> displaySelectedElementEligibleForRevivalHandler(@RequestParam Integer emergencyReqId)
	{
		EmergencyOutageRequests res=null;
		
		res=emergencyOutageService.displaySelectedElementEligibleForRevival(emergencyReqId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Get the list of users from whom consent is to be taken
	//@GetMapping("/fetchConsentEntitiesForEmergencyOutageElement")
	
	//Ask revival consent to the selected user
	@PostMapping("/askRevivalConsentFromSelectedEntities")
	public ResponseEntity<Integer> askRevivalConsentFromSelectedEntitiesHandler(HttpServletRequest httpS,
	@RequestHeader("Authorization") String token, @RequestParam Integer emergencyRequestId, @RequestParam String[]
	consentUserNames, @RequestParam String comments, @RequestParam(required=false) MultipartFile consentFile)
	{
		//Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer "))
            token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName= "+username);
		//**************************
		
		int rowsAffected=0;
		
		rowsAffected=emergencyOutageService.askRevivalConsentFromSelectedEntities(emergencyRequestId, consentUserNames, comments,
		consentFile, username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Fetch consent comments given by stakeholders on the basis of emergency request ID
	//@GetMapping("/getConsentComments")
	
	//Deny emergency outage request revival
	@PutMapping("/denyEmergencyReqRevival")
	public ResponseEntity<Integer> denyEmergencyReqRevivalHandler(@RequestParam Integer emergencyReqId)
	{
		int rowsAffected=0;
		
		rowsAffected=emergencyOutageService.denyEmergencyReqRevival(emergencyReqId);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Issue emergency revival code
	@PutMapping("/issueEmergencyRevivalCode")
	public ResponseEntity<Integer> issueEmergencyRevivalCodeHandler
	(@RequestBody CommonIssueCodeDTO issueEmergencyRevivalCode)
	{
		int rowsAffected=0;
		
		rowsAffected=emergencyOutageService.issueEmergencyRevivalCode(issueEmergencyRevivalCode);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Fetch list of emergency outage revival requests eligible for revival code execution time
	/*@GetMapping("/fetchListEmergencyRevivalExecution")
	public ResponseEntity<?> fetchListEmergencyRevivalExecutionHandler() 
	{
		List<EmergencyOutageRequests> res=null;
		
		res=emergencyOutageService.fetchListEmergencyRevivalExecution();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Select one revival request from the above list
	/*@GetMapping("/displaySelectedEmergencyForCodeExecution")
	public ResponseEntity<?> displaySelectedEmergencyForCodeExecutionHandler(@RequestParam Integer emergencyReqId)
	{
		EmergencyOutageRequests res=null;
		
		res=emergencyOutageService.displaySelectedEmergencyForCodeExecution(emergencyReqId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Update revival code execution time as and when required
	@PutMapping("/updateRevivalExecutionTime")
	public ResponseEntity<Integer> updateRevivalExecutionTimeHandler(@RequestBody UpdateEmergencyRevivalExecutionTimeDTO
	updateEmergencyRevivalExecutionTime)
	{
		int rowsAffected=0;
		
		rowsAffected=emergencyOutageService.updateRevivalExecutionTime(updateEmergencyRevivalExecutionTime);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Fetch emergency outage code cancellation requests
	/*@GetMapping("/fetchEmergencyOutageCancelReq")
	public ResponseEntity<?> fetchEmergencyOutageCancelReqHandler()
	{
		List<EmergencyOutageRequests> res=null;
		
		res=emergencyOutageService.fetchEmergencyOutageCancelReq();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Select one request to approve cancellation
	@GetMapping("/selectReqApproveEmergencyOutageCancel")
	public ResponseEntity<?> selectReqApproveEmergencyOutageCancelHandler(@RequestParam Integer emergencyReqId)
	{
		EmergencyOutageRequests res=null;
		
		res=emergencyOutageService.selectReqApproveEmergencyOutageCancel(emergencyReqId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Approve emergency outage cancellation request
	@PutMapping("/approveEmergencyOutageCancel")
	public ResponseEntity<Integer> approveEmergencyOutageCancelHandler(@RequestParam Integer emergencyReqId)
	{
		int rowsAffected=0;
		
		rowsAffected=emergencyOutageService.approveEmergencyOutageCancel(emergencyReqId);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Fetch emergency outage code cancellation requests
	/*@GetMapping("/fetchEmergencyRevivalCancelReq")
	public ResponseEntity<?> fetchEmergencyRevivalCancelReqHandler()
	{
		List<EmergencyOutageRequests> res=null;
		
		res=emergencyOutageService.fetchEmergencyRevivalCancelReq();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Select one request to approve cancellation
	@GetMapping("/selectRequestEmergencyRevivalCancel")
	public ResponseEntity<?> selectRequestEmergencyRevivalCancelHandler(@RequestParam Integer emergencyReqId)
	{
		EmergencyOutageRequests res=null;
		
		res=emergencyOutageService.selectRequestEmergencyRevivalCancel(emergencyReqId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Approve emergency outage cancellation request
	@PutMapping("/approveEmergencyRevivalCancel")
	public ResponseEntity<Integer> approveEmergencyRevivalCancelHandler
	(
			@RequestParam Integer emergencyReqId,
			@RequestHeader("Authorization") String token
	)
	{
		if (token.startsWith("Bearer "))
            token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName= "+username);
		
		int rowsAffected=0;
		
		rowsAffected=emergencyOutageService.approveEmergencyRevivalCancel(emergencyReqId, username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Update multiple emergency outage execution timings at once
	@PutMapping(value="/multipleEmergencyOutageExecutionOpr")
	public ResponseEntity<Integer> multipleEmergencyOutageExecutionHandler(@RequestHeader("Authorization") String token,
	@RequestBody MultipleEmergencyOutageExecutionDto multipleExecutionDto)
	{
		//Get username to insert corresponding userId into Oracle
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
				
		int res=emergencyOutageService.multipleEmergencyOutageExecution(multipleExecutionDto, username);
		
		if(res>0)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_MODIFIED);
	}
	
	//Update multiple emergency revival execution timings at once
	@PutMapping(value="/multipleEmergencyExecutionRevivalOpr")
	public ResponseEntity<Integer> multipleEmergencyExecutionRevivalHandler(@RequestHeader("Authorization") String token,
	@RequestBody MultipleEmergencyExecutionRevivalDto multipleExecutionRevivalDto)
	{
		//Get username to push corresponding userId to Oracle
		if (token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
				
		int res=emergencyOutageService.multipleEmergencyExecutionRevival(multipleExecutionRevivalDto, username); 
		
		if(res>0)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_MODIFIED);
	}
	
	//Get all emergency outage remarks for editing by operator
	@GetMapping("/getAllRemarksEmergency")
	public ResponseEntity<GetAllRemarksEmergencyDTO> getAllRemarksEmergencyHandler
	(
			@RequestParam Integer emergency_request_id
	)
	{
		GetAllRemarksEmergencyDTO dto=null;
		
		dto=emergencyOutageService.getAllRemarksEmergency(emergency_request_id);
		
		if(dto!=null)
			return new ResponseEntity<>(dto, HttpStatus.OK);
		else
			return new ResponseEntity<>(dto, HttpStatus.NO_CONTENT);
	}
	
	//update remarks after push to oracle
	@PutMapping("/updateRemarksAfterPTOEmergency")
	public ResponseEntity<Object> updateRemarksAfterPTOHandler
	(
			@RequestBody UpdateEmergencyRemarksDTO dto
	)
	{
		System.out.println("Controller entry ... updateRemarksAfterPTOHandler");
		
		int rowsAffected=0;
		ErrorResponse errorResponse=null;
		
		System.out.println("Service call from controller ...");
		rowsAffected=emergencyOutageService.updateRemarksAfterPTO(dto);
		System.out.println("Service call done, returning results to FE ...");
		
		if(rowsAffected>0)
		{
			System.out.println("Controller exit ... updateRemarksAfterPTOHandler");
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		}
		else if(rowsAffected==-1)
		{
			errorResponse=new ErrorResponse("Oracle failure ...", rowsAffected);
			System.out.println("Controller exit ... updateRemarksAfterPTOHandler");
			return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
		}
		else if(rowsAffected==-2)
		{
			errorResponse=new ErrorResponse("PostgreSQL failure ...", rowsAffected);
			System.out.println("Controller exit ... updateRemarksAfterPTOHandler");
			return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
		}
		else
		{
			errorResponse=new ErrorResponse("Server error, please try after sometime.", rowsAffected);
			System.out.println("Controller exit ... updateRemarksAfterPTOHandler");
			return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	 @PostMapping("/saveemergencyOutageRequest")
	    public ResponseEntity<String> saveEmergencyOutageRequests(
	            @RequestHeader("Authorization") String token,
	            @RequestParam("entity_id") int entityId,
	            @RequestParam("element_id") int elementId,
	            @RequestParam("element_name") String elementName,
	            @RequestParam("element_type") String elementType,
	            @RequestParam("start_date") String startDate,
	            @RequestParam("end_date") String endDate,
	            @RequestParam("outage_frequency") String outageFrequency,
	            @RequestParam("requester_remarks") String requesterRemarks,
	            @RequestParam("emergency_outage_reason") String emergencyOutageReason,
	            @RequestParam("previous_maintenance_date") String previousMaintenanceDate,
	            @RequestParam("site_officer_name") String siteOfficerName,
	            @RequestParam("site_officer_phoneno") String siteOfficerPhoneNo,
	            @RequestParam("utility_remarks") String utilityRemarks,
	            @RequestParam("sldc_remarks") String sldcRemarks,
	            @RequestParam("outage_impact_area") String outageImpactArea,
	            @RequestParam("outage_tag") String outageTag,
	            @RequestParam("outage_tag_id") int outage_tag_id,
	            @RequestParam("other_ldc_codes") String otherLdcCodes,
	            @RequestParam(value="eo_image",required=false) MultipartFile eoImage,
	            @RequestParam("stakeholder_name") String stakeholder_name)
	{   
		if (token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName= "+username);
		
		OutageRequestDTO outageRequestDTO=new OutageRequestDTO();
		outageRequestDTO.setEntity_id(entityId);
		outageRequestDTO.setElement_id(elementId);
		outageRequestDTO.setElement_name(elementName);
		outageRequestDTO.setElement_type(elementType);
		outageRequestDTO.setStart_date(startDate);
		outageRequestDTO.setEnd_date(endDate);
		outageRequestDTO.setOutage_frequency(outageFrequency);
		outageRequestDTO.setRequester_remarks(requesterRemarks);
		outageRequestDTO.setEmergency_outage_reason(emergencyOutageReason);
		outageRequestDTO.setPrevious_maintenance_date(previousMaintenanceDate);
		outageRequestDTO.setSite_officer_name(siteOfficerName);
		outageRequestDTO.setSite_officer_phoneno(siteOfficerPhoneNo);
		outageRequestDTO.setUtility_remarks(utilityRemarks);
		outageRequestDTO.setSldc_remarks(sldcRemarks);
		outageRequestDTO.setOutage_impact_area(outageImpactArea);
		outageRequestDTO.setOutage_tag(outageTag);
		outageRequestDTO.setOutage_tag_id(outage_tag_id);
		outageRequestDTO.setOther_ldc_codes(otherLdcCodes);
		outageRequestDTO.setEo_image(eoImage);
		outageRequestDTO.setStakeholder_name(stakeholder_name);
		
		
		try {
		
		int result=emergencyOutageService.Savingemergencyoutagerequest(outageRequestDTO, username);
		return ResponseEntity.ok("Emergency outage saved with eo id: "+ result);
			
		
		}
		catch(Exception e) {
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
		                .body("Error occurred while saving: " + e.getMessage());
		}
		
				
	}
	 
	 //code to show emergency outage codes for a selected month(RM)
	 @GetMapping("/monthlyEmergencyOutageDetails")
	 public ResponseEntity<?> getMonthlyEmergencyOutageDetails(@RequestParam("monthNumber") int monthNumber) {
	     try {
	         List<EmergencyOutageRequests> list = emergencyOutageService.getEmergencyOutageDetails(monthNumber);
	         return ResponseEntity.ok(list);
	     } catch (Exception e) {
	         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                              .body("Error fetching emergency outage details: " + e.getMessage());
	     }
	 }
	 
	 
	 //controller for custom reports transmission elements.
	 @PostMapping("/customReports")
	 public ResponseEntity<?> getCustomReports(@RequestBody CustomReportRequest request){
		 try {
			 List<CustomReportsResultDto> report = emergencyOutageService.getFilteredCustomReportData(request);
			 
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
			 
		 }catch(Exception ex) {
			 ex.printStackTrace();
			 
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +ex.getMessage());
		 }
		
	 }
	 //controller for custom report generating unit
	 @PostMapping("/customReportsGenUnit")
	 public ResponseEntity<?> getCustomReportsGenUnit(@RequestBody CustomReportRequest request){
		 try {
			 List<CustomReportsGenUnitResultDto> report = emergencyOutageService.getFilteredGenUnitCustomReportData(request);
			 
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
			 
		 }catch(Exception ex) {
			 ex.printStackTrace();
			 
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +ex.getMessage());
		 }
		
	 }
	 
	 //controller for mis-dashboard out transmission element list(RM)
	 @GetMapping("/getListCurrentTransOutElements")
	 public ResponseEntity<?> getListCurrentOutTransmissionElements(){
		 try {
			 List<DashTransEleOutResultDto> report = emergencyOutageService.getListCurrentTransmissionLineOut();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 
	 //controller for mis-dashboard out transmission line out list(RM)
	 @GetMapping("/getListCurrentTransmissionLineOut")
	 public ResponseEntity<?> getListCurrentTransmissionLineOut(){
		 try {
			 List<DashElementOutViewDetailsDto> report = emergencyOutageService.getDashTransEleOut();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 //controller for mis-dashboard out bay list(RM)
	 @GetMapping("/getListCurrentBayOut")
	 public ResponseEntity<?> getListCurrentBayOut(){
		 try {
			 List<DashElementOutViewDetailsDto> report = emergencyOutageService.getListCurrentBayOut();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 //controller for mis-dashboard out bus list(RM)
	 @GetMapping("/getListCurrentBusOut")
	 public ResponseEntity<?> getListCurrentBusOut(){
		 try {
			 List<DashElementOutViewDetailsDto> report = emergencyOutageService.getListCurrentBusOut();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 //controller for mis-dashboard out bus reactor list(RM)
	 @GetMapping("/getListCurrentBusReactorOut")
	 public ResponseEntity<?> getListCurrentBusReactorOut(){
		 try {
			 List<DashElementOutViewDetailsDto> report = emergencyOutageService.getListCurrentBusReactorOut();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 //controller for mis-dashboard out fsc list(RM)
	 @GetMapping("/getListCurrentFscOut")
	 public ResponseEntity<?> getListCurrentFscOut(){
		 try {
			 List<DashElementOutViewDetailsDto> report = emergencyOutageService.getListCurrentFscOut();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 //controller for mis-dashboard out hvdc line circuit list(RM)
	 @GetMapping("/getListCurrentHvdcOut")
	 public ResponseEntity<?> getListCurrentHvdcOut(){
		 try {
			 List<DashElementOutViewDetailsDto> report = emergencyOutageService.getListCurrentHvdcOut();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 //controller for mis-dashboard out hvdc pole list(RM)
	 @GetMapping("/getListCurrentHvdcPoleOut")
	 public ResponseEntity<?> getListCurrentHvdcPoleOut(){
		 try {
			 List<DashElementOutViewDetailsDto> report = emergencyOutageService.getListCurrentHvdcPoleOut();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 //controller for mis-dashboard out line reactor list(RM)
	 @GetMapping("/getListCurrentLineReactorOut")
	 public ResponseEntity<?> getListCurrentLineReactorOut(){
		 try {
			 List<DashElementOutViewDetailsDto> report = emergencyOutageService.getListCurrentLineReactorOut();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 //controller for mis-dashboard out tcsc list(RM)
	 @GetMapping("/getListCurrentTcscOut")
	 public ResponseEntity<?> getListCurrentTcscOut(){
		 try {
			 List<DashElementOutViewDetailsDto> report = emergencyOutageService.getListCurrentTcscOut();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 //controller for mis-dashboard out transformer list(RM)
	 @GetMapping("/getListCurrentTransformerOut")
	 public ResponseEntity<?> getListCurrentTransformerOut(){
		 try {
			 List<DashElementOutViewDetailsDto> report = emergencyOutageService.getListCurrentTransformerOut();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 
	 //controller for mis-dashboard out generating unit list (RM)
	 @GetMapping("/getListCurrentGenOutElements")
	 public ResponseEntity<?> getListCurrentOutGenElements(){
		 try {
			 List<DashTransEleOutResultDto> report = emergencyOutageService.getDashGenUnitOut();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 
	 //controller for list of lines out in non-auto mode
	 @GetMapping("/getListLinesOutInNonAuto")
	 public ResponseEntity<?> getListLinesOutInNonAuto(){
		 try {
			 List<ListOfLinesInNonAutoDto> report = emergencyOutageService.getListLinesOutInNonAuto();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 //controller for code issued but execution time is not entered list(RM)
	 @GetMapping("/getListOfCodesWithoutExeTimeEntry")
	 public ResponseEntity<?> getListOfCodesWithoutExeTimeEntry(){
		 try {
			 List<ListOfCodesWithoutExeTimeEntryDto> report = emergencyOutageService.getListOfCodesWithoutExeTimeEntry();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 //controller for availed shutdown for today details(RM)
	 @GetMapping("getListOfPendingAvailedRequests")
	 public ResponseEntity<?> getListOfPendingAvailedRequests(){
		 try {
			 List<ListOfCodesWithoutExeTimeEntryDto> report = emergencyOutageService.getListOfPendingAvailedRequests();
			 if(report.isEmpty()) {
				 return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No Data found for given criteria");
			 }
			 return ResponseEntity.ok(report);
		 }catch(Exception e) {
			 e.printStackTrace();
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An Error occured while generating reports:" +e.getMessage());
		 }
	 }
	 
}
