package com.cdac.cb.controller.postgres;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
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

import com.cdac.cb.dto.postgres.AtcViolationMessageDto;
import com.cdac.cb.dto.postgres.BetweenDatesDTO;
import com.cdac.cb.dto.postgres.ErrorResponse;
import com.cdac.cb.dto.postgres.FetchGenericCodeReasonDTO;
import com.cdac.cb.dto.postgres.GetAllRequestsToAskConentDTO;
import com.cdac.cb.dto.postgres.GetOwnerUserRegionNameListDTO;
import com.cdac.cb.dto.postgres.GetRemainingOptionalRemarksDTO;
import com.cdac.cb.dto.postgres.InsertOptionalRemarksDTO;
import com.cdac.cb.dto.postgres.MultipleNonApprovedExecutionTimeDTO;
import com.cdac.cb.dto.postgres.UpdateNonApprovedExecutionTimeDTO;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.model.postgres.GenericCodeRequests;
import com.cdac.cb.repository.postgres.GenericCodeRepo;
import com.cdac.cb.service.postgres.GenericCodeService;

@RestController
@RequestMapping(path="/operator")
public class GenericCodeController
{
	@Autowired
	GenericCodeService gcService;
	
	@Autowired
	GenericCodeRepo gcRepo;
	
	@Autowired
	JwtUtil jwtUtil;
	
	//Fetch username list to whom generic code instruction is to be issued
	@GetMapping("/fetchGenericCodeStakeholderName")
	public ResponseEntity<List<GetOwnerUserRegionNameListDTO>> fetchGenericCodeStakeholderNameHandler()
	{
		List<GetOwnerUserRegionNameListDTO> res=null;
		
		res=gcService.fetchGenericCodeStakeholderName();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Fetch reason for which generic code is being issued
	@GetMapping("/fetchGenericCodeReason")
	public ResponseEntity<List<FetchGenericCodeReasonDTO>> fetchGenericCodeReasonHandler()
	{
		List<FetchGenericCodeReasonDTO> res=null;
		
		res=gcService.fetchGenericCodeReason();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Issue new generic code
	@PostMapping("/issueNewGenericCode")
	public ResponseEntity<Integer> issueNewGenericCodeHandler(@RequestHeader("Authorization") String token,
			@RequestParam int issuedToId,
			@RequestParam int gcReasonId,
			@RequestParam(required=false, defaultValue="0") int entityId,
			@RequestParam String elementType,
			@RequestParam(required=false, defaultValue="0") int elementId,
			@RequestParam String elementName,
			@RequestParam(required=false) MultipartFile gcFile,
			@RequestParam String operatorRemarks,
			@RequestParam String otherLDCCodes)
	{
		System.out.println("Entered controller /issueNewGenericCode ...");
		
		//Get currently logged-in username to identify who has issued the code
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		int affectedRows=0;
		
		affectedRows=gcService.issueNewGenericCode(username, issuedToId, gcReasonId, entityId, elementType, elementId,
		elementName, gcFile, operatorRemarks, otherLDCCodes);
		
		System.out.println("Exiting controller /issueNewGenericCode ...");
		
		if(affectedRows>0)
			return new ResponseEntity<>(affectedRows, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(affectedRows, HttpStatus.NOT_MODIFIED);
	}
	
	//View list of historically issued generic codes
	@GetMapping("/viewHistoricGenericCodes")
	public ResponseEntity<List<GenericCodeRequests>> viewHistoricGenericCodesHandler()
	{
		List<GenericCodeRequests> res=null;
		
		res=gcService.viewHistoricGenericCodes();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//View list of historically issued generic codes
	@PutMapping("/viewHistoricGenericCodesBetweenDates")
	public ResponseEntity<List<GenericCodeRequests>> viewHistoricGenericCodesBetweenDatesHandler
	(@RequestBody BetweenDatesDTO betweenDates)
	{
		List<GenericCodeRequests> res=null;
		
		res=gcService.viewHistoricGenericCodesBetweenDates(betweenDates);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Generic code first table
	@GetMapping("/firstTableGenericRequest")
	public ResponseEntity<List<GenericCodeRequests>> firstTableGenericRequestHandler()
	{
		List<GenericCodeRequests> res=null;
		
		res=gcRepo.firstTableGenericRequestRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//View selected generic code entry
	@GetMapping("/viewSelectedGenericCode")
	public ResponseEntity<GenericCodeRequests> viewSelectedGenericCodeHandler
	(@RequestParam Integer genericRequestId)
	{
		GenericCodeRequests res=null;
		
		res=gcService.viewSelectedGenericCode(genericRequestId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Download file
	/*@GetMapping("/downloadGCFile")
	public ResponseEntity<?> downloadGCFileHandler(@RequestParam Integer genericRequestId)
	{
		HttpHeaders headers=new HttpHeaders();
		
		byte[] gcFile=gcService.downloadGCFile(genericRequestId);
		headers.add("Content-Disposition", "attachment; filename=genericCodeLetter.pdf");
		
		if(gcFile!=null)
			return new ResponseEntity<>(gcFile, headers, HttpStatus.OK);
		else
			return new ResponseEntity<>(headers, HttpStatus.NO_CONTENT);
	}*/
	
	//Update single generic code exe time
	@PutMapping("/updateSingleGenericExeTimeOpr")
	public ResponseEntity<Object> updateSingleGenericExeTimeHandler
	(@RequestBody UpdateNonApprovedExecutionTimeDTO updateNonApprovedExecutionTime)
	{
		int rowsAffected=0;
		ErrorResponse error=null;
		
		System.out.println("Generic code controller /updateSingleGenericExeTime ...");
		rowsAffected=gcService.updateSingleGenericExeTime(updateNonApprovedExecutionTime);
		System.out.println("Time update done, returning result to FE ...");
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else if(rowsAffected==-1)
		{
			error=new ErrorResponse("Code execution time should be between issue time and current time.", rowsAffected);
			return new ResponseEntity<>(error, HttpStatus.NOT_IMPLEMENTED);
		}
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Update multiple generic code execution timings at once
	@PutMapping(value="/multipleGenericCodeExecutionTimeOpr")
	public ResponseEntity<Integer> multipleGenericCodeExecutionTimeHandler
	(@RequestBody MultipleNonApprovedExecutionTimeDTO multipleExecutionDto)
	{
		int rowsAffected=0;
		
		rowsAffected=gcService.multipleGenericCodeExecutionTime(multipleExecutionDto); 
	
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//issue generic code against a request OP
	@PutMapping("/issueGenericCodeForSTRequest")
	public ResponseEntity<Integer> issueGenericCodeForSTRequestHandler
	(
			@RequestParam int gcReasonId,
			@RequestParam(required=false) MultipartFile gcFile,
			@RequestParam String operatorRemarks,
			@RequestParam String otherLDCCodes,
			@RequestParam Integer genericCodeId,
			@RequestHeader("Authorization") String token
	)
	{
		System.out.println("Entered controller /issueGenericCodeForSTRequest ...");
		
		//Get currently logged-in username to identify who has issued the code
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		int affectedRows=0;
		
		affectedRows=gcService.issueGenericCodeForSTRequest(username, gcReasonId, 
		gcFile, operatorRemarks, otherLDCCodes, genericCodeId);
		
		System.out.println("Exiting controller /issueGenericCodeForSTRequest ...");
		
		if(affectedRows>0)
			return new ResponseEntity<>(affectedRows, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(affectedRows, HttpStatus.NOT_MODIFIED);
	}
	
	//deny generic code request OP
	@PutMapping("/denyGenericCodeRequest")
	public ResponseEntity<Integer> denyGenericCodeRequest
	(
			@RequestParam Integer generic_request_id,
			@RequestParam String denied_remarks
	)
	{
		int rowsAffected=0;
		
		rowsAffected=gcRepo.denyGenericCodeRequestRepo(denied_remarks, generic_request_id);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	//View today's issued codes
	/*@GetMapping("/viewTodaysIssuedCodesOpr")
	public ResponseEntity<?> viewTodaysIssuedCodesHandler()
	{
		System.out.println("Inside controller ... /viewTodaysIssuedCodesOpr");
		
		List<IssuedOutageCodesResponseDto> res=null;
		
		System.out.println("Fetching today's issued codes ...");
		res=gcRepo.viewTodaysIssuedCodesRepo();
		System.out.println("Fetching oepration done for today's issued codes, returning results to FE ...");
		
		if(res!=null)
		{
			System.out.println("Found today's issued codes ...");
			return new ResponseEntity<>(res, HttpStatus.OK);
		}
		else
		{
			System.out.println("No issued codes for today ...");
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
		}
	}*/
	
	//View all outage and revival requests eligible for asking consent
	@GetMapping("/getAllRequestsToAskConent")
	public ResponseEntity<List<GetAllRequestsToAskConentDTO>> getAllRequestsToAskConentHandler()
	{
		List<GetAllRequestsToAskConentDTO> res=null;
		
		res=gcRepo.getAllRequestsToAskConentRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Cancel generic code
	@PutMapping("/cancelGenericCode")
	public ResponseEntity<Integer> cancelGenericCodeHandler
	(
			@RequestParam Integer generic_code_request_id
			//@RequestParam String cancel_op_remarks
	)
	{
		int rowsAffected=0;
		
		rowsAffected=gcRepo.cancelGenericCodeRepo(generic_code_request_id);
		//cancel_op_remarks
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	@GetMapping("/fetchOptionalRemarks")
	//Get the list of all the optional remarks entered by ST and OP
	public ResponseEntity<List<GetRemainingOptionalRemarksDTO>> fetchOptionalRemarksHandler
	(@RequestParam Integer request_id)
	{
		List<GetRemainingOptionalRemarksDTO> getRemainingOptionalRemarks=null;
		
		getRemainingOptionalRemarks=gcService.fetchOptionalRemarks(request_id);
		
		if(getRemainingOptionalRemarks!=null)
			return new ResponseEntity<>(getRemainingOptionalRemarks, HttpStatus.OK);
		else
			return new ResponseEntity<>(getRemainingOptionalRemarks, HttpStatus.NO_CONTENT);
	}
	
	@PutMapping("/insertOptionalRemarks")
	public ResponseEntity<Integer> insertOptionalRemarksHandler(@RequestHeader("Authorization") String token,
			@RequestBody InsertOptionalRemarksDTO insertOptionalRemarks)
	{
		//Get currently logged-in username to identify who has issued the code
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		int rowsAffected=0;
		
		rowsAffected=gcService.insertOptionalRemarks(insertOptionalRemarks, username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	//ATC Violation Message report controller(RM)
	@GetMapping("/atcViolationReport")
	public ResponseEntity<?> getAtcViolations(@RequestParam("month") int month) {
	    try {
	        List<Object[]> rawResults = gcService.getAtcViolationCountsByMonth(month);

	        List<AtcViolationMessageDto> violations = rawResults.stream()
	            .map(row -> new AtcViolationMessageDto(
	                row[0] != null ? row[0].toString() : null,
	                row[1] != null ? ((Number) row[1]).longValue() : 0L
	            ))
	            .collect(Collectors.toList());

	        if (violations.isEmpty()) {
	            return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No ATC violations found.");
	        }

	        return ResponseEntity.ok(violations);
	    } catch (DataAccessException dae) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	            .body("Database access error: " + dae.getMostSpecificCause().getMessage());
	    } catch (Exception ex) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	            .body("Unexpected error: " + ex.getMessage());
	    }
	}

}
