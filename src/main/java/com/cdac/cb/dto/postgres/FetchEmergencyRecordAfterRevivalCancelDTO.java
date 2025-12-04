package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface FetchEmergencyRecordAfterRevivalCancelDTO
{
	public int getEntity_id();
	public int getElement_id();
	public String getElement_name();
	public String getElement_type();
	public String getRequester_name();
	public Integer getRequester_id();
	public LocalDateTime getStart_date();
	public LocalDateTime getEnd_date();
	public String getRequester_remarks();
	public LocalDateTime getCb_outage_code_requested_time();
	public LocalDateTime getCb_outage_code_issue_time();
	public LocalDateTime getCb_outage_code_execution_time();
	public String getOutage_tag();
	public String getCb_outage_code();
	public String getEmergency_outage_reason();
	public String getOutage_frequency();
	public LocalDateTime getPrevious_maintenance_date();
	public String getSite_officer_name();
	public String getSite_officer_phoneno();
	public String getUtility_remarks();
	public String getOutage_impact_area();
	public LocalDateTime getCb_outage_updated_oracle_time();
	public Long getOracle_record_id();
	public String getOther_ldc_codes();
	public String getOutage_code_issue_remarks();
	public Integer getOutage_tag_id();
}
