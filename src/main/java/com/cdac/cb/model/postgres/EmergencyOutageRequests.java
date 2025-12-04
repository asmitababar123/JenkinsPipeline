package com.cdac.cb.model.postgres;
//This is the EmergencyOutageRequests Entity(POJO) of the Postgresql DB 

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="emergency_outage_requests", schema="gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyOutageRequests
{
	@Id
	private Integer emergency_request_id;
	private Integer entity_id;
	private Integer element_id;
	private String element_name;
	private String element_type;
	private String requester_name;
	private Integer requester_id;
	private LocalDateTime start_date;
	private LocalDateTime end_date;
	private String requester_remarks;
	private LocalDateTime cb_inserted_on;
	private LocalDateTime cb_outage_code_requested_time;
	private LocalDateTime cb_outage_code_issue_time;
	private LocalDateTime cb_outage_code_execution_time;
	private Integer cb_request_status_id;
	private LocalDateTime cb_revival_code_requested_time;
	private LocalDateTime cb_revival_code_issue_time;
	private LocalDateTime cb_revival_code_execution_time;
	private String outage_tag;
	private String cb_outage_code;
	private String cb_revived_code;
	private String emergency_outage_reason;
	private String outage_frequency;
	private LocalDateTime previous_maintenance_date;
	private String site_officer_name;
	private String site_officer_phoneno;
	private String utility_remarks;
	private String sldc_remarks;
	private String outage_impact_area;
	private String emergency_request_denied_remarks;
	private LocalDateTime emergency_request_denied_time;
	private LocalDateTime cb_outage_updated_oracle_time;
	private Integer oracle_record_id;
	private LocalDateTime cb_revival_updated_oracle_time;
	private String other_ldc_codes;
	private String outage_code_issue_remarks;
	private String other_ldc_codes_revival;
}
