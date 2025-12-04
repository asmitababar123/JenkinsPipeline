package com.cdac.cb.model.postgres;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConfigJson {
	
	@JsonProperty("spring.datasource.postgres.url")
    private String springDatasourcePostgresUrl;
	@JsonProperty("spring.datasource.postgres.username")
    private String springDatasourcePostgresUsername;
	@JsonProperty("spring.datasource.postgres.password")
    private String springDatasourcePostgresPassword;
	@JsonProperty("spring.datasource.oracle.url")
    private String springDatasourceOracleUrl;
	@JsonProperty("spring.datasource.oracle.username")
    private String springDatasourceOracleUsername;
	@JsonProperty("spring.datasource.oracle.password")
    private String springDatasourceOraclePassword;
	@JsonProperty("test")
    private String test;
	@JsonProperty("subject")
    private String subject;
	@JsonProperty("body")
    private String body;
	@JsonProperty("spring.mail.host")
    private String springMailHost;
	@JsonProperty("spring.mail.port")
    private String springMailPort;
	@JsonProperty("spring.mail.username")
    private String springMailUsername;
	@JsonProperty("spring.mail.password")
    private String springMailPassword;
	@JsonProperty("spring.mail.properties.mail.smtp.auth")
    private String springMailPropertiesMailSmtpAuth;
	@JsonProperty("spring.mail.properties.mail.smtp.starttls.enable")
    private String springMailPropertiesMailSmtpStarttlsEnable;
	//"spring.mail.properties.mail.smtp.ssl.enable": "false"
	@JsonProperty("spring.mail.properties.mail.smtp.ssl.enable")
    private String springMailPropertiesMailSmtpSslEnable;
//	spring.mail.properties.mail.smtp.ssl.trust=${spring.mail.properties.mail.smtp.ssl.trust}
	@JsonProperty("spring.mail.properties.mail.smtp.ssl.trust")
    private String springMailPropertiesMailSmtpSslTrust;
	@JsonProperty("spring.mail.properties.mail.from")
    private String springMailPropertiesMailFrom;
	
	
}
