/*
 * This process is not required at all, because owners will be fetched from Oracle.
 * */


package com.cdac.cb.repository.postgres;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
/*import org.springframework.transaction.annotation.Transactional;

import com.cdac.cb.dto.postgres.FetchCurrentActivationStatusDTO;
import com.cdac.cb.dto.postgres.GetOwnerUserRegionNameListDTO;*/
import com.cdac.cb.model.postgres.OwnerDetails;
import com.cdac.cb.queries.ForcedAndEmergencyQueries;

@Repository
public interface OwnerProfileOperationsRepo extends JpaRepository<OwnerDetails, Integer>
{
	
	//Check if logged-in user has admin rights
	@Query(value=ForcedAndEmergencyQueries.sqlCheckLoginUserAdminRights, nativeQuery=true)
	List<String> checkLoginUserAdminRightsRepo(@Param("username") String username);
	
	//select the region from dropdown
	
	//insert the new owner profile
	/*@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlAddNewOwner, nativeQuery=true)
	public int addNewOwnerRepo(@Param("owner_name") String owner_name, @Param("region_id") int region_id,
	@Param("owner_active_status") String owner_active_status);
	
	//select the owner from dropdown
	@Query(value=ForcedAndEmergencyQueries.sqlFetchOwnerNameList, nativeQuery=true)
	List<GetOwnerUserRegionNameListDTO> fetchOwnerNameListRepo();
	
	//select the region from dropdown
	
	//Fetch selected owner details for update
	@Query(value=ForcedAndEmergencyQueries.sqlFetchOwnerToUpdate, nativeQuery=true)
	OwnerDetails fetchOwnerToUpdateRepo(@Param("owner_id") int owner_id);
	
	//update owner profile
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateOwnerDetails, nativeQuery=true)
	int updateOwnerDetailsRepo(@Param("owner_id") int owner_id, @Param("region_id") int region_id, @Param("owner_name") String
	owner_name);
	
	//Show all owner profile
	@Query(value=ForcedAndEmergencyQueries.sqlShowAllOwnerList, nativeQuery=true)
	List<OwnerDetails> showAllOwnerListRepo();
	
	//Dropdown - select the owner profile (not in use)
	@Query(value=ForcedAndEmergencyQueries.sqlShowOwnerList, nativeQuery=true)
	List<String> showOwnerListRepo();
	
	//Fetch activation status (hardcoded)
	
	//Fetch current activation status of input username
	@Query(value=ForcedAndEmergencyQueries.sqlFetchCurrentActivationStatusOwner, nativeQuery=true)
	FetchCurrentActivationStatusDTO fetchCurrentActivationStatusOwnerRepo(@Param("owner_id") int owner_id);
	
	//update the owner activation status
	@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlEnableOrDisableOwner, nativeQuery=true)
	int enableOrDisableOwnerRepo(@Param("owner_active_status") String owner_active_status, @Param("owner_id") int owner_id);
	*/
}
