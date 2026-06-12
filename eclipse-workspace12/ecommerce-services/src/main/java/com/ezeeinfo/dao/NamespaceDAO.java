package com.ezeeinfo.dao;

import java.util.List;

import com.ezeeinfo.dto.NamespaceDTO;
import com.ezeeinfo.response.ProcedureResponse;

public interface NamespaceDAO {

	List<NamespaceDTO> getAllNamespaces();

	NamespaceDTO getNamespaceByCode(String code);

	ProcedureResponse saveOrUpdate(String code, String name, Integer activeFlag, Integer updatedBy);
	
	boolean isNamespaceNameExists(String name);
}