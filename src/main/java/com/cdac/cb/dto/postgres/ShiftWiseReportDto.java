package com.cdac.cb.dto.postgres;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShiftWiseReportDto {

	 private LocalDate startDate;
	    private LocalDate endDate;
	    private String shift;
}
