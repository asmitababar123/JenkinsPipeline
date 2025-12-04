package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface EyeButtonForDetailsForOpportunityRequestIdOppDto {
	
    public Integer getOpportunity_request_id();
    public Integer getElement_id();
    public String getElement_name();
    public String getElement_type();
    public Integer getRequester_id();
    public String getRequester_name();
    public LocalDateTime getOpportunity_start_time();
    public LocalDateTime getOpportunity_end_time();
    public String getRequester_remarks();
    public LocalDateTime getOpportunity_code_requested_time();
    public LocalDateTime getOpportunity_code_issue_time();
    public LocalDateTime getOpportunity_code_execution_time();
    public LocalDateTime getOpportunity_return_code_requested_time();
    public LocalDateTime getOpportunity_return_code_issue_time();
    public LocalDateTime getOpportunity_return_code_execution_time();
    public Integer getCb_request_status_id();
    public String getCb_opportunity_code();
    public String getCb_opportunity_return_code();
    public Integer getAvailing_opportunity_request_id();
    public Integer getOpportunity_flag();
    public LocalDateTime getOpportunity_request_denied_time();
    public String getOpportunity_request_denied_remarks();
    public LocalDateTime getOpportunity_return_request_denied_time();
    public String getOpportunity_return_request_denied_remarks();
    public LocalDateTime getOperator_opp_execution_updated_time();
    public LocalDateTime getOperator_opp_return_execution_updated_time();
    public LocalDateTime getOpportunity_code_cancellation_time();
    public LocalDateTime getOpportunity_return_code_cancellation_time();
    public LocalDateTime getOpportunity_push_oracle_time();
    public LocalDateTime getOpportunity_return_push_oracle_time();
    public String getOutage_code_issued_user();
    public String getRevival_code_issued_user();
    public String getReturn_code_requester_remarks();
	
}
