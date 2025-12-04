package com.cdac.cb.dto.postgres;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApprovedVSActualDelayRequest {

	private String fromDate;
    private String toDate;
    private List<String> elementTypes;
    private List<String> requesterIds;
}
