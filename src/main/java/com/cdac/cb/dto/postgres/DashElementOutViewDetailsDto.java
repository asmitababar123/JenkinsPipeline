package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface DashElementOutViewDetailsDto {

	
String getShutdowntype();
	    String getElement_name();        // element_name
	    String getReason_or_tag();       // shutdown_tag / outage_tag / forced_reason_name / null
	    String getRequester_name();      // requester_name / user_name
	    String getRequester_remarks();   // requester_remarks
	}
