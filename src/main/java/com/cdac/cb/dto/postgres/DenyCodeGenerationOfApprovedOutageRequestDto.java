package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DenyCodeGenerationOfApprovedOutageRequestDto {

	private int shutdownRequestId;
	private String cbOutageRequestDeniedRemarks;
	private int reRequestEligible;
	
}
