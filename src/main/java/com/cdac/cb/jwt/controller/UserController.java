package com.cdac.cb.jwt.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.cb.dto.postgres.AddNewUserDTO;
import com.cdac.cb.dto.postgres.FetchDetailsOfSelectedUserDTO;
import com.cdac.cb.dto.postgres.UpdateUserDTO;
import com.cdac.cb.dto.postgres.UserActivationStatusDTO;
import com.cdac.cb.dto.postgres.UserRoleSpecs;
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
import com.cdac.cb.jwt.entity.User;
import com.cdac.cb.jwt.service.UserService;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.service.postgres.UserProfileOperationsService;

//import com.codebook.jwt.entity.User;
//import com.codebook.jwt.service.UserService;

@RestController
@RequestMapping(path = "/admin")
public class UserController {

	
	@Autowired
	UserService userService;
	@Autowired
	JwtUtil jwtUtil;
	
	
	
	
	
	// Extracting CodeBook username and id
	// /extractingCodebookUser
	@GetMapping("/extractingCodebookUser")
	public ResponseEntity<Object> extractingCodebookUserHandler()
	{

		List<ExtractingCodebookUserDto> userList = new ArrayList<>();
		
		System.out.println("Entered controller  /extractingCodebookUser ...");
		userList = userService.extractingCodebookUser();
		System.out.println("Exited controller  /extractingCodebookUser ...");
		
		if(userList != null || userList.size()>0)
			return new ResponseEntity<>(userList,HttpStatus.OK);
		else
			return new ResponseEntity<>("Something went Wrong ... ",HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	// Extracting All Oracle Requester name and id from Oracle
	// Query from WRLDC
	// /extractingOracleRequester
	@GetMapping("/extractingOracleRequester")
	public ResponseEntity<Object> extractingOracleRequesterHandler()
	{

		List<ExtractingOracleRequesterDto> requesterList = new ArrayList<>();
		
		System.out.println("Entered controller  /extractingOracleRequester ...");
		requesterList = userService.extractingOracleRequester();
		System.out.println("Exited controller  /extractingOracleRequester ...");
		
		if(requesterList != null || requesterList.size()>0)
			return new ResponseEntity<>(requesterList,HttpStatus.OK);
		else
			return new ResponseEntity<>("Something went Wrong ... ",HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	// creating codebook user - oracle requester mapping
	// /codebookUserOracleRequesterMapping
	@PostMapping("/codebookUserOracleRequesterMapping")
	public ResponseEntity<String> codebookUserOracleRequesterMappingHandler(@RequestBody CodebookUserOracleRequesterMappingInput codebookUserOracleRequesterMappingInput)
	{

		int rowsAffected = -1;
		
		System.out.println("Entered controller  /codebookUserOracleRequesterMapping ...");
		System.out.println(" INPUTS : "+codebookUserOracleRequesterMappingInput.toString());
		rowsAffected = userService.codebookUserOracleRequesterMapping(codebookUserOracleRequesterMappingInput);
		System.out.println("Exited controller  /codebookUserOracleRequesterMapping ...");
		
		if(rowsAffected>0)
			return new ResponseEntity<>("Number of new mapping added = "+rowsAffected,HttpStatus.OK);
		else
			return new ResponseEntity<>("Something went Wrong ... at /codebookUserOracleRequesterMapping ",HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	
	// Extracting All Owner name and id from Oracle
	// Query from WRLDC
	// /extractingAllOwners
	@GetMapping("/extractingAllOwners")
	public ResponseEntity<Object> extractingAllOwnersHandler()
	{

		List<ExtractingAllOwnersDto> ownerList = new ArrayList<>();
		
		System.out.println("Entered controller  /extractingAllOwners ...");
		ownerList = userService.extractingAllOwners();
		System.out.println("Exited controller  /extractingAllOwners ...");
		
		if(ownerList != null || ownerList.size()>0)
			return new ResponseEntity<>(ownerList,HttpStatus.OK);
		else
			return new ResponseEntity<>("Something went Wrong ... ",HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	
	
	
	
	// creating codebook user - oracle owner mapping
	// /codebookUserOracleOwnerMapping
	@PostMapping("/codebookUserOracleOwnerMapping")
	public ResponseEntity<String> codebookUserOracleOwnerMappingHandler(@RequestBody CodebookUserOracleOwnerMappingInput codebookUserOracleOwnerMappingInput)
	{

		int rowsAffected = -1;
		
		System.out.println("Entered controller  /codebookUserOracleOwnerMapping ...");
		rowsAffected = userService.codebookUserOracleOwnerMapping(codebookUserOracleOwnerMappingInput);
		System.out.println("Exited controller  /codebookUserOracleOwnerMapping ...");
		
		if(rowsAffected>0)
			return new ResponseEntity<>("Number of new mapping added = "+rowsAffected,HttpStatus.OK);
		else
			return new ResponseEntity<>("Something went Wrong ... at /codebookUserOracleOwnerMapping ",HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	
	// show all [user - requester] mapping for particular user
	// showAllRequestersForCodebookUser
	@GetMapping("/showAllRequestersForCodebookUser")
	public ResponseEntity<Object> showAllRequestersForCodebookUserHandler(@RequestParam String codebookUserName)
	{

		List<ShowAllRequestersForCodebookUserDto> ownerList = new ArrayList<>();
		
		System.out.println("Entered controller  /showAllRequestersForCodebookUser ...");
		ownerList = userService.showAllRequestersForCodebookUser(codebookUserName);
		System.out.println("Exited controller  /showAllRequestersForCodebookUser ...");
		
		if(ownerList != null || ownerList.size()>0)
			return new ResponseEntity<>(ownerList,HttpStatus.OK);
		else
			return new ResponseEntity<>("Something went Wrong ... ",HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	// disable [user - requester] mapping (soft delete)
	// /disableSingleCodebookUserOracleRequesterMapping
	@PutMapping("/disableSingleCodebookUserOracleRequesterMapping")
//	public ResponseEntity<?> disableSingleCodebookUserOracleRequesterMappingHandler(@RequestParam String codebookUserName, @RequestParam String oracleRequesterName)
	public ResponseEntity<String> disableSingleCodebookUserOracleRequesterMappingHandler(@RequestBody DisableSingleCodebookUserOracleRequesterMappingInput disableSingleCodebookUserOracleRequesterMappingInput)
	{

		int rowsAffected = -1;
		
		System.out.println("Entered controller  /disableSingleCodebookUserOracleRequesterMapping ...");
		System.out.println("INPUT : "+disableSingleCodebookUserOracleRequesterMappingInput.toString());
		rowsAffected = userService.disableSingleCodebookUserOracleRequesterMapping(disableSingleCodebookUserOracleRequesterMappingInput);
		System.out.println("Exited controller  /disableSingleCodebookUserOracleRequesterMapping ...");
		
		if(rowsAffected>0)
			return new ResponseEntity<>("Number of mappings disabled = "+rowsAffected,HttpStatus.OK);
		else
			return new ResponseEntity<>("Something went Wrong ... at /disableSingleCodebookUserOracleRequesterMapping ",HttpStatus.INTERNAL_SERVER_ERROR);
		
		
	}
	
	
	
	
	
	
	// show all disabled [ codebook user - oracle requester] mappings
	// /showAllDisabledCodebookUserOracleRequesterMappings
	@GetMapping("/showAllDisabledCodebookUserOracleRequesterMappings")
	public ResponseEntity<Object> showAllDisabledCodebookUserOracleRequesterMappingsHandler(@RequestParam String codebookUserName)
	{

		List<ShowAllDisabledCodebookUserOracleRequesterMappingsDto> userRequesterMappingList = new ArrayList<>();
		
		System.out.println("Entered controller  /showAllDisabledCodebookUserOracleRequesterMappings ...");
		userRequesterMappingList = userService.showAllDisabledCodebookUserOracleRequesterMappings(codebookUserName);
		System.out.println("Exited controller  /showAllDisabledCodebookUserOracleRequesterMappings ...");
		
		if(userRequesterMappingList != null || userRequesterMappingList.size()>0)
			return new ResponseEntity<>(userRequesterMappingList,HttpStatus.OK);
		else
			return new ResponseEntity<>("None of the user - requester mappings are disabled for CodebookUserName ... "+codebookUserName,HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	
	
	
	
	
	
	
	// enable [user - requester] mapping 
	// /enableSingleCodebookUserOracleRequesterMapping
	@PutMapping("/enableSingleCodebookUserOracleRequesterMapping")
	public ResponseEntity<String> enableSingleCodebookUserOracleRequesterMappingHandler(@RequestBody EnableSingleCodebookUserOracleRequesterMappingInput enableSingleCodebookUserOracleRequesterMappingInput)
	{

		int rowsAffected = -1;
		
		System.out.println("Entered controller  /enableSingleCodebookUserOracleRequesterMapping ...");
		System.out.println("INPUT : "+enableSingleCodebookUserOracleRequesterMappingInput.toString());
		rowsAffected = userService.enableSingleCodebookUserOracleRequesterMapping(enableSingleCodebookUserOracleRequesterMappingInput);
		System.out.println("Exited controller  /enableSingleCodebookUserOracleRequesterMapping ...");
		
		if(rowsAffected>0)
			return new ResponseEntity<>("Number of mappings enabled = "+rowsAffected,HttpStatus.OK);
		else
			return new ResponseEntity<>("Something went Wrong ... at /enableSingleCodebookUserOracleRequesterMapping ",HttpStatus.INTERNAL_SERVER_ERROR);
		
		
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	// show all [user - owner] mapping for particular user
	// /showAllOwnersForCodebookUser
	@GetMapping("/showAllOwnersForCodebookUser")
	public ResponseEntity<Object> showAllOwnersForCodebookUserHandler(@RequestParam String codebookUserName)
	{

		List<ShowAllOwnersForCodebookUserDto> ownerList = new ArrayList<>();
		
		System.out.println("Entered controller  /showAllOwnersForCodebookUser ...");
		ownerList = userService.showAllOwnersForCodebookUser(codebookUserName);
		System.out.println("Exited controller  /showAllOwnersForCodebookUser ...");
		
		if(ownerList != null || ownerList.size()>0)
			return new ResponseEntity<>(ownerList,HttpStatus.OK);
		else
			return new ResponseEntity<>("Something went Wrong ... ",HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	
	
	
	
	
	
	// show all disabled [ codebook user - oracle Owner] mappings for a user
	// /showAllDisabledCodebookUserOracleOwnerMappings
	@GetMapping("/showAllDisabledCodebookUserOracleOwnerMappings")
	public ResponseEntity<Object> showAllDisabledCodebookUserOracleOwnerMappingsHandler(@RequestParam String codebookUserName)
	{

		List<ShowAllDisabledCodebookUserOracleOwnerMappingsDto> userOwnerMappingList = new ArrayList<>();
		
		System.out.println("Entered controller  /showAllDisabledCodebookUserOracleOwnerMappings ...");
		userOwnerMappingList = userService.showAllDisabledCodebookUserOracleOwnerMappings(codebookUserName);
		System.out.println("Exited controller  /showAllDisabledCodebookUserOracleOwnerMappings ...");
		
		if(userOwnerMappingList != null || userOwnerMappingList.size()>0)
			return new ResponseEntity<>(userOwnerMappingList,HttpStatus.OK);
		else
			return new ResponseEntity<>("None of the User - Owner mappings are disabled for CodebookUserName ... "+codebookUserName,HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	// disable [user - owner] mapping (soft delete)
	// /disableSingleCodebookUserOracleOwnerMapping
	@PutMapping("/disableSingleCodebookUserOracleOwnerMapping")
	public ResponseEntity<String> disableSingleCodebookUserOracleOwnerMappingHandler(@RequestBody DisableSingleCodebookUserOracleOwnerMappingInput disableSingleCodebookUserOracleOwnerMappingInput)
	{

		int rowsAffected = -1;
		
		System.out.println("Entered controller  /disableSingleCodebookUserOracleOwnerMapping ...");
		System.out.println("INPUT : "+disableSingleCodebookUserOracleOwnerMappingInput.toString());
		rowsAffected = userService.disableSingleCodebookUserOracleOwnerMapping(disableSingleCodebookUserOracleOwnerMappingInput);
		System.out.println("Exited controller  /disableSingleCodebookUserOracleOwnerMapping ...");
		
		if(rowsAffected>0)
			return new ResponseEntity<>("Number of mappings disabled = "+rowsAffected,HttpStatus.OK);
		else
			return new ResponseEntity<>("Something went Wrong ... at /disableSingleCodebookUserOracleOwnerMapping ",HttpStatus.INTERNAL_SERVER_ERROR);
		
		
	}
	
	
	
	
	
	
	
	// enable [user - Owner] mapping 
	// /enableSingleCodebookUserOracleOwnerMapping
	@PutMapping("/enableSingleCodebookUserOracleOwnerMapping")
	public ResponseEntity<String> enableSingleCodebookUserOracleOwnerMappingHandler(@RequestBody EnableSingleCodebookUserOracleOwnerMappingInput enableSingleCodebookUserOracleOwnerMappingInput)
	{

		int rowsAffected = -1;
		
		System.out.println("Entered controller  /enableSingleCodebookUserOracleOwnerMapping ...");
		System.out.println("INPUT : "+enableSingleCodebookUserOracleOwnerMappingInput.toString());
		rowsAffected = userService.enableSingleCodebookUserOracleOwnerMapping(enableSingleCodebookUserOracleOwnerMappingInput);
		System.out.println("Exited controller  /enableSingleCodebookUserOracleOwnerMapping ...");
		
		if(rowsAffected>0)
			return new ResponseEntity<>("Number of mappings enabled = "+rowsAffected,HttpStatus.OK);
		else
			return new ResponseEntity<>("Something went Wrong ... at /enableSingleCodebookUserOracleOwnerMapping ",HttpStatus.INTERNAL_SERVER_ERROR);
		
		
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	// Registering new User(stakeholder/Operator/)
	// /registerNewUser
	@PostMapping("/registerNewUser")
	public ResponseEntity<String> registerNewUser(@RequestBody RegisterNewStakeholderDto registerNewStakeholderDto)
	{
		
		System.out.println(" === "+registerNewStakeholderDto.toString());
		boolean registrationStatus = false;
		registrationStatus = userService.registerNewStakeholder(registerNewStakeholderDto);
		
		
		
//		return  userService.registerNewUser();
		if(registrationStatus== true)
		return new ResponseEntity<>("Registered Successfully... "+registrationStatus,HttpStatus.OK);
		else
			return new ResponseEntity<>("Something went Wrong during Registering... "+registrationStatus,HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	
	
	//3.1 - Show the user owner mapping
	// /showTheUserOwnerMapping
	@PostMapping("/showTheUserOwnerMapping")
	public ResponseEntity<?> showTheUserOwnerMappingHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token)
	{
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
		
		
		
		 List<ShowTheUserOwnerMappingResponseDto> l= userService.showTheUserOwnerMapping();
		
		
		
//		return  userService.registerNewUser();
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	
	//3.2 - Create new user role mapping
	// /selectUser
	@GetMapping("/selectUser")
	public ResponseEntity<?> selectUserHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token)
	{
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
		
		System.out.println("Entered controller : /selectUser");
		
		 List<String> usernames= userService.selectUser();
		
		 System.out.println("Entered controller : /selectUser");
		
		
//		return  userService.registerNewUser();
		if(usernames.size()>0)
			return new ResponseEntity<>(usernames,HttpStatus.OK);
		else
			return new ResponseEntity<>(usernames,HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	
	
	
	//3.2 - Create new user role mapping
	// /selectRole
	@GetMapping("/selectRole")
	public ResponseEntity<?> selectRoleHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token)
	{
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
		
		System.out.println("Entered controller : /selectRole");
		
		 List<String> rolesAvailable= userService.selectRole();
		
		 System.out.println("Entered controller : /selectRole");
		
		
//		return  userService.registerNewUser();
		if(rolesAvailable.size()>0)
			return new ResponseEntity<>(rolesAvailable,HttpStatus.OK);
		else
			return new ResponseEntity<>(rolesAvailable,HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	
	
	
	
	
	
	//3.2 - Create new user role mapping
	// /allotingNewRole
	@PostMapping("/allotingNewRole")
	public ResponseEntity<?> allotingNewRoleHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestBody UserRoleSpecs userRoleSpecs)
	{
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
		boolean newRoleAddedStatus = false;
		
		System.out.println("Entered controller : /allotingNewRole");
		
		 newRoleAddedStatus = userService.allotingNewRole(userRoleSpecs);
		
		 System.out.println("Entered controller : /allotingNewRole");
		
		
//		return  userService.registerNewUser();
		if(newRoleAddedStatus == true)
			return new ResponseEntity<>(newRoleAddedStatus,HttpStatus.OK);
		else
			return new ResponseEntity<>(newRoleAddedStatus,HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	
	
	
	
	
	//6.2 - Update the User Role
	// /updateUserRole
	@PutMapping("/updateUserRole")
	public ResponseEntity<?> updateTheUserOwnerMappingHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token, @RequestBody UpdateUserRoleDto updateUserRoleDto)
	{
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
		boolean updateRoleStatus = false;
		
		System.out.println("Entered controller : /updateUserRole");
		
		 updateRoleStatus = userService.updateUserRole(updateUserRoleDto);
		
		 System.out.println("Entered controller : /updateUserRole");
		
		
//		return  userService.registerNewUser();
		if(updateRoleStatus == true)
			return new ResponseEntity<>(updateRoleStatus,HttpStatus.OK);
		else
			return new ResponseEntity<>(updateRoleStatus,HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
	
	
	
	
	
	//**********************************************************************************************
	
	
	//**********************************************************************************************
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
//	@PostConstruct
//	public void initRolesAndUsers() {
//		userService.initRoleAndUser();
//	}
	
	
	
	// This is for testing only
	@PostMapping("/registerNewUsers")
	public User registerNewUser(@RequestBody User user)
	{
		
		return  userService.registerNewUser(user);
		
	}
	
	@GetMapping("/forAdmin")
	@PreAuthorize("hasRole('Admin')")
	public String forAdmin() {
		return "This Url is accessible to only Admins....";
	}
	
	
	@GetMapping("/forUser")
	@PreAuthorize("hasRole('User')")
	public String forUser() {
		return "This Url is accessible to only Users....";
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}

