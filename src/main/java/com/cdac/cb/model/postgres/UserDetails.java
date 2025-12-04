package com.cdac.cb.model.postgres;
//This is the UserDetails Entity(POJO) of the Postgresql DB 

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
//import jakarta.persistence.Entity;
//import jakarta.persistence.Id;
//import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="user_details", schema="gridindia")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDetails
{
	@Id
	private Integer user_id;
	private String user_name;
	private String user_email_id;
	private String region_name;
	private String user_phoneno;
	private String user_address;
	private String user_last_name;
	private String user_first_name;
	private LocalDateTime last_modified_time;
	private String user_active_status;
	private int region_id;
	
//	public UserDetails() {
//		super();
//	}


//	public UserDetails(Integer user_id, String user_name, String user_password, String user_email_id,
//			String user_first_name, String user_last_name, Integer region_id, Integer user_role_id, String user_phoneno,
//			String user_address) {
//		super();
//		this.user_id = user_id;
//		this.user_name = user_name;
//		this.user_password = user_password;
//		this.user_email_id = user_email_id;
//		this.user_first_name = user_first_name;
//		this.user_last_name = user_last_name;
//		this.region_id = region_id;
//		this.user_role_id = user_role_id;
//		this.user_phoneno = user_phoneno;
//		this.user_address = user_address;
//	}
	
	
	
	
	
	
}
