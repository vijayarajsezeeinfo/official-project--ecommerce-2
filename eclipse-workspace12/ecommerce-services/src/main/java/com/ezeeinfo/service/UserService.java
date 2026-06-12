package com.ezeeinfo.service;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.ezeeinfo.dao.impl.UserDAOImpl;
import com.ezeeinfo.dto.RequestUserDTO;
import com.ezeeinfo.dto.ResponseUserDTO;
import com.ezeeinfo.response.ProcedureResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserService {

	@Autowired
	UserDAOImpl userDao;

	@Cacheable(value = "users")
	public List<ResponseUserDTO> getAllUsers() {
		log.info("Reached UserService.getAllUsers() and Hitting DB to retrieve all users");
		return userDao.getAllUsers();
	}

	@Cacheable(value = "user", key = "#code")
	public ResponseUserDTO getUserByCode(String code) {
		log.info("Reached UserService.getUserByCode() and Hitting DB to retrieve user {}",code);
		return userDao.getUserByCode(code);
	}

	@Caching(evict = { @CacheEvict(value = "user", allEntries = true),
			@CacheEvict(value = "users", allEntries = true) })
	public ProcedureResponse saveOrUpdate(RequestUserDTO requestUserDto) throws SQLException {
		log.info("Reached UserService.saveOrUpdate() and Hitting DB to do modification");
		return userDao.saveOrUpdate(requestUserDto.getCode(), requestUserDto.getUsername(),
				requestUserDto.getPassword(), requestUserDto.getEmail(), requestUserDto.getMobile(),
				requestUserDto.getRole().getValue(), requestUserDto.getNamespace(),
				requestUserDto.getActiveFlag().getValue(), requestUserDto.getUpdatedBy());
	}
}
