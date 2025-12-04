package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface InsertApprovedOutageCopyBeforeEndDateDTO
{
	public Integer getId();
    public Integer getEntity_id();
    public Integer getElement_id();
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
    //public Integer getCb_request_status_id();
    //public boolean getRerequest_eligible();
}
