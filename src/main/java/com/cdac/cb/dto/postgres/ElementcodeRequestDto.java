package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ElementcodeRequestDto
{
	private int entity_id;
	private int element_id;
	private String element_name;
	private String element_type;
	private String otherLDCCodes;
	private String requester_remarks;
	private String stakeholder_name;
	private String start_time;
	private String end_time;
}
