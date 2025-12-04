/*
 * This process is not required at all.
 * Only regions are geographically present in our country.
 * */


package com.cdac.cb.controller.postgres;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.cdac.cb.dto.postgres.CreateNewRegionDTO;
import com.cdac.cb.dto.postgres.FetchCurrentActivationStatusDTO;
import com.cdac.cb.dto.postgres.GetOwnerUserRegionNameListDTO;
import com.cdac.cb.dto.postgres.RegionActivationStatusDTO;
import com.cdac.cb.dto.postgres.UpdateRegionDTO;
import com.cdac.cb.model.postgres.RegionMaster;
import com.cdac.cb.service.postgres.RegionProfileOperationsService;*/

@RestController
@RequestMapping(path="/admin")
public class RegionProfileOperationsController
{
	/*@Autowired
	RegionProfileOperationsService regionService;
	
	//Fetch activation status (hardcoded)
	
	//Create new Region
	@PostMapping("/createNewRegion")
	public ResponseEntity<?> createNewRegionHandler(@RequestBody CreateNewRegionDTO createNewRegion)
	{
		int rowsAffected=0;
		
		rowsAffected=regionService.createNewRegion(createNewRegion);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Show all Region Details
	@GetMapping("/showAllRegionList")
	public ResponseEntity<?> showAllRegionListHandler()
	{
		List<RegionMaster> res=null;
		
		res=regionService.showAllRegionList();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
	}
	
	//Select one region to be updated
	@GetMapping("/showRegionDetailsToUpdate")
	public ResponseEntity<?> showRegionDetailsToUpdateHandler(@RequestParam int region_id)
	{
		RegionMaster res=null;
		
		res=regionService.showRegionDetailsToUpdate(region_id);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
	}
	
	//Update region name
	@PutMapping("/updateRegion")
	public ResponseEntity<?> updateRegionHandler(@RequestBody UpdateRegionDTO updateRegion)
	{
		int rowsAffected=0;
		
		rowsAffected=regionService.updateRegion(updateRegion);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}
	
	//Dropdown for select the Region
	@GetMapping("/regionNameList")
	public ResponseEntity<?> regionNameListHandler()
	{
		List<GetOwnerUserRegionNameListDTO> res=null;
		
		res=regionService.regionNameList();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
	}
	
	//Fetch activation status (hardcoded)
	
	//Fetch current activation status of input region name
	@GetMapping("/fetchCurrentActivationStatusRegion")
	public ResponseEntity<?> fetchCurrentActivationStatusRegionHandler(@RequestParam int region_id)
	{
		FetchCurrentActivationStatusDTO activationStatus=null;
		
		activationStatus=regionService.fetchCurrentActivationStatusRegion(region_id);
		
		if(activationStatus!=null)
			return new ResponseEntity<>(activationStatus, HttpStatus.OK);
		else
			return new ResponseEntity<>(activationStatus, HttpStatus.NOT_FOUND);
	}
	
	//Update the Region activation status
	@PutMapping("/enableOrDisableRegion")
	public ResponseEntity<?> enableOrDisableRegionHandler(@RequestBody RegionActivationStatusDTO regionActivation)
	{
		int rowsAffected=0;
		
		rowsAffected=regionService.enableOrDisableRegion(regionActivation);
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.OK);
		else
			return new ResponseEntity<>(rowsAffected, HttpStatus.NOT_MODIFIED);
	}*/
}
