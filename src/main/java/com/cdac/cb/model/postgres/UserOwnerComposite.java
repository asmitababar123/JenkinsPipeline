package com.cdac.cb.model.postgres;
//This is the UserOwnerComposite Entity(POJO) of the Postgresql DB 


import java.io.Serializable;
import java.util.Objects;

public class UserOwnerComposite implements Serializable {

    private Integer user_id;
    private Integer owner_id;

    // default constructor, getters, and setters

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserOwnerComposite userOwnerComposite = (UserOwnerComposite) o;
        return Objects.equals(user_id, userOwnerComposite.user_id) &&
               Objects.equals(owner_id, userOwnerComposite.owner_id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user_id, owner_id);
    }

    
    
    
	public UserOwnerComposite() {
		super();
	}

	

	
	
	
	public UserOwnerComposite(Integer user_id, Integer owner_id) {
		super();
		this.user_id = user_id;
		this.owner_id = owner_id;
	}

	public Integer getUser_id() {
		return user_id;
	}

	public void setUser_id(Integer user_id) {
		this.user_id = user_id;
	}

	public Integer getOwner_id() {
		return owner_id;
	}

	public void setOwner_id(Integer owner_id) {
		this.owner_id = owner_id;
	}

	
    
	
	
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
}
