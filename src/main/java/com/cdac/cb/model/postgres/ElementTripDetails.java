package com.cdac.cb.model.postgres;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="element_trip_details", schema="gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ElementTripDetails
{
	@Id
	private Integer element_trip_event_id;
	private int entity_id;
	private int element_id;
	private String element_name;
	private String element_type;
	private int user_id;
	private String user_name;
	private LocalDateTime element_trip_time;
	private String requester_remarks;
	private LocalDateTime cb_inserted_on;
	private String operator_remarks;
	private LocalDateTime operator_approved_time;
	private LocalDateTime cb_revival_code_requested_time;
	private LocalDateTime cb_revival_code_issue_time;
	private LocalDateTime cb_revival_code_execution_time;
	private LocalDateTime cb_outage_updated_oracle_time;
	private LocalDateTime cb_revival_updated_oracle_time;
	private Long oracle_record_id;
	private String cb_revived_code;
	private int cb_request_status_id;
	private String other_ldc_codes_revival;
	private LocalDateTime expected_revival_time;
}
