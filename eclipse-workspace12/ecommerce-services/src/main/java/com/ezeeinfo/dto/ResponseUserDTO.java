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
public class ResponseUserDTO {  //for Retrieving purpose (for controller)

	private String code;
	private String username;
	private String email;
	private String mobile;
	private Role role;
	private Integer namespaceId;
	private ActiveFlag activeFlag;
	private Integer updatedBy;
}
