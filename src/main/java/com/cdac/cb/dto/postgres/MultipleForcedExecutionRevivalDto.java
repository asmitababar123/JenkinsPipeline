package com.cdac.cb.dto.postgres;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MultipleForcedExecutionRevivalDto
{
	public List<UpdateForcedRevivalExecutionTimeDTO> lr;
}
