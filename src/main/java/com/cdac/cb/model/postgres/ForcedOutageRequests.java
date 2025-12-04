package com.cdac.cb.model.postgres;
//This is the ForcedOutageRequests Entity(POJO) of the Postgresql DB 

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="forced_outage_requests", schema="gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForcedOutageRequests
{
	@Id
	private Integer forced_request_id;
	private Integer entity_id;
	private Integer element_id;
	private String element_name;
	private String element_type;
	private String issueby_name;
	private Integer issueby_id;
	private LocalDateTime outage_start_date;
	private LocalDateTime outage_end_date;
	private LocalDateTime cb_inserted_on;
	private LocalDateTime cb_outage_code_issue_time;
	private LocalDateTime cb_outage_code_execution_time;
	private Integer cb_request_status_id;
	private LocalDateTime cb_outage_code_requested_time;
	private LocalDateTime cb_revival_code_requested_time;
	private LocalDateTime cb_revival_code_issue_time;
	private LocalDateTime cb_revival_code_execution_time;
	private String cb_updated_oracle;
	private String cb_outage_code;
	private String cb_revived_code;
	private Integer fr_reason_id;
	private String requester_name;
	private Integer requester_id;
	private String requester_remarks;
	private String requester_revival_remarks;
	private LocalDateTime cb_outage_updated_oracle_time;
	private Integer oracle_record_id;
	private LocalDateTime cb_revival_updated_oracle_time;
	private String stakeholder_vr_reason;
	private String other_ldc_codes_outage;
	private String other_ldc_codes_revival;
	private String forced_reason_name;
}
