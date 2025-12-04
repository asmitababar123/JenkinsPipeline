package com.cdac.cb.dto.postgres;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomReportRequest {

	private String startTime;
	private String endTime;
	private List<String> typeOfElements; // optional
	    private List<String>  owner;            // optional
	    private List<String> shutDownType;     // optional
	    private List<String> shutdownTag; 
}
