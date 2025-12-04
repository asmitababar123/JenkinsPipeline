package com.cdac.cb.model.oracle;
// This is the BUS entity of the Oracle Database

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;




//import jakarta.persistence.Entity;
//
//import jakarta.persistence.Id;
//
//import jakarta.persistence.Table;





@Entity

@Table(name="BUS", schema = "REPORTING_WEB_UI_UAT")

public class Bus {

 

	@Id
	
	private Integer ID;
	
	private Integer BUS_NUMBER;
	
	private String MAKE;
	
	private String TYPE;
	
	private Integer VOLTAGE;
	
	private Integer FK_SUBSTATION_ID;
	
	private String CREATED_BY;
	
	private LocalDateTime CREATED_DATE;
	
	private String MODIFED_BY;
	
	private LocalDateTime MODIFED_DATE;
	
	private Integer FAULT_MVA;
	
	private String BUS_NAME;

 

 

	public Bus() {
	
	super();
	
	// TODO Auto-generated constructor stub
	
	}







	public Bus(int iD, int bUS_NUMBER, String mAKE, String tYPE, Integer vOLTAGE, Integer fK_SUBSTATION_ID,
	
	String cREATED_BY, LocalDateTime cREATED_DATE, String mODIFED_BY, LocalDateTime mODIFED_DATE,
	
	Integer fAULT_MVA, String bUS_NAME) {
	
	super();
	
	ID = iD;
	
	BUS_NUMBER = bUS_NUMBER;
	
	MAKE = mAKE;
	
	TYPE = tYPE;
	
	VOLTAGE = vOLTAGE;
	
	FK_SUBSTATION_ID = fK_SUBSTATION_ID;
	
	CREATED_BY = cREATED_BY;
	
	CREATED_DATE = cREATED_DATE;
	
	MODIFED_BY = mODIFED_BY;
	
	MODIFED_DATE = mODIFED_DATE;
	
	FAULT_MVA = fAULT_MVA;
	
	BUS_NAME = bUS_NAME;
	
	}







	public int getID() {
	
	return ID;
	
	}







	public void setID(int iD) {
	
	ID = iD;
	
	}







	public int getBUS_NUMBER() {
	
	return BUS_NUMBER;
	
	}







	public void setBUS_NUMBER(int bUS_NUMBER) {
	
	BUS_NUMBER = bUS_NUMBER;
	
	}







	public String getMAKE() {
	
	return MAKE;
	
	}







	public void setMAKE(String mAKE) {
	
	MAKE = mAKE;
	
	}







	public String getTYPE() {
	
	return TYPE;
	
	}







	public void setTYPE(String tYPE) {
	
	TYPE = tYPE;
	
	}







	public Integer getVOLTAGE() {
	
	return VOLTAGE;
	
	}







	public void setVOLTAGE(Integer vOLTAGE) {
	
	VOLTAGE = vOLTAGE;
	
	}







	public Integer getFK_SUBSTATION_ID() {
	
	return FK_SUBSTATION_ID;
	
	}







	public void setFK_SUBSTATION_ID(Integer fK_SUBSTATION_ID) {
	
	FK_SUBSTATION_ID = fK_SUBSTATION_ID;
	
	}







	public String getCREATED_BY() {
	
	return CREATED_BY;
	
	}







	public void setCREATED_BY(String cREATED_BY) {
	
	CREATED_BY = cREATED_BY;
	
	}







	public LocalDateTime getCREATED_DATE() {
	
	return CREATED_DATE;
	
	}







	public void setCREATED_DATE(LocalDateTime cREATED_DATE) {
	
	CREATED_DATE = cREATED_DATE;
	
	}







	public String getMODIFED_BY() {
	
	return MODIFED_BY;
	
	}







	public void setMODIFED_BY(String mODIFED_BY) {
	
	MODIFED_BY = mODIFED_BY;
	
	}







	public LocalDateTime getMODIFED_DATE() {
	
	return MODIFED_DATE;
	
	}







	public void setMODIFED_DATE(LocalDateTime mODIFED_DATE) {
	
	MODIFED_DATE = mODIFED_DATE;
	
	}







	public Integer getFAULT_MVA() {
	
	return FAULT_MVA;
	
	}







	public void setFAULT_MVA(Integer fAULT_MVA) {
	
	FAULT_MVA = fAULT_MVA;
	
	}







	public String getBUS_NAME() {
	
	return BUS_NAME;
	
	}







	public void setBUS_NAME(String bUS_NAME) {
	
	BUS_NAME = bUS_NAME;
	
	}







	@Override
	
	public String toString() {
	
		return "Bus [ID=" + ID + ", BUS_NUMBER=" + BUS_NUMBER + ", MAKE=" + MAKE + ", TYPE=" + TYPE + ", VOLTAGE="
	
				+ VOLTAGE + ", FK_SUBSTATION_ID=" + FK_SUBSTATION_ID + ", CREATED_BY=" + CREATED_BY + ", CREATED_DATE="
	
				+ CREATED_DATE + ", MODIFED_BY=" + MODIFED_BY + ", MODIFED_DATE=" + MODIFED_DATE + ", FAULT_MVA="
	
				+ FAULT_MVA + ", BUS_NAME=" + BUS_NAME + "]";
	
	}


 

 

 

 




}

