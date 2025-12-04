package com.cdac.cb.model.postgres;

//Entity class for generic code requests to fetch violation messages from WRLDC operator.

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="element_code_requests", schema="gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ElementCodeRequests
{
	@Id
	private Integer element_code_request_id;
	private int entity_id;
	private int element_id;
	private String element_name;
	private String element_type;
	private String requester_name;
	private int requester_id;
	private LocalDateTime cb_inserted_on;
	private LocalDateTime cb_element_code_requested_time;
	private LocalDateTime cb_element_code_issue_time;
	private LocalDateTime cb_element_code_execution_time;
	private Integer cb_request_status_id;
	private String cb_updated_oracle;
	private String cb_element_code;
	private String requester_remarks;
	private String other_ldc_codes;
	private LocalDateTime cb_start_date;
	private LocalDateTime cb_end_date;
	private String operator_remarks;
}
