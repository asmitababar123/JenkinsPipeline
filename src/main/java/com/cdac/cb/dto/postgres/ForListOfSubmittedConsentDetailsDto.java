package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface ForListOfSubmittedConsentDetailsDto {
	
	public Integer getShutdown_request_id();
	public String getElement_name();
	public String getElementtype();
	public String getRequester_name();
	public String getUser_name();
	public LocalDateTime getConsent_requested_time();
	
}
