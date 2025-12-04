package com.cdac.cb.model.postgres;



import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="ac_transmission_line_circuit", schema = "gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AcTransmissionLineCircuit {
	
	@Id
	private Integer pk_id;
	
	@Column(name = "id")
	private Integer ID;
	@Column(name = "line_circuit_name")
	private String LINE_CIRCUIT_NAME;
	@Column(name = "circuit_number")
	private Integer CIRCUIT_NUMBER;
	@Column(name = "length")
	private Integer LENGTH;
	@Column(name = "voltage")
	private String VOLTAGE;
	@Column(name = "owners")
	private String OWNERS;
	@Column(name = "owner_ids")
	private String OWNER_IDS;
	
	
	
}
