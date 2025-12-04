package com.cdac.cb.websocket.server.handlers;

public interface EmergencyOutageHomepageTableWHandlerDto
{
    Integer getEmergency_request_id();
    Integer getEntity_id();
    Integer getElement_id();
    String getElement_name();
    String getElement_type();
    String getRequester_name();
    Integer getRequester_id();
    String getStart_date();
    String getEnd_date();
    String getRequester_remarks();
    String getCb_inserted_on();
    String getCb_outage_code_requested_time();
    String getCb_outage_code_issue_time();
    String getCb_outage_code_execution_time();
    Integer getCb_request_status_id();
    String getCb_revival_code_requested_time();
    String getCb_revival_code_issue_time();
    String getCb_revival_code_execution_time();
    String getOutage_tag();
    String getCb_outage_code();
    String getCb_revived_code();
    String getEmergency_outage_reason();
    String getOutage_frequency();
    String getPrevious_maintenance_date();
    String getSite_officer_name();
    String getSite_officer_phoneno();
    String getUtility_remarks();
    String getSldc_remarks();
    String getOutage_impact_area();
    String getEmergency_request_denied_remarks();
    String getEmergency_request_denied_time();
    String getCb_outage_updated_oracle_time();
    Integer getOracle_record_id();
    String getCb_revival_updated_oracle_time();
    String getOther_ldc_codes();
    String getOutage_code_issue_remarks();
    String getOther_ldc_codes_revival();
}
