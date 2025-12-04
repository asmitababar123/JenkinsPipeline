package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//@Data
//@AllArgsConstructor
//@NoArgsConstructor
public interface RegionalSummaryReportDetailsDto {
    String getStation_name();
    String getState_name();
    String getOwners();
    String getStation_type();
    Integer getUnit_number();
    Double getInstalled_capacity();
    String getOut_date_time();
    String getRevived_date_time();
    String getExpected_date();
    String getExpected_time();
    String getShut_down_type_name();
    String getShutdown_tag();
    String getReason();
    String getElementName();
    String getClassification();
    
    
}
