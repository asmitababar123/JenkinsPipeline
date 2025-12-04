package com.cdac.cb.service.postgres;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdac.cb.dto.postgres.ApprovedOutageChats;
import com.cdac.cb.dto.postgres.CreateConsentDetailsDto;
import com.cdac.cb.dto.postgres.ViewConsentForRequestDTO;
import com.cdac.cb.dto.postgres.ViewRequestedConsentsDTO;
import com.cdac.cb.model.postgres.SubmittedConsentDetails;
import com.cdac.cb.repository.postgres.ConsentMappingRepo;
import com.cdac.cb.repository.postgres.SubmittedConsentDetailsRepo;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;


@Service
public class ConsentDetailsService {
	
	@Autowired
	private ConsentMappingRepo consentMappingRepo;
	
	@Autowired
	private SubmittedConsentDetailsRepo submittedConsentDetailsRepo;


	// revivalRequestConsentRemarksInsertDetails  		ss
	public boolean revivalRequestConsentRemarksInsertDetails(CreateConsentDetailsDto consentDetailsDto) {
		System.out.println("Entered Servive layer : revivalRequestConsentRemarksInsertDetails() ");

		int requestId = consentDetailsDto.getRequestId();
		int requestedBy = consentDetailsDto.getRequestedBy();
		int[] requestedUserId = consentDetailsDto.getRequestedUserId();
		
		
		
//		int[] requestedOwnerIdInt = new int[(requestedOwnerId.length)];
//		
//		//copying String array to int array after Parsing
//		for(int i=0 ; i<requestedOwnerId.length ; i++) {
//			
//			requestedOwnerIdInt[i] = Integer.parseInt(requestedOwnerId[i]);
//		}
		
		int consentMappingPrimaryKey = -1;
		boolean insertedStatus=false;
		
		// Actual call to the Repo for insertion
		try {
			
			for(int i=0 ; i<requestedUserId.length ; i++) {
				
				try {
					
					/* id  */ consentMappingPrimaryKey = consentMappingRepo.checkIfRevivalConsentMappingExistsRepo(requestId, requestedBy, requestedUserId[i]);
					System.out.println("REVIVAL consentMappingPrimaryKey (try block) = "+consentMappingPrimaryKey);
					System.out.println("REVIVAL Consent-mapping ALREADY EXISTS between RequestdBy: "+requestedBy+"and requestedUserId : "+requestedUserId[i]+" for shutdownRequestId : "+requestId+" ...SO NOT INSERTING...");

					
					// overwrite 'consent_flag' with 1,  for the already existing consent_mapping ... 
					
					try {
						consentMappingRepo.updateRevivalConsentFlagForAlreadyExistingRepo(requestId,requestedBy,requestedUserId[i]);
						System.out.println("REVIVAL : Since consent-mapping ALREADY exists, so UPDATING consent_flag with 1 ...  ");
					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("REVIVAL: Exception occured while updating consent_flag, when mapping already exists ...");
						e.printStackTrace();
						
					}
					
					
					
					
					
					
					
				} catch (Exception e) {
					// TODO: handle exception
					System.out.println("REVIVAL: consentMappingPrimaryKey (catch block) = "+consentMappingPrimaryKey);
					System.out.println("REVIVAL: There is NO consent-mapping between RequestdBy: "+requestedBy+"and requestedUserId : "+requestedUserId[i]+" for shutdownRequestId : "+requestId+" ...SO INSERTING a new mapping row...");
					
					try{
						System.out.println("REVIVAL: CREATING NEW MAPPING ...");
						consentMappingRepo.revivalRequestConsentRemarksInsertDetailsRepo(requestId, requestedBy, requestedUserId[i]);

					}catch(Exception ex) {
						System.out.println("REVIVAL: Exception occured  at : /insertOutageRequestConsentEntities WHILE CREATING NEW MAPPING ... ");
						ex.printStackTrace();
					}
					
					
					
				}
				
				
				
				
				
				
				
				
				
				
			} // for end
			
			insertedStatus = true;
			System.out.println("REVIVAL : ConsentMapping insertion status = "+insertedStatus);
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______  revivalRequestConsentRemarksInsertDetails()");
			e.printStackTrace();
			
		}
		System.out.println("Exited Servive layer : revivalRequestConsentRemarksInsertDetails() ");

		
		
		return insertedStatus;
	}



	// /viewReceivedConsents  		ss
	public List<SubmittedConsentDetails> viewReceivedConsents(int shutdownRequestId) {
		// TODO Auto-generated method stub
		
		System.out.println("Entered Service layer.. viewReceivedConsents()..");
		List<SubmittedConsentDetails> l = new ArrayList<>();
		
		try {
			System.out.println("shutdownID = " + shutdownRequestId);

			l = submittedConsentDetailsRepo.viewReceivedConsentsRepo(shutdownRequestId);
			System.out.println(l.toString());
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______ viewReceivedConsents() ");
			e.printStackTrace();
			
		}
		System.out.println("Exiting Service layer.. viewReceivedConsents()..");
		return l;
		
		
		
		
	}



	
	
	
	
	//View requested consents			ss
	// /viewRequestedConsents
	public List<ViewRequestedConsentsDTO> viewRequestedConsents(int shutdownRequestId) {
		// TODO Auto-generated method stub
		
		
		System.out.println("Entered Service layer.. viewRequestedConsents()..");
		List<ViewRequestedConsentsDTO> l = new ArrayList<>();
		
		try {
			//	
			l = consentMappingRepo.viewRequestedConsentsRepo(shutdownRequestId);
			
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______ viewRequestedConsents() ");
			e.printStackTrace();
			
		}
		System.out.println("Exiting Service layer.. viewRequestedConsents()..== ");
		return l;
	}



	
	
	
	
	
	
	//View Consent for request			ss
	// /viewConsentsForRequest
	public List<ViewConsentForRequestDTO> viewConsentsForRequest(int shutdownRequestId) {
//		public List<SubmittedConsentDetails> viewConsentsForRequest(int shutdownRequestId) {
		// TODO Auto-generated method stub
		System.out.println("Entered Service layer.. viewConsentsForRequest()..");
		List<ViewConsentForRequestDTO> l = new ArrayList<>();
//		List<SubmittedConsentDetails> l = new ArrayList<>();
		
		try {
			
			System.out.println(" shutdownRequestId service layer = "+shutdownRequestId);
			l = submittedConsentDetailsRepo.viewConsentsForRequestRepo(shutdownRequestId);
			
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______ viewConsentsForRequest() ");
			e.printStackTrace();
			
		}
		System.out.println("Exiting Service layer.. viewConsentsForRequest().. ");
		return l;
	}



	
	
	
	
	
	
	
	
	// printing chats			ss
	// /printChats
	public boolean printChats(ApprovedOutageChats approvedOutageChats) {
		// TODO Auto-generated method stub
            
        try {    
   		 	// Initialize a PDF document
            // Load the Jasper report template
//        	approvedOutageChats.setReportTitle("Shubham");
            InputStream reportStream = getClass().getResourceAsStream("/templates/chats_report.jrxml");

            // Compile the Jasper report from .jrxml to .jasper
            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

            // Create a JRBeanCollectionDataSource from the chat data
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(approvedOutageChats.getChat());

            // Parameters map (empty in this case)
            Map<String, Object> parameters = new HashMap<>();
            
            // Set your dynamic title here
            parameters.put("ReportTitle", "Consent chats for RequestId :"+approvedOutageChats.getChat().get(0).getRequestId());
            

            // Fill the report with data
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

            // Specify the absolute path to save the PDF file on Windows

            File absolutePath1 = new File("C:\\Users\\ECGCE-DELL130\\Desktop\\chats");
            URI path1 = absolutePath1.toURI();
//            System.out.println(" Abs path : ======"+ path1);
            String outputPath = path1.getPath();
            if (outputPath.startsWith("/")) {
            	outputPath = outputPath.substring(1);
            }
            outputPath = outputPath+"/shubham.pdf";
            
            System.out.println("Relative PAth output path : "+outputPath);
            

            
            JasperExportManager.exportReportToPdfFile(jasperPrint, outputPath);

            // Optionally, you can return the PDF as a byte array for sending it back in the response
            // byte[] pdfBytes = JasperExportManager.exportReportToPdf(jasperPrint);

            return true;
			
            
            
		} catch(Exception e) {
			// TODO: handle exception
            e.printStackTrace();
            return false;
		}
		
		
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	


}
