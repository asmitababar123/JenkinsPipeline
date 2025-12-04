package com.cdac.cb.service.oracle;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cdac.cb.dto.oracle.BookKeepingOutageDTO;
import com.cdac.cb.dto.oracle.BookKeepingRevivalDTO;
import com.cdac.cb.dto.oracle.GetElementTypeListDTO;
import com.cdac.cb.dto.oracle.GetOutageTagFromOracleDTO;
import com.cdac.cb.dto.oracle.OracleVerificationForIssueCodeDto;
import com.cdac.cb.repository.oracle.AutoReclosureOracleRepository;
import com.cdac.cb.repository.oracle.BookKeepingRepo;

@Service
public class BookKeepingService
{
	@Autowired
	private BookKeepingRepo bookKeepingRepo;
	
	@Autowired
	private AutoReclosureOracleRepository autoReclosureOracleRepository;
	
	@Autowired
	private EmergencyOracleService emergencyOracleService;
	
	public List<GetOutageTagFromOracleDTO> getOutageType(GetElementTypeListDTO dto)
	{
		List<GetOutageTagFromOracleDTO> res=new ArrayList<>();
		List<Integer> entityIdList=dto.getEntityIdList();
		
		try
		{
			for(Integer entity_id:entityIdList)
			{
				if(entity_id==8)
					res.addAll(bookKeepingRepo.getOutageTypeGeneratorRepo());
				else
					res.addAll(bookKeepingRepo.getOutageTypeNonGeneratorRepo());
			}
		}
		catch(Exception e)
		{
			System.out.println("Exception in getOutageType from Oracle ...");
			e.printStackTrace();
		}
		
		return new ArrayList<>
				(
						res.stream().collect
						(
								Collectors.toMap
								(
										GetOutageTagFromOracleDTO::getID, //key: unique id
										entity->entity, //value: entity object
										(existing, duplicate)->existing, //handle duplicates by keeping first occurrence
										LinkedHashMap::new //preserve original order
								)
						).values()
				        .stream()
				        .sorted(Comparator.comparing(GetOutageTagFromOracleDTO::getID)) //✅ Sort by ID
				        .collect(Collectors.toList())
				        //.toList()
				);
		
		/*for(Integer entity_id:entityIdList)
		{
			if(entity_id==8)
				res=(bookKeepingRepo.getOutageTypeGeneratorRepo());
			else
				res=(bookKeepingRepo.getOutageTypeNonGeneratorRepo());
		}
		
		return res;*/
	}
	
	public List<GetOutageTagFromOracleDTO> getOutageTagByOutageTypeBookKeeping(GetElementTypeListDTO dto)
	{
		List<GetOutageTagFromOracleDTO> res=new ArrayList<>();
		List<Integer> outageTypeIdList=dto.getEntityIdList();
		
		try
		{
			for(Integer outageTypeId:outageTypeIdList)
				res.addAll(bookKeepingRepo.getOutageTagByOutageTypeBookKeepingRepo(outageTypeId));
		}
		catch(Exception e)
		{
			System.out.println("Exception in getOutageTagByOutageTypeBookKeeping in Oracle ...");
			e.printStackTrace();
		}
		
		return new ArrayList<>
		(
				res.stream().collect
				(
						Collectors.toMap
						(
								GetOutageTagFromOracleDTO::getID, //key: unique id
								entity->entity, //value: entity object
								(existing, duplicate)->existing, //handle duplicates by keeping first occurrence
								LinkedHashMap::new //preserve original order
						)
				).values()
		        .stream()
		        .sorted(Comparator.comparing(GetOutageTagFromOracleDTO::getID)) //✅ Sort by ID
		        .collect(Collectors.toList())
		        //.toList()
		);
		
		//return res;
	}
	
	public int submitOutage(BookKeepingOutageDTO dto)
	{
		System.out.println("Service submitOutage entry ...");
		
		int entity_id=dto.getEntity_id();
		int element_id=dto.getElement_id();
		//String element_type=dto.getElement_type();
		String element_name=dto.getElement_name();
		String outage_date_time=dto.getOutage_date_time();
		String strOutageDate=outage_date_time.substring(0, 10);
		System.out.println("strOutageDate: "+strOutageDate);
		String strOutageTime=outage_date_time.substring(11, 16);
		System.out.println("strOutageTime: "+strOutageTime);
		DateTimeFormatter formatDate=DateTimeFormatter.ofPattern("yyyy-MM-dd");
		//DateTimeFormatter formatTime=DateTimeFormatter.ofPattern("HH:mm");
		LocalDate outageDate=LocalDate.parse(strOutageDate, formatDate);
		//LocalTime outageTime=LocalTime.parse(strOutageTime, formatTime);
		//String strOutageTime=outageTime.toString();
		String description=dto.getDescription();
		int outage_type_id=dto.getOutage_type_id();
		//String outage_type=dto.getOutage_type();
		int outage_tag_id=dto.getOutage_tag_id();
		//String outage_tag=dto.getOutage_tag();
		int rowsAffected=0;
		int createdBy=123;
		int modifiedBy=123;
		int regionIdORA=4;
		long maxId=0; // default value for debugging
		long reasonId=0;
		List<OracleVerificationForIssueCodeDto> res=null;
		
		//Check if element is already out or not.
		try
		{
			System.out.println("Checking if element is already out ...");
			res=emergencyOracleService.checkElementOutageStatusEmergencyInReportingDB(element_name);
		}
		catch(Exception e)
		{
			System.out.println("Exception in checking outage status ...");
			e.printStackTrace();
		}
		
		if(res.size()==0)
		{
			System.out.println("Element is not out ...");
			
			try
			{
				System.out.println("Fetching max RTO table id from Oracle ...");
				maxId=autoReclosureOracleRepository.getOracleRTOTableMaxId();
				System.out.println("maxId: "+maxId);
			}
			catch (Exception e)
			{
				System.out.println("Exception Occured while extracting maxId from Oracle ...");
				e.printStackTrace();
			}
			
			try
			{
				System.out.println("Fetching max reason id from Oracle ...");
				
				reasonId=autoReclosureOracleRepository.getMaxIdOutageReason(outage_type_id, description);
				
				System.out.println("Reason to be entered into outage reason:");
				System.out.println("max reasonId: "+reasonId);
				System.out.println("outage reason: "+description);
				System.out.println("Now inserting reason ...");
				
				autoReclosureOracleRepository.insertReclosureReason(reasonId+1, outage_type_id, description);
				
				System.out.println("Reason inserted succesfully ...");
			}
			catch(Exception e)
			{
				System.out.println("Exception in inserting reason into outage reason table.");
				e.printStackTrace();
			}
			
			System.out.println("Following element will be marked as out and other details will "
					+ "be pushed to Oracle:");
			System.out.println("maxId: "+maxId);
			System.out.println("entity_id: "+entity_id);
			System.out.println("element_id: "+element_id);
			System.out.println("outageDate: "+outageDate.toString());
			System.out.println("strOutageTime: "+strOutageTime);
			System.out.println("outage_type_id: "+outage_type_id);
			System.out.println("created by: "+createdBy);
			System.out.println("modified by: "+modifiedBy);
			System.out.println("region id: "+regionIdORA);
			System.out.println("element_name: "+element_name);
			System.out.println("reasonId: "+(reasonId+1));
			System.out.println("outage_tag_id: "+outage_tag_id);
			//System.out.println("element_type: "+element_type);
			//System.out.println("outage_date_time: "+outage_date_time);
			//System.out.println("outage_type: "+outage_type);
			//System.out.println("outage_tag: "+outage_tag);
			
			try
			{
				System.out.println("Now submitting element outage ...");
				rowsAffected=bookKeepingRepo.submitOutageRepo
						(
								maxId, entity_id, element_id, outageDate,
								strOutageTime, outage_type_id, createdBy,
								modifiedBy, regionIdORA, element_name,
								reasonId+1, outage_tag_id
						);
				System.out.println("rowsAffected: "+rowsAffected);
				System.out.println("Outage inserted successfully ...");
			}
			catch(Exception e)
			{
				System.out.println("Exception in submitOutage ...");
				e.printStackTrace();
			}
		}
		else
		{
			System.out.println("Element already out ...");
			rowsAffected=-2;
		}
		
		System.out.println("Service submitOutage exit ...");
		
		return rowsAffected;
	}
	
	//Submit revival date and time
	public int submitRevival(BookKeepingRevivalDTO dto)
	{
		System.out.println("Service submitRevival entry ...");
		
		int rowsAffected=0;
		Integer id=dto.getId();
		String str_revival_date_time=dto.getRevival_date_time();
		String strRevivalDate=str_revival_date_time.substring(0, 10);
		System.out.println("strRevivalDate: "+strRevivalDate);
		String strRevivalTime=str_revival_date_time.substring(11, 16);
		System.out.println("strRevivalTime: "+strRevivalTime);
		DateTimeFormatter formatDate=DateTimeFormatter.ofPattern("yyyy-MM-dd");
		//DateTimeFormatter formatTime=DateTimeFormatter.ofPattern("HH:mm");
		LocalDate revivalDate=LocalDate.parse(strRevivalDate, formatDate);
		//LocalTime revivalTime=LocalTime.parse(str_revival_date_time, formatTime);
		//String str_revival_time=revivalTime.toString();
		String description=dto.getDescription();
		List<OracleVerificationForIssueCodeDto> res=null;
		String element_name=dto.getElement_name();
		
		System.out.println("Following details will be pushed to Oracle for revival:");
		System.out.println("ID: "+id);
		System.out.println("revivalDate: "+revivalDate.toString());
		System.out.println("strRevivalTime: "+strRevivalTime);
		System.out.println("description: "+description);
		
		try
		{
			res=emergencyOracleService.checkElementOutageStatusEmergencyInReportingDB(element_name);
		}
		catch(Exception e)
		{
			System.out.println("Exception in checking outage status ...");
			e.printStackTrace();
		}
		
		if(res.size()!=0)
		{
			System.out.println("Element is out ...");
			
			try
			{
				System.out.println("Now submitting revival ...");
				rowsAffected=bookKeepingRepo.updateRevivalDateAndTime(id, revivalDate, strRevivalTime, description);
				System.out.println("rowsAffected: "+rowsAffected);
				System.out.println("Submitted revival successfully ...");
			}
			catch(Exception e)
			{
				System.out.println("Exception in submitRevival ...");
				e.printStackTrace();
			}
		}
		else
		{
			System.out.println("Element is already revived ...");
			rowsAffected=-2;
		}
		
		System.out.println("Service submitRevival exit ...");
		
		return rowsAffected;
	}
}
