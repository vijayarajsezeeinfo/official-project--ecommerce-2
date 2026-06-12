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

import com.ezeeinfo.dao.UserDAO;
import com.ezeeinfo.dto.NamespaceDTO;
import com.ezeeinfo.dto.ResponseUserDTO;
import com.ezeeinfo.dto.enumeration.ActiveFlag;
import com.ezeeinfo.dto.enumeration.Role;
import com.ezeeinfo.exception.EmailAlreadyExistsException;
import com.ezeeinfo.exception.MobileNumberAlreadyExistsException;
import com.ezeeinfo.exception.NamespaceNotFoundException;
import com.ezeeinfo.exception.UserNotFoundException;
import com.ezeeinfo.response.ProcedureResponse;

import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class UserDAOImpl implements UserDAO {

	@Autowired
	DataSource dataSource;

	@Override
	public List<ResponseUserDTO> getAllUsers() {
		log.info("Reached UserDAOImpl.getAllUsers()");
		String sql = "SELECT code, username, email, mobile," + " role, namespace_id, active_flag,updated_by"
				+ " FROM users where active_flag=1 ORDER BY id";

		List<ResponseUserDTO> responseUserDtos = new ArrayList<ResponseUserDTO>();

		Connection connection = null;
		PreparedStatement statement = null;
		ResultSet rs = null;

		try {
			connection = dataSource.getConnection();
			statement = connection.prepareStatement(sql);
			log.info("Executing SQL to retrieve all users");
			rs = statement.executeQuery();

			while (rs.next()) {
				ResponseUserDTO responseUserDto = ResponseUserDTO.builder().code(rs.getString("code"))
						.username(rs.getString("username")).email(rs.getString("email")).mobile(rs.getString("mobile"))
						.role(Role.fromRole(rs.getInt("role"))).namespaceId(rs.getInt("namespace_id"))
						.activeFlag(ActiveFlag.fromActive(rs.getInt("active_flag"))).updatedBy(rs.getInt("updated_by"))
						.build();

				responseUserDtos.add(responseUserDto);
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
		log.info("inside UserDAOImpl.getAllUsers(): SQL Successfully executed to get all users");
		return responseUserDtos;
	}

	@Override
	public ResponseUserDTO getUserByCode(String code) {
		log.info("Reached UserDAOImpl.getUserByCode()");
		String sql = "SELECT code, username, email, mobile," + " role, namespace_id, active_flag,updated_by"
				+ " FROM users WHERE code=? ";

		ResponseUserDTO responseUserDto = null;
		Connection connection = null;
		PreparedStatement statement = null;
		ResultSet rs = null;

		try {

			connection = dataSource.getConnection();
			statement = connection.prepareStatement(sql);
			statement.setString(1, code);
			rs = statement.executeQuery();

			if (!rs.next()) { // if no records found
				log.info("User with code {} is not found",code);
				throw new UserNotFoundException("User with code " + code + " is not found");
			}

			responseUserDto = ResponseUserDTO.builder().code(rs.getString("code")).username(rs.getString("username"))
					.email(rs.getString("email")).mobile(rs.getString("mobile")).role(Role.fromRole(rs.getInt("role")))
					.namespaceId(rs.getInt("namespace_id")).activeFlag(ActiveFlag.fromActive(rs.getInt("active_flag")))
					.updatedBy(rs.getInt("updated_by")).build();

		} catch (SQLException e) {
			log.info("inside UserDAOImpl.getUserByCode() catch: {} ",e.getMessage());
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
		log.info("inside UserDAOImpl.getUserByCode(): SQL Successfully executed to get User {}",code);
		return responseUserDto;
	}

	@Override
	public ProcedureResponse saveOrUpdate(String code, String username, String password, String email, String mobile,
			Integer role, NamespaceDTO namespace, Integer activeFlag, Integer updatedBy) {

		log.info("Reached UserDAOImpl.saveOrUpdate()");
		// =====Before Update, Delete, Reactivate --> check if user is Exists already

		if ((code != null && !code.trim().isEmpty() && !"NULL".equalsIgnoreCase(code.trim()))) {
			log.info("Before Update/Soft Delete/ReActivate checking if the given user is existing or not.");
			getUserByCode(code);
		}

		// =====Before Update, Delete, Reactivate --> check if user is Exists already
		
		

		// Before Inserting checking===============================================
		boolean isInsert = code == null || code.trim().isEmpty() || "NULL".equalsIgnoreCase(code.trim());
		if (isInsert) {
			
			if(activeFlag!=1) {
				log.info("Give active flag as 1 for new User");
				throw new IllegalArgumentException("Give active flag as 1 for new User");
			}
			
			if (isEmailExists(email)) {
				log.info("Given Email {} is already exists",email);
				throw new EmailAlreadyExistsException("Email " + email + " already registered");
			}

			if (isMobileExists(mobile)) {
				log.info("Given Mobile Number {} is already exists",mobile);
				throw new MobileNumberAlreadyExistsException("Mobile Number " + mobile + " is already registered");
			}
		}
		// Before Inserting checking================================================
		
		

		// ==============================================================================
		// ==============GETTING NAMESPACE ID from CODE=======================
		// ==============================================================================
		
		String sql = "SELECT id FROM namespace WHERE code =?";

		Connection connection = null;
		PreparedStatement statement = null;
		ResultSet rs = null;
		Integer namespaceId = null;
		try {
			connection = dataSource.getConnection();
			statement = connection.prepareStatement(sql);
			statement.setString(1, namespace.getCode());
			rs = statement.executeQuery();

			if (!rs.next()) { // if no records found
				throw new NamespaceNotFoundException("Namespace with code " + namespace.getCode() + " is not found");
			}

			namespaceId = rs.getInt("id");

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
		
		// ==============================================================================
		// ==============GETTING NAMESPACE ID from CODE=======================
		// ==============================================================================

		// after validating we are proceeding further;
		Connection connection2 = null;
		java.sql.CallableStatement stmt = null;

		try {

			connection2 = dataSource.getConnection();
			stmt = connection2.prepareCall("{CALL EZEE_SP_USER_IUD(?,?,?,?,?,?,?,?,?,?,?)}");
			stmt.setString(1, code);
			stmt.setString(2, username);
			stmt.setString(3, password);
			stmt.setString(4, email);
			stmt.setString(5, mobile);
			stmt.setInt(6, role);
			stmt.setInt(7, namespaceId); // NAMESPACE ID USED HERE
			stmt.setInt(8, activeFlag);
			stmt.setInt(9, updatedBy);
			stmt.setInt(10, 0);

			stmt.registerOutParameter(1, Types.VARCHAR);
			stmt.registerOutParameter(11, Types.INTEGER);
			
			log.info("Executing  EZEE_SP_USER_IUD to do changes");
			stmt.execute();
			log.info("EZEE_SP_USER_IUD Successfully executed");
			return ProcedureResponse.builder().pcrCode(stmt.getString(1)).pitRowCount(stmt.getInt(11)).build();

		} catch (SQLException e) {
			log.info("Failed to execute EZEE_SP_USER_IUD", e);
			throw new RuntimeException("Failed to execute EZEE_SP_USER_IUD", e);
		} finally {

			try {
				if (stmt != null) {
					stmt.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}

			try {
				if (connection2 != null) {
					connection2.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

	}

	@Override
	public boolean isEmailExists(String email) {

		String sql = "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?)";

		Connection connection = null;
		PreparedStatement statement = null;
		ResultSet rs = null;

		try {

			connection = dataSource.getConnection();
			statement = connection.prepareStatement(sql);
			statement.setString(1, email);

			rs = statement.executeQuery();

			return rs.next(); // if email already exists it will return true

		} catch (SQLException e) {
            log.info("Failed to validate email", e);
			throw new RuntimeException("Failed to validate email", e);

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

	@Override
	public boolean isMobileExists(String mobile) {

		String sql = "SELECT 1 FROM users WHERE mobile = ?";

		Connection connection = null;
		PreparedStatement statement = null;
		ResultSet rs = null;

		try {

			connection = dataSource.getConnection();
			statement = connection.prepareStatement(sql);
			statement.setString(1, mobile);

			rs = statement.executeQuery();

			return rs.next();

		} catch (SQLException e) {
            log.info("Failed to validate mobile", e);
			throw new RuntimeException("Failed to validate mobile", e);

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