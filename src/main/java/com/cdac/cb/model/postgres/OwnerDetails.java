package com.cdac.cb.model.postgres;
//This is the OwnerDetails Entity(POJO) of the Postgresql DB 

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="owner_details", schema="gridindia")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OwnerDetails
{
	@Id
	private int owner_id;
	private int region_id;
	private String owner_name;
	private String region_name;
	private String owner_active_status;
}
