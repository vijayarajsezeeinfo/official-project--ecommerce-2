package com.ezeeinfo.controller;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.ezeeinfo.controller.io.UserIO;
import com.ezeeinfo.dto.NamespaceDTO;
import com.ezeeinfo.dto.RequestUserDTO;
import com.ezeeinfo.dto.ResponseUserDTO;
import com.ezeeinfo.response.ProcedureResponse;
import com.ezeeinfo.service.UserService;

@RestController
@RequestMapping("/user")
public class UserController {

	@Autowired
	UserService userService;

	@RequestMapping(value = "/all", method = RequestMethod.GET)
	public List<ResponseUserDTO> getAllUsers() {
		return userService.getAllUsers();
	}

	@RequestMapping(value = "/code/{code}", method = RequestMethod.GET)
	public ResponseUserDTO getUserByCode(@PathVariable("code") String code) {
		return userService.getUserByCode(code);
	}

	@RequestMapping(value = "/", method = RequestMethod.POST)
	public ResponseEntity<String> saveOrUpdate(@RequestBody UserIO userIo) throws SQLException {

		NamespaceDTO namespaceDTO = NamespaceDTO.builder()
				.code(userIo.getNamespace().getCode() != null ? userIo.getNamespace().getCode() : null)
				.name(userIo.getNamespace().getName()).activeFlag(userIo.getNamespace().getActiveFlag())
				.updatedBy(userIo.getNamespace().getUpdatedBy()).build();

		RequestUserDTO requestUserDto = RequestUserDTO.builder()
				.code(userIo.getCode() != null ? userIo.getCode() : null).username(userIo.getUsername())
				.password(userIo.getPassword()).email(userIo.getEmail()).mobile(userIo.getMobile())
				.role(userIo.getRole()).namespace(namespaceDTO).activeFlag(userIo.getActiveFlag())
				.updatedBy(userIo.getUpdatedBy()).build();

		ProcedureResponse response = userService.saveOrUpdate(requestUserDto);

		String code = response.getPcrCode();
		Integer rowCount = response.getPitRowCount();

		return ResponseEntity.status(HttpStatus.OK)
		        .body("User Code : " + code + ". " + rowCount + " row(s) affected");
	}
}
