package com.cdac.cb.repository.postgres.o;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.postgres.AssociatedOwnersListDto;
import com.cdac.cb.model.postgres.Fsc;
import com.cdac.cb.model.postgres.GeneratingUnit;

@Repository
public interface GeneratingUnitRepo extends JpaRepository<GeneratingUnit, Integer>{
	
	// /associatedOwnersList 
//	@Query(value = "select \"OWNERS\" from gridindia.generating_unit where \"UNIT_NAME\" ILIKE :UNIT_NAME", nativeQuery = true)
	@Query(value = "select owners from gridindia.generating_unit where unit_name ILIKE :UNIT_NAME", nativeQuery = true)
	List<AssociatedOwnersListDto> associatedOwnersR(@Param("UNIT_NAME") String UNIT_NAME);
	
	
}
