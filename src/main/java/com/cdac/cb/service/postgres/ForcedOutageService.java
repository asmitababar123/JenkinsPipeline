package com.cdac.cb.service.postgres;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cdac.cb.dto.postgres.BetweenDatesDTO;
import com.cdac.cb.dto.postgres.CommonIssueCodeDTO;
import com.cdac.cb.dto.oracle.FetchOwnersForcedEmergencyDTO;
import com.cdac.cb.dto.oracle.OracleVerificationForIssueCodeDto;
import com.cdac.cb.dto.oracle.PushForcedOutageDateTimeToRealTimeOutageTableDTO;
import com.cdac.cb.dto.postgres.FetchElementNameForcedOutageDTO;
import com.cdac.cb.dto.postgres.FetchElementTypeForcedOutageDTO;
import com.cdac.cb.dto.postgres.FetchForcedOutageForCancelledRevivalDTO;
import com.cdac.cb.dto.postgres.GetAllForcedRemarksDTO;
import com.cdac.cb.dto.postgres.GetElementIDEntityIDForMailDTO;
import com.cdac.cb.dto.postgres.GetElementIDTypeForConsentDTO;
import com.cdac.cb.dto.postgres.MultipleForcedExecutionRevivalDto;
import com.cdac.cb.dto.postgres.MultipleForcedOutageExecutionDto;
import com.cdac.cb.dto.postgres.NewRequestForForcedOutageDTO;
import com.cdac.cb.dto.postgres.UpdateForcedRevivalExecutionTimeDTO;
import com.cdac.cb.dto.postgres.VoltageRegulationIssueCodeDTO;
import com.cdac.cb.model.postgres.ForcedOutageRequests;
import com.cdac.cb.dto.postgres.UpdateForcedOutageCodeExecutionTimeDto;
import com.cdac.cb.dto.postgres.UpdateForcedOutageRemarksDTO;
import com.cdac.cb.repository.oracle.ForcedOracleRepo;
import com.cdac.cb.repository.postgres.AutoRecloserCaseRepo;
import com.cdac.cb.repository.postgres.EmergencyOutageRepo;
import com.cdac.cb.repository.postgres.ForcedOutageRepo;
import com.cdac.cb.service.oracle.AutoReclosureOracleService;
import com.cdac.cb.service.oracle.EmergencyOracleService;
import com.cdac.cb.service.oracle.ForcedOracleService;
import com.cdac.cb.websocket.server.handlers.PendingVoltageRegulationRequestsFromStakeholderWSDTO;

@Service
public class ForcedOutageService
{
	@Autowired
	private ForcedOutageRepo forcedOutageRepo;
	
	@Autowired
	private ApprovedOutageService approvedOutageService;
	
	@Autowired
	private EmergencyOracleService emergencyOracleService;
	
	@Autowired
	private ForcedOracleService forcedOracleService;
	
	@Autowired
	private ForcedOracleRepo forcedOracleRepo;
	
	@Autowired
	private EmergencyOutageRepo emergencyOutageRepo;
	
	@Autowired
	private EmergencyOutageService emergencyOutageService;
	
	@Autowired
	private GeneralMailService generalMailService;
		
	@Autowired
	private AutoRecloserCaseRepo autoRecloserCaseRepo;
	
	@Autowired
	private AutoReclosureOracleService autoReclosureOracleService;
	
	//Voltage regulation outage requests from stakeholder table
	public List<ForcedOutageRequests> forcedOutageTable()
	{
		List<ForcedOutageRequests> res=new ArrayList<>();
		
		try
		{
			res=forcedOutageRepo.forcedOutageTableRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in forcedOutageTableOperatorHome service.");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//All forced records between dates
	public List<ForcedOutageRequests> allForcedRecordsBetweenDates(BetweenDatesDTO betweenDates)
	{
		List<ForcedOutageRequests> res=null;
		String strFromDate=betweenDates.getFromDate();
		String strToDate=betweenDates.getToDate();
		DateTimeFormatter format=DateTimeFormatter.ofPattern("yyyy-MM-dd");
		LocalDate fromDate=LocalDate.parse(strFromDate, format);
		LocalDate toDate=LocalDate.parse(strToDate, format);
		
		try
		{
			res=forcedOutageRepo.allForcedRecordsBetweenDatesRepo(fromDate, toDate);
		}
		catch(Exception e)
		{
			System.out.println("Exception in allForcedRecordsBetweenDates ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Forced outage view button API
	public ForcedOutageRequests forcedOutageRequest(Integer forcedRequestId)
	{
		ForcedOutageRequests res=null;
		
		try
		{
			res=forcedOutageRepo.forcedOutageRequestRepo(forcedRequestId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in forcedOutageRequestOperatorHome ... ");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Voltage regulation requests from stakeholder on operator homepage
	public List<ForcedOutageRequests> pendingVoltageRegulationFromStakeholder()
	{
		List<ForcedOutageRequests> res=null;
		
		try
		{
			res=forcedOutageRepo.pendingVoltageRegulationFromStakeholderRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in pendingVoltageRegulationFromStakeholder ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Voltage regulation requests from stakeholder on operator homepage
	public List<PendingVoltageRegulationRequestsFromStakeholderWSDTO> pendingVoltageRegulationFromStakeholderWS()
	{
		List<PendingVoltageRegulationRequestsFromStakeholderWSDTO> res=null;
		
		try
		{
			res=forcedOutageRepo.pendingVoltageRegulationFromStakeholderWSRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in pendingVoltageRegulationFromStakeholder ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Get selected forced outage record for view issued codes page
	/*public ForcedOutageRequests selectForcedOutageViewCodes(Integer forcedRequestId)
	{
		ForcedOutageRequests res=null;
		
		try
		{
			res=forcedOutageRepo.selectForcedOutageViewCodesRepo(forcedRequestId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in selectForcedOutageViewCodes.");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Get list of reasons for forced outage
	/*public List<String> getForcedOutageReason()
	{
		List<String> res=null;
		
		try
		{
			res=forcedOutageRepo.getForcedOutageReasonRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Fetch element type (hardcoded)
	/*public List<String> getElementType()
	{
		List<String> l=new ArrayList<>();
		l.add("ac_transmission_line_circuit");
		l.add("bay");
		l.add("bus");
		l.add("bus_reactor");
		l.add("fsc");
		l.add("generating_unit");
		l.add("hvdc_line_circuit");
		l.add("hvdc_pole");
		l.add("line_reactor");
		l.add("tcsc");
		l.add("transformer");
		
		return l;
	}*/
	
	//Fetch element type for emergency outage and forced outage
	public List<FetchElementTypeForcedOutageDTO> getElementType()
	{
		List<FetchElementTypeForcedOutageDTO> res=new ArrayList<>();
		
		try
		{
			res=forcedOutageRepo.getElementTypeListRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in getElementType ...");
			e.printStackTrace();
		}
		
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
		res.add(ac_line);
		
		FetchElementTypeForcedOutageDTO bay=new FetchElementTypeForcedOutageDTO()
		{
			@Override
			public int getId()
			{
				return 24;
			}
			
			@Override
			public String getElement_name()
			{
				return "bay".toUpperCase();
			}
		};
		res.add(bay);
		
		FetchElementTypeForcedOutageDTO bus=new FetchElementTypeForcedOutageDTO()
		{
			@Override
			public int getId()
			{
				return 16;
			}
			
			@Override
			public String getElement_name()
			{
				return "bus".toUpperCase();
			}
		};
		res.add(bus);
		
		FetchElementTypeForcedOutageDTO br=new FetchElementTypeForcedOutageDTO()
		{
			@Override
			public int getId()
			{
				return 4;
			}
			
			@Override
			public String getElement_name()
			{
				return "bus_reactor".toUpperCase();
			}
		};
		res.add(br);
		
		FetchElementTypeForcedOutageDTO fsc=new FetchElementTypeForcedOutageDTO()
		{
			@Override
			public int getId()
			{
				return 10;
			}
			
			@Override
			public String getElement_name()
			{
				return "fsc".toUpperCase();
			}
		};
		res.add(fsc);
		
		FetchElementTypeForcedOutageDTO gu=new FetchElementTypeForcedOutageDTO()
		{
			@Override
			public int getId()
			{
				return 8;
			}
			
			@Override
			public String getElement_name()
			{
				return "generating_unit".toUpperCase();
			}
		};
		res.add(gu);
		
		FetchElementTypeForcedOutageDTO hp=new FetchElementTypeForcedOutageDTO()
		{
			@Override
			public int getId()
			{
				return 13;
			}
			
			@Override
			public String getElement_name()
			{
				return "hvdc_pole".toUpperCase();
			}
		};
		res.add(hp);
		
		FetchElementTypeForcedOutageDTO hlc=new FetchElementTypeForcedOutageDTO()
		{
			@Override
			public int getId()
			{
				return 15;
			}
			
			@Override
			public String getElement_name()
			{
				return "hvdc_line_circuit".toUpperCase();
			}
		};
		res.add(hlc);
		
		FetchElementTypeForcedOutageDTO lr=new FetchElementTypeForcedOutageDTO()
		{
			@Override
			public int getId()
			{
				return 5;
			}
			
			@Override
			public String getElement_name()
			{
				return "line_reactor".toUpperCase();
			}
		};
		res.add(lr);
		
		FetchElementTypeForcedOutageDTO tcsc=new FetchElementTypeForcedOutageDTO()
		{
			@Override
			public int getId()
			{
				return 12;
			}
			
			@Override
			public String getElement_name()
			{
				return "tcsc".toUpperCase();
			}
		};
		res.add(tcsc);
		
		FetchElementTypeForcedOutageDTO tx=new FetchElementTypeForcedOutageDTO()
		{
			@Override
			public int getId()
			{
				return 9;
			}
			
			@Override
			public String getElement_name()
			{
				return "transformer".toUpperCase();
			}
		};
		res.add(tx);*/
		
		return res;
	}
	
	//Get element name as per the selected element type
	public List<FetchElementNameForcedOutageDTO> getElementName(String element_type)
	{
		switch(element_type.toLowerCase())
		{
			case "ac_transmission_line_circuit":
				return forcedOracleRepo.getForcedOutageElementACLineRepo();
				
			case "bay":
				return forcedOracleRepo.getForcedOutageElementBayRepo();
				
			case "bus":
				return forcedOracleRepo.getForcedOutageElementBusRepo();
				
			case "bus_reactor":
				return forcedOracleRepo.getForcedOutageElementBRRepo();
				
			case "fsc":
				return forcedOracleRepo.getForcedOutageElementFSCRepo();
				
			case "generating_unit":
				return forcedOracleRepo.getForcedOutageElementGURepo();
				
			case "hvdc_line_circuit":
				return forcedOracleRepo.getForcedOutageEmerOutElementHVDCLRepo();
				
			case "hvdc_pole":
				return forcedOracleRepo.getForcedOutageElementHVDCPRepo();
				
			case "line_reactor":
				return forcedOracleRepo.getForcedOutageElementLRRepo();
				
			case "tcsc":
				return forcedOracleRepo.getForcedOutageElementTCSCRepo();
				
			case "transformer":
				return forcedOracleRepo.getForcedOutageElementTransformerRepo();
				
			default:
				return null;
		}
	}
	
	//Submit new forced outage request
	public int newRequestForForcedOutage(NewRequestForForcedOutageDTO newRequestForForcedOutageDto, String operator_name)
	{
		Integer forcedRequestId=null;
		List<OracleVerificationForIssueCodeDto> res=null;
		String elementName=newRequestForForcedOutageDto.getElementName();
		
		String emailSubject=null, emailBody=null;
		String mailSub1="Forced outage/voltage regulation outage code for ", mailSub2=" issued at ";
		String mailBody1="Forced outage/voltage regulation outage code ", mailBody2=" issued for request ID ";
		String strOutageCodeIssueTime=null;
		List<String> sendToList=new ArrayList<>();
		List<String> result=new ArrayList<>();
		List<Integer> ownerIdList=new ArrayList<>();
		//GetElementIDTypeForConsentDTO dtoElementList=null;
		List<FetchOwnersForcedEmergencyDTO> dtoOwnerList=null;
		
		res=emergencyOracleService.checkElementOutageStatusEmergencyInReportingDB(elementName);
		
		if(res.size()==0)
		{
			String reason=newRequestForForcedOutageDto.getReason();
			int reasonId=newRequestForForcedOutageDto.getReasonId();
			int entityId=newRequestForForcedOutageDto.getEntityId();
			int elementId=newRequestForForcedOutageDto.getElementId();
			String elementType=newRequestForForcedOutageDto.getElementType();
			//String startDate=newRequestForForcedOutageDto.getStartDate();
			//String endDate=newRequestForForcedOutageDto.getEndDate();
			String remarks=newRequestForForcedOutageDto.getRemarks();
			//String userName=username.toLowerCase();
			int operator_id=forcedOutageRepo.fetchRequesterIdRepo(operator_name);
			//DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
			//LocalDateTime sd=LocalDateTime.parse(startDate, formatter);
			//LocalDateTime ed=LocalDateTime.parse(endDate, formatter);
			String cbForcedOutageCode=approvedOutageService.generateGridCode();
			String otherLDCCodes=newRequestForForcedOutageDto.getOtherLDCCodes();
			//int elementId=0;
			String stakeholder_name=newRequestForForcedOutageDto.getStakeholder_name();
			int stakeholder_id=forcedOutageRepo.getRequesterIdForConsentForcedRepo(stakeholder_name);
			
			try
			{
				forcedRequestId=forcedOutageRepo.newRequestForForcedOutageRepo(reason, reasonId, entityId, elementType, elementId, elementName,
				operator_name, operator_id, remarks, cbForcedOutageCode, otherLDCCodes, stakeholder_name, stakeholder_id);
				
				//Get list of email address of associated stakeholders
				//sendToList=forcedOutageRepo.getEmailOfAssociatedUsersRepo(forcedRequestId);
				
				//Get element type and element id o find element owner list
				//dtoElementList=elementCodeRepo.elementIdAndTypeForMailsRepo(issueElementCode.getElementCodeRequestId());
				
				//Get associated owners
				dtoOwnerList=emergencyOracleService.fetchOwnersForcedEmergencyElement
						(
								elementId,
								elementType
						);
				
				for(FetchOwnersForcedEmergencyDTO dto:dtoOwnerList)
					ownerIdList.add(dto.getId());
				
				//Get email of CB users mapped with owners of currently selected auto-reclosure id
				sendToList=autoRecloserCaseRepo.getEmailOfAssociatedUsersRepo(ownerIdList);
				sendToList.add("wrldccodebook@grid-india.in");
				
				//Append the current emergency request ID and the newly generated outage code string to email subject
				strOutageCodeIssueTime=forcedOutageRepo.getOutageCodeIssueTimeRepo(forcedRequestId);
				strOutageCodeIssueTime=strOutageCodeIssueTime.substring(11, 16);
				mailSub1=mailSub1+elementName;
				mailSub2=mailSub2+strOutageCodeIssueTime+" hours";
				
				//Append the current emergency request ID and the newly generated outage code string to email subject
				mailBody1=mailBody1+cbForcedOutageCode;
				mailBody2=mailBody2+forcedRequestId;
				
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
				System.out.println("Email sent successfully for forced request ID: "+forcedRequestId);
			}
			catch(Exception e)
			{
				System.out.println("Exception occurred at forced outage service ... ");
				e.printStackTrace();
			}
		}
		else
			System.out.println(elementName+" is already out.");
		
		return forcedRequestId;
	}
	
	//Create outage code for voltage regulations request from stakeholder
	public int createOutageCodeForVRFromST(VoltageRegulationIssueCodeDTO issueNewVRForcedOutageCode, String username)
	{
		List<OracleVerificationForIssueCodeDto> res=null;
		Integer forcedRequestId=issueNewVRForcedOutageCode.getRequestId();
		String otherLDCCodes=issueNewVRForcedOutageCode.getOtherLDCCodes();
		String reason=issueNewVRForcedOutageCode.getReason();
		int reasonId=issueNewVRForcedOutageCode.getReasonId();
		String elementName=forcedOutageRepo.getElementNameFromForcedReqIdRepo(forcedRequestId);
		
		String emailSubject=null, emailBody=null;
		String strOutageCodeIssueTime=null;
		String mailSub1="Forced outage/voltage regulation outage code for ", mailSub2=" issued at ";
		String mailBody1="Forced outage/voltage regulation outage code ", mailBody2=" issued for request ID ";
		List<String> sendToList=new ArrayList<>();
		List<String> result=new ArrayList<>();
		List<Integer> ownerIdList=new ArrayList<>();
		GetElementIDTypeForConsentDTO dtoElementList=null;
		List<FetchOwnersForcedEmergencyDTO> dtoOwnerList=null;
		
		int rowsAffected=0;
		
		res=emergencyOracleService.checkElementOutageStatusEmergencyInReportingDB(elementName);
		
		if(res.size()==0)
		{
			try
			{
				String cbForcedOutageCode=approvedOutageService.generateGridCode();
				String issueByName=username;
				int issueById=forcedOutageRepo.fetchRequesterIdRepo(issueByName);
				
				rowsAffected=forcedOutageRepo.createOutageCodeForVRFromSTRepo(forcedRequestId, cbForcedOutageCode, issueByName,
				issueById, otherLDCCodes, reasonId, reason);
				
				//Get list of email address of associated stakeholders
				//sendToList=forcedOutageRepo.getEmailOfAssociatedUsersRepo(forcedRequestId);
				
				//Get element type and element id o find element owner list
				dtoElementList=forcedOutageRepo.elementIdAndTypeForMailsRepo(forcedRequestId);
				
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
				strOutageCodeIssueTime=forcedOutageRepo.getOutageCodeIssueTimeRepo(forcedRequestId);
				strOutageCodeIssueTime=strOutageCodeIssueTime.substring(11, 16);
				mailSub1=mailSub1+elementName;
				mailSub2=mailSub2+strOutageCodeIssueTime+" hours";
				
				//Append the current emergency request ID and the newly generated outage code string to email subject
				mailBody1=mailBody1+cbForcedOutageCode;
				mailBody2=mailBody2+forcedRequestId;
				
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
				System.out.println("Email sent successfully for emergency request ID: "+forcedRequestId);
			}
			catch(Exception e)
			{
				System.out.println("Exception in createOutageCodeForVRFromST ... ");
				e.printStackTrace();
			}
		}
		else
		{
			System.out.println(elementName+" is already out.");
		}
		
		return rowsAffected;
	}
	
	//Get list of pending voltage regulation requests from stakeholder
	/*public List<ForcedOutageRequests> getVRRequestListFromST()
	{
		List<ForcedOutageRequests> res=null;
		
		try
		{
			res=forcedOutageRepo.getVRRequestListFromSTRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in getVRRequestListFromST ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Get selected pending voltage regulation requests from stakeholder
	/*public ForcedOutageRequests getVRSelectedRequestFromST(Integer forcedRequestId)
	{
		ForcedOutageRequests res=null;
		
		try
		{
			res=forcedOutageRepo.getVRSelectedRequestFromSTRepo(forcedRequestId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in getVRSelectedRequestFromST ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Deny voltage regulation request from stakeholder
	public int denyVRRequestFromST(Integer forcedRequestId)
	{
		int rowsAffected=0;
		
		try
		{
			rowsAffected=forcedOutageRepo.denyVRRequestFromSTRepo(forcedRequestId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in denyVRRequestFromSTRepo ... ");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Fetch list of requests for adding outage code execution time
	/*public List<ForcedOutageRequests> getListOfForcedRequestsForUpdatingOutageExecutionTime()
	{
		List<ForcedOutageRequests> res=null;
		try
		{
			res=forcedOutageRepo.getListOfForcedRequestsForUpdatingOutageExecutionTimeRepo();
		}
		catch (Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		return res;
	}*/
		
	//Fetch the details of the selected request from the above list
	/*public ForcedOutageRequests getSelectedForcedRequestForUpdatingExecutionTime(Integer forcedRequestId)
	{
		ForcedOutageRequests res=null;
		
		try
		{
			res=forcedOutageRepo.getSelectedForcedRequestForUpdatingExecutionTimeRepo(forcedRequestId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		return res;
	}*/
		
	//Update outage execution time for the selected forced request from the list
	public int updateForcedOutageCodeExecutionTime
	(
			UpdateForcedOutageCodeExecutionTimeDto updateForcedOutCodeExecutionTimeDto
	)
	{
		String cbOutageCodeExecutionTime=null, strIssueTime=null;
		DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		Integer forcedRequestId, rowsAffected=0;
		LocalDateTime sd=null, issueTime=null;
		
		cbOutageCodeExecutionTime=updateForcedOutCodeExecutionTimeDto.getCbOutageCodeExecutionTime();
		forcedRequestId=updateForcedOutCodeExecutionTimeDto.getForcedRequestId();
		sd=LocalDateTime.parse(cbOutageCodeExecutionTime, formatter);
		strIssueTime=forcedOutageRepo.getOutageCodeIssueTimeRepo(forcedRequestId);
		issueTime=LocalDateTime.parse(strIssueTime.substring(0, 16), formatter);
		
		if
		(
				sd.isBefore(LocalDateTime.now()) &&
				sd.isAfter(issueTime)
		)
		{
			try
			{
				rowsAffected=forcedOutageRepo.updateForcedOutageCodeExecutionTimeRepo(sd, forcedRequestId);
			}
			catch(Exception e)
			{
				System.out.println("Exception in Forced Outage Service ... ");
				e.printStackTrace();
			}
		}
		else
			System.out.println("Future time not allowed in forced outage exe time ...");
		
		return rowsAffected;
	}
	
	//Fetch forced outage requests for revival from stakeholder
	/*public List<ForcedOutageRequests> getForcedReqsEligibleForRevival()
	{
		List<ForcedOutageRequests> res=null;
		
		try
		{
			res=forcedOutageRepo.getForcedReqsEligibleForRevivalRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Select one request from the above list
	/*public ForcedOutageRequests displaySelectedForcedRequestForRevival(Integer forcedReqId)
	{
		ForcedOutageRequests res=null;
		
		try
		{
			res=forcedOutageRepo.displaySelectedForcedRequestForRevivalRepo(forcedReqId);
			//forcedOutageRepo.updateReqStatusRevivalUnderRevForcedRepo(forcedReqId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Get the list of users from whom consent is to be taken
	/*public List<GetConsentEntitiesDTO> fetchConsentEntitiesForElementForcedRevival(Integer forcedReqId)
	{
		List<GetConsentEntitiesDTO> listStakeHolder=null;
		int requesterId=forcedOutageRepo.fetchRequesterIdFromForcedRequestIdRepo(forcedReqId);
		
		try
		{
			listStakeHolder=emergencyOutageRepo.fetchConsentEntitiesRepo(requesterId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchConsentEntitiesForElementForcedRevival ...");
			e.printStackTrace();
		}
		
		return listStakeHolder;
	}*/
	
	//Insert forced_req_id, requester ID and user ID's from whom consent is to be taken
	public int askRevivalConsentFromSelectedEntities(Integer forcedRequestId, String[] consentUserNames, String comments,
	MultipartFile consentFile, String username)
	{
		int rowsAffected=0;
		String requesterUserName=username;
		int requesterUserId=forcedOutageRepo.getRequesterIdForConsentForcedRepo(requesterUserName);
		int requestedUserId=0;
		//List<Integer> requestIdList=emergencyOutageRepo.getListOfRequestIdRepo();
		
		try
		{
			for(String consentUser:consentUserNames)
			{
				try
				{
					requestedUserId=forcedOutageRepo.getRequesterIdForConsentForcedRepo(consentUser);
					
					forcedOutageRepo.insertRevivalConsentMappingForcedRepo(forcedRequestId, requesterUserId, requestedUserId);
					rowsAffected++;
				}
				catch(DataIntegrityViolationException ex)
				{
					System.out.println(consentUser+" already present in gridindia.consent_mapping ...");
				}
			}
			
			forcedOutageRepo.insertSubmittedConsentRepo(forcedRequestId, requesterUserId, comments);
			rowsAffected++;
			
			forcedOutageRepo.updateForcedRevivalConsentAskedRepo(forcedRequestId);
			rowsAffected++;
			
			emergencyOutageService.uploadFileToHardDisk(forcedRequestId, consentFile, 6);
			rowsAffected++;
		}
		catch(Exception e)
		{
			System.out.println("Exception in askRevivalConsentFromSelectedEntities ... ");
			e.printStackTrace();
		}
		
		return rowsAffected;
		
		/*if(!requestIdList.contains(forcedRequestId))
		{
			try
			{
				for(String consentUser:consentUserNames)
				{
					requestedUserId=forcedOutageRepo.getRequesterIdForConsentForcedRepo(consentUser);
					
					forcedOutageRepo.insertRevivalConsentMappingForcedRepo(forcedRequestId, requesterUserId, requestedUserId);
					rowsAffected++;
				}
				
				forcedOutageRepo.insertSubmittedConsentRepo(forcedRequestId, requesterUserId, comments);
				rowsAffected++;
				
				forcedOutageRepo.updateForcedRevivalConsentAskedRepo(forcedRequestId);
				rowsAffected++;
				
				emergencyOutageService.uploadFileToHardDisk(forcedRequestId, consentFile, 6);
				rowsAffected++;
				
				if(consentFile!=null)
				{
					if(consentFile.getSize()<5242880 && consentFile.getContentType().contains("pdf"))
					{
						//forcedOutageRepo.addForcedConsentFileRepo(forcedRequestId, consentFile.getBytes(), 6);
						emergencyOutageService.uploadFileToHardDisk(forcedRequestId, consentFile, 6);
						rowsAffected++;
					}
					else
						System.out.println("Only 5MB PDF files allowed ...");
				}
				else
					System.out.println("File is empty ...");
			}
			catch(Exception e)
			{
				System.out.println("Exception in askRevivalConsentFromSelectedEntities ... ");
				e.printStackTrace();
			}
		}
		else
		{
			try
			{
				forcedOutageRepo.insertSubmittedConsentRepo(forcedRequestId, requesterUserId, comments);
				rowsAffected++;
				
				forcedOutageRepo.updateForcedRevivalConsentAskedRepo(forcedRequestId);
				rowsAffected++;
				
				emergencyOutageService.uploadFileToHardDisk(forcedRequestId, consentFile, 6);
				rowsAffected++;
				
				if(consentFile!=null)
				{
					if(consentFile.getSize()<5242880 && consentFile.getContentType().contains("pdf"))
					{
						//forcedOutageRepo.addForcedConsentFileRepo(forcedRequestId, consentFile.getBytes(), 6);
						emergencyOutageService.uploadFileToHardDisk(forcedRequestId, consentFile, 6);
						rowsAffected++;
					}
					else
						System.out.println("Only 5MB PDF files allowed ...");
				}
				else
					System.out.println("File is empty ...");
			}
			catch(Exception e)
			{
				System.out.println("Exception in Forced Outage Service ... ");
				e.printStackTrace();
			}
		}*/
	}
	
	//Download the file uploaded while asking consent
	/*public DownloadEmergencyFileDTO downloadEmergencyOutageImage(Integer forcedRequestId, int outageType)
	{
		byte[] emergencyOutageImage=null;
		String fileTypeExt=null, newFileName=null, mimeType=null;
		Integer maxFileId=null;
		
		try
		{
			maxFileId=emergencyOutageRepo.getMaxFileId(forcedRequestId, outageType);
			
			emergencyOutageImage=emergencyOutageRepo.downloadEmergencyOutageImageRepo(forcedRequestId, outageType,
			maxFileId);
			
			if(emergencyOutageImage!=null)
			{
				switch(outageType)
				{
					case 6:
						mimeType=Files.probeContentType(Files.createTempFile("temp", ".pdf"));
						if(mimeType==null)
							mimeType=MimeTypeUtils.APPLICATION_OCTET_STREAM_VALUE;
						fileTypeExt=MimeTypeUtils.parseMimeType(mimeType).getSubtype();
						newFileName="forced_outage_request_"+forcedRequestId+"."+fileTypeExt;
					break;
				}
			}
		}
		catch(Exception e)
		{
			System.out.println("Exception in downloadEmergencyOutageImage service ... ");
			e.printStackTrace();
		}
		
		return new DownloadEmergencyFileDTO(newFileName, emergencyOutageImage);
	}*/
	
	//Deny forced outage request revival
	public int denyForcedReqRevival(Integer forcedReqId)
	{
		int rowsAffected=0;
		
		try
		{
			rowsAffected=forcedOutageRepo.denyForcedReqRevivalRepo(forcedReqId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Issue revival code
	public int issueForcedRevivalCode(CommonIssueCodeDTO commonIssueCode, String username)
	{
		List<OracleVerificationForIssueCodeDto> res=null;
		Integer forcedReqId=commonIssueCode.getRequestId();
		String elementName=forcedOutageRepo.getElementNameFromForcedReqIdRepo(forcedReqId);
		String otherLDCCodes=commonIssueCode.getOtherLDCCodes();
		int rowsAffected=0;
		String emailSubject=null, emailBody=null;
		String mailSub1="Forced outage/voltage regulation revival code for ", mailSub2=" issued at ";
		String mailBody1="Revival code ", mailBody2=" issued for element name ";
		String strRevivalCodeIssueTime=null;
		Set<String> sendToSet=new HashSet<>();
		List<String> sendToList=null;
		List<String> result=new ArrayList<>();
		GetElementIDEntityIDForMailDTO idForMail=null;
		List<FetchOwnersForcedEmergencyDTO> ownerList=new ArrayList<>();
		int user_id=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(username);
		
		res=emergencyOracleService.checkElementOutageStatusEmergencyInReportingDB(elementName);
		
		if(res.size()!=0)
		{
			try
			{
				//Create revival code string and update forced_outage_requests
				String cbRevivalCode=approvedOutageService.generateGridCode();
				rowsAffected=forcedOutageRepo.issueForcedRevivalCodeRepo
						(
								cbRevivalCode,
								forcedReqId,
								otherLDCCodes,
								username,
								user_id
						);
				
				//Element ID and Element type to get associated owners
				idForMail=forcedOutageRepo.getElementIDEntityIDForMailRepo(forcedReqId);
				
				//Get owners of the revival element from Oracle
				ownerList=emergencyOracleService.fetchOwnersForcedEmergencyElement(idForMail.getElement_id(), idForMail.getElement_type());
				
				//Get list of email address of associated stakeholders
				for(FetchOwnersForcedEmergencyDTO owner:ownerList)
					sendToSet.addAll(emergencyOutageRepo.getEmailOfAssociatedUsersForRevivalRepo(owner.getId()));
				
				sendToList=new ArrayList<>(sendToSet);
				sendToList.add("wrldccodebook@grid-india.in");
				
				//Append the current emergency request ID and the newly generated outage code string to email subject
				strRevivalCodeIssueTime=forcedOutageRepo.getRevivalCodeIssueTimeRepo(forcedReqId);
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
				System.out.println("Email sent successfully for forced request ID: "+forcedReqId);
			}
			catch(Exception e)
			{
				System.out.println("Exception in Forced Outage Service ... ");
				e.printStackTrace();
			}
		}
		
		return rowsAffected;
	}
	
	//Fetch list of forced outage revival requests eligible for revival code execution time
	/*public List<ForcedOutageRequests> fetchListForcedRevivalExecution()
	{
		List<ForcedOutageRequests> res=null;
		
		try
		{
			res=forcedOutageRepo.fetchListForcedRevivalExecutionRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Select one revival request from the above list
	/*public ForcedOutageRequests displaySelectedForcedForCodeExecution(Integer forcedReqId)
	{
		ForcedOutageRequests res=null;
		
		try
		{
			res=forcedOutageRepo.displaySelectedForcedForCodeExecutionRepo(forcedReqId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Update revival code execution time as and when required
	public int updateForcedOutageRevivalExecutionTime(UpdateForcedRevivalExecutionTimeDTO updateForcedRevivalExecutionTime)
	{
		String cbRevivalCodeExecutionTime=null, strIssueTime=null;
		DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		Integer forcedReqId, rowsAffected=0;
		LocalDateTime sd=null, issueTime=null;
		
		cbRevivalCodeExecutionTime=updateForcedRevivalExecutionTime.getCbRevivalCodeExecutionTime();
		forcedReqId=updateForcedRevivalExecutionTime.getForcedReqId();
		sd=LocalDateTime.parse(cbRevivalCodeExecutionTime, formatter);
		strIssueTime=forcedOutageRepo.getRevivalCodeIssueTimeRepo(forcedReqId);
		issueTime=LocalDateTime.parse(strIssueTime.substring(0, 16), formatter);
		
		if(sd.isBefore(LocalDateTime.now()) && sd.isAfter(issueTime))
		{
			try
			{
				rowsAffected=forcedOutageRepo.updateForcedOutageRevivalExecutionTimeRepo(sd, forcedReqId);
			}
			catch(Exception e)
			{
				System.out.println("Exception in Forced Outage Service ... ");
				e.printStackTrace();
			}
		}
		else
			System.out.println("Future timing not allowed in forced revival exe time ...");
		
		return rowsAffected;
	}
	
	//Fetch cancellation requests from stakeholder
	/*public List<ForcedOutageRequests> fetchCancelForcedReqListFromStakeHolder()
	{
		List<ForcedOutageRequests> res=null;
		
		try
		{
			res=forcedOutageRepo.fetchCancelForcedReqListFromStakeHolderRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Select one from the above list
	/*public ForcedOutageRequests selectCancelForcedReqFromStakeHolder(Integer forcedReqId)
	{
		ForcedOutageRequests res=null;
		
		try
		{
			res=forcedOutageRepo.selectCancelForcedReqFromStakeHolderRepo(forcedReqId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Approve cancellation of outage code
	public int approveForcedOutageCancel(Integer forcedReqId)
	{
		int rowsAffected=0;
		
		try
		{
			rowsAffected=forcedOutageRepo.approveForcedOutageCancelRepo(forcedReqId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Fetch revival cancellation requests from stakeholder
	/*public List<ForcedOutageRequests> fetchForcedRevivalCancelFromStakeholder()
	{
		List<ForcedOutageRequests> res=null;
		
		try
		{
			res=forcedOutageRepo.fetchForcedRevivalCancelFromStakeholderRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Select one request from the above list
	/*public ForcedOutageRequests selectOneForcedRevivalCancelReqFromSH(Integer forcedReqId)
	{
		ForcedOutageRequests res=null;
		
		try
		{
			res=forcedOutageRepo.selectOneForcedRevivalCancelReqFromSHRepo(forcedReqId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return res;
	}*/
	
	//Approve forced revival cancellation
	public int approveForcedRevivalCancel(Integer forcedReqId, String username)
	{
		int rowsAffected=0, user_id=0;
		FetchForcedOutageForCancelledRevivalDTO fetchForcedOutageForCancelledRevival=null;
		
		try
		{
			forcedOutageRepo.approveForcedRevivalCancelRepo(forcedReqId);
			rowsAffected++;
			
			fetchForcedOutageForCancelledRevival=forcedOutageRepo.fetchOutageDetailsForNewRevivalRepo(forcedReqId);
			
			if
			(
					fetchForcedOutageForCancelledRevival.getRequester_id()==null||
					fetchForcedOutageForCancelledRevival.getIssueby_id()==null||
					fetchForcedOutageForCancelledRevival.getFr_reason_id()==null
			)
			{
				user_id=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(username);
				
				//forcedOutageRepo.updateSTAndOPNameAndIdRepo(forcedReqId, user_id, username, user_id, username, 0, null);
				
				forcedOutageRepo.createNewForcedOutageRecordForRevivalRepo
				(
						fetchForcedOutageForCancelledRevival.getEntity_id(),
						fetchForcedOutageForCancelledRevival.getElement_id(),
						fetchForcedOutageForCancelledRevival.getElement_name(),
						fetchForcedOutageForCancelledRevival.getElement_type(),
						fetchForcedOutageForCancelledRevival.getIssueby_name(),
						fetchForcedOutageForCancelledRevival.getIssueby_id(),
						fetchForcedOutageForCancelledRevival.getCb_outage_code_issue_time(),
						fetchForcedOutageForCancelledRevival.getCb_outage_code_execution_time(),
						9,//cb_request_status_id
						fetchForcedOutageForCancelledRevival.getCb_outage_code_requested_time(),
						fetchForcedOutageForCancelledRevival.getCb_outage_code(),
						0,//fr_reason_id
						username,//login operator name when requester is null 
						user_id,//login operator id when requester is null
						fetchForcedOutageForCancelledRevival.getRequester_remarks(),
						fetchForcedOutageForCancelledRevival.getCb_outage_updated_oracle_time(),
						fetchForcedOutageForCancelledRevival.getOracle_record_id(),
						fetchForcedOutageForCancelledRevival.getStakeholder_vr_reason(),
						fetchForcedOutageForCancelledRevival.getOther_ldc_codes_outage(),
						fetchForcedOutageForCancelledRevival.getForced_reason_name()
				);
				
				rowsAffected++;
			}
			else
			{
				forcedOutageRepo.createNewForcedOutageRecordForRevivalRepo
				(
						fetchForcedOutageForCancelledRevival.getEntity_id(),
						fetchForcedOutageForCancelledRevival.getElement_id(),
						fetchForcedOutageForCancelledRevival.getElement_name(),
						fetchForcedOutageForCancelledRevival.getElement_type(),
						fetchForcedOutageForCancelledRevival.getIssueby_name(),
						fetchForcedOutageForCancelledRevival.getIssueby_id(),
						fetchForcedOutageForCancelledRevival.getCb_outage_code_issue_time(),
						fetchForcedOutageForCancelledRevival.getCb_outage_code_execution_time(),
						9,
						fetchForcedOutageForCancelledRevival.getCb_outage_code_requested_time(),
						fetchForcedOutageForCancelledRevival.getCb_outage_code(),
						fetchForcedOutageForCancelledRevival.getFr_reason_id(),
						fetchForcedOutageForCancelledRevival.getRequester_name(),
						fetchForcedOutageForCancelledRevival.getRequester_id(),
						fetchForcedOutageForCancelledRevival.getRequester_remarks(),
						fetchForcedOutageForCancelledRevival.getCb_outage_updated_oracle_time(),
						fetchForcedOutageForCancelledRevival.getOracle_record_id(),
						fetchForcedOutageForCancelledRevival.getStakeholder_vr_reason(),
						fetchForcedOutageForCancelledRevival.getOther_ldc_codes_outage(),
						fetchForcedOutageForCancelledRevival.getForced_reason_name()
				);
				
				rowsAffected++;
			}
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Handle failed revival for all three outages
	public int failedRevivalHandlerForAllOutages(Integer forcedReqId, String username, String outageType)
	{
		System.out.println("Service entry ... failedRevivalHandlerForAllOutages");
		
		int rowsAffected=0;
		
		switch(outageType.toUpperCase())
		{
			case "PLANNED":
				System.out.println("PLANNED");
				rowsAffected=approvedOutageService.reIssueRevivalCode(forcedReqId);
			break;
			
			case "APPROVED":
				System.out.println("APPROVED");
				rowsAffected=approvedOutageService.reIssueRevivalCode(forcedReqId);
			break;
			
			case "EMERGENCY":
				System.out.println("EMERGENCY");
				rowsAffected=emergencyOutageService.failedRevival(forcedReqId, username);
			break;
			
			case "FORCED":
				System.out.println("FORCED");
				rowsAffected=failedRevivalForced(forcedReqId, username);
			break;
			
			default:
				System.out.println("Invalid input.");
			break;
		}
		
		System.out.println("Service exit ... failedRevivalHandlerForAllOutages");
		
		return rowsAffected;
	}
	
	//Approve forced revival cancellation
	public int failedRevivalForced(Integer forcedReqId, String username)
	{
		System.out.println("Service entry ... failedRevivalForced");
		
		int rowsAffected=0, user_id=0;
		FetchForcedOutageForCancelledRevivalDTO fetchForcedOutageForCancelledRevival=null;
		
		try
		{
			System.out.println("Now cancelling forced revival code ...");
			System.out.println("forcedReqId: "+forcedReqId);
			forcedOutageRepo.failedRevivalForcedRepo(forcedReqId);
			rowsAffected++;
			System.out.println("Forced revival failure status updated successfully ...");
			
			System.out.println("Now fetching old forced outage record: "+forcedReqId);
			fetchForcedOutageForCancelledRevival=forcedOutageRepo.fetchOutageDetailsForNewRevivalRepo(forcedReqId);
			
			System.out.println("Now adding new forced outage record against the older one ...");
			if
			(
					fetchForcedOutageForCancelledRevival.getRequester_id()==null||
					fetchForcedOutageForCancelledRevival.getIssueby_id()==null||
					fetchForcedOutageForCancelledRevival.getFr_reason_id()==null
			)
			{
				System.out.println("getRequester_id=null, getFr_reason_id=null and getIssueby_id=null");
				
				user_id=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(username);
				
				//forcedOutageRepo.updateSTAndOPNameAndIdRepo(forcedReqId, user_id, username, user_id, username, 0, null);
				
				forcedOutageRepo.createNewForcedOutageRecordForRevivalRepo
				(
						fetchForcedOutageForCancelledRevival.getEntity_id(),
						fetchForcedOutageForCancelledRevival.getElement_id(),
						fetchForcedOutageForCancelledRevival.getElement_name(),
						fetchForcedOutageForCancelledRevival.getElement_type(),
						fetchForcedOutageForCancelledRevival.getIssueby_name(),
						fetchForcedOutageForCancelledRevival.getIssueby_id(),
						fetchForcedOutageForCancelledRevival.getCb_outage_code_issue_time(),
						fetchForcedOutageForCancelledRevival.getCb_outage_code_execution_time(),
						9,//cb_request_status_id
						fetchForcedOutageForCancelledRevival.getCb_outage_code_requested_time(),
						fetchForcedOutageForCancelledRevival.getCb_outage_code(),
						0,//fr_reason_id
						username,//login operator name when requester is null 
						user_id,//login operator id when requester is null
						fetchForcedOutageForCancelledRevival.getRequester_remarks(),
						fetchForcedOutageForCancelledRevival.getCb_outage_updated_oracle_time(),
						fetchForcedOutageForCancelledRevival.getOracle_record_id(),
						fetchForcedOutageForCancelledRevival.getStakeholder_vr_reason(),
						fetchForcedOutageForCancelledRevival.getOther_ldc_codes_outage(),
						fetchForcedOutageForCancelledRevival.getForced_reason_name()
				);
				
				rowsAffected++;
				
				System.out.println("New forced outage inserted successfully ...");
			}
			else
			{
				System.out.println("getRequester_id=null, getFr_reason_id=null and getIssueby_id=null");
				
				forcedOutageRepo.createNewForcedOutageRecordForRevivalRepo
				(
						fetchForcedOutageForCancelledRevival.getEntity_id(),
						fetchForcedOutageForCancelledRevival.getElement_id(),
						fetchForcedOutageForCancelledRevival.getElement_name(),
						fetchForcedOutageForCancelledRevival.getElement_type(),
						fetchForcedOutageForCancelledRevival.getIssueby_name(),
						fetchForcedOutageForCancelledRevival.getIssueby_id(),
						fetchForcedOutageForCancelledRevival.getCb_outage_code_issue_time(),
						fetchForcedOutageForCancelledRevival.getCb_outage_code_execution_time(),
						9,
						fetchForcedOutageForCancelledRevival.getCb_outage_code_requested_time(),
						fetchForcedOutageForCancelledRevival.getCb_outage_code(),
						fetchForcedOutageForCancelledRevival.getFr_reason_id(),
						fetchForcedOutageForCancelledRevival.getRequester_name(),
						fetchForcedOutageForCancelledRevival.getRequester_id(),
						fetchForcedOutageForCancelledRevival.getRequester_remarks(),
						fetchForcedOutageForCancelledRevival.getCb_outage_updated_oracle_time(),
						fetchForcedOutageForCancelledRevival.getOracle_record_id(),
						fetchForcedOutageForCancelledRevival.getStakeholder_vr_reason(),
						fetchForcedOutageForCancelledRevival.getOther_ldc_codes_outage(),
						fetchForcedOutageForCancelledRevival.getForced_reason_name()
				);
				
				rowsAffected++;
				
				System.out.println("New forced outage inserted successfully ...");
			}
		}
		catch(Exception e)
		{
			System.out.println("Exception in Forced Outage Service ... ");
			e.printStackTrace();
		}
		
		System.out.println("Service exit ... failedRevivalForced");
		
		return rowsAffected;
	}
	
	//Update multiple forced outage execution timings at once
	public int multipleForcedOutageExecution(MultipleForcedOutageExecutionDto multipleExecutionDto, String username)
	{
		List<UpdateForcedOutageCodeExecutionTimeDto> lr=multipleExecutionDto.getLr();
		int rowsAffected=0;
		
		try
		{
			for(UpdateForcedOutageCodeExecutionTimeDto executionTime:lr)
			{
				String inputExecutionTimeString=executionTime.getCbOutageCodeExecutionTime();
				DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
				LocalDateTime inputExecutionTime=LocalDateTime.parse(inputExecutionTimeString, formatter);
				Integer forcedRequestId=executionTime.getForcedRequestId();
				PushForcedOutageDateTimeToRealTimeOutageTableDTO push=new
						PushForcedOutageDateTimeToRealTimeOutageTableDTO();
				String strIssueTime=forcedOutageRepo.getOutageCodeIssueTimeRepo(forcedRequestId);
				LocalDateTime issueTime=LocalDateTime.parse(strIssueTime.substring(0, 16), formatter);
				
				try
				{
					
					if
					(
							inputExecutionTime.isBefore(LocalDateTime.now()) &&
							inputExecutionTime.isAfter(issueTime)
					)
					{
						forcedOutageRepo.multipleForcedOutageExecutionRepo(inputExecutionTime,
								forcedRequestId);
						rowsAffected++;
								
						push.setForcedRequestId(forcedRequestId);
						forcedOracleService.pushForcedOutageDateTimeToRealTimeOutageTable(push, username);
						rowsAffected++;
					}
					else
						System.out.println("Future timing values not allowed in forced request id: "+forcedRequestId);
				}
				catch (Exception e)
				{
					System.out.println("Exception occured while updating execution time for forcedRequestId "
					+forcedRequestId+" and outage execution time "+inputExecutionTime);
					e.printStackTrace();
				}
				finally
				{
					if(lr.iterator().hasNext())
						continue;
				}
			}		
		}
		catch (Exception e)
		{
			System.out.println("Exception occured at multipleForcedOutageExecution ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Update multiple forced revival execution timings at once
	public int multipleForcedExecutionRevival(MultipleForcedExecutionRevivalDto multipleExecutionRevivalDto,
	String username)
	{
		List<UpdateForcedRevivalExecutionTimeDTO> lr=multipleExecutionRevivalDto.getLr();
		int rowsAffected=0;
		
		try
		{
			for(UpdateForcedRevivalExecutionTimeDTO executionTimeRevival:lr)
			{
				String inputRevivalExecutionTimeString=executionTimeRevival.getCbRevivalCodeExecutionTime();
				DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
				LocalDateTime inputRevivalExecutionTime=LocalDateTime.parse(inputRevivalExecutionTimeString, formatter);
				Integer forcedRequestId=executionTimeRevival.getForcedReqId();
				String strIssueTime=forcedOutageRepo.getRevivalCodeIssueTimeRepo(forcedRequestId);
				LocalDateTime issueTime=LocalDateTime.parse(strIssueTime.substring(0, 16), formatter);
				
				try
				{
					if
					(
							inputRevivalExecutionTime.isBefore(LocalDateTime.now()) &&
							inputRevivalExecutionTime.isAfter(issueTime)
					)
					{
						rowsAffected=forcedOutageRepo.multipleForcedExecutionRevivalRepo(inputRevivalExecutionTime,
								forcedRequestId);
						
						forcedOracleService.pushForcedRevivalDateAndTimeToReportingDB(forcedRequestId);
					}
					else
						System.out.println("Future timing values not allowed in forced request id: "+forcedRequestId);
				}
				catch (Exception e)
				{
					System.out.println("Exception occured while updating revival execution time for forcedRequestId "
					+forcedRequestId+" and revival execution time "+inputRevivalExecutionTime);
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
			System.out.println("Exception occured multipleForcedExecutionRevival ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Get all forced outage remarks for editing by operator
	public GetAllForcedRemarksDTO getForcedRemarksForEditing(Integer forced_request_id)
	{
		GetAllForcedRemarksDTO dto=null;
		
		try
		{
			dto=forcedOutageRepo.getAllForcedRemarksRepo(forced_request_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in getForcedRemarksForEditing ...");
			e.printStackTrace();
		}
		
		return dto;
	}
	
	//update remarks after push to oracle
	public int updateRemarksAfterPTO(UpdateForcedOutageRemarksDTO dto)
	{
		System.out.println("Service entry ... updateRemarksAfterPTO");
		
		int rowsAffetcedPG=0, rowsAffetcedORA=0;
		StringBuilder oracleReasonBuilder = new StringBuilder();
		String oracleReason=null;
		
		System.out.println("Now appending all the remarks together ...");
		
		if (dto.getRequester_remarks() != null)
		    oracleReasonBuilder.append(dto.getRequester_remarks());

		if (dto.getStakeholder_vr_reason() != null)
		    oracleReasonBuilder.append(dto.getRequester_remarks());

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
				System.out.println("getStakeholder_vr_reasons: "+dto.getStakeholder_vr_reason());
				
				rowsAffetcedPG=forcedOutageRepo.updateForcedRemarksRepo
						(
								dto.getRequester_remarks(),
								dto.getStakeholder_vr_reason(),
								dto.getForced_request_id()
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
	
	//Fetch element type for mis custom report for transmission  elements(RM)
		public List<FetchElementTypeForcedOutageDTO> getElementTypeMisTransmissionElement()
		{
			List<FetchElementTypeForcedOutageDTO> res=new ArrayList<>();
			
			FetchElementTypeForcedOutageDTO ac_line=new FetchElementTypeForcedOutageDTO()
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
			res.add(ac_line);
			
			FetchElementTypeForcedOutageDTO bay=new FetchElementTypeForcedOutageDTO()
			{
				@Override
				public int getId()
				{
					return 24;
				}
				
				@Override
				public String getElement_name()
				{
					return "bay".toUpperCase();
				}
			};
			res.add(bay);
			
			FetchElementTypeForcedOutageDTO bus=new FetchElementTypeForcedOutageDTO()
			{
				@Override
				public int getId()
				{
					return 16;
				}
				
				@Override
				public String getElement_name()
				{
					return "bus".toUpperCase();
				}
			};
			res.add(bus);
			
			FetchElementTypeForcedOutageDTO br=new FetchElementTypeForcedOutageDTO()
			{
				@Override
				public int getId()
				{
					return 4;
				}
				
				@Override
				public String getElement_name()
				{
					return "bus_reactor".toUpperCase();
				}
			};
			res.add(br);
			
			FetchElementTypeForcedOutageDTO fsc=new FetchElementTypeForcedOutageDTO()
			{
				@Override
				public int getId()
				{
					return 10;
				}
				
				@Override
				public String getElement_name()
				{
					return "fsc".toUpperCase();
				}
			};
			res.add(fsc);
			
//			FetchElementTypeForcedOutageDTO gu=new FetchElementTypeForcedOutageDTO()
//			{
//				@Override
//				public int getId()
//				{
//					return 8;
//				}
//				
//				@Override
//				public String getElement_name()
//				{
//					return "generating_unit".toUpperCase();
//				}
//			};
//			res.add(gu);
			
			FetchElementTypeForcedOutageDTO hp=new FetchElementTypeForcedOutageDTO()
			{
				@Override
				public int getId()
				{
					return 13;
				}
				
				@Override
				public String getElement_name()
				{
					return "hvdc_pole".toUpperCase();
				}
			};
			res.add(hp);
			
			FetchElementTypeForcedOutageDTO hlc=new FetchElementTypeForcedOutageDTO()
			{
				@Override
				public int getId()
				{
					return 15;
				}
				
				@Override
				public String getElement_name()
				{
					return "hvdc_line_circuit".toUpperCase();
				}
			};
			res.add(hlc);
			
			FetchElementTypeForcedOutageDTO lr=new FetchElementTypeForcedOutageDTO()
			{
				@Override
				public int getId()
				{
					return 5;
				}
				
				@Override
				public String getElement_name()
				{
					return "line_reactor".toUpperCase();
				}
			};
			res.add(lr);
			
			FetchElementTypeForcedOutageDTO tcsc=new FetchElementTypeForcedOutageDTO()
			{
				@Override
				public int getId()
				{
					return 12;
				}
				
				@Override
				public String getElement_name()
				{
					return "tcsc".toUpperCase();
				}
			};
			res.add(tcsc);
			
			FetchElementTypeForcedOutageDTO tx=new FetchElementTypeForcedOutageDTO()
			{
				@Override
				public int getId()
				{
					return 9;
				}
				
				@Override
				public String getElement_name()
				{
					return "transformer".toUpperCase();
				}
			};
			res.add(tx);
			
			return res;
		}
	//Fetch cancelled codes for all outages
	/*public List<IssuedOutageCodesResponseDto> getListOfCancelledCodes()
	{
		List<IssuedOutageCodesResponseDto> res=null;
		
		try
		{
			res=forcedOutageRepo.getListOfCancelledCodesRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in getListOfCancelledCodes ...");
			e.printStackTrace();
		}
		
		return res;
	}*/
}
