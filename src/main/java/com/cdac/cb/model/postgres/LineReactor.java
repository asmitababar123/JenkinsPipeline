package com.cdac.cb.model.postgres;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="line_reactor", schema = "gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LineReactor {
	
	@Id
	private Integer pk_id;
	
	
	@Column(name = "id")
	private Integer ID;
	@Column(name = "reactor_name")
	private String REACTOR_NAME;
	@Column(name = "mvar_capacity")
	private Integer MVAR_CAPACITY;
	@Column(name = "substation_name")
	private String SUBSTATION_NAME;
	@Column(name = "line_circuit_name")
	private String LINE_CIRCUIT_NAME;
	@Column(name = "owners")
	private String OWNERS;
	@Column(name = "owner_ids")
	private String OWNER_IDS;
	
	
}
