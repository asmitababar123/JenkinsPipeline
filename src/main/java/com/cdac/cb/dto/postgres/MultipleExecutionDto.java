package com.cdac.cb.dto.postgres;
// Operator

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MultipleExecutionDto {

	public List<ExecutionTime> lr;
	
}
