package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOtherLDCCodesDTO
{
	private Integer request_id;
	private String other_ldc_codes;
	private String outage_type;
}
