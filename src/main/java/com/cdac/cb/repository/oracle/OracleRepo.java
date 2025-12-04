package com.cdac.cb.repository.oracle;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.oracle.GetOutageDetailsFor765AboveDto;
import com.cdac.cb.dto.oracle.GetOutageTagFromOracleDTO;
import com.cdac.cb.dto.oracle.OracleVerificationForIssueCodeDto;
import com.cdac.cb.dto.oracle.OracleVerificationForRevivalCodeDto;
import com.cdac.cb.dto.oracle.UpdateOutageExecutionTimeOracleDto;
import com.cdac.cb.dto.postgres.AcTransmissionLineCircuitDto;
import com.cdac.cb.dto.postgres.BayDto;
import com.cdac.cb.dto.postgres.GetFreshApprovedRequests;
import com.cdac.cb.jwt.Dto.ExtractingAllOwnersDto;
import com.cdac.cb.jwt.Dto.ExtractingOracleRequesterDto;
import com.cdac.cb.jwt.Dto.ShowAllRequestersForCodebookUserDto;
import com.cdac.cb.model.oracle.Bus;
import com.cdac.cb.queries.PostgresQueries;

@Repository
public interface OracleRepo extends JpaRepository<Bus, Integer> {
	
	
	
	
	
	
	// /createApprovedOutageCode 
	// verification from real_time_outage table 
	
	@Query(value = "SELECT \r\n"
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
			+ "WHERE rto_1.elementname = :elementName", nativeQuery = true)
	OracleVerificationForIssueCodeDto verificationFromRealTimeOutage(@Param("elementName") String elementName);
	
	
	
	
	// /createRevivalOutageCode 
	// verification from real_time_outage table
	@Query(value = "select rto_1.SHUTDOWNREQUEST_ID,\r\n"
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
			+ "WHERE rto_1.elementname = :elementName", nativeQuery = true)
	OracleVerificationForRevivalCodeDto revivalverificationFromRealTimeOutage(@Param("elementName") String elementName);
	
	
	
	
	
	
	// Push outage date & time to Reporting Software Database
	// /pushOutageDateTimeToRealTimeOutageTable	
	// oracle to find 'id'
	@Query(value = "SELECT max(id)+1 AS max_id FROM REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE", nativeQuery = true)
	Integer getId();
	
	
	
	
	// THIS IS NOT BEING USED AS NEW APPROACH IS IMPLEMENTED
	// Push outage date & time to Reporting Software Database
	// /pushOutageDateTimeToRealTimeOutageTable	
	// oracle to insert into the 'Oracle Database.REAL_TIME_OUTAGE'
	@Modifying
	@Transactional
	@Query(value = "INSERT INTO REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE (ID,ENTITY_ID,ELEMENT_ID,OUTAGE_DATE,OUTAGE_TIME,CREATED_DATE,MODIFIED_DATE,CREATED_BY,MODIFIED_BY,ELEMENTNAME,SHUTDOWNREQUEST_ID)\r\n"
			+ "VALUES\r\n"
			+ "(:id,:entityId,:elementId,:outageDate,:outageTime,current_timestamp,current_timestamp,:createdBy,:modifiedBy,:elementName,:shutdownRequestId)", nativeQuery = true)
	void insertOutageRequestConsentEntitiesRepo(@Param("id") int id,
												@Param("entityId") int entityId,
												@Param("elementId") int elementId,
												@Param("outageDate") LocalDateTime outageDate,
												@Param("outageTime") String outageTime,
												@Param("createdBy") int createdBy,
												@Param("modifiedBy") int modifiedBy,
												@Param("elementName") String elementName,
												@Param("shutdownRequestId") int shutdownRequestId);




	
	
	
	// Push revival date & time to Reporting Software Database
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase
	@Modifying
	@Transactional
	@Query(value = "UPDATE REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE\r\n"
			+ "SET REVIVED_DATE = :revivalDate,\r\n"
			+ "REVIVED_TIME = :revivalTime,\r\n"
			+ "MODIFIED_DATE = current_timestamp\r\n"
			+ "WHERE SHUTDOWNREQUEST_ID = :shutdownRequestId", nativeQuery = true)
	int updateRevivalDateTimeinOracle(@Param("revivalDate") LocalDateTime revivalDate,
									  @Param("revivalTime") String revivalTime,
									  @Param("shutdownRequestId") int shutdownRequestId);




	
	
	
	
	//AVK
	//Fetch shutdown tags from Oracle
	@Query(value="SELECT sot.ID, sot.NAME FROM REPORTING_WEB_UI_UAT.SHUTDOWN_OUTAGE_TAG sot WHERE\r\n"
			+ "sot.SHUTDOWN_OUTAGE_TYPE_ID=:shutdown_type_id", nativeQuery=true)
	List<GetOutageTagFromOracleDTO> getApprovedOutageTagsRepo(@Param("shutdown_type_id") int shutdown_type_id);
	




	// 4.2.1 - Push outage date & time to Reporting Software Database
	// /pushOutageDateTimeToRealTimeOutageTable	
	// Actual Insertion in ORACLE- REAL TIME OUTAGE table
	/*@Query(value = "INSERT INTO REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE \r\n"
			+ "(ID, ENTITY_ID, ELEMENT_ID, OUTAGE_DATE, OUTAGE_TIME,\r\n"
			+ "CREATED_DATE, MODIFIED_DATE,shut_down_type,reason_id,\r\n"
			+ "CREATED_BY, MODIFIED_BY, REGION_ID, ELEMENTNAME,\r\n"
			+ "SHUTDOWNREQUEST_ID)\r\n"
			+ "VALUES\r\n"
			+ "(:id, :entityId, :elementId, :outageDate,:outageTimeString,\r\n"
			+ " current_timestamp, current_timestamp,0,0,\r\n"
			+ ":createdBy, :modifiedBy, :regionId, :elementName,\r\n"
			+ ":shutdownRequestId)", nativeQuery = true)*/
	@Modifying
	@Transactional
	@Query(value="insert into reporting_web_ui_uat.real_time_outage(ID, ENTITY_ID, ELEMENT_ID, OUTAGE_DATE, \r\n"
			+ "    OUTAGE_TIME, RELAY_INDICATION_SENDING_ID, RELAY_INDICATION_RECIEVING_ID, CREATED_DATE, \r\n"
			+ "    SHUT_DOWN_TYPE, REASON_ID, CREATED_BY, MODIFIED_BY, REGION_ID, ELEMENTNAME,\r\n"
			+ "    SHUTDOWNREQUEST_ID, LOAD_AFFECTED, IS_LOAD_OR_GEN_AFFECTED, SHUTDOWN_TAG_ID, IS_DELETED) values \r\n"
			+ "    (:id, :elemTypeId, :elementId, :outageDate, :outageTime, 0, 0, CURRENT_TIMESTAMP, :outageTypeId, \r\n"
			+ "    :reasonId, :createdBy, :modifiedBy, :regionId, :elementName, :sdReqId, 0, 0, :outageTagId, NULL)",
			nativeQuery=true)
	int oracleInsertionRepo(@Param("id") long id,
			@Param("elemTypeId") int entityId,
			@Param("elementId") int elementId,
			@Param("outageDate") LocalDateTime outageDate,
			@Param("outageTime") String outageTimeString,
			@Param("createdBy") int createdBy,
			@Param("modifiedBy") int modifiedBy,
			@Param("regionId") int regionId,
			@Param("elementName") String elementName,
			@Param("sdReqId") int shutdownRequestId,
			@Param("reasonId") Integer reasonId,
			@Param("outageTypeId") int outageTypeId,
			@Param("outageTagId") int outageTagId);
	//EXPECTED_DATE, :expectedDate
	//EXPECTED_TIME, :expectedTime



	
	// 4.5 - Push revival date & time to Reporting Software Database
	// /pushRevivalDateAndTimeToReportingSoftwareDatabase
	// updating Oracle
	@Modifying
	@Transactional
	@Query(value = "UPDATE REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE\r\n"
			+ "SET REVIVED_DATE = :revivalDate,\r\n"
			+ "REVIVED_TIME = :revivalTimeString,\r\n"
			+ "MODIFIED_DATE = current_timestamp,\r\n"
			+ "MODIFIED_BY =:modifiedBy\r\n"
			+ "WHERE REVIVED_DATE IS NULL\r\n"
			+ "AND REVIVED_TIME IS null\r\n"
			+ "AND SHUTDOWNREQUEST_ID = :shutdownRequestId\r\n"
			+ "AND ID = :id", nativeQuery = true)
	int oracleRevivalUpdationRepo(@Param("revivalDate") LocalDateTime revivalDate,
			@Param("revivalTimeString") String revivalTimeString,
			@Param("modifiedBy") int modifiedBy,
			@Param("shutdownRequestId") int shutdownRequestId,
			@Param("id") long id);




	
	
	
	@Query(value = "SELECT ckt.ID,\r\n"
			+ "    ckt.LINE_CIRCUIT_NAME,\r\n"
			+ "    ckt.CIRCUIT_NUMBER,\r\n"
			+ "    ckt.LENGTH,\r\n"
			+ "    line.VOLTAGE,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"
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
			+ "    ) owner_details on owner_details.element_id = ckt.id", nativeQuery = true)
	List<AcTransmissionLineCircuitDto> acTransmissionLineCircuit();



	@Query(value = "SELECT ckt.ID,\r\n"
			+ "    ckt.LINE_CIRCUIT_NAME,\r\n"
			+ "    ckt.CIRCUIT_NUMBER,\r\n"
			+ "    ckt.LENGTH,\r\n"
			+ "    line.VOLTAGE,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"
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
			+ "    ) owner_details on owner_details.element_id = ckt.id", nativeQuery = true)
	List<BayDto> bayRepo();
	
	//AVK
	//Fetch daily approved outages from Oracle according to today's date
	@Query(value="SELECT SD.ID,\n"
			+ "    SD.SHUTDOWN_REQUEST_ID,\n"
			+ "    sr.ENTITY_ID,\n"
			+ "    sr.ELEMENT_ID,\n"
			+ "    sr.ELEMENT_NAME,\n"
			+ "    sr.elementType,\n"
			+ "    sr.REASON_ID,\n"
			+ "    sr.REASON,\n"
			+ "    sr.shutdownType,\n"
			+ "    sr.SHUT_DOWN_TYPE_ID,\n"
			+ "    sr.SHUTDOWN_TAG,\n"
			+ "    sr.SHUTDOWN_TAG_ID,\n"
			+ "    sr.occ_name,\n"
			+ "    sr.requester_name,\n"
			+ "    sr.requester_id,\n"
			+ "    CASE\n"
			+ "        WHEN SR.IS_CONTINUOUS = 0 THEN 'Continuous'\n"
			+ "        WHEN sr.IS_CONTINUOUS = 1 THEN 'Daily'\n"
			+ "        ELSE NULL\n"
			+ "    END DailyCont,\n"
			+ "    SD.APPROVED_START_DATE,\n"
			+ "    SD.APPROVED_END_DATE,\n"
			+ "    sr.REQUESTER_REMARKS,\n"
			+ "    CASE\n"
			+ "        WHEN sr.is_availed = 1 THEN 'Yes'\n"
			+ "        WHEN sr.is_availed = 2 THEN 'NO'\n"
			+ "        ELSE NULL\n"
			+ "    END AvailingStatus,\n"
			+ "    ss.STATUS,\n"
			+ "    sr.nldc_approval_status,\n"
			+ "    SD.RLDC_REMARKS,\n"
			+ "    sr.rpc_remarks,\n"
			+ "    sr.NLDC_REMARKS\n"
			+ "FROM REPORTING_WEB_UI_UAT.SHUTDOWN sd\n"
			+ "    LEFT JOIN REPORTING_WEB_UI_UAT.SHUTDOWN_STATUS ss ON ss.ID = sd.STATUS_ID\n"
			+ "    LEFT JOIN (\n"
			+ "        SELECT req.*,\n"
			+ "            sot.NAME AS shutdownType,\n"
			+ "            em.ENTITY_NAME AS elementType,\n"
			+ "            or2.REASON,\n"
			+ "            om.OCC_NAME,\n"
			+ "            ud.USER_NAME AS requester_name,\n"
			+ "            ud.USER_NAME AS requester_id,\n"
			+ "            ss2.STATUS AS nldc_approval_status,\n"
			+ "            sdTag.NAME AS SHUTDOWN_TAG\n"
			+ "        FROM REPORTING_WEB_UI_UAT.SHUTDOWN_REQUEST req\n"
			+ "            LEFT JOIN REPORTING_WEB_UI_UAT.SHUTDOWN_OUTAGE_TYPE sot ON sot.ID = req.SHUT_DOWN_TYPE_ID\n"
			+ "            LEFT JOIN REPORTING_WEB_UI_UAT.ENTITY_MASTER em ON em.ID = req.ENTITY_ID\n"
			+ "            LEFT JOIN REPORTING_WEB_UI_UAT.OUTAGE_REASON or2 ON or2.ID = req.REASON_ID AND or2.OUTAGE_TYPE_ID = req.SHUT_DOWN_TYPE_ID\n"
			+ "            LEFT JOIN REPORTING_WEB_UI_UAT.OCC_MASTER om ON om.OCC_ID = req.OCC_ID\n"
			+ "            LEFT JOIN REPORTING_WEB_UI_UAT.USER_DETAILS ud ON req.INTENDED_BY = ud.USERID\n"
			+ "            LEFT JOIN REPORTING_WEB_UI_UAT.SHUTDOWN_OUTAGE_TAG sdTag ON sdTag.ID = req.SHUTDOWN_TAG_ID\n"
			+ "            LEFT JOIN REPORTING_WEB_UI_UAT.SHUTDOWN_STATUS ss2 ON req.NLDC_STATUS_ID = ss2.ID\n"
			+ "    ) sr ON sr.ID = sd.SHUTDOWN_REQUEST_ID\n"
			+ "WHERE (\n"
			+ "        TRUNC(TO_DATE(:date, 'YYYYMMDD')) BETWEEN TRUNC(sd.APPROVED_START_DATE) AND TRUNC(sd.APPROVED_END_DATE)\n"
			+ "    )\n"
			+ "    AND ss.STATUS = 'Approved'", nativeQuery=true)
	List<GetFreshApprovedRequests> getFreshApprovedRequestsFromOracleRepo(String date);



	
	
	
//	/getOutageDetailsFor765Above
	@Query(value="SELECT * FROM \r\n"
			+ "(SELECT ckt.ID,\r\n"
			+ "    ckt.LINE_CIRCUIT_NAME,\r\n"
			+ "    ckt.CIRCUIT_NUMBER,\r\n"
			+ "    ckt.LENGTH,\r\n"
			+ "    line.VOLTAGE,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"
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
			+ "    ) owner_details on owner_details.element_id = ckt.id)\r\n"
			+ "WHERE LINE_CIRCUIT_NAME = :elementName", nativeQuery=true)
	GetOutageDetailsFor765AboveDto acTransmissionLineRepo(@Param("elementName") String elementName);



//	/getOutageDetailsFor765Above
	@Query(value="SELECT * FROM (SELECT b.ID,\r\n"
			+ "    b.BAY_NAME,\r\n"
			+ "    b.BAY_NUMBER,\r\n"
			+ "    as2.SUBSTATION_NAME,\r\n"
			+ "    bt.TYPE,\r\n"
			+ "    vol.TRANS_ELEMENT_TYPE AS VOLTAGE,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"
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
			+ "    ) owner_details ON owner_details.element_id = b.id)\r\n"
			+ "WHERE BAY_NAME = :elementName", nativeQuery=true)
	GetOutageDetailsFor765AboveDto bayDetailsRepo(@Param("elementName") String elementName);



	// /getOutageDetailsFor765Above
	@Query(value="SELECT * FROM (SELECT b.ID,\r\n"
			+ "    b.BUS_NAME,\r\n"
			+ "    b.BUS_NUMBER,\r\n"
			+ "    vol.TRANS_ELEMENT_TYPE AS VOLTAGE,\r\n"
			+ "    as2.SUBSTATION_NAME,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"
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
			+ "    ) owner_details ON owner_details.element_id = as2.id)\r\n"
			+ "WHERE BUS_NAME = :elementName", nativeQuery=true)
	GetOutageDetailsFor765AboveDto busDetailsRepo(@Param("elementName") String elementName);


	
	
	

	// /getOutageDetailsFor765Above
	@Query(value="SELECT * FROM (SELECT br.ID,\r\n"
			+ "    br.REACTOR_NAME,\r\n"
			+ "    br.MVAR_CAPACITY,\r\n"
			+ "    as2.SUBSTATION_NAME,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"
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
			+ "    ) owner_details ON owner_details.element_id = br.id)\r\n"
			+ "WHERE REACTOR_NAME = :elementName", nativeQuery=true)
	GetOutageDetailsFor765AboveDto busReactorDetailsRepo(@Param("elementName") String elementName);



	
	
	// /getOutageDetailsFor765Above
	@Query(value="SELECT * FROM (SELECT f.ID,\r\n"
			+ "    f.FSC_NAME,\r\n"
			+ "    as2.SUBSTATION_NAME,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"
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
			+ "    ) owner_details ON owner_details.element_id = f.id)\r\n"
			+ "WHERE FSC_NAME = :elementName", nativeQuery=true)
	GetOutageDetailsFor765AboveDto fscDetailsRepo(@Param("elementName") String elementName);


	
	

	// /getOutageDetailsFor765Above
	@Query(value="SELECT * FROM (SELECT gu.ID,\r\n"
			+ "    gu.UNIT_NAME,\r\n"
			+ "    gu.UNIT_NUMBER,\r\n"
			+ "    gu.INSTALLED_CAPACITY,\r\n"
			+ "    gu.MVA_CAPACITY,\r\n"
			+ "    vol.TRANS_ELEMENT_TYPE AS GENERATING_VOLTAGE,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"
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
			+ "WHERE gu.ACTIVE=1)\r\n"
			+ "WHERE UNIT_NAME = :elementName", nativeQuery=true)
	GetOutageDetailsFor765AboveDto generatingStationDetailsRepo(@Param("elementName") String elementName);



	// /getOutageDetailsFor765Above
	@Query(value="SELECT * FROM (SELECT hlc.id,\r\n"
			+ "    hlc.LINE_CIRCUIT_NAME,\r\n"
			+ "    hlc.CIRCUIT_NO,\r\n"
			+ "    line.voltage,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"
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
			+ "    ) owner_details ON owner_details.element_id = hlc.id)\r\n"
			+ "WHERE LINE_CIRCUIT_NAME = :elementName", nativeQuery=true)
	GetOutageDetailsFor765AboveDto hvdcLineDetailsRepo(@Param("elementName") String elementName);




	
	
	
	// /getOutageDetailsFor765Above
	@Query(value="SELECT * FROM (SELECT hp.id,\r\n"
			+ "    hp.POLE_NAME,\r\n"
			+ "    stn.SUBSTATION_NAME,\r\n"
			+ "    stn.voltage,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"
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
			+ "    ) owner_details ON owner_details.element_id = hp.id)\r\n"
			+ "WHERE POLE_NAME = :elementName", nativeQuery=true)
	GetOutageDetailsFor765AboveDto hvdcPoleDetailsRepo(@Param("elementName") String elementName);



	// /getOutageDetailsFor765Above
	@Query(value="SELECT * FROM (SELECT lr.ID,\r\n"
			+ "    lr.REACTOR_NAME,\r\n"
			+ "    lr.MVAR_CAPACITY,\r\n"
			+ "    as2.SUBSTATION_NAME,\r\n"
			+ "    ATLC.LINE_CIRCUIT_NAME,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"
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
			+ "    ) owner_details ON owner_details.element_id = lr.id)\r\n"
			+ "WHERE REACTOR_NAME = :elementName", nativeQuery=true)
	GetOutageDetailsFor765AboveDto lineReactorDetailsRepo(@Param("elementName") String elementName);



	// /getOutageDetailsFor765Above
	@Query(value="SELECT * FROM (SELECT t.id,\r\n"
			+ "    t.TRANSFORMER_NAME,\r\n"
			+ "    t.MVA_CAPACITY,\r\n"
			+ "    t.TYPE_GT_ICT,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"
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
			+ "    ) owner_details ON owner_details.element_id = t.id)\r\n"
			+ "WHERE TRANSFORMER_NAME = :elementName", nativeQuery=true)
	GetOutageDetailsFor765AboveDto transformerDetailsRepo(@Param("elementName") String elementName);



	// /getOutageDetailsFor765Above
	@Query(value="SELECT * FROM (SELECT t.ID,\r\n"
			+ "    t.TCSC_NAME,\r\n"
			+ "    t.PERC_VARIABLE_COMPENSATION,\r\n"
			+ "    t.PERC_FIXED_COMPENSATION,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS\r\n"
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
			+ "    ) owner_details ON owner_details.element_id = t.id)\r\n"
			+ "WHERE TCSC_NAME = :elementName", nativeQuery=true)
	GetOutageDetailsFor765AboveDto statcomDetailsRepo(@Param("elementName") String elementName);



	@Query(value="SELECT ELEMENTNAME FROM REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE rto", nativeQuery=true)
	List<String> testing();



	//15.1 update execution time (OUTAGE) in oracle
	// /updateOutageExecutionTimeOracle
	@Modifying
	@Transactional
	@Query(value="UPDATE REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE\r\n"
			+ "SET OUTAGE_DATE = :newOutageExecutionTime\r\n"
			+ "AND OUTAGE_TIME = :outageTime\r\n"
			+ "WHERE ID = :shutdownRequestId", nativeQuery=true)
	int updateOutageExecutionTimeOracleRepo(@Param("newOutageExecutionTime") LocalDateTime newOutageExecutionTime,
			@Param("outageTime") String outageTime,
			@Param("shutdownRequestId") int shutdownRequestId);



	// 15.2 update execution time (REVIVAL) in oracle
	// /updateRevivalExecutionTimeOracle
	@Modifying
	@Transactional
	@Query(value="UPDATE REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE\r\n"
			+ "SET REVIVED_DATE  = :newRevivalExecutionTime\r\n"
			+ "AND REVIVED_TIME  = :revivalTime\r\n"
			+ "WHERE ID = :shutdownRequestId", nativeQuery=true)
	int updateRevivalExecutionTimeOracleRepo(@Param("newRevivalExecutionTime") LocalDateTime newRevivalExecutionTime,
			@Param("revivalTime") String revivalTime,
			@Param("shutdownRequestId") int shutdownRequestId);



	
	
	
	
	// Extracting Oracle Requester name and id
	// Query from WRLDC
	// /extractingOracleRequester
	/*@Query(value="SELECT USERID, USER_NAME\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.USER_DETAILS ud\r\n"
			+ "WHERE ud.IS_SHUTDOWN_USER = 1", nativeQuery=true)*/
	@Query(value="SELECT USERID, USER_NAME FROM REPORTING_WEB_UI_UAT.USER_DETAILS WHERE IS_SHUTDOWN_USER=1 ORDER BY USER_NAME ASC",
	nativeQuery=true)//AVK
	List<ExtractingOracleRequesterDto> extractingOracleRequesterRepo();



	// Extracting All Owner name and id from Oracle
	// Query from WRLDC
	// /extractingAllOwners
	/*@Query(value="SELECT ID, OWNER_NAME\r\n"
			+ "FROM REPORTING_WEB_UI_UAT.owner", nativeQuery=true)*/
	@Query(value="SELECT ID, OWNER_NAME FROM REPORTING_WEB_UI_UAT.owner ORDER BY OWNER_NAME ASC", nativeQuery=true)//AVK
	List<ExtractingAllOwnersDto> extractingAllOwnersRepo();




	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
