package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface GetAllRequestsToAskConentDTO
{
	public String getElementtype();
	public String getElement_name();
	public Integer getShutdown_request_id();
	public String getUser_name();
	public LocalDateTime getConsent_requested_time();
	public String getRequester_name();
	public String getOutage_type();
	public String getCode_type();
	public int getCb_request_status_id();
}
