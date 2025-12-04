package com.cdac.cb.queries;

//This is the Interface that will contain all the queries related to Postgresql


public class PostgresQueries {
	
// Example: 	
//  find all approved outage for a particular user 
//	public static final String findAllApprovedOutageRequestForUserNameQ = "SELECT * FROM  gridindia.approved_outage_requests \r\n"
//			+ "WHERE requester_name =:userName \r\n"
//			+ "AND DATE(approved_start_date) = '2023-10-01'\r\n"
//			+ "AND DATE(approved_end_date) = '2023-10-01'"
//			+ "and cb_request_status_id = 0";

	//Insert daily approved outages in PostgreSQL approved_outage_requests table
	public static final String insertDailyApprovedOutagesInPGDBRepoQ="insert into gridindia.approved_outage_requests \n"
			+ "(ID,ENTITY_ID,ELEMENT_ID,\n"
			+ "ELEMENT_NAME,ELEMENTTYPE,REASON_ID,REASON,SHUTDOWNTYPE,\n"
			+ "SHUT_DOWN_TYPE_ID,SHUTDOWN_TAG,SHUTDOWN_TAG_ID,OCC_NAME,\n"
			+ "REQUESTER_NAME,REQUESTER_ID,DAILYCONT,APPROVED_START_DATE,\n"
			+ "APPROVED_END_DATE,REQUESTER_REMARKS,AVAILINGSTATUS,STATUS,\n"
			+ "NLDC_APPROVAL_STATUS,RLDC_REMARKS,RPC_REMARKS,NLDC_REMARKS,\n"
			+ "cb_request_status_id,rerequest_eligible)\n"
			+ "values\n"
			+ "(:SHUTDOWN_REQUEST_ID,:ENTITY_ID,:ELEMENT_ID,\n"
			+ ":ELEMENT_NAME,:ELEMENTTYPE,:REASON_ID,:REASON,:SHUTDOWNTYPE,\n"
			+ ":SHUT_DOWN_TYPE_ID,:SHUTDOWN_TAG,:SHUTDOWN_TAG_ID,:OCC_NAME,\n"
			+ ":REQUESTER_NAME,:REQUESTER_ID,:DAILYCONT,:APPROVED_START_DATE,\n"
			+ ":APPROVED_END_DATE,:REQUESTER_REMARKS,:AVAILINGSTATUS,:STATUS,\n"
			+ ":NLDC_APPROVAL_STATUS,:RLDC_REMARKS,:RPC_REMARKS,:NLDC_REMARKS,\n"
			+ "0,1)";
	//AVK
	//SHUTDOWN_REQUEST_ID
	//:ID
	/*SHUTDOWN_REQUEST_ID from Oracle will go into approved_outage_requests.id
	 * and ID will be auto-inc in approved_outage_requests. Hence, ID will not be fetched from Oracle, now onwards.
	 */
	
	// /viewRequestedApprovedOutages
	public static final String requestedApprovedOutagesListRepoQ = "select * from gridindia.approved_outage_requests aor \r\n"
			+ "where cb_request_status_id between 1 and 5\r\n"
			+ "and cb_outage_code_requested_time IS NOT NULL\r\n"
			+ "and cb_outage_code_issue_time IS NULL\r\n"
			+ "and cb_outage_code_execution_time IS null\r\n"
			+ "and cb_outage_code is null\r\n"
			+ "order by cb_outage_code_requested_time DESC";
	
	
	// /eyeBtnRequestedApprovedOutages
	public static final String requestedApprovedOutagesListViewRepoQ = "select * from gridindia.approved_outage_requests aor \r\n"
			+ "where shutdown_request_id = :shutdownRequestId";
	
	// /historyOfIssuedApprovedOutageCodes
	public static final String historyOfIssuedApprovedOutageCodesRepoQ="SELECT 'PLANNED' AS outage_category,\r\n"
			+ "    approved_outage_requests.cb_other_ldc_codes AS other_ldc_codes,\r\n"
			+ "    approved_outage_requests.shutdown_request_id AS request_id,\r\n"
			+ "    approved_outage_requests.cb_outage_code AS code,\r\n"
			+ "    approved_outage_requests.cb_outage_code_issue_time AS issued_time,\r\n"
			+ "    approved_outage_requests.requester_name AS issued_to,\r\n"
			+ "    approved_outage_requests.cb_outage_code_execution_time AS execution_time,\r\n"
			+ "    approved_outage_requests.element_name,\r\n"
			+ "    approved_outage_requests.reason AS description,\r\n"
			+ "    approved_outage_requests.elementtype AS element_type,\r\n"
			+ "    'PLANNED' AS outage_type,\r\n"
			+ "    'OUTAGE' AS code_type,\r\n"
			+ "    approved_outage_requests.cb_outage_tag AS outage_tag,\r\n"
			+ "    NULL AS tag,\r\n"
			+ "    null AS tags,\r\n"
			+ "    approved_outage_requests.outage_code_issued_user AS issued_by,\r\n"
			+ "    approved_outage_requests.cb_request_status_id\r\n"
			+ "   FROM approved_outage_requests\r\n"
			+ "		where cb_request_status_id in (6, 7, 8, 9, 21)\r\n"//AVK
			+ "			and cb_outage_code IS NOT NULL \r\n"
			+ "			and cb_outage_code_issue_time IS NOT NULL \r\n"
			+ "			order by cb_outage_code_issue_time desc";
	//+ "		where cb_request_status_id in (6, 8, 9)\r\n"
	//		cb_request_status_id = 6
	//+ "			and cb_outage_code_requested_time is not null\r\n"
	
			/*"select * from gridindia.approved_outage_requests\r\n"
			+ "where cb_request_status_id = 6\r\n"
			+ "and cb_outage_code IS NOT NULL \r\n"
			+ "and cb_outage_code_requested_time is not null\r\n"
			+ "and cb_outage_code_issue_time IS NOT NULL \r\n"
			+ "order by cb_outage_code_issue_time desc";*/

	// /deniedApprovedOutagesHistory
	public static final String deniedApprovedOutagesHistoryRepoQ = "select * from gridindia.approved_outage_requests \r\n"
			+ "where cb_request_status_id = 10\r\n"
			+ "and rerequest_eligible = 0\r\n"
			+ "and cb_outage_code_requested_time is not null\r\n"
			+ "and cb_outage_code_issue_time IS null\r\n"
			+ "and cb_outage_code_execution_time is null\r\n"
			+ "and cb_outage_code IS NULL\r\n"
			+ "and cb_outage_request_denied_time IS NOT NULL\r\n"
			+ "order by cb_outage_request_denied_time desc";


	public static final String viewAllRequestsWithStatusAndGridCodesRepoQ = "select * from gridindia.approved_outage_requests aor\r\n"
			+ "order by cb_inserted_on desc;";


	public static final String showEligibleRequestsForUpdateOutageTimingRepoQ = "select * from gridindia.approved_outage_requests\r\n"
			+ "where cb_request_status_id = 8\r\n"
			+ "and cb_outage_code_requested_time is not null\r\n"
			+ "and cb_outage_code_issue_time is not null\r\n"
			+ "and cb_outage_code_execution_time IS NOT NULL\r\n"
			+ "and cb_outage_code IS NOT NULL\r\n"
			+ "and cb_outage_updated_oracle is null\r\n"
			+ "and cb_outage_updated_oracle_time is null\r\n"
			+ "order by cb_outage_code_execution_time desc";


//	public static final String viewReceivedRequestsForApprovedRevivalCodeGenerationRepoQ = "select * from gridindia.approved_outage_requests\r\n"
//			+ "where cb_request_status_id in (11,13)\r\n"
//			+ "order by cb_revival_code_requested_time desc";   // previous query for rest api below is the websocket impl
	
	/*This repo will provide revival requests from stakeholder for emergency, forced, tripping and
	 * approved outages, with status id=11, 12, 13, 14 and 15.
	 * AVK
	 */
	public static final String viewReceivedRequestsForApprovedRevivalCodeGenerationRepoQ ="SELECT data_source_table, reason, status, element_name, elementtype, entity_id, element_id, requester_id, occ_name, rpc_remarks, requester_name, availingstatus, oracle_record_id, cb_outage_code_execution_time, cb_revival_code_execution_time, shutdown_request_id, nldc_approval_status, cb_revival_request_denied_remarks, cb_operator_last_outage_execution_updated_time, cb_outage_request_denied_remarks, cb_operator_last_outage_revival_updated_time, cb_request_status_id, outage_code_cancellation_time, cb_revival_updated_oracle, revival_code_cancellation_time, cb_outage_updated_oracle_time, cb_outage_code_requested_time, cb_revival_code_requested_time, requester_remarks, cb_revival_updated_oracle_time, cb_outage_request_denied_time, approved_end_date, cb_outage_updated_oracle, cb_is_opportunity_revived, cb_outage_code_issue_time, rerequest_eligible, cb_updated_requester_remarks, shut_down_type_id, approved_start_date, cb_revival_code_issue_time, cb_revival_request_denied_time, cb_outage_code, cb_inserted_on, nldc_remarks, cb_revived_code, shutdown_tag, reason_id, rldc_remarks, shutdown_tag_id, dailycont, shutdowntype, operator_outage_remarks, operator_revival_remarks, cb_other_ldc_codes, cb_outage_tag, id\r\n"
			+ "FROM gridindia.revival_request_table_view order by cb_revival_code_requested_time desc nulls last";
			
			
			/*"SELECT data_source_table, reason, status, element_name, elementtype, entity_id, element_id, requester_id, occ_name, rpc_remarks, requester_name, availingstatus, oracle_record_id, cb_outage_code_execution_time, cb_revival_code_execution_time, shutdown_request_id, nldc_approval_status, cb_revival_request_denied_remarks, cb_operator_last_outage_execution_updated_time, cb_outage_request_denied_remarks, cb_operator_last_outage_revival_updated_time, cb_request_status_id, outage_code_cancellation_time, cb_revival_updated_oracle, revival_code_cancellation_time, cb_outage_updated_oracle_time, cb_outage_code_requested_time, cb_revival_code_requested_time, requester_remarks, cb_revival_updated_oracle_time, cb_outage_request_denied_time, approved_end_date, cb_outage_updated_oracle, cb_is_opportunity_revived, cb_outage_code_issue_time, rerequest_eligible, cb_updated_requester_remarks, shut_down_type_id, approved_start_date, cb_revival_code_issue_time, cb_revival_request_denied_time, cb_outage_code, cb_inserted_on, nldc_remarks, cb_revived_code, shutdown_tag, reason_id, rldc_remarks, shutdown_tag_id, dailycont, shutdowntype, operator_outage_remarks, operator_revival_remarks, cb_other_ldc_codes, cb_outage_tag, id \r\n"
			+ "FROM gridindia.revival_request_table_view order by cb_revival_code_requested_time desc";*/
	


	public static final String viewButtonForMoreDetailsAboutRequestRepoQ = "select * from gridindia.approved_outage_requests \r\n"
			+ "where shutdown_request_id = :shutdownRequestId";


	public static final String revivalRequestConsentRemarksOwnerMappingRepoQ = "select user_id,user_name from gridindia.user_details where user_id not in (select requested_user_id \r\n"
			+ "from gridindia.consent_mapping where request_id = :shutdownRequestId) order by user_name";


	public static final String revivalRequestConsentRemarksInsertDetailsRepoQ = "insert into gridindia.consent_mapping(request_id ,requested_by ,requested_user_id, request_type, consent_flag)\r\n"
			+ "values (:requestId ,:requestedBy ,:requestedUserId,'r',1)";


	public static final String createRevivalOutageCodeRepoQ = "update gridindia.approved_outage_requests\r\n"
			+ "set cb_revival_code_issue_time = current_timestamp,\r\n"
			+ "cb_request_status_id = 16,\r\n"
			+ "cb_revived_code = :cb_revived_code,\r\n"
			+ "operator_revival_remarks = :operatorsRemark,\r\n"
			+ "revival_code_issued_user  = :username,"
			+ "other_ldc_codes_revival=:other_ldc_codes_revival\r\n"
			+ "where cb_request_status_id in (9,11,13)\r\n"
			+ "and shutdown_request_id = :shutdown_request_id";


	public static final String getApprovedOutageByShutdownRequestIdRepoQ = "select aor.* from gridindia.approved_outage_requests aor\r\n"
			+ "where shutdown_request_id = :shutdown_request_id";


	public static final String historyOfIssuedApprovedRevivalCodesRepoQ = "select * from gridindia.approved_outage_requests \r\n"
			+ "where cb_revived_code IS NOT NULL \r\n"
			+ "order by cb_revival_code_issue_time desc";

// already present with wrong query so commented
//	public static final String denyCodeGenerationOfApprovedRevivalRequestRepoQ = "select * from gridindia.approved_outage_requests aor \r\n"
//			+ "where cb_request_status_id = 20\r\n"
//			+ "and cb_revived_code IS NULL \r\n"
//			+ "and cb_revival_code_issue_time IS NULL \r\n"
//			+ "and cb_revival_request_denied_time IS NOT NULL\r\n"
//			+ "order by cb_revival_request_denied_time desc";
	
	public static final String denyCodeGenerationOfApprovedRevivalRequestRepoQ = "update gridindia.approved_outage_requests \r\n"
			+ "set cb_revival_code_requested_time = NULL, \r\n"
			+ "cb_revival_request_denied_time = current_timestamp,\r\n"
			+ "cb_revival_request_denied_remarks = :cbRevivalRequestDeniedRemarks,\r\n"
			+ "cb_request_status_id = 9\r\n"
			//+ "where cb_revival_code_requested_time is not null\r\n"
			+ "where cb_request_status_id in (11,13)\r\n"
			+ "and shutdown_request_id = :shutdownRequestId";
			//+ "and requester_name = :requesterName";
			//AVK


	public static final String deniedApprovedRevivalHistoryRepoQ = "select * from gridindia.approved_outage_requests \r\n"
			+ "where cb_request_status_id = 20\r\n"
			+ "and cb_revival_code_requested_time is not null\r\n"
			+ "and cb_revival_code_issue_time is null\r\n"
			+ "and cb_revival_code_execution_time is null\r\n"
			+ "and cb_revived_code IS NULL \r\n"
			+ "and cb_revival_request_denied_time IS NOT NULL\r\n"
			+ "order by cb_revival_request_denied_time desc";


	public static final String eligibleForMailAlertsForLateRevivalCodeRequestsRepoQ = "select * from gridindia.approved_outage_requests aor \r\n"
			+ "where current_timestamp > aor.approved_end_date\r\n"
			+ "and aor.cb_outage_code_requested_time is not null\r\n"
			+ "and aor.cb_outage_code_issue_time is not null\r\n"
			+ "and aor.cb_outage_code_execution_time is not null\r\n"
			+ "and aor.cb_outage_code is not null \r\n"
			+ "and aor.cb_outage_request_denied_time is null\r\n"
			+ "and aor.cb_request_status_id = 8\r\n"
			+ "and aor.cb_revival_code_requested_time is null\r\n"
			+ "and aor.cb_revival_code_issue_time is null \r\n"
			+ "and aor.cb_revival_code_execution_time is null \r\n"
			+ "and aor.cb_revived_code is null\r\n"
			+ "order by aor.approved_end_date desc";


	public static final String showHistoryOfUpdatedOutagesTimingsRepoRepoQ = "select * from gridindia.approved_outage_requests aor \r\n"
			+ "where aor.cb_outage_updated_oracle_time is not null\r\n"
			+ "and aor.cb_outage_updated_oracle = 'y'\r\n"
			+ "order by aor.cb_outage_updated_oracle_time desc";


	public static final String showHistoryOfUpdatedRevivalTimingsRepoQ = "select * from gridindia.approved_outage_requests aor \r\n"
			+ "where aor.cb_revival_updated_oracle_time  is not null\r\n"
			+ "and aor.cb_revival_updated_oracle = 'y'\r\n"
			+ "order by aor.cb_revival_updated_oracle_time desc";


	public static final String mailAlertsForLateRevivalCodeRequestRepoQ = "insert into gridindia.mail_alerts(request_id) values(:requestId)";


	
	// /viewOutageRequestConsentEntities			ss
	/*public static final String viewOutageRequestConsentEntitiesRepoQ = "select user_id,user_name from gridindia.user_details \r\n"
			+ "order by user_name";*/
	
	public static final String viewOutageRequestConsentEntitiesRepoQ="select\r\n"
			+ "user_id,\r\n"
			+ "user_name\r\n"
			+ "from gridindia.user_details\r\n"
			+ "where user_active_status='A'"
			+ "order by user_name";


	
	// /insertOutageRequestConsentEntities				ss
	public static final String insertOutageRequestConsentEntitiesRepoQ = "insert into gridindia.consent_mapping(request_id ,requested_by ,requested_user_id, request_type,consent_flag)\r\n"
			+ "values (:requestId ,:requestedBy ,:requestedUserIdInt,'o',1)";

	
	//	/createApprovedOutageCode				ss
	public static final String createApprovedOutageCodeRepoQ = "update gridindia.approved_outage_requests \r\n"
			+ "set cb_outage_code_issue_time = current_timestamp, \r\n"
			+ "cb_request_status_id = 6,\r\n"
			+ "cb_outage_code = :cbOutageCode,\r\n"
			+ "operator_outage_remarks = :operatorsRemark,\r\n"
			+ "cb_outage_tag_id=:cbOutageTagId,\r\n"
			+ "cb_outage_tag = :cbOutageTag,\r\n"
			+ "cb_other_ldc_codes = :cbOtherLdcCodes,\r\n"
			+ "outage_code_issued_user = :username\r\n"
			+ "where cb_request_status_id in (0,1,3)\r\n"
			+ "and cb_outage_code_issue_time IS NULL\r\n"
			+ "and cb_outage_code IS null\r\n"
			+ "and cb_outage_code_execution_time is null\r\n"
			+ "and shutdown_request_id = :shutdownRequestId";

	
	// /denyCodeGenerationOfApprovedOutageRequest				ss
	// permanently denied
	// permanently denied rerequest = 0
	public static final String denyCodeGenerationOfApprovedOutageRequestRepoQ=
			"update gridindia.approved_outage_requests\r\n"
			+ "set cb_request_status_id=10,\r\n"
			+ "rerequest_eligible=0,\r\n"
			+ "cb_outage_request_denied_remarks=:cb_outage_request_denied_remarks,\r\n"
			+ "cb_outage_request_denied_time=CURRENT_TIMESTAMP \r\n"
			+ "where cb_request_status_id in (1, 3)\r\n"
			+ "and shutdown_request_id=:shutdown_request_id";
			
			/*"update gridindia.approved_outage_requests\r\n"
			+ "set cb_request_status_id = 10,\r\n"
			+ "rerequest_eligible = 0,\r\n"
			+ "cb_outage_request_denied_remarks= :cbOutageRequestDeniedRemarks,\r\n"
			+ "cb_outage_request_denied_time = CURRENT_TIMESTAMP \r\n"
			+ "where cb_request_status_id in (1,2,3,5)\r\n"
			//+ "and cb_outage_code_requested_time IS NOT NULL \r\n"
			//+ "and cb_outage_code_execution_time IS NULL\r\n"
			//+ "and cb_outage_code_issue_time IS NULL\r\n"
			//+ "and cb_outage_code IS NULL\r\n"
			//+ "and cb_outage_request_denied_time IS null\r\n"
			//+ "and cb_outage_request_denied_remarks is null\r\n"
			+ "and shutdown_request_id = :shutdownRequestId";*/
	
	
	// /denyCodeGenerationOfApprovedOutageRequest				ss
	// temporarily denying
	// temporarily denying : rerequest = 1	
	public static final String makingEligibleForRequestRepoQ =
			"update gridindia.approved_outage_requests\r\n"
			+ "set cb_request_status_id = 0,\r\n"
			+ "rerequest_eligible = 1\r\n"
			+ "where cb_request_status_id in (1,3)\r\n"
			+ "and shutdown_request_id = :shutdownRequestId";
			
			/*"update gridindia.approved_outage_requests\r\n"
			+ "set cb_request_status_id = 0,\r\n"
			+ "rerequest_eligible = 1,\r\n"
			+ "cb_outage_code_requested_time = null,\r\n"
			+ "cb_updated_requester_remarks = NULL\r\n"
			+ "where cb_request_status_id in (1,3)\r\n"
			//+ "and cb_outage_code_requested_time IS NOT NULL\r\n"
			//+ "and cb_outage_code_execution_time IS NULL\r\n"
			//+ "and cb_outage_code_issue_time IS NULL\r\n"
			//+ "and cb_outage_code IS NULL\r\n"
			+ "and shutdown_request_id = :shutdownRequestId";*/
	
	
	
	
	
	
	

	//get approved outage code issue time for validation
	public static final String sqlApprovedOutageIssueTime="select cb_outage_code_issue_time\r\n"
			+ "from gridindia.approved_outage_requests where shutdown_request_id=:shutdown_request_id";
	
	
	// 4.2 /reviewAndUpdateOutageExecutionTime				ss
	public static final String reviewAndUpdateOutageExecutionTimeRepoQ = "update gridindia.approved_outage_requests \r\n"
			+ "set cb_outage_code_execution_time = :cbOutageCodeExecutionTime,\r\n"
			+ "cb_operator_last_outage_execution_updated_time = current_timestamp\r\n"
			+ "where cb_outage_code IS NOT null\r\n"
			+ "and cb_request_status_id in (6,8)\r\n"
			+ "and shutdown_request_id = :shutdownRequestId";



	
	// /showEligibleRequestsForUpdateRevivalTiming			ss
	public static final String showEligibleRequestsForUpdateRevivalTimingRepoQ = "select * from gridindia.approved_outage_requests\r\n"
			+ "where cb_request_status_id = 18\r\n"
			+ "and cb_revival_code_requested_time is not null\r\n"
			+ "and cb_revival_code_issue_time is not null\r\n"
			+ "and cb_revival_code_execution_time is not null\r\n"
			+ "and cb_revived_code IS NOT null\r\n"
			+ "and cb_revival_updated_oracle is null\r\n"
			+ "and cb_revival_updated_oracle_time is null\r\n"
			+ "order by cb_revival_code_execution_time desc";


	
	//	4.4.1 - Review and update revival execution time
	// /reviewAndUpdateRevivalExecutionTime			ss
	public static final String reviewAndUpdateRevivalExecutionTimeRepoQ = "update gridindia.approved_outage_requests \r\n"
			+ "set cb_revival_code_execution_time = :cbRevivalCodeExecutionTime,\r\n"
			+ "cb_operator_last_outage_revival_updated_time = current_timestamp\r\n"
			+ "where cb_revived_code IS NOT null\r\n"
			+ "and cb_request_status_id in (16,18)\r\n"
			+ "and shutdown_request_id = :shutdownRequestId";


	
	// /historyOfSentMails		ss
//	public static final String historyOfSentMailsRepoQ = "SELECT jsonb_build_object(\r\n"
//			+ "    'mail_alerts', ma.*,\r\n"
//			+ "    'approved_outage_requests', aor.*\r\n"
//			+ ")\r\n"
//			+ "FROM gridindia.mail_alerts ma\r\n"
//			+ "JOIN gridindia.approved_outage_requests aor \r\n"
//			+ "    ON ma.request_id = aor.shutdown_request_id\r\n"
//			+ "ORDER BY ma.mail_time DESC";
	
//	public static final String historyOfSentMailsRepoQ = "select ma.*, aor.* from gridindia.mail_alerts ma \r\n"
//			+ "join gridindia.approved_outage_requests aor on ma.request_id = aor.shutdown_request_id \r\n"
//			+ "order by ma.mail_time desc ";
	
	public static final String historyOfSentMailsRepoQ = "select * from gridindia.mail_alerts ma \r\n"
			+ "join gridindia.approved_outage_requests aor on ma.request_id = aor.shutdown_request_id \r\n"
			+ "order by ma.mail_time desc ";
	
	
	



	
	// /detailsOfMailSentHistoryForSpecificRequest		ss
	public static final String detailsOfMailSentHistoryForSpecificRequestRepoQ = "select * from gridindia.mail_alerts ma \r\n"
			+ "join gridindia.approved_outage_requests aor on ma.request_id = aor.shutdown_request_id \r\n"
			+ "where aor.shutdown_request_id = :shutdownRequestId\r\n"
			+ "order by ma.mail_time desc";


	
	
	// /pushOutageDateAndTimeToReportingSoftwareDatabase	ss
	public static final String pushOutageDateAndTimeToReportingSoftwareDatabaseRepoQ = "update gridindia.approved_outage_requests \r\n"
			+ "set cb_outage_updated_oracle_time = CURRENT_TIMESTAMP,\r\n"
			+ "cb_request_status_id = 9,\r\n"
			+ "cb_outage_updated_oracle='y'\r\n"
			+ "where shutdown_request_id = :shutdownRequestId";


	
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase 		ss
	public static final String pushRevivalDateAndTimeToReportingSoftwareDatabaseRepoQ = "update gridindia.approved_outage_requests \r\n"
			+ "set cb_revival_updated_oracle_time = CURRENT_TIMESTAMP,\r\n"
			+ "cb_request_status_id = 19,\r\n"
			+ "cb_revival_updated_oracle='y'\r\n"
			+ "where shutdown_request_id = :shutdownRequestId";


	
	// /viewReceivedConsents  		ss
	public static final String viewReceivedConsentsRepoQ = "select * from gridindia.submitted_consent_details scd \r\n"
			+ "join gridindia.user_details ud on ud.user_id = scd.user_id \r\n"
			+ "join gridindia.owner_details od on od.owner_id = scd.owner_id\r\n"
			+ "where scd.request_id = :shutdownRequestId\r\n"
			+ "order by scd.consent_submit_time";
	
//	public static final String viewReceivedConsentsRepoQ = "select * from gridindia.submitted_consent_details";
	


	public static final String detailsOfUsernameMailRepoQ = "select * from gridindia.user_details ud  \r\n"
			+ "join gridindia.approved_outage_requests aor on aor.requester_name = ud.user_name \r\n"
			+ "where aor.shutdown_request_id = :shutdownRequestId";


	
	//View requested consents			ss
	// /viewRequestedConsents
	public static final String viewRequestedConsentsRepoQ = "select od.owner_name from gridindia.consent_mapping cm \r\n"
			+ "join gridindia.owner_details od on cm.requested_owner_id = od.owner_id  \r\n"
			+ "where request_id = :shutdownRequestId";


	
	//View Consent for request			ss
	// /viewConsentsForRequest
//	public static final String viewConsentsForRequestRepoQ = "select scd.* from gridindia.submitted_consent_details scd \r\n"
//			+ "where scd.request_id = :shutdownRequestId \r\n"
//			+ "order by scd.consent_submit_time";
	public static final String viewConsentsForRequestRepoQ = "SELECT\r\n"
			+ "    scd.id,\r\n"
			+ "    scd.comment,\r\n"
			+ "    scd.request_id,\r\n"
			+ "    ud.user_name,\r\n"
			+ "    scd.consent_submit_time,\r\n"
			+ "    cfd.chat_id,\r\n"
			+ "    -- Flag logic, checking if chat_file is present or not\r\n"
			+ "    CASE\r\n"
			+ "        WHEN cfd.chat_id IS NOT NULL AND cfd.chat_file IS NOT NULL THEN 1\r\n"
			+ "        WHEN cfd.chat_id IS NULL THEN 0\r\n"
			+ "        ELSE 0\r\n"
			+ "    END AS flag\r\n"
			+ "FROM\r\n"
			+ "    gridindia.submitted_consent_details scd\r\n"
			+ "JOIN\r\n"
			+ "    gridindia.user_details ud ON scd.user_id = ud.user_id\r\n"
			+ "LEFT JOIN\r\n"
			+ "    gridindia.consent_file_details cfd ON cfd.chat_id = scd.id  -- Change to LEFT JOIN\r\n"
			+ "WHERE\r\n"
			+ "    scd.request_id = :shutdownRequestId\r\n"
			+ "ORDER BY\r\n"
			+ "    scd.consent_submit_time";


	public static final String statusUpdatedAfterInsertionRepoQ = "update gridindia.approved_outage_requests \r\n"
			+ "set cb_request_status_id = 3\r\n"
			+ "where shutdown_request_id = :requestId";


	public static final String updateStatusAfterInsertionOfRevivalRequestServiceRepoQ = "update gridindia.approved_outage_requests \r\n"
			+ "set cb_request_status_id = 13\r\n"
			+ "where shutdown_request_id = :requestId";


	
	// Outage Request Consent + Remarks 			ss
	// /insertOutageRequestConsentEntities	
	public static final String insertSubmittedConsentDetailsByOperatorQ = "INSERT INTO gridindia.submitted_consent_details (request_id, user_id, comment)\r\n"
			+ "VALUES (:requestId,:userId,:comment)\r\n"
			+ "RETURNING id";


	public static final String checkingConsentMappingTableForARequestIdRepoQ = "select * from gridindia.consent_mapping where request_id = :requestId";

	
	
	
	// /revivalRequestConsentRemarksInsertDetails     REVIVAL	ss
	public static final String insertSubmittedConsentDetailsByOperatorRevivalQ = "insert into gridindia.submitted_consent_details (request_id,user_id,comment)\r\n"
			+ "values(:requestId,:userId,:comment)\r\n"
			+ "RETURNING id";

	
	// For list of submitted consent details 			ss
	// /forListofSubmittedConsentDetails 
	public static final String forListofSubmittedConsentDetailsRepoQ = "select aor.shutdown_request_id ,aor.element_name, aor.elementtype, aor.requester_name, ud.user_name,cm.consent_requested_time\r\n"
			+ "from gridindia.approved_outage_requests aor\r\n"
			+ "join gridindia.consent_mapping cm on aor.shutdown_request_id = cm.request_id\r\n"
			+ "join gridindia.user_details ud on cm.requested_user_id = ud.user_id\r\n"
			+ "where aor.cb_request_status_id in (3,13)\r\n"
			+ "order by cm.consent_requested_time desc";


	
	
	
	
	// For getting current digit for issuing code 			ss
	// used in grid code generation
	public static final String getGridCodeDigitsQ = "select gridindia.code_id_function()";


	



	
	// Push outage date & time to Reporting Software Database
	// /pushOutageDateTimeToRealTimeOutageTable	
	// oracle 
	public static final String pushOutageDateTimeIntermediateRepoQ = "select  entity_id, element_id , cb_outage_code_execution_time \r\n"
			+ ",element_name, shutdown_request_id  from gridindia.approved_outage_requests where shutdown_request_id = :shutdownRequestId";


	// /createApprovedOutageCode
	public static final String getElementNameRepoQ = "select element_name from gridindia.approved_outage_requests\r\n"
			+ "where shutdown_request_id = :shutdownRequestId";



	
	
	public static final String getCbRevivalCodeExecutionTimeRepoQ = "select cb_revival_code_execution_time from gridindia.approved_outage_requests where shutdown_request_id = :shutdownRequestId";


	public static final String updateRevivalDateTimeinPostgresQ = "update gridindia.approved_outage_requests \r\n"
			+ "set cb_revival_updated_oracle_time = current_timestamp,\r\n"
			+ "cb_request_status_id = 19,\r\n"
			+ "cb_revival_updated_oracle='y'\r\n"
			+ "where shutdown_request_id = :shutdownRequestId";

	//AVK
	//Cancel approved outage code
	public static final String sqlCancellationOfOutageCode="UPDATE gridindia.approved_outage_requests\r\n"
			+ "SET cb_request_status_id=7,\r\n"
			+ "outage_code_cancellation_time=CURRENT_TIMESTAMP\r\n"
			+ "WHERE cb_request_status_id in (6, 21)\r\n"
			+ "AND cb_outage_code_execution_time IS NULL\r\n"
			+ "AND cb_outage_code IS NOT NULL\r\n"
			+ "AND shutdown_request_id=:shutdown_request_id";
	
	//AVK
	//Get details of current approved outage row for re-request after outage cancellation
	public static final String sqlGetDetailsOfApprovedRowAfterOutageCancel="select\r\n"
			+ "id,\r\n"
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
			+ "nldc_remarks\r\n"
			+ "from gridindia.approved_outage_requests\r\n"
			+ "where shutdown_request_id=:shutdown_request_id";
	
	//AVK
	//Insert new approved outage row after outage cancellation for re-request
	public static final String sqlInsertNewApprovedRowAfterOutageCancel="insert into gridindia.approved_outage_requests\r\n"
			+ "(\r\n"
			//+ "	shutdown_request_id,\r\n"
			+ "	id,\r\n"
			+ "	entity_id,\r\n"
			+ "	element_id,\r\n"
			+ "	element_name,\r\n"
			+ "	elementtype,\r\n"
			+ "	reason_id,\r\n"
			+ "	reason,\r\n"
			+ "	shutdowntype,\r\n"
			+ "	shut_down_type_id,\r\n"
			+ "	shutdown_tag,\r\n"
			+ "	shutdown_tag_id,\r\n"
			+ "	occ_name,\r\n"
			+ "	requester_name,\r\n"
			+ "	requester_id,\r\n"
			+ "	dailycont,\r\n"
			+ "	approved_start_date,\r\n"
			+ "	approved_end_date,\r\n"
			+ "	requester_remarks,\r\n"
			+ "	availingstatus,\r\n"
			+ "	status,\r\n"
			+ "	nldc_approval_status,\r\n"
			+ "	rldc_remarks,\r\n"
			+ "	rpc_remarks,\r\n"
			+ "	nldc_remarks,\r\n"
			+ "	cb_request_status_id,\r\n"
			+ " rerequest_eligible"
			+ ")\r\n"
			+ "values\r\n"
			+ "(\r\n"
			//+ "	:shutdown_request_id,\r\n"
			+ "	:id,\r\n"
			+ "	:entity_id,\r\n"
			+ "	:element_id,\r\n"
			+ "	:element_name,\r\n"
			+ "	:elementtype,\r\n"
			+ "	:reason_id,\r\n"
			+ "	:reason,\r\n"
			+ "	:shutdowntype,\r\n"
			+ "	:shut_down_type_id,\r\n"
			+ "	:shutdown_tag,\r\n"
			+ "	:shutdown_tag_id,\r\n"
			+ "	:occ_name,\r\n"
			+ "	:requester_name,\r\n"
			+ "	:requester_id,\r\n"
			+ "	:dailycont,\r\n"
			+ "	:approved_start_date,\r\n"
			+ "	:approved_end_date,\r\n"
			+ "	:requester_remarks,\r\n"
			+ "	:availingstatus,\r\n"
			+ "	:status,\r\n"
			+ "	:nldc_approval_status,\r\n"
			+ "	:rldc_remarks,\r\n"
			+ "	:rpc_remarks,\r\n"
			+ "	:nldc_remarks,\r\n"
			+ "	:cb_request_status_id,\r\n"
			+ " :rerequest_eligible"
			+ ")";
	
	//AVK
	//Cancel approved revival code
	public static final String sqlCancellationOfRevival="UPDATE gridindia.approved_outage_requests\r\n"
			+ "SET cb_request_status_id=17,\r\n"
			+ "revival_code_cancellation_time=CURRENT_TIMESTAMP\r\n"
			+ "WHERE cb_request_status_id in (16,22)\r\n"
			+ "AND cb_revival_code_execution_time IS NULL\r\n"
			+ "AND cb_revived_code IS NOT NULL\r\n"
			+ "AND shutdown_request_id=:shutdown_request_id";
	
	//AVK
	//Failed revival
	public static final String sqlFailedRevival="UPDATE gridindia.approved_outage_requests\r\n"
			+ "SET cb_request_status_id=23\r\n"
			+ "WHERE cb_request_status_id=16\r\n"
			+ "AND shutdown_request_id=:shutdown_request_id"
			+ "AND cb_revival_code_execution_time IS NULL\r\n"
			+ "AND cb_revived_code IS NOT NULL\r\n";
	
	//AVK
	//Get details of current approved outage row for re-request after revival cancellation
	public static final String sqlGetDetailsOfApprovedRowAfterRevivalCancel="select\r\n"
			+ "id,\r\n"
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
			+ "cb_outage_code_requested_time,\r\n"
			+ "cb_outage_code_execution_time,\r\n"
			+ "cb_outage_code_issue_time,\r\n"
			+ "cb_updated_requester_remarks,\r\n"
			+ "cb_outage_code,\r\n"
			+ "cb_is_opportunity_revived,\r\n"
			+ "cb_outage_updated_oracle_time,\r\n"
			+ "cb_operator_last_outage_execution_updated_time,\r\n"
			+ "rerequest_eligible,\r\n"
			+ "oracle_record_id,\r\n"
			+ "cb_outage_updated_oracle,\r\n"
			+ "operator_outage_remarks,\r\n"
			+ "cb_other_ldc_codes,\r\n"
			+ "cb_outage_tag,\r\n"
			+ "previously_out,\r\n"
			+ "outage_code_issued_user,\r\n"
			+ "cb_outage_tag_id\r\n"
			+ "from gridindia.approved_outage_requests\r\n"
			+ "where shutdown_request_id=:shutdown_request_id";
	
	//AVK
	//Insert new approved outage row after revival cancellation for re-request
	public static final String sqlInsertNewApprovedRowAfterRevivalCancel="insert into gridindia.approved_outage_requests\r\n"
			+ "(\r\n"
			//+ "	shutdown_request_id,\r\n"
			+ "	id,\r\n"
			+ "	entity_id,\r\n"
			+ "	element_id,\r\n"
			+ "	element_name,\r\n"
			+ "	elementtype,\r\n"
			+ "	reason_id,\r\n"
			+ "	reason,\r\n"
			+ "	shutdowntype,\r\n"
			+ "	shut_down_type_id,\r\n"
			+ "	shutdown_tag,\r\n"
			+ "	shutdown_tag_id,\r\n"
			+ "	occ_name,\r\n"
			+ "	requester_name,\r\n"
			+ "	requester_id,\r\n"
			+ "	dailycont,\r\n"
			+ "	approved_start_date,\r\n"
			+ "	approved_end_date,\r\n"
			+ "	requester_remarks,\r\n"
			+ "	availingstatus,\r\n"
			+ "	status,\r\n"
			+ "	nldc_approval_status,\r\n"
			+ "	rldc_remarks,\r\n"
			+ "	rpc_remarks,\r\n"
			+ "	nldc_remarks,\r\n"
			+ "	cb_outage_code_requested_time,\r\n"
			+ "	cb_outage_code_execution_time,\r\n"
			+ "	cb_request_status_id,\r\n"
			+ "	cb_outage_code_issue_time,\r\n"
			+ "	cb_updated_requester_remarks,\r\n"
			+ "	cb_outage_code,\r\n"
			+ "	cb_is_opportunity_revived,\r\n"
			+ "	cb_outage_updated_oracle_time,\r\n"
			+ "	cb_operator_last_outage_execution_updated_time,\r\n"
			+ "	rerequest_eligible,\r\n"
			+ "	oracle_record_id,\r\n"
			+ "	cb_outage_updated_oracle,\r\n"
			+ "	operator_outage_remarks,\r\n"
			+ "	cb_other_ldc_codes,\r\n"
			+ "	cb_outage_tag,\r\n"
			+ "	previously_out,\r\n"
			+ "	outage_code_issued_user,\r\n"
			+ "	cb_outage_tag_id\r\n"
			+ ")\r\n"
			+ "values\r\n"
			+ "(\r\n"
			//+ "	:shutdown_request_id,\r\n"
			+ "	:id,\r\n"
			+ "	:entity_id,\r\n"
			+ "	:element_id,\r\n"
			+ "	:element_name,\r\n"
			+ "	:elementtype,\r\n"
			+ "	:reason_id,\r\n"
			+ "	:reason,\r\n"
			+ "	:shutdowntype,\r\n"
			+ "	:shut_down_type_id,\r\n"
			+ "	:shutdown_tag,\r\n"
			+ "	:shutdown_tag_id,\r\n"
			+ "	:occ_name,\r\n"
			+ "	:requester_name,\r\n"
			+ "	:requester_id,\r\n"
			+ "	:dailycont,\r\n"
			+ "	:approved_start_date,\r\n"
			+ "	:approved_end_date,\r\n"
			+ "	:requester_remarks,\r\n"
			+ "	:availingstatus,\r\n"
			+ "	:status,\r\n"
			+ "	:nldc_approval_status,\r\n"
			+ "	:rldc_remarks,\r\n"
			+ "	:rpc_remarks,\r\n"
			+ "	:nldc_remarks,\r\n"
			+ "	:cb_outage_code_requested_time,\r\n"
			+ "	:cb_outage_code_execution_time,\r\n"
			+ "	:cb_request_status_id,\r\n"
			+ "	:cb_outage_code_issue_time,\r\n"
			+ "	:cb_updated_requester_remarks,\r\n"
			+ "	:cb_outage_code,\r\n"
			+ "	:cb_is_opportunity_revived,\r\n"
			+ "	:cb_outage_updated_oracle_time,\r\n"
			+ "	:cb_operator_last_outage_execution_updated_time,\r\n"
			+ "	:rerequest_eligible,\r\n"
			+ "	:oracle_record_id,\r\n"
			+ "	:cb_outage_updated_oracle,\r\n"
			+ "	:operator_outage_remarks,\r\n"
			+ "	:cb_other_ldc_codes,\r\n"
			+ "	:cb_outage_tag,\r\n"
			+ "	:previously_out,\r\n"
			+ "	:outage_code_issued_user,\r\n"
			+ "	:cb_outage_tag_id\r\n"
			+ ")";
	
	
	
	
	// cancellation of outage code  			ss
	// /cancellationOfOutageCode
//	public static final String cancellationOfOutageCodeRepoQ = "update gridindia.approved_outage_requests \r\n"
//			+ "set cb_request_status_id = 7,\r\n"
//			+ "outage_code_cancellation_time = current_timestamp\r\n"
//			+ "where cb_request_status_id in (6,21)\r\n"
//			+ "and cb_outage_code_issue_time is not null\r\n"
//			+ "and cb_outage_code_execution_time is null\r\n"
//			+ "and cb_outage_code is not null\r\n"
//			+ "and cb_outage_request_denied_time is null\r\n"
//			+ "and shutdown_request_id = :shutdownRequestId";
	/*public static final String cancellationOfOutageCodeRepoQ = "update gridindia.approved_outage_requests \r\n"
			+ "set cb_request_status_id = 7,\r\n"
			+ "outage_code_cancellation_time = current_timestamp\r\n"
			+ "where cb_request_status_id in (6,21)\r\n"
			+ "and cb_outage_code_issue_time is not null\r\n"
			+ "and cb_outage_code_execution_time is null\r\n"
			+ "and cb_outage_code is not null\r\n"
			+ "and cb_outage_request_denied_time is null\r\n"
			+ "and outage_code_cancellation_time is null\r\n"
			+ "and shutdown_request_id = :shutdownRequestId";


	
	// cancellation of revival code  			ss
	// /cancellationOfRevivalCode
	public static final String cancellationOfRevivalCodeQ = "update gridindia.approved_outage_requests \r\n"
			+ "set cb_request_status_id = 17,\r\n"
			+ "revival_code_cancellation_time = current_timestamp\r\n"
			+ "where cb_request_status_id in (16,22)\r\n"
			+ "and cb_revival_code_issue_time is not null\r\n"
			+ "and cb_revival_code_execution_time  is null\r\n"
			+ "and cb_revived_code is not null\r\n"
			+ "and cb_revival_request_denied_time is null\r\n"
			+ "and shutdown_request_id = :shutdownRequestId";*/


	
	
	// Statistics for Approved Outage Table
	// /statsForApprovedOutageTable
	public static final String statsForApprovedOutageTableRepoQ = "SELECT pending_values , consent_pending_values , charging_due FROM gridindia.calculate_pending_requests()";


	
	
	// Statistics for Approved Outage Table
	// /statsForApprovedOutageTable
	public static final String statsForApprovedRevivalTableRepoQ = "SELECT pending_revival_values, consent_pending_values, charging_due FROM gridindia.calculate_approved_revival_pending_requests()";


	
	
	// List of Requested for outage code cancellation
	// /listOfRequestedForOutageCodeCancellation
	public static final String listOfRequestedForOutageCodeCancellationRepoQ = "select shutdown_request_id,element_name, approved_start_date,approved_end_date,cb_outage_code from gridindia.approved_outage_requests\r\n"
			+ "where cb_request_status_id = 21\r\n"
			+ "and cb_outage_code_requested_time is not null\r\n"
			+ "and cb_outage_code_issue_time is not null\r\n"
			+ "and cb_outage_code_execution_time is null\r\n"
			+ "and outage_code_cancellation_time is null\r\n"
			+ "and cb_outage_request_denied_time is null\r\n"
			+ "and cb_outage_code is not null";


	
	
	// List of Requested for revival code cancellation
	// /listOfRequestedForRevivalCodeCancellation
	public static final String listOfRequestedForRevivalCodeCancellationRepoQ = "select shutdown_request_id,element_name, approved_start_date,approved_end_date,cb_revived_code,requester_name ,elementtype  from gridindia.approved_outage_requests\r\n"
			+ "where cb_request_status_id = 22\r\n"
			+ "and cb_revival_code_requested_time is not null\r\n"
			+ "and cb_revival_code_issue_time is not null\r\n"
			+ "and cb_revival_code_execution_time is null\r\n"
			+ "and revival_code_cancellation_time is null\r\n"
			+ "and cb_revival_request_denied_time is null\r\n"
			+ "and cb_revived_code is not null";


	
	// History of cancelled outage request
	// /historyOfCancelledOutageRequest
	public static final String historyOfCancelledOutageRequestRepoQ = "select shutdown_request_id,element_name, approved_start_date,approved_end_date, 'OUTAGE' as cancellation_category,\r\n"
			+ "			outage_code_cancellation_time as cancellation_time\r\n"
			+ "			from gridindia.approved_outage_requests \r\n"
			+ "			where cb_request_status_id = 7\r\n"
			+ "			union all\r\n"
			+ "			select shutdown_request_id,element_name, approved_start_date,approved_end_date, 'REVIVAL' as cancellation_category,\r\n"
			+ "			revival_code_cancellation_time as cancellation_time\r\n"
			+ "			from gridindia.approved_outage_requests \r\n"
			+ "			where cb_request_status_id = 17\r\n"
			+ "			order by cancellation_time desc";

	
	
	// History of cancelled Revival request
	// /historyOfCancelledRevivalRequest
	public static final String historyOfCancelledRevivalRequestRepoQ = "select shutdown_request_id,element_name, approved_start_date,approved_end_date,cb_revived_code from gridindia.approved_outage_requests aor \r\n"
			+ "where cb_request_status_id = 17\r\n"
			+ "and cb_revival_code_requested_time is not null\r\n"
			+ "and cb_revival_code_issue_time is not null\r\n"
			+ "and cb_revival_code_execution_time is null\r\n"
			+ "and cb_revival_request_denied_time is null\r\n"
			+ "and revival_code_cancellation_time is not null\r\n"
			+ "and cb_revived_code is not null\r\n"
			+ "order by revival_code_cancellation_time desc";
	
		// View received requests and all functionalities
		// /viewReceivedRequestsAndAllFunctionalities
		public static final String viewReceivedRequestsAndAllFunctionalitiesRepoQ = "SELECT id,\r\n"
				+ "       shutdown_request_id,\r\n"
				+ "       entity_id,\r\n"
				+ "       element_id,\r\n"
				+ "       element_name,\r\n"
				+ "       elementtype,\r\n"
				+ "       reason_id,\r\n"
				+ "       reason,\r\n"
				+ "       shutdowntype,\r\n"
				+ "       shut_down_type_id,\r\n"
				+ "       shutdown_tag,\r\n"
				+ "       shutdown_tag_id,\r\n"
				+ "       occ_name,\r\n"
				+ "       requester_name,\r\n"
				+ "       requester_id,\r\n"
				+ "       dailycont,\r\n"
				+ "       approved_start_date,\r\n"
				+ "       approved_end_date,\r\n"
				+ "       requester_remarks,\r\n"
				+ "       availingstatus,\r\n"
				+ "       status,\r\n"
				+ "       nldc_approval_status,\r\n"
				+ "       rldc_remarks,\r\n"
				+ "       rpc_remarks,\r\n"
				+ "       nldc_remarks,\r\n"
				+ "       cb_inserted_on,\r\n"
				+ "       cb_outage_code_requested_time,\r\n"
				+ "       cb_outage_code_execution_time,\r\n"
				+ "       cb_request_status_id,\r\n"
				+ "       cb_outage_code_issue_time,\r\n"
				+ "       cb_revival_code_requested_time,\r\n"
				+ "       cb_revival_code_issue_time,\r\n"
				+ "       cb_revival_code_execution_time,\r\n"
				+ "       cb_updated_requester_remarks,\r\n"
				+ "       cb_outage_code,\r\n"
				+ "       cb_revived_code,\r\n"
				+ "       cb_is_opportunity_revived,\r\n"
				+ "       cb_outage_request_denied_remarks,\r\n"
				+ "       cb_outage_request_denied_time,\r\n"
				+ "       cb_revival_request_denied_remarks,\r\n"
				+ "       cb_revival_request_denied_time,\r\n"
				+ "       cb_outage_updated_oracle_time,\r\n"
				+ "       cb_revival_updated_oracle_time,\r\n"
				+ "       cb_operator_last_outage_execution_updated_time,\r\n"
				+ "       cb_operator_last_outage_revival_updated_time,\r\n"
				+ "       outage_code_cancellation_time,\r\n"
				+ "       revival_code_cancellation_time,\r\n"
				+ "       rerequest_eligible,\r\n"
				+ "       oracle_record_id,\r\n"
				+ "       cb_outage_updated_oracle,\r\n"
				+ "       cb_revival_updated_oracle,\r\n"
				+ "       operator_outage_remarks,\r\n"
				+ "       operator_revival_remarks,\r\n"
				+ "       cb_other_ldc_codes,\r\n"
				+ "       cb_outage_tag\r\n"
				+ "from gridindia.approved_outage_requests aor\r\n"
				+ "where cb_request_status_id in (1, 3)\r\n"
				+ "and cb_outage_code_requested_time is not null\r\n"
				+ "and CURRENT_DATE between date(approved_start_date) and date(approved_end_date)\r\n"
				+ "order by cb_outage_code_requested_time DESC";
		//nulls last

		
		
		
		
		
		// View requested outage and revival consents
		// /viewRequestedOutageAndRevivalConsents
		public static final String viewRequestedOutageAndRevivalConsentsRepoQ = "SELECT\r\n"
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
				+ "from gridindia.approved_outage_requests \r\n"
				+ "where cb_request_status_id in (3,13)";


		
		
		// notification service repo
		// called by websocket
//		public static final String notificationServiceRepoQ = "select distinct(operator_message) as notification_message  \r\n"
//				+ "from gridindia.notification_details\r\n"
//				+ "where operator_notification_flag  = 0\r\n"
//				+ "and operator_message is not null";
		public static final String notificationServiceRepoQ = "select notification_id,(operator_message) as notification_message\r\n"
				+ "from gridindia.notification_details\r\n"
				+ "where operator_notification_flag  = 0\r\n"
				+ "and operator_seen_time is null\r\n"
				+ "and operator_message is not null";


		
		
		
		// extracting userId while login
		// part of jwt login
		public static final String fetchingUserIdQ = "select user_id  from gridindia.user_details ud\r\n"
				+ "where user_name =:username";


		
		// notification service repo
		// called by websocket
		// updation call
		// since we are updating multiple rows at a time so we are using jpql instead of native query
		public static final String notificationUpdateServiceRepoQ = "update gridindia.notification_details\r\n"
				+ "set operator_notification_flag = 1,\r\n"
				+ "operator_seen_time = current_timestamp\r\n"
				+ "where operator_message = :tempMsg\r\n"
				+ "and operator_notification_flag = 0";


		
		
		// Consolidated_revival_requests_view
		// /consolidatedRevivalRequestsView
		public static final String consolidatedRevivalRequestsViewRepoQ = "select request_id , entity_id , element_id , element_name , element_type , requester_name , start_date , end_date , outage_type \r\n"
				+ "from gridindia.consolidated_revival_requests_view;";

		
		
		
		
		// OPPORTUNITY OUTAGES QUERIES---------------------------------------------------
		//--------------------------------------------------------------------------start
		
		
		
		
		// 1.1 - show received requests
		// /showReceivedRequests  [Opportunity]
		public static final String showReceivedRequestsRepoQ = "select \r\n"
				+ "opportunity_request_id,\r\n"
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
				+ "opportunity_return_request_denied_time,\r\n"
				+ "opportunity_return_request_denied_remarks,\r\n"
				+ "operator_opp_execution_updated_time,\r\n"
				+ "operator_opp_return_execution_updated_time,\r\n"
				+ "opportunity_code_cancellation_time,\r\n"
				+ "opportunity_return_code_cancellation_time,\r\n"
				+ "opportunity_push_oracle_time,\r\n"
				+ "opportunity_return_push_oracle_time\r\n"
				+ "from gridindia.opportunity_outage_requests \r\n"
				+ "where cb_request_status_id in (1,2,3,4,5)\r\n"//AVK
				+ "order by opportunity_code_requested_time desc nulls last";//AVK
//where cb_request_status_id in (1,3,5,6,8,11,13,15,16,18,21,22)

		
		
		// 1.2 - Showing the consent requested requests
		// /showingTheConsentRequestedRequestsOpportunity
		public static final String showingTheConsentRequestedRequestsOpportunityRepoQ = "select \r\n"
				+ "opportunity_request_id,\r\n"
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
				+ "opportunity_return_request_denied_time,\r\n"
				+ "opportunity_return_request_denied_remarks,\r\n"
				+ "operator_opp_execution_updated_time,\r\n"
				+ "operator_opp_return_execution_updated_time,\r\n"
				+ "opportunity_code_cancellation_time,\r\n"
				+ "opportunity_return_code_cancellation_time,\r\n"
				+ "opportunity_push_oracle_time,\r\n"
				+ "opportunity_return_push_oracle_time\r\n"
				+ "from gridindia.opportunity_outage_requests \r\n"
				+ "where cb_request_status_id in (3,13)";

		//AVK
		//Cancel opportunity code
		public static final String sqlCancelOpportunityCode="update gridindia.opportunity_outage_requests\r\n"
				+ "set cb_request_status_id=7,\r\n"
				+ "opportunity_code_cancellation_time=CURRENT_TIMESTAMP\r\n"
				+ "where opportunity_request_id=:opportunity_request_id\r\n"
				+ "and cb_request_status_id in (6, 21)";
		
		//AVK
		//Cancel opportunity return code
		public static final String sqlCancelOpportunityReturnCode="update gridindia.opportunity_outage_requests\r\n"
				+ "set cb_request_status_id=17,\r\n"
				+ "opportunity_return_code_cancellation_time=CURRENT_TIMESTAMP\r\n"
				+ "where opportunity_request_id=:opportunity_request_id\r\n"
				+ "and cb_request_status_id in (16, 22)";
		
		//AVK
		//Fetch cancelled opportunity record
		public static final String sqlFetchCancelledRecord="select opportunity_request_id,\r\n"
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
				+ "cb_opportunity_code,\r\n"
				+ "availing_opportunity_request_id,\r\n"
				+ "opportunity_flag,\r\n"
				+ "operator_opp_execution_updated_time,\r\n"
				+ "opportunity_push_oracle_time,\r\n"
				+ "outage_code_issued_user,\r\n"
				+ "other_ldc_codes_outage,\r\n"
				+ "opportunity_code_issue_operator_remarks\r\n"
				+ "from gridindia.opportunity_outage_requests\r\n"
				+ "where opportunity_request_id=:opportunity_request_id";
		
		//AVK
		//Add new record for return code re-request
		public static final String sqlAddNewOpportunityRecordForRCReRequest="insert\r\n"
				+ "into gridindia.opportunity_outage_requests\r\n"
				+ "(\r\n"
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
				+ "cb_request_status_id,\r\n"
				+ "cb_opportunity_code,\r\n"
				+ "availing_opportunity_request_id,\r\n"
				+ "opportunity_flag,\r\n"
				+ "operator_opp_execution_updated_time,\r\n"
				+ "opportunity_push_oracle_time,\r\n"
				+ "outage_code_issued_user,\r\n"
				+ "other_ldc_codes_outage,\r\n"
				+ "opportunity_code_issue_operator_remarks\r\n"
				+ ")\r\n"
				+ "values\r\n"
				+ "(\r\n"
				+ ":element_id,\r\n"
				+ ":element_name,\r\n"
				+ ":element_type,\r\n"
				+ ":requester_id,\r\n"
				+ ":requester_name,\r\n"
				+ ":opportunity_start_time,\r\n"
				+ ":opportunity_end_time,\r\n"
				+ ":requester_remarks,\r\n"
				+ ":opportunity_code_requested_time,\r\n"
				+ ":opportunity_code_issue_time,\r\n"
				+ ":opportunity_code_execution_time,\r\n"
				+ ":cb_request_status_id,\r\n"
				+ ":cb_opportunity_code,\r\n"
				+ ":availing_opportunity_request_id,\r\n"
				+ ":opportunity_flag,\r\n"
				+ ":operator_opp_execution_updated_time,\r\n"
				+ ":opportunity_push_oracle_time,\r\n"
				+ ":outage_code_issued_user,\r\n"
				+ ":other_ldc_codes_outage,\r\n"
				+ ":opportunity_code_issue_operator_remarks\r\n"
				+ ")";
		
		// 1.3 - Showing the Cancelled/denied requests
		// /showingTheCancelledDeniedRequestsOpportunity
		public static final String showingTheCancelledDeniedRequestsOpportunityRepoQ = "select \r\n"
				+ "opportunity_request_id,\r\n"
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
				+ "opportunity_return_request_denied_time,\r\n"
				+ "opportunity_return_request_denied_remarks,\r\n"
				+ "operator_opp_execution_updated_time,\r\n"
				+ "operator_opp_return_execution_updated_time,\r\n"
				+ "opportunity_code_cancellation_time,\r\n"
				+ "opportunity_return_code_cancellation_time,\r\n"
				+ "opportunity_push_oracle_time,\r\n"
				+ "opportunity_return_push_oracle_time\r\n"
				+ "from gridindia.opportunity_outage_requests \r\n"
				+ "where cb_request_status_id in (7,10,17,20)";


		
		
		
		// 1.4 - Showing the Pushed data to oracle requests
		// /showingThePushedDataToOracleRequestsOpportunity
		public static final String showingThePushedDataToOracleRequestsOpportunityRepoQ = "select \r\n"
				+ "opportunity_request_id,\r\n"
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
				+ "opportunity_return_request_denied_time,\r\n"
				+ "opportunity_return_request_denied_remarks,\r\n"
				+ "operator_opp_execution_updated_time,\r\n"
				+ "operator_opp_return_execution_updated_time,\r\n"
				+ "opportunity_code_cancellation_time,\r\n"
				+ "opportunity_return_code_cancellation_time,\r\n"
				+ "opportunity_push_oracle_time,\r\n"
				+ "opportunity_return_push_oracle_time\r\n"
				+ "from gridindia.opportunity_outage_requests \r\n"
				+ "where cb_request_status_id in (19)";

		
		
		// 2.1 - Request outage consent from stakeholders   [ --Previosly consent requested stakeholder ]
		// /previouslyConsentRequestedStakeholderOpportunity
		public static final String previouslyConsentRequestedStakeholderOpportunityRepoQ = "select user_name from gridindia.user_details where user_id in (select requested_user_id \r\n"
				+ "from gridindia.consent_mapping where request_id = :requestId) order by user_name";



		// 2.2 - Request revival consent from stakeholders   [ --Previosly consent requested stakeholder ]
		// /previouslyConsentRequestedStakeholderOpportunityRevival
		public static final String previouslyConsentRequestedStakeholderOpportunityRevivalRepoQ = "select user_name from gridindia.user_details where user_id in (select requested_user_id \r\n"
				+ "from gridindia.consent_mapping where request_id = :requestId) order by user_name";
	
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		// 2.1 - Request outage consent from stakeholders   [ --Dropdown - To show the all users ]
		// /dropdownToShowAllTheUsersOpportunity
		public static final String dropdownToShowAllTheUsersOpportunityRepoQ = "select user_id,user_name from gridindia.user_details where user_id not in (select requested_user_id \r\n"
				+ "from gridindia.consent_mapping where request_id = :requestId) order by user_name";

		
		
		// 2.2 - Request revival consent from stakeholders   [ --Dropdown - To show the all users ]
		// /dropdownToShowAllTheUsersOpportunityRevival
//		public static final String dropdownToShowAllTheUsersOpportunityRevivalRepoQ = "select user_id,user_name from gridindia.user_details where user_id not in (select requested_user_id \r\n"
//				+ "from gridindia.consent_mapping where request_id = :requestId) order by user_name";
		public static final String dropdownToShowAllTheUsersOpportunityRevivalRepoQ = "select user_id,user_name from gridindia.user_details order by user_name";
		
		
		
		
		
		
		
		
		
		
		

		
		
		// 2.1 - Request outage consent from stakeholders   [ --insert new requesting stakeholder details ]
		//													[ --update request status in opportunity table ]
		//													[ --insert comment from operator side  ]
		// /insertNewRequestingStakeholderDetailsOpportunity
		//[ --insert new requesting stakeholder details ]
		public static final String insertionInConsentMappingRepoQ = "insert into gridindia.consent_mapping(request_id ,requested_by ,requested_user_id, request_type)\r\n"
				+ "values (:requestId ,:userId ,:requestedUserId,'o')";
		
		// 2.2 - Request revival consent from stakeholders   [ --insert new requesting stakeholder details ]
		//													[ --update request status in opportunity table ]
		//													[ --insert comment from operator side  ]
		// /insertNewRequestingStakeholderDetailsOpportunityRevival
		//	[ --insert new requesting stakeholder details ]
		public static final String insertionInConsentMappingRevivalRepoQ = "insert into gridindia.consent_mapping(request_id ,requested_by ,requested_user_id, request_type)\r\n"
				+ "values (:requestId ,:userId ,:requestedUserId,'r')\r\n"
				+ "";
		
		
		
		
		
		
		
		
		
		
		
		


		
		
		
		// 2.1 - Request outage consent from stakeholders   [ --insert new requesting stakeholder details ]
		//													[ --update request status in opportunity table ]
		//													[ --insert comment from operator side  ]
		// /insertNewRequestingStakeholderDetailsOpportunity
		//[ --update request status in opportunity table ]
		public static final String updationInOpportunityTableRepoQ = "update gridindia.opportunity_outage_requests \r\n"
				+ "set cb_request_status_id = 3\r\n"
				+ "where opportunity_code_requested_time is not null\r\n"
				+ "and opportunity_request_id = :requestId";
		
		
		// 2.2 - Request revival consent from stakeholders   [ --insert new requesting stakeholder details ]
		//													[ --update request status in opportunity table ]
		//													[ --insert comment from operator side  ]
		// /insertNewRequestingStakeholderDetailsOpportunityRevival
		// [ --update request status in opportunity table ]
		public static final String updationInOpportunityTableRevivalRepoQ = "update gridindia.opportunity_outage_requests \r\n"
				+ "set cb_request_status_id = 13\r\n"
				+ "where opportunity_return_code_requested_time is not null\r\n"
				+ "and opportunity_request_id = :requestId";
		
		
		
		
		
		
		
		
		
		
		
		
		


		
		
		
		
		// 2.1 - Request outage consent from stakeholders   [ --insert new requesting stakeholder details ]
		//													[ --update request status in opportunity table ]
		//													[ --insert comment from operator side  ]
		// /insertNewRequestingStakeholderDetailsOpportunity
		//[ --insert comment from operator side ]
		public static final String insertionInSubmittedConsentDetailsTableRepoQ = "insert into gridindia.submitted_consent_details (request_id,user_id,comment)\r\n"
				+ "values(:requestId,:userId,:comment)";

		
		// 2.2 - Request revival consent from stakeholders   [ --insert new requesting stakeholder details ]
		//													[ --update request status in opportunity table ]
		//													[ --insert comment from operator side  ]
		// /insertNewRequestingStakeholderDetailsOpportunityRevival
		// [ --insert comment from operator side ]
		public static final String insertionInSubmittedConsentDetailsTableRevivalRepoQ = "insert into gridindia.submitted_consent_details (request_id,user_id,comment)\r\n"
				+ "values(:requestId,:userId,:comment)";


		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		

		
		
		// 2.3 - Create opportunity outage code
		// /createOpportunityOutageCode
		public static final String createOpportunityOutageCodeRepoQ = "update gridindia.opportunity_outage_requests \r\n"
				+ "set opportunity_code_issue_time = current_timestamp, \r\n"
				+ "cb_request_status_id = 6,\r\n"
				+ "cb_opportunity_code = :cbOpportunityCode,\r\n"
				+ "outage_code_issued_user = :username,\r\n"
				+ "opportunity_code_issue_operator_remarks=:opportunity_code_issue_operator_remarks\r\n"//AVK
				+ "where cb_request_status_id in (1,3,5)\r\n"
				+ "and opportunity_code_issue_time IS NULL\r\n"
				+ "and cb_opportunity_code IS null\r\n"
				+ "and opportunity_code_execution_time is null\r\n"
				+ "and opportunity_request_denied_time is null\r\n"
				+ "and opportunity_code_cancellation_time is null\r\n"
				+ "and opportunity_request_id = :opportunityRequestId";


		
		
		// 2.4 - Create Opportunity return code
		// /createOpportunityReturnCode
		public static final String createOpportunityReturnCodeRepoQ = "update gridindia.opportunity_outage_requests \r\n"
				+ "set opportunity_return_code_issue_time = current_timestamp, \r\n"
				+ "cb_request_status_id = 16,\r\n"
				+ "cb_opportunity_return_code = :cbOpportunityReturnCode,\r\n"
				+ "revival_code_issued_user = :username\r\n"
				+ "where cb_request_status_id in (9,11,13,15,20)\r\n"//AVK
				+ "and opportunity_return_code_issue_time IS NULL\r\n"
				+ "and cb_opportunity_return_code IS null\r\n"
				+ "and opportunity_return_code_execution_time is null\r\n"
				+ "and opportunity_return_request_denied_time is null\r\n"
				+ "and opportunity_return_code_cancellation_time is null\r\n"
				+ "and opportunity_request_id = :opportunityRequestId";


		
		
		// 2.5 - Deny opportunity outage code request
		// /denyOpportunityOutageCodeRequest
		public static final String denyOpportunityOutageCodeRequestRepoQ = "update gridindia.opportunity_outage_requests\r\n"
				+ "set cb_request_status_id = 10,\r\n"
				+ "opportunity_request_denied_remarks = :opportunityRequestDeniedRemarks,\r\n"
				+ "opportunity_request_denied_time  = current_timestamp \r\n"
				+ "where cb_request_status_id in (1, 3, 5)\r\n"
				+ "and opportunity_code_requested_time IS NOT NULL \r\n"
				+ "and opportunity_code_issue_time  IS NULL\r\n"
				+ "and opportunity_code_execution_time IS NULL\r\n"
				+ "and cb_opportunity_code IS NULL\r\n"
				+ "and opportunity_request_denied_time IS null\r\n"
				+ "and opportunity_request_id = :opportunityRequestId";


		
		
		// 2.6 - Deny Opportunity return code request
		// /denyOpportunityReturnCodeRequest
		public static final String denyOpportunityReturnCodeRequestRepoQ = "update gridindia.opportunity_outage_requests\r\n"
				+ "set cb_request_status_id = 20,\r\n"
				+ "opportunity_return_request_denied_remarks = :opportunityReturnRequestDeniedRemarks,\r\n"
				+ "opportunity_return_request_denied_time = current_timestamp \r\n"
				+ "where cb_request_status_id in (11, 13, 15)\r\n"
				+ "and opportunity_return_code_requested_time IS NOT NULL \r\n"
				+ "and opportunity_return_code_issue_time IS NULL\r\n"
				+ "and opportunity_return_code_execution_time IS NULL\r\n"
				+ "and cb_opportunity_return_code IS NULL\r\n"
				+ "and opportunity_return_request_denied_time IS null\r\n"
				+ "and opportunity_request_id = :opportunityRequestId";


		
		
		
		// 2.7 - Update opportunity outage execution timing
		// /updateOpportunityOutageExecutionTiming
//		public static final String updateOpportunityOutageExecutionTimingRepoQ = "update gridindia.opportunity_outage_requests \r\n"
//				+ "set opportunity_code_execution_time = :opportunityCodeExecutionTimeSer, \r\n"
//				+ "operator_opp_execution_updated_time = current_timestamp\r\n"
//				+ "where opportunity_code_requested_time is not null\r\n"
//				+ "and opportunity_code_issue_time is not null\r\n"
//				+ "and opportunity_code_execution_time is not null\r\n"
//				+ "and cb_opportunity_code IS NOT null\r\n"
//				+ "and opportunity_request_denied_time is null\r\n"
//				+ "and opportunity_code_cancellation_time is null\r\n"
//				+ "and opportunity_request_id = :opportunityRequestIdSer";
		public static final String updateOpportunityOutageExecutionTimingRepoQ = "update gridindia.opportunity_outage_requests\r\n"
				+ "set opportunity_code_execution_time = :opportunityCodeExecutionTimeSer,\r\n"
				+ "operator_opp_execution_updated_time = current_timestamp,\r\n"
				+ "cb_request_status_id  = 9\r\n"
				+ "where opportunity_code_requested_time is not null\r\n"
				+ "and opportunity_code_issue_time is not null\r\n"
				+ "and cb_opportunity_code IS NOT null\r\n"
				+ "and opportunity_request_denied_time is null\r\n"
				+ "and opportunity_code_cancellation_time is null\r\n"
				+ "and cb_request_status_id in (6,8)\r\n"
				+ "and opportunity_request_id = :opportunityRequestIdSer";


		
		
		
		// 2.8 - Update opportunity return execution timing
		// /updateOpportunityReturnExecutionTiming
//		public static final String updateOpportunityReturnExecutionTimingRepoQ = "update gridindia.opportunity_outage_requests \r\n"
//				+ "set opportunity_return_code_execution_time  = :opportunityCodeExecutionTimeSer, \r\n"
//				+ "operator_opp_return_execution_updated_time  = current_timestamp\r\n"
//				+ "where opportunity_return_code_requested_time  is not null\r\n"
//				+ "and opportunity_return_code_issue_time  is not null\r\n"
//				+ "and opportunity_return_code_execution_time  is not null\r\n"
//				+ "and cb_opportunity_return_code  IS NOT null\r\n"
//				+ "and opportunity_return_request_denied_time  is null\r\n"
//				+ "and opportunity_return_code_cancellation_time is null\r\n"
//				+ "and opportunity_request_id = :opportunityRequestIdSer";
		public static final String updateOpportunityReturnExecutionTimingRepoQ = "update gridindia.opportunity_outage_requests \r\n"
				+ "set opportunity_return_code_execution_time  = :opportunityCodeExecutionTimeSer, \r\n"
				+ "operator_opp_return_execution_updated_time  = current_timestamp,\r\n"
				+ "cb_request_status_id  = 19\r\n"
				+ "where opportunity_return_code_issue_time  is not null\r\n"
				+ "and cb_opportunity_return_code  IS NOT null\r\n"
				+ "and opportunity_return_request_denied_time  is null\r\n"
				+ "and opportunity_return_code_cancellation_time is null\r\n"
				+ "and opportunity_request_id = :opportunityRequestIdSer\r\n"
				+ "and cb_request_status_id in (16,18)"
;


		
		
		
		
		// 2.9 - View all Grid Code execution time
		// /viewAllGridCodeExecutionTime
		public static final String viewAllGridCodeExecutionTimeRepoQ = "select\r\n"
				+ "opportunity_request_id,\r\n"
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
				+ "opportunity_return_request_denied_time,\r\n"
				+ "opportunity_return_request_denied_remarks,\r\n"
				+ "operator_opp_execution_updated_time,\r\n"
				+ "operator_opp_return_execution_updated_time,\r\n"
				+ "opportunity_code_cancellation_time,\r\n"
				+ "opportunity_return_code_cancellation_time,\r\n"
				+ "opportunity_push_oracle_time,\r\n"
				+ "opportunity_return_push_oracle_time\r\n"
				+ "from gridindia.opportunity_outage_requests  \r\n"
				+ "where opportunity_code_execution_time is not null\r\n"
				+ "or opportunity_return_code_execution_time is not null";


		
		
		// 12.1 - Check the opportunities taken on particular planned request
		// /checkTheOpportunitiesTakenOnParticularPlannedRequest
		public static final String checkTheOpportunitiesTakenOnParticularPlannedRequestRepoQ = "select \r\n"
				+ "opportunity_request_id,\r\n"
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
				+ "opportunity_return_request_denied_time,\r\n"
				+ "opportunity_return_request_denied_remarks,\r\n"
				+ "operator_opp_execution_updated_time,\r\n"
				+ "operator_opp_return_execution_updated_time,\r\n"
				+ "opportunity_code_cancellation_time,\r\n"
				+ "opportunity_return_code_cancellation_time,\r\n"
				+ "opportunity_push_oracle_time,\r\n"
				+ "opportunity_return_push_oracle_time\r\n"
				+ "from gridindia.opportunity_outage_requests\r\n"
				+ "where availing_opportunity_request_id = :availingOpportunityRequestId";


		
		
		
		// 3.1 - View all Requests   
		// /viewAllRequestsOpportunity
		public static final String viewAllRequestsOpportunityRepoQ = "select \r\n"
				+ "opportunity_request_id,\r\n"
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
				+ "opportunity_return_request_denied_time,\r\n"
				+ "opportunity_return_request_denied_remarks,\r\n"
				+ "operator_opp_execution_updated_time,\r\n"
				+ "operator_opp_return_execution_updated_time,\r\n"
				+ "opportunity_code_cancellation_time,\r\n"
				+ "opportunity_return_code_cancellation_time,\r\n"
				+ "opportunity_push_oracle_time,\r\n"
				+ "opportunity_return_push_oracle_time,\r\n"
				+ "other_ldc_codes_outage\r\n"
				+ "from gridindia.opportunity_outage_requests\r\n"
				+ "where cb_request_status_id not in (1,2,3,4,5)\r\n"
				+ "order by opportunity_code_requested_time desc nulls last";//AVK
		//where cb_request_status_id = 19
		
		
		
		


		
		
		





		
		

	
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		// OPPORTUNITY OUTAGES QUERIES---------------------------------------------------
		//----------------------------------------------------------------------------END
	
	
		
		
		
		
		
		
		
// ***************************************************************** START
		// oracle 
		// Push outage date & time to Reporting Software Database   
		// /pushOutageDateTimeToRealTimeOutageTable	
		
		
		// extracting userId from username
//		public static final String getUserIdRepoQ = "select user_id  from gridindia.user_details where user_name ilike :userName";
		public static final String getUserIdRepoQ = "select user_id  from gridindia.user_details ud\r\n"
				+ "where user_name =:userName";
	
		
		// extracting data from approvedOutageTable to feed  data in Oracle
		public static final String extractDataToBeFedInOracleRepoQ = "select \r\n"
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
				+ "cb_revival_updated_oracle,\r\n"
				+ "cb_outage_tag_id\r\n"//AVK
				+ "from gridindia.approved_outage_requests\r\n"
				+ "where shutdown_request_id = :shutdownRequestId";

		// updation in postgres - approvedOutage table after insertion in Oracle - REAL TIME OUTAGE table
		public static final String updatingPostgresAfterOracleInsertionRepoQ = "update gridindia.approved_outage_requests \r\n"
				+ "set cb_outage_updated_oracle_time = current_timestamp,\r\n"
				+ "cb_request_status_id = 9,\r\n"
				+ "oracle_record_id = :id\r\n"
				+ "where shutdown_request_id = :shutdownRequestId\r\n"
				+ "and cb_outage_updated_oracle_time is null";


		


		

// ***************************************************************** end
		
		
		
		
		
		// 4.5 - Push revival date & time to Reporting Software Database
		// /pushRevivalDateAndTimeToReportingSoftwareDatabase
		public static final String extractDataToBeUpdatedInOracleRepoQ = "select \r\n"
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
				+ "from gridindia.approved_outage_requests\r\n"
				+ "where shutdown_request_id = :shutdownRequestId";


		
		
		// 4.5 - Push revival date & time to Reporting Software Database
		// /pushRevivalDateAndTimeToReportingSoftwareDatabase
		// updating approvedOutage Table in postgres
		public static final String updatingPostgresAfterOracleUpdationRepoQ = "update gridindia.approved_outage_requests \r\n"
				+ "set cb_revival_updated_oracle_time = current_timestamp,\r\n"
				+ "cb_request_status_id = 19,\r\n"
				+ "oracle_record_id = :id\r\n"
				+ "where shutdown_request_id = :shutdownRequestId\r\n"
				+ "and cb_revival_updated_oracle_time is null";


		
		
		// Issued Outage Codes To Push Data to Oracle
		// /issuedOutageCodesForPushToOracle
		public static final String issuedOutageCodesForPushToOracleRepoQ = "select other_ldc_codes,request_id,code,issued_time,issued_to,execution_time,element_name,element_type,description,\r\n"
				+ "outage_type,code_type,outage_tag,tag,tags,issued_by,cb_request_status_id\r\n"
				+ "from gridindia.combined_issued_codes";


		
		
		// 4.1 - View button for more details about request  
		// /viewButtonForMoreDetailsAboutRequest
		public static final String viewButtonForMoreDetailsAboutRequestRepoOpportunityQ = "SELECT opportunity_request_id, element_id, element_name, element_type, \r\n"
				+ "requester_id, requester_name, opportunity_start_time, opportunity_end_time, \r\n"
				+ "requester_remarks, opportunity_code_requested_time, opportunity_code_issue_time, \r\n"
				+ "opportunity_code_execution_time, opportunity_return_code_requested_time, \r\n"
				+ "opportunity_return_code_issue_time, opportunity_return_code_execution_time, \r\n"
				+ "cb_request_status_id, cb_opportunity_code, cb_opportunity_return_code, \r\n"
				+ "availing_opportunity_request_id, opportunity_flag, opportunity_request_denied_time, \r\n"
				+ "opportunity_request_denied_remarks, opportunity_return_request_denied_time, \r\n"
				+ "opportunity_return_request_denied_remarks, operator_opp_execution_updated_time, \r\n"
				+ "operator_opp_return_execution_updated_time, opportunity_code_cancellation_time, \r\n"
				+ "opportunity_return_code_cancellation_time, return_code_requester_remarks\r\n"
				+ "from gridindia.opportunity_outage_requests \r\n"
				+ "where opportunity_request_id = :opportunityRequestId";


		
		
		
		
		
		
		
		
		
		// 15.1 - View Issued Codes
		// /viewIssuedCodes
		public static final String issuedOutageCodesRepoQ = "select outage_category ,other_ldc_codes,request_id,code,issued_time,issued_to,execution_time,element_name,element_type,description,\r\n"
				+ "outage_type,code_type,outage_tag,tag,tags,issued_by,cb_request_status_id\r\n"
				+ "from gridindia.combined_issued_codes\r\n"
				+ "where date(issued_time) = current_date";


		
		
		
		//		/viewIssuedViolationCode
		public static final String viewIssuedViolationCodeRepoQ = "select \r\n"
				+ "vm.violation_id,\r\n"
				+ "vm.element_id,\r\n"
				+ "vm.element_name,\r\n"
				+ "vm.element_type,\r\n"
				+ "vm.issuer_name,\r\n"
				+ "vm.issuer_id,\r\n"
				+ "vm.remarks,\r\n"
				+ "vm.cb_code_issue_time,\r\n"
				+ "vm.violation_reason,\r\n"
				+ "vm.violation_code,\r\n"
				+ "vm.owner_id,\r\n"
				+ "od.owner_name \r\n"
				+ "from gridindia.violation_message vm\r\n"
				+ "join gridindia.owner_details od on vm.owner_id = od.owner_id \r\n"
				+ "order by cb_code_issue_time desc ";

		
		
		//	/insertOutageRequestConsentEntities
		public static final String checkIfConsentMappingExistsRepoQ = "select id from gridindia.consent_mapping\r\n"
				+ "where request_type = 'o'\r\n"
				+ "and request_id = :requestId\r\n"
				+ "and requested_by = :requestedBy \r\n"
				+ "and requested_user_id = :requestedUserId";

		//	/revivalRequestConsentRemarksInsertDetails
		public static final String checkIfRevivalConsentMappingExistsRepoQ = "select id from gridindia.consent_mapping\r\n"
				+ "where request_type = 'r'\r\n"
				+ "and request_id = :requestId\r\n"
				+ "and requested_by = :requestedBy \r\n"
				+ "and requested_user_id = :requestedUserId";

		
		
		// /insertOutageRequestConsentEntities
		public static final String updateConsentFlagForAlreadyExistingRepoQ = "update gridindia.consent_mapping\r\n"
				+ "set consent_flag = 1\r\n"
				+ "where request_type = 'o'\r\n"
				+ "and request_id = :requestId\r\n"
				+ "and requested_by = :requestedBy\r\n"
				+ "and requested_user_id = :requestedUserId";

		
		
		
		// revivalRequestConsentRemarksInsertDetails
		public static final String updateRevivalConsentFlagForAlreadyExistingRepoQ = "update gridindia.consent_mapping\r\n"
				+ "set consent_flag = 1\r\n"
				+ "where request_type = 'r'\r\n"
				+ "and request_id = :requestId\r\n"
				+ "and requested_by = :requestedBy \r\n"
				+ "and requested_user_id = :requestedUserId";
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
	
	
	
	
	
}
