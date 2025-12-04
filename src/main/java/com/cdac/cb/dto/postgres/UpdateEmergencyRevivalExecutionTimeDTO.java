package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEmergencyRevivalExecutionTimeDTO
{
	private Integer emergencyReqId;
	private String cbRevivalCodeExecutionTime;
}
