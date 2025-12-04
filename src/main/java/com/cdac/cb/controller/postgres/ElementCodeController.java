package com.cdac.cb.controller.postgres;

import java.util.List;
import java.util.Set;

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

import com.cdac.cb.dto.postgres.BetweenDatesDTO;
import com.cdac.cb.dto.postgres.ElementcodeRequestDto;
import com.cdac.cb.dto.postgres.ErrorResponse;
import com.cdac.cb.dto.postgres.GetSharedRequestCodeRegistryDTO;
import com.cdac.cb.dto.postgres.InsertSharedCodesDTO;
import com.cdac.cb.dto.postgres.IssueElementCodeDTO;
import com.cdac.cb.dto.postgres.MultipleNonApprovedExecutionTimeDTO;
import com.cdac.cb.dto.postgres.UpdateNonApprovedExecutionTimeDTO;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.model.postgres.ElementCodeRequests;
import com.cdac.cb.service.postgres.ElementCodeService;

import lombok.extern.slf4j.Slf4j;
@Slf4j
@RestController
@RequestMapping(path="/operator")
public class ElementCodeController
{
	@Autowired
	ElementCodeService elementCodeService;
	
	@Autowired
	JwtUtil jwtutil;
	
	//Fetch element code requests from stakeholder
	@GetMapping("/fetchElementCodeRequestsFromStakholder") 
	public ResponseEntity<List<ElementCodeRequests>> fetchElementCodeRequestsFromStakholderHandler()
	{
		List<ElementCodeRequests> res=null;
		
		res=elementCodeService.fetchElementCodeRequestsFromStakholder();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Select one element code request from stakeholder
	@GetMapping("/selectElementCodeRequestsFromStakholder")
	public ResponseEntity<ElementCodeRequests> selectElementCodeRequestsFromStakholderHandler
	(@RequestParam Integer elementCodeRequestId)
	{
		ElementCodeRequests res=null;
		
		res=elementCodeService.selectElementCodeRequestsFromStakholder(elementCodeRequestId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Issue element code
	@PutMapping("/issueElementCode")
	public ResponseEntity<Integer> issueElementCodeHandler(@RequestBody IssueElementCodeDTO issueElementCode)
	{
		System.out.println("Controller entry ... /issueElementCode");
		
		int rowsAffected=0;
		
		rowsAffected=elementCodeService.issueElementCode(issueElementCode);
		
		System.out.println("Controller exit ... /issueElementCode");
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//View list of historical element code requests
	@GetMapping("/elementCodeIssuedHistoryList")
	public ResponseEntity<List<ElementCodeRequests>> elementCodeIssuedHistoryListHandler()
	{
		List<ElementCodeRequests> res=null;
		
		res=elementCodeService.elementCodeIssuedHistoryList();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//View list of historical element code requests between input dates
	@PutMapping("/elementCodeIssuedHistoryListBetweenDates")
	public ResponseEntity<List<ElementCodeRequests>> elementCodeIssuedHistoryListBetweenDatesHandler
	(@RequestBody BetweenDatesDTO betweenDates)
	{
		List<ElementCodeRequests> res=null;
		
		res=elementCodeService.elementCodeIssuedHistoryListBetweenDates(betweenDates);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Shared issued code with other Codebook users
	@PostMapping("/insertSharedCodes")
	public ResponseEntity<Object> insertSharedCodesHandler(@RequestBody InsertSharedCodesDTO insertSharedCodes)
	{
		int rowsAffected=0;
		ErrorResponse error=null;
		
		rowsAffected=elementCodeService.insertSharedCodes(insertSharedCodes);
		
		if(rowsAffected==1)//Success
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else if(rowsAffected==-1)//Insert failed, mail not sent
		{
			error=new ErrorResponse("Failure to issue code to new user and no mails are sent.", rowsAffected);
			return new ResponseEntity<>(error, HttpStatus.BAD_GATEWAY);
		}
		else if(rowsAffected==0)//Exception in service
		{
			error=new ErrorResponse("Application error occurred, please try again after sometime.", rowsAffected);
			return new ResponseEntity<>(error, HttpStatus.GATEWAY_TIMEOUT);
		}
		else//Any other environmental or application error
		{
			error=new ErrorResponse("Server error occurred, please try again after sometime.", rowsAffected);
			return new ResponseEntity<>(rowsAffected, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	//Get all the data inserted into the shared codes table
	@GetMapping("/getSharedRequestCodeRegistry")
	public ResponseEntity<List<GetSharedRequestCodeRegistryDTO>> getSharedRequestCodeRegistryHandler
	(@RequestParam Integer request_id)
	{
		List<GetSharedRequestCodeRegistryDTO> res=null;
		
		res=elementCodeService.getSharedRequestCodeRegistry(request_id);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Get list of all codes shared with various users for today
	/*@GetMapping("/getAllCodesSharedToday")
	public ResponseEntity<?> getAllCodesSharedTodayHandler()
	{
		List<GetSharedRequestCodeRegistryDTO> res=null;
		
		res=elementCodeService.getAllCodesSharedToday();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Get list of all codes shared with various users between dates
	/*@GetMapping("/getAllCodesSharedBetweenDates")
	public ResponseEntity<?> getAllCodesSharedBetweenDatesHandler(@RequestParam String fromDate,
			@RequestParam String toDate)
	{
		List<GetSharedRequestCodeRegistryDTO> res=null;
		
		res=elementCodeService.getAllCodesSharedBetweenDates(fromDate, toDate);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Get all users that are mapped with requesters and owners as per the required request id
	@GetMapping("/getOwnerRequesterAssociatedCBUsers")
	public ResponseEntity<Set<String>> getOwnerRequesterAssociatedCBUsersHandler(@RequestParam Integer request_id,
			@RequestParam String code_type)
	{
		Set<String> finalUsers=null;
		
		finalUsers=elementCodeService.getOwnerRequesterAssociatedCBUsers(request_id, code_type);
		
		if(finalUsers!=null)
			return new ResponseEntity<>(finalUsers, HttpStatus.OK);
		else
			return new ResponseEntity<>(finalUsers, HttpStatus.NOT_FOUND);
	}
	
	//View selected historical element code request
	@GetMapping("/getSelectedElementCodeIssuedHistory")
	public ResponseEntity<ElementCodeRequests> getSelectedElementCodeIssuedHistoryHandler
	(@RequestParam Integer elementCodeRequestId)
	{
		ElementCodeRequests res=null;
		
		res=elementCodeService.getSelectedElementCodeIssuedHistory(elementCodeRequestId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//single exe time
	@PutMapping("/singleExeTimeElementCode")
	public ResponseEntity<Integer> singleExeTimeElementCodeHandler
	(
			@RequestBody UpdateNonApprovedExecutionTimeDTO dto
	)
	{
		int rowsAffected=0;
		
		rowsAffected=elementCodeService.singleExeTimeElementCode(dto);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Update multiple element code execution timings at once
	@PutMapping(value="/multipleElementCodeExecutionTimeOpr")
	public ResponseEntity<Integer> multipleElementCodeExecutionTimeHandler
	(@RequestBody MultipleNonApprovedExecutionTimeDTO multipleExecutionDto)
	{
		int rowsAffected=0;
		
		rowsAffected=elementCodeService.multipleElementCodeExecutionTime(multipleExecutionDto); 
	
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Cancel element code
	@PutMapping("/cancelElementCode")
	public ResponseEntity<Integer> cancelElementCodeHandler(@RequestParam Integer element_code_request_id)
	{
		int rowsAffected=0;
		
		rowsAffected=elementCodeService.cancelElementCode(element_code_request_id);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Deny element code request
	@PutMapping("/denyElementCodeRequest")
	public ResponseEntity<Integer> denyElementCodeRequestHandler(@RequestParam Integer element_code_request_id)
	{
		int rowsAffected=0;
		
		rowsAffected=elementCodeService.denyElementCodeRequest(element_code_request_id);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	@PostMapping("/saveElementcoderequest")
	public ResponseEntity<String> saveElementCodeRequest(@RequestHeader("Authorization") String token,
	@RequestBody ElementcodeRequestDto elementcodeRequestDto)
	{
		log.info("data received to save:{}",elementcodeRequestDto);
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtutil.getUsernameFromToken(token);
		System.out.println("UserName= "+username);
		return elementCodeService.SavedEmlementCodeRequest(elementcodeRequestDto,username);
	}
}
