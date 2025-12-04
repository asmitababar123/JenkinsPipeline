package com.cdac.cb.model.postgres;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="tcsc", schema = "gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Tcsc {
	
	@Id
	private Integer pk_id;
	
	@Column(name = "id")
	private Integer ID;
	@Column(name = "tcsc_name")
	private String TCSC_NAME;
	@Column(name = "perc_variable_compensation")
	private Integer PERC_VARIABLE_COMPENSATION;
	@Column(name = "perc_fixed_compensation")
	private Integer PERC_FIXED_COMPENSATION;
	@Column(name = "owners")
	private String OWNERS;
	@Column(name = "owner_ids")
	private String OWNER_IDS;
	
	
}
