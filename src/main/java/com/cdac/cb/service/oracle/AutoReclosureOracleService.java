package com.cdac.cb.service.oracle;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdac.cb.dto.oracle.PushOracleReclosureDTOOutput;
import com.cdac.cb.repository.oracle.AutoReclosureOracleRepository;
import com.cdac.cb.repository.postgres.AutoRecloserCaseRepo;
import com.cdac.cb.repository.postgres.EmergencyOutageRepo;

@Service
public class AutoReclosureOracleService
{
	@Autowired
	private AutoReclosureOracleRepository autoReclosureOracleRepository;
	
	@Autowired
	private AutoRecloserCaseRepo autoRecloserCaseRepo;
	
	@Autowired
	private EmergencyOutageRepo emergencyOutageRepo;
	
	public boolean pushOracleReclosure(Integer reclosureId, String username, String reason)
	{
		boolean oracleInsertionStatus=false;
		boolean postgresUpdationStatus=false;
		Integer userId=-1;
		PushOracleReclosureDTOOutput pushOracleReclosureDTOOutput=null;
		
		System.out.println("Pushing auto-reclosure case record: "+reclosureId);
		System.out.println("Logged-in username: "+username);
		
		//Fetch a new number from oracle_push_sequence defined in PostgreSQL 
		long maxId=-1;
		
		try
		{
			//maxId=emergencyOutageRepo.extractMaxIdFromOracleRepo();
			maxId=autoReclosureOracleRepository.getOracleRTOTableMaxId();
			System.out.println("Oracle record ID:Auto-reclosure case ID");
			System.out.println(maxId+":"+reclosureId);
		}
		catch (Exception e)
		{
			System.out.println("Exception occured while fetching a new "
					+ "record ID from PostgreSQL to be pushed into Oracle ...");
			e.printStackTrace();
		}
		
		//Get operator/approver user ID by using username as input
		try
		{
			userId=emergencyOutageRepo.getRequesterIdForEmergencyConsentRepo(username);
			System.out.println("User ID of "+username+" is "+userId+" and is to be pushed to Oracle.");
		}
		catch (Exception e)
		{
			System.out.println("Exception occured while getting user ID for "+username+"from PostgreSQL.");
			e.printStackTrace();
		}
		
		//Get the details of the required auto reclosure case from PostgreSQL using reclosure ID as input
		try
		{
			System.out.println("Getting auto-reclosure record details from PostgreSQL that are to be pushed to Oracle ...");
			pushOracleReclosureDTOOutput=autoRecloserCaseRepo.extractDataToBeFedInOracleRepo(reclosureId);
			System.out.println("Auto-reclosure record: "+pushOracleReclosureDTOOutput.getArc_id());
		}
		catch (Exception e)
		{
			System.out.println("Exception occured while fetching data from auto_recloser_case table in PostgreSQL ...");
			e.printStackTrace();
		}
		
		//Get element outage time: element_trip_time column
		LocalDateTime outageDateTime=pushOracleReclosureDTOOutput.getElement_trip_time();
		LocalDateTime outageDate=outageDateTime;
		DateTimeFormatter timeFormatter=DateTimeFormatter.ofPattern("HH:mm");
		String outageTimeString=null;
		
		if(outageDateTime!=null)
		{
			outageTimeString=outageDateTime.format(timeFormatter);
			System.out.println("Element outage time: "+outageTimeString);
		}
		else
			System.out.println("Element outage time is null ...");
			
		//Get element revival time: auto_recloser_time column
		LocalDateTime revivalDateTime=pushOracleReclosureDTOOutput.getAuto_recloser_time();
		LocalDateTime revivalDate=revivalDateTime;
		String revivalTimeString=null;
		
		if(revivalDateTime!=null)
		{
			revivalTimeString=revivalDateTime.format(timeFormatter);
			System.out.println("Element revival time: "+revivalTimeString);
		}
		else
			System.out.println("Element revival time is null ...");
		
		//Get region ID for the logged-in user
		/*int regionIdPG=-1;
		try
		{
			regionIdPG=emergencyOutageRepo.getRegionIdFromUserDetailsTableRepo(username);
			System.out.println("Region ID of logged-in user: "+regionIdPG);
		}
		catch (Exception e)
		{
			System.out.println("Exception occured while region ID of logged-in user from PostgreSQL ...");
			e.printStackTrace();
		}*/
		
		//Finally compile the data to be pushed to Oracle in one place
		long id=maxId;
		Integer entityId=pushOracleReclosureDTOOutput.getEntity_id();
		Integer elementId=pushOracleReclosureDTOOutput.getElement_id();
		int createdBy=123;
		int modifiedBy=123;
		int regionIdORA=4;
		String elementName=pushOracleReclosureDTOOutput.getElement_name();
		int shutdownTypeId=0;
		Long reasonId=null;
		int outageTagId=0;
		try
		{
			shutdownTypeId=autoReclosureOracleRepository.getReclosureShutdownTypeId();
			outageTagId=autoReclosureOracleRepository.getTrippingShutdownTagId(shutdownTypeId);
			reasonId=autoReclosureOracleRepository.getMaxIdOutageReason(shutdownTypeId, reason);
			autoReclosureOracleRepository.insertReclosureReason(reasonId, shutdownTypeId, reason);
		}
		catch(Exception e)
		{
			System.out.println("Exception in fetching shutdown type id or inserting reason id.");
			e.printStackTrace();
		}
		//Reclosure ID already present above
		
		System.out.println("Auto-reclosure record to be pushed to Oracle:");
		System.out.println("Oracle record ID: "+id);
		System.out.println("Entity ID: "+entityId);
		System.out.println("Element ID: "+elementId);
		System.out.println("Outage date: "+outageDate);
		System.out.println("Outage time: "+outageTimeString);
		System.out.println("Created by: "+createdBy);
		System.out.println("Modified by: "+modifiedBy);
		System.out.println("Region ID: "+regionIdORA);
		System.out.println("Element name: "+elementName);
		System.out.println("Revival date="+revivalDate);
		System.out.println("Revival time="+revivalTimeString);
		System.out.println("Auto-reclosure ID: "+reclosureId);
		System.out.println("Reclosure shutdown type ID: "+shutdownTypeId+" (FORCED-RTO) in Oracle.");
		System.out.println("Reason ID: "+reasonId);
		System.out.println("outageTagId: "+outageTagId);
		
		//Before pushing the above data to Oracle, check if all the record values are present
		if
		(
				id>=0 && entityId>=0 && elementId>=0 &&
				outageDate!=null && outageTimeString!=null &&
				createdBy>=0 && modifiedBy>=0 && regionIdORA>=0 &&
				elementName!=null &&
				reclosureId>=0 && shutdownTypeId>0 && reasonId!=null
		)
		{
			System.out.println("Take-off checklist complete ...");
			
			try
			{
				autoReclosureOracleRepository.oracleInsertionRepo
				(
						id, entityId, elementId,
						outageDate, outageTimeString, revivalDate, revivalTimeString,
						createdBy, modifiedBy, regionIdORA,
						elementName,
						shutdownTypeId, reasonId, outageTagId
				);
				oracleInsertionStatus=true;	
			}
			catch (Exception e)
			{
				System.out.println("Crash landing while taking-off from PostgreSQL to Oracle ...");
				e.printStackTrace();
				oracleInsertionStatus=false;
			}
		}
		else
		{
			System.out.println("Please revisit the take-off checklist and start again.");
			oracleInsertionStatus=false;
		}
		
		//If the auto-reclosure record is correctly pushed to Oracle, then update PostgreSQL
		//auto_recloser_case.oracle_updated_time and auto_recloser_case.oracle_record_id
		
		if(oracleInsertionStatus==true)
		{
			try
			{
				int rowsAffected=autoRecloserCaseRepo.updatingPostgresAfterOracleInsertionRepo(id, reclosureId);
				System.out.println("No. of rows updated: "+rowsAffected);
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
	
	/*public List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyElement(int elementId, String elementType)
	{
		List<FetchOwnersForcedEmergencyDTO> res=new ArrayList<>();
		List<FetchOwnersForcedEmergencyDTO> resFromRepo=null;
		
		switch(elementType.toLowerCase())
		{
			case "ac_transmission_line_circuit":
				//Get AC transmission line owners
				//System.out.println("Get AC transmission line owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyATLCRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get AC transmission line Point A owners
				//System.out.println("Get AC transmission line Point A owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyATLCSubstationARepo(elementId);
				res.addAll(resFromRepo);
				
				//Get AC transmission line Point B owners
				//System.out.println("Get AC transmission line Point B owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyATLCSubstationBRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "bay":
				//Get bay owners
				//System.out.println("Get bay owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyBayRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get bay substation owners
				//System.out.println("Get bay substation owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyBaySubstationRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "bus":
				//Get bus owners
				//System.out.println("Get bus owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyBusReactorRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get bus substation owners
				//System.out.println("Get bus substation owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyBusRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "bus_reactor":
				//Get bus reactor owners
				//System.out.println("Get bus reactor owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyBusReactorRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get bus reactor substation owners
				//System.out.println("Get bus reactor substation owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyBRSubstationRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "bus reactor":
				//Get bus reactor owners
				//System.out.println("Get bus reactor owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyBusReactorRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get bus reactor substation owners
				//System.out.println("Get bus reactor substation owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyBRSubstationRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "fsc":
				//Get FSC owners
				//System.out.println("Get FSC owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyFSCRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get FSC substation owners
				//System.out.println("Get FSC substation owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyFSCSubstationRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "generating_unit":
				//Get GU owners
				//System.out.println("Get GU owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyGURepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "hvdc_pole":
				//Get HVDC Pole owners
				//System.out.println("Get HVDC Pole owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyHVDCPRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get HVDC Pole substation owners
				//System.out.println("Get HVDC Pole substation owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyHVDCPSubstationRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "hvdc_line_circuit":
				//Get HVDC line circuit owners
				//System.out.println("Get HVDC line circuit owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyHVDCLCRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get HVDC line circuit Point A owners
				//System.out.println("Get HVDC line circuit Point A owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyHVDCLCSubstationARepo(elementId);
				res.addAll(resFromRepo);
				
				//Get HVDC line circuit Point B owners
				//System.out.println("Get HVDC line circuit Point B owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyHVDCLCSubstationBRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "line_reactor":
				//Get line reactor owners
				//System.out.println("Get line reactor owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyLRRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get line reactor substation owners
				//System.out.println("Get line reactor substation owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyLRSubstationRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "tcsc":
				//Get TCSC owners
				System.out.println("Get TCSC owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyTCSCRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get TCSC substation owners
				//System.out.println("Get TCSC substation owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyTCSCSubstationRepo(elementId);
				res.addAll(resFromRepo);
			break;
			
			case "transformer":
				//Get transformer owners
				//System.out.println("Get transformer owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyTransformerRepo(elementId);
				res.addAll(resFromRepo);
				
				//Get TCSC substation owners
				//System.out.println("Get TCSC substation owners");
				resFromRepo=autoReclosureOracleRepository.fetchOwnersForcedEmergencyTransformerSubstationRepo(elementId);
				res.addAll(resFromRepo);
				break;
			
			default:
				System.out.println("Invalid code type ...");
			break;
		}
		
		return res;
	}*/
	
	//Update outage reason
	public int updateOutageReason(Long id, String reason)
	{
		System.out.println("Service entry updateOutageReason ...");
		
		int rowsAffected=0;
		Long reasonId=null;
		
		try
		{
			System.out.println("Fetching REPORTING_WEB_UI_UAT.OUTAGE_REASON.ID "
					+ "from REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE.ID: "+id);
			reasonId=autoReclosureOracleRepository.getReasonId(id);
			
			System.out.println("Now updating outage reason id: "+reasonId);
			System.out.println("Reason to be updated: "+reason);
			rowsAffected=autoReclosureOracleRepository.updateOutageReasonRepo(reasonId, reason);
			System.out.println("Updated reason succesfully: "+rowsAffected);
		}
		catch(Exception e)
		{
			System.out.println("Exception in updateOutageReason ...");
			e.printStackTrace();
		}
		
		System.out.println("Service exit updateOutageReason ...");
		
		return rowsAffected;
	}
}
