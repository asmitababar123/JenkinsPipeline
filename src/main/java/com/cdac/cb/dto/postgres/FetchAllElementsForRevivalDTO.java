package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface FetchAllElementsForRevivalDTO
{
	public Integer getRequest_id();
	public LocalDateTime getCb_revival_code_requested_time();
	public String getElement_name();
	public String getCb_outage_code();
	public LocalDateTime getCb_outage_code_execution_time();
	public String getReason();
	public String getRequester_name();
	public String getShutdowntype();
	public String getShutdown_tag();
	public String getData_source_table();
	public int getCb_request_status_id();
	public String getElement_type();
}
