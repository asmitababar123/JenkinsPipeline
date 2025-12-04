package com.cdac.cb.websocket.server.handlers;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.cdac.cb.controller.postgres.ApprovedOutageController;
import com.cdac.cb.dto.postgres.ViewReceivedRequestsAndAllFunctionalitiesDto;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.service.postgres.ApprovedOutageService;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ViewReceivedRequestsAndAllFunctionalitiesWHandler extends TextWebSocketHandler{
	
	
	
//	@Autowired
//	JwtUtil jwtUtil;
//	
//	@Autowired
//	ApprovedOutageService approvedOutageService;
//	
//	@Autowired
//	private ApprovedOutageController approvedOutageController;
//	
//
//	private final ObjectMapper objectMapper = new ObjectMapper();
////	@Autowired
////	private ObjectMapper objectMapper;
//
//	private final List<WebSocketSession> sessions = new CopyOnWriteArrayList<>();
//	
//	
//	@Override
//	public synchronized  void afterConnectionEstablished(WebSocketSession session) throws Exception {
//		
//		
//        sessions.add(session);
//        System.out.println("New WebSocket session established: " + session.getId());
//		
//		while(true) {
//			
//			List<ViewReceivedRequestsAndAllFunctionalitiesDto> list = null;
//			
//			
//			
//			try {
//				// ***********************Extracting username*********************
//				String jwtTokenFromSession = approvedOutageController.jwtToken;
////				System.out.println("jwtTokenFromSession : " + jwtTokenFromSession);
////				username = jwtUtil.getUsernameFromToken(jwtTokenFromSession);
////				System.out.println("UserName = " + username);
//
//				// *************************************************************
//				
//				
//				
//				if (jwtTokenFromSession != null) {
//					
//					
//					try {
//						
//						list  = approvedOutageService.viewReceivedRequestsAndAllFunctionalities();
//						if (list.size() > 0) {
//							
//							System.out.println("WEB-SOCKET CALLED  and data fetched....... /viewReceivedRequestsAndAllFunctionalities ");
//
//
//						} else {
//							System.out.println("WEB-SOCKET CALLED  BUT NO DATA fetched....... /viewReceivedRequestsAndAllFunctionalities ");
//
//						}
//						
//					} catch (Exception e) {
//						// TODO: handle exception
//						System.out.println("Exception occured while calling /viewReceivedRequestsAndAllFunctionalities from websocket");
//						e.printStackTrace();
//					}
//					
//					
//					if (session.isOpen()) {
//						try {
//							System.out.println("creating message .... ");
//							TextMessage message = new TextMessage(objectMapper.writeValueAsString(list));
//							System.out.println("message = "+message.toString());
//							session.sendMessage(message);
//						} catch (Exception e) {
//							// TODO: handle exception
//							System.out.println("exception occured while creating message ... ");
//							e.printStackTrace();
//						}
//
//						
//					} else {
//						
//                        System.out.println("Session is closed: " + session.getId());
//                        break; // Exit the loop if the session is closed
//						
//						
//					}
//
//					Thread.sleep(1000);
//					
//					
//					
//					
//					
//				} //if
////				sessions.add(session);
//				
//				
//			} catch (Exception e) {
//				// TODO: handle exception
//				
//				System.out.println("Exception occured while extracting jwtToken ..... ");
//				e.printStackTrace();
//			}
//
//			
//			
//			
//			
//			
//			
//			
//			
//			
//			
//			
//			System.out.println("sleeping 5 seconds....");
//			Thread.sleep(5000);	
//		} // while end
//		
//		
//	}
//	
//	
//	
//	
//	
//	
//	
//	
//	
//	
//	
//    @Override
//    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) throws Exception {
//        
//        sessions.remove(session);
//        System.out.println("Session closed: " + session.getId());
//    }
//	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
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
            scheduler.scheduleAtFixedRate(() -> sendUpdates(session), 0, 5, TimeUnit.SECONDS);
        } catch (Exception e) {
            System.out.println("Error validating token: " + e.getMessage());
            session.close();
        }
  	
    	
    } 
    
    private String extractJwtToken(WebSocketSession session) {
        List<String> tokenHeaders = session.getHandshakeHeaders().get("Authorization");
        return (tokenHeaders != null && !tokenHeaders.isEmpty()) ? tokenHeaders.get(0).replace("Bearer ", "") : null;
    }
 
    private void sendUpdates(WebSocketSession session) {
        try {
            if (session.isOpen()) {
                List<ViewReceivedRequestsAndAllFunctionalitiesDto> data = approvedOutageService.viewReceivedRequestsAndAllFunctionalities();
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(data)));
                //System.out.println("Message sent to session: " + session.getId());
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
