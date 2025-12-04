package com.cdac.cb.dailyPlannedOutageScheduler;

/*import org.quartz.spi.TriggerFiredBundle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.scheduling.quartz.SpringBeanJobFactory;*/

public class AutowiringSpringBeanJobFactory
//extends SpringBeanJobFactory
{
	/*@Autowired
    private AutowireCapableBeanFactory beanFactory;

    @Override
    protected Object createJobInstance(TriggerFiredBundle bundle)
    {
    	Object jobInstance=null;
    	
    	try
    	{
    		jobInstance=super.createJobInstance(bundle);
        	beanFactory.autowireBean(jobInstance);
    	}
    	catch(Exception e)
    	{
    		System.out.println("Exception in AutowiringSpringBeanJobFactory.");
    	}
    	
    	return jobInstance;
    }*/
}
