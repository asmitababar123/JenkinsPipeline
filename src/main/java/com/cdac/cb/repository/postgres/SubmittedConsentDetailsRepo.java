package com.cdac.cb.repository.postgres;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.dto.postgres.ViewConsentForRequestDTO;
import com.cdac.cb.model.postgres.SubmittedConsentDetails;
import com.cdac.cb.queries.PostgresQueries;


@Repository
public interface SubmittedConsentDetailsRepo extends JpaRepository<SubmittedConsentDetails, Integer> {
	
	
	// /viewReceivedConsents  		ss
	@Query(value = PostgresQueries.viewReceivedConsentsRepoQ, nativeQuery = true)
	List<SubmittedConsentDetails>  viewReceivedConsentsRepo(@Param("shutdownRequestId") int shutdownRequestId);

	
	//View Consent for request			ss
	// /viewConsentsForRequest
	@Query(value = PostgresQueries.viewConsentsForRequestRepoQ, nativeQuery = true)
	List<ViewConsentForRequestDTO> viewConsentsForRequestRepo(@Param("shutdownRequestId") int shutdownRequestId);
//	List<SubmittedConsentDetails> viewConsentsForRequestRepo(@Param("shutdownRequestId") int shutdownRequestId);

	
	
	// Outage Request Consent + Remarks 			ss
	// /insertOutageRequestConsentEntities
//	@Modifying
	@Transactional
	@Query(value = PostgresQueries.insertSubmittedConsentDetailsByOperatorQ, nativeQuery = true)
	Integer insertSubmittedConsentDetailsByOperator(@Param("requestId") int requestId,
			@Param("userId") int userId,
			@Param("comment") String comment);


	
	
	
	
	// /revivalRequestConsentRemarksInsertDetails     REVIVAL	ss
//	@Modifying
	@Transactional
	@Query(value = PostgresQueries.insertSubmittedConsentDetailsByOperatorRevivalQ, nativeQuery = true)
	Integer insertSubmittedConsentDetailsByOperatorRevival(@Param("requestId") int requestId,
			@Param("userId") int userId,
			@Param("comment") String comment);


	
	
	
	// Outage Request Consent + Remarks 			ss
	// /insertOutageRequestConsentEntities
	@Modifying
    @Transactional
    @Query(value = "insert into gridindia.consent_file_details\r\n"
    		+ "(request_id,chat_file,consent_outage_type,chat_id)\r\n"
    		+ "values\r\n"
    		+ "(:requestId,:consentFile,1,:chatId)", nativeQuery = true)
	int consentFileUploadRepo(@Param("requestId") int requestId,@Param("consentFile") byte[] consentFile,@Param("chatId") Integer chatId);


	
	
	// /revivalRequestConsentRemarksInsertDetails     REVIVAL
	@Modifying
    @Transactional
    @Query(value = "insert into gridindia.consent_file_details\r\n"
    		+ "(request_id,chat_file,consent_outage_type,chat_id)\r\n"
    		+ "values\r\n"
    		+ "(:requestId,:revivalConsentFile,2,:chatId)", nativeQuery = true)
	int consentRevivalFileUploadRepo(@Param("requestId") int requestId,@Param("revivalConsentFile") byte[] revivalConsentFile,@Param("chatId") Integer chatId);


	
	
//	/insertOutageRequestConsentEntities
// CONSENT FLAG UPDATE FOR (CONSENT IN OUTAGE)
	@Modifying
    @Transactional
    @Query(value = "update gridindia.consent_mapping\r\n"
    		+ "set consent_flag = 1\r\n"
    		+ "where request_type = 'o'\r\n"
    		+ "and request_id = :requestId\r\n"
    		+ "and requested_by = :requestedBy\r\n"
    		+ "and requested_user_id = :requestedUserId", nativeQuery = true)
	void consentFlagUpdateRepo(@Param("requestId") int requestId,@Param("requestedBy") int requestedBy,@Param("requestedUserId") int requestedUserId);


	
	
	
	
	
	//	/revivalRequestConsentRemarksInsertDetails
	// CONSENT FLAG UPDATE FOR (CONSENT IN REVIVAL)
	@Modifying
    @Transactional
    @Query(value = "update gridindia.consent_mapping\r\n"
    		+ "set consent_flag = 1\r\n"
    		+ "where request_type = 'r'\r\n"
    		+ "and request_id = :requestId\r\n"
    		+ "and requested_by = :requestedBy \r\n"
    		+ "and requested_user_id = :requestedUserId", nativeQuery = true)
	void revivalConsentFlagUpdateRepo(@Param("requestId") int requestId, @Param("requestedBy") int requestedBy, @Param("requestedUserId") int requestedUserId);
	
	
	
	
	
	
	
	
	
	
	
	
	
}
