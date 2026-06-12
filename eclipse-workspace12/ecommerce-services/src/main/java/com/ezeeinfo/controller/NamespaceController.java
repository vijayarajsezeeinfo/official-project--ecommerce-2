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

import com.ezeeinfo.controller.io.NamespaceIO;
import com.ezeeinfo.dto.NamespaceDTO;
import com.ezeeinfo.response.ProcedureResponse;
import com.ezeeinfo.service.NamespaceService;

@RestController
@RequestMapping("/namespace")
public class NamespaceController {

	@Autowired
	NamespaceService namespaceService;

	@RequestMapping(value = "/all", method = RequestMethod.GET)
	public List<NamespaceDTO> getAllNamespaces() {
		return namespaceService.getAllNamespaces();
	}

	@RequestMapping(value = "/code/{code}", method = RequestMethod.GET)
	public NamespaceDTO getNamespaceByCode(@PathVariable("code") String code) {
		return namespaceService.getNamespaceByCode(code);
	}

	@RequestMapping(value = "/", method = RequestMethod.POST)
	public ResponseEntity<String> saveOrUpdate(@RequestBody NamespaceIO namespaceIo) throws SQLException {
		NamespaceDTO namespaceDto = NamespaceDTO.builder()
				.code(namespaceIo.getCode() != null ? namespaceIo.getCode() : null).name(namespaceIo.getName())
				.activeFlag(namespaceIo.getActiveFlag()).updatedBy(namespaceIo.getUpdatedBy()).build();

		ProcedureResponse response = namespaceService.saveOrUpdate(namespaceDto);

		String code = response.getPcrCode();
		Integer rowCount = response.getPitRowCount();

		return ResponseEntity.status(HttpStatus.OK)
				.body("Namespace Code : " + code + ". " + rowCount + " row(s) affected");
	}
}
