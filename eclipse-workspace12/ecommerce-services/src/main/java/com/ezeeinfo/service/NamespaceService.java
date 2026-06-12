package com.ezeeinfo.service;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.ezeeinfo.dao.impl.NamespaceDAOImpl;
import com.ezeeinfo.dto.NamespaceDTO;
import com.ezeeinfo.response.ProcedureResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class NamespaceService {

	@Autowired
	NamespaceDAOImpl namespaceDao;

	@Cacheable(value = "namespaces")
	public List<NamespaceDTO> getAllNamespaces() {
		log.info("Reached NamespaceService.getAllNamespaces() and Hitting DB to retrieve all namespaces");
		return namespaceDao.getAllNamespaces();
	}

	@Cacheable(value = "namespace", key = "#code")
	public NamespaceDTO getNamespaceByCode(String code) {
		log.info("Reached NamespaceService.getNamespaceByCode() and Hitting DB to retrieve namespace {}", code);
		return namespaceDao.getNamespaceByCode(code);
	}

	@Caching(evict = { @CacheEvict(value = "namespace", allEntries = true),
			@CacheEvict(value = "namespaces", allEntries = true) })
	public ProcedureResponse saveOrUpdate(NamespaceDTO namespaceDto) throws SQLException {
		log.info("Reached NamespaceService.saveOrUpdate() and Hitting DB to do modification");
		return namespaceDao.saveOrUpdate(namespaceDto.getCode(), namespaceDto.getName(),
				namespaceDto.getActiveFlag().getValue(), namespaceDto.getUpdatedBy());
	}
}
