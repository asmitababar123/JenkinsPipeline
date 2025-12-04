package com.cdac.cb.model.postgres;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="generating_unit", schema = "gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeneratingUnit {

	@Id
	private Integer pk_id;
	
	@Column(name = "id")
	private Integer ID;
	@Column(name = "unit_name")
	private String UNIT_NAME;
	@Column(name = "unit_number")
	private Integer UNIT_NUMBER;
	@Column(name = "installed_capacity")
	private Integer INSTALLED_CAPACITY;
	@Column(name = "mva_capacity")
	private Integer MVA_CAPACITY;
	@Column(name = "generating_voltage")
	private String GENERATING_VOLTAGE;
	@Column(name = "owners")
	private String OWNERS;
	@Column(name = "owner_ids")
	private String OWNER_IDS;
	
	
}
