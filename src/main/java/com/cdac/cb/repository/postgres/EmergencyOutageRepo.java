package com.cdac.cb.repository.postgres;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.oracle.PushEmergencyOutageDateTimeToRealTimeOutageTableOutput;
import com.cdac.cb.dto.postgres.DashElementOutViewDetailsDto;
import com.cdac.cb.dto.postgres.DashTransEleOutResultDto;
import com.cdac.cb.dto.postgres.FetchAllElementsAfterRevivalDTO;
import com.cdac.cb.dto.postgres.FetchAllElementsForRevivalDTO;
import com.cdac.cb.dto.postgres.FetchEmergencyRecordAfterRevivalCancelDTO;
import com.cdac.cb.dto.postgres.GetAllRemarksEmergencyDTO;
import com.cdac.cb.dto.postgres.GetConsentCommentsDTO;
import com.cdac.cb.dto.postgres.GetConsentEntitiesDTO;
import com.cdac.cb.dto.postgres.GetElementIDEntityIDForMailDTO;
import com.cdac.cb.dto.postgres.GetElementIDTypeForConsentDTO;
import com.cdac.cb.dto.postgres.ListOfCodesWithoutExeTimeEntryDto;
import com.cdac.cb.dto.postgres.ListOfLinesInNonAutoDto;
import com.cdac.cb.dto.postgres.StatsForEmergencyOutageTableDTO;
import com.cdac.cb.dto.postgres.StatsForEmergencyRevivalTableDTO;
import com.cdac.cb.model.postgres.EmergencyOutageRequests;
import com.cdac.cb.queries.ForcedAndEmergencyQueries;
import com.cdac.cb.websocket.server.handlers.EmergencyOutageHomepageTableWHandlerDto;

@Repository
public interface EmergencyOutageRepo extends JpaRepository<EmergencyOutageRequests, Integer>
{
	//Fetch all emergency records (to be used in operator hompage table)
	/*@Query(value=ForcedAndEmergencyQueries.sqlGetAllEmergencyOutageRequestsForHomepage, nativeQuery=true)
	List<EmergencyOutageRequests> getAllEmergencyOutageRequestsForHomepageRepo();*/
	
	//Fetch all emergency records between input dates
	@Query(value=ForcedAndEmergencyQueries.sqlGetAllEmergencyRecordsBetweenDates, nativeQuery=true)
	List<EmergencyOutageRequests> getAllEmergencyRecordsBetweenDatesRepo(@Param("fromDate") LocalDate fromDate,
	@Param("toDate") LocalDate toDate);
	
	//Fetch all emergency records Websocket (to be used in operator hompage table)
	@Query(value=ForcedAndEmergencyQueries.sqlGetAllEmergencyOutageRequestsForHomepage, nativeQuery=true)
	List<EmergencyOutageHomepageTableWHandlerDto> getAllEmergencyOutageRequestsForWebsocketHomepageRepo();
	
	//Fetch all emergency records (to be used in all tables except homepage)
	@Query(value=ForcedAndEmergencyQueries.fetchAllEmergencyOutages, nativeQuery=true)
	List<EmergencyOutageRequests> emergencyOutageRequestsCurrentDateRepo();
	
	//Fetch selected emergency record details (common for all view buttons)
	@Query(value=ForcedAndEmergencyQueries.sqlFetchSelectedEmergencyOutage, nativeQuery=true)
	EmergencyOutageRequests fetchSelectedEmergencyOutageRepo(@Param("emergencyRequestId") Integer
	emergencyRequestId);
	
	/*Get all the details of the selected emergency outage request in the View Issued Codes page
	 * To be marked obsolete and replace by @GetMapping("/getSelectedEmergencyOutageRequest") ...
	 */
	/*@Query(value=ForcedAndEmergencyQueries.getSelectedEmergencyOutageViewCodes, nativeQuery=true)
	EmergencyOutageRequests getSelectedEmergencyOutageViewCodesRepo(@Param("emergencyRequestId") Integer
	emergencyRequestId);*/
	
	//Get the count of outage pending requests, consent pending and outage overdue for emergency requests
	@Query(value=ForcedAndEmergencyQueries.sqlGetCountPendingRequests, nativeQuery=true)
	StatsForEmergencyOutageTableDTO getCountPendingRequestsRepo();
	
	//Get emergency revival stats (not used in FE)
	@Query(value=ForcedAndEmergencyQueries.sqlGetCountPendingRevivals, nativeQuery=true)
	StatsForEmergencyRevivalTableDTO getCountPendingRevivalsRepo();
	
	//If elements are present, then insert them into PostgreSQL to follow regular revival process
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlInsertPreCodebookOutElementsEmergency, nativeQuery=true)
	Integer insertPreCodebookOutElementsEmergencyRepo
	(
			@Param("id") Long oracleRecordId,
			@Param("entity_id") int entityId,
			@Param("element_id") int elementId,
			@Param("elementType") String elementType,
			@Param("elementname") String elementName,
			@Param("cb_outage_code_execution_time") LocalDateTime outageCodeExeTime,
			@Param("reason") String reason,
			@Param("shutdown_tag") String shutdownTag,
			@Param("status_id") int status_id,
			//@Param("requester_id") int requester_id,
			@Param("outage_tag_id") int outage_tag_id
	);
	
	//Get oracle record id whose outage process is complete emergency
	@Query(value=ForcedAndEmergencyQueries.sqlGetOracleIdOutageComplete, nativeQuery=true)
	Set<Integer> getOracleIdOutageCompleteRepo();
	
	//Update revival exe time for records which are revived outage CB emergency
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateRevivalExecutionTimeOutsideCB, nativeQuery=true)
	int updateRevivalExecutionTimeOutsideCBRepo(@Param("oracle_record_id") Integer oracle_record_id,
			@Param("cb_revival_code_execution_time") LocalDateTime cb_revival_code_execution_time);
	
	//Get oracle record id whose outage process is complete forced
	@Query(value=ForcedAndEmergencyQueries.sqlGetOracleIdOutageCompleteForced, nativeQuery=true)
	Set<Integer> getOracleIdOutageCompleteForcedRepo();
	
	//Update revival exe time for records which are revived outage CB forced
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateRevivalExecutionTimeOutsideCBForced, nativeQuery=true)
	int updateRevivalExecutionTimeOutsideCBForcedRepo(@Param("oracle_record_id") Integer oracle_record_id,
			@Param("cb_revival_code_execution_time") LocalDateTime cb_revival_code_execution_time);
	
	//Get oracle record id whose outage process is complete approved
	@Query(value=ForcedAndEmergencyQueries.sqlGetOracleIdOutageCompleteApproved, nativeQuery=true)
	Set<Integer> getOracleIdOutageCompleteApprovedRepo();
	
	//Update revival exe time for records which are revived outage CB approved
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateRevivalExecutionTimeOutsideCBApproved, nativeQuery=true)
	int updateRevivalExecutionTimeOutsideCBApprovedRepo(@Param("oracle_record_id") Integer oracle_record_id,
			@Param("cb_revival_code_execution_time") LocalDateTime cb_revival_code_execution_time);
	
	//Check if element is already inserted for revival
	@Query(value=ForcedAndEmergencyQueries.sqlGetEmergencyElementOracleIdList, nativeQuery=true)
	List<Long> getEmergencyElementOracleIdListRepo();
	
	//If elements are present, then insert them into PostgreSQL to follow regular revival process
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlInsertPreCodebookOutElementsForced, nativeQuery=true)
	Integer insertPreCodebookOutElementsForcedRepo(
			@Param("id") Long oracleRecordId,
			@Param("entity_id") int entityId,
			@Param("element_id") int elementId,
			@Param("elementType") String elementType,
			@Param("elementname") String elementName,
			@Param("cb_outage_code_execution_time") LocalDateTime outageCodeExeTime,
			@Param("reason") String reason,
			@Param("status_id") int status_id,
			@Param("issueby_name") String issueby_name,
			@Param("issueby_id") int issueby_id,
			@Param("fr_reason_id") int fr_reason_id);
			//@Param("requester_id") int requester_id
	
	//Check if element is already present for revival in PG DB
	@Query(value=ForcedAndEmergencyQueries.sqlGetForcedElementOracleIdList, nativeQuery=true)
	List<Long> getForcedElementOracleIdListRepo();
	
	//If elements are present, then insert them into PostgreSQL to follow regular revival process
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlInsertPreCodebookOutElementsApproved, nativeQuery=true)
	Integer insertPreCodebookOutElementsApprovedRepo(@Param("id") Long oracleRecordId, @Param("entity_id") int entityId,
	@Param("element_id") int elementId,@Param("elementType") String elementType, @Param("elementname") String elementName,
	@Param("cb_outage_code_execution_time") LocalDateTime outageCodeExeTime, @Param("reason") String reason,
	@Param("shutdown_tag") String shutdownTag, @Param("SHUTDOWNREQUEST_ID") Integer shutdownReqId);
	
	//Update tripping revival timing
	@Query(value="select distinct oracle_record_id from gridindia.element_trip_details\r\n"
			+ "where oracle_record_id>0", nativeQuery=true)
	Set<Integer> getTrippingOracleIdList();
	
	//Update revival exe time for records which are revived outage CB tripping
	@Modifying
	@Transactional
	@Query(value="update element_trip_details\r\n"
			+ "set\r\n"
			+ "cb_revival_code_execution_time=:cb_revival_code_execution_time,\r\n"
			+ "cb_request_status_id=19\r\n"
			+ "where\r\n"
			+ "oracle_record_id=:oracle_record_id", nativeQuery=true)
	int updateRevivalExecutionTimeOutsideCBTripRepo
	(
			@Param("oracle_record_id") Integer oracle_record_id,
			@Param("cb_revival_code_execution_time") LocalDateTime cb_revival_code_execution_time
	);
	
	//Check if element is already present for revival in PG DB
	@Query(value=ForcedAndEmergencyQueries.sqlGetApprovedElementOracleIdList2, nativeQuery=true)
	List<Long> getApprovedElementOracleIdListRepo();
	
	//Check if element is already present for revival in PG DB
		@Query(value=ForcedAndEmergencyQueries.sqlGetApprovedElementOracleIdList, nativeQuery=true)
		List<Long> getApprovedElementOracleIdListRepo2();
	
	/*Fetch list of pending emergency outage requests
	 * To be marked obsolete and replaced by @GetMapping("/getAllEmergencyOutageRequests")
	 */
	/*@Query(value=ForcedAndEmergencyQueries.getAllPendingEmergencyOutageRequests, nativeQuery=true)
	List<EmergencyOutageRequests> getAllPendingEmergencyOutageRequestsRepo();*/
	
	/*Select one request from the above list
	 * To be marked obsolete and replaced by @GetMapping("/getSelectedEmergencyOutageRequest")
	 */
	/*@Query(value=ForcedAndEmergencyQueries.getSelectedPendingEmergencyOutageRequestDetails, nativeQuery=true)
	EmergencyOutageRequests getSelectedPendingEmergencyOutageRequestDetailsRepo(@Param("emergency_request_id") int
	emergency_request_id);*/
	
	//query for monthly emergency outage requests mis(RM)
	@Query(value = ForcedAndEmergencyQueries.sqlMonthlyEmergencyOutageDetailsMis, nativeQuery = true)
	List<EmergencyOutageRequests> getMonthlyEmergencyOutageDetails(@Param("monthNumber") int monthNumber);

	
	//Get the max ID of consent file
	/*@Query(value=ForcedAndEmergencyQueries.sqlGetConsentFileMaxId, nativeQuery=true)
	Integer getMaxFileId(@Param("emergencyRequestId") Integer emergencyRequestId, @Param("outageType") int outageType);*/
		
	//Download emergency outage image uploaded by stakeholder during new request
	/*@Query(value=ForcedAndEmergencyQueries.downloadEmergencyOutageImage, nativeQuery=true)
	byte[] downloadEmergencyOutageImageRepo(@Param("request_id") Integer emergencyRequestId, @Param("outage_type") int
	outage_type, @Param("maxFileId") int maxFileId);*/
	
	//Issue outage code against the selected request
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.createEmergencyOutageCode, nativeQuery=true)
	int createEmergencyOutageCodeRepo
	(@Param("emergency_request_id") Integer emergency_request_id, @Param("cb_outage_code") String cb_outage_code,
	@Param("utility_remarks") String opRemarks, @Param("otherLDCCodes") String otherLDCCodes, @Param("outageTag") String
	outageTag, @Param("outageTagId") int outageTagId);
	
	//Get outage code issue time
	@Query(value="select cb_outage_code_issue_time from gridindia.emergency_outage_requests\r\n"
			+ "where emergency_request_id=:emergency_request_id", nativeQuery=true)
	String getOutageCodeIssueTime(@Param("emergency_request_id") Integer emergency_request_id);
	
	//Get element id and type for mails
	@Query(value="select element_id, element_type from gridindia.emergency_outage_requests\r\n"
			+ "where emergency_request_id=:emergency_request_id", nativeQuery=true)
	GetElementIDTypeForConsentDTO elementIdAndTypeForMailsRepo(@Param("emergency_request_id") Integer emergency_request_id);
	
	//Get list of email address of associated users
	@Query(value=ForcedAndEmergencyQueries.sqlGetEmailOfAssociatedUsers, nativeQuery=true)
	List<String> getEmailOfAssociatedUsersRepo(@Param("emergency_request_id") Integer emergency_request_id);
	
	//Get Denied Emergency Outage Requests
	/*@Query(value=ForcedAndEmergencyQueries.getDeniedEmergencyOutageRequests, nativeQuery=true)
	List<EmergencyOutageRequests> getDeniedEmergencyOutageRequestsRepo();*/
	
	//Deny outage
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.denyEmergencyOutageCodeRequest, nativeQuery=true)
	int denyEmergencyOutageCodeRequestRepo(@Param("emergency_request_denied_remarks") String
	emergency_request_denied_remarks, @Param("emergency_request_id") Integer emergency_request_id);
	
	//Get element type from emergency request ID for fetching userId and username for asking consent
	@Query(value=ForcedAndEmergencyQueries.getElementTypeFromEmergencyReqId, nativeQuery=true)
	String getElementTypeFromEmergencyReqIdRepo(@Param("emergencyReqId") Integer emergencyReqId);
	
	//Get element name from emergency request ID for fetching userId and username for asking consent
	@Query(value=ForcedAndEmergencyQueries.getElementNameFromEmergencyReqId, nativeQuery=true)
	String getElementNameFromEmergencyReqIdRepo(@Param("emergencyReqId") Integer emergencyReqId);
	
	//Get the list of users who are associated with the owner of the currently logged-in user
	/*@Query(value=ForcedAndEmergencyQueries.sqlFetchConsentEntities, nativeQuery=true)
	List<GetConsentEntitiesDTO> fetchConsentEntitiesRepo(@Param("userId") int userId);*/
	
	//Get element id and element type for fetching usernames for asking consent
	
	/*@Query(value=ForcedAndEmergencyQueries.sqlGetPlannedElementId, nativeQuery=true)
	GetElementIDTypeForConsentDTO getPlannedElementIdRepo(@Param("shutdown_request_id") Integer shutdown_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetEmergencyElementId, nativeQuery=true)
	GetElementIDTypeForConsentDTO getEmergencyElementId(@Param("emergency_request_id") Integer emergency_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetForcedElementId, nativeQuery=true)
	GetElementIDTypeForConsentDTO getForcedElementId(@Param("forced_request_id") Integer forced_request_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlElementTripEventElementId, nativeQuery=true)
	GetElementIDTypeForConsentDTO getTrippingElementId(@Param("element_trip_event_id") Integer element_trip_event_id);
	
	@Query(value=ForcedAndEmergencyQueries.sqlOpportunityElementId, nativeQuery=true)
	GetElementIDTypeForConsentDTO getopportunityElementId(@Param("opportunity_request_id") Integer opportunity_request_id);*/
	
	//Get requester id from emergency request id
	@Query(value=ForcedAndEmergencyQueries.sqlGetRequesterIdFromEmergencyRequestId, nativeQuery=true)
	int getRequesterIdFromEmergencyRequestIdRepo(@Param("emergencyReqId") Integer emergencyReqId);
	
	//Get list of user ID's for asking consent for ac_transmission_line_circuit
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageATLC, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForEmergencyOutageATLCRepo(@Param("line_circuit_name")
	String elementName);
	
	//Get list of user ID's for asking consent for bay
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageBay, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForEmergencyOutageBayRepo(@Param("bay_name") String
	elementName);
	
	//Get list of user ID's for asking consent for bus
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageBus, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForEmergencyOutageBusRepo(@Param("bus_name") String
	elementName);
	
	//Get list of user ID's for asking consent for bus_reactor
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageBR, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForEmergencyOutageBRRepo(@Param("reactor_name") String
	elementName);
	
	//Get list of user ID's for asking consent for fsc
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageFSC, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForEmergencyOutageFSCRepo(@Param("fsc_name") String
	elementName);
	
	//Get list of user ID's for asking consent for generating_unit
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageGU, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForEmergencyOutageGURepo(@Param("unit_name") String
	elementName);
	
	//Get list of user ID's for asking consent for hvdc_line_circuit
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageHVDCLC, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForEmergencyOutageHVDCLCRepo(@Param("line_circuit_name")
	String elementName);
	
	//Get list of user ID's for asking consent for hvdc_pole
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageHVDCP, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForEmergencyOutageHVDCPRepo(@Param("pole_name") String
	elementName);
	
	//Get list of user ID's for asking consent for line_reactor
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageLR, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForEmergencyOutageLRRepo(@Param("reactor_name") String
	elementName);
	
	//Get list of user ID's for asking consent for tcsc
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageTCSC, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForEmergencyOutageTCSCRepo(@Param("tcsc_name") String
	elementName);
	
	//Get list of user ID's for asking consent for transformer
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageTX, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForEmergencyOutageTXRepo(@Param("transformer_name") String
	elementName);
	
	//Get requester ID for inserting into consent_mapping table
	@Query(value=ForcedAndEmergencyQueries.getRequesterIdForEmergencyConsent, nativeQuery=true)
	int getRequesterIdForEmergencyConsentRepo(@Param("userName") String userName);
	
	//Get cb_request_status_id to identify if consent was asked earlier
	@Query(value=ForcedAndEmergencyQueries.sqlGetRequestStatusBeforeAskingConsent, nativeQuery=true)
	Integer getRequestStatusBeforeAskingConsentRepo(@Param("emergencyRequestId") Integer emergencyRequestId);
	
	//Check if consent was asked during outage
	@Query(value=ForcedAndEmergencyQueries.sqlGetListOfRequestId, nativeQuery=true)
	List<Integer> getListOfRequestIdRepo();
	
	//Insert emergency_req_id, requester ID and user ID's from whom consent is to be taken
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.insertOutageConsentMapping, nativeQuery=true)
	int insertConsentMappingRepo(@Param("emergencyRequestId") Integer emergencyRequestId, @Param("requesterUserId")
	int requesterUserId, @Param("requestedUserId") int requestedUserId);
	
	//Insert operator's comment for asking consent into submitted consent details
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.insertSubmittedConsent, nativeQuery=true)
	int insertSubmittedConsentRepo(@Param("emergencyRequestId") Integer emergencyRequestId,
	@Param("requesterUserId") int requesterUserId, @Param("comment") String comment);
	
	//Insert file for asking consent
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlAddConsentFile, nativeQuery=true)
	int addEmergencyConsentFileRepo(@Param("emergencyRequestId") Integer emergencyRequestId, @Param("consentFile") byte[]
	consentFile, @Param("outageType") int outageType);
	
	//Update cb_request_status_id to consent requested
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.updateEmergencyOutageConsentAsked, nativeQuery=true)
	int updateEmergencyRequestConsentAskedRepo(@Param("emergencyReqId") Integer emergencyReqId);
		
	//Fetch consent comments given by stakeholders
	@Query(value=ForcedAndEmergencyQueries.getConsentComments, nativeQuery=true)
	List<GetConsentCommentsDTO> getConsentCommentsRepo(@Param("emergencyReqId") Integer emergencyReqId);
	
	//Fetch username from userID for consent comment display
	@Query(value=ForcedAndEmergencyQueries.fetchUserNameForConsentDisplay, nativeQuery=true)
	String fetchUserNameForConsentDisplayRepo(@Param("consentCommentUserID") int consentCommentUserID);
	
	//Update emergency outage execution time
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.updateEmergencyOutageCodeExecutionTime, nativeQuery=true)
	int updateEmergencyOutageCodeExecutionTimeRepo(@Param("cb_outage_code_execution_time")
	LocalDateTime cb_outage_code_execution_time, @Param("emergency_request_id") Integer emergency_request_id);
	
	//Get List Of Requests For Updating Outage Execution Time
	/*@Query(value=ForcedAndEmergencyQueries.getListOfRequestsForUpdatingOutageExecutionTime, nativeQuery=true)
	List<EmergencyOutageRequests> getListOfRequestsForUpdatingOutageExecutionTimeRepo();*/
	
	//Get selected request details for updating outage execution time
	/*@Query(value=ForcedAndEmergencyQueries.getSelectedRequestForUpdatingExecutionTime, nativeQuery=true)
	EmergencyOutageRequests getSelectedRequestForUpdatingExecutionTimeRepo(@Param("emergencyReqId") Integer emergencyReqId);*/
	
	//Revival page first table
	@Query(value=ForcedAndEmergencyQueries.sqlFetchAllElementsForRevivalFirstTable, nativeQuery=true)
	List<FetchAllElementsForRevivalDTO> fetchAllElementsForRevivalFirstTableRepo();
	
	//Revival page second table
	@Query(value=ForcedAndEmergencyQueries.sqlFetchAllElementsForRevivalSecondTable, nativeQuery=true)
	List<FetchAllElementsAfterRevivalDTO> fetchAllElementsForRevivalSecondTableRepo();
	
	//Revival page second table date filter
	@Query(value=ForcedAndEmergencyQueries.sqlFetchAllElementsForRevivalSecondTableDates, nativeQuery=true)
	List<FetchAllElementsAfterRevivalDTO> fetchAllElementsForRevivalSecondTableDatesRepo
	(@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);
	
	//Fetch list of emergency revival requests that are pending for consent
	/*@Query(value=ForcedAndEmergencyQueries.sqlElementListEligibleForRevival, nativeQuery=true)
	List<EmergencyOutageRequests> getElementListEligibleForRevivalRepo();*/
	
	//Select one emergency outage record to issue revival code from operator side
	/*@Query(value=ForcedAndEmergencyQueries.sqlDisplaySelectedElementEligibleForRevival, nativeQuery=true)
	EmergencyOutageRequests displaySelectedElementEligibleForRevivalRepo(@Param("emergencyReqId") Integer emergencyReqId);*/
	
	//Get the list of users from whom consent is to be taken
	//public List<Map<Integer, String>> fetchConsentEntitiesForEmergencyOutageElement(Integer emergencyReqId)
	
	//Insert emergency_req_id, requester ID and user ID's from whom consent is to be taken
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.insertRevivalConsentMapping, nativeQuery=true)
	int insertRevivalConsentMappingRepo(@Param("emergencyRequestId") Integer emergencyRequestId,
	@Param("requesterUserId") int requesterUserId, @Param("requestedUserId") int requestedUserId);
	
	//Update cb_request_status_id to consent requested
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.updateEmergencyRevivalConsentAsked, nativeQuery=true)
	int updateEmergencyRevivalConsentAskedRepo(@Param("emergencyReqId") Integer emergencyReqId);
		
	//Fetch consent comments given by stakeholders
	//public List<GetConsentCommentsDTO> getConsentComments(Integer emergencyReqId)
	
	//Deny emergency outage request revival
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlDenyEmergencyReqRevival, nativeQuery=true)
	int denyEmergencyReqRevivalRepo(@Param("emergencyReqId") Integer emergencyReqId);
	
	//Get list of email address of associated stakeholders
	@Query(value="select element_id, element_type from gridindia.emergency_outage_requests where emergency_request_id=:emergencyReqId", nativeQuery=true)
	GetElementIDEntityIDForMailDTO getElementIDEntityIDForMailRepo(@Param("emergencyReqId") Integer emergencyReqId);
	
	//Get list of email address of associated stakeholders
	@Query(value="select distinct ud.user_email_id from user_details ud, cb_owner_user_mapping cm where ud.user_id=cm.cb_user_id and cm.is_active='Y'\r\n"
			+ "and cm.cb_owner_id=:ownerId", nativeQuery=true)
	List<String> getEmailOfAssociatedUsersForRevivalRepo(@Param("ownerId") int ownerId);
	
	//Get revival code issue time
	@Query(value="select cb_revival_code_issue_time from gridindia.emergency_outage_requests\r\n"
			+ "where emergency_request_id=:emergency_request_id", nativeQuery=true)
	String getRevivalCodeIssueTimeRepo(@Param("emergency_request_id") Integer emergency_request_id);
	
	//Issue revival code
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlIssueEmergencyRevivalCode, nativeQuery=true)
	int issueEmergencyRevivalCodeRepo(@Param("emergencyReqId") Integer emergencyReqId, @Param("cbRevivalCode")
	String cbRevivalCode, @Param("otherLDCCodes") String otherLDCCodes);
	
	//Fetch list of emergency outage revival requests eligible for revival code execution time
	/*@Query(value=ForcedAndEmergencyQueries.sqlFetchListEmergencyRevivalExecution, nativeQuery=true)
	List<EmergencyOutageRequests> fetchListEmergencyRevivalExecutionRepo();*/
	
	//Select one revival request from the above list
	/*@Query(value=ForcedAndEmergencyQueries.sqlDisplaySelectedEmergencyForCodeExecution, nativeQuery=true)
	EmergencyOutageRequests displaySelectedEmergencyForCodeExecutionRepo
	(@Param("emergencyReqId") Integer emergencyReqId);*/
	
	//Update revival code execution time as and when required
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateRevivalExecutionTime, nativeQuery=true)
	int updateRevivalExecutionTimeRepo(@Param("emergencyReqId") Integer emergencyReqId,
	@Param("cbRevivalCodeExecutionTime") LocalDateTime cbRevivalCodeExecutionTime);
	
	//Fetch emergency outage code cancellation requests
	/*@Query(value=ForcedAndEmergencyQueries.sqlFetchEmergencyOutageCancelReq, nativeQuery=true)
	List<EmergencyOutageRequests> fetchEmergencyOutageCancelReqRepo();*/
	
	//Select one request to approve cancellation
	@Query(value=ForcedAndEmergencyQueries.sqlSelectReqApproveEmergencyOutageCancel, nativeQuery=true)
	EmergencyOutageRequests selectReqApproveEmergencyOutageCancelRepo(@Param("emergencyReqId") Integer emergencyReqId);
	
	//Approve emergency outage cancellation request
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlApproveEmergencyOutageCancel, nativeQuery=true)
	int approveEmergencyOutageCancelRepo(@Param("emergencyReqId") Integer emergencyReqId);
	
	//Get the emergency record whose revival code is cancelled
	@Query(value=ForcedAndEmergencyQueries.sqlFetchEmergencyRecordAfterRevivalCancel, nativeQuery=true)
	FetchEmergencyRecordAfterRevivalCancelDTO fetchEmergencyRecordAfterRevivalCancelRepo(@Param("emergencyReqId")
	Integer emergencyReqId);
	
	//Update requester id, requester name, outage tag id and outage tag if null
	/*@Modifying
	@Transactional
	@Query(value="update emergency_outage_requests\r\n"
			+ "set\r\n"
			+ "outage_tag_id=:outage_tag_id,\r\n"
			+ "outage_tag=:outage_tag,\r\n"
			+ "requester_id=:requester_id,\r\n"
			+ "requester_name=:requester_name\r\n"
			+ "where\r\n"
			+ "emergency_request_id=:emergency_request_id", nativeQuery=true)
	int updateRequesterAndTagRepo
	(
			@Param("outage_tag_id") int outage_tag_id,
			@Param("outage_tag") String outage_tag,
			@Param("requester_id") int requester_id,
			@Param("requester_name") String requester_name,
			@Param("emergency_request_id") Integer emergency_request_id
	);*/
	
	//Insert the above fetched emergency record to continue with further revival process
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlInsertEmergencyRecordAfterRevivalCancel, nativeQuery=true)
	int insertEmergencyRecordAfterRevivalCancelRepo
	(
			@Param("entity_id") int entity_id, @Param("element_id") int element_id,
			@Param("element_name") String element_name,
			@Param("element_type") String element_type,
			@Param("requester_name") String requester_name,
			@Param("requester_id") int requester_id,
			@Param("start_date") LocalDateTime start_date,
			@Param("end_date") LocalDateTime end_date,
			@Param("requester_remarks") String requester_remarks,
			@Param("cb_outage_code_requested_time") LocalDateTime cb_outage_code_requested_time,
			@Param("cb_outage_code_issue_time") LocalDateTime cb_outage_code_issue_time,
			@Param("cb_outage_code_execution_time") LocalDateTime cb_outage_code_execution_time,
			@Param("cb_request_status_id") int cb_request_status_id,
			@Param("outage_tag") String outage_tag,
			@Param("cb_outage_code") String cb_outage_code,
			@Param("emergency_outage_reason") String emergency_outage_reason,
			@Param("outage_frequency") String outage_frequency,
			@Param("previous_maintenance_date") LocalDateTime previous_maintenance_date,
			@Param("site_officer_name") String site_officer_name,
			@Param("site_officer_phoneno") String site_officer_phoneno,
			@Param("utility_remarks") String utility_remarks,
			@Param("outage_impact_area") String outage_impact_area,
			@Param("cb_outage_updated_oracle_time") LocalDateTime cb_outage_updated_oracle_time,
			@Param("oracle_record_id") Long oracle_record_id,
			@Param("other_ldc_codes") String other_ldc_codes,
			@Param("outage_code_issue_remarks") String outage_code_issue_remarks,
			@Param("outage_tag_id") int outage_tag_id
	);
	
	//Fetch emergency revival code cancellation requests
	/*@Query(value=ForcedAndEmergencyQueries.sqlFetchEmergencyRevivalCancelReq, nativeQuery=true)
	List<EmergencyOutageRequests> fetchEmergencyRevivalCancelReqRepo();*/
	
	//Select one request to approve cancellation
	@Query(value=ForcedAndEmergencyQueries.sqlSelectRequestEmergencyRevivalCancel, nativeQuery=true)
	EmergencyOutageRequests selectRequestEmergencyRevivalCancelRepo(@Param("emergencyReqId") Integer emergencyReqId);
	
	//Approve emergency revival cancellation request
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlApproveEmergencyRevivalCancel, nativeQuery=true)
	int approveEmergencyRevivalCancelRepo(@Param("emergencyReqId") Integer emergencyReqId);
	
	//Failed revival
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlApproveEmergencyRevivalCancel, nativeQuery=true)
	int failedRevivalRepo(@Param("emergencyReqId") Integer emergencyReqId);
	
	//Get region ID from emergency outage requester username
	/*@Query(value=ForcedAndEmergencyQueries.sqlGetRegionIdFromUserDetailsTable, nativeQuery=true)
	int getRegionIdFromUserDetailsTableRepo(@Param("userName") String userName);*/
	
	//Extract the record that is to be pushed to Oracle
	@Query(value=ForcedAndEmergencyQueries.sqlExtractDataToBeFedInOracle, nativeQuery=true)
	PushEmergencyOutageDateTimeToRealTimeOutageTableOutput extractDataToBeFedInOracleRepo(@Param("emergencyRequestId") Integer
	emergencyRequestId);
	
	//Get all remarks for push to oracle outage reason table
	@Query(value="select requester_remarks, emergency_outage_reason, utility_remarks, sldc_remarks,\r\n"
			+ "outage_impact_area, outage_code_issue_remarks, oracle_record_id from gridindia.emergency_outage_requests where\r\n"
			+ "emergency_request_id=:emergency_request_id", nativeQuery=true)
	GetAllRemarksEmergencyDTO getAllRemarksEmergencyRepo(@Param("emergency_request_id") Integer emergencyRequestId);
	
	//update remarks after push to oracle
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateRemarksAfterPTO, nativeQuery=true)
	int updateRemarksAfterPTORepo
	(
			@Param("requester_remarks") String requester_remarks,
			@Param("emergency_outage_reason") String emergency_outage_reason,
			@Param("utility_remarks") String utility_remarks,
			@Param("sldc_remarks") String sldc_remarks,
			@Param("outage_impact_area") String outage_impact_area,
			@Param("outage_code_issue_remarks") String outage_code_issue_remarks,
			@Param("emergency_request_id") Integer emergency_request_id
	);
	
	//Update cb_request_status_id to Outage data pushed to Oracle
	@Query(value=ForcedAndEmergencyQueries.sqlUpdatingPostgresAfterOracleInsertion, nativeQuery=true)
	@Modifying
	@Transactional
	int updatingPostgresAfterOracleInsertionRepo(@Param("oracleRecordId") Long oracleRecordId, @Param("emergencyRequestId")
	Integer emergencyRequestId);
	
	//Fetch revival code execution time to enter into Oracle
	@Query(value=ForcedAndEmergencyQueries.sqlGetRevivalCodeExecutionTimeEmergency, nativeQuery=true)
	LocalDateTime getCbRevivalCodeExecutionTimeRepo(@Param("emergencyRequestId") Integer emergencyRequestId);
	
	// Push revival date & time to Reporting Software Database
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateRevivalDateTimeinPostgresEmergency, nativeQuery=true)
	int updateRevivalDateTimeinPostgres(@Param("emergencyRequestId") Integer emergencyRequestId);
	
	//Get record ID for insertion into Oracle DB
	@Query(value="SELECT nextval('gridindia.oracle_push_sequence')", nativeQuery=true)
	Long extractMaxIdFromOracleRepo();
	
	//Get record ID for revival
	@Query(value=ForcedAndEmergencyQueries.sqlFetchEmergencyOracleId, nativeQuery=true)
	Long fetchEmergencyOracleIdRepo(@Param("emergencyRequestId") Integer emergencyRequestId);
	
	//Update multiple emergency outage execution timings at once
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlMultipleEmergencyOutageExecution, nativeQuery=true)
	int multipleEmergencyOutageExecutionRepo(@Param("inputExecutionTime") LocalDateTime inputExecutionTime,
	@Param("emergencyRequestId") Integer emergencyRequestId);
	
	//Update multiple emergency revival execution timings at once
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlMultipleEmergencyExecutionRevival, nativeQuery=true)
	int multipleEmergencyExecutionRevivalRepo(@Param("inputRevivalExecutionTime") LocalDateTime inputRevivalExecutionTime,
	@Param("emergencyRequestId") Integer emergencyRequestId);
	
	
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.savingemergencyoutagereq, nativeQuery=true)
	int Savingemergencyoutagereq(@Param("entity_id")int entity_id,@Param("element_id")int element_id,@Param("element_name") String element_name,
			@Param("element_type")String element_type,@Param("requester_name")String requester_name,@Param("requester_id") int requester_id,
			@Param("start_date") LocalDateTime start_date,@Param("end_date") LocalDateTime end_date,
			@Param("outage_frequency") String outage_frequency,@Param("requester_remarks")String requester_remarks,
			@Param("emergency_outage_reason") String emergency_outage_reason,@Param("previous_maintenance_date") LocalDateTime previous_maintenance_date,@Param("site_officer_name") String site_officer_name
			,@Param("site_officer_phoneno") String site_officer_phoneno,@Param("utility_remarks") String utility_remarks,
			@Param("sldc_remarks") String sldc_remarks,@Param("outage_impact_area") String outage_impact_area,@Param("outage_tag") String outage_tag,
			@Param("outage_tag_id") int outage_tag_id, @Param("cb_outage_code") String cb_outage_code,@Param("other_ldc_codes") String other_ldc_codes);
	
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.savingemergencyoutagereq1, nativeQuery=true)
	void SavingemergencyDatails(@Param("request_id") int request_id,@Param("eo_image") byte[] eo_image);
	
	//query for list of Transmission Elements out(RM)
	@Query(value=ForcedAndEmergencyQueries.sqlGetCurrentOutTransmissionElements, nativeQuery=true)
	List<DashTransEleOutResultDto> findCurrentTransOutElements();
	
	@Query(value=ForcedAndEmergencyQueries.sqlGetCurrentOutTransmissionLineElements, nativeQuery=true)
	List<DashElementOutViewDetailsDto> getDashTransEleOut();
	
	
		
		//query for list of bay out(RM)
		@Query(value=ForcedAndEmergencyQueries.sqlGetCurrentOutBayElements, nativeQuery=true)
		List<DashElementOutViewDetailsDto> getListCurrentBayOut();
		//query for list of bus out(RM)
		@Query(value=ForcedAndEmergencyQueries.sqlGetCurrentOutBusElements, nativeQuery=true)
		List<DashElementOutViewDetailsDto> getListCurrentBusOut();
		//query for list of bus reactor out(RM)
		@Query(value=ForcedAndEmergencyQueries.sqlGetCurrentOutBusreactorElements, nativeQuery=true)
		List<DashElementOutViewDetailsDto> getListCurrentBusReactorOut();
		//query for list of fsc out(RM)
		@Query(value=ForcedAndEmergencyQueries.sqlGetCurrentOutFscElements, nativeQuery=true)
		List<DashElementOutViewDetailsDto> getListCurrentFscOut();
		//query for list of hvdc line circuit out(RM)
		@Query(value=ForcedAndEmergencyQueries.sqlGetCurrentOutHvdcLineElements, nativeQuery=true)
		List<DashElementOutViewDetailsDto> getListCurrentHvdcOut();
		//query for list of hvdc pole out(RM)
		@Query(value=ForcedAndEmergencyQueries.sqlGetCurrentOutHvdcPoleElements, nativeQuery=true)
		List<DashElementOutViewDetailsDto> getListCurrentHvdcPoleOut();
		
		//query for list of line reactor out(RM)
		@Query(value=ForcedAndEmergencyQueries.sqlGetCurrentOutLineReactorElements, nativeQuery=true)
		List<DashElementOutViewDetailsDto> getListCurrentLineReactorOut();
		//query for list of tcsc out(RM)
		@Query(value=ForcedAndEmergencyQueries.sqlGetCurrentOutTcscElements, nativeQuery=true)
		List<DashElementOutViewDetailsDto> getListCurrentTcscOut();
		
		//query for list of Transformer out(RM)
		@Query(value=ForcedAndEmergencyQueries.sqlGetCurrentOutTransformerElements, nativeQuery=true)
		List<DashElementOutViewDetailsDto> getListCurrentTransformerOut();
	
	//query for list of gen units out(RM)
	@Query(value=ForcedAndEmergencyQueries.sqlGetCurrentOutGenUnitElements, nativeQuery=true)
	List<DashTransEleOutResultDto> findCurrentGenUnitOutElements();
	
	//query for list of lines out in non-auto(rm)
	@Query(value=ForcedAndEmergencyQueries.sqlGetCurrentLinesOutInNonAutoMode, nativeQuery=true)
	List<ListOfLinesInNonAutoDto> findCurrentLinesOutInNonAuto();
	
	//query for list of codes whose execution is still pending(RM)
	@Query(value=ForcedAndEmergencyQueries.sqlCodesPendingForExecution, nativeQuery=true)
	List<ListOfCodesWithoutExeTimeEntryDto> findCodesExecutionPending();
	
	//Query for List of codes availed today but not revived yet(RM)
	@Query(value=ForcedAndEmergencyQueries.sqlCodesAvailedTodayPendingRevival, nativeQuery=true)
	List<ListOfCodesWithoutExeTimeEntryDto> findListOfCodesAvailedYetToRevive();
	
	
}
