package com.cdac.cb.dto.oracle;

import java.time.LocalDateTime;

public interface PushOracleReclosureDTOOutput
{
	public Integer getArc_id();
	public int getEntity_id();
	public int getElement_id();
	public String getElement_name();
	public LocalDateTime getElement_trip_time();
	public LocalDateTime getAuto_recloser_time();
}
