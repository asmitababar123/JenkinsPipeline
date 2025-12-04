package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface GetDetailsOfApprovedRowAfterRevivalCancelDTO
{
	//public Integer getShutdown_request_id();
	public Integer getId();
	public int getEntity_id();
	public int getElement_id();
	public String getElement_name();
	public String getElementtype();
	public Integer getReason_id();
	public String getReason();
	public String getShutdowntype();
	public Integer getShut_down_type_id();
	public String getShutdown_tag();
	public Integer getShutdown_tag_id();
	public String getOcc_name();
	public String getRequester_name();
	public String getRequester_id();
	public String getDailycont();
	public LocalDateTime getApproved_start_date();
	public LocalDateTime getApproved_end_date();
	public String getRequester_remarks();
	public String getAvailingstatus();
	public String getStatus();
	public String getNldc_approval_status();
	public String getRldc_remarks();
	public String getRpc_remarks();
	public String getNldc_remarks();
	public LocalDateTime getCb_outage_code_requested_time();
	public LocalDateTime getCb_outage_code_execution_time();
	public LocalDateTime getCb_outage_code_issue_time();
	public String getCb_updated_requester_remarks();
	public String getCb_outage_code();
	public Integer getCb_is_opportunity_revived();
	public LocalDateTime getCb_outage_updated_oracle_time();
	public LocalDateTime getCb_operator_last_outage_execution_updated_time();
	public Integer getRerequest_eligible();
	public Integer getOracle_record_id();
	public String getCb_outage_updated_oracle();
	public String getOperator_outage_remarks();
	public String getCb_other_ldc_codes();
	public String getCb_outage_tag();
	public Integer getPreviously_out();
	public String getOutage_code_issued_user();
	public Integer getCb_outage_tag_id();
}
