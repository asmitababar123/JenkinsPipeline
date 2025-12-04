package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class DenyEmergencyOutageCodeRequestDto
{
	private Integer emergency_request_id;
	private String emergency_request_denied_remarks;
}
