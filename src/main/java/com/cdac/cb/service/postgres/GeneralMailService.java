package com.cdac.cb.service.postgres;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.cdac.cb.model.postgres.ConfigJson;
import com.fasterxml.jackson.databind.ObjectMapper;


@Service
public class GeneralMailService {

	
	@Autowired
    private JavaMailSender emailSender;
	
	
	public List<String> emailService(String emailSubject , String emailBody , List<String> sendToList ) {
		

		String mailFrom = "itwrldc@grid-india.in";
		List<String> responseOfEmail = new ArrayList<>();
		
		
		try {
			
			SimpleMailMessage message = new SimpleMailMessage();
			
			
			
			try {
				
	            Path rootPath = Paths.get("").toAbsolutePath();
	            Path parentPath = rootPath.getParent();
	            Path configFilePath = parentPath.resolve("config.json");
	            boolean flag =true;
	            while(flag) {
	            	
	            	if (Files.exists(configFilePath)) {
	            		flag=false;
	            		
	            		ObjectMapper objectMapper = new ObjectMapper();
	            		try {
						
	            			String configFilePathStr = configFilePath.toString();
	            			System.out.println("Config file path  = "+configFilePath);
	            			ConfigJson data = objectMapper.readValue(new File(configFilePathStr),ConfigJson.class);
	            			mailFrom = data.getSpringMailPropertiesMailFrom();
	            			System.out.println("mail will be sent from = "+mailFrom);
	            			
	            			
	            		} catch (Exception e) {
	            			// TODO: handle exception
	            			System.out.println(" exception occured while extracting mailFrom from config.json");
	            			e.printStackTrace();
	            			System.exit(1);
						
	            		}
	            	
	            	
	            	}else{
	            		parentPath = parentPath.getParent();
	            		configFilePath = parentPath.resolve("config.json");
	            	}
	            	
	            	
	            	
	            	
	            } 
				
				
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception Occured while extracting mailFrom ....");
				e.printStackTrace();
				System.exit(1);
			}
			
			
			message.setFrom(mailFrom);
			message.setSubject(emailSubject);
			message.setText(emailBody);
			
			
			for(String sendTo : sendToList) {
				
				System.out.println("Sending Email to = "+sendTo);
				
				if(sendTo!=null) {
					message.setTo(sendTo);
					try {
						emailSender.send(message);
						String emailResponse ="success sending mail to = "+sendTo; 
						responseOfEmail.add(emailResponse);
						System.out.println(emailResponse);
						
						
					} catch (Exception e) {
						// TODO: handle exception
						System.out.println("Exception sending email to : "+sendTo);
						String emailResponse ="failed to send mail to = "+sendTo; 
						responseOfEmail.add(emailResponse);
						e.printStackTrace();
						
					}
			        
				}else {
					System.out.println("Reciever's Email id is NULL, sendTo = "+sendTo);
				}
				
		        
				
				
				
			} 
			
			
			
			
			
			
			
			
			
			
			
			
		} catch (Exception e) {
			// TODO: handle exception
			System.out.println("ERROR:  Sending e-mail ... ");
			e.printStackTrace();
		}
		
		
		
		
		
		
		return responseOfEmail;
		
		
		
		
	}
	
	
	
	
	
	
	
	
	
	
}
