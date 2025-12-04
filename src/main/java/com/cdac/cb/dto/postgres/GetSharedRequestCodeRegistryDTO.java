package com.cdac.cb.dto.postgres;

import java.time.LocalDateTime;

public interface GetSharedRequestCodeRegistryDTO
{
	public Integer getId();
	public Integer getRequest_id();
	public String getCode();
	public int getUser_id();
	public String getUser_name();
	public String getCode_type();
	public LocalDateTime getCb_inserted_on();
}
