package com.cdac.cb.service.postgres;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdac.cb.dto.postgres.FetchCurrentActivationStatusDTO;
import com.cdac.cb.dto.postgres.GetOperatorIdNameDTO;
import com.cdac.cb.dto.postgres.GetOwnerUserRegionNameListDTO;
import com.cdac.cb.dto.postgres.UpdateOperatorPasswordDTO;
import com.cdac.cb.dto.postgres.UpdateUserDTO;
import com.cdac.cb.dto.postgres.UserActivationStatusDTO;
import com.cdac.cb.jwt.service.UserService;
import com.cdac.cb.model.postgres.UserDetails;
import com.cdac.cb.repository.postgres.ApprovedOutageRepo;
import com.cdac.cb.repository.postgres.EmergencyOutageRepo;
import com.cdac.cb.repository.postgres.OwnerProfileOperationsRepo;
import com.cdac.cb.repository.postgres.RegionProfileOperationsRepo;
import com.cdac.cb.repository.postgres.UserProfileOperationsRepo;

@Service
public class UserProfileOperationsService 
{
	@Autowired
	UserProfileOperationsRepo userRepo;
	
	@Autowired
	OwnerProfileOperationsRepo opRepo;
	
	@Autowired
	RegionProfileOperationsRepo regionRepo;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private ApprovedOutageRepo approvedOutageRepo;
	
	@Autowired
	private EmergencyOutageRepo emergencyOutageRepo;
	
	//Update operator password
	
	public List<GetOperatorIdNameDTO> fetchOperatorNameList()
	{
		List<GetOperatorIdNameDTO> res=null;
		
		try
		{
			res=userRepo.fetchOperatorNameListRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchOperatorNameListRepo ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	public int updateOperatorPassword(UpdateOperatorPasswordDTO dto)
	{
		System.out.println("In service ... updateOperatorPassword");
		
		int rowsAffected=0;
		int user_id=dto.getUser_id();
		System.out.println("user_id: "+user_id);
		String user_name=dto.getUser_name();
		System.out.println("user_name: "+user_name);
		String password=dto.getPassword();
		System.out.println("password: "+password);
		String encodedPassword=userService.getEncodedPassword(password);
		System.out.println("encodedPassword: "+encodedPassword);
		
		try
		{
			System.out.println("Now updating into DB ...");
			rowsAffected=userRepo.updateOperatorNamePasswordRepo(user_name, encodedPassword, user_id);
			System.out.println("Update success ... password and username changed");
		}
		catch(Exception e)
		{
			System.out.println("Exception in updateOperatorPassword ...");
			e.printStackTrace();
		}
		
		return rowsAffected;
	}
	
	//select the region from dropdown
	public List<GetOwnerUserRegionNameListDTO> fetchRegionToAddUser()
	{
		List<GetOwnerUserRegionNameListDTO> res=null;
		
		try
		{
			res=userRepo.fetchRegionToAddUserRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchRegionToAddUser ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Fetch activation status (hardcoded) (not in use in FE)
	public List<String> fetchActivationStatus()
	{
		List<String> activationStatus=new ArrayList<>();
		
		activationStatus.add("Y");
		activationStatus.add("N");
		
		return activationStatus;
	}
	
	//insert new user record into user_details table
	/*public int addNewUser(AddNewUserDTO addnewUser, String username)
	{
		int rowsAffected=0;
		List<String> loginUserRoleList=null;
		
		loginUserRoleList=opRepo.checkLoginUserAdminRightsRepo(username);
		
		if(loginUserRoleList.contains("Admin"))
		{
			int region_id=addnewUser.getRegion_id();
			FetchCurrentActivationStatusDTO regionActive=regionRepo.fetchCurrentActivationStatusRegionRepo(region_id);
			
			if(regionActive.getActive_status().equalsIgnoreCase("Y"))
			{
				String user_name=addnewUser.getUser_name();
				String user_email_id=addnewUser.getUser_email_id();
				String user_first_name=addnewUser.getUser_first_name();
				String user_last_name=addnewUser.getUser_last_name();
				String user_phoneno=addnewUser.getUser_phoneno();
				String user_address=addnewUser.getUser_address();
				
				try
				{
					rowsAffected=userRepo.addNewUserRepo(user_name, user_email_id, user_first_name, user_last_name, region_id,
					user_phoneno, user_address, "I");
				}
				catch(Exception e)
				{
					System.out.println("Exception in addNewUser ...");
					e.printStackTrace();
				}
			}
			else
				System.out.println("Selected region is not active ...");
		}
		else
			System.out.println(username+" does not have admin rights ...");
		
		return rowsAffected;
	}*/
	
	//select user from dropdown list
	public List<GetOwnerUserRegionNameListDTO> fetchUserNamesToUpdate()
	{
		List<GetOwnerUserRegionNameListDTO> res=null;
		
		try
		{
			res=userRepo.fetchUserNamesToUpdate();
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchUserNamesToUpdate ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//to fetch all details about the user
	public UserDetails fetchDetailsOfSelectedUser(int user_id)
	{
		UserDetails res=null;
		
		try
		{
			res=userRepo.fetchDetailsOfSelectedUserRepo(user_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchDetailsOfSelectedUser ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//select the region from dropdown
	
	//update the user profile details
	public int updateSelectedUserDetails(UpdateUserDTO updateUser, String username)
	{
		int rowsAffected=0;
		List<String> loginUserRoleList=null;
		
		loginUserRoleList=opRepo.checkLoginUserAdminRightsRepo(username);
		
		if(loginUserRoleList.contains("Admin"))
		{
			int region_id=updateUser.getRegion_id();
			FetchCurrentActivationStatusDTO regionActive=regionRepo.fetchCurrentActivationStatusRegionRepo(region_id);
			
			if(regionActive.getActive_status().equalsIgnoreCase("Y"))
			{
				int user_id=updateUser.getUser_id();
				String user_email_id=updateUser.getUser_email_id();
				String user_first_name=updateUser.getUser_first_name();
				String user_last_name=updateUser.getUser_last_name();
				String user_phoneno=updateUser.getUser_phoneno();
				String user_address=updateUser.getUser_address();
				
				try
				{
					rowsAffected=userRepo.updateSelectedUserDetailsRepo(user_id, user_email_id, user_first_name,
					user_last_name, region_id, user_phoneno, user_address);
				}
				catch(Exception e)
				{
					System.out.println("Exception in updateSelectedUserDetails ...");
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
	
	//Show all user profile
	public List<UserDetails> showAllUserList()
	{
		List<UserDetails> res=null;
		
		try
		{
			res=userRepo.showAllUserListRepo();
		}
		catch(Exception e)
		{
			System.out.println("Exception in showAllUserList ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//select user from dropdown list
	
	//to fetch all details about the user
	
	//Fetch activation status (hardcoded)
	
	//Fetch current activation status of input username
	public FetchCurrentActivationStatusDTO fetchCurrentActivationStatus(int user_id)
	{
		FetchCurrentActivationStatusDTO activationStatus=null;
		
		try
		{
			activationStatus=userRepo.fetchCurrentActivationStatusRepo(user_id);
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetchCurrentActivationStatus ...");
			e.printStackTrace();
		}
		
		return activationStatus;
	}
	
	//update the User activation status
	public int enableOrDisableUser(UserActivationStatusDTO userActivationStatus, String username)
	{
		System.out.println("Service entry enableOrDisableUser ...");
		
		int rowsAffected=0, user_id=0;
		List<String> loginUserRoleList=null;
		String stUsername=null, user_active_status=null;
		
		System.out.println("Checking if login user has admin rights ...");
		System.out.println("Login username: "+username);
		loginUserRoleList=opRepo.checkLoginUserAdminRightsRepo(username);
		
		if(loginUserRoleList.contains("Admin"))
		{
			System.out.println("Admin rights available ...");
			
			user_active_status=userActivationStatus.getUser_active_status();
			//System.out.println("user_active_status: "+user_active_status);
			
			if("A".equals(user_active_status))
			{
				user_id=userActivationStatus.getUser_id();
				stUsername=emergencyOutageRepo.fetchUserNameForConsentDisplayRepo(user_id);
				
				System.out.println("user_active_status: "+user_active_status);
				System.out.println("user_id: "+user_id);
				System.out.println("stUsername: "+stUsername);
				
				try
				{
					//Enable the selected user
					System.out.println("Enabling the stUsername ...");
					rowsAffected=userRepo.enableOrDisableUserRepo(user_active_status, user_id);
					System.out.println(stUsername+" enabled successfully ...");
					
					//Reset the max. allowed login attempts to 5 
					System.out.println("Resetting login_attempt value for username "+stUsername);
					approvedOutageRepo.resetLoginAttemptAfterSuccessfulLogin(stUsername);
					System.out.println("successfully reset the login_attempt to 5");
				}
				catch(Exception e)
				{
					System.out.println("Exception in enableOrDisableUser ...");
					e.printStackTrace();
				}
			}
			else if("I".equals(user_active_status))
			{
				user_id=userActivationStatus.getUser_id();
				stUsername=emergencyOutageRepo.fetchUserNameForConsentDisplayRepo(user_id);
				
				System.out.println("user_active_status: "+user_active_status);
				System.out.println("user_id: "+user_id);
				System.out.println("stUsername: "+stUsername);
				
				try
				{
					//Enable the selected user
					System.out.println("Disabling the stUsername ...");
					rowsAffected=userRepo.enableOrDisableUserRepo(user_active_status, user_id);
					System.out.println(stUsername+" disabled successfully ...");
					
					//Reset the max. allowed login attempts to 0
					System.out.println("Resetting login_attempt value for username "+stUsername);
					userRepo.loginAttemptZeroRepo(stUsername);
					System.out.println("successfully reset the login_attempt to 0");
				}
				catch(Exception e)
				{
					System.out.println("Exception in enableOrDisableUser ...");
					e.printStackTrace();
				}
			}
			else
			{
				System.out.println("Invalid input ...");
				rowsAffected=0;
			}
		}
		else
		{
			System.out.println(username+" does not have admin rights ...");
			rowsAffected=0;
		}
		
		System.out.println("Service exit enableOrDisableUser ...");
		
		return rowsAffected;
	}
}
