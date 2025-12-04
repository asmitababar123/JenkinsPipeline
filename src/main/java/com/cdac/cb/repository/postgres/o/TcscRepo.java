package com.cdac.cb.repository.postgres.o;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.postgres.AssociatedOwnersListDto;

import com.cdac.cb.model.postgres.Tcsc;

@Repository
public interface TcscRepo extends JpaRepository<Tcsc, Integer>{

	// /associatedOwnersList 
//	@Query(value = "select \"OWNERS\"  from gridindia.tcsc where \"TCSC_NAME\" = :TCSC_NAME", nativeQuery = true)
//	@Query(value = "select \"OWNERS\"  from gridindia.tcsc where \"TCSC_NAME\" ILIKE :TCSC_NAME", nativeQuery = true)
//	List<AssociatedOwnersListDto> associatedOwnersR(@Param("TCSC_NAME") String TCSC_NAME);	
	
}
