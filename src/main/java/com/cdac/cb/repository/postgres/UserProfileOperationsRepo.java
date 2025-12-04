package com.cdac.cb.repository.postgres;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.cb.dto.postgres.FetchCurrentActivationStatusDTO;
import com.cdac.cb.dto.postgres.GetOperatorIdNameDTO;
import com.cdac.cb.dto.postgres.GetOwnerUserRegionNameListDTO;
import com.cdac.cb.model.postgres.UserDetails;
import com.cdac.cb.queries.ForcedAndEmergencyQueries;

@Repository
public interface UserProfileOperationsRepo extends JpaRepository<UserDetails, Integer>
{
	//Update operator password
	
	@Query(value=ForcedAndEmergencyQueries.sqlFetchOperatorNameList, nativeQuery=true)
	List<GetOperatorIdNameDTO> fetchOperatorNameListRepo();
	
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateOperatorNamePassword, nativeQuery=true)
	int updateOperatorNamePasswordRepo(@Param("username") String opName, @Param("userpassword") String encodedPassword,
			@Param("user_id") int user_id);
	
	//select the region from dropdown
	@Query(value=ForcedAndEmergencyQueries.sqlFetchRegionToAddUser, nativeQuery=true)
	List<GetOwnerUserRegionNameListDTO> fetchRegionToAddUserRepo();
	
	//Fetch activation status (hardcoded)
	
	//Fetch region ID from region name
	@Query(value=ForcedAndEmergencyQueries.sqlFetchRegionIdFromName, nativeQuery=true)
	int fetchRegionIdFromRegionName(@Param("region_name") String region_name);
	
	//insert new user record into user_details table
	/*@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlAddNewUser, nativeQuery=true)
	int addNewUserRepo(@Param("user_name") String user_name, @Param("user_email_id") String user_email_id,
	@Param("user_first_name") String user_first_name, @Param("user_last_name") String user_last_name, @Param("region_id")
	int region_id, @Param("user_phoneno") String user_phoneno, @Param("user_address") String user_address,
	@Param("user_active_status") String user_active_status);*/
	
	//select user from dropdown list
	@Query(value=ForcedAndEmergencyQueries.sqlFetchUserNamesToUpdate, nativeQuery=true)
	List<GetOwnerUserRegionNameListDTO> fetchUserNamesToUpdate();
	
	//to fetch all details about the user
	@Query(value=ForcedAndEmergencyQueries.sqlFetchDetailsOfSelectedUser, nativeQuery=true)
	UserDetails fetchDetailsOfSelectedUserRepo(@Param("user_id") int user_id);
	
	//select the region from dropdown
	
	//fetch region name as per selected user name
	@Query(value=ForcedAndEmergencyQueries.sqlFetchRegionOfSelectedUser, nativeQuery=true)
	String fetchRegionOfSelectedUserRepo(@Param("user_id") int user_id);
	
	//update the user profile details
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateSelectedUserDetails, nativeQuery=true)
	int updateSelectedUserDetailsRepo(@Param("user_id") int user_id, @Param("user_email_id") String user_email_id,
	@Param("user_first_name") String user_first_name, @Param("user_last_name") String user_last_name, @Param("region_id")
	int region_id, @Param("user_phoneno") String user_phoneno, @Param("user_address") String user_address);
	
	//Show all user profile
	@Query(value=ForcedAndEmergencyQueries.sqlShowAllUserList, nativeQuery=true)
	List<UserDetails> showAllUserListRepo();
	
	//select user from dropdown list
	
	//to fetch all details about the user
	
	//Fetch activation status (hardcoded)
	
	//Fetch current activation status of input username
	@Query(value=ForcedAndEmergencyQueries.sqlFetchCurrentActivationStatus, nativeQuery=true)
	FetchCurrentActivationStatusDTO fetchCurrentActivationStatusRepo(@Param("user_id") int user_id);
	
	//update the User activation status
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlEnableOrDisableUser, nativeQuery=true)
	int enableOrDisableUserRepo(@Param("user_active_status") String user_active_status, @Param("user_id") int user_id);
	
	//Set login attempts after disabling user
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlLoginAttemptZero, nativeQuery=true)
	int loginAttemptZeroRepo(@Param("user_name") String user_name);
}
