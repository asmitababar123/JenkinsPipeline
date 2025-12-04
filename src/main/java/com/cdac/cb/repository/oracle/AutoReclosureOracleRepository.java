package com.cdac.cb.repository.oracle;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.cb.dto.oracle.FetchOwnersForcedEmergencyDTO;
import com.cdac.cb.model.oracle.Bus;

@Repository
public interface AutoReclosureOracleRepository extends JpaRepository<Bus, Integer>
{
	//Push auto-reclosure to oracle
	@Modifying
	@Transactional
	/*@Query(value="INSERT INTO REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE \r\n"
			+ "(ID, ENTITY_ID, ELEMENT_ID, OUTAGE_DATE, OUTAGE_TIME, REVIVED_DATE, REVIVED_TIME,\r\n"
			+ "CREATED_DATE, MODIFIED_DATE,shut_down_type,reason_id,\r\n"
			+ "CREATED_BY, MODIFIED_BY, REGION_ID, ELEMENTNAME,\r\n"
			+ "SHUTDOWNREQUEST_ID)\r\n"
			+ "VALUES\r\n"
			+ "(:ID, :ENTITY_ID, :ELEMENT_ID, :OUTAGE_DATE,:OUTAGE_TIME, :revivalDate, :revivalTime,\r\n"
			+ "current_timestamp, current_timestamp,:shutdownTypeId,0,\r\n"
			+ ":CREATED_BY, :MODIFIED_BY, :REGION_ID, :ELEMENTNAME,\r\n"
			+ "0)", nativeQuery=true)*/
	@Query(value="insert into reporting_web_ui_uat.real_time_outage(ID, ENTITY_ID, ELEMENT_ID, OUTAGE_DATE, \r\n"
			+ "OUTAGE_TIME, REVIVED_DATE, REVIVED_TIME, RELAY_INDICATION_SENDING_ID,RELAY_INDICATION_RECIEVING_ID,CREATED_DATE,\r\n"
			+ "SHUT_DOWN_TYPE, CREATED_BY, MODIFIED_BY, REGION_ID, ELEMENTNAME, REASON_ID,\r\n"
			+ "SHUTDOWNREQUEST_ID, LOAD_AFFECTED, IS_LOAD_OR_GEN_AFFECTED, SHUTDOWN_TAG_ID, IS_DELETED)\r\n"
			+ "values (:ID, :ENTITY_ID, :ELEMENT_ID, :OUTAGE_DATE, :OUTAGE_TIME, :revivalDate, :revivalTime,\r\n"
			+ "0, 0, CURRENT_TIMESTAMP, :shutdownTypeId, \r\n"
			+ ":CREATED_BY, :MODIFIED_BY, :REGION_ID, :ELEMENTNAME, :reasonId, 0, 0, 0, :outageTagId, NULL)",
			nativeQuery=true)
	void oracleInsertionRepo(@Param("ID") long id, @Param("ENTITY_ID") int entityId, @Param("ELEMENT_ID") int elementId,
	@Param("OUTAGE_DATE") LocalDateTime outageDate, @Param("OUTAGE_TIME") String outageTimeString, @Param("revivalDate")
	LocalDateTime revivalDate, @Param("revivalTime") String revivalTimeString, @Param("CREATED_BY") int createdBy,
	@Param("MODIFIED_BY") int modifiedBy, @Param("REGION_ID") int regionId, @Param("ELEMENTNAME") String elementName,
	@Param("shutdownTypeId") int shutdownTypeId, @Param("reasonId") Long reasonId, @Param("outageTagId") int outageTagId);
	//EXPECTED_DATE, EXPECTED_TIME
	//:expectedDate, :expectedTime
	
	@Query(value="SELECT max(rto.ID)+1 FROM REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE rto", nativeQuery=true)
	Long getOracleRTOTableMaxId();
	
	//Insert reclosure reason into Oracle
	@Modifying
	@Transactional
	@Query(value="INSERT INTO REPORTING_WEB_UI_UAT.OUTAGE_REASON(ID, OUTAGE_TYPE_ID, REASON)\r\n"
			+ "VALUES (:id, :shutdownTypeId, :reason)", nativeQuery=true)
	int insertReclosureReason(@Param("id") Long ID, @Param("shutdownTypeId") int shtdownTypeId, @Param("reason") String reason);
	
	//Get max(ID) for OUTAGE_REASON
	@Query(value="SELECT MAX(ID)+1 FROM REPORTING_WEB_UI_UAT.OUTAGE_REASON", nativeQuery=true)
	Long getMaxIdOutageReason(@Param("shutdownTypeId") int shutdownTypeId, @Param("reason") String reason);
	//WHERE OUTAGE_TYPE_ID=:shutdownTypeId AND REASON=:reason
	
	//Get shutdown type ID for forced, auto-reclosure and tripping (FORCED-RTO in oracle)
	@Query(value="SELECT sot.ID FROM REPORTING_WEB_UI_UAT.SHUTDOWN_OUTAGE_TYPE sot WHERE sot.IS_APPROVED=0 AND\r\n"
			+ "sot.IS_GENERATOR=0 AND sot.CATEGORY='RTO' AND sot.NAME='FORCED'", nativeQuery=true)
	int getReclosureShutdownTypeId();
	
	//Get outage tag id
	@Query(value="SELECT ID FROM REPORTING_WEB_UI_UAT.SHUTDOWN_OUTAGE_TAG WHERE\r\n"
			+ "SHUTDOWN_OUTAGE_TYPE_ID=:shutdownTypeId AND NAME='Outage'", nativeQuery=true)
	int getTrippingShutdownTagId(@Param("shutdownTypeId") int shutdownTypeId);
	
	//Get reason id to update outage reason
	@Query(value="SELECT REASON_ID FROM REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE WHERE ID=:ID", nativeQuery=true)
	Long getReasonId(@Param("ID") Long id);
	
	//Update outage reason
	@Modifying
	@Transactional
	@Query(value="UPDATE REPORTING_WEB_UI_UAT.OUTAGE_REASON\r\n"
			+ "SET REASON=:REASON\r\n"
			+ "WHERE ID=:ID", nativeQuery=true)
	int updateOutageReasonRepo
	(
			@Param("ID") Long id,
			@Param("REASON") String reason
	);
	
	//Push tripping outage to Oracle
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
			+ "    SHUTDOWNREQUEST_ID, LOAD_AFFECTED, IS_LOAD_OR_GEN_AFFECTED, SHUTDOWN_TAG_ID, IS_DELETED, EXPECTED_DATE, EXPECTED_TIME)\r\n"
			+ "    values (:id, :elemTypeId, :elementId, :outageDate, :outageTime, 0, 0, CURRENT_TIMESTAMP, :outageTypeId, \r\n"
			+ "    :createdBy, :modifiedBy, :regionId, :elementName, :reasonId, 0, 0, 0, :shutdownTagId, NULL,\r\n"
			+ ":expectedDate, :expectedTime)",
			nativeQuery=true)
	void oracleInsertionRepo(@Param("id") long id, @Param("elemTypeId") int entityId, @Param("elementId") int elementId,
	@Param("outageDate") LocalDateTime outageDate, @Param("outageTime") String outageTimeString, 
	@Param("elementName") String elementName, @Param("outageTypeId") int shutdownTypeId,
	@Param("expectedDate") LocalDateTime expectedDate, @Param("expectedTime") String expectedTime,
	@Param("createdBy") int createdBy, @Param("modifiedBy") int modifiedBy, @Param("regionId") int regionId,
	@Param("shutdownTagId") int shutdownTagId, @Param("reasonId") Long reasonId);
	
	//Fetch owners to check if requested element is associated with the currently logged-in user
	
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
}
