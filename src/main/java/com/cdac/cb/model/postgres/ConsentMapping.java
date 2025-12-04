package com.cdac.cb.model.postgres;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="consent_mapping", schema = "gridindia")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConsentMapping {
	
	
	// OLD structure
//	@Id
//	//private Integer consent_mapping_id;
//	private Integer request_id;
//	private Integer requested_by;
//	private Integer requested_owner_id;
//	private LocalDateTime consent_requested_time;
//	private String request_type;
	
	
	// REVISED Structure
	
	@Id
	private Integer id;
	private Integer request_id;
	private Integer requested_by;
	private Integer requested_user_id;
	private LocalDateTime consent_requested_time;
	private String request_type;
	
	
}
