package com.cdac.cb.repository.oracle;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.cb.dto.oracle.GetACTLCElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetBRElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetBayElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetBusElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetFSCElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetGUElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetHVDCLCElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetHVDCPElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetLRElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetOutElementsForRevivalBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetOutageTagFromOracleDTO;
import com.cdac.cb.dto.oracle.GetTCSCElementListBookKeepingDTO;
import com.cdac.cb.dto.oracle.GetTXElementListBookKeepingDTO;
import com.cdac.cb.model.oracle.Bus;

@Repository
public interface BookKeepingRepo extends JpaRepository<Bus, Integer>
{
	//Get list of "in" elements and their other details as per the selected element type
	
	//ac_transmission_line_circuit
	@Query(value="SELECT ckt.ID as element_id,\r\n"//AVK
			+ "    ckt.LINE_CIRCUIT_NAME AS element_name,\r\n"
			+ "    ckt.CIRCUIT_NUMBER,\r\n"
			+ "    ckt.LENGTH,\r\n"
			+ "    line.VOLTAGE AS voltage,\r\n"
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
			+ "    ) owner_details on owner_details.element_id = ckt.id", nativeQuery=true)
	List<GetACTLCElementListBookKeepingDTO> getBookKeepingACLineRepo();
	
	//bay
	@Query(value="SELECT b.ID as element_id,\r\n"//AVK
			+ "    b.BAY_NAME AS element_name,\r\n"
			+ "    b.BAY_NUMBER,\r\n"
			+ "    as2.SUBSTATION_NAME,\r\n"
			+ "    bt.TYPE,\r\n"
			+ "    vol.TRANS_ELEMENT_TYPE AS voltage,\r\n"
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
			+ "    ) owner_details ON owner_details.element_id = b.id", nativeQuery=true)
	List<GetBayElementListBookKeepingDTO> getBookKeepingBayRepo();
	
	//bus
	@Query(value="SELECT b.ID as element_id,\r\n"//AVK
			+ "    b.BUS_NAME AS element_name,\r\n"
			+ "    b.BUS_NUMBER,\r\n"
			+ "    vol.TRANS_ELEMENT_TYPE AS voltage,\r\n"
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
			+ "    ) owner_details ON owner_details.element_id = as2.id", nativeQuery=true)
	List<GetBusElementListBookKeepingDTO> getBookKeepingBusRepo();
	
	//bus_reactor
	@Query(value="SELECT br.ID as element_id,\r\n"//AVK
			+ "    br.REACTOR_NAME AS element_name,\r\n"
			+ "    br.MVAR_CAPACITY,\r\n"
			+ "    as2.SUBSTATION_NAME,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS,\r\n"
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
	List<GetBRElementListBookKeepingDTO> getBookKeepingBRRepo();
	
	//fsc
	@Query(value="SELECT f.ID as element_id,\r\n"//AVK
			+ "    f.FSC_NAME AS element_name,\r\n"
			+ "    as2.SUBSTATION_NAME,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS,\r\n"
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
	List<GetFSCElementListBookKeepingDTO> getBookKeepingFSCRepo();
	
	//generating_unit
	@Query(value="SELECT gu.ID as element_id,\r\n"//AVK
			+ "    gu.UNIT_NAME AS element_name,\r\n"
			+ "    gu.UNIT_NUMBER,\r\n"
			+ "    gu.INSTALLED_CAPACITY,\r\n"
			+ "    gu.MVA_CAPACITY,\r\n"
			+ "    vol.TRANS_ELEMENT_TYPE AS voltage,\r\n"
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
			+ "WHERE gu.ACTIVE=1", nativeQuery=true)
	List<GetGUElementListBookKeepingDTO> getBookKeepingGURepo();
	
	//hvdc_line_circuit
	@Query(value="SELECT hlc.id as element_id,\r\n"//AVK
			+ "    hlc.LINE_CIRCUIT_NAME AS element_name,\r\n"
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
			+ "    ) owner_details ON owner_details.element_id = hlc.id", nativeQuery=true)
	List<GetHVDCLCElementListBookKeepingDTO> getBookKeepingHVDCLCRepo();
	
	//hvdc_pole
	@Query(value="SELECT hp.id as element_id,\r\n"//AVK
			+ "    hp.POLE_NAME AS element_name,\r\n"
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
			+ "    ) owner_details ON owner_details.element_id = hp.id", nativeQuery=true)
	List<GetHVDCPElementListBookKeepingDTO> getBookKeepingHVDCPRepo();
	
	//line_reactor
	@Query(value="SELECT lr.ID as element_id,\r\n"//AVK
			+ "    lr.REACTOR_NAME AS element_name,\r\n"
			+ "    lr.MVAR_CAPACITY,\r\n"
			+ "    as2.SUBSTATION_NAME,\r\n"
			+ "    ATLC.LINE_CIRCUIT_NAME,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS,\r\n"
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
	List<GetLRElementListBookKeepingDTO> getBookKeepingLRRepo();
	
	//tcsc
	@Query(value="SELECT t.ID as element_id,\r\n"//AVK
			+ "    t.TCSC_NAME AS element_name,\r\n"
			+ "    t.PERC_VARIABLE_COMPENSATION,\r\n"
			+ "    t.PERC_FIXED_COMPENSATION,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS,\r\n"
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
	List<GetTCSCElementListBookKeepingDTO> getBookKeepingTCSCRepo();
	
	//transformer
	@Query(value="SELECT t.id as element_id,\r\n"//AVK
			+ "    t.TRANSFORMER_NAME AS element_name,\r\n"
			+ "    t.MVA_CAPACITY,\r\n"
			+ "    t.TYPE_GT_ICT,\r\n"
			+ "    owner_details.OWNERS,\r\n"
			+ "    owner_details.OWNER_IDS,\r\n"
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
	List<GetTXElementListBookKeepingDTO> getBookKeepingTXRepo();
	
	//Get outage types like Forced, Planned, Emergency, etc. for non-geenrators
	@Query(value="SELECT\r\n"
			+ "	sot.ID,\r\n"// AS shutdown_outage_type_id //AVK
			+ "	sot.NAME\r\n"
			+ "FROM\r\n"
			+ "	reporting_web_ui_uat.SHUTDOWN_OUTAGE_TYPE sot\r\n"
			+ "WHERE\r\n"
			+ "	sot.CATEGORY = 'RTO'\r\n"
			+ "	AND sot.IS_GENERATOR = 0\r\n"
			+ "ORDER BY sot.id", nativeQuery=true)
	List<GetOutageTagFromOracleDTO> getOutageTypeNonGeneratorRepo();
	
	//Get outage types like Forced, Planned, Emergency, etc. for non-geenrators
	@Query(value="SELECT\r\n"
			+ "	sot.ID,\r\n"// AS shutdown_outage_type_id //AVK
			+ "	sot.NAME\r\n"
			+ "FROM\r\n"
			+ "	reporting_web_ui_uat.SHUTDOWN_OUTAGE_TYPE sot\r\n"
			+ "WHERE\r\n"
			+ "	sot.CATEGORY = 'RTO'\r\n"
			+ "	AND sot.IS_GENERATOR = 1\r\n"
			+ "ORDER BY sot.id", nativeQuery=true)
	List<GetOutageTagFromOracleDTO> getOutageTypeGeneratorRepo();
	
	//Get outage tags on the basis of selected outage type
	@Query(value="SELECT\r\n"
			+ "	sot.ID ,\r\n"
			+ "	sot.NAME\r\n"
			+ "FROM\r\n"
			+ "	reporting_web_ui_uat.shutdown_outage_tag sot\r\n"
			+ "WHERE\r\n"
			+ "	sot.SHUTDOWN_OUTAGE_TYPE_ID = :shutdownTypeId\r\n"
			+ "ORDER BY\r\n"
			+ "	sot.id", nativeQuery=true)
	List<GetOutageTagFromOracleDTO> getOutageTagByOutageTypeBookKeepingRepo
	(@Param("shutdownTypeId") Integer shutdown_type_id);
	
	//Get outage tags on the basis of selected element type
	/*@Query(value="", nativeQuery=true)
	List<GetOutageTagBookKeepingDTO> getOutageTagByElementTypeBookKeepingRepo
	(@Param("entity_id") int entity_id);*/
	
	//Create outage record
	@Modifying
	@Transactional
	@Query(value="insert into reporting_web_ui_uat.real_time_outage(ID, ENTITY_ID, ELEMENT_ID, OUTAGE_DATE, \r\n"
			+ "OUTAGE_TIME, RELAY_INDICATION_SENDING_ID, RELAY_INDICATION_RECIEVING_ID, CREATED_DATE, \r\n"
			+ "SHUT_DOWN_TYPE, CREATED_BY, MODIFIED_BY, REGION_ID, ELEMENTNAME, REASON_ID,\r\n"
			+ "SHUTDOWNREQUEST_ID, LOAD_AFFECTED, IS_LOAD_OR_GEN_AFFECTED, SHUTDOWN_TAG_ID, IS_DELETED) values \r\n"
			+ "(:id, :elemTypeId, :elementId, :outageDate, :outageTime, 0, 0, CURRENT_TIMESTAMP, :outageTypeId, \r\n"
			+ ":CREATED_BY, :MODIFIED_BY, :REGION_ID, :elementName, :REASON_ID, 0, 0, 0, :outageTagId, NULL)",
			nativeQuery=true)
	int submitOutageRepo
	(
			@Param("id") long id,
			@Param("elemTypeId") int entity_id,
			@Param("elementId") int element_id,
			@Param("outageDate") LocalDate outage_date,
			@Param("outageTime") String outage_time,
			@Param("outageTypeId") int outage_type_id,
			@Param("CREATED_BY") int CREATED_BY,
			@Param("MODIFIED_BY") int MODIFIED_BY,
			@Param("REGION_ID") int REGION_ID,
			@Param("elementName") String element_name,
			@Param("REASON_ID") long REASON_ID,
			@Param("outageTagId") int outage_tag_id
	);
	
	//Get all the elements and their details, that are marked as out
	/*@Query(value="SELECT * FROM\r\n"//AVK
			+ "(SELECT\r\n"
			+ "rto.id,\r\n"
			+ "rto.entity_id,\r\n"
			+ "rto.element_id,\r\n"
			+ "rto.entity_name AS elementType,\r\n"
			+ "rto.elementname,\r\n"
			//+ "trunc(rto.outage_date) AS outage_date,\r\n"//AVK
			//+ "rto.outage_time,\r\n"//AVK
			+ "rto.reason,\r\n"
			+ "rto.shutdown_tag,\r\n"
			+ "rto.outage_remarks,\r\n"
			+ "rto.SHUTDOWNREQUEST_ID,\r\n"
			+ "TO_DATE(rto.out_date_time, 'YYYY-MM-DD HH24:MI') AS out_date_time,\r\n"//AVK
			+ "TO_CHAR(rto.EXPECTED_DATE, 'YYYY-MM-DD') AS EXPECTED_DATE,\r\n"//AVK
			+ "TO_DATE(rto.EXPECTED_TIME, 'HH24:MI:SS') AS EXPECTED_TIME,\r\n"//AVK
			+ "'EMERGENCY' as outage_type\r\n"//AVK
			+ "FROM\r\n"
			+ "(\r\n"
			+ "SELECT\r\n"
			+ "    outages.*, ent_master.ENTITY_NAME, reas.reason, sd_type.name AS SHUT_DOWN_TYPE_NAME, sd_tag.name AS shutdown_tag, to_char(outages.OUTAGE_DATE , 'YYYY-MM-DD')|| ' ' || outages.OUTAGE_TIME AS out_date_time\r\n"
			+ "FROM\r\n"
			+ "    reporting_web_ui_uat.REAL_TIME_OUTAGE outages\r\n"
			+ "LEFT JOIN reporting_web_ui_uat.outage_reason reas ON\r\n"
			+ "    reas.id = outages.reason_id AND reas.OUTAGE_TYPE_ID = outages.shut_down_type\r\n"
			+ "LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON\r\n"
			+ "    ent_master.id = outages.ENTITY_ID\r\n"
			+ "LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON\r\n"
			+ "    sd_tag.id = outages.SHUTDOWN_TAG_ID\r\n"
			+ "LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON\r\n"
			+ "    sd_type.id = outages.shut_down_type ) rto\r\n"
			+ "INNER JOIN (\r\n"
			+ "SELECT\r\n"
			+ "    element_id, entity_id, MAX(to_char(OUTAGE_DATE , 'YYYY-MM-DD')|| ' ' || OUTAGE_TIME) AS out_date_time\r\n"
			+ "FROM\r\n"
			+ "    reporting_web_ui_uat.REAL_TIME_OUTAGE\r\n"
			+ "GROUP BY\r\n"
			+ "    entity_id, ELEMENT_ID) latest_out_info ON\r\n"
			+ "((latest_out_info.entity_id = rto.entity_id)\r\n"
			+ "AND (latest_out_info.element_id = rto.element_id)\r\n"
			+ "AND (latest_out_info.out_date_time = rto.out_date_time))\r\n"
			+ "WHERE rto.REVIVED_TIME IS NULL AND rto.SHUT_DOWN_TYPE_NAME='EMERGENCY'\r\n"
			+ "--ORDER BY\r\n"//AVK
			+ "--rto.out_date_time DESC\r\n"//AVK
			+ "union all\r\n"//AVK
			+ "SELECT\r\n"
			+ "rto.id,\r\n"
			+ "rto.entity_id,\r\n"
			+ "rto.element_id,\r\n"
			+ "rto.entity_name AS elementType,\r\n"
			+ "rto.elementname,\r\n"
			//+ "trunc(rto.outage_date) AS outage_date,\r\n"//AVK
			//+ "rto.outage_time,\r\n"//AVK
			+ "rto.reason,\r\n"
			+ "rto.shutdown_tag,\r\n"
			+ "rto.outage_remarks,\r\n"
			+ "rto.SHUTDOWNREQUEST_ID,\r\n"
			+ "TO_DATE(rto.out_date_time, 'YYYY-MM-DD HH24:MI') AS out_date_time,\r\n"//AVK
			+ "TO_CHAR(rto.EXPECTED_DATE, 'YYYY-MM-DD') AS EXPECTED_DATE,\r\n"//AVK
			+ "TO_DATE(rto.EXPECTED_TIME, 'HH24:MI:SS') AS EXPECTED_TIME,\r\n"//AVK
			+ "'FORCED' as outage_type\r\n"//AVK
			+ "FROM\r\n"
			+ "(\r\n"
			+ "SELECT\r\n"
			+ "    outages.*, ent_master.ENTITY_NAME, reas.reason, sd_type.name AS SHUT_DOWN_TYPE_NAME, sd_tag.name AS shutdown_tag, to_char(outages.OUTAGE_DATE , 'YYYY-MM-DD')|| ' ' || outages.OUTAGE_TIME AS out_date_time\r\n"
			+ "FROM\r\n"
			+ "    reporting_web_ui_uat.REAL_TIME_OUTAGE outages\r\n"
			+ "LEFT JOIN reporting_web_ui_uat.outage_reason reas ON\r\n"
			+ "    reas.id = outages.reason_id AND reas.OUTAGE_TYPE_ID = outages.shut_down_type\r\n"
			+ "LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON\r\n"
			+ "    ent_master.id = outages.ENTITY_ID\r\n"
			+ "LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON\r\n"
			+ "    sd_tag.id = outages.SHUTDOWN_TAG_ID\r\n"
			+ "LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON\r\n"
			+ "    sd_type.id = outages.shut_down_type ) rto\r\n"
			+ "INNER JOIN (\r\n"
			+ "SELECT\r\n"
			+ "    element_id, entity_id, MAX(to_char(OUTAGE_DATE , 'YYYY-MM-DD')|| ' ' || OUTAGE_TIME) AS out_date_time\r\n"
			+ "FROM\r\n"
			+ "    reporting_web_ui_uat.REAL_TIME_OUTAGE\r\n"
			+ "GROUP BY\r\n"
			+ "    entity_id, ELEMENT_ID) latest_out_info ON\r\n"
			+ "((latest_out_info.entity_id = rto.entity_id)\r\n"
			+ "AND (latest_out_info.element_id = rto.element_id)\r\n"
			+ "AND (latest_out_info.out_date_time = rto.out_date_time))\r\n"
			+ "WHERE rto.REVIVED_TIME IS NULL AND rto.SHUT_DOWN_TYPE_NAME='FORCED'\r\n"
			+ "--ORDER BY\r\n"//AVK
			+ "--rto.out_date_time DESC\r\n"//AVK
			+ "union all\r\n"//AVK
			+ "SELECT\r\n"
			+ "rto.id,\r\n"
			+ "rto.entity_id,\r\n"
			+ "rto.element_id,\r\n"
			+ "rto.entity_name AS elementType,\r\n"
			+ "rto.elementname,\r\n"
			//+ "trunc(rto.outage_date) AS outage_date,\r\n"//AVK
			//+ "rto.outage_time,\r\n"//AVK
			+ "rto.reason,\r\n"
			+ "rto.shutdown_tag,\r\n"
			+ "rto.outage_remarks,\r\n"
			+ "rto.SHUTDOWNREQUEST_ID,\r\n"
			+ "TO_DATE(rto.out_date_time, 'YYYY-MM-DD HH24:MI') AS out_date_time,\r\n"//AVK
			+ "TO_CHAR(rto.EXPECTED_DATE, 'YYYY-MM-DD') AS EXPECTED_DATE,\r\n"//AVK
			+ "TO_DATE(rto.EXPECTED_TIME, 'HH24:MI:SS') AS EXPECTED_TIME,\r\n"//AVK
			+ "'PLANNED' as outage_type\r\n"//AVK
			+ "FROM\r\n"
			+ "(\r\n"
			+ "SELECT\r\n"
			+ "    outages.*, ent_master.ENTITY_NAME, reas.reason, sd_type.name AS SHUT_DOWN_TYPE_NAME, sd_tag.name AS shutdown_tag, to_char(outages.OUTAGE_DATE , 'YYYY-MM-DD')|| ' ' || outages.OUTAGE_TIME AS out_date_time\r\n"
			+ "FROM\r\n"
			+ "    reporting_web_ui_uat.REAL_TIME_OUTAGE outages\r\n"
			+ "LEFT JOIN reporting_web_ui_uat.outage_reason reas ON\r\n"
			+ "    reas.id = outages.reason_id AND reas.OUTAGE_TYPE_ID = outages.shut_down_type\r\n"
			+ "LEFT JOIN reporting_web_ui_uat.entity_master ent_master ON\r\n"
			+ "    ent_master.id = outages.ENTITY_ID\r\n"
			+ "LEFT JOIN reporting_web_ui_uat.shutdown_outage_tag sd_tag ON\r\n"
			+ "    sd_tag.id = outages.SHUTDOWN_TAG_ID\r\n"
			+ "LEFT JOIN reporting_web_ui_uat.shutdown_outage_type sd_type ON\r\n"
			+ "    sd_type.id = outages.shut_down_type ) rto\r\n"
			+ "INNER JOIN (\r\n"
			+ "SELECT\r\n"
			+ "    element_id, entity_id, MAX(to_char(OUTAGE_DATE , 'YYYY-MM-DD')|| ' ' || OUTAGE_TIME) AS out_date_time\r\n"
			+ "FROM\r\n"
			+ "    reporting_web_ui_uat.REAL_TIME_OUTAGE\r\n"
			+ "GROUP BY\r\n"
			+ "    entity_id, ELEMENT_ID) latest_out_info ON\r\n"
			+ "((latest_out_info.entity_id = rto.entity_id)\r\n"
			+ "AND (latest_out_info.element_id = rto.element_id)\r\n"
			+ "AND (latest_out_info.out_date_time = rto.out_date_time))\r\n"
			+ "WHERE rto.REVIVED_TIME IS NULL AND rto.SHUT_DOWN_TYPE_NAME='PLANNED') lhb\r\n"//AVK
			+ "ORDER BY\r\n"//AVK
			+ "lhb.out_date_time DESC", nativeQuery=true)//AVK*/
	@Query(value="SELECT\r\n"
			+ "        rto.id,\r\n"
			+ "        rto.entity_id,\r\n"
			+ "        rto.element_id,\r\n"
			+ "        rto.entity_name AS elementType,\r\n"
			+ "        rto.SHUT_DOWN_TYPE_NAME,\r\n"
			+ "        rto.elementname,\r\n"
			+ "        trunc(rto.outage_date) AS outage_date,\r\n"
			+ "        TO_DATE(rto.outage_time, 'HH24:MI:SS') AS outage_time,\r\n"//AVK
			+ "        trunc(rto.expected_date) AS expected_date,\r\n"
			+ "        TO_DATE(rto.expected_time, 'HH24:MI:SS') AS expected_time,\r\n"//AVK
			+ "        rto.reason,\r\n"
			+ "        rto.shutdown_tag,\r\n"
			+ "        rto.outage_remarks\r\n"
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
			+ "        rto.out_date_time DESC", nativeQuery=true)
	List<GetOutElementsForRevivalBookKeepingDTO> getOutElementsForRevivalBookKeepingRepo();
	
	//Update revival date and time
	@Modifying
	@Transactional
	@Query(value="UPDATE REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE\r\n"
			+ "SET REVIVED_DATE = :revivalDate,\r\n"
			+ "REVIVED_TIME = :revivalTime,\r\n"
			+ "MODIFIED_DATE = current_timestamp,\r\n"
			+ "REVIVAL_REMARKS=:REVIVAL_REMARKS\r\n"
			+ "WHERE ID = :ID", nativeQuery=true)
	int updateRevivalDateAndTime(@Param("ID") Integer id, @Param("revivalDate") LocalDate revival_date,
			@Param("revivalTime") String revival_time, @Param("REVIVAL_REMARKS") String description);
}
