package com.cdac.cb.service.oracle;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.cdac.cb.dto.oracle.PushTrippingOutageToOracleOutput;
import com.cdac.cb.repository.oracle.AutoReclosureOracleRepository;
import com.cdac.cb.repository.postgres.ElementTripRepo;
import com.cdac.cb.repository.postgres.EmergencyOutageRepo;

@Service
public class ElementTrippingOracleService
{
	@Autowired
	private ElementTripRepo trippingRepo;
	
	@Autowired
	private EmergencyOutageRepo emergencyOutageRepo;
	
	@Autowired
	private AutoReclosureOracleRepository reclosureOracleRepo;
	
	public boolean pushOracleTrippingOutage(Integer tripEventId, String username, String remarks)
	{
		boolean oracleInsertionStatus=false, postgresUpdationStatus=false;
		Integer userId=-1;
		PushTrippingOutageToOracleOutput pushTrippingOutageToOracleOutput=null;
		
		System.out.println("Push to oracle trip event ID: "+tripEventId);
		System.out.println("Currently logged-in user: "+username);
		
		//Get a new record ID to insert into Oracle
		long maxId=-1;
		
		try
		{
			//maxId=emergencyOutageRepo.extractMaxIdFromOracleRepo();
			maxId=reclosureOracleRepo.getOracleRTOTableMaxId();
			System.out.println("Record ID to be inserted into Oracle: "+maxId);
		}
		catch (Exception e)
		{
			System.out.println("Exception occured while getting a new record ID from PostgreSQL which was to be pushed to"
			+ "Oracle ...");
			e.printStackTrace();
		}
		
		//Get the user ID of currently logged-in user from username
		try
		{
			userId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(username);
			System.out.println("User ID of "+username+": "+userId);
		}
		catch (Exception e)
		{
			System.out.println("Exception occured while getting user ID for username "+username+" ...");
			e.printStackTrace();
		}
		
		// Extracting Data to be fed in Oracle
		try
		{
			System.out.println("Extracting Data to be fed in Oracle ... ");
			pushTrippingOutageToOracleOutput=trippingRepo.extractDataToBeFedInOracleRepo(tripEventId);
			System.out.println("Tripping event ID to be pushed to Oracle: "
			+pushTrippingOutageToOracleOutput.getElement_trip_event_id());
		}
		catch (Exception e)
		{
			System.out.println("Exception occured while fetching data from element tripping table in PostgreSQL ...");
			e.printStackTrace();
		}
		
		//extracting time from date time for outage
		LocalDateTime outageDateTime=pushTrippingOutageToOracleOutput.getElement_trip_time();
		LocalDateTime outageDate=outageDateTime;
		DateTimeFormatter timeFormatter=DateTimeFormatter.ofPattern("HH:mm");
		String outageTimeString=null;
		
		if(outageDateTime!=null)
		{
			outageTimeString=outageDateTime.format(timeFormatter);
			System.out.println("String outage time to be pushed to Oracle: "+outageTimeString);
		}
		else
			System.out.println("Element trip time is null for "+tripEventId);
		
		//extracting time from date time for expected
		LocalDateTime expectedDateTime=pushTrippingOutageToOracleOutput.getExpected_revival_time();
		LocalDateTime expectedDate=expectedDateTime;
		String expectedTimeString=null;
		
		if(expectedDateTime!=null)
		{
			System.out.println("Expected revival date to be pushed to Oracle: "+expectedDate.toString());
			expectedTimeString=expectedDateTime.format(timeFormatter);
			System.out.println("String expected revival time to be pushed to Oracle: "+expectedTimeString);
		}
		else
			System.out.println("Expected revival time is null for "+tripEventId);
		
		//Get region ID of currently logged-in user
		/*int regionIdPG=-1;
		try
		{
			regionIdPG=emergencyOutageRepo.getRegionIdFromUserDetailsTableRepo(username.toLowerCase());
			System.out.println("Region ID of "+username+": "+regionIdPG);
		}
		catch (Exception e)
		{
			System.out.println("Exception occured while getting region ID of "+username+" ...");
			e.printStackTrace();
		}*/
		
		//Compile all the tripping outage data that is to be pushed to Oracle
		long id=maxId;
		Integer entityId=pushTrippingOutageToOracleOutput.getEntity_id();
		Integer elementId=pushTrippingOutageToOracleOutput.getElement_id();
		int createdBy=123;
		int modifiedBy=123;
		int regionIdORA=4;
		String elementName=pushTrippingOutageToOracleOutput.getElement_name();
		int shutdownTypeId=0;
		int outageTagId=0;
		Long reasonId=null;
		try
		{
			shutdownTypeId=reclosureOracleRepo.getReclosureShutdownTypeId();
			outageTagId=reclosureOracleRepo.getTrippingShutdownTagId(shutdownTypeId);
			reasonId=reclosureOracleRepo.getMaxIdOutageReason(shutdownTypeId, remarks);
			reclosureOracleRepo.insertReclosureReason(reasonId+1, shutdownTypeId, remarks);
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetching shutdown type id, fetching outage tag id or inserting reason id.");
			e.printStackTrace();
		}
		
		System.out.println("Element tripping outage data to be pushed to Oracle:");
		System.out.println("New record ID: "+id);
		System.out.println("Entity ID: "+entityId);
		System.out.println("Element ID: "+elementId);
		System.out.println("Outage date: "+outageDate);
		System.out.println("Outage time: "+outageTimeString);
		System.out.println("Created by: "+createdBy);
		System.out.println("Modified by: "+modifiedBy);
		System.out.println("Region ID: "+regionIdORA);
		System.out.println("Element name: "+elementName);
		System.out.println("Tripping event ID: "+tripEventId);
		System.out.println("Tripping shutdown type ID: "+shutdownTypeId+" (FORCED-RTO in Oracle)");
		System.out.println("Expected revival date: "+expectedDate);
		System.out.println("Expected revival time: "+expectedTimeString);
		System.out.println("Shutdown tag id: "+outageTagId);
		
		//Check if all the fields are populated
		
		if(id>=0 && entityId>=0 && elementId>=0 && outageDate!=null && outageTimeString!=null && createdBy>=0 && modifiedBy>=0
		&& regionIdORA>=0 && elementName!=null && tripEventId>=0 && shutdownTypeId>0 && outageTagId>0 && reasonId>0)
		{
			System.out.println("All fields are populated ...");
			
			try
			{
				reclosureOracleRepo.oracleInsertionRepo(id, entityId, elementId, outageDate, outageTimeString, elementName,
				shutdownTypeId, expectedDate, expectedTimeString, createdBy, modifiedBy, regionIdORA, outageTagId, reasonId+1);
				oracleInsertionStatus=true;	
			}
			catch (Exception e)
			{
				System.out.println("Exception occured while inserting data into Oracle ...");
				e.printStackTrace();
				oracleInsertionStatus=false;
			}
		}
		else
		{
			System.out.println("Values of some of the fields might be 0 or null, so insertion into Oracle failed.");
			oracleInsertionStatus=false;
		}
		
		//If data is successfully inserted into Oracle then only PostgreSQL will be updated
		if(oracleInsertionStatus==true)
		{
			try
			{
				int rowsAffected=trippingRepo.updatingPostgresAfterOracleInsertionRepo(id, tripEventId);
				System.out.println("No of rows affected="+rowsAffected);
				postgresUpdationStatus=true;
			}
			catch (Exception e)
			{
				System.out.println("Exception occured while updating PostgreSQL after insertion in Oracle ...");
				postgresUpdationStatus=false;
				e.printStackTrace();
			}
				
		}
		else
		{
			System.out.println("Since insertion in Oracle failed, updation in PostgreSQL will also be blocked.");
			postgresUpdationStatus=false;
		}
		
		if(oracleInsertionStatus==true && postgresUpdationStatus==true)
			return true;
		else
			return false;
		
	}
	
	/*public boolean pushOracleTrippingRevival(Integer tripEventId)
	{
		int rowsUpdatedInPostgreSQL=0, rowsUpdatedInOracle=0;
		
		try
		{
			//Get revival date an time of tripped element 
			LocalDateTime cbRevivalCodeExecutionTime=trippingRepo.getTrippingRevivalTimeForOracleRepo(tripEventId);
			DateTimeFormatter formatter=DateTimeFormatter.ofPattern("HH:mm");
			LocalDateTime revivalDate=cbRevivalCodeExecutionTime;
			String revivalTime=cbRevivalCodeExecutionTime.format(formatter);
			
			//Get Oracle record ID of the required tripping event ID created while adding outage into Oracle
			long tripEventOracleId=trippingRepo.fetchTripEventOracleIdRepo(tripEventId);
			
			rowsUpdatedInOracle=emergencyOracleRepo.updateRevivalDateTimeinOracle(revivalDate, revivalTime, tripEventOracleId);
			System.out.println("Rows updated in Oracle: "+rowsUpdatedInOracle);
			
			//Update revival push to Oracle status in PostgreSQL			
			rowsUpdatedInPostgreSQL=trippingRepo.updateRevivalDateTimeinPostgres(tripEventId);
			System.out.println("Rows updated in PostgreSQL: "+rowsUpdatedInPostgreSQL);
		}
		catch(Exception e)
		{
			System.out.println("Exception in pushOracleTrippingRevival ...");
			e.printStackTrace();
		}

		if(rowsUpdatedInPostgreSQL>0 && rowsUpdatedInOracle>0) 
			return true;
		else
			return false;
	}*/
}
