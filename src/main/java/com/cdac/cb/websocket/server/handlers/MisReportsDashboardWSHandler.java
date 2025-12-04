package com.cdac.cb.websocket.server.handlers;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.cdac.cb.dto.postgres.ElementTypeCountDto;
import com.cdac.cb.jwt.util.JwtUtil;
import com.cdac.cb.repository.postgres.GenericCodeRepo;
import com.fasterxml.jackson.databind.ObjectMapper;

public class MisReportsDashboardWSHandler extends TextWebSocketHandler{
	
		@Autowired
		private JwtUtil jwtUtil;
		
		@Autowired
		private UserDetailsService userDetailsService;
		
		@Autowired
		private GenericCodeRepo gcRepo;
		
		private final ObjectMapper objectMapper=new ObjectMapper();
		private List<WebSocketSession> sessions=new CopyOnWriteArrayList<>();
		private ScheduledExecutorService scheduler=Executors.newSingleThreadScheduledExecutor();
		
		@Override
		public void afterConnectionEstablished(WebSocketSession session) throws Exception
		{
			String jwtToken=null;
			String query=session.getUri().getQuery();//Fetch WS URL from browser
			
			//Check if WS URL is correct and JWT is present against the key "token"
			if(query!=null && query.startsWith("token="))
				jwtToken=query.substring("token=".length());
			
			//After fetching the token, check if it is null
			if(jwtToken==null)
			{
				System.out.println("JSON web token missing, closing session ID "+session.getId());
				session.close();
				return;
			}
			
			//If token is correctly fetched
			try
			{
				String username=jwtUtil.getUsernameFromToken(jwtToken);
				UserDetails userDetails=userDetailsService.loadUserByUsername(username);
				
				//Check if the fetched token is valid
				if(!jwtUtil.validateToken(jwtToken, userDetails))
				{
					System.out.println("Invalid JWT, closing session ID "+session.getId());
					session.close();
					return;
				}
				
				//If token is valid, create a new session and add it to the valid session list
				sessions.add(session);
				System.out.println("New session ID: "+session.getId());
				
				//Set websocket data sending frequency
				scheduler.scheduleAtFixedRate(()->sendUpdates(session), 0, 5, TimeUnit.SECONDS);
			}
			catch(Exception e)
			{
				System.out.println("Exception in creating websocket session ...\n"+e.getMessage());
				session.close();
			}
		}
		
		//Replaces controller API for operator homepage emergency outage requests table
		private void sendUpdates(WebSocketSession session)
		{
			List<ElementTypeCountDto> res=null;
			
			try
			{
				if(session.isOpen())
				{
					res=gcRepo.misDashboardWSRepo();
					session.sendMessage(new TextMessage(objectMapper.writeValueAsString(res)));
					//System.out.println("Message sent to session ID: "+session.getId());
				}
			}
			catch(Exception e)
			{
				System.out.println("Exception in sending message to session ID: "+session.getId());
				e.printStackTrace();
			}
		}
		
		@Override
		public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception
		{
			sessions.remove(session);
			System.out.println("Session closed ID: "+session.getId());
		}
	}
