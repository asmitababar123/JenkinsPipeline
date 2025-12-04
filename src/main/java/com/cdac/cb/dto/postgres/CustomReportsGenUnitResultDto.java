package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//@Data
//@AllArgsConstructor
//@NoArgsConstructor


public interface CustomReportsGenUnitResultDto {
    String getElementname();
    String getUnit_number();
    Double getInstalled_capacity();
    String getType();
    String getOut_date_time();
    String getRevived_date_time();
    String getOwners();
    String getShut_down_type_name();
    String getShutdown_tag();
    String getReason();
}
