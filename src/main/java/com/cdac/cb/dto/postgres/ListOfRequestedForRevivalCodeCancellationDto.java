package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface ListOfRequestedForRevivalCodeCancellationDto {
	
	public Integer getShutdown_request_id();
	public String getElement_name();
	public LocalDateTime getApproved_start_date();
	public LocalDateTime getApproved_end_date();
	public String getCb_revived_code();
	public String getRequester_name();
	public String getElementtype();
	
}
