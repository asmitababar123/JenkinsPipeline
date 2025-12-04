package com.cdac.cb.service.postgres;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdac.cb.dto.oracle.OracleVerificationForIssueCodeDto;
import com.cdac.cb.dto.postgres.CheckTheOpportunitiesTakenOnParticularPlannedRequestDto;
import com.cdac.cb.dto.postgres.DenyOpportunityOutageCodeRequestDto;
import com.cdac.cb.dto.postgres.DenyOpportunityReturnCodeRequestDto;
import com.cdac.cb.dto.postgres.DropdownToShowAllTheUsersOpportunityDto;
import com.cdac.cb.dto.postgres.DropdownToShowAllTheUsersOpportunityRevivalDto;
import com.cdac.cb.dto.postgres.EyeButtonForDetailsForOpportunityRequestIdOppDto;
import com.cdac.cb.dto.postgres.FetchCancelledOpportunityDTO;
import com.cdac.cb.dto.postgres.InputInsertNewRequestingStakeholderDetailsOpportunityDto;
import com.cdac.cb.dto.postgres.InsertNewRequestingStakeholderDetailsOpportunityRevivalDto;
import com.cdac.cb.dto.postgres.ShowReceivedRequestsDto;
import com.cdac.cb.dto.postgres.ShowingTheCancelledDeniedRequestsOpportunityDto;
import com.cdac.cb.dto.postgres.ShowingTheConsentRequestedRequestsOpportunityDto;
import com.cdac.cb.dto.postgres.ShowingThePushedDataToOracleRequestsOpportunityDto;
import com.cdac.cb.dto.postgres.UpdateOpportunityOutageExecutionTimingDto;
import com.cdac.cb.dto.postgres.UpdateOpportunityReturnExecutionTimingDto;
import com.cdac.cb.dto.postgres.ViewAllGridCodeExecutionTimeDto;
import com.cdac.cb.dto.postgres.ViewAllRequestsOpportunityOutputDto;
import com.cdac.cb.dto.postgres.ViewButtonForMoreDetailsAboutRequestDto;
import com.cdac.cb.repository.oracle.OracleRepo;
import com.cdac.cb.repository.postgres.ApprovedOutageRepo;
import com.cdac.cb.repository.postgres.EmergencyOutageRepo;
import com.cdac.cb.repository.postgres.OpportunityOutageRepo;



@Service
public class OpportunityOutageService {

	
	
	@Autowired
	OpportunityOutageRepo opportunityOutageRepo;
	@Autowired
	ApprovedOutageService approvedOutageService;
	
	
	
	
	// 1.1 - show received requests
	// /showReceivedRequests
	public List<ShowReceivedRequestsDto> showReceivedRequests() {
		// TODO Auto-generated method stub
		
		System.out.println("Entered Service layer..   /showReceivedRequests");
		List<ShowReceivedRequestsDto> l = new LinkedList<>();
		
		try {
			l = opportunityOutageRepo.showReceivedRequestsRepo();
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /showReceivedRequests ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /showReceivedRequests");
		return l;
		
	}




	// 1.2 - Showing the consent requested requests
	// /showingTheConsentRequestedRequestsOpportunity
	public List<ShowingTheConsentRequestedRequestsOpportunityDto> showingTheConsentRequestedRequestsOpportunity() {
		// TODO Auto-generated method stub
		
		System.out.println("Entered Service layer..   /showingTheConsentRequestedRequestsOpportunity");
		List<ShowingTheConsentRequestedRequestsOpportunityDto> l = new LinkedList<>();
		
		try {
			l = opportunityOutageRepo.showingTheConsentRequestedRequestsOpportunityRepo();
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /showingTheConsentRequestedRequestsOpportunity ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /showingTheConsentRequestedRequestsOpportunity");
		return l;
	}




	
	//AVK
	//Cancel opportunity code
	public int cancelOpportunityCode(Integer opportunity_request_id)
	{
		System.out.println("Service entry ...");
		
		int rowsAffected=0;
		
		try
		{
			System.out.println("Cancelling opportunity code for request id: "+opportunity_request_id);
			rowsAffected=opportunityOutageRepo.cancelOpportunityCodeRepo(opportunity_request_id);
			System.out.println("Code cancelled succesfully ...");
		}
		catch(Exception e)
		{
			System.out.println("Exception in cancelOpportunityCode ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//AVK
	//Cancel opportunity return code
	public int cancelOpportunityReturnCode(Integer opportunity_request_id)
	{
		System.out.println("Service entry cancelOpportunityReturnCode ...");
		
		int rowsAffected=0;
		FetchCancelledOpportunityDTO dto=null;
		
		try
		{
			System.out.println("Cancelling opportunity return code for request id: "+opportunity_request_id);
			rowsAffected=opportunityOutageRepo.cancelOpportunityReturnCodeRepo(opportunity_request_id);
			System.out.println("Code cancelled successfully ...");
			
			if(rowsAffected>0)
			{
				System.out.println("Now adding new record against the cancelled record for return code re-request ...");
				dto=opportunityOutageRepo.fetchCancelledRecordRepo(opportunity_request_id);
				System.out.println("Cancelled opportunity request id: "+dto.getOpportunity_request_id());
				
				System.out.println("Now adding new row ...");
				rowsAffected=opportunityOutageRepo.addNewOpportunityRecordForRCReRequestRepo
						(
								dto.getElement_id(),
								dto.getElement_name(),
								dto.getElement_type(),
								dto.getRequester_id(),
								dto.getRequester_name(),
								dto.getOpportunity_start_time(),
								dto.getOpportunity_end_time(),
								dto.getRequester_remarks(),
								dto.getOpportunity_code_requested_time(),
								dto.getOpportunity_code_issue_time(),
								dto.getOpportunity_code_execution_time(),
								9,//hardcoded cb_request_status_id "Pushed to oracle"
								dto.getCb_opportunity_code(),
								dto.getAvailing_opportunity_request_id(),
								dto.getOpportunity_flag(),
								dto.getOperator_opp_execution_updated_time(),
								dto.getOpportunity_push_oracle_time(),
								dto.getOutage_code_issued_user(),
								dto.getOther_ldc_codes_outage(),
								dto.getOpportunity_code_issue_operator_remarks()
						);
				System.out.println("New row added successfully ...");
			}
			else
				System.out.println("Code cancellation failed, hence new record not added ...");
		}
		catch(Exception e)
		{
			System.out.println("Exception in cancelOpportunityReturnCode ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	// 1.3 - Showing the Cancelled/denied requests
	// /showingTheCancelledDeniedRequestsOpportunity
	public List<ShowingTheCancelledDeniedRequestsOpportunityDto> showingTheCancelledDeniedRequestsOpportunity() {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /showingTheCancelledDeniedRequestsOpportunity");
		List<ShowingTheCancelledDeniedRequestsOpportunityDto> l = new LinkedList<>();
		
		try {
			l = opportunityOutageRepo.showingTheCancelledDeniedRequestsOpportunityRepo();
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /showingTheCancelledDeniedRequestsOpportunity ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /showingTheCancelledDeniedRequestsOpportunity");
		return l;
	}




	
	
	
	
	
	
	// 1.4 - Showing the Pushed data to oracle requests
	// /showingThePushedDataToOracleRequestsOpportunity
	public List<ShowingThePushedDataToOracleRequestsOpportunityDto> showingThePushedDataToOracleRequestsOpportunity() {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /showingThePushedDataToOracleRequestsOpportunity");
		List<ShowingThePushedDataToOracleRequestsOpportunityDto> l = new LinkedList<>();
		
		try {
			l = opportunityOutageRepo.showingThePushedDataToOracleRequestsOpportunityRepo();
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /showingThePushedDataToOracleRequestsOpportunity ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /showingThePushedDataToOracleRequestsOpportunity");
		return l;
	}




	
	
	
	
	
	// 2.1 - Request outage consent from stakeholders   [ --Previosly consent requested stakeholder ]
	// /previouslyConsentRequestedStakeholderOpportunity
	public List<String> previouslyConsentRequestedStakeholderOpportunity(Integer requestId) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /previouslyConsentRequestedStakeholderOpportunity");
		List<String> l = new LinkedList<>();
		
		try {
			l = opportunityOutageRepo.previouslyConsentRequestedStakeholderOpportunityRepo(requestId);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /previouslyConsentRequestedStakeholderOpportunity ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /previouslyConsentRequestedStakeholderOpportunity");
		return l;
	}
	
	
	
	
	
	// 2.2 - Request revival consent from stakeholders   [ --Previosly consent requested stakeholder ]
	// /previouslyConsentRequestedStakeholderOpportunityRevival
	public List<String> previouslyConsentRequestedStakeholderOpportunityRevival(Integer requestId) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /previouslyConsentRequestedStakeholderOpportunityRevival");
		List<String> l = new LinkedList<>();
		
		try {
			l = opportunityOutageRepo.previouslyConsentRequestedStakeholderOpportunityRevivalRepo(requestId);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /previouslyConsentRequestedStakeholderOpportunityRevival ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /previouslyConsentRequestedStakeholderOpportunityRevival");
		return l;
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	




	
	// 2.1 - Request outage consent from stakeholders   [ --Dropdown - To show the all users ]
	// /dropdownToShowAllTheUsersOpportunity
	public List<DropdownToShowAllTheUsersOpportunityDto> dropdownToShowAllTheUsersOpportunity(Integer requestId) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /dropdownToShowAllTheUsersOpportunity");
		List<DropdownToShowAllTheUsersOpportunityDto> l = new LinkedList<>();
		
		try {
			l = opportunityOutageRepo.dropdownToShowAllTheUsersOpportunityRepo(requestId);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /dropdownToShowAllTheUsersOpportunity ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /dropdownToShowAllTheUsersOpportunity");
		return l;
	}
	
	
	
	
	
	
	
	
	// 2.2 - Request revival consent from stakeholders   [ --Dropdown - To show the all users ]
	// /dropdownToShowAllTheUsersOpportunityRevival
	public List<DropdownToShowAllTheUsersOpportunityRevivalDto> dropdownToShowAllTheUsersOpportunityRevival(
			Integer requestId) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /dropdownToShowAllTheUsersOpportunityRevival");
		List<DropdownToShowAllTheUsersOpportunityRevivalDto> l = new LinkedList<>();
		
		try {
			l = opportunityOutageRepo.dropdownToShowAllTheUsersOpportunityRevivalRepo(requestId);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /dropdownToShowAllTheUsersOpportunityRevival ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /dropdownToShowAllTheUsersOpportunityRevival");
		return l;
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	



	
	
	// 2.1 - Request outage consent from stakeholders   [ --insert new requesting stakeholder details ]
	//													[ --update request status in opportunity table ]
	//													[ --insert comment from operator side  ]
	// /insertNewRequestingStakeholderDetailsOpportunity
	public boolean insertNewRequestingStakeholderDetailsOpportunity(
			InputInsertNewRequestingStakeholderDetailsOpportunityDto inputInsertNewRequestingStakeholderDetailsOpportunityDto,
			String username) {
		System.out.println("Entered Service layer..   /insertNewRequestingStakeholderDetailsOpportunity");
		boolean l = false, insertConsentMappingStatus = false, updateopportunityOutageTableStatus = false, submittedConsentDetailsStatus = false;
		
		int requestId = inputInsertNewRequestingStakeholderDetailsOpportunityDto.getRequestId();
		int requestedUserId = inputInsertNewRequestingStakeholderDetailsOpportunityDto.getRequestedUserId();
		String comment = inputInsertNewRequestingStakeholderDetailsOpportunityDto.getComment();
		
		// Extracting userId********************
		
		int userId = opportunityOutageRepo.extractingUserId(username);
		System.out.println("user_id fetched  = "+userId);
		
		//**************************************
		
		
		// [ --insert new requesting stakeholder details ]
		try {
			System.out.println("Initiating insertion in Consent Mapping...");
			opportunityOutageRepo.insertionInConsentMappingRepo(requestId, userId, requestedUserId);
			System.out.println("Successful insertion in Consent Mapping...");
			insertConsentMappingStatus = true;
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /insertNewRequestingStakeholderDetailsOpportunity ");
			System.out.println("Exception occured while insertion in Consent Mapping... ");
			
			e.printStackTrace();
			
		}
		
		
		
		
		// [ --update request status in opportunity table ]
		try {
			System.out.println("Initiating updation in opportunity table...");
			int rowsAffected = opportunityOutageRepo.updationInOpportunityTableRepo(requestId);
			System.out.println("Successful updation in opportunity table...   rowsAffected = "+rowsAffected);
			updateopportunityOutageTableStatus = true;
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /insertNewRequestingStakeholderDetailsOpportunity ");
			System.out.println("Exception occured while updating opportunity table... ");
			
			e.printStackTrace();
			
		}
		
		
		
		
		
		// [ --insert comment from operator side ]
		try {
			System.out.println("Initiating insertion in submitted_consent_details table...");
			opportunityOutageRepo.insertionInSubmittedConsentDetailsTableRepo(requestId, userId, comment);
			System.out.println("Successful insertion in submitted_consent_details table...");
			submittedConsentDetailsStatus = true;
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /insertNewRequestingStakeholderDetailsOpportunity ");
			System.out.println("Exception occured while insertion in submitted_consent_details table... ");
			
			e.printStackTrace();
			
		}

		
		
		System.out.println("Exited Service layer..   /insertNewRequestingStakeholderDetailsOpportunity");
		
		if((insertConsentMappingStatus == true) &&(updateopportunityOutageTableStatus == true) && (submittedConsentDetailsStatus == true))
			return true;
		else
			return false;
	}


	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	// 2.2 - Request revival consent from stakeholders   [ --insert new requesting stakeholder details ]
	//													[ --update request status in opportunity table ]
	//													[ --insert comment from operator side  ]
	// /insertNewRequestingStakeholderDetailsOpportunityRevival
	public boolean insertNewRequestingStakeholderDetailsOpportunityRevival(
			InsertNewRequestingStakeholderDetailsOpportunityRevivalDto insertNewRequestingStakeholderDetailsOpportunityRevivalDto,
			String username) {
		// TODO Auto-generated method stub
		
		
		System.out.println("Entered Service layer..   /insertNewRequestingStakeholderDetailsOpportunityRevival");
		boolean l = false, insertConsentMappingStatus = false, updateopportunityOutageTableStatus = false, submittedConsentDetailsStatus = false;
		
		int requestId = insertNewRequestingStakeholderDetailsOpportunityRevivalDto.getRequestId();
		int requestedUserId = insertNewRequestingStakeholderDetailsOpportunityRevivalDto.getRequestedUserId();
		String comment = insertNewRequestingStakeholderDetailsOpportunityRevivalDto.getComment();
		
		// Extracting userId********************
		
		int userId = opportunityOutageRepo.extractingUserId(username);
		System.out.println("user_id fetched  = "+userId);
		
		//**************************************
		
		// [ --insert new requesting stakeholder details ]
		try {
			System.out.println("Initiating insertion in Consent Mapping (Revival)...");
			opportunityOutageRepo.insertionInConsentMappingRevivalRepo(requestId, userId, requestedUserId);
			System.out.println("Successful insertion in Consent Mapping (Revival)...");
			insertConsentMappingStatus = true;
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /insertNewRequestingStakeholderDetailsOpportunityRevival ");
			System.out.println("Exception occured while insertion in Consent Mapping (Revival)... ");
			
			e.printStackTrace();
			
		}
		
		
		// [ --update request status in opportunity table ]
		try {
			System.out.println("Initiating updation in opportunity table (Revival)...");
			int rowsAffected = opportunityOutageRepo.updationInOpportunityTableRevivalRepo(requestId);
			System.out.println("Successful updation in opportunity table (Revival)...   rowsAffected = "+rowsAffected);
			updateopportunityOutageTableStatus = true;
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /insertNewRequestingStakeholderDetailsOpportunityRevival ");
			System.out.println("Exception occured while updating opportunity table (Revival)... ");
			
			e.printStackTrace();
			
		}
		
		
		// [ --insert comment from operator side ]
		try {
			System.out.println("Initiating insertion in submitted_consent_details table (Revival)...");
			opportunityOutageRepo.insertionInSubmittedConsentDetailsTableRevivalRepo(requestId, userId, comment);
			System.out.println("Successful insertion in submitted_consent_details table (Revival)...");
			submittedConsentDetailsStatus = true;
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /insertNewRequestingStakeholderDetailsOpportunityRevival ");
			System.out.println("Exception occured while insertion in submitted_consent_details table (Revival)... ");
			
			e.printStackTrace();
			
		}
		
		
		System.out.println("Exited Service layer..   /insertNewRequestingStakeholderDetailsOpportunityRevival");
		
		if((insertConsentMappingStatus == true) &&(updateopportunityOutageTableStatus == true) && (submittedConsentDetailsStatus == true))
			return true;
		else
			return false;
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	

	@Autowired
	ApprovedOutageRepo approvedOutageRepo;
	@Autowired
	OracleRepo oracleRepo;
	@Autowired
	GeneralMailService generalMailService;
	
	// 2.3 - Create opportunity outage code
	// /createOpportunityOutageCode
	public int createOpportunityOutageCode(Integer opportunityRequestId, String username, String opportunity_code_issue_operator_remarks) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /createOpportunityOutageCode");
		int rowsAffected = 0;
		String elementName = null;
		
		
		
		
		
		//------------------ oracle validation & issuing the code ---------------------- start ------------------------
		
		try {
			
			// extracting elementName to feed further
			try {
				System.out.println("Extracting elementName for opportunityRequestId = "+opportunityRequestId);
				elementName = approvedOutageRepo.getElementNameFromOppPKRepo(opportunityRequestId);
				System.out.println("element name extracted = "+elementName);
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured while extracting element name  at service layer : /createOpportunityOutageCode");
				e.printStackTrace();
			}

			
			// oracle validation
			OracleVerificationForIssueCodeDto oracleVerificationForIssueCodeDto = oracleRepo.verificationFromRealTimeOutage(elementName);
			if(oracleVerificationForIssueCodeDto != null) {//AVK
				
				System.out.println(" oracleVerificationForIssueCodeDto is null : values = "+oracleVerificationForIssueCodeDto);
				System.out.println("CREATING opportunity outage code since Oracle verification returned null ");
				// issuing the code start
				
				String cbOpportunityCode = "DEFAULT_VALUE";
				try {
					
					
					cbOpportunityCode = approvedOutageService.generateGridCode();
					System.out.println("opportunity code generated  = "+cbOpportunityCode);
					rowsAffected = opportunityOutageRepo.createOpportunityOutageCodeRepo(cbOpportunityCode, opportunityRequestId,username, opportunity_code_issue_operator_remarks);
					System.out.println("Successfully created opportunity outage code rowsAffected = "+rowsAffected);
					
				} catch (Exception e) {
					// TODO: handle exception
					System.out.println("Exception occured at Service Layer while Creating Opportunity Code _______: /createOpportunityOutageCode ");
					e.printStackTrace();
					
				}

				
				// issuing the code ends
				
				
				// email notification ........ start
				
				// sending mail when outage code created successfully ========  start
				try {
					// extract mail id start
					ArrayList<String> sentToList = new ArrayList<>();
					List<String> returnValue = new ArrayList<>();
					String strOppCodeIssueTime=opportunityOutageRepo.getOpportunityCodeIssueTime(opportunityRequestId);
					strOppCodeIssueTime=strOppCodeIssueTime.substring(11, 16);
					
					try {
						
						//Actual extraction of email-id using OpportunityRequestId
						sentToList = opportunityOutageRepo.extractEmailIdFromOpportunityRequestId(opportunityRequestId);
					
					// extract mail id end
						
						//String mailSubject = "WRLDC : Opportunity Outage Code Issued";
						String mailSubject = "Opportunity Code for "+elementName+" issued at "+strOppCodeIssueTime+" hours";
						String mailBody = "This is to inform you that Opportunity outage code has been issued. Issued Code = "+cbOpportunityCode;
						returnValue = generalMailService.emailService(mailSubject, mailBody, sentToList);
						
						// we can print returnValue to check who got the mail(same list as sentToList)
						System.out.println("printing email ids who received email notification \n"+returnValue);
						
					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("Exception occured while extracting email id from opportunityRequestId = "+opportunityRequestId);
						e.printStackTrace();
					}
					
					
					

					
				} catch (Exception e) {
					// TODO: handle exception
					System.out.println("Exception Sending Opportunity Outage mail (Opportunity Outage Code Issued) "+cbOpportunityCode);
					e.printStackTrace();
					
				}
				// sending mail when outage code created successfully ========  end
				
				
				// email notification ........ end
				
				
				
				
				
				
				
				
				
				
			}	
			else {
				System.out.println(" oracleVerificationForIssueCodeDto returned NOT null : values = "+oracleVerificationForIssueCodeDto);
				System.out.println("Element might not be OUT ...");//AVK
				rowsAffected = 0;
			}
			
			
			
			
			
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer while Oracle validation _______: /createOpportunityOutageCode ");
			e.printStackTrace();
		}
		System.out.println("No of rows affected : "+rowsAffected);
		
		
		
		
		
		//------------------ oracle validation & issuing the code ---------------------- end ------------------------
		
		
		
		
		
		

		System.out.println("Exited Service layer..   /createOpportunityOutageCode");
		return rowsAffected;
	}




	
	
	
	
	
	// 2.4 - Create Opportunity return code
	// /createOpportunityReturnCode
	public int createOpportunityReturnCode(Integer opportunityRequestId, String username) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /createOpportunityReturnCode");
		int rowsAffected = 0;
		String elementName = null;
		
		// ==================== Oracle Validation & issuing the code ============================== start ==============
		
		try {
			
			
			// extracting elementName to feed further
			try {
				System.out.println("Extracting elementName for opportunityRequestId = "+opportunityRequestId);
				//elementName = approvedOutageRepo.getElementNameRepo(opportunityRequestId);
				elementName = opportunityOutageRepo.getElementNameForMail(opportunityRequestId);//AVK
				System.out.println("element name extracted = "+elementName);
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured while extracting element name  at service layer : /createOpportunityReturnCode");
			}
			
//			OracleVerificationForIssueCodeDto oracleVerificationForIssueCodeDto = oracleRepo.verificationFromRealTimeOutage(elementName);
			
//			if(oracleVerificationForIssueCodeDto != null) {
				if(true) {
				
//				System.out.println(" oracleVerificationForIssueCodeDto is NOT null : value = "+oracleVerificationForIssueCodeDto);
				
				// issuing code ---------------- start -------------------
				
				try {
					
					String cbOpportunityReturnCode = "DEFAULT_VALUE";
					cbOpportunityReturnCode = approvedOutageService.generateGridCode();
					System.out.println("opportunity return code generated  = "+cbOpportunityReturnCode);
					rowsAffected = opportunityOutageRepo.createOpportunityReturnCodeRepo(cbOpportunityReturnCode, opportunityRequestId,username);
					System.out.println("Successfully created opportunity Return code rowsAffected = "+rowsAffected);
					
					
					// issuing the code ends
					
					
					
					
					// email notification ........ start
					
					// sending mail when Revival code created successfully ========  start
					try {
						// extract mail id start
						ArrayList<String> sentToList = new ArrayList<>();
						List<String> returnValue = new ArrayList<>();
						String strReturnCodeIssueTime=opportunityOutageRepo.getOpportunityReturnCodeIssueTime(opportunityRequestId);
						strReturnCodeIssueTime=strReturnCodeIssueTime.substring(11, 16);
						
						try {
							
							//Actual extraction of email-id using OpportunityRequestId
							sentToList = opportunityOutageRepo.extractEmailIdFromOpportunityRequestId(opportunityRequestId);
						
						// extract mail id end
							
							//String mailSubject = "WRLDC : Opportunity Return Code Issued";
							String mailSubject = "Opportunity Return Code for "+elementName+" issued at "+strReturnCodeIssueTime+" hours";
							String mailBody = "This is to inform you that Opportunity return code has been issued. Issued Code = "+cbOpportunityReturnCode;
							returnValue = generalMailService.emailService(mailSubject, mailBody, sentToList);
							
							// we can print returnValue to check who got the mail(same list as sentToList)
							System.out.println("printing email ids who received email notification \n"+returnValue);
							
						} catch (Exception e) {
							// TODO: handle exception
							System.out.println("Exception occured while extracting email id from opportunityRequestId = "+opportunityRequestId);
							e.printStackTrace();
						}
						
						
						

						
					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("Exception Sending Opportunity Return mail (Opportunity Return Code Issued) "+cbOpportunityReturnCode);
						e.printStackTrace();
						
					}
					// sending mail when Revival code created successfully ========  end
					
					
					// email notification ........ end
					
					
					
					
				} catch (Exception e) {
					// TODO: handle exception
					System.out.println("Exception occured at Service Layer _______: /createOpportunityReturnCode ");
					e.printStackTrace();
					
				}
				
				// issuing code ---------------- end -------------------
	
				
				
				
			}	
			else {
//				System.out.println(" oracleVerificationForIssueCodeDto returned NULL : value = "+oracleVerificationForIssueCodeDto);
				System.out.println("element might NOT be OUT .......");
				rowsAffected = 0;
			}
				
			
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer while oracle validation _______: /createOpportunityReturnCode ");
			e.printStackTrace();
			
		}
		
		
		// ==================== Oracle Validation & issuing the code ============================== end ================
		
		
		

		
		

		System.out.println("Exited Service layer..   /createOpportunityReturnCode");
		return rowsAffected;
	}




	
	
	
	
	
	// 2.5 - Deny opportunity outage code request
	// /denyOpportunityOutageCodeRequest
	public int denyOpportunityOutageCodeRequest(
			DenyOpportunityOutageCodeRequestDto denyOpportunityOutageCodeRequestDto) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /denyOpportunityOutageCodeRequest");
		int rowsAffected = 0;
		
		try {
			System.out.println("input for /denyOpportunityOutageCodeRequest ="+denyOpportunityOutageCodeRequestDto.toString());
			String opportunityRequestDeniedRemarks = "Opportunity Request Denied Remarks Not Given";
			if(denyOpportunityOutageCodeRequestDto.getOpportunityRequestDeniedRemarks()!=null) 
				opportunityRequestDeniedRemarks = denyOpportunityOutageCodeRequestDto.getOpportunityRequestDeniedRemarks();
			rowsAffected = opportunityOutageRepo.denyOpportunityOutageCodeRequestRepo(opportunityRequestDeniedRemarks, denyOpportunityOutageCodeRequestDto.getOpportunityRequestId());
			System.out.println("Successfully created opportunity outage code rowsAffected = "+rowsAffected);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /denyOpportunityOutageCodeRequest ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /denyOpportunityOutageCodeRequest");
		return rowsAffected;
	}




	
	
	
	
	// 2.6 - Deny Opportunity return code request
	// /denyOpportunityReturnCodeRequest
	public int denyOpportunityReturnCodeRequest(
			DenyOpportunityReturnCodeRequestDto denyOpportunityReturnCodeRequestDto) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /denyOpportunityReturnCodeRequest");
		int rowsAffected = 0;
		
		try {
			System.out.println("input for /denyOpportunityReturnCodeRequest ="+denyOpportunityReturnCodeRequestDto.toString());
			String opportunityReturnRequestDeniedRemarks = "Opportunity Return Request Denied Remarks Not Given";
			if(denyOpportunityReturnCodeRequestDto.getOpportunityReturnRequestDeniedRemarks()!=null) 
				opportunityReturnRequestDeniedRemarks = denyOpportunityReturnCodeRequestDto.getOpportunityReturnRequestDeniedRemarks();
			rowsAffected = opportunityOutageRepo.denyOpportunityReturnCodeRequestRepo(opportunityReturnRequestDeniedRemarks, denyOpportunityReturnCodeRequestDto.getOpportunityRequestId());
			System.out.println("Successfully created opportunity outage code rowsAffected = "+rowsAffected);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /denyOpportunityReturnCodeRequest ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /denyOpportunityReturnCodeRequest");
		return rowsAffected;
	}




	
	
	
	
	// 2.7 - Update opportunity outage execution timing
	// /updateOpportunityOutageExecutionTiming
	public int updateOpportunityOutageExecutionTiming(
			UpdateOpportunityOutageExecutionTimingDto updateOpportunityOutageExecutionTimingDto) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /updateOpportunityOutageExecutionTiming");
		int rowsAffected = 0;
		DateTimeFormatter format=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:MM");
		
		try {
			System.out.println("input for /updateOpportunityOutageExecutionTiming ="+updateOpportunityOutageExecutionTimingDto.toString());
			LocalDateTime opportunityCodeExecutionTimeSer = updateOpportunityOutageExecutionTimingDto.getOpportunityCodeExecutionTime();
			Integer opportunityRequestIdSer = updateOpportunityOutageExecutionTimingDto.getOpportunityRequestId();
			String strIssueTime=opportunityOutageRepo.getOpportunityCodeIssueTime(opportunityRequestIdSer);
			LocalDateTime issueTime=LocalDateTime.parse(strIssueTime.substring(0, 16), format);
			
			if
			(
					opportunityCodeExecutionTimeSer.isBefore(LocalDateTime.now()) &&
					opportunityCodeExecutionTimeSer.isAfter(issueTime)
			)
			{
				rowsAffected = opportunityOutageRepo.updateOpportunityOutageExecutionTimingRepo(opportunityCodeExecutionTimeSer, opportunityRequestIdSer);
				System.out.println("Successfully Updated...  rowsAffected = "+rowsAffected);
			}
			else
				System.out.println("Enter proper timing ... updateOpportunityOutageExecutionTiming");
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /updateOpportunityOutageExecutionTiming ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /updateOpportunityOutageExecutionTiming");
		return rowsAffected;
	}




	
	
	
	
	
	
	// 2.8 - Update opportunity return execution timing
	// /updateOpportunityReturnExecutionTiming
	public int updateOpportunityReturnExecutionTiming(
			UpdateOpportunityReturnExecutionTimingDto updateOpportunityReturnExecutionTimingDto) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /updateOpportunityReturnExecutionTiming");
		int rowsAffected = 0;
		DateTimeFormatter format=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:MM");
		
		try {
			System.out.println("input for /updateOpportunityReturnExecutionTiming ="+updateOpportunityReturnExecutionTimingDto.toString());
			LocalDateTime opportunityCodeExecutionTimeSer = updateOpportunityReturnExecutionTimingDto.getOpportunityReturnCodeExecutionTime();
			Integer opportunityRequestIdSer = updateOpportunityReturnExecutionTimingDto.getOpportunityRequestId();
			String strIssueTime=opportunityOutageRepo.getOpportunityCodeIssueTime(opportunityRequestIdSer);
			LocalDateTime issueTime=LocalDateTime.parse(strIssueTime.substring(0, 16), format);
			
			if
			(
					opportunityCodeExecutionTimeSer.isBefore(LocalDateTime.now()) &&
					opportunityCodeExecutionTimeSer.isAfter(issueTime)
			)
			{
				rowsAffected = opportunityOutageRepo.updateOpportunityReturnExecutionTimingRepo(opportunityCodeExecutionTimeSer, opportunityRequestIdSer);
				System.out.println("Successfully Updated...  rowsAffected = "+rowsAffected);
			}
			else
				System.out.println("Enter proper timing ... updateOpportunityReturnExecutionTiming");
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /updateOpportunityReturnExecutionTiming ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /updateOpportunityReturnExecutionTiming");
		return rowsAffected;
	}




	
	
	
	
	// 2.9 - View all Grid Code execution time
	// /viewAllGridCodeExecutionTime
	public List<ViewAllGridCodeExecutionTimeDto> viewAllGridCodeExecutionTime() {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /viewAllGridCodeExecutionTime");
		List<ViewAllGridCodeExecutionTimeDto> l = new LinkedList<>();
		
		try {
			l = opportunityOutageRepo.viewAllGridCodeExecutionTimeRepo();
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /viewAllGridCodeExecutionTime ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /viewAllGridCodeExecutionTime");
		return l;
	}




	
	
	
	
	// 12.1 - Check the opportunities taken on particular planned request
	// /checkTheOpportunitiesTakenOnParticularPlannedRequest
	public List<CheckTheOpportunitiesTakenOnParticularPlannedRequestDto> checkTheOpportunitiesTakenOnParticularPlannedRequest(
			Integer availingOpportunityRequestId) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /checkTheOpportunitiesTakenOnParticularPlannedRequest");
		List<CheckTheOpportunitiesTakenOnParticularPlannedRequestDto> l = new LinkedList<>();
		
		try {
			l = opportunityOutageRepo.checkTheOpportunitiesTakenOnParticularPlannedRequestRepo(availingOpportunityRequestId);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /checkTheOpportunitiesTakenOnParticularPlannedRequest ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /checkTheOpportunitiesTakenOnParticularPlannedRequest");
		return l;
	}




	
	
	
	// 3.1 - View all Requests   
	// /viewAllRequestsOpportunity
	public List<ViewAllRequestsOpportunityOutputDto> viewAllRequestsOpportunity() {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /viewAllRequestsOpportunity");
		List<ViewAllRequestsOpportunityOutputDto> l = new LinkedList<>();
		
		try {
			l = opportunityOutageRepo.viewAllRequestsOpportunityRepo();
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /viewAllRequestsOpportunity ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /viewAllRequestsOpportunity");
		return l;
	}




	
	
	// 4.1 - View button for more details about request  
	// /viewButtonForMoreDetailsAboutRequestOpp
	public List<ViewButtonForMoreDetailsAboutRequestDto> viewButtonForMoreDetailsAboutRequestOpp(
			Integer opportunityRequestId) {
		
		System.out.println("Entered Service layer..   /viewButtonForMoreDetailsAboutRequestOpp");
		List<ViewButtonForMoreDetailsAboutRequestDto> l = new LinkedList<>();
		
		try {
			l = opportunityOutageRepo.viewButtonForMoreDetailsAboutRequestOppRepo(opportunityRequestId);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /viewButtonForMoreDetailsAboutRequestOpp ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /viewButtonForMoreDetailsAboutRequestOpp");
		return l;
	}




	
	
	
	
	
	
	// eye button for more details for opportunity request id   
	// /eyeButtonForDetailsForOpportunityRequestIdOpp
	public EyeButtonForDetailsForOpportunityRequestIdOppDto eyeButtonForDetailsForOpportunityRequestIdOpp(
			Integer opportunityRequestId) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer..   /eyeButtonForDetailsForOpportunityRequestIdOpp");
		EyeButtonForDetailsForOpportunityRequestIdOppDto l = null;
		
		try {
			l = opportunityOutageRepo.eyeButtonForDetailsForOpportunityRequestIdOppRepo(opportunityRequestId);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: /eyeButtonForDetailsForOpportunityRequestIdOpp ");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer..   /eyeButtonForDetailsForOpportunityRequestIdOpp");
		return l;
	}



	@Autowired
	EmergencyOutageRepo emergencyOutageRepo;
//	EmergencyOutageRequestsRepo emergencyOutageRequestsRepo
	
	// /insertNewRequestingStakeholderDetailsOpportunity
	public int insertNewRequestingStakeholderDetailsOpportunityEMR(Integer opportunityRequestId, String[] consentUserNames,
			String comment, String username) {
		// TODO Auto-generated method stub
		int userId = -1;
		try {
			userId = emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(username);
			System.out.println("userID extracted  = "+userId);
			 
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("exception extracting userid ....");
			e.printStackTrace();
		}
		
		
		
		int cbRequestStatusId = -1;
		int requestedUserId = -1;
		int rowsAffected = 0;
		
		try {
			cbRequestStatusId = opportunityOutageRepo.getRequestStatusIdOPPRepo(opportunityRequestId);
			System.out.println("userID cbRequestStatusId  = "+cbRequestStatusId);
			 
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("exception extracting userid ....");
			e.printStackTrace();
		}
		

/*		
		//Check if consent is being asked for the first time
				if(cbRequestStatusId==0||cbRequestStatusId==1||cbRequestStatusId==2)
				{
					try
					{
						//Get the list of users from whom consent is to be asked
						for(String consentUser:consentUserNames)
						{
							
							requestedUserId=emergencyOutageRequestsRepo.getRequesterIdForEmergencyConsentRepo(consentUser);
							emergencyOutageRequestsRepo.insertConsentMappingRepo(emergencyRequestId, requesterUserId,
									requestedUserId);
							rowsAffected++;
						}
						
						//Add the consent comments and remarks to PostgreSQL.
						emergencyOutageRequestsRepo.insertSubmittedConsentRepo(emergencyRequestId, requesterUserId, comments);
						rowsAffected++;
						
						//Update the status of the emergency request as, consent asked
						emergencyOutageRequestsRepo.updateEmergencyRequestConsentAskedRepo(emergencyRequestId);
						rowsAffected++;
					}
					catch(Exception e)
					{
						System.out.println("Exception in inserting consent comments along with usernames ...");
						e.printStackTrace();
					}
				}
				
				//If consent is not being asked for the first time
				else
				{
					try
					{
						//Directly insert the consent comments into PostgreSQL
						emergencyOutageRequestsRepo.insertSubmittedConsentRepo(emergencyRequestId, requesterUserId, comments);
						rowsAffected++;
						
						//Update the status of the emergency request as, consent asked
						emergencyOutageRequestsRepo.updateEmergencyRequestConsentAskedRepo(emergencyRequestId);
						rowsAffected++;
					}
					catch(Exception e)
					{
						System.out.println("Exception in inserting consent comments without inserting usernames ...");
						e.printStackTrace();
					}
				}
		
		
*/
		
		//Check if consent is being asked for the first time
		if(cbRequestStatusId==0||cbRequestStatusId==1||cbRequestStatusId==2)
		{
			try
			{
				//Get the list of users from whom consent is to be asked
				for(String consentUser:consentUserNames)
				{
					
					requestedUserId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(consentUser);
					emergencyOutageRepo.insertConsentMappingRepo(opportunityRequestId, userId,
							requestedUserId);
					System.out.println("Success consent mapping ...");
					rowsAffected++;
				}
				
				//Add the consent comments and remarks to PostgreSQL.
				emergencyOutageRepo.insertSubmittedConsentRepo(opportunityRequestId, userId, comment);
				System.out.println("Success comment insertion ...");
				rowsAffected++;
				
				//Update the status of the emergency request as, consent asked
//				emergencyOutageRepo.updateEmergencyRequestConsentAskedRepo(emergencyRequestId);
				opportunityOutageRepo.updateOpportunityRequestConsentAskedRepo(opportunityRequestId);
				System.out.println("Success cbRequestStatusId is set to 3..");
				rowsAffected++;
			}
			catch(Exception e)
			{
				System.out.println("Exception in inserting consent comments along with usernames ...");
				e.printStackTrace();
			}
			
			
		}
		else {
			
			System.out.println("MAPPING ALREADY EXISTS ...");	
		
			try
			{
				//Directly insert the consent comments into PostgreSQL
				emergencyOutageRepo.insertSubmittedConsentRepo(opportunityRequestId, userId, comment);
				System.out.println("Success comment insertion ...");
				rowsAffected++;
				
				//Update the status of the emergency request as, consent asked
				opportunityOutageRepo.updateOpportunityRequestConsentAskedRepo(opportunityRequestId);
				System.out.println("Success cbRequestStatusId is set to 3..");
				rowsAffected++;
				
			}catch(Exception e) {
				
				System.out.println("Exception occured while Inserting comments without mapping");
				e.printStackTrace();
			}
			
			
			
			
			
		}
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		return rowsAffected;
	}




	
	
	
	
	
	
	// OPP. Revival
	public int opportunityRevivalService(Integer opportunityRequestId, String[] consentUserNames, String comments,
			String username) {
		// TODO Auto-generated method stub
		
		int rowsAffected=0;
		String requesterUserName=username;
		int requesterUserId = -1;
		
		try {
			requesterUserId = emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(username);
			System.out.println("userID extracted  = "+requesterUserId);
			 
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("exception extracting userid ....");
			e.printStackTrace();
		}
		
		
		
		int requestedUserId=0;
		List<Integer> requestIdList=emergencyOutageRepo.getListOfRequestIdRepo();
		
		
		
		
		
		if(!requestIdList.contains(opportunityRequestId))
		{
			try
			{
				for(String consentUser:consentUserNames)
				{
					requestedUserId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(consentUser);
					emergencyOutageRepo.insertRevivalConsentMappingRepo(opportunityRequestId, requesterUserId,
					requestedUserId);
					System.out.println("Consent mapping successful");
					rowsAffected++;
				}
				
				rowsAffected = emergencyOutageRepo.insertSubmittedConsentRepo(opportunityRequestId, requesterUserId, comments);
				System.out.println("Consent comment submitted successfully");

//				emergencyOutageRepo.updateEmergencyRevivalConsentAskedRepo(opportunityRequestId);
				opportunityOutageRepo.updateOpportunityRevivalConsentAskedRepo(opportunityRequestId);
				System.out.println("State Updated successfully ... ");

				
				

			}
			catch(Exception e)
			{
				System.out.println("Exception in askConsentFromSelectedEntities service.");
				e.printStackTrace();
			}
		}
		else {
			
				
			System.out.println("REVIVAL: INSERTING COMMENT WITHOUT CREATING MAPPING .... ");
			try
			{
				rowsAffected=emergencyOutageRepo.insertSubmittedConsentRepo(opportunityRequestId, requesterUserId, comments);
				System.out.println("Consent comment submitted successfully");
				opportunityOutageRepo.updateOpportunityRevivalConsentAskedRepo(opportunityRequestId);
				System.out.println("State Updated successfully ... ");
			}
			catch(Exception e) {
				System.out.println("Exception Occured at service layer .... /insertNewRequestingStakeholderDetailsOpportunityRevival");
				e.printStackTrace();
			}
			
			
		}
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		return rowsAffected;
	}













	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
