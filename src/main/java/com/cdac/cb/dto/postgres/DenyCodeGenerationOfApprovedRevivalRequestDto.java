package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class DenyCodeGenerationOfApprovedRevivalRequestDto {

	
	private String cbRevivalRequestDeniedRemarks;
	private int shutdownRequestId;
	
}
