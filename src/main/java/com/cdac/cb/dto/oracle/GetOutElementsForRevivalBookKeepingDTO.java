package com.cdac.cb.dto.oracle;

import java.time.LocalDate;
import java.time.LocalTime;

public interface GetOutElementsForRevivalBookKeepingDTO
{
	public Integer getId();
	public int getEntity_id();
	public int getElement_id();
	public String getElementType();
	public String getSHUT_DOWN_TYPE_NAME();
	public String getElementName();
	public LocalDate getOutage_date();
	public LocalTime getOutage_time();
	public LocalDate getExpected_date();
	public LocalTime getExpected_time();
	public String getReason();
	public String getShutdown_tag();
	public String getOutage_remarks();
}
