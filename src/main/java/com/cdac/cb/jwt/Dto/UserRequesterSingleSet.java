package com.cdac.cb.jwt.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRequesterSingleSet {
	

	public int oracleRequesterId;
	public String oracleRequesterName;
	
}
