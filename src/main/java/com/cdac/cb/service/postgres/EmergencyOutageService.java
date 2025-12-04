package com.cdac.cb.service.postgres;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.cdac.cb.dailyPlannedOutageScheduler.FetchDailyPlannedOutageService;
import com.cdac.cb.dailyPlannedOutageScheduler.SchedulerJson;
import com.cdac.cb.dto.oracle.FetchOutElementsFromOracleDTO;
import com.cdac.cb.dto.oracle.FetchOwnersForcedEmergencyDTO;
import com.cdac.cb.dto.oracle.GetRevivalDateAndTimeRevivedOutsideCBDTO;
import com.cdac.cb.dto.oracle.OracleVerificationForIssueCodeDto;
import com.cdac.cb.dto.oracle.PushEmergencyOutageDateTimeToRealTimeOutageTableDTO;
import com.cdac.cb.dto.postgres.BetweenDatesDTO;
import com.cdac.cb.dto.postgres.CommonIssueCodeDTO;
import com.cdac.cb.dto.postgres.CreateEmergencyOutageCodeDto;
import com.cdac.cb.dto.postgres.CustomReportRequest;
import com.cdac.cb.dto.postgres.CustomReportsGenUnitResultDto;
import com.cdac.cb.dto.postgres.CustomReportsResultDto;
import com.cdac.cb.dto.postgres.DashElementOutViewDetailsDto;
import com.cdac.cb.dto.postgres.DashTransEleOutResultDto;
import com.cdac.cb.dto.postgres.DenyEmergencyOutageCodeRequestDto;
import com.cdac.cb.dto.postgres.DownloadEmergencyFileFromHardDiskDTO;
import com.cdac.cb.dto.postgres.FetchAllElementsAfterRevivalDTO;
import com.cdac.cb.dto.postgres.FetchAllElementsForRevivalDTO;
import com.cdac.cb.dto.postgres.FetchEmergencyRecordAfterRevivalCancelDTO;
import com.cdac.cb.dto.postgres.GetAllRemarksEmergencyDTO;
import com.cdac.cb.dto.postgres.GetConsentCommentsDTO;
import com.cdac.cb.dto.postgres.GetElementIDEntityIDForMailDTO;
import com.cdac.cb.dto.postgres.GetElementIDTypeForConsentDTO;
import com.cdac.cb.dto.postgres.ListOfCodesWithoutExeTimeEntryDto;
import com.cdac.cb.dto.postgres.ListOfLinesInNonAutoDto;
import com.cdac.cb.dto.postgres.MultipleEmergencyExecutionRevivalDto;
import com.cdac.cb.dto.postgres.MultipleEmergencyOutageExecutionDto;
import com.cdac.cb.dto.postgres.OutageRequestDTO;
import com.cdac.cb.dto.postgres.StatsForEmergencyOutageTableDTO;
import com.cdac.cb.dto.postgres.UpdateEmergencyOutageCodeExecutionTimeDto;
import com.cdac.cb.dto.postgres.UpdateEmergencyRemarksDTO;
import com.cdac.cb.dto.postgres.UpdateEmergencyRevivalExecutionTimeDTO;
import com.cdac.cb.model.postgres.EmergencyOutageRequests;
import com.cdac.cb.repository.oracle.EmergencyOracleRepo;
import com.cdac.cb.repository.postgres.AutoRecloserCaseRepo;
import com.cdac.cb.repository.postgres.EmergencyOutageRepo;
import com.cdac.cb.service.oracle.AutoReclosureOracleService;
import com.cdac.cb.service.oracle.EmergencyOracleService;

@Service
public class EmergencyOutageService
{
	@Autowired
	private EmergencyOutageRepo emergencyOutageRepo;
	
	@Autowired
	private EmergencyOracleRepo emergencyOracleRepo;
	
	@Autowired
	private ApprovedOutageService approvedOutageService;
	
	@Autowired
	private EmergencyOracleService emergencyOracleService;
	
	@Autowired
	private FetchDailyPlannedOutageService fetchDailyPlannedOutageService;
	
	@Autowired
	private GeneralMailService generalMailService;
	
	@Autowired
	private AutoRecloserCaseRepo autoRecloserCaseRepo;
	
	@Autowired
	private AutoReclosureOracleService autoReclosureOracleService;
	
	private static final Logger log=LogManager.getLogger(EmergencyOutageService.class);
	
	//Get stats for emergency outage table on operator homepage
	public StatsForEmergencyOutageTableDTO getCountPendingRequests()
	{
		StatsForEmergencyOutageTableDTO getEmergencyRequestCount=null;
		
		try
		{
			getEmergencyRequestCount=emergencyOutageRepo.getCountPendingRequestsRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in EmergencyOutageService ... ");
			e.printStackTrace();
		}
		
		return getEmergencyRequestCount;
	}
	
	//Get emergency revival stats (not used in FE)
	/*public StatsForEmergencyRevivalTableDTO getCountPendingRevivals()
	{
		StatsForEmergencyRevivalTableDTO getEmergencyRequestCount=null;
		
		try
		{
			getEmergencyRequestCount=emergencyOutageRepo.getCountPendingRevivalsRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in getCountPendingRevivals ... ");
			e.printStackTrace();
		}
		
		return getEmergencyRequestCount;
	}*/
	
	//Fetch all emergency records between input dates
	public List<EmergencyOutageRequests> getAllEmergencyRecordsBetweenDates(BetweenDatesDTO betweenDates)
	{
		List<EmergencyOutageRequests> res=null;
		String strFromDate=betweenDates.getFromDate();
		String strToDate=betweenDates.getToDate();
		DateTimeFormatter format=DateTimeFormatter.ofPattern("yyyy-MM-dd");
		LocalDate fromDate=LocalDate.parse(strFromDate, format);
		LocalDate toDate=LocalDate.parse(strToDate, format);
		
		try
		{
			res=emergencyOutageRepo.getAllEmergencyRecordsBetweenDatesRepo(fromDate, toDate);
		}
		catch(Exception e)
		{
			System.out.println("Exception in getAllEmergencyRecordsBetweenDates ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	/*Fetch list of pending emergency outage requests
	 * To be marked obsolete and replaced by @GetMapping("/getAllEmergencyOutageRequests")
	 */
	/*public List<EmergencyOutageRequests> getAllPendingEmergencyOutageRequests()
	{
		List<EmergencyOutageRequests> res=null;
		try
		{
			res=emergencyOutageRepo.getAllPendingEmergencyOutageRequestsRepo();
		}
		catch (Exception e)
		{
			System.out.println("Exception in EmergencyOutageService ... ");
			e.printStackTrace();
		}
		return res;
	}*/
	
	//Fetch selected emergency record details (common for all view buttons)
	public EmergencyOutageRequests fetchSelectedEmergencyOutage(Integer emergencyRequestId)
	{
		EmergencyOutageRequests res=null;
		try
		{
			res=emergencyOutageRepo.fetchSelectedEmergencyOutageRepo(emergencyRequestId);
		}
		catch (Exception e)
		{
			System.out.println("Exception in getAllPendingEmergencyOutageRequests.");
			e.printStackTrace();
		}
		return res;
	}
	
	/*Select one request from the above list
	 * To be marked obsolete and replaced by @GetMapping("/getSelectedEmergencyOutageRequest")
	 */
	/*public EmergencyOutageRequests getSelectedPendingEmergencyOutageRequestDetails(Integer emergency_request_id)
	{
		EmergencyOutageRequests res=null;
		
		try
		{
			res=emergencyOutageRepo.getSelectedPendingEmergencyOutageRequestDetailsRepo(emergency_request_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in EmergencyOutageService ... ");
			e.printStackTrace();
		}
		return res;
	}*/
	
	/*Get all the details of the selected emergency outage request in the View Issued Codes page
	 * To be marked obsolete and replace by @GetMapping("/getSelectedEmergencyOutageRequest") ...
	 */
	/*public EmergencyOutageRequests getSelectedEmergencyOutageViewCodes(Integer emergencyRequestId)
	{
		EmergencyOutageRequests res=null;
		
		try
		{
			res=emergencyOutageRepo.getSelectedEmergencyOutageViewCodesRepo(emergencyRequestId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in getSelectedPendingEmergencyOutageViewCodes ...");
		}
		
		return res;
	}*/
	
	//Download emergency outage image uploaded by stakeholder during new request
	/*public DownloadEmergencyFileDTO downloadEmergencyOutageImage(Integer emergencyRequestId, int outageType)
	{
		byte[] emergencyOutageImage=null;
		String fileTypeExt=null, newFileName=null, mimeType=null;
		Integer maxFileId=null;
		
		try
		{
			maxFileId=emergencyOutageRepo.getMaxFileId(emergencyRequestId, outageType);
			
			emergencyOutageImage=emergencyOutageRepo.downloadEmergencyOutageImageRepo(emergencyRequestId, outageType,
			maxFileId);
			
			if(emergencyOutageImage!=null)
			{
				mimeType=Files.probeContentType(Files.createTempFile("temp", ".pdf"));
				if(mimeType==null)
					mimeType=MimeTypeUtils.APPLICATION_OCTET_STREAM_VALUE;
				fileTypeExt=MimeTypeUtils.parseMimeType(mimeType).getSubtype();
				newFileName="emergency_outage_request_"+emergencyRequestId+"."+fileTypeExt;
			}
		}
		catch(Exception e)
		{
			System.out.println("Exception in downloadEmergencyOutageImage ... ");
			e.printStackTrace();
		}
		
		return new DownloadEmergencyFileDTO(newFileName, emergencyOutageImage);
	}*/
	
	//Issue emergency outage code
	public int createEmergencyOutageCode(CreateEmergencyOutageCodeDto emOutageDto)
	{
		List<OracleVerificationForIssueCodeDto> res=null;
		Integer emergencyRequestId=emOutageDto.getEmergency_request_id();
		String elementName=emergencyOutageRepo.getElementNameFromEmergencyReqIdRepo(emergencyRequestId);
		String outageTag=emOutageDto.getOutageTag();
		int outageTagId=emOutageDto.getOutageTagId();
		int rowsAffected=0, finalResult=0;
		String emailSubject=null, emailBody=null;
		//String mailSub1="Emergency request ID: ", mailSub2=" Outage code: ";
		String mailSub1="Emergency outage code for ", mailSub2=" issued at ";
		String mailBody1="Emergency outage code ", mailBody2=" issued for request ID ";
		String strOutageCodeIssueTime=null;
		List<String> sendToList=new ArrayList<>();
		List<String> result=new ArrayList<>();
		List<Integer> ownerIdList=new ArrayList<>();
		GetElementIDTypeForConsentDTO dtoElementList=null;
		List<FetchOwnersForcedEmergencyDTO> dtoOwnerList=null;
		
		//Get element type and element id to find element owner list
		dtoElementList=emergencyOutageRepo.elementIdAndTypeForMailsRepo(emergencyRequestId);
		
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
		
		//Get list of email address of associated stakeholders
		//sendToList=emergencyOutageRepo.getEmailOfAssociatedUsersRepo(emergencyRequestId);
		
		//Check if element is already out or not.
		res=emergencyOracleService.checkElementOutageStatusEmergencyInReportingDB(elementName);
		
		if(res.size()==0)
		{
			String cbOutageCode=approvedOutageService.generateGridCode();
			String operatorRemarks=emOutageDto.getUtility_remarks();
			String otherLDCCodes=emOutageDto.getOtherLDCCodes();
			
			System.out.println("Data to be updated while issuing emergency outage code ...");
			System.out.println("Emergency request ID: "+emergencyRequestId);
			System.out.println("Outage code: "+cbOutageCode);
			System.out.println("Operator remarks: "+operatorRemarks);
			System.out.println("Other LDC codes: "+otherLDCCodes);
			System.out.println("Outage tag: "+outageTag);
			System.out.println("Outage tag ID: "+outageTagId);
			
			try
			{
				//Issue the outage code
				rowsAffected=emergencyOutageRepo.createEmergencyOutageCodeRepo(emergencyRequestId, cbOutageCode,
				operatorRemarks, otherLDCCodes, outageTag, outageTagId);
				System.out.println("Emergency outage code successfully issued ...");
				
				//Append the current emergency request ID and the newly generated outage code string to email subject
				strOutageCodeIssueTime=emergencyOutageRepo.getOutageCodeIssueTime(emergencyRequestId);
				strOutageCodeIssueTime=strOutageCodeIssueTime.substring(11, 16);
				mailSub1=mailSub1+elementName;
				mailSub2=mailSub2+strOutageCodeIssueTime+" hours";
				
				//Append the current emergency request ID and the newly generated outage code string to email subject
				mailBody1=mailBody1+cbOutageCode;
				mailBody2=mailBody2+emergencyRequestId;
				
				//Create the final mail subject and mail body strings to be sent
				emailSubject=mailSub1+mailSub2;
				emailBody=mailBody1+mailBody2+".";
				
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
				System.out.println("Email sent successfully for emergency request ID: "+emergencyRequestId);
			}
			catch(Exception e)
			{
				System.out.println("Exception in either creating emergency outage code or sending mail ...");
				e.printStackTrace();
			}
		}
		else
			System.out.println(elementName+" is already out.");
		
		if(rowsAffected>0 && result!=null)
			finalResult=1;
		
		return finalResult;
	}
	
	//Issue emergency revival code
	public int issueEmergencyRevivalCode(CommonIssueCodeDTO issueEmergencyRevivalCode)
	{
		List<OracleVerificationForIssueCodeDto> res=null;
		Integer emergencyReqId=issueEmergencyRevivalCode.getRequestId();
		String elementName=emergencyOutageRepo.getElementNameFromEmergencyReqIdRepo(emergencyReqId);
		String otherLDCCodes=issueEmergencyRevivalCode.getOtherLDCCodes();
		int rowsAffected=0;
		String emailSubject=null, emailBody=null;
		//String mailSub1="Element name: ", mailSub2=" Revival code: ";
		String mailSub1="Emergency Revival Code for ", mailSub2=" issued at ";
		String mailBody1="Revival code ", mailBody2=" issued for element name ";
		String strRevivalCodeIssueTime=null;
		Set<String> sendToSet=new HashSet<>();
		List<String> sendToList=null;
		List<String> result=new ArrayList<>();
		GetElementIDEntityIDForMailDTO idForMail=null;
		List<FetchOwnersForcedEmergencyDTO> ownerList=new ArrayList<>();
		
		res=emergencyOracleService.checkElementOutageStatusEmergencyInReportingDB(elementName);
		
		if(res.size()!=0)
		{
			try
			{
				//Create revival code string and update emergency_outage_requests table
				String cbRevivalCode=approvedOutageService.generateGridCode();
				rowsAffected=emergencyOutageRepo.issueEmergencyRevivalCodeRepo(emergencyReqId, cbRevivalCode,
				otherLDCCodes);
				
				//Element ID and Element type to get associated owners
				idForMail=emergencyOutageRepo.getElementIDEntityIDForMailRepo(emergencyReqId);
				
				//Get owners of the revival element from Oracle
				ownerList=emergencyOracleService.fetchOwnersForcedEmergencyElement(idForMail.getElement_id(), idForMail.getElement_type());
				
				//Get list of email address of associated stakeholders
				for(FetchOwnersForcedEmergencyDTO owner:ownerList)
					sendToSet.addAll(emergencyOutageRepo.getEmailOfAssociatedUsersForRevivalRepo(owner.getId()));
				
				sendToList=new ArrayList<>(sendToSet);
				sendToList.add("wrldccodebook@grid-india.in");
				
				//Append the current emergency request ID and the newly generated outage code string to email subject
				strRevivalCodeIssueTime=emergencyOutageRepo.getRevivalCodeIssueTimeRepo(emergencyReqId);
				strRevivalCodeIssueTime=strRevivalCodeIssueTime.substring(11, 16);
				mailSub1=mailSub1+elementName;
				mailSub2=mailSub2+strRevivalCodeIssueTime+" hours";
				
				//Append the current emergency request ID and the newly generated outage code string to email subject
				mailBody1=mailBody1+cbRevivalCode;
				mailBody2=mailBody2+elementName;
				
				//Create the final mail subject and mail body strings to be sent
				emailSubject=mailSub1+mailSub2;
				emailBody=mailBody1+mailBody2+".";
				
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
				System.out.println("Email sent successfully for emergency request ID: "+emergencyReqId);
			}
			catch(Exception e)
			{
				System.out.println("Exception in emergency outage service ... ");
				e.printStackTrace();
			}
		}
		else
			System.out.println(elementName+" is already revived");
		
		return rowsAffected;
	}
	
	public int Savingemergencyoutagerequest(OutageRequestDTO outageRequestDTO, String username)
	{
		String emailSubject=null, emailBody=null;
		//String mailSub1="Emergency request ID: ", mailSub2=" Outage code: ";
		String mailSub1="Emergency outage code for ", mailSub2=" issued at ";
		String mailBody1="Emergency outage code ", mailBody2=" issued for request ID ";
		String strOutageCodeIssueTime=null;
		List<String> sendToList=new ArrayList<>();
		List<String> resultMail=new ArrayList<>();
		List<Integer> ownerIdList=new ArrayList<>();
		//GetElementIDTypeForConsentDTO dtoElementList=null;
		List<FetchOwnersForcedEmergencyDTO> dtoOwnerList=null;
		
		log.info("username is {}",username);
		
		String stakeholder_name=outageRequestDTO.getStakeholder_name();
		int requester_id=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(stakeholder_name);
		log.info("requester id {}",requester_id);
		String cb_outage_code=approvedOutageService.generateGridCode();
		log.info(cb_outage_code);
		
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		String dateTimeInput = outageRequestDTO.getStart_date().trim();
		LocalDateTime start_date = LocalDateTime.parse(dateTimeInput, formatter);

		log.info("start_date is {}", start_date);
		
		String dateTimeInput1 = outageRequestDTO.getEnd_date().trim();
		LocalDateTime end_date = LocalDateTime.parse(dateTimeInput1, formatter);
		//LocalDateTime end_date=LocalDateTime.parse(outageRequestDTO.getEnd_date(), formatter);
		log.info("start_date is {}", end_date);
		
		LocalDateTime previous_maintenance_date=null, temp=null;
		String dateTimeInput2 = outageRequestDTO.getPrevious_maintenance_date().trim();
		/*if(dateTimeInput2.length()>0)
			previous_maintenance_date=LocalDateTime.parse(dateTimeInput2, formatter);*/

		//Previous maintenance date is optional field.
		if(dateTimeInput2.length()>0)
		{
			temp=LocalDateTime.parse(dateTimeInput2, formatter);
			
			if(temp.isBefore(LocalDateTime.now()))
				previous_maintenance_date=temp;
			else
			{
				System.out.println("Previous maintenance date should be past only.");
				return 0;
			}
		}
		
		int result=0;
		
		List<OracleVerificationForIssueCodeDto> res=null;
		
		res=emergencyOracleService.checkElementOutageStatusEmergencyInReportingDB(outageRequestDTO.getElement_name());
		
		if(res.size()==0)
		{
			try
			{
				result=emergencyOutageRepo.Savingemergencyoutagereq(outageRequestDTO.getEntity_id(),
						outageRequestDTO.getElement_id(), outageRequestDTO.getElement_name(),
						outageRequestDTO.getElement_type(), stakeholder_name, requester_id, start_date,
						end_date, outageRequestDTO.getOutage_frequency(), outageRequestDTO.getRequester_remarks(),
						outageRequestDTO.getEmergency_outage_reason(), previous_maintenance_date, outageRequestDTO.getSite_officer_name(),
						outageRequestDTO.getSite_officer_phoneno(), outageRequestDTO.getUtility_remarks(),outageRequestDTO.getSldc_remarks(),
						outageRequestDTO.getOutage_impact_area(), outageRequestDTO.getOutage_tag(),outageRequestDTO.getOutage_tag_id(),
						cb_outage_code,outageRequestDTO.getOther_ldc_codes());
			}
			catch(Exception e)
			{
				System.out.println(e.getMessage());
			}
			
			if(result!=0)
			{
				try
				{
					//byte[] eo_image=null;
					log.info("control come here");
					if(outageRequestDTO.getEo_image()!=null)
					{
						log.info("control come here or not");
						//eo_image=outageRequestDTO.getEo_image().getBytes();
						//emergencyOutageRepo.SavingemergencyDatails(result,eo_image);
						uploadFileToHardDisk(result, outageRequestDTO.getEo_image(), 1);
					}
					else
					{
						log.info("control come in else part");
						//emergencyOutageRepo.SavingemergencyDatails(result,eo_image);
						log.info("Saved");
					}
					
					//Get list of email address of associated stakeholders
					//sendToList=emergencyOutageRepo.getEmailOfAssociatedUsersRepo(result);
					
					//Get element type and element id to find element owner list
					//dtoElementList=elementCodeRepo.elementIdAndTypeForMailsRepo(issueElementCode.getElementCodeRequestId());
					
					//Get associated owners
					dtoOwnerList=emergencyOracleService.fetchOwnersForcedEmergencyElement
							(
									outageRequestDTO.getElement_id(),
									outageRequestDTO.getElement_type()
							);
					
					for(FetchOwnersForcedEmergencyDTO dto:dtoOwnerList)
						ownerIdList.add(dto.getId());
					
					//Get email of CB users mapped with owners of currently selected auto-reclosure id
					sendToList=autoRecloserCaseRepo.getEmailOfAssociatedUsersRepo(ownerIdList);
					sendToList.add("wrldccodebook@grid-india.in");
					
					//Append the current emergency request ID and the newly generated outage code string to email subject
					strOutageCodeIssueTime=emergencyOutageRepo.getOutageCodeIssueTime(result);
					strOutageCodeIssueTime=strOutageCodeIssueTime.substring(11, 16);
					mailSub1=mailSub1+outageRequestDTO.getElement_name();
					mailSub2=mailSub2+strOutageCodeIssueTime+" hours";
					
					//Append the current emergency request ID and the newly generated outage code string to email subject
					mailBody1=mailBody1+cb_outage_code;
					mailBody2=mailBody2+result;
					
					//Create the final mail subject and mail body strings to be sent
					emailSubject=mailSub1+mailSub2;
					emailBody=mailBody1+mailBody2+".";
					
					/*Pass the list of email address of associated users, subject and body to
					 * the email service created by Shubham Singh. 
					 */
					System.out.println("Data to be sent over mail ...");
					System.out.println("Recipient list: \n"+sendToList.toString());
					System.out.println("Subject: "+emailSubject);
					System.out.println("Body: "+emailBody);
					
					//Send the email
					resultMail=generalMailService.emailService(emailSubject, emailBody, sendToList);
					System.out.println(resultMail);
					System.out.println("Email sent successfully for emergency request ID: "+result);
				}
				catch(Exception e)
				{
					System.out.println(e.getMessage());
				}
			}
		}
		else
			System.out.println(outageRequestDTO.getElement_name()+" is already out ...");
		
		return result;
	}
	
	//Get all emergency outage remarks for editing by operator
	public GetAllRemarksEmergencyDTO getAllRemarksEmergency(Integer emergency_request_id)
	{
		GetAllRemarksEmergencyDTO dto=null;
		
		try
		{
			dto=emergencyOutageRepo.getAllRemarksEmergencyRepo(emergency_request_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in getAllRemarksEmergency ...");
			e.printStackTrace();
		}
		
		return dto;
	}
	
	//update remarks after push to oracle
	public int updateRemarksAfterPTO(UpdateEmergencyRemarksDTO dto)
	{
		System.out.println("Service entry ... updateRemarksAfterPTO");
		
		int rowsAffetcedPG=0, rowsAffetcedORA=0;
		StringBuilder oracleReasonBuilder = new StringBuilder();
		String oracleReason=null;
		
		System.out.println("Now appending all the remarks together ...");
		
		if (dto.getEmergency_outage_reason() != null)
		    oracleReasonBuilder.append(dto.getEmergency_outage_reason());

		if (dto.getOutage_code_issue_remarks() != null)
		    oracleReasonBuilder.append(dto.getOutage_code_issue_remarks());

		if (dto.getOutage_impact_area() != null)
		    oracleReasonBuilder.append(dto.getOutage_impact_area());

		if (dto.getRequester_remarks() != null)
		    oracleReasonBuilder.append(dto.getRequester_remarks());

		if (dto.getSldc_remarks() != null)
		    oracleReasonBuilder.append(dto.getSldc_remarks());

		if (dto.getUtility_remarks() != null)
		    oracleReasonBuilder.append(dto.getUtility_remarks());

		oracleReason = oracleReasonBuilder.toString();
		System.out.println("oracleReason: "+oracleReason);
		
		try
		{
			System.out.println("oracle_record_id: "+dto.getOracle_record_id());
			System.out.println("Now calling oracle update function ...");
			rowsAffetcedORA=autoReclosureOracleService.updateOutageReason(dto.getOracle_record_id(), oracleReason);
			System.out.println("Returned successfully after updating reason in oracle ...");
		}
		catch(Exception e)
		{
			System.out.println("Exception in updating outage reason in Oracle ...");
			e.printStackTrace();
		}
		
		if(rowsAffetcedORA>0)
		{
			System.out.println("Since Oracle update is success, now updating PostgreSQL ...");
			
			try
			{
				System.out.println("Updated remarks ...");
				System.out.println("getRequester_remarks: "+dto.getRequester_remarks());
				System.out.println("getEmergency_outage_reason: "+dto.getEmergency_outage_reason());
				System.out.println("getUtility_remarks: "+dto.getUtility_remarks());
				System.out.println("getSldc_remarks: "+dto.getSldc_remarks());
				System.out.println("getOutage_impact_area: "+dto.getOutage_impact_area());
				System.out.println("getOutage_code_issue_remarks: "+dto.getOutage_code_issue_remarks());
				System.out.println("getEmergency_request_id: "+dto.getEmergency_request_id());
				
				rowsAffetcedPG=emergencyOutageRepo.updateRemarksAfterPTORepo
						(
								dto.getRequester_remarks(),
								dto.getEmergency_outage_reason(),
								dto.getUtility_remarks(),
								dto.getSldc_remarks(),
								dto.getOutage_impact_area(),
								dto.getOutage_code_issue_remarks(),
								dto.getEmergency_request_id()
						);
				
				System.out.println("Updated remarks in PostgreSQL successfully ...");
			}
			catch(Exception e)
			{
				System.out.println("Exception in updating outage reason in PostgreSQL ...");
				e.printStackTrace();
			}
		}
		else
			System.out.println("As update in Oracle failed, reason will not be updated in PostgreSQL as well.");
		
		if(rowsAffetcedORA>0 && rowsAffetcedPG>0)
		{
			System.out.println("Service exit ... updateRemarksAfterPTO");
			return 2;
		}
		else if(rowsAffetcedORA==0)
		{
			System.out.println("Service exit ... updateRemarksAfterPTO");
			return -1;
		}
		else if(rowsAffetcedORA>0 && rowsAffetcedPG==0)
		{
			System.out.println("Service exit ... updateRemarksAfterPTO");
			return -2;
		}
		else
		{
			System.out.println("Service exit ... updateRemarksAfterPTO");
			return 0;
		}
	}
	
	//Deny outage
	public int denyEmergencyOutageCodeRequest(DenyEmergencyOutageCodeRequestDto denyEmergencyOutageCodeRequestDto)
	{
		int rowsAffected=0;
		String emergency_request_denied_remarks=denyEmergencyOutageCodeRequestDto.getEmergency_request_denied_remarks();
		Integer emergency_request_id=denyEmergencyOutageCodeRequestDto.getEmergency_request_id();
		try
		{
			rowsAffected=emergencyOutageRepo.denyEmergencyOutageCodeRequestRepo
			(emergency_request_denied_remarks, emergency_request_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in EmergencyOutageService ... ");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Fetch list of all outage requests that have been denied
	/*public List<EmergencyOutageRequests> getDeniedEmergencyOutageRequests()
	{
		List<EmergencyOutageRequests> res=null;;
		try
		{
			res=emergencyOutageRepo.getDeniedEmergencyOutageRequestsRepo();
		}
		catch (Exception e)
		{
			System.out.println("Exception in EmergencyOutageService ... ");
			e.printStackTrace();
		}
		return res;
	}*/
	
	//Get the list of users from whom consent is to be taken
	/*public List<GetConsentEntitiesDTO> fetchConsentEntitiesForEmergencyOutageElement(Integer emergencyReqId)
	{
		System.out.println("In service ... getTodaysIssuedCodesHomepageWS");
		
		List<GetConsentEntitiesDTO> res=null;
		List<GetConsentEntitiesDTO> resFinal=new ArrayList<>();
		boolean visible=false;
		int elementId=0;
		String elementType=null;
		List<String> userList=null;
		
		try
		{
			System.out.println("Fetching all codes issued today to all users ...");
			res=emergencyOutageRepo.fetchConsentEntitiesRepo(userId);
			
			if(!res.isEmpty())
			{
				System.out.println("Codes issued today ...");
				
				System.out.println("Codes will be displayed to "+username+" if element is present and associated.");
				
				for(GetConsentEntitiesDTO dto:res)
				{
					System.out.println("Now checking for "+dto.getRequest_id());
					
					System.out.println("Checking association with requestId and element:");
					System.out.println(dto.getRequest_id()+"::"+dto.getElement_name());
					
					switch(dto.getOutage_type())
					{
						case "PLANNED":
							elementId=genericCodeRequestRepo.getPlannedElementIdRepo(dto.getRequest_id());
							elementType=approvedOutageRequestsRepository.getElementTypePlanned(dto.getRequest_id());
							System.out.println("Planned: "+dto.getRequest_id()+" Element: "+elementId+" Type: "+elementType);
						break;
						
						case "EMERGENCY":
							elementId=genericCodeRequestRepo.getEmergencyElementIdRepo(dto.getRequest_id());
							elementType=approvedOutageRequestsRepository.getElementTypeEmergency(dto.getRequest_id());
							System.out.println("Emergency: "+dto.getRequest_id()+" Element: "+elementId+" Type: "+elementType);
						break;
						
						case "FORCED":
							elementId=genericCodeRequestRepo.getForcedElementIdRepo(dto.getRequest_id());
							elementType=approvedOutageRequestsRepository.getElementTypeForced(dto.getRequest_id());
							System.out.println("Forced: "+dto.getRequest_id()+" Element: "+elementId+" Type: "+elementType);
						break;
						
						case "ELEMENT_TRIP":
							elementId=genericCodeRequestRepo.getElementTripEventElementIdRepo(dto.getRequest_id());
							elementType=approvedOutageRequestsRepository.getElementTypeTripping(dto.getRequest_id());
							System.out.println("Element trip: "+dto.getRequest_id()+" Element: "+elementId+" Type: "+elementType);
						break;
						
						case "OPPORTUNITY":
							elementId=genericCodeRequestRepo.getOpportunityElementIdRepo(dto.getRequest_id());
							elementType=approvedOutageRequestsRepository.getElementTypeOpportunity(dto.getRequest_id());
							System.out.println("Opportunity: "+dto.getRequest_id()+" Element: "+elementId+" Type: "+elementType);
						break;
						
						default:
							System.out.println("Invalid record fetched for stakeholder homepage Issued Codes table.");
						break;
					}
					
					System.out.println("Checking association ...");
					System.out.println("elementId: "+elementId);
					System.out.println("getElement_type: "+elementType);
					System.out.println("username: "+username);
					visible=emergencyOutageRequestService.checkElementAssociation(elementId, elementType, username);
					System.out.println("visible: "+visible);
					
					if(visible==true)
					{
						System.out.println(dto.getRequest_id()+" visible to "+username);
						resFinal.add(dto);
					}
					else
					{
						System.out.println(dto.getRequest_id()+" not visible to "+username);
						
						System.out.println("Checking for requester mapping ...");
						userList=genericCodeRequestRepo.getRequestersMappedWithLoginUser(dto.getRequest_id());
						if(userList.contains(username))
						{
							System.out.println(dto.getRequest_id()+" visible to "+username);
							resFinal.add(dto);
						}
						else
							System.out.println(dto.getRequest_id()+" not visible to "+username);
						
						//continue;
					}
				}
			}
			else
				System.out.println("No consents asked today ...");
		}
		catch(Exception e)
		{
			System.out.println("Exception in getListOfGenericCodesIssuedTodayWS ...");
			e.printStackTrace();
		}
		
		System.out.println("Exit service ... getListOfGenericCodesIssuedTodayWS");
		
		return resFinal;
		
		List<GetConsentEntitiesDTO> listStakeHolder=null;
		int userId=emergencyOutageRepo.getRequesterIdFromEmergencyRequestIdRepo(emergencyReqId);
		
		try
		{
			listStakeHolder=emergencyOutageRepo.fetchConsentEntitiesRepo(userId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchConsentEntitiesForEmergencyOutageElement ...");
			e.printStackTrace();
		}
		
		return listStakeHolder;
	}*/
	
	//Upload file to hard disk
	public int uploadFileToHardDisk(Integer emergencyRequestId, MultipartFile consentFile, int outageType)
	{
		System.out.println("Service call start ... uploadFileToHardDisk");
		
		SchedulerJson sj=fetchDailyPlannedOutageService.getSchedulerFileData();
		String uploadFolderPath=sj.getForcedEmergencyFileUploadPath();
		File uploadFolder=new File(uploadFolderPath);
		String uploadFilePath=null;
		File uploadFile=null;
		int rowsAffected=0;
		
		System.out.println("Try to upload the file selected by user from FE");
		//Try to upload the file selected by user from FE
		try
		{
			System.out.println("Check if the file is selected and the file is not empty");
			//Check if the file is selected and the file is not empty
			if(consentFile!=null && !consentFile.isEmpty())
			{
				System.out.println("Check file size 5MB");
				//Check file size 5MB
				if(consentFile.getSize()<5242880)
				{
					if(consentFile.getContentType().contains("application/pdf")||//PDF
					consentFile.getContentType().contains("text/plain")||//Notepad
					consentFile.getContentType().contains("text/csv")||//CSV
					consentFile.getContentType().contains("application/vnd.ms-excel")||//.xls
					consentFile.getContentType().contains("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")||//.xlsx
					consentFile.getContentType().contains("image/jpeg")||//JPG image
					consentFile.getContentType().contains("application/vnd.openxmlformats-officedocument.wordprocessingml.document")||//.docx
					consentFile.getContentType().contains("application/msword"))//.doc
					{
						/*Check if the folder into which file is to be saved into the hard disk of the server
						 * on which this Codebook application is deployed.
						 */
						if(!uploadFolder.exists())
						{
							System.out.println("Downloads folder does not exist, creating Downloads folder ...");
							uploadFolder.mkdirs();
							System.out.println(uploadFolder.getAbsolutePath());
						}
						
						//Check the outage type for file upload
						switch(outageType)
						{
							case 1:
								System.out.println("Emergency_outage_proof_");
								uploadFilePath=uploadFolder+File.separator+"Emergency_outage_proof_"+emergencyRequestId+
								consentFile.getOriginalFilename();
							break;
							
							case 2:
								System.out.println("Generic_");
								uploadFilePath=uploadFolder+File.separator+"Generic_"+emergencyRequestId+
								consentFile.getOriginalFilename();
							break;
							
							case 5:
								System.out.println("Emergency_revival_consent_");
								uploadFilePath=uploadFolder+File.separator+"Emergency_revival_consent_"+emergencyRequestId+
								consentFile.getOriginalFilename();
							break;
							
							case 6:
								System.out.println("Forced_revival_consent_");
								uploadFilePath=uploadFolder+File.separator+"Forced_revival_consent_"+emergencyRequestId+
								consentFile.getOriginalFilename();
							break;
							
							case 7:
								System.out.println("Tripping_revival_consent_");
								uploadFilePath=uploadFolder+File.separator+"Tripping_revival_consent_"+emergencyRequestId+
								consentFile.getOriginalFilename();
							break;
							
							case 8:
								System.out.println("Emergency_outage_consent_");
								uploadFilePath=uploadFolder+File.separator+"Emergency_outage_consent_"+emergencyRequestId+
								consentFile.getOriginalFilename();
							break;
							
							case 9:
								System.out.println("Approved_outage_request_file_");
								uploadFilePath=uploadFolder+File.separator+"Approved_outage_request_file_"+emergencyRequestId+
								consentFile.getOriginalFilename();
							break;
							
							default:
								System.out.println("Invalid option selected ...");
								return 0;
						}
						
						/*Prepare the path by concatenating upload folder path with file name and extension,
						 * along with OS dependent file separator.
						 */
						System.out.println("Create File class object to encapsulate the uploaded file ...");
						uploadFile=new File(uploadFilePath);
						System.out.println(uploadFile.toString());
						
						//Save the file to hard disk
						System.out.println("Save the file to hard disk");
						consentFile.transferTo(uploadFile);
						
						//emergencyOutageRepo.addEmergencyConsentFileRepo(emergencyRequestId, consentFile.getBytes(), 8);
						rowsAffected++;
					}
					else
						System.out.println("Only PDF, Excel, Word, Notepad, CSV and JPG image allowed");
				}
				else
					System.out.println("File size should be more than 0MB and less than 5MB ...");
			}
		}
		catch(IOException e)
		{
			System.out.println("Exception in saving emergency outage consent file to hard disk ...");
			e.printStackTrace();
		}
		
		System.out.println("Exiting service ... uploadFileToHardDisk");
		
		return rowsAffected;
	}
	
	//Download emergency outage files from hard disk
	public DownloadEmergencyFileFromHardDiskDTO downloadEmergencyConsentFileFromHardDisk(Integer emergencyRequestId,
	@RequestParam int outageType)
	{
		System.out.println("Entered service ... downloadEmergencyConsentFileFromHardDisk");
		
		SchedulerJson sj=null;
		String downloadFolderPath=null, mimeType=null, zipFileName=null;
		File zipFile=null, downloadFolder=null;
		File[] matchingFiles=null;
		ZipEntry zip=null;
		byte[] buffer=null;
		int length=0;
		
		System.out.println("Get the scheduler.json config filepath");
		//Get the scheduler.json config filepath
		sj=fetchDailyPlannedOutageService.getSchedulerFileData();
		System.out.println(sj.toString());
		
		System.out.println("Get the folder where the consent file is saved");
		//Get the folder where the consent file is saved
		downloadFolderPath=sj.getForcedEmergencyFileUploadPath();
		System.out.println(downloadFolderPath.toString());
		
		System.out.println("Create an instance of the folder from where files are to be downloaded");
		//Create an instance of the folder from where files are to be downloaded
		downloadFolder=new File(downloadFolderPath);
		System.out.println(downloadFolder.toString());
		
		System.out.println("Check if the file is present as per the uploaded folder path, name and extension");
		//Check if the file is present as per the uploaded folder path, name and extension 
		if(!downloadFolder.exists() || !downloadFolder.isDirectory())
		{
			System.out.println("Downloads folder does not exist ...");
			return null;
		}
		
		//Find the file that contains the emergencyRequestId in its name
		switch(outageType)
		{
			case 1:
				System.out.println("Emergency_outage_proof_");
				matchingFiles=downloadFolder.listFiles((dir, name)->name.contains("Emergency_outage_proof_"+
				emergencyRequestId));
			break;
			
			case 2:
				System.out.println("Generic_");
				matchingFiles=downloadFolder.listFiles((dir, name)->name.contains("Generic_"+
				emergencyRequestId));
			break;
			
			case 5:
				System.out.println("Emergency_revival_consent_");
				matchingFiles=downloadFolder.listFiles((dir, name)->name.contains("Emergency_revival_consent_"+
				emergencyRequestId));
			break;
			
			case 6:
				System.out.println("Forced_revival_consent_");
				matchingFiles=downloadFolder.listFiles((dir, name)->name.contains("Forced_revival_consent_"+
				emergencyRequestId));
			break;
			
			case 7:
				System.out.println("Tripping_revival_consent_");
				matchingFiles=downloadFolder.listFiles((dir, name)->name.contains("Tripping_revival_consent_"+
				emergencyRequestId));
			break;
			
			case 8:
				System.out.println("Emergency_outage_consent_");
				matchingFiles=downloadFolder.listFiles((dir, name)->name.contains("Emergency_outage_consent_"+
				emergencyRequestId));
			break;
			
			case 9:
				System.out.println("Approved_outage_request_file_");
				matchingFiles=downloadFolder.listFiles((dir, name)->name.contains("Approved_outage_request_file_"+
				emergencyRequestId));
			break;
		}
		
		//If no file is found, return null
		if (matchingFiles==null || matchingFiles.length==0)
		{
			System.out.println("No matching files for download ...");
			return null;
		}
		
		System.out.println("Create a name and File instance for the zip file to hold all the matching files to be downloaded");
		//Create a name and File instance for the zip file to hold all the matching files to be downloaded
		zipFileName="Zip_codebook_request_Id_"+emergencyRequestId+"_files.zip";
		zipFile=new File(downloadFolder, zipFileName);
		System.out.println(zipFile.toString());
		
		//Insert each matching file into the zip file
		try(FileOutputStream fos=new FileOutputStream(zipFile); ZipOutputStream zos=new ZipOutputStream(fos))
		{
			for(File f:matchingFiles)
			{
				try(FileInputStream fis=new FileInputStream(f))
				{
					System.out.println("Inserting file "+f.getName()+" into zip file.");
					zip=new ZipEntry(f.getName());//Create a new zip entry to insert the first matching file
					zos.putNextEntry(zip);//Insert the first matched download file into zip
					
					buffer=new byte[1024];
					while((length=fis.read(buffer))>0)
						zos.write(buffer, 0, length);
					
					System.out.println(f.getName()+" inserted into zip file.");
				}
				zos.closeEntry();
			}
			
			System.out.println("Get the file type to check if it is an image, text file, A/V file, doc/sheet/pdf, json/zip, etc.");
			//Get the file type to check if it is an image, text file, A/V file, doc/sheet/pdf, json/zip, etc.
			mimeType=Files.probeContentType(zipFile.toPath());
			System.out.println(mimeType.toString());
			
			//If file type is null, then set it to zip
			mimeType=(mimeType!=null)?mimeType:"application/zip";
		}
		catch(IOException e)
		{
			System.out.println("Exception in Files.probeContentType() ...");
			e.printStackTrace();
		}
		catch(Exception e)
		{
			System.out.println("Exception in downloadEmergencyFileFromHardDisk ...");
			e.printStackTrace();
		}
		
		System.out.println("Service call done ... downloadEmergencyConsentFileFromHardDisk");
		
		return new DownloadEmergencyFileFromHardDiskDTO(new FileSystemResource(zipFile), zipFile.getName(), mimeType);
	}
	
	//Ask consent and upload file to hard disk
	public int dontAskConsentFromSelectedEntities(Integer emergencyRequestId, String[] consentUserNames, String comments,
	MultipartFile consentFile, String username)
	{
		int rowsAffected=0, requestedUserId=0, fileUploadRows=0;
		int requesterUserId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(username);
		//int cbRequestStatusId=emergencyOutageRepo.getRequestStatusBeforeAskingConsentRepo(emergencyRequestId);
		
		try
		{
			//Get the list of users from whom consent is to be asked
			for(String consentUser:consentUserNames)
			{
				/*Add the name and id of operator along with the name and id of stakeholder
				 * to whom consent is going to be asked, into PostgreSQL.
				 */
				try
				{
					requestedUserId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(consentUser);
					emergencyOutageRepo.insertConsentMappingRepo(emergencyRequestId, requesterUserId, requestedUserId);
					rowsAffected++;
				}
				catch(DataIntegrityViolationException ex)
				{
					System.out.println(consentUser+" already present in gridindia.consent_mapping ...");
				}
			}
			
			//Add the consent comments and remarks to PostgreSQL.
			emergencyOutageRepo.insertSubmittedConsentRepo(emergencyRequestId, requesterUserId, comments);
			rowsAffected++;
			
			//Update the status of the emergency request as, consent asked
			emergencyOutageRepo.updateEmergencyRequestConsentAskedRepo(emergencyRequestId);
			rowsAffected++;
		}
		catch(Exception e)
		{
			System.out.println("Exception in inserting consent comments along with usernames ...");
			e.printStackTrace();
		}
		
		//Upload file for asking consent
		fileUploadRows=uploadFileToHardDisk(emergencyRequestId, consentFile, 8);
		rowsAffected=rowsAffected+fileUploadRows;
		
		return rowsAffected;
		
		//Check if consent is being asked for the first time
//		if(cbRequestStatusId==0||cbRequestStatusId==1||cbRequestStatusId==2)
//		{
//			try
//			{
//				//Get the list of users from whom consent is to be asked
//				for(String consentUser:consentUserNames)
//				{
//					/*Add the name and id of operator along with the name and id of stakeholder
//					 * to whom consent is going to be asked, into PostgreSQL.
//					 */
//					requestedUserId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(consentUser);
//					emergencyOutageRepo.insertConsentMappingRepo(emergencyRequestId, requesterUserId,
//							requestedUserId);
//					rowsAffected++;
//				}
//				
//				//Add the consent comments and remarks to PostgreSQL.
//				emergencyOutageRepo.insertSubmittedConsentRepo(emergencyRequestId, requesterUserId, comments);
//				rowsAffected++;
//				
//				//Update the status of the emergency request as, consent asked
//				emergencyOutageRepo.updateEmergencyRequestConsentAskedRepo(emergencyRequestId);
//				rowsAffected++;
//			}
//			catch(Exception e)
//			{
//				System.out.println("Exception in inserting consent comments along with usernames ...");
//				e.printStackTrace();
//			}
//		}
//		
//		//If consent is not being asked for the first time
//		else
//		{
//			try
//			{
//				//Directly insert the consent comments into PostgreSQL
//				emergencyOutageRepo.insertSubmittedConsentRepo(emergencyRequestId, requesterUserId, comments);
//				rowsAffected++;
//				
//				//Update the status of the emergency request as, consent asked
//				emergencyOutageRepo.updateEmergencyRequestConsentAskedRepo(emergencyRequestId);
//				rowsAffected++;
//			}
//			catch(Exception e)
//			{
//				System.out.println("Exception in inserting consent comments without inserting usernames ...");
//				e.printStackTrace();
//			}
//		}
	}
	
	//Ask consent and add file to DB
	/*public int askConsentFromSelectedEntities(Integer emergencyRequestId, String[] consentUserNames, String comments,
	MultipartFile consentFile, String username)
	{
		int rowsAffected=0;
		int requesterUserId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(username);
		int cbRequestStatusId=emergencyOutageRepo.getRequestStatusBeforeAskingConsentRepo(emergencyRequestId);
		int requestedUserId=0;
		
		if(cbRequestStatusId==0||cbRequestStatusId==1||cbRequestStatusId==2)
		{
			try
			{
				for(String consentUser:consentUserNames)
				{
					requestedUserId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(consentUser);
					emergencyOutageRepo.insertConsentMappingRepo(emergencyRequestId, requesterUserId,
					requestedUserId);
					rowsAffected++;
				}
				
				emergencyOutageRepo.insertSubmittedConsentRepo(emergencyRequestId, requesterUserId, comments);
				rowsAffected++;
				emergencyOutageRepo.updateEmergencyRequestConsentAskedRepo(emergencyRequestId);
				rowsAffected++;
			}
			catch(Exception e)
			{
				System.out.println("Exception in inserting consent comments along with usernames ...");
				e.printStackTrace();
			}
		}
		
		else
		{
			try
			{
				emergencyOutageRepo.insertSubmittedConsentRepo(emergencyRequestId, requesterUserId, comments);
				rowsAffected++;
				emergencyOutageRepo.updateEmergencyRequestConsentAskedRepo(emergencyRequestId);
				rowsAffected++;
			}
			catch(Exception e)
			{
				System.out.println("Exception in inserting consent comments without inserting usernames ...");
				e.printStackTrace();
			}
		}
		
		try
		{
			if(consentFile!=null && !consentFile.isEmpty())
			{
				if(consentFile.getSize()<5242880 && consentFile.getContentType().contains("pdf"))
				{
					emergencyOutageRepo.addEmergencyConsentFileRepo(emergencyRequestId,
					consentFile.getBytes(), 8);
					rowsAffected++;
				}
			}
		}
		catch(IOException e)
		{
			System.out.println("Exception in uploading consent file to DB ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}*/
	
	//Fetch consent comments given by stakeholders
	public List<GetConsentCommentsDTO> getConsentComments(Integer emergencyReqId)
	{
		List<GetConsentCommentsDTO> res=null;
		
		try
		{
			res=emergencyOutageRepo.getConsentCommentsRepo(emergencyReqId);
		}
		catch(Exception e)
		{
			System.out.println("Excpetion in emergency outage service ... ");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Get list of requests for which outage code is issued
	/*public List<EmergencyOutageRequests> getListOfRequestsForUpdatingOutageExecutionTime()
	{
		List<EmergencyOutageRequests> res=null;
		try
		{
			res=emergencyOutageRepo.getListOfRequestsForUpdatingOutageExecutionTimeRepo();
		}
		catch (Exception e)
		{
			System.out.println("Exception in EmergencyOutageService ... ");
			e.printStackTrace();
		}
		return res;
	}*/
	
	//Once outage code is issued stakeholder should enter the date and time when outage will be actually taken
	/*public EmergencyOutageRequests getSelectedRequestForUpdatingExecutionTime(Integer emergency_request_id)
	{
		EmergencyOutageRequests res=null;
		
		try
		{
			res=emergencyOutageRepo.getSelectedRequestForUpdatingExecutionTimeRepo(emergency_request_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in EmergencyOutageService ... ");
			e.printStackTrace();
		}
		return res;
	}*/
	
	//Get the selected request details from the above list
	public int updateEmergencyOutageCodeExecutionTime(UpdateEmergencyOutageCodeExecutionTimeDto
	updateEmOutCodeExecutionTimeDto)
	{
		String cb_outage_code_execution_time=null, strIssueTime=null;
		DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		Integer emergency_request_id, rowsAffected=0;
		LocalDateTime sd=null, issueTime=null;
		
		cb_outage_code_execution_time=updateEmOutCodeExecutionTimeDto.getInputExecutionTime();
		//sd=updateEmOutCodeExecutionTimeDto.getCb_outage_code_execution_time();
		emergency_request_id=updateEmOutCodeExecutionTimeDto.getRequestId();
		sd=LocalDateTime.parse(cb_outage_code_execution_time, formatter);
		strIssueTime=emergencyOutageRepo.getOutageCodeIssueTime(emergency_request_id);
		issueTime=LocalDateTime.parse(strIssueTime.substring(0, 16), formatter);
		
		System.out.println("FE input: "+sd.toString());
		System.out.println("Current BE time: "+LocalDateTime.now().toString());
		
		try
		{
			if
			(
					sd.isBefore(LocalDateTime.now()) &&
					sd.isAfter(issueTime)
			)
				rowsAffected=emergencyOutageRepo.updateEmergencyOutageCodeExecutionTimeRepo(sd, emergency_request_id);
			else
				System.out.println("Future time not allowed in emergency outage code exe time ...");
		}
		catch(Exception e)
		{
			System.out.println("Exception in EmergencyOutageService ... ");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Fetch the details of elements that are out in Oracle, but no records are present in PostgreSQL
	public int fetchOutElementsFromOracle()
	{
		SchedulerJson sj=fetchDailyPlannedOutageService.getSchedulerFileData();
		int enable=sj.getRevivalEnableFlag();
		
		if(enable==1)
		{
			int rowsAffected=0;
			List<FetchOutElementsFromOracleDTO> resEmergency=null;
			List<FetchOutElementsFromOracleDTO> resForced=null;
			List<FetchOutElementsFromOracleDTO> resApproved=null;
			DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
			LocalDateTime outageCodeExeTime=null;
			String strOutageCodeExeTime=null;
			List<Long> existingEmergencyOracleIdInPG=null;
			List<Long> existingForcedOracleIdInPG=null;
			List<Long> existingApprovedOracleIdInPG=null;
			Set<Integer> recordsRevivedOutageCB=null, recordsOutageCompleteEmergency=null;
			Set<Integer> recordsOutageCompleteForced=null;
			Set<Integer> recordsOutageCompleteApproved=null;
			int rowsUpdatedRevival=0;
			GetRevivalDateAndTimeRevivedOutsideCBDTO dto=null;
			String revivalDateTimeFromOracle=null;
			LocalDateTime revivalExeTime=null;
			Set<Integer> tripOracleIdSet=null;
			
			/********************************************************************************************************/
			
			//Fetch elements that are already marked as out in Oracle
			System.out.println("Fetch elements that are already marked as out in Oracle ... fetchOutElementsFromOracle()");
			try
			{
				//Elements out due to emergency outage
				System.out.println("Fetching elements out due to emergency outage ...");
				resEmergency=emergencyOracleRepo.fetchOutElementsForEmergencyFromOracleRepo();
				
				//Elements out due to forced outage
				System.out.println("Fetching elements out due to forced outage ...");
				resForced=emergencyOracleRepo.fetchOutElementsForForcedFromOracleRepo();
				
				//Elements out due to approved outage
				System.out.println("Fetching elements out due to approved outage ...");
				resApproved=emergencyOracleRepo.fetchOutElementsForApprovedFromOracleRepo();
				
				System.out.println("Completed fetching of pre-codebook out elements from Oracle ...");
			}
			catch(Exception e)
			{
				System.out.println("Exception in fetching elements that are marked as out in Oracle ...");
				e.printStackTrace();
			}
			
			/********************************************************************************************************/
			
			//Mark the elements as revived that are revived outside of codebook
			
			System.out.println("Fetching all revived elements from Oracle ...");
			try
			{
				//shutDownTypeIdEmergency=emergencyOracleRepo.getShutdownTypeIdEmergency();
				recordsRevivedOutageCB=emergencyOracleRepo.getAllOracleOutageRecordsForRevivalUpdate();
			}
			catch(Exception e)
			{
				System.out.println("Exception in fetching already revived emergency outage elements from ORACLE.");
				e.printStackTrace();
			}
			
			//Mark elements as revived that are revived from outside codebook
			//Emergency
			recordsOutageCompleteEmergency=emergencyOutageRepo.getOracleIdOutageCompleteRepo();
			for(Integer id:recordsOutageCompleteEmergency)
			{
				try
				{
					if(recordsRevivedOutageCB.contains(id))
					{
						System.out.println("Reviving Oracle record id: "+id);
						dto=emergencyOracleRepo.getRevivalDateAndTimeForMatchedID(id);
						System.out.println("Revival date from Oracle: "+dto.getREVIVED_DATE().toString());
						System.out.println("Revival time from Oracle: "+dto.getREVIVED_TIME());
						revivalDateTimeFromOracle=dto.getREVIVED_DATE().toString()+" "+dto.getREVIVED_TIME();
						System.out.println("Revival code exe time to update into PostgreSQL: "+revivalDateTimeFromOracle);
						revivalExeTime=LocalDateTime.parse(revivalDateTimeFromOracle, formatter);
						emergencyOutageRepo.updateRevivalExecutionTimeOutsideCBRepo(id, revivalExeTime);
						rowsUpdatedRevival++;
					}
					else
						System.out.println("emergency id pass "+id);
				}
				catch(Exception e)
				{
					System.out.println("Exception in updating revival for Oracle record id: "+id);
					e.printStackTrace();
				}
				finally
				{
					if(recordsOutageCompleteEmergency.iterator().hasNext())
						continue;
				}
			}
			System.out.println("Total number of elements revived for emergency: "+rowsUpdatedRevival);
			
			//Mark the elements as revived that are revived outside of codebook
			/*System.out.println("Fetching elements revived under forced ...");
			try
			{
				shutDownTypeIdForced=autoReclosureOracleRepository.getReclosureShutdownTypeId();
				recordsRevivedOutageCBForced=emergencyOracleRepo.getAllEmergencyOutageRecordsForRevivalUpdate
				(shutDownTypeIdForced);
			}
			catch(Exception e)
			{
				System.out.println("Exception in fetching already revived forced outage elements from ORACLE.");
				e.printStackTrace();
			}*/
			
			//Mark elements as revived that are revived from outside codebook
			//Forced
			recordsOutageCompleteForced=emergencyOutageRepo.getOracleIdOutageCompleteForcedRepo();
			for(Integer id:recordsOutageCompleteForced)
			{
				try
				{
					if(recordsRevivedOutageCB.contains(id))
					{
						System.out.println("Reviving Oracle record id: "+id);
						dto=emergencyOracleRepo.getRevivalDateAndTimeForMatchedID(id);
						System.out.println("Revival date from Oracle: "+dto.getREVIVED_DATE().toString());
						System.out.println("Revival time from Oracle: "+dto.getREVIVED_TIME());
						revivalDateTimeFromOracle=dto.getREVIVED_DATE().toString()+" "+dto.getREVIVED_TIME();
						System.out.println("Revival code exe time to update into PostgreSQL: "
						+revivalDateTimeFromOracle);
						revivalExeTime=LocalDateTime.parse(revivalDateTimeFromOracle, formatter);
						emergencyOutageRepo.updateRevivalExecutionTimeOutsideCBForcedRepo(id, revivalExeTime);
						rowsUpdatedRevival++;
					}
					else
						System.out.println("forced id pass "+id);
				}
				catch(Exception e)
				{
					System.out.println("Exception in updating revival for oracle record id: "+id);
					e.printStackTrace();
				}
				finally
				{
					if(recordsOutageCompleteForced.iterator().hasNext())
						continue;
				}
			}
			System.out.println("Total number of elements revived under forced: "+rowsUpdatedRevival);
			
			
			/*Update tripping gridindia.element_trip_details.cb_revival_code_execution_time
			 * from Oracle, because tripping revival is handled from gridindia.forced_outage_requests.
			 */
			tripOracleIdSet=emergencyOutageRepo.getTrippingOracleIdList();
			for(Integer id:tripOracleIdSet)
			{
				try
				{
					if(recordsRevivedOutageCB.contains(id))
					{
						System.out.println("Reviving Oracle record id: "+id);
						dto=emergencyOracleRepo.getRevivalDateAndTimeForMatchedID(id);
						System.out.println("Revival date from Oracle: "+dto.getREVIVED_DATE().toString());
						System.out.println("Revival time from Oracle: "+dto.getREVIVED_TIME());
						revivalDateTimeFromOracle=dto.getREVIVED_DATE().toString()+" "+dto.getREVIVED_TIME();
						System.out.println("Revival code exe time to update into PostgreSQL: "
						+revivalDateTimeFromOracle);
						revivalExeTime=LocalDateTime.parse(revivalDateTimeFromOracle, formatter);
						emergencyOutageRepo.updateRevivalExecutionTimeOutsideCBTripRepo(id, revivalExeTime);
						rowsUpdatedRevival++;
					}
					else
						System.out.println("trip id pass "+id);
				}
				catch(Exception e)
				{
					System.out.println("Exception in updating revival for oracle record id: "+id);
				}
				finally
				{
					if(tripOracleIdSet.iterator().hasNext())
						continue;
				}
			}
			System.out.println("Total number of elements revived under trip: "+rowsUpdatedRevival);
			
			//Mark the elements as revived that are revived outside of codebook
			/*System.out.println("Fetching elements revived under approved ...");
			recordsRevivedOutageCBApproved=emergencyOracleRepo.getAllApprovedOutageRecordsForRevivalUpdate();*/
			
			//Mark elements as revived that are revived from outside codebook
			//Approved
			recordsOutageCompleteApproved=emergencyOutageRepo.getOracleIdOutageCompleteApprovedRepo();
			for(Integer id:recordsOutageCompleteApproved)
			{
				try
				{
					if(recordsRevivedOutageCB.contains(id))
					{
						System.out.println("Reviving Oracle record id: "+id);
						dto=emergencyOracleRepo.getRevivalDateAndTimeForMatchedID(id);
						System.out.println("Revival date from Oracle: "+dto.getREVIVED_DATE().toString());
						System.out.println("Revival time from Oracle: "+dto.getREVIVED_TIME());
						revivalDateTimeFromOracle=dto.getREVIVED_DATE().toString()+" "+dto.getREVIVED_TIME();
						System.out.println("Revival code exe time to update into PostgreSQL: "+revivalDateTimeFromOracle);
						revivalExeTime=LocalDateTime.parse(revivalDateTimeFromOracle, formatter);
						emergencyOutageRepo.updateRevivalExecutionTimeOutsideCBApprovedRepo(id, revivalExeTime);
						rowsUpdatedRevival++;
					}
					else
						System.out.println("approved id pass "+id);
				}
				catch(Exception e)
				{
					System.out.println("Exception in updating revival for oracle record id: "+id);
					e.printStackTrace();
				}
				finally
				{
					if(recordsOutageCompleteApproved.iterator().hasNext())
						continue;
				}
			}
			System.out.println("Total number of elements revived under approved: "+rowsUpdatedRevival);
			
			/********************************************************************************************************/
			
			//If elements are present, then insert them into PostgreSQL to follow regular revival process
			if(resEmergency.size()>0||resApproved.size()>0||resForced.size()>0)
			{
				/*=====================================================================================*/
				
				//Emergency outage elements
				System.out.println("Inserting pre-codebook out elements into emergency outage table in PostgreSQL ...");
				for(FetchOutElementsFromOracleDTO fetchOutElementsFromOracle: resEmergency)
				{
					//Check if element is already inserted for revival
					existingEmergencyOracleIdInPG=emergencyOutageRepo.getEmergencyElementOracleIdListRepo();
					
	
					System.out.println("Checking if element already present as eligible for revival in PostgreSQL ...");
					if(!existingEmergencyOracleIdInPG.contains(fetchOutElementsFromOracle.getID()))
					{
						try
						{
							/*Convert the input LocalDate to String and concatenate outage date and outage time
							 * fetched from Oracle, for currently selected Oracle record ID.*/
							System.out.println("Converting outage date: "+fetchOutElementsFromOracle.getOUTAGE_DATE()
							+", from LocalDate to" + " String and concatenate with outage time: "
							+fetchOutElementsFromOracle.getOUTAGE_TIME()
							+ ", for Oracle record ID: "+fetchOutElementsFromOracle.getID());
							
							if(fetchOutElementsFromOracle.getOUTAGE_TIME().length()>6)
							{
								System.out.println("Seconds present in oracle id "+fetchOutElementsFromOracle.getID()+
										" outage time "+fetchOutElementsFromOracle.getOUTAGE_TIME());
								
								strOutageCodeExeTime=
										fetchOutElementsFromOracle.getOUTAGE_DATE().toString()
										+
										" "
										+
										fetchOutElementsFromOracle.getOUTAGE_TIME().substring(0, 5);
							}
							else
							{
								System.out.println("Seconds absent in oracle id "+fetchOutElementsFromOracle.getID()+
										" outage time "+fetchOutElementsFromOracle.getOUTAGE_TIME());
								
								strOutageCodeExeTime=
										fetchOutElementsFromOracle.getOUTAGE_DATE().toString()
										+
										" "
										+
										fetchOutElementsFromOracle.getOUTAGE_TIME();
							}
							
							System.out.println("Successfully concatenated outage date and outage time ...");
							
							//Re-convert the date into LocalDateTime from String
							outageCodeExeTime=LocalDateTime.parse(strOutageCodeExeTime, formatter);
							System.out.println("Outage date and time to be inserted into PostgreSQL: "+outageCodeExeTime.toString());
							
							emergencyOutageRepo.insertPreCodebookOutElementsEmergencyRepo(
									fetchOutElementsFromOracle.getID(),
									fetchOutElementsFromOracle.getENTITY_ID(),
									fetchOutElementsFromOracle.getELEMENT_ID(),
									fetchOutElementsFromOracle.getELEMENTTYPE(),
									fetchOutElementsFromOracle.getELEMENTNAME(),
									outageCodeExeTime,//Enter the concatenated date time to PostgreSQL
									fetchOutElementsFromOracle.getREASON(),
									fetchOutElementsFromOracle.getSHUTDOWN_TAG(),
									9,//cb_request_status_id
									//0,//requester_id
									0);//outage_tag_id
							rowsAffected++;
							
							System.out.println("Successfully inserted oracle record id: "+fetchOutElementsFromOracle.getID());
						}
						catch(Exception e)
						{
							System.out.println("Exception: Insert pre-codebook Emergency outage elements into PostgreSQL ...");
							e.printStackTrace();
						}
						finally
						{
							if(resEmergency.listIterator().hasNext())
								continue;
						}
					}
				}
				
				/*=====================================================================================*/
				
				//Forced outage elements
				System.out.println("Inserting pre-codebook out elements into forced outage table in PostgreSQL ...");
				for(FetchOutElementsFromOracleDTO fetchOutElementsFromOracle: resForced)
				{
					//Check if element is already inserted for revival
					existingForcedOracleIdInPG=emergencyOutageRepo.getForcedElementOracleIdListRepo();
					
					if(!existingForcedOracleIdInPG.contains(fetchOutElementsFromOracle.getID()))
					{
						try
						{
							/*Convert the input LocalDate to String and Concatenate outage date and outage time
							 * fetched from Oracle, for currently selected Oracle record ID.*/
							System.out.println("Converting outage date: "+fetchOutElementsFromOracle.getOUTAGE_DATE()
							+", from LocalDate to"+" String and concatenate with outage time: "
							+fetchOutElementsFromOracle.getOUTAGE_TIME()+", for Oracle record ID: "
							+fetchOutElementsFromOracle.getID());
							/*strOutageCodeExeTime=
									fetchOutElementsFromOracle.getOUTAGE_DATE().toString()
									+
									" "
									+
									fetchOutElementsFromOracle.getOUTAGE_TIME();*/
							
							if(fetchOutElementsFromOracle.getOUTAGE_TIME().length()>6)
							{
								System.out.println("Seconds present in oracle id "+fetchOutElementsFromOracle.getID()+
										" outage time "+fetchOutElementsFromOracle.getOUTAGE_TIME());
								
								strOutageCodeExeTime=
										fetchOutElementsFromOracle.getOUTAGE_DATE().toString()
										+
										" "
										+
										fetchOutElementsFromOracle.getOUTAGE_TIME().substring(0, 5);
							}
							else
							{
								System.out.println("Seconds absent in oracle id "+fetchOutElementsFromOracle.getID()+
										" outage time "+fetchOutElementsFromOracle.getOUTAGE_TIME());
								
								strOutageCodeExeTime=
										fetchOutElementsFromOracle.getOUTAGE_DATE().toString()
										+
										" "
										+
										fetchOutElementsFromOracle.getOUTAGE_TIME();
							}
							
							//Re-convert the date into LocalDateTime from String
							outageCodeExeTime=LocalDateTime.parse(strOutageCodeExeTime, formatter);
							
							emergencyOutageRepo.insertPreCodebookOutElementsForcedRepo(
									fetchOutElementsFromOracle.getID(),
									fetchOutElementsFromOracle.getENTITY_ID(),
									fetchOutElementsFromOracle.getELEMENT_ID(),
									fetchOutElementsFromOracle.getELEMENTTYPE(),
									fetchOutElementsFromOracle.getELEMENTNAME(),
									outageCodeExeTime,//Enter the concatenated date time to PostgreSQL
									fetchOutElementsFromOracle.getREASON(),
									9,//cb_request_status_id
									"WRLDCCR",//issueby_name
									57,//issueby_id
									0);
									//0,//requester_id
							rowsAffected++;
						}
						catch(Exception e)
						{
							System.out.println("Exception: Insert pre-codebook Forced outage elements into PostgreSQL ...");
							e.printStackTrace();
						}
						finally
						{
							if(resForced.listIterator().hasNext())
								continue;
						}
					}
				}
				
				/*=====================================================================================*/
				
				//Approved outage elements
				for(FetchOutElementsFromOracleDTO fetchOutElementsFromOracle: resApproved)
				{
					//Check if element is already inserted for revival
					existingApprovedOracleIdInPG=emergencyOutageRepo.getApprovedElementOracleIdListRepo2();
					
					if(!existingApprovedOracleIdInPG.contains(fetchOutElementsFromOracle.getID()))
					{
						try
						{
							/*Convert the input LocalDate to String and Concatenate outage date and outage time
							 * fetched from Oracle, for currently selected Oracle record ID.*/
							/*strOutageCodeExeTime=
									fetchOutElementsFromOracle.getOUTAGE_DATE().toString()
									+
									" "
									+
									fetchOutElementsFromOracle.getOUTAGE_TIME();*/
							
							if(fetchOutElementsFromOracle.getOUTAGE_TIME().length()>6)
							{
								System.out.println("Seconds present in oracle id "+fetchOutElementsFromOracle.getID()+
										" outage time "+fetchOutElementsFromOracle.getOUTAGE_TIME());
								
								strOutageCodeExeTime=
										fetchOutElementsFromOracle.getOUTAGE_DATE().toString()
										+
										" "
										+
										fetchOutElementsFromOracle.getOUTAGE_TIME().substring(0, 5);
							}
							else
							{
								System.out.println("Seconds absent in oracle id "+fetchOutElementsFromOracle.getID()+
										" outage time "+fetchOutElementsFromOracle.getOUTAGE_TIME());
								
								strOutageCodeExeTime=
										fetchOutElementsFromOracle.getOUTAGE_DATE().toString()
										+
										" "
										+
										fetchOutElementsFromOracle.getOUTAGE_TIME();
							}
							
							//Re-convert the date into LocalDateTime from String
							outageCodeExeTime=LocalDateTime.parse(strOutageCodeExeTime, formatter);
							
							emergencyOutageRepo.insertPreCodebookOutElementsApprovedRepo(
									fetchOutElementsFromOracle.getID(),
									fetchOutElementsFromOracle.getENTITY_ID(),
									fetchOutElementsFromOracle.getELEMENT_ID(),
									fetchOutElementsFromOracle.getELEMENTTYPE(),
									fetchOutElementsFromOracle.getELEMENTNAME(),
									outageCodeExeTime,//Enter the concatenated date time to PostgreSQL
									fetchOutElementsFromOracle.getREASON(),
									fetchOutElementsFromOracle.getSHUTDOWN_TAG(),
									fetchOutElementsFromOracle.getSHUTDOWNREQUEST_ID());
							
							/*emergencyOutageRepo.insertPreCodebookOutElementsEmergencyRepo(
									fetchOutElementsFromOracle.getID(),
									fetchOutElementsFromOracle.getENTITY_ID(),
									fetchOutElementsFromOracle.getELEMENT_ID(),
									fetchOutElementsFromOracle.getELEMENTTYPE(),
									fetchOutElementsFromOracle.getELEMENTNAME(),
									outageCodeExeTime,//Enter the concatenated date time to PostgreSQL
									fetchOutElementsFromOracle.getREASON(),
									fetchOutElementsFromOracle.getSHUTDOWN_TAG(),
									9);*/
							
							rowsAffected++;
						}
						catch(Exception e)
						{
							System.out.println("Exception: Insert pre-codebook Approved outage elements into PostgreSQL ...");
							e.printStackTrace();
						}
						finally
						{
							if(resApproved.listIterator().hasNext())
								continue;
						}
					}
				}
				
				/*=====================================================================================*/
			}
			
			return rowsAffected;
		}
		else
		{
			System.out.println("Revival fetch flag: "+enable);
			return 0;
		}
	}
	
	//Revival page first table
	public List<FetchAllElementsForRevivalDTO> fetchAllElementsForRevivalFirstTable()
	{
		List<FetchAllElementsForRevivalDTO> res=null;
		
		try
		{
			res=emergencyOutageRepo.fetchAllElementsForRevivalFirstTableRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchAllElementsForRevivalFirstTable ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Revival page second table
	public List<FetchAllElementsAfterRevivalDTO> fetchAllElementsForRevivalSecondTable()
	{
		List<FetchAllElementsAfterRevivalDTO> res=null;
		
		try
		{
			res=emergencyOutageRepo.fetchAllElementsForRevivalSecondTableRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchAllElementsForRevivalFirstTable ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Revival page second table
	public List<FetchAllElementsAfterRevivalDTO> fetchAllElementsForRevivalSecondDatesTable
	(String strFromDate, String strToDate)
	{
		List<FetchAllElementsAfterRevivalDTO> res=null;
		DateTimeFormatter format=DateTimeFormatter.ofPattern("yyyy-MM-dd");
		LocalDate fromDate=LocalDate.parse(strFromDate, format);
		LocalDate toDate=LocalDate.parse(strToDate, format);
		
		try
		{
			res=emergencyOutageRepo.fetchAllElementsForRevivalSecondTableDatesRepo(fromDate, toDate);
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchAllElementsForRevivalFirstTable ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Fetch list of emergency revival requests that are pending for consent
	/*public List<EmergencyOutageRequests> getElementListEligibleForRevival()
	{
		List<EmergencyOutageRequests> res=null;
		
		try
		{
			res=emergencyOutageRepo.getElementListEligibleForRevivalRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in getElementListEligibleForRevival ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Select one request from the above list
	/*public EmergencyOutageRequests displaySelectedElementEligibleForRevival(Integer emergencyReqId)
	{
		EmergencyOutageRequests res=null;
		
		try
		{
			res=emergencyOutageRepo.displaySelectedElementEligibleForRevivalRepo(emergencyReqId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in displaySelectedElementEligibleForRevival ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Get the list of users from whom consent is to be taken
	//public List<GetConsentEntitiesForEmergencyOutage> fetchConsentEntitiesForEmergencyOutageElement(Integer emergencyReqId)
	
	//Ask revival consent to the selected user
	public int askRevivalConsentFromSelectedEntities(Integer emergencyRequestId, String[] consentUserNames, String comments,
	MultipartFile consentFile, String username)
	{
		int rowsAffected=0;
		String requesterUserName=username;
		int requesterUserId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(requesterUserName);
		int requestedUserId=0;
		//List<Integer> requestIdList=emergencyOutageRepo.getListOfRequestIdRepo();
		
		try
		{
			for(String consentUser:consentUserNames)
			{
				try
				{
					requestedUserId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(consentUser);
					emergencyOutageRepo.insertRevivalConsentMappingRepo(emergencyRequestId, requesterUserId,
					requestedUserId);
					rowsAffected++;
				}
				catch(DataIntegrityViolationException ex)
				{
					System.out.println(consentUser+" already present in gridindia.consent_mapping ...");
				}
			}
			
			emergencyOutageRepo.insertSubmittedConsentRepo(emergencyRequestId, requesterUserId, comments);
			emergencyOutageRepo.updateEmergencyRevivalConsentAskedRepo(emergencyRequestId);
			
			uploadFileToHardDisk(emergencyRequestId, consentFile, 5);
			rowsAffected++;
		}
		catch(Exception e)
		{
			System.out.println("Exception in askConsentFromSelectedEntities service.");
			e.printStackTrace();
		}
		
		return rowsAffected;
		
		/*if(!requestIdList.contains(emergencyRequestId))
		{
			try
			{
				for(String consentUser:consentUserNames)
				{
					requestedUserId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(consentUser);
					emergencyOutageRepo.insertRevivalConsentMappingRepo(emergencyRequestId, requesterUserId,
					requestedUserId);
					rowsAffected++;
				}
				
				emergencyOutageRepo.insertSubmittedConsentRepo(emergencyRequestId, requesterUserId, comments);
				emergencyOutageRepo.updateEmergencyRevivalConsentAskedRepo(emergencyRequestId);
				
				if(consentFile!=null)
				{
					if(consentFile.getSize()<5242880 && consentFile.getContentType().contains("pdf"))
					{
						uploadFileToHardDisk(emergencyRequestId, consentFile, 5);
						rowsAffected++;
						//emergencyOutageRepo.addEmergencyConsentFileRepo(emergencyRequestId,
						//consentFile.getBytes(), 5);
					}
					else
						System.out.println("Only 5MB PDF files permitted ...");
				}
				else
					System.out.println("File is empty ...");
			}
			catch(Exception e)
			{
				System.out.println("Exception in askConsentFromSelectedEntities service.");
				e.printStackTrace();
			}
		}
		
		else
		{
			try
			{
				rowsAffected=emergencyOutageRepo.insertSubmittedConsentRepo(emergencyRequestId, requesterUserId,
				comments);
				emergencyOutageRepo.updateEmergencyRevivalConsentAskedRepo(emergencyRequestId);
				
				if(consentFile!=null)
				{
					if(consentFile.getSize()<5242880 && consentFile.getContentType().contains("pdf"))
					{
						uploadFileToHardDisk(emergencyRequestId, consentFile, 5);
						rowsAffected++;
						//emergencyOutageRepo.addEmergencyConsentFileRepo(emergencyRequestId,
						//consentFile.getBytes(), 5);
					}
					else
						System.out.println("Only 5MB PDF files permitted ...");
				}
				else
					System.out.println("File is empty ...");
			}
			catch(Exception e)
			{
				System.out.println("Exception in askConsentFromSelectedEntities service.");
				e.printStackTrace();
			}
		}*/
	}
	
	//Fetch consent comments given by stakeholders
	//public List<GetConsentCommentsDTO> getConsentComments(Integer emergencyReqId)
	
	//Deny emergency outage request revival
	public int denyEmergencyReqRevival(Integer emergencyReqId)
	{
		int rowsAffected=0;
		
		try
		{
			rowsAffected=emergencyOutageRepo.denyEmergencyReqRevivalRepo(emergencyReqId);
		}
		catch (Exception e)
		{
			System.out.println("Exception in emergency outage service ... ");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Fetch list of emergency outage revival requests eligible for revival code execution time
	/*public List<EmergencyOutageRequests> fetchListEmergencyRevivalExecution()
	{
		List<EmergencyOutageRequests> res=null;
		
		try
		{
			res=emergencyOutageRepo.fetchListEmergencyRevivalExecutionRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in emergency outage service ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Select one revival request from the above list
	/*public EmergencyOutageRequests displaySelectedEmergencyForCodeExecution(Integer emergencyReqId)
	{
		EmergencyOutageRequests res=null;
		
		try
		{
			res=emergencyOutageRepo.displaySelectedEmergencyForCodeExecutionRepo(emergencyReqId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in emergency outage service ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Update revival code execution time as and when required
	public int updateRevivalExecutionTime(UpdateEmergencyRevivalExecutionTimeDTO updateRevivalExecutionTime)
	{
		String cbRevivalCodeExecutionTime=null, strIssueTime=null;
		DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		Integer emergencyReqId, rowsAffected=0;
		LocalDateTime sd=null, issueTime=null;
		
		cbRevivalCodeExecutionTime=updateRevivalExecutionTime.getCbRevivalCodeExecutionTime();
		emergencyReqId=updateRevivalExecutionTime.getEmergencyReqId();
		sd=LocalDateTime.parse(cbRevivalCodeExecutionTime, formatter);
		strIssueTime=emergencyOutageRepo.getRevivalCodeIssueTimeRepo(emergencyReqId);
		issueTime=LocalDateTime.parse(strIssueTime.substring(0, 16), formatter);
		
		try
		{
			if(sd.isBefore(LocalDateTime.now()) && sd.isAfter(issueTime))
				rowsAffected=emergencyOutageRepo.updateRevivalExecutionTimeRepo(emergencyReqId, sd);
			else
				System.out.println("Future timing values not allowed in emergency revival code exe time ...");
		}
		catch(Exception e)
		{
			System.out.println("Exception in EmergencyOutageService ... ");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Fetch emergency outage code cancellation requests
	/*public List<EmergencyOutageRequests> fetchEmergencyOutageCancelReq()
	{
		List<EmergencyOutageRequests> res=null;
		
		try
		{
			res=emergencyOutageRepo.fetchEmergencyOutageCancelReqRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in emergency outage service ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Select one request to approve cancellation
	public EmergencyOutageRequests selectReqApproveEmergencyOutageCancel(Integer emergencyReqId)
	{
		EmergencyOutageRequests res=null;
		
		try
		{
			res=emergencyOutageRepo.selectReqApproveEmergencyOutageCancelRepo(emergencyReqId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in emergency outage service ... ");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Approve emergency outage cancellation request
	public int approveEmergencyOutageCancel(Integer emergencyReqId)
	{
		int rowsAffected=0;
		
		try
		{
			rowsAffected=emergencyOutageRepo.approveEmergencyOutageCancelRepo(emergencyReqId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in approveEmergencyOutageCancel ... ");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Fetch emergency revival code cancellation requests
	/*public List<EmergencyOutageRequests> fetchEmergencyRevivalCancelReq()
	{
		List<EmergencyOutageRequests> res=null;
		
		try
		{
			res=emergencyOutageRepo.fetchEmergencyRevivalCancelReqRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in emergency outage service ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Select one request to approve cancellation
	public EmergencyOutageRequests selectRequestEmergencyRevivalCancel(Integer emergencyReqId)
	{
		EmergencyOutageRequests res=null;
		
		try
		{
			res=emergencyOutageRepo.selectRequestEmergencyRevivalCancelRepo(emergencyReqId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in emergency outage service ... ");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Approve emergency revival cancellation request
	public int approveEmergencyRevivalCancel(Integer emergencyReqId, String username)
	{
		int rowsAffected=0, user_id=0;
		FetchEmergencyRecordAfterRevivalCancelDTO fetchEmergencyRecordAfterRevivalCancel=null;
		
		try
		{
			emergencyOutageRepo.approveEmergencyRevivalCancelRepo(emergencyReqId);
			rowsAffected++;
			
			fetchEmergencyRecordAfterRevivalCancel=emergencyOutageRepo.fetchEmergencyRecordAfterRevivalCancelRepo
			(emergencyReqId);
			
			if
			(
					fetchEmergencyRecordAfterRevivalCancel.getOutage_tag_id()==null||
					fetchEmergencyRecordAfterRevivalCancel.getRequester_id()==null
			)
			{
				user_id=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(username);
				//emergencyOutageRepo.updateRequesterAndTagRepo(0, null, user_id, username, emergencyReqId);
				
				emergencyOutageRepo.insertEmergencyRecordAfterRevivalCancelRepo
				(
						fetchEmergencyRecordAfterRevivalCancel.getEntity_id(),
						fetchEmergencyRecordAfterRevivalCancel.getElement_id(),
						fetchEmergencyRecordAfterRevivalCancel.getElement_name(),
						fetchEmergencyRecordAfterRevivalCancel.getElement_type(),
						username,
						user_id,
						fetchEmergencyRecordAfterRevivalCancel.getStart_date(),
						fetchEmergencyRecordAfterRevivalCancel.getEnd_date(),
						fetchEmergencyRecordAfterRevivalCancel.getRequester_remarks(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code_requested_time(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code_issue_time(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code_execution_time(),
						9,//cb_request_status_id
						null,//outage_tag
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code(),
						fetchEmergencyRecordAfterRevivalCancel.getEmergency_outage_reason(),
						fetchEmergencyRecordAfterRevivalCancel.getOutage_frequency(),
						fetchEmergencyRecordAfterRevivalCancel.getPrevious_maintenance_date(),
						fetchEmergencyRecordAfterRevivalCancel.getSite_officer_name(),
						fetchEmergencyRecordAfterRevivalCancel.getSite_officer_phoneno(),
						fetchEmergencyRecordAfterRevivalCancel.getUtility_remarks(),
						fetchEmergencyRecordAfterRevivalCancel.getOutage_impact_area(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_updated_oracle_time(),
						fetchEmergencyRecordAfterRevivalCancel.getOracle_record_id(),
						fetchEmergencyRecordAfterRevivalCancel.getOther_ldc_codes(),
						fetchEmergencyRecordAfterRevivalCancel.getOutage_code_issue_remarks(),
						0//outage_tag_id
				);
			}
			else
			{
				emergencyOutageRepo.insertEmergencyRecordAfterRevivalCancelRepo
				(
						fetchEmergencyRecordAfterRevivalCancel.getEntity_id(),
						fetchEmergencyRecordAfterRevivalCancel.getElement_id(),
						fetchEmergencyRecordAfterRevivalCancel.getElement_name(),
						fetchEmergencyRecordAfterRevivalCancel.getElement_type(),
						fetchEmergencyRecordAfterRevivalCancel.getRequester_name(),
						fetchEmergencyRecordAfterRevivalCancel.getRequester_id(),
						fetchEmergencyRecordAfterRevivalCancel.getStart_date(),
						fetchEmergencyRecordAfterRevivalCancel.getEnd_date(),
						fetchEmergencyRecordAfterRevivalCancel.getRequester_remarks(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code_requested_time(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code_issue_time(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code_execution_time(),
						9,
						fetchEmergencyRecordAfterRevivalCancel.getOutage_tag(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code(),
						fetchEmergencyRecordAfterRevivalCancel.getEmergency_outage_reason(),
						fetchEmergencyRecordAfterRevivalCancel.getOutage_frequency(),
						fetchEmergencyRecordAfterRevivalCancel.getPrevious_maintenance_date(),
						fetchEmergencyRecordAfterRevivalCancel.getSite_officer_name(),
						fetchEmergencyRecordAfterRevivalCancel.getSite_officer_phoneno(),
						fetchEmergencyRecordAfterRevivalCancel.getUtility_remarks(),
						fetchEmergencyRecordAfterRevivalCancel.getOutage_impact_area(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_updated_oracle_time(),
						fetchEmergencyRecordAfterRevivalCancel.getOracle_record_id(),
						fetchEmergencyRecordAfterRevivalCancel.getOther_ldc_codes(),
						fetchEmergencyRecordAfterRevivalCancel.getOutage_code_issue_remarks(),
						fetchEmergencyRecordAfterRevivalCancel.getOutage_tag_id()
				);
				
				rowsAffected++;
			}
		}
		catch(Exception e)
		{
			System.out.println("Exception in approveEmergencyRevivalCancel ... ");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Revival failed
	public int failedRevival(Integer emergencyReqId, String username)
	{
		System.out.println("Service entry ... failedRevival");
		
		int rowsAffected=0, user_id=0;
		FetchEmergencyRecordAfterRevivalCancelDTO fetchEmergencyRecordAfterRevivalCancel=null;
		
		try
		{
			System.out.println("Now cancelling emergency revival code ...");
			System.out.println("emergencyReqId: "+emergencyReqId);
			emergencyOutageRepo.failedRevivalRepo(emergencyReqId);
			rowsAffected++;
			System.out.println("Emergency revival failure status updated successfully ...");
			
			System.out.println("Now fetching old emergency outage record: "+emergencyReqId);
			fetchEmergencyRecordAfterRevivalCancel=emergencyOutageRepo.fetchEmergencyRecordAfterRevivalCancelRepo
			(emergencyReqId);
			
			System.out.println("Now adding new emergency outage record against the older one ...");
			if
			(
					fetchEmergencyRecordAfterRevivalCancel.getOutage_tag_id()==null||
					fetchEmergencyRecordAfterRevivalCancel.getRequester_id()==null
			)
			{
				System.out.println("getOutage_tag_id=null and getRequester_id=null");
				
				user_id=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(username);
				//emergencyOutageRepo.updateRequesterAndTagRepo(0, null, user_id, username, emergencyReqId);
				
				emergencyOutageRepo.insertEmergencyRecordAfterRevivalCancelRepo
				(
						fetchEmergencyRecordAfterRevivalCancel.getEntity_id(),
						fetchEmergencyRecordAfterRevivalCancel.getElement_id(),
						fetchEmergencyRecordAfterRevivalCancel.getElement_name(),
						fetchEmergencyRecordAfterRevivalCancel.getElement_type(),
						username,
						user_id,
						fetchEmergencyRecordAfterRevivalCancel.getStart_date(),
						fetchEmergencyRecordAfterRevivalCancel.getEnd_date(),
						fetchEmergencyRecordAfterRevivalCancel.getRequester_remarks(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code_requested_time(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code_issue_time(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code_execution_time(),
						9,//cb_request_status_id
						null,//outage_tag
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code(),
						fetchEmergencyRecordAfterRevivalCancel.getEmergency_outage_reason(),
						fetchEmergencyRecordAfterRevivalCancel.getOutage_frequency(),
						fetchEmergencyRecordAfterRevivalCancel.getPrevious_maintenance_date(),
						fetchEmergencyRecordAfterRevivalCancel.getSite_officer_name(),
						fetchEmergencyRecordAfterRevivalCancel.getSite_officer_phoneno(),
						fetchEmergencyRecordAfterRevivalCancel.getUtility_remarks(),
						fetchEmergencyRecordAfterRevivalCancel.getOutage_impact_area(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_updated_oracle_time(),
						fetchEmergencyRecordAfterRevivalCancel.getOracle_record_id(),
						fetchEmergencyRecordAfterRevivalCancel.getOther_ldc_codes(),
						fetchEmergencyRecordAfterRevivalCancel.getOutage_code_issue_remarks(),
						0//outage_tag_id
				);
				System.out.println("New emergency outage inserted successfully ...");
			}
			else
			{
				System.out.println("getOutage_tag_id!=null and getRequester_id!=null");
				
				emergencyOutageRepo.insertEmergencyRecordAfterRevivalCancelRepo
				(
						fetchEmergencyRecordAfterRevivalCancel.getEntity_id(),
						fetchEmergencyRecordAfterRevivalCancel.getElement_id(),
						fetchEmergencyRecordAfterRevivalCancel.getElement_name(),
						fetchEmergencyRecordAfterRevivalCancel.getElement_type(),
						fetchEmergencyRecordAfterRevivalCancel.getRequester_name(),
						fetchEmergencyRecordAfterRevivalCancel.getRequester_id(),
						fetchEmergencyRecordAfterRevivalCancel.getStart_date(),
						fetchEmergencyRecordAfterRevivalCancel.getEnd_date(),
						fetchEmergencyRecordAfterRevivalCancel.getRequester_remarks(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code_requested_time(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code_issue_time(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code_execution_time(),
						9,
						fetchEmergencyRecordAfterRevivalCancel.getOutage_tag(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_code(),
						fetchEmergencyRecordAfterRevivalCancel.getEmergency_outage_reason(),
						fetchEmergencyRecordAfterRevivalCancel.getOutage_frequency(),
						fetchEmergencyRecordAfterRevivalCancel.getPrevious_maintenance_date(),
						fetchEmergencyRecordAfterRevivalCancel.getSite_officer_name(),
						fetchEmergencyRecordAfterRevivalCancel.getSite_officer_phoneno(),
						fetchEmergencyRecordAfterRevivalCancel.getUtility_remarks(),
						fetchEmergencyRecordAfterRevivalCancel.getOutage_impact_area(),
						fetchEmergencyRecordAfterRevivalCancel.getCb_outage_updated_oracle_time(),
						fetchEmergencyRecordAfterRevivalCancel.getOracle_record_id(),
						fetchEmergencyRecordAfterRevivalCancel.getOther_ldc_codes(),
						fetchEmergencyRecordAfterRevivalCancel.getOutage_code_issue_remarks(),
						fetchEmergencyRecordAfterRevivalCancel.getOutage_tag_id()
				);
				
				rowsAffected++;
				
				System.out.println("New emergency outage inserted successfully ...");
			}
		}
		catch(Exception e)
		{
			System.out.println("Exception in failedRevival ... ");
			e.printStackTrace();
		}
		
		System.out.println("Service exit ... failedRevival");
		
		return rowsAffected;
	}
	
	//Update multiple emergency outage execution timings at once
	public int multipleEmergencyOutageExecution(MultipleEmergencyOutageExecutionDto multipleExecutionDto, String username)
	{
		List<UpdateEmergencyOutageCodeExecutionTimeDto> listEmergencyOutageExeTime=
				multipleExecutionDto.getListEmergencyOutageExeTime();
		int rowsAffected=0;
		
		try
		{
			for(UpdateEmergencyOutageCodeExecutionTimeDto executionTime:listEmergencyOutageExeTime)
			{
				String strInputExecutionTime=executionTime.getInputExecutionTime();
				DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
				LocalDateTime inputExecutionTime=LocalDateTime.parse(strInputExecutionTime, formatter);
				Integer emergencyRequestId=executionTime.getRequestId();
				PushEmergencyOutageDateTimeToRealTimeOutageTableDTO push=new
				PushEmergencyOutageDateTimeToRealTimeOutageTableDTO();
				String strOutageCodeIssueTime=emergencyOutageRepo.getOutageCodeIssueTime(emergencyRequestId);
				LocalDateTime outageCodeIssueTime=LocalDateTime.parse(strOutageCodeIssueTime.substring(0, 16), formatter);
				
				try
				{
					if
					(
							inputExecutionTime.isBefore(LocalDateTime.now()) &&
							inputExecutionTime.isAfter(outageCodeIssueTime)
					)
					{
						emergencyOutageRepo.multipleEmergencyOutageExecutionRepo(inputExecutionTime, emergencyRequestId);
						rowsAffected++;
						push.setEmergencyRequestId(emergencyRequestId);
						emergencyOracleService.pushEmergencyOutageDateTimeToRealTimeOutageTable(push, username);
						rowsAffected++;
					}
					else
						System.out.println("Future timing values not allowed in emergency request id: "+emergencyRequestId);
				}
				catch (Exception e)
				{
					System.out.println("Exception occured while updating execution time for emergencyRequestId "
					+emergencyRequestId+" and outage execution time "+inputExecutionTime);
					e.printStackTrace();
				}
				finally
				{
					if(listEmergencyOutageExeTime.iterator().hasNext())
						continue;
				}
			}
		}
		catch (Exception e)
		{
			System.out.println("Exception occured in multipleEmergencyOutageExecution ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Update multiple emergency revival execution timings at once
	public int multipleEmergencyExecutionRevival(MultipleEmergencyExecutionRevivalDto multipleExecutionRevivalDto,
	String username)
	{
		List<UpdateEmergencyRevivalExecutionTimeDTO> lr=multipleExecutionRevivalDto.getLr();
		int rowsAffected=0;
		
		try
		{
			for(UpdateEmergencyRevivalExecutionTimeDTO executionTimeRevival:lr)
			{
				String inputRevivalExecutionTimeString=executionTimeRevival.getCbRevivalCodeExecutionTime();
				DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
				LocalDateTime inputRevivalExecutionTime=LocalDateTime.parse(inputRevivalExecutionTimeString, formatter);
				Integer emergencyRequestId=executionTimeRevival.getEmergencyReqId();
				String strRevivalCodeIssueTime=emergencyOutageRepo.getRevivalCodeIssueTimeRepo(emergencyRequestId);
				LocalDateTime revivalCodeIssueTime=LocalDateTime.parse(strRevivalCodeIssueTime.substring(0, 16), formatter);
				
				try
				{
					if
					(
							inputRevivalExecutionTime.isBefore(LocalDateTime.now()) &&
							inputRevivalExecutionTime.isAfter(revivalCodeIssueTime)
					)
					{
						emergencyOutageRepo.multipleEmergencyExecutionRevivalRepo
						(
								inputRevivalExecutionTime,
								emergencyRequestId
						);
						rowsAffected++;
						
						emergencyOracleService.pushEmergencyRevivalDateAndTimeToReportingDB(emergencyRequestId);
						rowsAffected++;
					}
					else
						System.out.println("Future timing values not allowed for emergency request id: "+emergencyRequestId);
				}
				catch (Exception e)
				{
					System.out.println("Exception occured while updating revival execution time for emergencyRequestId "
					+emergencyRequestId+" and revival execution time "+inputRevivalExecutionTime);
					e.printStackTrace();
				}
				finally
				{
					if(lr.iterator().hasNext())
						continue;
				}
			}
		}
		catch(Exception e)
		{
			System.out.println("Exception occured at multipleEmergencyExecutionRevival ...");
			e.printStackTrace();
		}
		return rowsAffected;
	}
	
	// monthly emergency outage requests mis(RM)
	public List<EmergencyOutageRequests> getEmergencyOutageDetails(int monthNumber) {
	    return emergencyOutageRepo.getMonthlyEmergencyOutageDetails(monthNumber);
	}

	//service for custom reports(RM)
	public List<CustomReportsResultDto> getFilteredCustomReportData(CustomReportRequest request) {
	    List<CustomReportsResultDto> combined = new ArrayList<>();
	    List<String> types = request.getTypeOfElements();
	    String startTime = request.getStartTime();
	    String endTime = request.getEndTime();
	    //String owner = request.getOwner();
	    System.out.println(request.getOwner());
	    System.out.println(request.getShutdownTag());
	    System.out.println(request.getShutDownType());
	    System.out.println(request.getTypeOfElements());

	    try {
	        if (types != null && types.contains("BAY")) {
	            combined.addAll(mapToDto(emergencyOracleRepo.fetchBayOutages(startTime, endTime)));
	        }
	        if (types != null && types.contains("AC_TRANSMISSION_LINE_CIRCUIT")) {
	        	System.out.println("Inside Ac trans line ");
	            combined.addAll(mapToDto(emergencyOracleRepo.fetchACTLOutages(startTime, endTime)));
	            List<Map<String, Object>> acTlOutageList = emergencyOracleRepo.fetchACTLOutages(startTime, endTime);

	            System.out.println("Query Returned:");
	            for (Map<String, Object> row : acTlOutageList) {
	                for (Map.Entry<String, Object> entry : row.entrySet()) {
	                    System.out.print(entry.getKey() + ": " + entry.getValue() + " | ");
	                }
	                System.out.println(); // for newline after each row
	            }
	        }
	        if (types != null && types.contains("BUS")) {
	            combined.addAll(mapToDto(emergencyOracleRepo.fetchBusOutages(startTime, endTime)));
	        }
	        if (types != null && types.contains("BUS_REACTOR")) {
	            combined.addAll(mapToDto(emergencyOracleRepo.fetchBusReactorOutages(startTime, endTime)));
	        }
	        if (types != null && types.contains("FSC")) {
	            combined.addAll(mapToDto(emergencyOracleRepo.fetchFSCOutages(startTime, endTime)));
	        }
	        if (types != null && types.contains("HVDC_POLE")) {
	            combined.addAll(mapToDto(emergencyOracleRepo.fetchHVDCPoleOutages(startTime, endTime)));
	        }
	        if (types != null && types.contains("HVDC_LINE")) {
	            combined.addAll(mapToDto(emergencyOracleRepo.fetchHVDCLineOutages(startTime, endTime)));
	        }
	        if (types != null && types.contains("LINE_REACTOR")) {
	            combined.addAll(mapToDto(emergencyOracleRepo.fetchLineReactorOutages(startTime, endTime)));
	        }
	        if (types != null && types.contains("TCSC")) {
	            combined.addAll(mapToDto(emergencyOracleRepo.fetchTCSCOutages(startTime, endTime)));
	        }
	        if (types != null && types.contains("TRANSFORMER")) {
	            combined.addAll(mapToDto(emergencyOracleRepo.fetchTransformerOutages(startTime, endTime)));
	        }
	    } catch (Exception e) {
	        log.error("Error fetching filtered outages", e);
	    }
	    
	 //  Add outage duration before filtering
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
	    for (CustomReportsResultDto dto : combined) {
	        if (dto.getOutDateTime() != null && dto.getRevivedDateTime() != null) {
	            try {
	                LocalDateTime out = LocalDateTime.parse(dto.getOutDateTime(), formatter);
	                LocalDateTime rev = LocalDateTime.parse(dto.getRevivedDateTime(), formatter);
	                Duration duration = Duration.between(out, rev);

	                long days = duration.toDays();
	                long hours = duration.toHours() % 24;
	                long minutes = duration.toMinutes() % 60;

	                String durationStr = String.format("%d day(s) %d hour(s) %d min(s)", days, hours, minutes);
	                dto.setOutageDuration(durationStr);
	            } catch (DateTimeParseException e) {
	                dto.setOutageDuration("Invalid date format");
	            }
	        } else {
	            dto.setOutageDuration("Still under outage");
	        }
	    }
	    

	    // Apply filters based on request parameters
	    return combined.stream().filter(dto -> {
	        // If shutdown type filter is provided, check for exact match
	        if (request.getShutDownType() != null && !request.getShutDownType().isEmpty()) {
	            if (dto.getShut_down_type_name() == null || request.getShutDownType().stream()
	                    .map(String::trim)
	                    .noneMatch(type -> type.equalsIgnoreCase(dto.getShut_down_type_name().trim()))) {
	                System.out.println("Filtered out (Shutdown Type): " + dto.getElementName());
	                return false;
	            }
	        }

	        // If owner filter is provided, check for exact match
	        if (request.getOwner() != null && !request.getOwner().isEmpty()) {
	            if (dto.getOwners() == null || request.getOwner().stream()
	                    .map(String::trim)
	                    .noneMatch(owner -> owner.equalsIgnoreCase(dto.getOwners().trim()))) {
	                System.out.println("Filtered out (Owner): " + dto.getElementName());
	                return false;
	            }
	        }

	        // If shutdown tag filter is provided, check for exact match
	        if (request.getShutdownTag() != null && !request.getShutdownTag().isEmpty()) {
	            if (dto.getShutdown_tag() == null || request.getShutdownTag().stream()
	                    .map(String::trim)
	                    .noneMatch(tag -> tag.equalsIgnoreCase(dto.getShutdown_tag().trim()))) {
	                System.out.println("Filtered out (Shutdown Tag): " + dto.getElementName());
	                return false;
	            }
	        }

	        return true; // pass all filters
	    }).collect(Collectors.toList());
	}


		// helper method for above custom reports method (RM)
		private List<CustomReportsResultDto> mapToDto(List<Map<String, Object>> rows) {
		    List<CustomReportsResultDto> dtos = new ArrayList<>();
		    for (Map<String, Object> row : rows) {
		        CustomReportsResultDto dto = new CustomReportsResultDto();
		        dto.setElementName((String) row.get("elementname"));
		        dto.setType((String) row.get("type"));
		        dto.setVoltage_level((String) row.get("voltage_level"));
		        dto.setOwners((String) row.get("owners"));
		        dto.setShut_down_type_name((String) row.get("shut_down_type_name"));
		        dto.setShutdown_tag((String) row.get("shutdown_tag"));
		        dto.setOutDateTime((String) row.get("out_date_time"));
		        dto.setRevivedDateTime((String) row.get("revived_date_time"));
		        dto.setReason((String) row.get("reason"));
		        dtos.add(dto);
		    }
		    return dtos;
		}
		
		//service method for generating unit  custom report
		public List<CustomReportsGenUnitResultDto> getFilteredGenUnitCustomReportData(CustomReportRequest request) {
		    List<CustomReportsGenUnitResultDto> combined = new ArrayList<>();
		    System.out.println("Inside service method");
		    
		    List<String> types = request.getTypeOfElements();
		    String startTime = request.getStartTime();
		    String endTime = request.getEndTime();

		    System.out.println("Owner: " + request.getOwner());
		    System.out.println("ShutdownTag: " + request.getShutdownTag());
		    System.out.println("ShutdownType: " + request.getShutDownType());
		    System.out.println("TypeOfElements: " + request.getTypeOfElements());

		    try {
		        if (types != null) {
		            System.out.println(">>> Types class: " + types.getClass());
		            System.out.println(">>> Types: " + types);

		            for (String t : types) {
		                System.out.println(">>> Type value: '" + t + "'");
		            }

		            if (types.contains("GENERATING_UNIT")) {
		                System.out.println(">>> Match found: GENERATING_UNIT");
		                combined.addAll((emergencyOracleRepo.fetchgeneratingElementOutages(startTime, endTime)));
		            } else {
		                System.out.println(">>> GENERATING_UNIT not in list");
		            }
		        } else {
		            System.out.println(">>> types is NULL");
		        }
		    } catch (Exception e) {
		        System.out.println(">>> EXCEPTION THROWN <<<");
		        e.printStackTrace();
		        log.error("Error fetching filtered outages", e);
		    }

		  

		
		// Apply filters based on request parameters
	    return combined.stream().filter(dto -> {
	        // If shutdown type filter is provided, check for exact match
	        if (request.getShutDownType() != null && !request.getShutDownType().isEmpty()) {
	            if (dto.getShut_down_type_name() == null || request.getShutDownType().stream()
	                    .map(String::trim)
	                    .noneMatch(type -> type.equalsIgnoreCase(dto.getShut_down_type_name().trim()))) {
	                System.out.println("Filtered out (Shutdown Type): " + dto.getElementname());
	                return false;
	            }
	        }

	        // If owner filter is provided, check for exact match
	        if (request.getOwner() != null && !request.getOwner().isEmpty()) {
	            if (dto.getOwners() == null || request.getOwner().stream()
	                    .map(String::trim)
	                    .noneMatch(owner -> owner.equalsIgnoreCase(dto.getOwners().trim()))) {
	                System.out.println("Filtered out (Owner): " + dto.getElementname());
	                return false;
	            }
	        }

	        // If shutdown tag filter is provided, check for exact match
	        if (request.getShutdownTag() != null && !request.getShutdownTag().isEmpty()) {
	            if (dto.getShutdown_tag() == null || request.getShutdownTag().stream()
	                    .map(String::trim)
	                    .noneMatch(tag -> tag.equalsIgnoreCase(dto.getShutdown_tag().trim()))) {
	                System.out.println("Filtered out (Shutdown Tag): " + dto.getElementname());
	                return false;
	            }
	        }

	        return true; // pass all filters
	    }).collect(Collectors.toList());
	}
		
		//service for list of current transmission out elements(RM)
		 public List<DashTransEleOutResultDto> getListCurrentTransmissionLineOut() {
		        try {
		            List<DashTransEleOutResultDto> results = emergencyOutageRepo.findCurrentTransOutElements();

		            if (results == null || results.isEmpty()) {
		                // Log and return empty list so controller can send NO_CONTENT
		                return Collections.emptyList();
		            }

		            return results;
		        } catch (DataAccessException dae) {
		            // Database-specific exceptions
		            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
		        } catch (Exception e) {
		            // Any other unexpected exceptions
		            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
		        }
		    }
		 
		 //service for list of transmission line outage
		 public List<DashElementOutViewDetailsDto> getDashTransEleOut() {
		        try {
		            List<DashElementOutViewDetailsDto> results = emergencyOutageRepo.getDashTransEleOut();

		            if (results == null || results.isEmpty()) {
		                // Log and return empty list so controller can send NO_CONTENT
		                return Collections.emptyList();
		            }

		            return results;
		        } catch (DataAccessException dae) {
		            // Database-specific exceptions
		            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
		        } catch (Exception e) {
		            // Any other unexpected exceptions
		            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
		        }
		    }
		 //service for list of bay outage
		 public List<DashElementOutViewDetailsDto> getListCurrentBayOut() {
		        try {
		            List<DashElementOutViewDetailsDto> results = emergencyOutageRepo.getListCurrentBayOut();

		            if (results == null || results.isEmpty()) {
		                // Log and return empty list so controller can send NO_CONTENT
		                return Collections.emptyList();
		            }

		            return results;
		        } catch (DataAccessException dae) {
		            // Database-specific exceptions
		            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
		        } catch (Exception e) {
		            // Any other unexpected exceptions
		            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
		        }
		    }
		 //service for list of Bus outage
		 public List<DashElementOutViewDetailsDto> getListCurrentBusOut() {
		        try {
		            List<DashElementOutViewDetailsDto> results = emergencyOutageRepo.getListCurrentBusOut();

		            if (results == null || results.isEmpty()) {
		                // Log and return empty list so controller can send NO_CONTENT
		                return Collections.emptyList();
		            }

		            return results;
		        } catch (DataAccessException dae) {
		            // Database-specific exceptions
		            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
		        } catch (Exception e) {
		            // Any other unexpected exceptions
		            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
		        }
		    }
		 //service for list of bus reactor outage
		 public List<DashElementOutViewDetailsDto> getListCurrentBusReactorOut() {
		        try {
		            List<DashElementOutViewDetailsDto> results = emergencyOutageRepo.getListCurrentBusReactorOut();

		            if (results == null || results.isEmpty()) {
		                // Log and return empty list so controller can send NO_CONTENT
		                return Collections.emptyList();
		            }

		            return results;
		        } catch (DataAccessException dae) {
		            // Database-specific exceptions
		            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
		        } catch (Exception e) {
		            // Any other unexpected exceptions
		            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
		        }
		    }
		 //service for list of fsc outage
		 public List<DashElementOutViewDetailsDto> getListCurrentFscOut() {
		        try {
		            List<DashElementOutViewDetailsDto> results = emergencyOutageRepo.getListCurrentFscOut();

		            if (results == null || results.isEmpty()) {
		                // Log and return empty list so controller can send NO_CONTENT
		                return Collections.emptyList();
		            }

		            return results;
		        } catch (DataAccessException dae) {
		            // Database-specific exceptions
		            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
		        } catch (Exception e) {
		            // Any other unexpected exceptions
		            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
		        }
		    }
		 //service for list of hvdc line outage
		 public List<DashElementOutViewDetailsDto> getListCurrentHvdcOut() {
		        try {
		            List<DashElementOutViewDetailsDto> results = emergencyOutageRepo.getListCurrentHvdcOut();

		            if (results == null || results.isEmpty()) {
		                // Log and return empty list so controller can send NO_CONTENT
		                return Collections.emptyList();
		            }

		            return results;
		        } catch (DataAccessException dae) {
		            // Database-specific exceptions
		            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
		        } catch (Exception e) {
		            // Any other unexpected exceptions
		            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
		        }
		    }
		 //service for list of hvdc pole outage
		 public List<DashElementOutViewDetailsDto> getListCurrentHvdcPoleOut() {
		        try {
		            List<DashElementOutViewDetailsDto> results = emergencyOutageRepo.getListCurrentHvdcPoleOut();

		            if (results == null || results.isEmpty()) {
		                // Log and return empty list so controller can send NO_CONTENT
		                return Collections.emptyList();
		            }

		            return results;
		        } catch (DataAccessException dae) {
		            // Database-specific exceptions
		            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
		        } catch (Exception e) {
		            // Any other unexpected exceptions
		            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
		        }
		    }
		 //service for list of  line reactor outage
		 public List<DashElementOutViewDetailsDto> getListCurrentLineReactorOut() {
		        try {
		            List<DashElementOutViewDetailsDto> results = emergencyOutageRepo.getListCurrentLineReactorOut();

		            if (results == null || results.isEmpty()) {
		                // Log and return empty list so controller can send NO_CONTENT
		                return Collections.emptyList();
		            }

		            return results;
		        } catch (DataAccessException dae) {
		            // Database-specific exceptions
		            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
		        } catch (Exception e) {
		            // Any other unexpected exceptions
		            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
		        }
		    }
		 //service for list of tcsc outage
		 public List<DashElementOutViewDetailsDto> getListCurrentTcscOut() {
		        try {
		            List<DashElementOutViewDetailsDto> results = emergencyOutageRepo.getListCurrentTcscOut();

		            if (results == null || results.isEmpty()) {
		                // Log and return empty list so controller can send NO_CONTENT
		                return Collections.emptyList();
		            }

		            return results;
		        } catch (DataAccessException dae) {
		            // Database-specific exceptions
		            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
		        } catch (Exception e) {
		            // Any other unexpected exceptions
		            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
		        }
		    }
		//service for list of transformer outage
		 public List<DashElementOutViewDetailsDto> getListCurrentTransformerOut() {
		        try {
		            List<DashElementOutViewDetailsDto> results = emergencyOutageRepo.getListCurrentTransformerOut();

		            if (results == null || results.isEmpty()) {
		                // Log and return empty list so controller can send NO_CONTENT
		                return Collections.emptyList();
		            }

		            return results;
		        } catch (DataAccessException dae) {
		            // Database-specific exceptions
		            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
		        } catch (Exception e) {
		            // Any other unexpected exceptions
		            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
		        }
		    }
		 
		 
		//service for list of Generating Unit out elements(RM)
		 public List<DashTransEleOutResultDto> getDashGenUnitOut() {
		        try {
		            List<DashTransEleOutResultDto> results = emergencyOutageRepo.findCurrentGenUnitOutElements();

		            if (results == null || results.isEmpty()) {
		                // Log and return empty list so controller can send NO_CONTENT
		                return Collections.emptyList();
		            }

		            return results;
		        } catch (DataAccessException dae) {
		            // Database-specific exceptions
		            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
		        } catch (Exception e) {
		            // Any other unexpected exceptions
		            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
		        }
		    }
		 
		 //service for list of lines out in non auto mode(RM)
		 public List<ListOfLinesInNonAutoDto>getListLinesOutInNonAuto(){
			 
			 try {
				 List<ListOfLinesInNonAutoDto> results = emergencyOutageRepo.findCurrentLinesOutInNonAuto();

			            if (results == null || results.isEmpty()) {
			                // Log and return empty list so controller can send NO_CONTENT
			                return Collections.emptyList();
			            }

			            return results;
			        } catch (DataAccessException dae) {
			            // Database-specific exceptions
			            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
			        } catch (Exception e) {
			            // Any other unexpected exceptions
			            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
			        }
			    }

		 //service for list of codes that are issued but execution time is not entered.
 public List<ListOfCodesWithoutExeTimeEntryDto>getListOfCodesWithoutExeTimeEntry(){
			 
			 try {
				 List<ListOfCodesWithoutExeTimeEntryDto> results = emergencyOutageRepo.findCodesExecutionPending();

			            if (results == null || results.isEmpty()) {
			                // Log and return empty list so controller can send NO_CONTENT
			                return Collections.emptyList();
			            }

			            return results;
			        } catch (DataAccessException dae) {
			            // Database-specific exceptions
			            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
			        } catch (Exception e) {
			            // Any other unexpected exceptions
			            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
			        }
			    }
		 
 
 //list of codes availed today but not yet revived(RM)
 public List<ListOfCodesWithoutExeTimeEntryDto>getListOfPendingAvailedRequests(){
	 
	 try {
		 List<ListOfCodesWithoutExeTimeEntryDto> results = emergencyOutageRepo.findListOfCodesAvailedYetToRevive();

	            if (results == null || results.isEmpty()) {
	                // Log and return empty list so controller can send NO_CONTENT
	                return Collections.emptyList();
	            }

	            return results;
	        } catch (DataAccessException dae) {
	            // Database-specific exceptions
	            throw new RuntimeException("Database error while fetching Transmission Outage data", dae);
	        } catch (Exception e) {
	            // Any other unexpected exceptions
	            throw new RuntimeException("Unexpected error while fetching Transmission Outage data", e);
	        }
	    }

}
