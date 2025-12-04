package com.cdac.cb.repository.postgres.o;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.postgres.AssociatedOwnersListDto;
import com.cdac.cb.model.postgres.Bay;
import com.cdac.cb.model.postgres.BusReactor;


@Repository
public interface BayRepo extends JpaRepository<Bay, Integer>{

	
	
	
//	@Query(value = "select * from  gridindia.bay", nativeQuery = true)
//	List<Bay> historyOfSentMailsRepo1();
	
	
	// /associatedOwnersList 
//	@Query(value = "select \"OWNERS\"  from gridindia.bay where \"BAY_NAME\" ILIKE :BAY_NAME", nativeQuery = true)
	@Query(value = "select owners  from gridindia.bay where bay_name ILIKE :BAY_NAME", nativeQuery = true)
	List<AssociatedOwnersListDto> associatedOwnersR(@Param("BAY_NAME") String BAY_NAME);
	
	
	
	
}
