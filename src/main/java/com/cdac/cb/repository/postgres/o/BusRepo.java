package com.cdac.cb.repository.postgres.o;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.postgres.AssociatedOwnersListDto;
import com.cdac.cb.model.postgres.Bay;
import com.cdac.cb.model.postgres.Bus;


@Repository
public interface BusRepo extends JpaRepository<Bus, Integer>{
	
	
		// /associatedOwnersList 
//		@Query(value = "select \"OWNERS\"  from gridindia.bus where \"BUS_NAME\" ILIKE :BUS_NAME", nativeQuery = true)
		@Query(value = "select owners  from gridindia.bus where bus_name ILIKE :BUS_NAME", nativeQuery = true)
		List<AssociatedOwnersListDto> associatedOwnersR(@Param("BUS_NAME") String BUS_NAME);
	
	
}
