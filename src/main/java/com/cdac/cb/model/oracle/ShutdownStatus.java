package com.cdac.cb.model.oracle;
//This is the ShutdownStatus entity of the Oracle Database


import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

@Data
@Entity
@Table(name="SHUTDOWN_STATUS", schema = "REPORTING_WEB_UI_UAT")
public class ShutdownStatus {

	@Id
	private Integer ID;
	private String STATUS;
	
	
	public ShutdownStatus() {
		super();
	}


	public ShutdownStatus(Integer iD, String sTATUS) {
		super();
		ID = iD;
		STATUS = sTATUS;
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
