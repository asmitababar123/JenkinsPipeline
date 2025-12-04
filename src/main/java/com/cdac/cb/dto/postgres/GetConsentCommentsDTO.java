package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface GetConsentCommentsDTO
{
	public Integer getId();
	public String getComment();
	public Integer getRequest_id();
	public String getUser_name();
	public LocalDateTime getConsent_submit_time();
}
