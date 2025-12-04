package com.cdac.cb.dto.postgres;



public interface ListOfLinesInNonAutoDto {
    String getElementType();
    String getElement_name();
    String getCb_outage_code_execution_time();
    String getCb_outage_code_issue_time();
    String getCb_outage_code();
    String getCb_revived_code();
    String getRequester_name();
    String getRequester_remarks();
}

