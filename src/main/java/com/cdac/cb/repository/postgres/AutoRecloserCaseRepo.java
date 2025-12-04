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

import com.cdac.cb.dto.oracle.PushOracleReclosureDTOOutput;
import com.cdac.cb.dto.postgres.FetchElementTypeForcedOutageDTO;
import com.cdac.cb.dto.postgres.GetElementIDTypeForConsentDTO;
import com.cdac.cb.dto.postgres.GetTrippingRemarksDTO;
import com.cdac.cb.model.postgres.AutoRecloserCase;
import com.cdac.cb.queries.ForcedAndEmergencyQueries;

@Repository
public interface AutoRecloserCaseRepo extends JpaRepository<AutoRecloserCase, Integer>
{
	//Get element type list (AC line)
	@Query(value=ForcedAndEmergencyQueries.sqlAutoReclosureElementType, nativeQuery=true)
	List<FetchElementTypeForcedOutageDTO> autoReclosureElementTypeRepo();
	
	//View button API
	@Query(value=ForcedAndEmergencyQueries.sqlGetSelectedReclosureDetails, nativeQuery=true)
	AutoRecloserCase getSelectedReclosureDetailsRepo(@Param("reclosureId") Integer reclosureId);
	
	//Fetch the list of pending element tripping event
	@Query(value=ForcedAndEmergencyQueries.sqlListOfPendingReclosureEvents, nativeQuery=true)
	List<AutoRecloserCase> getListOfPendingReclosureEventsRepo();
	
	//Select one event from the above list
	@Query(value=ForcedAndEmergencyQueries.sqlSelectPendingReclosureEvent, nativeQuery=true)
	AutoRecloserCase selectPendingReclosureEventRepo(@Param("reclosureId") Integer reclosureId);
	
	//Get list of email address of associated stakeholders
	/*@Query(value="SELECT DISTINCT ud.user_email_id\r\n"
			+ "FROM gridindia.user_details ud\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm2 ON ud.user_id = cm2.cb_user_id\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm1 ON cm1.cb_owner_id = cm2.cb_owner_id\r\n"
			+ "JOIN gridindia.auto_recloser_case arc ON arc.stakeholder_id = cm1.cb_user_id\r\n"
			+ "WHERE cm1.is_active = 'Y' AND arc.arc_id = :reclosureId", nativeQuery=true)*/
	
	@Query(value="SELECT DISTINCT ud.user_email_id\r\n"
			+ "FROM user_details ud\r\n"
			+ "JOIN cb_owner_user_mapping cm ON ud.user_id = cm.cb_user_id\r\n"
			+ "WHERE cm.cb_owner_id IN (:ownerList) AND cm.is_active='Y'", nativeQuery=true)
	List<String> getEmailOfAssociatedUsersRepo(@Param("ownerList") List<Integer> ownerList);
	
	//Get mail id of login user
	@Query(value="select ud.user_email_id from user_details ud where ud.user_name =:user_name", nativeQuery=true)
	String getMailLoginUser(@Param("user_name") String user_name);
	
	//Get element name from auto reclosure ID to check if it is already out in Oracle
	@Query(value=ForcedAndEmergencyQueries.sqlGetElementNameFromReclosureId, nativeQuery=true)
	String getElementNameFromReclosureIdRepo(@Param("reclosureId") Integer reclosureId);
	
	//Get element type and element id to get associated owner and CB user mail
	@Query(value="select element_id, element_type from gridindia.auto_recloser_case where arc_id=:reclosureId",
			nativeQuery=true)
	GetElementIDTypeForConsentDTO getElementIdAnTypeForMails(@Param("reclosureId") Integer reclosureId);
	
	//Get stakeholder remarks to push to Oracle
	@Query(value="select stakeholder_remarks from auto_recloser_case where arc_id=:reclosureId", nativeQuery=true)
	String getStRemarks(@Param("reclosureId") Integer reclosureId);
	
	//Approve auto-reclosure event
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlApproveReclosureEvent, nativeQuery=true)
	int approveReclosureEventRepo(@Param("reclosureId") Integer reclosureId, @Param("operatorRemarks") String operatorRemarks,
	@Param("elementTripTime") LocalDateTime elementTripTime, @Param("stakeholder_remarks") String stakeholder_remarks);
	
	//Get operator approved timing to send on mail
	@Query(value="select operator_approved_time from gridindia.auto_recloser_case where arc_id=:arc_id", nativeQuery=true)
	String getReclosureApprovalTime(@Param("arc_id") Integer arc_id);
	
	//History of approved element tripping events
	@Query(value=ForcedAndEmergencyQueries.sqlHistoryOfApprovedReclosureEvents, nativeQuery=true)
	List<AutoRecloserCase> historyOfApprovedReclosureEventsRepo();
	
	//History of approved reclosure events between dates
	@Query(value=ForcedAndEmergencyQueries.sqlHistoryOfApprovedReclosureEventsDates, nativeQuery=true)
	List<AutoRecloserCase> historyOfApprovedReclosureEventsDatesRepo(@Param("fromDate") LocalDate fromDate,
	@Param("toDate") LocalDate toDate);
	
	//Select one event from the above list
	@Query(value=ForcedAndEmergencyQueries.sqlSelectApprovedReclosureEvent, nativeQuery=true)
	AutoRecloserCase selectApprovedReclosureEventRepo(@Param("reclosureId") Integer reclosureId);
	
	//Get operator homepage stats
	/*@Query(value=ForcedAndEmergencyQueries.sqlGetTrippingReclosureStats, nativeQuery=true)
	GetTrippingReclosureStatsDTO getTrippingReclosureStatsRepo();*/
	
	//Extract the record that is to be pushed to Oracle
	@Query(value=ForcedAndEmergencyQueries.sqlFetchAutoReclosureRecordPushToOracle, nativeQuery=true)
	PushOracleReclosureDTOOutput extractDataToBeFedInOracleRepo(@Param("reclosureId") Integer reclosureId);
	
	//Update oracle push time and oracle record id
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateOraclePushTimeAndOracleRecordId, nativeQuery=true)
	int updatingPostgresAfterOracleInsertionRepo(@Param("oracleRecordId") long oracleRecordId, @Param("reclosureId")
	Integer reclosureId);
	
	//@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.Autorecloserquery, nativeQuery=true)
	Integer saveAutoreclosercaseDetails(@Param("entity_id") int entity_id,
			@Param("element_type") String element_type,
			@Param("element_id") int element_id,
			@Param("element_name") String element_name,
			@Param("user_id") int user_id,
			@Param("user_name") String user_name,
			@Param("element_trip_time") LocalDateTime element_trip_time,
			@Param("operator_remarks") String operator_remarks,
			@Param("is_approved") int is_approved);
	
	//Soft-delete duplicate tripping/reclosure requests
	@Modifying
	@Transactional
	@Query(value="update gridindia.auto_recloser_case set is_approved=-1 where arc_id=:request_id and is_approved=0",
	nativeQuery=true)
	int softDeleteReclosureRequest(@Param("request_id") Integer request_id);
	
	@Modifying
	@Transactional
	@Query(value="update gridindia.element_trip_details set cb_request_status_id=-1\r\n"
			+ "where element_trip_event_id=:request_id\r\n"
			+ "and cb_request_status_id in (1, 8)", nativeQuery=true)
	int softDeleteTrippingRequest(@Param("request_id") Integer request_id);
	
	//Get stakeholder_remarks, operator_remarks and oracle_record_id for selected arc_id
	@Query(value=ForcedAndEmergencyQueries.sqlGetRemarks, nativeQuery=true)
	GetTrippingRemarksDTO getReclosureRemarksRepo(@Param("arc_id") Integer arc_id);
	
	//Update other ldc codes outage after code issue
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateRemarks, nativeQuery=true)
	int updateReclosureRemarksRepo
	(
			@Param("stakeholder_remarks") String stakeholder_remarks,
			@Param("operator_remarks") String operator_remarks,
			@Param("arc_id") Integer arc_id
	);
	
	@Modifying
	@Transactional
	@Query(value="update approved_outage_requests set cb_other_ldc_codes=:cb_other_ldc_codes\r\n"
			+ "where shutdown_request_id=:shutdown_request_id and cb_request_status_id in (6, 8)", nativeQuery=true)
	int updateApprovedOutageLDC(@Param("shutdown_request_id") Integer shutdown_request_id,
			@Param("cb_other_ldc_codes") String cb_other_ldc_codes);
	//operator_outage_remarks=:operator_outage_remarks,
	//@Param("operator_outage_remarks") String operator_outage_remarks,
	
	@Modifying
	@Transactional
	@Query(value="update opportunity_outage_requests set other_ldc_codes_outage=:other_ldc_codes_outage\r\n"
			+ "where opportunity_request_id=:opportunity_request_id and cb_request_status_id in (6, 8)", nativeQuery=true)
	int updateOpportunityLDC(@Param("opportunity_request_id") Integer opportunity_request_id,
			@Param("other_ldc_codes_outage") String other_ldc_codes_outage);
	
	@Modifying
	@Transactional
	@Query(value="update emergency_outage_requests set other_ldc_codes=:other_ldc_codes\r\n"
			+ "where emergency_request_id=:emergency_request_id and cb_request_status_id in (6, 8)", nativeQuery=true)
	int updateEmergencyOutageLDC(@Param("emergency_request_id") Integer emergency_request_id,
			@Param("other_ldc_codes") String other_ldc_codes);
	//outage_code_issue_remarks=:outage_code_issue_remarks,
	//@Param("outage_code_issue_remarks") String outage_code_issue_remarks,
	
	@Modifying
	@Transactional
	@Query(value="update forced_outage_requests set other_ldc_codes_outage=:other_ldc_codes_outage\r\n"
			+ "where forced_request_id=:forced_request_id and cb_request_status_id in (6, 8)",
	nativeQuery=true)
	int updateForcedOutageLDC(@Param("forced_request_id") Integer forced_request_id,
			@Param("other_ldc_codes_outage") String other_ldc_codes_outage);
	
	@Modifying
	@Transactional
	@Query(value="update element_code_requests set other_ldc_codes=:other_ldc_codes where\r\n"
			+ "element_code_request_id=:element_code_request_id and cb_request_status_id in (6, 8)", nativeQuery=true)
	int updateElementCodeLDC(@Param("element_code_request_id") Integer element_code_request_id,
			@Param("other_ldc_codes") String other_ldc_codes);
	//operator_remarks=:operator_remarks,
	//@Param("operator_remarks") String operator_remarks,
	
	@Modifying
	@Transactional
	@Query(value="update generic_code_requests set other_ldc_codes=:other_ldc_codes where\r\n"
			+ "generic_request_id=:generic_request_id and cb_request_status_id in (6, 8)", nativeQuery=true)
	int updateGenericCodeLDC(@Param("generic_request_id") Integer generic_request_id,
			@Param("other_ldc_codes") String other_ldc_codes);
	//cb_opr_remarks=:cb_opr_remarks,
	//@Param("cb_opr_remarks") String cb_opr_remarks,
	
	//Update other ldc codes after revival code issue
	
	@Modifying
	@Transactional
	@Query(value="update approved_outage_requests set\r\n"
			+ "other_ldc_codes_revival=:other_ldc_codes_revival where shutdown_request_id=:shutdown_request_id\r\n"
			+ "and cb_request_status_id in (16, 18)", nativeQuery=true)
	int updateApprovedRevivalLDC(@Param("shutdown_request_id") Integer shutdown_request_id,
			@Param("other_ldc_codes_revival") String other_ldc_codes_revival);
	//@Param("operator_revival_remarks") String operator_revival_remarks,
	//operator_revival_remarks=:operator_revival_remarks,
	
	@Modifying
	@Transactional
	@Query(value="update opportunity_outage_requests set other_ldc_codes_revival=:other_ldc_codes_revival where\r\n"
			+ "opportunity_request_id=:opportunity_request_id and cb_request_status_id in (16, 18)", nativeQuery=true)
	int updateOpportunityReturnLDC(@Param("opportunity_request_id") Integer opportunity_request_id,
			@Param("other_ldc_codes_revival") String other_ldc_codes_revival);
	
	@Modifying
	@Transactional
	@Query(value="update emergency_outage_requests set other_ldc_codes_revival=:other_ldc_codes_revival where\r\n"
			+ "emergency_request_id=:emergency_request_id and cb_request_status_id in (16, 18)", nativeQuery=true)
	int updateEmergencyRevivalLDC(@Param("emergency_request_id") Integer emergency_request_id,
			@Param("other_ldc_codes_revival") String other_ldc_codes_revival);
	
	@Modifying
	@Transactional
	@Query(value="update forced_outage_requests set other_ldc_codes_revival=:other_ldc_codes_revival where\r\n"
			+ "forced_request_id=:forced_request_id and cb_request_status_id in (16, 18)", nativeQuery=true)
	int updateForcedRevivalLDC(@Param("forced_request_id") Integer forced_request_id,
			@Param("other_ldc_codes_revival") String other_ldc_codes_revival);
	
	@Modifying
	@Transactional
	@Query(value="update element_trip_details set other_ldc_codes_revival=:other_ldc_codes_revival\r\n"
			+ "where element_trip_event_id=:element_trip_event_id and cb_request_status_id in (16, 18)", nativeQuery=true)
	int updateTrippingRevivalLDC(@Param("element_trip_event_id") Integer element_trip_event_id,
			@Param("other_ldc_codes_revival") String other_ldc_codes_revival);
	//operator_remarks=:operator_remarks,
}
