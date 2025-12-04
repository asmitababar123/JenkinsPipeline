package com.cdac.cb.dto.oracle;

import java.time.LocalDateTime;

public interface PushForcedOutageDateTimeToRealTimeOutageTableOutput
{
	public Integer getId();
	public Integer getForced_request_id();
	public Integer getEntity_id();
	public Integer getElement_id();
	public String getElement_name();
	public String getElement_type();
	public String getIssueby_name();
	public Integer getIssueby_id();
	public LocalDateTime getOutage_start_date();
	public LocalDateTime getOutage_end_date();
	public LocalDateTime getCb_inserted_on();
	public LocalDateTime getCb_outage_code_issue_time();
	public LocalDateTime getCb_outage_code_execution_time();
	public Integer cb_request_status_id();
	public LocalDateTime getCb_outage_code_requested_time();
	public LocalDateTime getCb_revival_code_requested_time();
	public LocalDateTime getCb_revival_code_issue_time();
	public LocalDateTime getCb_revival_code_execution_time();
	public String getCb_updated_oracle();
	public String getCb_outage_code();
	public String cb_revived_code();
	public Integer getFr_reason_id();
	public String requester_name();
	public Integer getRequester_id();
	public String getRequester_remarks();
	public String getRequester_revival_remarks();

}
