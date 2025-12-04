package com.cdac.cb.model.oracle;
//This is the UserDetails entity of the Oracle Database



import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

@Data
@Entity
@Table(name="USER_DETAILS", schema = "REPORTING_WEB_UI_UAT")
public class UserDetails {

	@Id
	private Integer USERID;
	private String USER_NAME;
	private String USER_PASSWORD;
	private String EMAIL_ID;
	private Integer USER_ROLE_ID;
	private String FIRST_NAME;
	private String LAST_NAME;
	private Integer CONSTITUENT_ID;
	private String IS_CONSENT_PROVIDER;
	private Integer REGION_ID;
	private Integer IS_SHUTDOWN_USER;
	private Integer IS_CIRCLE_ADMIN;
	
	
	
	public UserDetails() {
		super();
	}



	public UserDetails(Integer uSERID, String uSER_NAME, String uSER_PASSWORD, String eMAIL_ID, Integer uSER_ROLE_ID,
			String fIRST_NAME, String lAST_NAME, Integer cONSTITUENT_ID, String iS_CONSENT_PROVIDER, Integer rEGION_ID,
			Integer iS_SHUTDOWN_USER, Integer iS_CIRCLE_ADMIN) {
		super();
		USERID = uSERID;
		USER_NAME = uSER_NAME;
		USER_PASSWORD = uSER_PASSWORD;
		EMAIL_ID = eMAIL_ID;
		USER_ROLE_ID = uSER_ROLE_ID;
		FIRST_NAME = fIRST_NAME;
		LAST_NAME = lAST_NAME;
		CONSTITUENT_ID = cONSTITUENT_ID;
		IS_CONSENT_PROVIDER = iS_CONSENT_PROVIDER;
		REGION_ID = rEGION_ID;
		IS_SHUTDOWN_USER = iS_SHUTDOWN_USER;
		IS_CIRCLE_ADMIN = iS_CIRCLE_ADMIN;
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
