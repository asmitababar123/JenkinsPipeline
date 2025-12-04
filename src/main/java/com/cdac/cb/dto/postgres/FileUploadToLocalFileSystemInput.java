package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileUploadToLocalFileSystemInput {

	private Integer documentId;
	private Integer requestId;
	private String documentName;
	private String documentPath;
	private LocalDateTime insertedOn;
	private Integer documentType;
	private Integer submittedConsentId;
	private Integer approvedRefId;
	private Integer userId;
	
	
	
}
