package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApproveReclosureTripEventDTO
{
	private Integer reclosureId;
	private String comment;
	private String elementTripTime;
	private String requesterRemarks;
}
