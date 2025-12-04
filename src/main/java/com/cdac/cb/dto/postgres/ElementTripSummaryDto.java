package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ElementTripSummaryDto {

	 private int entityId;
	    private String elementName;
	    private String voltageCategory;
	    private long tripCount;
}
