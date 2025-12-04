package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IssueElementCodeDTO
{
	private Integer elementCodeRequestId;
	private String otherLDCCodes;
	private String remarks;
}
