package com.cdac.cb.jwt.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.hibernate.cache.spi.support.RegionNameQualifier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.cdac.cb.dto.postgres.UserRoleSpecs;
import com.cdac.cb.jwt.Dao.RoleDao;
import com.cdac.cb.jwt.Dao.UserDao;
import com.cdac.cb.jwt.Dto.CodebookUserOracleOwnerMappingInput;
import com.cdac.cb.jwt.Dto.CodebookUserOracleRequesterMappingInput;
import com.cdac.cb.jwt.Dto.DisableSingleCodebookUserOracleOwnerMappingInput;
import com.cdac.cb.jwt.Dto.DisableSingleCodebookUserOracleRequesterMappingInput;
import com.cdac.cb.jwt.Dto.EnableSingleCodebookUserOracleOwnerMappingInput;
import com.cdac.cb.jwt.Dto.EnableSingleCodebookUserOracleRequesterMappingInput;
import com.cdac.cb.jwt.Dto.ExtractingAllOwnersDto;
import com.cdac.cb.jwt.Dto.ExtractingCodebookUserDto;
import com.cdac.cb.jwt.Dto.ExtractingOracleRequesterDto;
import com.cdac.cb.jwt.Dto.RegisterNewStakeholderDto;
import com.cdac.cb.jwt.Dto.ShowAllDisabledCodebookUserOracleOwnerMappingsDto;
import com.cdac.cb.jwt.Dto.ShowAllDisabledCodebookUserOracleRequesterMappingsDto;
import com.cdac.cb.jwt.Dto.ShowAllOwnersForCodebookUserDto;
import com.cdac.cb.jwt.Dto.ShowAllRequestersForCodebookUserDto;
import com.cdac.cb.jwt.Dto.ShowTheUserOwnerMappingResponseDto;
import com.cdac.cb.jwt.Dto.UpdateUserRoleDto;
import com.cdac.cb.jwt.Dto.UserOwnerSingleSet;
import com.cdac.cb.jwt.Dto.UserRequesterSingleSet;
import com.cdac.cb.jwt.entity.Role;
import com.cdac.cb.jwt.entity.User;
import com.cdac.cb.model.postgres.ApprovedOutageRequests;
import com.cdac.cb.repository.oracle.OracleRepo;

//import com.codebook.jwt.Dao.RoleDao;
//import com.codebook.jwt.Dao.UserDao;
//import com.codebook.jwt.entity.Role;
//import com.codebook.jwt.entity.User;


@Service
public class UserService {

	
	@Autowired
	private UserDao userDao;
	
	@Autowired
	private RoleDao roleDao;
	
	@Autowired
    private PasswordEncoder passwordEncoder;
	
	
	
	
	
	// Registering new Stakeholder
	// /registerNewStakeholder
	public boolean registerNewStakeholder(RegisterNewStakeholderDto registerNewStakeholderDto) {
		// TODO Auto-generated method stub
		
		// we have maintained user_active_status in two tables 
		// user_details(A/I) and jwt_user(Y/N)
		// hence while updating use user_active_status make sure to update both tables
		
		
		
		boolean status = true;
		System.out.println("Entered service layer .... /registerNewStakeholder");
		
		// NOTE : MAKE REGIONID MANDATORY input
		// becoz, if we make regionId as mandatory then we can remove the row in region_master with regionId =13
		
		// default values when no data is provided by user
		String userEmailId = "default@cdac.in";
		String regionName = registerNewStakeholderDto.getRegionName();
		int userRegionId = -1 ;
		String userPhoneNo = "default999";
		String userAddress = "default address";
		String userLastName = "default LastName";
		String userFirstName = "default FirstName";
		
		// Extracting RegionId      // start
		System.out.println("Extracting regionId from RegionName....");
		System.out.println("RegionName = "+regionName);
		try {
			
			userRegionId = roleDao.extractRegionIdFromRegionNameRepo(regionName);
			System.out.println("userRegionId = "+userRegionId);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("exception Occured while extracting userRegionId ... ");
			e.printStackTrace();
		}	
		 
		
		// Extracting RegionId      // end
		
		
		
		if(registerNewStakeholderDto.getEmail() == null ) registerNewStakeholderDto.setEmail(userEmailId);
		if(registerNewStakeholderDto.getRegionId() == null ) registerNewStakeholderDto.setRegionId(userRegionId);
		if(registerNewStakeholderDto.getPhoneNo() == null ) registerNewStakeholderDto.setPhoneNo(userPhoneNo);
		if(registerNewStakeholderDto.getAddress() == null ) registerNewStakeholderDto.setAddress(userAddress);
		if(registerNewStakeholderDto.getLastName() == null ) registerNewStakeholderDto.setLastName(userLastName);
		if(registerNewStakeholderDto.getFirstName() == null ) registerNewStakeholderDto.setFirstName(userFirstName);
		
		
		
		
		// insertion in 'user_details' table : start
		try {
			System.out.println("inserting in 'user_details' table");
			roleDao.insertInUserDetailsTable(registerNewStakeholderDto.getUsername(),
					registerNewStakeholderDto.getEmail(),
					registerNewStakeholderDto.getRegionId(),
					registerNewStakeholderDto.getPhoneNo(),
					registerNewStakeholderDto.getAddress(),
					registerNewStakeholderDto.getLastName(),
					registerNewStakeholderDto.getFirstName());
			System.out.println("Inserted Successfully... ");
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured while inserting  in 'user_details' table....  /registerNewStakeholder");
			e.printStackTrace();
			status = false;
		}
		int userId = roleDao.extractUserIdFromUserDetails(registerNewStakeholderDto.getUsername());
		System.out.println("user_id  = "+userId);
		// insertion in 'user_details' table : end
		
		
		
		
		
		
		//*********************************************************************************
		// Creating User Object to be inserted into 'jwt_user' but not inserting in this block 
		// insertion will be done later
		User user = new User();
		user.setUserName(registerNewStakeholderDto.getUsername());
		user.setUserPassword(getEncodedPassword(registerNewStakeholderDto.getPasssword()));
		//user.setUserPassword(registerNewStakeholderDto.getPasssword());//AVK
		System.out.println(registerNewStakeholderDto.getPasssword());
		
		Role role =null;
		Set<Role> roles = new HashSet<>();
		try {
			// extracting role object : start
			role = roleDao.roleObjectForRolenameRepo(registerNewStakeholderDto.getRole());
//			System.out.println("Role name extracted from query : "+role.getRoleName()+"  == "+role.getRoleDescription());
			
			roles.add(role);
//			System.out.println("  "+roles.toString());
			// extracting role object : end
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured while extracting role object from roleName....  /registerNewStakeholder");
			e.printStackTrace();
			status = false;
			
		}

		user.setRole(roles);
		user.setUserId(userId);
		user.setUser_active_status("Y");
		//*********************************************************************************
		
		
		
		
		
		//==================================================================================
		
		// insertion in "jwt_user" table   ...  start
		try {
			System.out.println("Inserting into 'jwt_user' "+ user.toString());
//			userDao.save(user);
			userDao.insertIntoUser(user.getUserName(),
					user.getUserPassword(),
					user.getUser_active_status(),
					user.getUserId());
			System.out.println("successfully inserted in 'jwt_user' ");
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured while inserting in 'jwt_user'");
			e.printStackTrace();
			status = false;


		}
		// insertion in "jwt_user" table   ...  end
		
		//==================================================================================
		
		
		
		
		
		
		

		
				
		// insertion in 'user_role' table
		int roleId = role.getRoleId();
		System.out.println("role_id = "+roleId);
		try {
			System.out.println("insertion in 'user_role' table .... ");
			roleDao.newInsertIntoUserRole(registerNewStakeholderDto.getUsername(),
					registerNewStakeholderDto.getRole(),
					roleId,
					userId);
			System.out.println("successfully inserted in 'user_role' ");
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured while inserting in 'user_role'");
			e.printStackTrace();
			status = false;

		}
		
		
		
		
		
		//*************************************************************************************************
		//*************************************************************************************************

		
		
		return status;
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	public User registerNewUser(User user) {
		
		 Role role = roleDao.findById("User").get();
	        Set<Role> userRoles = new HashSet<>();
	        userRoles.add(role);
	        user.setRole(userRoles);
	        //user.setUserPassword(getEncodedPassword(user.getUserPassword()));
	        user.setUserPassword(user.getUserPassword());//AVK

	        return userDao.save(user);
		
	}
	
	
	
	
	public void initRoleAndUser() {

        Role adminRole = new Role();
//        adminRole.setRoleName("Admin");
        adminRole.setRoleName("Admin");
        adminRole.setRoleDescription("Admin role");
        roleDao.save(adminRole);

        Role userRole = new Role();
        userRole.setRoleName("User");
        userRole.setRoleDescription("User Role");
        roleDao.save(userRole);

        User adminUser = new User();
//        adminUser.setUserName("admin123");
        adminUser.setUserName("admin123");
//        adminUser.setUserPassword("asdf");
        adminUser.setUserPassword(getEncodedPassword("admin@pass"));
//        adminUser.setUserFirstName("F-admin");
//        adminUser.setUserLastName("S-admin");
        Set<Role> roles = new HashSet<>();
        roles.add(adminRole);
        adminUser.setRole(roles);
        userDao.save(adminUser);

//        User user = new User();
//        user.setUserName("raj123");
////        user.setUserPassword("asdf");
//        user.setUserPassword(getEncodedPassword("raj@123"));
//        user.setUserFirstName("raj");
//        user.setUserLastName("sharma");
//        Set<Role> roles1 = new HashSet<>();
//        roles1.add(userRole);
//        user.setRole(roles1);
//        userDao.save(user);
    }
	
	
	
	public String getEncodedPassword(String password) {
        return passwordEncoder.encode(password);
    }

















	//3.1 - Show the user owner mapping
	// /showTheUserOwnerMapping
	public List<ShowTheUserOwnerMappingResponseDto> showTheUserOwnerMapping() {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer  : /showTheUserOwnerMapping");
		List<ShowTheUserOwnerMappingResponseDto> l = new ArrayList<>();
		
		try {
			l = roleDao.showTheUserOwnerMappingRepo();
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______  : /showTheUserOwnerMapping");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer  : /showTheUserOwnerMapping");

		
		return l;
	}

















	//3.2 - Create new user role mapping
	// /selectUser
	public List<String> selectUser() {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer  : /selectUser");
		List<String> l = new ArrayList<>();
		
		try {
			l = roleDao.selectUserRepo();
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______  : /selectUser");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer  : /selectUser");

		
		return l;
	}

















	//3.2 - Create new user role mapping
	// /selectRole
	public List<String> selectRole() {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer  : /selectRole");
		List<String> l = new ArrayList<>();
		
		try {
			l = roleDao.selectRoleRepo();
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______  : /selectRole");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer  : /selectRole");

		
		return l;
	}

















	//3.2 - Create new user role mapping
	// /allotingNewRole
	public boolean allotingNewRole(UserRoleSpecs userRoleSpecs) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer  : /allotingNewRole");
		boolean ifRoleCanBeAlloted = false;
		String roleAlreadyAlloted = null;
		String userName = userRoleSpecs.getUserName();
		String newRole = userRoleSpecs.getNewRole();
		System.out.println("username = "+userName+" roleName = "+newRole);
		boolean ifRoleAlloted = false;
		int userId = -1, roleId = -1;
		
		
		try {

			try {
				System.out.println("checking if role can be alloted");
				roleAlreadyAlloted = roleDao.checkIfRoleCanBeAllotedRepo(userName,newRole);
				System.out.println("extracted role  = "+roleAlreadyAlloted);
				if(roleAlreadyAlloted!=null)
					ifRoleCanBeAlloted = false;
				else
					ifRoleCanBeAlloted = true;
				
				System.out.println("ifRoleCanBeAlloted : "+ifRoleCanBeAlloted);
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured  while checking if new role can be alloted                    at Service Layer _______  : /allotingNewRole");
				e.printStackTrace();
			}
			
			
			try {
				
				// extracting userid from username 
				try {
					userId = roleDao.extractUserIDRepo(userName);
					System.out.println("extrcated userId = "+userId);
				} catch (Exception e) {
					// TODO: handle exception
					e.printStackTrace();
					System.out.println("exception while extracting userid");
				}
				
				//extracting  roleid from rolename 
				
				try {
					roleId = roleDao.extractRoleIDRepo(newRole);
					System.out.println("extrcated roleId = "+roleId);

				} catch (Exception e) {
					// TODO: handle exception
					e.printStackTrace();
					System.out.println("exception while extracting roleid");
				}
				
				
			} catch (Exception e) {
				// TODO: handle exception
				e.printStackTrace();
				System.out.println("exception while extracting userid, or roleId");
			}
			
			
			
			
			try {
				
				if(ifRoleCanBeAlloted == true) {
//					ifRoleAlloted = roleDao.ifRoleAllotedRepo(userName,newRole,userId,roleId);
					int rowsInserted = roleDao.ifRoleAllotedRepo(userName,newRole,userId,roleId);
					System.out.println(rowsInserted +" : Row(s) inserted");
					if(rowsInserted > 0) ifRoleAlloted = true;
					else ifRoleAlloted = false;
					

				}else {
					System.out.println("The selected user  ["+userName+"] already has the selected role ["+newRole+"]");
				}
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured  while inserting new role               at Service Layer _______  : /allotingNewRole");
				e.printStackTrace();
				ifRoleAlloted = false;
			}
			
			
			
			
			
			
			
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______  : /allotingNewRole");
			e.printStackTrace();
			
		}
		System.out.println("Exited Service layer  : /allotingNewRole");

		
		return ifRoleAlloted;
	}

















	//6.2 - Update the User Role
	// /updateUserRole
	public boolean updateUserRole(UpdateUserRoleDto updateUserRoleDto) {
		// TODO Auto-generated method stub
		
		String newRoleName = updateUserRoleDto.getNewRoleName();
		Integer userId = updateUserRoleDto.getUserId();
		Integer oldRoleId = updateUserRoleDto.getOldRoleId();
		Integer newRoleId = -1;
		boolean roleUpdateStatus = false;
		
		try {
			System.out.println("Extracting newRoleId from newRoleName = "+newRoleName);
			newRoleId = roleDao.extractRoleIDRepo(newRoleName);
			System.out.println("extrcated roleId = "+newRoleId);

		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			System.out.println("exception while extracting newRoleId at service layer : /updateUserRole");
		}
		
		
		try {
			System.out.println("Updating Role ...  ");
			roleUpdateStatus = roleDao.updateUserRoleRepo(newRoleId,newRoleName,userId,oldRoleId);
			System.out.println("Role updated successfully ...");
			roleUpdateStatus = true;
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			System.out.println("exception while extracting newRoleId at service layer : /updateUserRole");
			roleUpdateStatus = false;
		}
		
		
		
		
		
		
		
		return roleUpdateStatus;
	}

















	
	// Extracting CodeBook username and id
	// /extractingCodebookUser
	public List<ExtractingCodebookUserDto> extractingCodebookUser() {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer  : /extractingCodebookUser");
		List<ExtractingCodebookUserDto> l = new ArrayList<>();
		
		try {
			l = roleDao.extractingCodebookUserRepo();
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______  : /extractingCodebookUser");
			e.printStackTrace();
			
		}
		
		System.out.println("Exited Service layer  : /extractingCodebookUser");

		return l;
		
		
	}














	@Autowired
	OracleRepo oracleRepo;

	// Extracting Oracle Requester name and id
	// /extractingOracleRequester
	public List<ExtractingOracleRequesterDto> extractingOracleRequester() {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer  : /extractingOracleRequester");
		List<ExtractingOracleRequesterDto> l = new ArrayList<>();
		
		try {
			l = oracleRepo.extractingOracleRequesterRepo();
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______  : /extractingOracleRequester");
			e.printStackTrace();
			
		}
		
		System.out.println("Exited Service layer  : /extractingOracleRequester");

		return l;
	}

















	// creating codebook user - oracle requester mapping
	// /codebookUserOracleRequesterMapping
	public int codebookUserOracleRequesterMapping(
			CodebookUserOracleRequesterMappingInput codebookUserOracleRequesterMappingInput) {
		// TODO Auto-generated method stub
		
		System.out.println("Entered service layer ... : /codebookUserOracleRequesterMapping ");
		
		Integer codebookUserId = codebookUserOracleRequesterMappingInput.getCodebookUserId();
		String codebookUserName = codebookUserOracleRequesterMappingInput.getCodebookUserName();
		int rowsAffected = 0;
		
		List<UserRequesterSingleSet> listOfRequesters = codebookUserOracleRequesterMappingInput.getUserRequesterList();
		
		for(UserRequesterSingleSet userRequesterSingleSet : listOfRequesters) {
			
			Integer oracleRequesterId = userRequesterSingleSet.getOracleRequesterId();
			String oracleRequesterName = userRequesterSingleSet.getOracleRequesterName();
			
			
			try {
				// actual mapping insertion in user - requester mapping
				System.out.println("Inserting mapping ...");
				System.out.println(" codebookUserName ="+codebookUserName+" ,codebookUserId = "+codebookUserId+" , oracleRequesterId = "+oracleRequesterId+" , oracleRequesterName = "+oracleRequesterName);
				int rowsUpdated = roleDao.codebookUserOracleRequesterMapping(codebookUserId,codebookUserName,
																			oracleRequesterId, oracleRequesterName);
				rowsAffected +=rowsUpdated;
				System.out.println("Mapping for codebookUserName = "+codebookUserName+"  and oracleRequesterName = "+oracleRequesterName+" was successful...");
				
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at service layer : /codebookUserOracleRequesterMapping ,Something went wrong and mapping could not be done");
				System.out.println("for codebookUserName ="+codebookUserName+" ,codebookUserId = "+codebookUserId+" , oracleRequesterId = "+oracleRequesterId+" , oracleRequesterName = "+oracleRequesterName);
				e.printStackTrace();
			}
			
			
			
			
		}// for loop end
		
		System.out.println("Exited service layer ... : /codebookUserOracleRequesterMapping ");
		
		return rowsAffected;
	}

















	// Extracting All Owner name and id from Oracle
	// Query from WRLDC
	// /extractingAllOwners
	public List<ExtractingAllOwnersDto> extractingAllOwners() {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer  : /extractingAllOwners");
		List<ExtractingAllOwnersDto> l = new ArrayList<>();
		
		try {
			l = oracleRepo.extractingAllOwnersRepo();
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______  : /extractingAllOwners");
			e.printStackTrace();
			
		}
		
		System.out.println("Exited Service layer  : /extractingAllOwners");

		return l;
	}

















	// creating codebook user - oracle owner mapping
	// /codebookUserOracleOwnerMapping
	public int codebookUserOracleOwnerMapping(CodebookUserOracleOwnerMappingInput codebookUserOracleOwnerMappingInput) {
		// TODO Auto-generated method stub
		System.out.println("Entered service layer ... : /codebookUserOracleOwnerMapping ");
		
		Integer codebookUserId = codebookUserOracleOwnerMappingInput.getCodebookUserId();
		String codebookUserName = codebookUserOracleOwnerMappingInput.getCodebookUserName();
		int rowsAffected = 0;
		
		List<UserOwnerSingleSet> listOfOwners = codebookUserOracleOwnerMappingInput.getUserOwnerList();
		
		for(UserOwnerSingleSet userOwnerSingleSet : listOfOwners) {
			
			Integer oracleOwnerId = userOwnerSingleSet.getOracleOwnerId();
			String oracleOwnerName = userOwnerSingleSet.getOracleOwnerName();
			
			
			try {
				// actual mapping insertion in user - owner mapping
				System.out.println("Inserting mapping ...");
				System.out.println(" codebookUserName ="+codebookUserName+" ,codebookUserId = "+codebookUserId+" , oracleOwnerId = "+oracleOwnerId+" , oracleOwnerName = "+oracleOwnerName);
				int rowsUpdated = roleDao.codebookUserOracleOwnerMappingRepo(codebookUserId,codebookUserName,
																				oracleOwnerId, oracleOwnerName);
				rowsAffected +=rowsUpdated;
				System.out.println("Mapping for codebookUserName = "+codebookUserName+"  and oracleRequesterName = "+oracleOwnerName+" was sucessful...");
				
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at service layer : /codebookUserOracleOwnerMapping ,Something went wrong and mapping could not be done");
				System.out.println("for codebookUserName ="+codebookUserName+" ,codebookUserId = "+codebookUserId+" , oracleOwnerId = "+oracleOwnerId+" , oracleOwnerName = "+oracleOwnerName);
				e.printStackTrace();
			}
			
			
			
			
		}// for loop end
		
		System.out.println("Exited service layer ... : /codebookUserOracleOwnerMapping ");
		
		return rowsAffected;
	}

















	// show all [user - requester] mapping for particular user
	// showAllRequestersForCodebookUser
	public List<ShowAllRequestersForCodebookUserDto> showAllRequestersForCodebookUser(String codebookUserName) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer  : /showAllRequestersForCodebookUser");
		List<ShowAllRequestersForCodebookUserDto> l = new ArrayList<>();
		
		try {
			l = roleDao.showAllRequestersForCodebookUserRepo(codebookUserName);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______  : /showAllRequestersForCodebookUser");
			e.printStackTrace();
			
		}
		
		System.out.println("Exited Service layer  : /showAllRequestersForCodebookUser");

		return l;
	}

















	// disable [user - requester] mapping (soft delete)
	// /disableSingleCodebookUserOracleRequesterMapping
	public int disableSingleCodebookUserOracleRequesterMapping(DisableSingleCodebookUserOracleRequesterMappingInput disableSingleCodebookUserOracleRequesterMappingInput) {
		// TODO Auto-generated method stub
		
		System.out.println("Entered Service layer  : /disableSingleCodebookUserOracleRequesterMapping");
		Integer codebookUserId = disableSingleCodebookUserOracleRequesterMappingInput.getCodebookUserId();
		String codebookUserName = disableSingleCodebookUserOracleRequesterMappingInput.getCodebookUserName();
		Integer oracleRequesterId = disableSingleCodebookUserOracleRequesterMappingInput.getOracleRequesterId();
		String oracleRequesterName = disableSingleCodebookUserOracleRequesterMappingInput.getOracleRequesterName();
		
		int rowsAffected = -1;
		try {
			rowsAffected = roleDao.disableSingleCodebookUserOracleRequesterMappingRepo(codebookUserId,codebookUserName,oracleRequesterId,oracleRequesterName);
			System.out.println("mapping disabled between : codebookUserName = "+codebookUserName+" , oracleRequesterName = "+oracleRequesterName);

		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at : /disableSingleCodebookUserOracleRequesterMapping");
			e.printStackTrace();
		}
		
		
		System.out.println("Exited Service layer  : /disableSingleCodebookUserOracleRequesterMapping");
		return rowsAffected;
	}

















	// show all [user - owner] mapping for particular user
	// /showAllOwnersForCodebookUser
	public List<ShowAllOwnersForCodebookUserDto> showAllOwnersForCodebookUser(String codebookUserName) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer  : /showAllOwnersForCodebookUser");
		List<ShowAllOwnersForCodebookUserDto> l = new ArrayList<>();
		
		try {
			l = roleDao.showAllOwnersForCodebookUserRepo(codebookUserName);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______  : /showAllOwnersForCodebookUser");
			e.printStackTrace();
			
		}
		
		System.out.println("Exited Service layer  : /showAllOwnersForCodebookUser");

		return l;
	}

















	// disable [user - owner] mapping (soft delete)
	// /disableSingleCodebookUserOracleOwnerMapping
	public int disableSingleCodebookUserOracleOwnerMapping(
			DisableSingleCodebookUserOracleOwnerMappingInput disableSingleCodebookUserOracleOwnerMappingInput) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer  : /disableSingleCodebookUserOracleOwnerMapping");
		Integer codebookUserId = disableSingleCodebookUserOracleOwnerMappingInput.getCodebookUserId();
		String codebookUserName = disableSingleCodebookUserOracleOwnerMappingInput.getCodebookUserName();
		Integer oracleOwnerId = disableSingleCodebookUserOracleOwnerMappingInput.getOracleOwnerId();
		String oracleOwnerName = disableSingleCodebookUserOracleOwnerMappingInput.getOracleOwnerName();
		
		int rowsAffected = -1;
		try {
			rowsAffected = roleDao.disableSingleCodebookUserOracleOwnerMappingRepo(codebookUserId,codebookUserName,oracleOwnerId,oracleOwnerName);
			System.out.println("mapping disabled between : codebookUserName = "+codebookUserName+" , oracleOwnerName = "+oracleOwnerName);

		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at : /disableSingleCodebookUserOracleOwnerMapping");
			e.printStackTrace();
		}
		
		
		System.out.println("Exited Service layer  : /disableSingleCodebookUserOracleOwnerMapping");
		return rowsAffected;
	}

















	// enable [user - requester] mapping 
	// /enableSingleCodebookUserOracleRequesterMapping
	public int enableSingleCodebookUserOracleRequesterMapping(
			EnableSingleCodebookUserOracleRequesterMappingInput enableSingleCodebookUserOracleRequesterMappingInput) {
		// TODO Auto-generated method stub
		
		System.out.println("Entered Service layer  : /enableSingleCodebookUserOracleRequesterMapping");
		Integer codebookUserId = enableSingleCodebookUserOracleRequesterMappingInput.getCodebookUserId();
		String codebookUserName = enableSingleCodebookUserOracleRequesterMappingInput.getCodebookUserName();
		Integer oracleRequesterId = enableSingleCodebookUserOracleRequesterMappingInput.getOracleRequesterId();
		String oracleRequesterName = enableSingleCodebookUserOracleRequesterMappingInput.getOracleRequesterName();
		
		int rowsAffected = -1;
		try {
			rowsAffected = roleDao.enableSingleCodebookUserOracleRequesterMappingRepo(codebookUserId,codebookUserName,oracleRequesterId,oracleRequesterName);
			System.out.println("mapping enabled between : codebookUserName = "+codebookUserName+" , oracleRequesterName = "+oracleRequesterName);

		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at : /enableSingleCodebookUserOracleRequesterMapping");
			e.printStackTrace();
		}
		
		
		System.out.println("Exited Service layer  : /enableSingleCodebookUserOracleRequesterMapping");
		return rowsAffected;
	}

















	// enable [user - Owner] mapping 
	// /enableSingleCodebookUserOracleOwnerMapping
	public int enableSingleCodebookUserOracleOwnerMapping(
			EnableSingleCodebookUserOracleOwnerMappingInput enableSingleCodebookUserOracleOwnerMappingInput) {
		// TODO Auto-generated method stub
		
		System.out.println("Entered Service layer  : /enableSingleCodebookUserOracleOwnerMapping");
		Integer codebookUserId = enableSingleCodebookUserOracleOwnerMappingInput.getCodebookUserId();
		String codebookUserName = enableSingleCodebookUserOracleOwnerMappingInput.getCodebookUserName();
		Integer oracleOwnerId = enableSingleCodebookUserOracleOwnerMappingInput.getOracleOwnerId();
		String oracleOwnerName = enableSingleCodebookUserOracleOwnerMappingInput.getOracleOwnerName();
		
		int rowsAffected = -1;
		try {
			rowsAffected = roleDao.enableSingleCodebookUserOracleOwnerMappingRepo(codebookUserId,codebookUserName,oracleOwnerId,oracleOwnerName);
			System.out.println("mapping enabled between : codebookUserName = "+codebookUserName+" , oracleOwnerName = "+oracleOwnerName);

		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at : /enableSingleCodebookUserOracleOwnerMapping");
			e.printStackTrace();
		}
		
		
		System.out.println("Exited Service layer  : /enableSingleCodebookUserOracleOwnerMapping");
		return rowsAffected;
	}

















	// show all disabled [ codebook user - oracle requester] mappings
	// /showAllDisabledCodebookUserOracleRequesterMappings
	public List<ShowAllDisabledCodebookUserOracleRequesterMappingsDto> showAllDisabledCodebookUserOracleRequesterMappings(
			String codebookUserName) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer  : /showAllDisabledCodebookUserOracleRequesterMappings");
		List<ShowAllDisabledCodebookUserOracleRequesterMappingsDto> l = new ArrayList<>();
		
		try {
			l = roleDao.showAllDisabledCodebookUserOracleRequesterMappingsRepo(codebookUserName);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______  : /showAllDisabledCodebookUserOracleRequesterMappings");
			e.printStackTrace();
			
		}
		
		System.out.println("Exited Service layer  : /showAllDisabledCodebookUserOracleRequesterMappings");

		return l;
	}

















	// show all disabled [ codebook user - oracle Owner] mappings
	// /showAllDisabledCodebookUserOracleOwnerMappings
	public List<ShowAllDisabledCodebookUserOracleOwnerMappingsDto> showAllDisabledCodebookUserOracleOwnerMappings(
			String codebookUserName) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer  : /showAllDisabledCodebookUserOracleOwnerMappings");
		List<ShowAllDisabledCodebookUserOracleOwnerMappingsDto> l = new ArrayList<>();
		
		try {
			l = roleDao.showAllDisabledCodebookUserOracleOwnerMappingsRepo(codebookUserName);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______  : /showAllDisabledCodebookUserOracleOwnerMappings");
			e.printStackTrace();
			
		}
		
		System.out.println("Exited Service layer  : /showAllDisabledCodebookUserOracleOwnerMappings");

		return l;
	}






















	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
