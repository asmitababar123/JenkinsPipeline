package com.cdac.cb.jwt.entity;

import java.time.LocalDateTime;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Table(name="jwt_user", schema = "gridindia")
public class User {
	
	@Id
	@Column(name = "username")
	private String userName;
	
	
//	@Column(name = "userfirstname")
//	private String userFirstName;
//	@Column(name = "userlastname")
//	private String userLastName;
	
	
	@Column(name = "userpassword")
	private String userPassword;
	
	
	// new columns added
	private String user_active_status;
	private LocalDateTime last_modified_time;
	
	
	
	@ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
//	@JoinTable(name = "USER_ROLE",
	@JoinTable(name = "gridindia.user_role",
			joinColumns= {
//					@JoinColumn(name = "USER_ID")
					@JoinColumn(name = "userid")
			},
			inverseJoinColumns= {
//					@JoinColumn(name = "ROLE_ID")
					@JoinColumn(name = "roleid")
			}
	
	)
	private Set<Role> role;
	@Column(name = "user_id")
	private Integer userId;
	
	
}

