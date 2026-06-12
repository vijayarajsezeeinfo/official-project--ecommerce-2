package com.ezeeinfo.dto.enumeration;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Role {

	SUPER_ADMIN(0),
	ADMIN(1),
	SELLER(2),
	BUYER(3);
	
	private final int value;
	
	Role(int value){
		this.value=value;
	}
	
	public int getValue() {
		return value;
	}
	
	@JsonCreator
	public static Role fromRole(int value) {
		for(Role role:values()) {
			if(role.value==value) {
				return role;
			}
		}
		
		throw new IllegalArgumentException("Invalid role :"+value);
	}
}