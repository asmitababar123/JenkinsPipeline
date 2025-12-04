package com.cdac.cb.dto.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomReportsResultDto {
	private String elementName;
    private String type;
    private String voltage_level;
    private String owners;
    private String shut_down_type_name;
    private String shutdown_tag;
    private String outDateTime;
    private String revivedDateTime;
    private String reason;
    private String outageDuration;
}
