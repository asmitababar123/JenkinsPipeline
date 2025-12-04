package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Chat {
	
	public long chatId;
	public long requestId;
	public String message;
	public String dateTime;
	public String sender;
	
	
}
