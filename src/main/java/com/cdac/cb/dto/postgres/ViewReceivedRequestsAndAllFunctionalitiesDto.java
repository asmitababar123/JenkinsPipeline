package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;


public interface ViewReceivedRequestsAndAllFunctionalitiesDto {
	
	// approved_outage_requests
//		public Integer getId();
//	    public Integer getShutdown_request_id();
//	    public Integer getEntity_id();
//	    public Integer getElement_id();
//	    public String getElement_name();
//	    public String getElementtype();
//	    public Integer getReason_id();
//	    public String getReason();
//	    public String getShutdowntype();
//	    public Integer getShut_down_type_id();
//	    public String getShutdown_tag();
//	    public Integer getShutdown_tag_id();
//	    public String getOcc_name();
//	    public String getRequester_name();
//	    public String getRequester_id();
//	    public String getDailycont();
//	    public String getApproved_start_date();
//	    public String getApproved_end_date();
//	    public String getRequester_remarks();
//	    public String getAvailingstatus();
//	    public String getStatus();
//	    public String getNldc_approval_status();
//	    public String getRldc_remarks();
//	    public String getRpc_remarks();
//	    public String getNldc_remarks();
//	    public String getCb_inserted_on();
//	    public String getCb_outage_code_requested_time();
//	    public String getCb_outage_code_execution_time();
//	    public Integer getCb_request_status_id();
//
//	    public String getCb_outage_code_issue_time();
//	    public String getCb_revival_code_requested_time();
//	    public String getCb_revival_code_issue_time();
//	    public String getCb_revival_code_execution_time();
//
//	    public String getCb_updated_requester_remarks();
//	    public String getCb_outage_code();
//	    public String getCb_revived_code();
//
//	    //  Db2 changes
//	    public Integer getCb_is_opportunity_revived();
//	    public String getCb_outage_request_denied_remarks();
//	    public String getCb_outage_request_denied_time();
//	    
//	    // new added column
//	    public String getCb_revival_request_denied_remarks();
//	    // new added columns
//	    public String getCb_revival_request_denied_time(); 
//	    
//	    
//	    // new added columns
//	    public String getCb_outage_updated_oracle();
//	    public String getCb_revival_updated_oracle();
//	    
//	    // new added columns
//	    public String getCb_outage_updated_oracle_time();
//	    public String getCb_revival_updated_oracle_time();
//	    public String getCb_operator_last_outage_execution_updated_time();
//	    public String getCb_operator_last_outage_revival_updated_time();
//
//	    
//	 // new added columns
//	    public String getOutage_code_cancellation_time();
//	    public String getRevival_code_cancellation_time();
//	    
//	    public Integer getRerequest_eligible();
//	    
//	    public Integer getOracle_record_id();
//	    public String getOperator_outage_remarks();
//	    public String getOperator_revival_remarks();
//	    public String getCb_other_ldc_codes();
//	    public String getCb_outage_tag();
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    //===========================================================
	    
		// approved_outage_requests
		public Integer getId();
	    public Integer getShutdown_request_id();
	    public Integer getEntity_id();
	    public Integer getElement_id();
	    public String getElement_name();
	    public String getElementtype();
	    public Integer getReason_id();
	    public String getReason();
	    public String getShutdowntype();
	    public Integer getShut_down_type_id();
	    public String getShutdown_tag();
	    public Integer getShutdown_tag_id();
	    public String getOcc_name();
	    public String getRequester_name();
	    public String getRequester_id();
	    public String getDailycont();
	    public String getApproved_start_date();
	    public String getApproved_end_date();
	    public String getRequester_remarks();
	    public String getAvailingstatus();
	    public String getStatus();
	    public String getNldc_approval_status();
	    public String getRldc_remarks();
	    public String getRpc_remarks();
	    public String getNldc_remarks();
	    public String getCb_inserted_on();
	    public String getCb_outage_code_requested_time();
	    public String getCb_outage_code_execution_time();
	    public Integer getCb_request_status_id();

	    public String getCb_outage_code_issue_time();
	    public String getCb_revival_code_requested_time();
	    public String getCb_revival_code_issue_time();
	    public String getCb_revival_code_execution_time();

	    public String getCb_updated_requester_remarks();
	    public String getCb_outage_code();
	    public String getCb_revived_code();

	    //  Db2 changes
	    public Integer getCb_is_opportunity_revived();
	    public String getCb_outage_request_denied_remarks();
	    public String getCb_outage_request_denied_time();
	    
	    // new added column
	    public String getCb_revival_request_denied_remarks();
	    // new added columns
	    public String getCb_revival_request_denied_time(); 
	    
	    
	    // new added columns
	    public String getCb_outage_updated_oracle();
	    public String getCb_revival_updated_oracle();
	    
	    // new added columns
	    public String getCb_outage_updated_oracle_time();
	    public String getCb_revival_updated_oracle_time();
	    public String getCb_operator_last_outage_execution_updated_time();
	    public String getCb_operator_last_outage_revival_updated_time();

	    
	 // new added columns
	    public String getOutage_code_cancellation_time();
	    public String getRevival_code_cancellation_time();
	    
	    public Integer getRerequest_eligible();
	    
	    public Integer getOracle_record_id();
	    public String getOperator_outage_remarks();
	    public String getOperator_revival_remarks();
	    public String getCb_other_ldc_codes();
	    public String getCb_outage_tag();

	
	
}
