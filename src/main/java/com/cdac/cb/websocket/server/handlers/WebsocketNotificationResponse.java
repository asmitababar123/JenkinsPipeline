package com.cdac.cb.websocket.server.handlers;

import java.util.List;

import com.cdac.cb.dto.postgres.NotificationDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebsocketNotificationResponse {
	
	List<NotificationDto> content;
	
	String message;
	
}
