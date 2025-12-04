package com.cdac.cb.repository.postgres;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cdac.cb.model.postgres.UserDetails;
import com.cdac.cb.queries.PostgresQueries;


@Repository
public interface UserDetailsRepo extends JpaRepository<UserDetails, Integer>{

	
	// /detailsOfUsernameMail			ss
	@Query(value = PostgresQueries.detailsOfUsernameMailRepoQ, nativeQuery = true)
	List<UserDetails> detailsOfUsernameMailRepo(@Param("shutdownRequestId") int shutdownRequestId);
	
	
	
}
