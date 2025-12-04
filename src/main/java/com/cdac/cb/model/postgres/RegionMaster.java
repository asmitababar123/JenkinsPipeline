package com.cdac.cb.model.postgres;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="region_master", schema="gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegionMaster
{
	@Id
	private Integer region_id;
	private String region_name;
	private String region_active_status;
	private LocalDateTime last_modified_time; 
}
