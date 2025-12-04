package com.cdac.cb.dto.postgres;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


public interface RegionalSummaryReportDto {
    Double getPlannedMw();
    Double getForcedMw();
    Double getRsdMw();
    Double getExpectedTodayMw();
}
