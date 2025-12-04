package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface HistoryOfCancelledOutageRequestDto {

	public Integer getShutdown_request_id();
	public String getElement_name();
	public LocalDateTime getApproved_start_date();
	public LocalDateTime getApproved_end_date();
//	public String getCb_outage_code();
	public String getCancellation_category();
	public LocalDateTime getCancellation_time();
	
}
