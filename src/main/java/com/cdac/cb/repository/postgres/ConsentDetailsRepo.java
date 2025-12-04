package com.cdac.cb.repository.postgres;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.model.postgres.ConsentDetails;
import com.cdac.cb.queries.PostgresQueries;


// This Repo is outdated and not in use
@Repository
public interface ConsentDetailsRepo extends JpaRepository<ConsentDetails, Integer> {
	
//	@Modifying
//	@Transactional
//	@Query(value = PostgresQueries.revivalRequestConsentRemarksInsertDetailsRepoQ, nativeQuery = true)
//	Integer revivalRequestConsentRemarksInsertDetailsRepo(@Param("requestId") Integer requestId, @Param("consentBy") Integer consentBy);

}
