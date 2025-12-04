package com.cdac.cb.model.postgres;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="submitted_consent_details", schema = "gridindia")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubmittedConsentDetails {
	
	
	// OLD Structure
//	@Id
//	private Integer id;
//	private Integer request_id;
//	private Integer user_id;
//	private LocalDateTime consent_submit_time;
//	private String comment;
	
	// Revised Structure
	@Id
	private Integer id;
	private Integer request_id;
	private Integer user_id;
	private LocalDateTime consent_submit_time;
	private String comment;
	
	//column dropped after demo on 13/05/24
	//private Integer owner_id;
	
	
	
}
