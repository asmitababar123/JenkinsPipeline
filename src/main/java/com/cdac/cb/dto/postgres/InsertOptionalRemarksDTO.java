package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InsertOptionalRemarksDTO
{
	private Integer request_id;
	private String remarks;
	private String outageType;
}
