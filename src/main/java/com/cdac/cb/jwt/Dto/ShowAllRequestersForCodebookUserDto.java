package com.cdac.cb.jwt.Dto;


public interface ShowAllRequestersForCodebookUserDto {
	
	public Integer getCb_user_id();
	public String getCb_user_name();
	public Integer getOracle_requester_id();
	public String getOracle_requester_name();
	public String getIs_active();
}
