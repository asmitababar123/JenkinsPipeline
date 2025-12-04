package com.cdac.cb.model.oracle;
//This is the Owner entity of the Oracle Database


import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

@Data
@Entity
@Table(name="OWNER", schema = "REPORTING_WEB_UI_UAT")
public class Owner {
	
	@Id
	private Integer ID;
	private String OWNER_NAME;
	private String CREATED_BY;
	private LocalDateTime CREATED_DATE;
	private String MODIFIED_BY;
	private LocalDateTime MODIFIED_DATE;
	private Integer FK_CONSTITUENTID;
	
	
	public Owner() {
		super();
	}


	public Owner(Integer iD, String oWNER_NAME, String cREATED_BY, LocalDateTime cREATED_DATE, String mODIFIED_BY,
			LocalDateTime mODIFIED_DATE, Integer fK_CONSTITUENTID) {
		super();
		ID = iD;
		OWNER_NAME = oWNER_NAME;
		CREATED_BY = cREATED_BY;
		CREATED_DATE = cREATED_DATE;
		MODIFIED_BY = mODIFIED_BY;
		MODIFIED_DATE = mODIFIED_DATE;
		FK_CONSTITUENTID = fK_CONSTITUENTID;
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
