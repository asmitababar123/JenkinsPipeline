package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AskRevivalConsentTrippingDTO
{
	private Integer tripEventId;
	private String[] consentUsernames;
	private String comments;
}
