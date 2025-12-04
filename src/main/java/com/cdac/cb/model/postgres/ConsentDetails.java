package com.cdac.cb.model.postgres;
//This is the ConsentDetails Entity(POJO) of the Postgresql DB 


import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="consent_details", schema = "gridindia")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConsentDetails {

	@Id
	private Integer consent_id;
	private Integer request_id;
	private Integer consent_by;
	private String consent_description;
	private String consent_status;
	private String consent_remarks;
	private LocalDateTime consent_submitted_time;
	
	// added new column
	private String consent_type;
	
	//added on 8-4-24
	private LocalDateTime consent_requested_time;
	
	

	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
