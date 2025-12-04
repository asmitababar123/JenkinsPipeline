/*
 * This process is not required at all, because owners will be fetched from Oracle.
 * */


package com.cdac.cb.service.postgres;

//import java.util.List;

//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/*import com.cdac.cb.dto.postgres.AddNewOwnerDTO;
import com.cdac.cb.dto.postgres.FetchCurrentActivationStatusDTO;
import com.cdac.cb.dto.postgres.GetOwnerUserRegionNameListDTO;
import com.cdac.cb.dto.postgres.OwnerActivationStatusDTO;
import com.cdac.cb.dto.postgres.UpdateOwnerDetailsDTO;
import com.cdac.cb.model.postgres.OwnerDetails;
import com.cdac.cb.repository.postgres.OwnerProfileOperationsRepo;
import com.cdac.cb.repository.postgres.RegionProfileOperationsRepo;
import com.cdac.cb.repository.postgres.UserProfileOperationsRepo;*/

@Service
public class OwnerProfileOperationsService
{
	/*@Autowired
	OwnerProfileOperationsRepo opRepo;
	
	@Autowired
	UserProfileOperationsRepo userRepo;
	
	@Autowired
	RegionProfileOperationsRepo regionRepo;*/
	
	//select the region from dropdown
	
	//insert the new owner profile
	/*public int addNewOwner(AddNewOwnerDTO addNewOwner, String username)
	{
		int rowsAffected=0;
		List<String> loginUserRoleList=null;
		
		loginUserRoleList=opRepo.checkLoginUserAdminRightsRepo(username);
		
		if(loginUserRoleList.contains("Admin"))
		{
			String owner_name=addNewOwner.getOwner_name();
			int region_id=addNewOwner.getRegion_id();
			FetchCurrentActivationStatusDTO regionActive=regionRepo.fetchCurrentActivationStatusRegionRepo(region_id);
			
			if(regionActive.getActive_status().equalsIgnoreCase("Y"))
			{
				try
				{
					rowsAffected=opRepo.addNewOwnerRepo(owner_name, region_id, "N");
				}
				catch(Exception e)
				{
					System.out.println("Exception in addNewOwner ...");
					e.printStackTrace();
				}
			}
			else
				System.out.println("Selected region is not active ...");
		}
		else
			System.out.println(username+" does not have admin rights ...");
		
		return rowsAffected;
	}
	
	//select the owner from dropdown
	public List<GetOwnerUserRegionNameListDTO> fetchOwnerNameList()
	{
		List<GetOwnerUserRegionNameListDTO> res=null;
		
		try
		{
			res=opRepo.fetchOwnerNameListRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchOwnerNameList service.");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//select the region from dropdown
	
	//Fetch selected owner details for update
	public OwnerDetails fetchOwnerToUpdate(int owner_id)
	{
		OwnerDetails res=null;
		
		try
		{
			res=opRepo.fetchOwnerToUpdateRepo(owner_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchOwnerToUpdate service.");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//update owner profile
	public int updateOwnerDetails(UpdateOwnerDetailsDTO updateOwnerDetails, String username)
	{
		int rowsAffected=0;
		List<String> loginUserRoleList=null;
		
		loginUserRoleList=opRepo.checkLoginUserAdminRightsRepo(username);
		
		if(loginUserRoleList.contains("Admin"))
		{
			int owner_id=updateOwnerDetails.getOwner_id();
			int region_id=updateOwnerDetails.getRegion_id();
			String owner_name=updateOwnerDetails.getOwner_name();
			FetchCurrentActivationStatusDTO regionActive=regionRepo.fetchCurrentActivationStatusRegionRepo(region_id);
			
			if(regionActive.getActive_status().equalsIgnoreCase("Y"))
			{
				try
				{
					rowsAffected=opRepo.updateOwnerDetailsRepo(owner_id, region_id, owner_name);
				}
				catch(Exception e)
				{
					System.out.println("Exception in updateOwnerDetails ...");
					e.printStackTrace();
				}
			}
			else
				System.out.println("Selected region is not active ...");
		}
		else
			System.out.println(username+" does not have admin rights ...");
		
		return rowsAffected;
	}
	
	//Show all owner profile
	public List<OwnerDetails> showAllOwnerList()
	{
		List<OwnerDetails> res=null;
		
		try
		{
			res=opRepo.showAllOwnerListRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in showAllOwnerList ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Dropdown - select the owner profile
	public List<GetOwnerUserRegionNameListDTO> showOwnerList()
	{
		List<GetOwnerUserRegionNameListDTO> res=null;
		
		try
		{
			res=opRepo.fetchOwnerNameListRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in showOwnerList ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Fetch activation status (hardcoded)
	
	//Fetch current activation status of input username
	public FetchCurrentActivationStatusDTO fetchCurrentActivationStatusOwner(int owner_id)
	{
		FetchCurrentActivationStatusDTO activationStatus=null;
		
		try
		{
			activationStatus=opRepo.fetchCurrentActivationStatusOwnerRepo(owner_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchCurrentActivationStatusOwner ...");
			e.printStackTrace();
		}
		
		return activationStatus;
	}
	
	//update the owner activation status
	public int enableOrDisableOwner(OwnerActivationStatusDTO ownerActivationStatus, String username)
	{
		int rowsAffected=0;
		List<String> loginUserRoleList=null;
		
		loginUserRoleList=opRepo.checkLoginUserAdminRightsRepo(username);
		
		if(loginUserRoleList.contains("Admin"))
		{
			int owner_id=ownerActivationStatus.getOwner_id();
			String owner_active_status=ownerActivationStatus.getOwner_active_status();
			
			try
			{
				rowsAffected=opRepo.enableOrDisableOwnerRepo(owner_active_status, owner_id);
			}
			catch(Exception e)
			{
				System.out.println("Exception in enableOrDisableOwner ...");
				e.printStackTrace();
			}
		}
		else
			System.out.println(username+" does not have admin rights ...");
			
		return rowsAffected;
	}*/
}
