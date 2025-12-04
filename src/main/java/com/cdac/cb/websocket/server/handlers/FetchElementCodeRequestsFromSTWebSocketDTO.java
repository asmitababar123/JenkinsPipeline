package com.cdac.cb.websocket.server.handlers;

public interface FetchElementCodeRequestsFromSTWebSocketDTO
{
	public Integer getElement_code_request_id();
	public int getEntity_id();
	public int getElement_id();
	public String getElement_name();
	public String getElement_type();
	public String getRequester_name();
	public int getRequester_id();
	public String getCb_inserted_on();
	public String getCb_element_code_requested_time();
	public String getCb_element_code_issue_time();
	public String getCb_element_code_execution_time();
	public Integer getCb_request_status_id();
	public String getCb_updated_oracle();
	public String getCb_element_code();
	public String getRequester_remarks();
	public String getOther_ldc_codes();
	public String getCb_start_date();
	public String getCb_end_date();
	public String getOperator_remarks();
}
