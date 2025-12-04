package com.cdac.cb.jwt.Dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CodebookUserOracleOwnerMappingInput {
	
	public int codebookUserId;
	public String codebookUserName;
	List<UserOwnerSingleSet> UserOwnerList;
	
}
