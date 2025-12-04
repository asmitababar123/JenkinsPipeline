package com.cdac.cb.jwt.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginErrorResponseDTO
{
	private String errorMessage;
	private String username;
	private String user_active_status;
	private int loginAttempt;
}
