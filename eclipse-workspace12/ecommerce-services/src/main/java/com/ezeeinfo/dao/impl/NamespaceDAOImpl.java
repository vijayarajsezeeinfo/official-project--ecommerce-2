package com.ezeeinfo.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.ezeeinfo.dao.NamespaceDAO;
import com.ezeeinfo.dto.NamespaceDTO;
import com.ezeeinfo.dto.enumeration.ActiveFlag;
import com.ezeeinfo.exception.NamespaceAlreadyExistsException;
import com.ezeeinfo.exception.NamespaceNotFoundException;
import com.ezeeinfo.response.ProcedureResponse;

import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class NamespaceDAOImpl implements NamespaceDAO {

	@Autowired
	private DataSource dataSource;

	@Override
	public List<NamespaceDTO> getAllNamespaces() {
		log.info("Reached NamespaceDAOImpl.getAllNamespaces()");

		List<NamespaceDTO> namespaces = new ArrayList<NamespaceDTO>();

		String sql = "SELECT code, name, active_flag, updated_by FROM namespace where active_flag=1 ORDER BY id";

		Connection connection = null;
		PreparedStatement statement = null;
		ResultSet rs = null;
		try {
			connection = dataSource.getConnection();
			statement = connection.prepareStatement(sql);
			log.info("Executing SQL to retrieve all namespaces");
			rs = statement.executeQuery();
			while (rs.next()) {
				NamespaceDTO namespaceDto = NamespaceDTO.builder().code(rs.getString("code")).name(rs.getString("name"))
						.activeFlag(ActiveFlag.fromActive(rs.getInt("active_flag"))).updatedBy(rs.getInt("updated_by"))
						.build();

				namespaces.add(namespaceDto);
			}

		} catch (SQLException e) {
			e.printStackTrace();
		} finally {

			try {
				if (rs != null) {
					rs.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (statement != null) {
					statement.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (connection != null) {
					connection.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

		log.info("inside NamespaceDAOImpl.getAllNamespaces(): SQL Successfully executed to get all namespaces");
		return namespaces;
	}

	@Override
	public NamespaceDTO getNamespaceByCode(String code) {
		log.info("Reached NamespaceDAOImpl.getNamespaceByCode()");

		String sql = "SELECT code, name, active_flag, updated_by FROM namespace WHERE code=?";

		NamespaceDTO namespaceDto = null;

		Connection connection = null;
		PreparedStatement statement = null;
		ResultSet rs = null;

		try {
			connection = dataSource.getConnection();
			statement = connection.prepareStatement(sql);
			statement.setString(1, code);
			rs = statement.executeQuery();

			if (!rs.next()) { // if no records found
				log.info("Namespace with code {} is not found", code);
				throw new NamespaceNotFoundException("Namespace with code " + code + " is not found");
			}

			namespaceDto = NamespaceDTO.builder().code(rs.getString("code")).name(rs.getString("name"))
					.activeFlag(ActiveFlag.fromActive(rs.getInt("active_flag"))).updatedBy(rs.getInt("updated_by"))
					.build();

		} catch (SQLException e) {
			log.info("inside NamespaceDTO getNamespaceByCode() catch: {} ", e.getMessage());
		} finally {

			try {
				if (rs != null) {
					rs.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (statement != null) {
					statement.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (connection != null) {
					connection.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

		log.info("inside NamespaceDAOImpl.getNamespaceByCode(): SQL Successfully executed to get namespace {}", code);
		return namespaceDto;
	}

	@Override
	public ProcedureResponse saveOrUpdate(String code, String name, Integer activeFlag, Integer updatedBy) {
		log.info("Reached NamespaceDAOImpl.saveOrUpdate()");

		// ===Before Update, Delete, Reactivate > check namespace is Exists already

		if ((code != null && !code.trim().isEmpty() && !"NULL".equalsIgnoreCase(code.trim()))) {
			log.info("Before Update/Soft Delete/ReActivate checking if the given namespace is existing or not.");
			getNamespaceByCode(code); // when we try to update / soft delete / reactivate, check if the code is valid
		}

		// ===Before Update, Delete, Reactivate > check namespace is Exists already

		// Before Inserting checking, if namespace name is already exists or not====
		boolean isInsert = code == null || code.trim().isEmpty() || "NULL".equalsIgnoreCase(code.trim());
		
		if (isInsert) {
			
			if(activeFlag!=1) {
				log.info("Give active flag as 1 for new Namespace");
				throw new IllegalArgumentException("Give active flag as 1 for new Namespace");
			}
			
			boolean exists = isNamespaceNameExists(name);
			log.info("Namespace exists = {}", exists);

			if (exists) {
				throw new NamespaceAlreadyExistsException("Namespace " + name + " Already Exists");
			}
		}
		// Before Inserting checking, if namespace name is already exists or not==

		// after validating we are proceeding further;

		Connection connection = null;
		java.sql.CallableStatement stmt = null;

		try {
			connection = dataSource.getConnection();
			stmt = connection.prepareCall("{CALL EZEE_SP_NAMESPACE_IUD(?,?,?,?,?,?)}");
			stmt.setString(1, code);
			stmt.setString(2, name);
			stmt.setInt(3, activeFlag);
			stmt.setInt(4, updatedBy);
			stmt.setInt(5, 0);

			stmt.registerOutParameter(1, Types.VARCHAR);
			stmt.registerOutParameter(6, Types.INTEGER);

			log.info("Executing  EZEE_SP_NAMESPACE_IUD to do changes");
			stmt.execute();
			log.info("EZEE_SP_NAMESPACE_IUD Successfully executed");
			return ProcedureResponse.builder().pcrCode(stmt.getString(1)).pitRowCount(stmt.getInt(6)).build();

		} catch (SQLException e) {
			log.info("Failed to execute EZEE_SP_NAMESPACE_IUD. Exception: ", e);
			throw new RuntimeException("Failed to execute EZEE_SP_NAMESPACE_IUD", e);

		} finally {

			try {
				if (stmt != null) {
					stmt.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (connection != null) {
					connection.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

	}

	@Override
	public boolean isNamespaceNameExists(String name) {
		String sql = "SELECT 1 FROM namespace WHERE LOWER(`name`) = LOWER(?)";

		Connection connection = null;
		PreparedStatement statement = null;
		ResultSet rs = null;

		try {
			
			connection = dataSource.getConnection();
			statement = connection.prepareStatement(sql);
			statement.setString(1, name);
			log.info("Checking namespace name [{}]", name);
			rs = statement.executeQuery();
			boolean exists = rs.next();
			log.info("Database returned exists = {}", exists);
			return exists; // if name already exists it will return true
			

		} catch (SQLException e) {
			log.info("Failed to validate namespace name", e);
			throw new RuntimeException("Failed to validate namespace name", e);
		} finally {

			try {
				if (rs != null)
					rs.close();
			} catch (SQLException e) {
			}
			try {
				if (statement != null)
					statement.close();
			} catch (SQLException e) {
			}
			try {
				if (connection != null)
					connection.close();
			} catch (SQLException e) {
			}
		}
	}
}