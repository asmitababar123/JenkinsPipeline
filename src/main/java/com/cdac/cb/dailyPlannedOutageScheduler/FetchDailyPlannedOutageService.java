package com.cdac.cb.dailyPlannedOutageScheduler;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
//import java.util.Date;

/*import org.quartz.CronScheduleBuilder;
import org.quartz.Job;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobExecutionContext;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.impl.StdSchedulerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;*/
import org.springframework.stereotype.Service;

//import com.cdac.cb.service.postgres.ApprovedOutageService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class FetchDailyPlannedOutageService
{
	/*Scheduler scheduler;
	
	public FetchDailyPlannedOutageService()
	{
		try
		{
			scheduler=new StdSchedulerFactory().getScheduler();
		}
		catch(SchedulerException e)
		{
			System.out.println("Exception in creation of new scheduler.");
			e.printStackTrace();
		}
	}*/
	
	public SchedulerJson getSchedulerFileData()
	{
		SchedulerJson data=null;
		
		try
		{
            Path rootPath=Paths.get("").toAbsolutePath();
            Path parentPath=rootPath.getParent();
            Path configFilePath=parentPath.resolve("scheduler.json");
            boolean flag=true;
            
            while(flag)
            {
            	if(Files.exists(configFilePath))
            	{
            		flag=false;
            		ObjectMapper objectMapper=new ObjectMapper();
            		
            		try
            		{
            			String configFilePathStr=configFilePath.toString();
            			System.out.println("Scheduler.json file path: "+configFilePath);
            			data=objectMapper.readValue(new File(configFilePathStr), SchedulerJson.class);
            		}
            		catch (Exception e)
            		{
            			System.out.println("Exception occured while fetching data from scheduler.json file ...");
            			e.printStackTrace();
            		}
            	}
            	else
            	{
            		parentPath=parentPath.getParent();
            		configFilePath=parentPath.resolve("scheduler.json");
            	}
            }
        }
		catch(Exception e)
		{
        	System.out.println("Exception occured while fetching configFilePath ...");
            e.printStackTrace();
        }
		
		return data;
	}
	
	//Initialize the scheduler
	/*public void startScheduler()
	{
		Integer hours=0, minutes=0;
		
		SchedulerJson sj=getSchedulerFileData();
		
		hours=sj.getDailyOutageSchedulerHours();
		minutes=sj.getDailyOutageSchedulerMinutes();
		
		try
		{
			if (!scheduler.checkExists(JobKey.jobKey("nightJob", "FetchDailyPlannedOutageGroup")))
			{
				JobDetail job=JobBuilder.newJob(FetchDailyPlannedOutage.class).withIdentity("nightJob",
						"FetchDailyPlannedOutageGroup").build();
				
				Trigger trigger=TriggerBuilder.newTrigger().withIdentity("nightTrigger", "FetchDailyPlannedOutageGroup")
						.withSchedule(CronScheduleBuilder.dailyAtHourAndMinute(hours, minutes)).build();
				
				scheduler.start();
				scheduler.scheduleJob(job, trigger);
				System.out.println("Scheduler started");
			}
			else
				System.out.println("Job already exists, skipping re-scheduling.");
		}
		catch(SchedulerException e)
		{
			System.out.println("Exception in starting of scheduler.");
			e.printStackTrace();
		}
	}
	
	//Trigger the job manually
	public void triggerJob()
	{
		try
		{
			scheduler.triggerJob(JobKey.jobKey("nightJob", "FetchDailyPlannedOutageGroup"));
		}
		catch(SchedulerException e)
		{
			System.out.println("Exception in triggering of scheduler.");
			e.printStackTrace();
		}
	}
	
	//Pause the job
	public void pauseJob()
	{
		try
		{
			scheduler.pauseJob(JobKey.jobKey("nightJob", "FetchDailyPlannedOutageGroup"));
			System.out.println("Fetching of daily planned outages is now paused.");
		}
		catch(SchedulerException e)
		{
			System.out.println("Exception in pausing of scheduler.");
			e.printStackTrace();
		}
	}
	
	//Resume the job
	public void resumeJob()
	{
		try
		{
			scheduler.resumeJob(JobKey.jobKey("nightJob", "FetchDailyPlannedOutageGroup"));
			System.out.println("Fetching of daily planned outages is now resumed.");
		}
		catch(SchedulerException e)
		{
			System.out.println("Excpetion in resumption of scheduler.");
			e.printStackTrace();
		}
	}
	
	//Shutdown the scheduler
	public void shutdownScheduler()
	{
		try
		{
			scheduler.shutdown();
			System.out.println("Fetching of daily planned outages is now shutdown.");
		}
		catch(SchedulerException e)
		{
			System.out.println("Excpetion in shutdown of scheduler.");
			e.printStackTrace();
		}
	}
	
	//Scheduled job to be executed every night as specified in startScheduler()
	@Component
	public static class FetchDailyPlannedOutage implements Job
	{
		@Autowired
		ApprovedOutageService approvedOutageService;
		
		Integer rowsAffected=0;
		
		@Override
		public void execute(JobExecutionContext jobContext)
		{
			rowsAffected=approvedOutageService.insertDailyApprovedOutagesInPGDB();
			System.out.println("Successfully fetched "+rowsAffected+" daily planned outages at "+ new Date());
		}
	}*/
}
