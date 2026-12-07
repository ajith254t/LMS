package com.repository;

import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.utility.DBConnection;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

public class AuthRepository {

    public Role login(String username, String password) throws InvalidCredentialsException {
        String sql = "{CALL login(?, ?, ?)}";

        try (Connection con = DBConnection.dbConnect();
             CallableStatement callableStatement = con.prepareCall(sql)) {

            callableStatement.setString(1, username);
            callableStatement.setString(2, password);
            callableStatement.registerOutParameter(3, Types.VARCHAR);

            callableStatement.execute();

            String role = callableStatement.getString(3);
            if (role == null) {
                throw new InvalidCredentialsException("Invalid credentials");
            }
           
            return Role.valueOf(role.trim());
            
        } catch (SQLException e) {
            throw new InvalidCredentialsException(e.getMessage());
        }
    }
}