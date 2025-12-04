package com.cdac.cb.dailyPlannedOutageScheduler;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SchedulerJson
{
	/*@JsonProperty("dailyOutageSchedulerHours")
	private Integer dailyOutageSchedulerHours;
	
	@JsonProperty("dailyOutageSchedulerMinutes")
	private Integer dailyOutageSchedulerMinutes;*/
	
	@JsonProperty("forcedEmergencyFileUploadPath")
	private String forcedEmergencyFileUploadPath;
	
	@JsonProperty("revivalEnableFlag")
	private int revivalEnableFlag;
}
