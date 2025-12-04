package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateForcedOutageRemarksDTO
{
	private String requester_remarks;
	private String stakeholder_vr_reason;
	private Integer forced_request_id;
	private Long oracle_record_id;
}
