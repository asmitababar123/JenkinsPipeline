package com.cdac.cb.controller.postgres;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
import com.cdac.cb.dto.postgres.ErrorResponse;
import com.cdac.cb.dto.postgres.FetchElementNameForcedOutageDTO;
import com.cdac.cb.dto.postgres.FetchElementTypeForcedOutageDTO;
import com.cdac.cb.dto.postgres.GetAllForcedRemarksDTO;
import com.cdac.cb.dto.postgres.MultipleForcedExecutionRevivalDto;
import com.cdac.cb.dto.postgres.MultipleForcedOutageExecutionDto;
import com.cdac.cb.dto.postgres.NewRequestForForcedOutageDTO;
import com.cdac.cb.dto.postgres.UpdateForcedOutageCodeExecutionTimeDto;
import com.cdac.cb.dto.postgres.UpdateForcedOutageRemarksDTO;
import com.cdac.cb.dto.postgres.UpdateForcedRevivalExecutionTimeDTO;
import com.cdac.cb.dto.postgres.VoltageRegulationIssueCodeDTO;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.model.postgres.ForcedOutageRequests;
import com.cdac.cb.service.oracle.ForcedOracleService;
import com.cdac.cb.service.postgres.ForcedOutageService;

@RestController
@RequestMapping(path="/operator")
public class ForcedOutageController
{
	@Autowired
	private ForcedOutageService forcedOutageService;
		
	@Autowired
	private ForcedOracleService forcedOracleService;
	
	@Autowired
	private JwtUtil jwtUtil;
	
	//SS
	/*@GetMapping("/findAllForcedOutages")
	public ResponseEntity<?> sampleHandler()
	{
		List<ForcedOutageRequests> result=new ArrayList<>();
		result=forcedOutageRepo.findAll();
		return new ResponseEntity<>(result,HttpStatus.OK);
	}*/
	
	//Voltage regulation outage requests from stakeholder table
	@GetMapping("/forcedOutageTableOperatorHome")
	public ResponseEntity<List<ForcedOutageRequests>> forcedOutageTableHandler()
	{
		List<ForcedOutageRequests> res=null; 
		
		res=forcedOutageService.forcedOutageTable();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//All forced records between dates
	@PutMapping("/allForcedRecordsBetweenDates")
	public ResponseEntity<List<ForcedOutageRequests>> allForcedRecordsBetweenDatesHandler
	(@RequestBody BetweenDatesDTO betweenDates)
	{
		List<ForcedOutageRequests> res=null; 
		
		res=forcedOutageService.allForcedRecordsBetweenDates(betweenDates);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Forced outage view button API
	@GetMapping("/forcedOutageRequestOperatorHome")
	public ResponseEntity<ForcedOutageRequests> forcedOutageRequestHandler
	(@RequestParam Integer forcedRequestId)
	{
		ForcedOutageRequests res=null;
		
		res=forcedOutageService.forcedOutageRequest(forcedRequestId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Voltage regulation requests from stakeholder on operator homepage
	@GetMapping("/pendingVoltageRegulationFromStakeholder")
	public ResponseEntity<List<ForcedOutageRequests>> pendingVoltageRegulationFromStakeholderHandler()
	{
		List<ForcedOutageRequests> res=null;
		
		res=forcedOutageService.pendingVoltageRegulationFromStakeholder();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Get selected forced outage record for view issued codes page
	/*@GetMapping("/selectForcedOutageViewCodes")
	public ResponseEntity<?> selectForcedOutageViewCodesHandler(@RequestParam Integer forcedRequestId)
	{
		ForcedOutageRequests res=null;
		
		res=forcedOutageService.selectForcedOutageViewCodes(forcedRequestId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Deny voltage regulation request from stakeholder
	@PutMapping("/denyVRRequestFromST")
	public ResponseEntity<Integer> denyVRRequestFromSTHandler(@RequestParam Integer forcedRequestId)
	{
		int rowsAffected=0;
		
		rowsAffected=forcedOutageService.denyVRRequestFromST(forcedRequestId);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Get list of forced outage reason
	@GetMapping("/getForcedOutageReason")
	public ResponseEntity<List<GetOutageTagFromOracleDTO>> getForcedOutageReasonHandler()
	{
		//List<String> res=null;
		//res=forcedOutageService.getForcedOutageReason();
		
		List<GetOutageTagFromOracleDTO> res=null;
		res=forcedOracleService.getForcedOutageTagsFromOracle();
		
		if(res.size()>0)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Get list of tags for forced outage
	/*@GetMapping("/getForcedOutageTagsFromOracleForSTRequest")
	public ResponseEntity<?> getForcedOutageTagsFromOracleForRequestsHandler()
	{
		List<GetOutageTagFromOracleDTO> res=null;
		
		res=forcedOracleService.getForcedOutageTagsFromOracleForSTRequest();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Fetch element type (hardcoded)
	@GetMapping("/getElementTypeForcedOutage")
	public ResponseEntity<List<FetchElementTypeForcedOutageDTO>> getElementTypeForcedOutageHandler()
	{
		List<FetchElementTypeForcedOutageDTO> res=null;
		res=forcedOutageService.getElementType();
		if(res.size()>0)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Get element name as per the selected element type
	@GetMapping("/getElementNameForcedOutage")
	public ResponseEntity<List<FetchElementNameForcedOutageDTO>> getElementNameForcedOutageHandler
	(@RequestParam String element_type)
	{
		List<FetchElementNameForcedOutageDTO> res=null;
		res=forcedOutageService.getElementName(element_type);
		if(res.size()>0)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Submit new forced outage request
	@PostMapping("/newRequestForForcedOutage")
	public ResponseEntity<Integer> newRequestForForcedOutageHandler
	(@RequestHeader("Authorization") String token, @RequestBody
	NewRequestForForcedOutageDTO newRequestForForcedOutageDto)
	{
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		Integer forcedRequestId=forcedOutageService.newRequestForForcedOutage(newRequestForForcedOutageDto, username);
		
		if(forcedRequestId>0)
			return new ResponseEntity<>(forcedRequestId, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(forcedRequestId, HttpStatus.NOT_MODIFIED);
	}
	
	//Get list of pending voltage regulation requests from stakeholder
	/*@GetMapping("/getAllPendingForcedOutageRequests")
	public ResponseEntity<?> getVRRequestListFromSTHandler()
	{
		List<ForcedOutageRequests> res=null;
		
		res=forcedOutageService.getVRRequestListFromST();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Get selected pending voltage regulation requests from stakeholder
	/*@GetMapping("/getSelectedPendingForcedOutageRequestDetails")
	public ResponseEntity<?> getVRSelectedRequestFromSTHandler(@RequestParam Integer forcedRequestId)
	{
		ForcedOutageRequests res=null;
		
		res=forcedOutageService.getVRSelectedRequestFromST(forcedRequestId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Create outage code for voltage regulations request from stakeholder
	@PutMapping("/createForcedOutageCode")
	public ResponseEntity<Integer> createOutageCodeForVRFromSTHandler
	(@RequestHeader("Authorization") String token, @RequestBody
	VoltageRegulationIssueCodeDTO issueNewVRForcedOutageCode)
	{
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		int rowsAffected=0;
		
		rowsAffected=forcedOutageService.createOutageCodeForVRFromST(issueNewVRForcedOutageCode, username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Fetch list of requests for adding outage code execution time
	/*@GetMapping("/getListOfForcedRequestsForUpdatingOutageExecutionTime")
	public ResponseEntity<?> getListOfForcedRequestsForUpdatingOutageExecutionTimeHandler()
	{
		List<ForcedOutageRequests> res=null;
		res=forcedOutageService.getListOfForcedRequestsForUpdatingOutageExecutionTime();
		
		if(res.size()>0)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Fetch the details of the selected request from the above list
	/*@GetMapping("/getSelectedForcedRequestForUpdatingExecutionTime")
	public ResponseEntity<?> getSelectedForcedRequestForUpdatingExecutionTimeHandler(@RequestParam Integer forcedRequestId)
	{
		ForcedOutageRequests res=null;
		res=forcedOutageService.getSelectedForcedRequestForUpdatingExecutionTime(forcedRequestId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Update outage execution time for the selected forced request from the list
	@PutMapping("/updateForcedOutageCodeExecutionTime")
	public ResponseEntity<Integer> updateForcedOutageCodeExecutionTimeHandler
	(@RequestBody UpdateForcedOutageCodeExecutionTimeDto
	updateForcedOutCodeExecutionTimeDto)
	{
		int rowsAffected=0;
		rowsAffected=forcedOutageService.updateForcedOutageCodeExecutionTime(updateForcedOutCodeExecutionTimeDto);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Fetch forced outage requests for revival from stakeholder
	/*@GetMapping("/getForcedReqsEligibleForRevival")
	public ResponseEntity<?> getForcedReqsEligibleForRevivalHandler()
	{
		List<ForcedOutageRequests> res=null;
		
		res=forcedOutageService.getForcedReqsEligibleForRevival();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Select one request from the above list
	/*@GetMapping("/displaySelectedForcedRequestForRevival")
	public ResponseEntity<?> displaySelectedForcedRequestForRevivalHandler(@RequestParam Integer forcedReqId)
	{
		ForcedOutageRequests res=null;
		
		res=forcedOutageService.displaySelectedForcedRequestForRevival(forcedReqId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Get the list of users from whom consent is to be taken
	/*@GetMapping("/fetchConsentEntitiesForForcedRevivalElement")
	public ResponseEntity<?> fetchConsentEntitiesForForcedRevivalElementHandler(@RequestParam Integer forcedReqId)
	{
		List<GetConsentEntitiesDTO> listStakeHolders=null;
		
		listStakeHolders=forcedOutageService.fetchConsentEntitiesForElementForcedRevival(forcedReqId);
		
		if(listStakeHolders!=null)
			return new ResponseEntity<>(listStakeHolders, HttpStatus.OK);
		else
			return new ResponseEntity<>(listStakeHolders, HttpStatus.NO_CONTENT);
	}*/
	
	//Ask revival consent to the selected user
	@PostMapping("/askForcedRevivalConsentFromSelectedEntities")
	public ResponseEntity<Integer> askRevivalConsentFromSelectedEntitiesHandler
	(@RequestHeader("Authorization") String token,
	@RequestParam Integer forcedRequestId, @RequestParam String[] consentUserNames, @RequestParam String comments,
	@RequestParam(required=false) MultipartFile consentFile)
	{
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		int rowsAffected=0;
		
		rowsAffected=forcedOutageService.askRevivalConsentFromSelectedEntities(forcedRequestId, consentUserNames, comments, consentFile,
		username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Download the file uploaded while asking consent
	/*@GetMapping("/downloadForcedOutageConsentFile")
	public ResponseEntity<byte[]> downloadForcedOutageConsentFileHandler(@RequestParam Integer forcedRequestId, @RequestParam
	int outageType)
	{
		DownloadEmergencyFileDTO downloadEmergencyFileDTO=null;
		HttpHeaders headers=new HttpHeaders();
		
		downloadEmergencyFileDTO=forcedOutageService.downloadEmergencyOutageImage(forcedRequestId, outageType);
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\""+downloadEmergencyFileDTO.getFileName()+"\"");
		
		return new ResponseEntity<>(downloadEmergencyFileDTO.getFile(), headers, HttpStatus.OK);
	}*/
	
	//Fetch consent comments given by stakeholders on the basis of forced request ID
	//@GetMapping("/getConsentComments")
	
	//Deny forced outage request revival
	@PutMapping("/denyForcedReqRevival")
	public ResponseEntity<Integer> denyForcedReqRevivalHandler(@RequestParam Integer forcedReqId)
	{
		int rowsAffected=0;
		
		rowsAffected=forcedOutageService.denyForcedReqRevival(forcedReqId);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Issue forced revival code
	@PutMapping("/issueForcedRevivalCode")
	public ResponseEntity<Integer> issueForcedRevivalCodeHandler
	(
			@RequestBody CommonIssueCodeDTO commonIssueCode,
			@RequestHeader("Authorization") String token
	)
	{
		//Get username to add request ID and name into DB
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		int rowsAffected=0;
		
		rowsAffected=forcedOutageService.issueForcedRevivalCode(commonIssueCode, username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Fetch list of forced outage revival requests eligible for revival code execution time
	/*@GetMapping("/fetchListForcedRevivalExecution")
	public ResponseEntity<?> fetchListForcedRevivalExecutionHandler() 
	{
		List<ForcedOutageRequests> res=null;
		
		res=forcedOutageService.fetchListForcedRevivalExecution();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Select one revival request from the above list
	/*@GetMapping("/displaySelectedForcedForCodeExecution")
	public ResponseEntity<?> displaySelectedForcedForCodeExecutionHandler(@RequestParam Integer forcedReqId)
	{
		ForcedOutageRequests res=null;
		
		res=forcedOutageService.displaySelectedForcedForCodeExecution(forcedReqId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Update revival code execution time as and when required
	@PutMapping("/updateForcedRevivalExecutionTime")
	public ResponseEntity<Integer> updateForcedOutageRevivalExecutionTimeHandler
	(
			@RequestBody UpdateForcedRevivalExecutionTimeDTO updateForcedRevivalExecutionTime
	)
	{
		int rowsAffected=0;
		
		rowsAffected=forcedOutageService.updateForcedOutageRevivalExecutionTime(updateForcedRevivalExecutionTime);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Fetch cancellation requests from stakeholder
	/*@GetMapping("/fetchCancelForcedReqListFromStakeHolder")
	public ResponseEntity<?> fetchCancelForcedReqListFromStakeHolderHandler()
	{
		List<ForcedOutageRequests> res=null;
		
		res=forcedOutageService.fetchCancelForcedReqListFromStakeHolder();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Select one from the above list
	/*@GetMapping("/selectCancelForcedReqFromStakeHolder")
	public ResponseEntity<?> selectCancelForcedReqFromStakeHolderHandler(@RequestParam Integer forcedReqId)
	{
		ForcedOutageRequests res=null;
		
		res=forcedOutageService.selectCancelForcedReqFromStakeHolder(forcedReqId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Approve cancellation of outage code
	@PutMapping("/approveForcedOutageCancel")
	public ResponseEntity<Integer> approveForcedOutageCancelHandler(@RequestParam Integer forcedReqId)
	{
		int rowsAffected=0;
		
		rowsAffected=forcedOutageService.approveForcedOutageCancel(forcedReqId);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Fetch revival cancellation requests from stakeholder
	/*@GetMapping("/fetchForcedRevivalCancelFromStakeholder")
	public ResponseEntity<?> fetchForcedRevivalCancelFromStakeholderHandler()
	{
		List<ForcedOutageRequests> res=null;
		
		res=forcedOutageService.fetchForcedRevivalCancelFromStakeholder();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Select one request from the above list
	/*@GetMapping("/selectOneForcedRevivalCancelReqFromSH")
	public ResponseEntity<?> selectOneForcedRevivalCancelReqFromSH(@RequestParam Integer forcedReqId)
	{
		ForcedOutageRequests res=null;
		
		res=forcedOutageService.selectOneForcedRevivalCancelReqFromSH(forcedReqId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Approve forced revival cancellation
	@PutMapping("/approveForcedRevivalCancel")
	public ResponseEntity<Integer> approveForcedRevivalCancel
	(
			@RequestParam Integer forcedReqId,
			@RequestHeader("Authorization") String token
	)
	{
		//Get username to add request ID and name into DB
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		int rowsAffected=0;
		
		rowsAffected=forcedOutageService.approveForcedRevivalCancel(forcedReqId, username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Revival failed and re-issue revival code
	@PutMapping("/failedRevival")
	public ResponseEntity<Integer> failedRevivalHandler
	(
			@RequestParam Integer request_id,
			@RequestParam String outage_type,
			@RequestHeader("Authorization") String token
	)
	{
		System.out.println("Controller entry ... failedRevivalHandler");
		
		//Get username to add request ID and name into DB
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		int rowsAffected=0;
		
		rowsAffected=forcedOutageService.failedRevivalHandlerForAllOutages(request_id, username, outage_type);
		
		System.out.println("Controller exit ... failedRevivalHandler");
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Update multiple forced outage execution timings at once
	@PutMapping(value="/multipleForcedOutageExecutionOpr")
	public ResponseEntity<Integer> multipleForcedOutageExecutionHandler
	(@RequestHeader("Authorization") String token, @RequestBody
	MultipleForcedOutageExecutionDto multipleExecutionDto)
	{
		//Get username to insert corresponding userId to Oracle
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);	
				
		int res=forcedOutageService.multipleForcedOutageExecution(multipleExecutionDto, username); 
	
		if(res>0)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_MODIFIED);
	}
	
	//Update multiple forced revival execution timings at once
	@PutMapping(value="/multipleForcedExecutionRevivalOpr")
	public ResponseEntity<Integer> multipleForcedExecutionRevivalHandler
	(@RequestHeader("Authorization") String token, @RequestBody
	MultipleForcedExecutionRevivalDto multipleExecutionRevivalDto)
	{
		//Get username to insert corresponding userId to Oracle
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);	
		
		int res=forcedOutageService.multipleForcedExecutionRevival(multipleExecutionRevivalDto, username); 
		
		if(res>0)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_MODIFIED);
	}
	
	//Get all forced outage remarks for editing by operator
	@GetMapping("/getForcedRemarksForEditing")
	public ResponseEntity<GetAllForcedRemarksDTO> getForcedRemarksForEditingHandler
	(
			@RequestParam Integer forced_request_id
	)
	{
		GetAllForcedRemarksDTO dto=null;
		
		dto=forcedOutageService.getForcedRemarksForEditing(forced_request_id);
		
		if(dto!=null)
			return new ResponseEntity<>(dto, HttpStatus.OK);
		else
			return new ResponseEntity<>(dto, HttpStatus.NO_CONTENT);
	}
	
	//update remarks after push to oracle
	@PutMapping("/updateRemarksAfterPTOForced")
	public ResponseEntity<Object> updateRemarksAfterPTOHandler
	(
			@RequestBody UpdateForcedOutageRemarksDTO dto
	)
	{
		System.out.println("Controller entry ... updateRemarksAfterPTOHandler");
		
		int rowsAffected=0;
		ErrorResponse errorResponse=null;
		
		System.out.println("Service call from controller ...");
		rowsAffected=forcedOutageService.updateRemarksAfterPTO(dto);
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
	
	//Fetch element type (hardcoded)--used for mis custom report for transmission element(RM)
		@GetMapping("/getElementTypeMisTransmissionElement")
		public ResponseEntity<List<FetchElementTypeForcedOutageDTO>> getElementTypeMisTransmissionElement()
		{
			List<FetchElementTypeForcedOutageDTO> res=null;
			res=forcedOutageService.getElementTypeMisTransmissionElement();
			if(res.size()>0)
				return new ResponseEntity<>(res, HttpStatus.OK);
			else
				return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
		}
	
	//Fetch cancelled codes for all outages
	/*@GetMapping("/getListOfCancelledCodesOpr")
	public ResponseEntity<?> getListOfCancelledCodesHandler()
	{
		List<IssuedOutageCodesResponseDto> res=null;
		
		res=forcedOutageService.getListOfCancelledCodes();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
}
