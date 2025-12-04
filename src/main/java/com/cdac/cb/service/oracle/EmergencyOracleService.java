package com.cdac.cb.service.oracle;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdac.cb.dto.oracle.FetchOwnersForcedEmergencyDTO;
import com.cdac.cb.dto.oracle.GetOutageTagFromOracleDTO;
import com.cdac.cb.dto.oracle.OracleVerificationForIssueCodeDto;
import com.cdac.cb.dto.oracle.PushEmergencyOutageDateTimeToRealTimeOutageTableDTO;
import com.cdac.cb.dto.oracle.PushEmergencyOutageDateTimeToRealTimeOutageTableOutput;
import com.cdac.cb.dto.postgres.GetAllRemarksEmergencyDTO;
import com.cdac.cb.repository.oracle.AutoReclosureOracleRepository;
import com.cdac.cb.repository.oracle.EmergencyOracleRepo;
import com.cdac.cb.repository.postgres.EmergencyOutageRepo;

@Service
public class EmergencyOracleService 
{
	@Autowired
	private EmergencyOracleRepo emergencyOracleRepo;
	
	@Autowired
	private EmergencyOutageRepo emergencyOutageRepo;
	
	@Autowired
	private AutoReclosureOracleRepository autoReclosureOracleRepository;
	
	//Get shutdown tags for emergency outage
	public List<GetOutageTagFromOracleDTO> getEmergencyOutageTags()
	{
		List<GetOutageTagFromOracleDTO> res=null;
		int shutdownTypeId=emergencyOracleRepo.getShutdownTypeIdEmergency();
		
		try
		{
			res=emergencyOracleRepo.getEmergencyOutageTagsRepo(shutdownTypeId);
		}
		catch(Exception e)
		{
			System.out.println("Exception in getEmergencyOutageTags from Oracle ...");
			e.printStackTrace();
		}
		
		return res;
	}
	
	// 4.2.1 - Push outage date & time to Reporting Software Database
	// /pushEmergencyOutageDateTimeToRealTimeOutageTable	
	public boolean pushEmergencyOutageDateTimeToRealTimeOutageTable(PushEmergencyOutageDateTimeToRealTimeOutageTableDTO
	pushEmergencyOutageDateTimeToRealTimeOutageTable, String username)
	{
		int emergencyRequestId=pushEmergencyOutageDateTimeToRealTimeOutageTable.getEmergencyRequestId();
		boolean oracleInsertionStatus=false;
		boolean postgresUpdationStatus=false;
		Integer userId=-1; // this signifies default userId
		PushEmergencyOutageDateTimeToRealTimeOutageTableOutput pushEmergencyOutageDateTimeToRealTimeOutageTableOutput=null;
		System.out.println("Entering service layer ... pushEmergencyOutageDateTimeToRealTimeOutageTable()");
		
		System.out.println("emergencyRequestId="+emergencyRequestId);
		System.out.println("Login user: "+username);
		
		// Extracting (max+1) fom Oracle Database
		long maxId=-1; // default value for debugging
		
		try
		{
			//maxId=emergencyOutageRepo.extractMaxIdFromOracleRepo();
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
			userId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(username);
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
			pushEmergencyOutageDateTimeToRealTimeOutageTableOutput=emergencyOutageRepo.extractDataToBeFedInOracleRepo
			(emergencyRequestId);
			System.out.println("DATA extracted for emergencyRequestId= "
			+pushEmergencyOutageDateTimeToRealTimeOutageTableOutput.getEmergency_request_id());
		}
		catch (Exception e)
		{
			System.out.println("Exception occured while extracting data from approvedOutage table ... ");
			e.printStackTrace();
		}
		
		//extracting time from date time
		LocalDateTime outageDateTime=pushEmergencyOutageDateTimeToRealTimeOutageTableOutput.getCb_outage_code_execution_time();
		LocalDateTime outageDate=outageDateTime;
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
			regionIdPG=emergencyOutageRepo.getRegionIdFromUserDetailsTableRepo(username);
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
		Integer entityId=pushEmergencyOutageDateTimeToRealTimeOutageTableOutput.getEntity_id();
		Integer elementId=pushEmergencyOutageDateTimeToRealTimeOutageTableOutput.getElement_id();
 
		int createdBy=123;
		int modifiedBy=123;
		int regionIdORA=4;
		
		GetAllRemarksEmergencyDTO allRemarks=emergencyOutageRepo.getAllRemarksEmergencyRepo(emergencyRequestId);
		
		/*String oracleReason=allRemarks.getEmergency_outage_reason()+allRemarks.getOutage_code_issue_remarks()+
				allRemarks.getOutage_impact_area()+allRemarks.getRequester_remarks()+allRemarks.getSldc_remarks()+
				allRemarks.getUtility_remarks();*/
		
		StringBuilder oracleReasonBuilder = new StringBuilder();

		if (allRemarks.getEmergency_outage_reason() != null)
		    oracleReasonBuilder.append(allRemarks.getEmergency_outage_reason());

		if (allRemarks.getOutage_code_issue_remarks() != null)
		    oracleReasonBuilder.append(allRemarks.getOutage_code_issue_remarks());

		if (allRemarks.getOutage_impact_area() != null)
		    oracleReasonBuilder.append(allRemarks.getOutage_impact_area());

		if (allRemarks.getRequester_remarks() != null)
		    oracleReasonBuilder.append(allRemarks.getRequester_remarks());

		if (allRemarks.getSldc_remarks() != null)
		    oracleReasonBuilder.append(allRemarks.getSldc_remarks());

		if (allRemarks.getUtility_remarks() != null)
		    oracleReasonBuilder.append(allRemarks.getUtility_remarks());

		String oracleReason = oracleReasonBuilder.toString();
		System.out.println("oracleReason: "+oracleReason);
		
		String elementName=pushEmergencyOutageDateTimeToRealTimeOutageTableOutput.getElement_name();
		int shutdownTypeId=0;
		Long reasonId=null;
		try
		{
			shutdownTypeId=emergencyOracleRepo.getShutdownTypeIdEmergency();
			reasonId=autoReclosureOracleRepository.getMaxIdOutageReason(shutdownTypeId, oracleReason);
			autoReclosureOracleRepository.insertReclosureReason(reasonId+1, shutdownTypeId, oracleReason);
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetching shutdown type id.");
			e.printStackTrace();
		}
		int shutdownTagId=pushEmergencyOutageDateTimeToRealTimeOutageTableOutput.getOutage_tag_id();
		// emergencyRequestId extracted
		
		System.out.println("Data that will be extracted into the Oracle as folows : ");
		
		System.out.println("id  maxId="+id);
		System.out.println("EntityId="+entityId);
		System.out.println("ElementId="+elementId);
		System.out.println("outageDate="+outageDate);
		System.out.println("outageTime="+outageTimeString);
		System.out.println("createdBy="+createdBy);
		System.out.println("modifiedBy="+modifiedBy);
		System.out.println("regionId="+regionIdORA);
		System.out.println("elementName="+elementName);
		System.out.println("emergencyRequestId="+emergencyRequestId);
		System.out.println("shutdownTypeId="+shutdownTypeId);
		System.out.println("shutdownTagId="+shutdownTagId);
		System.out.println("newReasonId="+reasonId+1);
		
		// checking if all the fields are not null
		
		if(id>=0 && entityId>=0 && elementId>=0 && outageDate!=null && outageTimeString!=null && createdBy>=0 && modifiedBy>=0
		&& regionIdORA>=0 && elementName!=null && emergencyRequestId>=0)
		{
			// this block will execute only if all the fields are populated correctly
			System.out.println("All fields are correctly populated ... ");
			
			try
			{
				emergencyOracleRepo.oracleInsertionRepo(id, entityId, elementId, outageDate, outageTimeString, elementName,
				shutdownTypeId, shutdownTagId, createdBy, modifiedBy, regionIdORA, reasonId+1);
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
				int rowsAffected=emergencyOutageRepo.updatingPostgresAfterOracleInsertionRepo(id,emergencyRequestId);
				System.out.println("No of rows affected="+rowsAffected);
				postgresUpdationStatus=true;
			}
			catch (Exception e)
			{
				System.out.println("Exception occured while Updating Postgresql after insertion in Oracle ");
				postgresUpdationStatus=false;
				e.printStackTrace();
			}
				
		}
		else
		{
			System.out.println("Since Insertion in Oracle - REAL TIME OUTAGE TABLE failed, updation in postgresql will"
			+ "also be blocked");
			postgresUpdationStatus=false;
		}
		
		System.out.println("Exiting service layer ... pushEmergencyOutageDateTimeToRealTimeOutageTable()");
		
		if(oracleInsertionStatus==true && postgresUpdationStatus==true)
			return true;
		else
			return false;
		
	}
	
	// Push revival date & time to Reporting Software Database
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase
	public boolean pushEmergencyRevivalDateAndTimeToReportingDB(Integer emergencyRequestId)
	{
		System.out.println("Entering Service layer ... pushRevivalDateAndTimeToReportingSoftwareDatabase()");
		int rowsUpdatedinPostgreSQL=0, rowsUpdatedinOracle=0;
		
		try
		{
			// extracting revival date and revival time 
			
			LocalDateTime cbRevivalCodeExecutionTime=emergencyOutageRepo.getCbRevivalCodeExecutionTimeRepo(emergencyRequestId);
			DateTimeFormatter formatter=DateTimeFormatter.ofPattern("HH:mm");
			
			LocalDateTime revivalDate=cbRevivalCodeExecutionTime;
			String revivalTime=cbRevivalCodeExecutionTime.format(formatter);
			
			//.........................................
			
			// Updation in Oracle
			
			long emergencyOracleId=emergencyOutageRepo.fetchEmergencyOracleIdRepo(emergencyRequestId);
			
			rowsUpdatedinOracle=emergencyOracleRepo.updateRevivalDateTimeinOracle(revivalDate, revivalTime, emergencyOracleId);
			System.out.println(" rowsUpdatedinOracle="+rowsUpdatedinOracle);
			//.....................
			
			// updation in postgres
			
			if(rowsUpdatedinOracle>0)
			{
				rowsUpdatedinPostgreSQL=emergencyOutageRepo.updateRevivalDateTimeinPostgres(emergencyRequestId);
				System.out.println(" rowsUpdatedinPostgres="+rowsUpdatedinPostgreSQL);
			}
			else
			{
				System.out.println("Oracle query failed for revival time request id: "+emergencyRequestId);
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
	
	//Check if requested element is already out or not
	public List<OracleVerificationForIssueCodeDto> checkElementOutageStatusEmergencyInReportingDB(String elementName)
	{
		List<OracleVerificationForIssueCodeDto> res=null;
		
		try
		{
			res=emergencyOracleRepo.checkElementOutageStatusEmergencyInReportingDBRepo(elementName);
		}
		catch(Exception e)
		{
			System.out.println("Exception in checkElementOutageStatusEmergency service.");
			e.printStackTrace();
		}
		
		return res;
	}
	
	public List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyElement(int elementId, String elementType)
	{
		List<FetchOwnersForcedEmergencyDTO> res=new ArrayList<>();
		List<FetchOwnersForcedEmergencyDTO> resFromRepo=null;
		
		switch(elementType.toLowerCase())
		{
			case "ac_transmission_line_circuit":
				//Get AC transmission line owners
				//System.out.println("Get AC transmission line owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyATLCRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get AC transmission line Point A owners
				//System.out.println("Get AC transmission line Point A owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyATLCSubstationARepo(elementId);
				res.addAll(resFromRepo);
				
				//Get AC transmission line Point B owners
				//System.out.println("Get AC transmission line Point B owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyATLCSubstationBRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "bay":
				//Get bay owners
				//System.out.println("Get bay owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyBayRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get bay substation owners
				//System.out.println("Get bay substation owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyBaySubstationRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "bus":
				//Get bus owners
				//System.out.println("Get bus owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyBusReactorRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get bus substation owners
				//System.out.println("Get bus substation owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyBusRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "bus_reactor":
				//Get bus reactor owners
				//System.out.println("Get bus reactor owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyBusReactorRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get bus reactor substation owners
				//System.out.println("Get bus reactor substation owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyBRSubstationRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "bus reactor":
				//Get bus reactor owners
				//System.out.println("Get bus reactor owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyBusReactorRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get bus reactor substation owners
				//System.out.println("Get bus reactor substation owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyBRSubstationRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "fsc":
				//Get FSC owners
				//System.out.println("Get FSC owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyFSCRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get FSC substation owners
				//System.out.println("Get FSC substation owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyFSCSubstationRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "generating_unit":
				//Get GU owners
				//System.out.println("Get GU owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyGURepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "hvdc_pole":
				//Get HVDC Pole owners
				//System.out.println("Get HVDC Pole owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyHVDCPRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get HVDC Pole substation owners
				//System.out.println("Get HVDC Pole substation owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyHVDCPSubstationRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "hvdc_line_circuit":
				//Get HVDC line circuit owners
				//System.out.println("Get HVDC line circuit owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyHVDCLCRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get HVDC line circuit Point A owners
				//System.out.println("Get HVDC line circuit Point A owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyHVDCLCSubstationARepo(elementId);
				res.addAll(resFromRepo);
				
				//Get HVDC line circuit Point B owners
				//System.out.println("Get HVDC line circuit Point B owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyHVDCLCSubstationBRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "line_reactor":
				//Get line reactor owners
				//System.out.println("Get line reactor owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyLRRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get line reactor substation owners
				//System.out.println("Get line reactor substation owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyLRSubstationRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "tcsc":
				//Get TCSC owners
				//System.out.println("Get TCSC owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyTCSCRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get TCSC substation owners
				//System.out.println("Get TCSC substation owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyTCSCSubstationRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "transformer":
				//Get transformer owners
				System.out.println("Get transformer owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyTransformerRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get TCSC substation owners
				//System.out.println("Get TCSC substation owners");
				resFromRepo=emergencyOracleRepo.fetchOwnersForcedEmergencyTransformerSubstationRepo(elementId);
				res.addAll(resFromRepo);
				break;
			
			default:
				System.out.println("Invalid code type ...");
			break;
		}
		
		return res;
	}
}
