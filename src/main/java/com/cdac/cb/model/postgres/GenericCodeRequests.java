package com.cdac.cb.model.postgres;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="generic_code_requests", schema="gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GenericCodeRequests
{
	@Id
	private Integer generic_request_id;
	private Integer entity_id;
	private Integer element_id;
	private String element_name;
	private String element_type;
	private Integer gr_reason_id;
	private String generic_code_reason;
	private Integer issueby_id;
	private String issueby_name;
	private LocalDateTime cb_inserted_on;
	private LocalDateTime cb_generic_code_issue_time;
	private LocalDateTime cb_generic_code_execution_time;
	private Integer cb_request_status_id;
	private String cb_generic_code;
	private String other_ldc_codes;
	private Integer cb_file_upload_flag;
	private String cb_issued_to_name;
	private Integer cb_issued_to_id;
	private String cb_opr_remarks;
	private LocalDateTime code_request_time;
	private String denied_remarks;
	private LocalDateTime denied_time;
	private String cancel_st_remarks;
	private String cancel_op_remarks;
	private String st_request_remarks;
}
