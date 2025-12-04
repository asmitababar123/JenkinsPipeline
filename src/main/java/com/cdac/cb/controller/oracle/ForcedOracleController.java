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

import com.cdac.cb.dto.oracle.PushForcedOutageDateTimeToRealTimeOutageTableDTO;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.service.oracle.ForcedOracleService;
import com.cdac.cb.service.postgres.ForcedOutageService;

@RestController
@RequestMapping(path="/operator")
public class ForcedOracleController
{
	@Autowired
	ForcedOutageService outageService;
	
	@Autowired
	ForcedOracleService oracleService;
	
	@Autowired
	JwtUtil jwtUtil;
	
	// 4.2.1 - Push outage date & time to Reporting Software Database
	// /pushOutageDateTimeToRealTimeOutageTable
	@PutMapping(value="/pushForcedOutageDateAndTimeToReportingSoftwareDatabase") 
	public ResponseEntity<String> pushOutageDateTimeToRealTimeOutageTableHandler(HttpServletRequest httpS,
	@RequestHeader("Authorization") String token, @RequestBody PushForcedOutageDateTimeToRealTimeOutageTableDTO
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
		//boolean oracleInsertionStatus =oracleService.pushOutageDateTimeToRealTimeOutageTable
		//(pushOutageDateTimeToRealTimeOutageTableDto,username);
		//if(oracleInsertionStatus == true)
			//return new ResponseEntity<>("Oracle insertion Status Returned : TRUE",HttpStatus.OK);
		//else
			//return new ResponseEntity<>("No rows were updated... Oracle insertion Status Returned: FALSE",
			//HttpStatus.NOT_MODIFIED);
		
		boolean oracleInsertionStatus=oracleService.pushForcedOutageDateTimeToRealTimeOutageTable
		(pushOutageDateTimeToRealTimeOutageTableDto, username);
		if(oracleInsertionStatus==true)
			return new ResponseEntity<>("Oracle insertion Status Returned: "+oracleInsertionStatus, HttpStatus.OK);
		else
			return new ResponseEntity<>("No rows were updated... Oracle insertion Status Returned: FALSE",
			HttpStatus.NOT_MODIFIED);
	}
	
	// Push revival date & time to Reporting Software Database
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase
	@PutMapping(value="/pushForcedRevivalDateAndTimeToReportingDB")
	public ResponseEntity<String> pushForcedRevivalDateAndTimeToReportingDBHandler(@RequestParam int forcedRequestId)
	{
		System.out.println("inside oracle controller....");
		boolean revivalTimeUpdationStatus=oracleService.pushForcedRevivalDateAndTimeToReportingDB(forcedRequestId);
		
		if(revivalTimeUpdationStatus==true)
			return new ResponseEntity<>("No. of rows affected in both DBs>0 ..!", HttpStatus.OK);
		else
			return new ResponseEntity<>("No. of rows affected in either of the databases Returned=0 ..!",
			HttpStatus.NOT_MODIFIED);
	}
}
