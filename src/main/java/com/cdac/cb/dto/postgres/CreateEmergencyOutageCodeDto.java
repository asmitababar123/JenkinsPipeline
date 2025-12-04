package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateEmergencyOutageCodeDto
{
	private Integer emergency_request_id;
	private String utility_remarks;
	private String otherLDCCodes;
	private String outageTag;
	private int outageTagId;
}
