package com.cdac.cb.dto.oracle;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookKeepingOutageDTO
{
	private int entity_id;
	private int element_id;
	//private String element_type;
	private String element_name;
	private String outage_date_time;
	private String description;
	private int outage_type_id;
	//private String outage_type;
	private int outage_tag_id;
	//private String outage_tag;
}
