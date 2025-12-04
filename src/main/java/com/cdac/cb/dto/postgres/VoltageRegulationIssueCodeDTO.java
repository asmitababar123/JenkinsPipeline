package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VoltageRegulationIssueCodeDTO
{
	private Integer requestId;
	private String otherLDCCodes;
	private String reason;
	private int reasonId;
}
