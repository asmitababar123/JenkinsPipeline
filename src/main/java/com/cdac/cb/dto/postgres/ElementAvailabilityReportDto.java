package com.cdac.cb.dto.postgres;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ElementAvailabilityReportDto {
	private LocalDateTime startDate;
    private LocalDateTime endDate;
    private List<String> elementType;
    //private String elementId;
    private List<String> requesterIds;
	
}
