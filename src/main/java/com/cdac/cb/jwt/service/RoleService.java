package com.cdac.cb.jwt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdac.cb.jwt.Dao.RoleDao;
import com.cdac.cb.jwt.entity.Role;

//import com.codebook.jwt.Dao.RoleDao;
//import com.codebook.jwt.entity.Role;

@Service
public class RoleService {

	
	@Autowired
	RoleDao roleDao;
	
	
	
	public Role createNewRole(Role role) {
		
		return roleDao.save(role);
		
	}
	
}
