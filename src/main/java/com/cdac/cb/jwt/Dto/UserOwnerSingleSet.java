package com.cdac.cb.jwt.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserOwnerSingleSet {
	
	public int oracleOwnerId;
	public String oracleOwnerName;
}
