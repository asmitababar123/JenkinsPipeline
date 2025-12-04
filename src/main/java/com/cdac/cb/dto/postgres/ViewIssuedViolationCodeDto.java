package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface ViewIssuedViolationCodeDto {
	
	Integer getViolation_id();
	Integer getElement_id();
	String getElement_name();
	String getElement_type();
	String getIssuer_name();
	Integer getIssuer_id();
	String getRemarks();
	LocalDateTime getCb_code_issue_time();
	String getViolation_reason();
	String getViolation_code();
	String getOwner_name();
	Integer getOwner_id();
	
}
