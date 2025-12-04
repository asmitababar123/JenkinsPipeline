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

import com.cdac.cb.dto.postgres.ElementTypeCountDto;
import com.cdac.cb.dto.postgres.FetchElementTypeForcedOutageDTO;
import com.cdac.cb.dto.postgres.FetchGenericCodeReasonDTO;
import com.cdac.cb.dto.postgres.GetAllRequestsToAskConentDTO;
import com.cdac.cb.dto.postgres.GetOwnerUserRegionNameListDTO;
import com.cdac.cb.dto.postgres.GetRemainingOptionalRemarksDTO;
import com.cdac.cb.dto.postgres.IssuedOutageCodesResponseDto;
import com.cdac.cb.dto.postgres.LiveDashboardDto;
import com.cdac.cb.model.postgres.GenericCodeRequests;
import com.cdac.cb.queries.ForcedAndEmergencyQueries;
import com.cdac.cb.websocket.server.handlers.ViewTodaysIssuedCodesOprPageWSDTO;

@Repository
public interface GenericCodeRepo extends JpaRepository<GenericCodeRequests, Integer>
{
	//deny generic code request OP
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlDenyGenericCodeRequest, nativeQuery=true)
	int denyGenericCodeRequestRepo
	(
			@Param("denied_remarks") String denied_remarks,
			@Param("generic_request_id") Integer generic_request_id
	);
	
	//issue generic code against a request OP
	@Transactional
	//@Modifying
	@Query(value=ForcedAndEmergencyQueries.sqlIssueGenericCodeForSTRequest, nativeQuery=true)
	int issueGenericCodeForSTRequestRepo
	(
			@Param("issueby_id") int issueby_id,
			@Param("issueby_name") String issueby_name,
			@Param("cb_generic_code") String cb_generic_code,
			@Param("other_ldc_codes") String other_ldc_codes,
			@Param("cb_opr_remarks") String cb_opr_remarks,
			@Param("generic_request_id") Integer generic_request_id,
			@Param("gr_reason_id") int gr_reason_id
	);
	
	//Fetch username list to whom generic code instruction is to be issued
	@Query(value=ForcedAndEmergencyQueries.sqlFetchGenericCodeStakeholderName, nativeQuery=true)
	List<GetOwnerUserRegionNameListDTO> fetchGenericCodeStakeholderNameRepo();
	
	//Fetch stakeholder username to insert into generic_code_requests
	@Query(value=ForcedAndEmergencyQueries.sqlFetchGenericCodeStakeHolderUsername, nativeQuery=true)
	String fetchGenericCodeStakeHolderUsernameRepo(@Param("userId") int userId);
	
	//Fetch operator userId to insert into generic_code_requests
	@Query(value=ForcedAndEmergencyQueries.sqlFetchGenericCodeOperatorUserId, nativeQuery=true)
	int fetchGenericCodeOperatorUserIdRepo(@Param("userName") String userName);
	
	//Fetch stakeholder userId to find associated owner mails
	@Query(value="select cb_issued_to_id from gridindia.generic_code_requests where generic_request_id=:generic_request_id",
			nativeQuery=true)
	int getGenericCodeRequesterId(@Param("generic_request_id") Integer generic_request_id);
	
	//Fetch stakeholder userId to send on mail
	@Query(value="select element_name from gridindia.generic_code_requests where generic_request_id=:generic_request_id",
			nativeQuery=true)
	String getGenericCodeElementName(@Param("generic_request_id") Integer generic_request_id);
	
	//Get element to find associated owner mails
	@Query(value="select element_id as id, element_type as element_name from gridindia.generic_code_requests\r\n"
			+ "where generic_request_id=:generic_request_id", nativeQuery=true)
	FetchElementTypeForcedOutageDTO getElementIdAndType(@Param("generic_request_id") Integer generic_request_id);
	
	//Fetch reason for which generic code is being issued
	@Query(value=ForcedAndEmergencyQueries.sqlFetchGenericCodeReason, nativeQuery=true)
	List<FetchGenericCodeReasonDTO> fetchGenericCodeReasonRepo();
	
	//Issue new generic code
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlIssueNewGenericCode, nativeQuery=true)
	Integer issueNewGenericCodeRepo(@Param("operatorUserId") int operatorUserId, @Param("operatorUserName") String
	operatorUserName, @Param("stakeholderUserId") int stakeholderUserId, @Param("stakeholderUserName") String
	stakeholderUserName, @Param("gcReasonId") int gcReasonId, @Param("entityId") int entityId, @Param("elementType")
	String elementType, @Param("elementId") int elementId, @Param("elementName") String elementName,
	@Param("cbGenericCode") String cbGenericCode, @Param("operatorRemarks") String operatorRemarks,
	@Param("otherLDCCodes") String otherLDCCodes);
	
	//Add execution time same as issue time if generic code reason is IEGC deviation
	@Modifying
	@Transactional
	@Query(value="update gridindia.generic_code_requests set cb_generic_code_execution_time=CURRENT_TIMESTAMP,\r\n"
	+ "cb_request_status_id=9, cb_updated_oracle='Y' where generic_request_id=:generic_request_id and gr_reason_id=6", nativeQuery=true)
	int updateExecutionTimeAsIssueTime(@Param("generic_request_id") Integer generic_request_id);
	
	//Get generic code issue time
	@Query(value="select cb_generic_code_issue_time from gridindia.generic_code_requests\r\n"
			+ "where generic_request_id=:generic_request_id", nativeQuery=true)
	String getGenericCodeIssueTimeRepo(@Param("generic_request_id") Integer generic_request_id);
	
	
	//Get list of email address of associated users
	@Query(value="SELECT DISTINCT ud.user_email_id\r\n"
			+ "FROM gridindia.user_details ud\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm2 ON ud.user_id = cm2.cb_user_id\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm1 ON cm1.cb_owner_id = cm2.cb_owner_id\r\n"
			+ "JOIN gridindia.generic_code_requests eor ON eor.cb_issued_to_id = cm1.cb_user_id\r\n"
			+ "WHERE cm1.is_active = 'Y' AND eor.generic_request_id = :genericRequestId", nativeQuery=true)
	List<String> getEmailOfAssociatedUsersRepo(@Param("genericRequestId") Integer genericRequestId);
	
	//Upload image
	/*@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUploadGenericFile, nativeQuery=true)
	Integer insertEmergencyOutageImageRepo(@Param("eo_image") byte[] gcFile, @Param("request_id") Integer genericCodeId,
	@Param("outage_type") int outageType);*/
	
	//Update flag file uploaded
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateFlagUploadFile, nativeQuery=true)
	int updateFlagUploadFileRepo(@Param("genericRequestId") Integer genericRequestId);
	
	//First table of generic code requests
	@Query(value=ForcedAndEmergencyQueries.sqlFirstTableGenericRequest, nativeQuery=true)
	List<GenericCodeRequests> firstTableGenericRequestRepo();
	
	//View list of historically issued generic codes
	@Query(value=ForcedAndEmergencyQueries.sqlViewHistoricGenericCodes, nativeQuery=true)
	List<GenericCodeRequests> viewHistoricGenericCodesRepo();
	
	//View list of historically issued generic codes between dates
	@Query(value=ForcedAndEmergencyQueries.sqlViewHistoricGenericCodesBetweenDates, nativeQuery=true)
	List<GenericCodeRequests> viewHistoricGenericCodesBetweenDatesRepo(@Param("fromDate") LocalDate fromDate,
	@Param("toDate") LocalDate toDate);
	
	//View selected generic code entry
	@Query(value=ForcedAndEmergencyQueries.sqlViewSelectedGenericCode, nativeQuery=true)
	GenericCodeRequests viewSelectedGenericCodeRepo(@Param("genericRequestId") Integer genericRequestId);
	
	//Download file
	/*@Query(value=ForcedAndEmergencyQueries.sqlDownloadGCFile, nativeQuery=true)
	byte[] downloadGCFile(@Param("request_id") int genericRequestId, @Param("outage_type") int outage_type);*/
	
	//Update multiple element code execution timings at once
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlMultipleGenericCodeExecutionTime, nativeQuery=true)
	int multipleGenericCodeExecutionTimeRepo(@Param("inputExecutionTime") LocalDateTime inputExecutionTime,
	@Param("genericCodeRequestId") Integer genericCodeRequestId);
	
	//View today's issued codes
	/*@Query(value=ForcedAndEmergencyQueries.sqlViewTodaysIssuedCodes, nativeQuery=true)
	List<IssuedOutageCodesResponseDto> viewTodaysIssuedCodesRepo();*/
	
	//View today's issued codes for WS
	@Query(value=ForcedAndEmergencyQueries.sqlViewTodaysIssuedCodes, nativeQuery=true)
	List<ViewTodaysIssuedCodesOprPageWSDTO> viewTodaysIssuedCodesWSRepo();
	
	//mis-report dashboard api 1 (RM)
	@Query(value=ForcedAndEmergencyQueries.misDashboardWSRepo, nativeQuery=true)
	List<ElementTypeCountDto > misDashboardWSRepo();
	
	//mis-report dashboard api 2 (RM)
	@Query(value= ForcedAndEmergencyQueries.misLiveDashboardWSRepo, nativeQuery=true)
	List<LiveDashboardDto> misLiveDashboardWSRepo();
	
	//View all outage and revival requests eligible for asking consent
	@Query(value=ForcedAndEmergencyQueries.sqlGetAllRequestsToAskConent, nativeQuery=true)
	List<GetAllRequestsToAskConentDTO> getAllRequestsToAskConentRepo();
	
	//Cancel generic code
	@Modifying
	@Transactional
	@Query(value="update generic_code_requests set cb_request_status_id=7, cancel_time=CURRENT_TIMESTAMP\r\n"
			+ "where generic_request_id=:generic_request_id\r\n"
			+ "and cb_request_status_id in (6, 21)", nativeQuery=true)
	int cancelGenericCodeRepo
	(
			@Param("generic_request_id") Integer generic_request_id
			//@Param("cancel_op_remarks") String cancel_op_remarks
	);
	//cancel_op_remarks=:cancel_op_remarks
	
	//Get the list of all the optional remarks entered by ST and OP
	@Query(value=ForcedAndEmergencyQueries.sqlFetchOptionalRemarks, nativeQuery=true)
	List<GetRemainingOptionalRemarksDTO> fetchOptionalRemarksRepo(@Param("request_id") Integer request_id);
	
	//Insert the optional remarks
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlInsertOptionalRemarks, nativeQuery=true)
	int insertOptionalRemarksRepo(@Param("request_id") Integer request_id, @Param("remarks") String remarks,
	@Param("cb_user_id") int cb_user_id, @Param("cb_user_name") String cb_user_name, @Param("status_id") int status_id);
	
	//Get cb_request_status_id
	
	@Query(value="select cb_request_status_id from approved_outage_requests where shutdown_request_id=:shutdown_request_id",
			nativeQuery=true)
	int getPlannedStatusIdOptionalRemarks(@Param("shutdown_request_id") Integer shutdownRequestId);
	
	@Query(value="select cb_request_status_id from opportunity_outage_requests where opportunity_request_id=:opportunity_request_id",
			nativeQuery=true)
	int getOpportunityStatusIdOptionalRemarks(@Param("opportunity_request_id") Integer opportunity_request_id);
	
	@Query(value="select cb_request_status_id from gridindia.emergency_outage_requests\r\n"
			+ "where emergency_request_id=:emergency_outage_request_id", nativeQuery=true)
	int getEmergencyStatusIdOptionalRemarks(@Param("emergency_outage_request_id") Integer emergencyRequestId);
	
	@Query(value="select cb_request_status_id from gridindia.forced_outage_requests where forced_request_id=:forced_request_id",
			nativeQuery=true)
	int getForcedStatusIdOptionalRemarks(@Param("forced_request_id") Integer forcedRequestId);
	
	@Query(value="select cb_request_status_id from gridindia.element_trip_details where element_trip_event_id=:element_trip_event_id",
			nativeQuery=true)
	int getTrippingStatusIdOptionalRemarks(@Param("element_trip_event_id") Integer elementTripEventId);
	
	@Query(value="select cb_request_status_id from gridindia.generic_code_requests where generic_request_id=:generic_request_id",
			nativeQuery=true)
	int getGenericStatusIdOptionalRemarks(@Param("generic_request_id") Integer genericCodeRequestId);
	
	@Query(value="select cb_request_status_id from gridindia.element_code_requests where\r\n"
			+ "element_code_request_id=:element_code_request_id", nativeQuery=true)
	int getElementStatusIdOptionalRemarks(@Param("element_code_request_id") Integer elementCodeRequestId);
	
	//query for ATC Violation message report
	@Query(value = "SELECT uv.cb_issued_to_name, COUNT(*) AS violation_count\r\n" +
            "FROM (\r\n" +
            "    SELECT DISTINCT gcr.cb_issued_to_name, gcr.generic_request_id\r\n" +
            "    FROM gridindia.generic_code_requests gcr\r\n" +
            "    JOIN gridindia.generic_code_reason gcr2 \r\n" +
            "      ON gcr.gr_reason_id = gcr2.generic_reason_id\r\n" +
            "    WHERE gcr2.generic_code_reason = 'ATC Violation'\r\n" +
            "      AND EXTRACT(MONTH FROM gcr.cb_generic_code_issue_time) = :month\r\n" +
            ") AS uv\r\n" +
            "GROUP BY uv.cb_issued_to_name", 
    nativeQuery = true)
List<Object[]> getAtcViolationCountsByMonth(@Param("month") int month);

	
}
