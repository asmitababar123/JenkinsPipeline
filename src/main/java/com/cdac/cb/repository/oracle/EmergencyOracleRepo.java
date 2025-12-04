package com.cdac.cb.repository.oracle;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.cb.dto.oracle.FetchOutElementsFromOracleDTO;
import com.cdac.cb.dto.oracle.FetchOwnerListDTO;
import com.cdac.cb.dto.oracle.FetchOwnersForcedEmergencyDTO;
import com.cdac.cb.dto.oracle.GetOutageTagFromOracleDTO;
import com.cdac.cb.dto.oracle.GetRevivalDateAndTimeRevivedOutsideCBDTO;
import com.cdac.cb.dto.oracle.OracleVerificationForIssueCodeDto;
import com.cdac.cb.dto.postgres.CustomReportsGenUnitResultDto;
import com.cdac.cb.model.oracle.Bus;

@Repository
public interface EmergencyOracleRepo extends JpaRepository<Bus, Integer>
{
	//Get shutdown type ID for emergency (EMERGENCY-RTO) in Oracle
	@Query(value="SELECT sot.ID FROM REPORTING_WEB_UI_UAT.SHUTDOWN_OUTAGE_TYPE sot WHERE sot.IS_APPROVED=0 AND\r\n"
			+ "sot.IS_GENERATOR=0 AND sot.CATEGORY='RTO' AND sot.NAME='EMERGENCY'", nativeQuery=true)
	int getShutdownTypeIdEmergency();
	
	//Get all record id's which are revived by any means other than CodeBook, emergency and forced
	@Query(value="SELECT ID FROM REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE WHERE\r\n"
			+ "REVIVED_DATE IS NOT NULL AND REVIVED_TIME IS NOT NULL", nativeQuery=true)
	Set<Integer> getAllOracleOutageRecordsForRevivalUpdate();
	//@Param("SHUT_DOWN_TYPE") int SHUT_DOWN_TYPE
	
	//Get all record id's which are revived by any means other than CodeBook, approved
	@Query(value="SELECT ID FROM REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE WHERE SHUTDOWNREQUEST_ID>0\r\n"
			+ "AND REVIVED_DATE IS NOT NULL AND REVIVED_TIME IS NOT NULL", nativeQuery=true)
	Set<Integer> getAllApprovedOutageRecordsForRevivalUpdate();
	
	//Get revival date and time for the matched id
	@Query(value="SELECT REVIVED_DATE, REVIVED_TIME\r\n"
			+ "FROM (\r\n"
			+ "    SELECT REVIVED_DATE, REVIVED_TIME\r\n"
			+ "    FROM REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE\r\n"
			+ "    WHERE ID = :ID\r\n"
			+ "    ORDER BY CREATED_DATE DESC\r\n"
			+ ")\r\n"
			+ "WHERE ROWNUM = 1", nativeQuery=true)
	GetRevivalDateAndTimeRevivedOutsideCBDTO getRevivalDateAndTimeForMatchedID(@Param("ID") Integer id);
	//value="SELECT REVIVED_DATE, REVIVED_TIME FROM REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE WHERE ID=:ID",
	
	//Get shutdown tags for emergency outage
	@Query(value="SELECT sot.ID, sot.NAME FROM REPORTING_WEB_UI_UAT.SHUTDOWN_OUTAGE_TAG sot WHERE\r\n"
			+ "sot.SHUTDOWN_OUTAGE_TYPE_ID=:shutdown_type_id", nativeQuery=true)
	List<GetOutageTagFromOracleDTO> getEmergencyOutageTagsRepo(@Param("shutdown_type_id") int shutdown_type_id);
	
	// 4.2.1 - Push outage date & time to Reporting Software Database
	// /pushOutageDateTimeToRealTimeOutageTable	
	// Actual Insertion in ORACLE- REAL TIME OUTAGE table
	@Modifying
	@Transactional
	/*@Query(value="INSERT INTO REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE \r\n"
			+ "(ID, ENTITY_ID, ELEMENT_ID, OUTAGE_DATE, OUTAGE_TIME,\r\n"
			+ "CREATED_DATE, MODIFIED_DATE,shut_down_type,reason_id,\r\n"
			+ "CREATED_BY, MODIFIED_BY, REGION_ID, ELEMENTNAME,\r\n"
			+ "SHUTDOWNREQUEST_ID)\r\n"
			+ "VALUES\r\n"
			+ "(:ID, :ENTITY_ID, :ELEMENT_ID, :OUTAGE_DATE,:OUTAGE_TIME,\r\n"
			+ " current_timestamp, current_timestamp,:shutdownTypeId,0,\r\n"
			+ ":CREATED_BY, :MODIFIED_BY, :REGION_ID, :ELEMENTNAME,\r\n"
			+ "0)", nativeQuery=true)*/
	@Query(value="insert into reporting_web_ui_uat.real_time_outage(ID, ENTITY_ID, ELEMENT_ID, OUTAGE_DATE, \r\n"
			+ "    OUTAGE_TIME, RELAY_INDICATION_SENDING_ID, RELAY_INDICATION_RECIEVING_ID, CREATED_DATE, \r\n"
			+ "    SHUT_DOWN_TYPE, CREATED_BY, MODIFIED_BY, REGION_ID, ELEMENTNAME, REASON_ID,\r\n"
			+ "    SHUTDOWNREQUEST_ID, LOAD_AFFECTED, IS_LOAD_OR_GEN_AFFECTED, SHUTDOWN_TAG_ID, IS_DELETED) values \r\n"
			+ "    (:id, :elemTypeId, :elementId, :outageDate, :outageTime, 0, 0, CURRENT_TIMESTAMP, :outageTypeId, \r\n"
			+ "    :CREATED_BY, :MODIFIED_BY, :REGION_ID, :elementName, :REASON_ID, 0, 0, 0, :outageTagId, NULL)",
			nativeQuery=true)
	void oracleInsertionRepo(@Param("id") long id, @Param("elemTypeId") int entityId, @Param("elementId") int elementId,
	@Param("outageDate") LocalDateTime outageDate, @Param("outageTime") String outageTimeString,
	@Param("elementName") String elementName, @Param("outageTypeId") int shutdownTypeId, @Param("outageTagId") int outageTagId,
	@Param("CREATED_BY") int createdBy, @Param("MODIFIED_BY") int modifiedBy, @Param("REGION_ID") int regionId,
	@Param("REASON_ID") Long reasonId);
	//, :reasonId
	//EXPECTED_DATE, :expectedDate
	//EXPECTED_TIME, :expectedTime
	//SHUTDOWNREQUEST_ID, 0
	
	// Push revival date & time to Reporting Software Database
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase
	@Modifying
	@Transactional
	@Query(value = "UPDATE REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE\r\n"
			+ "SET REVIVED_DATE = :revivalDate,\r\n"
			+ "REVIVED_TIME = :revivalTime,\r\n"
			+ "MODIFIED_DATE = current_timestamp\r\n"
			+ "WHERE ID = :ID", nativeQuery = true)
	int updateRevivalDateTimeinOracle(@Param("revivalDate") LocalDateTime revivalDate,
									  @Param("revivalTime") String revivalTime,
									  @Param("ID") long shutdownRequestId);//emergencyRequestId
	
	//Check if requested element is already out or not
	/*@Query(value="SELECT SHUTDOWNREQUEST_ID,ELEMENTNAME  FROM REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE\r\n"
			+ "WHERE ELEMENTNAME = :ELEMENTNAME\r\n"
			+ "AND OUTAGE_DATE IS NOT NULL\r\n"
			+ "AND OUTAGE_TIME IS NOT NULL\r\n"
			+ "AND REVIVED_DATE IS NULL\r\n"
			+ "and REVIVED_TIME IS NULL", nativeQuery=true)*/
	@Query(value="SELECT \r\n"
			+ "rto_1.SHUTDOWNREQUEST_ID,\r\n"
			+ "rto_1.elementname\r\n"
			+ "FROM (SELECT\r\n"
			+ "        rto.id,\r\n"
			+ "        rto.entity_id,\r\n"
			+ "        rto.element_id,\r\n"
			+ "        rto.entity_name AS elementType,\r\n"
			+ "        rto.SHUT_DOWN_TYPE_NAME,\r\n"
			+ "        rto.elementname,\r\n"
			+ "        trunc(rto.outage_date) AS outage_date,\r\n"
			+ "        rto.outage_time,\r\n"
			+ "        rto.reason,\r\n"
			+ "        rto.shutdown_tag,\r\n"
			+ "        rto.outage_remarks,\r\n"
			+ "        rto.SHUTDOWNREQUEST_ID\r\n"
			+ "    FROM\r\n"
			+ "        (\r\n"
			+ "        SELECT\r\n"
			+ "            outages.*, ent_master.ENTITY_NAME, reas.reason, sd_type.name AS SHUT_DOWN_TYPE_NAME, sd_tag.name AS shutdown_tag, to_char(outages.OUTAGE_DATE , 'YYYY-MM-DD')|| ' ' || outages.OUTAGE_TIME AS out_date_time\r\n"
			+ "        FROM\r\n"
			+ "            reporting_web_ui_uat.REAL_TIME_OUTAGE outages\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.outage_reason reas ON\r\n"
			+ "            reas.id = outages.reason_id AND reas.OUTAGE_TYPE_ID = outages.shut_down_type\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON\r\n"
			+ "            ent_master.id = outages.ENTITY_ID\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON\r\n"
			+ "            sd_tag.id = outages.SHUTDOWN_TAG_ID\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON\r\n"
			+ "            sd_type.id = outages.shut_down_type ) rto\r\n"
			+ "    INNER JOIN (\r\n"
			+ "        SELECT\r\n"
			+ "            element_id, entity_id, MAX(to_char(OUTAGE_DATE , 'YYYY-MM-DD')|| ' ' || OUTAGE_TIME) AS out_date_time\r\n"
			+ "        FROM\r\n"
			+ "            reporting_web_ui_uat.REAL_TIME_OUTAGE\r\n"
			+ "        GROUP BY\r\n"
			+ "            entity_id, ELEMENT_ID) latest_out_info ON\r\n"
			+ "        ((latest_out_info.entity_id = rto.entity_id)\r\n"
			+ "        AND (latest_out_info.element_id = rto.element_id)\r\n"
			+ "        AND (latest_out_info.out_date_time = rto.out_date_time))\r\n"
			+ "    WHERE rto.REVIVED_TIME IS NULL\r\n"
			+ "    ORDER BY\r\n"
			+ "        rto.out_date_time DESC) rto_1\r\n"
			+ "WHERE rto_1.elementname = :ELEMENTNAME", nativeQuery=true)
	List<OracleVerificationForIssueCodeDto> checkElementOutageStatusEmergencyInReportingDBRepo(@Param("ELEMENTNAME") String
	elementName);
	
	//Fetch the details of elements that are out in Oracle, but no records are present in PostgreSQL for emergency outage
	@Query(value="SELECT\r\n"
			+ "        rto.id,\r\n"
			+ "        rto.entity_id,\r\n"
			+ "        rto.element_id,\r\n"
			+ "        rto.entity_name AS elementType,\r\n"
			+ "        rto.elementname,\r\n"
			+ "        trunc(rto.outage_date) AS outage_date,\r\n"
			+ "        rto.outage_time,\r\n"
			+ "        rto.reason,\r\n"
			+ "        rto.shutdown_tag,\r\n"
			+ "        rto.outage_remarks,\r\n"
			+ "        rto.SHUTDOWNREQUEST_ID\r\n"
			+ "    FROM\r\n"
			+ "        (\r\n"
			+ "        SELECT\r\n"
			+ "            outages.*, ent_master.ENTITY_NAME, reas.reason, sd_type.name AS SHUT_DOWN_TYPE_NAME, sd_tag.name AS shutdown_tag, to_char(outages.OUTAGE_DATE , 'YYYY-MM-DD')|| ' ' || outages.OUTAGE_TIME AS out_date_time\r\n"
			+ "        FROM\r\n"
			+ "            reporting_web_ui_uat.REAL_TIME_OUTAGE outages\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.outage_reason reas ON\r\n"
			+ "            reas.id = outages.reason_id AND reas.OUTAGE_TYPE_ID = outages.shut_down_type\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON\r\n"
			+ "            ent_master.id = outages.ENTITY_ID\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON\r\n"
			+ "            sd_tag.id = outages.SHUTDOWN_TAG_ID\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON\r\n"
			+ "            sd_type.id = outages.shut_down_type ) rto\r\n"
			+ "    INNER JOIN (\r\n"
			+ "        SELECT\r\n"
			+ "            element_id, entity_id, MAX(to_char(OUTAGE_DATE , 'YYYY-MM-DD')|| ' ' || OUTAGE_TIME) AS out_date_time\r\n"
			+ "        FROM\r\n"
			+ "            reporting_web_ui_uat.REAL_TIME_OUTAGE\r\n"
			+ "        GROUP BY\r\n"
			+ "            entity_id, ELEMENT_ID) latest_out_info ON\r\n"
			+ "        ((latest_out_info.entity_id = rto.entity_id)\r\n"
			+ "        AND (latest_out_info.element_id = rto.element_id)\r\n"
			+ "        AND (latest_out_info.out_date_time = rto.out_date_time))\r\n"
			+ "    WHERE rto.REVIVED_TIME IS NULL AND rto.SHUT_DOWN_TYPE_NAME='EMERGENCY'\r\n"
			+ "    ORDER BY\r\n"
			+ "        rto.out_date_time DESC", nativeQuery=true)
	List <FetchOutElementsFromOracleDTO> fetchOutElementsForEmergencyFromOracleRepo();
	
	//Fetch the details of elements that are out in Oracle, but no records are present in PostgreSQL for forced outage
	@Query(value="SELECT\r\n"
			+ "        rto.id,\r\n"
			+ "        rto.entity_id,\r\n"
			+ "        rto.element_id,\r\n"
			+ "        rto.entity_name AS elementType,\r\n"
			+ "        rto.elementname,\r\n"
			+ "        trunc(rto.outage_date) AS outage_date,\r\n"
			+ "        rto.outage_time,\r\n"
			+ "        rto.reason,\r\n"
			+ "        rto.shutdown_tag,\r\n"
			+ "        rto.outage_remarks,\r\n"
			+ "        rto.SHUTDOWNREQUEST_ID\r\n"
			+ "    FROM\r\n"
			+ "        (\r\n"
			+ "        SELECT\r\n"
			+ "            outages.*, ent_master.ENTITY_NAME, reas.reason, sd_type.name AS SHUT_DOWN_TYPE_NAME, sd_tag.name AS shutdown_tag, to_char(outages.OUTAGE_DATE , 'YYYY-MM-DD')|| ' ' || outages.OUTAGE_TIME AS out_date_time\r\n"
			+ "        FROM\r\n"
			+ "            reporting_web_ui_uat.REAL_TIME_OUTAGE outages\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.outage_reason reas ON\r\n"
			+ "            reas.id = outages.reason_id AND reas.OUTAGE_TYPE_ID = outages.shut_down_type\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON\r\n"
			+ "            ent_master.id = outages.ENTITY_ID\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON\r\n"
			+ "            sd_tag.id = outages.SHUTDOWN_TAG_ID\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON\r\n"
			+ "            sd_type.id = outages.shut_down_type ) rto\r\n"
			+ "    INNER JOIN (\r\n"
			+ "        SELECT\r\n"
			+ "            element_id, entity_id, MAX(to_char(OUTAGE_DATE , 'YYYY-MM-DD')|| ' ' || OUTAGE_TIME) AS out_date_time\r\n"
			+ "        FROM\r\n"
			+ "            reporting_web_ui_uat.REAL_TIME_OUTAGE\r\n"
			+ "        GROUP BY\r\n"
			+ "            entity_id, ELEMENT_ID) latest_out_info ON\r\n"
			+ "        ((latest_out_info.entity_id = rto.entity_id)\r\n"
			+ "        AND (latest_out_info.element_id = rto.element_id)\r\n"
			+ "        AND (latest_out_info.out_date_time = rto.out_date_time))\r\n"
			+ "    WHERE rto.REVIVED_TIME IS NULL AND rto.SHUT_DOWN_TYPE_NAME='FORCED'\r\n"
			+ "    ORDER BY\r\n"
			+ "        rto.out_date_time DESC", nativeQuery=true)
	List <FetchOutElementsFromOracleDTO> fetchOutElementsForForcedFromOracleRepo();
	
	//Fetch the details of elements that are out in Oracle, but no records are present in PostgreSQL for approved outage
	@Query(value="SELECT\r\n"
			+ "        rto.id,\r\n"
			+ "        rto.entity_id,\r\n"
			+ "        rto.element_id,\r\n"
			+ "        rto.entity_name AS elementType,\r\n"
			+ "        rto.elementname,\r\n"
			+ "        trunc(rto.outage_date) AS outage_date,\r\n"
			+ "        rto.outage_time,\r\n"
			+ "        rto.reason,\r\n"
			+ "        rto.shutdown_tag,\r\n"
			+ "        rto.outage_remarks,\r\n"
			+ "        rto.SHUTDOWNREQUEST_ID\r\n"
			+ "    FROM\r\n"
			+ "        (\r\n"
			+ "        SELECT\r\n"
			+ "            outages.*, ent_master.ENTITY_NAME, reas.reason, sd_type.name AS SHUT_DOWN_TYPE_NAME, sd_tag.name AS shutdown_tag, to_char(outages.OUTAGE_DATE , 'YYYY-MM-DD')|| ' ' || outages.OUTAGE_TIME AS out_date_time\r\n"
			+ "        FROM\r\n"
			+ "            reporting_web_ui_uat.REAL_TIME_OUTAGE outages\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.outage_reason reas ON\r\n"
			+ "            reas.id = outages.reason_id AND reas.OUTAGE_TYPE_ID = outages.shut_down_type\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON\r\n"
			+ "            ent_master.id = outages.ENTITY_ID\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON\r\n"
			+ "            sd_tag.id = outages.SHUTDOWN_TAG_ID\r\n"
			+ "        LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON\r\n"
			+ "            sd_type.id = outages.shut_down_type ) rto\r\n"
			+ "    INNER JOIN (\r\n"
			+ "        SELECT\r\n"
			+ "            element_id, entity_id, MAX(to_char(OUTAGE_DATE , 'YYYY-MM-DD')|| ' ' || OUTAGE_TIME) AS out_date_time\r\n"
			+ "        FROM\r\n"
			+ "            reporting_web_ui_uat.REAL_TIME_OUTAGE\r\n"
			+ "        GROUP BY\r\n"
			+ "            entity_id, ELEMENT_ID) latest_out_info ON\r\n"
			+ "        ((latest_out_info.entity_id = rto.entity_id)\r\n"
			+ "        AND (latest_out_info.element_id = rto.element_id)\r\n"
			+ "        AND (latest_out_info.out_date_time = rto.out_date_time))\r\n"
			+ "    WHERE rto.REVIVED_TIME IS NULL AND rto.SHUT_DOWN_TYPE_NAME='PLANNED'\r\n"
			+ "    ORDER BY\r\n"
			+ "        rto.out_date_time DESC", nativeQuery=true)
	List <FetchOutElementsFromOracleDTO> fetchOutElementsForApprovedFromOracleRepo();
	
	//Fetch all owners list
	@Query(value="SELECT ID, OWNER_NAME FROM REPORTING_WEB_UI_UAT.owner", nativeQuery=true)
	List<FetchOwnerListDTO> getOwnerListFromOracle();
	
	@Query(value="SELECT own.owner_name,\r\n"
			+ "    own.id\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "    AND ent_reln.parent_entity = 'BAY'\r\n"
			+ "    AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "    AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "    AND ent_reln.parent_entity_attribute_id = :bayId", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyBayRepo(@Param("bayId") int elementId);
	
	@Query(value="SELECT\r\n"
			+ "		own.owner_name,\r\n"
			+ "		own.id\r\n"
			+ "FROM\r\n"
			+ "	REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON\r\n"
			+ "	own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE\r\n"
			+ "	ent_reln.child_entity = 'OWNER'\r\n"
			+ "	AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "	AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "	AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "	AND ent_reln.parent_entity_attribute_id = (\r\n"
			+ "	SELECT b.STATION_ID AS baySubsId FROM REPORTING_WEB_UI_UAT.BAY b WHERE b.ID = :bayId)", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyBaySubstationRepo(@Param("bayId") int elementId);
	
	@Query(value="SELECT own.id,\r\n"
			+ "    own.owner_name\r\n"
			+ "FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "    LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "    LEFT JOIN reporting_web_ui_uat.bus bus ON bus.fk_substation_id = ent_reln.parent_entity_attribute_id\r\n"
			+ "WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "    AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "    AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "    AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "    AND bus.id = :bus_id", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyBusRepo(@Param("bus_id") int elementId);
	
	@Query(value="SELECT own.owner_name,\r\n"
			+ "    own.id\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "    AND ent_reln.parent_entity = 'BUS_REACTOR'\r\n"
			+ "    AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "    AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "    AND ent_reln.parent_entity_attribute_id = :brId", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyBusReactorRepo(@Param("brId") int elementId);
	
	@Query(value="SELECT\r\n"
			+ "		own.owner_name,\r\n"
			+ "		own.id\r\n"
			+ "FROM\r\n"
			+ "	REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON\r\n"
			+ "	own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE\r\n"
			+ "	ent_reln.child_entity = 'OWNER'\r\n"
			+ "	AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "	AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "	AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "	AND ent_reln.parent_entity_attribute_id = \r\n"
			+ "(SELECT br.FK_SUBSTATION FROM REPORTING_WEB_UI_UAT.BUS_REACTOR br WHERE br.ID = :brId)", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyBRSubstationRepo(@Param("brId") int elementId);
	
	@Query(value="SELECT own.owner_name,\r\n"
			+ "    own.id\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "    AND ent_reln.parent_entity = 'FSC'\r\n"
			+ "    AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "    AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "    AND ent_reln.parent_entity_attribute_id = :fscId", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyFSCRepo(@Param("fscId") int elementId);
	
	@Query(value="SELECT\r\n"
			+ "		own.owner_name,\r\n"
			+ "		own.id\r\n"
			+ "FROM\r\n"
			+ "	REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON\r\n"
			+ "	own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE\r\n"
			+ "	ent_reln.child_entity = 'OWNER'\r\n"
			+ "	AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "	AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "	AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "	AND ent_reln.parent_entity_attribute_id = \r\n"
			+ "(SELECT f.FK_SUBSTATION FROM REPORTING_WEB_UI_UAT.FSC f  WHERE f.ID = :fscId)", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyFSCSubstationRepo(@Param("fscId") int elementId);
	
	@Query(value="SELECT own.owner_name,\r\n"
			+ "    own.id\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.generating_unit gen_unit on ent_reln.parent_entity_attribute_id = gen_unit.fk_generating_station\r\n"
			+ "WHERE ent_reln.child_entity = 'Owner'\r\n"
			+ "    AND ent_reln.parent_entity = 'GENERATING_STATION'\r\n"
			+ "    AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "    AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ " AND gen_unit.id = :genId", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyGURepo(@Param("genId") int elementId);
	
	@Query(value="SELECT own.owner_name,\r\n"
			+ "    own.id\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "    AND ent_reln.parent_entity = 'HVDC_POLE'\r\n"
			+ "    AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "    AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "    AND ent_reln.parent_entity_attribute_id = :poleId", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyHVDCPRepo(@Param("poleId") int elementId);
	
	@Query(value="SELECT\r\n"
			+ "		own.owner_name,\r\n"
			+ "		own.id\r\n"
			+ "FROM\r\n"
			+ "	REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON\r\n"
			+ "	own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE\r\n"
			+ "	ent_reln.child_entity = 'OWNER'\r\n"
			+ "	AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "	AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "	AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "	AND ent_reln.parent_entity_attribute_id = \r\n"
			+ "(SELECT hp.FK_SUBSTATION FROM REPORTING_WEB_UI_UAT.HVDC_POLE hp   WHERE hp.ID = :poleId)", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyHVDCPSubstationRepo(@Param("poleId") int elementId);
	
	@Query(value="SELECT own.owner_name,\r\n"
			+ "    own.id\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "    AND ent_reln.parent_entity = 'LINE_REACTOR'\r\n"
			+ "    AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "    AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "    AND ent_reln.parent_entity_attribute_id = :lrId", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyLRRepo(@Param("lrId") int elementId);
	
	@Query(value="SELECT\r\n"
			+ "		own.owner_name,\r\n"
			+ "		own.id\r\n"
			+ "FROM\r\n"
			+ "	REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON\r\n"
			+ "	own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE\r\n"
			+ "	ent_reln.child_entity = 'OWNER'\r\n"
			+ "	AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "	AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "	AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "	AND ent_reln.parent_entity_attribute_id = \r\n"
			+ "(SELECT lr.FK_SUBSTATION FROM REPORTING_WEB_UI_UAT.LINE_REACTOR lr   WHERE lr.ID = :lrId)", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyLRSubstationRepo(@Param("lrId") int elementId);
	
	@Query(value="select own.owner_name, own.id\r\n"
			+ "from REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "    left join REPORTING_WEB_UI_UAT.owner own on own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "where ent_reln.CHILD_ENTITY = 'OWNER'\r\n"
			+ "    and ent_reln.parent_entity = 'AC_TRANSMISSION_LINE'\r\n"
			+ "    and ent_reln.CHILD_ENTITY_ATTRIBUTE = 'OwnerId'\r\n"
			+ "    and ent_reln.PARENT_ENTITY_ATTRIBUTE = 'Owner'\r\n"
			+ "    and ent_reln.parent_entity_attribute_id = :lineId", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyATLCRepo(@Param("lineId") int elementId);
	
	@Query(value="SELECT\r\n"
			+ "		own.owner_name,\r\n"
			+ "		own.id\r\n"
			+ "FROM\r\n"
			+ "	REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON\r\n"
			+ "	own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE\r\n"
			+ "	ent_reln.child_entity = 'OWNER'\r\n"
			+ "	AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "	AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "	AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "	AND ent_reln.parent_entity_attribute_id = \r\n"
			+ "(SELECT atlm.FROM_SUB_ID FROM REPORTING_WEB_UI_UAT.AC_TRANS_LINE_MASTER atlm WHERE atlm.id=(SELECT atlc.LINE_ID FROM REPORTING_WEB_UI_UAT.AC_TRANSMISSION_LINE_CIRCUIT atlc WHERE atlc.ID = :lineId) )",
			nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyATLCSubstationARepo(@Param("lineId") int elementId);
	
	@Query(value="SELECT\r\n"
			+ "		own.owner_name,\r\n"
			+ "		own.id\r\n"
			+ "FROM\r\n"
			+ "	REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON\r\n"
			+ "	own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE\r\n"
			+ "	ent_reln.child_entity = 'OWNER'\r\n"
			+ "	AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "	AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "	AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "	AND ent_reln.parent_entity_attribute_id = \r\n"
			+ "(SELECT atlm.TO_SUB_ID FROM REPORTING_WEB_UI_UAT.AC_TRANS_LINE_MASTER atlm WHERE atlm.id=(SELECT atlc.LINE_ID FROM REPORTING_WEB_UI_UAT.AC_TRANSMISSION_LINE_CIRCUIT atlc WHERE atlc.ID = :lineId) )",
			nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyATLCSubstationBRepo(@Param("lineId") int elementId);
	
	@Query(value="SELECT own.owner_name,\r\n"
			+ "    own.id\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "    AND ent_reln.parent_entity = 'HVDC_LINE'\r\n"
			+ "    AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "    AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "AND ent_reln.parent_entity_attribute_id = :hvdcId", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyHVDCLCRepo(@Param("hvdcId") int elementId);
	
	@Query(value="SELECT\r\n"
			+ "		own.owner_name,\r\n"
			+ "		own.id\r\n"
			+ "FROM\r\n"
			+ "	REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON\r\n"
			+ "	own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE\r\n"
			+ "	ent_reln.child_entity = 'OWNER'\r\n"
			+ "	AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "	AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "	AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "	AND ent_reln.parent_entity_attribute_id = \r\n"
			+ "(SELECT hlm.FROM_SUB_ID FROM REPORTING_WEB_UI_UAT.HVDC_LINE_MASTER hlm  WHERE hlm.id=(SELECT hlc.HVDC_LINE_ID FROM REPORTING_WEB_UI_UAT.HVDC_LINE_CIRCUIT hlc WHERE hlc.ID = :hvdcId) )",
			nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyHVDCLCSubstationARepo(@Param("hvdcId") int elementId);
	
	@Query(value="SELECT\r\n"
			+ "		own.owner_name,\r\n"
			+ "		own.id\r\n"
			+ "FROM\r\n"
			+ "	REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON\r\n"
			+ "	own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE\r\n"
			+ "	ent_reln.child_entity = 'OWNER'\r\n"
			+ "	AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "	AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "	AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "	AND ent_reln.parent_entity_attribute_id = \r\n"
			+ "(SELECT hlm.TO_SUB_ID  FROM REPORTING_WEB_UI_UAT.HVDC_LINE_MASTER hlm  WHERE hlm.id=(SELECT hlc.HVDC_LINE_ID FROM REPORTING_WEB_UI_UAT.HVDC_LINE_CIRCUIT hlc WHERE hlc.ID = :hvdcId) )",
			nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyHVDCLCSubstationBRepo(@Param("hvdcId") int elementId);
	
	@Query(value="SELECT own.owner_name,\r\n"
			+ "    own.id\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "    AND ent_reln.parent_entity IN (\r\n"
			+ "        'STATCOM',\r\n"
			+ "        'TCSC',\r\n"
			+ "        'MSR',\r\n"
			+ "        'MSC'\r\n"
			+ "    )\r\n"
			+ "    AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "    AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "    AND ent_reln.parent_entity_attribute_id = :compId",
			nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyTCSCRepo(@Param("compId") int elementId);
	
	@Query(value="SELECT\r\n"
			+ "		own.owner_name,\r\n"
			+ "		own.id\r\n"
			+ "FROM\r\n"
			+ "	REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON\r\n"
			+ "	own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE\r\n"
			+ "	ent_reln.child_entity = 'OWNER'\r\n"
			+ "	AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "	AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "	AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "	AND ent_reln.parent_entity_attribute_id = \r\n"
			+ "(SELECT t.FK_SUBSTATION FROM REPORTING_WEB_UI_UAT.TCSC t where t.id = :compId)",
			nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyTCSCSubstationRepo(@Param("compId") int elementId);
	
	/*@Query(value="SELECT own.owner_name,\r\n"
			+ "    own.id\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "    AND ent_reln.parent_entity = 'TRANSFORMER'\r\n"
			+ "    AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "    AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "    AND ent_reln.parent_entity_attribute_id = :tfId",
			nativeQuery=true)*/
	@Query(value="SELECT own.owner_name,\r\n"
			+ "    own.id\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "    AND ent_reln.parent_entity = 'TRANSFORMER'\r\n"
			+ "    AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "    AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "    AND ent_reln.parent_entity_attribute_id = :tfId", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyTransformerRepo(@Param("tfId") int elementId);
	
	/*@Query(value="SELECT\r\n"
			+ "		own.owner_name,\r\n"
			+ "		own.id\r\n"
			+ "FROM\r\n"
			+ "	REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "LEFT JOIN REPORTING_WEB_UI_UAT.owner own ON\r\n"
			+ "	own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE\r\n"
			+ "	ent_reln.child_entity = 'OWNER'\r\n"
			+ "	AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "	AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "	AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "	AND ent_reln.parent_entity_attribute_id = \r\n"
			+ "(SELECT t.HV_STATION_ID FROM REPORTING_WEB_UI_UAT.TRANSFORMER t WHERE t.id= :tfId)",
			nativeQuery=true)*/
	@Query(value="SELECT DISTINCT\r\n"
			+ "own.owner_name,\r\n"
			+ "own.id\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "LEFT JOIN REPORTING_WEB_UI_UAT.owner own \r\n"
			+ "    ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "WHERE\r\n"
			+ "    ent_reln.child_entity = 'OWNER'\r\n"
			+ "    AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "    AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "    AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "    AND ent_reln.parent_entity_attribute_id IN (\r\n"
			+ "        SELECT assoc_sub.id\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.TRANSFORMER tr\r\n"
			+ "LEFT JOIN REPORTING_WEB_UI_UAT.MAJOR_SUBSTATION ms ON tr.HV_STATION_ID = ms.id\r\n"
			+ "LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION assoc_sub ON ms.id = assoc_sub.SUB_ID\r\n"
			+ "WHERE tr.ID = :tfId\r\n"
			+ "    )", nativeQuery=true)
	List<FetchOwnersForcedEmergencyDTO> fetchOwnersForcedEmergencyTransformerSubstationRepo(@Param("tfId") int elementId);
	
	//queries for daily shift wise report
	@Query(value =
			"SELECT \r\n" 
			+"    rto.elementname, \r\n" 
			+"    ent_master.ENTITY_NAME AS Type, \r\n" 
			+"    tetm.TRANS_ELEMENT_TYPE AS Voltage_Level, \r\n" 
			+"    owner_details.owners, \r\n" 
			+"    sd_type.name AS shut_down_type_name, \r\n" 
			+"    sd_tag.name AS shutdown_tag, \r\n" 
			+"    TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time AS out_date_time, \r\n" 
			+ "(TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time) AS revived_date_time, " 
			+"    reas.reason \r\n" 
			+"FROM reporting_web_ui_uat.REAL_TIME_OUTAGE rto \r\n" 
			+"LEFT JOIN REPORTING_WEB_UI_UAT.BAY b ON b.ID = rto.ELEMENT_ID \r\n" 
			+"LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER tetm ON b.VOLTAGE_ID = tetm.TRANS_ELEMENT_TYPE_ID \r\n" 
			+"LEFT JOIN reporting_web_ui_uat.outage_reason reas ON reas.id = rto.reason_id \r\n" 
			+"LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON ent_master.id = rto.entity_id \r\n" 
			+"LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON sd_tag.id = rto.shutdown_tag_id \r\n" 
			+"LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON sd_type.id = rto.shut_down_type \r\n" 
			+"LEFT JOIN ( \r\n" 
			+"    SELECT \r\n" 
			+"        LISTAGG(own.owner_name, ',') WITHIN GROUP (ORDER BY owner_name) AS owners, \r\n" 
			+"        parent_entity_attribute_id AS element_id \r\n" 
			+"    FROM \r\n" 
			+"        reporting_web_ui_uat.entity_entity_reln ent_reln \r\n" 
			+"    LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id \r\n" 
			+"    WHERE \r\n" 
			+"        ent_reln.child_entity = 'OWNER' \r\n" 
			+"        AND ent_reln.parent_entity = 'BAY' \r\n" 
			+"        AND ent_reln.child_entity_attribute = 'OwnerId' \r\n" 
			+"        AND ent_reln.parent_entity_attribute = 'Owner' \r\n" 
			+"    GROUP BY parent_entity_attribute_id \r\n" 
			+") owner_details ON owner_details.element_id = b.id \r\n" 
			+"WHERE \r\n" 
			+"    ent_master.entity_name = 'Bay' \r\n" 
			+"    AND ( \r\n" 
			+"        (TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time) BETWEEN :startTime AND :endTime \r\n" 
			+"        OR \r\n" 
			+"        (TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time) BETWEEN :startTime AND :endTime \r\n" 
			+"    ) \r\n" 
			+"ORDER BY \r\n" 
			+"    out_date_time DESC",
			nativeQuery = true)
			List<Map<String, Object>> fetchBayOutages(
			    @Param("startTime") String startTime,
			    @Param("endTime") String endTime
			);
	

	//for transmission line
	@Query(value = "SELECT " +
	        "rto.elementname, " +
	        "ent_master.ENTITY_NAME AS Type, " +
	        "tetm.TRANS_ELEMENT_TYPE AS Voltage_Level, " +
	        "owner_details.owners, " +
	        "sd_type.name AS shut_down_type_name, " +
	        "sd_tag.name AS shutdown_tag, " +
	        "(TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time) AS out_date_time, " +
	        "(TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time) AS revived_date_time, " +
	        "reas.reason " +
	        "FROM reporting_web_ui_uat.REAL_TIME_OUTAGE rto " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.AC_TRANSMISSION_LINE_CIRCUIT atlc ON atlc.ID = rto.ELEMENT_ID " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.AC_TRANS_LINE_MASTER atlm ON atlc.LINE_ID = atlm.ID " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER tetm ON atlm.VOLTAGE_LEVEL = tetm.TRANS_ELEMENT_TYPE_ID " +
	        "LEFT JOIN reporting_web_ui_uat.outage_reason reas ON reas.id = rto.reason_id " +
	        "LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON ent_master.id = rto.entity_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON sd_tag.id = rto.shutdown_tag_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON sd_type.id = rto.shut_down_type " +
	        "LEFT JOIN ( " +
	        "    SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP (ORDER BY owner_name) AS owners, " +
	        "           parent_entity_attribute_id AS element_id " +
	        "    FROM reporting_web_ui_uat.entity_entity_reln ent_reln " +
	        "    LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id " +
	        "    WHERE ent_reln.child_entity = 'OWNER' " +
	        "      AND ent_reln.parent_entity = 'AC_TRANSMISSION_LINE' " +
	        "      AND ent_reln.child_entity_attribute = 'OwnerId' " +
	        "      AND ent_reln.parent_entity_attribute = 'Owner' " +
	        "    GROUP BY parent_entity_attribute_id " +
	        ") owner_details ON owner_details.element_id = atlm.id " +
	        "WHERE ent_master.entity_name = 'AC_TRANSMISSION_LINE_CIRCUIT' " +
	        "  AND ( (TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time) BETWEEN :startTime AND :endTime " +
	        "     OR (TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time) BETWEEN :startTime AND :endTime ) " +
	        "ORDER BY out_date_time DESC",
	        nativeQuery = true)
	List<Map<String, Object>> fetchACTLOutages(
	        @Param("startTime") String startTime,
	        @Param("endTime") String endTime);

	
	//for bus
	@Query(value = "SELECT " +
	        "rto.elementname, " +
	        "ent_master.ENTITY_NAME AS Type, " +
	        "tetm.TRANS_ELEMENT_TYPE AS Voltage_Level, " +
	        "owner_details.owners, " +
	        "sd_type.name AS shut_down_type_name, " +
	        "sd_tag.name AS shutdown_tag, " +
	        "TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time AS out_date_time, " +
	        "TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time AS revived_date_time, " +
	        "reas.reason " +
	        "FROM reporting_web_ui_uat.REAL_TIME_OUTAGE rto " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.Bus b ON b.ID = rto.ELEMENT_ID " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER tetm ON b.VOLTAGE = tetm.TRANS_ELEMENT_TYPE_ID " +
	        "LEFT JOIN reporting_web_ui_uat.outage_reason reas ON reas.id = rto.reason_id " +
	        "LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON ent_master.id = rto.entity_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON sd_tag.id = rto.shutdown_tag_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON sd_type.id = rto.shut_down_type " +
	        "LEFT JOIN ( " +
	        "    SELECT " +
	        "        LISTAGG(own.owner_name, ',') WITHIN GROUP (ORDER BY owner_name) AS owners, " +
	        "        parent_entity_attribute_id AS element_id " +
	        "    FROM reporting_web_ui_uat.entity_entity_reln ent_reln " +
	        "    LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id " +
	        "    WHERE " +
	        "        ent_reln.child_entity = 'OWNER' " +
	        "        AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION' " +
	        "        AND ent_reln.child_entity_attribute = 'OwnerId' " +
	        "        AND ent_reln.parent_entity_attribute = 'Owner' " +
	        "    GROUP BY parent_entity_attribute_id " +
	        ") owner_details ON owner_details.element_id = b.FK_SUBSTATION_ID " +
	        "WHERE ent_master.entity_name = 'BUS' " +
	        "  AND ( " +
	        "    (TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time) BETWEEN :startTime AND :endTime " +
	        "    OR (TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time) BETWEEN :startTime AND :endTime " +
	        ") " +
	        "ORDER BY out_date_time DESC",
	        nativeQuery = true)
	List<Map<String, Object>> fetchBusOutages(
	        @Param("startTime") String startTime,
	        @Param("endTime") String endTime
	);

	//for bus reactor
	@Query(value = "SELECT " +
	        "rto.elementname, " +
	        "ent_master.ENTITY_NAME AS Type, " +
	        "tetm.TRANS_ELEMENT_TYPE AS Voltage_Level, " +
	        "owner_details.owners, " +
	        "sd_type.name AS shut_down_type_name, " +
	        "sd_tag.name AS shutdown_tag, " +
	        "TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time AS out_date_time, " +
	        "TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time AS revived_date_time, " +
	        "reas.reason " +
	        "FROM reporting_web_ui_uat.REAL_TIME_OUTAGE rto " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.BUS_REACTOR br ON br.ID = rto.ELEMENT_ID " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.BUS b ON br.FK_BUS = b.ID " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER tetm ON b.VOLTAGE = tetm.TRANS_ELEMENT_TYPE_ID " +
	        "LEFT JOIN reporting_web_ui_uat.outage_reason reas ON reas.id = rto.reason_id " +
	        "LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON ent_master.id = rto.entity_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON sd_tag.id = rto.shutdown_tag_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON sd_type.id = rto.shut_down_type " +
	        "LEFT JOIN ( " +
	        "    SELECT " +
	        "        LISTAGG(own.owner_name, ',') WITHIN GROUP (ORDER BY owner_name) AS owners, " +
	        "        parent_entity_attribute_id AS element_id " +
	        "    FROM reporting_web_ui_uat.entity_entity_reln ent_reln " +
	        "    LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id " +
	        "    WHERE " +
	        "        ent_reln.child_entity = 'OWNER' " +
	        "        AND ent_reln.parent_entity = 'BUS_REACTOR' " +
	        "        AND ent_reln.child_entity_attribute = 'OwnerId' " +
	        "        AND ent_reln.parent_entity_attribute = 'Owner' " +
	        "    GROUP BY parent_entity_attribute_id " +
	        ") owner_details ON owner_details.element_id = br.id " +
	        "WHERE ent_master.entity_name = 'BUS REACTOR' " +
	        "  AND ( " +
	        "    (TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time) BETWEEN :startTime AND :endTime " +
	        "    OR (TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time) BETWEEN :startTime AND :endTime " +
	        ") " +
	        "ORDER BY out_date_time DESC", nativeQuery = true)
	List<Map<String, Object>> fetchBusReactorOutages(
	        @Param("startTime") String startTime,
	        @Param("endTime") String endTime
	);

	//for fsc
	@Query(value = "SELECT " +
	        "rto.elementname, " +
	        "ent_master.ENTITY_NAME AS Type, " +
	        "tetm.TRANS_ELEMENT_TYPE AS Voltage_Level, " +
	        "owner_details.owners, " +
	        "sd_type.name AS shut_down_type_name, " +
	        "sd_tag.name AS shutdown_tag, " +
	        "TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time AS out_date_time, " +
	        "TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time AS revived_date_time, " +
	        "reas.reason " +
	        "FROM reporting_web_ui_uat.REAL_TIME_OUTAGE rto " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.fsc fsc ON fsc.ID = rto.ELEMENT_ID " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2 ON fsc.FK_SUBSTATION = as2.id " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER tetm ON as2.VOLTAGE_LEVEL = tetm.TRANS_ELEMENT_TYPE_ID " +
	        "LEFT JOIN reporting_web_ui_uat.outage_reason reas ON reas.id = rto.reason_id " +
	        "LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON ent_master.id = rto.entity_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON sd_tag.id = rto.shutdown_tag_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON sd_type.id = rto.shut_down_type " +
	        "LEFT JOIN ( " +
	        "    SELECT " +
	        "        LISTAGG(own.owner_name, ',') WITHIN GROUP (ORDER BY owner_name) AS owners, " +
	        "        parent_entity_attribute_id AS element_id " +
	        "    FROM reporting_web_ui_uat.entity_entity_reln ent_reln " +
	        "    LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id " +
	        "    WHERE " +
	        "        ent_reln.child_entity = 'OWNER' " +
	        "        AND ent_reln.parent_entity = 'FSC' " +
	        "        AND ent_reln.child_entity_attribute = 'OwnerId' " +
	        "        AND ent_reln.parent_entity_attribute = 'Owner' " +
	        "    GROUP BY parent_entity_attribute_id " +
	        ") owner_details ON owner_details.element_id = fsc.id " +
	        "WHERE ent_master.entity_name = 'FSC' " +
	        "  AND ( " +
	        "    (TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time) BETWEEN :startTime AND :endTime " +
	        "    OR (TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time) BETWEEN :startTime AND :endTime " +
	        ") " +
	        "ORDER BY out_date_time DESC", nativeQuery = true)
	List<Map<String, Object>> fetchFSCOutages(
	        @Param("startTime") String startTime,
	        @Param("endTime") String endTime
	);

	//for hvdc pole
	@Query(value = "SELECT " +
	        "rto.elementname, " +
	        "ent_master.ENTITY_NAME AS Type, " +
	        "tetm.TRANS_ELEMENT_TYPE AS Voltage_Level, " +
	        "owner_details.owners, " +
	        "sd_type.name AS shut_down_type_name, " +
	        "sd_tag.name AS shutdown_tag, " +
	        "TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time AS out_date_time, " +
	        "TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time AS revived_date_time, " +
	        "reas.reason " +
	        "FROM reporting_web_ui_uat.REAL_TIME_OUTAGE rto " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.HVDC_POLE hp ON hp.ID = rto.ELEMENT_ID " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2 ON hp.FK_SUBSTATION = as2.id " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER tetm ON as2.VOLTAGE_LEVEL = tetm.TRANS_ELEMENT_TYPE_ID " +
	        "LEFT JOIN reporting_web_ui_uat.outage_reason reas ON reas.id = rto.reason_id " +
	        "LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON ent_master.id = rto.entity_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON sd_tag.id = rto.shutdown_tag_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON sd_type.id = rto.shut_down_type " +
	        "LEFT JOIN ( " +
	        "    SELECT " +
	        "        LISTAGG(own.owner_name, ',') WITHIN GROUP (ORDER BY owner_name) AS owners, " +
	        "        parent_entity_attribute_id AS element_id " +
	        "    FROM reporting_web_ui_uat.entity_entity_reln ent_reln " +
	        "    LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id " +
	        "    WHERE " +
	        "        ent_reln.child_entity = 'OWNER' " +
	        "        AND ent_reln.parent_entity = 'HVDC_POLE' " +
	        "        AND ent_reln.child_entity_attribute = 'OwnerId' " +
	        "        AND ent_reln.parent_entity_attribute = 'Owner' " +
	        "    GROUP BY parent_entity_attribute_id " +
	        ") owner_details ON owner_details.element_id = hp.id " +
	        "WHERE ent_master.entity_name = 'HVDC POLE' " +
	        "  AND ( " +
	        "    (TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time) BETWEEN :startTime AND :endTime " +
	        "    OR (TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time) BETWEEN :startTime AND :endTime " +
	        ") " +
	        "ORDER BY out_date_time DESC", nativeQuery = true)
	List<Map<String, Object>> fetchHVDCPoleOutages(
	        @Param("startTime") String startTime,
	        @Param("endTime") String endTime
	);

	//for hvdc line
	@Query(value = "SELECT " +
	        "rto.elementname, " +
	        "ent_master.ENTITY_NAME AS Type, " +
	        "tetm.TRANS_ELEMENT_TYPE AS Voltage_Level, " +
	        "owner_details.owners, " +
	        "sd_type.name AS shut_down_type_name, " +
	        "sd_tag.name AS shutdown_tag, " +
	        "TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time AS out_date_time, " +
	        "TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time AS revived_date_time, " +
	        "reas.reason " +
	        "FROM reporting_web_ui_uat.REAL_TIME_OUTAGE rto " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.HVDC_LINE_CIRCUIT hlc ON hlc.ID = rto.ELEMENT_ID " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.HVDC_LINE_MASTER hlm ON hlc.HVDC_LINE_ID = hlm.ID " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER tetm ON hlm.FROM_VOLTAGE = tetm.TRANS_ELEMENT_TYPE_ID " +
	        "LEFT JOIN reporting_web_ui_uat.outage_reason reas ON reas.id = rto.reason_id " +
	        "LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON ent_master.id = rto.entity_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON sd_tag.id = rto.shutdown_tag_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON sd_type.id = rto.shut_down_type " +
	        "LEFT JOIN ( " +
	        "    SELECT " +
	        "        LISTAGG(own.owner_name, ',') WITHIN GROUP (ORDER BY owner_name) AS owners, " +
	        "        parent_entity_attribute_id AS element_id " +
	        "    FROM reporting_web_ui_uat.entity_entity_reln ent_reln " +
	        "    LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id " +
	        "    WHERE " +
	        "        ent_reln.child_entity = 'OWNER' " +
	        "        AND ent_reln.parent_entity = 'HVDC_LINE' " +
	        "        AND ent_reln.child_entity_attribute = 'OwnerId' " +
	        "        AND ent_reln.parent_entity_attribute = 'Owner' " +
	        "    GROUP BY parent_entity_attribute_id " +
	        ") owner_details ON owner_details.element_id = hlc.id " +
	        "WHERE ent_master.entity_name = 'HVDC_LINE_CIRCUIT' " +
	        "  AND ( " +
	        "    (TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time) BETWEEN :startTime AND :endTime " +
	        "    OR (TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time) BETWEEN :startTime AND :endTime " +
	        ") " +
	        "ORDER BY out_date_time DESC", nativeQuery = true)
	List<Map<String, Object>> fetchHVDCLineOutages(
	        @Param("startTime") String startTime,
	        @Param("endTime") String endTime
	);

	//for line reactor
	@Query(value = "SELECT " +
	        "rto.elementname, " +
	        "ent_master.ENTITY_NAME AS Type, " +
	        "tetm.TRANS_ELEMENT_TYPE AS Voltage_Level, " +
	        "owner_details.owners, " +
	        "sd_type.name AS shut_down_type_name, " +
	        "sd_tag.name AS shutdown_tag, " +
	        "TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time AS out_date_time, " +
	        "TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time AS revived_date_time, " +
	        "reas.reason " +
	        "FROM reporting_web_ui_uat.REAL_TIME_OUTAGE rto " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.LINE_REACTOR lr ON lr.ID = rto.ELEMENT_ID " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2 ON lr.FK_SUBSTATION = as2.id " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER tetm ON as2.VOLTAGE_LEVEL = tetm.TRANS_ELEMENT_TYPE_ID " +
	        "LEFT JOIN reporting_web_ui_uat.outage_reason reas ON reas.id = rto.reason_id " +
	        "LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON ent_master.id = rto.entity_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON sd_tag.id = rto.shutdown_tag_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON sd_type.id = rto.shut_down_type " +
	        "LEFT JOIN ( " +
	        "    SELECT " +
	        "        LISTAGG(own.owner_name, ',') WITHIN GROUP (ORDER BY owner_name) AS owners, " +
	        "        parent_entity_attribute_id AS element_id " +
	        "    FROM reporting_web_ui_uat.entity_entity_reln ent_reln " +
	        "    LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id " +
	        "    WHERE " +
	        "        ent_reln.child_entity = 'OWNER' " +
	        "        AND ent_reln.parent_entity = 'LINE_REACTOR' " +
	        "        AND ent_reln.child_entity_attribute = 'OwnerId' " +
	        "        AND ent_reln.parent_entity_attribute = 'Owner' " +
	        "    GROUP BY parent_entity_attribute_id " +
	        ") owner_details ON owner_details.element_id = lr.id " +
	        "WHERE ent_master.entity_name = 'LINE_REACTOR' " +
	        "  AND ( " +
	        "    (TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time) BETWEEN :startTime AND :endTime " +
	        "    OR (TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time) BETWEEN :startTime AND :endTime " +
	        ") " +
	        "ORDER BY out_date_time DESC", nativeQuery = true)
	List<Map<String, Object>> fetchLineReactorOutages(
	        @Param("startTime") String startTime,
	        @Param("endTime") String endTime
	);
	//for tcsc
	
	@Query(value = "SELECT " +
	        "rto.elementname, " +
	        "tt.TYPE AS Type, " +
	        "tetm.TRANS_ELEMENT_TYPE AS Voltage_Level, " +
	        "owner_details.owners, " +
	        "sd_type.name AS shut_down_type_name, " +
	        "sd_tag.name AS shutdown_tag, " +
	        "TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time AS out_date_time, " +
	        "TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time AS revived_date_time, " +
	        "reas.reason " +
	        "FROM reporting_web_ui_uat.REAL_TIME_OUTAGE rto " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.TCSC t ON t.ID = rto.ELEMENT_ID " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.TCSC_TYPE tt ON t.TCSC_TYPE_ID = tt.ID " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2 ON t.FK_SUBSTATION = as2.id " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER tetm ON as2.VOLTAGE_LEVEL = tetm.TRANS_ELEMENT_TYPE_ID " +
	        "LEFT JOIN reporting_web_ui_uat.outage_reason reas ON reas.id = rto.reason_id " +
	        "LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON ent_master.id = rto.entity_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON sd_tag.id = rto.shutdown_tag_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON sd_type.id = rto.shut_down_type " +
	        "LEFT JOIN ( " +
	        "    SELECT " +
	        "        LISTAGG(own.owner_name, ',') WITHIN GROUP (ORDER BY owner_name) AS owners, " +
	        "        parent_entity_attribute_id AS element_id " +
	        "    FROM reporting_web_ui_uat.entity_entity_reln ent_reln " +
	        "    LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id " +
	        "    WHERE " +
	        "        ent_reln.child_entity = 'OWNER' " +
	        "        AND ent_reln.parent_entity IN ('STATCOM', 'TCSC', 'MSR', 'MSC') " +
	        "        AND ent_reln.child_entity_attribute = 'OwnerId' " +
	        "        AND ent_reln.parent_entity_attribute = 'Owner' " +
	        "    GROUP BY parent_entity_attribute_id " +
	        ") owner_details ON owner_details.element_id = t.id " +
	        "WHERE ent_master.entity_name = 'TCSC' " +
	        "  AND ( " +
	        "    (TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time) BETWEEN :startTime AND :endTime " +
	        "    OR (TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time) BETWEEN :startTime AND :endTime " +
	        ") " +
	        "ORDER BY out_date_time DESC", nativeQuery = true)
	List<Map<String, Object>> fetchTCSCOutages(
	        @Param("startTime") String startTime,
	        @Param("endTime") String endTime
	);

	//for transformer
	@Query(value = "SELECT " +
	        "rto.elementname, " +
	        "ent_master.ENTITY_NAME AS Type, " +
	        "tetm.TRANS_ELEMENT_TYPE AS Voltage_Level, " +
	        "owner_details.owners, " +
	        "sd_type.name AS shut_down_type_name, " +
	        "sd_tag.name AS shutdown_tag, " +
	        "TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time AS out_date_time, " +
	        "TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time AS revived_date_time, " +
	        "reas.reason " +
	        "FROM reporting_web_ui_uat.REAL_TIME_OUTAGE rto " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.TRANSFORMER t ON t.ID = rto.ELEMENT_ID " +
	        "LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER tetm ON t.HV_VOLTAGE_LEVEL = tetm.TRANS_ELEMENT_TYPE_ID " +
	        "LEFT JOIN reporting_web_ui_uat.outage_reason reas ON reas.id = rto.reason_id " +
	        "LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON ent_master.id = rto.entity_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON sd_tag.id = rto.shutdown_tag_id " +
	        "LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON sd_type.id = rto.shut_down_type " +
	        "LEFT JOIN ( " +
	        "    SELECT " +
	        "        LISTAGG(own.owner_name, ',') WITHIN GROUP (ORDER BY owner_name) AS owners, " +
	        "        parent_entity_attribute_id AS element_id " +
	        "    FROM reporting_web_ui_uat.entity_entity_reln ent_reln " +
	        "    LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id " +
	        "    WHERE " +
	        "        ent_reln.child_entity = 'OWNER' " +
	        "        AND ent_reln.parent_entity = 'TRANSFORMER' " +
	        "        AND ent_reln.child_entity_attribute = 'OwnerId' " +
	        "        AND ent_reln.parent_entity_attribute = 'Owner' " +
	        "    GROUP BY parent_entity_attribute_id " +
	        ") owner_details ON owner_details.element_id = t.id " +
	        "WHERE ent_master.entity_name = 'TRANSFORMER' " +
	        "  AND ( " +
	        "    (TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time) BETWEEN :startTime AND :endTime " +
	        "    OR (TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time) BETWEEN :startTime AND :endTime " +
	        ") " +
	        "ORDER BY out_date_time DESC", nativeQuery = true)
	List<Map<String, Object>> fetchTransformerOutages(
	        @Param("startTime") String startTime,
	        @Param("endTime") String endTime
	);
//query for daily shift wise report for generating elements
	@Query(value=  "SELECT " +
		    "rto.elementname, " +
		    "gu.UNIT_NUMBER, " +
		    "gu.INSTALLED_CAPACITY, " +
		    "ent_master.ENTITY_NAME AS Type, " +
		    "TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time AS out_date_time, " +
		    "TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time AS revived_date_time, " +
		    "owner_details.owners, " +
		    "sd_type.name AS shut_down_type_name, " +
		    "sd_tag.name AS shutdown_tag, " +
		    "reas.reason " +
		    "FROM reporting_web_ui_uat.real_time_outage rto " +
		    "LEFT JOIN REPORTING_WEB_UI_UAT.GENERATING_UNIT gu ON gu.ID = rto.ELEMENT_ID " +
		    "LEFT JOIN REPORTING_WEB_UI_UAT.GENERATING_STATION gs ON gs.ID = gu.FK_GENERATING_STATION " +
		    "LEFT JOIN reporting_web_ui_uat.outage_reason reas ON reas.id = rto.reason_id " +
		    "LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON ent_master.id = rto.entity_id " +
		    "LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON sd_tag.id = rto.shutdown_tag_id " +
		    "LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON sd_type.id = rto.shut_down_type " +
		    "LEFT JOIN ( " +
		    "    SELECT " +
		    "        LISTAGG(own.owner_name, ',') WITHIN GROUP (ORDER BY owner_name) AS owners, " +
		    "        parent_entity_attribute_id AS element_id " +
		    "    FROM reporting_web_ui_uat.entity_entity_reln ent_reln " +
		    "    LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id " +
		    "    WHERE " +
		    "        ent_reln.child_entity = 'Owner' " +
		    "        AND ent_reln.parent_entity = 'GENERATING_STATION' " +
		    "        AND ent_reln.child_entity_attribute = 'OwnerId' " +
		    "        AND ent_reln.parent_entity_attribute = 'Owner' " +
		    "    GROUP BY parent_entity_attribute_id " +
		    ") owner_details ON owner_details.element_id = gs.id " +
		    "WHERE ent_master.entity_name = 'GENERATING_UNIT' " +
		    "  AND ( " +
		    "    (TO_CHAR(rto.outage_date, 'YYYY-MM-DD') || ' ' || rto.outage_time) BETWEEN :startTime AND :endTime " +
		    "    OR (TO_CHAR(rto.revived_date, 'YYYY-MM-DD') || ' ' || rto.revived_time) BETWEEN :startTime AND :endTime " +
		    ") " +
		    "ORDER BY out_date_time DESC", nativeQuery = true)
	List<CustomReportsGenUnitResultDto> fetchgeneratingElementOutages(
			@Param("startTime") String startTime,
	        @Param("endTime") String endTime
	);
	    
}


