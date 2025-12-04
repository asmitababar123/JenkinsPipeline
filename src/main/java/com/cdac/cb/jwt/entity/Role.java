package com.cdac.cb.jwt.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name="jwt_role", schema = "gridindia")
public class Role {
	
	@Id
	@Column(name = "rolename")
	private String roleName;
	@Column(name = "roledescription")
	private String roleDescription;
	@Column(name = "role_id")
	private Integer roleId;
}
