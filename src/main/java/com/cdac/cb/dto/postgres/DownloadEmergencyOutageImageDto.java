package com.cdac.cb.dto.postgres;

import javax.persistence.Lob;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DownloadEmergencyOutageImageDto
{
	@Lob
    private byte[] eo_image;
}
