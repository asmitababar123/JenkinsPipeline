package com.cdac.cb.dto.postgres;
// This DTO is being shared by "/revivalRequestConsentRemarksInsertDetails" and 
// "/insertOutageRequestConsentEntities" 
// if in future the input param differs we will seperate these two DTOs

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateConsentDetailsDto {
	
	private int requestId;
	private int requestedBy;
	private int[] requestedUserId;
	private String comment;
	
}
