package com.cdac.cb.service.postgres;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdac.cb.dto.oracle.FetchOwnersForcedEmergencyDTO;
import com.cdac.cb.dto.oracle.OracleVerificationForIssueCodeDto;
import com.cdac.cb.dto.oracle.UpdateOutageReasonDTO;
import com.cdac.cb.dto.postgres.ApproveReclosureTripEventDTO;
import com.cdac.cb.dto.postgres.FetchElementTypeForcedOutageDTO;
import com.cdac.cb.dto.postgres.GetElementIDTypeForConsentDTO;
import com.cdac.cb.dto.postgres.GetTrippingRemarksDTO;
import com.cdac.cb.dto.postgres.UpdateOtherLDCCodesDTO;
import com.cdac.cb.dto.postgres.AutoRecloserDTO;
import com.cdac.cb.dto.postgres.BetweenDatesDTO;
import com.cdac.cb.model.postgres.AutoRecloserCase;
import com.cdac.cb.repository.postgres.AutoRecloserCaseRepo;
import com.cdac.cb.repository.postgres.EmergencyOutageRepo;
import com.cdac.cb.service.oracle.AutoReclosureOracleService;
import com.cdac.cb.service.oracle.EmergencyOracleService;

import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
public class AutoRecloserCaseService
{
	@Autowired
	private AutoRecloserCaseRepo autoRecloserCaseRepo;
	
	@Autowired
	private AutoReclosureOracleService autoReclosureOracleService;
	
	@Autowired
	private EmergencyOutageRepo emergencyOutageRepo;
	
	@Autowired
	private EmergencyOracleService emergencyOracleService;
	
	@Autowired
	private GeneralMailService generalMailService;
	
	//Get element type list (AC line)
	public List<FetchElementTypeForcedOutageDTO> getElementType()
	{
		List<FetchElementTypeForcedOutageDTO> res=new ArrayList<>();
		
		/*FetchElementTypeForcedOutageDTO ac_line=new FetchElementTypeForcedOutageDTO()
		{
			@Override
			public int getId()
			{
				return 14;
			}
			
			@Override
			public String getElement_name()
			{
				return "ac_transmission_line_circuit".toUpperCase();
			}
		};
		res.add(ac_line);*/
		
		try
		{
			res=autoRecloserCaseRepo.autoReclosureElementTypeRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in getElementType ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Fetch the list of pending element tripping event
	public List<AutoRecloserCase> getListOfPendingReclosureEvents()
	{
		List<AutoRecloserCase> res=null;
		
		try
		{
			res=autoRecloserCaseRepo.getListOfPendingReclosureEventsRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Select one event from the above list
	public AutoRecloserCase selectPendingReclosureEvent(Integer reclosureId)
	{
		AutoRecloserCase res=null;
		
		try
		{
			res=autoRecloserCaseRepo.selectPendingReclosureEventRepo(reclosureId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Approve element tripping event
	public boolean approveReclosureEvent(ApproveReclosureTripEventDTO approveReclosureEventDTO, String username)
	{
		int rowsAffected=0;
		List<OracleVerificationForIssueCodeDto> res=null;
		Integer reclosureId=approveReclosureEventDTO.getReclosureId();
		String operatorRemarks=approveReclosureEventDTO.getComment();
		String strElementTripTime=approveReclosureEventDTO.getElementTripTime();
		DateTimeFormatter format1=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		LocalDateTime elementTripTime=LocalDateTime.parse(strElementTripTime, format1);
		boolean oracleInsertStatus=false, approvalStatus=false;
		String elementName=null, stRemarks=null, oracleReason=null, emailSubject=null, emailBody=null;
		String approvedTimeForMail=null;
		String mailSub1="Auto-reclosure for element name: ", mailSub2=" issued at ";
		String mailBody1="Element name: ", mailBody2="\n"+"Auto-reclosure intimation ID: ", mailBody3="\n"+"Reclosure timing: ";
		List<String> sendToList=new ArrayList<>();
		List<String> result=new ArrayList<>();
		List<Integer> ownerIdList=new ArrayList<>();
		GetElementIDTypeForConsentDTO dtoElementList=null;
		List<FetchOwnersForcedEmergencyDTO> dtoOwnerList=null;
		String stakeholderRemarks=approveReclosureEventDTO.getRequesterRemarks();
		
		//Get element name from auto reclosure ID to check if it is already out in Oracle
		elementName=autoRecloserCaseRepo.getElementNameFromReclosureIdRepo(reclosureId);
		res=emergencyOracleService.checkElementOutageStatusEmergencyInReportingDB(elementName);
		
		if(res.size()==0)
		{
			if(elementTripTime.isBefore(LocalDateTime.now()))
			{
				//Get element type and element id to find element owner list
				dtoElementList=autoRecloserCaseRepo.getElementIdAnTypeForMails(reclosureId);
				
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
				
				//Concatenate the stakeholder and operator remarks to push into Oracle
				stRemarks=autoRecloserCaseRepo.getStRemarks(reclosureId);
				oracleReason=operatorRemarks+stRemarks;
				
				System.out.println("Data to be sent over mail ...");
				System.out.println("emailSubject: "+emailSubject);
				System.out.println("emailBody: "+emailBody);
				System.out.println("sendToList:\n"+sendToList.toString());
				
				try
				{
					rowsAffected=autoRecloserCaseRepo.approveReclosureEventRepo
							(
									reclosureId,
									operatorRemarks,
									elementTripTime,
									stakeholderRemarks
							);
					oracleInsertStatus=autoReclosureOracleService.pushOracleReclosure(reclosureId, username, oracleReason);
					
					//Concatenate arc_id and element_name for mail subject
					approvedTimeForMail=autoRecloserCaseRepo.getReclosureApprovalTime(reclosureId);
					approvedTimeForMail=approvedTimeForMail.substring(11, 16);
					mailSub1=mailSub1+elementName;
					mailSub2=mailSub2+approvedTimeForMail+" hours";
					
					//Concatenate arc_id, element_name and element_trip_time for mail body
					mailBody1=mailBody1+elementName;
					mailBody2=mailBody2+reclosureId;
					mailBody3=mailBody3+strElementTripTime;
					
					//Create final mail subject and body
					emailSubject=mailSub1+mailSub2;
					emailBody=mailBody1+mailBody2+mailBody3;
					
					//Try to send mail
					result=generalMailService.emailService(emailSubject, emailBody, sendToList);
					System.out.println(result);
					System.out.println("Email sent successfully for reclosure ID: "+reclosureId);
				}
				catch(Exception e)
				{
					System.out.println("Exception in approveReclosureEvent ... ");
					e.printStackTrace();
				}
			}
			else
				System.out.println("Future timing not allowed for element trip time field in auto-reclosure ...");
		}
		else
			System.out.println(elementName+" is already out ...");
		
		if(rowsAffected>0 && oracleInsertStatus==true)
			approvalStatus=true;
		
		return approvalStatus;
	}
	
	//History of approved element tripping events
	public List<AutoRecloserCase> historyOfApprovedReclosureEvents()
	{
		List<AutoRecloserCase> res=null;
		
		try
		{
			res=autoRecloserCaseRepo.historyOfApprovedReclosureEventsRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//History of approved reclosure events between dates
	public List<AutoRecloserCase> historyOfApprovedReclosureEventsDates(BetweenDatesDTO betweenDates)
	{
		List<AutoRecloserCase> res=null;
		String strFromDate=betweenDates.getFromDate();
		String strToDate=betweenDates.getToDate();
		DateTimeFormatter format=DateTimeFormatter.ofPattern("yyyy-MM-dd");
		LocalDate fromDate=LocalDate.parse(strFromDate, format);
		LocalDate toDate=LocalDate.parse(strToDate, format);
		
		System.out.println("fromDate to date is " + fromDate + " to " + toDate);

		
		try
		{
			
			res=autoRecloserCaseRepo.historyOfApprovedReclosureEventsDatesRepo(fromDate, toDate);
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Get reclosure remarks to be updated
	public GetTrippingRemarksDTO getReclosureRemarks(Integer arc_id)
	{
		GetTrippingRemarksDTO dto=null;
		
		try
		{
			dto=autoRecloserCaseRepo.getReclosureRemarksRepo(arc_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in getReclosureRemarks ...");
			e.printStackTrace();
		}
		
		return dto;
	}
	
	//Update other ldc codes outage after code issue
	public int updateReclosureRemarks(UpdateOutageReasonDTO dto)
	{
		System.out.println("Service entry updateReclosureRemarks ...");
		
		int rowsAffected=0;
		StringBuilder oracleReasonBuilder=new StringBuilder();
		String oracleReason=null;
		Long id=dto.getOracle_record_id();
		String operator_remarks=dto.getOperator_remarks();
		String requester_remarks=dto.getRequester_remarks();
		Integer arc_id=dto.getPg_record_id();
		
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
			
			System.out.println("arc_id: "+arc_id);
			System.out.println("Now updating in PostgreSQL ...");
			autoRecloserCaseRepo.updateReclosureRemarksRepo(requester_remarks, operator_remarks, arc_id);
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
			System.out.println("Exception in updateReclosureRemarks ...");
			e.printStackTrace();
		}
		
		System.out.println("Service exit updateReclosureRemarks ...");
		
		return rowsAffected;
	}
	
	//Select one event from the above list
	public AutoRecloserCase selectApprovedReclosureEvent(Integer reclosureId)
	{
		AutoRecloserCase res=null;
		
		try
		{
			res=autoRecloserCaseRepo.selectApprovedReclosureEventRepo(reclosureId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return res;
	}
	
	public boolean saveAutoRecloserDetails(AutoRecloserDTO autoRecloserdto, String username)
	{
		log.info("username is {}",username);
		
		String stakeholder_name=autoRecloserdto.getStakeholder_name();
		int user_id=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(stakeholder_name);
		log.info("requester id {}",user_id);
		
		DateTimeFormatter formatter1=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		String dateTimeInput=autoRecloserdto.getElement_trip_time().trim();
		LocalDateTime element_trip_time=LocalDateTime.parse(dateTimeInput, formatter1);
		String trip_time_mail=null;
		
		Integer arc_id=null;
		List<OracleVerificationForIssueCodeDto> res=null;
		boolean oracleInsertStatus=false, requestInsertStatus=false;
		String elementName=autoRecloserdto.getElement_name();
		
		res=emergencyOracleService.checkElementOutageStatusEmergencyInReportingDB(elementName);
		
		String emailSubject=null, emailBody=null;
		//String mailSub1="Auto-reclosure intimation ID: ", mailSub2=" Element name: ";
		String mailSub1="Auto-reclosure for element name: ", mailSub2=" issued at ";
		String mailBody1="Element name: ", mailBody2="\n"+"auto-reclosure intimation ID: ", mailBody3="\n"+"Reclosure timing: ";
		List<String> sendToList=new ArrayList<>();
		List<String> result=new ArrayList<>();
		List<Integer> ownerIdList=new ArrayList<>();
		GetElementIDTypeForConsentDTO dtoElementList=null;
		List<FetchOwnersForcedEmergencyDTO> dtoOwnerList=null;
		
		if(res.size()==0)
		{
			if(element_trip_time.isBefore(LocalDateTime.now()))
			{
				try
				{
					arc_id=autoRecloserCaseRepo.saveAutoreclosercaseDetails(14,//autoRecloserdto.getEntity_id(),
							autoRecloserdto.getElement_type(),
							autoRecloserdto.getElement_id(), 
							autoRecloserdto.getElement_name(),
							user_id,
							stakeholder_name,
							element_trip_time,
							autoRecloserdto.getRequester_remarks(),
							1);
					
					oracleInsertStatus=autoReclosureOracleService.pushOracleReclosure(arc_id, username, autoRecloserdto.getRequester_remarks());
					
					//Get element type and element id to find element owner list
					dtoElementList=autoRecloserCaseRepo.getElementIdAnTypeForMails(arc_id);
					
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
					
					//Concatenate arc_id and element_name for mail subject
					trip_time_mail=autoRecloserCaseRepo.getReclosureApprovalTime(arc_id);
					trip_time_mail=trip_time_mail.substring(11, 16);
					mailSub1=mailSub1+elementName;
					mailSub2=mailSub2+trip_time_mail+" hours";
					
					//Concatenate arc_id, element_name and element_trip_time for mail body
					mailBody1=mailBody1+elementName;
					mailBody2=mailBody2+arc_id;
					mailBody3=mailBody3+dateTimeInput;
					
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
					System.out.println("Email sent successfully for reclosure ID: "+arc_id);
				}
				catch(Exception e)
				{
					System.out.println("Exception in saveAutoRecloserDetails ...");
					e.printStackTrace();
				}
			}
			else
				System.out.println("Future timing values not allowed for element trip time in auto-reclosure ...");
		}
		else
			System.out.println(elementName+" is already out ...");
		
		if(arc_id!=null && oracleInsertStatus==true)
			requestInsertStatus=true;
		
		return requestInsertStatus;
	}
	
	//Soft-delete duplicate tripping/reclosure requests
	public int softDeleteTrippingOrReclosureRequest(Integer request_id, String outageType)
	{
		System.out.println("Entered service ... softDeleteTrippingOrReclosureRequest");
		
		int rowsAffected=0;
		
		try
		{
			switch(outageType)
			{
				case "TRIPPING":
					System.out.println("case TRIPPING");
					rowsAffected=autoRecloserCaseRepo.softDeleteTrippingRequest(request_id);
					System.out.println("request_id: "+request_id);
					System.out.println("Update success ...");
				break;
				
				case "RECLOSER":
					System.out.println("case RECLOSER");
					rowsAffected=autoRecloserCaseRepo.softDeleteReclosureRequest(request_id);
					System.out.println("request_id: "+request_id);
					System.out.println("Update success ...");
				break;
				
				default:
					System.out.println("Invalid input ...");
					return 0;
			}
		}
		catch(Exception e)
		{
			System.out.println("Exception in softDeleteTrippingOrReclosureRequest ...");
			e.printStackTrace();
		}
		
		System.out.println("Exiting service ... softDeleteTrippingOrReclosureRequest");
		
		return rowsAffected;
	}
	
	//Update other LDC codes
	public int updateOtherLDCCodes(UpdateOtherLDCCodesDTO dto)
	{
		int rowsAffected=0;
		String outage_type=dto.getOutage_type();
		String other_ldc_codes=null;
		Integer request_id=null;
		
		try
		{
			switch(outage_type)
			{
				case "APPROVED OUTAGE":
					request_id=dto.getRequest_id();
					other_ldc_codes=dto.getOther_ldc_codes();
					rowsAffected=autoRecloserCaseRepo.updateApprovedOutageLDC(request_id, other_ldc_codes);
				break;
				
				case "OPPORTUNITY":
					request_id=dto.getRequest_id();
					other_ldc_codes=dto.getOther_ldc_codes();
					rowsAffected=autoRecloserCaseRepo.updateOpportunityLDC(request_id, other_ldc_codes);
				break;
				
				case "EMERGENCY OUTAGE":
					request_id=dto.getRequest_id();
					other_ldc_codes=dto.getOther_ldc_codes();
					rowsAffected=autoRecloserCaseRepo.updateEmergencyOutageLDC(request_id, other_ldc_codes);
				break;
				
				case "FORCED OUTAGE":
					request_id=dto.getRequest_id();
					other_ldc_codes=dto.getOther_ldc_codes();
					rowsAffected=autoRecloserCaseRepo.updateForcedOutageLDC(request_id, other_ldc_codes);
				break;
				
				case "GENERIC":
					request_id=dto.getRequest_id();
					other_ldc_codes=dto.getOther_ldc_codes();
					rowsAffected=autoRecloserCaseRepo.updateGenericCodeLDC(request_id, other_ldc_codes);
				break;
				
				case "ELEMENT":
					request_id=dto.getRequest_id();
					other_ldc_codes=dto.getOther_ldc_codes();
					rowsAffected=autoRecloserCaseRepo.updateElementCodeLDC(request_id, other_ldc_codes);
				break;
				
				case "APPROVED REVIVAL":
					request_id=dto.getRequest_id();
					other_ldc_codes=dto.getOther_ldc_codes();
					rowsAffected=autoRecloserCaseRepo.updateApprovedRevivalLDC(request_id, other_ldc_codes);
				break;
				
				case "OPPORUTNITY RETURN":
					request_id=dto.getRequest_id();
					other_ldc_codes=dto.getOther_ldc_codes();
					rowsAffected=autoRecloserCaseRepo.updateOpportunityReturnLDC(request_id, other_ldc_codes);
				break;
				
				case "EMERGENCY REVIVAL":
					request_id=dto.getRequest_id();
					other_ldc_codes=dto.getOther_ldc_codes();
					rowsAffected=autoRecloserCaseRepo.updateEmergencyRevivalLDC(request_id, other_ldc_codes);
				break;
				
				case "FORCED REVIVAL":
					request_id=dto.getRequest_id();
					other_ldc_codes=dto.getOther_ldc_codes();
					rowsAffected=autoRecloserCaseRepo.updateForcedRevivalLDC(request_id, other_ldc_codes);
				break;
				
				case "TRIP REVIVAL":
					request_id=dto.getRequest_id();
					other_ldc_codes=dto.getOther_ldc_codes();
					rowsAffected=autoRecloserCaseRepo.updateTrippingRevivalLDC(request_id, other_ldc_codes);
				break;
			}
		}
		catch(Exception e)
		{
			System.out.println("Exception in updateOtherLDCCodes ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
}
