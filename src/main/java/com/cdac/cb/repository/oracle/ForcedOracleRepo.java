package com.cdac.cb.repository.oracle;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.cb.dto.oracle.GetOutageTagFromOracleDTO;
import com.cdac.cb.dto.postgres.FetchElementNameForcedOutageDTO;
import com.cdac.cb.dto.postgres.RegionalSummaryReportDetailsDto;
import com.cdac.cb.dto.postgres.RegionalSummaryReportDto;
import com.cdac.cb.model.oracle.Bus;

@Repository
public interface ForcedOracleRepo extends JpaRepository<Bus, Integer>
{
	//Get list of tags for forced outage
	@Query(value="SELECT sot.ID, sot.NAME FROM REPORTING_WEB_UI_UAT.SHUTDOWN_OUTAGE_TAG sot WHERE\r\n"
			+ "sot.SHUTDOWN_OUTAGE_TYPE_ID=:shutdownTypeId", nativeQuery=true)
	List<GetOutageTagFromOracleDTO> getForcedOutageTagsFromOracleRepo(@Param("shutdownTypeId") int shutdownTypeId);
	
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
			+ "(:ID, :ENTITY_ID, :ELEMENT_ID, :OUTAGE_DATE, :OUTAGE_TIME,\r\n"
			+ " current_timestamp, current_timestamp,:shutdownTypeId,0,\r\n"
			+ ":CREATED_BY, :MODIFIED_BY, :REGION_ID, :ELEMENTNAME,\r\n"
			+ "0)", nativeQuery=true)*/
	@Query(value="insert into reporting_web_ui_uat.real_time_outage(ID, ENTITY_ID, ELEMENT_ID, OUTAGE_DATE, \r\n"
			+ "    OUTAGE_TIME, RELAY_INDICATION_SENDING_ID, RELAY_INDICATION_RECIEVING_ID, CREATED_DATE, \r\n"
			+ "    SHUT_DOWN_TYPE, CREATED_BY, MODIFIED_BY, REGION_ID, ELEMENTNAME, REASON_ID,\r\n"
			+ "    SHUTDOWNREQUEST_ID, LOAD_AFFECTED, IS_LOAD_OR_GEN_AFFECTED, SHUTDOWN_TAG_ID, IS_DELETED) values \r\n"
			+ "    (:id, :elemTypeId, :elementId, :outageDate, :outageTime, 0, 0, CURRENT_TIMESTAMP, :outageTypeId, \r\n"
			+ "    :CREATED_BY, :MODIFIED_BY, :REGION_ID, :elementName, :reasonId, 0, 0, 0, :outageTagId, NULL)", nativeQuery=true)
	void oracleInsertionRepo(@Param("id") long id, @Param("elemTypeId") int entityId, @Param("elementId") int elementId,
	@Param("outageDate") LocalDateTime outageDateTime, @Param("outageTime") String outageTimeString, 
	@Param("elementName") String elementName, @Param("outageTypeId") int shutdownTypeId, @Param("outageTagId") int shutdownTagId,
	@Param("reasonId") Long reasonId, @Param("CREATED_BY") int createdBy, @Param("MODIFIED_BY") int modifiedBy,
	@Param("REGION_ID") int regionId);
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
									  @Param("ID") long shutdownRequestId);//forcedRequestId
	
	//Fetch element names
	
	/*@Query(value = "SELECT ckt.ID,ckt.LINE_CIRCUIT_NAME AS element_name, line.VOLTAGE as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.AC_TRANSMISSION_LINE_CIRCUIT ckt\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT lm.id,\r\n"
			+ "            vol.TRANS_ELEMENT_TYPE AS voltage\r\n"
			+ "        FROM REPORTING_WEB_UI_UAT.AC_TRANS_LINE_MASTER lm\r\n"
			+ "            LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER vol ON vol.TRANS_ELEMENT_TYPE_ID = lm.VOLTAGE_LEVEL\r\n"
			+ "    ) line ON line.id = ckt.line_id\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        select LISTAGG(own.owner_name, ',') WITHIN GROUP (\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP (\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id as element_id\r\n"
			+ "        from REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "            left join REPORTING_WEB_UI_UAT.owner own on own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        where ent_reln.CHILD_ENTITY = 'OWNER'\r\n"
			+ "            and ent_reln.parent_entity = 'AC_TRANSMISSION_LINE'\r\n"
			+ "            and ent_reln.CHILD_ENTITY_ATTRIBUTE = 'OwnerId'\r\n"
			+ "            and ent_reln.PARENT_ENTITY_ATTRIBUTE = 'Owner'\r\n"
			+ "        group by parent_entity_attribute_id\r\n"
			+ "    ) owner_details on owner_details.element_id = ckt.id", nativeQuery = true)*/
	@Query(value="SELECT ckt.ID,\r\n"
			+ "    ckt.LINE_CIRCUIT_NAME AS element_name,\r\n"
			/*+ "    ckt.CIRCUIT_NUMBER,\r\n"
			+ "    ckt.LENGTH,\r\n"*/
			+ "    line.VOLTAGE AS voltage\r\n"
			/*+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"*/
			+ "FROM REPORTING_WEB_UI_UAT.AC_TRANSMISSION_LINE_CIRCUIT ckt\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT lm.id,\r\n"
			+ "            vol.TRANS_ELEMENT_TYPE AS voltage\r\n"
			+ "        FROM REPORTING_WEB_UI_UAT.AC_TRANS_LINE_MASTER lm\r\n"
			+ "            LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER vol ON vol.TRANS_ELEMENT_TYPE_ID = lm.VOLTAGE_LEVEL\r\n"
			+ "    ) line ON line.id = ckt.line_id\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        select LISTAGG(own.owner_name, ',') WITHIN GROUP (\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP (\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id as element_id\r\n"
			+ "        from REPORTING_WEB_UI_UAT.entity_entity_reln ent_reln\r\n"
			+ "            left join REPORTING_WEB_UI_UAT.owner own on own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        where ent_reln.CHILD_ENTITY = 'OWNER'\r\n"
			+ "            and ent_reln.parent_entity = 'AC_TRANSMISSION_LINE'\r\n"
			+ "            and ent_reln.CHILD_ENTITY_ATTRIBUTE = 'OwnerId'\r\n"
			+ "            and ent_reln.PARENT_ENTITY_ATTRIBUTE = 'Owner'\r\n"
			+ "        group by parent_entity_attribute_id\r\n"
			+ "    ) owner_details on owner_details.element_id = ckt.id", nativeQuery=true)
	List<FetchElementNameForcedOutageDTO> getForcedOutageElementACLineRepo();
	
	
	/*@Query(value = "SELECT b.ID,b.BAY_NAME AS element_name, vol.TRANS_ELEMENT_TYPE as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.BAY b\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.BAY_TYPE bt ON bt.ID = b.BAY_TYPE_ID\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2 ON as2.ID = b.STATION_ID\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER vol ON vol.TRANS_ELEMENT_TYPE_ID = b.VOLTAGE_ID\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'BAY'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = b.id", nativeQuery = true)*/
	@Query(value="SELECT b.ID,\r\n"
			+ "    b.BAY_NAME AS element_name,\r\n"
			/*+ "    b.BAY_NUMBER,\r\n"
			+ "    as2.SUBSTATION_NAME,\r\n"
			+ "    bt.TYPE,\r\n"*/
			+ "    vol.TRANS_ELEMENT_TYPE AS voltage\r\n"
			/*+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"*/
			+ "FROM REPORTING_WEB_UI_UAT.BAY b\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.BAY_TYPE bt ON bt.ID = b.BAY_TYPE_ID\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2 ON as2.ID = b.STATION_ID\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER vol ON vol.TRANS_ELEMENT_TYPE_ID = b.VOLTAGE_ID\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'BAY'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = b.id", nativeQuery=true)
	List<FetchElementNameForcedOutageDTO> getForcedOutageElementBayRepo();
	
	/*@Query(value = "SELECT b.ID,b.BUS_NAME AS element_name, vol.TRANS_ELEMENT_TYPE as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.BUS b\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2 ON as2.ID = b.FK_SUBSTATION_ID\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER vol ON vol.TRANS_ELEMENT_TYPE_ID = b.VOLTAGE\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = as2.id", nativeQuery = true)*/
	@Query(value="SELECT b.ID,\r\n"
			+ "    b.BUS_NAME AS element_name,\r\n"
			/*+ "    b.BUS_NUMBER,\r\n"*/
			+ "    vol.TRANS_ELEMENT_TYPE AS voltage\r\n"
			/*+ "    as2.SUBSTATION_NAME,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"*/
			+ "FROM REPORTING_WEB_UI_UAT.BUS b\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2 ON as2.ID = b.FK_SUBSTATION_ID\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER vol ON vol.TRANS_ELEMENT_TYPE_ID = b.VOLTAGE\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'ASSOCIATE_SUBSTATION'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = as2.id", nativeQuery=true)
	List<FetchElementNameForcedOutageDTO> getForcedOutageElementBusRepo();
	
	/*@Query(value = "SELECT br.ID,\r\n"
			+ "    br.REACTOR_NAME AS element_name, '' as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.BUS_REACTOR br\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2 ON as2.ID = br.FK_SUBSTATION\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'BUS_REACTOR'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = br.id", nativeQuery = true)*/
	@Query(value="SELECT br.ID,\r\n"
			+ "    br.REACTOR_NAME AS element_name,\r\n"
			/*+ "    br.MVAR_CAPACITY,\r\n"
			+ "    as2.SUBSTATION_NAME,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS,\r\n"*/
			+ " '' as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.BUS_REACTOR br\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2 ON as2.ID = br.FK_SUBSTATION\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'BUS_REACTOR'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = br.id", nativeQuery=true)
	List<FetchElementNameForcedOutageDTO> getForcedOutageElementBRRepo();
	
	/*@Query(value = "SELECT f.ID,\r\n"
			+ "    f.FSC_NAME AS element_name, '' as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.FSC f\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2 ON as2.ID = f.FK_SUBSTATION\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'FSC'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = f.id", nativeQuery = true)*/
	@Query(value="SELECT f.ID,\r\n"
			+ "    f.FSC_NAME AS element_name,\r\n"
			/*+ "    as2.SUBSTATION_NAME,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS,\r\n"*/
			+ " '' as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.FSC f\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2 ON as2.ID = f.FK_SUBSTATION\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'FSC'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = f.id", nativeQuery=true)
	List<FetchElementNameForcedOutageDTO> getForcedOutageElementFSCRepo();
	
	/*@Query(value = "SELECT gu.ID,\r\n"
			+ "    gu.UNIT_NAME AS element_name, '' as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.GENERATING_UNIT gu\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER vol ON vol.TRANS_ELEMENT_TYPE_ID = gu.GENERATING_VOLTAGE_KV\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'Owner'\r\n"
			+ "            AND ent_reln.parent_entity = 'GENERATING_STATION'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = gu.fk_generating_station\r\n"
			+ "WHERE gu.ACTIVE=1", nativeQuery = true)*/
	@Query(value="SELECT gu.ID,\r\n"
			+ "    gu.UNIT_NAME AS element_name,\r\n"
			+ "    vol.TRANS_ELEMENT_TYPE AS voltage\r\n"
			/*+ "    gu.INSTALLED_CAPACITY,\r\n"
			+ "    gu.MVA_CAPACITY,\r\n"
			+ "    gu.UNIT_NUMBER,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"*/
			+ "FROM REPORTING_WEB_UI_UAT.GENERATING_UNIT gu\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER vol ON vol.TRANS_ELEMENT_TYPE_ID = gu.GENERATING_VOLTAGE_KV\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'Owner'\r\n"
			+ "            AND ent_reln.parent_entity = 'GENERATING_STATION'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = gu.fk_generating_station\r\n"
			+ "WHERE gu.ACTIVE=1", nativeQuery=true)
	List<FetchElementNameForcedOutageDTO> getForcedOutageElementGURepo();
	
	/*@Query(value = "SELECT hlc.id,\r\n"
			+ "    hlc.LINE_CIRCUIT_NAME AS element_name, line.voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.HVDC_LINE_CIRCUIT hlc\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT hlm.*,\r\n"
			+ "            vol.TRANS_ELEMENT_TYPE AS voltage\r\n"
			+ "        FROM REPORTING_WEB_UI_UAT.HVDC_LINE_MASTER hlm\r\n"
			+ "            LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER vol ON vol.TRANS_ELEMENT_TYPE_ID = hlm.FROM_VOLTAGE\r\n"
			+ "    ) line ON line.ID = HLC.HVDC_LINE_ID\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'HVDC_LINE'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = hlc.id", nativeQuery = true)*/
	@Query(value="SELECT hlc.id,\r\n"
			+ "    hlc.LINE_CIRCUIT_NAME AS element_name,\r\n"
			+ "    line.voltage\r\n"
			/*+ "    hlc.CIRCUIT_NO,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"*/
			+ "FROM REPORTING_WEB_UI_UAT.HVDC_LINE_CIRCUIT hlc\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT hlm.*,\r\n"
			+ "            vol.TRANS_ELEMENT_TYPE AS voltage\r\n"
			+ "        FROM REPORTING_WEB_UI_UAT.HVDC_LINE_MASTER hlm\r\n"
			+ "            LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER vol ON vol.TRANS_ELEMENT_TYPE_ID = hlm.FROM_VOLTAGE\r\n"
			+ "    ) line ON line.ID = HLC.HVDC_LINE_ID\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'HVDC_LINE'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = hlc.id", nativeQuery=true)
	List<FetchElementNameForcedOutageDTO> getForcedOutageEmerOutElementHVDCLRepo();
	
	/*@Query(value = "SELECT hp.id,\r\n"
			+ "    hp.POLE_NAME AS element_name, stn.voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.HVDC_POLE hp\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT as2.*,\r\n"
			+ "            vol.TRANS_ELEMENT_TYPE AS voltage\r\n"
			+ "        FROM REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2\r\n"
			+ "            LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER vol ON vol.TRANS_ELEMENT_TYPE_ID = as2.VOLTAGE_LEVEL\r\n"
			+ "    ) stn ON stn.id = hp.FK_SUBSTATION\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'HVDC_POLE'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = hp.id", nativeQuery = true)*/
	@Query(value="SELECT hp.id,\r\n"
			+ "    hp.POLE_NAME AS element_name,\r\n"
			+ "stn.voltage\r\n"
			/*+ "    stn.SUBSTATION_NAME,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"*/
			+ "FROM REPORTING_WEB_UI_UAT.HVDC_POLE hp\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT as2.*,\r\n"
			+ "            vol.TRANS_ELEMENT_TYPE AS voltage\r\n"
			+ "        FROM REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2\r\n"
			+ "            LEFT JOIN REPORTING_WEB_UI_UAT.TRANS_ELEMENT_TYPE_MASTER vol ON vol.TRANS_ELEMENT_TYPE_ID = as2.VOLTAGE_LEVEL\r\n"
			+ "    ) stn ON stn.id = hp.FK_SUBSTATION\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'HVDC_POLE'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = hp.id", nativeQuery=true)
	List<FetchElementNameForcedOutageDTO> getForcedOutageElementHVDCPRepo();
	
	/*@Query(value = "SELECT lr.ID,\r\n"
			+ "    lr.REACTOR_NAME AS element_name, '' as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.LINE_REACTOR lr\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2 ON as2.ID = lr.FK_SUBSTATION\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.AC_TRANSMISSION_LINE_CIRCUIT atlc ON ATLC.id = lr.FK_LINE_ID\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'LINE_REACTOR'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = lr.id", nativeQuery = true)*/
	@Query(value="SELECT lr.ID,\r\n"
			+ "    lr.REACTOR_NAME AS element_name,\r\n"
			/*+ "    lr.MVAR_CAPACITY,\r\n"
			+ "    as2.SUBSTATION_NAME,\r\n"
			+ "    ATLC.LINE_CIRCUIT_NAME,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS,\r\n"*/
			+ " '' as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.LINE_REACTOR lr\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.ASSOCIATE_SUBSTATION as2 ON as2.ID = lr.FK_SUBSTATION\r\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.AC_TRANSMISSION_LINE_CIRCUIT atlc ON ATLC.id = lr.FK_LINE_ID\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'LINE_REACTOR'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = lr.id", nativeQuery=true)
	List<FetchElementNameForcedOutageDTO> getForcedOutageElementLRRepo();
	
	/*@Query(value = "SELECT t.ID,\r\n"
			+ "    t.TCSC_NAME AS element_name, '' as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.TCSC t\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity IN (\r\n"
			+ "                'STATCOM',\r\n"
			+ "                'TCSC',\r\n"
			+ "                'MSR',\r\n"
			+ "                'MSC'\r\n"
			+ "            )\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = t.id", nativeQuery = true)*/
	@Query(value="SELECT t.ID,\r\n"
			+ "    t.TCSC_NAME AS element_name,\r\n"
			/*+ "    t.PERC_VARIABLE_COMPENSATION,\r\n"
			+ "    t.PERC_FIXED_COMPENSATION,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS,\r\n"*/
			+ " '' as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.TCSC t\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity IN (\r\n"
			+ "                'STATCOM',\r\n"
			+ "                'TCSC',\r\n"
			+ "                'MSR',\r\n"
			+ "                'MSC'\r\n"
			+ "            )\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = t.id", nativeQuery=true)
	List<FetchElementNameForcedOutageDTO> getForcedOutageElementTCSCRepo();
	
	/*@Query(value = "SELECT t.id,\r\n"
			+ "    t.TRANSFORMER_NAME AS element_name, t.MVA_CAPACITY as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.TRANSFORMER t\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'TRANSFORMER'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = t.id", nativeQuery = true)*/
	/*@Query(value="SELECT t.id,\r\n"
			+ "    t.TRANSFORMER_NAME AS element_name, '' as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.TRANSFORMER t\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'TRANSFORMER'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = t.id\r\n"+
			"WHERE t.TRANSFORMER_NAME IS NOT NULL", nativeQuery=true)*/
	@Query(value="SELECT t.id,\r\n"
			+ "    t.TRANSFORMER_NAME AS element_name,\r\n"
			/*+ "    t.MVA_CAPACITY,\r\n"
			+ "    t.TYPE_GT_ICT,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS,\r\n"*/
			+ " '' as voltage\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.TRANSFORMER t\r\n"
			+ "    LEFT JOIN (\r\n"
			+ "        SELECT LISTAGG(own.owner_name, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owners,\r\n"
			+ "            LISTAGG(own.id, ',') WITHIN GROUP(\r\n"
			+ "                ORDER BY owner_name\r\n"
			+ "            ) AS owner_ids,\r\n"
			+ "            parent_entity_attribute_id AS element_id\r\n"
			+ "        FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
			+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
			+ "        WHERE ent_reln.child_entity = 'OWNER'\r\n"
			+ "            AND ent_reln.parent_entity = 'TRANSFORMER'\r\n"
			+ "            AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
			+ "            AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
			+ "        GROUP BY parent_entity_attribute_id\r\n"
			+ "    ) owner_details ON owner_details.element_id = t.id\r\n"
			+ "WHERE t.TRANSFORMER_NAME IS NOT NULL", nativeQuery=true)
	List<FetchElementNameForcedOutageDTO> getForcedOutageElementTransformerRepo();
	
	//Query for regional summary report(RM)
	@Query(value =
	"SELECT " +
	"   SUM(CASE WHEN shut_down_type_name = 'PLANNED' THEN INSTALLED_CAPACITY ELSE 0 END) AS plannedMw, " +
	"   SUM(CASE WHEN shut_down_type_name = 'FORCED' THEN INSTALLED_CAPACITY ELSE 0 END) AS forcedMw, " +
	"   SUM(CASE WHEN shutdown_tag = 'RSD' THEN INSTALLED_CAPACITY ELSE 0 END) AS rsdMw, " +
	"   SUM(CASE WHEN expected_date = TO_CHAR(CURRENT_DATE, 'YYYY-MM-DD') THEN INSTALLED_CAPACITY ELSE 0 END) AS expectedTodayMw " +
	"FROM ( " +
	"   SELECT " +
	"       outages.elementname, " +
	"       ssm.FULL_NAME AS state_name, " +
	"       owner_details.owners, " +
	"       gs.GENERATING_STATION_NAME AS station_name, " +
	"       gst.NAME AS station_type, " +
	"       gu.UNIT_NUMBER, " +
	"       gu.INSTALLED_CAPACITY, " +
	"       cm.CLASSIFICATION, " +
	"       TO_CHAR(outages.outage_date, 'YYYY-MM-DD') || ' ' || outages.outage_time AS out_date_time, " +
	"       TO_CHAR(outages.revived_date, 'YYYY-MM-DD') || ' ' || outages.revived_time AS revived_date_time, " +
	"       TO_CHAR(outages.expected_date, 'YYYY-MM-DD') AS expected_date, " +
	"       outages.expected_time, " +
	"       sd_type.name AS shut_down_type_name, " +
	"       sd_tag.name AS shutdown_tag, " +
	"       reas.reason " +
	"   FROM reporting_web_ui_uat.real_time_outage outages " +
	"   LEFT JOIN reporting_web_ui_uat.outage_reason reas ON reas.id = outages.reason_id " +
	"   LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON ent_master.id = outages.entity_id " +
	"   LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON sd_tag.id = outages.shutdown_tag_id " +
	"   LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON sd_type.id = outages.shut_down_type " +
	"   LEFT JOIN reporting_web_ui_uat.generating_unit gu ON gu.id = outages.element_id " +
	"   LEFT JOIN reporting_web_ui_uat.generating_station gs ON gs.id = gu.fk_generating_station " +
	"   LEFT JOIN reporting_web_ui_uat.classification_master cm ON cm.id = gs.classification_id " +
	"   LEFT JOIN reporting_web_ui_uat.srldc_state_master ssm ON ssm.id = gs.location_id " +
	"   LEFT JOIN reporting_web_ui_uat.generating_station_type gst ON gst.id = gs.station_type " +
	"   LEFT JOIN ( " +
	"       SELECT " +
	"           LISTAGG(own.owner_name, ',') WITHIN GROUP (ORDER BY owner_name) AS owners, " +
	"           parent_entity_attribute_id AS element_id " +
	"       FROM reporting_web_ui_uat.entity_entity_reln ent_reln " +
	"       LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id " +
	"       WHERE ent_reln.child_entity = 'Owner' " +
	"         AND ent_reln.parent_entity = 'GENERATING_STATION' " +
	"         AND ent_reln.child_entity_attribute = 'OwnerId' " +
	"         AND ent_reln.parent_entity_attribute = 'Owner' " +
	"       GROUP BY parent_entity_attribute_id " +
	"   ) owner_details ON owner_details.element_id = gu.fk_generating_station " +
	"   WHERE ent_master.entity_name = 'GENERATING_UNIT' " +
	"     AND (TO_CHAR(outages.outage_date, 'YYYY-MM-DD') || ' ' || outages.outage_time) <= :targetDatetime " +
	"     AND ( outages.revived_date IS NULL " +
	"           OR (TO_CHAR(outages.revived_date, 'YYYY-MM-DD') || ' ' || outages.revived_time) >= :targetDatetime ) " +
	")outage_data",
	nativeQuery = true
	)
	RegionalSummaryReportDto getRegionalSummary(@Param("targetDatetime") String targetDatetime);


	
	//Query for regional summary report  view details(RM)
		@Query(value ="SELECT\r\n"
				+ "            outages.elementname,\r\n"
				+ "            ssm.FULL_NAME AS state_name,\r\n"
				+ "            owner_details.owners,\r\n"
				+ "            gs.GENERATING_STATION_NAME AS station_name,\r\n"
				+ "            gst.NAME AS station_type,\r\n"
				+ "            gu.UNIT_NUMBER,\r\n"
				+ "            gu.INSTALLED_CAPACITY,\r\n"
				+ "            cm.CLASSIFICATION,\r\n"
				+ "            TO_CHAR(outages.outage_date, 'YYYY-MM-DD') || ' ' || outages.outage_time AS out_date_time,\r\n"
				+ "            TO_CHAR(outages.revived_date, 'YYYY-MM-DD') || ' ' || outages.revived_time AS revived_date_time,\r\n"
				+ "            TO_CHAR(outages.expected_date, 'YYYY-MM-DD') AS expected_date,\r\n"
				+ "            outages.expected_time,\r\n"
				+ "            sd_type.name AS shut_down_type_name,\r\n"
				+ "            sd_tag.name AS shutdown_tag,\r\n"
				+ "            reas.reason\r\n"
				+ "        FROM reporting_web_ui_uat.real_time_outage outages\r\n"
				+ "        LEFT JOIN reporting_web_ui_uat.outage_reason reas ON reas.id = outages.reason_id\r\n"
				+ "        LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON ent_master.id = outages.entity_id\r\n"
				+ "        LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON sd_tag.id = outages.shutdown_tag_id\r\n"
				+ "        LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON sd_type.id = outages.shut_down_type\r\n"
				+ "        LEFT JOIN reporting_web_ui_uat.generating_unit gu ON gu.id = outages.element_id\r\n"
				+ "        LEFT JOIN reporting_web_ui_uat.generating_station gs ON gs.id = gu.fk_generating_station\r\n"
				+ "        LEFT JOIN reporting_web_ui_uat.classification_master cm ON cm.id = gs.classification_id\r\n"
				+ "        LEFT JOIN reporting_web_ui_uat.srldc_state_master ssm ON ssm.id = gs.location_id\r\n"
				+ "        LEFT JOIN reporting_web_ui_uat.generating_station_type gst ON gst.id = gs.station_type\r\n"
				+ "        LEFT JOIN (\r\n"
				+ "            SELECT\r\n"
				+ "                LISTAGG(own.owner_name, ',') WITHIN GROUP (ORDER BY owner_name) AS owners,\r\n"
				+ "                parent_entity_attribute_id AS element_id\r\n"
				+ "            FROM reporting_web_ui_uat.entity_entity_reln ent_reln\r\n"
				+ "            LEFT JOIN reporting_web_ui_uat.owner own ON own.id = ent_reln.child_entity_attribute_id\r\n"
				+ "            WHERE\r\n"
				+ "                ent_reln.child_entity = 'Owner'\r\n"
				+ "                AND ent_reln.parent_entity = 'GENERATING_STATION'\r\n"
				+ "                AND ent_reln.child_entity_attribute = 'OwnerId'\r\n"
				+ "                AND ent_reln.parent_entity_attribute = 'Owner'\r\n"
				+ "            GROUP BY parent_entity_attribute_id\r\n"
				+ "        ) owner_details ON owner_details.element_id = gu.fk_generating_station\r\n"
				+ "        WHERE\r\n"
				+ "            ent_master.entity_name = 'GENERATING_UNIT'\r\n"
				+ "            AND (TO_CHAR(outages.outage_date, 'YYYY-MM-DD') || ' ' || outages.outage_time) <= TO_CHAR(CURRENT_TIMESTAMP, 'YYYY-MM-DD HH24:MI:SS')\r\n"
				+ "            AND (\r\n"
				+ "                outages.revived_date IS NULL\r\n"
				+ "                OR (TO_CHAR(outages.revived_date, 'YYYY-MM-DD') || ' ' || outages.revived_time) >= TO_CHAR(CURRENT_TIMESTAMP, 'YYYY-MM-DD HH24:MI:SS')\r\n"
				+ "            )\r\n",
				
	nativeQuery = true
		)
	List<RegionalSummaryReportDetailsDto>	getRegionalSummaryDetails (@Param("targetDatetime") String targetDatetime);
	
}
