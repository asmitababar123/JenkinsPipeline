package com.cdac.cb.jwt.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DisableSingleCodebookUserOracleOwnerMappingInput {
	
	public Integer codebookUserId;
	public String codebookUserName;
	public Integer oracleOwnerId;
	public String oracleOwnerName;
	
}
