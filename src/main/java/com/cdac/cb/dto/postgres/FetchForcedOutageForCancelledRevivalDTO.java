package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface FetchForcedOutageForCancelledRevivalDTO
{
	public int getEntity_id();
	public int getElement_id();
	public String getElement_name();
	public String getElement_type();
	public String getIssueby_name();
	public Integer getIssueby_id();
	public LocalDateTime getCb_outage_code_issue_time();
	public LocalDateTime getCb_outage_code_execution_time();
	public LocalDateTime getCb_outage_code_requested_time();
	public String getCb_outage_code();
	public Integer getFr_reason_id();
	public String getRequester_name();
	public Integer getRequester_id();
	public String getRequester_remarks();
	public LocalDateTime getCb_outage_updated_oracle_time();
	public Long getOracle_record_id();
	public String getStakeholder_vr_reason();
	public String getOther_ldc_codes_outage();
	public String getForced_reason_name();
}
