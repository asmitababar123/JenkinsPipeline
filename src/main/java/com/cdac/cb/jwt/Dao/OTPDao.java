package com.cdac.cb.jwt.Dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.cb.jwt.entity.OTP;

//import com.codebook.jwt.entity.OTP;

@Repository
public interface OTPDao extends JpaRepository<OTP, Long>{

//	@Query(value = "select * from OTP ", nativeQuery = true)
//    List<OTP> getOtp(@Param("userName") String userName);
	OTP findByUsername(String username);
	
	boolean existsByUsername(String username);
	
	@Transactional
	@Modifying
	void deleteByUsername(String username);
	
	
}
