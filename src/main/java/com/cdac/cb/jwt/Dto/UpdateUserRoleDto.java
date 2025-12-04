package com.cdac.cb.jwt.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserRoleDto {

//	String userName;
	Integer userId;
	
//	String oldRoleName;
	Integer oldRoleId;
	
	String newRoleName;
	
	
}
