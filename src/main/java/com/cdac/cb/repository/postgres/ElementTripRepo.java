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

import com.cdac.cb.dto.oracle.PushTrippingOutageToOracleOutput;
import com.cdac.cb.dto.postgres.GetElementIDTypeForConsentDTO;
import com.cdac.cb.dto.postgres.GetTrippingRemarksDTO;
import com.cdac.cb.dto.postgres.StatsForTrippingRevivalTableDTO;
import com.cdac.cb.model.postgres.ElementTripDetails;
import com.cdac.cb.queries.ForcedAndEmergencyQueries;
import com.cdac.cb.websocket.server.handlers.FetchForcedOutageOperatorHomeTableWSDTO;

@Repository
public interface ElementTripRepo extends JpaRepository<ElementTripDetails, Integer>
{
	//Get count of revival pending elements for tripping, along revival consent pending
	@Query(value=ForcedAndEmergencyQueries.sqlGetTrippingRevivalCount, nativeQuery=true)
	StatsForTrippingRevivalTableDTO getTrippingRevivalCountRepo();
	
	//Get list of tripping and reclosure records for operator homepage
	/*@Query(value=ForcedAndEmergencyQueries.sqlForcedOutageOperatorHomepageTable, nativeQuery=true)
	List<FetchForcedOutageOperatorHomeTableDTO> forcedOutageOperatorHomepageTableRepo();*/
	
	//Get list of tripping and reclosure records for operator homepage
	@Query(value=ForcedAndEmergencyQueries.sqlForcedOutageOperatorHomepageTable, nativeQuery=true)
	List<FetchForcedOutageOperatorHomeTableWSDTO> forcedOutageOperatorHomepageTableWSRepo();
	
	//Get selected tripping or reclosure record details for operator homepage
	/*@Query(value=ForcedAndEmergencyQueries.sqlForcedOutageOperatorHomepageTableViewButton, nativeQuery=true)
	FetchForcedOutageOperatorHomeTableDTO forcedOutageOperatorHomepageTableViewButtonRepo(@Param("requestId") Integer
	requestId);*/
	
	//Fetch the list of all pending element tripping events that are not marked as out
	@Query(value=ForcedAndEmergencyQueries.sqlListOfElementTripEvents, nativeQuery=true)
	List<ElementTripDetails> getListOfElementTripEventsRepo();
	
	//Get the remaining element trip events that are marked as out
	@Query(value=ForcedAndEmergencyQueries.sqlListOfElementTripEventsForRevival, nativeQuery=true)
	List<ElementTripDetails> listOfElementTripEventsForRevivalRepo();
	
	//Get the remaining element trip events that are marked as out between input dates
	@Query(value=ForcedAndEmergencyQueries.sqlListOfElementTripEventsBetweenDates, nativeQuery=true)
	List<ElementTripDetails> listOfElementTripEventsBetweenDatesRepo(@Param("fromDate") LocalDate fromDate,
	@Param("toDate") LocalDate toDate);
	
	//Select one event from the above list
	@Query(value=ForcedAndEmergencyQueries.sqlSelectElementTripEvent, nativeQuery=true)
	ElementTripDetails selectElementTripEventRepo(@Param("tripEventID") Integer tripEventID);
	
	//Get element tripping remarks to push to oracle
	/*@Query(value="select requester_remarks, operator_remarks from element_trip_details\r\n"
			+ "where element_trip_event_id=:element_trip_event_id", nativeQuery=true)*/
	@Query(value=ForcedAndEmergencyQueries.sqlFetchTripRemarks, nativeQuery=true)
	GetTrippingRemarksDTO getTrippingRemarksRepo(@Param("element_trip_event_id") Integer element_trip_event_id);
	
	//Update tripping remarks
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateTrippingRemarks, nativeQuery=true)
	int updateTrippingRemarksRepo
	(
			@Param("requester_remarks") String requester_remarks,
			@Param("operator_remarks") String operator_remarks,
			@Param("element_trip_event_id") Integer element_trip_event_id
	);
	
	//Get trip approval timing to sen on mail
	@Query(value="select operator_approved_time from gridindia.element_trip_details\r\n"
			+ "where element_trip_event_id=:element_trip_event_id", nativeQuery=true)
	String getTrippingApprovalTime(@Param("element_trip_event_id") Integer element_trip_event_id);
	
	//Get list of email address to send to associated users
	@Query(value="SELECT DISTINCT ud.user_email_id\r\n"
			+ "FROM gridindia.user_details ud\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm2 ON ud.user_id = cm2.cb_user_id\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm1 ON cm1.cb_owner_id = cm2.cb_owner_id\r\n"
			+ "JOIN gridindia.element_trip_details arc ON arc.user_id = cm1.cb_user_id\r\n"
			+ "WHERE cm1.is_active = 'Y'\r\n"
			+ "  AND arc.element_trip_event_id = :element_trip_event_id", nativeQuery=true)
	List<String> getEmailOfAssociatedUsersRepo(@Param("element_trip_event_id") Integer tripEventID);
	
	//Approve element tripping event
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlApproveElementTrippingEvent, nativeQuery=true)
	int approveElementTrippingEventRepo(@Param("tripEventID") Integer tripEventID, @Param("operatorRemarks") String
	operatorRemarks, @Param("elementTripTime") LocalDateTime elementTripTime, @Param("requester_remarks")
	String requester_remarks);
	
	//Get element id and type for associated owner mail alerts
	@Query(value="select element_id, element_type from gridindia.element_trip_details\r\n"
			+ "where element_trip_event_id=:element_trip_event_id", nativeQuery=true)
	GetElementIDTypeForConsentDTO getElementTypeId(@Param("element_trip_event_id") Integer tripEventID);
	
		
	//Fetch the row to be pushed to Oracle to mark element as out
	@Query(value=ForcedAndEmergencyQueries.sqlFetchTrippingRecordPushToOracle, nativeQuery=true)
	PushTrippingOutageToOracleOutput extractDataToBeFedInOracleRepo(@Param("tripEventId") Integer tripEventId);
	
	//Fetch requester id from tripping event id
	@Query(value=ForcedAndEmergencyQueries.sqlFetchRequesterIdFromTrippingId, nativeQuery=true)
	int fetchRequesterIdFromTrippingIdRepo(@Param("tripEventId") Integer tripEventId);
	
	//Get element type from trip event ID to fetch users to ask consent
	@Query(value=ForcedAndEmergencyQueries.getElementTypeFromTripEventId, nativeQuery=true)
	String getElementTypeFromTrippingReqIdRepo(@Param("tripEventId") Integer tripEventId);
	
	//Get element name from trip event ID to fetch users to ask consent
	@Query(value=ForcedAndEmergencyQueries.getElementNameFromTripEventId, nativeQuery=true)
	String getElementNameFromTrippingReqIdRepo(@Param("tripEventId") Integer tripEventId);
	
	//Update cb_request_status_id to consent asked
	/*@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateTrippingRevivalConsentAsked, nativeQuery=true)
	int updateTrippingRevivalConsentAskedRepo(@Param("tripEventId") Integer tripEventId);*/
	
	//Fetch consent comments given by stakeholders, method used from emergency outage repo.
	
	//Update cb_request_status_id to Outage data pushed to Oracle
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateOutagePushedToOracleTripping, nativeQuery=true)
	int updatingPostgresAfterOracleInsertionRepo(@Param("oracleRecordId") Long oracleRecordId, @Param("tripEventId") Integer
	tripEventId);
	
	//Issue revival code
	/*@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlIssueTrippingRevivalCode, nativeQuery=true)
	int issueTrippingRevivalCodeRepo(@Param("tripEventId") Integer tripEventId, @Param("cbRevivedCode") String cbRevivedCode,
	@Param("otherLDCCodes") String otherLDCCodes);*/
	
	//Element ID and Element type to get associated owners
	/*@Query(value="select element_id, element_type from gridindia.element_trip_details where element_trip_event_id=:tripEventId", nativeQuery=true)
	GetElementIDEntityIDForMailDTO getElementIDEntityIDForMailRepo(@Param("tripEventId") Integer tripEventId);*/
	
	//Get revival code issue time for mail
	/*@Query(value="select cb_revival_code_issue_time from gridindia.element_trip_details\r\n"
			+ "where element_trip_event_id=:element_trip_event_id", nativeQuery=true)
	String getRevivalCodeIssueTimeRepo(@Param("element_trip_event_id") Integer element_trip_event_id);*/
	
	//Get element name from tripping event ID, to check if it is already revived
	@Query(value=ForcedAndEmergencyQueries.sqlGetElementNameFromTripEventId, nativeQuery=true)
	String getElementNameFromTripEventIdRepo(@Param("tripEventId") Integer tripEventId);
	
	/*Deny revival
	 * Once revival is denied, the tripping outage record will be available for new revival request at stakeholder.
	 */
	/*@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlDenyTrippingRevival, nativeQuery=true)
	int denyTrippingRevivalRepo(@Param("tripEventId") Integer tripEventId);*/
	
	/*Approve revival code cancellation request from stakeholder.
	 * Once code is cancelled, the tripping outage record will be available for new revival request at stakeholder.
	 * Only those revival codes can be cancelled whose execution time is never entered by operator or stakeholder. 
	 */
	/*@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlCancelTrippingRevival, nativeQuery=true)
	int cancelTrippingRevivalRepo(@Param("tripEventId") Integer tripEventId);*/
	
	//Get the tripping record whose revival code is cancelled
	/*@Query(value=ForcedAndEmergencyQueries.sqlFetchTrippingRecordAfterRevivalCancel, nativeQuery=true)
	FetchTrippingRecordAfterRevivalCancelDTO fetchTrippingRecordAfterRevivalCancelRepo(@Param("tripEventId") Integer
	tripEventId);*/
	
	//Get the tripping record whose revival code is cancelled
	/*@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlNewTrippingRecordAfterRevivalCancel, nativeQuery=true)
	int newTrippingRecordAfterRevivalCancelRepo(@Param("entity_id") int entity_id, 
			@Param("element_id") int element_id, 
			@Param("element_name") String element_name,  
			@Param("element_type") String element_type,
			@Param("user_id") int user_id, 
			@Param("user_name") String user_name,
			@Param("element_trip_time") LocalDateTime element_trip_time,
			@Param("requester_remarks") String requester_remarks,
			@Param("operator_remarks") String operator_remarks,
			@Param("operator_approved_time") LocalDateTime operator_approved_time,
			@Param("cb_outage_updated_oracle_time") LocalDateTime cb_outage_updated_oracle_time,
			@Param("oracle_record_id") Long oracle_record_id,
			@Param("cb_request_status_id") int cb_request_status_id,
			@Param("expected_revival_time") LocalDateTime expected_revival_time);*/
	
	//Deny revival code cancellation, tripping revival request will be available for adding execution time
	/*@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlDenyCancellationTrippingRevival, nativeQuery=true)
	int denyCancellationTrippingRevivalRepo(@Param("tripEventId") Integer tripEventId);*/
	
	//Add or update execution time
	/*@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlTrippingRevivalExecutionTime, nativeQuery=true)
	int trippingRevivalExecutionTimeRepo(@Param("tripEventId") Integer tripEventId, @Param("trippingEventExeTime")
	LocalDateTime trippingEventExeTime);*/
	
	//Fetch revival code execution time to enter into Oracle
	@Query(value=ForcedAndEmergencyQueries.sqlGetTrippingRevivalTime, nativeQuery=true)
	LocalDateTime getTrippingRevivalTimeForOracleRepo(@Param("tripEventId") Integer tripEventId);
	
	//Get Oracle record ID to update revival time in Oracle
	@Query(value=ForcedAndEmergencyQueries.sqlfetchTripEventOracleId, nativeQuery=true)
	Long fetchTripEventOracleIdRepo(@Param("tripEventId") Integer tripEventId);
	
	//Update revival push to Oracle status in PostgreSQL
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateRevivalPushedToOracleTripping, nativeQuery=true)
	int updateRevivalDateTimeinPostgres(@Param("tripEventId") Integer tripEventId);
	
	
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.saveelementtripdetails, nativeQuery=true)
	int saveElementtripDetails(@Param("entity_id") int entity_id,
			@Param("element_id") int element_id,
			@Param("element_name") String element_name,
			@Param("element_type") String element_type,
			@Param("user_id") int user_id,
			@Param("user_name") String user_name,
			@Param("element_trip_time") LocalDateTime element_trip_time,
			@Param("requester_remarks") String requester_remarks,
			@Param("expectedRevivalTime") LocalDateTime expectedRevivalTime,
			@Param("cb_element_voltage") Integer volts);
	
	
	//view quaterly tripping details(RM)
	@Query(value = ForcedAndEmergencyQueries.fetchQuaterlyElementTripDetails, nativeQuery = true)
	List<Object[]> fetchQuaterlyElementTripDetails(
	    @Param("start_date") LocalDate startDate,
	    @Param("end_date") LocalDate endDate
	);
}



