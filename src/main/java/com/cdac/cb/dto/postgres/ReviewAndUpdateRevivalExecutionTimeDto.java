package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewAndUpdateRevivalExecutionTimeDto {

	private int shutdownRequestId;
	private LocalDateTime cbRevivalCodeExecutionTime;
	
}
