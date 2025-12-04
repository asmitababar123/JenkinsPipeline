package com.cdac.cb.websocket.server.handlers;

public interface FetchForcedOutageOperatorHomeTableWSDTO
{
	Integer getId();
	String getElement_name();
	String getElement_trip_time();
	String getRemarks();
	String getInserted_time();
	String getOutage_type();
	String getElement_type();
	String getExpected_revival_time();
}
