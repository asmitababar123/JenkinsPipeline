package com.cdac.cb.controller.oracle;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.cb.dto.oracle.PushEmergencyOutageDateTimeToRealTimeOutageTableDTO;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.service.oracle.EmergencyOracleService;
import com.cdac.cb.service.postgres.EmergencyOutageService;

@RestController
@RequestMapping(path="/operator")
public class EmergencyOracleController
{
	@Autowired
	EmergencyOutageService emergencyOutageService;
	
	@Autowired
	EmergencyOracleService oracleService;
	
	@Autowired
	JwtUtil jwtUtil;
	
	// 4.2.1 - Push outage date & time to Reporting Software Database
	// /pushOutageDateTimeToRealTimeOutageTable
	@PutMapping(value="/pushEmergencyOutageDateAndTimeToReportingSoftwareDatabase") 
	public ResponseEntity<String> pushOutageDateTimeToRealTimeOutageTableHandler(HttpServletRequest httpS,
	@RequestHeader("Authorization") String token, @RequestBody PushEmergencyOutageDateTimeToRealTimeOutageTableDTO
	pushOutageDateTimeToRealTimeOutageTableDto)
	{
		// Extracting ip and username
		System.out.println("===ip : "+httpS.getRemoteAddr());
		if (token.startsWith("Bearer "))
            token=token.substring(7);
		String username=jwtUtil.getUsernameFromToken(token);
		System.out.println("UserName= "+username);
		// **************************
		
		System.out.println("inside oracle controller....");
		//boolean oracleInsertionStatus  = oracleService.pushOutageDateTimeToRealTimeOutageTable
		//(pushOutageDateTimeToRealTimeOutageTableDto,username);
		//if(oracleInsertionStatus == true)
			//return new ResponseEntity<>("Oracle insertion Status Returned : TRUE",HttpStatus.OK);
		//else
			//return new ResponseEntity<>("No rows were updated... Oracle insertion Status Returned: FALSE",
			//HttpStatus.NOT_MODIFIED);
		
		boolean oracleInsertionStatus=oracleService.pushEmergencyOutageDateTimeToRealTimeOutageTable
		(pushOutageDateTimeToRealTimeOutageTableDto, username);
		if(oracleInsertionStatus==true)
			return new ResponseEntity<>("Oracle insertion Status Returned: "+oracleInsertionStatus, HttpStatus.OK);
		else
			return new ResponseEntity<>("No rows were updated... Oracle insertion Status Returned: FALSE",
			HttpStatus.NOT_MODIFIED);
	}
	
	// Push revival date & time to Reporting Software Database
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase
	@PutMapping(value="/pushEmergencyRevivalDateAndTimeToReportingDB")
	public ResponseEntity<String> pushEmergencyRevivalDateAndTimeToReportingDBHandler(@RequestParam int emergencyRequestId)
	{
		System.out.println("inside oracle controller....");
		boolean revivalTimeUpdationStatus=oracleService.pushEmergencyRevivalDateAndTimeToReportingDB(emergencyRequestId);
		
		if(revivalTimeUpdationStatus==true)
			return new ResponseEntity<>("No. of rows affected in both DBs>0 ..!", HttpStatus.OK);
		else
			return new ResponseEntity<>("No. of rows affected in either of the databases Returned=0 ..!",
			HttpStatus.NOT_MODIFIED);
	}
}
