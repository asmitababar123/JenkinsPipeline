package com.cdac.cb.repository.postgres.o;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.postgres.AssociatedOwnersListDto;
import com.cdac.cb.model.postgres.Tcsc;
import com.cdac.cb.model.postgres.Transformer;


@Repository
public interface TransformerRepo extends JpaRepository<Transformer, Integer>{
	
	// /associatedOwnersList 
//	@Query(value = "select \"OWNERS\"  from gridindia.transformer where \"TRANSFORMER_NAME\" ILIKE :TRANSFORMER_NAME", nativeQuery = true)
	@Query(value = "select owners  from gridindia.transformer where transformer_name ILIKE :TRANSFORMER_NAME", nativeQuery = true)
	List<AssociatedOwnersListDto> associatedOwnersR(@Param("TRANSFORMER_NAME") String TRANSFORMER_NAME);	
	
}
