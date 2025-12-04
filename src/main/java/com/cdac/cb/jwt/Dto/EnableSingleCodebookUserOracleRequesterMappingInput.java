package com.cdac.cb.jwt.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EnableSingleCodebookUserOracleRequesterMappingInput {
	
	public Integer codebookUserId;
	public String codebookUserName;
	public Integer oracleRequesterId;
	public String oracleRequesterName;
	
}
