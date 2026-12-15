package com.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.dto.CourseDto;
import com.model.Contact;
import com.utility.DBConnection;

public class InstructorRepository {

    public int getInstructorIdByUsername(String username) {
        String sql = """
                SELECT i.id
                FROM instructor i
                JOIN user u ON i.user_id = u.id
                WHERE u.username = ?
                """;

        try (Connection con = DBConnection.dbConnect();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching instructor profile.");
            e.printStackTrace();
        }
        return -1;
    }

    public List<CourseDto> getCoursesByInstructorUsername(String username) {
        List<CourseDto> list = new ArrayList<>();
        String sql = """
                SELECT c.id AS course_id,
                       c.name AS course_name,
                       c.fee,
                       i.name AS instructor_name,
                       d.name AS department_name
                FROM course c
                JOIN instructor i ON c.instructor_id = i.id
                JOIN user u ON i.user_id = u.id
                JOIN department d ON c.department_id = d.id
                WHERE u.username = ?
                ORDER BY c.id
                """;

        try (Connection con = DBConnection.dbConnect();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, username);
            try (ResultSet rst = stmt.executeQuery()) {
                while (rst.next()) {
                    CourseDto dto = new CourseDto(
                            rst.getInt("course_id"),
                            rst.getString("course_name"),
                            rst.getDouble("fee"),
                            rst.getString("instructor_name"),
                            rst.getString("department_name")
                    );
                    list.add(dto);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching instructor courses.");
            e.printStackTrace();
        }
        return list;
    }

    public Contact getInstructorContact(String username) {
        String sql = """
                SELECT c.id, c.main_email, c.primary_contact
                FROM instructor i
                JOIN user u ON i.user_id = u.id
                LEFT JOIN contact c ON i.contact_id = c.id
                WHERE u.username = ?
                """;

        try (Connection con = DBConnection.dbConnect();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Contact contact = new Contact();
                    contact.setId(rs.getLong("id"));
                    contact.setPrimaryEmail(rs.getString("main_email"));
                    contact.setPrimaryContact(rs.getString("primary_contact"));
                    return contact;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading instructor contact.");
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateInstructorContact(String username, String newEmail, String newPhone) {
        String selectSql = """
                SELECT i.id AS instructor_id, i.contact_id
                FROM instructor i
                JOIN user u ON i.user_id = u.id
                WHERE u.username = ?
                """;
        String insertContactSql = """
                INSERT INTO contact (primary_contact, main_email)
                VALUES (?, ?)
                """;
        String updateInstructorContactIdSql = """
                UPDATE instructor
                SET contact_id = ?
                WHERE id = ?
                """;
        String updateContactSql = """
                UPDATE contact
                SET primary_contact = ?, main_email = ?
                WHERE id = ?
                """;

        try (Connection con = DBConnection.dbConnect()) {
            con.setAutoCommit(false);
            try {
                int instructorId;
                int contactId;

                try (PreparedStatement selectStmt = con.prepareStatement(selectSql)) {
                    selectStmt.setString(1, username);
                    try (ResultSet rs = selectStmt.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        instructorId = rs.getInt("instructor_id");
                        contactId = rs.getInt("contact_id");
                        if (rs.wasNull()) {
                            contactId = 0;
                        }
                    }
                }

                if (contactId <= 0) {
                    int newContactId;
                    try (PreparedStatement insertStmt = con.prepareStatement(
                            insertContactSql, Statement.RETURN_GENERATED_KEYS)) {
                        insertStmt.setString(1, newPhone);
                        insertStmt.setString(2, newEmail);
                        insertStmt.executeUpdate();

                        try (ResultSet keys = insertStmt.getGeneratedKeys()) {
                            if (!keys.next()) {
                                con.rollback();
                                return false;
                            }
                            newContactId = keys.getInt(1);
                        }
                    }

                    try (PreparedStatement linkStmt = con.prepareStatement(updateInstructorContactIdSql)) {
                        linkStmt.setInt(1, newContactId);
                        linkStmt.setInt(2, instructorId);
                        linkStmt.executeUpdate();
                    }
                } else {
                    try (PreparedStatement updateStmt = con.prepareStatement(updateContactSql)) {
                        updateStmt.setString(1, newPhone);
                        updateStmt.setString(2, newEmail);
                        updateStmt.setInt(3, contactId);
                        updateStmt.executeUpdate();
                    }
                }

                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                System.out.println("Profile update failed. Transaction rolled back.");
                e.printStackTrace();
                return false;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Database connection error.");
            e.printStackTrace();
            return false;
        }
    }
}