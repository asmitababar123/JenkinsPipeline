package com.cdac.cb.jwt.Dao;



import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.cb.jwt.Dto.ExtractingCodebookUserDto;
import com.cdac.cb.jwt.Dto.ShowAllDisabledCodebookUserOracleOwnerMappingsDto;
import com.cdac.cb.jwt.Dto.ShowAllDisabledCodebookUserOracleRequesterMappingsDto;
import com.cdac.cb.jwt.Dto.ShowAllOwnersForCodebookUserDto;
import com.cdac.cb.jwt.Dto.ShowAllRequestersForCodebookUserDto;
import com.cdac.cb.jwt.Dto.ShowTheUserOwnerMappingResponseDto;
import com.cdac.cb.jwt.entity.Role;




public interface RoleDao extends JpaRepository<Role, String> {
	
	
	
	// Extracting regionId from regionName
	@Query(value = "select region_id   from gridindia.region_master rm \r\n"
			+ "	where region_name  =:username", nativeQuery = true)
	int extractRegionIdFromRegionNameRepo(@Param("username") String username);
	
	
	
	// Registering new Stakeholder
	// /registerNewStakeholder
	// insertion in 'user_details' table
	@Modifying
	@Transactional
	@Query(value = "INSERT INTO gridindia.user_details\r\n"
			+ "( user_name, user_email_id, region_id, user_phoneno, user_address, user_last_name, user_first_name, last_modified_time,user_active_status)\r\n"
			+ "VALUES( :username, :userEmailId, :userRegionId, :userPhoneNo, :userAddress, :userLastName, :userFirstName, CURRENT_TIMESTAMP, 'A')", nativeQuery = true)
	void insertInUserDetailsTable(@Param("username")String username,
			@Param("userEmailId") String userEmailId,
			@Param("userRegionId") Integer userRegionId,
			@Param("userPhoneNo") String userPhoneNo,
			@Param("userAddress") String userAddress,
			@Param("userLastName") String userLastName,
			@Param("userFirstName") String userFirstName);
	
	
	
	
	
	// Registering new Stakeholder
	// /registerNewStakeholder
	// extracting user_id from user_details
	@Query(value = "select user_id  from gridindia.user_details ud\r\n"
			+ "				where user_name =:username", nativeQuery = true)
	int extractUserIdFromUserDetails(@Param("username") String username);
	
	
	
	
	
	
	// Registering new Stakeholder
	// /registerNewStakeholder
	// getting Role object from roleName
	@Query(value = "select * from gridindia.jwt_role\r\n"
			+ "where rolename =:role", nativeQuery = true)
	Role roleObjectForRolenameRepo(@Param("role") String role);




	// Registering new Stakeholder
	// /registerNewStakeholder
	// inserting data into 'user_role' table
	@Modifying
	@Transactional
	@Query(value = "INSERT INTO gridindia.user_role\r\n"
			+ "(userid, roleid, role_id, user_id)\r\n"
			+ "VALUES(:username, :role, :roleId, :userId)", nativeQuery = true)
	void newInsertIntoUserRole(@Param("username")String username,
			@Param("role") String role,
			@Param("roleId") int roleId,
			@Param("userId") int userId);



	
	
	//3.1 - Show the user owner mapping
	// /showTheUserOwnerMapping
	@Query(value = "select uom.user_id, uom.owner_id, ud.user_name, od.owner_name  from gridindia.user_owner_mapping uom \r\n"
			+ "join gridindia.user_details ud on uom.user_id = ud.user_id \r\n"
			+ "join gridindia.owner_details od on od.owner_id = uom.owner_id", nativeQuery = true)
	List<ShowTheUserOwnerMappingResponseDto> showTheUserOwnerMappingRepo();


	
	
	//3.2 - Create new user role mapping
	// /selectUser
	@Query(value = "select user_name  from gridindia.user_details ud ", nativeQuery = true)
	List<String> selectUserRepo();



	//3.2 - Create new user role mapping
	// /selectRole
	@Query(value = "select rolename  from gridindia.jwt_role jr  ", nativeQuery = true)
	List<String> selectRoleRepo();


	//3.2 - Create new user role mapping
	// /allotingNewRole
	@Query(value = "select roleid  from gridindia.user_role ur \r\n"
			+ "where userid =:userName\r\n"
			+ "and roleid =:roleName", nativeQuery = true)
	String checkIfRoleCanBeAllotedRepo(@Param("userName") String userName,
										@Param("roleName") String roleName);


	//3.2 - Create new user role mapping
	// /allotingNewRole
	@Modifying
	@Transactional
	@Query(value = "insert into gridindia.user_role(userid, roleid, user_id,role_id) values (:userName, :newRole, :userId, :roleId)", nativeQuery = true)
	int ifRoleAllotedRepo(@Param("userName")String userName,@Param("newRole") String newRole,
								@Param("userId")int userId,@Param("roleId") int roleId);


	//3.2 - Create new user role mapping
	// /allotingNewRole
	@Query(value = "select user_id  from gridindia.user_details ud \r\n"
			+ "where user_name =:userName", nativeQuery = true)
	int extractUserIDRepo(@Param("userName")String userName);


	//3.2 - Create new user role mapping
	// /allotingNewRole
	@Query(value = "select role_id  from gridindia.jwt_role jr \r\n"
			+ "where rolename =:newRole ", nativeQuery = true)
	int extractRoleIDRepo(@Param("newRole")String newRole);



	
	//6.2 - Update the User Role
	// /updateUserRole
	@Modifying
	@Transactional
	@Query(value = "update gridindia.user_role\r\n"
			+ "set role_id = :newRoleId,\r\n"
			+ "roleid = :newRoleName,\r\n"
			+ "last_modified_time = current_timestamp\r\n"
			+ "where user_id = :userId\r\n"
			+ "and role_id = :oldRoleId", nativeQuery = true)
	boolean updateUserRoleRepo(@Param("newRole") Integer newRoleId,
								@Param("newRoleName")String newRoleName,
								@Param("userId")Integer userId,
								@Param("oldRoleId")Integer oldRoleId);



	
	// Extracting CodeBook username and id
	// /extractingCodebookUser
	@Query(value = "select user_id , user_name  \r\n"
			+ "from gridindia.user_details ud\r\n"
			+ "order by user_name", nativeQuery = true)
	List<ExtractingCodebookUserDto> extractingCodebookUserRepo();


	
	
	
	
	// creating codebook user - oracle requester mapping
	// /codebookUserOracleRequesterMapping
	@Modifying
	@Transactional
	@Query(value = "INSERT INTO gridindia.cb_requester_user_mapping (cb_user_id, cb_user_name,\r\n"
			+ "oracle_requester_id, oracle_requester_name, is_active)\r\n"
			+ "VALUES\r\n"
			+ "(:codebookUserId, :codebookUserName,\r\n"
			+ ":oracleRequesterId, :oracleRequesterName,'Y')", nativeQuery = true)
	int codebookUserOracleRequesterMapping(@Param("codebookUserId") Integer codebookUserId,
											@Param("codebookUserName") String codebookUserName,
											@Param("oracleRequesterId") Integer oracleRequesterId,
											@Param("oracleRequesterName") String oracleRequesterName);



	
	
	
	// creating codebook user - oracle owner mapping
	// /codebookUserOracleOwnerMapping
	@Modifying
	@Transactional
	@Query(value = "INSERT INTO gridindia.cb_owner_user_mapping (cb_user_id, cb_user_name,\r\n"
			+ "cb_owner_id, cb_owner_name, is_active)\r\n"
			+ "VALUES\r\n"
			+ "(:codebookUserId, :codebookUserName,\r\n"
			+ ":oracleOwnerId, :oracleOwnerName,'Y')", nativeQuery = true)
	int codebookUserOracleOwnerMappingRepo(@Param("codebookUserId") Integer codebookUserId,
											@Param("codebookUserName") String codebookUserName,
											@Param("oracleOwnerId") Integer oracleOwnerId,
											@Param("oracleOwnerName") String oracleOwnerName);



	
	// disable [user - requester] mapping (soft delete)
	// /disableSingleCodebookUserOracleRequesterMapping
	@Modifying
	@Transactional
	@Query(value = "update gridindia.cb_requester_user_mapping\r\n"
			+ "set is_active = 'N'\r\n"
			+ "where  cb_user_name = :codebookUserName\r\n"
			+ "and oracle_requester_name = :oracleRequesterName\r\n"
			+ "and cb_user_id = :codebookUserId\r\n"
			+ "and oracle_requester_id = :oracleRequesterId\r\n"
			+ "and is_active = 'Y'", nativeQuery = true)
	int disableSingleCodebookUserOracleRequesterMappingRepo(@Param("codebookUserId") Integer codebookUserId,
															@Param("codebookUserName") String codebookUserName,
															@Param("oracleRequesterId") Integer oracleRequesterId,
															@Param("oracleRequesterName") String oracleRequesterName);



	

	
	// show all [user - requester] mapping for particular user
	// showAllRequestersForCodebookUser
	@Query(value="select \r\n"
			+ "cb_user_id,\r\n"
			+ "cb_user_name,\r\n"
			+ "oracle_requester_id,\r\n"
			+ "oracle_requester_name,\r\n"
			+ "is_active \r\n"
			+ "from gridindia.cb_requester_user_mapping crum \r\n"
			+ "where cb_user_name = :codebookUserName\r\n"
			+ "and is_active = 'Y'", nativeQuery=true)
	List<ShowAllRequestersForCodebookUserDto> showAllRequestersForCodebookUserRepo(@Param("codebookUserName") String codebookUserName);


	
	
	// show all [user - owner] mapping for particular user
	// /showAllOwnersForCodebookUser
	@Query(value="select \r\n"
			+ "cb_user_id,\r\n"
			+ "cb_user_name,\r\n"
			+ "cb_owner_id ,\r\n"
			+ "cb_owner_name,\r\n"
			+ "is_active \r\n"
			+ "from gridindia.cb_owner_user_mapping crum \r\n"
			+ "where cb_user_name = :codebookUserName\r\n"
			+ "and is_active = 'Y'", nativeQuery=true)
	List<ShowAllOwnersForCodebookUserDto> showAllOwnersForCodebookUserRepo(@Param("codebookUserName") String codebookUserName);



	
	
	
	
	// disable [user - owner] mapping (soft delete)
	// /disableSingleCodebookUserOracleOwnerMapping
	@Modifying
	@Transactional
	@Query(value = "update gridindia.cb_owner_user_mapping\r\n"
			+ "set is_active = 'N'\r\n"
			+ "where  cb_user_name = :codebookUserName\r\n"
			+ "and cb_owner_name = :oracleOwnerName\r\n"
			+ "and cb_user_id = :codebookUserId\r\n"
			+ "and cb_owner_id = :oracleOwnerId\r\n"
			+ "and is_active = 'Y'", nativeQuery = true)
	int disableSingleCodebookUserOracleOwnerMappingRepo(@Param("codebookUserId") Integer codebookUserId,
														@Param("codebookUserName") String codebookUserName,
														@Param("oracleOwnerId") Integer oracleOwnerId,
														@Param("oracleOwnerName") String oracleOwnerName);



	
	// enable [user - requester] mapping 
	// /enableSingleCodebookUserOracleRequesterMapping
	@Modifying
	@Transactional
	@Query(value = "UPDATE gridindia.cb_requester_user_mapping\r\n"
			+ "set is_active = 'Y'\r\n"
			+ "where cb_user_id = :codebookUserId \r\n"
			+ "and cb_user_name = :codebookUserName \r\n"
			+ "and oracle_requester_id =  :oracleRequesterId\r\n"
			+ "and oracle_requester_name = :oracleRequesterName \r\n"
			+ "and is_active = 'N'", nativeQuery = true)
	int enableSingleCodebookUserOracleRequesterMappingRepo(@Param("codebookUserId") Integer codebookUserId,
															@Param("codebookUserName") String codebookUserName,
															@Param("oracleRequesterId") Integer oracleRequesterId,
															@Param("oracleRequesterName") String oracleRequesterName);


	// enable [user - Owner] mapping 
	// /enableSingleCodebookUserOracleOwnerMapping
	@Modifying
	@Transactional
	@Query(value = "UPDATE gridindia.cb_owner_user_mapping\r\n"
			+ "set is_active = 'Y'\r\n"
			+ "where cb_user_id = :codebookUserId \r\n"
			+ "and cb_user_name = :codebookUserName \r\n"
			+ "and cb_owner_id =  :oracleOwnerId\r\n"
			+ "and cb_owner_name = :oracleOwnerName \r\n"
			+ "and is_active = 'N'", nativeQuery = true)
	int enableSingleCodebookUserOracleOwnerMappingRepo(@Param("codebookUserId") Integer codebookUserId,
														@Param("codebookUserName") String codebookUserName,
														@Param("oracleOwnerId") Integer oracleOwnerId,
														@Param("oracleOwnerName") String oracleOwnerName);



	
	
	// show all disabled [ codebook user - oracle requester] mappings
	// /showAllDisabledCodebookUserOracleRequesterMappings
	@Query(value = "select \r\n"
			+ "cb_user_id,\r\n"
			+ "cb_user_name,\r\n"
			+ "oracle_requester_id,\r\n"
			+ "oracle_requester_name \r\n"
			+ "from gridindia.cb_requester_user_mapping crum \r\n"
			+ "where cb_user_name = :codebookUserName\r\n"
			+ "and is_active = 'N'", nativeQuery = true)
	List<ShowAllDisabledCodebookUserOracleRequesterMappingsDto> showAllDisabledCodebookUserOracleRequesterMappingsRepo(
			@Param("codebookUserName")  String codebookUserName);



	
	
	// show all disabled [ codebook user - oracle Owner] mappings
	// /showAllDisabledCodebookUserOracleOwnerMappings
	@Query(value = "select \r\n"
			+ "cb_user_id,\r\n"
			+ "cb_user_name,\r\n"
			+ "cb_owner_id ,\r\n"
			+ "cb_owner_name \r\n"
			+ "from gridindia.cb_owner_user_mapping coum  \r\n"
			+ "where cb_user_name = :codebookUserName\r\n"
			+ "and is_active = 'N'", nativeQuery = true)
	List<ShowAllDisabledCodebookUserOracleOwnerMappingsDto> showAllDisabledCodebookUserOracleOwnerMappingsRepo(
			@Param("codebookUserName")   String codebookUserName);
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	

	
	
	
	
	
	
	
}


