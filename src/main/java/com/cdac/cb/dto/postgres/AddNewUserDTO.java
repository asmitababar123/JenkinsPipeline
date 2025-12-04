package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddNewUserDTO
{
	private String user_name;
	private String user_email_id;
	private String user_first_name;
	private String user_last_name;
	private int region_id;
	private String user_phoneno;
	private String user_address;
}
