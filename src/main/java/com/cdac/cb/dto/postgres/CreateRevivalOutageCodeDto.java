package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRevivalOutageCodeDto {
	
	public Integer shutdown_request_id;
	private String operatorsRemark; 
	
}
