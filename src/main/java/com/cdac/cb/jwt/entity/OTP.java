package com.cdac.cb.jwt.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name="jwt_otp", schema = "gridindia")
public class OTP {

	@Id
//	@GeneratedValue(strategy = GenerationType.AUTO)
	//private Long id;
	private int id;
	private String otp;
	private String username;
	@Column(name = "user_id")
	private Integer userId;
	
//	OTP(String otp,String username){
//		this.otp = otp;
//		this.username = username;
//	}
	
	
	
}

