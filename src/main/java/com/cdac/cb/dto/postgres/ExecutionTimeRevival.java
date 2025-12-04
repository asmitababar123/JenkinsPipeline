package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExecutionTimeRevival {

	public Integer requestId;
	public LocalDateTime inputRevivalExecutionTime;
	
}
