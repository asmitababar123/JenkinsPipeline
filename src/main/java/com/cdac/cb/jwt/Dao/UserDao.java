package com.cdac.cb.jwt.Dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.cb.jwt.Dto.FetchActiveStatusAndLoginAttemptsDTO;
import com.cdac.cb.jwt.entity.User;

//import com.codebook.jwt.entity.User;


@Repository
public interface UserDao extends JpaRepository<User, String>{

	
	
	// /viewRequestedApprovedOutages 
	//Insertion in jwt_user table
	@Modifying
	@Transactional
	@Query(value = "INSERT INTO gridindia.jwt_user\r\n"
			+ "(username, userpassword, user_active_status, last_modified_time, user_id)\r\n"
			+ "VALUES(:userName, :userPassword, :user_active_status, CURRENT_TIMESTAMP, :userId)", nativeQuery = true)
	void insertIntoUser(@Param("userName") String userName,
			@Param("userPassword") String userPassword,
			@Param("user_active_status") String user_active_status,
			@Param("userId") Integer userId);

	//AVK
//Fetch login attempts and active status
	@Query(value="select ud.user_active_status, ud.login_attempt\r\n"
			+ "from user_details ud where ud.user_name=:user_name", nativeQuery=true)
	FetchActiveStatusAndLoginAttemptsDTO fetchActiveStatusAndLoginAttemptsRepo(@Param("user_name") String user_name);
	
	

	
//	public User findById(String userName); 
}
