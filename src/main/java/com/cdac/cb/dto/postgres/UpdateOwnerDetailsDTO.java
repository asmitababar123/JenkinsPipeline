package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateOwnerDetailsDTO
{
	private int owner_id;
	private int region_id;
	private String owner_name;
}
