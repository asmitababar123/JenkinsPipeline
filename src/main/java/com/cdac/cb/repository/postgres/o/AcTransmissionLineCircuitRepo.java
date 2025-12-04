package com.cdac.cb.repository.postgres.o;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.postgres.AssociatedOwnersListDto;
import com.cdac.cb.model.postgres.AcTransmissionLineCircuit;
import com.cdac.cb.model.postgres.Bay;
import com.cdac.cb.model.postgres.BusReactor;
import com.cdac.cb.model.postgres.HistoryOfSentMailsResponseDto;
import com.cdac.cb.queries.PostgresQueries;

@Repository
public interface AcTransmissionLineCircuitRepo extends JpaRepository<AcTransmissionLineCircuit, Integer>{

	
	
	
//	@Query(value = "select * from  gridindia.bus_reactor", nativeQuery = true)
////	List<Object[]> historyOfSentMailsRepo();
////	List<AcTransmissionLineCircuit> historyOfSentMailsRepo1();
////	List<Object[]> historyOfSentMailsRepo1();
//	List<BusReactor> historyOfSentMailsRepo1();
	
	
	
	
	
	// /associatedOwners
//	@Query(value = "select \"OWNERS\"  from gridindia.ac_transmission_line_circuit  where \"LINE_CIRCUIT_NAME\" ILIKE :LINE_CIRCUIT_NAME", nativeQuery = true)
	@Query(value = "select owners  from gridindia.ac_transmission_line_circuit  where line_circuit_name ILIKE :LINE_CIRCUIT_NAME", nativeQuery = true)
	List<AssociatedOwnersListDto> associatedOwnersR(@Param("LINE_CIRCUIT_NAME") String LINE_CIRCUIT_NAME);
	
	
	
	
	
	
}
