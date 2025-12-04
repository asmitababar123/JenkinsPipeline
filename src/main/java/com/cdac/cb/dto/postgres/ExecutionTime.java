package com.cdac.cb.dto.postgres;
// Operator

import java.time.LocalDateTime;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExecutionTime {
	
	public Integer requestId;
	public LocalDateTime inputExecutionTime;
	
}
