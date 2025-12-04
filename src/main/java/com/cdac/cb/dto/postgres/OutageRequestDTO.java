package com.cdac.cb.dto.postgres;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OutageRequestDTO
{
	private int entity_id;
    private int element_id;
    private String element_name;
    private String element_type;
    private String stakeholder_name;
    private String start_date;
    private String end_date;
    private String outage_frequency;
    private String requester_remarks;
    private String emergency_outage_reason;
    private String previous_maintenance_date;
    private String site_officer_name;
    private String site_officer_phoneno;
    private String utility_remarks;
    private String sldc_remarks;
    private String outage_impact_area;
    private String outage_tag;
    private String other_ldc_codes;
    private MultipartFile eo_image;
    private int outage_tag_id;
}