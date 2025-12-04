package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface IssuedOutageCodesResponseDto {

	
	// new approach
	public String getOutage_category();
	public String getOther_ldc_codes();
	public Integer getRequest_id();
	public String getCode();
	public LocalDateTime getIssued_time();
	public String getIssued_to();
	public LocalDateTime getExecution_time();
	public String getElement_name();
	public String getElement_type();
	public String getDescription();
	public String getOutage_type();
	public String getCode_type();
	public String getOutage_tag();
	public String getTag();
	public String getTags();
	public String getIssued_by();
	public String getCb_request_status_id();
	
	
}
