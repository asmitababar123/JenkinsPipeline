package com.cdac.cb.model.postgres;


import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="fsc", schema = "gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Fsc {

	@Id
	private Integer pk_id;
	
	@Column(name = "id")
	private Integer ID;
	@Column(name = "fsc_name")
	private String FSC_NAME;
	@Column(name = "substation_name")
	private String SUBSTATION_NAME;
	@Column(name = "owners")
	private String OWNERS;
	@Column(name = "owner_ids")
	private String OWNER_IDS;
	
	
}

