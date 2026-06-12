package com.ezeeinfo.controller.io;

import com.ezeeinfo.dto.enumeration.ActiveFlag;
import com.ezeeinfo.dto.enumeration.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserIO {

//	private Integer id;
	private String code;
	private String username;
	private String password;
	private String email;
	private String mobile;
	private Role role;
	private NamespaceIO namespace;
	private ActiveFlag activeFlag;
	private Integer updatedBy;
}
