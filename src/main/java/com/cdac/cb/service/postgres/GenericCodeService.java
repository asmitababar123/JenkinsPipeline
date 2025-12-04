package com.cdac.cb.service.postgres;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cdac.cb.dto.oracle.FetchOwnersForcedEmergencyDTO;
import com.cdac.cb.dto.postgres.AtcViolationMessageDto;
import com.cdac.cb.dto.postgres.BetweenDatesDTO;
import com.cdac.cb.dto.postgres.FetchElementTypeForcedOutageDTO;
import com.cdac.cb.dto.postgres.FetchGenericCodeReasonDTO;
import com.cdac.cb.dto.postgres.GetOwnerUserRegionNameListDTO;
import com.cdac.cb.dto.postgres.GetRemainingOptionalRemarksDTO;
import com.cdac.cb.dto.postgres.InsertOptionalRemarksDTO;
import com.cdac.cb.dto.postgres.MultipleNonApprovedExecutionTimeDTO;
import com.cdac.cb.dto.postgres.UpdateNonApprovedExecutionTimeDTO;
import com.cdac.cb.model.postgres.GenericCodeRequests;
import com.cdac.cb.repository.postgres.AutoRecloserCaseRepo;
import com.cdac.cb.repository.postgres.GenericCodeRepo;
import com.cdac.cb.service.oracle.EmergencyOracleService;

@Service
public class GenericCodeService
{
	@Autowired
	private GenericCodeRepo gcRepo;
	
	@Autowired
	private ApprovedOutageService approvedOutageService;
	
	@Autowired
	private EmergencyOutageService emergencyOutageService;
	
	@Autowired
	private GeneralMailService generalMailService;
	
	@Autowired
	private EmergencyOracleService emergencyOracleService;
	
	@Autowired
	private AutoRecloserCaseRepo autoRecloserCaseRepo;
	
	//Fetch username list to whom generic code instruction is to be issued
	public List<GetOwnerUserRegionNameListDTO> fetchGenericCodeStakeholderName()
	{
		List<GetOwnerUserRegionNameListDTO> res=null;
		
		try
		{
			res=gcRepo.fetchGenericCodeStakeholderNameRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchGenericCodeStakeholderName service.");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Fetch reason for which generic code is being issued
	public List<FetchGenericCodeReasonDTO> fetchGenericCodeReason()
	{
		List<FetchGenericCodeReasonDTO> res=null;
		
		try
		{
			res=gcRepo.fetchGenericCodeReasonRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchGenericCodeReason service.");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Issue new generic code
	public int issueNewGenericCode(String operatorUserName, int stakeholderUserId, int gcReasonId, int entityId, String
	elementType, int elementId, String elementName, MultipartFile gcFile, String operatorRemarks, String otherLDCCodes)
	{
		System.out.println("Entered service issueNewGenericCode ...");
		
		//Declare the required variables
		int affectedRows=0, fileTableRows=0, fileStatusFlag=0;
		Integer genericCodeId=null;
		String emailSubject=null, emailBody=null;
		String mailSub1="Violation message/generic code for ", mailSub2=" issued at ";
		String mailBody1="Violation message/generic code ", mailBody2=" issued for record ID ";
		String mailBody3="\nPlease check Violation Message/Generic Codes table in Codebook application homepage for Generic code letter";
		String strGenericCodeIssueTime=null;
		List<String> sendToList=new ArrayList<>();
		List<String> result=new ArrayList<>();
		List<Integer> ownerIdList=new ArrayList<>();
		List<FetchOwnersForcedEmergencyDTO> dtoOwnerList=null;
		
		//Fetch the operator userId and stakeholder username from the corresponding input params
		int operatorUserId=gcRepo.fetchGenericCodeOperatorUserIdRepo(operatorUserName);
		String stakeholderUsername=gcRepo.fetchGenericCodeStakeHolderUsernameRepo(stakeholderUserId);
		System.out.println("operatorUserId: "+operatorUserId);
		System.out.println("operatorUserName: "+operatorUserName);
		System.out.println("stakeholderUserId: "+stakeholderUserId);
		System.out.println("stakeholderUsername: "+stakeholderUsername);
		
		//Generate new code string from approved outage service function
		String cbGenericCode=approvedOutageService.generateGridCode();
		System.out.println("cbGenericCode: "+cbGenericCode);
		
		System.out.println("Other parameters received from FE ...");
		System.out.println("gcReasonId: "+gcReasonId);
		System.out.println("entityId: "+entityId);
		System.out.println("elementType: "+elementType);
		System.out.println("elementId: "+elementId);
		System.out.println("elementName: "+elementName);
		System.out.println("File upload status: "+(gcFile!=null));
		System.out.println("operatorRemarks: "+operatorRemarks);
		System.out.println("otherLDCCodes: "+otherLDCCodes);
		
		try
		{
			//If all mandatory fields are entered, then insert into generic_code_requests
			if(stakeholderUserId>0 && gcReasonId>0 && operatorRemarks!=null)
			{
				System.out.println("All mandatory fields correctly populated ...");
				
				//Call generic code repo to insert a new record
				genericCodeId=gcRepo.issueNewGenericCodeRepo(operatorUserId, operatorUserName, stakeholderUserId,
				stakeholderUsername, gcReasonId, entityId, elementType, elementId, elementName, cbGenericCode,
				operatorRemarks, otherLDCCodes);
				
				System.out.println("Successfully created generic code record: "+genericCodeId);
				
				System.out.println("Now checking generic code reason ...");
				if(gcReasonId==6)
				{
					System.out.println("Generic code reason is IEGC deviation ...");
					gcRepo.updateExecutionTimeAsIssueTime(genericCodeId);
					System.out.println("Execution time updated same as issue time.");
				}
				else
					System.out.println("Generic code reason is not IEGC deviation ...");
			}
			else
				System.out.println("Please enter all mandatory fields ...");
			
			//Upload file to hard disk
			fileTableRows=emergencyOutageService.uploadFileToHardDisk(genericCodeId, gcFile, 2);
			
			//Get list of email address of associated stakeholders
			//sendToList=gcRepo.getEmailOfAssociatedUsersRepo(genericCodeId);
			
			//Get element type and element id o find element owner list
			//dtoElementList=elementCodeRepo.elementIdAndTypeForMailsRepo(issueElementCode.getElementCodeRequestId());
			
			//Get associated owners
			dtoOwnerList=emergencyOracleService.fetchOwnersForcedEmergencyElement
					(
							elementId,
							elementType
					);
			
			if(elementName.length()>0)
			{
				for(FetchOwnersForcedEmergencyDTO dto:dtoOwnerList)
					ownerIdList.add(dto.getId());
				
				//Get email of CB users mapped with owners of currently selected auto-reclosure id
				sendToList=autoRecloserCaseRepo.getEmailOfAssociatedUsersRepo(ownerIdList);
			}
			
			sendToList.add(autoRecloserCaseRepo.getMailLoginUser(stakeholderUsername));
			sendToList.add("wrldccodebook@grid-india.in");
			
			//Append the current emergency request ID and the newly generated outage code string to email subject
			strGenericCodeIssueTime=gcRepo.getGenericCodeIssueTimeRepo(genericCodeId);
			strGenericCodeIssueTime=strGenericCodeIssueTime.substring(11, 16);
			mailSub1=mailSub1+elementName;
			mailSub2=mailSub2+strGenericCodeIssueTime+" hours";
			
			//Append the current emergency request ID and the newly generated outage code string to email subject
			mailBody1=mailBody1+cbGenericCode;
			mailBody2=mailBody2+genericCodeId;
			
			//Create the final mail subject and mail body strings to be sent
			emailSubject=mailSub1+mailSub2;
			emailBody=mailBody1+mailBody2+".";
			
			//If file inserted correctly, then update entity_id as file upload flag
			if(fileTableRows>0)
			{
				fileStatusFlag=gcRepo.updateFlagUploadFileRepo(genericCodeId);
				emailBody=mailBody1+mailBody2+mailBody3+".";
			}
			
			/*Pass the list of email address of associated users, subject and body to
			 * the email service created by Shubham Singh. 
			 */
			System.out.println("Data to be sent over mail ...");
			System.out.println("Recipient list: \n"+sendToList.toString());
			System.out.println("Subject: "+emailSubject);
			System.out.println("Body: "+emailBody);
			
			//Send the email
			result=generalMailService.emailService(emailSubject, emailBody, sendToList);
			System.out.println(result);
			System.out.println("Email sent successfully for emergency request ID: "+genericCodeId);
			
			/*if(gcFile!=null && !gcFile.isEmpty())
			{
				if(gcFile.getSize()<5242880 && gcFile.getContentType().contains("pdf"))
				{
					System.out.println("File is correctly selected, 0B<size<5MB and type is PDF ...");
					
					System.out.println("Now inserting file byte array into gridindia.image_details ...");
					
					//If file is present, size<5MB and type==PDF, then insert into image_details
					fileTableRows=gcRepo.insertEmergencyOutageImageRepo(gcFile.getBytes(), genericCodeId, 2);
					
					//If file inserted correctly, then update entity_id as file upload flag
					if(fileTableRows==1)
						fileStatusFlag=gcRepo.updateFlagUploadFileRepo(genericCodeId);
				}
				else
					System.out.println("Only PDF files with size 0B to 5MB ...");
			}*/
			
			//If generic code row and file are correctly inserted, then return success
			if(genericCodeId>0 || fileStatusFlag>0)
				affectedRows=1;
			else
				System.out.println("Either generic code not creation or file uploading has faced issues ...");
		}
		catch(Exception e)
		{
			System.out.println("Exception in issueNewGenericCode ...");
			e.printStackTrace();
		}
		
		return affectedRows;
	}
	
	//View list of historically issued generic codes
	public List<GenericCodeRequests> viewHistoricGenericCodes()
	{
		List<GenericCodeRequests> res=null;
		
		try
		{
			res=gcRepo.viewHistoricGenericCodesRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in viewHistoricGenericCodes ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//View list of historically issued generic codes between dates
	public List<GenericCodeRequests> viewHistoricGenericCodesBetweenDates(BetweenDatesDTO betweenDate)
	{
		List<GenericCodeRequests> res=null;
		String strFromDate=betweenDate.getFromDate();
		String strToDate=betweenDate.getToDate();
		DateTimeFormatter format=DateTimeFormatter.ofPattern("yyyy-MM-dd");
		LocalDate fromDate=LocalDate.parse(strFromDate, format);
		LocalDate toDate=LocalDate.parse(strToDate, format);
		
		try
		{
			res=gcRepo.viewHistoricGenericCodesBetweenDatesRepo(fromDate, toDate);
		}
		catch(Exception e)
		{
			System.out.println("Exception in viewHistoricGenericCodes ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//View selected generic code entry
	public GenericCodeRequests viewSelectedGenericCode(Integer genericRequestId)
	{
		GenericCodeRequests res=null;
		
		try
		{
			res=gcRepo.viewSelectedGenericCodeRepo(genericRequestId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in viewSelectedGenericCode ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//deny generic code request OP
	public int denyGenericCodeRequest
	(
			String denied_remarks,
			Integer generic_request_id
	)
	{
		int rowsAffected=0;
		
		try
		{
			rowsAffected=gcRepo.denyGenericCodeRequestRepo(denied_remarks, generic_request_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in denyGenericCodeRequest ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//issue generic code against a request OP
	public int issueGenericCodeForSTRequest
	(
			String operatorUserName,
			int gcReasonId,
			MultipartFile gcFile,
			String operatorRemarks,
			String otherLDCCodes,
			Integer genericCodeId
	)
	{
		System.out.println("Entered service issueGenericCodeForSTRequest ...");
		
		//Declare the required variables
		int affectedRows=0, fileTableRows=0, fileStatusFlag=0;
		String emailSubject=null, emailBody=null;
		String mailSub1="Violation message/generic code for ", mailSub2=" issued at ";
		String mailBody1="Violation message/generic code ", mailBody2=" issued for record ID ";
		String mailBody3="\nPlease check Violation Message/Generic Codes table "
				+ "in Codebook application homepage for Generic code letter";
		String strGenericCodeIssueTime=null;
		List<String> sendToList=new ArrayList<>();
		List<String> result=new ArrayList<>();
		List<Integer> ownerIdList=new ArrayList<>();
		List<FetchOwnersForcedEmergencyDTO> dtoOwnerList=null;
		FetchElementTypeForcedOutageDTO dto=gcRepo.getElementIdAndType(genericCodeId);
		
		//Fetch the operator userId and stakeholder username from the corresponding input params
		int operatorUserId=gcRepo.fetchGenericCodeOperatorUserIdRepo(operatorUserName);
		int stakeholderUserId=gcRepo.getGenericCodeRequesterId(genericCodeId);
		System.out.println("genericCodeId: "+genericCodeId);
		String stakeholderUsername=gcRepo.fetchGenericCodeStakeHolderUsernameRepo(stakeholderUserId);
		System.out.println("operatorUserId: "+operatorUserId);
		System.out.println("operatorUserName: "+operatorUserName);
		System.out.println("stakeholderUserId: "+stakeholderUserId);
		System.out.println("stakeholderUsername: "+stakeholderUsername);
		
		//Generate new code string from approved outage service function
		String cbGenericCode=approvedOutageService.generateGridCode();
		System.out.println("cbGenericCode: "+cbGenericCode);
		
		System.out.println("Other parameters received from FE ...");
		System.out.println("gcReasonId: "+gcReasonId);
		System.out.println("File upload status: "+(gcFile!=null));
		System.out.println("operatorRemarks: "+operatorRemarks);
		System.out.println("otherLDCCodes: "+otherLDCCodes);
		
		try
		{
			//If all mandatory fields are entered, then insert into generic_code_requests
			if(gcReasonId>0 && operatorRemarks!=null)
			{
				System.out.println("All mandatory fields correctly populated ...");
				
				//Call generic code repo to insert a new record
				genericCodeId=gcRepo.issueGenericCodeForSTRequestRepo
						(
								operatorUserId,
								operatorUserName,
								cbGenericCode,
								otherLDCCodes,
								operatorRemarks,
								genericCodeId,
								gcReasonId
						);
				
				System.out.println("Successfully created generic code record: "+genericCodeId);
				
				System.out.println("Now checking generic code reason ...");
				if(gcReasonId==6)
				{
					System.out.println("Generic code reason is IEGC deviation ...");
					gcRepo.updateExecutionTimeAsIssueTime(genericCodeId);
					System.out.println("Execution time updated same as issue time.");
				}
				else
					System.out.println("Generic code reason is not IEGC deviation ...");
			}
			else
				System.out.println("Please enter all mandatory fields ...");
			
			//Upload file to hard disk
			fileTableRows=emergencyOutageService.uploadFileToHardDisk(genericCodeId, gcFile, 2);
						
			if(dto.getId()>0)
			{
				//Get associated owners
				dtoOwnerList=emergencyOracleService.fetchOwnersForcedEmergencyElement
						(
								dto.getId(),
								dto.getElement_name()
						);
				
				for(FetchOwnersForcedEmergencyDTO own:dtoOwnerList)
					ownerIdList.add(own.getId());
				
				//Get email of CB users mapped with owners of currently selected auto-reclosure id
				sendToList=autoRecloserCaseRepo.getEmailOfAssociatedUsersRepo(ownerIdList);
			}
			
			sendToList.add(autoRecloserCaseRepo.getMailLoginUser(stakeholderUsername));
			sendToList.add("wrldccodebook@grid-india.in");
			
			//Append the current emergency request ID and the newly generated outage code string to email subject
			System.out.println("Fetch generic code issue time: "+genericCodeId);
			strGenericCodeIssueTime=gcRepo.getGenericCodeIssueTimeRepo(genericCodeId);
			System.out.println("strGenericCodeIssueTime: "+strGenericCodeIssueTime);
			strGenericCodeIssueTime=strGenericCodeIssueTime.substring(11, 16);
			mailSub1=mailSub1+gcRepo.getGenericCodeElementName(genericCodeId);
			mailSub2=mailSub2+strGenericCodeIssueTime+" hours";
			
			//Append the current emergency request ID and the newly generated outage code string to email subject
			mailBody1=mailBody1+cbGenericCode;
			mailBody2=mailBody2+genericCodeId;
			
			//Create the final mail subject and mail body strings to be sent
			emailSubject=mailSub1+mailSub2;
			emailBody=mailBody1+mailBody2+".";
			
			//If file inserted correctly, then update entity_id as file upload flag
			if(fileTableRows>0)
			{
				fileStatusFlag=gcRepo.updateFlagUploadFileRepo(genericCodeId);
				emailBody=mailBody1+mailBody2+mailBody3+".";
			}
			
			/*Pass the list of email address of associated users, subject and body to
			 * the email service created by Shubham Singh. 
			 */
			System.out.println("Data to be sent over mail ...");
			System.out.println("Recipient list: \n"+sendToList.toString());
			System.out.println("Subject: "+emailSubject);
			System.out.println("Body: "+emailBody);
			
			//Send the email
			result=generalMailService.emailService(emailSubject, emailBody, sendToList);
			System.out.println(result);
			System.out.println("Email sent successfully for emergency request ID: "+genericCodeId);
			
			//If generic code row and file are correctly inserted, then return success
			if(genericCodeId>0 || fileStatusFlag>0)
				affectedRows=1;
			else
				System.out.println("Either generic code not creation or file uploading has faced issues ...");
		}
		catch(Exception e)
		{
			System.out.println("Exception in issueNewGenericCode ...");
			e.printStackTrace();
		}
		
		return affectedRows;
	}
	
	//Download file
	/*public byte[] downloadGCFile(Integer genericRequestId)
	{
		byte[] gcFile=null;
		
		try
		{
			gcFile=gcRepo.downloadGCFile(genericRequestId, 2);
		}
		catch(Exception e)
		{
			System.out.println("Exception in downloadGCFile service.");
			e.printStackTrace();
		}
		
		return gcFile;
	}*/
	
	//Update single generic code exe time
	public int updateSingleGenericExeTime(UpdateNonApprovedExecutionTimeDTO updateNonApprovedExecutionTime)
	{
		int rowsAffected=0;
		String strGenericExeTime=updateNonApprovedExecutionTime.getExecutionTime();
		Integer requestId=updateNonApprovedExecutionTime.getRequestId();
		DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		LocalDateTime genericExeTime=LocalDateTime.parse(strGenericExeTime, formatter);
		String strIssueTime=gcRepo.getGenericCodeIssueTimeRepo(requestId);
		LocalDateTime issueTime=LocalDateTime.parse(strIssueTime.substring(0, 16), formatter);
		
		if
		(
				genericExeTime.isBefore(LocalDateTime.now()) &&
				genericExeTime.isAfter(issueTime)
		)
		{
			try
			{
				System.out.println("Updating generic code exe time--> "+requestId+" ("+genericExeTime+")");
				rowsAffected=gcRepo.multipleGenericCodeExecutionTimeRepo(genericExeTime, requestId);
				System.out.println("Updated successfully ...");
				return rowsAffected;
			}
			catch(Exception e)
			{
				System.out.println("Exception in updateSingleGenericExeTime ...");
				e.printStackTrace();
				return -1000;
			}
		}
		else
		{
			System.out.println("Future timing values not allowed in generic request id: "+requestId);
			return -1;
		}
	}
	
	//Update multiple generic code execution timings at once
	public int multipleGenericCodeExecutionTime(MultipleNonApprovedExecutionTimeDTO multipleNonApprovedExecutionTime)
	{
		List<UpdateNonApprovedExecutionTimeDTO> listNonApprovedExeTime=
				multipleNonApprovedExecutionTime.getListNonApprovedExeTime();
		int rowsAffected=0;
		
		try
		{
			for(UpdateNonApprovedExecutionTimeDTO executionTime:listNonApprovedExeTime)
			{
				String strExecutionTime=executionTime.getExecutionTime();
				DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
				LocalDateTime inputExecutionTime=LocalDateTime.parse(strExecutionTime, formatter);
				Integer requestId=executionTime.getRequestId();
				String strIssueTime=gcRepo.getGenericCodeIssueTimeRepo(requestId);
				LocalDateTime issueTime=LocalDateTime.parse(strIssueTime.substring(0, 16), formatter);
				
				try
				{
					if
					(
							inputExecutionTime.isBefore(LocalDateTime.now()) &&
							inputExecutionTime.isAfter(issueTime)
					)
					{
						gcRepo.multipleGenericCodeExecutionTimeRepo(inputExecutionTime, requestId);
						rowsAffected++;
					}
					else
						System.out.println("Future timing values not allowed in "+requestId);
				}
				catch (Exception e)
				{
					System.out.println("Exception occured while updating execution time for element code request ID "
					+requestId+" and outage execution time "+inputExecutionTime);
					e.printStackTrace();
				}
				finally
				{
					if(listNonApprovedExeTime.iterator().hasNext())
						continue;
				}
			}
		}
		catch (Exception e)
		{
			System.out.println("Exception occurred in multipleElementCodeExecutionTime ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Cancel generic code
	public int cancelGenericCode(Integer generic_request_id, String cancel_op_remarks)
	{
		int rowsAffected=0;
		
		try
		{
			rowsAffected=gcRepo.cancelGenericCodeRepo(generic_request_id);
			//cancel_op_remarks
		}
		catch(Exception e)
		{
			System.out.println("Exception in cancelGenericCode ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Get the list of all the optional remarks entered by ST and OP
	public List<GetRemainingOptionalRemarksDTO> fetchOptionalRemarks(Integer request_id)
	{
		List<GetRemainingOptionalRemarksDTO> getRemainingOptionalRemarks=null;
		
		try
		{
			getRemainingOptionalRemarks=gcRepo.fetchOptionalRemarksRepo(request_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchOptionalRemarks ...");
			e.printStackTrace();
		}
		
		return getRemainingOptionalRemarks;
	}
	
	//Insert the optional remarks
	public int insertOptionalRemarks(InsertOptionalRemarksDTO insertOptionalRemarks, String username)
	{
		Integer request_id=insertOptionalRemarks.getRequest_id();
		String remarks=insertOptionalRemarks.getRemarks();
		String outageType=insertOptionalRemarks.getOutageType();
		int rowsAffected=0, cb_user_id=0, status_id=0;
		
		if(remarks.length()>0)
		{
			try
			{
				cb_user_id=gcRepo.fetchGenericCodeOperatorUserIdRepo(username);
				
				switch(outageType)
				{
					case "PLANNED":
						status_id=gcRepo.getPlannedStatusIdOptionalRemarks(request_id);
					break;
					
					case "OPPORTUNITY":
						status_id=gcRepo.getOpportunityStatusIdOptionalRemarks(request_id);
					break;
						
					case "EMERGENCY":
						status_id=gcRepo.getEmergencyStatusIdOptionalRemarks(request_id);
					break;
						
					case "FORCED":
						status_id=gcRepo.getForcedStatusIdOptionalRemarks(request_id);
					break;
					
					case "TRIPPING":
						status_id=gcRepo.getTrippingStatusIdOptionalRemarks(request_id);
					break;
					
					case "GENERIC":
						status_id=gcRepo.getGenericStatusIdOptionalRemarks(request_id);
					break;
					
					case "ELEMENT":
						status_id=gcRepo.getElementStatusIdOptionalRemarks(request_id);
					break;
						
					default:
						System.out.println("Invalid outageType ...");
					break;
				}
				
				rowsAffected=gcRepo.insertOptionalRemarksRepo(request_id, remarks, cb_user_id, username, status_id);
			}
			catch(Exception e)
			{
				System.out.println("Exception in insertOptionalRemarks ...");
				e.printStackTrace();;
			}
		}
		else
			System.out.println("Optional remarks not entered ...");
		
		return rowsAffected;
	}
	
	//service method for ATC Violation message report(RM)
	public List<Object[]> getAtcViolationCountsByMonth(int month) {
        return gcRepo.getAtcViolationCountsByMonth(month);
    }
}
