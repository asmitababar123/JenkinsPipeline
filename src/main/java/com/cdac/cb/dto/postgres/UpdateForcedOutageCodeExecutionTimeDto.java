package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateForcedOutageCodeExecutionTimeDto
{
	private Integer forcedRequestId;
	private String cbOutageCodeExecutionTime;
}
