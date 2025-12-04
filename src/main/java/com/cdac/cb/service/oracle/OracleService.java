package com.cdac.cb.service.oracle;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdac.cb.dto.oracle.IntermediateDto;
import com.cdac.cb.dto.oracle.PushOutageDateTimeToRealTimeOutageTableDto;
import com.cdac.cb.dto.oracle.PushOutageDateTimeToRealTimeOutageTableOutput;
import com.cdac.cb.dto.oracle.PushRevivalDateAndTimeToReportingSoftwareDatabaseInputDto;
import com.cdac.cb.dto.oracle.PushRevivalDateAndTimeToReportingSoftwareDatabaseOutputDto;
import com.cdac.cb.dto.oracle.UpdateOutageExecutionTimeOracleDto;
import com.cdac.cb.dto.oracle.UpdateRevivalExecutionTimeOracleDto;
import com.cdac.cb.dto.postgres.InsertApprovedOutageCopyBeforeEndDateDTO;
import com.cdac.cb.repository.oracle.AutoReclosureOracleRepository;
import com.cdac.cb.repository.oracle.OracleRepo;
import com.cdac.cb.repository.postgres.ApprovedOutageRepo;

@Service
public class OracleService {

	
	@Autowired
	ApprovedOutageRepo approvedOutageRepo;
	
	@Autowired
	OracleRepo oracleRepo;
	
	@Autowired
	AutoReclosureOracleRepository autoReclosureOracleRepository;
	
	
	// 4.2.1 - Push outage date & time to Reporting Software Database
	// /pushOutageDateTimeToRealTimeOutageTable	
	public boolean pushOutageDateTimeToRealTimeOutageTable(
			PushOutageDateTimeToRealTimeOutageTableDto pushOutageDateTimeToRealTimeOutageTableDto, String username) {
		
		int shutdownRequestId = pushOutageDateTimeToRealTimeOutageTableDto.getShutdownRequestId();
		boolean oracleInsertionStatus = false;
		boolean postgresUpdationStatus = false;
		Integer userId = -1; // this signifies default userId
		PushOutageDateTimeToRealTimeOutageTableOutput pushOutageDateTimeToRealTimeOutageTableOutput = null;
		System.out.println("Entering service layer ... pushOutageDateTimeToRealTimeOutageTable()");
		
		System.out.println("shutdownRequestId = "+shutdownRequestId);
		
		
		// Extracting (max+1) from POSTGRES maxId Generator Oracle Database
		long maxId = -1; // default value for debugging
		
		try {
			//maxId = approvedOutageRepo.extractMaxIdFromOracleRepo();
			maxId = autoReclosureOracleRepository.getOracleRTOTableMaxId();
			System.out.println("maxId extracted  = "+maxId);
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception Occured while extracting maxId from Oracle ...");
			e.printStackTrace();
			
		}
		
		
		
		
		
		
		// extracting userId...
		try {
			userId = approvedOutageRepo.getUserIdRepo(username);
			System.out.println("User ID extracted  =  "+userId);
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured while extracting userId = "+userId);
			e.printStackTrace();
			
		}
		
		
		// Extracting Data to be fed in Oracle
		try {
			System.out.println("Extracting Data to be fed in Oracle ... ");
			pushOutageDateTimeToRealTimeOutageTableOutput = approvedOutageRepo.extractDataToBeFedInOracleRepo(shutdownRequestId);
			System.out.println("Now shutdown_request_id has re-incarnated ...");
			System.out.println("  DATA extracted for shutdown_request_id =    "+pushOutageDateTimeToRealTimeOutageTableOutput.getId());
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured while extracting data from approvedOutage table ... ");
			e.printStackTrace();
		}
		
		
		
		//		extracting time from date time 
		LocalDateTime outageDateTime = pushOutageDateTimeToRealTimeOutageTableOutput.getCb_outage_code_execution_time();
		LocalDateTime outageDate = outageDateTime;
		DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");//AVK
		String outageTimeString = null;
		if(outageDateTime != null) {
			outageTimeString = outageDateTime.format(timeFormatter);
			System.out.println("Extracted String Outage Time: " + outageTimeString);
		}else {
			System.out.println(" extracted cb_outage_code_execution_time is null");
		}

		// ***********************************
		
		
		
		
		// Extracting regionId :
		int regionId = -1; // default regionId for debugging
		try {
			regionId = 4; //approvedOutageRepo.getRegionIdFromUserDetailsTableRepo(username); AVK
			System.out.println("extracted regionId = "+regionId);
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception Occured while extracting regionId ...");
			e.printStackTrace();
		}
		//**********************
		
		
		
		
		
		// Data extracted For Insertion in Oracle Database
		
			// maxId  extracted 
			// userId extracted
			// complete row extracted for requestId
		
		long id = maxId;
		int entityId = pushOutageDateTimeToRealTimeOutageTableOutput.getEntity_id();
		int elementId = pushOutageDateTimeToRealTimeOutageTableOutput.getElement_id();
		Integer reasonId=pushOutageDateTimeToRealTimeOutageTableOutput.getReason_id();//AVK
		int outageTypeId=pushOutageDateTimeToRealTimeOutageTableOutput.getShut_down_type_id();//AVK
		int outageTagId=pushOutageDateTimeToRealTimeOutageTableOutput.getCb_outage_tag_id();//AVK

		int createdBy = 123; //userId; AVK
		int modifiedBy = 123; //userId; AVK
		
		String elementName = pushOutageDateTimeToRealTimeOutageTableOutput.getElement_name();
		// shutdownRequestId extracted
		
		
		System.out.println("Data that will be extracted into the Oracle as folows : ");
		
		System.out.println(" id  maxId = "+id);
		System.out.println(" EntityId = "+entityId);
		System.out.println(" ElementId = "+elementId);
		System.out.println(" outageDate = "+outageDate);
		System.out.println(" outageTime = "+outageTimeString);
		System.out.println(" createdBy = "+createdBy);
		System.out.println(" modifiedBy = "+modifiedBy);
		System.out.println(" regionId = "+regionId);
		System.out.println(" elementName = "+elementName);
		System.out.println(" shutdownRequestId = "+pushOutageDateTimeToRealTimeOutageTableOutput.getId());
		System.out.println("reasonId: "+reasonId);//AVK
		System.out.println("outageTypeId: "+outageTypeId);//AVK
		System.out.println("Shutdown tag id: "+outageTagId);//AVK
		
		// checking if all the fields are not null
		
		if(id>=0 && entityId>=0 && elementId>=0 && outageDate!=null && outageTimeString!=null && 
				createdBy>=0 && modifiedBy>=0 && regionId>=0 && elementName!=null && shutdownRequestId>=0) {
			// this block will execute only if all the fields are populated correctly
			System.out.println("All fields are correctly populated ... ");
			
			try {
					
					oracleRepo.oracleInsertionRepo(id,
							entityId,
							elementId,
							outageDate,
							outageTimeString,
							createdBy,
							modifiedBy,
							regionId,
							elementName,
							pushOutageDateTimeToRealTimeOutageTableOutput.getId(),
							reasonId,//AVK
							outageTypeId,//AVK
							outageTagId);//AVK
					
					oracleInsertionStatus = true;
					
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured while inserting Data in Oracle - REAL TIME OUTAGE table ");
				e.printStackTrace();
				oracleInsertionStatus = false;
			}
			
		}else {
			
			System.out.println("Some of the fields might be 0 or null so insertion could not occur");
			oracleInsertionStatus = false;
		}
		
		
		
		
		
		
		
		// if data successfully inserted in Oracle then only postgres will be updated
		
		if(oracleInsertionStatus == true) {
				// oracle_record_id = maxId/id
			
				try {
					int rowsAffected = approvedOutageRepo.updatingPostgresAfterOracleInsertionRepo(id,shutdownRequestId);
//					approvedOutageRepo.updatingPostgresAfterOracleInsertionRepo(id,shutdownRequestId);
					System.out.println("No of rows affected = "+rowsAffected);
					postgresUpdationStatus = true;
				} catch (Exception e) {
					// TODO: handle exception
					System.out.println("Exception occured while Updating Postgresql after insertion in Oracle ");
					postgresUpdationStatus = false;
					e.printStackTrace();
				
				}
				
		}else {
			
				System.out.println("Since Insertion in Oracle - REAL TIME OUTAGE TABLE failed, updation in postgresql will also be blocked");
				postgresUpdationStatus = false;
		}
		
		
		
		
		
		System.out.println("Exiting service layer ... pushOutageDateTimeToRealTimeOutageTable()");
		if(oracleInsertionStatus == true && postgresUpdationStatus == true) 
			return true;
		else
			return false;
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
/*		
		try {
			
			

			int createdBy = userId;
			int modifiedBy = userId;
			
			
			// extracting entityId, elementId, cb_outage_code_execution_time(split to form outage date outage time)
			IntermediateDto intermediateDto = approvedOutageRepo.pushOutageDateTimeIntermediateRepo(shutdownRequestId);
			
			int entityId = intermediateDto.getEntity_id();
			int elementId = intermediateDto.getElement_id();
			LocalDateTime cbOutageCodeExecutionTime = intermediateDto.getCb_outage_code_execution_time();
			
			LocalDateTime outageDate = cbOutageCodeExecutionTime;
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
			String outageTime = outageDate.format(formatter);
			
			String elementName = intermediateDto.getElement_name();

			
//			System.out.println("intermediateDto : values \n "+entityId+"\n "+entityId+"\n"+elementId+"\n"+cbOutageCodeExecutionTime+"\n"+elementName);
			
			// extracting id from Oracle
			Integer id = oracleRepo.getId();
			
			System.out.println(" id : "+id);
			System.out.println("outageDate = "+cbOutageCodeExecutionTime);
			System.out.println("outageTime = "+outageTime);
			
			
			// actual insertion in oracle
			oracleRepo.insertOutageRequestConsentEntitiesRepo(id, entityId, elementId, outageDate, outageTime, createdBy, modifiedBy, elementName, shutdownRequestId);
			insertionStatus = true;
			
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at service layer ... pushOutageDateTimeToRealTimeOutageTable()");
			e.printStackTrace();

			
		}

		
		
		
*/		
		
		


		

//		return insertionStatus;
//		return pushOutageDateTimeToRealTimeOutageTableOutput;
		
	
		
	}

	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	// 4.5 - Push revival date & time to Reporting Software Database
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase
	public boolean pushRevivalDateAndTimeToReportingSoftwareDatabase(PushRevivalDateAndTimeToReportingSoftwareDatabaseInputDto pushRevivalDateAndTimeToReportingSoftwareDatabaseInputDto,String username) {
		// TODO Auto-generated method stub
			
		System.out.println("Entering Service layer ... pushRevivalDateAndTimeToReportingSoftwareDatabase()");
		int shutdownRequestId = pushRevivalDateAndTimeToReportingSoftwareDatabaseInputDto.getShutdownRequestId();
		boolean oracleUpdationStatus = false, postgresUpdationStatus = false;
		int rowsUpdatedinPostgres = 0, rowsUpdatedinOracle = 0;
		Integer userId = -1; // this signifies default userId
		PushRevivalDateAndTimeToReportingSoftwareDatabaseOutputDto pushRevivalDateAndTimeToReportingSoftwareDatabaseOutputDto = null;
			
		System.out.println("shutdownRequestId = "+shutdownRequestId);
		
		
//		// Extracting (max+1) from POSTGRES maxId Generator Oracle Database
//		long maxId = -1; // default value for debugging
//		
//		try {
//			maxId = approvedOutageRepo.extractMaxIdFromOracleRepo();
//			System.out.println("maxId extracted  = "+maxId);
//		} catch (Exception e) {
//			// TODO: handle exception
//			System.out.println("Exception Occured while extracting maxId from Oracle ...");
//			e.printStackTrace();
//			
//		}
		
		
		
		// extracting userId...
		try {
			userId = approvedOutageRepo.getUserIdRepo(username);
			System.out.println("User ID extracted  =  "+userId);
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured while extracting userId = "+userId);
			e.printStackTrace();
			
		}
		
		
		
		
		// Extracting Data to be fed in Oracle
		try {
			System.out.println("Extracting Data to be fed in Oracle ... ");
			pushRevivalDateAndTimeToReportingSoftwareDatabaseOutputDto = approvedOutageRepo.extractDataToBeUpdatedInOracleRepo(shutdownRequestId);
			System.out.println("Data extracted from PostgreSQL, now comes Oracle ...");
			System.out.println("So shutdown_request_id has now re-incarnated ...");
			System.out.println("  DATA extracted for shutdown_request_id =    "+pushRevivalDateAndTimeToReportingSoftwareDatabaseOutputDto.getId());//AVK
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured while extracting data from approvedOutage table ... ");
			e.printStackTrace();
		}
		
		
		
		//		extracting time from date time 
		LocalDateTime revivalExecutionDateTime = pushRevivalDateAndTimeToReportingSoftwareDatabaseOutputDto.getCb_revival_code_execution_time();
		LocalDateTime revivalDate = revivalExecutionDateTime;
		System.out.println("Revival Execution DateTime = "+revivalDate);
		DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");//AVK
		String revivalTimeString = null;
		if(revivalExecutionDateTime != null) {
			revivalTimeString = revivalExecutionDateTime.format(timeFormatter);
			System.out.println("Extracted String Revival execution Time: " + revivalTimeString);
		}else {
			System.out.println(" extracted cb_revival_code_execution_time is null");
		}

		// ***********************************
		
		
		// Data to be updated in ORACLE- REAL TIME OUTAGE TABLE
		
		// revivalDate(LocalDateTime) extracted 
		// revivalTimeString (String) extracted
		int modifiedBy = userId;   // extracted
		// shutdown_request_id     // extracted
		// extracting ("ID") from postgresql, ID is (oracle_record_id) of approvedOutage table:
		long id = pushRevivalDateAndTimeToReportingSoftwareDatabaseOutputDto.getOracle_record_id();
		LocalDate aed=null;//AVK
		String approved_end_date=null;//AVK
		DateTimeFormatter format=DateTimeFormatter.ofPattern("yyyy-MM-dd");//AVK
		Integer newIdAfterInsert=null;
		InsertApprovedOutageCopyBeforeEndDateDTO dto=null;
		
		System.out.println(" revivalDate = "+revivalDate);
		System.out.println(" revivalTimeString = "+revivalTimeString);
		System.out.println(" modifiedBy = "+modifiedBy);
		System.out.println(" shutdownRequestId = "+pushRevivalDateAndTimeToReportingSoftwareDatabaseOutputDto.getId());
		System.out.println(" ID / oracle_record_id = "+id);
		
		
		
		// checking if all the fields are not null
		
		if(id>=0 && revivalDate!=null && revivalTimeString!=null && 
				modifiedBy>=0 && shutdownRequestId>=0) {
			// this block will execute only if all the fields are populated correctly
			System.out.println("All fields are correctly populated ... ");
			
			try {
					
				rowsUpdatedinOracle =oracleRepo.oracleRevivalUpdationRepo(revivalDate,
							revivalTimeString,
							modifiedBy,
							pushRevivalDateAndTimeToReportingSoftwareDatabaseOutputDto.getId(),
							id);
				System.out.println("No of rows affected in Oracle = "+rowsUpdatedinOracle);
					
				oracleUpdationStatus = true;
				
				//AVK
				/*If end date is not arrived, then re-insert the approved outage request
				 * so that if needed the requester can again ask for outage, as per discussion with
				 * Akhil Gupta on 25/06/2025 on call.
				 */
				if(oracleUpdationStatus==true)
				{
					System.out.println("Checking if end date is arrived ...");
					approved_end_date=approvedOutageRepo.getApprovedEndDate(shutdownRequestId);
					if(approved_end_date!=null)
					{
						approved_end_date=approved_end_date.substring(0, 10);
						aed=LocalDate.parse(approved_end_date, format);
						System.out.println("End date is "+aed.toString());
						System.out.println("Today's date: "+LocalDate.now().toString());
						
						if(!aed.isBefore(LocalDate.now()))
						{
							System.out.println("Approved end date has not arrived for "+shutdownRequestId);
							System.out.println("Hence inserting new record ...");
							
							dto=approvedOutageRepo.selectApprovedOutageCopyBeforeEndDateRepo(shutdownRequestId);
							
							newIdAfterInsert=approvedOutageRepo.insertApprovedOutageCopyBeforeEndDateRepo
									(
											dto.getId(),
											dto.getEntity_id(),
											dto.getElement_id(),
											dto.getElement_name(),
											dto.getElementtype(),
											dto.getReason_id(),
											dto.getReason(),
											dto.getShutdowntype(),
											dto.getShut_down_type_id(),
											dto.getShutdown_tag(),
											dto.getShutdown_tag_id(),
											dto.getOcc_name(),
											dto.getRequester_name(),
											dto.getRequester_id(),
											dto.getDailycont(),
											dto.getApproved_start_date(),
											dto.getApproved_end_date(),
											dto.getRequester_remarks(),
											dto.getAvailingstatus(),
											dto.getStatus(),
											dto.getNldc_approval_status(),
											dto.getRldc_remarks(),
											dto.getRpc_remarks(),
											dto.getNldc_remarks(),
											0,
											1);
							
							System.out.println("Successfully created new approved outage request "+newIdAfterInsert);
						}
						else
							System.out.println("End date has arrived, hence not creating new record.");
					}
					else
						System.out.println("Approved end date absent, hence not creating new record.");
				}
				else
				{
					System.out.println("Revival push to Oracle failed for "+shutdownRequestId);
					System.out.println("Hence, new record will not be inserted ...");
				}
				
				
					
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured while UPDATING Data in Oracle - REAL TIME OUTAGE table ");
				e.printStackTrace();
				oracleUpdationStatus = false;
			}
			
		}else {
			
			System.out.println("Some of the fields might be -Ve or null so UPDATION could not occur");
			oracleUpdationStatus = false;
		}
		
		
		
		
		
		
		
		// if data successfully Updated in Oracle then only postgres will be updated
		
		long oracleRecordId = id;
		if(oracleUpdationStatus == true) {
				// oracle_record_id = id
			
				try {
					int rowsAffected = approvedOutageRepo.updatingPostgresAfterOracleUpdationRepo(id,shutdownRequestId);
					System.out.println("No of rows affected = "+rowsAffected);
					postgresUpdationStatus = true;
				} catch (Exception e) {
					// TODO: handle exception
					System.out.println("Exception occured while UPDATING approvedOutage table in Postgresql after UPDATION in Oracle ");
					postgresUpdationStatus = false;
					e.printStackTrace();
				
				}
				
		}else {
			
				System.out.println("Since UPDATION in Oracle - REAL TIME OUTAGE TABLE failed, UPDATION in postgresql will also be blocked");
				postgresUpdationStatus = false;
		}
		
		
		
		
		
		
		
		System.out.println("Exiting service layer ... pushRevivalDateAndTimeToReportingSoftwareDatabase()");

		if(oracleUpdationStatus==true && postgresUpdationStatus==true && rowsUpdatedinPostgres>0 && rowsUpdatedinOracle>0 ) 
			return true;
		else
			return false;
		

		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
/*	
		
		
		try {
			
			
			// extracting revival date and revival time 
			
			LocalDateTime cbRevivalCodeExecutionTime = approvedOutageRepo.getCbRevivalCodeExecutionTimeRepo(shutdownRequestId);
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
			
			LocalDateTime revivalDate = cbRevivalCodeExecutionTime;
			String revivalTime = cbRevivalCodeExecutionTime.format(formatter);
			
			//.........................................
			
			
			// updation in postgres
			
			rowsUpdatedinPostgres = approvedOutageRepo.updateRevivalDateTimeinPostgres(shutdownRequestId);
			System.out.println(" rowsUpdatedinPostgres = "+rowsUpdatedinPostgres);
			//.....................
			
			
			// Updation in Oracle
			
			rowsUpdatedinOracle = oracleRepo.updateRevivalDateTimeinOracle(revivalDate, revivalTime, shutdownRequestId);
			System.out.println(" rowsUpdatedinOracle = "+rowsUpdatedinOracle);
			//.....................
			
			
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at service layer ... pushRevivalDateAndTimeToReportingSoftwareDatabase()");

		}
		
		
		
		
*/
		
		
		
		
		
		

	}























	// update execution time (OUTAGE) in oracle
	// /updateOutageExecutionTimeOracle
	public int updateOutageExecutionTimeOracle(UpdateOutageExecutionTimeOracleDto updateOutageExecutionTimeOracleDto) {
		// TODO Auto-generated method stub
		System.out.println("Entered service layer ... /updateOutageExecutionTimeOracle");
		int rowsAffected = -1;
		LocalDateTime newOutageExecutionTime = updateOutageExecutionTimeOracleDto.getNewOutageExecutionTime();
		System.out.println("Outage Execution time input : "+newOutageExecutionTime);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");//AVK
		String outageTime = newOutageExecutionTime.toLocalTime().format(formatter);
		System.out.println("Extracted time from Outage Execution time input : "+outageTime);
		int shutdownRequestId = updateOutageExecutionTimeOracleDto.getShutdownRequestId();

		
		

		try {
			rowsAffected = oracleRepo.updateOutageExecutionTimeOracleRepo(newOutageExecutionTime,outageTime,shutdownRequestId);
			System.out.println("Sucessfully updated [OUTAGE] execution time in Oracle ... ");
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception Occured while Updating Outage Execution Time in Oracle ...   /updateOutageExecutionTimeOracle");
			e.printStackTrace();	
		}
		
		System.out.println("Entered service layer ... /updateOutageExecutionTimeOracle");
		return rowsAffected;
	}























	// 15.2 update execution time (REVIVAL) in oracle
	// /updateRevivalExecutionTimeOracle
	public int updateRevivalExecutionTimeOracle(
			UpdateRevivalExecutionTimeOracleDto updateRevivalExecutionTimeOracleDto) {
		// TODO Auto-generated method stub
		System.out.println("Entered service layer ... /updateRevivalExecutionTimeOracle");
		int rowsAffected = -1;
		LocalDateTime newRevivalExecutionTime = updateRevivalExecutionTimeOracleDto.getNewRevivalExecutionTime();
		System.out.println("Revival Execution time input : "+newRevivalExecutionTime);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");//AVK
		String revivalTime = newRevivalExecutionTime.toLocalTime().format(formatter);
		System.out.println("Extracted time from Revival Execution time input : "+revivalTime);
		int shutdownRequestId = updateRevivalExecutionTimeOracleDto.getShutdownRequestId();

		
		

		try {
			rowsAffected = oracleRepo.updateRevivalExecutionTimeOracleRepo(newRevivalExecutionTime,revivalTime,shutdownRequestId);
			System.out.println("Sucessfully updated [REVIVAL] execution time in Oracle ... ");
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception Occured while Updating Revival Execution Time in Oracle ...   /updateRevivalExecutionTimeOracle");
			e.printStackTrace();	
		}
		
		System.out.println("Entered service layer ... /updateRevivalExecutionTimeOracle");
		return rowsAffected;
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
