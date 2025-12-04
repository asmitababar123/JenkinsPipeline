package com.cdac.cb.dto.postgres;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MultipleEmergencyOutageExecutionDto
{
	public List<UpdateEmergencyOutageCodeExecutionTimeDto> listEmergencyOutageExeTime;
}
