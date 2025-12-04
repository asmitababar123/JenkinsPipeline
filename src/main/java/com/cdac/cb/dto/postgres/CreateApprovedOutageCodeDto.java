package com.cdac.cb.dto.postgres;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateApprovedOutageCodeDto {
	
	private int shutdownRequestId;
	private String operatorsRemark;
	private MultipartFile outageFile;
	
}
