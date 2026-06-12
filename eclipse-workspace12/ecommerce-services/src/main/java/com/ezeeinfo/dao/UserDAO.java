package com.ezeeinfo.dao;

import java.util.List;

import com.ezeeinfo.dto.NamespaceDTO;
import com.ezeeinfo.dto.ResponseUserDTO;
import com.ezeeinfo.response.ProcedureResponse;

public interface UserDAO {

	List<ResponseUserDTO> getAllUsers();

	ResponseUserDTO getUserByCode(String code);

	ProcedureResponse saveOrUpdate(
			String code,
			String username,
			String password,
			String email,
			String mobile,
			Integer role,
			NamespaceDTO namespace,
			Integer activeFlag,
			Integer updatedBy);
	
	boolean isEmailExists(String email);
	
	boolean isMobileExists(String mobile);
}