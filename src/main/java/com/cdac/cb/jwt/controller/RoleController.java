package com.cdac.cb.jwt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.cb.jwt.entity.Role;
import com.cdac.cb.jwt.service.RoleService;

//import com.codebook.jwt.entity.Role;
//import com.codebook.jwt.service.RoleService;



@RestController
public class RoleController {
	
	
	@Autowired
	RoleService roleService;
	
	
	
	
	
	@PostMapping("/createNewRole")
	public Role createNewRole(@RequestBody Role role) {
		
		return roleService.createNewRole(role);
		
	}
	
	
	
	
}

