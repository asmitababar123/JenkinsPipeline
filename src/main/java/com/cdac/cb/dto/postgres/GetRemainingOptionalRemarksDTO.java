package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface GetRemainingOptionalRemarksDTO
{
	public Integer getId();
	public Integer getRequest_id();
	public String getRemarks();
	public LocalDateTime getCb_inserted_on();
	public int getCb_user_id();
	public String getCb_user_name();
	public int getStatus_id();
}
