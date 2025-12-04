package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface ConsolidatedRevivalRequestsViewDto {
	
	public Integer getRequest_id();
	public Integer getEntity_id();
	public Integer getElement_id();
	public String getElement_name();
	public String getElement_type();
	public String getRequester_name();
	public LocalDateTime getStart_date();
	public LocalDateTime getEnd_date();
	public String getOutage_type();
	
	
	
}
