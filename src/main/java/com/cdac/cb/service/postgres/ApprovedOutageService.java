package com.cdac.cb.service.postgres;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cdac.cb.dto.oracle.FetchOwnersForcedEmergencyDTO;
import com.cdac.cb.dto.oracle.GetOutageTagFromOracleDTO;
import com.cdac.cb.dto.oracle.OracleVerificationForIssueCodeDto;
import com.cdac.cb.dto.oracle.OracleVerificationForRevivalCodeDto;
import com.cdac.cb.dto.oracle.PushOutageDateTimeToRealTimeOutageTableDto;
import com.cdac.cb.dto.oracle.PushRevivalDateAndTimeToReportingSoftwareDatabaseInputDto;
import com.cdac.cb.dto.postgres.ConsolidatedRevivalRequestsViewDto;
import com.cdac.cb.dto.postgres.CreateApprovedOutageCodeDto;
import com.cdac.cb.dto.postgres.CreateConsentDetailsDto;
import com.cdac.cb.dto.postgres.CreateRevivalOutageCodeDto;
import com.cdac.cb.dto.postgres.CustomReportsGenUnitResultDto;
import com.cdac.cb.dto.postgres.DenyCodeGenerationOfApprovedOutageRequestDto;
import com.cdac.cb.dto.postgres.DenyCodeGenerationOfApprovedRevivalRequestDto;
import com.cdac.cb.dto.postgres.ExecutionTime;
import com.cdac.cb.dto.postgres.ExecutionTimeRevival;
import com.cdac.cb.dto.postgres.FetchPlannedOutageDTO;
import com.cdac.cb.dto.postgres.ForListOfSubmittedConsentDetailsDto;
import com.cdac.cb.dto.postgres.GetCountPendingTotalRevivalDTO;
import com.cdac.cb.dto.postgres.GetDetailsOfApprovedRowAfterOutageCancelDTO;
import com.cdac.cb.dto.postgres.GetDetailsOfApprovedRowAfterRevivalCancelDTO;
import com.cdac.cb.dto.postgres.GetFreshApprovedRequests;
import com.cdac.cb.dto.postgres.HistoryOfCancelledOutageRequestDto;
import com.cdac.cb.dto.postgres.HistoryOfCancelledRevivalRequestDto;
import com.cdac.cb.dto.postgres.IssuedOutageCodesForPushToOracleOutputDto;
import com.cdac.cb.dto.postgres.IssuedOutageCodesResponseDto;
import com.cdac.cb.dto.postgres.ListOfRequestedForOutageCodeCancellationDto;
import com.cdac.cb.dto.postgres.ListOfRequestedForRevivalCodeCancellationDto;
import com.cdac.cb.dto.postgres.MonthlyCodeDistributionDTO;
import com.cdac.cb.dto.postgres.MultipleExecutionDto;
import com.cdac.cb.dto.postgres.MultipleExecutionRevivalDto;
import com.cdac.cb.dto.postgres.NotificationDto;
import com.cdac.cb.dto.postgres.RegionalSummaryReportDetailsDto;
import com.cdac.cb.dto.postgres.RegionalSummaryReportDto;
import com.cdac.cb.dto.postgres.ReviewAndUpdateOutageExecutionTimeDto;
import com.cdac.cb.dto.postgres.ReviewAndUpdateRevivalExecutionTimeDto;
import com.cdac.cb.dto.postgres.RevivalRequestConsentRemarksOwnerMappingDTO;
import com.cdac.cb.dto.postgres.ShowAllIssuedCodesDto;
import com.cdac.cb.dto.postgres.StatsForApprovedOutageTableDto;
import com.cdac.cb.dto.postgres.StatsForApprovedRevivalTableDto;
import com.cdac.cb.dto.postgres.StatsForEmergencyRevivalTableDTO;
import com.cdac.cb.dto.postgres.StatsForForcedRevivalTableDTO;
import com.cdac.cb.dto.postgres.StatsForTrippingRevivalTableDTO;
import com.cdac.cb.dto.postgres.ViewAllCancelledCodesDto;
import com.cdac.cb.dto.postgres.ViewBetweenDatesDto;
import com.cdac.cb.dto.postgres.ViewIssuedViolationCodeDto;
import com.cdac.cb.dto.postgres.ViewOutageRequestConsentEntitiesDTO;
import com.cdac.cb.dto.postgres.ViewReceivedRequestsAndAllFunctionalitiesDto;
import com.cdac.cb.dto.postgres.ViewReceivedRequestsForApprovedRevivalCodeGenerationDto;
import com.cdac.cb.dto.postgres.ViewRequestedOutageAndRevivalConsentsDto;
import com.cdac.cb.jwt.Dto.ApprovedOutageHistogramDTO;
import com.cdac.cb.model.postgres.ApprovedOutageRequests;
import com.cdac.cb.model.postgres.ConsentMapping;
import com.cdac.cb.repository.oracle.EmergencyOracleRepo;
import com.cdac.cb.repository.oracle.ForcedOracleRepo;
import com.cdac.cb.repository.oracle.OracleRepo;
import com.cdac.cb.repository.postgres.ApprovedOutageRepo;
import com.cdac.cb.repository.postgres.ConsentMappingRepo;
import com.cdac.cb.repository.postgres.ElementTripRepo;
import com.cdac.cb.repository.postgres.EmergencyOutageRepo;
import com.cdac.cb.repository.postgres.ForcedOutageRepo;
import com.cdac.cb.repository.postgres.OwnerDetailsRepo;
import com.cdac.cb.repository.postgres.SubmittedConsentDetailsRepo;
import com.cdac.cb.service.oracle.EmergencyOracleService;
import com.cdac.cb.service.oracle.OracleService;





@Service
public class ApprovedOutageService {

	
	@Autowired
	ApprovedOutageRepo approvedOutageRepo;
	@Autowired
	EmergencyOracleRepo emergencyOracleRepo;
	@Autowired
	OwnerDetailsRepo ownerDetailsRepo;
	@Autowired
	ConsentMappingRepo consentMappingRepo;
	@Autowired
	SubmittedConsentDetailsRepo submittedConsentDetailsRepo;
	@Autowired
	OracleService oracleService;
	@Autowired
	EmergencyOutageRepo emergencyOutageRepo;
	@Autowired
	ElementTripRepo elementTripRepo;
	@Autowired
	ForcedOutageRepo forcedOutageRepo;
	
	@Autowired
	ForcedOracleRepo forcedOracleRepo;
	
	@Autowired
	EmergencyOracleService emergencyOracleService;
	
	List<Long> existingApprovedOracleIdInPG=null;
	
	
	//Fetch daily approved outages from Oracle according to today's date
	
	
	// /viewRequestedApprovedOutages
	public List<ApprovedOutageRequests> requestedApprovedOutagesList(){
		System.out.println("Entered Service layer");
		List<ApprovedOutageRequests> l = new ArrayList<>();
		
		try {
			l = approvedOutageRepo.requestedApprovedOutagesListRepo();
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("Exception occured at Service Layer _______ ");
			e.printStackTrace();
			
		}
		
		return l;
		
	}
	
	
	
	
	
	
	
	
	// /eyeBtnRequestedApprovedOutages
		public ApprovedOutageRequests requestedApprovedOutagesListView(int shutdownRequestId ){
			
			System.out.println("Entered Service layer");
			ApprovedOutageRequests l = null;
			
			try {
				l = approvedOutageRepo.requestedApprovedOutagesListViewRepo(shutdownRequestId);
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ ");
				e.printStackTrace();
				
			}
			
			return l;
			
		}






		// /historyOfIssuedApprovedOutageCodes
		public List<FetchPlannedOutageDTO> historyOfIssuedApprovedOutageCodes() {
			System.out.println("Entered Service layer");
			List<FetchPlannedOutageDTO> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.historyOfIssuedApprovedOutageCodesRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ ");
				e.getStackTrace();
				
			}
			
			return l;
		}








		public List<ApprovedOutageRequests> deniedApprovedOutagesHistory() {
			System.out.println("Entered Service layer");
			List<ApprovedOutageRequests> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.deniedApprovedOutagesHistoryRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ ");
				e.getStackTrace();
				
			}
			
			return l;
		}








		public List<ApprovedOutageRequests> viewAllRequestsWithStatusAndGridCodes() {
			System.out.println("Entered Service layer");
			List<ApprovedOutageRequests> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.viewAllRequestsWithStatusAndGridCodesRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ ");
				e.getStackTrace();
				
			}
			
			return l;
		}








		public List<ApprovedOutageRequests> showEligibleRequestsForUpdateOutageTiming() {
			System.out.println("Entered Service layer");
			List<ApprovedOutageRequests> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.showEligibleRequestsForUpdateOutageTimingRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ ");
				e.getStackTrace();
				
			}
			
			return l;
		}







		//websocket 2
//		public List<ApprovedOutageRequests> viewReceivedRequestsForApprovedRevivalCodeGeneration() {
			public List<ViewReceivedRequestsForApprovedRevivalCodeGenerationDto> viewReceivedRequestsForApprovedRevivalCodeGeneration() {
			//System.out.println("Entered Service layer");
			List<ViewReceivedRequestsForApprovedRevivalCodeGenerationDto> l = new ArrayList<>();
			/*This service will provide revival requests from stakeholder for emergency, forced, tripping and
			 * approved outages, with status id=11, 12, 13, 14 and 15.
			 * AVK
			 */
			try {
				l = approvedOutageRepo.viewReceivedRequestsForApprovedRevivalCodeGenerationRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ ");
				e.getStackTrace();
				
			}
			
			return l;
		}





		public List<ApprovedOutageRequests> viewButtonForMoreDetailsAboutRequest(int shutdownRequestId) {
			System.out.println("Entered Service layer");
			List<ApprovedOutageRequests> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.viewButtonForMoreDetailsAboutRequestRepo(shutdownRequestId);
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ ");
				e.getStackTrace();
				
			}
			
			return l;
		}


		// /revivalRequestConsentRemarksOwnerMapping  ss
//		public List<OwnerDetails> revivalRequestConsentRemarksOwnerMapping(int shutdownRequestId) {
		public List<RevivalRequestConsentRemarksOwnerMappingDTO> revivalRequestConsentRemarksOwnerMapping(int shutdownRequestId) {
			System.out.println("Entered Service layer");
//			List<OwnerDetails> l = new ArrayList<>();
			List<RevivalRequestConsentRemarksOwnerMappingDTO> l = new ArrayList<>();
			
			try {

//				l = ownerDetailsRepo.revivalRequestConsentRemarksOwnerMappingRepo(shutdownRequestId);
				l = ownerDetailsRepo.revivalRequestConsentRemarksOwnerMappingRepo(shutdownRequestId);
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ revivalRequestConsentRemarksOwnerMapping() ");
				e.printStackTrace();
				
			}
			System.out.println("Entered Service layer");
			
			return l;
		}


		
		

		
		// Create revival outage code			ss
		// /createRevivalOutageCode
		
		@Autowired
		OracleRepo oracleRepo2;
		
//		public int createRevivalOutageCode(CreateRevivalOutageCodeDto createRevivalOutageCodeDto) {
		public int createRevivalOutageCode(int shutdown_request_id,String operators_remark,MultipartFile revival_file, String other_ldc_codes_revival, String username) throws Exception{
			System.out.println("Entered Service layer ... createRevivalOutageCode()");
			List<ApprovedOutageRequests> l = new ArrayList<>();
			OracleVerificationForRevivalCodeDto oracleVerificationForRevivalCodeDto = null;
//			int shutdownRequestId = createRevivalOutageCodeDto.getShutdown_request_id();
//			String operatorsRemark = createRevivalOutageCodeDto.getOperatorsRemark();
			int shutdownRequestId = shutdown_request_id;
			String operatorsRemark = operators_remark;
			
			String elementName = null;
			
			int rowsUpdated = 0;
			
			// get Count of all the opportunities that are not revived ....... start
			int opportunitiesCount = 0;
			try {
				
				System.out.println("Checking, if there are some UN-RETURNED Opportunities ...");
				opportunitiesCount = approvedOutageRepo.checkUnreturnedOpportunitiesCount(shutdownRequestId);
				System.out.println("count of opportunities that are not revived. (for shutdownRequestId = "+shutdownRequestId+" ) , is count = "+opportunitiesCount);
				
			} catch (Exception e) {
				// TODO: handle exception
				
				System.out.println("Some Exception Occured while extracting Un-returned Opportunities count ");
				e.printStackTrace();
//				System.out.println("There are some opportunities that are not revived ..., opportunitiesCount = "+opportunitiesCount);
//				e.printStackTrace();
//				throw new Exception("There are some opportunities that are not revived yet ...");
			}
			
			
			
			// get count of all the opportunities that are not revived ....... end
			
			
			if(opportunitiesCount == 0) {  // opportunities count check if  == 0 then only revival code will be issued
			
				System.out.println("Opportunities Count  == 0 , opportunitiesCount = "+opportunitiesCount);
				System.out.println("Proceeding to create revival code ... ");
				
			String cb_revived_code = "WRLDC/REVIVAL/001";
			cb_revived_code = generateGridCode();
			try {
				
				// Oracle Validation before issuing revival code
				elementName = approvedOutageRepo.getElementNameRepo(shutdownRequestId);
				
				oracleVerificationForRevivalCodeDto = oracleRepo2.revivalverificationFromRealTimeOutage(elementName);
				
				System.out.println("oracle Status : ========= "+oracleVerificationForRevivalCodeDto);
				
				if(oracleVerificationForRevivalCodeDto!=null) {
					
					System.out.println("validation from oracle query : Ran successfully... and it is not null: Value = "+oracleVerificationForRevivalCodeDto);
					System.out.println("cb_revived_code  AND shutdownRequestId cureently passed for updation in postgres :*****  \n"+cb_revived_code+" : : "+shutdownRequestId+" : : "+operatorsRemark+" : : "+username);
					rowsUpdated = approvedOutageRepo.createRevivalOutageCodeRepo(cb_revived_code,other_ldc_codes_revival,shutdownRequestId,operatorsRemark,username);
					System.out.println("Rows Updated = "+rowsUpdated);
					
					
					
					
					// sending mail when Revival code created successfully ========  start
					try {
						// extract mail id start
						ArrayList<String> sentToList = new ArrayList<>();
						List<String> returnValue = new ArrayList<>();
						String strRevivalCodeIssueTime=approvedOutageRepo.getRevivalCodeIssueTimeForMail(shutdownRequestId);
						strRevivalCodeIssueTime=strRevivalCodeIssueTime.substring(11, 16);
						
						try {
							
							sentToList = approvedOutageRepo.extractEmailIdFromShutdownRequestId(shutdownRequestId);
							
						// extract mail id end
							//String mailSubject = "WRLDC : Approved Revival Code Issued";
							String mailSubject = "Planned Revival Code for "+elementName+" issued at "+strRevivalCodeIssueTime+" hours";
							String mailBody = "This is to inform you that approved Revival code has been issued. Issued Revival Code = "+cb_revived_code;
							returnValue = generalMailService.emailService(mailSubject, mailBody, sentToList);
							
							// we can print returnValue to check who got the mail(same list as sentToList)
							System.out.println("Printing the email ids who got notified for revival issued code through email : \n"+returnValue);
							
						} catch (Exception e) {
							// TODO: handle exception
							System.out.println("Exception Extracting email ids using shutdownRequestId = "+shutdownRequestId);
						}
						
						
						

						
					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("Exception Sending Approved Revival mail (Approved Revival Code Issued) "+cb_revived_code);
						e.printStackTrace();
						
					}
					// sending mail when Revival code created successfully ========  end
	

					
					
					
					
					
					
					
				}else {
					rowsUpdated = 0;
				}
				
				//..........................................
				
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ createRevivalOutageCode()");
				e.printStackTrace();
				
			}
			
			System.out.println("No of rows updated : = "+rowsUpdated);
			
			
			//-------------------------- file uploading ---START-----------------------------
			if (rowsUpdated > 0) {
				
				int fileUploadStatus = -1;
				MultipartFile revivalFile = revival_file;
				
				if(revivalFile!=null && !revivalFile.isEmpty()) {
					
					long maxFileSize = 5 * 1024 * 1024;
					if(revivalFile.getSize()<maxFileSize) {
						
						System.out.println("File Size Accepted under 5MB ..... file size = "+revivalFile.getSize());
						String contentType = revivalFile.getContentType();
						if ("application/pdf".equals(contentType) ||
		                        "image/jpeg".equals(contentType) ||
		                        "image/png".equals(contentType)) {
							
							//========================================================================
							
							try {
								System.out.println("Uploading File ........ ");
								fileUploadStatus =  approvedOutageRepo.revivalFileUploadRepo(shutdownRequestId,revivalFile.getBytes());
								System.out.println("fileUploadStatus == no of lines inserted = "+fileUploadStatus);
								System.out.println("Successfully uploaded Revival file");
							} catch (Exception e) {
								// TODO: handle exception
								System.out.println("Exception Occured while uploading Revival file.");
								e.printStackTrace();
							}
							
							//========================================================================
							
							
						} else {
							
							System.out.println("UNSUPPORTED FILE TYPE...... ONLY PDF/JPEG/PNG .... file can NOT be uploaded ...");

							
						}
						
						
						
						
						
						
						

						
						
						
						
					}  // Revival file size IF end
					else {
						System.out.println("File Size Exceeded 5MB.... so not uploading.... ");
						
					}
					
				}
				
				

				
				
			} // rows affected IF end
			else {
				System.out.println("NOT Uploading File as REVIVAL CODE IS NOT CREATED.... rows updated  = "+rowsUpdated);
			}

			
			//-------------------------- file uploading ---END-----------------------------
			
			
			
		} // if condition for opportunity count ends
		else {
			
			System.out.println("There are some opportunities that are not revived ..., opportunitiesCount = "+opportunitiesCount);
			
			throw new Exception("There are some opportunities that are not revived yet ...");
			
		}
			
			
			
			
			
			
			return rowsUpdated;
			
			
		}





		public List<ApprovedOutageRequests> historyOfIssuedApprovedRevivalCodes() {
			System.out.println("Entered Service layer");
			List<ApprovedOutageRequests> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.historyOfIssuedApprovedRevivalCodesRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ ");
				e.getStackTrace();
				
			}
			
			return l;
		}


		// created by SA updated by ss
		// commented as new query is implemented for this API, 
//		public List<ApprovedOutageRequests> denyCodeGenerationOfApprovedRevivalRequest() {
//			System.out.println("Entered Service layer");
//			List<ApprovedOutageRequests> l = new ArrayList<>();
//			
//			try {
//				l = approvedOutageRepo.denyCodeGenerationOfApprovedRevivalRequestRepo();
//				
//			} catch (Exception e) {
//				// TODO: handle exception
//				System.out.println("Exception occured at Service Layer _______ ");
//				e.getStackTrace();
//				
//			}
//			
//			return l;
//		}




		public List<ApprovedOutageRequests> deniedApprovedRevivalHistory() {
			System.out.println("Entered Service layer");
			List<ApprovedOutageRequests> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.deniedApprovedRevivalHistoryRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ ");
				e.getStackTrace();
				
			}
			
			return l;
		}








		public List<ApprovedOutageRequests> eligibleForMailAlertsForLateRevivalCodeRequests() {
			System.out.println("Entered Service layer");
			List<ApprovedOutageRequests> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.eligibleForMailAlertsForLateRevivalCodeRequestsRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ ");
				e.getStackTrace();
				
			}
			
			return l;
		}








		public List<ApprovedOutageRequests> showHistoryOfUpdatedOutagesTimings() {
			System.out.println("Entered Service layer");
			List<ApprovedOutageRequests> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.showHistoryOfUpdatedOutagesTimingsRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ ");
				e.getStackTrace();
				
			}
			System.out.println("Exited Service layer : .. showHistoryOfUpdatedOutagesTimings()");
			
			return l;
		}








		public List<ApprovedOutageRequests> showHistoryOfUpdatedRevivalTimings() {
			System.out.println("Entered Service layer");
			List<ApprovedOutageRequests> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.showHistoryOfUpdatedRevivalTimingsRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ ");
				e.getStackTrace();
				
			}
			
			return l;
		}







		// /viewOutageRequestConsentEntities
			public List<ViewOutageRequestConsentEntitiesDTO> viewOutageRequestConsentEntities(int shutdownRequestId) {
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer..");
	
			List<ViewOutageRequestConsentEntitiesDTO> l = new ArrayList<>();
			
			try {
				l = ownerDetailsRepo.viewOutageRequestConsentEntitiesRepo(shutdownRequestId);

				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer..");
			return l;
			
			
		}






		// i table is changed
		// to do make composite key in entity
		// make correct  request param for apis
		// make changes to respective service layer i,e here 
		// update repo , update query
		// /insertOutageRequestConsentEntities
		public boolean insertOutageRequestConsentEntities(CreateConsentDetailsDto createConsentDetailsDto) {
			// TODO Auto-generated method stub
			
			
			System.out.println("Entered Servive layer : insertOutageRequestConsentEntities() ");

			int requestId = createConsentDetailsDto.getRequestId();
			int requestedBy = createConsentDetailsDto.getRequestedBy();			
			// conti...
			int[] requestedUserId = createConsentDetailsDto.getRequestedUserId();
			
			
			
			int consentMappingPrimaryKey = -1;
			boolean mappingAlreadyExistStatus = false;
			boolean insertedStatus=false;
			// Actual call to the Repo for insertion
			try {
				
				
				for(int i=0 ; i<requestedUserId.length ; i++) {
					
					
					try {
						/* id  */ consentMappingPrimaryKey = consentMappingRepo.checkIfConsentMappingExistsRepo(requestId,requestedBy,requestedUserId[i]);
						System.out.println("OUTAGE:  consentMappingPrimaryKey (try block) = "+consentMappingPrimaryKey);
						System.out.println("OUTAGE Consent-mapping ALREADY EXISTS between RequestdBy: "+requestedBy+"and requestedUserId : "+requestedUserId[i]+" for shutdownRequestId : "+requestId+" ...SO NOT INSERTING...");
						
						// overwrite 'consent_flag' with 1,  for the already existing consent_mapping ... 
						
						try {
							consentMappingRepo.updateConsentFlagForAlreadyExistingRepo(requestId,requestedBy,requestedUserId[i]);
							System.out.println("OUTAGE : Since consent-mapping ALREADY exists, so UPDATING consent_flag with 1 ...  ");
						} catch (Exception e) {
							// TODO: handle exception
							System.out.println("OUTAGE: Exception occured while updating consent_flag, when mapping already exists ...");
							e.printStackTrace();
							
						}
						
						

					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("OUTAGE: consentMappingPrimaryKey (catch block) = "+consentMappingPrimaryKey);
						System.out.println("OUTAGE: There is NO consent-mapping between RequestdBy: "+requestedBy+"and requestedUserId : "+requestedUserId[i]+" for shutdownRequestId : "+requestId+" ...SO INSERTING a new mapping row...");
//						if (consentMappingPrimaryKey<0) 
						try{
							System.out.println("OUTAGE: CREATING NEW MAPPING ...");
							consentMappingRepo.insertOutageRequestConsentEntitiesRepo(requestId, requestedBy, requestedUserId[i]);

						}catch(Exception ex) {
							System.out.println("OUTAGE: Exception occured  at : /insertOutageRequestConsentEntities WHILE CREATING NEW MAPPING ... ");
							ex.printStackTrace();
						}
//						e.printStackTrace();
					}
					
					
					
					
					
					
					
					
				} // for end
				
				
				
				insertedStatus = true;
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ insertOutageRequestConsentEntities()");
				e.printStackTrace();
				
			}
			System.out.println("Exited Servive layer : insertOutageRequestConsentEntities() ");

			
			
			return insertedStatus;
		}

		
		
		
		
		
		
		
		
		
		
		
		// generating Grid Code .....
		
		
		public String generateGridCode() {
			
			//GridCodeDigitsDto gridCodeDigitsDto = approvedOutageRepo.getGridCodeDigitsRepo();
			Integer codeDigit = approvedOutageRepo.getGridCodeDigitsRepo();
			
			System.out.println("Integer CODE = = = = =   "+codeDigit);
			// Get the current year and month
	        LocalDate now = LocalDate.now();
	        String year = now.format(DateTimeFormatter.ofPattern("yyyy"));
	        String month = now.format(DateTimeFormatter.ofPattern("MM"));
	        
	        // Format the digit as a 5-digit string with leading zeros
	        String formattedDigit = String.format("%05d", codeDigit);//SS
	        //String formattedDigit = String.format("%04d", codeDigit);//AVK
	        
	        // Construct the GridCode
	        String gridCode = "WRLDC/" + year + "/" + month + "/" + formattedDigit;
			
			return gridCode;
			
		}
		
		
		// .................................
		
		
		
		
		
		
		
		
		
		@Autowired
		GeneralMailService generalMailService;
		@Autowired
		OracleRepo oracleRepo;
		// /createApprovedOutageCode
		//AVK
//		public int createApprovedOutageCode(CreateApprovedOutageCodeDto createApprovedOutageCodeDto) {
			public int createApprovedOutageCode(int shutdown_request_id, String operators_remark, MultipartFile outage_file, String cbOutageTag, int cbOutageTagId, String cbOtherLdcCodes, String username) {
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer..");
//			int shutdownRequestId = createApprovedOutageCodeDto.getShutdownRequestId();
//			String operatorsRemark = createApprovedOutageCodeDto.getOperatorsRemark();
			
			int shutdownRequestId = shutdown_request_id;
			String operatorsRemark = operators_remark;
//			cbOutageTag = null;
//			cbOtherLdcCodes = null;
			
			String elementName = null;
			
			String cbOutageCode = "PGI_2024_00001";
			cbOutageCode = generateGridCode();
			
			int rowsAffected = 0;
			
			try {
				// extracting elementName to feed further
				elementName = approvedOutageRepo.getElementNameRepo(shutdownRequestId);
				System.out.println("element name extracted = "+elementName);
				
				OracleVerificationForIssueCodeDto oracleVerificationForIssueCodeDto = oracleRepo.verificationFromRealTimeOutage(elementName);
				if(oracleVerificationForIssueCodeDto == null) {
					
					System.out.println(" oracleVerificationForIssueCodeDto is null : values = "+oracleVerificationForIssueCodeDto);
					rowsAffected = approvedOutageRepo.createApprovedOutageCodeRepo(shutdownRequestId,cbOutageCode,operatorsRemark,cbOutageTag,cbOutageTagId,cbOtherLdcCodes,username);
					
					
					
					// sending mail when code created successfully ========  start
					try {
						// extract mail id start
						ArrayList<String> sentToList = new ArrayList<>();
						List<String> returnValue = new ArrayList<>();
						
						try {
							
							//Actual extraction of email-id using shutdownRequestId
							sentToList = approvedOutageRepo.extractEmailIdFromShutdownRequestId(shutdownRequestId);
							String strOutageCodeIssueTime=approvedOutageRepo.getOutageCodeIssueTimeForMail(shutdownRequestId);
							strOutageCodeIssueTime=strOutageCodeIssueTime.substring(11, 16);
						
						// extract mail id end
							
							//String mailSubject = "WRLDC : Approved Outage Code Issued";
							String mailSubject = "Planned Outage Code for "+elementName+" issued at "+strOutageCodeIssueTime+" hours";
							String mailBody = "This is to inform you that approved outage code has been issued. Issued Code = "+cbOutageCode;
							returnValue = generalMailService.emailService(mailSubject, mailBody, sentToList);
							
							// we can print returnValue to check who got the mail(same list as sentToList)
							System.out.println("printing email ids who received email notification \n"+returnValue);
							
						} catch (Exception e) {
							// TODO: handle exception
							System.out.println("Exception occured while extracting email id from shutdownRequestId = "+shutdownRequestId);
							e.printStackTrace();
						}
						
						
						

						
					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("Exception Sending Approved Outage mail (Approved Outage Code Issued) "+cbOutageCode);
						e.printStackTrace();
						
					}
					// sending mail when code created successfully ========  end
					
					
					
					
				}	
				else {
					System.out.println(" oracleVerificationForIssueCodeDto returned NOT null : values = "+oracleVerificationForIssueCodeDto);
					rowsAffected = 0;
				}
					
				
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: createApprovedOutageCode() ");
				e.printStackTrace();
				
			}
			System.out.println("No of rows affected : "+rowsAffected);
			
			
			
			//-------------------------- file uploading ---START-----------------------------
			
			int fileUploadStatus = -1;
			MultipartFile outageFile = outage_file;
			if(rowsAffected>0) {
				if(outageFile!=null && !outageFile.isEmpty()) {
					
					String contentType = outageFile.getContentType();
					if ("application/pdf".equals(contentType) ||
				        	"image/jpeg".equals(contentType) ||	
				        	"image/png".equals(contentType)) {
						
						//==================================================== Actual File Upload ======================== start ==================
						
						if(outageFile.getSize()<5242880) {
							
							
							
							try {
								
								System.out.println("Uploading file .... ");
								fileUploadStatus =  approvedOutageRepo.outageFileUploadRepo(shutdownRequestId,outageFile.getBytes());
								System.out.println("fileUploadStatus == no of lines inserted = "+fileUploadStatus);
								System.out.println("Successfully uploaded outage file ");
							} catch (Exception e) {
								// TODO: handle exception
								System.out.println("Exception Occured while uploading Outage file.");
								e.printStackTrace();
							}
							
							
						} // OutageFile size if ends
						else {
							System.out.println("File Size Exceeded .... so not uploading.... ");
							
						}
						
						
					   //==================================================== Actual File Upload ======================== end ==================
					
						
						
						
						
					} else {
						
						System.out.println("File Not Uploaded, Only PDF/png/jpeg files can be uploaded ... ");
						
					}
					
	
					
				}else {
					System.out.println("Outage File is null or empty ..... ");
				}
				
				
			}else {
				
				System.out.println("NOT uploading file since OUTAGE CODE is not issued  .......... rows updated = : "+rowsAffected);
			}
			
			//-------------------------- file uploading ---END-----------------------------
			
			
			
			
			
			
			
			
			
			
			System.out.println("Exited Service layer..");
			return rowsAffected;
		}
		
		//AVK
		//Fetch shutdown tags from Oracle
		public List<GetOutageTagFromOracleDTO> getApprovedOutageTags(Integer shutdownRequestId)
		{
			List<GetOutageTagFromOracleDTO> res=null;
			int shutdownTypeId=0;
			
			try
			{
				shutdownTypeId=approvedOutageRepo.getShutdownTypeId(shutdownRequestId);
			}
			catch(Exception e)
			{
				System.out.println("Exception in fetching shutdownTypeId from PostgreSQL ...");
				e.printStackTrace();
			}
			
			try
			{
				res=oracleRepo.getApprovedOutageTagsRepo(shutdownTypeId);
			}
			catch(Exception e)
			{
				System.out.println("Exception in fetching shutdown tags from Oracle ...");
				e.printStackTrace();
			}
			
			return res;
		}
		
		
		
		
		
		
		//AVK
		//Fetch daily approved outages from Oracle according to today's date
		
		private static final Logger log=LogManager.getLogger(ApprovedOutageService.class);
		public Integer insertDailyApprovedOutagesInPGDB()
		{
			System.out.println("Inside service insertDailyApprovedOutagesInPGDB ...");
			
			List<GetFreshApprovedRequests> res=null;
			int rowsAffected=0;
			LocalDate date=LocalDate.now();
			//LocalDate date=LocalDate.of(2023, 10, 10);
			DateTimeFormatter formatter=DateTimeFormatter.ofPattern("yyyyMMdd");
			String inputDate=date.format(formatter);
			System.out.println(inputDate);
			
			//This code exits once there is exception on any record.
			/*try
			{
				res=oracleRepo.getFreshApprovedRequestsFromOracleRepo(inputDate);
				
				//Display the shutdown request ID's fetched from Oracle, that are to be inserted into PostgreSQL.
				System.out.println("Records to be inserted from Oracle to PostgreSQL:");
				for(GetFreshApprovedRequests getFreshApprovedRequests: res)
					System.out.println(getFreshApprovedRequests.getID());
				
				if(res!=null)
				{
					for(GetFreshApprovedRequests getFreshApprovedRequests:res)
					{
						rowsAffected=approvedOutageRepo.insertDailyApprovedOutagesInPGDBRepo
						(getFreshApprovedRequests.getID(), getFreshApprovedRequests.getSHUTDOWN_REQUEST_ID(),
						getFreshApprovedRequests.getENTITY_ID(), getFreshApprovedRequests.getELEMENT_ID(),
						getFreshApprovedRequests.getELEMENT_NAME(), getFreshApprovedRequests.getElementType(),
						getFreshApprovedRequests.getREASON_ID(), getFreshApprovedRequests.getREASON(),
						getFreshApprovedRequests.getShutdownType(), getFreshApprovedRequests.getSHUT_DOWN_TYPE_ID(),
						getFreshApprovedRequests.getSHUTDOWN_TAG(), getFreshApprovedRequests.getSHUTDOWN_TAG_ID(),
						getFreshApprovedRequests.getOcc_name(), getFreshApprovedRequests.getRequester_name(),
						getFreshApprovedRequests.getRequester_id(), getFreshApprovedRequests.getDailyCont(),
						getFreshApprovedRequests.getAPPROVED_START_DATE(), getFreshApprovedRequests.getAPPROVED_END_DATE(),
						getFreshApprovedRequests.getREQUESTER_REMARKS(), getFreshApprovedRequests.getAvailingStatus(),
						getFreshApprovedRequests.getSTATUS(), getFreshApprovedRequests.getNldc_approval_status(),
						getFreshApprovedRequests.getRLDC_REMARKS(), getFreshApprovedRequests.getRpc_remarks(),
						getFreshApprovedRequests.getNLDC_REMARKS());
					}
				}
			}
			catch(Exception e)
			{
				System.out.println("Exception in insertDailyApprovedOutagesInPGDB ...");
				e.printStackTrace();
			}*/
			
			//Even if there is an exception in one record, following code will continue with further records.
			
			try
			{
				System.out.println("Now trying to fetch daily approved outages from REPORTING_WEB_UI_UAT.SHUTDOWN_REQUEST ...");
				res=oracleRepo.getFreshApprovedRequestsFromOracleRepo(inputDate);
				System.out.println("Fetch operation done ...");
				
				//Display the shutdown request ID's fetched from Oracle, that are to be inserted into PostgreSQL.
				log.info("Records to be inserted from Oracle to PostgreSQL for "+inputDate+":");
				for(GetFreshApprovedRequests getFreshApprovedRequests: res)
					log.info(getFreshApprovedRequests.getSHUTDOWN_REQUEST_ID());
			}
			catch(Exception e)
			{
				log.fatal("Exception in fetching daily planned outage data from REPORTING_WEB_UI_UAT.SHUTDOWN_REQUEST for date "+inputDate+" ...");
				e.printStackTrace();
				return -5;
			}
			
			if(res.size()>0)
			{
				System.out.println("Records are present, now inserting into gridindia.approved_outage_requests ...");
				for(GetFreshApprovedRequests getFreshApprovedRequests:res)
				{
					//System.out.println("Oracle record id: "+getFreshApprovedRequests.getID());
					System.out.println("Shutdown request id: "+getFreshApprovedRequests.getSHUTDOWN_REQUEST_ID());
					//Code to insert unique entries into list (RM)
					existingApprovedOracleIdInPG=emergencyOutageRepo.getApprovedElementOracleIdListRepo();
					System.out.println("existing list is"+existingApprovedOracleIdInPG);
					if (!existingApprovedOracleIdInPG.contains(getFreshApprovedRequests.getSHUTDOWN_REQUEST_ID().longValue()))
{
					try
					{//getFreshApprovedRequests.getID(),
						rowsAffected=approvedOutageRepo.insertDailyApprovedOutagesInPGDBRepo
						(getFreshApprovedRequests.getSHUTDOWN_REQUEST_ID(),
						getFreshApprovedRequests.getENTITY_ID(), getFreshApprovedRequests.getELEMENT_ID(),
						getFreshApprovedRequests.getELEMENT_NAME(), getFreshApprovedRequests.getElementType(),
						getFreshApprovedRequests.getREASON_ID(), getFreshApprovedRequests.getREASON(),
						getFreshApprovedRequests.getShutdownType(), getFreshApprovedRequests.getSHUT_DOWN_TYPE_ID(),
						getFreshApprovedRequests.getSHUTDOWN_TAG(), getFreshApprovedRequests.getSHUTDOWN_TAG_ID(),
						getFreshApprovedRequests.getOcc_name(), getFreshApprovedRequests.getRequester_name(),
						getFreshApprovedRequests.getRequester_id(), getFreshApprovedRequests.getDailyCont(),
						getFreshApprovedRequests.getAPPROVED_START_DATE(), getFreshApprovedRequests.getAPPROVED_END_DATE(),
						getFreshApprovedRequests.getREQUESTER_REMARKS(), getFreshApprovedRequests.getAvailingStatus(),
						getFreshApprovedRequests.getSTATUS(), getFreshApprovedRequests.getNldc_approval_status(),
						getFreshApprovedRequests.getRLDC_REMARKS(), getFreshApprovedRequests.getRpc_remarks(),
						getFreshApprovedRequests.getNLDC_REMARKS());
					}
					catch(Exception e)
					{
						log.error("Exception in inserting daily planned outage data into gridindia.approved_outage_requests for date "+inputDate+" ...");
						e.printStackTrace();
						//return -6;
					}
					finally
					{
						if(res.listIterator().hasNext())
							continue;
					}
}
					else
						System.out.println(getFreshApprovedRequests.getSHUTDOWN_REQUEST_ID()+" is already present.");
				}
			}
			else
			{
				log.warn("No data present in REPORTING_WEB_UI_UAT.SHUTDOWN_REQUEST for "+inputDate+" ...");
				return -7;
			}
			
			System.out.println("Returning rowsAffected="+rowsAffected+" to controller ... /insertDailyApprovedOutagesInPGDB");
			
			return rowsAffected;
		}


		// /denyCodeGenerationOfApprovedOutageRequest
		// permanently denied rerequest = 0
		public int denyCodeGenerationOfApprovedOutageRequest(
				DenyCodeGenerationOfApprovedOutageRequestDto denyCodeGenerationOfApprovedOutageRequestDto) {
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer..   denyCodeGenerationOfApprovedOutageRequest()");
			int shutdownRequestId = denyCodeGenerationOfApprovedOutageRequestDto.getShutdownRequestId();
			String cbOutageRequestDeniedRemarks = denyCodeGenerationOfApprovedOutageRequestDto.getCbOutageRequestDeniedRemarks();
			
			int rowsAffected = 0;
			
			try {
				rowsAffected = approvedOutageRepo.denyCodeGenerationOfApprovedOutageRequestRepo(shutdownRequestId,cbOutageRequestDeniedRemarks);
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: denyCodeGenerationOfApprovedOutageRequest() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer.. denyCodeGenerationOfApprovedOutageRequest()");
			
			
			
			return rowsAffected;
			
			
			
		}


		
		
		
		
		// /denyCodeGenerationOfApprovedOutageRequest
		// temporarily denying :  rerequest = 1
		public int makingEligibleForRequest(int shutdownRequestId) {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer..   makingEligibleForRequest()");
			
			
			int rowsAffected = 0;
			
			try {
				rowsAffected = approvedOutageRepo.makingEligibleForRequestRepo(shutdownRequestId);
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: makingEligibleForRequest() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer.. makingEligibleForRequest()");
			
			
			
			return rowsAffected;
		}
		
		
		
		
		
		
		
		





		//  4.2 /reviewAndUpdateOutageExecutionTime
		public int reviewAndUpdateOutageExecutionTime(
				ReviewAndUpdateOutageExecutionTimeDto reviewAndUpdateOutageExecutionTimeDto, String username) {
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer..");
			int shutdownRequestId = reviewAndUpdateOutageExecutionTimeDto.getShutdownRequestId();
			LocalDateTime cbOutageCodeExecutionTime = reviewAndUpdateOutageExecutionTimeDto.getCbOutageCodeExecutionTime();
			LocalDateTime outageCodeIssueTime=approvedOutageRepo.approvedOutageIssueTimeRepo(shutdownRequestId);
			
			int rowsAffected = 0;
			
			try {
				if(cbOutageCodeExecutionTime.isAfter(outageCodeIssueTime) && cbOutageCodeExecutionTime.isBefore(LocalDateTime.now()))
				{
					rowsAffected = approvedOutageRepo.reviewAndUpdateOutageExecutionTimeRepo(shutdownRequestId,cbOutageCodeExecutionTime);
				}
				else
				{
					System.out.println("Enter proper execution time ...");
					//return -1;
				}
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: reviewAndUpdateOutageExecutionTime() ");
				e.printStackTrace();
				
			}
			
			
			
			//-------------------- calling push to oracle --------------- start -------------------
			
			PushOutageDateTimeToRealTimeOutageTableDto pushOutageDateTimeToRealTimeOutageTableDto  = new PushOutageDateTimeToRealTimeOutageTableDto();
			
			pushOutageDateTimeToRealTimeOutageTableDto.setShutdownRequestId(shutdownRequestId);
			
			if(username.equals("WRLDC")) username = "wrldc";
			
			if(rowsAffected>0) {
				// actual call to push to oracle(OUTAGE : /pushOutageDateAndTimeToReportingSoftwareDatabase)
				boolean oracleInsertionStatus  = oracleService.pushOutageDateTimeToRealTimeOutageTable(
						pushOutageDateTimeToRealTimeOutageTableDto,username);
				
				
				System.out.println("oracle Insertion status = "+oracleInsertionStatus);
			}
			

			
			
			//-------------------- calling push to oracle --------------- end -------------------
			
			
			
			
			
			
			
			
			
			System.out.println("Exited Service layer..");
			
			
			
			return rowsAffected;
			
			
			
			
		}







		// /showEligibleRequestsForUpdateRevivalTiming
		public List<ApprovedOutageRequests> showEligibleRequestsForUpdateRevivalTiming() {
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer..");
			List<ApprovedOutageRequests> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.showEligibleRequestsForUpdateRevivalTimingRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: showEligibleRequestsForUpdateRevivalTiming() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer..");
			return l;
			
			
		}







		// /reviewAndUpdateRevivalExecutionTime
		public int reviewAndUpdateRevivalExecutionTime(
				ReviewAndUpdateRevivalExecutionTimeDto reviewAndUpdateRevivalExecutionTimeDto, String username) {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer..");
			int shutdownRequestId = reviewAndUpdateRevivalExecutionTimeDto.getShutdownRequestId();
			LocalDateTime cbRevivalCodeExecutionTime = reviewAndUpdateRevivalExecutionTimeDto.getCbRevivalCodeExecutionTime();
			LocalDateTime revivalCodeIssueTime=approvedOutageRepo.getRevivalCodeIssueTime(shutdownRequestId);
			
			int rowsAffected = 0;
			
			try {
				
				if(cbRevivalCodeExecutionTime.isAfter(revivalCodeIssueTime) && cbRevivalCodeExecutionTime.isBefore(LocalDateTime.now()))
				{
					rowsAffected = approvedOutageRepo.reviewAndUpdateRevivalExecutionTimeRepo(shutdownRequestId,cbRevivalCodeExecutionTime);
				}
				else
				{
					System.out.println("Enter proper execution time ...");
					//return -1;
				}
				
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: reviewAndUpdateRevivalExecutionTime() ");
				e.printStackTrace();
				
			}
			
			
			// ------------------------------push to oracle (REVIVAL : /pushRevivalDateAndTimeToReportingSoftwareDatabase)---start-----
			
			PushRevivalDateAndTimeToReportingSoftwareDatabaseInputDto pushRevivalDateAndTimeToReportingSoftwareDatabaseInputDto = new PushRevivalDateAndTimeToReportingSoftwareDatabaseInputDto();
			pushRevivalDateAndTimeToReportingSoftwareDatabaseInputDto.setShutdownRequestId(shutdownRequestId);
			
			
			if(username.equals("WRLDC")) username = "wrldc";
			
			if(rowsAffected >0) {
				boolean revivalTimeUpdationStatus  = oracleService.pushRevivalDateAndTimeToReportingSoftwareDatabase(
						pushRevivalDateAndTimeToReportingSoftwareDatabaseInputDto, username);
				System.out.println("(REVIVAL) Push to oracle status (from execution time update button) pushToOracleStatus(true/false): "+revivalTimeUpdationStatus);
			}else {
				System.out.println("(REVIVAL) NOT executing push to oracle, since execution-update-time is not updated ... "+rowsAffected);
			}
			
			
			// ------------------------------push to oracle (REVIVAL : /pushRevivalDateAndTimeToReportingSoftwareDatabase)---end-----
			
			
			
			
			
			
			
			
			
			
			
			
			
			
			
			System.out.println("Exited Service layer..");
			
			
			
			return rowsAffected;
			
			
		}







		// /pushOutageDateAndTimeToReportingSoftwareDatabase
		public int pushOutageDateAndTimeToReportingSoftwareDatabase(int shutdownRequestId) {
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer..");
			int rowsAffected = 0;
			
			try {
				rowsAffected = approvedOutageRepo.pushOutageDateAndTimeToReportingSoftwareDatabaseRepo(shutdownRequestId);
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: pushOutageDateAndTimeToReportingSoftwareDatabase() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer..");
			
			
			
			return rowsAffected;
			
		}






		
		
		// NOT IN USE AS NEW ONE CREATED in ORACLE CONTROLLER
		// /pushRevivalDateAndTimeToReportingSoftwareDatabase
		public int pushRevivalDateAndTimeToReportingSoftwareDatabase(int shutdownRequestId) {
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer..");
			int rowsAffected = 0;
			
			try {
				rowsAffected = approvedOutageRepo.pushRevivalDateAndTimeToReportingSoftwareDatabaseRepo(shutdownRequestId);
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: pushRevivalDateAndTimeToReportingSoftwareDatabase() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer..");
			
			
			
			return rowsAffected;
			
			
		}







		// /denyCodeGenerationOfApprovedRevivalRequest
		public int denyCodeGenerationOfApprovedRevivalRequest(
				DenyCodeGenerationOfApprovedRevivalRequestDto denyCodeGenerationOfApprovedRevivalRequestDto, String username) {
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer.. denyCodeGenerationOfApprovedRevivalRequest()..");
			int rowsAffected = 0;
			String cbRevivalRequestDeniedRemarks = denyCodeGenerationOfApprovedRevivalRequestDto.getCbRevivalRequestDeniedRemarks();
			int shutdownRequestId = denyCodeGenerationOfApprovedRevivalRequestDto.getShutdownRequestId();
			
			try {
				rowsAffected = approvedOutageRepo.denyCodeGenerationOfApprovedRevivalRequestRepo(cbRevivalRequestDeniedRemarks, shutdownRequestId);
				//username
				//AVK
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: denyCodeGenerationOfApprovedRevivalRequest() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer.. denyCodeGenerationOfApprovedRevivalRequest()..");
			
			
			
			return rowsAffected;
			
			
			
			
			
		}







		// Outage Request Consent + Remarks 				ss
		// /insertOutageRequestConsentEntities 				2nd Part status update
		public boolean statusUpdatedAfterInsertion(int requestId) {
			// TODO Auto-generated method stub

			System.out.println("Entered Service layer.. statusUpdatedAfterInsertion()..");
			int rowsAffected = 0;
			try {
				rowsAffected = approvedOutageRepo.statusUpdatedAfterInsertionRepo(requestId);
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: statusUpdatedAfterInsertion() ");
				e.printStackTrace();	
			}
			System.out.println("Exited Service layer.. statusUpdatedAfterInsertion()..");
			
			
			if(rowsAffected>0)
				return true;
			else
				return false;
		}







		//Revival Request Consent + Remarks			ss
		// /revivalRequestConsentRemarksInsertDetails    2nd Part for status updation
		public boolean updateStatusAfterInsertionOfRevivalRequestService(int requestId) {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer.. updateStatusAfterInsertionOfRevivalRequestService()..");
			int rowsAffected = 0;
			try {
				rowsAffected = approvedOutageRepo.updateStatusAfterInsertionOfRevivalRequestServiceRepo(requestId);
				System.out.println("ROWS UPDATED .... "+rowsAffected);
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: updateStatusAfterInsertionOfRevivalRequestService() ");
				e.printStackTrace();	
			}
			System.out.println("Exited Service layer.. updateStatusAfterInsertionOfRevivalRequestService()..");
			
			
			if(rowsAffected>0)
				return true;
			else
				return false;
		}







		// Outage Request Consent + Remarks 			ss
		// /insertOutageRequestConsentEntities
		public boolean insertSubmittedConsentDetailsByOperator(CreateConsentDetailsDto createConsentDetailsDto, MultipartFile comment_file){
			// TODO Auto-generated method stub
			System.out.println("Entered Servive layer : insertSubmittedConsentDetailsByOperator() ");

			int requestId = createConsentDetailsDto.getRequestId();
			int userId = createConsentDetailsDto.getRequestedBy();
			String comment = createConsentDetailsDto.getComment();
			Integer chatId = -1;
			
			
			System.out.println("data before inserting in submitted consent details table  :"+"requestId ="+requestId+", \n userId"+userId+" \n comment"+comment);
			
			
			boolean submittedConsentDetailsInsertStatus=false;
			// Actual call to the Repo for insertion
			try {
				
				chatId = submittedConsentDetailsRepo.insertSubmittedConsentDetailsByOperator(requestId, userId, comment);
				
				
				submittedConsentDetailsInsertStatus = true;
				System.out.println("OUTAGE: Comment inserted Successfully : comment = "+comment);
				

				
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______ insertSubmittedConsentDetailsByOperator()");
				e.printStackTrace();
				
			}
			
			
			
			
			//--------------------------------- Comment File Insert --------------------------- start --------
			
			// requestId
			// commentFile
			int fileUploadStatus = -1;  // no of lines updated
			MultipartFile commentFile = comment_file;
			
			if (submittedConsentDetailsInsertStatus == true) {
				if(commentFile!=null && !commentFile.isEmpty()) {
					
					String contentType = commentFile.getContentType();
			        if ("application/pdf".equals(contentType) ||
	                        "image/jpeg".equals(contentType) ||
	                        "image/png".equals(contentType)) {
			        	
						if(commentFile.getSize()<5242880) {
							
							try {
								
								fileUploadStatus =  submittedConsentDetailsRepo.consentFileUploadRepo(requestId,commentFile.getBytes(),chatId);
								System.out.println("fileUploadStatus == no of lines inserted = "+fileUploadStatus);
								System.out.println("Successfully uploaded outage file ");
								
							} catch (Exception e) {
								// TODO: handle exception
								System.out.println("Exception Occured while uploading consent file.");
								e.printStackTrace();
							}
							
						}else {
							System.out.println("File Size Exceeded .... so not uploading.... the maximum limit of 5MB. ");
//							throw new Exception("File size exceeds the maximum limit of 5MB.");
						}

			        	
			        }else {
			        	System.out.println("File Not Uploaded, Only PDF file can be uploaded ... ");
			        }
					
				}else {
					System.out.println("CONSENT FILE IS EITHER EMPTY OR NULL");
					
				}
				
				
			}else {
				System.out.println("Comment not inserted in Submitted Consent Details (so, NO FILE UPLOADED) : submittedConsentDetailsInsertStatus =  "+submittedConsentDetailsInsertStatus);

			}
			
			
			
			
			
			
			//--------------------------------- Comment File Insert --------------------------- end ------------
			
			
			
			
			
			//--------------------------------- consent_flag update --------------------------- start -----------
			int[] requestedUserId = createConsentDetailsDto.getRequestedUserId();
			int requestedBy = userId;
			
			if(submittedConsentDetailsInsertStatus == true && chatId >0) {
				
				for(int i=0 ; i<requestedUserId.length ; i++) {
					try {
						submittedConsentDetailsRepo.consentFlagUpdateRepo(requestId,requestedBy,requestedUserId[i]);
						System.out.println("\n \n OUTAGE: consent_flag updated Successfully ... ");
					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("Exception occured at : /insertOutageRequestConsentEntities WHILE updating consent flag : for requestId, requestedBy, requestedUserId, Outage(o) : "+requestId+" "+requestedBy+" "+requestedUserId[i]);
						e.printStackTrace();
					}
					
				}
				
				
			}else {
				System.out.println("since consent [COMMENT] is not inserted in submitted_consent_details table, so not updating the consent_flag, it remains NULL ...");
			}
			
			//--------------------------------- consent_flag update --------------------------- end -----------
			
			
			
			
			
			
			
			
			
			
			
			
			
			
			
			
			
			System.out.println("Exited Servive layer : insertSubmittedConsentDetailsByOperator() ");
			
			return submittedConsentDetailsInsertStatus;
		}







		// Outage Request Consent + Remarks 			ss
		// /insertOutageRequestConsentEntities
		public List<ConsentMapping> checkingConsentMappingTableForARequestId(int requestId) {
			// TODO Auto-generated method stub

			System.out.println("Entered Service layer..  : checkingConsentMappingTableForARequestId");
			List<ConsentMapping> l = new ArrayList<>();
			
			try {
				l = consentMappingRepo.checkingConsentMappingTableForARequestIdRepo(requestId);
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: checkingConsentMappingTableForARequestId() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer..  :  checkingConsentMappingTableForARequestId");
			return l;
		}






		
		
		
		
		
		
		
		

		// /revivalRequestConsentRemarksInsertDetails     REVIVAL
		public boolean insertSubmittedConsentDetailsByOperatorRevival(CreateConsentDetailsDto createConsentDetailsDto, MultipartFile comment_file) {
			// TODO Auto-generated method stub
			System.out.println("Entered Servive layer : insertSubmittedConsentDetailsByOperatorRevival() ");

			int requestId = createConsentDetailsDto.getRequestId();
			int userId = createConsentDetailsDto.getRequestedBy();
			String comment = createConsentDetailsDto.getComment();
			Integer  chatId = -1;
			
			
			System.out.println("\n \nREVIVAL : data before inserting in submitted consent details table  :"+"requestId ="+requestId+", \n userId"+userId+" \n comment"+comment+"\n\n");
			
			
			boolean submittedConsentDetailsInsertStatus=false;
			// Actual call to the Repo for insertion
			try {
				
				chatId = submittedConsentDetailsRepo.insertSubmittedConsentDetailsByOperatorRevival(requestId, userId, comment);
				
				submittedConsentDetailsInsertStatus = true;
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("\n \nREVIVALException occured at Service Layer _______ insertSubmittedConsentDetailsByOperatorRevival()");
				e.printStackTrace();
				
			}
			
			
			
			
			
			
			
			
			
			
			//--------------------------------- Comment File Insert --------------------------- start --------
			
			// requestId
			// commentFile
			int fileUploadStatus = -1;  // no of lines updated
			MultipartFile commentFile = comment_file;
			System.out.println("BEFORE FILE INSERTION :submittedConsentDetailsInsertStatus == true && chatId!=0, VALUES -> submittedConsentDetailsInsertStatus = "+submittedConsentDetailsInsertStatus+"  , chatId = "+chatId);
			if (submittedConsentDetailsInsertStatus == true && chatId!=0) {
				if(commentFile!=null && !commentFile.isEmpty()) {
					
					
					
					String contentType = commentFile.getContentType();
			        if ("application/pdf".equals(contentType) ||
	                        "image/jpeg".equals(contentType) ||
	                        "image/png".equals(contentType)) {
			        	
			        	//----------------------------------------------------------
			        	if(commentFile.getSize()<5242880) {
							
							try {
								
								fileUploadStatus =  submittedConsentDetailsRepo.consentRevivalFileUploadRepo(requestId,commentFile.getBytes(),chatId);
								System.out.println("\n \nREVIVAL: fileUploadStatus == no of lines inserted = "+fileUploadStatus);
								System.out.println("\nREVIVAL:  Successfully uploaded outage file ");
								
							} catch (Exception e) {
								// TODO: handle exception
								System.out.println("Exception Occured while uploading consent file.");
								e.printStackTrace();
							}
							
						}else {
							System.out.println("File Size Exceeded .... so not uploading.... the maximum limit of 5MB. ");
//							throw new Exception("File size exceeds the maximum limit of 5MB.");
						}
			        	//-----------------------------------------------------------
			        	
			        	
			        }else {
			        	System.out.println("File Not Uploaded, Only PDF file can be uploaded ... ");
			        }
					
					
					
					
					
					

					
				}else {
					System.out.println("\n REVIVAL : CONSENT FILE IS EITHER EMPTY OR NULL");
					
				}
				
				
				
				
				
			}else {
				System.out.println("\n REVIVAL : Comment not inserted in Submitted Consent Details (so, NO FILE UPLOADED) : submittedConsentDetailsInsertStatus =  "+submittedConsentDetailsInsertStatus);
			}
			
			
			
			
			
			//--------------------------------- Comment File Insert --------------------------- end ------------
			
			
			
			
			//--------------------------------- consent_flag update --------------------------- start -----------
			
			int[] requestedUserId = createConsentDetailsDto.getRequestedUserId();
			int requestedBy = userId;
			
			if(submittedConsentDetailsInsertStatus == true && chatId >0) {
				
				for(int i=0 ; i<requestedUserId.length ; i++) {
					try {
						submittedConsentDetailsRepo.revivalConsentFlagUpdateRepo(requestId,requestedBy,requestedUserId[i]);
					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("\n REVIVAL :Exception occured at : /revivalRequestConsentRemarksInsertDetails WHILE updating consent flag : for requestId, requestedBy, requestedUserId, revival(r) : "+requestId+" "+requestedBy+" "+requestedUserId[i]);
						e.printStackTrace();
					}
					
				}
				
				
			}else {
				System.out.println("\n REVIVAL : since consent [COMMENT] is not inserted in submitted_consent_details table, so not updating the consent_flag, it remains NULL ...");
			}
			
			//--------------------------------- consent_flag update --------------------------- end -----------
			
			
			
			
			
			
			
			
			
			
			
			
			System.out.println("\n REVIVAL : Exited Servive layer : insertSubmittedConsentDetailsByOperatorRevival() ");

			
			
			return submittedConsentDetailsInsertStatus;
		}


		
		
		
		
		
		
		
		
		
		
		
		
		
		
		





		// For list of submitted consent details 			ss
		// /forListofSubmittedConsentDetails  
		public List<ForListOfSubmittedConsentDetailsDto> forListofSubmittedConsentDetails() {
			// TODO Auto-generated method stub

			System.out.println("Entered Service layer..   forListofSubmittedConsentDetails()");
			List<ForListOfSubmittedConsentDetailsDto> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.forListofSubmittedConsentDetailsRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: forListofSubmittedConsentDetails() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer..   forListofSubmittedConsentDetails()");
			return l;
			
			
		}


		//AVK
		//Cancel approved outage code
		public int cancellationOfOutageCode(Integer shutdown_request_id, int re_request_flag)
		{
			System.out.println("Service entry ... cancellationOfOutageCode");
			
			int rowsAffected=0;
			GetDetailsOfApprovedRowAfterOutageCancelDTO outageCancelDTO=null;
			
			try
			{
				System.out.println("Now cancelling approved outage code ...");
				System.out.println("shutdown_request_id: "+shutdown_request_id);
				approvedOutageRepo.cancellationOfOutageCodeRepo(shutdown_request_id);
				rowsAffected++;
				System.out.println("Approved outage cancelled successfully ...");
				
				System.out.println("Now checking if re-request is needed ...");
				System.out.println("re_request_flag: "+re_request_flag);
				if(re_request_flag==1)
				{
					System.out.println("Re-request is needed after outage code cancellation ...");
					System.out.println("Now fetching old approved outage record: "+shutdown_request_id);
					outageCancelDTO=approvedOutageRepo.getDetailsOfApprovedRowAfterOutageCancelRepo
							(
									shutdown_request_id
							);
					System.out.println("Now adding new approved outage record against the older one ...");
					approvedOutageRepo.insertNewApprovedRowAfterOutageCancelRepo
					(
						//outageCancelDTO.getShutdown_request_id(),
						outageCancelDTO.getId(),
						outageCancelDTO.getEntity_id(),
						outageCancelDTO.getElement_id(),
						outageCancelDTO.getElement_name(),
						outageCancelDTO.getElementtype(),
						outageCancelDTO.getReason_id(),
						outageCancelDTO.getReason(),
						outageCancelDTO.getShutdowntype(),
						outageCancelDTO.getShut_down_type_id(),
						outageCancelDTO.getShutdown_tag(),
						outageCancelDTO.getShutdown_tag_id(),
						outageCancelDTO.getOcc_name(),
						outageCancelDTO.getRequester_name(),
						outageCancelDTO.getRequester_id(),
						outageCancelDTO.getDailycont(),
						outageCancelDTO.getApproved_start_date(),
						outageCancelDTO.getApproved_end_date(),
						outageCancelDTO.getRequester_remarks(),
						outageCancelDTO.getAvailingstatus(),
						outageCancelDTO.getStatus(),
						outageCancelDTO.getNldc_approval_status(),
						outageCancelDTO.getRldc_remarks(),
						outageCancelDTO.getRpc_remarks(),
						outageCancelDTO.getNldc_remarks(),
						0,//cb_request_status_id hardcoded for re-request
						1//rerequest_eligible
					);
					rowsAffected++;
					System.out.println("New approved outage inserted successfully ...");
				}
				else
					System.out.println("Re-request is not needed after outage code cancellation ...");
			}
			catch(Exception e)
			{
				System.out.println("Exception occured in cancellationOfOutageCode ...");
				e.printStackTrace();
			}
			
			System.out.println("Service exit ... cancellationOfOutageCode");
			
			return rowsAffected;
		}
		
		//AVK
		//Cancel approved revival code
		public int cancellationOfRevivalCode(Integer shutdown_request_id)
		{
			System.out.println("Service entry ... cancellationOfRevivalCode");
			int rowsAffected=0;
			GetDetailsOfApprovedRowAfterRevivalCancelDTO revivalCancelDTO=null;
			
			try
			{
				System.out.println("Now cancelling approved revival code ...");
				System.out.println("shutdown_request_id: "+shutdown_request_id);
				approvedOutageRepo.cancellationOfRevivalCode(shutdown_request_id);
				rowsAffected++;
				System.out.println("Approved revival cancelled successfully ...");
				
				System.out.println("Now fetching old approved outage record: "+shutdown_request_id);
				revivalCancelDTO=approvedOutageRepo.getDetailsOfApprovedRowAfterOutageRevivalRepo
						(
								shutdown_request_id
						);
				System.out.println("Now adding new approved outage record against the older one ...");
				approvedOutageRepo.insertNewApprovedRowAfterRevivalCancelRepo
				(
						//revivalCancelDTO.getShutdown_request_id(),
						revivalCancelDTO.getId(),
						revivalCancelDTO.getEntity_id(),
						revivalCancelDTO.getElement_id(),
						revivalCancelDTO.getElement_name(),
						revivalCancelDTO.getElementtype(),
						revivalCancelDTO.getReason_id(),
						revivalCancelDTO.getReason(),
						revivalCancelDTO.getShutdowntype(),
						revivalCancelDTO.getShut_down_type_id(),
						revivalCancelDTO.getShutdown_tag(),
						revivalCancelDTO.getShutdown_tag_id(),
						revivalCancelDTO.getOcc_name(),
						revivalCancelDTO.getRequester_name(),
						revivalCancelDTO.getRequester_id(),
						revivalCancelDTO.getDailycont(),
						revivalCancelDTO.getApproved_start_date(),
						revivalCancelDTO.getApproved_end_date(),
						revivalCancelDTO.getRequester_remarks(),
						revivalCancelDTO.getAvailingstatus(),
						revivalCancelDTO.getStatus(),
						revivalCancelDTO.getNldc_approval_status(),
						revivalCancelDTO.getRldc_remarks(),
						revivalCancelDTO.getRpc_remarks(),
						revivalCancelDTO.getNldc_remarks(),
						revivalCancelDTO.getCb_outage_code_requested_time(),
						revivalCancelDTO.getCb_outage_code_execution_time(),
						9,
						revivalCancelDTO.getCb_outage_code_issue_time(),
						revivalCancelDTO.getCb_updated_requester_remarks(),
						revivalCancelDTO.getCb_outage_code(),
						revivalCancelDTO.getCb_is_opportunity_revived(),
						revivalCancelDTO.getCb_outage_updated_oracle_time(),
						revivalCancelDTO.getCb_operator_last_outage_execution_updated_time(),
						revivalCancelDTO.getRerequest_eligible(),
						revivalCancelDTO.getOracle_record_id(),
						revivalCancelDTO.getCb_outage_updated_oracle(),
						revivalCancelDTO.getOperator_outage_remarks(),
						revivalCancelDTO.getCb_other_ldc_codes(),
						revivalCancelDTO.getCb_outage_tag(),
						revivalCancelDTO.getPreviously_out(),
						revivalCancelDTO.getOutage_code_issued_user(),
						revivalCancelDTO.getCb_outage_tag_id()
				);
				rowsAffected++;
				System.out.println("New approved outage inserted successfully ...");
			}
			catch (Exception e)
			{
				System.out.println("Exception occured in cancellationOfRevivalCode ...");
				e.printStackTrace();
			}
			
			System.out.println("Service exit ... cancellationOfRevivalCode");
			
			return rowsAffected;
		}
		
		
		//AVK
		//Re-issue approved revival code
		public int reIssueRevivalCode(Integer shutdown_request_id)
		{
			System.out.println("Service entry ... cancellationOfRevivalCode");
			int rowsAffected=0;
			GetDetailsOfApprovedRowAfterRevivalCancelDTO revivalCancelDTO=null;
			
			try
			{
				System.out.println("Now cancelling approved revival code ...");
				System.out.println("shutdown_request_id: "+shutdown_request_id);
				approvedOutageRepo.failedRevivalRepo(shutdown_request_id);
				rowsAffected++;
				System.out.println("Approved revival failure status updated successfully ...");
				
				System.out.println("Now fetching old approved outage record: "+shutdown_request_id);
				revivalCancelDTO=approvedOutageRepo.getDetailsOfApprovedRowAfterOutageRevivalRepo
						(
								shutdown_request_id
						);
				System.out.println("Now adding new approved outage record against the older one ...");
				approvedOutageRepo.insertNewApprovedRowAfterRevivalCancelRepo
				(
						//revivalCancelDTO.getShutdown_request_id(),
						revivalCancelDTO.getId(),
						revivalCancelDTO.getEntity_id(),
						revivalCancelDTO.getElement_id(),
						revivalCancelDTO.getElement_name(),
						revivalCancelDTO.getElementtype(),
						revivalCancelDTO.getReason_id(),
						revivalCancelDTO.getReason(),
						revivalCancelDTO.getShutdowntype(),
						revivalCancelDTO.getShut_down_type_id(),
						revivalCancelDTO.getShutdown_tag(),
						revivalCancelDTO.getShutdown_tag_id(),
						revivalCancelDTO.getOcc_name(),
						revivalCancelDTO.getRequester_name(),
						revivalCancelDTO.getRequester_id(),
						revivalCancelDTO.getDailycont(),
						revivalCancelDTO.getApproved_start_date(),
						revivalCancelDTO.getApproved_end_date(),
						revivalCancelDTO.getRequester_remarks(),
						revivalCancelDTO.getAvailingstatus(),
						revivalCancelDTO.getStatus(),
						revivalCancelDTO.getNldc_approval_status(),
						revivalCancelDTO.getRldc_remarks(),
						revivalCancelDTO.getRpc_remarks(),
						revivalCancelDTO.getNldc_remarks(),
						revivalCancelDTO.getCb_outage_code_requested_time(),
						revivalCancelDTO.getCb_outage_code_execution_time(),
						9,
						revivalCancelDTO.getCb_outage_code_issue_time(),
						revivalCancelDTO.getCb_updated_requester_remarks(),
						revivalCancelDTO.getCb_outage_code(),
						revivalCancelDTO.getCb_is_opportunity_revived(),
						revivalCancelDTO.getCb_outage_updated_oracle_time(),
						revivalCancelDTO.getCb_operator_last_outage_execution_updated_time(),
						revivalCancelDTO.getRerequest_eligible(),
						revivalCancelDTO.getOracle_record_id(),
						revivalCancelDTO.getCb_outage_updated_oracle(),
						revivalCancelDTO.getOperator_outage_remarks(),
						revivalCancelDTO.getCb_other_ldc_codes(),
						revivalCancelDTO.getCb_outage_tag(),
						revivalCancelDTO.getPreviously_out(),
						revivalCancelDTO.getOutage_code_issued_user(),
						revivalCancelDTO.getCb_outage_tag_id()
				);
				rowsAffected++;
				System.out.println("New approved outage inserted successfully ...");
			}
			catch (Exception e)
			{
				System.out.println("Exception occured in cancellationOfRevivalCode ...");
				e.printStackTrace();
			}
			
			System.out.println("Service exit ... reIssueRevivalCode");
			
			return rowsAffected;
		}





		// cancellation of outage code  			ss
		// /cancellationOfOutageCode
		/*public int cancellationOfOutageCode(int shutdownRequestId) {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer.. cancellationOfOutageCode()..");
			int rowsAffected = 0;
			
			
			try {
				rowsAffected = approvedOutageRepo.cancellationOfOutageCodeRepo(shutdownRequestId);
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: cancellationOfOutageCode() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer.. cancellationOfOutageCode().."+rowsAffected);
			
			
			
			return rowsAffected;
			
		}







		// cancellation of revival code  			ss
		// /cancellationOfRevivalCode
		public int cancellationOfRevivalCode(int shutdownRequestId) {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer.. cancellationOfRevivalCode()..");
			int rowsAffected = 0;
			
			
			try {
				rowsAffected = approvedOutageRepo.cancellationOfRevivalCode(shutdownRequestId);
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: cancellationOfRevivalCode() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer.. cancellationOfRevivalCode()..");
			
			
			
			return rowsAffected;
		}*/







		// Statistics for Approved Outage Table
		// /statsForApprovedOutageTable
		public StatsForApprovedOutageTableDto statsForApprovedOutageTable() {
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer..   statsForApprovedOutageTable()");
			StatsForApprovedOutageTableDto l = null;
			
			try {
				l = approvedOutageRepo.statsForApprovedOutageTableRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: statsForApprovedOutageTable() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer..   statsForApprovedOutageTable()");
			return l;
			
			
			
		}







		
		// Statistics for Approved Revival Table
		// /statsForApprovedRevivalTable
		public StatsForApprovedRevivalTableDto statsForApprovedRevivalTable() {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer..   statsForApprovedRevivalTable()");
			StatsForApprovedRevivalTableDto l = null;
			
			try {
				l = approvedOutageRepo.statsForApprovedRevivalTableRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: statsForApprovedRevivalTable() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer..   statsForApprovedRevivalTable()");
			return l;
			
		}

		//AVK
		/*This service will fetch the total revival requests received from stakeholder
		 * for which code is not issued, consent process is either pending or in progress. 
		 */
		public GetCountPendingTotalRevivalDTO getCountPendingTotalRevival()
		{
			StatsForApprovedRevivalTableDto approvedRevivalCount=null;
			StatsForEmergencyRevivalTableDTO emergencyRevivalCount=null;
			StatsForForcedRevivalTableDTO forcedRevivalCount=null;
			StatsForTrippingRevivalTableDTO trippingRevivalCount=null;
			GetCountPendingTotalRevivalDTO total=new GetCountPendingTotalRevivalDTO();
			
			try
			{
				/*Fetch total pending revival requests, consent pending requests and
				 * revival code executed request counts for approved, emergency, forced
				 * and tripping elements. 
				 */
				approvedRevivalCount=approvedOutageRepo.statsForApprovedRevivalTableRepo();
				emergencyRevivalCount=emergencyOutageRepo.getCountPendingRevivalsRepo();
				forcedRevivalCount=forcedOutageRepo.getForcedRevivalCountRepo();
				trippingRevivalCount=elementTripRepo.getTrippingRevivalCountRepo();
				
				/*Add the corresponding values to display to FE
				 * 
				 */
				if(approvedRevivalCount!=null && emergencyRevivalCount!=null)
				{
					total.setPending_revival_values
					(
							approvedRevivalCount.getPending_revival_values()+
							emergencyRevivalCount.getPending_revival_values()+
							forcedRevivalCount.getPending_revival_values()//+
							//trippingRevivalCount.getPending_revival_values()
					);
					
					total.setConsent_pending_values
					(
							approvedRevivalCount.getConsent_pending_values()+
							emergencyRevivalCount.getConsent_pending_values()+
							forcedRevivalCount.getConsent_pending_values()//+
							//trippingRevivalCount.getConsent_pending_values()
					);
					
					total.setCharging_due
					(
							approvedRevivalCount.getCharging_due()+
							emergencyRevivalCount.getCharging_due()+
							forcedRevivalCount.getCharging_due()//+
							//trippingRevivalCount.getCharging_due()
					);
				}
			}
			catch(Exception e)
			{
				System.out.println("Exception in getCountPendingTotalRevival ...");
				e.printStackTrace();
			}
			
			return total;
		}





		// List of Requested for outage code cancellation
		// /listOfRequestedForOutageCodeCancellation
		public List<ListOfRequestedForOutageCodeCancellationDto> listOfRequestedForOutageCodeCancellation() {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer..   listOfRequestedForOutageCodeCancellation()");
			List<ListOfRequestedForOutageCodeCancellationDto> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.listOfRequestedForOutageCodeCancellationRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: listOfRequestedForOutageCodeCancellation() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer..   listOfRequestedForOutageCodeCancellation()");
			return l;
		}







		// List of Requested for revival code cancellation
		// /listOfRequestedForRevivalCodeCancellation
		public List<ListOfRequestedForRevivalCodeCancellationDto> listOfRequestedForRevivalCodeCancellation() {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer..   listOfRequestedForRevivalCodeCancellation()");
			List<ListOfRequestedForRevivalCodeCancellationDto> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.listOfRequestedForRevivalCodeCancellationRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: listOfRequestedForRevivalCodeCancellation() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer..   listOfRequestedForRevivalCodeCancellation()");
			return l;
			
		}







		// History of cancelled outage request
		// /historyOfCancelledOutageRequest
		public List<HistoryOfCancelledOutageRequestDto> historyOfCancelledOutageRequest() {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer..   historyOfCancelledOutageRequest()");
			List<HistoryOfCancelledOutageRequestDto> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.historyOfCancelledOutageRequestRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: historyOfCancelledOutageRequest() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer..   historyOfCancelledOutageRequest()");
			return l;
		}







		// History of cancelled Revival request
		// /historyOfCancelledRevivalRequest
		public List<HistoryOfCancelledRevivalRequestDto> historyOfCancelledRevivalRequest() {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer..   historyOfCancelledRevivalRequest()");
			List<HistoryOfCancelledRevivalRequestDto> l = new ArrayList<>();
			
			try {
				l = approvedOutageRepo.historyOfCancelledRevivalRequestRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: historyOfCancelledRevivalRequest() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer..   historyOfCancelledRevivalRequest()");
			return l;
		}







		// View received requests and all functionalities
		// /viewReceivedRequestsAndAllFunctionalities
		public List<ViewReceivedRequestsAndAllFunctionalitiesDto> viewReceivedRequestsAndAllFunctionalities() {
			// TODO Auto-generated method stub
			
			//System.out.println("Entered Service layer..   viewReceivedRequestsAndAllFunctionalities()");
			List<ViewReceivedRequestsAndAllFunctionalitiesDto> l = new LinkedList<>();
			
			try {
				l = approvedOutageRepo.viewReceivedRequestsAndAllFunctionalitiesRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: viewReceivedRequestsAndAllFunctionalities() ");
				e.printStackTrace();
				
			}
			//System.out.println("Exited Service layer..   viewReceivedRequestsAndAllFunctionalities()");
			return l;
		}







		// View requested outage and revival consents
		// /viewRequestedOutageAndRevivalConsents
		public List<ViewRequestedOutageAndRevivalConsentsDto> viewRequestedOutageAndRevivalConsents() {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer..   viewRequestedOutageAndRevivalConsents()");
			List<ViewRequestedOutageAndRevivalConsentsDto> l = new LinkedList<>();
			
			try {
				l = approvedOutageRepo.viewRequestedOutageAndRevivalConsentsRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: viewRequestedOutageAndRevivalConsents() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer..   viewRequestedOutageAndRevivalConsents()");
			return l;
		}


		
		
		
		
		
		
		

		// part of websocket 
		public List<NotificationDto> notificationService(String username){
			
			//System.out.println("Entered Service layer..   notificationService()");
			List<NotificationDto> l = new LinkedList<>();
			List<Integer> shutdownRequestIdList = new ArrayList<>();
			int notifyStatus = -1;
			
			
			
			
			// cover try start
			try {
				
				
				
				

				try {
					l = approvedOutageRepo.notificationServiceRepo(username);
					
					// ************************ notification updation *****************************
					
					// List of tempMessages
					for(int i=0 ; i<l.size() ; i++) {
//						notifyStatus = approvedOutageRepo.notificationUpdateServiceRepo(l.get(i).getNotification_message());
//						System.out.println("operator message  = "+l.get(i).getNotification_message());
//						System.out.println("notify update Status = "+notifyStatus);
						notifyStatus = approvedOutageRepo.notificationUpdateServiceRepo(l.get(i).getNotification_message());
						System.out.println("operator message  = "+l.get(i).getNotification_message());
						System.out.println("notify update Status = "+notifyStatus);
					}
					

					
					// ****************************************************************************
					
				} catch (Exception e) {
					// TODO: handle exception
					System.out.println("Exception occured at Service Layer _______: notificationService() ");
					e.printStackTrace();
					
				}
				
				
				
				

//				// approved outage request start
//				
//				try {
//					shutdownRequestIdList = approvedOutageRepo.approvedOutageRequestNotificationRepo();
//					
//					// ************************ notification updation *****************************
//					
//					// Setting notification messages
//					if( shutdownRequestIdList != null || shutdownRequestIdList.size()>0 ) {
////						NotificationDto notify = new Notifi
//						for(int i=0 ; i<shutdownRequestIdList.size() ; i++) {
//							System.out.println("extracted shutdownRequestId = "+shutdownRequestIdList.get(i));
//							String tempString = "New ApprovedOutage Request Received : [ "+shutdownRequestIdList.get(i)+" ]";
//							l.add(tempString);
////							notifyStatus = approvedOutageRepo.notificationUpdateServiceRepo(l.get(i).getNotification_message());
//							System.out.println("new Notification added to list =============> "+tempString);
//						}
//						
//					}
//
//					
//
//					
//					// ****************************************************************************
//					
//				} catch (Exception e) {
//					// TODO: handle exception
//					System.out.println("Exception occured at Service Layer _______: notificationService() , WHILE notifying about approved outage request ");
//					e.printStackTrace();
//					
//				}
//				
//				
//				// approved outage request end
//				
//				
				
				
				
				
				
				
				
				
				
				
				
				
				
				
				
				
			} // cover try  ends
			catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception Occured at Service layer :  notificationService() , General Exception (Something went wrong ...) ");
				e.printStackTrace();
				
			}
			
			
			

			//System.out.println("Exited Service layer..   notificationService()");
			return l;
		}







		// Consolidated_revival_requests_view
		// /consolidatedRevivalRequestsView
		public List<ConsolidatedRevivalRequestsViewDto> consolidatedRevivalRequestsView() {
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer..   consolidatedRevivalRequestsView()");
			List<ConsolidatedRevivalRequestsViewDto> l = new LinkedList<>();
			
			try {
				l = approvedOutageRepo.consolidatedRevivalRequestsViewRepo();
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______: consolidatedRevivalRequestsView() ");
				e.printStackTrace();
				
			}
			System.out.println("Exited Service layer..   consolidatedRevivalRequestsView()");
			return l;
			
			
			
			
		}







		// Issued Outage Codes To Push Data to Oracle
		// /issuedOutageCodesForPushToOracle
		public List<IssuedOutageCodesForPushToOracleOutputDto> issuedOutageCodesForPushToOracle(String username) {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer.. :  /issuedOutageCodesForPushToOracle ");
			List<IssuedOutageCodesForPushToOracleOutputDto> l = new LinkedList<>();
			try {							
				l = approvedOutageRepo.issuedOutageCodesForPushToOracleRepo(username);
			
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer .. :  /issuedOutageCodesForPushToOracle ");
				e.printStackTrace();
			}
			System.out.println("Exited Service layer.. :  /issuedOutageCodesForPushToOracle ");
			
			return l;
		}







		// /multipleOutageExecutionOpr  Outage
		public boolean multipleOutageExecutionOpr(MultipleExecutionDto multipleExecutionDto, String username) {
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer.. :  /multipleOutageExecutionOpr ");
			List<ExecutionTime> lr = multipleExecutionDto.getLr();
			int totalRowsUpdated = 0;
			try {
							
				for(ExecutionTime executionTime : lr) {
					System.out.println("Starting updation execution time for : requestID = "+executionTime.getRequestId()+" and executionTime = "+executionTime.getInputExecutionTime());
					LocalDateTime inputExecutionTimeSer = executionTime.getInputExecutionTime();
					Integer requestIdSer = executionTime.getRequestId();
					ReviewAndUpdateOutageExecutionTimeDto reviewAndUpdateOutageExecutionTimeDto = new ReviewAndUpdateOutageExecutionTimeDto();
					reviewAndUpdateOutageExecutionTimeDto.setShutdownRequestId(requestIdSer);
					reviewAndUpdateOutageExecutionTimeDto.setCbOutageCodeExecutionTime(inputExecutionTimeSer);
					int rowsAffected = 0;
					try {
//						 rowsAffected = approvedOutageRepo.multipleOutageExecutionOprRepo(
//								inputExecutionTimeSer,requestIdSer);
						rowsAffected  = reviewAndUpdateOutageExecutionTime(reviewAndUpdateOutageExecutionTimeDto,username);
					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("Exception occured while updating execution time for requestId = "+requestIdSer+" and outage execution time = "+inputExecutionTimeSer);
						e.printStackTrace();
					}

					System.out.println("RowsAffected = "+rowsAffected+",  successfully updated execution time for input : requestID = "+executionTime.getRequestId()+" and executionTime = "+executionTime.getInputExecutionTime());
					totalRowsUpdated += rowsAffected;
				}
							
//				rowsAffected = approvedOutageRequestsRepository.multipleExecutionRepo();
						
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______.. : /multipleOutageExecutionOpr ");
				e.printStackTrace();


			}
						
						
			System.out.println("Exited Service layer.. :  /multipleOutageExecutionOpr ");
			if(totalRowsUpdated >0) {
				System.out.println("multiple rows updated......  in /multipleOutageExecutionOpr, totalRowsUpdated = "+totalRowsUpdated);
				return true;
			}else {
				System.out.println("NO rows updated...... in /multipleOutageExecutionOpr");
				return false;
			}
			
			
			
			
		}







		// Operator
		// /multipleExecutionRevivalOpr    Revival
		public boolean multipleExecutionRevivalOpr(MultipleExecutionRevivalDto multipleExecutionRevivalDto,
				String username) {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer.. :  /multipleExecutionRevivalOpr ");
			List<ExecutionTimeRevival> lr = multipleExecutionRevivalDto.getLr();
			int totalRowsUpdated = 0;
			try {
				
				for(ExecutionTimeRevival executionTimeRevival : lr) {
					
					System.out.println("Starting updation revival execution time for : requestID = "+executionTimeRevival.getRequestId()+" and revival executionTime = "+executionTimeRevival.getInputRevivalExecutionTime());
					
					LocalDateTime inputRevivalExecutionTimeSer = executionTimeRevival.getInputRevivalExecutionTime();
					Integer requestIdSer = executionTimeRevival.getRequestId();
					
					ReviewAndUpdateRevivalExecutionTimeDto reviewAndUpdateRevivalExecutionTimeDto = new ReviewAndUpdateRevivalExecutionTimeDto();
					reviewAndUpdateRevivalExecutionTimeDto.setShutdownRequestId(requestIdSer);
					reviewAndUpdateRevivalExecutionTimeDto.setCbRevivalCodeExecutionTime(inputRevivalExecutionTimeSer);
					
					int rowsAffected = 0;
					try {
//						 rowsAffected = approvedOutageRepo.multipleExecutionRevivalRepo(
//								inputRevivalExecutionTimeSer,requestIdSer);
						
						rowsAffected  = reviewAndUpdateRevivalExecutionTime(reviewAndUpdateRevivalExecutionTimeDto,username);
						
					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("Exception occured while updating revival execution time for requestId = "+requestIdSer+" and revival execution time = "+inputRevivalExecutionTimeSer);
						e.printStackTrace();
						
					}

					System.out.println("RowsAffected = "+rowsAffected+",  successfully updated revival execution time for : requestID = "+executionTimeRevival.getRequestId()+" and executionTime = "+executionTimeRevival.getInputRevivalExecutionTime());
					totalRowsUpdated += rowsAffected;
				}
				

			
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer _______.. : /multipleExecutionRevivalOpr ");
				e.printStackTrace();


			}
			System.out.println("Exited Service layer.. :  /multipleExecutionRevivalOpr ");
			if(totalRowsUpdated >0) {
				System.out.println("multiple rows updated......  in /multipleExecutionRevivalOpr, totalRowsUpdated = "+totalRowsUpdated);
				return true;
			}else {
				System.out.println("NO rows updated...... in /multipleExecutionRevivalOpr");
				return false;
			}
			
			
			
		}







		// 15.1 - View Issued Codes
		// /viewIssuedCodes
		public List<IssuedOutageCodesResponseDto> viewIssuedCodes(String username) {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer.. :  /viewIssuedCodes ");
			List<IssuedOutageCodesResponseDto> l = new LinkedList<>();
			try {							
				l = approvedOutageRepo.issuedOutageCodesRepo();
			
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer .. :  /viewIssuedCodes ");
				e.printStackTrace();
			}
			System.out.println("Exited Service layer.. :  /viewIssuedCodes ");
			
			return l;
		}







		//		/viewIssuedViolationCode
		public List<ViewIssuedViolationCodeDto> viewIssuedViolationCode() {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer.. :  /viewIssuedViolationCode ");
			List<ViewIssuedViolationCodeDto> l = new LinkedList<>();
			try {							
				l = approvedOutageRepo.viewIssuedViolationCodeRepo();
			
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured at Service Layer .. :  /viewIssuedViolationCode ");
				e.printStackTrace();
			}
			System.out.println("Exited Service layer.. :  /viewIssuedViolationCode ");
			
			return l;
		}







		
		
		
		// get all approved outages of two particular dates
		// /viewBetweenDates		
		public List<ViewBetweenDatesDto> viewBetweenDates(LocalDate firstInputDate, LocalDate secondInputDate)throws 
											NoSuchElementException, Exception{
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer ........ /viewBetweenDates");
			System.out.println("firstInputDate = "+firstInputDate+"     "+"secondInputDate = "+secondInputDate);
			List<ViewBetweenDatesDto> resList = new ArrayList<>();
			try {
				
				resList = approvedOutageRepo.viewBetweenDatesRepo(firstInputDate,secondInputDate);
				
				if(resList.size()==0) {
					System.out.println("Exception Occured at Service layer .....   /viewBetweenDates ");
					System.out.println("No Records found for the given Criteria. (Empty List Returned)");
					//throw new NoSuchElementException("No Records found for the given Criteria.");
				}
				
				
			} 
			catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception Occured at Service layer .....   /viewBetweenDates ");
				e.printStackTrace();
				//throw new Exception();
			}
			
			
			
			
			return resList;
		}







		//17.1 get all approved outages (all dates full postgres)
		// /getAllApprovedOutages
		public List<ViewBetweenDatesDto> getAllApprovedOutages() throws 
																 NoSuchElementException, Exception{
			
			
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer ........ /getAllApprovedOutages");
			List<ViewBetweenDatesDto> resList = new ArrayList<>();
			try {
				
				resList = approvedOutageRepo.getAllApprovedOutagesRepo();
				
				if(resList.size()==0) {
					System.out.println("Exception Occured at Service layer .....   /getAllApprovedOutages ");
					System.out.println("No Records found for the given Criteria. (Empty List Returned)");
					//throw new NoSuchElementException("No Records found for the given Criteria.");
				}
				
				
			} 
			catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception Occured at Service layer .....   /getAllApprovedOutages ");
				e.printStackTrace();
				throw new Exception();
			}
			
			
			
			
			return resList;
		}







		//18.1 get files uploaded while issuing code(Outage/Revival)
		// /getIssuedCodeFile
		public byte[] getIssuedCodeFile(int shutdownRequestId, int outageType) throws 
		 										NoSuchElementException, Exception {
			
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer ........ /getIssuedCodeFile");
			byte[] byteArray = null;
			try {
				
				byteArray = approvedOutageRepo.getIssuedCodeFileRepo(shutdownRequestId,outageType);
				
				if(byteArray.length==0) {
					System.out.println("Exception Occured at Service layer .....   /getIssuedCodeFile ");
					System.out.println("No Records found for the given Criteria. (Empty List Returned)");
					throw new NoSuchElementException("No Records found for the given Criteria.");
				}
				
				
			} 
			catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception Occured at Service layer .....   /getIssuedCodeFile ");
				e.printStackTrace();
				throw new Exception();
			}
			
			
			
			
			return byteArray;
		}







		
		
		
		
		
		
		
		
		
		//18.2 Extracting outage and revival files for consent
		// /getConsentFile
		public byte[] getConsentFile(int shutdownRequestId, int chatId) throws 
																NoSuchElementException, Exception {
			
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer ........ /getConsentFile");
			byte[] byteArray = null;
			try {
				
				byteArray = approvedOutageRepo.getConsentFileRepo(shutdownRequestId,chatId);
				
				if(byteArray.length==0) {
					System.out.println("Exception Occured at Service layer .....   /getConsentFile ");
					System.out.println("No Records found for the given Criteria. (Empty List Returned)");
					throw new NoSuchElementException("No Records found for the given Criteria.");
				}
				
				
			} 
			catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception Occured at Service layer .....   /getConsentFile ");
				e.printStackTrace();
				throw new Exception();
			}
			
			
			
			
			return byteArray;
			
			
		}







		//19.1 get all issued codes between two particular dates
		// /viewBetweenDatesInIssuedCodes
		public List<IssuedOutageCodesResponseDto> viewBetweenDatesInIssuedCodes(LocalDate firstInputDate,
				LocalDate secondInputDate) throws NoSuchElementException, Exception{
			
			// TODO Auto-generated method stub
			
			System.out.println("Entered Service layer ........ /viewBetweenDatesInIssuedCodes");
			System.out.println("firstInputDate = "+firstInputDate+"     "+"secondInputDate = "+secondInputDate);
			List<IssuedOutageCodesResponseDto> resList = new ArrayList<>();
			try {
				
				resList = approvedOutageRepo.viewBetweenDatesInIssuedCodesRepo(firstInputDate,secondInputDate);
				
				if(resList.size()==0) {
					System.out.println("Exception Occured at Service layer .....   /viewBetweenDatesInIssuedCodes ");
					System.out.println("No Records found for the given Criteria. (Empty List Returned)");
					throw new NoSuchElementException("No Records found for the given time period.");
				}
				
				
			} 
			catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception Occured at Service layer .....   /viewBetweenDatesInIssuedCodes ");
				e.printStackTrace();
				throw new Exception();
			}
			
			
			
			
			return resList;
		}







		// view all the cancelled codes
		// /viewAllCancelledCodes
		public List<ViewAllCancelledCodesDto> viewAllCancelledCodes()throws NoSuchElementException, Exception {
			// TODO Auto-generated method stub
			
						System.out.println("Entered Service layer ........ /viewAllCancelledCodes");
						
						List<ViewAllCancelledCodesDto> resList = new ArrayList<>();
						try {
							
							resList = approvedOutageRepo.viewAllCancelledCodesRepo();
							
							if(resList.size()==0) {
								System.out.println("Exception Occured at Service layer .....   /viewAllCancelledCodes ");
								System.out.println("No Records found for the given Criteria. (Empty List Returned)");
								throw new NoSuchElementException("No Records found for the given time period.");
							}
							
							
						} 
						catch (Exception e) {
							// TODO: handle exception
							System.out.println("Exception Occured at Service layer .....   /viewAllCancelledCodes ");
							e.printStackTrace();
							throw new Exception();
						}
						
						
						
						
						return resList;
			
		}







		// show All ISSUED CODES
		// /showAllIssuedCodes
		public List<ShowAllIssuedCodesDto> showAllIssuedCodes()throws NoSuchElementException, Exception {
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer ........ /showAllIssuedCodes");
			
			List<ShowAllIssuedCodesDto> resList = new ArrayList<>();
			try {
				
				resList = approvedOutageRepo.showAllIssuedCodesRepo();
				
				if(resList == null || resList.size()==0) {
					System.out.println("Exception Occured at Service layer .....   /showAllIssuedCodes ");
					System.out.println("No Records found for the given Criteria. (Empty List Returned)");
					throw new NoSuchElementException("No Records found for the given time period.");
				}
				
				
			} 
			catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception Occured at Service layer .....   /showAllIssuedCodes ");
				e.printStackTrace();
				throw new Exception();
			}
			
			
			
			return resList;
			
			
			
		}







		// cancel outage code suomoto
		// /cancelOutageCodeSuomoto
		public int cancelOutageCodeSuomoto(int shutdownRequestId) throws Exception{
			// TODO Auto-generated method stub
			System.out.println("Entered Service layer ........ /cancelOutageCodeSuomoto");
			
			int rowsAffected = -1;
			try {
				
				rowsAffected = approvedOutageRepo.cancelOutageCodeSuomotoRepo(shutdownRequestId);
					
			} 
			catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception Occured at Service layer .....   /cancelOutageCodeSuomoto ");
				e.printStackTrace();
				throw new Exception();
			}
			
			
			
			return rowsAffected;
		}
		
		//service method for approved vs availed histogram(RM)
		
		public List<ApprovedOutageHistogramDTO> getHistogramData(int monthNumber, List<String> requestingAgencies) {
		    if (monthNumber < 1 || monthNumber > 12) {
		        throw new IllegalArgumentException("Month number must be between 1 and 12.");
		    }
		    if (requestingAgencies == null || requestingAgencies.isEmpty()) {
		        throw new IllegalArgumentException("At least one requesting agency must be provided.");
		    }

		    
		    List<Object[]> rawData = approvedOutageRepo.getHistogramDataByMonth(monthNumber, requestingAgencies);
		    List<ApprovedOutageHistogramDTO> histogramList = new ArrayList<>();

		    for (Object[] row : rawData) {
		        String month = (String) row[0];
		        String utility = String.valueOf(row[1]); 
		        Long approvedOutages = row[2] != null ? ((Number) row[2]).longValue() : 0L;
		        Long actualAvailed = row[3] != null ? ((Number) row[3]).longValue() : 0L;

		        histogramList.add(new ApprovedOutageHistogramDTO(
		                month != null ? month.trim() : "",
		                utility,
		                approvedOutages,
		                actualAvailed
		        ));
		    }

		    return histogramList;
		}


		
		//service method for monthly code distribution(RM)
		public List<MonthlyCodeDistributionDTO> getMonthlyCodeDistribution(int monthNumber) {
		    List<MonthlyCodeDistributionDTO> result = new ArrayList<>();
		    try {
		        List<Object[]> rawResults = approvedOutageRepo.fetchMonthlyCodeDistribution(monthNumber);
		        for (Object[] row : rawResults) {
		            String codeType = (String) row[0];
		            Long total = ((Number) row[1]).longValue();
		            result.add(new MonthlyCodeDistributionDTO(codeType, total));
		        }
		    } catch (Exception e) {
		        e.printStackTrace();
		    }
		    return result;
		}

//service method for approved vs actual duration report(RM)
		public List<Map<String, Object>> getApprovedVsActualDelay(
		        String fromDate,
		        String toDate,
		        List<String> elementTypes,
		        List<String> requesterIds
		) {
		    if (fromDate == null || toDate == null || elementTypes == null || requesterIds == null) {
		        throw new IllegalArgumentException("Missing required parameters");
		    }

		    return approvedOutageRepo.findDelayedOutages(
		            fromDate,
		            toDate,
		            elementTypes,
		            requesterIds
		    );
		}

//service method for daily shiftwise report for transmission elements.
		public List<Map<String, Object>> getOutageReportByShift(LocalDate startDate, LocalDate endDate, String shift) {
		    List<Map<String, Object>> allResults = new ArrayList<>();

		    // These must match exactly with DataTable columns in the frontend
		    List<String> expectedKeys = Arrays.asList(
		        "VOLTAGE_LEVEL",
		        "OUT_DATE_TIME",
		        "REVIVED_DATE_TIME",
		        "TYPE",
		        "SHUT_DOWN_TYPE_NAME",
		        "SHUTDOWN_TAG",
		        "ELEMENTNAME",
		        "REASON",
		        "OWNERS"
		    );

		    try {
		        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

		        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
		            String startTime;
		            String endTime;

		            switch (shift) {
		                case "MORNING":
		                    startTime = date.atTime(8, 0).format(formatter);
		                    endTime = date.atTime(14, 30).format(formatter);
		                    break;
		                case "EVENING":
		                    startTime = date.atTime(14, 30).format(formatter);
		                    endTime = date.atTime(21, 0).format(formatter);
		                    break;
		                case "NIGHT":
		                    startTime = date.atTime(21, 0).format(formatter);
		                    endTime = date.plusDays(1).atTime(8, 0).format(formatter);
		                    break;
		                default:
		                    throw new IllegalArgumentException("Invalid shift: " + shift);
		            }

		            List<Map<String, Object>> combined = new ArrayList<>();
		            combined.addAll(emergencyOracleRepo.fetchBayOutages(startTime, endTime));
		            combined.addAll(emergencyOracleRepo.fetchACTLOutages(startTime, endTime));
		            combined.addAll(emergencyOracleRepo.fetchBusOutages(startTime, endTime));
		            combined.addAll(emergencyOracleRepo.fetchBusReactorOutages(startTime, endTime));
		            combined.addAll(emergencyOracleRepo.fetchFSCOutages(startTime, endTime));
		            combined.addAll(emergencyOracleRepo.fetchHVDCPoleOutages(startTime, endTime));
		            combined.addAll(emergencyOracleRepo.fetchHVDCLineOutages(startTime, endTime));
		            combined.addAll(emergencyOracleRepo.fetchLineReactorOutages(startTime, endTime));
		            combined.addAll(emergencyOracleRepo.fetchTCSCOutages(startTime, endTime));
		            combined.addAll(emergencyOracleRepo.fetchTransformerOutages(startTime, endTime));

		            for (Map<String, Object> row : combined) {
		                Map<String, Object> normalizedRow = new LinkedHashMap<>();
		                for (String key : expectedKeys) {
		                    Object value = row.getOrDefault(key, null);

		                    // If it's a String and just empty or whitespace, convert to null
		                    if (value instanceof String && ((String) value).trim().isEmpty()) {
		                        normalizedRow.put(key, null);
		                    } else {
		                        normalizedRow.put(key, value);
		                    }
		                }
		                allResults.add(normalizedRow);
		            }
		        }

		    } catch (Exception e) {
		        throw new RuntimeException("Error in service: " + e.getMessage(), e);
		    }

		    return allResults;
		}

//service method for daily shift wise report for generating elements(RM)
		public List<CustomReportsGenUnitResultDto> getOutageReportByShiftGeneeratingElements(LocalDate startDate, LocalDate endDate, String shift) {
		    List<CustomReportsGenUnitResultDto> allResults = new ArrayList<>();

		    try {
		        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

		        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
		            String startTime;
		            String endTime;

		            switch (shift) {
		                case "MORNING":
		                    startTime = date.atTime(8, 0).format(formatter);
		                    endTime = date.atTime(14, 30).format(formatter);
		                    break;
		                case "EVENING":
		                    startTime = date.atTime(14, 30).format(formatter);
		                    endTime = date.atTime(21, 0).format(formatter);
		                    break;
		                case "NIGHT":
		                    startTime = date.atTime(21, 0).format(formatter);
		                    endTime = date.plusDays(1).atTime(8, 0).format(formatter);
		                    break;
		                default:
		                    throw new IllegalArgumentException("Invalid shift: " + shift);
		            }

		            // Fetch from repository
		            List<CustomReportsGenUnitResultDto> combined = emergencyOracleRepo.fetchgeneratingElementOutages(startTime, endTime);

		            // Directly add all fetched DTOs
		            allResults.addAll(combined);
		        }

		    } catch (Exception e) {
		        throw new RuntimeException("Error in service: " + e.getMessage(), e);
		    }

		    return allResults;
		}

		
		//service method for element availability report(RM)
		public List<Map<String, Object>> getElementAvailabilityReport(
		        LocalDateTime startDate,
		        LocalDateTime endDate,
		        List<String> elementType,
		        //String elementId,
		        List<String> requesterIds
		) {
		    try {
		        // Optional validation
		        if (startDate == null || endDate == null || requesterIds == null || elementType == null) {
		            throw new IllegalArgumentException("Start date, end date, element name, and element type must not be null.");
		        }

		        // Convert LocalDateTime to Timestamp
		        Timestamp startTimestamp = Timestamp.valueOf(startDate);
		        Timestamp endTimestamp = Timestamp.valueOf(endDate);

		        // Call repository to get raw availability data
		        List<Map<String, Object>> reportList = approvedOutageRepo.getElementAvailabilityReport(
		                startTimestamp, endTimestamp, elementType, requesterIds
		        );

		        List<Map<String, Object>> finalReportList = new ArrayList<>();

		        for (Map<String, Object> record : reportList) {
		            // Create a modifiable map from the result
		            Map<String, Object> modifiableRecord = new HashMap<>(record);

		            // Extract element ID and type
		            Integer recElementId = modifiableRecord.get("element_id") instanceof Number
		                    ? ((Number) modifiableRecord.get("element_id")).intValue()
		                    : null;
		            String recElementType = modifiableRecord.get("element_type") != null
		                    ? modifiableRecord.get("element_type").toString()
		                    : null;

		            // Fetch and add associated owners
		            if (recElementId != null && recElementType != null) {
		                try {
		                    List<FetchOwnersForcedEmergencyDTO> dtoOwnerList =
		                            emergencyOracleService.fetchOwnersForcedEmergencyElement(
		                                    recElementId, recElementType
		                            );

		                    List<String> owners = dtoOwnerList.stream()
		                            .map(FetchOwnersForcedEmergencyDTO::getOwner_name)
		                            .distinct()
		                            .collect(Collectors.toList());

		                    modifiableRecord.put("associated_owners", owners);
		                } catch (Exception e) {
		                    modifiableRecord.put("associated_owners", List.of("Error fetching owners"));
		                }
		            } else {
		                modifiableRecord.put("associated_owners", List.of("Invalid ID/Type"));
		            }

		            finalReportList.add(modifiableRecord);
		        }

		        return finalReportList;

		    } catch (IllegalArgumentException e) {
		        throw e;

		    } catch (Exception e) {
		        throw new RuntimeException("Error occurred while generating element availability report: " + e.getMessage(), e);
		    }
		}
		
		//Service method for regional summary report(RM)
		public RegionalSummaryReportDto fetchRegionalSummaryReport(String targetDatetime) {
	        // Delegate the responsibility to the repository
	        return forcedOracleRepo.getRegionalSummary(targetDatetime);
	    }
		
		//service method for regional summary report details(RM)
		public List<RegionalSummaryReportDetailsDto> fetchRegionalSummaryReportDetails(String targetDatetime) {
	        // Delegate the responsibility to the repository
	        return forcedOracleRepo.getRegionalSummaryDetails(targetDatetime);
	    }
		
		

	



		
		
			
			
		






		






	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
