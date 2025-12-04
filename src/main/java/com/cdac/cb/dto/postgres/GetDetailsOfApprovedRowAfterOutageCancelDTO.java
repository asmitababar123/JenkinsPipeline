package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface GetDetailsOfApprovedRowAfterOutageCancelDTO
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
}
