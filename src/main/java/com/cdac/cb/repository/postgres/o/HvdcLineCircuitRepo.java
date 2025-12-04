package com.cdac.cb.repository.postgres.o;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.postgres.AssociatedOwnersListDto;
import com.cdac.cb.model.postgres.GeneratingUnit;
import com.cdac.cb.model.postgres.HvdcLineCircuit;


@Repository
public interface HvdcLineCircuitRepo extends JpaRepository<HvdcLineCircuit, Integer>{

	
	// /associatedOwnersList 
//	@Query(value = "select \"OWNERS\"  from gridindia.hvdc_line_circuit where \"LINE_CIRCUIT_NAME\" ILIKE :LINE_CIRCUIT_NAME", nativeQuery = true)
	@Query(value = "select owners  from gridindia.hvdc_line_circuit where line_circuit_name ILIKE :LINE_CIRCUIT_NAME", nativeQuery = true)
	List<AssociatedOwnersListDto> associatedOwnersR(@Param("LINE_CIRCUIT_NAME") String LINE_CIRCUIT_NAME);
	
}
