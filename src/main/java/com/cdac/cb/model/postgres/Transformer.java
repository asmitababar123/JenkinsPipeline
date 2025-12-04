package com.cdac.cb.model.postgres;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="transformer", schema = "gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transformer {
	
	@Id
	private Integer pk_id;
	
	@Column(name = "id")
	private Integer ID;
	@Column(name = "transformer_name")
	private String TRANSFORMER_NAME;
	@Column(name = "mva_capacity")
	private Integer MVA_CAPACITY;
	@Column(name = "type_gt_ict")
	private Integer TYPE_GT_ICT;
	@Column(name = "owners")
	private String OWNERS;
	@Column(name = "owner_ids")
	private String OWNER_IDS;
	
	
}
