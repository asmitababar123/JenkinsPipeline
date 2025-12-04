package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface ViewAllCancelledCodesDto {
	
	
	
	Integer getId();
    Integer getShutdown_request_id();
    Integer getEntity_id();
    Integer getElement_id();
    String getElement_name();
    String getElementtype();
    Integer getReason_id();
    String getReason();
    String getShutdowntype();
    Integer getShut_down_type_id();
    String getShutdown_tag();
    Integer getShutdown_tag_id();
    String getOcc_name();
    String getRequester_name();
    String getRequester_id();
    String getDailycont();
    LocalDateTime getApproved_start_date();
    LocalDateTime getApproved_end_date();
    String getRequester_remarks();
    String getAvailingstatus();
    String getStatus();
    String getNldc_approval_status();
    String getRldc_remarks();
    String getRpc_remarks();
    String getNldc_remarks();
    LocalDateTime getCb_inserted_on();
    LocalDateTime getCb_outage_code_requested_time();
    LocalDateTime getCb_outage_code_execution_time();
    Integer getCb_request_status_id();
    LocalDateTime getCb_outage_code_issue_time();
    LocalDateTime getCb_revival_code_requested_time();
    LocalDateTime getCb_revival_code_issue_time();
    LocalDateTime getCb_revival_code_execution_time();
    String getCb_updated_requester_remarks();
    String getCb_outage_code();
    String getCb_revived_code();
    String getCb_is_opportunity_revived();
    String getCb_outage_request_denied_remarks();
    LocalDateTime getCb_outage_request_denied_time();
    String getCb_revival_request_denied_remarks();
    LocalDateTime getCb_revival_request_denied_time();
    LocalDateTime getCb_outage_updated_oracle_time();
    LocalDateTime getCb_revival_updated_oracle_time();
    LocalDateTime getCb_operator_last_outage_execution_updated_time();
    LocalDateTime getCb_operator_last_outage_revival_updated_time();
    LocalDateTime getOutage_code_cancellation_time();
    LocalDateTime getRevival_code_cancellation_time();
    Integer getRerequest_eligible();
    Integer getOracle_record_id();
    String getCb_outage_updated_oracle();
    String getCb_revival_updated_oracle();
    
    
    
    
}
