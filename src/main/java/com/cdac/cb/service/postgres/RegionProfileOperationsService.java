/*
 * This process is not required at all.
 * Only regions are geographically present in our country.
 * */


package com.cdac.cb.service.postgres;

import org.springframework.stereotype.Service;

/*import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.cdac.cb.dto.postgres.CreateNewRegionDTO;
import com.cdac.cb.dto.postgres.FetchCurrentActivationStatusDTO;
import com.cdac.cb.dto.postgres.GetOwnerUserRegionNameListDTO;
import com.cdac.cb.dto.postgres.RegionActivationStatusDTO;
import com.cdac.cb.dto.postgres.UpdateRegionDTO;
import com.cdac.cb.model.postgres.RegionMaster;
import com.cdac.cb.repository.postgres.RegionProfileOperationsRepo;*/

@Service
public class RegionProfileOperationsService
{
	/*@Autowired
	RegionProfileOperationsRepo regionRepo;
	
	//Fetch activation status (hardcoded)
	
	//Create new Region
	public int createNewRegion(CreateNewRegionDTO createNewRegion)
	{
		int rowsAffected=0;
		String region_name=createNewRegion.getRegion_name();
		
		try
		{
			rowsAffected=regionRepo.createNewRegionRepo(region_name, "N");
		}
		catch(Exception e)
		{
			System.out.println("Exception in createNewRegion ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Show all Region Details
	public List<RegionMaster> showAllRegionList()
	{
		List<RegionMaster> res=null;
		
		try
		{
			res=regionRepo.showAllRegionListRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in showAllRegionList ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Select one region to be updated
	public RegionMaster showRegionDetailsToUpdate(int region_id)
	{
		RegionMaster res=null;
		
		try
		{
			res=regionRepo.showRegionDetailsToUpdateRepo(region_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in showRegionDetailsToUpdate ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Update region name
	public int updateRegion(UpdateRegionDTO updateRegion)
	{
		int rowsAffected=0;
		int region_id=updateRegion.getRegion_id();
		String region_name=updateRegion.getRegion_name();
		
		try
		{
			rowsAffected=regionRepo.updateRegionRepo(region_id, region_name);
		}
		catch(Exception e)
		{
			System.out.println("Exception in updateRegion ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//Dropdown for select the Region
	public List<GetOwnerUserRegionNameListDTO> regionNameList()
	{
		List<GetOwnerUserRegionNameListDTO> res=null;
		
		try
		{
			res=regionRepo.regionNameListRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in regionNameList ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Fetch activation status (hardcoded)
	
	//Fetch current activation status of input region name
	public FetchCurrentActivationStatusDTO fetchCurrentActivationStatusRegion(int region_id)
	{
		FetchCurrentActivationStatusDTO activationStatus=null;
		
		try
		{
			activationStatus=regionRepo.fetchCurrentActivationStatusRegionRepo(region_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception fetchCurrentActivationStatusRegion ...");
			e.printStackTrace();
		}
		
		return activationStatus;
	}
	
	//Update the Region activation status
	public int enableOrDisableRegion(RegionActivationStatusDTO regionActivation)
	{
		int rowsAffected=0;
		String region_active_status=regionActivation.getRegion_active_status();
		int region_id=regionActivation.getRegion_id();
		
		try
		{
			rowsAffected=regionRepo.enableOrDisableRegionRepo(region_active_status, region_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in enableOrDisableRegion ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}*/
}
