package com.cdac.cb.model.postgres;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="auto_recloser_case", schema="gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutoRecloserCase
{
	@Id
	private Integer arc_id;
	private int element_id;
	private int entity_id;
	private String element_name;
	private String element_type;
	private int stakeholder_id;
	private String stakeholder_name;
	private LocalDateTime element_trip_time;
	private String stakeholder_remarks;
	private LocalDateTime cb_inserted_on;
	private LocalDateTime auto_recloser_time;
	private String operator_remarks;
	private int is_approved;
	private LocalDateTime operator_approved_time;
	private LocalDateTime oracle_updated_time;
	private Long oracle_record_id;
}
