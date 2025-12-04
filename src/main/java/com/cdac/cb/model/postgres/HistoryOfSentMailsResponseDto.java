package com.cdac.cb.model.postgres;

import java.time.LocalDateTime;



public interface HistoryOfSentMailsResponseDto {

	
//	public String getMember()();
	public Integer getMail_id();
	public Integer getRequest_id();
	public LocalDateTime getMail_time();
	
	
	
//	public ApprovedOutageRequests approvedOutageRequests();
//	public List<MailAlerts> mailAlerts();
	public Integer getId();
    public Integer getShutdown_request_id();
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
    public LocalDateTime getCb_inserted_on();
    public LocalDateTime getCb_outage_code_requested_time();
    public LocalDateTime getCb_outage_code_execution_time();
    public Integer getCb_request_status_id();
    //	public Integer cb_consent_id();
    public LocalDateTime getCb_outage_code_issue_time();
    public LocalDateTime getCb_revival_code_requested_time();
    public LocalDateTime getCb_revival_code_issue_time();
    public LocalDateTime getCb_revival_code_execution_time();
   // public String cb_updated_oracle();
    public String getCb_updated_requester_remarks();
    public String getCb_outage_code();
    public String getCb_revived_code();
//	public Integer dummy();

    //  Db2 changes
    public Integer getCb_is_opportunity_revived();
    public String getCb_outage_request_denied_remarks();
    public LocalDateTime getCb_outage_request_denied_time();
    
    
    // new added columns
    public LocalDateTime getCb_outage_updated_oracle_time();
    public LocalDateTime getCb_revival_updated_oracle_time();
    public LocalDateTime getCb_operator_last_outage_execution_updated_time();
    public LocalDateTime getCb_operator_last_outage_revival_updated_time();
    
    // new added columns
    public LocalDateTime getCb_revival_request_denied_time(); 
    
    
    // new added column
    public String getCb_revival_request_denied_remarks();
    
    // new added columns
    public String getCb_outage_updated_oracle();
    public String getCb_revival_updated_oracle();

    
 // new added columns
    public LocalDateTime getOutage_code_cancellation_time();
    public LocalDateTime getRevival_code_cancellation_time();



		
}
