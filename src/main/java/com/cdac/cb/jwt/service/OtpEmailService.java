package com.cdac.cb.jwt.service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.cdac.cb.model.postgres.ConfigJson;
import com.cdac.cb.repository.postgres.ApprovedOutageRepo;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class OtpEmailService {

	
	@Autowired
    private JavaMailSender emailSender;
    @Autowired
    ApprovedOutageRepo approvedOutageRepo;
	
	
	
	public boolean sendEmail(String mailOtp, String body, String to, String username) {
	    boolean res = true;
	    

	    
	    String subjectOfMail = mailOtp;
	    String bodyOfMail = body;
	    String recieverMailId = to;
	    String mailFrom = "itwrldc@grid-india.in";
	    
	    
	    
	    try {
	    	SimpleMailMessage message = new SimpleMailMessage();
	    	//===========================================================================
	    	
	    	
	    	//			data printing to database
			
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
	            			System.out.println("********** "+configFilePath);
	            			ConfigJson data = objectMapper.readValue(new File(configFilePathStr),ConfigJson.class);
	            			
//	            			System.out.println("DATAAAAA                   "+data);
	            			subjectOfMail = (data.getSubject());
	            			bodyOfMail = data.getBody();
	            			System.out.println("mail body  = "+bodyOfMail);
	            			mailFrom = data.getSpringMailPropertiesMailFrom();
	            			
	            			
	            		} catch (Exception e) {
	            			// TODO: handle exception
	            			System.out.println(" exception occured while extracting data from config.json");
	            			e.printStackTrace();
						
	            		}
	            	
	            	
	            	}else{
	            		parentPath = parentPath.getParent();
	            		configFilePath = parentPath.resolve("config.json");
	            	}
	            	
	            }

	        } catch (Exception e) {
	        	System.out.println("Exception occured while extracting configFilePath....");
	            e.printStackTrace();
	            System.exit(1);
	        }
			
			
//			*************************
	    	
	    	
	    	
	    	
	    	
	    	
	    	
	    	//===========================================================================
	    	
			// concat otp with body
			bodyOfMail = bodyOfMail.concat(mailOtp);
			
			
			// extracting reciever's email id
			try {
				System.out.println("Extracting emailID ... ");
				System.out.println("Username used to extract emailId ========= "+username);
				recieverMailId = approvedOutageRepo.extractingEmailIdOfUserRepo(username);
				System.out.println("Email id extracted = "+recieverMailId );
			} catch (Exception e) {
				// TODO: handle exception
				System.out.println("Exception occured while extracting email-Id");
				e.printStackTrace();
			}
			
			
			//===============================
			
			
	    	System.out.println("MAIL FROM ====== "+mailFrom);
	        message.setFrom(mailFrom);
//	        message.setFrom("codebook@cdac.in");
//	        message.setFrom("itwrldc@grid-india.in");
	        
	        
	        
	        message.setTo(recieverMailId); 
	        message.setSubject(subjectOfMail); 
	        message.setText(bodyOfMail);
	        emailSender.send(message);
	        System.out.println("sent EMAIL ...");
	        
	    } catch (Exception e) {
	        System.out.println("Exception sending EMAIL ...");
	        e.printStackTrace();
	        res = false;
	    }

	    return res;
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	// email service to send OTP
	
//	public boolean sendMail(String subject, String body, String rEmail) {
//	    boolean res = true;
//	    try {
//	        final String username = "codebook";
//	        final String password = "C0dEB0oK#2023#@";
//
//	        // Recipient's email address
//	        String to = rEmail;
//
//	        // Set properties for the mail session
//	        Properties props = new Properties();
//	        props.put("mail.smtp.auth", "true");
//	        props.put("mail.smtp.starttls.enable", "true");
//	        props.put("mail.smtp.host", "smtp.cdac.in"); // Replace with your company's SMTP server
//	        props.put("mail.smtp.port", "587"); // Replace with the port for your company's SMTP server
//
//	        // Get the default Session object.
//	        Session session = Session.getInstance(props,
//	            new javax.mail.Authenticator() {
//	                protected PasswordAuthentication getPasswordAuthentication() {
//	                    return new PasswordAuthentication(username, password);
//	                }
//	            });
//
//	        try {
//	            // Create a default MimeMessage object.
//	            Message message = new MimeMessage(session);
//
//	            // Set From: header field of the header.
//	            message.setFrom(new InternetAddress(username));
//
//	            // Set To: header field of the header.
//	            message.setRecipients(Message.RecipientType.TO,
//	                    InternetAddress.parse(to));
//
//	            // Set Subject: header field
//	            message.setSubject(subject);
//
//	            // Now set the actual message
//	            message.setText(body);
//
//	            // Send message
//	            Transport.send(message);
//
//	            System.out.println("Email sent successfully!");
//
//	        } catch (MessagingException e) {
//	            System.out.println("Inner Exception EMAIL");
//	            e.printStackTrace();
//	            throw new RuntimeException(e);
//	        }
//
//	    } catch (Exception e) {
//	        System.out.println("Outer Exception EMAIL");
//	        e.printStackTrace();
//	        res = false;
//	    }
//
//	    return res;
//	}
	
	
	
}

