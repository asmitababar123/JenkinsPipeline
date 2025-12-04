package com.cdac.cb.repository.postgres;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.postgres.RevivalRequestConsentRemarksOwnerMappingDTO;
import com.cdac.cb.dto.postgres.ViewOutageRequestConsentEntitiesDTO;
import com.cdac.cb.model.postgres.ApprovedOutageRequests;
import com.cdac.cb.model.postgres.OwnerDetails;
import com.cdac.cb.queries.PostgresQueries;


@Repository
public interface OwnerDetailsRepo extends JpaRepository<OwnerDetails, Integer>{

	
	
	// /viewOutageRequestConsentEntities			ss
		@Query(value = PostgresQueries.viewOutageRequestConsentEntitiesRepoQ, nativeQuery = true)
		List<ViewOutageRequestConsentEntitiesDTO> viewOutageRequestConsentEntitiesRepo(@Param("shutdownRequestId") int shutdownRequestId);
	
		
		
	// /revivalRequestConsentRemarksOwnerMapping	
		@Query(value = PostgresQueries.revivalRequestConsentRemarksOwnerMappingRepoQ, nativeQuery = true)
//		List<OwnerDetails> revivalRequestConsentRemarksOwnerMappingRepo(@Param("shutdownRequestId") int shutdownRequestId);
		List<RevivalRequestConsentRemarksOwnerMappingDTO> revivalRequestConsentRemarksOwnerMappingRepo(@Param("shutdownRequestId") int shutdownRequestId);
	
}
