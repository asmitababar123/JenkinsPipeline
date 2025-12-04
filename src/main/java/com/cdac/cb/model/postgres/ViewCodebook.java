package com.cdac.cb.model.postgres;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ViewCodebook
{
	@Id
	private Integer emergency_request_id;
	private LocalDateTime cb_outage_code_issue_time;
	private String cb_outage_code;
	private String sldc_remarks;
	private String requester_name;
	private String requester_remarks;
	private LocalDateTime cb_outage_code_execution_time;
	private String element_name;
	private String element_type;
	private String utility_remarks;
}
