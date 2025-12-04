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

import com.cdac.cb.dto.oracle.UpdateOutageReasonDTO;
import com.cdac.cb.dto.postgres.ApproveReclosureTripEventDTO;
import com.cdac.cb.dto.postgres.FetchElementTypeForcedOutageDTO;
import com.cdac.cb.dto.postgres.GetTrippingRemarksDTO;
import com.cdac.cb.dto.postgres.UpdateOtherLDCCodesDTO;
import com.cdac.cb.dto.postgres.AutoRecloserDTO;
import com.cdac.cb.dto.postgres.BetweenDatesDTO;
import com.cdac.cb.dto.postgres.ErrorResponse;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.model.postgres.AutoRecloserCase;
import com.cdac.cb.repository.postgres.AutoRecloserCaseRepo;
import com.cdac.cb.service.postgres.AutoRecloserCaseService;

@RestController
@RequestMapping("/operator")
public class AutoRecloserCaseController
{
	@Autowired
	private AutoRecloserCaseService arcService;
	
	@Autowired
	private AutoRecloserCaseRepo arcRepo;
	
	@Autowired
	private JwtUtil jwtUtil;
	
	//Get element type list (AC line)
	@GetMapping("/getElementTypeAutoReclosure")
	public ResponseEntity<List<FetchElementTypeForcedOutageDTO>> getElementTypeForcedOutageHandler()
	{
		List<FetchElementTypeForcedOutageDTO> res=null;
		res=arcService.getElementType();
		if(res.size()>0)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//View button API
	@GetMapping("/getSelectedReclosureDetails")
	public ResponseEntity<AutoRecloserCase> getSelectedReclosureDetailsHandler
	(@RequestParam Integer reclosureId)
	{
		AutoRecloserCase res=null;
		
		res=arcRepo.getSelectedReclosureDetailsRepo(reclosureId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Get list of pending reclosure events from stakeholder
	@GetMapping("/getListOfPendingReclosureEvents")
	public ResponseEntity<List<AutoRecloserCase>> getListOfPendingReclosureEventsHandler()
	{
		List<AutoRecloserCase> res=null;
		
		res=arcService.getListOfPendingReclosureEvents();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Select one event from the above list
	@GetMapping("/getSelectedReclosureEvent")
	public ResponseEntity<AutoRecloserCase> selectPendingReclosureEventHandler
	(@RequestParam Integer reclosureId)
	{
		AutoRecloserCase res=null;
		
		res=arcService.selectPendingReclosureEvent(reclosureId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Approve element tripping event
	@PutMapping("/approveReclosureEvent")
	public ResponseEntity<Boolean> approveReclosureEventHandler
	(@RequestHeader("Authorization") String token,
	@RequestBody ApproveReclosureTripEventDTO approveReclosureEventDTO)
	{
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		boolean approvalStatus=false;
		
		approvalStatus=arcService.approveReclosureEvent(approveReclosureEventDTO, username);
		
		if(approvalStatus==true)
			return new ResponseEntity<>(approvalStatus, HttpStatus.OK);
		else
			return new ResponseEntity<>(approvalStatus, HttpStatus.NOT_MODIFIED);
	}
	
	//Get reclosure remarks to be updated
	@GetMapping("/getReclosureRemarks")
	public ResponseEntity<GetTrippingRemarksDTO> getReclosureRemarksHandler(@RequestParam Integer arc_id)
	{
		GetTrippingRemarksDTO dto=null;
		
		dto=arcService.getReclosureRemarks(arc_id);
		
		if(dto!=null)
			return new ResponseEntity<>(dto, HttpStatus.OK);
		else
			return new ResponseEntity<>(dto, HttpStatus.NO_CONTENT);
	}
	
	//Update other ldc codes outage after code issue
	@PutMapping("/updateReclosureRemarks")
	public ResponseEntity<Integer> updateReclosureRemarksHandler(@RequestBody UpdateOutageReasonDTO dto)
	{
		System.out.println("Controller entry /updateReclosureRemarks ...");
		
		int rowsAffected=0;
		
		rowsAffected=arcService.updateReclosureRemarks(dto);
		
		System.out.println("Controller exit /updateReclosureRemarks ...");
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//History of approved element tripping events
	@GetMapping("/historyOfApprovedReclosureEvents")
	public ResponseEntity<List<AutoRecloserCase>> historyOfApprovedReclosureEventsHandler()
	{
		List<AutoRecloserCase> res=null;
		
		res=arcService.historyOfApprovedReclosureEvents();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//History of approved reclosure events between dates
	@PutMapping("/historyOfApprovedReclosureEventsDates")
	public ResponseEntity<List<AutoRecloserCase>> historyOfApprovedReclosureEventsDatesHandler
	(@RequestBody BetweenDatesDTO betweenDates)
	{
		List<AutoRecloserCase> res=null;
		
		res=arcService.historyOfApprovedReclosureEventsDates(betweenDates);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_MODIFIED);
	}
	
	//Select one event from the above list
	@GetMapping("/selectApprovedReclosureEvent")
	public ResponseEntity<AutoRecloserCase> selectApprovedReclosureEventHandler
	(@RequestParam Integer reclosureId)
	{
		AutoRecloserCase res=null;
		
		res=arcService.selectApprovedReclosureEvent(reclosureId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Get tripping and reclosure stats
	/*@GetMapping("/getTrippingReclosureStats")
	public ResponseEntity<?> getTrippingReclosureStatsHandler()
	{
		GetTrippingReclosureStatsDTO res=null;
		
		res=arcRepo.getTrippingReclosureStatsRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	@PostMapping("/saveautorecloser")
	public ResponseEntity<Boolean> saveAutoReclosureDetails(@RequestHeader("Authorization") String token,
	@RequestBody AutoRecloserDTO autoRecloserdto)
	{
		//Get currently logged-in username
		if (token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		boolean status=arcService.saveAutoRecloserDetails(autoRecloserdto, username);
		
		if(status)
			return new ResponseEntity<>(status, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(status, HttpStatus.NOT_MODIFIED);
	}
	
	//Soft-delete duplicate tripping/reclosure requests
	@PutMapping("/softDeleteTrippingOrReclosureRequest")
	public ResponseEntity<Object> softDeleteTrippingOrReclosureRequestHandler
	(@RequestParam Integer request_id, @RequestParam String outageType)
	{
		System.out.println("Entered controller ... /softDeleteTrippingOrReclosureRequest");
		
		int rowsAfftec=0;
		ErrorResponse errorResponse=null;
		
		System.out.println("now entering service ... softDeleteTrippingOrReclosureRequest");
		
		rowsAfftec=arcService.softDeleteTrippingOrReclosureRequest(request_id, outageType);
		
		System.out.println("Service call done, returning results to FE ...");
		
		if(rowsAfftec>0)
		{
			System.out.println("Success: "+rowsAfftec);
			return new ResponseEntity<>(rowsAfftec, HttpStatus.CREATED);
		}
		else
		{
			System.out.println("Failure: "+rowsAfftec);
			errorResponse=new ErrorResponse("Server error, please try after sometime.", rowsAfftec);
			return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	//Update other ldc codes
	@PutMapping("/updateOtherLDCCodes")
	public ResponseEntity<Integer> updateOtherLDCCodesHandler(@RequestBody UpdateOtherLDCCodesDTO dto)
	{
		int rowsAffected=0;
		
		rowsAffected=arcService.updateOtherLDCCodes(dto);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_FOUND);
	}
}
