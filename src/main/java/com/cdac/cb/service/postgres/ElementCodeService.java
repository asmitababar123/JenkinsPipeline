package com.cdac.cb.service.postgres;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.cdac.cb.dto.oracle.FetchOwnersForcedEmergencyDTO;
import com.cdac.cb.dto.postgres.BetweenDatesDTO;
import com.cdac.cb.dto.postgres.ElementcodeRequestDto;
import com.cdac.cb.dto.postgres.FetchElementNameForcedOutageDTO;
import com.cdac.cb.dto.postgres.GetElementIDTypeForConsentDTO;
import com.cdac.cb.dto.postgres.GetSharedRequestCodeRegistryDTO;
import com.cdac.cb.dto.postgres.InsertSharedCodesDTO;
import com.cdac.cb.dto.postgres.InsertSharedCodesUsernameDTO;
import com.cdac.cb.dto.postgres.IssueElementCodeDTO;
import com.cdac.cb.dto.postgres.MultipleNonApprovedExecutionTimeDTO;
import com.cdac.cb.dto.postgres.UpdateNonApprovedExecutionTimeDTO;
import com.cdac.cb.model.postgres.ElementCodeRequests;
import com.cdac.cb.repository.postgres.AutoRecloserCaseRepo;
import com.cdac.cb.repository.postgres.ElementCodeRepo;
import com.cdac.cb.repository.postgres.EmergencyOutageRepo;
import com.cdac.cb.service.oracle.EmergencyOracleService;
import com.cdac.cb.websocket.server.handlers.FetchElementCodeRequestsFromSTWebSocketDTO;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ElementCodeService
{
	@Autowired
	ElementCodeRepo elementCodeRepo;
	
	@Autowired
	private ApprovedOutageService approvedOutageService;
	
	@Autowired
	private EmergencyOutageRepo emergencyOutageRepo;
	
	@Autowired
	private GeneralMailService generalMailService;
	
	@Autowired
	private AutoRecloserCaseRepo autoRecloserCaseRepo;
	
	@Autowired
	private EmergencyOracleService emergencyOracleService;
	
	//Fetch element code requests from stakeholder for dedicated page
	public List<ElementCodeRequests> fetchElementCodeRequestsFromStakholder()
	{
		List<ElementCodeRequests> res=null;
		
		try
		{
			res=elementCodeRepo.fetchElementCodeRequestsFromStakholderRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchElementCodeRequestsFromStakholder service");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Fetch element code requests from stakeholder for home page
	public List<FetchElementCodeRequestsFromSTWebSocketDTO> fetchElementCodeRequestsFromStakholderWS()
	{
		List<FetchElementCodeRequestsFromSTWebSocketDTO> res=null;
		
		try
		{
			res=elementCodeRepo.fetchElementCodeRequestsFromStakholderWSRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchElementCodeRequestsFromStakholder service");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Select one element code request from stakeholder
	public ElementCodeRequests selectElementCodeRequestsFromStakholder(Integer elementCodeRequestId)
	{
		ElementCodeRequests res=null;
		
		try
		{
			res=elementCodeRepo.selectElementCodeRequestsFromStakholderRepo(elementCodeRequestId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchElementCodeRequestsFromStakholder service");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Issue element code
	public int issueElementCode(IssueElementCodeDTO issueElementCode)
	{
		System.out.println("Service entry ... issueElementCode");
		
		int rowsAffected=0;
		Integer elementCodeRequestId=issueElementCode.getElementCodeRequestId();
		String otherLDCCodes=issueElementCode.getOtherLDCCodes();
		String remarks=issueElementCode.getRemarks();
		String elementCode=approvedOutageService.generateGridCode();
		
		String emailSubject=null, emailBody=null;
		//String mailSub1="Element code request ID: ", mailSub2=" Element code: ";
		String mailSub1="Element code for ", mailSub2=" issued at ";
		String mailBody1="Element code ", mailBody2=" issued for request ID ";
		String elementNameForMail=null, strCodeIssueTimeForMail=null;
		List<String> sendToList=new ArrayList<>();
		List<String> result=new ArrayList<>();
		List<Integer> ownerIdList=new ArrayList<>();
		GetElementIDTypeForConsentDTO dtoElementList=null;
		List<FetchOwnersForcedEmergencyDTO> dtoOwnerList=null;
		
		try
		{
			rowsAffected=elementCodeRepo.issueElementCodeRepo(otherLDCCodes, remarks, elementCode, elementCodeRequestId);
			
			//Get element type and element id to find element owner list
			dtoElementList=elementCodeRepo.elementIdAndTypeForMailsRepo(issueElementCode.getElementCodeRequestId());
			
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
			
			//Append the current emergency request ID and the newly generated outage code string to email subject
			elementNameForMail=elementCodeRepo.getElementNameForMailRepo(elementCodeRequestId);
			strCodeIssueTimeForMail=elementCodeRepo.getElementCodeIssueTimeForMailRepo(elementCodeRequestId);
			strCodeIssueTimeForMail=strCodeIssueTimeForMail.substring(11, 16);
			mailSub1=mailSub1+elementNameForMail;
			mailSub2=mailSub2+strCodeIssueTimeForMail+" hours";
			
			//Append the current emergency request ID and the newly generated outage code string to email subject
			mailBody1=mailBody1+elementCode;
			mailBody2=mailBody2+elementCodeRequestId;
			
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
			System.out.println("Email sent successfully for emergency request ID: "+elementCodeRequestId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in issueElementCode service");
			e.printStackTrace();
		}
		
		System.out.println("Service entry ... issueElementCode");
		
		return rowsAffected;
	}
	
	public ResponseEntity<String> SavedEmlementCodeRequest(ElementcodeRequestDto elementcodeRequestDto, String username)
	{
		log.info("username is {}",username);
		String stakeholder_name=elementcodeRequestDto.getStakeholder_name();
		int requester_id=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(stakeholder_name);
		log.info("requester id {}",requester_id);
		String cb_element_code=approvedOutageService.generateGridCode();
		log.info(cb_element_code);
		DateTimeFormatter format1=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		boolean result=false;
		String str_start_time=elementcodeRequestDto.getStart_time();
		String str_end_time=elementcodeRequestDto.getEnd_time();
		LocalDateTime start_time=null, end_time=null;
		String emailSubject=null, emailBody=null;
		//String mailSub1="Element code request ID: ", mailSub2=" Element code: ";
		String mailSub1="Element code for ", mailSub2=" issued at ";
		String mailBody1="Element code ", mailBody2=" issued for request ID ";
		String strCodeIssueTimeForMail=null;
		List<String> sendToList=new ArrayList<>();
		List<String> resultMail=new ArrayList<>();
		Integer element_code_request_id=null;
		List<Integer> ownerIdList=new ArrayList<>();
		//GetElementIDTypeForConsentDTO dtoElementList=null;
		List<FetchOwnersForcedEmergencyDTO> dtoOwnerList=null;
		
		try
		{
			if(str_start_time!=null && str_end_time!=null)
			{
				start_time=LocalDateTime.parse(str_start_time, format1);
				end_time=LocalDateTime.parse(str_end_time, format1);
				
				element_code_request_id=elementCodeRepo.saveElementcodeRequests(elementcodeRequestDto.getEntity_id(),
						elementcodeRequestDto.getElement_id(),
						elementcodeRequestDto.getElement_name(),
						elementcodeRequestDto.getElement_type(),
						stakeholder_name,
						requester_id,
						cb_element_code,
						elementcodeRequestDto.getOtherLDCCodes(),
						elementcodeRequestDto.getRequester_remarks(),
						start_time,
						end_time);
				
				result=true;
			}
			else
			{
				element_code_request_id=elementCodeRepo.saveElementcodeRequests(elementcodeRequestDto.getEntity_id(),
						elementcodeRequestDto.getElement_id(),
						elementcodeRequestDto.getElement_name(),
						elementcodeRequestDto.getElement_type(),
						stakeholder_name,
						requester_id,
						cb_element_code,
						elementcodeRequestDto.getOtherLDCCodes(),
						elementcodeRequestDto.getRequester_remarks(),
						null,
						null);
				
				result=true;
			}
			
			//Get element type and element id to find element owner list
			//dtoElementList=elementCodeRepo.elementIdAndTypeForMailsRepo(element_code_request_id);
			
			//Get associated owners
			dtoOwnerList=emergencyOracleService.fetchOwnersForcedEmergencyElement
					(
							elementcodeRequestDto.getElement_id(),
							elementcodeRequestDto.getElement_type()
					);
			
			for(FetchOwnersForcedEmergencyDTO dto:dtoOwnerList)
				ownerIdList.add(dto.getId());
			
			//Get email of CB users mapped with owners of currently selected auto-reclosure id
			sendToList=autoRecloserCaseRepo.getEmailOfAssociatedUsersRepo(ownerIdList);
			sendToList.add("wrldccodebook@grid-india.in");
			
			//Append the current emergency request ID and the newly generated outage code string to email subject
			strCodeIssueTimeForMail=elementCodeRepo.getElementCodeIssueTimeForMailRepo(element_code_request_id);
			strCodeIssueTimeForMail=strCodeIssueTimeForMail.substring(11, 16);
			mailSub1=mailSub1+elementcodeRequestDto.getElement_name();
			mailSub2=mailSub2+strCodeIssueTimeForMail+" hours";
			
			//Append the current emergency request ID and the newly generated outage code string to email subject
			mailBody1=mailBody1+cb_element_code;
			mailBody2=mailBody2+element_code_request_id;
			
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
			System.out.println("Email sent successfully for element request ID: "+element_code_request_id);
		}
		catch(Exception e)
		{
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error occurred while saving: " + e.getMessage());
		}
		
		log.info("result from db {}",result);
		if(result)
			return ResponseEntity.ok("Request Saved");
		else
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error occurred while saving: ");
	}
	
	//View list of historical element code requests
	public List<ElementCodeRequests> elementCodeIssuedHistoryList()
	{
		List<ElementCodeRequests> res=null;
		
		try
		{
			res=elementCodeRepo.elementCodeIssuedHistoryListRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in elementCodeIssuedHistoryList service");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//View list of historical element code requests between input dates
	public List<ElementCodeRequests> elementCodeIssuedHistoryListBetweenDates(BetweenDatesDTO betweenDates)
	{
		String strFromDate=betweenDates.getFromDate();
		String strToDate=betweenDates.getToDate();
		DateTimeFormatter format=DateTimeFormatter.ofPattern("yyyy-MM-dd");
		LocalDate fromDate=LocalDate.parse(strFromDate, format);
		LocalDate toDate=LocalDate.parse(strToDate, format);
		List<ElementCodeRequests> res=null;
		
		try
		{
			res=elementCodeRepo.elementCodeIssuedHistoryListBetweenDatesRepo(fromDate, toDate);
		}
		catch(Exception e)
		{
			System.out.println("Exception in elementCodeIssuedHistoryListBetweenDates ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Shared issued code with other Codebook users
	public int insertSharedCodes(InsertSharedCodesDTO insertSharedCodes)
	{
		Integer request_id=insertSharedCodes.getRequest_id();
		List<InsertSharedCodesUsernameDTO> userList=insertSharedCodes.getUserList();
		int codeType=insertSharedCodes.getCodeType();
		String outageCode=null, user_name=null, revivalCode=null;
		int insertStatus=0, user_id=0;
		LocalDateTime cb_inserted_on=null;
		
		String emailSubject=null, emailBody=null, elementName=null;
		List<String> sendToList=new ArrayList<>();
		List<String> resultMail=new ArrayList<>();
		List<Integer> userIdList=null;
		int status_id=0;
		
		try
		{
			switch(codeType)
			{
				case 1://Emergency
					outageCode=elementCodeRepo.getEmergencyOutageCodeRepo(request_id);
					revivalCode=elementCodeRepo.getEmergencyRevivalCodeRepo(request_id);
					status_id=elementCodeRepo.getEmergencyStatusIdRepo(request_id);
					
					for(InsertSharedCodesUsernameDTO insertSharedCodesUsername:userList)
					{
						user_id=insertSharedCodesUsername.getUser_id();
						user_name=insertSharedCodesUsername.getUser_name();
						cb_inserted_on=LocalDateTime.now();
						
						if(status_id==6)
						{
							elementCodeRepo.insertSharedCodesRepo(request_id, outageCode, user_id, user_name,
									"EMERGENCY OUTAGE", cb_inserted_on);
							insertStatus++;
							
							if(insertStatus>0)
							{
								//Get element name to send into mail
								elementName=elementCodeRepo.getEmergencyElementRepo(request_id);
								
								//Get user id for email fetching
								userIdList=elementCodeRepo.getUserIdForMailAddress(request_id);
								
								//Get list of email address of associated stakeholders
								sendToList=elementCodeRepo.getEmailAddressExtraUsers(userIdList);
								
								//Create the mail subject and mail body strings to be sent
								emailSubject="Emergency outage code: "+outageCode+" issued for element name: "+elementName;
								emailBody="Emergency outage code: "+outageCode+"\nElement name: "+elementName;
								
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
								System.out.println("Email sent successfully for emergency request ID: "+request_id);
							}
							else
								System.out.println("Insert query into PostgreSQL failure ...");
						}
						if(status_id==16)
						{
							elementCodeRepo.insertSharedCodesRepo(request_id, revivalCode, user_id, user_name,
									"EMERGENCY REVIVAL", cb_inserted_on);
							insertStatus++;
							
							if(insertStatus>0)
							{
								//Get element name to send into mail
								elementName=elementCodeRepo.getEmergencyElementRepo(request_id);
								
								//Get user id for email fetching
								userIdList=elementCodeRepo.getUserIdForMailAddress(request_id);
								
								//Get list of email address of associated stakeholders
								sendToList=elementCodeRepo.getEmailAddressExtraUsers(userIdList);
								
								//Create the mail subject and mail body strings to be sent
								emailSubject="Revival code: "+revivalCode+" issued for element name: "+elementName;
								emailBody="Revival code: "+revivalCode+"\nElement name: "+elementName;
								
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
								System.out.println("Email sent successfully for emergency request ID: "+request_id);
							}
							else
								System.out.println("Insert query into PostgreSQL failure ...");
						}
					}
				break;
				
				case 2://Forced
					outageCode=elementCodeRepo.getForcedOutageCodeRepo(request_id);
					revivalCode=elementCodeRepo.getForcedRevivalCodeRepo(request_id);
					status_id=elementCodeRepo.getForcedStatusIdRepo(request_id);
					
					for(InsertSharedCodesUsernameDTO insertSharedCodesUsername:userList)
					{
						user_id=insertSharedCodesUsername.getUser_id();
						user_name=insertSharedCodesUsername.getUser_name();
						cb_inserted_on=LocalDateTime.now();
						
						if(status_id==6||status_id==8||status_id==9)
						{
							elementCodeRepo.insertSharedCodesRepo(request_id, outageCode, user_id, user_name,
									"FORCED OUTAGE", cb_inserted_on);
							insertStatus++;
							
							if(insertStatus>0)
							{
								//Get element name to send into mail
								elementName=elementCodeRepo.getForcedElementRepo(request_id);
								
								//Get user id for email fetching
								userIdList=elementCodeRepo.getUserIdForMailAddress(request_id);
								
								//Get list of email address of associated stakeholders
								sendToList=elementCodeRepo.getEmailAddressExtraUsers(userIdList);
								
								//Create the mail subject and mail body strings to be sent
								emailSubject="Forced outage code: "+outageCode+" issued for element name: "+elementName;
								emailBody="Forced outage code: "+outageCode+"\nElement name: "+elementName;
								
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
								System.out.println("Email sent successfully for forced request ID: "+request_id);
							}
							else
								System.out.println("Insert query into PostgreSQL failure ...");
						}
						if(status_id==16||status_id==18||status_id==19)
						{
							elementCodeRepo.insertSharedCodesRepo(request_id, revivalCode, user_id, user_name,
									"FORCED REVIVAL", cb_inserted_on);
							insertStatus++;
							
							if(insertStatus>0)
							{
								//Get element name to send into mail
								elementName=elementCodeRepo.getForcedElementRepo(request_id);
								
								//Get user id for email fetching
								userIdList=elementCodeRepo.getUserIdForMailAddress(request_id);
								
								//Get list of email address of associated stakeholders
								sendToList=elementCodeRepo.getEmailAddressExtraUsers(userIdList);
								
								//Create the mail subject and mail body strings to be sent
								emailSubject="Revival code: "+revivalCode+" issued for element name: "+elementName;
								emailBody="Revival code: "+revivalCode+"\nElement name: "+elementName;
								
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
								System.out.println("Email sent successfully for forced request ID: "+request_id);
							}
							else
								System.out.println("Insert query into PostgreSQL failure ...");
						}
					}
				break;
				
				case 3://Generic
					outageCode=elementCodeRepo.getGenericCodeRepo(request_id);
					
					for(InsertSharedCodesUsernameDTO insertSharedCodesUsername:userList)
					{
						user_id=insertSharedCodesUsername.getUser_id();
						user_name=insertSharedCodesUsername.getUser_name();
						cb_inserted_on=LocalDateTime.now();
						
						elementCodeRepo.insertSharedCodesRepo(request_id, outageCode, user_id, user_name, "GENERIC CODE",
								cb_inserted_on);
						insertStatus++;
					}
					
					if(insertStatus>0)
					{
						//Get element name to send into mail
						//elementName=elementCodeRepo.getGenericElementRepo(request_id);
						
						//Get user id for email fetching
						userIdList=elementCodeRepo.getUserIdForMailAddress(request_id);
						
						//Get list of email address of associated stakeholders
						sendToList=elementCodeRepo.getEmailAddressExtraUsers(userIdList);
						
						//Create the mail subject and mail body strings to be sent
						emailSubject="Generic code: "+outageCode+" issued";
						emailBody="Generic code: "+outageCode+" is issued.";
						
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
						System.out.println("Email sent successfully for generic request ID: "+request_id);
					}
					else
						System.out.println("Insert query into PostgreSQL failure ...");
				break;
				
				case 4://Element
					outageCode=elementCodeRepo.getElementCodeRepo(request_id);
					
					for(InsertSharedCodesUsernameDTO insertSharedCodesUsername:userList)
					{
						user_id=insertSharedCodesUsername.getUser_id();
						user_name=insertSharedCodesUsername.getUser_name();
						cb_inserted_on=LocalDateTime.now();
						
						elementCodeRepo.insertSharedCodesRepo(request_id, outageCode, user_id, user_name, "ELEMENT CODE",
								cb_inserted_on);
						insertStatus++;
					}
					
					if(insertStatus>0)
					{
						//Get element name to send into mail
						elementName=elementCodeRepo.getElementCodeElementRepo(request_id);
						
						//Get user id for email fetching
						userIdList=elementCodeRepo.getUserIdForMailAddress(request_id);
						
						//Get list of email address of associated stakeholders
						sendToList=elementCodeRepo.getEmailAddressExtraUsers(userIdList);
						
						//Create the mail subject and mail body strings to be sent
						emailSubject="Element code: "+outageCode+" issued for element name: "+elementName;
						emailBody="Element code: "+outageCode+"\nElement name: "+elementName;
						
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
						System.out.println("Email sent successfully for element code request ID: "+request_id);
					}
					else
						System.out.println("Insert query into PostgreSQL failure ...");
				break;
				
				case 5://Opportunity
					outageCode=elementCodeRepo.getOpportunityCodeRepo(request_id);
					revivalCode=elementCodeRepo.getOpportunityReturnCodeRepo(request_id);
					status_id=elementCodeRepo.getOpportunityStatusIdRepo(request_id);
					
					for(InsertSharedCodesUsernameDTO insertSharedCodesUsername:userList)
					{
						user_id=insertSharedCodesUsername.getUser_id();
						user_name=insertSharedCodesUsername.getUser_name();
						cb_inserted_on=LocalDateTime.now();
						
						if(status_id==6)
						{
							elementCodeRepo.insertSharedCodesRepo(request_id, outageCode, user_id, user_name,
									"OPPORTUNITY", cb_inserted_on);
							insertStatus++;
							
							if(insertStatus>0)
							{
								//Get element name to send into mail
								elementName=elementCodeRepo.getOpportunityCodeElementRepo(request_id);
								
								//Get user id for email fetching
								userIdList=elementCodeRepo.getUserIdForMailAddress(request_id);
								
								//Get list of email address of associated stakeholders
								sendToList=elementCodeRepo.getEmailAddressExtraUsers(userIdList);
								
								//Create the mail subject and mail body strings to be sent
								emailSubject="Opportunity code: "+outageCode+" issued for element name: "+elementName;
								emailBody="Opportunity code: "+outageCode+"\nElement name: "+elementName;
								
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
								System.out.println("Email sent successfully for opportunity code request ID: "+request_id);
							}
							else
								System.out.println("Insert query into PostgreSQL failure ...");
						}
						if(status_id==16)
						{
							elementCodeRepo.insertSharedCodesRepo(request_id, revivalCode, user_id, user_name,
									"OPPORTUNITY RETURN", cb_inserted_on);
							insertStatus++;
							
							if(insertStatus>0)
							{
								//Get element name to send into mail
								elementName=elementCodeRepo.getOpportunityCodeElementRepo(request_id);
								
								//Get user id for email fetching
								userIdList=elementCodeRepo.getUserIdForMailAddress(request_id);
								
								//Get list of email address of associated stakeholders
								sendToList=elementCodeRepo.getEmailAddressExtraUsers(userIdList);
								
								//Create the mail subject and mail body strings to be sent
								emailSubject="Opportunity return code: "+revivalCode+" issued for element name: "+elementName;
								emailBody="Opportunity return code: "+revivalCode+"\nElement name: "+elementName;
								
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
								System.out.println("Email sent successfully for opportunity code request ID: "+request_id);
							}
							else
								System.out.println("Insert query into PostgreSQL failure ...");
						}
					}
				break;
				
				case 6://Approved
					outageCode=elementCodeRepo.getApprovedOutageCodeRepo(request_id);
					revivalCode=elementCodeRepo.getApprovedRevivalCodeRepo(request_id);
					status_id=elementCodeRepo.getApprovedStatusIdRepo(request_id);
					
					for(InsertSharedCodesUsernameDTO insertSharedCodesUsername:userList)
					{
						user_id=insertSharedCodesUsername.getUser_id();
						user_name=insertSharedCodesUsername.getUser_name();
						cb_inserted_on=LocalDateTime.now();
						
						if(status_id==6||status_id==8||status_id==9)
						{
							elementCodeRepo.insertSharedCodesRepo(request_id, outageCode, user_id, user_name,
									"PLANNED OUTAGE", cb_inserted_on);
							insertStatus++;
							
							if(insertStatus>0)
							{
								//Get element name to send into mail
								elementName=elementCodeRepo.getApprovedRequestElementRepo(request_id);
								
								//Get user id for email fetching
								userIdList=elementCodeRepo.getUserIdForMailAddress(request_id);
								
								//Get list of email address of associated stakeholders
								sendToList=elementCodeRepo.getEmailAddressExtraUsers(userIdList);
								
								//Create the mail subject and mail body strings to be sent
								emailSubject="Approved outage code: "+outageCode+" issued for element name: "+elementName;
								emailBody="Approved outage code: "+outageCode+"\nElement name: "+elementName;
								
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
								System.out.println("Email sent successfully for shutdown request ID: "+request_id);
							}
							else
								System.out.println("Insert query into PostgreSQL failure ...");
						}
						if(status_id==16||status_id==18||status_id==19)
						{
							elementCodeRepo.insertSharedCodesRepo(request_id, revivalCode, user_id, user_name,
									"PLANNED REVIVAL", cb_inserted_on);
							insertStatus++;
							
							if(insertStatus>0)
							{
								//Get element name to send into mail
								elementName=elementCodeRepo.getApprovedRequestElementRepo(request_id);
								
								//Get user id for email fetching
								userIdList=elementCodeRepo.getUserIdForMailAddress(request_id);
								
								//Get list of email address of associated stakeholders
								sendToList=elementCodeRepo.getEmailAddressExtraUsers(userIdList);
								
								//Create the mail subject and mail body strings to be sent
								emailSubject="Revival code: "+revivalCode+" issued for element name: "+elementName;
								emailBody="Revival code: "+revivalCode+"\nElement name: "+elementName;
								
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
								System.out.println("Email sent successfully for shutdown request ID: "+request_id);
							}
							else
								System.out.println("Insert query into PostgreSQL failure ...");
						}
					}
				break;
				
				case 7:
					revivalCode=elementCodeRepo.getTrippingRevivalCodeRepo(request_id);
					
					for(InsertSharedCodesUsernameDTO insertSharedCodesUsername:userList)
					{
						user_id=insertSharedCodesUsername.getUser_id();
						user_name=insertSharedCodesUsername.getUser_name();
						cb_inserted_on=LocalDateTime.now();
						
						elementCodeRepo.insertSharedCodesRepo(request_id, revivalCode, user_id, user_name,
								"TRIPPING REVIVAL", cb_inserted_on);
						insertStatus++;
						
						if(insertStatus>0)
						{
							//Get element name to send into mail
							elementName=elementCodeRepo.getApprovedRequestElementRepo(request_id);
							
							//Get user id for email fetching
							userIdList=elementCodeRepo.getUserIdForMailAddress(request_id);
							
							//Get list of email address of associated stakeholders
							sendToList=elementCodeRepo.getEmailAddressExtraUsers(userIdList);
							
							//Create the mail subject and mail body strings to be sent
							emailSubject="Revival code: "+revivalCode+" issued for element name: "+elementName;
							emailBody="Revival code: "+revivalCode+"\nElement name: "+elementName;
							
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
							System.out.println("Email sent successfully for shutdown request ID: "+request_id);
						}
					}
				break;
				
				default:
					System.out.println("Incorrect inputs ...");
				break;
			}
		}
		catch(Exception e)
		{
			System.out.println("Exception in insertSharedCodes ...");
			e.printStackTrace();
		}
		
		if(insertStatus>0 && resultMail!=null)//success
			return 1;
		else if(insertStatus==0)//insert failed
			return -1;
		else//Any other exception
			return 0;
	}
	
	//Get all the data inserted into the shared codes table
	public List<GetSharedRequestCodeRegistryDTO> getSharedRequestCodeRegistry(Integer request_id)
	{
		List<GetSharedRequestCodeRegistryDTO> res=null;
		
		try
		{
			res=elementCodeRepo.getSharedRequestCodeRegistry(request_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in getSharedRequestCodeRegistry ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Get list of all codes shared with various users for today
	/*public List<GetSharedRequestCodeRegistryDTO> getAllCodesSharedToday()
	{
		List<GetSharedRequestCodeRegistryDTO> res=null;
		
		try
		{
			res=elementCodeRepo.getAllCodesSharedTodayRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in getAllCodesSharedToday ...");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Get list of all codes shared with various users between dates
	/*public List<GetSharedRequestCodeRegistryDTO> getAllCodesSharedBetweenDates(String strFromDate, String strToDate)
	{
		List<GetSharedRequestCodeRegistryDTO> res=null;
		LocalDate fromDate=null, toDate=null;
		DateTimeFormatter fomatter=DateTimeFormatter.ofPattern("yyyy-MM-dd");
		fromDate=LocalDate.parse(strFromDate, fomatter);
		toDate=LocalDate.parse(strToDate, fomatter);
		
		try
		{
			res=elementCodeRepo.getAllCodesSharedBetweenDatesRepo(fromDate, toDate);
		}
		catch(Exception e)
		{
			System.out.println("Exception in getAllCodesSharedBetweenDates ...");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	/*Scenario: A code issued by operator at WRLDC CR to a Codebook user "A" on an element.
	 * 1) Approved: The same code is automatically issued to other Codebook users "X" who are mapped with
	 * the same Oracle requester as user A.
	 * 2) Non-approved: The same code is automatically issued to other Codebook users "Y" who are mapped with
	 * the same Oracle owner as user A, for the respective element.
	 * */
	
	public Set<String> getOwnerRequesterAssociatedCBUsers(Integer request_id, String code_type)
	{
		Set<String> finalUsers=null, semiFinalUsers=null;
		Set<String> listOwnerNameFromOracle=new HashSet<>();
		List<FetchOwnersForcedEmergencyDTO> listOwnerIdNameFromOracle=null;
		FetchElementNameForcedOutageDTO dto=null;
		
		try
		{
			switch(code_type.toUpperCase())
			{
				case "PLANNED":
					//Fetching all requesters
					finalUsers=elementCodeRepo.getUsersIssuedCodesApprovedRepo(request_id);
					
					//Fetching all owners
					dto=elementCodeRepo.checkAssociationApprovedRepo(request_id);
					listOwnerIdNameFromOracle=getElementOwnerListFromOracle(dto.getId(), dto.getElement_name());
					for(FetchOwnersForcedEmergencyDTO oracle:listOwnerIdNameFromOracle)
						listOwnerNameFromOracle.add(oracle.getOwner_name());
					semiFinalUsers=elementCodeRepo.getUsersIssuedCodesNonApprovedRepo(listOwnerNameFromOracle);
					finalUsers.addAll(semiFinalUsers);
					
					return finalUsers;
					
				case "APPROVED":
					//Fetching all requesters
					finalUsers=elementCodeRepo.getUsersIssuedCodesApprovedRepo(request_id);
					
					//Fetching all owners
					dto=elementCodeRepo.checkAssociationApprovedRepo(request_id);
					listOwnerIdNameFromOracle=getElementOwnerListFromOracle(dto.getId(), dto.getElement_name());
					for(FetchOwnersForcedEmergencyDTO oracle:listOwnerIdNameFromOracle)
						listOwnerNameFromOracle.add(oracle.getOwner_name());
					semiFinalUsers=elementCodeRepo.getUsersIssuedCodesNonApprovedRepo(listOwnerNameFromOracle);
					finalUsers.addAll(semiFinalUsers);
					
					return finalUsers;
				
				case "OPPORTUNITY":
					dto=elementCodeRepo.checkAssociationOpportunityRepo(request_id);
				break;
				
				case "EMERGENCY":
					dto=elementCodeRepo.checkAssociationEmergencyRepo(request_id);
				break;
				
				case "FORCED":
					dto=elementCodeRepo.checkAssociationForcedRepo(request_id);
				break;
				
				case "ELEMENT":
					dto=elementCodeRepo.checkAssociationElementRepo(request_id);
				break;
				
				case "GENERIC":
					dto=elementCodeRepo.checkAssociationGenericRepo(request_id);
				break;
				
				case "ELEMENT_TRIP":
					dto=elementCodeRepo.checkAssociationTripRepo(request_id);
				break;
				
				default:
					System.out.println("Invalid code type.");
				break;
			}
			
			if(dto.getId()>0)
			{
				listOwnerIdNameFromOracle=getElementOwnerListFromOracle(dto.getId(), dto.getElement_name());
				for(FetchOwnersForcedEmergencyDTO oracle:listOwnerIdNameFromOracle)
					listOwnerNameFromOracle.add(oracle.getOwner_name());
				finalUsers=elementCodeRepo.getUsersIssuedCodesNonApprovedRepo(listOwnerNameFromOracle);
			}
			else
				System.out.println("Element absent for "+request_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in getOwnerRequesterAssociatedCBUsers ...");
			e.printStackTrace();
		}
		
		return finalUsers;
	}
	
	//Check if requested element is associated with the currently logged-in user.
	public List<FetchOwnersForcedEmergencyDTO> getElementOwnerListFromOracle(int element_id, String element_type)
	{
		List<FetchOwnersForcedEmergencyDTO> ownerListFromOracle=null;
		
		try
		{
			//System.out.println("Get owner list of requested element to check if the requester is associated with the element.");
			//Get owner list of requested element to check if the requester is associated with the element.
			//System.out.println(element_id+") "+element_type);
			ownerListFromOracle=emergencyOracleService.fetchOwnersForcedEmergencyElement(element_id, element_type);
			//System.out.println("ownerListFromOracle:\n");
			//for(FetchOwnersForcedEmergencyDTO dto:ownerListFromOracle)
			//{
				//System.out.print(dto.getId()+") ");
				//System.out.println(dto.getOwner_name());
			//}
		}
		catch(Exception e)
		{
			System.out.println("Exception in getElementOwnerListFromOracle ...");
			e.printStackTrace();
		}
		
		return ownerListFromOracle;
	}
		
	//View selected historical element code request
	public ElementCodeRequests getSelectedElementCodeIssuedHistory(int elementCodeRequestId)
	{
		ElementCodeRequests res=null;
		
		try
		{
			res=elementCodeRepo.getSelectedElementCodeIssuedHistoryRepo(elementCodeRequestId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in getSelectedElementCodeIssuedHistory service");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//single exe time
	public int singleExeTimeElementCode(UpdateNonApprovedExecutionTimeDTO dto)
	{
		int rowsAffected=0;
		Integer element_code_request_id=dto.getRequestId();
		String str_cb_element_code_execution_time=dto.getExecutionTime();
		DateTimeFormatter format=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		LocalDateTime cb_element_code_execution_time=LocalDateTime.parse
				(
						str_cb_element_code_execution_time,
						format
				);
		LocalDateTime issueTime=elementCodeRepo.getElementCodeIssueTimeRepo(element_code_request_id);
		
		try
		{
			if
			(
					cb_element_code_execution_time.isAfter(issueTime) &&
					cb_element_code_execution_time.isBefore(LocalDateTime.now())
			)
			{
				rowsAffected=elementCodeRepo.multipleElementCodeExecutionTimeRepo
						(
								cb_element_code_execution_time,
								element_code_request_id
						);
			}
			else
				System.out.println("Enter correct timing ... ");
		}
		catch(Exception e)
		{
			System.out.println("Exception in singleExeTime ... singleExeTimeElementCode");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Update multiple element code execution timings at once
	public int multipleElementCodeExecutionTime(MultipleNonApprovedExecutionTimeDTO multipleNonApprovedExecutionTime)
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
				LocalDateTime issueTime=elementCodeRepo.getElementCodeIssueTimeRepo(requestId);
				
				if
				(
						inputExecutionTime.isBefore(LocalDateTime.now()) &&
						inputExecutionTime.isAfter(issueTime)
				)
				{
					try
					{
						elementCodeRepo.multipleElementCodeExecutionTimeRepo(inputExecutionTime, requestId);
						rowsAffected++;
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
				else
					System.out.println("Future timing values not allowed for element code request id: "+requestId);
			}
		}
		catch (Exception e)
		{
			System.out.println("Exception occurred in multipleElementCodeExecutionTime ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Cancel element code
	public int cancelElementCode(Integer element_code_request_Id)
	{
		int rowsAffected=0;
		
		try
		{
			rowsAffected=elementCodeRepo.cancelElementCodeRepo(element_code_request_Id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in cancelElementCode ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Deny element code request
	public int denyElementCodeRequest(Integer element_code_request_Id)
	{
		int rowsAffected=0;
		
		try
		{
			rowsAffected=elementCodeRepo.denyElementCodeRequestRepo(element_code_request_Id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in denyElementCodeRequest ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
}
