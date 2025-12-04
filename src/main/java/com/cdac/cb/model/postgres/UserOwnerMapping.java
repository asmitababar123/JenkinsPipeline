package com.cdac.cb.model.postgres;
//This is the UserOwnerMapping Entity(POJO) of the Postgresql DB 


import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.IdClass;
import javax.persistence.Table;

//import jakarta.persistence.Entity;
//import jakarta.persistence.Id;
//import jakarta.persistence.IdClass;
//import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "user_owner_mapping" , schema = "gridindia" )
@Data
@IdClass(UserOwnerComposite.class)
public class UserOwnerMapping {
	
	@Id
	private Integer user_id;
	@Id
	private Integer owner_id;
	
	
	
	public UserOwnerMapping() {
		super();
	}



	public UserOwnerMapping(Integer user_id, Integer owner_id) {
		super();
		this.user_id = user_id;
		this.owner_id = owner_id;
	}
	
	
	
	
	
	
	
	
	
	
}
