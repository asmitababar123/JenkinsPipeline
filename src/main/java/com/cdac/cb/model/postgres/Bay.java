package com.cdac.cb.model.postgres;



import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="bay", schema = "gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bay {
	
	@Id
	private Integer pk_id;
	
	@Column(name = "id")
	private Integer ID;
	@Column(name = "bay_name")
	private String BAY_NAME;
	@Column(name = "bay_number")
	private String BAY_NUMBER;
	@Column(name = "substation_name")
	private String SUBSTATION_NAME;
	@Column(name = "type")
	private String TYPE;
	@Column(name = "voltage")
	private String VOLTAGE;
	@Column(name = "owners")
	private String OWNERS;
	@Column(name = "owner_ids")
	private String OWNER_IDS;
	
}
