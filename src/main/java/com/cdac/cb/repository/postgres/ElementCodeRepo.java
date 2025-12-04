package com.cdac.cb.repository.postgres;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.cb.dto.postgres.FetchElementNameForcedOutageDTO;
import com.cdac.cb.dto.postgres.GetElementIDTypeForConsentDTO;
import com.cdac.cb.dto.postgres.GetSharedRequestCodeRegistryDTO;
import com.cdac.cb.model.postgres.ElementCodeRequests;
import com.cdac.cb.queries.ForcedAndEmergencyQueries;
import com.cdac.cb.websocket.server.handlers.FetchElementCodeRequestsFromSTWebSocketDTO;

@Repository
public interface ElementCodeRepo extends JpaRepository<ElementCodeRequests, Integer>
{
	//Fetch element code requests from stakeholder for dedicated page
	@Query(value=ForcedAndEmergencyQueries.sqlFetchElementCodeRequestsFromStakholder, nativeQuery=true)
	List<ElementCodeRequests> fetchElementCodeRequestsFromStakholderRepo();
	
	//Fetch element code requests from stakeholder for home page
	@Query(value=ForcedAndEmergencyQueries.sqlFetchElementCodeRequestsFromStakholder, nativeQuery=true)
	List<FetchElementCodeRequestsFromSTWebSocketDTO> fetchElementCodeRequestsFromStakholderWSRepo();
	
	//Select one element code request from stakeholder
	@Query(value=ForcedAndEmergencyQueries.sqlSelectElementCodeRequestsFromStakholder, nativeQuery=true)
	ElementCodeRequests selectElementCodeRequestsFromStakholderRepo(@Param("elementCodeRequestId") Integer
	elementCodeRequestId);
	
	//Issue element code
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlIssueElementCode, nativeQuery=true)
	int issueElementCodeRepo(@Param("otherLDCCodes") String otherLDCCodes, @Param("remarks") String remarks, @Param("elementCode")
	String elementCode, @Param("elementCodeRequestId") Integer elementCodeRequestId);
	
	//Get element id and type for mails
	@Query(value=ForcedAndEmergencyQueries.sqlElementIdAndTypeForMails, nativeQuery=true)
	GetElementIDTypeForConsentDTO elementIdAndTypeForMailsRepo(@Param("element_code_request_id") Integer element_code_request_id);
	
	//Get element code issue time for mails
	@Query(value="select cb_element_code_issue_time from gridindia.element_code_requests\r\n"
			+ "where element_code_request_id=:element_code_request_id", nativeQuery=true)
	String getElementCodeIssueTimeForMailRepo(@Param("element_code_request_id") Integer element_code_request_id);
	
	//Get element name for mail
	@Query(value="select element_name from gridindia.element_code_requests\r\n"
			+ "where element_code_request_id=:element_code_request_id", nativeQuery=true)
	String getElementNameForMailRepo(@Param("element_code_request_id") Integer element_code_request_id);
	
	//Get list of email address of associated stakeholders
	@Query(value="SELECT DISTINCT ud.user_email_id\r\n"
			+ "FROM gridindia.user_details ud\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm2 ON ud.user_id = cm2.cb_user_id\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm1 ON cm1.cb_owner_id = cm2.cb_owner_id\r\n"
			+ "JOIN gridindia.element_code_requests eor ON eor.requester_id = cm1.cb_user_id\r\n"
			+ "WHERE cm1.is_active = 'Y' AND eor.element_code_request_id = :elementCodeRequestId", nativeQuery=true)
	List<String> getEmailOfAssociatedUsersRepo(@Param("elementCodeRequestId") Integer elementCodeRequestId);
	
	//View list of historical element code requests
	@Query(value=ForcedAndEmergencyQueries.sqlElementCodeIssuedHistoryList, nativeQuery=true)
	List<ElementCodeRequests> elementCodeIssuedHistoryListRepo();
	
	//View list of historical element code requests between input dates
	@Query(value=ForcedAndEmergencyQueries.sqlElementCodeIssuedHistoryListBetweenDates, nativeQuery=true)
	List<ElementCodeRequests> elementCodeIssuedHistoryListBetweenDatesRepo(@Param("fromDate") LocalDate startDate,
	@Param("toDate") LocalDate toDate);
	
	//Share issued code with other Codebook users
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlInsertSharedCodes, nativeQuery=true)
	int insertSharedCodesRepo(@Param("request_id") Integer request_id, @Param("code") String code, @Param("user_id") int user_id,
	@Param("user_name") String user_name, @Param("code_type") String code_type, @Param("cb_inserted_on") LocalDateTime cb_inserted_on);
	
	//Get codes to insert into above table
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetEmergencyOutageCode, nativeQuery=true)
	String getEmergencyOutageCodeRepo(@Param("emergency_request_id") Integer emergency_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetForcedOutageCode, nativeQuery=true)
	String getForcedOutageCodeRepo(@Param("forced_request_id") Integer forced_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetGenericCode, nativeQuery=true)
	String getGenericCodeRepo(@Param("generic_request_id") Integer generic_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetElementCode, nativeQuery=true)
	String getElementCodeRepo(@Param("element_code_request_id") Integer element_code_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetOpportunityCode, nativeQuery=true)
	String getOpportunityCodeRepo(@Param("opportunity_request_id") Integer opportunity_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetApprovedOutageCode, nativeQuery=true)
	String getApprovedOutageCodeRepo(@Param("shutdown_request_id") Integer shutdown_request_id);
	
	//Get cb_request_status_id to differentiate between outage and revival codes
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetEmergencyStatusId, nativeQuery=true)
	int getEmergencyStatusIdRepo(@Param("emergency_request_id") Integer emergency_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetForcedStatusId, nativeQuery=true)
	int getForcedStatusIdRepo(@Param("forced_request_id") Integer forced_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetGenericStatusId, nativeQuery=true)
	int getGenericStatusIdRepo(@Param("generic_request_id") Integer generic_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetElementStatusId, nativeQuery=true)
	int getElementStatusIdRepo(@Param("element_code_request_id") Integer element_code_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetOpportunityStatusId, nativeQuery=true)
	int getOpportunityStatusIdRepo(@Param("opportunity_request_id") Integer opportunity_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetApprovedStatusId, nativeQuery=true)
	int getApprovedStatusIdRepo(@Param("shutdown_request_id") Integer shutdown_request_id);
	
	//Get revival code for sharing
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetEmergencyRevivalCode, nativeQuery=true)
	String getEmergencyRevivalCodeRepo(@Param("emergency_request_id") Integer emergency_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetForcedRevivalCode, nativeQuery=true)
	String getForcedRevivalCodeRepo(@Param("forced_request_id") Integer forced_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetOpportunityReturnCode, nativeQuery=true)
	String getOpportunityReturnCodeRepo(@Param("opportunity_request_id") Integer opportunity_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetTrippingRevivalCode, nativeQuery=true)
	String getTrippingRevivalCodeRepo(@Param("element_trip_event_id") Integer element_trip_event_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetApprovedRevivalCode, nativeQuery=true)
	String getApprovedRevivalCodeRepo(@Param("shutdown_request_id") Integer shutdown_request_id);
	
	//Get element name to send into mail
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetEmergencyElementName, nativeQuery=true)
	String getEmergencyElementRepo(@Param("emergency_request_id") Integer emergency_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetForcedElementName, nativeQuery=true)
	String getForcedElementRepo(@Param("emergency_request_id") Integer emergency_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetGenericElementName, nativeQuery=true)
	String getGenericElementRepo(@Param("emergency_request_id") Integer emergency_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetElementCodeElement, nativeQuery=true)
	String getElementCodeElementRepo(@Param("emergency_request_id") Integer emergency_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetOpportunityCodeElement, nativeQuery=true)
	String getOpportunityCodeElementRepo(@Param("opportunity_request_id") Integer emergency_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetApprovedRequestElement, nativeQuery=true)
	String getApprovedRequestElementRepo(@Param("shutdown_request_id") Integer emergency_request_id);
	
	//Get user id for email fetching
	@Query(value="select user_id from shared_request_code_registry where request_id=:request_id", nativeQuery=true)
	List<Integer> getUserIdForMailAddress(@Param("request_id") Integer emergency_request_id);
	
	//Get mail address of fetched user ID's
	@Query(value="select user_email_id from user_details where user_id in :userIdList", nativeQuery=true)
	List<String> getEmailAddressExtraUsers(@Param("userIdList") List<Integer> userIdList);
	
	//Get all the data inserted into the shared codes table
	@Query(value=ForcedAndEmergencyQueries.sqlGetChildUsersForCode, nativeQuery=true)
	List<GetSharedRequestCodeRegistryDTO> getSharedRequestCodeRegistry(@Param("request_id") Integer request_id);
	
	//Get list of all codes shared with various users for today
	/*@Query(value=ForcedAndEmergencyQueries.sqlGetAllCodesSharedToday, nativeQuery=true)
	List<GetSharedRequestCodeRegistryDTO> getAllCodesSharedTodayRepo();*/
	
	//Get list of all codes shared with various users between dates
	/*@Query(value=ForcedAndEmergencyQueries.sqlGetAllCodesSharedBetweenDates, nativeQuery=true)
	List<GetSharedRequestCodeRegistryDTO> getAllCodesSharedBetweenDatesRepo(@Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);*/
	
	/*Scenario: A code issued by operator at WRLDC CR to a Codebook user "A" on an element.
	 * 1) Approved: The same code is automatically issued to other Codebook users "X" who are mapped with
	 * the same Oracle requester as user A.
	 * 2) Non-approved: The same code is automatically issued to other Codebook users "Y" who are mapped with
	 * the same Oracle owner as user A, for the respective element.
	 * */
	
	@Query(value=ForcedAndEmergencyQueries.sqlCheckAssociationApproved, nativeQuery=true)
	FetchElementNameForcedOutageDTO checkAssociationApprovedRepo(@Param("shutdown_request_id")
	Integer shutdown_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetUsersIssuedCodesApproved, nativeQuery=true)
	Set<String> getUsersIssuedCodesApprovedRepo(@Param("shutdown_request_id")
	Integer shutdown_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlCheckAssociationOpportunity, nativeQuery=true)
	FetchElementNameForcedOutageDTO checkAssociationOpportunityRepo(@Param("opportunity_request_id")
	Integer opportunity_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlCheckAssociationEmergency, nativeQuery=true)
	FetchElementNameForcedOutageDTO checkAssociationEmergencyRepo(@Param("emergency_request_id")
	Integer emergency_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlCheckAssociationForced, nativeQuery=true)
	FetchElementNameForcedOutageDTO checkAssociationForcedRepo(@Param("forced_request_id") Integer forced_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlCheckAssociationTrip, nativeQuery=true)
	FetchElementNameForcedOutageDTO checkAssociationTripRepo(@Param("element_trip_event_id")
	Integer element_trip_event_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlCheckAssociationElement, nativeQuery=true)
	FetchElementNameForcedOutageDTO checkAssociationElementRepo(@Param("element_code_request_id")
	Integer element_code_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlCheckAssociationGeneric, nativeQuery=true)
	FetchElementNameForcedOutageDTO checkAssociationGenericRepo(@Param("generic_request_id")
	Integer generic_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetUsersIssuedCodesNonApproved, nativeQuery=true)
	Set<String> getUsersIssuedCodesNonApprovedRepo(@Param("ownerNameList") Set<String> ownerNameList);
		
	//View selected historical element code request
	@Query(value=ForcedAndEmergencyQueries.sqlGetSelectedElementCodeIssuedHistory, nativeQuery=true)
	ElementCodeRequests getSelectedElementCodeIssuedHistoryRepo(@Param("elementCodeRequestId")
	Integer elementCodeRequestId);
	
	//get element code issue time for validation
	@Query(value="select cb_element_code_issue_time\r\n"
			+ "from gridindia.element_code_requests where element_code_request_id=:element_code_request_id", nativeQuery=true)
	LocalDateTime getElementCodeIssueTimeRepo(@Param("element_code_request_id") Integer element_code_request_id);
	
	//Update multiple element code execution timings at once
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlMultipleElementCodeExecutionTime, nativeQuery=true)
	int multipleElementCodeExecutionTimeRepo(@Param("inputExecutionTime") LocalDateTime inputExecutionTime,
	@Param("elementCodeRequestId") Integer elementCodeRequestId);
	
	//Cancel element code
	@Modifying
	@Transactional
	/*@Query(value="update element_code_requests set cb_request_status_id=7\r\n"
			+ "where element_code_request_id=:element_code_request_id\r\n"
			+ "and cb_request_status_id in (6, 8)",
	nativeQuery=true)*/
	@Query(value=ForcedAndEmergencyQueries.sqlCancelElementCodeRequest, nativeQuery=true)
	int cancelElementCodeRepo(@Param("element_code_request_id") Integer element_code_request_id);
	
	//Deny element code request
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlDenyElementCodeRequest, nativeQuery=true)
	int denyElementCodeRequestRepo(@Param("element_code_request_id") Integer element_code_request_id);
	
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.savingelementcoderequests, nativeQuery=true)
	Integer saveElementcodeRequests(@Param("entity_id") int entity_id,@Param("element_id") int element_id, @Param("element_name") String element_name,
			 @Param("element_type") String element_type,
			@Param("requester_name") String requester_name, @Param("requester_id") int requester_id,@Param("cb_element_code")String cb_element_code,@Param("other_ldc_codes") String other_ldc_codes, @Param("requester_remarks")String requester_remarks,
			@Param("start_time") LocalDateTime start_time, @Param("end_time") LocalDateTime end_time);
}

