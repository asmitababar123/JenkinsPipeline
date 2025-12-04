package com.cdac.cb.dto.oracle;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetElementTypeListDTO
{
	private List<Integer> entityIdList;
}
