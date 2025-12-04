package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface FetchForcedOutageOperatorHomeTableDTO
{
	public int getId();
	public String getElement_name();
	public LocalDateTime getElement_trip_time();
	public String getRemarks();
	public LocalDateTime getInserted_time();
	public String getOutage_type();
	public String getElement_type();
	public LocalDateTime getExpected_revival_time();
}
