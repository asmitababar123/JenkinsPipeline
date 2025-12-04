package com.cdac.cb.queries;

public class ForcedAndEmergencyQueries
{
	/////////////////////////////////////////////////COMMON REVIVAL START/////////////////////////////////////////////
	
	//			+ "				join gridindia.forced_outage_reason for2 on for2.forced_reason_id = for1.fr_reason_id \r\n"
	
	public static final String sqlFetchAllElementsForRevivalFirstTable="select  \r\n"
			+ "			shutdown_request_id as request_id,\r\n"
			+ "				cb_revival_code_requested_time,\r\n"
			+ "			cb_request_status_id,\r\n"
			+ "			elementtype as element_type ,\r\n"
			+ "			    element_name,\r\n"
			+ "			    cb_outage_code,\r\n"
			+ "			    cb_outage_code_execution_time,\r\n"
			+ "			    revival_request_remarks as reason,\r\n"
			+ "			    requester_name,\r\n"
			+ "			    shutdowntype,\r\n"
			+ "			    shutdown_tag,\r\n"
			+ "			    'PLANNED' as data_source_table\r\n"
			+ "				from gridindia.approved_outage_requests\r\n"
			+ "				where cb_request_status_id in (9,11,12,13,14,15,20)\r\n"
			+ "			\r\n"
			+ "			union all \r\n"
			+ "			\r\n"
			+ "				select \r\n"
			+ "			forced_request_id as request_id,\r\n"
			+ "				for1.cb_revival_code_requested_time,\r\n"
			+ "			for1.cb_request_status_id as request_id,\r\n"
			+ "			for1.element_type,\r\n"
			+ "			    for1.element_name,\r\n"
			+ "			    for1.cb_outage_code,\r\n"
			+ "			    for1.cb_outage_code_execution_time,\r\n"
			+ "			    requester_revival_remarks as reason,\r\n"
			+ "			    for1.requester_name,\r\n"
			+ "			    '' as shutdowntype,\r\n"
			+ "			    for1.forced_reason_name as shutdown_tag,\r\n"
			+ "			    'FORCED' as data_source_table\r\n"
			+ "				from gridindia.forced_outage_requests for1\r\n"
			+ "				where cb_request_status_id in (9,11,12,13,14,15,20)\r\n"
			+ "			\r\n"
			+ "			union all\r\n"
			+ "			\r\n"
			+ "				select \r\n"
			+ "			emergency_request_id as request_id,\r\n"
			+ "				cb_revival_code_requested_time,\r\n"
			+ "			cb_request_status_id,\r\n"
			+ "			element_type,\r\n"
			+ "			    element_name,\r\n"
			+ "			    cb_outage_code,\r\n"
			+ "			    cb_outage_code_execution_time,\r\n"
			+ "			    '' as reason,\r\n"
			+ "			    requester_name,\r\n"
			+ "			    '' as shutdowntype,\r\n"
			+ "			    outage_tag as shutdown_tag,\r\n"
			+ "			    'EMERGENCY' as data_source_table\r\n"
			+ "				from gridindia.emergency_outage_requests\r\n"
			+ "				where cb_request_status_id in (9,11,12,13,14,15,20)\r\n"
			+ "			order by cb_revival_code_requested_time desc nulls last";
	
			/*+ "			union all\r\n"
			+ "			\r\n"
			+ "				select \r\n"
			+ "			element_trip_event_id as request_id,\r\n"
			+ "				cb_revival_code_requested_time,\r\n"
			+ "			cb_request_status_id,\r\n"
			+ "			element_type,\r\n"
			+ "			    element_name,\r\n"
			+ "			    '' as cb_outage_code,\r\n"
			+ "			    element_trip_time as cb_outage_code_execution_time,\r\n"
			+ "			    '' as reason,\r\n"
			+ "			    user_name as requester_name,\r\n"
			+ "			    '' as shutdowntype,\r\n"
			+ "			    '' as shutdown_tag,\r\n"
			+ "			    'TRIP' as data_source_table\r\n"
			+ "				from gridindia.element_trip_details\r\n"
			+ "				where cb_request_status_id in (9,11,12,13,14,15,20)\r\n"*/
	
	public static final String sqlFetchAllElementsForRevivalSecondTable="select  \r\n"
			+ "			shutdown_request_id as request_id,\r\n"
			+ "				cb_revival_code_issue_time,\r\n"
			+ "			cb_request_status_id,\r\n"
			+ "			elementtype as element_type ,\r\n"
			+ "			    element_name,\r\n"
			+ "			    cb_revived_code,\r\n"
			+ "			    cb_revival_code_execution_time,\r\n"
			+ "			    operator_revival_remarks as reason,\r\n"
			+ "			    requester_name,\r\n"
			+ "			    shutdowntype,\r\n"
			+ "			    shutdown_tag,\r\n"
			+ "			    'PLANNED' as data_source_table\r\n"
			+ "				from gridindia.approved_outage_requests\r\n"
			+ "				where cb_request_status_id in (16,17,18,19,22)\r\n"
			+ "			\r\n"
			+ "			union all \r\n"
			+ "			\r\n"
			+ "				select \r\n"
			+ "			forced_request_id as request_id,\r\n"
			+ "				for1.cb_revival_code_issue_time,\r\n"
			+ "			for1.cb_request_status_id as request_id,\r\n"
			+ "			for1.element_type,\r\n"
			+ "			    for1.element_name,\r\n"
			+ "			    for1.cb_revived_code,\r\n"
			+ "			    for1.cb_revival_code_execution_time,\r\n"
			+ "			    '' as reason,\r\n"
			+ "			    for1.requester_name,\r\n"
			+ "			    '' as shutdowntype,\r\n"
			+ "			    for1.forced_reason_name as shutdown_tag,\r\n"
			+ "			    'FORCED' as data_source_table\r\n"
			+ "				from gridindia.forced_outage_requests for1\r\n"
			+ "				where cb_request_status_id in (16,17,18,19,22)\r\n"
			+ "			\r\n"
			+ "			union all\r\n"
			+ "			\r\n"
			+ "				select \r\n"
			+ "			emergency_request_id as request_id,\r\n"
			+ "				cb_revival_code_issue_time,\r\n"
			+ "			cb_request_status_id,\r\n"
			+ "			element_type,\r\n"
			+ "			    element_name,\r\n"
			+ "			    cb_revived_code,\r\n"
			+ "			    cb_revival_code_execution_time,\r\n"
			+ "			    '' as reason,\r\n"
			+ "			    requester_name,\r\n"
			+ "			    '' as shutdowntype,\r\n"
			+ "			    outage_tag as shutdown_tag,\r\n"
			+ "			    'EMERGENCY' as data_source_table\r\n"
			+ "				from gridindia.emergency_outage_requests\r\n"
			+ "				where cb_request_status_id in (16,17,18,19,22)\r\n"
			+ "			order by cb_revival_code_issue_time desc nulls last limit 200";
	
			/*+ "			union all\r\n"
			+ "			\r\n"
			+ "				select \r\n"
			+ "			element_trip_event_id as request_id,\r\n"
			+ "				cb_revival_code_requested_time,\r\n"
			+ "			cb_request_status_id,\r\n"
			+ "			element_type,\r\n"
			+ "			    element_name,\r\n"
			+ "			    '' as cb_outage_code,\r\n"
			+ "			    element_trip_time as cb_outage_code_execution_time,\r\n"
			+ "			    '' as reason,\r\n"
			+ "			    user_name as requester_name,\r\n"
			+ "			    '' as shutdowntype,\r\n"
			+ "			    '' as shutdown_tag,\r\n"
			+ "			    'TRIP' as data_source_table\r\n"
			+ "				from gridindia.element_trip_details\r\n"
			+ "				where cb_request_status_id in (16,17,18,19,22)\r\n"*/
	
	public static final String sqlFetchAllElementsForRevivalSecondTableDates="select  \r\n"
			+ "			shutdown_request_id as request_id,\r\n"
			+ "				cb_revival_code_issue_time,\r\n"
			+ "			cb_request_status_id,\r\n"
			+ "			elementtype as element_type ,\r\n"
			+ "			    element_name,\r\n"
			+ "			    cb_revived_code,\r\n"
			+ "			    cb_revival_code_execution_time,\r\n"
			+ "			    operator_revival_remarks as reason,\r\n"
			+ "			    requester_name,\r\n"
			+ "			    shutdowntype,\r\n"
			+ "			    shutdown_tag,\r\n"
			+ "			    'PLANNED' as data_source_table\r\n"
			+ "				from gridindia.approved_outage_requests\r\n"
			+ "				where cb_request_status_id in (16,17,18,19,22)\r\n"
			+ "and date(cb_revival_code_issue_time) between :fromDate and :toDate\r\n"
			+ "			\r\n"
			+ "			union all \r\n"
			+ "			\r\n"
			+ "				select \r\n"
			+ "			forced_request_id as request_id,\r\n"
			+ "				for1.cb_revival_code_issue_time,\r\n"
			+ "			for1.cb_request_status_id as request_id,\r\n"
			+ "			for1.element_type,\r\n"
			+ "			    for1.element_name,\r\n"
			+ "			    for1.cb_revived_code,\r\n"
			+ "			    for1.cb_revival_code_execution_time,\r\n"
			+ "			    '' as reason,\r\n"
			+ "			    for1.requester_name,\r\n"
			+ "			    '' as shutdowntype,\r\n"
			+ "			    for1.forced_reason_name as shutdown_tag,\r\n"
			+ "			    'FORCED' as data_source_table\r\n"
			+ "				from gridindia.forced_outage_requests for1\r\n"
			+ "				where cb_request_status_id in (16,17,18,19,22)\r\n"
			+ "and date(for1.cb_revival_code_issue_time) between :fromDate and :toDate\r\n"
			+ "			\r\n"
			+ "			union all\r\n"
			+ "			\r\n"
			+ "				select \r\n"
			+ "			emergency_request_id as request_id,\r\n"
			+ "				cb_revival_code_issue_time,\r\n"
			+ "			cb_request_status_id,\r\n"
			+ "			element_type,\r\n"
			+ "			    element_name,\r\n"
			+ "			    cb_revived_code,\r\n"
			+ "			    cb_revival_code_execution_time,\r\n"
			+ "			    '' as reason,\r\n"
			+ "			    requester_name,\r\n"
			+ "			    '' as shutdowntype,\r\n"
			+ "			    outage_tag as shutdown_tag,\r\n"
			+ "			    'EMERGENCY' as data_source_table\r\n"
			+ "				from gridindia.emergency_outage_requests\r\n"
			+ "				where cb_request_status_id in (16,17,18,19,22)\r\n"
			+ "and date(cb_revival_code_issue_time) between :fromDate and :toDate\r\n"
			+ "			order by cb_revival_code_issue_time desc nulls last";
	
	/////////////////////////////////////////////////COMMON REVIVAL START//////////////////////////////////////////////
	
	/************************************EMERGENCY OUTAGE START********************************************/
	
	//Fetch all emergency records (to be used in operator hompage table)
	public static final String sqlGetAllEmergencyOutageRequestsForHomepage="select * from\r\n"
	+ "gridindia.emergency_outage_requests where cb_request_status_id between 1 and 5 order by\r\n"
	+ "cb_outage_code_requested_time desc";
	
	//Fetch all emergency records between input dates
	public static final String sqlGetAllEmergencyRecordsBetweenDates="select * from gridindia.emergency_outage_requests\r\n"
	+ "where cb_request_status_id not in (1, 2, 3, 4, 5) and date(cb_outage_code_issue_time) between :fromDate and :toDate\r\n"
	+ "order by cb_outage_code_issue_time desc nulls last";
	
	//Fetch all emergency records
	public static final String fetchAllEmergencyOutages="select * from gridindia.emergency_outage_requests where\r\n"
			+ "cb_request_status_id not in (1, 2, 3, 4, 5)\r\n"
			+ "order by cb_outage_code_issue_time desc nulls last limit 200";
	
	//Fetch selected emergency record details (common for all view buttons)
	public static final String sqlFetchSelectedEmergencyOutage="select * from\r\n"
	+ "gridindia.emergency_outage_requests where emergency_request_id=:emergencyRequestId";
	
	/*Get all the details of the selected emergency outage request in the View Issued Codes page
	 * To be marked obsolete and replace by @GetMapping("/getSelectedEmergencyOutageRequest") ...
	 */
	/*public static final String getSelectedEmergencyOutageViewCodes="select *\r\n"
	+ "from gridindia.emergency_outage_requests where emergency_request_id=:emergencyRequestId and (cb_outage_code\r\n"
	+ " is not null or cb_revived_code is not null)";*/
	
	//Get stats for emergency outage requests
	public static final String sqlGetCountPendingRequests="select * from gridindia.emergency_calculate_pending_requests()";
	
	//Get emergency revival stats (not used in FE)
	public static final String sqlGetCountPendingRevivals="select * FROM gridindia.emergency_revival_pending_requests()";
	
	//If elements are present, then insert them into PostgreSQL to follow regular revival process
	public static final String sqlInsertPreCodebookOutElementsEmergency="insert into\r\n"
			+ "gridindia.emergency_outage_requests\r\n"
			+ "(oracle_record_id, entity_id, element_id, element_type, element_name, cb_outage_code_execution_time,\r\n"
			+ "emergency_outage_reason, outage_tag, cb_request_status_id, outage_tag_id)\r\n"
			+ "values\r\n"
			+ "(:id, :entity_id, :element_id, :elementType, :elementname, :cb_outage_code_execution_time,\r\n"
			+ ":reason, :shutdown_tag, :status_id, :outage_tag_id)";
	//requester_id, :requester_id, 
	
	//Get oracle record id whose outage process is complete emergency
	public static final String sqlGetOracleIdOutageComplete="select oracle_record_id from\r\n"
			+ "gridindia.emergency_outage_requests where cb_request_status_id in (9, 11, 13, 15, 16, 18, 20)";
	
	//Update revival exe time for records which are revived outage CB emergency
	public static final String sqlUpdateRevivalExecutionTimeOutsideCB="update emergency_outage_requests\r\n"
			+ "set cb_revival_code_execution_time=:cb_revival_code_execution_time, cb_request_status_id=19\r\n"
			+ "where oracle_record_id=:oracle_record_id and cb_request_status_id in (9, 11, 13, 15, 16, 18, 20)";
	
	//Get oracle record id whose outage process is complete forced
	public static final String sqlGetOracleIdOutageCompleteForced="select oracle_record_id from\r\n"
			+ "gridindia.forced_outage_requests where cb_request_status_id in (9, 11, 13, 15, 16, 18, 20)";
	
	//Update revival exe time for records which are revived outage CB forced
	public static final String sqlUpdateRevivalExecutionTimeOutsideCBForced="update forced_outage_requests\r\n"
			+ "set cb_revival_code_execution_time=:cb_revival_code_execution_time, cb_request_status_id=19\r\n"
			+ "where oracle_record_id=:oracle_record_id and cb_request_status_id in (9, 11, 13, 15, 16, 18, 20)";
	
	//Get oracle record id whose outage process is complete approved
	public static final String sqlGetOracleIdOutageCompleteApproved="select oracle_record_id from\r\n"
			+ "gridindia.approved_outage_requests where cb_request_status_id in (9, 11, 13, 16, 18, 20)";
	
	//Update revival exe time for records which are revived outage CB approved
	public static final String sqlUpdateRevivalExecutionTimeOutsideCBApproved="update approved_outage_requests\r\n"
			+ "set cb_revival_code_execution_time=:cb_revival_code_execution_time, cb_request_status_id=19\r\n"
			+ "where oracle_record_id=:oracle_record_id and cb_request_status_id in (9, 11, 15, 16, 18, 20)";
	
	//Check if element is already inserted for revival
	public static final String sqlGetEmergencyElementOracleIdList="select oracle_record_id from \r\n"
	+ "gridindia.emergency_outage_requests where oracle_record_id is not null";
	
	/*Fetch list of pending emergency outage requests
	 * To be marked obsolete and replaced by @GetMapping("/getAllEmergencyOutageRequests")
	 */
	/*public static final String getAllPendingEmergencyOutageRequests="select *\r\n"
	+ "from gridindia.emergency_outage_requests where cb_request_status_id in (1, 2, 3, 4, 5) and\r\n"
	+ "cb_outage_code_issue_time is null and cb_outage_code is null and cb_outage_code_requested_time is not null order\r\n"
	+ "by cb_outage_code_requested_time desc";*/
	
	/*Select one request from the above list
	 * To be marked obsolete and replaced by @GetMapping("/getSelectedEmergencyOutageRequest")
	 */
	/*public static final String getSelectedPendingEmergencyOutageRequestDetails="select * from\r\n"
	+ "gridindia.emergency_outage_requests where emergency_request_id=:emergency_request_id and cb_request_status_id in\r\n"
	+ "(1, 2, 3, 4, 5) and cb_outage_code_issue_time is null and cb_outage_code is null and cb_outage_code_requested_time\r\n"
	+ "is not null";*/
	
	//Get the max ID of consent file
	/*public static final String sqlGetConsentFileMaxId="select max(image_id) from gridindia.image_details where\r\n"
	+ "request_id=:emergencyRequestId and outage_type=:outageType";*/
	
	//Download emergency outage image uploaded by stakeholder during new request
	/*public static final String downloadEmergencyOutageImage="select \r\n"
			+ "eo_image\r\n"
			+ "from gridindia.image_details\r\n"
			+ "where request_id = :request_id\r\n"
			+ "and outage_type = :outage_type\r\n"
			+ "and image_id=:maxFileId";*/
	
	//Create emergency outage code
	public static final String createEmergencyOutageCode="update gridindia.emergency_outage_requests set\r\n"
	+ "cb_outage_code_issue_time=CURRENT_TIMESTAMP, cb_request_status_id=6, cb_outage_code=:cb_outage_code,\r\n"
	+ "outage_code_issue_remarks=:utility_remarks, other_ldc_codes=:otherLDCCodes, outage_tag=:outageTag,\r\n"
	+ "outage_tag_id=:outageTagId where cb_request_status_id in (1, 2, 3, 4, 5) and cb_outage_code_issue_time is null\r\n"
	+ "and cb_outage_code is null and emergency_request_id=:emergency_request_id";
	
	//Get list of email address of associated users
	public static final String sqlGetEmailOfAssociatedUsers="SELECT DISTINCT ud.user_email_id\r\n"
			+ "FROM gridindia.user_details ud\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm2 ON ud.user_id = cm2.cb_user_id\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm1 ON cm1.cb_owner_id = cm2.cb_owner_id\r\n"
			+ "JOIN gridindia.emergency_outage_requests eor ON eor.requester_id = cm1.cb_user_id\r\n"
			+ "WHERE cm1.is_active = 'Y'\r\n"
			+ "  AND eor.emergency_request_id = :emergency_request_id";
			
			/*"SELECT DISTINCT ud.user_email_id \r\n"
			+ "FROM gridindia.user_details ud\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm2 \r\n"
			+ "    ON ud.user_id = cm2.cb_user_id\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm \r\n"
			+ "    ON cm2.cb_owner_id = cm.cb_owner_id\r\n"
			+ "WHERE cm.cb_user_id = (\r\n"
			+ "    SELECT eor.requester_id \r\n"
			+ "    FROM gridindia.emergency_outage_requests eor \r\n"
			+ "    WHERE eor.emergency_request_id = :emergency_request_id)";*/
	
	//Get list of denied emergency outage requests (to be marked obsolete)
	/*public static final String getDeniedEmergencyOutageRequests="select * from gridindia.emergency_outage_requests where\r\n"
	+ "cb_request_status_id=10 and cb_outage_code_issue_time is null and cb_outage_code is null and\r\n"
	+ "emergency_request_denied_time is not null and emergency_request_denied_remarks is not null and\r\n"
	+ "cb_outage_code_requested_time is not null order by emergency_request_denied_time desc";*/
	
	//Deny outage
	public static final String denyEmergencyOutageCodeRequest="update gridindia.emergency_outage_requests set\r\n"
	+ "cb_request_status_id=10, emergency_request_denied_remarks=:emergency_request_denied_remarks,\r\n"
	+ "emergency_request_denied_time=current_timestamp where cb_request_status_id in (1, 2, 3, 4, 5) and\r\n"
	+ "cb_outage_code_issue_time is NULL and cb_outage_code is NULL and emergency_request_denied_time is null\r\n"
	+ "and emergency_request_denied_remarks is null and emergency_request_id=:emergency_request_id";
	
	//Get list of requests for updating outage execution time (to be marked obsolete)
	/*public static final String getListOfRequestsForUpdatingOutageExecutionTime="select * from\r\n"
	+ "gridindia.emergency_outage_requests where cb_request_status_id in (6, 8) and cb_outage_code is not null and\r\n"
	+ "cb_outage_code_issue_time is not null order by cb_outage_code_issue_time desc";*/
	
	//Get Selected Request For Updating Execution Time (to be marked obsolete)
	/*public static final String getSelectedRequestForUpdatingExecutionTime="select * from\r\n"
	+ "gridindia.emergency_outage_requests where cb_request_status_id in (6, 8) and emergency_request_id=:emergencyReqId\r\n"
	+ "and cb_outage_code is not null and cb_outage_code_issue_time is not null";*/
	
	//Update outage execution time
	public static final String updateEmergencyOutageCodeExecutionTime="update gridindia.emergency_outage_requests set\r\n"
	+ "cb_outage_code_execution_time=:cb_outage_code_execution_time, cb_request_status_id=8 where\r\n"
	+ "emergency_request_id=:emergency_request_id and cb_outage_code is not null and cb_request_status_id in (6, 8)";
	
	//Get element type from emergency request ID for fetching userId and username for asking consent
	public static final String getElementTypeFromEmergencyReqId="select element_type from\r\n"
	+ "gridindia.emergency_outage_requests where emergency_request_id=:emergencyReqId";
	
	//Get element name from emergency request ID for fetching userId and username for asking consent
	public static final String getElementNameFromEmergencyReqId="select element_name from\r\n"
	+ "gridindia.emergency_outage_requests where emergency_request_id=:emergencyReqId";
	
	//Get the list of users who are associated with the owner of the currently logged-in user
	/*public static final String sqlFetchConsentEntities="SELECT distinct ud.user_id, ud.user_name\r\n"
			+ "FROM gridindia.user_details ud\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm1 ON ud.user_id = cm1.cb_user_id\r\n"
			+ "JOIN gridindia.cb_owner_user_mapping cm2 ON cm1.cb_owner_id = cm2.cb_owner_id\r\n"
			+ "WHERE cm2.cb_user_id = :userId\r\n"
			+ "  AND cm2.is_active = 'Y'\r\n"
			+ "  AND ud.user_id <> :userId";*/
			
			
			/*"select distinct cm1.cb_user_id as user_id, cm1.cb_user_name\r\n"
	+ "as user_name from gridindia.cb_owner_user_mapping cm1 where cm1.cb_owner_id in\r\n"
	+ "(select cm2.cb_owner_id from gridindia.cb_owner_user_mapping cm2 where cm2.cb_user_id=:userId)";*/
	
	//Get element id and type to check association for asking consent
	
	public static final String sqlGetPlannedElementId="select element_id, elementtype as element_type from approved_outage_requests\r\n"
			+ "where shutdown_request_id=:shutdown_request_id";
	
	public static final String sqlGetEmergencyElementId="select element_id, element_type from emergency_outage_requests\r\n"
			+ "where emergency_request_id=:emergency_request_id";
	
	public static final String sqlGetForcedElementId="select element_id, element_type from forced_outage_requests where\r\n"
			+ "forced_request_id=:forced_request_id";
	
	public static final String sqlElementTripEventElementId="select element_id, element_type from element_trip_details\r\n"
			+ "where element_trip_event_id=:element_trip_event_id";
	
	public static final String sqlOpportunityElementId="select element_id, element_type from opportunity_outage_requests\r\n"
			+ "where opportunity_request_id=:opportunity_request_id";
	
	//Get requester id from emergency request id
	public static final String sqlGetRequesterIdFromEmergencyRequestId="select requester_id from\r\n"
	+ "gridindia.emergency_outage_requests where emergency_request_id=:emergencyReqId";
	
	//Get list of user ID's for asking consent for ac_transmission_line_circuit
	public static final String getConsentEntitiesForEmergencyOutageATLC="select ud.user_id, ud.user_name\n"
	+ "FROM (SELECT line_circuit_name, unnest(string_to_array(owner_ids, ',') ) AS owner_id_str\n"
	+ "FROM gridindia.ac_transmission_line_circuit) atlc_ownid\n"
	+ "join gridindia.user_owner_mapping uom on CAST(atlc_ownid.owner_id_str AS int) = uom.owner_id\n"
	+ "JOIN gridindia.user_details ud ON ud.user_id = uom.user_id\n"
	+ "where atlc_ownid.line_circuit_name = :line_circuit_name";
	
	//Get list of user ID's for asking consent for bay
	public static final String getConsentEntitiesForEmergencyOutageBay="select ud.user_id, ud.user_name\n"
	+ "FROM (SELECT bay_name, unnest(string_to_array(owner_ids, ',') ) AS owner_id_str\n"
	+ "FROM gridindia.bay) atlc_ownid\n"
	+ "join gridindia.user_owner_mapping uom on CAST(atlc_ownid.owner_id_str AS int) = uom.owner_id\n"
	+ "JOIN gridindia.user_details ud ON ud.user_id = uom.user_id\n"
	+ "where atlc_ownid.bay_name = :bay_name";
	
	//Get list of user ID's for asking consent for bus
	public static final String getConsentEntitiesForEmergencyOutageBus="select ud.user_id, ud.user_name\n"
	+ "FROM (SELECT bus_name, unnest(string_to_array(owner_ids, ',') ) AS owner_id_str\n"
	+ "FROM gridindia.bus) atlc_ownid\n"
	+ "join gridindia.user_owner_mapping uom on CAST(atlc_ownid.owner_id_str AS int) = uom.owner_id\n"
	+ "JOIN gridindia.user_details ud ON ud.user_id = uom.user_id\n"
	+ "where atlc_ownid.bus_name = :bus_name";
	
	//Get list of user ID's for asking consent for bus_reactor
	public static final String getConsentEntitiesForEmergencyOutageBR="select ud., ud.user_name\n"
	+ "FROM (SELECT reactor_name, unnest(string_to_array(owner_ids, ',') ) AS owner_id_str\n"
	+ "FROM gridindia.bus_reactor) atlc_ownid\n"
	+ "join gridindia.user_owner_mapping uom on CAST(atlc_ownid.owner_id_str AS int) = uom.owner_id\n"
	+ "JOIN gridindia.user_details ud ON ud.user_id = uom.user_id\n"
	+ "where atlc_ownid.reactor_name = :reactor_name";
		
	//Get list of user ID's for asking consent for fsc
	public static final String getConsentEntitiesForEmergencyOutageFSC="select ud.user_id, ud.user_name\n"
	+ "FROM (SELECT fsc_name, unnest(string_to_array(owner_ids, ',') ) AS owner_id_str\n"
	+ "FROM gridindia.fsc) atlc_ownid\n"
	+ "join gridindia.user_owner_mapping uom on CAST(atlc_ownid.owner_id_str AS int) = uom.owner_id\n"
	+ "JOIN gridindia.user_details ud ON ud.user_id = uom.user_id\n"
	+ "where atlc_ownid.fsc_name = :fsc_name";
	
	//Get list of user ID's for asking consent for generating_unit
	public static final String getConsentEntitiesForEmergencyOutageGU="select ud.user_id, ud.user_name\n"
	+ "FROM (SELECT unit_name, unnest(string_to_array(owner_ids, ',') ) AS owner_id_str\n"
	+ "FROM gridindia.generating_unit) atlc_ownid\n"
	+ "join gridindia.user_owner_mapping uom on CAST(atlc_ownid.owner_id_str AS int) = uom.owner_id\n"
	+ "JOIN gridindia.user_details ud ON ud.user_id = uom.user_id\n"
	+ "where atlc_ownid.unit_name = :unit_name";
	
	//Get list of user ID's for asking consent for hvdc_line_circuit
	public static final String getConsentEntitiesForEmergencyOutageHVDCLC="select ud.user_id, ud.user_name\n"
	+ "FROM (SELECT line_circuit_name, unnest(string_to_array(owner_ids, ',') ) AS owner_id_str\n"
	+ "FROM gridindia.hvdc_line_circuit) atlc_ownid\n"
	+ "join gridindia.user_owner_mapping uom on CAST(atlc_ownid.owner_id_str AS int) = uom.owner_id\n"
	+ "JOIN gridindia.user_details ud ON ud.user_id = uom.user_id\n"
	+ "where atlc_ownid.line_circuit_name = :line_circuit_name";
	
	//Get list of user ID's for asking consent for hvdc_pole
	public static final String getConsentEntitiesForEmergencyOutageHVDCP="select ud.user_id, ud.user_name\n"
	+ "FROM (SELECT pole_name, unnest(string_to_array(owner_ids, ',') ) AS owner_id_str\n"
	+ "FROM gridindia.hvdc_pole) atlc_ownid\n"
	+ "join gridindia.user_owner_mapping uom on CAST(atlc_ownid.owner_id_str AS int) = uom.owner_id\n"
	+ "JOIN gridindia.user_details ud ON ud.user_id = uom.user_id\n"
	+ "where atlc_ownid.pole_name = :pole_name";
		
	//Get list of user ID's for asking consent for line_reactor
	public static final String getConsentEntitiesForEmergencyOutageLR="select ud.user_id, ud.user_name\n"
	+ "FROM (SELECT reactor_name, unnest(string_to_array(owner_ids, ',') ) AS owner_id_str\n"
	+ "FROM gridindia.line_reactor) atlc_ownid\n"
	+ "join gridindia.user_owner_mapping uom on CAST(atlc_ownid.owner_id_str AS int) = uom.owner_id\n"
	+ "JOIN gridindia.user_details ud ON ud.user_id = uom.user_id\n"
	+ "where atlc_ownid.reactor_name = :reactor_name";
		
	//Get list of user ID's for asking consent for tcsc
	public static final String getConsentEntitiesForEmergencyOutageTCSC="select ud.user_id, ud.user_name\n"
	+ "FROM (SELECT tcsc_name, unnest(string_to_array(owner_ids, ',') ) AS owner_id_str\n"
	+ "FROM gridindia.tcsc) atlc_ownid\n"
	+ "join gridindia.user_owner_mapping uom on CAST(atlc_ownid.owner_id_str AS int) = uom.owner_id\n"
	+ "JOIN gridindia.user_details ud ON ud.user_id = uom.user_id\n"
	+ "where atlc_ownid.tcsc_name = :tcsc_name";
		

	//Get list of user ID's for asking consent for transformer
	public static final String getConsentEntitiesForEmergencyOutageTX="select ud.user_id, ud.user_name\n"
	+ "FROM (SELECT transformer_name, unnest(string_to_array(owner_ids, ',') ) AS owner_id_str\n"
	+ "FROM gridindia.transformer) atlc_ownid\n"
	+ "join gridindia.user_owner_mapping uom on CAST(atlc_ownid.owner_id_str AS int) = uom.owner_id\n"
	+ "JOIN gridindia.user_details ud ON ud.user_id = uom.user_id\n"
	+ "where atlc_ownid.transformer_name = :transformer_name";
	
	//Get requester ID from requester username to insert into consent_mapping
	public static final String getRequesterIdForEmergencyConsent="select user_id from gridindia.user_details where\r\n"
	+ "user_name=:userName";
	
	//Get cb_request_status_id to identify if consent was asked earlier
	public static final String sqlGetRequestStatusBeforeAskingConsent="select cb_request_status_id from\r\n"
	+ "gridindia.emergency_outage_requests where emergency_request_id=:emergencyRequestId";
	
	//Check if consent was asked during outage
	public static final String sqlGetListOfRequestId="select request_id from gridindia.consent_mapping";
	
	//Insert emergency_req_id, requester ID and user ID's from whom consent is to be taken 
	public static final String insertOutageConsentMapping="insert into gridindia.consent_mapping(request_id,\r\n"
	+ "requested_by, requested_user_id, request_type) values(:emergencyRequestId, :requesterUserId, :requestedUserId, 'o')";
	
	//Insert emergencyRequestId, requesterUserId and comment from operator
	public static final String insertSubmittedConsent="insert into gridindia.submitted_consent_details(request_id,\r\n"
	+ "user_id, comment) values(:emergencyRequestId, :requesterUserId, :comment)";
	
	//Insert file for asking consent
	public static final String sqlAddConsentFile="insert into gridindia.image_details(request_id, eo_image, outage_type)\r\n"
	+ "values(:emergencyRequestId, :consentFile, :outageType)";
	
	//Update cb_request_status_id to consent requested
	public static final String updateEmergencyOutageConsentAsked="update gridindia.emergency_outage_requests set\r\n"
	+ "cb_request_status_id=3 where emergency_request_id=:emergencyReqId";
	
	//Fetch consent comments given by stakeholders
	public static final String getConsentComments="select scd.id, scd.comment, scd.request_id, ud.user_name,\r\n"
	+ "scd.consent_submit_time from gridindia.submitted_consent_details scd, gridindia.user_details ud where\r\n"
	+ "scd.user_id=ud.user_id and scd.request_id=:emergencyReqId order by scd.consent_submit_time desc";
	
	//Fetch username from userID for consent comment display
	public static final String fetchUserNameForConsentDisplay="select user_name from gridindia.user_details where\r\n"
	+ "user_id=:consentCommentUserID";
	
	//Fetch list of elements that are out due to emergency outage
	/*public static final String sqlElementListEligibleForRevival="select * from gridindia.emergency_outage_requests\r\n"
	+ "where cb_request_status_id in (11, 12, 13, 14, 15) and cb_revival_code_requested_time is not null\r\n"
	+ "order by cb_revival_code_requested_time desc";*/
	
	//Select one emergency outage record to issue revival code from operator side
	/*public static final String sqlDisplaySelectedElementEligibleForRevival="select * from\r\n"
	+ "gridindia.emergency_outage_requests where cb_request_status_id in (11, 12, 13, 14, 15) and\r\n"
	+ "emergency_request_id=:emergencyReqId";*/
		
	//Insert emergency_req_id, requester ID and user ID's from whom consent is to be taken 
	public static final String insertRevivalConsentMapping="insert into gridindia.consent_mapping(request_id,\r\n"
	+ "requested_by, requested_user_id, request_type) values(:emergencyRequestId, :requesterUserId, :requestedUserId, 'r')";

	//Update cb_request_status_id to consent requested
	public static final String updateEmergencyRevivalConsentAsked="update gridindia.emergency_outage_requests set\r\n"
	+ "cb_request_status_id=13 where emergency_request_id=:emergencyReqId";
	
	//Deny emergency outage request revival
	public static final String sqlDenyEmergencyReqRevival="update gridindia.emergency_outage_requests set\r\n"
	+ "cb_request_status_id=20 where emergency_request_id=:emergencyReqId and cb_revived_code is null and\r\n"
	+ "cb_revival_code_issue_time is null and cb_request_status_id in (11, 12, 13, 14, 15)";
	
	//Issue revival code
	public static final String sqlIssueEmergencyRevivalCode="update gridindia.emergency_outage_requests set\r\n"
	+ "cb_revived_code=:cbRevivalCode, cb_revival_code_issue_time=CURRENT_TIMESTAMP,\r\n"
	+ "other_ldc_codes_revival=:otherLDCCodes, cb_request_status_id=16 where emergency_request_id=:emergencyReqId and\r\n"
	+ "cb_request_status_id in (9, 11, 12, 13, 14, 15, 20)";
	
	//Fetch list of emergency outage revival requests eligible for revival code execution time (to be marked obsolete)
	/*public static final String sqlFetchListEmergencyRevivalExecution="select * from gridindia.emergency_outage_requests\r\n"
	+ "where cb_request_status_id in (16, 18) and cb_revival_code_issue_time is not null and cb_revived_code is not null\r\n"
	+ "order by cb_revival_code_issue_time desc";*/
	
	//Select one revival request from the above list (to be marked obsolete)
	/*public static final String sqlDisplaySelectedEmergencyForCodeExecution="select * from\r\n"
	+ "gridindia.emergency_outage_requests where cb_request_status_id in (16, 18) and\r\n"
	+ "emergency_request_id=:emergencyReqId and cb_revival_code_issue_time is not null and cb_revived_code is not null";*/
	
	//Update revival code execution time as and when required
	public static final String sqlUpdateRevivalExecutionTime="update gridindia.emergency_outage_requests set\r\n"
	+ "cb_revival_code_execution_time=:cbRevivalCodeExecutionTime, cb_request_status_id=18 where\r\n"
	+ "emergency_request_id=:emergencyReqId and cb_request_status_id in (16, 18)";
	
	//Fetch emergency outage code cancellation requests (to be marked obsolete)
	/*public static final String sqlFetchEmergencyOutageCancelReq="select * from gridindia.emergency_outage_requests where\r\n"
	+ "cb_request_status_id in (6, 21) and cb_outage_code is not null and cb_outage_code_execution_time is null and\r\n"
	+ "cb_outage_code_issue_time is not null order by cb_outage_code_issue_time desc";*/
	
	//Select one request to approve cancellation
	public static final String sqlSelectReqApproveEmergencyOutageCancel="select * from\r\n"
	+ "gridindia.emergency_outage_requests where cb_request_status_id in (6, 21) and emergency_request_id=:emergencyReqId\r\n"
	+ "and cb_outage_code is not null and cb_outage_code_execution_time is null and cb_outage_code_issue_time is not null";
	
	//Approve emergency outage cancellation request
	public static final String sqlApproveEmergencyOutageCancel="update gridindia.emergency_outage_requests set\n"
	+ "cb_request_status_id=7 where emergency_request_id=:emergencyReqId and cb_request_status_id in (6, 21) and\n"
	+ "cb_outage_code is not null and cb_outage_code_execution_time is null";
	
	//Get the emergency record whose revival code is cancelled
	public static final String sqlFetchEmergencyRecordAfterRevivalCancel="select entity_id, element_id,\r\n"
			+ "element_name,\r\n"
			+ "element_type,\r\n"
			+ "requester_name,\r\n"
			+ "requester_id,\r\n"
			+ "start_date,\r\n"
			+ "end_date,\r\n"
			+ "requester_remarks,\r\n"
			+ "cb_outage_code_requested_time,\r\n"
			+ "cb_outage_code_issue_time,\r\n"
			+ "cb_outage_code_execution_time,\r\n"
			+ "outage_tag,\r\n"
			+ "cb_outage_code,\r\n"
			+ "emergency_outage_reason,\r\n"
			+ "outage_frequency,\r\n"
			+ "previous_maintenance_date,\r\n"
			+ "site_officer_name,\r\n"
			+ "site_officer_phoneno,\r\n"
			+ "utility_remarks,\r\n"
			+ "outage_impact_area,\r\n"
			+ "cb_outage_updated_oracle_time,\r\n"
			+ "oracle_record_id,\r\n"
			+ "other_ldc_codes,\r\n"
			+ "outage_code_issue_remarks\r\n"
			+ "from gridindia.emergency_outage_requests\r\n"
			+ "where emergency_request_id=:emergencyReqId";
	
	//Insert the above fetched emergency record to continue with further revival process
	public static final String sqlInsertEmergencyRecordAfterRevivalCancel="insert into gridindia.emergency_outage_requests\r\n"
			+ "(entity_id, element_id,\r\n"
			+ "element_name,\r\n"
			+ "element_type,\r\n"
			+ "requester_name,\r\n"
			+ "requester_id,\r\n"
			+ "start_date,\r\n"
			+ "end_date,\r\n"
			+ "requester_remarks,\r\n"
			+ "cb_outage_code_requested_time,\r\n"
			+ "cb_outage_code_issue_time,\r\n"
			+ "cb_outage_code_execution_time,\r\n"
			+ "cb_request_status_id,\r\n"
			+ "outage_tag,\r\n"
			+ "cb_outage_code,\r\n"
			+ "emergency_outage_reason,\r\n"
			+ "outage_frequency,\r\n"
			+ "previous_maintenance_date,\r\n"
			+ "site_officer_name,\r\n"
			+ "site_officer_phoneno,\r\n"
			+ "utility_remarks,\r\n"
			+ "outage_impact_area,\r\n"
			+ "cb_outage_updated_oracle_time,\r\n"
			+ "oracle_record_id,\r\n"
			+ "other_ldc_codes,\r\n"
			+ "outage_code_issue_remarks,\r\n"
			+ "outage_tag_id)\r\n"
			+ "values\r\n"
			+ "(:entity_id, :element_id,\r\n"
			+ ":element_name,\r\n"
			+ ":element_type,\r\n"
			+ ":requester_name,\r\n"
			+ ":requester_id,\r\n"
			+ ":start_date,\r\n"
			+ ":end_date,\r\n"
			+ ":requester_remarks,\r\n"
			+ ":cb_outage_code_requested_time,\r\n"
			+ ":cb_outage_code_issue_time,\r\n"
			+ ":cb_outage_code_execution_time,\r\n"
			+ ":cb_request_status_id,\r\n"
			+ ":outage_tag,\r\n"
			+ ":cb_outage_code,\r\n"
			+ ":emergency_outage_reason,\r\n"
			+ ":outage_frequency,\r\n"
			+ ":previous_maintenance_date,\r\n"
			+ ":site_officer_name,\r\n"
			+ ":site_officer_phoneno,\r\n"
			+ ":utility_remarks,\r\n"
			+ ":outage_impact_area,\r\n"
			+ ":cb_outage_updated_oracle_time,\r\n"
			+ ":oracle_record_id,\r\n"
			+ ":other_ldc_codes,\r\n"
			+ ":outage_code_issue_remarks,\r\n"
			+ ":outage_tag_id)";
	
	//Fetch emergency revival code cancellation requests (to be marked obsolete)
	/*public static final String sqlFetchEmergencyRevivalCancelReq="select * from gridindia.emergency_outage_requests where\r\n"
	+ "cb_request_status_id in (16, 22) and cb_revival_code_execution_time is null and cb_revival_code_issue_time is not null and\r\n"
	+ "cb_revived_code is not null order by cb_revival_code_issue_time desc";*/
	
	//Select one request to approve cancellation
	public static final String sqlSelectRequestEmergencyRevivalCancel="select * from gridindia.emergency_outage_requests\r\n"
	+ "where cb_request_status_id in (16, 22) and emergency_request_id=:emergencyReqId and cb_revival_code_execution_time is null\r\n"
	+ "and cb_revival_code_issue_time is not null and cb_revived_code is not null";
	
	//Approve emergency revival cancellation request
	public static final String sqlApproveEmergencyRevivalCancel="update gridindia.emergency_outage_requests set\n"
	+ "cb_request_status_id=17 where emergency_request_id=:emergencyReqId and cb_request_status_id in (16, 22) and\n"
	+ "cb_revived_code is not null and cb_revival_code_execution_time is null";
	
	//Failed revival
	public static final String sqlFailedRevival="update gridindia.emergency_outage_requests set\n"
	+ "cb_request_status_id=23 where emergency_request_id=:emergencyReqId and cb_request_status_id=16 and\n"
	+ "cb_revived_code is not null and cb_revival_code_execution_time is null";
	
	//Update multiple emergency outage execution timings at once
	public static final String sqlMultipleEmergencyOutageExecution="update gridindia.emergency_outage_requests set\r\n"
	+ "cb_outage_code_execution_time=:inputExecutionTime, cb_request_status_id=8 where cb_request_status_id in (6, 8) and\r\n"
	+ "emergency_request_id=:emergencyRequestId";
	
	//Update multiple emergency revival execution timings at once
	public static final String sqlMultipleEmergencyExecutionRevival="update gridindia.emergency_outage_requests set\r\n"
	+ "cb_revival_code_execution_time=:inputRevivalExecutionTime, cb_request_status_id=18 where\r\n"
	+ "cb_request_status_id in (16, 18) and emergency_request_id=:emergencyRequestId";
	
	//Get region ID from emergency outage requester username
	/*public static final String sqlGetRegionIdFromUserDetailsTable="select region_id from gridindia.user_details\r\n"
	+ "where user_name=:userName";*/
	
	//Extract the record that is to be pushed to Oracle
	public static final String sqlExtractDataToBeFedInOracle="select * from gridindia.emergency_outage_requests where\r\n"
	+ "emergency_request_id=:emergencyRequestId";
	
	//Update sb_request_status_id to pushed to oracle
	public static final String sqlUpdatingPostgresAfterOracleInsertion="update gridindia.emergency_outage_requests set\r\n"
	+ "cb_outage_updated_oracle_time=current_timestamp, cb_request_status_id=9, oracle_record_id=:oracleRecordId where\r\n"
	+ "emergency_request_id=:emergencyRequestId and cb_outage_updated_oracle_time is null";
	
	//Fetch revival code execution time to enter into Oracle
	public static final String sqlGetRevivalCodeExecutionTimeEmergency="select cb_revival_code_execution_time from\r\n"
	+ "gridindia.emergency_outage_requests where emergency_request_id=:emergencyRequestId";
	
	// Push revival date & time to Reporting Software Database
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase
	public static final String sqlUpdateRevivalDateTimeinPostgresEmergency="update gridindia.emergency_outage_requests\r\n"
	+ "set cb_revival_updated_oracle_time=current_timestamp, cb_request_status_id=19 where\r\n"
	+ "emergency_request_id=:emergencyRequestId";
	
	//Get record ID for revival
	public static final String sqlFetchEmergencyOracleId="select oracle_record_id from\r\n"
	+ "gridindia.emergency_outage_requests eor where eor.emergency_request_id=:emergencyRequestId";
	
	//update remarks after push to oracle
	public static final String sqlUpdateRemarksAfterPTO="update gridindia.emergency_outage_requests\r\n"
			+ "set requester_remarks=:requester_remarks,\r\n"
			+ "emergency_outage_reason=:emergency_outage_reason,\r\n"
			+ "utility_remarks=:utility_remarks,\r\n"
			+ "sldc_remarks=:sldc_remarks,\r\n"
			+ "outage_impact_area=:outage_impact_area,\r\n"
			+ "outage_code_issue_remarks=:outage_code_issue_remarks\r\n"
			+ "where emergency_request_id=:emergency_request_id";
	
	//get monthly emergency outage details(RM)
	public static final String sqlMonthlyEmergencyOutageDetailsMis= "SELECT * FROM gridindia.emergency_outage_requests " +
            "WHERE cb_outage_code IS NOT NULL " +
            "AND EXTRACT(MONTH FROM cb_outage_code_issue_time) = :monthNumber " +
            "ORDER BY cb_outage_code_issue_time DESC";
	/************************************EMERGENCY OUTAGE END********************************************/
	
	/************************************FORCED OUTAGE START********************************************/
	
	//Forced revival count operator revival requests homepage table
	public static final String sqlGetForcedRevivalCount="SELECT pending_revival_values, consent_pending_values,"
	+ "charging_due FROM gridindia.forced_revival_pending_requests()";
	
	//Voltage regulation outage requests from stakeholder table
	public static final String sqlForcedOutageTable="select * from gridindia.forced_outage_requests where\r\n"
			+ "cb_request_status_id not in\r\n"
			+ "(1, 2, 3, 4, 5) order by cb_outage_code_issue_time desc nulls last limit 200";
	
	//All forced records between dates
	public static final String sqlAllForcedRecordsBetweenDates="select * from gridindia.forced_outage_requests\r\n"
			+ "where cb_request_status_id not in (1, 2, 3, 4, 5) and date(cb_outage_code_issue_time)\r\n"
			+ "between :fromDate and :toDate order by cb_outage_code_issue_time desc nulls last";
	
			/*"SELECT \r\n"
			+ "    for2.forced_request_id,\r\n"
			+ "    for2.element_name, \r\n"
			+ "    for2.element_type, \r\n"
			+ "    for2.issueby_name, \r\n"
			+ "    for2.outage_start_date, \r\n"
			+ "    for2.outage_end_date,\r\n"
			+ "    for2.cb_outage_code_issue_time, \r\n"
			+ "    for2.cb_outage_code_execution_time, \r\n"
			+ "    for2.cb_request_status_id,\r\n"
			+ "    for2.cb_outage_code_requested_time, \r\n"
			+ "    for2.cb_revival_code_requested_time, \r\n"
			+ "    for2.cb_revival_code_issue_time,\r\n"
			+ "    for2.cb_revival_code_execution_time, \r\n"
			+ "    for2.cb_updated_oracle, \r\n"
			+ "    for2.cb_outage_code, \r\n"
			+ "    for2.cb_revived_code,\r\n"
			+ "    for3.forced_outage_reason, \r\n"
			+ "    for2.requester_name, \r\n"
			+ "    for2.requester_remarks, \r\n"
			+ "    for2.requester_revival_remarks,\r\n"
			+ "    for2.cb_outage_updated_oracle_time, \r\n"
			+ "    for2.oracle_record_id, \r\n"
			+ "    for2.cb_revival_updated_oracle_time,\r\n"
			+ "    for2.stakeholder_vr_reason, \r\n"
			+ "    for2.other_ldc_codes_outage, \r\n"
			+ "    for2.other_ldc_codes_revival \r\n"
			+ "FROM \r\n"
			+ "    gridindia.forced_outage_requests for2\r\n"
			+ "INNER JOIN \r\n"
			+ "    gridindia.forced_outage_reason for3 \r\n"
			+ "ON \r\n"
			+ "    for2.fr_reason_id = for3.forced_reason_id \r\n"
			+ "ORDER BY \r\n"
			+ "    for2.cb_outage_code_requested_time DESC NULLS LAST";*/
			
			
			/*"select for2.forced_request_id,\r\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\r\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\r\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\r\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\r\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\r\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\r\n"
	+ "for2.stakeholder_vr_reason, for2.other_ldc_codes_outage, for2.other_ldc_codes_revival from\r\n"
	+ "gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\r\n"
	+ "for2.fr_reason_id=for3.forced_reason_id order by for2.cb_outage_code_requested_time desc nulls last";*/
	
	//Forced outage view button API
	public static final String sqlForcedOutageRequest="select * from gridindia.forced_outage_requests where\r\n"
			+ "forced_request_id=:forcedRequestId";
			
			/*"select for2.forced_request_id,\r\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\r\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\r\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\r\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\r\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\r\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\r\n"
	+ "for2.stakeholder_vr_reason, for2.other_ldc_codes_outage, for2.other_ldc_codes_revival from\r\n"
	+ "gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\r\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.forced_request_id=:forcedRequestId";*/
	
	//Voltage regulation requests from stakeholder on operator homepage
	public static final String sqlPendingVoltageRegulationFromStakeholder="select * from gridindia.forced_outage_requests\r\n"
			+ "where cb_request_status_id in (1, 2, 3, 4, 5) order by cb_outage_code_requested_time desc nulls last";
			
			/*"select for2.forced_request_id,\r\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\r\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\r\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\r\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\r\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\r\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\r\n"
	+ "for2.stakeholder_vr_reason, for2.other_ldc_codes_outage, for2.other_ldc_codes_revival from\r\n"
	+ "gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where for2.cb_request_status_id in\r\n"
	+ "(1, 2, 3, 4, 5) and for2.fr_reason_id=for3.forced_reason_id order by for2.cb_outage_code_requested_time desc";*/
	
	//Get selected forced outage record for view issued codes page (will be marked obsolete)
	/*public static final String sqlSelectForcedOutageViewCodes="select for2.forced_request_id,\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.forced_request_id=:forcedRequestId and (for2.cb_outage_code is\n"
	+ "not null or for2.cb_revived_code is not null)";*/
	
	//Fetch the details of elements that are out in Oracle, but no records are present in PostgreSQL forced outage
	public static final String sqlInsertPreCodebookOutElementsForced="insert into gridindia.forced_outage_requests\r\n"
	+ "(oracle_record_id, entity_id, element_id, element_type, element_name, cb_outage_code_execution_time,\r\n"
	+ "requester_remarks, cb_request_status_id, issueby_name, issueby_id, fr_reason_id)\r\n"
	+ "values\r\n"
	+ "(:id, :entity_id, :element_id, :elementType, :elementname, :cb_outage_code_execution_time,\r\n"
	+ ":reason, :status_id, :issueby_name, :issueby_id, :fr_reason_id)";
	//requester_id, :requester_id
	
	//Check if element is already present for revival in PG DB forced outage
	public static final String sqlGetForcedElementOracleIdList="select oracle_record_id from\r\n"
	+ "gridindia.forced_outage_requests where oracle_record_id is not null";
	
	//Fetch the details of elements that are out in Oracle, but no records are present in PostgreSQL forced outage
	public static final String sqlInsertPreCodebookOutElementsApproved="insert into gridindia.approved_outage_requests\r\n"
			+ "(oracle_record_id,entity_id,element_id,\r\n"
			+ "elementtype,element_name,cb_outage_code_execution_time,requester_remarks,shutdown_tag,\r\n"
			+ "cb_request_status_id, id)\r\n"
			+ "values\r\n"
			+ "(:id,:entity_id,:element_id,\r\n"
			+ ":elementType,:elementname,:cb_outage_code_execution_time,:reason,:shutdown_tag,\r\n"
			+ "9,:SHUTDOWNREQUEST_ID)";
	//id, :id,
	
	//Check if element is already present for revival in PG DB approved outage
	public static final String sqlGetApprovedElementOracleIdList="select oracle_record_id from\r\n"
	+ "gridindia.approved_outage_requests where oracle_record_id is not null";
	
	//Check if element is already present for revival in PG DB approved outage(RM)
		public static final String sqlGetApprovedElementOracleIdList2="select id from\r\n"
		+ "gridindia.approved_outage_requests where id is not null";
	
	//Get forced outage reason
	/*public static final String getForcedOutageReason="select forced_outage_reason from gridindia.forced_outage_reason\r\n"
	+ "where activation_status=1";*/
	
	//Get element type list for new code issue
	public static final String sqlGetElementTypeList="select\r\n"
			+ "entity_id as id,\r\n"
			+ "element_type_name as element_name\r\n"
			+ "from gridindia.element_type\r\n"
			+ "where is_active=1\r\n"
			+ "order by element_name";
		
	//New request for forced outage
	public static final String newRequestForForcedOutage="insert into gridindia.forced_outage_requests(fr_reason_id,\r\n"
	+ "entity_id, element_type, element_id, element_name, cb_outage_code_issue_time, cb_request_status_id,\r\n"
	+ "cb_outage_code_requested_time, issueby_name, issueby_id, requester_remarks, cb_outage_code, forced_reason_name,\r\n"
	+ "other_ldc_codes_outage, requester_name, requester_id) values(:reasonId, :entityId, :elementType, :elementId,\r\n"
	+ ":elementName, CURRENT_TIMESTAMP, 6, CURRENT_TIMESTAMP, :operator_name, :operator_id, :remarks,\r\n"
	+ ":cbForcedOutageCode, :reason, :otherLDCCodes, :stakeholder_name, :stakeholder_id) returning forced_request_id";
	//outage_start_date, outage_end_date, 
	//:startDate, :endDate,

	//Fetch reason ID to insert into forced_outage_requests
	/*public static final String fetchReasonId="select forced_reason_id from gridindia.forced_outage_reason where\r\n"
	+ "forced_outage_reason=:reason";*/
	
	//Fetch user ID to insert into forced_outage_requests
	public static final String fetchUserId="select user_id from gridindia.user_details where user_name=:userName";
	
	//Get list of pending voltage regulation requests from stakeholder (will be marked obsolete)
	/*public static final String sqlGetVRRequestListFromST="select for2.forced_request_id,\r\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\r\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\r\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\r\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\r\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\r\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\r\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\r\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.cb_request_status_id=1 and for2.cb_outage_code is null and\r\n"
	+ "for2.cb_outage_code_requested_time is not null order by for2.cb_outage_code_requested_time desc";*/
	
	//Get selected pending voltage regulation requests from stakeholder (will be marked obsolete)
	/*public static final String sqlGetVRSelectedRequestFromST="select for2.forced_request_id,\r\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\r\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\r\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\r\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\r\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\r\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\r\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\r\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.cb_request_status_id=1 and for2.cb_outage_code is null and\r\n"
	+ "for2.cb_outage_code_requested_time is not null and for2.forced_request_id=:forcedRequestId";*/
	
	//Create outage code for voltage regulations request from stakeholder
	public static final String sqlCreateOutageCodeForVRFromST="UPDATE gridindia.forced_outage_requests\r\n"
			+ "SET \r\n"
			+ "    cb_outage_code_issue_time = CURRENT_TIMESTAMP,\r\n"
			+ "    cb_request_status_id = 6,\r\n"
			+ "    cb_outage_code = :cbForcedOutageCode,\r\n"
			+ "    issueby_name = :issueByName,\r\n"
			+ "    issueby_id = :issueById,\r\n"
			+ "    other_ldc_codes_outage = :otherLDCCodes,\r\n"
			+ "    fr_reason_id=:reasonId,\r\n"
			+ "    forced_reason_name=:reason\r\n"
			+ "WHERE\r\n"
			+ "    cb_request_status_id IN (1, 2, 3, 4, 5)\r\n"
			+ "    AND cb_outage_code_issue_time IS NULL\r\n"
			+ "    AND cb_outage_code IS NULL\r\n"
			+ "    AND cb_outage_code_requested_time IS NOT NULL\r\n"
			+ "    AND forced_request_id = :forcedRequestId";
	
	//Deny voltage regulation request from stakeholder
	public static final String sqlDenyVRRequestFromST="update gridindia.forced_outage_requests set\r\n"
	+ "cb_request_status_id=10 where forced_request_id=:forcedRequestId and cb_request_status_id in (1, 2, 3, 4, 5)";
	
	//Get list of requests for updating outage execution time (will be marked obsolete)
	/*public static final String getListOfForcedRequestsForUpdatingOutageExecutionTime="select for2.forced_request_id,\r\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\r\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\r\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\r\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\r\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\r\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\r\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\r\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.cb_request_status_id in (6, 8) and for2.cb_outage_code is not\r\n"
	+ "null and for2.cb_outage_code_issue_time is not null order by for2.cb_outage_code_issue_time desc";*/
					
	//Get Selected Request For Updating Execution Time (will be marked obsolete)
	/*public static final String getSelectedForcedRequestForUpdatingExecutionTime="select for2.forced_request_id,\r\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\r\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\r\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\r\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\r\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\r\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\r\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\r\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.cb_request_status_id in (6, 8) and\r\n"
	+ "for2.forced_request_id=:forcedRequestId and for2.cb_outage_code is not null and for2.cb_outage_code_issue_time\r\n"
	+ "is not null";*/
					
	//Update outage execution time
	public static final String updateForcedOutageCodeExecutionTime="update gridindia.forced_outage_requests set\r\n"
	+ "cb_outage_code_execution_time=:cbOutageCodeExecutionTime, cb_request_status_id=8 where\r\n"
	+ "forced_request_id=:forcedRequestId and cb_request_status_id in (6, 8)";
	
	//Fetch forced outage requests for revival from stakeholder (will be marked obsolete)
	/*public static final String sqlForcedReqsEligibleForRevival="select for2.forced_request_id,\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,for2.other_ldc_codes_revival,\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,for2.other_ldc_codes_outage,\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.cb_request_status_id in (11, 12, 13, 14, 15) and\n"
	+ "for2.cb_revival_code_requested_time is not null order by for2.cb_revival_code_requested_time desc";*/
		
	//Select one request from the above list (will be marked obsolete)
	/*public static final String sqlDisplaySelectedForcedRequestForRevival="select for2.forced_request_id,\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,for2.other_ldc_codes_revival,\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id, for2.other_ldc_codes_outage,\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.cb_request_status_id in (11, 12, 13, 14, 15) and\n"
	+ "for2.forced_request_id=:forcedRequestId and for2.cb_revival_code_requested_time is not null";*/
	
	//Fetch requester id from forced request id
	public static final String sqlFetchRequesterIdFromForcedRequestId="select requester_id from\r\n"
	+ "gridindia.forced_outage_requests where forced_request_id=:forcedRequestId";
	
	//Get element type from forced request ID
	public static final String getElementTypeFromForcedReqId="select element_type from gridindia.forced_outage_requests\r\n"
	+ "where forced_request_id=:forcedReqId";
	
	//Get element name from forced request ID
	public static final String getElementNameFromForcedReqId="select element_name from gridindia.forced_outage_requests\r\n"
	+ " where forced_request_id=:forcedReqId";
	
	//Get consent usernames from element type and element name, common with emergency request

	//Insert forced_req_id, requester ID and user ID's from whom consent is to be taken  
	public static final String insertRevivalConsentMappingForced="insert into gridindia.consent_mapping(request_id,\r\n"
	+ "requested_by, requested_user_id, request_type) values(:forcedRequestId, :requesterUserId, :requestedUserId, 'r')";
	
	//Get cb_request_status_id to identify if consent was asked earlier
	public static final String sqlGetRequestStatusForConsent="select cb_request_status_id from\r\n"
	+ "gridindia.forced_outage_requests where forced_request_id=:forcedRequestId";

	//Update cb_request_status_id to consent requested
	public static final String updateForcedRevivalConsentAsked="update gridindia.forced_outage_requests set\r\n"
	+ "cb_request_status_id=13 where forced_request_id=:forcedReqId";
	
	//Deny forced outage request revival
	public static final String sqlDenyForcedReqRevival="update gridindia.forced_outage_requests set\r\n"
	+ "cb_request_status_id=20 where forced_request_id=:forcedReqId";

	//Issue revival code
	public static final String sqlIssueForcedRevivalCode="update gridindia.forced_outage_requests\r\n"
			+ "set\r\n"
			+ "cb_revived_code=:cbRevivalCode,\r\n"
			+ "cb_revival_code_issue_time=CURRENT_TIMESTAMP,\r\n"
			+ "issueby_name=:issueby_name,\r\n"
			+ "other_ldc_codes_revival=:otherLDCCodes,\r\n"
			+ "cb_request_status_id=16,\r\n"
			+ "issueby_id=:issueby_id\r\n"
			+ "where\r\n"
			+ "forced_request_id=:forcedReqId";

	//Fetch list of forced outage revival requests eligible for revival code execution time (will be marked obsolete)
	/*public static final String sqlFetchListForcedRevivalExecution="select for2.forced_request_id,\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.cb_request_status_id in (16, 18) and for2.cb_revived_code\n"
	+ "is not null and for2.cb_revival_code_issue_time is not null order by for2.cb_revival_code_issue_time desc";*/

	//Select one revival request from the above list (will be marked obsolete)
	/*public static final String sqlDisplaySelectedForcedForCodeExecution="select for2.forced_request_id,\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\n"
	+ "for2.forced_request_id=:forcedReqId and for2.fr_reason_id=for3.forced_reason_id and for2.cb_request_status_id in\n"
	+ "(16, 18) and for2.cb_revived_code is not null";*/

	//Update revival code execution time as and when required
	public static final String updateForcedOutageRevivalExecutionTime="update gridindia.forced_outage_requests set\r\n"
	+ "cb_revival_code_execution_time=:cbRevivalCodeExecutionTime, cb_request_status_id=18 where\r\n"
	+ "forced_request_id=:forcedReqId and cb_request_status_id in (16, 18)";
	
	//Fetch outage cancellation requests from stakeholder (will be marked obsolete)
	/*public static final String sqlFetchCancelForcedReqListFromStakeHolder="select for2.forced_request_id,\r\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\r\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\r\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\r\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\r\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\r\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\r\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\r\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.cb_request_status_id in (6, 21) and for2.cb_outage_code is not null and\r\n"
	+ "for2.cb_outage_code_issue_time is not null and for2.cb_outage_code_execution_time is null\r\n"
	+ "order by for2.cb_outage_code_issue_time desc";*/
	
	//Select one from the above list (will be marked obsolete)
	/*public static final String sqlSelectCancelForcedReqFromStakeHolder="select for2.forced_request_id,\r\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\r\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\r\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\r\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\r\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\r\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\r\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\r\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.cb_request_status_id in (6, 21) and for2.forced_request_id=:forcedReqId\r\n"
	+ "and for2.cb_outage_code is not null and for2.cb_outage_code_execution_time is null";*/
	
	//Approve cancellation of outage code
	public static final String sqlApproveForcedOutageCancel="update gridindia.forced_outage_requests set\r\n"
	+ "cb_request_status_id=7 where forced_request_id=:forcedReqId and cb_request_status_id in (6, 21) and\r\n"
	+ "cb_outage_code is not null and cb_outage_code_execution_time is null and cb_outage_code_issue_time is not null\r\n"
	+ "and cb_outage_code_requested_time is not null";
	
	//Fetch revival cancellation requests from stakeholder (will be marked obsolete)
	/*public static final String sqlFetchForcedRevivalCancelFromStakeholder="select for2.forced_request_id,\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.cb_request_status_id in (16, 22) and for2.cb_revived_code is not null and\n"
	+ "for2.cb_revival_code_execution_time is null order by for2.cb_revival_code_issue_time desc";*/
	
	//Select one request from the above list (will be marked obsolete)
	/*public static final String sqlSelectOneForcedRevivalCancelReqFromSH="select for2.forced_request_id,\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.cb_request_status_id in (16, 22) and for2.forced_request_id=:forcedReqId\n"
	+ "and for2.cb_revived_code is not null and for2.cb_revival_code_execution_time is null";*/
	
	//Approve forced revival cancellation
	public static final String sqlApproveForcedRevivalCancel="update gridindia.forced_outage_requests set\n"
	+ "cb_request_status_id=17 where forced_request_id=:forcedReqId and cb_request_status_id in (16, 22) and\n"
	+ "cb_revived_code is not null and cb_revival_code_execution_time is null and cb_revival_code_issue_time is not null";
	
	//Failed revival
	public static final String sqlFailedRevivalForced="update gridindia.forced_outage_requests set\n"
	+ "cb_request_status_id=23 where forced_request_id=:forcedReqId and cb_request_status_id=16 and\n"
	+ "cb_revived_code is not null and cb_revival_code_execution_time is null and cb_revival_code_issue_time is not null";
	
	//update requester id, requester name, issue by id and issue by name
	public static final String sqlUpdateSTAndOPNameAndId="update forced_outage_requests\r\n"
			+ "set\r\n"
			+ "requester_id=:requester_id,\r\n"
			+ "requester_name=:requester_name,\r\n"
			+ "issueby_id=:issueby_id,\r\n"
			+ "issueby_name=:issueby_name,\r\n"
			+ "fr_reason_id=:fr_reason_id,\r\n"
			+ "forced_reason_name=:forced_reason_name\r\n"
			+ "where\r\n"
			+ "forced_request_id=:forced_request_id";
	
	//Get all the outage details to create a new row for revival after revival code is cancelled
	public static final String sqlFetchOutageDetailsForNewRevival="select entity_id,\r\n"
			+ "element_id,\r\n"
			+ "element_name,\r\n"
			+ "element_type,\r\n"
			+ "issueby_name,\r\n"
			+ "issueby_id,\r\n"
			+ "cb_outage_code_issue_time,\r\n"
			+ "cb_outage_code_execution_time,\r\n"
			+ "cb_outage_code_requested_time,\r\n"
			+ "cb_outage_code,\r\n"
			+ "fr_reason_id,\r\n"
			+ "requester_name,\r\n"
			+ "requester_id,\r\n"
			+ "requester_remarks,\r\n"
			+ "cb_outage_updated_oracle_time,\r\n"
			+ "oracle_record_id,\r\n"
			+ "stakeholder_vr_reason,\r\n"
			+ "other_ldc_codes_outage\r\n"
			+ "from gridindia.forced_outage_requests\r\n"
			+ "where forced_request_id=:forcedReqId";
	
	//From the above selected forced outage record, create a new one for revival, after revival is cancelled
	public static final String sqlCreateNewForcedOutageRecordForRevival="insert into gridindia.forced_outage_requests\r\n"
			+ "(entity_id,\r\n"
			+ "element_id,\r\n"
			+ "element_name,\r\n"
			+ "element_type,\r\n"
			+ "issueby_name,\r\n"
			+ "issueby_id,\r\n"
			+ "cb_outage_code_issue_time,\r\n"
			+ "cb_outage_code_execution_time,\r\n"
			+ "cb_request_status_id,\r\n"
			+ "cb_outage_code_requested_time,\r\n"
			+ "cb_outage_code,\r\n"
			+ "fr_reason_id,\r\n"
			+ "requester_name,\r\n"
			+ "requester_id,\r\n"
			+ "requester_remarks,\r\n"
			+ "cb_outage_updated_oracle_time,\r\n"
			+ "oracle_record_id,\r\n"
			+ "stakeholder_vr_reason,\r\n"
			+ "other_ldc_codes_outage,\r\n"
			+ "forced_reason_name)\r\n"
			+ "values\r\n"
			+ "(:entity_id,\r\n"
			+ ":element_id,\r\n"
			+ ":element_name,\r\n"
			+ ":element_type,\r\n"
			+ ":issueby_name,\r\n"
			+ ":issueby_id,\r\n"
			+ ":cb_outage_code_issue_time,\r\n"
			+ ":cb_outage_code_execution_time,\r\n"
			+ ":cb_request_status_id,\r\n"
			+ ":cb_outage_code_requested_time,\r\n"
			+ ":cb_outage_code,\r\n"
			+ ":fr_reason_id,\r\n"
			+ ":requester_name,\r\n"
			+ ":requester_id,\r\n"
			+ ":requester_remarks,\r\n"
			+ ":cb_outage_updated_oracle_time,\r\n"
			+ ":oracle_record_id,\r\n"
			+ ":stakeholder_vr_reason,\r\n"
			+ ":other_ldc_codes_outage,\r\n"
			+ ":forced_reason_name)";
	
	//Update multiple forced outage execution timings at once
	public static final String sqlMultipleForcedOutageExecution="update gridindia.forced_outage_requests set\n"
	+ "cb_outage_code_execution_time=:inputExecutionTime, cb_request_status_id=8 where cb_request_status_id in (6, 8) and\n"
	+ "forced_request_id=:forcedRequestId";
	
	//Update multiple forced revival execution timings at once
	public static final String sqlMultipleForcedExecutionRevival="update gridindia.forced_outage_requests set\n"
	+ "cb_revival_code_execution_time=:inputRevivalExecutionTime, cb_request_status_id=18 where\n"
	+ "cb_request_status_id in (16, 18) and forced_request_id=:forcedRequestId";
	
	//Get the data that is to be sent to Oracle
	public static final String sqlextractDataToBeFedInOracleForced="select forced_request_id, entity_id, element_id,\n"
	+ "element_name, element_type, issueby_name, issueby_id, outage_start_date, outage_end_date, cb_inserted_on,\n"
	+ "cb_outage_code_issue_time, cb_outage_code_execution_time, cb_request_status_id, cb_outage_code_requested_time,\n"
	+ "cb_revival_code_requested_time, cb_revival_code_issue_time, cb_revival_code_execution_time, cb_updated_oracle,\n"
	+ "cb_outage_code, cb_revived_code, fr_reason_id, requester_name, requester_id, requester_remarks,\n"
	+ "requester_revival_remarks from gridindia.forced_outage_requests where forced_request_id=:forcedRequestId";
	
	//Update cb_request_status_id to Pushed outage data to Oracle
	public static final String sqlUpdatingPostgresAfterOracleInsertionForced="update gridindia.forced_outage_requests set\n"
	+ "cb_outage_updated_oracle_time=current_timestamp, cb_request_status_id=9, oracle_record_id=:oracleRecordId where\n"
	+ "forced_request_id=:forcedRequestId and cb_outage_updated_oracle_time is null";
	
	//Fetch revival code execution time to enter into Oracle
	public static final String sqlGetRevivalCodeExecutionTimeForced="select cb_revival_code_execution_time from\r\n"
	+ "gridindia.forced_outage_requests where forced_request_id=:forcedReqId";
	
	// Push revival date & time to Reporting Software Database
	public static final String sqlUpdateRevivalDateTimeinPostgresForced="update gridindia.forced_outage_requests set\r\n"
	+ "cb_revival_updated_oracle_time=current_timestamp, cb_request_status_id=19 where forced_request_id=:forcedReqId";
	
	//Get oracle record ID
	public static final String sqlFetchForcedOracleId="select oracle_record_id from gridindia.forced_outage_requests\r\n"
	+ "where forced_request_id=:forcedRequestId";
	
	//Update forced outage remarks
	public static final String sqlUpdateForcedRemarks="update gridindia.forced_outage_requests\r\n"
			+ "set requester_remarks=:requester_remarks,\r\n"
			+ "stakeholder_vr_reason=:stakeholder_vr_reason\r\n"
			+ "where forced_request_id=:forced_request_id";
	
	//Fetch historic forced outage record list (not in use)
	/*public static final String sqlFetchHistoricalForcedOutagesList="select for2.forced_request_id,\r\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\r\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\r\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\r\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\r\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\r\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\r\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\r\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.cb_request_status_id in (7, 9, 19) and\r\n"
	+ "for2.cb_outage_code_requested_time is not null order by for2.cb_outage_code_requested_time desc";*/
	
	//Select one historic forced outage record (not in use)
	/*public static final String sqlFetchSelectedHistoricalForcedOutages="select for2.forced_request_id,\r\n"
	+ "for2.element_name, for2.element_type, for2.issueby_name, for2.outage_start_date, for2.outage_end_date,\r\n"
	+ "for2.cb_outage_code_issue_time, for2.cb_outage_code_execution_time, for2.cb_request_status_id,\r\n"
	+ "for2.cb_outage_code_requested_time, for2.cb_revival_code_requested_time, for2.cb_revival_code_issue_time,\r\n"
	+ "for2.cb_revival_code_execution_time, for2.cb_updated_oracle, for2.cb_outage_code, for2.cb_revived_code,\r\n"
	+ "for3.forced_outage_reason, for2.requester_name, for2.requester_remarks, for2.requester_revival_remarks,\r\n"
	+ "for2.cb_outage_updated_oracle_time, for2.oracle_record_id, for2.cb_revival_updated_oracle_time,\r\n"
	+ "for2.stakeholder_vr_reason from gridindia.forced_outage_requests for2, gridindia.forced_outage_reason for3 where\r\n"
	+ "for2.fr_reason_id=for3.forced_reason_id and for2.cb_request_status_id in (7, 9, 19) and\r\n"
	+ "for2.cb_outage_code_requested_time is not null and for2.forced_request_id=:forcedRequestId";*/
	
	//Fetch cancelled codes for all outages
	/*public static final String sqlGetListOfCancelledCodesRepo="select * from\r\n"
			+ "gridindia.combined_issue_code_status_cancelled";*/
	
	/************************************FORCED OUTAGE END********************************************/
	
	/************************************ELEMENT TRIP START********************************************/
	
	//Get count of revival pending elements for tripping, along revival consent pending
	public static final String sqlGetTrippingRevivalCount="SELECT pending_revival_values, consent_pending_values,"
	+ "charging_due FROM gridindia.element_trip_details_revival_pending_requests()";
	
	//Get list of tripping and reclosure records for operator homepage
	public static final String sqlForcedOutageOperatorHomepageTable="select * from\r\n"
	+ "gridindia.autorecloser_elementtrip_details order by inserted_time desc";
	
	//Get selected tripping or reclosure record details for operator homepage
	/*public static final String sqlForcedOutageOperatorHomepageTableViewButton="select * from\r\n"
	+ "gridindia.autorecloser_elementtrip_details where id=:requestId";*/
	
			/*"select\r\n"
			+ "arc_id as id,\r\n"
			+ "element_name as element_name,\r\n"
			+ "element_trip_time as element_trip_time,\r\n"
			+ "stakeholder_remarks as remarks,\r\n"
			+ "cb_inserted_on as inserted_time,\r\n"
			+ "'RECLOSER' as outage_type\r\n"
			+ "from gridindia.auto_recloser_case\r\n"
			+ "union all\r\n"
			+ "select\r\n"
			+ "element_id as id,\r\n"
			+ "element_name as element_name,\r\n"
			+ "element_trip_time as element_trip_time,\r\n"
			+ "requester_remarks as remarks,\r\n"
			+ "cb_inserted_on as inserted_time,\r\n"
			+ "'TRIPPING' as outage_type\r\n"
			+ "from gridindia.element_trip_details\r\n"
			+ "order by inserted_time desc";*/
	
	
	//Fetch the list of all pending element tripping events that are not marked as out
	public static final String sqlListOfElementTripEvents="select * from gridindia.element_trip_details\r\n"
			+ "where cb_request_status_id in (1, 8) order by cb_inserted_on desc";
	
	//Get the remaining element trip events that are marked as out
	public static final String sqlListOfElementTripEventsForRevival="select * from gridindia.element_trip_details\r\n"
			+ "where cb_request_status_id not in (1, 8, -1) order by element_trip_time desc limit 200";
	
	//Get the remaining element trip events that are marked as out between input dates
	public static final String sqlListOfElementTripEventsBetweenDates="select * from gridindia.element_trip_details\r\n"
			+ "where cb_request_status_id not in (1, 8) and element_trip_time is not null and\r\n"
			+ "date(element_trip_time) between :fromDate and :toDate order by element_trip_time desc";
	
	//Select one event from the above list
	public static final String sqlSelectElementTripEvent="select * from gridindia.element_trip_details where\r\n"
	+ "element_trip_event_id=:tripEventID";
	
	//Approve element tripping event
	public static final String sqlApproveElementTrippingEvent="update gridindia.element_trip_details set\r\n"
	+ "cb_request_status_id=8, operator_remarks=:operatorRemarks, operator_approved_time=CURRENT_TIMESTAMP,\r\n"
	+ "element_trip_time=:elementTripTime, requester_remarks=:requester_remarks\r\n"
	+ "where element_trip_event_id=:tripEventID and cb_request_status_id in (1, 8)";
	
	//Fetch the row to be pushed to Oracle to mark element as out
	public static final String sqlFetchTrippingRecordPushToOracle="select element_trip_event_id, entity_id, element_id,\r\n"
	+ "element_name, element_trip_time, expected_revival_time from gridindia.element_trip_details where element_trip_event_id=:tripEventId";
	
	//Fetch requester id from tripping event id
	public static final String sqlFetchRequesterIdFromTrippingId="select user_id from\r\n"
	+ "gridindia.element_trip_details where element_trip_event_id=:tripEventId";
	
	//Get element type from forced request ID
	public static final String getElementTypeFromTripEventId="select element_type from gridindia.element_trip_details\r\n"
	+ "where element_trip_event_id=:tripEventId";
	
	//Get element name from forced request ID
	public static final String getElementNameFromTripEventId="select element_name from gridindia.element_trip_details\r\n"
	+ " where element_trip_event_id=:tripEventId";
	
	//Update cb_request_status_id to consent asked
	/*public static final String sqlUpdateTrippingRevivalConsentAsked="update gridindia.element_trip_details set\r\n"
	+ "cb_request_status_id=13 where element_trip_event_id=:tripEventId";*/
	
	//Fetch consent comments given by stakeholders, query used from emergency outage queries.
	
	//Update cb_request_status_id to Outage data pushed to Oracle
	public static final String sqlUpdateOutagePushedToOracleTripping="update gridindia.element_trip_details set\r\n"
	+ "cb_outage_updated_oracle_time=current_timestamp, oracle_record_id=:oracleRecordId, cb_request_status_id=9 where\r\n"
	+ "element_trip_event_id=:tripEventId and cb_outage_updated_oracle_time is null";
	
	//Issue revival code
	/*public static final String sqlIssueTrippingRevivalCode="update gridindia.element_trip_details set\r\n"
	+ "cb_revived_code=:cbRevivedCode, cb_revival_code_issue_time=CURRENT_TIMESTAMP,\r\n"
	+ "other_ldc_codes_revival=:otherLDCCodes, cb_request_status_id=16 where\r\n"
	+ "cb_request_status_id in (9, 11, 12, 13, 14, 15, 20) and element_trip_event_id=:tripEventId";*/
	
	//Get element name from tripping event ID, to check if it is already revived
	public static final String sqlGetElementNameFromTripEventId="select element_name from gridindia.element_trip_details\r\n"
	+ "where element_trip_event_id=:tripEventId";
	
	/*Deny revival
	 * Once revival is denied, the tripping outage record will be available for new revival request at stakeholder.
	 */
	/*public static final String sqlDenyTrippingRevival="update gridindia.element_trip_details set cb_request_status_id=20\r\n"
	+ "where cb_request_status_id in (11, 12, 13, 14, 15) and element_trip_event_id=:tripEventId";*/
	
	/*Approve revival code cancellation request from stakeholder.
	 * Once code is cancelled, the tripping outage record will be available for new revival request at stakeholder.
	 * Only those revival codes can be cancelled whose execution time is never entered by operator or stakeholder. 
	 */
	/*public static final String sqlCancelTrippingRevival="update gridindia.element_trip_details set\r\n"
	+ "cb_request_status_id=17 where cb_request_status_id in (16, 22) and cb_revived_code is not null and\r\n"
	+ "cb_revival_code_execution_time is null and element_trip_event_id=:tripEventId";*/
	
	//Get the tripping record whose revival code is cancelled
	/*public static final String sqlFetchTrippingRecordAfterRevivalCancel="select entity_id,\r\n"
			+ "element_id,\r\n"
			+ "element_name,\r\n"
			+ "element_type,\r\n"
			+ "user_id,\r\n"
			+ "user_name,\r\n"
			+ "element_trip_time,\r\n"
			+ "requester_remarks,\r\n"
			+ "operator_remarks,\r\n"
			+ "operator_approved_time,\r\n"
			+ "cb_outage_updated_oracle_time,\r\n"
			+ "oracle_record_id,\r\n"
			+ "expected_revival_time\r\n"
			+ "from gridindia.element_trip_details\r\n"
			+ "where element_trip_event_id=:tripEventId";*/
	
	//Insert a new record for the above one to continue with new revival process after cancellation
	/*public static final String sqlNewTrippingRecordAfterRevivalCancel="insert into gridindia.element_trip_details\r\n"
			+ "(entity_id,\r\n"
			+ "element_id,\r\n"
			+ "element_name,\r\n"
			+ "element_type,\r\n"
			+ "user_id,\r\n"
			+ "user_name,\r\n"
			+ "element_trip_time,\r\n"
			+ "requester_remarks,\r\n"
			+ "operator_remarks,\r\n"
			+ "operator_approved_time,\r\n"
			+ "cb_outage_updated_oracle_time,\r\n"
			+ "oracle_record_id,\r\n"
			+ "cb_request_status_id,\r\n"
			+ "expected_revival_time)\r\n"
			+ "values(:entity_id,\r\n"
			+ ":element_id,\r\n"
			+ ":element_name,\r\n"
			+ ":element_type,\r\n"
			+ ":user_id,\r\n"
			+ ":user_name,\r\n"
			+ ":element_trip_time,\r\n"
			+ ":requester_remarks,\r\n"
			+ ":operator_remarks,\r\n"
			+ ":operator_approved_time,\r\n"
			+ ":cb_outage_updated_oracle_time,\r\n"
			+ ":oracle_record_id,\r\n"
			+ ":cb_request_status_id,\r\n"
			+ ":expected_revival_time)";*/
	
	//Deny revival code cancellation, tripping revival request will be available for adding execution time
	/*public static final String sqlDenyCancellationTrippingRevival="update gridindia.element_trip_details set\r\n"
	+ "cb_request_status_id=16 where cb_request_status_id=22 and cb_revived_code is not null and\r\n"
	+ "cb_revival_code_execution_time is null and element_trip_event_id=:tripEventId";*/
	
	//Add or update execution time and push to oracle that the element is revived
	/*public static final String sqlTrippingRevivalExecutionTime="update gridindia.element_trip_details set\r\n"
	+ "cb_revival_code_execution_time=:trippingEventExeTime, cb_request_status_id=18 where cb_request_status_id\r\n"
	+ "in (16, 18) and element_trip_event_id=:tripEventId";*/
	
	//Fetch revival code execution time to enter into Oracle
	public static final String sqlGetTrippingRevivalTime="select cb_revival_code_execution_time from\r\n"
	+ "gridindia.element_trip_details where element_trip_event_id=:tripEventId";
	
	//Get Oracle record ID to update revival time in Oracle
	public static final String sqlfetchTripEventOracleId="select oracle_record_id from gridindia.element_trip_details\r\n"
	+ "where element_trip_event_id=:tripEventId";
	
	//Update revival push to Oracle status in PostgreSQL
	public static final String sqlUpdateRevivalPushedToOracleTripping="update gridindia.element_trip_details\r\n"
	+ "set cb_request_status_id=19, cb_revival_updated_oracle_time=current_timestamp where\r\n"
	+ "element_trip_event_id=:tripEventId";
	
	//Fetch tripping reason to change after outage but before revival
	public static final String sqlFetchTripRemarks="select requester_remarks, oracle_record_id, operator_remarks\r\n"
			+ "from gridindia.element_trip_details\r\n"
			+ "where element_trip_event_id=:element_trip_event_id";
			//+ "and cb_request_status_id>=9";
	
	//update remarks
	public static final String sqlUpdateTrippingRemarks="update gridindia.element_trip_details\r\n"
			+ "set requester_remarks=:requester_remarks,\r\n"
			+ "operator_remarks=:operator_remarks\r\n"
			+ "where element_trip_event_id=:element_trip_event_id\r\n"
			+ "and cb_request_status_id>=9";
	
	//Element Trip quaterly report(RM)
	public static final String fetchQuaterlyElementTripDetails= "SELECT entity_id, \r\n"
			+ "            element_name,  \r\n"
			+ "            voltage_category,  \r\n"
			+ "          COUNT(*) AS trip_count  \r\n"
			+ "       FROM (  \r\n"
			+ "           SELECT  \r\n"
			+ "                etd.entity_id,  \r\n"
			+ "               CASE  \r\n"
			+ "                    WHEN etd.entity_id = 14 THEN 'AC_TRANSMISSION_LINE_CIRCUIT'  \r\n"
			+ "                   WHEN etd.entity_id = 24 THEN 'BAY'  \r\n"
			+ "                  WHEN etd.entity_id = 16 THEN 'BUS'  \r\n"
			+ "                   WHEN etd.entity_id = 4  THEN 'BUS_REACTOR'  \r\n"
			+ "                  WHEN etd.entity_id = 10 THEN 'FSC'  \r\n"
			+ "                   WHEN etd.entity_id = 8  THEN 'GENERATING_UNIT'  \r\n"
			+ "                   WHEN etd.entity_id = 13 THEN 'HVDC_POLE'  \r\n"
			+ "                   WHEN etd.entity_id = 15 THEN 'HVDC_LINE_CIRCUIT'  \r\n"
			+ "                   WHEN etd.entity_id = 5  THEN 'LINE_REACTOR'  \r\n"
			+ "                   WHEN etd.entity_id = 12 THEN 'TCSC'  \r\n"
			+ "                   WHEN etd.entity_id = 9  THEN 'TRANSFORMER'  \r\n"
			+ "                   ELSE 'UNKNOWN'  \r\n"
			+ "               END AS element_name,  \r\n"
			+ "               CASE  \r\n"
			+ "                   WHEN etd.entity_id = 8 THEN  \r\n"
			+ "                       CASE  \r\n"
			+ "                           WHEN etd.cb_element_voltage IS NULL THEN 'NULL'  \r\n"
			+ "                           WHEN etd.cb_element_voltage >= 500 THEN '>= 500 MW'  \r\n"
			+ "                           ELSE '< 500 MW'  \r\n"
			+ "                       END  \r\n"
			+ "                   ELSE  \r\n"
			+ "                       CASE  \r\n"
			+ "                           WHEN etd.cb_element_voltage IS NULL THEN 'NULL'  \r\n"
			+ "                           WHEN etd.cb_element_voltage >= 765 THEN '765 kV and above'  \r\n"
			+ "                           WHEN etd.cb_element_voltage = 400 THEN '400 kV'  \r\n"
			+ "                           WHEN etd.cb_element_voltage = 220 THEN '220 kV'  \r\n"
			+ "                           WHEN etd.cb_element_voltage = 132 THEN '132 kV'  \r\n"
			+ "                           ELSE 'OTHERS'  \r\n"
			+ "                       END  \r\n"
			+ "               END AS voltage_category  \r\n"
			+ "           FROM  \r\n"
			+ "               element_trip_details etd  \r\n"
			+ "           WHERE  \r\n"
			+ "                etd.element_trip_time BETWEEN CAST(:start_date AS DATE) AND CAST(:end_date AS DATE)  \r\n"
			+ "        ) AS categorized  \r\n"
			+ "        WHERE  \r\n"
			+ "           voltage_category IS NOT NULL  \r\n"
			+ "           AND voltage_category != 'EXCLUDE'  \r\n"
			+ "        GROUP BY  \r\n"
			+ "           entity_id,  \r\n"
			+ "           element_name,  \r\n"
			+ "           voltage_category  \r\n"
			+ "        ORDER BY  \r\n"
			+ "           element_name,  \r\n"
			+ "           voltage_category";
	
	/************************************ELEMENT TRIP END********************************************/
	
	/************************************AUTO-RECLOSURE START********************************************/
	
	//Get element type list (AC line)
	public static final String sqlAutoReclosureElementType="select\r\n"
			+ "entity_id as id,\r\n"
			+ "element_type_name as element_name\r\n"
			+ "from gridindia.element_type\r\n"
			+ "where entity_id in (14)";
	
	//View button API
	public static final String sqlGetSelectedReclosureDetails="select * from gridindia.auto_recloser_case where\r\n"
	+ "arc_id=:reclosureId";
	
	//Fetch the list of pending reclosure event
	public static final String sqlListOfPendingReclosureEvents="select * from gridindia.auto_recloser_case where\r\n"
	+ "is_approved=0 order by cb_inserted_on desc";
	
	//Select one event from the above list
	public static final String sqlSelectPendingReclosureEvent="select * from gridindia.auto_recloser_case where\r\n"
	+ "is_approved=0 and arc_id=:reclosureId";
	
	//Get element name from auto reclosure ID to check if it is already out in Oracle
	public static final String sqlGetElementNameFromReclosureId="select element_name from gridindia.auto_recloser_case\r\n"
	+ "where arc_id=:reclosureId";
	
	//Approve reclosure event
	public static final String sqlApproveReclosureEvent="update gridindia.auto_recloser_case set is_approved=1,\n"
	+ "operator_remarks=:operatorRemarks, operator_approved_time=CURRENT_TIMESTAMP, element_trip_time=:elementTripTime,\r\n"
	+ "stakeholder_remarks=:stakeholder_remarks where arc_id=:reclosureId and is_approved=0";
	
	//History of approved reclosure events
	public static final String sqlHistoryOfApprovedReclosureEvents="select * from gridindia.auto_recloser_case where\r\n"
	+ "is_approved=1 order by element_trip_time desc limit 200";
	
	//History of approved reclosure events between dates
	public static final String sqlHistoryOfApprovedReclosureEventsDates="select * from gridindia.auto_recloser_case where\r\n"
	+ "is_approved=1 and date(element_trip_time) between :fromDate and :toDate order by element_trip_time desc";
	
	//Select one event from the above list
	public static final String sqlSelectApprovedReclosureEvent="select * from gridindia.auto_recloser_case where\r\n"
	+ "is_approved=1 and arc_id=:reclosureId";
	
	//Get operator homepage stats
	/*public static final String sqlGetTrippingReclosureStats="select * from\r\n"
			+ "gridindia.triping_autoreclosure_element_requests()";*/
	
	//Extract the record that is to be pushed to Oracle
	public static final String sqlFetchAutoReclosureRecordPushToOracle="select arc_id, entity_id, element_id,\r\n"
	+ "element_name, element_trip_time, auto_recloser_time from gridindia.auto_recloser_case where arc_id=:reclosureId";
	
	//Update oracle push time and oracle record id
	public static final String sqlUpdateOraclePushTimeAndOracleRecordId="update gridindia.auto_recloser_case set\r\n"
	+ "oracle_record_id=:oracleRecordId, oracle_updated_time=CURRENT_TIMESTAMP where arc_id=:reclosureId";
	
	//Get stakeholder_remarks, operator_remarks and oracle_record_id for selected arc_id
	public static final String sqlGetRemarks="select oracle_record_id, stakeholder_remarks as requester_remarks, operator_remarks\r\n"
			+ "from gridindia.auto_recloser_case\r\n"
			+ "where arc_id=:arc_id\r\n"
			+ "and is_approved=1";
	
	//Update stakeholder_remarks and operator_remarks for selected arc_id
	public static final String sqlUpdateRemarks="update gridindia.auto_recloser_case\r\n"
			+ "set stakeholder_remarks=:stakeholder_remarks,\r\n"
			+ "operator_remarks=:operator_remarks\r\n"
			+ "where arc_id=:arc_id\r\n"
			+ "and is_approved=1";
	
	/************************************AUTO-RECLOSURE END********************************************/
	
	/************************************ELEMENT CODE START********************************************/
	
	//Fetch element code requests from stakeholder
	public static final String sqlFetchElementCodeRequestsFromStakholder="select * from\r\n"
	+ "gridindia.element_code_requests where cb_request_status_id=1 and cb_element_code_issue_time is null and\r\n"
	+ "cb_element_code is null and cb_element_code_requested_time is not null order by cb_element_code_requested_time desc";
	
	//Fetch element code requests from stakeholder
	public static final String sqlSelectElementCodeRequestsFromStakholder="select * from\r\n"
	+ "gridindia.element_code_requests where cb_request_status_id=1 and cb_element_code_issue_time is null and\r\n"
	+ "cb_element_code is null and cb_element_code_requested_time is not null and\r\n"
	+ "element_code_request_id=:elementCodeRequestId";
	
	//Issue element code
	public static final String sqlIssueElementCode="update gridindia.element_code_requests set\n"
	+ "cb_element_code=:elementCode, cb_element_code_issue_time=CURRENT_TIMESTAMP, other_ldc_codes=:otherLDCCodes,\n"
	+ "operator_remarks=:remarks, cb_request_status_id=6 where cb_request_status_id=1 and cb_element_code is null and\n"
	+ "cb_element_code_issue_time is null and cb_element_code_requested_time is not null and\n"
	+ "element_code_request_id=:elementCodeRequestId";
	
	//Get element id and type for mails
	public static final String sqlElementIdAndTypeForMails="select element_id, element_type from\r\n"
			+ "gridindia.element_code_requests where element_code_request_id=:element_code_request_id";
	
	//View list of historical element code requests
	public static final String sqlElementCodeIssuedHistoryList="select * from\r\n"
	+ "gridindia.element_code_requests where cb_request_status_id in (6, 7, 8, 9, 21) and cb_element_code_issue_time is not null and\r\n"
	+ "cb_element_code is not null order by cb_element_code_issue_time desc nulls last limit 200";
	
	//View list of historical element code requests between input dates
	public static final String sqlElementCodeIssuedHistoryListBetweenDates="select * from\r\n"
	+ "gridindia.element_code_requests where cb_request_status_id in (6, 7, 8, 9, 21) and cb_element_code_issue_time is not null and\r\n"
	+ "cb_element_code is not null and date(cb_element_code_issue_time) between :fromDate and :toDate order by\r\n"
	+ "cb_element_code_issue_time desc";
	
	//Share issued code with other Codebook users
	public static final String sqlInsertSharedCodes="insert into gridindia.shared_request_code_registry\r\n"
			+ "(request_id, code, user_id, user_name, code_type, cb_inserted_on)\r\n"
			+ "values\r\n"
			+ "(:request_id, :code, :user_id, :user_name, :code_type, :cb_inserted_on)";
	
	//Get codes to insert into above table
	
	public static final String sqlGetEmergencyOutageCode="select cb_outage_code from gridindia.emergency_outage_requests where\r\n"
			+ "emergency_request_id=:emergency_request_id";
	
	public static final String sqlGetForcedOutageCode="select cb_outage_code from gridindia.forced_outage_requests where\r\n"
			+ "forced_request_id=:forced_request_id";
	
	public static final String sqlGetGenericCode="select cb_generic_code from gridindia.generic_code_requests where\r\n"
			+ "generic_request_id=:generic_request_id";
	
	public static final String sqlGetElementCode="select cb_element_code from gridindia.element_code_requests where\r\n"
			+ "element_code_request_id=:element_code_request_id";
	
	public static final String sqlGetOpportunityCode="select cb_opportunity_code from gridindia.opportunity_outage_requests\r\n"
			+ "where opportunity_request_id=:opportunity_request_id";
	
	public static final String sqlGetApprovedOutageCode="select cb_outage_code from gridindia.approved_outage_requests where\r\n"
			+ "shutdown_request_id=:shutdown_request_id";
	
	//Get cb_request_status_id to differentiate between shared outage and revival codes
	
	public static final String sqlGetEmergencyStatusId="select cb_request_status_id from gridindia.emergency_outage_requests where\r\n"
			+ "emergency_request_id=:emergency_request_id";
	
	public static final String sqlGetForcedStatusId="select cb_request_status_id from gridindia.forced_outage_requests where\r\n"
			+ "forced_request_id=:forced_request_id";
	
	public static final String sqlGetGenericStatusId="select cb_request_status_id from gridindia.generic_code_requests where\r\n"
			+ "generic_request_id=:generic_request_id";
	
	public static final String sqlGetElementStatusId="select cb_request_status_id from gridindia.element_code_requests where\r\n"
			+ "element_code_request_id=:element_code_request_id";
	
	public static final String sqlGetOpportunityStatusId="select cb_request_status_id from gridindia.opportunity_outage_requests\r\n"
			+ "where opportunity_request_id=:opportunity_request_id";
	
	public static final String sqlGetApprovedStatusId="select cb_request_status_id from gridindia.approved_outage_requests where\r\n"
			+ "shutdown_request_id=:shutdown_request_id";
	
	//Get revival code to shared
	
	public static final String sqlGetEmergencyRevivalCode="select cb_revived_code from gridindia.emergency_outage_requests where\r\n"
			+ "emergency_request_id=:emergency_request_id";
	
	public static final String sqlGetForcedRevivalCode="select cb_revived_code from gridindia.forced_outage_requests where\r\n"
			+ "forced_request_id=:forced_request_id";
	
	public static final String sqlGetOpportunityReturnCode="select cb_opportunity_return_code from gridindia.opportunity_outage_requests\r\n"
			+ "where opportunity_request_id=:opportunity_request_id";
	
	public static final String sqlGetTrippingRevivalCode="select cb_revived_code from gridindia.element_trip_details\r\n"
			+ "where element_trip_event_id=:element_trip_event_id";
	
	public static final String sqlGetApprovedRevivalCode="select cb_revived_code from gridindia.approved_outage_requests where\r\n"
			+ "shutdown_request_id=:shutdown_request_id";
	
	
	//Get element name to send into mail
	
	public static final String sqlGetEmergencyElementName="select element_name from gridindia.emergency_outage_requests where\r\n"
			+ "emergency_request_id=:emergency_request_id";
	
	public static final String sqlGetForcedElementName="select element_name from gridindia.forced_outage_requests where\r\n"
			+ "forced_request_id=:emergency_request_id";
	
	public static final String sqlGetGenericElementName="select element_name from gridindia.generic_code_requests where\r\n"
			+ "generic_request_id=:emergency_request_id";
	
	public static final String sqlGetElementCodeElement="select element_name from gridindia.element_code_requests where\r\n"
			+ "element_code_request_id=:emergency_request_id";
	
	public static final String sqlGetOpportunityCodeElement="select element_name from gridindia.opportunity_outage_requests\r\n"
			+ "where opportunity_request_id=:opportunity_request_id";
	
	public static final String sqlGetApprovedRequestElement="select element_name from gridindia.approved_outage_requests\r\n"
			+ "where shutdown_request_id=:shutdown_request_id";
	
	//Get list of all codes shared with various users for today
	/*public static final String sqlGetAllCodesSharedToday="select * from shared_request_code_registry\r\n"
			+ "where date(cb_inserted_on)=current_date order by cb_inserted_on desc";*/
	
	//Get list of all codes shared with various users between dates
	/*public static final String sqlGetAllCodesSharedBetweenDates="select * from shared_request_code_registry\r\n"
			+ "where date(cb_inserted_on) between :fromDate and :toDate order by cb_inserted_on desc";*/
	
	//Get all the data inserted into the shared codes table
	public static final String sqlGetChildUsersForCode="select * from gridindia.shared_request_code_registry\r\n"
			+ "where request_id=:request_id";
	
	/*Scenario: A code issued by operator at WRLDC CR to a Codebook user "A" on an element.
	 * 1) Approved: The same code is automatically issued to other Codebook users "X" who are mapped with
	 * the same Oracle requester as user A.
	 * 2) Non-approved: The same code is automatically issued to other Codebook users "Y" who are mapped with
	 * the same Oracle owner as user A, for the respective element.
	 * */
	
	public static final String sqlGetUsersIssuedCodesApproved="select cb_user_name\r\n"
			+ "from gridindia.cb_requester_user_mapping\r\n"
			+ "where oracle_requester_name=\r\n"
			+ "(\r\n"
			+ "	select requester_name from\r\n"
			+ "	gridindia.approved_outage_requests\r\n"
			+ "	where shutdown_request_id=:shutdown_request_id\r\n"
			+ ")";
	
	public static final String sqlCheckAssociationApproved="select element_id as id, elementtype as element_name\r\n"
			+ "from gridindia.approved_outage_requests where shutdown_request_id=:shutdown_request_id";
	
	public static final String sqlCheckAssociationOpportunity="select element_id as id, element_type as element_name\r\n"
			+ "from gridindia.opportunity_outage_requests where opportunity_request_id=:opportunity_request_id";
	
	public static final String sqlCheckAssociationEmergency="select element_id as id, element_type as element_name\r\n"
			+ "from gridindia.emergency_outage_requests where emergency_request_id=:emergency_request_id";
	
	public static final String sqlCheckAssociationForced="select element_id as id, element_type as element_name\r\n"
			+ "from gridindia.forced_outage_requests where forced_request_id=:forced_request_id";
	
	public static final String sqlCheckAssociationTrip="select element_id as id, element_type as element_name\r\n"
			+ "from gridindia.element_trip_details where element_trip_event_id=:element_trip_event_id";
	
	public static final String sqlCheckAssociationElement="select element_id as id, element_type as element_name\r\n"
			+ "from gridindia.element_code_requests where element_code_request_id=:element_code_request_id";
	
	public static final String sqlCheckAssociationGeneric="select element_id as id, element_type as element_name\r\n"
			+ "from gridindia.generic_code_requests where generic_request_id=:generic_request_id";
	
	public static final String sqlGetUsersIssuedCodesNonApproved="select cb_user_name\r\n"
			+ "from cb_owner_user_mapping where cb_owner_name in :ownerNameList and is_active='Y'";
	
	//View selected historical element code request
	public static final String sqlGetSelectedElementCodeIssuedHistory="select * from\r\n"
	+ "gridindia.element_code_requests where element_code_request_id=:elementCodeRequestId";
	
	//Update multiple element code execution timings at once
	public static final String sqlMultipleElementCodeExecutionTime="update gridindia.element_code_requests set\r\n"
	+ "cb_element_code_execution_time=:inputExecutionTime, cb_request_status_id=9 where\r\n"
	+ "cb_request_status_id in (6, 8) and element_code_request_id=:elementCodeRequestId";
	
	//Deny element code request
	public static final String sqlDenyElementCodeRequest="update gridindia.element_code_requests\r\n"
			+ "set cb_request_status_id=10\r\n"
			+ "where cb_request_status_id=1\r\n"
			+ "and element_code_request_id=:element_code_request_id";
	
	//Cance element code
	public static final String sqlCancelElementCodeRequest="update gridindia.element_code_requests\r\n"
			+ "set cb_request_status_id=7\r\n"
			+ "where element_code_request_id=:element_code_request_id\r\n"
			+ "and cb_request_status_id in (6, 21)\r\n"
			+ "and cb_element_code_execution_time is null";
	
	/************************************ELEMENT CODE END********************************************/
	
	/************************************GENERIC CODE START********************************************/
	
	//Get the list of all the optional remarks entered by ST and OP
	public static final String sqlFetchOptionalRemarks="select * from outage_request_status_reocrds where request_id=:request_id";
	
	//Insert the optional remarks
	public static final String sqlInsertOptionalRemarks="insert into outage_request_status_reocrds\r\n"
			+ "(request_id, remarks, cb_inserted_on, cb_user_id, cb_user_name, status_id)\r\n"
			+ "values (:request_id, :remarks, CURRENT_TIMESTAMP, :cb_user_id, :cb_user_name, :status_id)";
	
	//Fetch username list to whom generic code instruction is to be issued
	public static final String sqlFetchGenericCodeStakeholderName="select user_id as id, user_name as name from\r\n"
	+ "gridindia.user_details where user_active_status='A' and user_name is not null order by user_name";
	
	//Fetch user ID to insert into generic_code_requests
	public static final String sqlFetchGenericCodeStakeHolderUsername="select user_name from gridindia.user_details\r\n"
	+ "where user_id=:userId";
	
	//Fetch operator userId to insert into generic_code_requests
	public static final String sqlFetchGenericCodeOperatorUserId="select user_id from gridindia.user_details\r\n"
	+ "where user_name=:userName";
	
	//Fetch reason for which generic code is being issued 
	public static final String sqlFetchGenericCodeReason="select generic_reason_id, generic_code_reason from\r\n"
	+ "gridindia.generic_code_reason where activation_status=1";
	
	//Issue generic code
	public static final String sqlIssueNewGenericCode="insert into gridindia.generic_code_requests\r\n"
			+ "(entity_id,\r\n"
			+ "element_id,\r\n"
			+ "element_name,\r\n"
			+ "element_type,\r\n"
			+ "gr_reason_id,\r\n"
			+ "issueby_id,\r\n"
			+ "issueby_name,\r\n"
			+ "cb_generic_code_issue_time,\r\n"
			+ "cb_request_status_id,\r\n"
			+ "cb_generic_code,\r\n"
			+ "other_ldc_codes,\r\n"
			+ "cb_issued_to_name,\r\n"
			+ "cb_issued_to_id,\r\n"
			+ "cb_opr_remarks)\r\n"
			+ "values(:entityId,\r\n"
			+ ":elementId,\r\n"
			+ ":elementName,\r\n"
			+ ":elementType,\r\n"
			+ ":gcReasonId,\r\n"
			+ ":operatorUserId,\r\n"
			+ ":operatorUserName,\r\n"
			+ "CURRENT_TIMESTAMP,\r\n"
			+ "6,\r\n"
			+ ":cbGenericCode,\r\n"
			+ ":otherLDCCodes,\r\n"
			+ ":stakeholderUserName,\r\n"
			+ ":stakeholderUserId,\r\n"
			+ ":operatorRemarks)\r\n"
			+ "returning generic_request_id";
			
	//Upload file
	/*public static final String sqlUploadGenericFile="insert into gridindia.image_details\r\n"
			+ "(request_id, eo_image, outage_type)\r\n"
			+ "values \r\n"
			+ "(:request_id, :eo_image, :outage_type)";*/
	
	//Update flag file uploaded
	public static final String sqlUpdateFlagUploadFile="update gridindia.generic_code_requests set\r\n"
	+ "cb_file_upload_flag=1 where generic_request_id=:genericRequestId";
	
	//deny generic code request OP
	public static final String sqlDenyGenericCodeRequest="update gridindia.generic_code_requests\r\n"
			+ "set denied_remarks=:denied_remarks,\r\n"
			+ "cb_request_status_id=10,\r\n"
			+ "denied_time=CURRENT_TIMESTAMP\r\n"
			+ "where generic_request_id=:generic_request_id\r\n"
			+ "and cb_request_status_id=1";
	
	//issue generic code against a request OP
	public static final String sqlIssueGenericCodeForSTRequest="update gridindia.generic_code_requests\r\n"
			+ "set issueby_id=:issueby_id,\r\n"
			+ "issueby_name=:issueby_name,\r\n"
			+ "cb_generic_code_issue_time=CURRENT_TIMESTAMP,\r\n"
			+ "cb_generic_code=:cb_generic_code,\r\n"
			+ "other_ldc_codes=:other_ldc_codes,\r\n"
			+ "cb_opr_remarks=:cb_opr_remarks,\r\n"
			+ "gr_reason_id=:gr_reason_id,\r\n"
			+ "cb_request_status_id=6\r\n"
			+ "where generic_request_id=:generic_request_id\r\n"
			+ "and cb_request_status_id=1\r\n"
			+ "returning generic_request_id";
		
	//First table of generic code requests
	public static final String sqlFirstTableGenericRequest="select distinct gcr1.*, gcr2.*\r\n"
			+ "FROM gridindia.generic_code_requests gcr1,\r\n"
			+ "gridindia.generic_code_reason gcr2\r\n"
			+ "where gcr1.gr_reason_id=gcr2.generic_reason_id\r\n"
			+ "and gcr1.cb_request_status_id=1\r\n"
			+ "order by gcr1.code_request_time desc nulls last";
	
	//View list of historically issued generic codes
	public static final String sqlViewHistoricGenericCodes="SELECT DISTINCT gcr1.*, gcr2.*\r\n"
			+ "FROM gridindia.generic_code_requests gcr1,\r\n"
			+ "gridindia.generic_code_reason gcr2\r\n"
			+ "where gcr1.gr_reason_id=gcr2.generic_reason_id\r\n"
			+ "and gcr1.cb_request_status_id in (6, 8, 9)\r\n"
			+ "order by gcr1.cb_generic_code_issue_time desc limit 200";
			
			/*"select gcr1.*, gcr2.* from\r\n"
	+ "gridindia.generic_code_requests gcr1, gridindia.generic_code_reason gcr2 where\r\n"
	+ "gcr1.gr_reason_id=gcr2.generic_reason_id order by gcr1.cb_generic_code_issue_time desc limit 200";*/
	
	//View list of historically issued generic codes between dates
	public static final String sqlViewHistoricGenericCodesBetweenDates="select distinct gcr1.*, gcr2.*\r\n"
			+ "from gridindia.generic_code_requests gcr1,\r\n"
			+ "gridindia.generic_code_reason gcr2\r\n"
			+ "where gcr1.gr_reason_id=gcr2.generic_reason_id\r\n"
			+ "and gcr1.cb_request_status_id in (6, 8, 9)\r\n"
			+ "and date(gcr1.cb_generic_code_issue_time) between :fromDate and :toDate\r\n"
			+ "order by gcr1.cb_generic_code_issue_time desc nulls last";
			
			/*"select gcr1.*, gcr2.* from\r\n"
	+ "gridindia.generic_code_requests gcr1, gridindia.generic_code_reason gcr2 where\r\n"
	+ "gcr1.gr_reason_id=gcr2.generic_reason_id and date(gcr1.cb_generic_code_issue_time) between :fromDate and :toDate\r\n"
	+ "order by gcr1.cb_generic_code_issue_time desc";*/
		
	//View selected generic code entry
	public static final String sqlViewSelectedGenericCode="select gcr1.*, gcr2.* from\r\n"
	+ "gridindia.generic_code_requests gcr1, gridindia.generic_code_reason gcr2 where\r\n"
	+ "gcr1.gr_reason_id=gcr2.generic_reason_id and gcr1.generic_request_id=:genericRequestId";
	
	//Download file
	/*public static final String sqlDownloadGCFile="select \r\n"
			+ "eo_image\r\n"
			+ "from gridindia.image_details\r\n"
			+ "where request_id = :request_id\r\n"
			+ "and outage_type = :outage_type";*/
	
	//Update multiple element code execution timings at once
	public static final String sqlMultipleGenericCodeExecutionTime="update gridindia.generic_code_requests set\r\n"
	+ "cb_generic_code_execution_time=:inputExecutionTime, cb_request_status_id=9, cb_updated_oracle='Y' where\r\n"
	+ "cb_request_status_id in (6, 8) and generic_request_id=:genericCodeRequestId";
	
	//View all outage and revival requests eligible for asking consent
	public static final String sqlGetAllRequestsToAskConent="select * from gridindia.combined_consents_operator";
	
	//View today's issued codes
//	public static final String sqlViewTodaysIssuedCodes="select outage_category ,\r\n"
//			+ "				other_ldc_codes,\r\n"
//			+ "				request_id,\r\n"
//			+ "				code,\r\n"
//			+ "				issued_time,\r\n"
//			+ "				issued_to,\r\n"
//			+ "				execution_time,\r\n"
//			+ "				element_name,\r\n"
//			+ "				element_type,\r\n"
//			+ "				description, \r\n"
//			+ "				outage_type, \r\n"
//			+ "				code_type, \r\n"
//			+ "				outage_tag, \r\n"
//			+ "				tag, tags, \r\n"
//			+ "				issued_by, \r\n"
//			+ "				cb_request_status_id\r\n"
//			+ "				from gridindia.view_issued_codes_page_opr vw\r\n"
//			+ "				where cb_request_status_id in (6, 7, 8, 9, 11, 12, 13, 14, 15, 16, 17, 18, 19, 21, 22)\r\n"
//			+ "				and date(issued_time)=current_date\r\n"
//			+ "				order by issued_time desc";
	//view Todays issued code (RM)-->modified such that now if outage type is opportunity, code type will be sent blank as per client requirements
	public static final String sqlViewTodaysIssuedCodes = 
	        "select outage_category, \r\n" +
	        "       other_ldc_codes, \r\n" +
	        "       request_id, \r\n" +
	        "       code, \r\n" +
	        "       issued_time, \r\n" +
	        "       issued_to, \r\n" +
	        "       execution_time, \r\n" +
	        "       element_name, \r\n" +
	        "       element_type, \r\n" +
	        "       description, \r\n" +
	        "       outage_type, \r\n" +
	        "       CASE WHEN outage_type = 'OPPORTUNITY' THEN NULL ELSE code_type END AS code_type, \r\n" +
	        "       outage_tag, \r\n" +
	        "       tag, \r\n" +
	        "       tags, \r\n" +
	        "       issued_by, \r\n" +
	        "       cb_request_status_id \r\n" +
	        "from gridindia.view_issued_codes_page_opr vw \r\n" +
	        "where cb_request_status_id in (6, 7, 8, 9, 11, 12, 13, 14, 15, 16, 17, 18, 19, 21, 22) \r\n" +
	        "and date(issued_time) = current_date \r\n" +
	        "order by issued_time desc";
	
	//mis-reporting dashboard
	public static final String  misDashboardWSRepo =  "select * from (SELECT UPPER(REPLACE(element_type, ' ', '_')) AS element_type,\r\n" +
		    "       SUM(cnt) AS total_count\r\n" +
		    "FROM (\r\n" +
		    "    SELECT UPPER(REPLACE(elementtype, ' ', '_')) AS element_type,\r\n" +
		    "           COUNT(shutdown_request_id) AS cnt\r\n" +
		    "    FROM gridindia.approved_outage_requests\r\n" +
		    "    WHERE cb_request_status_id BETWEEN 9 AND 18\r\n" +
		    "    GROUP BY UPPER(REPLACE(elementtype, ' ', '_'))\r\n" +
		    "\r\n" +
		    "    UNION ALL\r\n" +
		    "\r\n" +
		    "    SELECT UPPER(REPLACE(element_type, ' ', '_')),\r\n" +
		    "           COUNT(emergency_request_id)\r\n" +
		    "    FROM gridindia.emergency_outage_requests\r\n" +
		    "    WHERE cb_request_status_id BETWEEN 9 AND 18\r\n" +
		    "    GROUP BY UPPER(REPLACE(element_type, ' ', '_'))\r\n" +
		    "\r\n" +
		    "    UNION ALL\r\n" +
		    "\r\n" +
		    "    SELECT UPPER(REPLACE(element_type, ' ', '_')),\r\n" +
		    "           COUNT(forced_request_id)\r\n" +
		    "    FROM gridindia.forced_outage_requests\r\n" +
		    "    WHERE cb_request_status_id BETWEEN 9 AND 18\r\n" +
		    "    GROUP BY UPPER(REPLACE(element_type, ' ', '_'))\r\n" +
		    "\r\n" +
		    "    UNION ALL\r\n" +
		    "\r\n" +
		    "    SELECT UPPER(REPLACE(element_type, ' ', '_')),\r\n" +
		    "           COUNT(element_trip_event_id)\r\n" +
		    "    FROM gridindia.element_trip_details\r\n" +
		    "    WHERE cb_request_status_id BETWEEN 9 AND 18\r\n" +
		    "    GROUP BY UPPER(REPLACE(element_type, ' ', '_'))\r\n" +
		    ") combined_counts\r\n" +
		    "GROUP BY element_type\r\n" +
		    ")final_result where element_type != 'GENERATING_UNIT' order by element_type";
//Mis-reporting dashboard 2
	public static final String misLiveDashboardWSRepo =  "SELECT 'Codes Issued' AS category, COUNT(*) AS count\r\n" +
		    "FROM (\r\n" +
		    "    SELECT cb_outage_code FROM approved_outage_requests WHERE cb_outage_code IS NOT NULL\r\n" +
		    "    UNION ALL\r\n" +
		    "    SELECT cb_revived_code FROM approved_outage_requests WHERE cb_revived_code IS NOT NULL\r\n" +
		    "\r\n" +
		    "    UNION ALL\r\n" +
		    "\r\n" +
		    "    SELECT cb_outage_code FROM emergency_outage_requests WHERE cb_outage_code IS NOT NULL\r\n" +
		    "    UNION ALL\r\n" +
		    "    SELECT cb_revived_code FROM emergency_outage_requests WHERE cb_revived_code IS NOT NULL\r\n" +
		    "\r\n" +
		    "    UNION ALL\r\n" +
		    "\r\n" +
		    "    SELECT cb_outage_code FROM forced_outage_requests WHERE cb_outage_code IS NOT NULL\r\n" +
		    "    UNION ALL\r\n" +
		    "    SELECT cb_revived_code FROM forced_outage_requests WHERE cb_revived_code IS NOT NULL\r\n" +
		    "\r\n" +
		    "    UNION ALL\r\n" +
		    "\r\n" +
		    "    SELECT cb_generic_code FROM generic_code_requests WHERE cb_generic_code IS NOT NULL\r\n" +
		    "\r\n" +
		    "    UNION ALL\r\n" +
		    "\r\n" +
		    "    SELECT cb_revived_code FROM element_trip_details WHERE cb_revived_code IS NOT NULL\r\n" +
		    "\r\n" +
		    "    UNION ALL\r\n" +
		    "\r\n" +
		    "    SELECT cb_element_code FROM element_code_requests WHERE cb_element_code IS NOT NULL\r\n" +
		    ") AS all_issued_codes" +
			"\r\n" +
			"UNION ALL\r\n" +
			"\r\n" +
			"select 'Approved Shutdowns' AS category, count(*) as count\r\n" +
		    "from gridindia.approved_outage_requests\r\n" +
		    "where date(approved_start_date) <= current_date\r\n" +
		    "and date(approved_end_date) >= current_date\r\n" +
		    "and cb_request_status_id in (0, 1, 2, 3, 4, 5, 6, 8, 9)" +
			
			"\r\n" +
			"UNION ALL\r\n" +
			"\r\n" +
			 "SELECT 'Availed shutdowns for today' AS category, COUNT(*) AS count \r\n" +
			    "FROM approved_outage_requests \r\n" +
			    "WHERE DATE(cb_outage_code_execution_time) = CURRENT_DATE \r\n" +
			    "AND cb_request_status_id >= 9 \r\n" +
			"\r\n" +
			"UNION ALL\r\n" +
			"\r\n" +
			"SELECT 'Current Transmission Element Outage' AS category, COUNT(*) AS count\r\n" +
			"FROM (\r\n" +
			"    SELECT elementtype, cb_outage_code_execution_time FROM approved_outage_requests\r\n" +
			"    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18 \r\n" +
			"    UNION ALL\r\n" +
			"    SELECT element_type, cb_outage_code_execution_time FROM emergency_outage_requests\r\n" +
			"    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18 \r\n" +
			"    UNION ALL\r\n" +
			"    SELECT element_type, cb_outage_code_execution_time FROM forced_outage_requests\r\n" +
			"    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18 \r\n" +
			"    UNION ALL\r\n" +
			"    SELECT element_type, cb_revival_code_execution_time FROM element_trip_details\r\n" +
			"    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18 \r\n" +
			") AS trans\r\n" +
			"WHERE elementtype != 'GENERATING_UNIT'\r\n" +
			"\r\n" +
			"UNION ALL\r\n" +
			"\r\n" +
			"SELECT 'Current Generator Outage' AS category, COUNT(*) AS count\r\n" +
			"FROM (\r\n" +
			"    SELECT elementtype, cb_outage_code_execution_time FROM approved_outage_requests\r\n" +
			"    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18 AND cb_outage_code_execution_time IS NOT NULL\r\n" +
			"    UNION ALL\r\n" +
			"    SELECT element_type, cb_outage_code_execution_time FROM emergency_outage_requests\r\n" +
			"    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18 AND cb_outage_code_execution_time IS NOT NULL\r\n" +
			"    UNION ALL\r\n" +
			"    SELECT element_type, cb_outage_code_execution_time FROM forced_outage_requests\r\n" +
			"    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18 AND cb_outage_code_execution_time IS NOT NULL\r\n" +
			"    UNION ALL\r\n" +
			"    SELECT element_type, cb_revival_code_execution_time FROM element_trip_details\r\n" +
			"    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18 AND cb_revival_code_execution_time IS NOT NULL\r\n" +
			") AS gen\r\n" +
			"WHERE elementtype = 'GENERATING_UNIT'\r\n" +
			"\r\n" +
			"UNION ALL\r\n" +
			"\r\n" +
			"SELECT 'Lines In Non-Auto Mode' AS category, COUNT(*) AS count\r\n" +
			"FROM (\r\n" +
			"    SELECT cb_outage_tag, entity_id FROM approved_outage_requests\r\n" +
			"    WHERE cb_outage_tag = 'A/R to Non Auto' AND entity_id = 14 AND cb_request_status_id >=9 and cb_request_status_id <= 18\r\n" +
			"    UNION ALL\r\n" +
			"    SELECT outage_tag, entity_id FROM emergency_outage_requests\r\n" +
			"    WHERE outage_tag = 'A/R Non Auto' AND entity_id = 14 AND cb_request_status_id >=9 and cb_request_status_id <= 18\r\n" +
			"    UNION ALL\r\n" +
			"    SELECT forced_reason_name, entity_id FROM forced_outage_requests\r\n" +
			"    WHERE forced_reason_name = 'A/R to Non Auto' AND entity_id = 14 AND cb_request_status_id >=9 and cb_request_status_id <= 18\r\n" +
			") AS lines_non_auto;";
	
	
	/************************************GENERIC CODE END********************************************/
	
	/************************************ADMIN START********************************************/
	
	//Update operator password
	
	public static final String sqlFetchOperatorNameList="select ud.user_id, ud.user_name from\r\n"
			+ "user_details ud, user_role ur where ud.user_id=ur.user_id and ur.roleid='Operator'";
	
	public static final String sqlUpdateOperatorNamePassword="update gridindia.jwt_user set\r\n"
			+ "username=:username, userpassword=:userpassword where user_id=:user_id";
	
	
	
	//User details
	
	//select the region from dropdown
	public static final String sqlFetchRegionToAddUser="select region_id as id, region_name as name from\r\n"
	+ "gridindia.region_master where region_active_status='Y' and region_name is not null order by region_name";
	
	//Fetch activation status (hardcoded)
	
	//Fetch region ID from region name
	public static final String sqlFetchRegionIdFromName="select region_id from gridindia.region_master where\r\n"
	+ "region_name=:region_name";
	
	//insert new user record into user_details table
	/*public static final String sqlAddNewUser="insert into gridindia.user_details(user_name, user_email_id,\r\n"
	+ "user_first_name, user_last_name,region_id,user_phoneno,user_address,user_active_status) values(:user_name,\r\n"
	+ ":user_email_id, :user_first_name, :user_last_name, :region_id, :user_phoneno, :user_address, :user_active_status)";*/
	
	//select user from dropdown list
	public static final String sqlFetchUserNamesToUpdate="select user_id as id, user_name as name from\r\n"
	+ "gridindia.user_details where user_name is not null order by user_name";
	
	//to fetch all details about the user
	public static final String sqlFetchDetailsOfSelectedUser="select ud.user_id, ud.user_name, ud.user_email_id,\r\n"
	+ "rm.region_id, rm.region_name, ud.user_phoneno, ud.user_address, ud.user_last_name, ud.user_first_name,\r\n"
	+ "ud.last_modified_time, ud.user_active_status from gridindia.user_details ud, gridindia.region_master rm where\r\n"
	+ "ud.region_id=rm.region_id and ud.user_id=:user_id";
	
	//fetch region name as per selected user name
	public static final String sqlFetchRegionOfSelectedUser="select rm.region_id, rm.region_name from\r\n"
	+ "gridindia.region_master rm where rm.region_id=(select ud.region_id from gridindia.user_details ud where"
	+ "ud.user_id=:user_id)";
	
	//select the region from dropdown sqlFetchRegionToAddUser
	
	//Fetch current activation status of input username
	public static final String sqlFetchCurrentActivationStatus="select user_id as id, user_active_status as active_status\r\n"
	+ "from gridindia.user_details where user_id=:user_id";
	
	//update the user profile details
	public static final String sqlUpdateSelectedUserDetails="update gridindia.user_details set\r\n"
	+ "user_email_id=:user_email_id, user_first_name=:user_first_name, user_last_name=:user_last_name,\r\n"
	+ "user_phoneno=:user_phoneno, user_address=:user_address, region_id=:region_id, last_modified_time=current_timestamp\r\n"
	+ "where user_id=:user_id"; 
	
	//Show all user profile
	public static final String sqlShowAllUserList="select ud.user_id, ud.user_name, ud.user_email_id, rm.region_id,\r\n"
	+ "rm.region_name, ud.user_phoneno, ud.user_address, ud.user_last_name, ud.user_first_name, ud.last_modified_time,\r\n"
	+ "ud.user_active_status from gridindia.user_details ud, gridindia.region_master rm where ud.region_id=rm.region_id";
	
	//select user from dropdown list sqlFetchUserNamesToUpdate
	
	//to fetch all details about the user sqlFetchDetailsOfSelectedUser
	
	//Fetch activation status (hardcoded)
	
	//update the User activation status
	public static final String sqlEnableOrDisableUser="update gridindia.user_details set\r\n"
	+ "user_active_status=:user_active_status, last_modified_time=current_timestamp where user_id=:user_id";
	
	//Set login attempts after disabling user
	public static final String sqlLoginAttemptZero="update gridindia.user_details\r\n"
			+ "set login_attempt=0 where user_name=:user_name";
	
	/*
	 * This process is not required at all, because owners will be fetched from Oracle.
	 * */
	 
	
	//Owner details
	
	//select the region from dropdown sqlFetchRegionToAddUser
	
	//Check if logged-in user has admin rights
	public static final String sqlCheckLoginUserAdminRights="select roleid from gridindia.user_role where userid=:username";
	
	//insert the new owner profile
	/*public static final String sqlAddNewOwner="insert into gridindia.owner_details(owner_name, region_id,\r\n"
	+ "owner_active_status, last_modified_time) values(:owner_name, :region_id, :owner_active_status, current_timestamp)";
	
	//select the owner from dropdown
	public static final String sqlFetchOwnerNameList="select owner_id as id, owner_name as name from\r\n"
	+ "gridindia.owner_details where owner_name is not null order by owner_name";
	
	//select the region from dropdown sqlFetchRegionToAddUser
	
	//Fetch selected owner details for update
	public static final String sqlFetchOwnerToUpdate="select od.owner_id, od.owner_name, rm.region_id, rm.region_name,\r\n"
	+ "od.owner_active_status from gridindia.owner_details od, gridindia.region_master rm where od.region_id=rm.region_id\r\n"
	+ "and od.owner_id=:owner_id";
	
	//update owner profile
	public static final String sqlUpdateOwnerDetails="update gridindia.owner_details set owner_name=:owner_name,\r\n"
	+ "region_id=:region_id where owner_id=:owner_id";
	
	//Show all owner profile
	public static final String sqlShowAllOwnerList="select od.owner_id, od.owner_name, rm.region_name,\r\n"
	+ "od.owner_active_status from gridindia.owner_details od join gridindia.region_master rm on rm.region_id=od.region_id";
	
	//Dropdown - select the owner profile (not in use)
	public static final String sqlShowOwnerList="select owner_name from gridindia.owner_details";
	
	//Fetch activation status (hardcoded)
	
	//Fetch current activation status of input username
	public static final String sqlFetchCurrentActivationStatusOwner="select owner_id as id, owner_active_status as\r\n"
	+ "active_status from gridindia.owner_details where owner_id=:owner_id";
	
	//update the owner activation status
	public static final String sqlEnableOrDisableOwner="update gridindia.owner_details set\r\n"
	+ "owner_active_status=:owner_active_status, last_modified_time=current_timestamp where owner_id=:owner_id";
	
	*/
	
	//Region details
	
	//Fetch current activation status of input region name
	public static final String sqlFetchCurrentActivationStatusRegion="select region_id as id, region_active_status as\r\n"
	+ "active_status from gridindia.region_master where region_id=:region_id";
	
	//Create new Region
	/*public static final String sqlCreateNewRegion="insert into gridindia.region_master(region_name, region_active_status)\r\n"
	+ "values(:region_name, :region_active_status)";
	
	//Show all Region Details
	public static final String sqlShowAllRegionList="select * from gridindia.region_master";
	
	//Select one region to be updated
	public static final String sqlShowRegionDetailsToUpdate="select * from gridindia.region_master where\r\n"
	+ "region_id=:region_id";
	
	//Update region name
	public static final String sqlUpdateRegion="update gridindia.region_master set region_name=:region_name where\r\n"
	+ "region_id=:region_id";
	
	//Dropdown for select the Region
	public static final String sqlRegionNameList="select region_id as id, region_name as name from\r\n"
	+ "gridindia.region_master where region_name is not null order by region_name";
	
	//Fetch activation status (hardcoded)
	
	//Update the Region activation status
	public static final String sqlEnableOrDisableRegion="update gridindia.region_master set\r\n"
	+ "region_active_status=:region_active_status, last_modified_time=current_timestamp where region_id=:region_id";*/
	
	
	public static final String savingelementcoderequests = 
		    "INSERT INTO gridindia.element_code_requests " +
		    "(entity_id, element_id, element_name, element_type, requester_name, " +
		    "requester_id, cb_element_code_requested_time, cb_element_code_issue_time, cb_request_status_id, " +
		    "cb_element_code,other_ldc_codes, requester_remarks, cb_start_date, cb_end_date) " +
		    "VALUES " +
		    "(:entity_id, :element_id, :element_name, :element_type, :requester_name, :requester_id, " +
		    "CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 6, :cb_element_code,:other_ldc_codes, :requester_remarks, :start_time, :end_time)\r\n"
		    + "returning element_code_request_id";
	
	public static final String savingemergencyoutagereq="insert into gridindia.emergency_outage_requests (entity_id,element_id,element_name,element_type, " +
			"requester_name,requester_id,start_date,end_date, outage_frequency,requester_remarks, " +
			"cb_outage_code_requested_time, cb_outage_code_issue_time, cb_request_status_id, emergency_outage_reason,previous_maintenance_date, "+
			"site_officer_name,site_officer_phoneno, utility_remarks, sldc_remarks, outage_impact_area, outage_tag, outage_tag_id," +
			"cb_outage_code, other_ldc_codes) values "+
			"(:entity_id,:element_id,:element_name,:element_type,:requester_name,:requester_id,:start_date,:end_date, " +
			":outage_frequency,:requester_remarks,current_timestamp, current_timestamp, 6, :emergency_outage_reason,:previous_maintenance_date, " +
			":site_officer_name,:site_officer_phoneno,:utility_remarks, :sldc_remarks, :outage_impact_area, :outage_tag, :outage_tag_id," +
			":cb_outage_code, :other_ldc_codes) " +			
			"RETURNING emergency_request_id";
	
	public static final String  savingemergencyoutagereq1="insert into gridindia.image_details(request_id, eo_image, outage_type) values (:request_id, :eo_image, 1)";

	public static final String saveelementtripdetails="insert into gridindia.element_trip_details\r\n"
			+ "(entity_id,\r\n"
			+ "element_id,\r\n"
			+ "element_name,\r\n"
			+ "element_type,\r\n"
			+ "user_id,\r\n"
			+ "user_name,\r\n"
			+ "element_trip_time,\r\n"
			+ "requester_remarks,\r\n"
			+ "cb_request_status_id,\r\n"
			+ "expected_revival_time,\r\n"
			+ "cb_element_voltage)\r\n"
			+ "values\r\n"
			+ "(:entity_id,\r\n"
			+ ":element_id,\r\n"
			+ ":element_name,\r\n"
			+ ":element_type,\r\n"
			+ ":user_id,:user_name,\r\n"
			+ ":element_trip_time,\r\n"
			+ ":requester_remarks,\r\n"
			+ "8,\r\n"
			+ ":expectedRevivalTime,\r\n"
			+ ":cb_element_voltage)";
			//+ "returning element_trip_event_id";
	
	
	public static final String Autorecloserquery="insert into gridindia.auto_recloser_case(entity_id, element_type,\r\n"
			+ "element_id, element_name, stakeholder_id, stakeholder_name, element_trip_time, operator_remarks, is_approved,\r\n"
			+ "operator_approved_time) values(:entity_id, :element_type, :element_id, :element_name, :user_id, :user_name,\r\n"
			+ ":element_trip_time, :operator_remarks, :is_approved, CURRENT_TIMESTAMP) returning arc_id";

	/************************************ADMIN END********************************************/
//	*************************************Reporting Start********************************************
	public static final String sqlGetCurrentOutTransmissionElements = 
		    "SELECT * \r\n" +
		    "FROM (\r\n" +
		    "    SELECT \r\n" +
		    "     'Planned' AS outage_type,\r\n" +
		    "        elementtype AS elementtype,\r\n" +
		    "        cb_outage_code_execution_time,\r\n" +
		    "        shutdown_request_id AS request_id,\r\n" +
		    "        element_name,\r\n" +
		    "        cb_revival_code_execution_time,\r\n" +
		    "        cb_outage_code,\r\n" +
		    "        cb_revived_code,\r\n" +
		    "        reason AS outage_reason,\r\n" +
		    "        requester_name\r\n" +
		    "    FROM approved_outage_requests\r\n" +
		    "    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18\r\n" +
		    "\r\n" +
		    "    UNION ALL\r\n" +
		    "\r\n" +
		    "    SELECT \r\n" +
		    "     'Emergency' AS outage_type,\r\n" +
		    "        element_type AS elementtype,\r\n" +
		    "        cb_outage_code_execution_time,\r\n" +
		    "        emergency_request_id AS request_id,\r\n" +
		    "        element_name,\r\n" +
		    "        cb_revival_code_execution_time,\r\n" +
		    "        cb_outage_code,\r\n" +
		    "        cb_revived_code,\r\n" +
		    "        emergency_outage_reason AS outage_reason,\r\n" +
		    "        requester_name\r\n" +
		    "    FROM emergency_outage_requests\r\n" +
		    "    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18\r\n" +
		    "\r\n" +
		    "    UNION ALL\r\n" +
		    "\r\n" +
		    "    SELECT \r\n" +
		    "     'Forced' AS outage_type,\r\n" +
		    "        element_type AS elementtype,\r\n" +
		    "        cb_outage_code_execution_time,\r\n" +
		    "        forced_request_id AS request_id,\r\n" +
		    "        element_name,\r\n" +
		    "        cb_revival_code_execution_time,\r\n" +
		    "        cb_outage_code,\r\n" +
		    "        cb_revived_code,\r\n" +
		    "        forced_reason_name AS outage_reason,\r\n" +
		    "        requester_name\r\n" +
		    "    FROM forced_outage_requests\r\n" +
		    "    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18\r\n" +
		    "\r\n" +
		    "    UNION ALL\r\n" +
		    "\r\n" +
		    "    SELECT \r\n" +
		    "     'Tripping' AS outage_type,\r\n" +
		    "        element_type AS elementtype,\r\n" +
		    "        cb_revival_code_execution_time AS cb_outage_code_execution_time,\r\n" +
		    "        element_trip_event_id AS request_id,\r\n" +
		    "        element_name,\r\n" +
		    "        NULL AS cb_revival_code_execution_time,\r\n" +
		    "        NULL AS cb_outage_code,\r\n" +
		    "        cb_revived_code,\r\n" +
		    "        requester_remarks AS outage_reason,\r\n" +
		    "        user_name AS requester_name\r\n" +
		    "    FROM element_trip_details\r\n" +
		    "    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18\r\n" +
		    ") AS trans_out_ele\r\n" +
		    "WHERE elementtype != 'GENERATING_UNIT'";
	
	public static final String sqlGetCurrentOutTransmissionLineElements = ""
		    + "SELECT element_name, \r\n"
		    + "       shutdown_tag AS reason_or_tag, \r\n"
		    + "       requester_name, \r\n"
		    + "       requester_remarks, \r\n"
		    +" 'PLANNED' AS shutdowntype\r\n"
		    + "FROM gridindia.approved_outage_requests \r\n"
		    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
		    + "  AND entity_id = 14 \r\n"
		    + "\r\n"
		    + "UNION ALL \r\n"
		    + "\r\n"
		    + "SELECT element_name, \r\n"
		    + "       outage_tag AS reason_or_tag, \r\n"
		    + "       requester_name, \r\n"
		    + "       requester_remarks, \r\n"
		    +" 'EMERGENCY' AS shutdowntype\r\n"
		    + "FROM gridindia.emergency_outage_requests \r\n"
		    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
		    + "  AND entity_id = 14 \r\n"
		    + "\r\n"
		    + "UNION ALL \r\n"
		    + "\r\n"
		    + "SELECT element_name, \r\n"
		    + "       forced_reason_name AS reason_or_tag, \r\n"
		    + "       requester_name, \r\n"
		    + "       requester_remarks, \r\n"
		    +" 'FORCED' AS shutdowntype\r\n"
		    + "FROM gridindia.forced_outage_requests \r\n"
		    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
		    + "  AND entity_id = 14 \r\n"
		    + "\r\n"
		    + "UNION ALL \r\n"
		    + "\r\n"
		    + "SELECT element_name, \r\n"
		    + "       NULL AS reason_or_tag, \r\n"
		    + "       user_name AS requester_name, \r\n"
		    + "       requester_remarks, \r\n"
		    +" 'TRIPPING' AS shutdowntype\r\n"
		    + "FROM gridindia.element_trip_details \r\n"
		    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
		    + "  AND entity_id = 14";

	
	public static final String sqlGetCurrentOutBayElements = ""
			 + "SELECT element_name, \r\n"
			    + "       shutdown_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks,\r\n"
			    +" 'PLANNED' AS shutdowntype\r\n"
			    + "FROM gridindia.approved_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 24 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       outage_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'EMERGENCY' AS shutdowntype\r\n"
			    + "FROM gridindia.emergency_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 24 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       forced_reason_name AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'FORCED' AS shutdowntype\r\n"
			    + "FROM gridindia.forced_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 24 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       NULL AS reason_or_tag, \r\n"
			    + "       user_name AS requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'TRIPING' AS shutdowntype\r\n"
			    + "FROM gridindia.element_trip_details \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 24";;
	public static final String sqlGetCurrentOutBusElements = ""
			 + "SELECT element_name, \r\n"
			    + "       shutdown_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'PLANNED' AS shutdowntype\r\n"
			    + "FROM gridindia.approved_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 16 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       outage_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'EMERGENCY' AS shutdowntype\r\n"
			    + "FROM gridindia.emergency_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 16 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       forced_reason_name AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'FORCED' AS shutdowntype\r\n"
			    + "FROM gridindia.forced_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 16 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       NULL AS reason_or_tag, \r\n"
			    + "       user_name AS requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'TRIPPING' AS shutdowntype\r\n"
			    + "FROM gridindia.element_trip_details \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 16";;
	public static final String sqlGetCurrentOutBusreactorElements = ""
			 + "SELECT element_name, \r\n"
			    + "       shutdown_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'PLANNED' AS shutdowntype\r\n"
			    + "FROM gridindia.approved_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 4 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       outage_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'EMERGENCY' AS shutdowntype\r\n"
			    + "FROM gridindia.emergency_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 4 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       forced_reason_name AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'FORCED' AS shutdowntype\r\n"
			    + "FROM gridindia.forced_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 4 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       NULL AS reason_or_tag, \r\n"
			    + "       user_name AS requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'TRIPPING' AS shutdowntype\r\n"
			    + "FROM gridindia.element_trip_details \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 4";;
	public static final String sqlGetCurrentOutFscElements = ""
			 + "SELECT element_name, \r\n"
			    + "       shutdown_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'PLANNED' AS shutdowntype\r\n"
			    + "FROM gridindia.approved_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 10 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       outage_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'EMERGENCY' AS shutdowntype\r\n"
			    + "FROM gridindia.emergency_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 10 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       forced_reason_name AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'FORCED' AS shutdowntype\r\n"
			    + "FROM gridindia.forced_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 10 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       NULL AS reason_or_tag, \r\n"
			    + "       user_name AS requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'TRIPPING' AS shutdowntype\r\n"
			    + "FROM gridindia.element_trip_details \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 10";;
	public static final String sqlGetCurrentOutHvdcLineElements = ""
			 + "SELECT element_name, \r\n"
			    + "       shutdown_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks,\r\n"
			    +" 'PLANNED' AS shutdowntype\r\n"
			    + "FROM gridindia.approved_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 15 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       outage_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'EMERGENCY' AS shutdowntype\r\n"
			    + "FROM gridindia.emergency_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 15 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       forced_reason_name AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'FORCED' AS shutdowntype\r\n"
			    + "FROM gridindia.forced_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 15 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       NULL AS reason_or_tag, \r\n"
			    + "       user_name AS requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'TRIPPING' AS shutdowntype\r\n"
			    + "FROM gridindia.element_trip_details \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 15";;
	public static final String sqlGetCurrentOutHvdcPoleElements = ""
			 + "SELECT element_name, \r\n"
			    + "       shutdown_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'PLANNED' AS shutdowntype\r\n"
			    + "FROM gridindia.approved_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 13 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       outage_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'EMERGENCY' AS shutdowntype\r\n"
			    + "FROM gridindia.emergency_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 13 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       forced_reason_name AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'FORCED' AS shutdowntype\r\n"
			    + "FROM gridindia.forced_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 13 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       NULL AS reason_or_tag, \r\n"
			    + "       user_name AS requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'TRIPING' AS shutdowntype\r\n"
			    + "FROM gridindia.element_trip_details \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 13";;
	public static final String sqlGetCurrentOutLineReactorElements = ""
			 + "SELECT element_name, \r\n"
			    + "       shutdown_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'PLANNED' AS shutdowntype\r\n"
			    + "FROM gridindia.approved_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 5 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       outage_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'EMERGENCY' AS shutdowntype\r\n"
			    + "FROM gridindia.emergency_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 5 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       forced_reason_name AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'FORCED' AS shutdowntype\r\n"
			    + "FROM gridindia.forced_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 5 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       NULL AS reason_or_tag, \r\n"
			    + "       user_name AS requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'TRIPPING' AS shutdowntype\r\n"
			    + "FROM gridindia.element_trip_details \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 5";;
	public static final String sqlGetCurrentOutTcscElements = ""
			 + "SELECT element_name, \r\n"
			    + "       shutdown_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'PLANNED' AS shutdowntype\r\n"
			    + "FROM gridindia.approved_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 12 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       outage_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'EMERGENCY' AS shutdowntype\r\n"
			    + "FROM gridindia.emergency_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 12 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       forced_reason_name AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'FORCED' AS shutdowntype\r\n"
			    + "FROM gridindia.forced_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 12 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       NULL AS reason_or_tag, \r\n"
			    + "       user_name AS requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'TRIPING' AS shutdowntype\r\n"
			    + "FROM gridindia.element_trip_details \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 12";;
	public static final String sqlGetCurrentOutTransformerElements = ""
			 + "SELECT element_name, \r\n"
			    + "       shutdown_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'PLANNED' AS shutdowntype\r\n"
			    + "FROM gridindia.approved_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 9 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       outage_tag AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'EMERGENCY' AS shutdowntype\r\n"
			    + "FROM gridindia.emergency_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 9 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       forced_reason_name AS reason_or_tag, \r\n"
			    + "       requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'FORCED' AS shutdowntype\r\n"
			    + "FROM gridindia.forced_outage_requests \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 9 \r\n"
			    + "\r\n"
			    + "UNION ALL \r\n"
			    + "\r\n"
			    + "SELECT element_name, \r\n"
			    + "       NULL AS reason_or_tag, \r\n"
			    + "       user_name AS requester_name, \r\n"
			    + "       requester_remarks, \r\n"
			    +" 'TRIPPING' AS shutdowntype\r\n"
			    + "FROM gridindia.element_trip_details \r\n"
			    + "WHERE cb_request_status_id BETWEEN 9 AND 18 \r\n"
			    + "  AND entity_id = 9";;

	public static final String sqlGetCurrentOutGenUnitElements = 
		    "SELECT * \r\n" +
		    "FROM (\r\n" +
		    "    SELECT \r\n" +
		    "     'Planned' AS outage_type,\r\n" +
		    "        elementtype AS elementtype,\r\n" +
		    "        cb_outage_code_execution_time,\r\n" +
		    "        shutdown_request_id AS request_id,\r\n" +
		    "        element_name,\r\n" +
		    "        cb_revival_code_execution_time,\r\n" +
		    "        cb_outage_code,\r\n" +
		    "        cb_revived_code,\r\n" +
		    "        reason AS outage_reason,\r\n" +
		    "        requester_name\r\n" +
		    "    FROM approved_outage_requests\r\n" +
		    "    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18\r\n" +
		    "\r\n" +
		    "    UNION ALL\r\n" +
		    "\r\n" +
		    "    SELECT \r\n" +
		    "     'Emergency' AS outage_type,\r\n" +
		    "        element_type AS elementtype,\r\n" +
		    "        cb_outage_code_execution_time,\r\n" +
		    "        emergency_request_id AS request_id,\r\n" +
		    "        element_name,\r\n" +
		    "        cb_revival_code_execution_time,\r\n" +
		    "        cb_outage_code,\r\n" +
		    "        cb_revived_code,\r\n" +
		    "        emergency_outage_reason AS outage_reason,\r\n" +
		    "        requester_name\r\n" +
		    "    FROM emergency_outage_requests\r\n" +
		    "    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18\r\n" +
		    "\r\n" +
		    "    UNION ALL\r\n" +
		    "\r\n" +
		    "    SELECT \r\n" +
		    "     'Forced' AS outage_type,\r\n" +
		    "        element_type AS elementtype,\r\n" +
		    "        cb_outage_code_execution_time,\r\n" +
		    "        forced_request_id AS request_id,\r\n" +
		    "        element_name,\r\n" +
		    "        cb_revival_code_execution_time,\r\n" +
		    "        cb_outage_code,\r\n" +
		    "        cb_revived_code,\r\n" +
		    "        forced_reason_name AS outage_reason,\r\n" +
		    "        requester_name\r\n" +
		    "    FROM forced_outage_requests\r\n" +
		    "    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18\r\n" +
		    "\r\n" +
		    "    UNION ALL\r\n" +
		    "\r\n" +
		    "    SELECT \r\n" +
		    "     'Tripping' AS outage_type,\r\n" +
		    "        element_type AS elementtype,\r\n" +
		    "        cb_revival_code_execution_time AS cb_outage_code_execution_time,\r\n" +
		    "        element_trip_event_id AS request_id,\r\n" +
		    "        element_name,\r\n" +
		    "        NULL AS cb_revival_code_execution_time,\r\n" +
		    "        NULL AS cb_outage_code,\r\n" +
		    "        cb_revived_code,\r\n" +
		    "        requester_remarks AS outage_reason,\r\n" +
		    "        user_name AS requester_name\r\n" +
		    "    FROM element_trip_details\r\n" +
		    "    WHERE cb_request_status_id >= 9 AND cb_request_status_id <= 18\r\n" +
		    ") AS trans_out_ele\r\n" +
		    "WHERE elementtype = 'GENERATING_UNIT'";
	
	public static final String sqlGetCurrentLinesOutInNonAutoMode = "SELECT *\r\n" +
			"FROM (\r\n" +
			"    SELECT elementtype, element_name, cb_outage_code_execution_time, cb_outage_code_issue_time, cb_outage_code, cb_revived_code, requester_name, requester_remarks\r\n" +
			"    FROM approved_outage_requests\r\n" +
			"    WHERE cb_outage_tag = 'A/R to Non Auto'\r\n" +
			"      AND entity_id = 14\r\n" +
			"      AND cb_request_status_id >= 9 AND cb_request_status_id <= 18\r\n" +
			"\r\n" +
			"    UNION ALL\r\n" +
			"\r\n" +
			"    SELECT element_type, element_name, cb_outage_code_execution_time, cb_outage_code_issue_time, cb_outage_code, cb_revived_code, requester_name, requester_remarks\r\n" +
			"    FROM emergency_outage_requests\r\n" +
			"    WHERE outage_tag = 'A/R Non Auto'\r\n" +
			"      AND entity_id = 14\r\n" +
			"      AND cb_request_status_id >= 9 AND cb_request_status_id <= 18\r\n" +
			"\r\n" +
			"    UNION ALL\r\n" +
			"\r\n" +
			"    SELECT element_type, element_name, cb_outage_code_execution_time, cb_outage_code_issue_time, cb_outage_code, cb_revived_code, requester_name, requester_remarks\r\n" +
			"    FROM forced_outage_requests\r\n" +
			"    WHERE forced_reason_name = 'A/R to Non Auto'\r\n" +
			"      AND entity_id = 14\r\n" +
			"      AND cb_request_status_id >= 9 AND cb_request_status_id <= 18\r\n" +
			") AS lines_non_auto";
	
	public static final String sqlCodesPendingForExecution ="SELECT * \r\n" +
	        "FROM ( \r\n" +
	        "    SELECT 'PLANNED' AS outage_type, 'Outage' AS code_type, elementtype, element_name, reason, shutdown_tag, requester_name, requester_remarks, cb_outage_code_issue_time, cb_outage_code, NULL AS cb_revived_code \r\n" +
	        "    FROM approved_outage_requests \r\n" +
	        "    WHERE cb_outage_code IS NOT NULL AND cb_outage_code_execution_time IS NULL AND cb_request_status_id >= 6 \r\n" +
	        "\r\n" +
	        "    UNION ALL \r\n" +
	        "\r\n" +
	        "    SELECT 'PLANNED' AS outage_type, 'Revival' AS code_type, elementtype, element_name, reason, shutdown_tag, requester_name, requester_remarks, cb_revival_code_issue_time, NULL AS cb_outage_code, cb_revived_code \r\n" +
	        "    FROM approved_outage_requests \r\n" +
	        "    WHERE cb_revived_code IS NOT NULL AND cb_revival_code_execution_time IS NULL AND cb_request_status_id >= 16 \r\n" +
	        "\r\n" +
	        "    UNION ALL \r\n" +
	        "\r\n" +
	        "    SELECT 'EMERGENCY' AS outage_type, 'Outage' AS code_type, element_type, element_name, emergency_outage_reason, outage_tag, requester_name, requester_remarks, cb_outage_code_issue_time, cb_outage_code, NULL AS cb_revived_code \r\n" +
	        "    FROM emergency_outage_requests \r\n" +
	        "    WHERE cb_outage_code IS NOT NULL AND cb_outage_code_execution_time IS NULL AND cb_request_status_id >= 6 \r\n" +
	        "\r\n" +
	        "    UNION ALL \r\n" +
	        "\r\n" +
	        "    SELECT 'EMERGENCY' AS outage_type, 'Revival' AS code_type, element_type, element_name, emergency_outage_reason, outage_tag, requester_name, requester_remarks, cb_revival_code_issue_time, NULL AS cb_outage_code, cb_revived_code \r\n" +
	        "    FROM emergency_outage_requests \r\n" +
	        "    WHERE cb_revived_code IS NOT NULL AND cb_revival_code_execution_time IS NULL AND cb_request_status_id >= 16 \r\n" +
	        "\r\n" +
	        "    UNION ALL \r\n" +
	        "\r\n" +
	        "    SELECT 'FORCED' AS outage_type, 'Outage' AS code_type, element_type, element_name, requester_remarks, forced_reason_name, requester_name, requester_remarks, cb_outage_code_issue_time, cb_outage_code, NULL AS cb_revived_code \r\n" +
	        "    FROM forced_outage_requests \r\n" +
	        "    WHERE cb_outage_code IS NOT NULL AND cb_outage_code_execution_time IS NULL AND cb_request_status_id >= 6 \r\n" +
	        "\r\n" +
	        "    UNION ALL \r\n" +
	        "\r\n" +
	        "    SELECT 'FORCED' AS outage_type, 'Revival' AS code_type, element_type, element_name, requester_remarks, forced_reason_name, requester_name, requester_remarks, cb_outage_code_issue_time, NULL AS cb_outage_code, cb_revived_code \r\n" +
	        "    FROM forced_outage_requests \r\n" +
	        "    WHERE cb_revived_code IS NOT NULL AND cb_revival_code_execution_time IS NULL AND cb_request_status_id >= 16 \r\n" +
	        "\r\n" +
	        "    UNION ALL \r\n" +
	        "\r\n" +
	        "    SELECT 'TRIPPING' AS outage_type, 'Revival' AS code_type, element_type, element_name, requester_remarks, NULL AS forced_reason_name, user_name, requester_remarks, cb_revival_code_issue_time, NULL AS cb_outage_code, cb_revived_code \r\n" +
	        "    FROM element_trip_details \r\n" +
	        "    WHERE cb_revived_code IS NOT NULL AND cb_revival_code_execution_time IS NULL \r\n" +
	        ") AS all_issued_codes";
	
	//Query for codes availed today but yet to be revived
	 public static final String sqlCodesAvailedTodayPendingRevival ="SELECT * \r\n" +
             "FROM approved_outage_requests \r\n" +
             "WHERE DATE(cb_outage_code_execution_time) = CURRENT_DATE \r\n" +
             "  AND cb_request_status_id >= 9 \r\n" +
             "  AND cb_revival_code_execution_time IS NULL";
//	*************************************Reporting End********************************************
}