package com.cdac.cb.repository.postgres;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.cb.dto.postgres.CheckTheOpportunitiesTakenOnParticularPlannedRequestDto;
import com.cdac.cb.dto.postgres.DropdownToShowAllTheUsersOpportunityDto;
import com.cdac.cb.dto.postgres.DropdownToShowAllTheUsersOpportunityRevivalDto;
import com.cdac.cb.dto.postgres.EyeButtonForDetailsForOpportunityRequestIdOppDto;
import com.cdac.cb.dto.postgres.FetchCancelledOpportunityDTO;
import com.cdac.cb.dto.postgres.ShowReceivedRequestsDto;
import com.cdac.cb.dto.postgres.ShowingTheCancelledDeniedRequestsOpportunityDto;
import com.cdac.cb.dto.postgres.ShowingTheConsentRequestedRequestsOpportunityDto;
import com.cdac.cb.dto.postgres.ShowingThePushedDataToOracleRequestsOpportunityDto;
import com.cdac.cb.dto.postgres.ViewAllGridCodeExecutionTimeDto;
import com.cdac.cb.dto.postgres.ViewAllRequestsOpportunityOutputDto;
import com.cdac.cb.dto.postgres.ViewButtonForMoreDetailsAboutRequestDto;
import com.cdac.cb.model.postgres.ApprovedOutageRequests;
import com.cdac.cb.queries.PostgresQueries;



@Repository
public interface OpportunityOutageRepo extends JpaRepository<ApprovedOutageRequests, Integer>{

	
//	@Query(value = PostgresQueries.CheckRequestForOpportunityCodeGetCodeRepoQ, nativeQuery = true)
//	List<ResponseCheckRequestForOpportunityCodeGetCodeDto> CheckRequestForOpportunityCodeGetCodeRepo(@Param("elementId")int elementId,
//    @Param("elementName") String elementName,
//    @Param("elementType")String elementType,
//    @Param("availingOpportunityRequestId") int availingOpportunityRequestId,
//    @Param("username") String username);		
	
	
	
	// 1.1 - show received requests
	// /showReceivedRequests
	@Query(value = PostgresQueries.showReceivedRequestsRepoQ, nativeQuery = true)
	List<ShowReceivedRequestsDto> showReceivedRequestsRepo();

	
	
	// 1.2 - Showing the consent requested requests
	// /showingTheConsentRequestedRequestsOpportunity
	@Query(value = PostgresQueries.showingTheConsentRequestedRequestsOpportunityRepoQ, nativeQuery = true)
	List<ShowingTheConsentRequestedRequestsOpportunityDto> showingTheConsentRequestedRequestsOpportunityRepo();

	
	//Cancel opportunity code
	@Modifying
	@Transactional
	@Query(value=PostgresQueries.sqlCancelOpportunityCode, nativeQuery=true)
	int cancelOpportunityCodeRepo(@Param("opportunity_request_id") Integer opportunity_request_id);
	
	
	//Cancel opportunity return code
	@Modifying
	@Transactional
	@Query(value=PostgresQueries.sqlCancelOpportunityReturnCode, nativeQuery=true)
	int cancelOpportunityReturnCodeRepo(@Param("opportunity_request_id") Integer opportunity_request_id);
	
	//Fetch cancelled opportunity record
	@Query(value=PostgresQueries.sqlFetchCancelledRecord, nativeQuery=true)
	FetchCancelledOpportunityDTO fetchCancelledRecordRepo(@Param("opportunity_request_id") Integer opportunity_request_id);
	
	//Add new record for return code re-request
	@Modifying
	@Transactional
	@Query(value=PostgresQueries.sqlAddNewOpportunityRecordForRCReRequest, nativeQuery=true)
	int addNewOpportunityRecordForRCReRequestRepo
	(
			@Param("element_id") int element_id,
			@Param("element_name") String element_name,
			@Param("element_type") String element_type,
			@Param("requester_id") int requester_id,
			@Param("requester_name") String requester_name,
			@Param("opportunity_start_time") java.time.LocalDateTime opportunity_start_time,
			@Param("opportunity_end_time") java.time.LocalDateTime opportunity_end_time,
			@Param("requester_remarks") String requester_remarks,
			@Param("opportunity_code_requested_time") java.time.LocalDateTime opportunity_code_requested_time,
			@Param("opportunity_code_issue_time") java.time.LocalDateTime opportunity_code_issue_time,
			@Param("opportunity_code_execution_time") java.time.LocalDateTime opportunity_code_execution_time,
			@Param("cb_request_status_id") int cb_request_status_id,
			@Param("cb_opportunity_code") String cb_opportunity_code,
			@Param("availing_opportunity_request_id") int availing_opportunity_request_id,
			@Param("opportunity_flag") int opportunity_flag,
			@Param("operator_opp_execution_updated_time") java.time.LocalDateTime operator_opp_execution_updated_time,
			@Param("opportunity_push_oracle_time") java.time.LocalDateTime opportunity_push_oracle_time,
			@Param("outage_code_issued_user") String outage_code_issued_user,
			@Param("other_ldc_codes_outage") String other_ldc_codes_outage,
			@Param("opportunity_code_issue_operator_remarks") String opportunity_code_issue_operator_remarks
	);
	

	// 1.3 - Showing the Cancelled/denied requests
	// /showingTheCancelledDeniedRequestsOpportunity
	@Query(value = PostgresQueries.showingTheCancelledDeniedRequestsOpportunityRepoQ, nativeQuery = true)
	List<ShowingTheCancelledDeniedRequestsOpportunityDto> showingTheCancelledDeniedRequestsOpportunityRepo();


	
	
	// 1.4 - Showing the Pushed data to oracle requests
	// /showingThePushedDataToOracleRequestsOpportunity
	@Query(value = PostgresQueries.showingThePushedDataToOracleRequestsOpportunityRepoQ, nativeQuery = true)
	List<ShowingThePushedDataToOracleRequestsOpportunityDto> showingThePushedDataToOracleRequestsOpportunityRepo();


	
	// 2.1 - Request outage consent from stakeholders   [ --Previosly consent requested stakeholder ]
	// /previouslyConsentRequestedStakeholderOpportunity
	@Query(value = PostgresQueries.previouslyConsentRequestedStakeholderOpportunityRepoQ, nativeQuery = true)
	List<String> previouslyConsentRequestedStakeholderOpportunityRepo(@Param("requestId") Integer requestId);
	
	

	// 2.2 - Request revival consent from stakeholders   [ --Previosly consent requested stakeholder ]
	// /previouslyConsentRequestedStakeholderOpportunityRevival
	@Query(value = PostgresQueries.previouslyConsentRequestedStakeholderOpportunityRevivalRepoQ, nativeQuery = true)
	List<String> previouslyConsentRequestedStakeholderOpportunityRevivalRepo(@Param("requestId") Integer requestId);
	
	
	
	
	
	
	
	
	


	// 2.1 - Request outage consent from stakeholders   [ --Dropdown - To show the all users ]
	// /dropdownToShowAllTheUsersOpportunity
	@Query(value = PostgresQueries.dropdownToShowAllTheUsersOpportunityRepoQ, nativeQuery = true)
	List<DropdownToShowAllTheUsersOpportunityDto> dropdownToShowAllTheUsersOpportunityRepo(Integer requestId);

	
	// 2.2 - Request revival consent from stakeholders   [ --Dropdown - To show the all users ]
	// /dropdownToShowAllTheUsersOpportunityRevival
	@Query(value = PostgresQueries.dropdownToShowAllTheUsersOpportunityRevivalRepoQ, nativeQuery = true)
	List<DropdownToShowAllTheUsersOpportunityRevivalDto> dropdownToShowAllTheUsersOpportunityRevivalRepo(
    @Param("requestId") Integer requestId);
	
	
	
	
	
	
	
	
	
	
	
	

	
	
	// 2.1 - Request outage consent from stakeholders   [ --insert new requesting stakeholder details ]
	//                	[ --update request status in opportunity table ]
	//                	[ --insert comment from operator side  ]
	// /insertNewRequestingStakeholderDetailsOpportunity
	// extracting user_id
	@Query(value = "select user_id from gridindia.user_details\r\n"
    + "where user_name = :username", nativeQuery = true)
	int extractingUserId(@Param("username") String username);


	// 2.1 - Request outage consent from stakeholders   [ --insert new requesting stakeholder details ]
	//                	[ --update request status in opportunity table ]
	//                	[ --insert comment from operator side  ]
	// /insertNewRequestingStakeholderDetailsOpportunity
	//[ --insert new requesting stakeholder details ]
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.insertionInConsentMappingRepoQ, nativeQuery = true)
	void insertionInConsentMappingRepo(
    @Param("requestId") int requestId,
    @Param("userId") int userId,
    @Param("requestedUserId") int requestedUserId);
	
	
	
	// 2.2 - Request revival consent from stakeholders   [ --insert new requesting stakeholder details ]
	//                	[ --update request status in opportunity table ]
	//                	[ --insert comment from operator side  ]
	// /insertNewRequestingStakeholderDetailsOpportunityRevival
	//	[ --insert new requesting stakeholder details ]
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.insertionInConsentMappingRevivalRepoQ, nativeQuery = true)
	void insertionInConsentMappingRevivalRepo(
    @Param("requestId") int requestId,
    @Param("userId") int userId,
    @Param("requestedUserId") int requestedUserId);
	
	
	
	
	
	
	
	
	
	
	
	
	
	



	
	
	// 2.1 - Request outage consent from stakeholders   [ --insert new requesting stakeholder details ]
	//                	[ --update request status in opportunity table ]
	//                	[ --insert comment from operator side  ]
	// /insertNewRequestingStakeholderDetailsOpportunity
	//[ --update request status in opportunity table ]
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.updationInOpportunityTableRepoQ, nativeQuery = true)
	int updationInOpportunityTableRepo(@Param("requestId") int requestId);
	
	
	
	// 2.2 - Request revival consent from stakeholders   [ --insert new requesting stakeholder details ]
	//                	[ --update request status in opportunity table ]
	//                	[ --insert comment from operator side  ]
	// /insertNewRequestingStakeholderDetailsOpportunityRevival
	// [ --update request status in opportunity table ]
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.updationInOpportunityTableRevivalRepoQ, nativeQuery = true)
	int updationInOpportunityTableRevivalRepo(@Param("requestId") int requestId);
	
	
	
	
	
	
	
	
	
	
	
	



	
	// 2.1 - Request outage consent from stakeholders   [ --insert new requesting stakeholder details ]
	//                	[ --update request status in opportunity table ]
	//                	[ --insert comment from operator side  ]
	// /insertNewRequestingStakeholderDetailsOpportunity
	//[ --insert comment from operator side ]
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.insertionInSubmittedConsentDetailsTableRepoQ, nativeQuery = true)
	void insertionInSubmittedConsentDetailsTableRepo(@Param("requestId") int requestId,
    @Param("userId") int userId,
    @Param("comment")String comment);
	
	

	// 2.2 - Request revival consent from stakeholders   [ --insert new requesting stakeholder details ]
	//                	[ --update request status in opportunity table ]
	//                	[ --insert comment from operator side  ]
	// /insertNewRequestingStakeholderDetailsOpportunityRevival
	// [ --insert comment from operator side ]
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.insertionInSubmittedConsentDetailsTableRevivalRepoQ, nativeQuery = true)
	void insertionInSubmittedConsentDetailsTableRevivalRepo(@Param("requestId") int requestId,
    @Param("userId") int userId,
    @Param("comment")String comment);

	
	
	
	
	
	
	
	
	
	
	
	
	
	



	
	// 2.3 - Create opportunity outage code
	// /createOpportunityOutageCode
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.createOpportunityOutageCodeRepoQ, nativeQuery = true)
	int createOpportunityOutageCodeRepo(@Param("cbOpportunityCode") String cbOpportunityCode,
    @Param("opportunityRequestId")Integer opportunityRequestId,
    @Param("username")String username,
    @Param("opportunity_code_issue_operator_remarks") String opportunity_code_issue_operator_remarks);
	
	//AVK
	//Get element name for mail
	@Query(value="select\n"
			+ "element_name\n"
			+ "from opportunity_outage_requests\n"
			+ "where opportunity_request_id=:opportunity_request_id",
			nativeQuery=true)
	String getElementNameForMail(@Param("opportunity_request_id") Integer opportunity_request_id);
	
	
	// 2.4 - Create Opportunity return code
	// /createOpportunityReturnCode
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.createOpportunityReturnCodeRepoQ, nativeQuery = true)
	int createOpportunityReturnCodeRepo(@Param("cbOpportunityReturnCode") String cbOpportunityReturnCode,
    @Param("opportunityRequestId")Integer opportunityRequestId,
    @Param("username") String username);



	
	
	// 2.5 - Deny opportunity outage code request
	// /denyOpportunityOutageCodeRequest
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.denyOpportunityOutageCodeRequestRepoQ, nativeQuery = true)
	int denyOpportunityOutageCodeRequestRepo(@Param("opportunityRequestDeniedRemarks") String opportunityRequestDeniedRemarks,
    @Param("opportunityRequestId") Integer opportunityRequestId);



	
	
	// 2.6 - Deny Opportunity return code request
	// /denyOpportunityReturnCodeRequest
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.denyOpportunityReturnCodeRequestRepoQ, nativeQuery = true)
	int denyOpportunityReturnCodeRequestRepo(@Param("opportunityReturnRequestDeniedRemarks") String opportunityReturnRequestDeniedRemarks,
    @Param("opportunityRequestId")Integer opportunityRequestId);



	
	
	// 2.7 - Update opportunity outage execution timing
	// /updateOpportunityOutageExecutionTiming
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.updateOpportunityOutageExecutionTimingRepoQ, nativeQuery = true)
	int updateOpportunityOutageExecutionTimingRepo(@Param("opportunityCodeExecutionTimeSer") LocalDateTime opportunityCodeExecutionTimeSer,
    @Param("opportunityRequestIdSer") Integer opportunityRequestIdSer);



	
	
	
	// 2.8 - Update opportunity return execution timing
	// /updateOpportunityReturnExecutionTiming
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.updateOpportunityReturnExecutionTimingRepoQ, nativeQuery = true)
	int updateOpportunityReturnExecutionTimingRepo(@Param("opportunityCodeExecutionTimeSer") LocalDateTime opportunityCodeExecutionTimeSer,
    @Param("opportunityRequestIdSer") Integer opportunityRequestIdSer);



	
	
	
	
	// 2.9 - View all Grid Code execution time
	// /viewAllGridCodeExecutionTime
	@Query(value = PostgresQueries.viewAllGridCodeExecutionTimeRepoQ, nativeQuery = true)
	List<ViewAllGridCodeExecutionTimeDto> viewAllGridCodeExecutionTimeRepo();



	
	
	// 12.1 - Check the opportunities taken on particular planned request
	// /checkTheOpportunitiesTakenOnParticularPlannedRequest
	@Query(value = PostgresQueries.checkTheOpportunitiesTakenOnParticularPlannedRequestRepoQ, nativeQuery = true)
	List<CheckTheOpportunitiesTakenOnParticularPlannedRequestDto> checkTheOpportunitiesTakenOnParticularPlannedRequestRepo(
    @Param("availingOpportunityRequestId") Integer availingOpportunityRequestId);



	
	
	// 3.1 - View all Requests   
	// /viewAllRequestsOpportunity
	@Query(value = PostgresQueries.viewAllRequestsOpportunityRepoQ, nativeQuery = true)
	List<ViewAllRequestsOpportunityOutputDto> viewAllRequestsOpportunityRepo();



	
	// 4.1 - View button for more details about request  
	// /viewButtonForMoreDetailsAboutRequest
	@Query(value = PostgresQueries.viewButtonForMoreDetailsAboutRequestRepoOpportunityQ, nativeQuery = true)
	List<ViewButtonForMoreDetailsAboutRequestDto> viewButtonForMoreDetailsAboutRequestOppRepo(
    @Param("opportunityRequestId") Integer opportunityRequestId);



	
	
	
	// eye button for more details for opportunity request id   
	// /eyeButtonForDetailsForOpportunityRequestIdOpp
	@Query(value = "SELECT opportunity_request_id,\r\n"
    + "element_id,\r\n"
    + "element_name,\r\n"
    + "element_type,\r\n"
    + "requester_id,\r\n"
    + "requester_name,\r\n"
    + "opportunity_start_time,\r\n"
    + "opportunity_end_time,\r\n"
    + "requester_remarks,\r\n"
    + "opportunity_code_requested_time,\r\n"
    + "opportunity_code_issue_time,\r\n"
    + "opportunity_code_execution_time,\r\n"
    + "opportunity_return_code_requested_time,\r\n"
    + "opportunity_return_code_issue_time,\r\n"
    + "opportunity_return_code_execution_time,\r\n"
    + "cb_request_status_id,\r\n"
    + "cb_opportunity_code,\r\n"
    + "cb_opportunity_return_code,\r\n"
    + "availing_opportunity_request_id,\r\n"
    + "opportunity_flag,\r\n"
    + "opportunity_request_denied_time,\r\n"
    + "opportunity_request_denied_remarks,\r\n"
    + "opportunity_return_request_denied_time, \r\n"
    + "opportunity_return_request_denied_remarks, \r\n"
    + "operator_opp_execution_updated_time, \r\n"
    + "operator_opp_return_execution_updated_time, \r\n"
    + "opportunity_code_cancellation_time, \r\n"
    + "opportunity_return_code_cancellation_time, \r\n"
    + "opportunity_push_oracle_time, \r\n"
    + "opportunity_return_push_oracle_time, \r\n"
    + "outage_code_issued_user, \r\n"
    + "revival_code_issued_user,\r\n"
    + "return_code_requester_remarks\r\n"
    + "from gridindia.opportunity_outage_requests oor \r\n"
    + "where opportunity_request_id = :opportunityRequestId", nativeQuery = true)
	EyeButtonForDetailsForOpportunityRequestIdOppDto eyeButtonForDetailsForOpportunityRequestIdOppRepo(
    @Param("opportunityRequestId") Integer opportunityRequestId);


	@Query(value = "\r\n"
    + "select cb_request_status_id from gridindia.opportunity_outage_requests oor \r\n"
    + "where opportunity_request_id = :opportunityRequestId", nativeQuery = true)
	int getRequestStatusIdOPPRepo(@Param("opportunityRequestId") Integer requestId);



	@Modifying
	@Transactional
	@Query(value = "update gridindia.opportunity_outage_requests  set\r\n"
    + "cb_request_status_id=3 where opportunity_request_id = :opportunityRequestId", nativeQuery = true)
	void updateOpportunityRequestConsentAskedRepo(@Param("opportunityRequestId") Integer opportunityRequestId);



	
    @Modifying
    @Transactional
    @Query(value = "update gridindia.opportunity_outage_requests  \r\n"
    		+ "set cb_request_status_id=13 \r\n"
    		+ "where opportunity_request_id =:opportunityRequestId", nativeQuery = true)
	void updateOpportunityRevivalConsentAskedRepo(@Param("opportunityRequestId") Integer opportunityRequestId);



    
    @Query(value = "select user_email_id  \r\n"
    		+ "from gridindia.user_details ud \r\n"
    		+ "where user_name  = (select requester_name\r\n"
    		+ "					from opportunity_outage_requests oor \r\n"
    		+ "					where opportunity_request_id  = :opportunityRequestId)", nativeQuery = true)
	ArrayList<String> extractEmailIdFromOpportunityRequestId(@Param("opportunityRequestId") Integer opportunityRequestId);
    
  //Get opportunity return code issue time
    @Query(value="select opportunity_return_code_issue_time from gridindia.opportunity_outage_requests\r\n"
    		+ "where opportunity_request_id=:opportunity_request_id", nativeQuery=true)
    String getOpportunityReturnCodeIssueTime(@Param("opportunity_request_id") Integer opportunity_request_id);
    

    //Get opportunity code issue time
    @Query(value="select opportunity_code_issue_time from gridindia.opportunity_outage_requests\r\n"
    		+ "where opportunity_request_id=:opportunity_request_id", nativeQuery=true)
    String getOpportunityCodeIssueTime(@Param("opportunity_request_id") Integer opportunity_request_id);




	



	



	

	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	

	
	
	
	
	
	
	
	
	
	
	
}
