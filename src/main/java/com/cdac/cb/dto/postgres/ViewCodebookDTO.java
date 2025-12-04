package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface ViewCodebookDTO
{
	public LocalDateTime getCb_outage_code_issue_time();
	public String getCb_outage_code();
	public String getSldc_remarks();
	public Integer getEmergency_request_id();
	public String getRequester_name();
	public String getRequester_remarks();
	public LocalDateTime getCb_outage_code_execution_time();
	public String getElement_type();
	public String getUtility_remarks();
}
