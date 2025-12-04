package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AutoRecloserDTO
{
	private int entity_id;
	private String element_type;
	private int element_id;
	private String element_name;
	private String element_trip_time;
	private String requester_remarks;
	private String stakeholder_name;
}