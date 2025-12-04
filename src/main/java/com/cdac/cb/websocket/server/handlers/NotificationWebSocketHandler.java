package com.cdac.cb.websocket.server.handlers;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.cdac.cb.controller.postgres.ApprovedOutageController;
import com.cdac.cb.dto.postgres.NotificationDto;
import com.cdac.cb.dto.postgres.ViewReceivedRequestsAndAllFunctionalitiesDto;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.service.postgres.ApprovedOutageService;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
//@EnableScheduling
public class NotificationWebSocketHandler extends TextWebSocketHandler {

//	@Autowired
//	JwtUtil jwtUtil;
//
//	@Autowired
//	private ApprovedOutageController approvedOutageController;
//
//	@Autowired
//	private ApprovedOutageService approvedOutageService;
//
//	private final ObjectMapper objectMapper = new ObjectMapper();
//
//	private final List<WebSocketSession> sessions = new CopyOnWriteArrayList<>();

//	@Override
////	@Scheduled(fixedDelay = 3000)
//	public synchronized  void afterConnectionEstablished(WebSocketSession session) throws Exception {
//		
//		while(true) {
//			
//			// *******************Testing*******************
//			
////			System.out.println("-------INTO THE afterConnectionEstablished ...");
//			List<NotificationDto> responseList = null;
//			String username = null;
//
//				try {
//
//					// ***********************Extracting username*********************
//					String jwtTokenFromSession = approvedOutageController.jwtToken;
////					System.out.println("jwtTokenFromSession : " + jwtTokenFromSession);
//					username = jwtUtil.getUsernameFromToken(jwtTokenFromSession);
////					System.out.println("UserName = " + username);
//
//					// *************************************************************
//
//					if (jwtTokenFromSession != null && username != null) {
//
//						try {
//
////							System.out.println("username : " + username);
//							responseList = approvedOutageService.notificationService(username);
//							if (responseList.size() > 0) {
//
////								System.out.println("notification message: " + responseList.get(0).getOperator_message());
////								System.out.println("New Notification found ... ");
//								log.info("[ {} ] New Notification found  : -- : first Message of notification  :  [ {} ] ",
//										username, responseList.get(0).getNotification_message());
//
//							} else {
////								System.out.println("No new notification found ... ");
//								log.info(
//										"[ {} ] NO Notification found  : -- : responseList.size() (response from Notification service)  :  [ {} ] ",
//										username, responseList.size());
//							}
//
//						} catch (Exception e) {
//							e.printStackTrace();
////							System.out.println("exception occured at notification (websocket)");
//							log.info(
//									"[ {} ] EXCEPTION OCCURED AT NOTIFICATION WEBSOCKET  : SchedulerConfig.java while extracting responseList from service : -- : Stacktrace :  [ {} ] ",
//									username, e);
//
//						}
//
//						// Sending notification
//						TextMessage message = new TextMessage(objectMapper.writeValueAsString(responseList));
//						session.sendMessage(message);
//						Thread.sleep(1000);
//					}
//					sessions.add(session);
//				} catch (Exception e) {
//					System.out.println("exception occured at notification (websocket)");
//					e.printStackTrace();
//
//					
//					
//					
//
//				}
//			
//			System.out.println("sleeping 3 seconds....");
//			Thread.sleep(5000);
//		}
//		
//
//			
//			
//			
//			
//			
//		}
	
	// new impl ======================================================================
	
	
	
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private ApprovedOutageService approvedOutageService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final List<WebSocketSession> sessions = new CopyOnWriteArrayList<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
	
	
	
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
    	
    	
        String jwtToken = null;  
        String query = session.getUri().getQuery();
        if (query != null && query.startsWith("token=")) {
        	jwtToken = query.substring("token=".length());
        }
        if (jwtToken == null ) {
        	System.out.println("JWT token missing. Closing session: " + session.getId());
            session.close();
            return;
        }
        try {
            String username = jwtUtil.getUsernameFromToken(jwtToken);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (!jwtUtil.validateToken(jwtToken, userDetails)) {
                System.out.println("Invalid JWT token. Closing session: " + session.getId());
                session.close();
                return;
            }
            sessions.add(session);
            System.out.println("New session established: " + session.getId());
//            username = jwtUtil.getUsernameFromToken(jwtToken);
//            System.out.println("Extracted UserName from Token = "+username);
            scheduler.scheduleAtFixedRate(() -> sendUpdates(session), 0, 5, TimeUnit.SECONDS);
        } catch (Exception e) {
            System.out.println("Error validating token: " + e.getMessage());
            session.close();
        }
    	
	
    	
    	
    } // afterConnectionEstablished end
    
    
    
	
	
	
	
    private String extractJwtToken(WebSocketSession session) {
        List<String> tokenHeaders = session.getHandshakeHeaders().get("Authorization");
        return (tokenHeaders != null && !tokenHeaders.isEmpty()) ? tokenHeaders.get(0).replace("Bearer ", "") : null;
    }
	
	
	
	
    private void sendUpdates(WebSocketSession session) {
    	
        String jwtToken = null;  
        String username = null;
        String query = session.getUri().getQuery();
        if (query != null && query.startsWith("token=")) {
        	jwtToken = query.substring("token=".length());
        }
        if (jwtToken != null ) {
//        	System.out.println("JWT token " + jwtToken);
        	username = jwtUtil.getUsernameFromToken(jwtToken);
        	
        }
    	
        try {
            if (session.isOpen()) {
                List<NotificationDto> data = approvedOutageService.notificationService(username);
                if(data.size()>0) {
                    session.sendMessage(new TextMessage(objectMapper.writeValueAsString(data)));
//                    System.out.println("Notification sent to session: " + session.getId()+" For USERNAME = "+username+" , FIRST MESSAGE = "+ data.get(0).getNotification_message());
                    System.out.println("Notification sent to session: " + session.getId()+" For USERNAME = "+username+" , FIRST MESSAGE = "+ data.get(0).getNotification_message()+" , notification ID = "+data.get(0).getNotification_id());
                }/*else {
                	System.out.println("NO NEW Notification for session id : " + session.getId());
                }*/
                	

            }
        } catch (Exception e) {
            System.out.println("Error while sending message to session: " + session.getId());
            e.printStackTrace();
        }
    }
	
	
	
	
	
	
	
	
	
    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) throws Exception {
        sessions.remove(session);
        System.out.println("Session closed: " + session.getId());
    }
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	}

