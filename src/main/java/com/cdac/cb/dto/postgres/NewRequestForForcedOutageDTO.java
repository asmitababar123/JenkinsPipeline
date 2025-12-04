package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewRequestForForcedOutageDTO
{
	private String reason, elementType, elementName, remarks, otherLDCCodes, stakeholder_name;
	//private String startDate, endDate;
	private int elementId, entityId, reasonId;
}
