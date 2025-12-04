package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEmergencyRemarksDTO
{
	private String requester_remarks;
	private String emergency_outage_reason;
	private String utility_remarks;
	private String sldc_remarks;
	private String outage_impact_area;
	private String outage_code_issue_remarks;
	private Integer emergency_request_id;
	private Long oracle_record_id;
}
