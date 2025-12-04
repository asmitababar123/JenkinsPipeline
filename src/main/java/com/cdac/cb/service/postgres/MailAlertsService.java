package com.cdac.cb.service.postgres;

import java.util.ArrayList;
import java.util.List;


//import javax.persistence.Tuple;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import com.cdac.cb.model.postgres.HistoryOfSentMailsResponseDto;
import com.cdac.cb.model.postgres.MailAlerts;
import com.cdac.cb.repository.postgres.MailAlertsRepo;

@Service
public class MailAlertsService {

	@Autowired
	private MailAlertsRepo mailAlertsRepo;
	
	
	public List<MailAlerts> mailAlertsForLateRevivalCodeRequest(Integer requestId) {
		System.out.println("Entered Service layer");
		List<MailAlerts> l = new ArrayList<>();
		
		try {
			mailAlertsRepo.mailAlertsForLateRevivalCodeRequestRepo(requestId);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______ ");
			e.getStackTrace();
			
		}
		
		return l;
	}
	
	
	
	
	
	
	// *******************************************************************************************************
	
	// /historyOfSentMails				ss
	public List<HistoryOfSentMailsResponseDto> historyOfSentMails() {
		// TODO Auto-generated method stub
				
		System.out.println("Entered Service layer..  historyOfSentMails()...");
		List<HistoryOfSentMailsResponseDto> resultList = new ArrayList<>();
				
		try {

			
			 resultList = mailAlertsRepo.historyOfSentMailsRepo();

			System.out.println(" ===== Object Array : "+resultList.size());
			System.out.println("=="+ resultList.getClass());
			

			for(int i =0 ; i < resultList.size() ; i++) {
				System.out.println("=="+ resultList.get(i).getAvailingstatus());
			}

			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: historyOfSentMails() ");
			e.printStackTrace();
					
		}
		System.out.println("Exited Service layer..  historyOfSentMails()...");
		
		return resultList;

	}

	
	
	
	
	
	
	
	
	//********************************************************************************************************



	
	// /detailsOfMailSentHistoryForSpecificRequest			ss
	public List<MailAlerts> detailsOfMailSentHistoryForSpecificRequest(int shutdownRequestId) {
		// TODO Auto-generated method stub
		
		System.out.println("Entered Service layer..");
		List<MailAlerts> l = new ArrayList<>();
				
		try {
			l = mailAlertsRepo.detailsOfMailSentHistoryForSpecificRequestRepo(shutdownRequestId);
					
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______: detailsOfMailSentHistoryForSpecificRequest() ");
			e.printStackTrace();
					
		}
		System.out.println("Exited Service layer..");
		return l;
		
	}
	
	
	
	
	
	
	
	
	
	

}
