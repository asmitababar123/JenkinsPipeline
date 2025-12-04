package com.cdac.cb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.cdac.cb.config.ConfigUtil;
import com.cdac.cb.dailyPlannedOutageScheduler.FetchDailyPlannedOutageService;

import java.io.IOException;
import java.util.Properties;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


@SpringBootApplication
//@EnableSwagger2
public class CodebookOperatorBeApplication {

	public static void main(String[] args) { 
		
        try {
        	
            // Get the root path of the current project directory
            Path rootPath = Paths.get("").toAbsolutePath();
            Path parentPath = rootPath.getParent();
            Path configFilePath = parentPath.resolve("config.json");
            
            // Print the root path
//            System.out.println("Root path of the current project directory:  ========" + parentPath);

            boolean flag =true;
            while(flag) {
            if (Files.exists(configFilePath)) {
            	flag=false;
                // Load properties from the config.json file
                Properties properties = ConfigUtil.loadPropertiesFromJson(configFilePath.toString());
                properties.forEach((key, value) -> System.setProperty(key.toString(), value.toString()));
            } else {
            	parentPath = parentPath.getParent();
            	configFilePath = parentPath.resolve("config.json");
            }}
            
            System.out.println("Root path of the current project directory: (rootPath) ========" + rootPath);
            System.out.println("Root path of the current project directory: (parentPath) ========" + parentPath);
            System.out.println("Root path of the current project directory: (configFilePath) ========" + configFilePath);
            
            //String configFilePathStr = configFilePath.toString(); 
            //System.out.println("Root path of the current project directory: (configFilePathStr) ========" + configFilePathStr);
        	
//            Properties properties = ConfigUtil.loadPropertiesFromJson(parentPath+"/config.json");
         //   Properties properties = ConfigUtil.loadPropertiesFromJson(configFilePathStr);
           // properties.forEach((key, value) -> System.setProperty(key.toString(), value.toString()));
        } catch (IOException e) {
        	System.out.println("Exception occured at main method");
            e.printStackTrace();
            System.exit(1);
        }
		
        //Fetch daily planned outages for today's date, from Oracle to PostgreSQL
        
        FetchDailyPlannedOutageService scheduler=new FetchDailyPlannedOutageService();
    	
    	//scheduler.startScheduler(); // Start the scheduler
    	
    	// Manually trigger the job, pause it, resume it, or shut it down later
    	//scheduler.triggerJob();
    	//scheduler.pauseJob();
    	//scheduler.resumeJob();
    	//scheduler.shutdownScheduler();
		
		
		

		
		SpringApplication.run(CodebookOperatorBeApplication.class, args);
	}

	

	
	

	
	
	
	
	
	
	
}
