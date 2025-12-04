package com.cdac.cb.dto.postgres;

import org.springframework.core.io.FileSystemResource;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DownloadEmergencyFileFromHardDiskDTO
{
	private FileSystemResource fileResource;
	private String fileName;
	private String mimeType;
}
