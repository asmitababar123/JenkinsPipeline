package com.cdac.cb.service.oracle;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdac.cb.dto.oracle.GetOutageTagFromOracleDTO;
import com.cdac.cb.dto.oracle.PushForcedOutageDateTimeToRealTimeOutageTableDTO;
import com.cdac.cb.dto.oracle.PushForcedOutageDateTimeToRealTimeOutageTableOutput;
import com.cdac.cb.dto.postgres.GetAllForcedRemarksDTO;
import com.cdac.cb.repository.oracle.AutoReclosureOracleRepository;
import com.cdac.cb.repository.oracle.ForcedOracleRepo;
import com.cdac.cb.repository.postgres.ForcedOutageRepo;

@Service
public class ForcedOracleService
{
	@Autowired
	private ForcedOracleRepo forcedOracleRepo;
	
	@Autowired
	private ForcedOutageRepo forcedOutageRepo;
	
	//@Autowired
	//private EmergencyOutageRepo emergencyOutageRepo;
	
	@Autowired
	private AutoReclosureOracleRepository autoReclosureOracleRepository;
	
	//Get list of tags for forced outage
	public List<GetOutageTagFromOracleDTO> getForcedOutageTagsFromOracle()
	{
		List<GetOutageTagFromOracleDTO> res=null;
		int shutdownTypeId=autoReclosureOracleRepository.getReclosureShutdownTypeId();
		
		try
		{
			res=forcedOracleRepo.getForcedOutageTagsFromOracleRepo(shutdownTypeId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in getForcedOutageTagsFromOracle ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	//Get list of tags for forced outage
	/*public List<GetOutageTagFromOracleDTO> getForcedOutageTagsFromOracleForSTRequest()
	{
		List<GetOutageTagFromOracleDTO> res=null;
		List<GetOutageTagFromOracleDTO> resToFE=new ArrayList<>();
		int shutdownTypeId=autoReclosureOracleRepository.getReclosureShutdownTypeId();
		
		try
		{
			res=forcedOracleRepo.getForcedOutageTagsFromOracleRepo(shutdownTypeId);
			for(GetOutageTagFromOracleDTO getOutageTagFromOracleDTO:res)
			{
				if(getOutageTagFromOracleDTO.getNAME().equalsIgnoreCase("Voltage Regulation")||
				getOutageTagFromOracleDTO.getNAME().equalsIgnoreCase("Manually opened due to High Voltage"))
					resToFE.add(getOutageTagFromOracleDTO);
			}
		}
		catch(Exception e)
		{
			System.out.println("Exception in getForcedOutageTagsFromOracleForRequests ...");
			e.printStackTrace();
		}
		
		return resToFE;
	}*/
	
	// 4.2.1 - Push outage date & time to Reporting Software Database
	// /pushForcedOutageDateTimeToRealTimeOutageTable	
	public boolean pushForcedOutageDateTimeToRealTimeOutageTable(PushForcedOutageDateTimeToRealTimeOutageTableDTO
	pushForcedOutageDateTimeToRealTimeOutageTable, String username)
	{
		int forcedRequestId=pushForcedOutageDateTimeToRealTimeOutageTable.getForcedRequestId();
		boolean oracleInsertionStatus=false;
		boolean postgresUpdationStatus=false;
		Integer userId=-1; // this signifies default userId
		PushForcedOutageDateTimeToRealTimeOutageTableOutput pushForcedOutageDateTimeToRealTimeOutageTableOutput=null;
		System.out.println("Entering service layer ... pushForcedOutageDateTimeToRealTimeOutageTable()");
		
		System.out.println("forcedRequestId="+forcedRequestId);
		
		// Extracting (max+1) fom Oracle Database
		long maxId=-1; // default value for debugging
		
		try
		{
			//maxId=forcedOutageRepo.extractMaxIdFromOracleRepo();
			maxId=autoReclosureOracleRepository.getOracleRTOTableMaxId();
			System.out.println("maxId extracted ="+maxId);
		}
		catch (Exception e)
		{
			System.out.println("Exception Occured while extracting maxId from Oracle ...");
			e.printStackTrace();
		}
		
		// extracting userId...
		try
		{
			userId=forcedOutageRepo.fetchRequesterIdRepo(username);
			System.out.println("User ID extracted = "+userId);
		}
		catch (Exception e)
		{
			System.out.println("Exception occured while extracting userId="+userId);
			e.printStackTrace();
		}
		
		// Extracting Data to be fed in Oracle
		try
		{
			System.out.println("Extracting Data to be fed in Oracle ... ");
			pushForcedOutageDateTimeToRealTimeOutageTableOutput=forcedOutageRepo.extractDataToBeFedInOracleRepo(forcedRequestId);
			System.out.println("DATA extracted for shutdown_request_id= "
			+pushForcedOutageDateTimeToRealTimeOutageTableOutput.getForced_request_id());
		}
		catch (Exception e)
		{
			System.out.println("Exception occured while extracting data from approvedOutage table ... ");
			e.printStackTrace();
		}
		
		//extracting time from date time
		LocalDateTime outageDateTime=pushForcedOutageDateTimeToRealTimeOutageTableOutput.getCb_outage_code_execution_time();
		LocalDateTime outageDate = outageDateTime;
		DateTimeFormatter timeFormatter=DateTimeFormatter.ofPattern("HH:mm");
		String outageTimeString=null;
		
		if(outageDateTime!=null)
		{
			outageTimeString=outageDateTime.format(timeFormatter);
			System.out.println("Extracted String Outage Time: "+outageTimeString);
		}
		else
			System.out.println("extracted cb_outage_code_execution_time is null");
 
		// ***********************************
		
		// Extracting regionId :
		/*int regionIdPG=-1; // default regionId for debugging
		try
		{
			regionIdPG=emergencyOutageRepo.getRegionIdFromUserDetailsTableRepo(username.toLowerCase());
			System.out.println("extracted regionId="+regionIdPG);
		}
		catch (Exception e)
		{
			System.out.println("Exception Occured while extracting regionId ...");
			e.printStackTrace();
		}*/
		//**********************
		
		// Data extractedInsertion in Oracle Database
			// maxId  extracted
			// userId extracted
			// complete row extracted for requestId
		
		long id=maxId;
		int entityId=pushForcedOutageDateTimeToRealTimeOutageTableOutput.getEntity_id();
		int elementId=pushForcedOutageDateTimeToRealTimeOutageTableOutput.getElement_id();
 
		int createdBy=123;
		int modifiedBy=123;
		int regionIdORA=4;
		GetAllForcedRemarksDTO remarks=forcedOutageRepo.getAllForcedRemarksRepo(forcedRequestId);
		//String reason=remarks.getRequester_remarks()+remarks.getStakeholder_vr_reason();
		StringBuilder reasonBuilder=new StringBuilder();
		
		if(remarks.getRequester_remarks()!=null)
			reasonBuilder.append(remarks.getRequester_remarks());
		else if(remarks.getStakeholder_vr_reason()!=null)
			reasonBuilder.append(remarks.getStakeholder_vr_reason());
		
		String reason=reasonBuilder.toString();
		System.out.println("Oracle reason: "+reason);
		
		String elementName=pushForcedOutageDateTimeToRealTimeOutageTableOutput.getElement_name();
		int shutdownTypeId=0;
		Long reasonId=null;
		try
		{
			shutdownTypeId=autoReclosureOracleRepository.getReclosureShutdownTypeId();
			reasonId=autoReclosureOracleRepository.getMaxIdOutageReason(shutdownTypeId, reason);
			autoReclosureOracleRepository.insertReclosureReason(reasonId+1, shutdownTypeId, reason);
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetching shutdown type id.");
			e.printStackTrace();
		}
		int shutdownTagId=pushForcedOutageDateTimeToRealTimeOutageTableOutput.getFr_reason_id();
		// forcedRequestId extracted
		
		System.out.println("Data that will be extracted into the Oracle as folows : ");
		
		System.out.println("id  maxId="+id);
		System.out.println("EntityId="+entityId);
		System.out.println("ElementId="+elementId);
		System.out.println("outageDate="+outageDateTime);
		System.out.println("outageTime="+outageTimeString);
		System.out.println("createdBy="+createdBy);
		System.out.println("modifiedBy="+modifiedBy);
		System.out.println("regionId="+regionIdORA);
		System.out.println("elementName="+elementName);
		System.out.println("forcedRequestId="+forcedRequestId);
		System.out.println("shutdownTypeId="+shutdownTypeId);
		System.out.println("shutdownTagId="+shutdownTagId);
		System.out.println("reasonId="+reasonId+1);
		
		// checking if all the fields are not null
		
		if(id>=0 && entityId>=0 && elementId>=0 && outageDate!=null && outageTimeString!=null && createdBy>=0 &&
		modifiedBy>=0 && regionIdORA>=0 && elementName!=null && forcedRequestId>=0 && reasonId>0)
		{
			// this block will execute only if all the fields are populated correctly
			System.out.println("All fields are correctly populated ... ");
			
			try
			{
				forcedOracleRepo.oracleInsertionRepo(id, entityId, elementId, outageDateTime, outageTimeString, elementName,
				shutdownTypeId, shutdownTagId, reasonId+1, createdBy, modifiedBy, regionIdORA);
				oracleInsertionStatus=true;	
			}
			catch (Exception e)
			{
				System.out.println("Exception occured while inserting Data in Oracle - REAL TIME OUTAGE table ");
				e.printStackTrace();
				oracleInsertionStatus=false;
			}
		}
		else
		{
			System.out.println("Some of the fields might be 0 or null so insertion could not occur");
			oracleInsertionStatus=false;
		}
		
		// if data successfully inserted in Oracle then only postgres will be updated
		
		if(oracleInsertionStatus==true)
		{
			// oracle_record_id=maxId/id
			try
			{
				int rowsAffected=forcedOutageRepo.updatingPostgresAfterOracleInsertionRepo(id,forcedRequestId);
				System.out.println("No of rows affected="+rowsAffected);
				postgresUpdationStatus=true;
			}
			catch (Exception e)
			{
				System.out.println("Exception occured while Updating Postgresql after insertion in Oracle ");
				postgresUpdationStatus=false;
			}
		}
		else
		{
			System.out.println("Since Insertion in Oracle - REAL TIME OUTAGE TABLE failed, updation in postgresql will"
			+ "also be blocked");
			postgresUpdationStatus=false;
		}
		
		System.out.println("Exiting service layer ... pushForcedOutageDateTimeToRealTimeOutageTable()");
		
		if(oracleInsertionStatus==true && postgresUpdationStatus==true)
			return true;
		else
			return false;
	}
	
	
	
	
	
	
	
	
	// Push revival date & time to Reporting Software Database
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase
	public boolean pushForcedRevivalDateAndTimeToReportingDB(Integer forcedRequestId)
	{
		System.out.println("Entering Service layer ... pushRevivalDateAndTimeToReportingSoftwareDatabase()");
		int rowsUpdatedinPostgreSQL=0, rowsUpdatedinOracle=0;
		
		try
		{
			// extracting revival date and revival time 
			
			LocalDateTime cbRevivalCodeExecutionTime=forcedOutageRepo.getCbRevivalCodeExecutionTimeRepo(forcedRequestId);
			DateTimeFormatter formatter=DateTimeFormatter.ofPattern("HH:mm");
			
			LocalDateTime revivalDate=cbRevivalCodeExecutionTime;
			String revivalTime=cbRevivalCodeExecutionTime.format(formatter);
			
			//.........................................
			
			// Updation in Oracle
			
			long forcedOracleId=forcedOutageRepo.fetchForcedOracleIdRepo(forcedRequestId);
			System.out.println(forcedOracleId);
			
			rowsUpdatedinOracle=forcedOracleRepo.updateRevivalDateTimeinOracle(revivalDate, revivalTime, forcedOracleId);
			System.out.println("rowsUpdatedinOracle: "+rowsUpdatedinOracle);
			//.....................
			
			// updation in postgres
			
			if(rowsUpdatedinOracle>0)
			{
				rowsUpdatedinPostgreSQL=forcedOutageRepo.updateRevivalDateTimeinPostgres(forcedRequestId);
				System.out.println("rowsUpdatedinPostgreSQL: "+rowsUpdatedinPostgreSQL);
			}
			else
			{
				System.out.println("Oracle query failed for revival time request id: "+forcedRequestId);
			}
			//.....................
		}
		catch(Exception e)
		{
			System.out.println("Exception occured at service layer ... pushRevivalDateAndTimeToReportingSoftwareDatabase()");
			e.printStackTrace();
		}
		
		System.out.println("Exiting service layer ... pushRevivalDateAndTimeToReportingSoftwareDatabase()");

		if(rowsUpdatedinPostgreSQL>0 && rowsUpdatedinOracle>0) 
			return true;
		else
			return false;
	}
}
