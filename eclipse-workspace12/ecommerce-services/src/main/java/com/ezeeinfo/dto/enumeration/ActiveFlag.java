package com.ezeeinfo.dto.enumeration;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum ActiveFlag {

	INACTIVE(0),
	ACTIVE(1),
	DELETED(2),
    REACTIVATE(9);

	
	private final int value;
	
	//CONSTRUCTOR
	ActiveFlag(int value) {
		this.value=value;
	}
	
	//GETTER
	public int getValue() {
		return value;
	}
	
	@JsonCreator
	public static ActiveFlag fromActive(int value) {
		for(ActiveFlag flag:values()) {
			if(flag.value==value) {
				return flag;
			}
		}
		
		throw new IllegalArgumentException("Invalid active flag :"+value);
	}

	
}
