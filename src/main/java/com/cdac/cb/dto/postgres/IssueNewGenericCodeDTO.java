package com.cdac.cb.dto.postgres;

import javax.persistence.Lob;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IssueNewGenericCodeDTO
{
	private String stakeholderUserName;
	private String gcReason;
	private String operatorUserName;
	private String genericCodeIssueTime;
	private String operatorRemarks;
	@Lob
	private MultipartFile gcFile;
}
