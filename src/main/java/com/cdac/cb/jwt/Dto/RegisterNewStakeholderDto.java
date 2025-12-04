package com.cdac.cb.jwt.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterNewStakeholderDto {
	
	
	// mandatory fields to register new Stakeholder
	public String username;
	public String passsword;
	public String role;
	
	
	// optional fields to register new Stakeholder
	public String email;
	public String regionName;
	public String phoneNo;
	public String address;
	public String lastName;
	public String firstName;
	// regionId not to be taken as input rather we extract and set it internally
	public Integer regionId;
	
	
	
	
}
