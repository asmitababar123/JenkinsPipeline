package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateTrippingRevivalExeTimeDTO
{
	private Integer tripEventID;
	private String trippingEventExeTime;
}
