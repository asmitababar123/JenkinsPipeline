package com.cdac.cb.dto.postgres;

public interface GetAllRemarksEmergencyDTO
{
	public String getRequester_remarks();
	public String getEmergency_outage_reason();
	public String getUtility_remarks();
	public String getSldc_remarks();
	public String getOutage_impact_area();
	public String getOutage_code_issue_remarks();
	public Long getOracle_record_id();
}
