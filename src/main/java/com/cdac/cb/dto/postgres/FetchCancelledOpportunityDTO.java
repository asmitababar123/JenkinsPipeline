package com.cdac.cb.dto.postgres;

public interface FetchCancelledOpportunityDTO
{
	public Integer getOpportunity_request_id();
	public int getElement_id();
	public String getElement_name();
	public String getElement_type();
	public int getRequester_id();
	public String getRequester_name();
	public java.time.LocalDateTime getOpportunity_start_time();
	public java.time.LocalDateTime getOpportunity_end_time();
	public String getRequester_remarks();
	public java.time.LocalDateTime getOpportunity_code_requested_time();
	public java.time.LocalDateTime getOpportunity_code_issue_time();
	public java.time.LocalDateTime getOpportunity_code_execution_time();
	public String getCb_opportunity_code();
	public int getAvailing_opportunity_request_id();
	public int getOpportunity_flag();
	public java.time.LocalDateTime getOperator_opp_execution_updated_time();
	public java.time.LocalDateTime getOpportunity_push_oracle_time();
	public String getOutage_code_issued_user();
	public String getOther_ldc_codes_outage();
	public String getOpportunity_code_issue_operator_remarks();
}
