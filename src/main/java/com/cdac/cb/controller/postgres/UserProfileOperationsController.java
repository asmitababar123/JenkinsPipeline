package com.cdac.cb.controller.postgres;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.cb.dto.postgres.ErrorResponse;
import com.cdac.cb.dto.postgres.FetchCurrentActivationStatusDTO;
import com.cdac.cb.dto.postgres.GetOperatorIdNameDTO;
import com.cdac.cb.dto.postgres.GetOwnerUserRegionNameListDTO;
import com.cdac.cb.dto.postgres.UpdateOperatorPasswordDTO;
import com.cdac.cb.dto.postgres.UpdateUserDTO;
import com.cdac.cb.dto.postgres.UserActivationStatusDTO;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.model.postgres.UserDetails;
import com.cdac.cb.service.postgres.UserProfileOperationsService;

@RestController
@RequestMapping(path="/admin")
public class UserProfileOperationsController
{
	@Autowired
	UserProfileOperationsService userService;
	
	@Autowired
	JwtUtil jwtUtil;
	
	//Update operator password
	//d
	@GetMapping("/fetchOperatorNameList")
	public ResponseEntity<Object> fetchOperatorNameListHandler()
	{
		List<GetOperatorIdNameDTO> res=null;
		ErrorResponse response=null;
		
		res=userService.fetchOperatorNameList();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
		{
			response=new ErrorResponse("Error in fetching operator list.", 0);
			return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
		}
	}
	
	//d
	@PutMapping("/updateOperatorPassword")
	public ResponseEntity<Object> updateOperatorPasswordHandler(@RequestBody UpdateOperatorPasswordDTO dto)
	{
		int rowsAffected=0;
		ErrorResponse response=null;
		
		rowsAffected=userService.updateOperatorPassword(dto);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
		{
			response=new ErrorResponse("Error in updating username and password.", rowsAffected);
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	//select the region from dropdown
	//d
	@GetMapping("/fetchRegionToAddUser")
	public ResponseEntity<List<GetOwnerUserRegionNameListDTO>> fetchRegionToAddUserHandler()
	{
		List<GetOwnerUserRegionNameListDTO> res=null;
		
		res=userService.fetchRegionToAddUser();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
	}
	
	//Fetch activation status
	//d
	@GetMapping("/fetchActivationStatus")
	public ResponseEntity<List<String>> fetchActivationStatusHandler()
	{
		List<String> res=null;
		
		res=userService.fetchActivationStatus();
		
		return new ResponseEntity<>(res, HttpStatus.OK);
	}
	
	//insert new user record into user_details table
	/*@PostMapping("/addNewUser")
	public ResponseEntity<?> addNewUserHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token,
	@RequestBody AddNewUserDTO addnewUser)
	{
		//Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName= "+username);
		
		int rowsAffected=0;
		
		rowsAffected=userService.addNewUser(addnewUser, username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}*/
	
	//select user from dropdown list
	//d
	@GetMapping("/fetchUserNamesToUpdate")
	public ResponseEntity<List<GetOwnerUserRegionNameListDTO>> fetchUserNamesToUpdateHandler()
	{
		List<GetOwnerUserRegionNameListDTO> res=null;
		
		res=userService.fetchUserNamesToUpdate();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
	}
	
	//to fetch all details about the user
	//d
	@GetMapping("/fetchDetailsOfSelectedUser")
	public ResponseEntity<UserDetails> fetchDetailsOfSelectedUserHandler(@RequestParam int user_id)
	{
		UserDetails res=null;
		
		res=userService.fetchDetailsOfSelectedUser(user_id);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
	}
	
	//select the region from dropdown
	
	//update the user profile details
	//d
	@PutMapping("/updateSelectedUserDetails")
	public ResponseEntity<Integer> updateSelectedUserDetailsHandler
	(
			HttpServletRequest httpS,
			@RequestHeader("Authorization") String token,
			@RequestBody UpdateUserDTO updateUser
	)
	{
		//Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName= "+username);
		
		int rowsAffected=0;
		
		rowsAffected=userService.updateSelectedUserDetails(updateUser, username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Show all user profile
	//d
	@GetMapping("/showAllUserList")
	public ResponseEntity<List<UserDetails>> showAllUserListHandler()
	{
		List<UserDetails> res=null;
		
		res=userService.showAllUserList();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
	}
	
	//select user from dropdown list
	
	//to fetch all details about the user
	
	//Fetch activation status (hardcoded)
	
	//Fetch current activation status of input username
	//d
	@GetMapping("/fetchCurrentActivationStatus")
	public ResponseEntity<FetchCurrentActivationStatusDTO> fetchCurrentActivationStatusHandler
	(@RequestParam int user_id)
	{
		FetchCurrentActivationStatusDTO activationStatus=null;
		
		activationStatus=userService.fetchCurrentActivationStatus(user_id);
		
		return new ResponseEntity<>(activationStatus, HttpStatus.OK);
	}
	
	//update the User activation status
	//d
	@PutMapping("/enableOrDisableUser")
	public ResponseEntity<Integer> enableOrDisableUserHandler
	(HttpServletRequest httpS, @RequestHeader("Authorization") String token,
	@RequestBody UserActivationStatusDTO userActivationStatus)
	{
		System.out.println("Controller entry /enableOrDisableUser ...");
		
		//Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName= "+username);
		
		int rowsAffected=0;
		
		rowsAffected=userService.enableOrDisableUser(userActivationStatus, username);
		
		System.out.println("Controller exit /enableOrDisableUser ...");
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
}
