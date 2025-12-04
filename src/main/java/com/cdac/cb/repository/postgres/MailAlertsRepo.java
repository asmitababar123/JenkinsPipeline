package com.cdac.cb.repository.postgres;

import java.util.List;
import java.util.Map;

import javax.persistence.Tuple;
import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import com.cdac.cb.model.postgres.ApprovedOutageRequests;
import com.cdac.cb.model.postgres.HistoryOfSentMailsResponseDto;
import com.cdac.cb.model.postgres.MailAlerts;
import com.cdac.cb.queries.PostgresQueries;

@Repository
public interface MailAlertsRepo extends JpaRepository<MailAlerts, Integer>  {

	@Modifying
	@Transactional
	@Query(value = PostgresQueries.mailAlertsForLateRevivalCodeRequestRepoQ, nativeQuery = true)
	void mailAlertsForLateRevivalCodeRequestRepo(Integer requestId);

	
	
	// /historyOfSentMails			ss
	@Query(value = PostgresQueries.historyOfSentMailsRepoQ, nativeQuery = true)
//	List<Object[]> historyOfSentMailsRepo();
	List<HistoryOfSentMailsResponseDto> historyOfSentMailsRepo();
//	List<ApprovedOutageRequests> historyOfSentMailsRepo();


	// /detailsOfMailSentHistoryForSpecificRequest		ss
	@Query(value = PostgresQueries.detailsOfMailSentHistoryForSpecificRequestRepoQ, nativeQuery = true)
	List<MailAlerts> detailsOfMailSentHistoryForSpecificRequestRepo(@Param("shutdownRequestId") int shutdownRequestId);
	
	
	
	
	
	
	
	
}
