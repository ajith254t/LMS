package com.repository;

import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.model.Contact;
import com.model.Learner;
import com.model.User;
import com.utility.DBConnection;
import java.sql.*;

public class AuthRepository {

    public Role login(String username, String password)  {

        try (Connection con = DBConnection.dbConnect()) {
               
                String sql = "{CALL login(?,?,?)}";
                
                CallableStatement callableStatement = con.prepareCall(sql);
               
                callableStatement.setString(1, username);
                callableStatement.setString(2, password);

                callableStatement.registerOutParameter(3, Types.VARCHAR);

                
                callableStatement.execute();

                String role = callableStatement.getString(3);
                return Role.valueOf(role);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new InvalidCredentialsException("Invalid credentials");
        }
    }

    public void signUp(Learner learner) throws SQLException {
        Connection con = DBConnection.dbConnect();
        try{
            
            con.setAutoCommit(false);
            
            String sql = "insert into user(username,password, role, isActive) " +
                    "values (?, ?, ?, ?)";
            PreparedStatement pstmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            User user = learner.getUser();
            pstmt.setString(1,user.getUsername());
            pstmt.setString(2,user.getPassword());
            pstmt.setString(3,user.getRole().toString());
            pstmt.setBoolean(4,user.isActive());
            pstmt.executeUpdate(); 
            ResultSet rst = pstmt.getGeneratedKeys(); 
            rst.next(); 
            long userId = rst.getInt(1); 

        
            sql = "insert into contact(primary_contact, main_email) " +
                    "values (?, ?)";
            pstmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            Contact contact = learner.getContact();
            pstmt.setString(1, contact.getPrimaryContact());
            pstmt.setString(2,contact.getPrimaryEmail());

            pstmt.executeUpdate(); 
            rst = pstmt.getGeneratedKeys(); 
            rst.next(); 
            long contactId = rst.getInt(1);

            
            sql = "insert into learner(name,user_id,contact_id) " +
                    "values (?, ?, ?)";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, learner.getName());
            pstmt.setLong(2, userId);
            pstmt.setLong(3, contactId);

            pstmt.executeUpdate();
            con.commit();
        }
        catch(SQLException e){
            con.rollback();
            throw new RuntimeException(e.getMessage());
        }
    }
}