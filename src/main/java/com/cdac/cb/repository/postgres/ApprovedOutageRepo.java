package com.cdac.cb.repository.postgres;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.oracle.ExtractElementTypeElementNameDto;
import com.cdac.cb.dto.oracle.IntermediateDto;
import com.cdac.cb.dto.oracle.PushOutageDateTimeToRealTimeOutageTableOutput;
import com.cdac.cb.dto.oracle.PushRevivalDateAndTimeToReportingSoftwareDatabaseOutputDto;
import com.cdac.cb.dto.postgres.ConsolidatedRevivalRequestsViewDto;
import com.cdac.cb.dto.postgres.CreateRevivalOutageCodeDto;
import com.cdac.cb.dto.postgres.FetchPlannedOutageDTO;
import com.cdac.cb.dto.postgres.ForListOfSubmittedConsentDetailsDto;
import com.cdac.cb.dto.postgres.GetDetailsOfApprovedRowAfterOutageCancelDTO;
import com.cdac.cb.dto.postgres.GetDetailsOfApprovedRowAfterRevivalCancelDTO;
import com.cdac.cb.dto.postgres.GridCodeDigitsDto;
import com.cdac.cb.dto.postgres.HistoryOfCancelledOutageRequestDto;
import com.cdac.cb.dto.postgres.HistoryOfCancelledRevivalRequestDto;
import com.cdac.cb.dto.postgres.InsertApprovedOutageCopyBeforeEndDateDTO;
import com.cdac.cb.dto.postgres.IssuedOutageCodesForPushToOracleOutputDto;
import com.cdac.cb.dto.postgres.IssuedOutageCodesResponseDto;
import com.cdac.cb.dto.postgres.ListOfRequestedForOutageCodeCancellationDto;
import com.cdac.cb.dto.postgres.ListOfRequestedForRevivalCodeCancellationDto;
import com.cdac.cb.dto.postgres.MonthlyCodeDistributionDTO;
import com.cdac.cb.dto.postgres.NotificationDto;
import com.cdac.cb.dto.postgres.RegionalSummaryReportDto;
import com.cdac.cb.dto.postgres.RequestForConsentRequestDto;
import com.cdac.cb.dto.postgres.ShowAllIssuedCodesDto;
import com.cdac.cb.dto.postgres.StatsForApprovedOutageTableDto;
import com.cdac.cb.dto.postgres.StatsForApprovedRevivalTableDto;
import com.cdac.cb.dto.postgres.UserIdDto;
import com.cdac.cb.dto.postgres.ViewAllCancelledCodesDto;
import com.cdac.cb.dto.postgres.ViewBetweenDatesDto;
import com.cdac.cb.dto.postgres.ViewIssuedViolationCodeDto;
import com.cdac.cb.dto.postgres.ViewReceivedRequestsAndAllFunctionalitiesDto;
import com.cdac.cb.dto.postgres.ViewReceivedRequestsForApprovedRevivalCodeGenerationDto;
import com.cdac.cb.dto.postgres.ViewRequestedOutageAndRevivalConsentsDto;
import com.cdac.cb.model.postgres.ApprovedOutageRequests;
import com.cdac.cb.queries.PostgresQueries;

@Repository
public interface ApprovedOutageRepo extends JpaRepository<ApprovedOutageRequests, Integer> {

	//AVK
	//Select approved outage to create a copy if end date is not arrived
	@Query(value="select id, entity_id, element_id, element_name, elementtype, reason_id, reason, shutdowntype, shut_down_type_id, shutdown_tag,\n"
			+ "shutdown_tag_id, occ_name, requester_name, requester_id, dailycont, approved_start_date, approved_end_date, requester_remarks, availingstatus, status,\n"
			+ "nldc_approval_status, rldc_remarks, rpc_remarks, nldc_remarks from approved_outage_requests where shutdown_request_id=:shutdown_request_id",
			nativeQuery=true)
	InsertApprovedOutageCopyBeforeEndDateDTO selectApprovedOutageCopyBeforeEndDateRepo(@Param("shutdown_request_id") Integer shutdown_request_id);
	//, cb_request_status_id, rerequest_eligible
	
	//Get end date
	@Query(value="select aor.approved_end_date from approved_outage_requests aor where aor.shutdown_request_id=:shutdown_request_id",
			nativeQuery=true)
	String getApprovedEndDate(@Param("shutdown_request_id") Integer shutdown_request_id);
	
	
	//AVK
	/*Insert the duplicate record for re-requesting approved outage for
	 * the next day if end date has not arrived
	 */
	@Transactional
	@Query(value="INSERT INTO approved_outage_requests (\n"
			+ "    id, entity_id, element_id, element_name, elementtype, reason_id, reason, shutdowntype, shut_down_type_id, shutdown_tag,\n"
			+ "    shutdown_tag_id, occ_name, requester_name, requester_id, dailycont, approved_start_date, approved_end_date, requester_remarks, availingstatus, status,\n"
			+ "    nldc_approval_status, rldc_remarks, rpc_remarks, nldc_remarks, cb_request_status_id, rerequest_eligible\n"
			+ ")\n"
			+ "VALUES (\n"
			+ "    :shutdown_request_id, :entity_id, :element_id, :element_name, :elementtype, :reason_id, :reason, :shutdowntype, :shut_down_type_id, :shutdown_tag,\n"
			+ "    :shutdown_tag_id, :occ_name, :requester_name, :requester_id, :dailycont, :approved_start_date, :approved_end_date, :requester_remarks, :availingstatus, :status,\n"
			+ "    :nldc_approval_status, :rldc_remarks, :rpc_remarks, :nldc_remarks, :cb_request_status_id, :rerequest_eligible\n"
			+ ")\n"
			+ "RETURNING shutdown_request_id", nativeQuery=true)
	Integer insertApprovedOutageCopyBeforeEndDateRepo(@Param("shutdown_request_id") Integer shutdown_request_id,
			@Param("entity_id") Integer entity_id,
			@Param("element_id") Integer element_id,
			@Param("element_name") String element_name,
			@Param("elementtype") String elementtype,
			@Param("reason_id") Integer reason_id,
			@Param("reason") String reason,
			@Param("shutdowntype") String shutdowntype,
			@Param("shut_down_type_id") Integer shut_down_type_id,
			@Param("shutdown_tag") String shutdown_tag,
			@Param("shutdown_tag_id") Integer shutdown_tag_id,
			@Param("occ_name") String occ_name,
			@Param("requester_name") String requester_name,
			@Param("requester_id") String requester_id,
			@Param("dailycont") String dailycont,
			@Param("approved_start_date") LocalDateTime approved_start_date,
			@Param("approved_end_date") LocalDateTime approved_end_date,
			@Param("requester_remarks") String requester_remarks,
			@Param("availingstatus") String availingstatus,
			@Param("status") String status,
			@Param("nldc_approval_status") String nldc_approval_status,
			@Param("rldc_remarks") String rldc_remarks,
			@Param("rpc_remarks") String rpc_remarks,
			@Param("nldc_remarks") String nldc_remarks,
			@Param("cb_request_status_id") Integer cb_request_status_id,
			@Param("rerequest_eligible") Integer rerequest_eligible);
	
	
	
	//AVK
	//Get shutdown type id from the selected approved outage to fetch outage tags from Oracle
	@Query(value="select shut_down_type_id from gridindia.approved_outage_requests where shutdown_request_id=:shutdownRequestId",
			nativeQuery=true)
	int getShutdownTypeId(@Param("shutdownRequestId") Integer shutdownRequestId);
	
	
	//AVK
	//Insert daily approved outages in PostgreSQL approved_outage_requests table
	@Modifying
	@Transactional
	@Query(value=PostgresQueries.insertDailyApprovedOutagesInPGDBRepoQ, nativeQuery=true)
	Integer insertDailyApprovedOutagesInPGDBRepo
	(
			//@Param("ID") Integer ID, AVK
			@Param("SHUTDOWN_REQUEST_ID") Integer SHUTDOWN_REQUEST_ID,
			@Param("ENTITY_ID") Integer ENTITY_ID,
			@Param("ELEMENT_ID") Integer ELEMENT_ID,
			@Param("ELEMENT_NAME") String ELEMENT_NAME,
			@Param("ELEMENTTYPE") String ELEMENTTYPE,
			@Param("REASON_ID") Integer REASON_ID,
			@Param("REASON") String REASON,
			@Param("SHUTDOWNTYPE") String SHUTDOWNTYPE,
			@Param("SHUT_DOWN_TYPE_ID") Integer SHUT_DOWN_TYPE_ID,
			@Param("SHUTDOWN_TAG") String SHUTDOWN_TAG,
			@Param("SHUTDOWN_TAG_ID") Integer SHUTDOWN_TAG_ID,
			@Param("OCC_NAME") String OCC_NAME,
			@Param("REQUESTER_NAME") String REQUESTER_NAME,
			@Param("REQUESTER_ID") String REQUESTER_ID,
			@Param("DAILYCONT") String DAILYCONT,
			@Param("APPROVED_START_DATE") LocalDateTime APPROVED_START_DATE,
			@Param("APPROVED_END_DATE") LocalDateTime APPROVED_END_DATE,
			@Param("REQUESTER_REMARKS") String REQUESTER_REMARKS,
			@Param("AVAILINGSTATUS") String AVAILINGSTATUS,
			@Param("STATUS") String STATUS,
			@Param("NLDC_APPROVAL_STATUS") String NLDC_APPROVAL_STATUS,
			@Param("RLDC_REMARKS") String RLDC_REMARKS,
			@Param("RPC_REMARKS") String RPC_REMARKS,
			@Param("NLDC_REMARKS") String NLDC_REMARKS
		);
	
	// /viewRequestedApprovedOutages
	@Query(value = PostgresQueries.requestedApprovedOutagesListRepoQ, nativeQuery = true)
	List<ApprovedOutageRequests> requestedApprovedOutagesListRepo();

	// /eyeBtnRequestedApprovedOutages
	@Query(value = PostgresQueries.requestedApprovedOutagesListViewRepoQ, nativeQuery = true)
	ApprovedOutageRequests requestedApprovedOutagesListViewRepo(@Param("shutdownRequestId") int shutdownRequestId);

	// historyOfIssuedApprovedOutageCodesRepo
	@Query(value = PostgresQueries.historyOfIssuedApprovedOutageCodesRepoQ, nativeQuery = true)
	List<FetchPlannedOutageDTO> historyOfIssuedApprovedOutageCodesRepo();

	// /deniedApprovedOutagesHistory
	@Query(value = PostgresQueries.deniedApprovedOutagesHistoryRepoQ, nativeQuery = true)
	List<ApprovedOutageRequests> deniedApprovedOutagesHistoryRepo();

	@Query(value = PostgresQueries.viewAllRequestsWithStatusAndGridCodesRepoQ, nativeQuery = true)
	List<ApprovedOutageRequests> viewAllRequestsWithStatusAndGridCodesRepo();
	
	@Query(value = PostgresQueries.showEligibleRequestsForUpdateOutageTimingRepoQ, nativeQuery = true)
	List<ApprovedOutageRequests> showEligibleRequestsForUpdateOutageTimingRepo();

	/*This repo will provide revival requests from stakeholder for emergency, forced, tripping and
	 * approved outages, with status id=11, 12, 13, 14 and 15.
	 * AVK
	 */
	@Query(value = PostgresQueries.viewReceivedRequestsForApprovedRevivalCodeGenerationRepoQ, nativeQuery = true)
	List<ViewReceivedRequestsForApprovedRevivalCodeGenerationDto> viewReceivedRequestsForApprovedRevivalCodeGenerationRepo();

	@Query(value = PostgresQueries.viewButtonForMoreDetailsAboutRequestRepoQ, nativeQuery = true)
	List<ApprovedOutageRequests> viewButtonForMoreDetailsAboutRequestRepo(int shutdownRequestId);

//	@Query(value = PostgresQueries.revivalRequestConsentRemarksOwnerMappingRepoQ, nativeQuery = true)
//	List<ApprovedOutageRequests> revivalRequestConsentRemarksOwnerMappingRepo(int shutdownRequestId);

	
	
	
	
	// Create revival outage code			ss
	// /createRevivalOutageCode
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.createRevivalOutageCodeRepoQ, nativeQuery = true)
	int createRevivalOutageCodeRepo(@Param("cb_revived_code") String cb_revived_code, @Param("other_ldc_codes_revival") String other_ldc_codes_revival, @Param("shutdown_request_id")Integer shutdown_request_id,@Param("operatorsRemark") String operatorsRemark,@Param("username") String username);

	
	
	
	@Query(value = PostgresQueries.viewButtonForMoreDetailsAboutRequestRepoQ, nativeQuery = true)
	List<ApprovedOutageRequests> getApprovedOutageByShutdownRequestId(Integer shutdownRequestId);

	@Query(value = PostgresQueries.historyOfIssuedApprovedRevivalCodesRepoQ, nativeQuery = true)
	List<ApprovedOutageRequests> historyOfIssuedApprovedRevivalCodesRepo();
	
	// created by SA , updated by ss
	// /denyCodeGenerationOfApprovedRevivalRequest
	@Modifying//AVK
	@Transactional//AVK
	@Query(value = PostgresQueries.denyCodeGenerationOfApprovedRevivalRequestRepoQ, nativeQuery = true)
	int  denyCodeGenerationOfApprovedRevivalRequestRepo(@Param("cbRevivalRequestDeniedRemarks") String cbRevivalRequestDeniedRemarks, @Param("shutdownRequestId") int shutdownRequestId);
	//@Param("requesterName") String requesterName
	//AVK

	@Query(value = PostgresQueries.deniedApprovedRevivalHistoryRepoQ, nativeQuery = true)
	List<ApprovedOutageRequests> deniedApprovedRevivalHistoryRepo();

	@Query(value = PostgresQueries.eligibleForMailAlertsForLateRevivalCodeRequestsRepoQ, nativeQuery = true)
	List<ApprovedOutageRequests> eligibleForMailAlertsForLateRevivalCodeRequestsRepo();

	@Query(value = PostgresQueries.showHistoryOfUpdatedOutagesTimingsRepoRepoQ, nativeQuery = true)
	List<ApprovedOutageRequests> showHistoryOfUpdatedOutagesTimingsRepo();

	@Query(value = PostgresQueries.showHistoryOfUpdatedRevivalTimingsRepoQ, nativeQuery = true)
	List<ApprovedOutageRequests> showHistoryOfUpdatedRevivalTimingsRepo();
	
	
	

//	// As per Old Structure now moved to ConsentMapping Table
//	// /insertOutageRequestConsentEntities				ss
//	@Modifying
//	@Transactional
//	@Query(value = PostgresQueries.insertOutageRequestConsentEntitiesRepoQ, nativeQuery = true)
//	void insertOutageRequestConsentEntitiesRepo(@Param("requestId") int requestId, @Param("consentBy") int consentBy);

	
	// /createApprovedOutageCode				ss
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.createApprovedOutageCodeRepoQ, nativeQuery = true)
	int createApprovedOutageCodeRepo(@Param("shutdownRequestId") int shutdownRequestId,
			@Param("cbOutageCode") String cbOutageCode,
			@Param("operatorsRemark") String operatorsRemark,
			@Param("cbOutageTag") String cbOutageTag,
			@Param("cbOutageTagId") int cbOutageTagId,
			@Param("cbOtherLdcCodes") String cbOtherLdcCodes,
			@Param("username") String username);

	
	
	// /denyCodeGenerationOfApprovedOutageRequest		ss
	// permanently denied rerequest = 0
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.denyCodeGenerationOfApprovedOutageRequestRepoQ, nativeQuery = true)
	int denyCodeGenerationOfApprovedOutageRequestRepo
	(
			@Param("shutdown_request_id") Integer shutdown_request_id,
			@Param("cb_outage_request_denied_remarks") String cb_outage_request_denied_remarks
	);

	
	
	// /denyCodeGenerationOfApprovedOutageRequest      ss
	// temporarily denying : rerequest = 1
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.makingEligibleForRequestRepoQ, nativeQuery = true)
	int makingEligibleForRequestRepo(@Param("shutdownRequestId") int shutdownRequestId);
	
	
	
	
	
	//get approved outage code issue time for validation
	@Query(value=PostgresQueries.sqlApprovedOutageIssueTime, nativeQuery=true)
	LocalDateTime approvedOutageIssueTimeRepo(@Param("shutdown_request_id") Integer shutdown_request_id);
	
	
	//  4.2 /reviewAndUpdateOutageExecutionTime				ss
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.reviewAndUpdateOutageExecutionTimeRepoQ, nativeQuery = true)
	int reviewAndUpdateOutageExecutionTimeRepo(@Param("shutdownRequestId") int shutdownRequestId, @Param("cbOutageCodeExecutionTime")  LocalDateTime cbOutageCodeExecutionTime);

	
	
	// /showEligibleRequestsForUpdateRevivalTiming		ss
	@Query(value = PostgresQueries.showEligibleRequestsForUpdateRevivalTimingRepoQ, nativeQuery = true)
	List<ApprovedOutageRequests> showEligibleRequestsForUpdateRevivalTimingRepo();

	
	//get revival code issue time for validation
	@Query(value="select cb_revival_code_issue_time\r\n"
			+ "from gridindia.approved_outage_requests where shutdown_request_id=:shutdown_request_id", nativeQuery=true)
	LocalDateTime getRevivalCodeIssueTime(@Param("shutdown_request_id") Integer shutdown_request_id);
	
	
	// /reviewAndUpdateRevivalExecutionTime			ss
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.reviewAndUpdateRevivalExecutionTimeRepoQ, nativeQuery = true)
	int reviewAndUpdateRevivalExecutionTimeRepo(@Param("shutdownRequestId") int shutdownRequestId, @Param("cbRevivalCodeExecutionTime") LocalDateTime cbRevivalCodeExecutionTime);

	
	
	// /pushOutageDateAndTimeToReportingSoftwareDatabase 		ss
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.pushOutageDateAndTimeToReportingSoftwareDatabaseRepoQ, nativeQuery = true)
	int pushOutageDateAndTimeToReportingSoftwareDatabaseRepo(@Param("shutdownRequestId") int shutdownRequestId);

	
	
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase 		ss
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.pushRevivalDateAndTimeToReportingSoftwareDatabaseRepoQ, nativeQuery = true)
	int pushRevivalDateAndTimeToReportingSoftwareDatabaseRepo(@Param("shutdownRequestId") int shutdownRequestId);

	
	
	
	// Outage Request Consent + Remarks 				ss
	// /insertOutageRequestConsentEntities 				2nd Part status update
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.statusUpdatedAfterInsertionRepoQ, nativeQuery = true)
	int statusUpdatedAfterInsertionRepo(@Param("requestId") int requestId);

	
	
	
	//Revival Request Consent + Remarks			ss
	// /revivalRequestConsentRemarksInsertDetails    2nd Part for status updation
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.updateStatusAfterInsertionOfRevivalRequestServiceRepoQ, nativeQuery = true)
	int updateStatusAfterInsertionOfRevivalRequestServiceRepo(@Param("requestId") int requestId);

	
	
	
	
	
	
	// /associatedOwnersList
	@Query(value = "select *  from gridindia.approved_outage_requests where shutdown_request_id = :requestId", nativeQuery = true)
	ApprovedOutageRequests associatedOwnersR(@Param("requestId") int requestId);

	
	
	
	// For list of submitted consent details 			ss
	// /forListofSubmittedConsentDetails 
	@Query(value = PostgresQueries.forListofSubmittedConsentDetailsRepoQ, nativeQuery = true)
	List<ForListOfSubmittedConsentDetailsDto> forListofSubmittedConsentDetailsRepo();

	
	
	
	// For getting current digit for issuing code 			ss
	// used in grid code generation
	@Query(value = PostgresQueries.getGridCodeDigitsQ, nativeQuery = true)
	Integer getGridCodeDigitsRepo();
	
	
	
 // **********************************************************************  START
	// Push outage date & time to Reporting Software Database
	// /pushOutageDateTimeToRealTimeOutageTable	
	
	
	// oracle to find 'user_id'
	@Query(value = PostgresQueries.getUserIdRepoQ, nativeQuery = true)
	Integer getUserIdRepo(@Param("userName") String userName);
	
	
	// extracting data from approved_outage table 
	@Query(value = PostgresQueries.extractDataToBeFedInOracleRepoQ, nativeQuery = true)
//	List<PushOutageDateTimeToRealTimeOutageTableOutput> extractDataToBeFedInOracleRepo(
	PushOutageDateTimeToRealTimeOutageTableOutput extractDataToBeFedInOracleRepo(
			@Param("shutdownRequestId") int shutdownRequestId);
	

// **********************************************************************  END

	
	
	// Push outage date & time to Reporting Software Database
	// /pushOutageDateTimeToRealTimeOutageTable	
	// oracle to find 'entityId, elementId, cb_outage_code_execution_time(split to form outage date outage time)'
	@Query(value = PostgresQueries.pushOutageDateTimeIntermediateRepoQ, nativeQuery = true)
	IntermediateDto pushOutageDateTimeIntermediateRepo(@Param("shutdownRequestId") int shutdownRequestId);
	
	
	
	
	// /createApprovedOutageCode
	@Query(value = PostgresQueries.getElementNameRepoQ, nativeQuery = true)
	String getElementNameRepo(@Param("shutdownRequestId") int shutdownRequestId);
	
	
	
	// /createApprovedOutageCode
	@Query(value = PostgresQueries.getCbRevivalCodeExecutionTimeRepoQ, nativeQuery = true)
	LocalDateTime getCbRevivalCodeExecutionTimeRepo(@Param("shutdownRequestId") int shutdownRequestId);

	
	
	// Push revival date & time to Reporting Software Database
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.updateRevivalDateTimeinPostgresQ, nativeQuery = true)
	int updateRevivalDateTimeinPostgres(@Param("shutdownRequestId")int shutdownRequestId);

	
	//AVK
	//Cancel approved outage code
	@Modifying
	@Transactional
	@Query(value=PostgresQueries.sqlCancellationOfOutageCode, nativeQuery=true)
	int cancellationOfOutageCodeRepo(@Param("shutdown_request_id") Integer shutdown_request_id);
	
	//AVK
	//Get details of current approved outage row for re-request after revival cancellation
	@Query(value=PostgresQueries.sqlGetDetailsOfApprovedRowAfterOutageCancel, nativeQuery=true)
	GetDetailsOfApprovedRowAfterOutageCancelDTO getDetailsOfApprovedRowAfterOutageCancelRepo
	(
			@Param("shutdown_request_id") Integer shutdown_request_id
	);
	
	//AVK
	//Insert new approved outage row after outage cancellation for re-request
	@Modifying
	@Transactional
	@Query(value=PostgresQueries.sqlInsertNewApprovedRowAfterOutageCancel, nativeQuery=true)
	int insertNewApprovedRowAfterOutageCancelRepo
	(
			//@Param("shutdown_request_id") Integer shutdown_request_id,
			@Param("id") Integer id,
			@Param("entity_id") int entity_id,
			@Param("element_id") int element_id,
			@Param("element_name") String element_name,
			@Param("elementtype") String elementtype,
			@Param("reason_id") Integer reason_id,
			@Param("reason") String reason,
			@Param("shutdowntype") String shutdowntype,
			@Param("shut_down_type_id") Integer shut_down_type_id,
			@Param("shutdown_tag") String shutdown_tag,
			@Param("shutdown_tag_id") Integer shutdown_tag_id,
			@Param("occ_name") String occ_name,
			@Param("requester_name") String requester_name,
			@Param("requester_id") String requester_id,
			@Param("dailycont") String dailycont,
			@Param("approved_start_date") LocalDateTime approved_start_date,
			@Param("approved_end_date") LocalDateTime approved_end_date,
			@Param("requester_remarks") String requester_remarks,
			@Param("availingstatus") String availingstatus,
			@Param("status") String status,
			@Param("nldc_approval_status") String nldc_approval_status,
			@Param("rldc_remarks") String rldc_remarks,
			@Param("rpc_remarks") String rpc_remarks,
			@Param("nldc_remarks") String nldc_remarks,
			@Param("cb_request_status_id") int cb_request_status_id,
			@Param("rerequest_eligible") int rerequest_eligible
	);
	
	//AVK
	//Cancel approved revival code
	@Modifying
	@Transactional
	@Query(value=PostgresQueries.sqlCancellationOfRevival, nativeQuery=true)
	int cancellationOfRevivalCode(@Param("shutdown_request_id") Integer shutdown_request_id);
	
	//AVK
	//Failed revival
	@Modifying
	@Transactional
	@Query(value=PostgresQueries.sqlFailedRevival, nativeQuery=true)
	int failedRevivalRepo(@Param("shutdown_request_id") Integer shutdown_request_id);
	
	//AVK
	//Get details of current approved outage row for re-request after revival cancellation
	@Query(value=PostgresQueries.sqlGetDetailsOfApprovedRowAfterRevivalCancel, nativeQuery=true)
	GetDetailsOfApprovedRowAfterRevivalCancelDTO getDetailsOfApprovedRowAfterOutageRevivalRepo
	(
			@Param("shutdown_request_id") Integer shutdown_request_id
	);
	
	//AVK
	//Insert new approved outage row after revival cancellation for re-request
	@Modifying
	@Transactional
	@Query(value=PostgresQueries.sqlInsertNewApprovedRowAfterRevivalCancel, nativeQuery=true)
	int insertNewApprovedRowAfterRevivalCancelRepo
	(
			//@Param("shutdown_request_id") Integer shutdown_request_id,
			@Param("id") Integer id,
			@Param("entity_id") int entity_id,
			@Param("element_id") int element_id,
			@Param("element_name") String element_name,
			@Param("elementtype") String elementtype,
			@Param("reason_id") Integer reason_id,
			@Param("reason") String reason,
			@Param("shutdowntype") String shutdowntype,
			@Param("shut_down_type_id") Integer shut_down_type_id,
			@Param("shutdown_tag") String shutdown_tag,
			@Param("shutdown_tag_id") Integer shutdown_tag_id,
			@Param("occ_name") String occ_name,
			@Param("requester_name") String requester_name,
			@Param("requester_id") String requester_id,
			@Param("dailycont") String dailycont,
			@Param("approved_start_date") LocalDateTime approved_start_date,
			@Param("approved_end_date") LocalDateTime approved_end_date,
			@Param("requester_remarks") String requester_remarks,
			@Param("availingstatus") String availingstatus,
			@Param("status") String status,
			@Param("nldc_approval_status") String nldc_approval_status,
			@Param("rldc_remarks") String rldc_remarks,
			@Param("rpc_remarks") String rpc_remarks,
			@Param("nldc_remarks") String nldc_remarks,
			@Param("cb_outage_code_requested_time") LocalDateTime cb_outage_code_requested_time,
			@Param("cb_outage_code_execution_time") LocalDateTime cb_outage_code_execution_time,
			@Param("cb_request_status_id") Integer cb_request_status_id,
			@Param("cb_outage_code_issue_time") LocalDateTime cb_outage_code_issue_time,
			@Param("cb_updated_requester_remarks") String cb_updated_requester_remarks,
			@Param("cb_outage_code") String cb_outage_code,
			@Param("cb_is_opportunity_revived") Integer cb_is_opportunity_revived,
			@Param("cb_outage_updated_oracle_time") LocalDateTime cb_outage_updated_oracle_time,
			@Param("cb_operator_last_outage_execution_updated_time")
			LocalDateTime cb_operator_last_outage_execution_updated_time,
			@Param("rerequest_eligible") Integer rerequest_eligible,
			@Param("oracle_record_id") Integer oracle_record_id,
			@Param("cb_outage_updated_oracle") String cb_outage_updated_oracle,
			@Param("operator_outage_remarks") String operator_outage_remarks,
			@Param("cb_other_ldc_codes") String cb_other_ldc_codes,
			@Param("cb_outage_tag") String cb_outage_tag,
			@Param("previously_out") Integer previously_out,
			@Param("outage_code_issued_user") String outage_code_issued_user,
			@Param("cb_outage_tag_id") Integer cb_outage_tag_id
	);
	
	
	
	// cancellation of outage code  			ss
	// /cancellationOfOutageCode
	/*@Modifying
	@Transactional
	@Query(value = PostgresQueries.cancellationOfOutageCodeRepoQ, nativeQuery = true)
	int cancellationOfOutageCodeRepo(@Param("shutdownRequestId") int shutdownRequestId);

	
	
	
	// cancellation of revival code  			ss
	// /cancellationOfRevivalCode
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.cancellationOfRevivalCodeQ, nativeQuery = true)
	int cancellationOfRevivalCode(@Param("shutdownRequestId") int shutdownRequestId);*/

	
	
	// Statistics for Approved Outage Table
	// /statsForApprovedOutageTable
	@Query(value = PostgresQueries.statsForApprovedOutageTableRepoQ, nativeQuery = true)
	StatsForApprovedOutageTableDto statsForApprovedOutageTableRepo();

	
	// Statistics for Approved Revival Table
	// /statsForApprovedRevivalTable
	@Query(value = PostgresQueries.statsForApprovedRevivalTableRepoQ, nativeQuery = true)
	StatsForApprovedRevivalTableDto statsForApprovedRevivalTableRepo();

	
	
	// List of Requested for outage code cancellation
	// /listOfRequestedForOutageCodeCancellation
	@Query(value = PostgresQueries.listOfRequestedForOutageCodeCancellationRepoQ, nativeQuery = true)
	List<ListOfRequestedForOutageCodeCancellationDto> listOfRequestedForOutageCodeCancellationRepo();

	
	// List of Requested for revival code cancellation
	// /listOfRequestedForRevivalCodeCancellation
	@Query(value = PostgresQueries.listOfRequestedForRevivalCodeCancellationRepoQ, nativeQuery = true)
	List<ListOfRequestedForRevivalCodeCancellationDto> listOfRequestedForRevivalCodeCancellationRepo();

	
	
	
	// History of cancelled outage request
	// /historyOfCancelledOutageRequest
	@Query(value = PostgresQueries.historyOfCancelledOutageRequestRepoQ, nativeQuery = true)
	List<HistoryOfCancelledOutageRequestDto> historyOfCancelledOutageRequestRepo();

	
	// History of cancelled Revival request
	// /historyOfCancelledRevivalRequest
	@Query(value = PostgresQueries.historyOfCancelledRevivalRequestRepoQ, nativeQuery = true)
	List<HistoryOfCancelledRevivalRequestDto> historyOfCancelledRevivalRequestRepo();

	
	
	// View received requests and all functionalities
	// /viewReceivedRequestsAndAllFunctionalities
	@Query(value = PostgresQueries.viewReceivedRequestsAndAllFunctionalitiesRepoQ, nativeQuery = true)
	List<ViewReceivedRequestsAndAllFunctionalitiesDto> viewReceivedRequestsAndAllFunctionalitiesRepo();

	
	
	// View requested outage and revival consents
	// /viewRequestedOutageAndRevivalConsents
	@Query(value = PostgresQueries.viewRequestedOutageAndRevivalConsentsRepoQ, nativeQuery = true)
	List<ViewRequestedOutageAndRevivalConsentsDto> viewRequestedOutageAndRevivalConsentsRepo();

	
	
	
	// notification service repo
	// called by websocket
	@Query(value = PostgresQueries.notificationServiceRepoQ, nativeQuery = true)
//	List<String> notificationServiceRepo(@Param("username") String username);
	List<NotificationDto> notificationServiceRepo(@Param("username") String username);
	
	
	
	// extracting userId while login
	// part of jwt login
	@Query(value = PostgresQueries.fetchingUserIdQ, nativeQuery = true)
	UserIdDto fetchingUserId(@Param("username") String username);

	
	
	
	// notification service repo
	// called by websocket
	// updation call
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.notificationUpdateServiceRepoQ, nativeQuery = true)
	int notificationUpdateServiceRepo(@Param("tempMsg") String tempMsg);

	
	
	
	
	
	// Consolidated_revival_requests_view
	// /consolidatedRevivalRequestsView
	@Query(value = PostgresQueries.consolidatedRevivalRequestsViewRepoQ, nativeQuery = true)
	List<ConsolidatedRevivalRequestsViewDto> consolidatedRevivalRequestsViewRepo();
	
	
	
	
	// for extracting email id 
	@Query(value = "select user_email_id  from gridindia.user_details ud \r\n"
			+ "where user_name =:username", nativeQuery = true)
	String extractingEmailIdOfUserRepo(@Param("username") String username);
	
	
	// 4.2.1 - Push outage date & time to Reporting Software Database
	// /pushOutageDateTimeToRealTimeOutageTable
	// extracting regionId
	@Query(value = "select region_id  from gridindia.user_details ud \r\n"
			+ "where user_name =:username", nativeQuery = true)
	int getRegionIdFromUserDetailsTableRepo(@Param("username") String username);

	
	
	
	// 4.2.1 - Push outage date & time to Reporting Software Database
	// /pushOutageDateTimeToRealTimeOutageTable
	// extracting regionId
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.updatingPostgresAfterOracleInsertionRepoQ, nativeQuery = true)
	int updatingPostgresAfterOracleInsertionRepo(@Param("id") long id, @Param("shutdownRequestId") int shutdownRequestId);

	
	
	
	// 4.2.1 - Push outage date & time to Reporting Software Database
	// /pushOutageDateTimeToRealTimeOutageTable	
	// extracting maxId
	// commented line is previous implementation
//	@Query(value = "SELECT max(id)+1 AS max_id FROM REPORTING_WEB_UI_UAT.", nativeQuery = true)
	@Query(value = "SELECT nextval('gridindia.oracle_push_sequence')", nativeQuery = true)
	long extractMaxIdFromOracleRepo();

	
	
	
	
	
	// 4.5 - Push revival date & time to Reporting Software Database
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase
	@Query(value = PostgresQueries.extractDataToBeUpdatedInOracleRepoQ, nativeQuery = true)
	PushRevivalDateAndTimeToReportingSoftwareDatabaseOutputDto extractDataToBeUpdatedInOracleRepo(
			@Param("shutdownRequestId") int shutdownRequestId);

	
	
	
	// 4.5 - Push revival date & time to Reporting Software Database
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase
	// updating approvedOutage Table in postgres
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.updatingPostgresAfterOracleUpdationRepoQ, nativeQuery = true)
	int updatingPostgresAfterOracleUpdationRepo(@Param("id")long id,
			@Param("shutdownRequestId") int shutdownRequestId);

	

	
	// Issued Outage Codes To Push Data to Oracle
	// /issuedOutageCodesForPushToOracle
	@Query(value = PostgresQueries.issuedOutageCodesForPushToOracleRepoQ, nativeQuery = true)
	List<IssuedOutageCodesForPushToOracleOutputDto> issuedOutageCodesForPushToOracleRepo(
			@Param("username") String username);

	
	
	
	
	
	//*****************************************************************************************************
	
	// /multipleOutageExecutionOpr   Outage
    @Modifying
    @Transactional
	@Query(value = "update gridindia.approved_outage_requests \r\n"
			+ "set cb_outage_code_execution_time = :inputExecutionTimeSer,\r\n"
			+ "cb_operator_last_outage_execution_updated_time = current_timestamp\r\n"
			+ "where cb_outage_code_execution_time is not null\r\n"
			+ "and cb_outage_code IS NOT null\r\n"
			+ "and shutdown_request_id = :requestIdSer", nativeQuery = true)
	int multipleOutageExecutionOprRepo(@Param("inputExecutionTimeSer") LocalDateTime inputExecutionTimeSer,
							  @Param("requestIdSer")Integer requestIdSer);

    
    
    
    

	// Operator
	// /multipleExecutionRevivalOpr    Revival
    @Modifying
    @Transactional
	@Query(value = "update gridindia.approved_outage_requests \r\n"
			+ "set cb_revival_code_execution_time = :inputRevivalExecutionTimeSer,\r\n"
			+ "cb_operator_last_outage_revival_updated_time = current_timestamp\r\n"
			+ "where cb_revival_code_execution_time is not null\r\n"
			+ "and cb_revived_code IS NOT null\r\n"
			+ "and shutdown_request_id = :requestIdSer", nativeQuery = true)
	int multipleExecutionRevivalRepo(@Param("inputRevivalExecutionTimeSer") LocalDateTime inputRevivalExecutionTimeSer,
			@Param("requestIdSer") Integer requestIdSer);

	
	
	
	
	
    
    //*****************************************************************************************************
	
	
    
    
    
    
	// 15.1 - View Issued Codes
	// /viewIssuedCodes
    @Query(value = PostgresQueries.issuedOutageCodesRepoQ, nativeQuery = true)
    List<IssuedOutageCodesResponseDto> issuedOutageCodesRepo();

    
    
    
    
	//		/viewIssuedViolationCode
    @Query(value = PostgresQueries.viewIssuedViolationCodeRepoQ, nativeQuery = true)
	List<ViewIssuedViolationCodeDto> viewIssuedViolationCodeRepo();

    
    
	// /getOutageDetailsFor765Above  in Oracle controller
    @Query(value = "select element_name , elementtype  from gridindia.approved_outage_requests aor \r\n"
    		+ "where shutdown_request_id =:shutdownRequestId", nativeQuery = true)
	ExtractElementTypeElementNameDto extractElementTypeElementName(@Param("shutdownRequestId") int shutdownRequestId);

    
    
    
    
    
    
	// get all approved outages of two particular dates
	// /viewBetweenDates
    @Query(value = "select\r\n"
    		+ "    id,\r\n"
    		+ "    shutdown_request_id,\r\n"
    		+ "    entity_id,\r\n"
    		+ "    element_id,\r\n"
    		+ "    element_name,\r\n"
    		+ "    elementtype,\r\n"
    		+ "    reason_id,\r\n"
    		+ "    reason,\r\n"
    		+ "    shutdowntype,\r\n"
    		+ "    shut_down_type_id,\r\n"
    		+ "    shutdown_tag,\r\n"
    		+ "    shutdown_tag_id,\r\n"
    		+ "    occ_name,\r\n"
    		+ "    requester_name,\r\n"
    		+ "    requester_id,\r\n"
    		+ "    dailycont,\r\n"
    		+ "    approved_start_date,\r\n"
    		+ "    approved_end_date,\r\n"
    		+ "    requester_remarks,\r\n"
    		+ "    availingstatus,\r\n"
    		+ "    status,\r\n"
    		+ "    nldc_approval_status,\r\n"
    		+ "    rldc_remarks,\r\n"
    		+ "    rpc_remarks,\r\n"
    		+ "    nldc_remarks,\r\n"
    		+ "    cb_inserted_on,\r\n"
    		+ "    cb_outage_code_requested_time,\r\n"
    		+ "    cb_outage_code_execution_time,\r\n"
    		+ "    cb_request_status_id,\r\n"
    		+ "    cb_outage_code_issue_time,\r\n"
    		+ "    cb_revival_code_requested_time,\r\n"
    		+ "    cb_revival_code_issue_time,\r\n"
    		+ "    cb_revival_code_execution_time,\r\n"
    		+ "    cb_updated_requester_remarks,\r\n"
    		+ "    cb_outage_code,\r\n"
    		+ "    cb_revived_code,\r\n"
    		+ "    cb_is_opportunity_revived,\r\n"
    		+ "    cb_outage_request_denied_remarks,\r\n"
    		+ "    cb_outage_request_denied_time,\r\n"
    		+ "    cb_revival_request_denied_remarks,\r\n"
    		+ "    cb_revival_request_denied_time,\r\n"
    		+ "    cb_outage_updated_oracle,\r\n"
    		+ "    cb_revival_updated_oracle,\r\n"
    		+ "    cb_outage_updated_oracle_time,\r\n"
    		+ "    cb_revival_updated_oracle_time,\r\n"
    		+ "    cb_operator_last_outage_execution_updated_time,\r\n"
    		+ "    cb_operator_last_outage_revival_updated_time,\r\n"
    		+ "    outage_code_cancellation_time,\r\n"
    		+ "    revival_code_cancellation_time,\r\n"
    		+ "    rerequest_eligible \r\n"
    		+ "FROM gridindia.approved_outage_requests\r\n"
    		+ "WHERE DATE(approved_start_date) BETWEEN :firstInputDate AND :secondInputDate\r\n"
    		+ "order by approved_start_date", nativeQuery = true)
	List<ViewBetweenDatesDto> viewBetweenDatesRepo(@Param("firstInputDate") LocalDate firstInputDate,
			@Param("secondInputDate") LocalDate secondInputDate);

    
    
    
    
	//17.1 get all approved outages (all dates full postgres)
	// /getAllApprovedOutages
    @Query(value = "select\r\n"
    		+ "id,\r\n"
    		+ "shutdown_request_id,\r\n"
    		+ "entity_id,\r\n"
    		+ "element_id,\r\n"
    		+ "element_name,\r\n"
    		+ "elementtype,\r\n"
    		+ "reason_id,\r\n"
    		+ "reason,\r\n"
    		+ "shutdowntype,\r\n"
    		+ "shut_down_type_id,\r\n"
    		+ "shutdown_tag,\r\n"
    		+ "shutdown_tag_id,\r\n"
    		+ "occ_name,\r\n"
    		+ "requester_name,\r\n"
    		+ "requester_id,\r\n"
    		+ "dailycont,\r\n"
    		+ "approved_start_date,\r\n"
    		+ "approved_end_date,\r\n"
    		+ "requester_remarks,\r\n"
    		+ "availingstatus,\r\n"
    		+ "status,\r\n"
    		+ "nldc_approval_status,\r\n"
    		+ "rldc_remarks,\r\n"
    		+ "rpc_remarks,\r\n"
    		+ "nldc_remarks,\r\n"
    		+ "cb_inserted_on,\r\n"
    		+ "cb_outage_code_requested_time,\r\n"
    		+ "cb_outage_code_execution_time,\r\n"
    		+ "cb_request_status_id,\r\n"
    		+ "cb_outage_code_issue_time,\r\n"
    		+ "cb_revival_code_requested_time,\r\n"
    		+ "cb_revival_code_issue_time,\r\n"
    		+ "cb_revival_code_execution_time,\r\n"
    		+ "cb_updated_requester_remarks,\r\n"
    		+ "cb_outage_code,\r\n"
    		+ "cb_revived_code,\r\n"
    		+ "cb_is_opportunity_revived,\r\n"
    		+ "cb_outage_request_denied_remarks,\r\n"
    		+ "cb_outage_request_denied_time,\r\n"
    		+ "cb_revival_request_denied_remarks,\r\n"
    		+ "cb_revival_request_denied_time,\r\n"
    		+ "cb_outage_updated_oracle,\r\n"
    		+ "cb_revival_updated_oracle,\r\n"
    		+ "cb_outage_updated_oracle_time,\r\n"
    		+ "cb_revival_updated_oracle_time,\r\n"
    		+ "cb_operator_last_outage_execution_updated_time,\r\n"
    		+ "cb_operator_last_outage_revival_updated_time,\r\n"
    		+ "outage_code_cancellation_time,\r\n"
    		+ "revival_code_cancellation_time,\r\n"
    		+ "rerequest_eligible\r\n"
    		+ "from gridindia.approved_outage_requests\r\n"
    		+ "where date(approved_start_date) <= current_date\r\n"
    		+ "and date(approved_end_date) >= current_date\r\n"
    		+ "and cb_request_status_id in (0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 21)", nativeQuery = true)
    //+ "and cb_request_status_id in (0, 3)", nativeQuery = true)
	List<ViewBetweenDatesDto> getAllApprovedOutagesRepo();
    //status id between 0 and 3
    //date(approved_start_date) = current_date

    
    
    
    @Modifying
    @Transactional
    @Query(value = "insert into gridindia.image_details\r\n"
    		+ "(request_id,eo_image,outage_type)\r\n"
    		+ "values \r\n"
    		+ "(:shutdownRequestId,:outageFile,3)", nativeQuery = true)
	int outageFileUploadRepo(@Param("shutdownRequestId") int shutdownRequestId,@Param("outageFile") byte[] outageFile);

    
    
    @Modifying
    @Transactional
    @Query(value = "insert into gridindia.image_details\r\n"
    		+ "(request_id,eo_image,outage_type)\r\n"
    		+ "values \r\n"
    		+ "(:shutdownRequestId,:revivalFile,4)", nativeQuery = true)
	int revivalFileUploadRepo(@Param("shutdownRequestId") int shutdownRequestId,@Param("revivalFile") byte[] revivalFile);

    
    
    
    
    
	//18.1 get files uploaded while issuing code(Outage/Revival)
	// /getIssuedCodeFile
    @Query(value = "select eo_image from gridindia.image_details id \r\n"
    		+ "where request_id =:shutdownRequestId\r\n"
    		+ "and outage_type  = :outageType", nativeQuery = true)
	byte[] getIssuedCodeFileRepo(@Param("shutdownRequestId") int shutdownRequestId, @Param("outageType") int outageType);

    
    
    
    
	
	//18.2 Extracting outage and revival files for consent
	// /getConsentFile
    @Query(value = "select chat_file from gridindia.consent_file_details\r\n"
    		+ "				where request_id = :shutdownRequestId\r\n"
    		+ "				and chat_id = :chatId", nativeQuery = true)
	byte[] getConsentFileRepo(@Param("shutdownRequestId") int shutdownRequestId,@Param("chatId") int chatId);

    
    
    
    
    
    
    
	//19.1 get all issued codes between two particular dates
	// /viewBetweenDatesInIssuedCodes
    //combined_issued_codes
    //AVK
//    @Query(value = "select outage_category ,other_ldc_codes,request_id,code,issued_time,issued_to,execution_time,element_name,element_type,description,\r\n"
//    		+ "outage_type,code_type,outage_tag,tag,tags,issued_by,cb_request_status_id\r\n"
//    		+ "from gridindia.view_issued_codes_page_date_opr\r\n"
//    		+ "where date(issued_time) between :firstInputDate and :secondInputDate order by issued_time desc", nativeQuery = true)
//	List<IssuedOutageCodesResponseDto> viewBetweenDatesInIssuedCodesRepo(@Param("firstInputDate") LocalDate firstInputDate,
//			@Param("secondInputDate") LocalDate secondInputDate);
    //RM(changed for client requirement  in which if outage type is opportunity,code type will be blank) 
    @Query(value = "select outage_category, other_ldc_codes, request_id, code, issued_time, issued_to, execution_time, element_name, element_type, description, \r\n" +
            "outage_type, CASE WHEN outage_type = 'OPPORTUNITY' THEN NULL ELSE code_type END AS code_type, \r\n" +
            "outage_tag, tag, tags, issued_by, cb_request_status_id \r\n" +
            "from gridindia.view_issued_codes_page_date_opr \r\n" +
            "where date(issued_time) between :firstInputDate and :secondInputDate \r\n" +
            "order by issued_time desc", 
            nativeQuery = true)
    List<IssuedOutageCodesResponseDto> viewBetweenDatesInIssuedCodesRepo(
            @Param("firstInputDate") LocalDate firstInputDate,
            @Param("secondInputDate") LocalDate secondInputDate);
    


    
    
    
    
    
    
    // /login
    @Query(value = "select user_active_status  from gridindia.user_details ud \r\n"
    		+ "where user_name = :userName", nativeQuery = true)
	char extractUserActiveStatus(@Param("userName") String userName);

    
    
    
//	/login
//	reset login_attempt after successful login
	@Modifying
	@Transactional
    @Query(value = "UPDATE gridindia.user_details\r\n"
    		+ "SET login_attempt=5\r\n"
    		+ "WHERE user_name = :userName", nativeQuery = true)
	void resetLoginAttemptAfterSuccessfulLogin(@Param("userName") String userName);

	
	
	
//    /login
    @Query(value = "select login_attempt from gridindia.user_details ud \r\n"
    		+ "where user_name  = :userName", nativeQuery = true)
	int extractLoginAttemptRemaining(@Param("userName") String userName);

    
    
//    /login
//    locking User Account
	@Modifying
	@Transactional
    @Query(value = "UPDATE gridindia.user_details\r\n"
    		+ "SET user_active_status = 'L'\r\n"
    		+ "WHERE user_name = :userName", nativeQuery = true)
	void lockingUserAccountRepo(@Param("userName") String userName);

	
	
	
//	/login
//	updating login attempt
	@Modifying
	@Transactional
    @Query(value = "UPDATE gridindia.user_details\r\n"
    		+ "SET login_attempt=:loginAttemptRemaining\r\n"
    		+ "WHERE user_name = :userName", nativeQuery = true)
	void updatingLoginAttemptRepo(@Param("loginAttemptRemaining") int loginAttemptRemaining,@Param("userName")  String userName);

	
	
//	/createRevivalOutageCode
    @Query(value = "select  requester_name  from gridindia.approved_outage_requests aor \r\n"
    		+ "where shutdown_request_id = :shutdownRequestId", nativeQuery = true)
	String extractRequesterNameFromShutdownRequestId(@Param("shutdownRequestId") int shutdownRequestId);

    
//	/createRevivalOutageCode    
    @Query(value = "select  user_email_id  from gridindia.user_details ud  \r\n"
    		+ "where user_name  = :stName", nativeQuery = true)
	String extractRequesterEmailUsingRequesterName(@Param("stName") String stName);

    
    
    
    
	// view all the cancelled codes
	// /viewAllCancelledCodes
    @Query(value = "select \r\n"
    		+ "id,\r\n"
    		+ "shutdown_request_id,\r\n"
    		+ "entity_id,\r\n"
    		+ "element_id,\r\n"
    		+ "element_name,\r\n"
    		+ "elementtype,\r\n"
    		+ "reason_id,\r\n"
    		+ "reason,\r\n"
    		+ "shutdowntype,\r\n"
    		+ "shut_down_type_id,\r\n"
    		+ "shutdown_tag,\r\n"
    		+ "shutdown_tag_id,\r\n"
    		+ "occ_name,\r\n"
    		+ "requester_name,\r\n"
    		+ "requester_id,\r\n"
    		+ "dailycont,\r\n"
    		+ "approved_start_date,\r\n"
    		+ "approved_end_date,\r\n"
    		+ "requester_remarks,\r\n"
    		+ "availingstatus,\r\n"
    		+ "status,\r\n"
    		+ "nldc_approval_status,\r\n"
    		+ "rldc_remarks,\r\n"
    		+ "rpc_remarks,\r\n"
    		+ "nldc_remarks,\r\n"
    		+ "cb_inserted_on,\r\n"
    		+ "cb_outage_code_requested_time,\r\n"
    		+ "cb_outage_code_execution_time,\r\n"
    		+ "cb_request_status_id,\r\n"
    		+ "cb_outage_code_issue_time,\r\n"
    		+ "cb_revival_code_requested_time,\r\n"
    		+ "cb_revival_code_issue_time,\r\n"
    		+ "cb_revival_code_execution_time,\r\n"
    		+ "cb_updated_requester_remarks,\r\n"
    		+ "cb_outage_code,\r\n"
    		+ "cb_revived_code,\r\n"
    		+ "cb_is_opportunity_revived,\r\n"
    		+ "cb_outage_request_denied_remarks,\r\n"
    		+ "cb_outage_request_denied_time,\r\n"
    		+ "cb_revival_request_denied_remarks,\r\n"
    		+ "cb_revival_request_denied_time,\r\n"
    		+ "cb_outage_updated_oracle_time,\r\n"
    		+ "cb_revival_updated_oracle_time,\r\n"
    		+ "cb_operator_last_outage_execution_updated_time,\r\n"
    		+ "cb_operator_last_outage_revival_updated_time,\r\n"
    		+ "outage_code_cancellation_time,\r\n"
    		+ "revival_code_cancellation_time,\r\n"
    		+ "rerequest_eligible,\r\n"
    		+ "oracle_record_id,\r\n"
    		+ "cb_outage_updated_oracle,\r\n"
    		+ "cb_revival_updated_oracle\r\n"
    		+ "from gridindia.approved_outage_requests aor \r\n"
    		+ "where cb_request_status_id in (7,17)", nativeQuery = true)
	List<ViewAllCancelledCodesDto> viewAllCancelledCodesRepo();

    
    
    
    
    // approved outage request Notification
    @Query(value = "select shutdown_request_id  \r\n"
    		+ "from gridindia.approved_outage_requests aor \r\n"
    		+ "where cb_request_status_id  = 1", nativeQuery = true)
	List<Integer> approvedOutageRequestNotificationRepo();

    
    
    
    
    
    
	// show All ISSUED CODES
	// /showAllIssuedCodes
//    @Query(value = "select outage_category ,other_ldc_codes,request_id,code,issued_time,issued_to,execution_time,element_name,element_type,description,\r\n"
//    		+ "outage_type,code_type,outage_tag,tag,tags,issued_by,cb_request_status_id\r\n"
//    		+ "from gridindia.combined_issued_codes", nativeQuery = true)
//	List<ShowAllIssuedCodesDto> showAllIssuedCodesRepo();
    @Query(value = "select outage_category ,other_ldc_codes,request_id,code,issued_time,issued_to,execution_time,\r\n"
    + "element_name,element_type,description, outage_type, code_type, outage_tag, tag, tags, issued_by,\r\n"
    + "cb_request_status_id from combined_issue_code_in_process order by issued_time desc", nativeQuery = true)
	List<ShowAllIssuedCodesDto> showAllIssuedCodesRepo();

    
    
    // extraction of email-id using shutdownRequestId
	// /createApprovedOutageCode
    @Query(value = "select user_email_id  \r\n"
    		+ "from user_details ud \r\n"
    		+ "inner join cb_requester_user_mapping \r\n"
    		+ "on user_name=cb_user_name \r\n"
    		+ "where oracle_requester_name in (select  requester_name \r\n"
    		+ "from approved_outage_requests aor \r\n"
    		+ "where shutdown_request_id = :shutdownRequestId)", nativeQuery = true)
	ArrayList<String> extractEmailIdFromShutdownRequestId(@Param("shutdownRequestId") int shutdownRequestId);
    
    //Get revival code issue time to send into mail
    @Query(value="select cb_revival_code_issue_time from gridindia.approved_outage_requests\r\n"
    		+ "where shutdown_request_id=:shutdown_request_id", nativeQuery=true)
    String getRevivalCodeIssueTimeForMail(@Param("shutdown_request_id") Integer shutdown_request_id);
    
  //Get outage code issue time to send into mail
    @Query(value="select cb_outage_code_issue_time from gridindia.approved_outage_requests\r\n"
    		+ "where shutdown_request_id=:shutdown_request_id", nativeQuery=true)
    String getOutageCodeIssueTimeForMail(@Param("shutdown_request_id") Integer shutdown_request_id);
    
    
    @Query(value = "select user_email_id  from gridindia.user_details ud \r\n"
    		+ "where user_id in :requestedUserId", nativeQuery = true)
	ArrayList<String> extractEmailIdFromUserIds(@Param("requestedUserId") int[] requestedUserId);

    
    
    
//	/login
	@Query(value = "select roleid from gridindia.user_role ur \r\n"
			+ "where userid = :userName", nativeQuery = true)
	List<String> extractUserRolesForAUser(@Param("userName") String userName);

	
	
	// cancel outage code suomoto
	// /cancelOutageCodeSuomoto
	@Modifying
	@Transactional
	@Query(value = "update gridindia.approved_outage_requests \r\n"
			+ "set cb_request_status_id = 7\r\n"
			+ "where cb_request_status_id = 6\r\n"
			+ "and cb_outage_code_issue_time is not null\r\n"
			+ "and cb_outage_code_execution_time is null\r\n"
			+ "and cb_outage_code is not null\r\n"
			+ "and outage_code_cancellation_time is null \r\n"
			+ "and shutdown_request_id = :shutdownRequestId", nativeQuery = true)
	int cancelOutageCodeSuomotoRepo(@Param("shutdownRequestId") int shutdownRequestId);

	
	
	@Query(value = "select element_name from gridindia.opportunity_outage_requests oor \r\n"
			+ "where opportunity_request_id = :opportunityRequestId", nativeQuery = true)
	String getElementNameFromOppPKRepo(@Param("opportunityRequestId") Integer opportunityRequestId);

	
	
	// /createRevivalOutageCode
	@Query(value = "SELECT COUNT(1)\r\n"
			+ "FROM gridindia.opportunity_outage_requests a\r\n"
			+ "JOIN gridindia.approved_outage_requests b ON b.shutdown_request_id = a.availing_opportunity_request_id\r\n"
			+ "WHERE a.availing_opportunity_request_id = :shutdownRequestId\r\n"
			+ "and  a.cb_request_status_id not in (7, 10, 17, 19)", nativeQuery = true)//AVK
	int checkUnreturnedOpportunitiesCount(@Param("shutdownRequestId") int shutdownRequestId);
    //and  a.cb_request_status_id != 19
    
    // Approved vs Availed histogram query
	

	@Query(value = "SELECT TO_CHAR(cb_inserted_on, 'Month') AS month,\r\n" +
	        "       requester_id AS utility,\r\n" +
	        "       COUNT(*) AS approved_outages,\r\n" +
	        "       COUNT(CASE WHEN cb_outage_code IS NOT NULL THEN 1 END) AS actual_availed\r\n" +
	        "FROM approved_outage_requests\r\n" +
	        "WHERE EXTRACT(MONTH FROM cb_inserted_on) = :monthNumber\r\n" +
	        "  AND requester_id IN (:requesterIds)\r\n" +
	        "GROUP BY TO_CHAR(cb_inserted_on, 'Month'), requester_id\r\n" +
	        "ORDER BY requester_id",
	       nativeQuery = true)
	List<Object[]> getHistogramDataByMonth(@Param("monthNumber") int monthNumber,
	                                       @Param("requesterIds") List<String> requesterIds);



//Query for monthly code distribution (RM)
@Query(
		  value = "SELECT 'Revival Codes' AS code_type, COUNT(*) AS total\r\n" +
				  "FROM (\r\n" +
				  "    SELECT cb_revived_code, cb_inserted_on FROM approved_outage_requests WHERE cb_revived_code IS NOT NULL\r\n" +
				  "    UNION ALL\r\n" +
				  "    SELECT cb_revived_code, cb_inserted_on FROM emergency_outage_requests WHERE cb_revived_code IS NOT NULL\r\n" +
				  "    UNION ALL\r\n" +
				  "    SELECT cb_revived_code, cb_inserted_on FROM forced_outage_requests WHERE cb_revived_code IS NOT NULL\r\n" +
				  "    UNION ALL\r\n" +
				  "    SELECT cb_revived_code, cb_inserted_on FROM element_trip_details WHERE cb_revived_code IS NOT NULL\r\n" +
				  ") revivals\r\n" +
				  "WHERE EXTRACT(MONTH FROM cb_inserted_on) = :monthNumber\r\n" +

				  "UNION ALL\r\n" +

				  "SELECT 'Approved Outage Codes' AS code_type, COUNT(*) AS total\r\n" +
				  "FROM approved_outage_requests\r\n" +
				  "WHERE cb_outage_code IS NOT NULL\r\n" +
				  "  AND EXTRACT(MONTH FROM cb_inserted_on) = :monthNumber\r\n" +

				  "UNION ALL\r\n" +

				  "SELECT 'Emergency Outage' AS code_type, COUNT(*) AS total\r\n" +
				  "FROM (\r\n" +
				  "    SELECT cb_outage_code, cb_inserted_on FROM emergency_outage_requests WHERE cb_outage_code IS NOT NULL\r\n" +
				  ") ef_outages\r\n" +
				  "WHERE EXTRACT(MONTH FROM cb_inserted_on) = :monthNumber\r\n" +

				  "UNION ALL\r\n" +

				  "SELECT 'Forced Outage' AS code_type, COUNT(*) AS total\r\n" +
				  "FROM (\r\n" +
				  "    SELECT cb_outage_code, cb_inserted_on FROM forced_outage_requests WHERE cb_outage_code IS NOT NULL\r\n" +
				  ") ef_outages\r\n" +
				  "WHERE EXTRACT(MONTH FROM cb_inserted_on) = :monthNumber\r\n" +

				  "UNION ALL\r\n" +

				  "SELECT 'Element Codes' AS code_type, COUNT(*) AS total\r\n" +
				  "FROM element_code_requests\r\n" +
				  "WHERE cb_element_code IS NOT NULL\r\n" +
				  "  AND EXTRACT(MONTH FROM cb_inserted_on) = :monthNumber\r\n" +

				  "UNION ALL\r\n" +

				  "SELECT 'Generic Codes' AS code_type, COUNT(*) AS total\r\n" +
				  "FROM generic_code_requests\r\n" +
				  "WHERE cb_generic_code IS NOT NULL\r\n" +
				  "  AND EXTRACT(MONTH FROM cb_inserted_on) = :monthNumber",
		  nativeQuery = true
		)
List<Object[]> fetchMonthlyCodeDistribution(@Param("monthNumber") int monthNumber);

    //query to fetch approved vs actual duration(RM)

@Query(value = 
"SELECT aod.*, " +
	       "CAST((aod.cb_revival_code_execution_time - aod.cb_outage_code_execution_time) AS TEXT) AS actual_duration, " +
	       "CAST((aod.approved_end_date - aod.approved_start_date) AS TEXT) AS approved_duration, " +
	       "CAST(((aod.cb_revival_code_execution_time - aod.cb_outage_code_execution_time) - (aod.approved_end_date - aod.approved_start_date)) AS TEXT) AS delay " +
	       "FROM gridindia.approved_outage_requests aod " +
	       "WHERE aod.approved_start_date >= CAST(:fromDate AS TIMESTAMP) " +
	       "AND aod.approved_end_date <= CAST(:toDate AS TIMESTAMP) " +
	       "AND UPPER(aod.elementtype) IN (:elementTypes) " +
	       "AND aod.requester_id IN (" +
	       "    SELECT oracle_requester_name FROM gridindia.cb_requester_user_mapping WHERE cb_user_name IN (:requesterIds) and is_active='Y') " +
	       "AND aod.cb_outage_code_execution_time IS NOT NULL " +
	       "ORDER BY aod.cb_inserted_on DESC",
nativeQuery = true)
List<Map<String, Object>> findDelayedOutages(
    @Param("fromDate") String fromDate,
    @Param("toDate") String toDate,
    @Param("elementTypes") List<String> elementTypes,
    @Param("requesterIds") List<String> requesterIds
);

//Element availability report(RM)
@Query(value = 
"SELECT \r\n" +
"  combined.element_id,\r\n" +
"  combined.element_name,\r\n" +
"  combined.element_type,\r\n" +
"  combined.requester_id,\r\n" +
"  ROUND(SUM(EXTRACT(EPOCH FROM (combined.cb_revival_code_execution_time - combined.cb_outage_code_execution_time)) / 3600), 2) AS outage_hours,\r\n" +
"  TO_CHAR(\r\n" +
"    ROUND(EXTRACT(EPOCH FROM (CAST(:end_time AS TIMESTAMP) - CAST(:start_time AS TIMESTAMP))) / 3600, 2),\r\n" +
"    'FM9999990.00'\r\n" +
"  ) || ' (' || \r\n" +
"  TO_CHAR(\r\n" +
"    ROUND(EXTRACT(EPOCH FROM (CAST(:end_time AS TIMESTAMP) - CAST(:start_time AS TIMESTAMP))) / 86400, 2),\r\n" +
"    'FM999990.00'\r\n" +
"  ) || ' days)' AS total_period_hours,\r\n" +
"  ROUND(\r\n" +
"    (\r\n" +
"      (\r\n" +
"        EXTRACT(EPOCH FROM (CAST(:end_time AS TIMESTAMP) - CAST(:start_time AS TIMESTAMP))) / 3600 -\r\n" +
"        SUM(EXTRACT(EPOCH FROM (combined.cb_revival_code_execution_time - combined.cb_outage_code_execution_time)) / 3600)\r\n" +
"      ) / (EXTRACT(EPOCH FROM (CAST(:end_time AS TIMESTAMP) - CAST(:start_time AS TIMESTAMP))) / 3600)\r\n" +
"    ) * 100,\r\n" +
"    2\r\n" +
"  ) AS availability_percent\r\n" +
"FROM (\r\n" +
"  SELECT \r\n" +
"    eor.element_id,\r\n" +
"    eor.element_name,\r\n" +
"    eor.element_type,\r\n" +
"    eor.requester_id,\r\n" +
"    eor.cb_outage_code_execution_time,\r\n" +
"    eor.cb_revival_code_execution_time\r\n" +
"  FROM emergency_outage_requests eor\r\n" +
"  WHERE \r\n" +
"    UPPER(eor.element_type) IN (:elementTypes)\r\n" +
"    AND eor.requester_name IN (:requesterIds)\r\n" +
"    AND eor.cb_outage_code_execution_time BETWEEN :start_time AND :end_time\r\n" +
"  UNION ALL\r\n" +
"  SELECT \r\n" +
"    forq.element_id,\r\n" +
"    forq.element_name,\r\n" +
"    forq.element_type,\r\n" +
"    forq.requester_id,\r\n" +
"    forq.cb_outage_code_execution_time,\r\n" +
"    forq.cb_revival_code_execution_time\r\n" +
"  FROM forced_outage_requests forq\r\n" +
"  WHERE \r\n" +
"    forq.element_type IN (:elementTypes)\r\n" +
"    AND forq.requester_name IN (:requesterIds)\r\n" +
"    AND forq.cb_outage_code_execution_time BETWEEN :start_time AND :end_time\r\n" +
"  UNION ALL\r\n" +
"  SELECT \r\n" +
"    aod.element_id,\r\n" +
"    aod.element_name,\r\n" +
"    aod.elementtype AS element_type,\r\n" +
"    aod.shutdown_request_id AS requester_id,\r\n" +
"    aod.cb_outage_code_execution_time,\r\n" +
"    aod.cb_revival_code_execution_time\r\n" +
"  FROM approved_outage_requests aod\r\n" +
"  WHERE \r\n" +
"    UPPER(aod.elementtype) IN (:elementTypes)\r\n" +
"    AND aod.requester_name IN (\r\n" +
"      SELECT oracle_requester_name\r\n" +
"      FROM gridindia.cb_requester_user_mapping\r\n" +
"      WHERE cb_user_name IN (:requesterIds)\r\n" +
"    )\r\n" +
"    AND aod.cb_outage_code_execution_time BETWEEN :start_time AND :end_time\r\n" +
"  UNION ALL\r\n" +
"  SELECT \r\n" +
"    etd.element_id,\r\n" +
"    etd.element_name,\r\n" +
"    etd.element_type AS element_type,\r\n" +
"    etd.element_trip_event_id AS requester_id,\r\n" +
"    NULL AS cb_outage_code_execution_time,\r\n" +
"    etd.cb_revival_code_execution_time\r\n" +
"  FROM element_trip_details etd\r\n" +
"  WHERE \r\n" +
"    UPPER(etd.element_type) IN (:elementTypes)\r\n" +
"    AND etd.user_name IN (:requesterIds)\r\n" +
"    AND etd.cb_revival_code_execution_time BETWEEN :start_time AND :end_time\r\n" +
") AS combined\r\n" +
"GROUP BY \r\n" +
"  combined.element_id,\r\n" +
"  combined.element_name,\r\n" +
"  combined.element_type,\r\n" +
"  combined.requester_id", 
nativeQuery = true
)
List<Map<String,Object>> getElementAvailabilityReport(
  @Param("start_time") Timestamp startTime,
  @Param("end_time") Timestamp endTime,
  @Param("elementTypes") List<String> elementTypes,
  @Param("requesterIds") List<String> requesterIds
);


    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
	
	
	
	
	
	
	
	
	
	
	
	

	

}
