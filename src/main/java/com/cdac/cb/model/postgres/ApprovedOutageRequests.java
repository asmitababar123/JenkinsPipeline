package com.cdac.cb.model.postgres;
//This is the ApprovedOutageRequest Entity(POJO) of the Postgresql DB 


import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="approved_outage_requests", schema = "gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApprovedOutageRequests {
	
	 @Id
	    private Integer id;
	    private Integer shutdown_request_id;
	    private Integer entity_id;
	    private Integer element_id;
	    private String element_name;
	    private String elementtype;
	    private Integer reason_id;
	    private String reason;
	    private String shutdowntype;
	    private Integer shut_down_type_id;
	    private String shutdown_tag;
	    private Integer shutdown_tag_id;
	    private String occ_name;
	    private String requester_name;
	    private String requester_id;
	    private String dailycont;
	    private LocalDateTime approved_start_date;
	    private LocalDateTime approved_end_date;
	    private String requester_remarks;
	    private String availingstatus;
	    private String status;
	    private String nldc_approval_status;
	    private String rldc_remarks;
	    private String rpc_remarks;
	    private String nldc_remarks;
	    private LocalDateTime cb_inserted_on;
	    private LocalDateTime cb_outage_code_requested_time;
	    private LocalDateTime cb_outage_code_execution_time;
	    private Integer cb_request_status_id;
	    //	private Integer cb_consent_id;
	    private LocalDateTime cb_outage_code_issue_time;
	    private LocalDateTime cb_revival_code_requested_time;
	    private LocalDateTime cb_revival_code_issue_time;
	    private LocalDateTime cb_revival_code_execution_time;
	   // private String cb_updated_oracle;
	    private String cb_updated_requester_remarks;
	    private String cb_outage_code;
	    private String cb_revived_code;
//		private Integer dummy;

	    //  Db2 changes
	    private Integer cb_is_opportunity_revived;
	    private String cb_outage_request_denied_remarks;
	    private LocalDateTime cb_outage_request_denied_time;
	    
	    
	    // new added columns
	    private LocalDateTime cb_outage_updated_oracle_time;
	    private LocalDateTime cb_revival_updated_oracle_time;
	    private LocalDateTime cb_operator_last_outage_execution_updated_time;
	    private LocalDateTime cb_operator_last_outage_revival_updated_time;
	    
	    // new added columns
	    private LocalDateTime cb_revival_request_denied_time; 
	    
	    
	    // new added column
	    private String cb_revival_request_denied_remarks;
	    
	    // new added columns
	    private String cb_outage_updated_oracle;
	    private String cb_revival_updated_oracle;

	    
	 // new added columns
	    private LocalDateTime outage_code_cancellation_time;
	    private LocalDateTime revival_code_cancellation_time;
	    
	    
	    
	    // new added column
	    private Integer rerequest_eligible;
	    private String cb_other_ldc_codes;
	    private String other_ldc_codes_revival;
	

	//AVK
	    private String revival_request_remarks;
	    private String operator_outage_remarks;
	    private String operator_revival_remarks;



	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
