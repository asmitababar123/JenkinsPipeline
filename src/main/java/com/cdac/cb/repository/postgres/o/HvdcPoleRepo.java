package com.cdac.cb.repository.postgres.o;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.postgres.AssociatedOwnersListDto;
import com.cdac.cb.model.postgres.HvdcLineCircuit;
import com.cdac.cb.model.postgres.HvdcPole;


@Repository
public interface HvdcPoleRepo extends JpaRepository<HvdcPole, Integer>{

	
	
	// /associatedOwnersList 
//	@Query(value = "select \"OWNERS\"  from gridindia.hvdc_pole where \"POLE_NAME\" ILIKE :POLE_NAME", nativeQuery = true)
	@Query(value = "select owners  from gridindia.hvdc_pole where pole_name ILIKE :POLE_NAME", nativeQuery = true)
	List<AssociatedOwnersListDto> associatedOwnersR(@Param("POLE_NAME") String POLE_NAME);	
	
	
}
