package com.cdac.cb.dto.oracle;

import java.time.LocalDate;

public interface FetchOutElementsFromOracleDTO
{
	public Long getID();
	public int getENTITY_ID();
	public int getELEMENT_ID();
	public String getELEMENTTYPE();
	public String getELEMENTNAME();
	public LocalDate getOUTAGE_DATE();
	public String getOUTAGE_TIME();
	public String getREASON();
	public String getSHUTDOWN_TAG();
	public String getOUTAGE_REMARKS();
	public Integer getSHUTDOWNREQUEST_ID();
}
