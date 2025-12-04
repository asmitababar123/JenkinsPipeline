package com.cdac.cb.repository.postgres;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.cb.dto.oracle.PushForcedOutageDateTimeToRealTimeOutageTableOutput;
import com.cdac.cb.dto.postgres.FetchElementTypeForcedOutageDTO;
import com.cdac.cb.dto.postgres.FetchForcedOutageForCancelledRevivalDTO;
import com.cdac.cb.dto.postgres.GetAllForcedRemarksDTO;
import com.cdac.cb.dto.postgres.GetConsentEntitiesDTO;
import com.cdac.cb.dto.postgres.GetElementIDEntityIDForMailDTO;
import com.cdac.cb.dto.postgres.GetElementIDTypeForConsentDTO;
import com.cdac.cb.dto.postgres.StatsForForcedRevivalTableDTO;
import com.cdac.cb.model.postgres.ForcedOutageRequests;
import com.cdac.cb.queries.ForcedAndEmergencyQueries;
import com.cdac.cb.websocket.server.handlers.PendingVoltageRegulationRequestsFromStakeholderWSDTO;

@Repository
public interface ForcedOutageRepo extends JpaRepository<ForcedOutageRequests, Integer>
{
	//Forced revival count operator revival requests homepage table
	@Query(value=ForcedAndEmergencyQueries.sqlGetForcedRevivalCount, nativeQuery=true)
	StatsForForcedRevivalTableDTO getForcedRevivalCountRepo();
	
	//Voltage regulation outage requests from stakeholder table
	@Query(value=ForcedAndEmergencyQueries.sqlForcedOutageTable, nativeQuery=true)
	List<ForcedOutageRequests> forcedOutageTableRepo();
	
	//All forced records between dates
	@Query(value=ForcedAndEmergencyQueries.sqlAllForcedRecordsBetweenDates, nativeQuery=true)
	List<ForcedOutageRequests> allForcedRecordsBetweenDatesRepo(@Param("fromDate") LocalDate fromDate,
	@Param("toDate") LocalDate toDate);
	
	//Forced outage view button API
	@Query(value=ForcedAndEmergencyQueries.sqlForcedOutageRequest, nativeQuery=true)
	ForcedOutageRequests forcedOutageRequestRepo(@Param("forcedRequestId") Integer forcedRequestId);
	
	//Voltage regulation requests from stakeholder on operator homepage
	@Query(value=ForcedAndEmergencyQueries.sqlPendingVoltageRegulationFromStakeholder, nativeQuery=true)
	List<ForcedOutageRequests> pendingVoltageRegulationFromStakeholderRepo();
	
	//Voltage regulation requests from stakeholder on operator homepage
	@Query(value=ForcedAndEmergencyQueries.sqlPendingVoltageRegulationFromStakeholder, nativeQuery=true)
	List<PendingVoltageRegulationRequestsFromStakeholderWSDTO> pendingVoltageRegulationFromStakeholderWSRepo();
	
	//Get selected forced outage record for view issued codes page
	/*@Query(value=ForcedAndEmergencyQueries.sqlSelectForcedOutageViewCodes, nativeQuery=true)
	ForcedOutageRequests selectForcedOutageViewCodesRepo(@Param("forcedRequestId") Integer forcedRequestId);*/
	
	//Get forced outage reason
	/*@Query(value=ForcedAndEmergencyQueries.getForcedOutageReason, nativeQuery=true)
	List<String> getForcedOutageReasonRepo();*/
	
	//Get element type list for new code issue
	@Query(value=ForcedAndEmergencyQueries.sqlGetElementTypeList, nativeQuery=true)
	List<FetchElementTypeForcedOutageDTO> getElementTypeListRepo();
		
	//New request for forced outage
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.newRequestForForcedOutage, nativeQuery=true)
	int newRequestForForcedOutageRepo(@Param("reason") String reason, @Param("reasonId") int reasonId, @Param("entityId")
	int entityId, @Param("elementType") String elementType, @Param("elementId") int elementId, @Param("elementName") String
	elementName, @Param("operator_name") String userName, @Param("operator_id") int requesterId, @Param("remarks") String remarks,
	@Param("cbForcedOutageCode") String cbForcedOutageCode, @Param("otherLDCCodes") String otherLDCCodes,
	@Param("stakeholder_name") String stakeholder_name, @Param("stakeholder_id") int stakeholder_id);
	//@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, 
	
	//Get outage code issue time
	@Query(value="select cb_outage_code_issue_time from gridindia.forced_outage_requests\r\n"
			+ "where forced_request_id=:forced_request_id", nativeQuery=true)
	String getOutageCodeIssueTimeRepo(@Param("forced_request_id") Integer forced_request_id);
	
	//Get list of email address of associated stakeholders
	@Query(value="SELECT DISTINCT ud.user_email_id\r\n"
			+ "FROM gridindia.user_details ud\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm2 ON ud.user_id = cm2.cb_user_id\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm1 ON cm1.cb_owner_id = cm2.cb_owner_id\r\n"
			+ "JOIN gridindia.forced_outage_requests arc ON arc.requester_id = cm1.cb_user_id\r\n"
			+ "WHERE cm1.is_active = 'Y'\r\n"
			+ "  AND arc.forced_request_id = :forcedRequestId", nativeQuery=true)
	List<String> getEmailOfAssociatedUsersRepo(@Param("forcedRequestId") Integer forcedRequestId);

	//Fetch reason ID to insert into forced_outage_requests
	/*@Query(value=ForcedAndEmergencyQueries.fetchReasonId, nativeQuery=true)
	int fetchReasonIdRepo(@Param("reason") String reason);*/
	
	//Fetch user ID to insert into forced_outage_requests
	@Query(value=ForcedAndEmergencyQueries.fetchUserId, nativeQuery=true)
	int fetchRequesterIdRepo(@Param("userName") String userName);
	
	//Get list of pending voltage regulation requests from stakeholder
	/*@Query(value=ForcedAndEmergencyQueries.sqlGetVRRequestListFromST, nativeQuery=true)
	List<ForcedOutageRequests> getVRRequestListFromSTRepo();*/
	
	//Get selected pending voltage regulation requests from stakeholder
	/*@Query(value=ForcedAndEmergencyQueries.sqlGetVRSelectedRequestFromST, nativeQuery=true)
	ForcedOutageRequests getVRSelectedRequestFromSTRepo(@Param("forcedRequestId") Integer forcedRequestId);*/
	
	//Create outage code for voltage regulations request from stakeholder
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlCreateOutageCodeForVRFromST, nativeQuery=true)
	Integer createOutageCodeForVRFromSTRepo(@Param("forcedRequestId") Integer forcedRequestId, @Param("cbForcedOutageCode")
	String cbForcedOutageCode, @Param("issueByName") String issueByName, @Param("issueById") int issueById,
	@Param("otherLDCCodes") String otherLDCCodes, @Param("reasonId") int reasonId, @Param("reason") String reason);
	
	//Get element id and type to send mails to associated users
	@Query(value="select element_id, element_type from gridindia.forced_outage_requests where forced_request_id=:forced_request_id",
	nativeQuery=true)
	GetElementIDTypeForConsentDTO elementIdAndTypeForMailsRepo(@Param("forced_request_id") Integer forcedRequestId);
	
	//Deny voltage regulation request from stakeholder
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlDenyVRRequestFromST, nativeQuery=true)
	int denyVRRequestFromSTRepo(@Param("forcedRequestId") Integer forcedRequestId);
		
	//Get List Of Requests For Updating Outage Execution Time
	/*@Query(value=ForcedAndEmergencyQueries.getListOfForcedRequestsForUpdatingOutageExecutionTime, nativeQuery=true)
	List<ForcedOutageRequests> getListOfForcedRequestsForUpdatingOutageExecutionTimeRepo();*/
		
	//Fetch the details of the selected request from the above list
	/*@Query(value=ForcedAndEmergencyQueries.getSelectedForcedRequestForUpdatingExecutionTime, nativeQuery=true)
	ForcedOutageRequests getSelectedForcedRequestForUpdatingExecutionTimeRepo(@Param("forcedRequestId") Integer forcedRequestId);*/
	
	//Update outage execution time for the selected forced request from the list
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.updateForcedOutageCodeExecutionTime, nativeQuery=true)
	int updateForcedOutageCodeExecutionTimeRepo(@Param("cbOutageCodeExecutionTime") LocalDateTime cbOutageCodeExecutionTime,
	@Param("forcedRequestId") Integer forcedRequestId);
	
	//Fetch forced outage requests for revival from stakeholder
	/*@Query(value=ForcedAndEmergencyQueries.sqlForcedReqsEligibleForRevival, nativeQuery=true)
	List<ForcedOutageRequests> getForcedReqsEligibleForRevivalRepo();*/
	
	//Select one request from the above list
	/*@Query(value=ForcedAndEmergencyQueries.sqlDisplaySelectedForcedRequestForRevival, nativeQuery=true)
	ForcedOutageRequests displaySelectedForcedRequestForRevivalRepo(@Param("forcedRequestId") Integer forcedReqId);*/
	
	//Fetch requester id from forced request id
	@Query(value=ForcedAndEmergencyQueries.sqlFetchRequesterIdFromForcedRequestId, nativeQuery=true)
	int fetchRequesterIdFromForcedRequestIdRepo(@Param("forcedRequestId") Integer forcedReqId);
	
	//Get element type from forced request ID
	@Query(value=ForcedAndEmergencyQueries.getElementTypeFromForcedReqId, nativeQuery=true)
	String getElementTypeFromForcedReqIdRepo(@Param("forcedReqId") Integer forcedReqId);
	
	//Get element type from forced request ID
	@Query(value=ForcedAndEmergencyQueries.getElementNameFromForcedReqId, nativeQuery=true)
	String getElementNameFromForcedReqIdRepo(@Param("forcedReqId") Integer forcedReqId);
	
	//Get list of user ID's for asking consent for ac_transmission_line_circuit
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageATLC, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForForcedRevivalATLCRepo(@Param("line_circuit_name") String
	elementName);
	
	//Get list of user ID's for asking consent for bay
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageBay, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForForcedRevivalBayRepo(@Param("bay_name") String elementName);
	
	//Get list of user ID's for asking consent for bus
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageBus, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForForcedRevivalBusRepo(@Param("bus_name") String elementName);
	
	//Get list of user ID's for asking consent for bus_reactor
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageBR, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForForcedRevivalBRRepo(@Param("reactor_name") String
	elementName);
	
	//Get list of user ID's for asking consent for fsc
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageFSC, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForForcedRevivalFSCRepo(@Param("fsc_name") String elementName);
	
	//Get list of user ID's for asking consent for generating_unit
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageGU, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForForcedRevivalGURepo(@Param("unit_name") String elementName);
	
	//Get list of user ID's for asking consent for hvdc_line_circuit
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageHVDCLC, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForForcedRevivalHVDCLCRepo(@Param("line_circuit_name") String
	elementName);
	
	//Get list of user ID's for asking consent for hvdc_pole
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageHVDCP, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForForcedRevivalHVDCPRepo(@Param("pole_name") String
	elementName);
	
	//Get list of user ID's for asking consent for line_reactor
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageLR, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForForcedRevivalLRRepo(@Param("reactor_name") String
	elementName);
	
	//Get list of user ID's for asking consent for tcsc
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageTCSC, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForForcedRevivalTCSCRepo(@Param("tcsc_name") String
	elementName);
	
	//Get list of user ID's for asking consent for transformer
	@Query(value=ForcedAndEmergencyQueries.getConsentEntitiesForEmergencyOutageTX, nativeQuery=true)
	List<GetConsentEntitiesDTO> getConsentEntitiesForForcedRevivalTXRepo(@Param("transformer_name") String
	elementName);
	
	//Get requester ID for inserting into consent_mapping table
	@Query(value=ForcedAndEmergencyQueries.getRequesterIdForEmergencyConsent, nativeQuery=true)
	int getRequesterIdForConsentForcedRepo(@Param("userName") String userName);
	
	//Insert forced_req_id, requester ID and user ID's from whom consent is to be taken
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.insertRevivalConsentMappingForced, nativeQuery=true)
	int insertRevivalConsentMappingForcedRepo(@Param("forcedRequestId") Integer forcedRequestId, @Param("requesterUserId") int
	requesterUserId, @Param("requestedUserId") int requestedUserId);
	
	//Get cb_request_status_id to identify if consent was asked earlier
	@Query(value=ForcedAndEmergencyQueries.sqlGetRequestStatusForConsent, nativeQuery=true)
	Integer getRequestStatusBeforeAskingConsentRepo(@Param("forcedRequestId") Integer forcedRequestId);
	
	//Insert forcedRequestId, requesterUserId and comment from operator
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.insertSubmittedConsent, nativeQuery=true)
	int insertSubmittedConsentRepo(@Param("emergencyRequestId") Integer forcedRequestId, @Param("requesterUserId") int
	requesterUserId, @Param("comment") String comment);
	
	//Insert consent asking file
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlAddConsentFile, nativeQuery=true)
	int addForcedConsentFileRepo(@Param("emergencyRequestId") Integer forcedRequestId, @Param("consentFile") byte[] consentFile,
	@Param("outageType") int outageType);
	
	//Update cb_request_status_id to consent requested
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.updateForcedRevivalConsentAsked, nativeQuery=true)
	int updateForcedRevivalConsentAskedRepo(@Param("forcedReqId") Integer forcedReqId);
	
	//Deny forced outage request revival
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlDenyForcedReqRevival, nativeQuery=true)
	int denyForcedReqRevivalRepo(@Param("forcedReqId") Integer forcedReqId);
	
	//Issue revival code
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlIssueForcedRevivalCode, nativeQuery=true)
	int issueForcedRevivalCodeRepo
	(
			@Param("cbRevivalCode") String cbRevivalCode,
			@Param("forcedReqId") Integer forcedReqId,
			@Param("otherLDCCodes") String otherLDCCodes,
			@Param("issueby_name") String issueby_name,
			@Param("issueby_id") int issueby_id
	);
	
	//Element ID and Element type to get associated owners
	@Query(value="select element_id, element_type from gridindia.forced_outage_requests where forced_request_id=:forcedReqId", nativeQuery=true)
	GetElementIDEntityIDForMailDTO getElementIDEntityIDForMailRepo(@Param("forcedReqId") Integer forcedReqId);
	
	//Get revival code issue time for mail
	@Query(value="select cb_revival_code_issue_time from gridindia.forced_outage_requests\r\n"
			+ "where forced_request_id=:forced_request_id", nativeQuery=true)
	String getRevivalCodeIssueTimeRepo(@Param("forced_request_id") Integer forced_request_id);
	
	//Fetch list of forced outage revival requests eligible for revival code execution time
	/*@Query(value=ForcedAndEmergencyQueries.sqlFetchListForcedRevivalExecution, nativeQuery=true)
	List<ForcedOutageRequests> fetchListForcedRevivalExecutionRepo();*/
	
	//Select one revival request from the above list
	/*@Query(value=ForcedAndEmergencyQueries.sqlDisplaySelectedForcedForCodeExecution, nativeQuery=true)
	ForcedOutageRequests displaySelectedForcedForCodeExecutionRepo(@Param("forcedReqId") Integer forcedReqId);*/
	
	//Update revival code execution time as and when required
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.updateForcedOutageRevivalExecutionTime, nativeQuery=true)
	int updateForcedOutageRevivalExecutionTimeRepo(@Param("cbRevivalCodeExecutionTime") LocalDateTime
	cbRevivalCodeExecutionTime, @Param("forcedReqId") Integer forcedReqId);
	
	//Fetch cancellation requests from stakeholder
	/*@Query(value=ForcedAndEmergencyQueries.sqlFetchCancelForcedReqListFromStakeHolder, nativeQuery=true)
	List<ForcedOutageRequests> fetchCancelForcedReqListFromStakeHolderRepo();*/
	
	//Select one from the above list
	/*@Query(value=ForcedAndEmergencyQueries.sqlSelectCancelForcedReqFromStakeHolder, nativeQuery=true)
	ForcedOutageRequests selectCancelForcedReqFromStakeHolderRepo(@Param("forcedReqId") Integer forcedReqId);*/
	
	//Approve cancellation of outage code
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlApproveForcedOutageCancel, nativeQuery=true)
	int approveForcedOutageCancelRepo(@Param("forcedReqId") Integer forcedReqId);
	
	//Fetch revival cancellation requests from stakeholder
	/*@Query(value=ForcedAndEmergencyQueries.sqlFetchForcedRevivalCancelFromStakeholder, nativeQuery=true)
	List<ForcedOutageRequests> fetchForcedRevivalCancelFromStakeholderRepo();*/
	
	//Select one request from the above list
	/*@Query(value=ForcedAndEmergencyQueries.sqlSelectOneForcedRevivalCancelReqFromSH, nativeQuery=true)
	ForcedOutageRequests selectOneForcedRevivalCancelReqFromSHRepo(@Param("forcedReqId") Integer forcedReqId);*/
	
	//Approve forced revival cancellation
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlApproveForcedRevivalCancel, nativeQuery=true)
	int approveForcedRevivalCancelRepo(@Param("forcedReqId") Integer forcedReqId);
	
	//Failed revival
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlFailedRevivalForced, nativeQuery=true)
	int failedRevivalForcedRepo(@Param("forcedReqId") Integer forcedReqId);
	
	//update requester id, requester name, issue by id and issue by name
	/*@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateSTAndOPNameAndId, nativeQuery=true)
	int updateSTAndOPNameAndIdRepo
	(
			@Param("forced_request_id") Integer forced_request_id,
			@Param("requester_id") int requester_id,
			@Param("requester_name") String requester_name,
			@Param("issueby_id") int issueby_id,
			@Param("issueby_name") String issueby_name,
			@Param("fr_reason_id") int fr_reason_id,
			@Param("forced_reason_name") String forced_reason_name
	);*/
	
	//Get all the outage details to create a new row for revival after revival code is cancelled
	@Query(value=ForcedAndEmergencyQueries.sqlFetchOutageDetailsForNewRevival, nativeQuery=true)
	FetchForcedOutageForCancelledRevivalDTO fetchOutageDetailsForNewRevivalRepo(@Param("forcedReqId") Integer forcedReqId);
	
	//From the above selected forced outage record, create a new one for revival, after revival is cancelled
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlCreateNewForcedOutageRecordForRevival, nativeQuery=true)
	int createNewForcedOutageRecordForRevivalRepo
	(
			@Param("entity_id") int entity_id,
			@Param("element_id") int element_id,
			@Param("element_name") String element_name,
			@Param("element_type") String element_type,
			@Param("issueby_name") String issueby_name,
			@Param("issueby_id") int issueby_id,
			@Param("cb_outage_code_issue_time") LocalDateTime cb_outage_code_issue_time,
			@Param("cb_outage_code_execution_time") LocalDateTime cb_outage_code_execution_time,
			@Param("cb_request_status_id") int cb_request_status_id,
			@Param("cb_outage_code_requested_time") LocalDateTime cb_outage_code_requested_time,
			@Param("cb_outage_code") String cb_outage_code,
			@Param("fr_reason_id") int fr_reason_id,
			@Param("requester_name") String requester_name,
			@Param("requester_id") int requester_id,
			@Param("requester_remarks") String requester_remarks,
			@Param("cb_outage_updated_oracle_time") LocalDateTime cb_outage_updated_oracle_time,
			@Param("oracle_record_id") Long oracle_record_id,
			@Param("stakeholder_vr_reason") String stakeholder_vr_reason,
			@Param("other_ldc_codes_outage") String other_ldc_codes_outage,
			@Param("forced_reason_name") String gorced_reason_name
	);
	
	//Get the data that is to be sent to Oracle
	@Query(value=ForcedAndEmergencyQueries.sqlextractDataToBeFedInOracleForced, nativeQuery=true)
	PushForcedOutageDateTimeToRealTimeOutageTableOutput extractDataToBeFedInOracleRepo(@Param("forcedRequestId")
	Integer forcedRequestId);
	
	//Update cb_request_status_id to Pushed outage data to Oracle
	@Query(value=ForcedAndEmergencyQueries.sqlUpdatingPostgresAfterOracleInsertionForced, nativeQuery=true)
	@Modifying
	@Transactional
	int updatingPostgresAfterOracleInsertionRepo(@Param("oracleRecordId") Long oracleRecordId, @Param("forcedRequestId")
	Integer forcedRequestId);
	
	//Fetch revival code execution time to push to Oracle
	@Query(value=ForcedAndEmergencyQueries.sqlGetRevivalCodeExecutionTimeForced, nativeQuery=true)
	LocalDateTime getCbRevivalCodeExecutionTimeRepo(@Param("forcedReqId") Integer forcedReqId);
	
	// Push revival date & time to Reporting Software Database
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateRevivalDateTimeinPostgresForced, nativeQuery=true)
	int updateRevivalDateTimeinPostgres(@Param("forcedReqId") Integer forcedReqId);
	
	//Get record ID for insertion into Oracle DB
	@Query(value="SELECT nextval('gridindia.oracle_push_sequence')", nativeQuery=true)
	Long extractMaxIdFromOracleRepo();
	
	//Get oracle record ID
	@Query(value=ForcedAndEmergencyQueries.sqlFetchForcedOracleId, nativeQuery=true)
	Long fetchForcedOracleIdRepo(@Param("forcedRequestId") Integer forcedRequestId);
	
	//Get all remarks for push to oracle
	@Query(value="select stakeholder_vr_reason, requester_remarks, oracle_record_id from forced_outage_requests where\r\n"
	+ "forced_request_id=:forced_request_id", nativeQuery=true)
	GetAllForcedRemarksDTO getAllForcedRemarksRepo(@Param("forced_request_id") Integer forcedRequestId);
	
	//Update forced outage remarks
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateForcedRemarks, nativeQuery=true)
	int updateForcedRemarksRepo
	(
			@Param("requester_remarks") String requester_remarks,
			@Param("stakeholder_vr_reason") String stakeholder_vr_reason,
			@Param("forced_request_id") Integer forced_request_id
	);
	
	//Update multiple forced outage execution timings at once
	@Transactional
	@Modifying
	@Query(value=ForcedAndEmergencyQueries.sqlMultipleForcedOutageExecution, nativeQuery=true)
	int multipleForcedOutageExecutionRepo(@Param("inputExecutionTime") LocalDateTime inputExecutionTime, @Param
	("forcedRequestId") Integer forcedRequestId);
	
	//Update multiple forced revival execution timings at once
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlMultipleForcedExecutionRevival, nativeQuery=true)
	int multipleForcedExecutionRevivalRepo(@Param("inputRevivalExecutionTime") LocalDateTime inputRevivalExecutionTime,
	@Param("forcedRequestId") Integer forcedRequestId);
	
	//Fetch cancelled codes for all outages
	/*@Query(value=ForcedAndEmergencyQueries.sqlGetListOfCancelledCodesRepo, nativeQuery=true)
	List<IssuedOutageCodesResponseDto> getListOfCancelledCodesRepo();*/
}
