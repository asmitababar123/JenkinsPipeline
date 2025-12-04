package com.cdac.cb.websocket.server.handlers;

public interface PendingVoltageRegulationRequestsFromStakeholderWSDTO
{
	Integer getForced_request_id();
    Integer getEntity_id();
    Integer getElement_id();
    String getElement_name();
    String getElement_type();
    String getIssueby_name();
    Integer getIssueby_id();
    String getOutage_start_date();
    String getOutage_end_date();
    String getCb_inserted_on();
    String getCb_outage_code_issue_time();
    String getCb_outage_code_execution_time();
    Integer getCb_request_status_id();
    String getCb_outage_code_requested_time();
    String getCb_revival_code_requested_time();
    String getCb_revival_code_issue_time();
    String getCb_revival_code_execution_time();
    String getCb_updated_oracle();
    String getCb_outage_code();
    String getCb_revived_code();
    Integer getFr_reason_id();
    String getRequester_name();
    Integer getRequester_id();
    String getRequester_remarks();
    String getRequester_revival_remarks();
    String getCb_outage_updated_oracle_time();
    Integer getOracle_record_id();
    String getCb_revival_updated_oracle_time();
    String getStakeholder_vr_reason();
    String getOther_ldc_codes_outage();
    String getOther_ldc_codes_revival();
    String getForced_reason_name();
}
