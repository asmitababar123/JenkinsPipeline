package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetCountPendingTotalRevivalDTO
{
	private int pending_revival_values;
	private int consent_pending_values;
	private int charging_due;
}
