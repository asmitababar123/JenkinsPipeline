package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


public interface DashTransEleOutResultDto {

    String getOutage_type();                      // outage_type
    String getElementType();                     // elementtype
    LocalDateTime getCb_outage_code_execution_time(); // cb_outage_code_execution_time
    Long getRequest_id();                         // request_id
    String getElement_name();                     // element_name
    String getCb_outage_code();                    // cb_outage_code
    String getCb_revived_code();                   // cb_revived_code
    String getOutage_reason();                    // outage_reason
    String getRequester_name();                   // requester_name
}
