package com.cdac.cb.controller.oracle;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.cb.dto.oracle.ExtractElementTypeElementNameDto;
import com.cdac.cb.dto.oracle.GetOutageDetailsFor765AboveDto;
import com.cdac.cb.dto.oracle.PushOutageDateTimeToRealTimeOutageTableDto;
import com.cdac.cb.dto.oracle.PushOutageDateTimeToRealTimeOutageTableOutput;
import com.cdac.cb.dto.oracle.PushRevivalDateAndTimeToReportingSoftwareDatabaseInputDto;
import com.cdac.cb.dto.oracle.UpdateOutageExecutionTimeOracleDto;
import com.cdac.cb.dto.oracle.UpdateRevivalExecutionTimeOracleDto;
import com.cdac.cb.dto.postgres.AssociatedOwnersListDto;
import com.cdac.cb.dto.postgres.CreateRevivalOutageCodeDto;
import com.cdac.cb.dto.postgres.ReviewAndUpdateRevivalExecutionTimeDto;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.model.postgres.ApprovedOutageRequests;
import com.cdac.cb.model.postgres.EmergencyOutageRequests;
import com.cdac.cb.model.postgres.ForcedOutageRequests;
import com.cdac.cb.repository.oracle.OracleRepo;
import com.cdac.cb.repository.postgres.ApprovedOutageRepo;
import com.cdac.cb.repository.postgres.o.AcTransmissionLineCircuitRepo;
import com.cdac.cb.repository.postgres.o.BayRepo;
import com.cdac.cb.repository.postgres.o.BusReactorRepo;
import com.cdac.cb.repository.postgres.o.BusRepo;
import com.cdac.cb.repository.postgres.o.FscRepo;
import com.cdac.cb.repository.postgres.o.GeneratingUnitRepo;
import com.cdac.cb.repository.postgres.o.HvdcLineCircuitRepo;
import com.cdac.cb.repository.postgres.o.HvdcPoleRepo;
import com.cdac.cb.repository.postgres.o.LineReactorRepo;
import com.cdac.cb.repository.postgres.o.TcscRepo;
import com.cdac.cb.repository.postgres.o.TransformerRepo;
import com.cdac.cb.service.oracle.OracleService;
import com.cdac.cb.service.postgres.ApprovedOutageService;



@RestController
@RequestMapping(path = "/operator")
public class OracleController {
	
	
	@Autowired
	ApprovedOutageService approvedOutageService;
	@Autowired
	OracleService oracleService;
	@Autowired
	JwtUtil jwtUtil;
	@Autowired
	OracleRepo oracleRepo;
	
	
	
	// 4.2.1 - Push outage date & time to Reporting Software Database
	// /pushOutageDateTimeToRealTimeOutageTable
	@PutMapping(value = "/pushOutageDateAndTimeToReportingSoftwareDatabase") 
	public ResponseEntity<?> pushOutageDateTimeToRealTimeOutageTableHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token,@RequestBody PushOutageDateTimeToRealTimeOutageTableDto pushOutageDateTimeToRealTimeOutageTableDto) {
		
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
		
		System.out.println("inside oracle controller....");		
		
		
		
		
		
		boolean oracleInsertionStatus  = oracleService.pushOutageDateTimeToRealTimeOutageTable(
				pushOutageDateTimeToRealTimeOutageTableDto,username.toLowerCase());
		if(oracleInsertionStatus == true)
			return new ResponseEntity<>("Oracle insertion Status Returned : "+oracleInsertionStatus ,HttpStatus.OK);
		else
			return new ResponseEntity<>("No rows were updated... Oracle insertion Status Returned : FALSE",HttpStatus.NOT_MODIFIED);
//		
		
		

		
		
		
		
		
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	// 4.5 - Push revival date & time to Reporting Software Database
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase
	@PutMapping(value = "/pushRevivalDateAndTimeToReportingSoftwareDatabase")
	public ResponseEntity<?> pushRevivalDateAndTimeToReportingSoftwareDatabaseHandler(HttpServletRequest httpS, @RequestHeader("Authorization") String token,@RequestBody PushRevivalDateAndTimeToReportingSoftwareDatabaseInputDto pushRevivalDateAndTimeToReportingSoftwareDatabaseInputDto ) {
			
		System.out.println("inside oracle controller....");
		
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
		if(username.equals("WRLDC"))username = "wrldc";
		boolean revivalTimeUpdationStatus  = oracleService.pushRevivalDateAndTimeToReportingSoftwareDatabase(
				pushRevivalDateAndTimeToReportingSoftwareDatabaseInputDto, username);
		
		if(revivalTimeUpdationStatus == true)
			return new ResponseEntity<>("Oracle Revival Time Updation Status Successful ..!"+revivalTimeUpdationStatus,HttpStatus.OK);
		else
			return new ResponseEntity<>("Something Went Wrong .... refer logs for more details",HttpStatus.NOT_MODIFIED);
	}
	
	
	
	
	
	
	// /getOutageDetailsFor765Above
	@Autowired
	ApprovedOutageRepo approvedOutageRepo;
	@GetMapping(value = "/getOutageDetailsFor765Above")
		ResponseEntity<?> getOutageDetailsFor765AboveHandler(@RequestParam int shutdownRequestId, HttpServletRequest httpS, @RequestHeader("Authorization") String token ) {
			
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
																													
		System.out.println("Entered controller : /getOutageDetailsFor765Above ");

		System.out.println("extracting element_type and element_name : ");
		ExtractElementTypeElementNameDto extractElementTypeElementNameDto = approvedOutageRepo.extractElementTypeElementName(shutdownRequestId);
		
		
		String elementType = extractElementTypeElementNameDto.getElementtype();
		String elementName = extractElementTypeElementNameDto.getElement_name();
		
		System.out.println("element type = "+elementType);
		System.out.println("element name = "+elementName);

		
		
		GetOutageDetailsFor765AboveDto detailsFromOracle = null;

		switch (elementType) {
		case "AC_TRANSMISSION_LINE_CIRCUIT":{
			
			detailsFromOracle  = oracleRepo.acTransmissionLineRepo(elementName);
			
			break;
		}
		case "Bay":{
			
			detailsFromOracle  = oracleRepo.bayDetailsRepo(elementName);
			
			break;
		}
		case "ASSOCIATE_SUBSTATION":{ //Bus
			
			detailsFromOracle  = oracleRepo.busDetailsRepo(elementName);
			
			break;
		}
		case "BUS REACTOR":{
			
			detailsFromOracle  = oracleRepo.busReactorDetailsRepo(elementName);

			break;
		}
		case "FSC":{
			
			detailsFromOracle  = oracleRepo.fscDetailsRepo(elementName);
			
			break;
		}
		case "GENERATING_STATION":{
			
			detailsFromOracle  = oracleRepo.generatingStationDetailsRepo(elementName);
			
			break;
		}
		case "HVDC_LINE":{
			
			detailsFromOracle  = oracleRepo.hvdcLineDetailsRepo(elementName);
			
			break;
		}
		case "HVDC POLE":{
			
			detailsFromOracle  = oracleRepo.hvdcPoleDetailsRepo(elementName);

			break;
		}
		case "LINE_REACTOR":{
			
			detailsFromOracle  = oracleRepo.lineReactorDetailsRepo(elementName);
			
			break;
		}
		case "TRANSFORMER":{
			
			detailsFromOracle  = oracleRepo.transformerDetailsRepo(elementName);
			
			break;
		}
		case "STATCOM":{
			
			detailsFromOracle  = oracleRepo.statcomDetailsRepo(elementName);
			
			break;
		}
		case "TCSC":{
			
			detailsFromOracle  = oracleRepo.statcomDetailsRepo(elementName);
			
			break;
		}
		case "MSR":{
			
			detailsFromOracle  = oracleRepo.statcomDetailsRepo(elementName);
			
			break;
		}
		case "MSC":{
			
			detailsFromOracle  = oracleRepo.statcomDetailsRepo(elementName);
			
			break;
		}
		
		
		
		default:
			
			System.out.println("Invalid Element Type Entered... in /getOutageDetailsFor765Above"+elementType);

			break;
		}
	
		
		
		
		
		
//		List<AssociatedOwnersListDto> l  = test.associatedOwnersR("765KV/400KV JABALPUR-ICT-1"); 
																										
		System.out.println("Exited controller : /getOutageDetailsFor765Above ");
//
		if(detailsFromOracle != null)
			return new ResponseEntity<>(detailsFromOracle,HttpStatus.OK);
		else
			return new ResponseEntity<>(detailsFromOracle,HttpStatus.NOT_FOUND);
		
		
		
		
		
		
//		return new ResponseEntity<>(detailsFromOracle,HttpStatus.OK);
																														
	}
	

	
	
	
	// 15.1 update execution time (OUTAGE) in oracle
	@PutMapping(value = "/updateOutageExecutionTimeOracle")
	public ResponseEntity<?> updateOutageExecutionTimeOracleHandler(@RequestBody UpdateOutageExecutionTimeOracleDto updateOutageExecutionTimeOracleDto, HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
																
		System.out.println("Entered controller : /updateOutageExecutionTimeOracle");							
		int  rowsAffected  = oracleService.updateOutageExecutionTimeOracle(updateOutageExecutionTimeOracleDto); 
		System.out.println("Exited controller : /updateOutageExecutionTimeOracle");

												
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected,HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected,HttpStatus.NOT_MODIFIED);
																						
	}
	
	
	
	
	
	// 15.2 update execution time (REVIVAL) in oracle
	// /updateRevivalExecutionTimeOracle
	@PutMapping(value = "/updateRevivalExecutionTimeOracle")
	public ResponseEntity<?> updateRevivalExecutionTimeOracleHandler(@RequestBody UpdateRevivalExecutionTimeOracleDto updateRevivalExecutionTimeOracleDto, HttpServletRequest httpS, @RequestHeader("Authorization") String token) {
			
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
		String username = jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName = "+username);
		// **************************
		
																
		System.out.println("Entered controller : /updateRevivalExecutionTimeOracle");							
		int  rowsAffected  = oracleService.updateRevivalExecutionTimeOracle(updateRevivalExecutionTimeOracleDto); 
		System.out.println("Exited controller : /updateRevivalExecutionTimeOracle");

												
		if(rowsAffected>0)
			return new ResponseEntity<>(rowsAffected,HttpStatus.CREATED);
		else
			return new ResponseEntity<>(rowsAffected,HttpStatus.NOT_MODIFIED);
																						
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
