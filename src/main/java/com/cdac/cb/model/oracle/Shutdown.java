package com.cdac.cb.model.oracle;
//This is the Shutdown entity of the Oracle Database



import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

@Data
@Entity
@Table(name="SHUTDOWN", schema = "REPORTING_WEB_UI_UAT")
public class Shutdown {
	
	
	@Id
	private Integer ID;
	private Integer SHUTDOWN_REQUEST_ID;
	private LocalDateTime APPROVED_START_DATE;
	private LocalDateTime APPROVED_END_DATE;
	private String RLDC_REMARKS;   // we have to limit the no of characters to 4000 as on db(later)
	private Integer STATUS_ID;
	private Integer IS_OUTAGE_CREATED;
	private LocalDateTime CREATED_DATE;
	private LocalDateTime MODIFIED_DATE;
	private Integer CREATED_BY;
	private Integer MODIFIED_BY;
	private String FILE_PATH;
	private LocalDateTime RLDC_PROCESSING_DATE_TIME;
	
	
	
	public Shutdown() {
		super();
	}



	public Shutdown(Integer iD, Integer sHUTDOWN_REQUEST_ID, LocalDateTime aPPROVED_START_DATE,
			LocalDateTime aPPROVED_END_DATE, String rLDC_REMARKS, Integer sTATUS_ID, Integer iS_OUTAGE_CREATED,
			LocalDateTime cREATED_DATE, LocalDateTime mODIFIED_DATE, Integer cREATED_BY, Integer mODIFIED_BY,
			String fILE_PATH, LocalDateTime rLDC_PROCESSING_DATE_TIME) {
		super();
		ID = iD;
		SHUTDOWN_REQUEST_ID = sHUTDOWN_REQUEST_ID;
		APPROVED_START_DATE = aPPROVED_START_DATE;
		APPROVED_END_DATE = aPPROVED_END_DATE;
		RLDC_REMARKS = rLDC_REMARKS;
		STATUS_ID = sTATUS_ID;
		IS_OUTAGE_CREATED = iS_OUTAGE_CREATED;
		CREATED_DATE = cREATED_DATE;
		MODIFIED_DATE = mODIFIED_DATE;
		CREATED_BY = cREATED_BY;
		MODIFIED_BY = mODIFIED_BY;
		FILE_PATH = fILE_PATH;
		RLDC_PROCESSING_DATE_TIME = rLDC_PROCESSING_DATE_TIME;
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
//=======
//package com.cdac.cb.model.oracle;
//
//import javax.persistence.Entity;
//import javax.persistence.Table;
//
//@Entity
//@Table(name="SHUTDOWN", schema = "REPORTING_WEB_UI_UAT")
//public class Shutdown {
//	
//	
//}
//>>>>>>> branch 'developer' of http://cdacmumbai-gitlab.cdacmumbai.in/grid-india/codebook-stakeholder-be.git
