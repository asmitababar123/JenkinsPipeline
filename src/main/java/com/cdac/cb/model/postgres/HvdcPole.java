package com.cdac.cb.model.postgres;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="hvdc_pole", schema = "gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HvdcPole {

	@Id
	private Integer pk_id;
	
	@Column(name = "id")
	private Integer ID;
	@Column(name = "pole_name")
	private String POLE_NAME;
	@Column(name = "substation_name")
	private String SUBSTATION_NAME;
	@Column(name = "voltage")
	private String VOLTAGE;
	@Column(name = "owners")
	private String OWNERS;
	@Column(name = "owner_ids")
	private String OWNER_IDS;
	
	
}
