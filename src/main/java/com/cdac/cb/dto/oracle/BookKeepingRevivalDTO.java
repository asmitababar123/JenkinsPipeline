package com.cdac.cb.dto.oracle;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookKeepingRevivalDTO
{
	private Integer id;
	private String revival_date_time;
	private String description;
	private String element_name;
}
