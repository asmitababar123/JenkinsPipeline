package com.cdac.cb.repository.oracle;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.oracle.TestingDto;
import com.cdac.cb.model.oracle.Bus;


@Repository
public interface TestingRepo extends JpaRepository<Bus, Integer> {
	
	
	// /viewRequestedApprovedOutages
	@Query(value = "select ENTITY_ID, ELEMENTNAME from REPORTING_WEB_UI_UAT.REAL_TIME_OUTAGE", nativeQuery = true)
	List<TestingDto> realTimeOutage();
	
	
}
