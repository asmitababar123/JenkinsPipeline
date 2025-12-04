package com.cdac.cb.jwt.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApprovedOutageHistogramDTO {

	 private String month;
	    private String utility;
	    private long approvedOutages;
	    private long actualAvailed;

	    // Constructors
//	    public ApprovedOutageHistogramDTO(String month, String utility, long approvedOutages, long actualAvailed) {
//	        this.month = month;
//	        this.utility = utility;
//	        this.approvedOutages = approvedOutages;
//	        this.actualAvailed = actualAvailed;
//	    }
}
