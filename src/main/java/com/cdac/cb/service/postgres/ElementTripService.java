package com.cdac.cb.service.postgres;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdac.cb.dto.oracle.FetchOwnersForcedEmergencyDTO;
import com.cdac.cb.dto.oracle.OracleVerificationForIssueCodeDto;
import com.cdac.cb.dto.oracle.UpdateOutageReasonDTO;
import com.cdac.cb.dto.postgres.ApproveReclosureTripEventDTO;
import com.cdac.cb.dto.postgres.BetweenDatesDTO;
import com.cdac.cb.dto.postgres.ElementTripDTO;
import com.cdac.cb.dto.postgres.GetElementIDTypeForConsentDTO;
import com.cdac.cb.dto.postgres.GetTrippingRemarksDTO;
import com.cdac.cb.model.postgres.ElementTripDetails;
import com.cdac.cb.repository.postgres.AutoRecloserCaseRepo;
import com.cdac.cb.repository.postgres.ElementTripRepo;
import com.cdac.cb.repository.postgres.EmergencyOutageRepo;
import com.cdac.cb.service.oracle.AutoReclosureOracleService;
import com.cdac.cb.service.oracle.ElementTrippingOracleService;
import com.cdac.cb.service.oracle.EmergencyOracleService;

import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
public class ElementTripService
{
	@Autowired
	private ElementTripRepo elementTripRepo;
	
	@Autowired
	private ElementTrippingOracleService elementTrippingOracleService;
	
	@Autowired
	private EmergencyOracleService emergencyOracleService;
	
	@Autowired
	private EmergencyOutageRepo emergencyOutageRepo;
	
	@Autowired
	private GeneralMailService generalMailService;
		
	@Autowired
	private AutoRecloserCaseRepo autoRecloserCaseRepo;
	
	@Autowired
	private AutoReclosureOracleService autoReclosureOracleService;
	
	//Fetch the list of all pending element tripping events that are not marked as out
	public List<ElementTripDetails> getListOfElementTripEvents()
	{
		List<ElementTripDetails> res=null;
		
		try
		{
			res=elementTripRepo.getListOfElementTripEventsRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in getListOfPendingElementTripEvents ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Get the remaining element trip events that are marked as out between input dates
	public List<ElementTripDetails> listOfElementTripEventsBetweenDates(BetweenDatesDTO betweenDates)
	{
		List<ElementTripDetails> res=null;
		String strFromDate=betweenDates.getFromDate();
		String strToDate=betweenDates.getToDate();
		DateTimeFormatter format=DateTimeFormatter.ofPattern("yyyy-MM-dd");
		LocalDate fromDate=LocalDate.parse(strFromDate, format);
		LocalDate toDate=LocalDate.parse(strToDate, format);
		
		try
		{
			res=elementTripRepo.listOfElementTripEventsBetweenDatesRepo(fromDate, toDate);
		}
		catch(Exception e)
		{
			System.out.println("Exception in listOfElementTripEventsBetweenDates ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Select one event from the above list
	public ElementTripDetails selectElementTripEvent(Integer tripEventID)
	{
		ElementTripDetails res=null;
		
		try
		{
			res=elementTripRepo.selectElementTripEventRepo(tripEventID);
		}
		catch(Exception e)
		{
			System.out.println("Exception in approveElementTrippingEvent ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Approve element tripping event and push to oracle that element is out
	public int approveElementTrippingEvent(ApproveReclosureTripEventDTO approveReclosureTripEventDTO, String username)
	{
		int rowsAffectedPG=0, approvalStatus=0;
		List<OracleVerificationForIssueCodeDto> res=null;
		String elementName=null;
		boolean oraclePushStatus=false;
		Integer tripEventID=approveReclosureTripEventDTO.getReclosureId();
		String operatorRemarks=approveReclosureTripEventDTO.getComment();
		String strElementTripTime=approveReclosureTripEventDTO.getElementTripTime();
		DateTimeFormatter format1=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		LocalDateTime elementTripTime=LocalDateTime.parse(strElementTripTime, format1);
		String tripTimeForMail=null;
		elementName=elementTripRepo.getElementNameFromTripEventIdRepo(tripEventID);
		String requesterRemarks=approveReclosureTripEventDTO.getRequesterRemarks();
		
		//Check if element is already out ...
		res=emergencyOracleService.checkElementOutageStatusEmergencyInReportingDB(elementName);
		
		String emailSubject=null, emailBody=null;
		//String mailSub1="Element trip intimation ID: ", mailSub2=" Element name: ";
		String mailSub1="Element tripping for ", mailSub2=" issued at ";
		String mailBody1="Element name: ", mailBody2="\n"+"Element trip intimation ID: ", mailBody3="\n"+"Trip timing: ";
		List<String> sendToList=new ArrayList<>();
		List<String> result=new ArrayList<>();
		List<Integer> ownerIdList=new ArrayList<>();
		GetElementIDTypeForConsentDTO dtoElementList=null;
		List<FetchOwnersForcedEmergencyDTO> dtoOwnerList=null;
		StringBuilder allRemarksBuilder=new StringBuilder();
		
		if(res.size()==0)
		{
			if(elementTripTime.isBefore(LocalDateTime.now()))
			{
				//Get element type and element id to find element owner list
				dtoElementList=elementTripRepo.getElementTypeId(tripEventID);
				
				//Get associated owners
				dtoOwnerList=emergencyOracleService.fetchOwnersForcedEmergencyElement
						(
								dtoElementList.getElement_id(),
								dtoElementList.getElement_type()
						);
				
				for(FetchOwnersForcedEmergencyDTO dto:dtoOwnerList)
					ownerIdList.add(dto.getId());
				
				//Get email of CB users mapped with owners of currently selected auto-reclosure id
				sendToList=autoRecloserCaseRepo.getEmailOfAssociatedUsersRepo(ownerIdList);
				sendToList.add("wrldccodebook@grid-india.in");
				
				try
				{
					rowsAffectedPG=elementTripRepo.approveElementTrippingEventRepo
							(
									tripEventID,
									operatorRemarks,
									elementTripTime,
									requesterRemarks
							);
					
					GetTrippingRemarksDTO remarks=elementTripRepo.getTrippingRemarksRepo(tripEventID);
					
					if(remarks.getRequester_remarks()!=null)
						allRemarksBuilder.append(remarks.getRequester_remarks());
					if(remarks.getOperator_remarks()!=null)
						allRemarksBuilder.append(remarks.getOperator_remarks());
					//System.out.println(remarks.getOperator_remarks());
					//System.out.println(allRemarksBuilder);
					
					String allRemarks=allRemarksBuilder.toString();
					System.out.println("OUTAGE_REASON push to oracle: "+allRemarks);
					
					oraclePushStatus=elementTrippingOracleService.pushOracleTrippingOutage
							(
									tripEventID,
									username,
									allRemarks
							);
					
					//Concatenate arc_id and element_name for mail subject
					tripTimeForMail=elementTripRepo.getTrippingApprovalTime(tripEventID);
					tripTimeForMail=tripTimeForMail.substring(11, 16);
					mailSub1=mailSub1+elementName;
					mailSub2=mailSub2+tripTimeForMail+" hours";
					
					//Concatenate arc_id, element_name and element_trip_time for mail body
					mailBody1=mailBody1+elementName;
					mailBody2=mailBody2+tripEventID;
					mailBody3=mailBody3+strElementTripTime;
					
					//Create final mail subject and body
					emailSubject=mailSub1+mailSub2;
					emailBody=mailBody1+mailBody2+mailBody3;
									
					System.out.println("Data to be sent over mail ...");
					System.out.println("emailSubject: "+emailSubject);
					System.out.println("emailBody: "+emailBody);
					System.out.println("sendToList:\n"+sendToList.toString());
					
					//Try to send mail
					result=generalMailService.emailService(emailSubject, emailBody, sendToList);
					System.out.println(result);
					System.out.println("Email sent successfully for tripping ID: "+tripEventID);
				}
				catch(Exception e)
				{
					System.out.println("Exception in approveElementTrippingEvent ...");
					e.printStackTrace();
				}
			}
			else
			{
				System.out.println("Future timing values not allowed for element trip time ...");
				return -1;
			}
		}
		else
		{
			System.out.println(elementName+" is already out ...");
			return -2;
		}
		
		//If update in PostgreSQL and insert in Oracle are successful, then return 1, else 0.
		if(rowsAffectedPG==1 && oraclePushStatus==true)
			approvalStatus=1;
		
		return approvalStatus;
	}
	
	//Get element tripping remarks to change until revival is pushed to Oracle through Forced outage
	public GetTrippingRemarksDTO getTrippingRemarks(Integer element_trip_event_id)
	{
		GetTrippingRemarksDTO dto=null;
		
		try
		{
			dto=elementTripRepo.getTrippingRemarksRepo(element_trip_event_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in getTrippingRemarks ...");
			e.printStackTrace();
		}
		
		return dto;
	}
	
	/*Update requester_remarks, operator_remarks in gridindia.element_tripping_details in PostgreSQL
	 * and update REASON in REPORTING_WEB_UI_UAT.OUTAGE_REASON in Oracle.
	 */
	public int updateTrippingOutageReason(UpdateOutageReasonDTO dto)
	{
		System.out.println("Service entry updateTrippingOutageReason ...");
		
		int rowsAffected=0;
		StringBuilder oracleReasonBuilder=new StringBuilder();
		String oracleReason=null;
		Long id=dto.getOracle_record_id();
		String operator_remarks=dto.getOperator_remarks();
		String requester_remarks=dto.getRequester_remarks();
		Integer element_trip_event_id=dto.getPg_record_id();
		
		try
		{
			System.out.println("operator_remarks: "+operator_remarks);
			System.out.println("requester_remarks: "+requester_remarks);
			System.out.println("Now appending both remarks ...");
			if(operator_remarks!=null)
				oracleReasonBuilder.append(requester_remarks);
			if(requester_remarks!=null)
				oracleReasonBuilder.append(operator_remarks);
			oracleReason=oracleReasonBuilder.toString();
			
			System.out.println("element_trip_event_id: "+element_trip_event_id);
			System.out.println("Now updating in PostgreSQL ...");
			elementTripRepo.updateTrippingRemarksRepo(requester_remarks, operator_remarks, element_trip_event_id);
			rowsAffected++;
			System.out.println("Successfully updated in PostgreSQL ...");
			
			if(rowsAffected>0)
			{
				System.out.println("id: "+id);
				System.out.println("oracleReason: "+oracleReason);
				autoReclosureOracleService.updateOutageReason(id, oracleReason);
				rowsAffected++;
			}
			else
				System.out.println("Aborted Oracle update because update in PostgreSQL failed.");
		}
		catch(Exception e)
		{
			System.out.println("Exception in updateTrippingOutageReason ...");
			e.printStackTrace();
		}
		
		System.out.println("Service exit updateTrippingOutageReason ...");
		
		return rowsAffected;
	}
	
	//Get the list of users from whom consent is to be taken for revival of tripped elements
	/*public List<GetConsentEntitiesDTO> fetchConsentEntitiesForTrippingRevival(Integer tripEventId)
	{
		List<GetConsentEntitiesDTO> listStakeHolder=null;
		int requesterId=elementTripRepo.fetchRequesterIdFromTrippingIdRepo(tripEventId);
		
		try
		{
			listStakeHolder=emergencyOutageRepo.fetchConsentEntitiesRepo(requesterId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchConsentEntitiesForTrippingRevival ...");
			e.printStackTrace();
		}
		
		return listStakeHolder;
	}*/
	
	//Ask revival consent to the selected user
//	public int askRevivalConsentFromSelectedEntities(AskRevivalConsentTrippingDTO askRevivalConsentTrippingDTO,
//	String username)
//	{
//		int rowsAffected=0;
//		Integer tripEventId=askRevivalConsentTrippingDTO.getTripEventId();
//		String[] consentUsernames=askRevivalConsentTrippingDTO.getConsentUsernames();
//		String comments=askRevivalConsentTrippingDTO.getComments();
//		String requesterUserName=username;
//		
//		//Fetch currently logged-in userID by using emergency outage repo method
//		int requesterUserId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(requesterUserName);
//		int requestedUserId=0;
//		
//		//Get list of user ID's from consent_mapping table to check if consent was asked earlier
//		//List<Integer> requestIdList=emergencyOutageRepo.getListOfRequestIdRepo();
//		
//		try
//		{
//			for(String consentUser:consentUsernames)
//			{
//				/*Repos from emergency outage are used as consent_mapping and submitted_consent_details are common
//				 * for all the outages.
//				 */
//				try
//				{
//					requestedUserId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(consentUser);
//					emergencyOutageRepo.insertRevivalConsentMappingRepo(tripEventId, requesterUserId, requestedUserId);
//					rowsAffected++;
//				}
//				catch(DataIntegrityViolationException ex)
//				{
//					System.out.println(consentUser+" already present in gridindia.consent_mapping ...");
//				}
//			}
//			
//			emergencyOutageRepo.insertSubmittedConsentRepo(tripEventId, requesterUserId, comments);
//			elementTripRepo.updateTrippingRevivalConsentAskedRepo(tripEventId);
//		}
//		catch(Exception e)
//		{
//			System.out.println("Exception in askRevivalConsentFromSelectedEntities for tripping revival ...");
//			e.printStackTrace();
//		}
//		
//		return rowsAffected;
//		
////		/*If consent is being asked for the first time, then insert requestId, requesterId and requested userID into
////		 * consent_mapping table.
////		 */
////		if(!requestIdList.contains(tripEventId))
////		{
////			try
////			{
////				for(String consentUser:consentUsernames)
////				{
////					/*Repos from emergency outage are used as consent_mapping and submitted_consent_details are common
////					 * for all the outages.
////					 */
////					requestedUserId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(consentUser);
////					emergencyOutageRepo.insertRevivalConsentMappingRepo(tripEventId, requesterUserId, requestedUserId);
////					rowsAffected++;
////				}
////				
////				emergencyOutageRepo.insertSubmittedConsentRepo(tripEventId, requesterUserId, comments);
////				elementTripRepo.updateTrippingRevivalConsentAskedRepo(tripEventId);
////			}
////			catch(Exception e)
////			{
////				System.out.println("Exception in askRevivalConsentFromSelectedEntities for tripping revival ...");
////				e.printStackTrace();
////			}
////		}
////		
////		/*If consent is already asked, then don't insert into consent_mapping table, insert only into
////		 * submitted_consent_details table.
////		 */
////		else
////		{
////			try
////			{
////				rowsAffected=emergencyOutageRepo.insertSubmittedConsentRepo(tripEventId, requesterUserId, comments);
////				elementTripRepo.updateTrippingRevivalConsentAskedRepo(tripEventId);
////			}
////			catch(Exception e)
////			{
////				System.out.println("Exception in askRevivalConsentFromSelectedEntities for tripping revival ...");
////				e.printStackTrace();
////			}
////		}
//	}
	
	//Fetch consent comments given by stakeholders, method used from emergency outage service.
	
	//Issue revival code
//	public int issueTrippingRevivalCode(CommonIssueCodeDTO issueTrippingRevival)
//	{
//		List<OracleVerificationForIssueCodeDto> res=null;
//		Integer tripEventId=issueTrippingRevival.getRequestId();
//		String otherLDCCodes=issueTrippingRevival.getOtherLDCCodes();
//		
//		//Check if the required element is already revived or not.
//		String elementName=elementTripRepo.getElementNameFromTripEventIdRepo(tripEventId);
//		res=emergencyOracleService.checkElementOutageStatusEmergencyInReportingDB(elementName);
//		
//		String emailSubject=null, emailBody=null;
//		//String mailSub1="Element name: ", mailSub2=" Revival code: ";
//		String mailSub1="Element tripping revival code for ", mailSub2=" issued at ";
//		String mailBody1="Revival code ", mailBody2=" issued for element name ";
//		String strRevivalCodeIssueTime=null;
//		Set<String> sendToSet=new HashSet<>();
//		List<String> sendToList=null;
//		List<String> result=new ArrayList<>();
//		GetElementIDEntityIDForMailDTO idForMail=null;
//		List<FetchOwnersForcedEmergencyDTO> ownerList=new ArrayList<>();
//		
//		int rowsAffected=0;
//		
//		//If the element is not revived, then issue revival code.
//		if(res.size()!=0)
//		{
//			try
//			{
//				//Create revival code string and update element_trip_details
//				String cbRevivedCode=approvedOutageService.generateGridCode();
//				rowsAffected=elementTripRepo.issueTrippingRevivalCodeRepo(tripEventId, cbRevivedCode, otherLDCCodes);
//				
//				//Element ID and Element type to get associated owners
//				idForMail=elementTripRepo.getElementIDEntityIDForMailRepo(tripEventId);
//				
//				//Get owners of the revival element from Oracle
//				ownerList=emergencyOracleService.fetchOwnersForcedEmergencyElement(idForMail.getElement_id(), idForMail.getElement_type());
//				
//				//Get list of email address of associated stakeholders
//				for(FetchOwnersForcedEmergencyDTO owner:ownerList)
//					sendToSet.addAll(emergencyOutageRepo.getEmailOfAssociatedUsersForRevivalRepo(owner.getId()));
//				
//				sendToList=new ArrayList<>(sendToSet);
//				sendToList.add("wrldccodebook@grid-india.in");
//				
//				//Append the current emergency request ID and the newly generated outage code string to email subject
//				strRevivalCodeIssueTime=elementTripRepo.getRevivalCodeIssueTimeRepo(tripEventId);
//				strRevivalCodeIssueTime=strRevivalCodeIssueTime.substring(11, 16);
//				mailSub1=mailSub1+elementName;
//				mailSub2=mailSub2+strRevivalCodeIssueTime+" hours";
//				
//				//Append the current emergency request ID and the newly generated outage code string to email subject
//				mailBody1=mailBody1+cbRevivedCode;
//				mailBody2=mailBody2+elementName;
//				
//				//Create the final mail subject and mail body strings to be sent
//				emailSubject=mailSub1+mailSub2;
//				emailBody=mailBody1+mailBody2+".";
//				
//				/*Pass the list of email address of associated users, subject and body to
//				 * the email service created by Shubham Singh. 
//				 */
//				System.out.println("Data to be sent over mail ...");
//				System.out.println("Recipient list: \n"+sendToList.toString());
//				System.out.println("Subject: "+emailSubject);
//				System.out.println("Body: "+emailBody);
//				
//				//Send the email
//				result=generalMailService.emailService(emailSubject, emailBody, sendToList);
//				System.out.println(result);
//				System.out.println("Email sent successfully for tripping request ID: "+tripEventId);
//			}
//			catch(Exception e)
//			{
//				System.out.println("Exception in issueTrippingRevival ...");
//				e.printStackTrace();
//			}
//		}else {
//			System.out.println("Element already revived");
//		}
//		
//		return rowsAffected;
//	}
	
	/*Deny revival
	 * Once revival is denied, the tripping outage record will be available for new revival request at stakeholder.
	 */
	/*public int denyTrippingRevival(Integer tripEventId)
	{
		int rowsAffected=0;
		
		try
		{
			rowsAffected=elementTripRepo.denyTrippingRevivalRepo(tripEventId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in denyTrippingRevival ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}*/
	
	/*Approve revival code cancellation request from stakeholder.
	 * Once code is cancelled, the tripping outage record will be available for new revival request at stakeholder.
	 * Only those revival codes can be cancelled whose execution time is never entered by operator or stakeholder. 
	 */
	/*public int cancelTrippingRevival(Integer tripEventId)
	{
		int rowsAffected=0;
		FetchTrippingRecordAfterRevivalCancelDTO fetchTrippingRecordAfterRevivalCancel=null;
		
		try
		{
			elementTripRepo.cancelTrippingRevivalRepo(tripEventId);
			rowsAffected++;
			
			fetchTrippingRecordAfterRevivalCancel=elementTripRepo.fetchTrippingRecordAfterRevivalCancelRepo(tripEventId);
			
			elementTripRepo.newTrippingRecordAfterRevivalCancelRepo(fetchTrippingRecordAfterRevivalCancel.getEntity_id(),
					fetchTrippingRecordAfterRevivalCancel.getElement_id(),
					fetchTrippingRecordAfterRevivalCancel.getElement_name(),
					fetchTrippingRecordAfterRevivalCancel.getElement_type(),
					fetchTrippingRecordAfterRevivalCancel.getUser_id(),
					fetchTrippingRecordAfterRevivalCancel.getUser_name(),
					fetchTrippingRecordAfterRevivalCancel.getElement_trip_time(),
					fetchTrippingRecordAfterRevivalCancel.getRequester_remarks(),
					fetchTrippingRecordAfterRevivalCancel.getOperator_remarks(),
					fetchTrippingRecordAfterRevivalCancel.getOperator_approved_time(),
					fetchTrippingRecordAfterRevivalCancel.getCb_outage_updated_oracle_time(),
					fetchTrippingRecordAfterRevivalCancel.getOracle_record_id(),
					9,
					fetchTrippingRecordAfterRevivalCancel.getExpected_revival_time());
			
			rowsAffected++;
		}
		catch(Exception e)
		{
			System.out.println("Exception in cancelTrippingRevival ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}*/
	
	//Deny revival code cancellation, tripping revival request will be available for adding execution time
	/*public int denyCancellationTrippingRevival(Integer tripEventId)
	{
		int rowsAffected=0;
		
		try
		{
			rowsAffected=elementTripRepo.denyCancellationTrippingRevivalRepo(tripEventId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in denyCancellationTrippingRevival ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}*/
	
	//Add or update execution time and push to oracle that the element is revived
	/*public boolean trippingRevivalExecutionTime(UpdateTrippingRevivalExeTimeDTO updateTrippingRevivalExeTimeDTO)
	{
		Integer tripEventId=updateTrippingRevivalExeTimeDTO.getTripEventID();
		String exeTime=updateTrippingRevivalExeTimeDTO.getTrippingEventExeTime();
		DateTimeFormatter format=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		LocalDateTime trippingEventExeTime=LocalDateTime.parse(exeTime, format);
		
		int rowsAffected=0;
		boolean revivalOracleStatus=false, exeTimePGAndORAStatus=false;
		
		if(trippingEventExeTime.isBefore(LocalDateTime.now()))
		{
			try
			{
				rowsAffected=elementTripRepo.trippingRevivalExecutionTimeRepo(tripEventId, trippingEventExeTime);
				revivalOracleStatus=elementTrippingOracleService.pushOracleTrippingRevival(tripEventId);
			}
			catch(Exception e)
			{
				System.out.println("Exception in trippingRevivalExecutionTime ...");
				e.printStackTrace();
			}
		}
		else
			System.out.println("Future timings not allowed for element trip revival exe time ...");
		
		//Return true only if execution time is added to PostgreSQL and to Oracle
		if(rowsAffected>0 && revivalOracleStatus==true)
			exeTimePGAndORAStatus=true;
		
		return exeTimePGAndORAStatus;
	}*/
	
	//Update multiple element trip revival code execution timings at once
	/*public int multipleElementTrippingRevivalCodeExecutionTime(MultipleNonApprovedExecutionTimeDTO
			multipleExecutionRevivalDto, String username)
	{
		List<UpdateNonApprovedExecutionTimeDTO> listNonApprovedExeTime=
				multipleExecutionRevivalDto.getListNonApprovedExeTime();
		int rowsAffected=0;
		
		try
		{
			for(UpdateNonApprovedExecutionTimeDTO executionTimeRevival:listNonApprovedExeTime)
			{
				String strInputRevivalExecutionTime=executionTimeRevival.getExecutionTime();
				DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
				LocalDateTime inputRevivalExecutionTime=LocalDateTime.parse(strInputRevivalExecutionTime, formatter);
				Integer tripEventId=executionTimeRevival.getRequestId();
				
				if(inputRevivalExecutionTime.isBefore(LocalDateTime.now()))
				{
					try
					{
						elementTripRepo.trippingRevivalExecutionTimeRepo(tripEventId, inputRevivalExecutionTime);
						rowsAffected++;
						elementTrippingOracleService.pushOracleTrippingRevival(tripEventId);
						rowsAffected++;
					}
					catch (Exception e)
					{
						System.out.println("Exception occured while updating revival execution time for trip event ID "
						+tripEventId+" and revival execution time "+inputRevivalExecutionTime);
						e.printStackTrace();
					}
					finally
					{
						if(listNonApprovedExeTime.iterator().hasNext())
							continue;
					}
				}
				else
					System.out.println("Future timing not allowed for element trip revival exe time request id: "+tripEventId);
			}
		}
		catch(Exception e)
		{
			System.out.println("Exception occured in multipleElementTrippingRevivalCodeExecutionTime ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}*/
	
	public int saveElementTripDetails(ElementTripDTO elementTripDTO,String username)
	{
		log.info("username is {}",username);
		
        String stakeholder_name=elementTripDTO.getStakeholder_name();
		int user_id=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(stakeholder_name);
		log.info("requester id {}",user_id);
		
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		String dateTimeInput = elementTripDTO.getElement_trip_time().trim();
		LocalDateTime element_trip_time = LocalDateTime.parse(dateTimeInput, formatter);
		String strExpectedRevivalTime=elementTripDTO.getExpected_revival_time();
		LocalDateTime expectedRevivalTime=null, temp=null;
		//Integer tripEventId=null;
		List<OracleVerificationForIssueCodeDto> res=null;
		//boolean oraclePushStatus=false;
		int rowsAffected=0;
		/*String emailSubject=null, emailBody=null;
		int insertionStatus=0,
		String mailSub1="Element trip intimation ID: ", mailSub2=" Element name: ";
		String mailBody1="Element name: ", mailBody2="\n"+"Element trip intimation ID: ", mailBody3="\n"+"Trip timing: ";
		List<String> sendToList=new ArrayList<>();
		List<String> result=new ArrayList<>();
		List<Integer> ownerIdList=new ArrayList<>();
		//GetElementIDTypeForConsentDTO dtoElementList=null;
		List<FetchOwnersForcedEmergencyDTO> dtoOwnerList=null;*/
		
		String strVoltage=elementTripDTO.getVoltage();
		String numVoltage=null;
		Integer volts=0;
		if(strVoltage!=null)
		{
			numVoltage=strVoltage.replaceAll("[^\\d]", "");
			volts=Integer.parseInt(numVoltage);
		}
		
		if(strExpectedRevivalTime!="")
		{
			temp=LocalDateTime.parse(strExpectedRevivalTime, formatter);
			
			if(temp.isAfter(LocalDateTime.now()))
				expectedRevivalTime=LocalDateTime.parse(strExpectedRevivalTime, formatter);
			else
			{
				System.out.println("Expected tripping revival time should be future only ...");
				return 0;
			}
		}
		
		try
		{
			//Check if element is already out ...
			System.out.println("Checking outage status of "+elementTripDTO.getElement_name()+" ...");
			res=emergencyOracleService.checkElementOutageStatusEmergencyInReportingDB(elementTripDTO.getElement_name());
			
			if(res.size()==0)
			{
				if(element_trip_time.isBefore(LocalDateTime.now()))
				{
					
					elementTripRepo.saveElementtripDetails(elementTripDTO.getEntity_id(),
							elementTripDTO.getElement_id(),
							elementTripDTO.getElement_name(),
							elementTripDTO.getElement_type(),
							user_id,
							stakeholder_name,
							element_trip_time,
							elementTripDTO.getRequester_remarks(),
							expectedRevivalTime,
							volts);
					rowsAffected++;
					
					/*oraclePushStatus=elementTrippingOracleService.pushOracleTrippingOutage(tripEventId, username,
							elementTripDTO.getRequester_remarks());
					
					//Get element type and element id to find element owner list
					//dtoElementList=elementCodeRepo.elementIdAndTypeForMailsRepo(issueElementCode.getElementCodeRequestId());
					
					//Get associated owners
					dtoOwnerList=autoReclosureOracleService.fetchOwnersForcedEmergencyElement
							(
									elementTripDTO.getElement_id(),
									elementTripDTO.getElement_type()
							);
					
					for(FetchOwnersForcedEmergencyDTO dto:dtoOwnerList)
						ownerIdList.add(dto.getId());
					
					//Get email of CB users mapped with owners of currently selected auto-reclosure id
					sendToList=autoRecloserCaseRepo.getEmailOfAssociatedUsersRepo(ownerIdList);
					sendToList.add("wrldccodebook@grid-india.in");
					
					//Concatenate arc_id and element_name for mail subject
					mailSub1=mailSub1+tripEventId;
					mailSub2=mailSub2+elementTripDTO.getElement_name();
					
					//Concatenate arc_id, element_name and element_trip_time for mail body
					mailBody1=mailBody1+elementTripDTO.getElement_name();
					mailBody2=mailBody2+tripEventId;
					mailBody3=mailBody3+dateTimeInput;
					
					//Create final mail subject and body
					emailSubject=mailSub1+mailSub2;
					emailBody=mailBody1+mailBody2+mailBody3;
									
					System.out.println("Data to be sent over mail ...");
					System.out.println("emailSubject: "+emailSubject);
					System.out.println("emailBody: "+emailBody);
					System.out.println("sendToList:\n"+sendToList.toString());
					
					//Send the email
					result=generalMailService.emailService(emailSubject, emailBody, sendToList);
					System.out.println(result);
					System.out.println("Email sent successfully for tripping request ID: "+tripEventId);*/
				}
				else
				{
					System.out.println("Element trip time should be past and expected revival time should be future ...");
					rowsAffected=-1;
				}
			}
			else
			{
				System.out.println(elementTripDTO.getElement_name()+" is already out ...");
				rowsAffected=-2;
			}
		}
		catch(Exception e)
		{
			System.out.println("Exception in saveElementTripDetails ...");
			e.printStackTrace();
		}
		
		//If update in PostgreSQL and insert in Oracle are successful, then return 1, else 0.
		/*if(tripEventId>0 && oraclePushStatus==true)
			insertionStatus=2;
		else if(tripEventId>0 && oraclePushStatus==false)
			insertionStatus=1;
		else
			insertionStatus=0;*/
		
		return rowsAffected;
	}
	
	//service method for element trip details
	public List<Map<String, Object>> getTripSummaryByQuarter(String quarterInput) {
	    if (quarterInput == null || !quarterInput.trim().matches("[1-4]")) {
	        throw new IllegalArgumentException("Invalid quarter. Please provide a value between 1 and 4.");
	    }

	    int quarterNumber = Integer.parseInt(quarterInput.trim());
	    int currentYear = LocalDate.now().getYear();

	    LocalDate startDate;
	    LocalDate endDate;
System.out.println("inside service with value" +quarterInput+"quarter number is"+ quarterNumber);
switch (quarterNumber) {
case 1: // Q1: Apr–Jun (same year)
    startDate = LocalDate.of(currentYear, 4, 1);
    endDate = LocalDate.of(currentYear, 6, 30);
    System.out.println(startDate + " & " + endDate);
    break;
case 2: // Q2: Jul–Sep (same year)
    startDate = LocalDate.of(currentYear, 7, 1);
    endDate = LocalDate.of(currentYear, 9, 30);
    System.out.println(startDate + " & " + endDate);
    break;
case 3: // Q3: Oct–Dec (same year)
    startDate = LocalDate.of(currentYear, 10, 1);
    endDate = LocalDate.of(currentYear, 12, 31);
    System.out.println(startDate + " & " + endDate);
    break;
case 4: // Q4: Jan–Mar (NEXT year for end date)
    startDate = LocalDate.of(currentYear, 1, 1);
    endDate = LocalDate.of(currentYear, 3, 31);
    System.out.println(startDate + " & " + endDate);
    break;
default:
    throw new IllegalArgumentException("Quarter must be between 1 and 4.");
}

	    List<Object[]> rawResults = elementTripRepo.fetchQuaterlyElementTripDetails(startDate, endDate);

	    return rawResults.stream()
	        .map(row -> {
	            Map<String, Object> map = new HashMap<>();
	            map.put("entityId", row[0]);
	            map.put("elementName", row[1]);
	            map.put("voltageCategory", row[2]);
	            map.put("tripCount", row[3]);
	            return map;
	        })
	        .collect(Collectors.toList());
	}

}
