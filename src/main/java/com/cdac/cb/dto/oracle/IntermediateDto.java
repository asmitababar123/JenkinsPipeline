package com.cdac.cb.dto.oracle;

import java.time.LocalDateTime;

public interface IntermediateDto {
	
	
	public Integer getEntity_id();
	public Integer getElement_id();
	public LocalDateTime getCb_outage_code_execution_time();
	public String getElement_name();
	public Integer getShutdown_request_id();
	
}
