package com.cdac.cb.model.oracle;
//This is the EntityEntityReln entity of the Oracle Database


import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@Entity
@Table(name="ENTITY_ENTITY_RELN", schema = "REPORTING_WEB_UI_UAT")
@AllArgsConstructor
public class EntityEntityReln {
	
	@Id
	private Integer ID;
	private String PARENT_ENTITY;
	private String PARENT_ENTITY_ATTRIBUTE;
	private Integer PARENT_ENTITY_ATTRIBUTE_ID;
	private String CHILD_ENTITY;
	private String CHILD_ENTITY_ATTRIBUTE;
	private Integer CHILD_ENTITY_ATTRIBUTE_ID;
	private String CREATED_BY;
	private LocalDateTime CREATED_DATE;
	private String MODIFIED_BY;
	private LocalDateTime MODIFIED_DATE;
	private Integer PARENT_ENTITY_ID;
	
	
	public EntityEntityReln() {
		super();
	}


	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
