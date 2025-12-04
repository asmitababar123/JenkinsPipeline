package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface FetchTrippingRecordAfterRevivalCancelDTO
{
	public int getEntity_id();
	public int getElement_id();
	public String getElement_name();
	public String getElement_type();
	public int getUser_id();
	public String getUser_name();
	public LocalDateTime getElement_trip_time();
	public String getRequester_remarks();
	public String getOperator_remarks();
	public LocalDateTime getOperator_approved_time();
	public LocalDateTime getCb_outage_updated_oracle_time();
	public Long getOracle_record_id();
	public LocalDateTime getExpected_revival_time();
}
