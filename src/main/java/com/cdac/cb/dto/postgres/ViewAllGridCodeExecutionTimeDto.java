package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface ViewAllGridCodeExecutionTimeDto {
	
	Integer getOpportunity_request_id();
	Integer getElement_id();
	String getElement_name();
	String getElement_type();
	Integer getRequester_id();
	String getRequester_name();
	LocalDateTime getOpportunity_start_time();
	LocalDateTime getOpportunity_end_time();
	String getRequester_remarks();
	LocalDateTime getOpportunity_code_requested_time();
	LocalDateTime getOpportunity_code_issue_time();
	LocalDateTime getOpportunity_code_execution_time();
	LocalDateTime getOpportunity_return_code_requested_time();
	LocalDateTime getOpportunity_return_code_issue_time();
	LocalDateTime getOpportunity_return_code_execution_time();
	Integer getCb_request_status_id();
	String getCb_opportunity_code();
	String getCb_opportunity_return_code();
	Integer getAvailing_opportunity_request_id();
	Integer getOpportunity_flag();
	LocalDateTime getOpportunity_request_denied_time();
	String getOpportunity_request_denied_remarks();
	LocalDateTime getOpportunity_return_request_denied_time();
	String getOpportunity_return_request_denied_remarks();
	LocalDateTime getOperator_opp_execution_updated_time();
	LocalDateTime getOperator_opp_return_execution_updated_time();
	LocalDateTime getOpportunity_code_cancellation_time();
	LocalDateTime getOpportunity_return_code_cancellation_time();
	LocalDateTime getOpportunity_push_oracle_time();
	LocalDateTime getOpportunity_return_push_oracle_time();

}
