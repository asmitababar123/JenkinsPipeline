package com.cdac.cb.dto.oracle;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateOutageReasonDTO
{
	private Long oracle_record_id;
	private String operator_remarks;
	private String requester_remarks;
	private Integer pg_record_id;
}
