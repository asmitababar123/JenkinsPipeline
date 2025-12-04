package com.cdac.cb.repository.postgres.o;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.postgres.AssociatedOwnersListDto;
import com.cdac.cb.model.postgres.BusReactor;
import com.cdac.cb.model.postgres.Fsc;


@Repository
public interface FscRepo extends JpaRepository<Fsc, Integer>{

	
	
	
	
	// /associatedOwnersList 
//	@Query(value = "select \"OWNERS\"  from gridindia.fsc where \"FSC_NAME\" ILIKE :FSC_NAME", nativeQuery = true)
	@Query(value = "select owners  from gridindia.fsc where fsc_name ILIKE :FSC_NAME", nativeQuery = true)
	List<AssociatedOwnersListDto> associatedOwnersR(@Param("FSC_NAME") String FSC_NAME);
	
}
