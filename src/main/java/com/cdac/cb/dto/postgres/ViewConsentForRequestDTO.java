package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface ViewConsentForRequestDTO {
	
	public Integer getId();
	public String getComment();
	public int getRequest_id();
	public String getUser_name();
	public LocalDateTime getConsent_submit_time();
	public Integer getFlag();
//	public String getOwner_name();
	
}
