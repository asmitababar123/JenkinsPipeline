package com.cdac.cb.repository.postgres.o;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cdac.cb.dto.postgres.AssociatedOwnersListDto;
import com.cdac.cb.model.postgres.Bus;
import com.cdac.cb.model.postgres.BusReactor;

public interface BusReactorRepo extends JpaRepository<BusReactor, Integer> {

	
	// /associatedOwnersList 
//	@Query(value = "select \"OWNERS\"  from gridindia.bus_reactor where \"REACTOR_NAME\" ILIKE :REACTOR_NAME", nativeQuery = true)
	@Query(value = "select owners  from gridindia.bus_reactor where reactor_name ILIKE :REACTOR_NAME", nativeQuery = true)
	List<AssociatedOwnersListDto> associatedOwnersR(@Param("REACTOR_NAME") String REACTOR_NAME);
	
	
}
