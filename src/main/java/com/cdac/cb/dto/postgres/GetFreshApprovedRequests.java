package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

//AVK
//Fetch daily approved outages from Oracle according to today's date
public interface GetFreshApprovedRequests
{
	//public Integer getID(); AVk
	public Integer getSHUTDOWN_REQUEST_ID();
	public Integer getENTITY_ID();
	public Integer getELEMENT_ID();
	public String getELEMENT_NAME();
	public String getElementType();
	public Integer getREASON_ID();
	public String getREASON();
	public String getShutdownType();
	public Integer getSHUT_DOWN_TYPE_ID();
	public String getSHUTDOWN_TAG();
	public Integer getSHUTDOWN_TAG_ID();
	public String getOcc_name();
	public String getRequester_name();
	public String getRequester_id();
	public String getDailyCont();
	public String getAvailingStatus();
	public LocalDateTime getAPPROVED_START_DATE();
	public LocalDateTime getAPPROVED_END_DATE();
	public String getREQUESTER_REMARKS();
	public String getSTATUS();
	public String getNldc_approval_status();
	public String getRLDC_REMARKS();
	public String getRpc_remarks();
	public String getNLDC_REMARKS();
}
