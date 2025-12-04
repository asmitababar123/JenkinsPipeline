package com.cdac.cb.controller.oracle;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.cb.dto.oracle.BookKeepingOutageDTO;
import com.cdac.cb.dto.oracle.BookKeepingRevivalDTO;
import com.cdac.cb.dto.oracle.GetACTLCElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetBRElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetBayElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetBusElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetElementTypeListDTO;
import com.cdac.cb.dto.oracle.GetFSCElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetGUElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetHVDCLCElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetHVDCPElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetLRElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetOutElementsForRevivalBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetOutageTagFromOracleDTO;
import com.cdac.cb.dto.oracle.GetTCSCElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetTXElementListBookKeepingDTO;
import com.cdac.cb.dto.postgres.ErrorResponse;
import com.cdac.cb.repository.oracle.BookKeepingRepo;
import com.cdac.cb.service.oracle.BookKeepingService;

@RestController
@RequestMapping(path="/operator")
public class BookKeepingController
{
	@Autowired
	private BookKeepingRepo bookKeepingRepo;
	
	@Autowired
	private BookKeepingService bookKeepingService;
	
	@GetMapping("/getACLineList")
	public ResponseEntity<List<GetACTLCElementListBookKeepingDTO>> getACLineListHandler()
	{
		List<GetACTLCElementListBookKeepingDTO> res=null;
		
		res=bookKeepingRepo.getBookKeepingACLineRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	@GetMapping("/getBayList")
	public ResponseEntity<List<GetBayElementListBookKeepingDTO>> getBookKeepingBayHandler()
	{
		List<GetBayElementListBookKeepingDTO> res=null;
		
		res=bookKeepingRepo.getBookKeepingBayRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	@GetMapping("/getBusList")
	public ResponseEntity<List<GetBusElementListBookKeepingDTO>> getBookKeepingBusHandler()
	{
		List<GetBusElementListBookKeepingDTO> res=null;
		
		res=bookKeepingRepo.getBookKeepingBusRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	@GetMapping("/getBRList")
	public ResponseEntity<List<GetBRElementListBookKeepingDTO>> getBookKeepingBRHandler()
	{
		List<GetBRElementListBookKeepingDTO> res=null;
		
		res=bookKeepingRepo.getBookKeepingBRRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	@GetMapping("/getFSCList")
	public ResponseEntity<List<GetFSCElementListBookKeepingDTO>> getBookKeepingFSCHandler()
	{
		List<GetFSCElementListBookKeepingDTO> res=null;
		
		res=bookKeepingRepo.getBookKeepingFSCRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	@GetMapping("/getGUList")
	public ResponseEntity<List<GetGUElementListBookKeepingDTO>> getBookKeepingGUHandler()
	{
		List<GetGUElementListBookKeepingDTO> res=null;
		
		res=bookKeepingRepo.getBookKeepingGURepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	@GetMapping("/getHVDCLCList")
	public ResponseEntity<List<GetHVDCLCElementListBookKeepingDTO>> getBookKeepingHVDCLCHandler()
	{
		List<GetHVDCLCElementListBookKeepingDTO> res=null;
		
		res=bookKeepingRepo.getBookKeepingHVDCLCRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	@GetMapping("/getHVDCPList")
	public ResponseEntity<List<GetHVDCPElementListBookKeepingDTO>> getBookKeepingHVDCPHandler()
	{
		List<GetHVDCPElementListBookKeepingDTO> res=null;
		
		res=bookKeepingRepo.getBookKeepingHVDCPRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	@GetMapping("/getLRList")
	public ResponseEntity<List<GetLRElementListBookKeepingDTO>> getBookKeepingLRHandler()
	{
		List<GetLRElementListBookKeepingDTO> res=null;
		
		res=bookKeepingRepo.getBookKeepingLRRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	@GetMapping("/getTCSCList")
	public ResponseEntity<List<GetTCSCElementListBookKeepingDTO>> getBookKeepingTCSCHandler()
	{
		List<GetTCSCElementListBookKeepingDTO> res=null;
		
		res=bookKeepingRepo.getBookKeepingTCSCRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	@GetMapping("/getTXList")
	public ResponseEntity<List<GetTXElementListBookKeepingDTO>> getBookKeepingTransformerHandler()
	{
		List<GetTXElementListBookKeepingDTO> res=null;
		
		res=bookKeepingRepo.getBookKeepingTXRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	@PutMapping("/getOutageType")
	public ResponseEntity<List<GetOutageTagFromOracleDTO>> getOutageTypeHandler
	(
			@RequestBody GetElementTypeListDTO dto
	)
	{
		List<GetOutageTagFromOracleDTO> res=null;
		
		res=bookKeepingService.getOutageType(dto);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	@PutMapping("/getOutageTags")
	public ResponseEntity<List<GetOutageTagFromOracleDTO>> getOutageTagsHandler
	(
			@RequestBody GetElementTypeListDTO dto
	)
	{
		List<GetOutageTagFromOracleDTO> res=null;
		
		res=bookKeepingService.getOutageTagByOutageTypeBookKeeping(dto);
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	@PostMapping("/submitOutage")
	public ResponseEntity<Object> submitOutageHandler(@RequestBody BookKeepingOutageDTO dto)
	{
		System.out.println("Controller /submitOutage entry ...");
		
		int rowsAffected=0;
		ErrorResponse errorResponse=null;
		
		rowsAffected=bookKeepingService.submitOutage(dto);
		
		System.out.println("Controller /submitOutage exit ...");
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else if(rowsAffected==-2)
		{
			errorResponse=new ErrorResponse("Element already out.", rowsAffected);
			return new ResponseEntity<>(errorResponse, HttpStatus.NOT_EXTENDED);
		}
		else
		{
			errorResponse=new ErrorResponse("Server error, please try after sometime.", rowsAffected);
			return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@GetMapping("/getOutElementList")
	public ResponseEntity<List<GetOutElementsForRevivalBookKeepingDTO>> getOutElementsForRevivalBookKeepingRepo()
	{
		List<GetOutElementsForRevivalBookKeepingDTO> res=null;
		
		res=bookKeepingRepo.getOutElementsForRevivalBookKeepingRepo();
		
		if(res!=null)
			return new ResponseEntity<>(res, HttpStatus.OK);
		else
			return new ResponseEntity<>(res, HttpStatus.NO_CONTENT);
	}
	
	@PutMapping("/submitRevival")
	public ResponseEntity<Object> submitRevivalHandler(@RequestBody BookKeepingRevivalDTO dto)
	{
		System.out.println("Controller /submitRevival entry ...");
		
		int rowsAffected=0;
		ErrorResponse errorResponse=null;
		
		rowsAffected=bookKeepingService.submitRevival(dto);
		
		System.out.println("Controller /submitRevival exit ...");
		
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected, HttpStatus.CREATED);
		else if(rowsAffected==-2)
		{
			errorResponse=new ErrorResponse("Element already revived.", rowsAffected);
			return new ResponseEntity<>(errorResponse, HttpStatus.SERVICE_UNAVAILABLE);
		}
		else
		{
			errorResponse=new ErrorResponse("Server error, please try after sometime.", rowsAffected);
			return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}
