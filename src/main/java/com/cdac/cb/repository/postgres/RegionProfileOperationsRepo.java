/*
 * This process is not required at all.
 * Only regions are geographically present in our country.
 * */


package com.cdac.cb.repository.postgres;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.postgres.FetchCurrentActivationStatusDTO;
import com.cdac.cb.model.postgres.RegionMaster;
import com.cdac.cb.queries.ForcedAndEmergencyQueries;

@Repository
public interface RegionProfileOperationsRepo extends JpaRepository<RegionMaster, Integer>
{
	//Fetch current activation status of input region name
	@Query(value=ForcedAndEmergencyQueries.sqlFetchCurrentActivationStatusRegion, nativeQuery=true)
	FetchCurrentActivationStatusDTO fetchCurrentActivationStatusRegionRepo(@Param("region_id") int region_id);
	
	
	//Fetch activation status (hardcoded)
	
	//Create new Region
	/*@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlCreateNewRegion, nativeQuery=true)
	int createNewRegionRepo(@Param("region_name") String region_name, @Param("region_active_status")
	String region_active_status);
	
	//Show all Region Details
	@Query(value=ForcedAndEmergencyQueries.sqlShowAllRegionList, nativeQuery=true)
	List<RegionMaster> showAllRegionListRepo();
	
	//Select one region to be updated
	@Query(value=ForcedAndEmergencyQueries.sqlShowRegionDetailsToUpdate, nativeQuery=true)
	RegionMaster showRegionDetailsToUpdateRepo(@Param("region_id") int region_id);
	
	//Update region name
	@Transactional
	@Modifying
	@Query(value=ForcedAndEmergencyQueries.sqlUpdateRegion, nativeQuery=true)
	int updateRegionRepo(@Param("region_id") int region_id, @Param("region_name") String region_name);
	
	//Dropdown for select the Region
	@Query(value=ForcedAndEmergencyQueries.sqlRegionNameList, nativeQuery=true)
	List<GetOwnerUserRegionNameListDTO> regionNameListRepo();
	
	//Fetch activation status (hardcoded)
	 */
	
	//Update the Region activation status
	/*@Modifying
	@Transactional
	@Query(value=ForcedAndEmergencyQueries.sqlEnableOrDisableRegion, nativeQuery=true)
	int enableOrDisableRegionRepo(@Param("region_active_status") String region_active_status, @Param("region_id") int region_id);
	*/
}
