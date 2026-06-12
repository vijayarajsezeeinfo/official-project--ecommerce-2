package com.ezeeinfo.dto;

import com.ezeeinfo.dto.enumeration.ActiveFlag;
import com.ezeeinfo.dto.enumeration.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RequestUserDTO {    //for IUD (for db)

	private String code;
	private String username;
	private String password;
	private String email;
	private String mobile;
	private Role role;
	private NamespaceDTO namespace;
	private ActiveFlag activeFlag;
	private Integer updatedBy;
	
}
