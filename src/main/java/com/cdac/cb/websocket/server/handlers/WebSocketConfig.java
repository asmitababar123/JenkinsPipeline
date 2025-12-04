package com.cdac.cb.websocket.server.handlers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
//import org.springframework.scheduling.annotation.EnableScheduling;
//import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
//@EnableScheduling
public class WebSocketConfig implements WebSocketConfigurer
{
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry)
    {
		registry.addHandler(notificationWebSocketHandler(), "/webSocketNotification").setAllowedOrigins("*");
		registry.addHandler(viewReceivedRequestsAndAllFunctionalitiesWHandler(), "/viewReceivedRequestsAndAllFunctionalitiesWHandler").setAllowedOrigins("*");
		registry.addHandler(viewReceivedRequestsForApprovedRevivalCodeGenerationWHandler(),
				"/viewReceivedRequestsForApprovedRevivalCodeGenerationWHandler").setAllowedOrigins("*");
		registry.addHandler(emergencyOutageHomepageTableHandler(), "/emergencyOutageHomepageTableHandler").setAllowedOrigins("*");
		registry.addHandler(trippingAndReclosureRequestsWSHandler(), "/trippingAndReclosureRequests").setAllowedOrigins("*");
		registry.addHandler(pendingVoltageRegulationRequestsFromStakeholderWSHandler(), "/pendingVoltageRegulationRequestsFromStakeholder").setAllowedOrigins("*");
		registry.addHandler(viewTodaysIssuedCodesOprPageWSHandler(), "/viewTodaysIssuedCodesOprPageWSHandler").setAllowedOrigins("*");
		registry.addHandler(misReportsDashboardWSHandler(), "/misReportsHandler").setAllowedOrigins("*");
		registry.addHandler(misLiveDashboardWSHandler(), "/misLiveDashboardHandler").setAllowedOrigins("*");
		registry.addHandler(fetchElementCodeRequestsFromSTWebSocketHandler(), "/fetchElementCodeRequestsFromSTWebSocketHandler").setAllowedOrigins("*");
    }
 
    @Bean
	//@Scheduled(fixedDelay=3000)
    public WebSocketHandler notificationWebSocketHandler()
    {
        return new NotificationWebSocketHandler();
    }
    
    @Bean
    public WebSocketHandler viewReceivedRequestsAndAllFunctionalitiesWHandler()
    {
      return new ViewReceivedRequestsAndAllFunctionalitiesWHandler();
    }
    
    @Bean
    public WebSocketHandler viewReceivedRequestsForApprovedRevivalCodeGenerationWHandler()
    {
      return new ViewReceivedRequestsForApprovedRevivalCodeGenerationWHandler();
    }
    
    @Bean
    public WebSocketHandler emergencyOutageHomepageTableHandler()
    {
    	return new EmergencyOutageHomepageTableHandler();
    }
    
    @Bean
    public WebSocketHandler trippingAndReclosureRequestsWSHandler()
    {
    	return new TrippingAndReclosureRequestsWSHandler();
    }
    
    @Bean
    public WebSocketHandler pendingVoltageRegulationRequestsFromStakeholderWSHandler()
    {
    	return new PendingVoltageRegulationRequestsFromStakeholderWSHandler();
    }
    
    @Bean
    public WebSocketHandler viewTodaysIssuedCodesOprPageWSHandler()
    {
    	return new ViewTodaysIssuedCodesOprPageWSHandler();
    }
    
    @Bean
    public WebSocketHandler fetchElementCodeRequestsFromSTWebSocketHandler()
    {
    	return new FetchElementCodeRequestsFromSTWebSocketHandler();
    }
    
    //Dashboard1 websocket code(RM)
    @Bean
    public WebSocketHandler misReportsDashboardWSHandler()
    {
    	return new MisReportsDashboardWSHandler();
    }
  //Dashboard2 websocket code(RM)
    @Bean
    public WebSocketHandler misLiveDashboardWSHandler()
    {
    	return new MisLiveDashboardWSHandler();
    }
}