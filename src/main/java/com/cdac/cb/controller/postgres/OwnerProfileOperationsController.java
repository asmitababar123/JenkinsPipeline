/*
 * This process is not required at all, because owners will be fetched from Oracle.
 * */


package com.cdac.cb.controller.postgres;

import java.util.List;

//import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
/*import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;*/
import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.cb.dto.oracle.FetchOwnerListDTO;
/*import com.cdac.cb.dto.postgres.AddNewOwnerDTO;
import com.cdac.cb.dto.postgres.FetchCurrentActivationStatusDTO;
import com.cdac.cb.dto.postgres.GetOwnerUserRegionNameListDTO;
import com.cdac.cb.dto.postgres.OwnerActivationStatusDTO;
import com.cdac.cb.dto.postgres.UpdateOwnerDetailsDTO;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.model.postgres.OwnerDetails;*/
import com.cdac.cb.repository.oracle.EmergencyOracleRepo;
//import com.cdac.cb.service.postgres.OwnerProfileOperationsService;

@RestController
@RequestMapping(path="/admin")
public class OwnerProfileOperationsController
{
	//@Autowired
	//OwnerProfileOperationsService opService;
	
	//@Autowired
	//private JwtUtil jwtUtil;
	
	@Autowired
	EmergencyOracleRepo emergencyOracleRepo;
	
	//select the region from dropdown
	
	//insert the new owner profile
	/*@PostMapping("/addNewOwner")
	public ResponseEntity<?> addNewOwnerHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token,
	@RequestBody AddNewOwnerDTO addNewOwner)
	{
		//Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName= "+username);
		
		int rowsAffected=0;
		
		rowsAffected=opService.addNewOwner(addNewOwner, username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//select the owner from dropdown
	@GetMapping("/fetchOwnerNameList")
	public ResponseEntity<?> fetchOwnerNameListHandler()
	{
		List<GetOwnerUserRegionNameListDTO> res=null;
		
		res=opService.fetchOwnerNameList();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
	}
	
	//select the region from dropdown
	
	//Fetch selected owner details for update
	@GetMapping("/fetchOwnerToUpdate")
	public ResponseEntity<?> fetchOwnerToUpdateHandler(@RequestParam int owner_id)
	{
		OwnerDetails res=null;
		
		res=opService.fetchOwnerToUpdate(owner_id);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
	}
	
	//update owner profile
	@PutMapping("/updateOwnerDetails")
	public ResponseEntity<?> updateOwnerDetailsHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token,
	@RequestBody UpdateOwnerDetailsDTO updateOwnerDetails)
	{
		//Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName= "+username);
		
		int rowsAffected=0;
		
		rowsAffected=opService.updateOwnerDetails(updateOwnerDetails, username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}*/
	
	//Show all owner profile
	//d
	@GetMapping("/showAllOwnerList")
	public ResponseEntity<List<FetchOwnerListDTO>> showAllOwnerListHandler()
	{
		List<FetchOwnerListDTO> res=null;
		
		//res=opService.showAllOwnerList();
		
		res=emergencyOracleRepo.getOwnerListFromOracle();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
	}
	
	//Dropdown - select the owner profile (not in use)
	/*@GetMapping("/showOwnerList")
	public ResponseEntity<?> showOwnerListHandler()
	{
		List<GetOwnerUserRegionNameListDTO> res=null;
		
		res=opService.fetchOwnerNameList();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
	}
	
	//Fetch activation status (hardcoded)
	
	//Fetch current activation status of input username
	@GetMapping("/fetchCurrentActivationStatusOwner")
	public ResponseEntity<?> fetchCurrentActivationStatusOwnerHandler(@RequestParam int owner_id)
	{
		FetchCurrentActivationStatusDTO activationStatus=null;
		
		activationStatus=opService.fetchCurrentActivationStatusOwner(owner_id);
		
		if(activationStatus!=null)
			return new ResponseEntity<>(activationStatus, HttpStatus.OK);
		else
			return new ResponseEntity<>(activationStatus, HttpStatus.NOT_FOUND);
	}
	
	//update the owner activation status
	@PutMapping("/enableOrDisableOwner")
	public ResponseEntity<?> enableOrDisableOwnerHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token,
	@RequestBody OwnerActivationStatusDTO ownerActivationStatus)
	{
		//Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if(token.startsWith("Bearer "))
			token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName= "+username);
		
		int rowsAffected=0;
		
		rowsAffected=opService.enableOrDisableOwner(ownerActivationStatus, username);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}*/
}
