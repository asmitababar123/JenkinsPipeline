package com.cdac.cb.model.postgres;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="mail_alerts", schema = "gridindia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MailAlerts {
	
		@Id
		private Integer mail_id;
		private Integer request_id;
		private LocalDateTime mail_time;

}
