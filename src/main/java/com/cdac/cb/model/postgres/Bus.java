package com.cdac.cb.model.postgres;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="bus", schema = "gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bus {
	
	@Id
	private Integer pk_id;
	
	@Column(name = "id")
	private Integer ID;
	@Column(name = "bus_name")
	private String BUS_NAME;
	@Column(name = "bus_number")
	private Integer BUS_NUMBER;
	@Column(name = "voltage")
	private Integer VOLTAGE;
	@Column(name = "substation_name")
	private Integer SUBSTATION_NAME;
	@Column(name = "owners")
	private Integer OWNERS;
	@Column(name = "owner_ids")
	private Integer OWNER_IDS;
	
}
