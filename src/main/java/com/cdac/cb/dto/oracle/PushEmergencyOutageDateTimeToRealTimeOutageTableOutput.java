package com.cdac.cb.dto.oracle;

import java.time.LocalDateTime;

public interface PushEmergencyOutageDateTimeToRealTimeOutageTableOutput
{
	public Integer getId();
	public Integer getEmergency_request_id();
	public Integer getEntity_id();
	public Integer getElement_id();
	public String getElement_name();
	public String getElement_type();
	public String getRequester_name();
	public LocalDateTime getStart_date();
	public LocalDateTime getEnd_date();
	public String getRequester_remarks();
	public LocalDateTime getCb_outage_code_requested_time();
	public LocalDateTime getCb_outage_code_issue_time();
	public LocalDateTime getCb_outage_code_execution_time();
	public Integer getCb_request_status_id();
	public LocalDateTime getCb_revival_code_requested_time();
	public LocalDateTime getCb_revival_code_issue_time();
	public LocalDateTime getCb_revival_code_execution_time();
	public String getCb_outage_code();
	public String getCb_revived_code();
	public String getUtility_remarks();
	public String getSldc_remarks();
	public String getEmergency_request_denied_remarks();
	public LocalDateTime getEmergency_request_denied_time();
	public LocalDateTime getCb_outage_updated_oracle_time();
	public Integer getOracle_record_id();
	public LocalDateTime getCb_revival_updated_oracle_time();
	public Integer getOutage_tag_id();
}
