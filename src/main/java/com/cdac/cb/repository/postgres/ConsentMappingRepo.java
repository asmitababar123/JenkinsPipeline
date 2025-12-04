package com.cdac.cb.repository.postgres;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.postgres.ViewRequestedConsentsDTO;
import com.cdac.cb.model.postgres.ConsentMapping;
import com.cdac.cb.queries.PostgresQueries;

@Repository
public interface ConsentMappingRepo extends JpaRepository<ConsentMapping, Integer>{
	
	
	// /insertOutageRequestConsentEntities				ss
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.insertOutageRequestConsentEntitiesRepoQ, nativeQuery = true)
	void insertOutageRequestConsentEntitiesRepo(@Param("requestId") int requestId, @Param("requestedBy") int requestedBy, @Param("requestedUserIdInt") int requestedUserIdInt);

	
	// /revivalRequestConsentRemarksInsertDetails				ss
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.revivalRequestConsentRemarksInsertDetailsRepoQ, nativeQuery = true)
	void revivalRequestConsentRemarksInsertDetailsRepo(@Param("requestId") int requestId, @Param("requestedBy") int requestedBy, @Param("requestedUserId") int requestedUserId);


	
	//View requested consents			ss
	// /viewRequestedConsents
	@Query(value = PostgresQueries.viewRequestedConsentsRepoQ, nativeQuery = true)
	List<ViewRequestedConsentsDTO> viewRequestedConsentsRepo(@Param("shutdownRequestId") int shutdownRequestId);


	
	// Outage Request Consent + Remarks 			ss
	// /insertOutageRequestConsentEntities
	@Query(value = PostgresQueries.checkingConsentMappingTableForARequestIdRepoQ, nativeQuery = true)
	List<ConsentMapping> checkingConsentMappingTableForARequestIdRepo(@Param("requestId") int requestId);


	
	
	//	/insertOutageRequestConsentEntities
	@Query(value = PostgresQueries.checkIfConsentMappingExistsRepoQ, nativeQuery = true)
	int checkIfConsentMappingExistsRepo(@Param("requestId") int requestId,@Param("requestedBy") int requestedBy,@Param("requestedUserId") int requestedUserId);


	
	
	//	/revivalRequestConsentRemarksInsertDetails
	@Query(value = PostgresQueries.checkIfRevivalConsentMappingExistsRepoQ, nativeQuery = true)
	int checkIfRevivalConsentMappingExistsRepo(@Param("requestId") int requestId,@Param("requestedBy") int requestedBy,@Param("requestedUserId") int requestedUserId);


	
	
	// /insertOutageRequestConsentEntities
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.updateConsentFlagForAlreadyExistingRepoQ, nativeQuery = true)
	void updateConsentFlagForAlreadyExistingRepo(@Param("requestId") int requestId,@Param("requestedBy") int requestedBy,@Param("requestedUserId") int requestedUserId);


	
	
	// revivalRequestConsentRemarksInsertDetails
	@Modifying
	@Transactional
	@Query(value = PostgresQueries.updateRevivalConsentFlagForAlreadyExistingRepoQ, nativeQuery = true)
	void updateRevivalConsentFlagForAlreadyExistingRepo(@Param("requestId") int requestId,@Param("requestedBy") int requestedBy,@Param("requestedUserId") int requestedUserId);


	
	
	
	
	
	
	
	
	
	
	
	
}
