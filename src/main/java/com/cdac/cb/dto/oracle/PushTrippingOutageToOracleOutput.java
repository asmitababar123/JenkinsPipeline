package com.cdac.cb.dto.oracle;

import java.time.LocalDateTime;

public interface PushTrippingOutageToOracleOutput
{
	public Integer getElement_trip_event_id();
	public int getEntity_id();
	public int getElement_id();
	public String getElement_name();
	public LocalDateTime getElement_trip_time();
	public LocalDateTime getExpected_revival_time();
}
