//package com.cdac.cb.dto.postgres;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//import javax.persistence.Entity;
//import javax.persistence.Id;
//
//import com.cdac.cb.model.postgres.ApprovedOutageRequests;
//import com.cdac.cb.model.postgres.MailAlerts;
//
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//
////@Entity
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//public class HistoryOfSentMailsResponseDTO {
//
////	@Id
////	private Integer did;
//	
//	
//	private Integer mailId;
//	private Integer request_id;
//	private LocalDateTime mail_time;
//	
//	
//	
////	private ApprovedOutageRequests approvedOutageRequests;
////	private List<MailAlerts> mailAlerts;
//	private Integer id;
//    private Integer shutdown_request_id;
//    private Integer entity_id;
//    private Integer element_id;
//    private String element_name;
//    private String elementtype;
//    private Integer reason_id;
//    private String reason;
//    private String shutdowntype;
//    private Integer shut_down_type_id;
//    private String shutdown_tag;
//    private Integer shutdown_tag_id;
//    private String occ_name;
//    private String requester_name;
//    private String requester_id;
//    private String dailycont;
//    private LocalDateTime approved_start_date;
//    private LocalDateTime approved_end_date;
//    private String requester_remarks;
//    private String availingstatus;
//    private String status;
//    private String nldc_approval_status;
//    private String rldc_remarks;
//    private String rpc_remarks;
//    private String nldc_remarks;
//    private LocalDateTime cb_inserted_on;
//    private LocalDateTime cb_outage_code_requested_time;
//    private LocalDateTime cb_outage_code_execution_time;
//    private Integer cb_request_status_id;
//    //	private Integer cb_consent_id;
//    private LocalDateTime cb_outage_code_issue_time;
//    private LocalDateTime cb_revival_code_requested_time;
//    private LocalDateTime cb_revival_code_issue_time;
//    private LocalDateTime cb_revival_code_execution_time;
//   // private String cb_updated_oracle;
//    private String cb_updated_requester_remarks;
//    private String cb_outage_code;
//    private String cb_revived_code;
////	private Integer dummy;
//
//    //  Db2 changes
//    private Integer cb_is_opportunity_revived;
//    private String cb_outage_request_denied_remarks;
//    private LocalDateTime cb_outage_request_denied_time;
//    
//    
//    // new added columns
//    private LocalDateTime cb_outage_updated_oracle_time;
//    private LocalDateTime cb_revival_updated_oracle_time;
//    private LocalDateTime cb_operator_last_outage_execution_updated_time;
//    private LocalDateTime cb_operator_last_outage_revival_updated_time;
//    
//    // new added columns
//    private LocalDateTime cb_revival_request_denied_time; 
//    
//    
//    // new added column
//    private String cb_revival_request_denied_remarks;
//    
//    // new added columns
//    private String cb_outage_updated_oracle;
//    private String cb_revival_updated_oracle;
//
//    
// // new added columns
//    private LocalDateTime outage_code_cancellation_time;
//    private LocalDateTime revival_code_cancellation_time;
//
//
//
//    
//    
//    
//    
//    
//	
//	
//	
//	
//	
//}
