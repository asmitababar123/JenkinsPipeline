package com.cdac.cb.controller.oracle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.cb.config.ConfigUtil;
import com.cdac.cb.dto.oracle.PushOutageDateTimeToRealTimeOutageTableDto;
import com.cdac.cb.dto.oracle.PushOutageDateTimeToRealTimeOutageTableOutput;
import com.cdac.cb.dto.oracle.TestingDto;
import com.cdac.cb.dto.postgres.ShowingTheConsentRequestedRequestsOpportunityDto;
import com.cdac.cb.model.postgres.ConfigJson;
import com.cdac.cb.model.postgres.HistoryOfSentMailsResponseDto;
import com.cdac.cb.repository.oracle.OracleRepo;
import com.cdac.cb.repository.oracle.TestingRepo;
import com.cdac.cb.repository.postgres.ApprovedOutageRepo;
import com.cdac.cb.service.oracle.OracleService;
import com.cdac.cb.service.postgres.GeneralMailService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import com.fasterxml.jackson.core.type.TypeReference;


@RestController
//@CrossOrigin
@RequestMapping(path = "/operator")
public class OracleTestController {
	
	
	
	@Autowired
	TestingRepo testingRepo;
	
	
	// Test Controller 			ss
	// /test
	@GetMapping(value = "/testing")
	public ResponseEntity<?> testingHandler() {
																									
																				
		System.out.println("Inside controller S : testingHandler()");							 
		List<TestingDto> l  = new ArrayList<>();
//		List<TestingDto> l  = testingRepo.realTimeOutage();
		
//		data printing to database
		
		try {
        	
            Path rootPath = Paths.get("").toAbsolutePath();
            Path parentPath = rootPath.getParent();
            Path configFilePath = parentPath.resolve("config.json");
            boolean flag =true;
            while(flag) {
            	if (Files.exists(configFilePath)) {
            		flag=false;
            		
            		ObjectMapper objectMapper = new ObjectMapper();
            		try {
					
            			String configFilePathStr = configFilePath.toString();
            			System.out.println("********** "+configFilePath);
            			ConfigJson data = objectMapper.readValue(new File(configFilePathStr),ConfigJson.class);
            			System.out.println(" ");
            			System.out.println("DATAAAAA                   "+data);
            			System.out.println(" ");
            			
            			
            		} catch (Exception e) {
            			// TODO: handle exception
            			System.out.println(" exception occured while extracting data from config.json");
            			e.printStackTrace();
					
            		}
            	
            	
            	

            	} else {
            		parentPath = parentPath.getParent();
            		configFilePath = parentPath.resolve("config.json");
            	}
            	
            }

        } catch (Exception e) {
        	System.out.println("Exception occured while extracting configFilePath....");
            e.printStackTrace();
            System.exit(1);
        }
		
		
//		*************************
		
		
		
		
		
		
		System.out.println("Inside controller E : testingHandler()");
																
		if(l.size()>0)
			return new ResponseEntity<>(l,HttpStatus.OK);
		else
			return new ResponseEntity<>(l,HttpStatus.NOT_FOUND);
																										
	}
	
	
	
	
	
	@Autowired
	OracleService oracleService;
	
	@Autowired
	OracleRepo  oracleRepo;
	
	@Autowired
	GeneralMailService generalMailService;
	
	
	
	@Autowired
	private ApprovedOutageRepo approvedOutageRepo;
	
	// TEST 3
	@GetMapping(value = "/test3")
//	public ResponseEntity<?> test3Handler( HttpServletRequest httpS, @RequestHeader("Authorization") String token,
//			@RequestBody PushOutageDateTimeToRealTimeOutageTableDto pushOutageDateTimeToRealTimeOutageTableDto) {
	public ResponseEntity<?> test3Handler(){
						
		

		
																				
		System.out.println("Inside controller Start.. : /test3 ");
		String emailSubject = "WRLDC : Asking For Consent";
		String emailBody = "You are asked consent for = ##### requestID, please respond ASAP...";
		List<String> sendTo = Arrays.asList("akki.bondar@gmail.com","codebook@cdac.in");
		int[] requestedUserId = {143, 150, 1};																
//		List<String> response  = generalMailService.emailService(emailSubject,emailBody,sendTo); 
		List<String> response  = approvedOutageRepo.extractEmailIdFromUserIds(requestedUserId);; 
		System.out.println("email ids = "+response.toString());
		
		if(response.size()>0)
			return new ResponseEntity<>(response,HttpStatus.OK);
		else
			return new ResponseEntity<>("default",HttpStatus.NOT_FOUND);
//																					
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
