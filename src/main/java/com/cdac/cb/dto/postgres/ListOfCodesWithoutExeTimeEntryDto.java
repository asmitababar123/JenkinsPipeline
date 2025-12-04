package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface ListOfCodesWithoutExeTimeEntryDto {
	
	 String getOutage_type();                        // e.g., 'PLANNED', 'EMERGENCY', etc.
	    String getElementType();                        // alias for elementtype / element_type
	    String getElement_name();                       // name of the element
	    String getReason();                      // reason / emergency_outage_reason / forced_reason_name / requester_remarks
	    String getRequester_name();                     // requester name or user name
	    String getRequester_remarks();                  // requester remarks
	    LocalDateTime getCb_outage_code_issue_time();   // issue time for outage or revival
	    String getCb_outage_code();                     // outage code (nullable)
	    String getCb_revived_code();
	    String getcode_type();

}
