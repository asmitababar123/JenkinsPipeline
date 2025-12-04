package com.cdac.cb.controller.postgres;

import java.util.List;
import java.util.Map;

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
import com.cdac.cb.dto.postgres.BetweenDatesDTO;
import com.cdac.cb.dto.postgres.ElementTripDTO;
import com.cdac.cb.dto.postgres.ErrorResponse;
import com.cdac.cb.dto.postgres.GetTrippingRemarksDTO;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.model.postgres.ElementTripDetails;
import com.cdac.cb.repository.postgres.ElementTripRepo;
import com.cdac.cb.service.postgres.ElementTripService;

@RestController
@RequestMapping(path="/operator")
public class ElementTripController
{
	@Autowired
	private ElementTripService elementTripService;
	
	@Autowired
	private ElementTripRepo elementTripRepo;
	
	@Autowired
	private JwtUtil jwtUtil;
	
	//Get list of tripping and reclosure records for operator homepage
	/*@GetMapping("/forcedOutageOperatorHomepage")
	public ResponseEntity<?> forcedOutageOperatorHomepageHandler()
	{
		List<FetchForcedOutageOperatorHomeTableDTO> res=null;
		
		res=elementTripRepo.forcedOutageOperatorHomepageTableRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Get selected tripping or reclosure record details for operator homepage
	/*@GetMapping("/forcedOutageOperatorHomepageTableViewButton")
	public ResponseEntity<?> forcedOutageOperatorHomepageTableViewButtonHandler(@RequestParam Integer requestId)
	{
		FetchForcedOutageOperatorHomeTableDTO res=null;
		
		res=elementTripRepo.forcedOutageOperatorHomepageTableViewButtonRepo(requestId);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}*/
	
	//Fetch the list of all pending element tripping events that are not marked as out
	@GetMapping("/getListOfPendingElementTripEvents")
	public ResponseEntity<List<ElementTripDetails>> getListOfElementTripEventsHandler()
	{
		List<ElementTripDetails> res=null;
		
		res=elementTripService.getListOfElementTripEvents();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Get the remaining element trip events that are marked as out
	@GetMapping("/listOfElementTripEventsForRevival")
	public ResponseEntity<List<ElementTripDetails>> listOfElementTripEventsForRevivalHandler()
	{
		List<ElementTripDetails> res=null;
		
		res=elementTripRepo.listOfElementTripEventsForRevivalRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Get the remaining element trip events that are marked as out between input dates
	@PutMapping("/listOfElementTripEventsBetweenDates")
	public ResponseEntity<List<ElementTripDetails>> listOfElementTripEventsBetweenDatesHandler
	(@RequestBody BetweenDatesDTO betweenDates)
	{
		List<ElementTripDetails> res=null;
		
		res=elementTripService.listOfElementTripEventsBetweenDates(betweenDates);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_MODIFIED);
	}
	
	//Select one event from the above list
	@GetMapping("/getSelectedElementTripEvent")
	public ResponseEntity<ElementTripDetails> selectElementTripEventHandler
	(@RequestParam Integer tripEventID)
	{
		ElementTripDetails res=null;
		
		res=elementTripService.selectElementTripEvent(tripEventID);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	//Approve element tripping event and push to oracle that element is out
	@PutMapping("/approveElementTrippingEvent")
	public ResponseEntity<Object> approveElementTrippingEventHandler
	(@RequestHeader("Authorization") String token, @RequestBody
	ApproveReclosureTripEventDTO approveReclosureTripEventDTO)
	{
		//Fetch username from JWT whose ID is to be inserted into Oracle. 
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		ErrorResponse errorResponse=null;
		
		int rowsAffected=0;
		
		rowsAffected=elementTripService.approveElementTrippingEvent(approveReclosureTripEventDTO, username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else if(rowsAffected==-1)
		{
			errorResponse=new ErrorResponse("Future timing values not allowed for element trip time.", rowsAffected);
			return new ResponseEntity<>(errorResponse, HttpStatus.NOT_IMPLEMENTED);
		}
		else if(rowsAffected==-2)
		{
			errorResponse=new ErrorResponse("Element is already out.", rowsAffected);
			return new ResponseEntity<>(errorResponse, HttpStatus.NOT_EXTENDED);
		}
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	//Get element tripping remarks to push to oracle
	@GetMapping("/getTrippingRemarks")
	public ResponseEntity<GetTrippingRemarksDTO> getTrippingRemarksHandler(@RequestParam Integer element_trip_event_id)
	{
		GetTrippingRemarksDTO dto=null;
		
		dto=elementTripService.getTrippingRemarks(element_trip_event_id);
		
		if(dto!=null)
			return new ResponseEntity<>(dto, HttpStatus.OK);
		else
			return new ResponseEntity<>(dto, HttpStatus.NO_CONTENT);
	}
	
	/*Update requester_remarks, operator_remarks in gridindia.element_tripping_details in PostgreSQL
	 * and update REASON in REPORTING_WEB_UI_UAT.OUTAGE_REASON in Oracle.
	 */
	@PutMapping("/updateTrippingOutageReason")
	public ResponseEntity<Integer> updateTrippingOutageReasonHandler(@RequestBody UpdateOutageReasonDTO dto)
	{
		System.out.println("Controller entry /updateTrippingOutageReason");
		
		int rowsAffected=0;
		
		rowsAffected=elementTripService.updateTrippingOutageReason(dto);
		
		System.out.println("Controller exit /updateTrippingOutageReason");
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Get the list of users from whom consent is to be taken for revival of tripped elements
	/*@GetMapping("/fetchConsentEntitiesForTrippingRevival")
	public ResponseEntity<?> fetchConsentEntitiesForTrippingRevivalHandler(@RequestParam Integer tripEventId)
	{
		List<GetConsentEntitiesDTO> listStakeHolders=null;
		
		listStakeHolders=elementTripService.fetchConsentEntitiesForTrippingRevival(tripEventId);
		
		if(listStakeHolders.size()>0)
			return new ResponseEntity<>(listStakeHolders, HttpStatus.OK);
		else
			return new ResponseEntity<>(listStakeHolders, HttpStatus.NO_CONTENT);
	}*/
	
	//Ask consent before tripping revival
	/*@PostMapping("/askRevivalConsentTripping")
	public ResponseEntity<?> askRevivalConsentTrippingHandler(@RequestHeader("Authorization") String token, @RequestBody
	AskRevivalConsentTrippingDTO askRevivalConsentTrippingDTO)
	{
		//Fetch username to identify who has asked the consent
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		int rowsAffected=0;
		
		rowsAffected=elementTripService.askRevivalConsentFromSelectedEntities(askRevivalConsentTrippingDTO, username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}*/
	
	//Fetch consent comments given by stakeholders, method used from emergency outage controller.
	
	//Issue revival code
	/*@PutMapping("/issueTrippingRevivalCode")
	public ResponseEntity<?> issueTrippingRevivalCodeHandler(@RequestBody CommonIssueCodeDTO issueTrippingRevival)
	{
		int rowsAffected=0;
		
		rowsAffected=elementTripService.issueTrippingRevivalCode(issueTrippingRevival);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}*/
	
	/*Deny revival
	 * Once revival is denied, the tripping outage record will be available for new revival request at stakeholder.
	 */
	/*@PutMapping("/denyTrippingRevival")
	public ResponseEntity<?> denyTrippingRevivalHandler(@RequestParam Integer tripEventID)
	{
		int rowsAffected=0;
		
		rowsAffected=elementTripService.denyTrippingRevival(tripEventID);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}*/
	
	/*Approve revival code cancellation request from stakeholder.
	 * Once code is cancelled, the tripping outage record will be available for new revival request at stakeholder.
	 * Only those revival codes can be cancelled whose execution time is never entered by operator or stakeholder. 
	 */
	/*@PutMapping("/cancelTrippingRevival")
	public ResponseEntity<?> cancelTrippingRevivalHandler(@RequestParam Integer tripEventID)
	{
		int rowsAffected=0;
		
		rowsAffected=elementTripService.cancelTrippingRevival(tripEventID);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}*/
	
	//Deny revival code cancellation, tripping revival request will be available for adding execution time
	/*@PutMapping("/denyCancellationTrippingRevival")
	public ResponseEntity<?> denyCancellationTrippingRevival(@RequestParam Integer tripEventID)
	{
		int rowsAffected=0;
		
		rowsAffected=elementTripService.denyCancellationTrippingRevival(tripEventID);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}*/
	
	//Add or update execution time and push to oracle that the element is revived
	/*@PutMapping("/trippingRevivalExecutionTime")
	public ResponseEntity<?> trippingRevivalExecutionTimeHandler(@RequestBody UpdateTrippingRevivalExeTimeDTO
	updateTrippingRevivalExeTimeDTO)
	{
		boolean rowsAffected=false;
		
		rowsAffected=elementTripService.trippingRevivalExecutionTime(updateTrippingRevivalExeTimeDTO);
		
		if(rowsAffected==true)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Update multiple element trip revival code execution timings at once
	@PutMapping(value="/multipleElementTrippingRevivalCodeExecutionTimeOpr")
	public ResponseEntity<?> multipleElementTrippingRevivalCodeExecutionTimeHandler(@RequestHeader("Authorization") String
	token, @RequestBody MultipleNonApprovedExecutionTimeDTO multipleExecutionRevivalDto)
	{
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);	
		
		int res=elementTripService.multipleElementTrippingRevivalCodeExecutionTime(multipleExecutionRevivalDto, username); 
	
		if(res>0)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_MODIFIED);
	}*/
	
	@PostMapping("/saveelmenttripdetails")
	public ResponseEntity<?> saveElementTripDetailsHandler(@RequestHeader("Authorization") String token,
	@RequestBody ElementTripDTO elementTripDTO)
	{
		//Get currently logged-in username
		if (token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("Currently logged-in username: "+username);
		
		int rowsAffected=0;
		ErrorResponse errorResponse=null;
		
		rowsAffected=elementTripService.saveElementTripDetails(elementTripDTO, username);
		
		switch(rowsAffected)
		{
			/*case 2:
				return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);*/
			
			case 1:
				return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
				/*errorResponse=new ErrorResponse("CodeBook PostgreSQL DB success.\nOracle DB failure.", rowsAffected);
				return new ResponseEntity<>(errorResponse, HttpStatus.NOT_MODIFIED);*/
			
			case 0:
				errorResponse=new ErrorResponse("Application error occurred, please try again after sometime.", rowsAffected);
				return new ResponseEntity<>(errorResponse, HttpStatus.GATEWAY_TIMEOUT);
			
			case -1:
				errorResponse=new ErrorResponse("Element trip time should be past and expected revival time should be future.", rowsAffected);
				return new ResponseEntity<>(errorResponse, HttpStatus.NOT_EXTENDED);
			
			case -2:
				errorResponse=new ErrorResponse("Element is already out.", rowsAffected);
				return new ResponseEntity<>(errorResponse, HttpStatus.INSUFFICIENT_STORAGE);
			
			default:
				return new ResponseEntity<>(rowsAffected, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	

	//controller for quarterly tripping details(RM)
		 @GetMapping("/quaterlyTrippingDetails")
		    public ResponseEntity<?> getTripSummaryByShift(@RequestParam String quarter) {
		        try {
		            List<Map<String, Object>> summary = elementTripService.getTripSummaryByQuarter(quarter);
		            return ResponseEntity.ok(summary);
		        } catch (IllegalArgumentException ex) {
		            // Invalid shift format like "Q5-2025"
		            return ResponseEntity
		                    .badRequest()
		                    .body("Invalid shift value. Please provide in format Q1-YYYY to Q4-YYYY. Example: Q2-2025");
		        } catch (Exception ex) {
		            // Internal server error
		            return ResponseEntity
		                    .internalServerError()
		                    .body("An error occurred while processing the request. Please try again later.");
		        }
		    }
		
		
}
