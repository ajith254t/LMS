package com.repository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.model.Instructor;
import com.utility.DBConnection;

public class AdminRepository {

    public void onboardInstructor(Instructor instructor) {
        String insertUserSql = """
                INSERT INTO user (username, password, role, isActive)
                VALUES (?, ?, ?, ?)
                """;

        String insertContactSql = """
                INSERT INTO contact (primary_contact, main_email)
                VALUES (?, ?)
                """;

        String insertAddressSql = """
                INSERT INTO address (city, state, pincode)
                VALUES (?, ?, ?)
                """;

        String insertInstructorSql = """
                INSERT INTO instructor (name, salary, user_id, contact_id, address_id)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.dbConnect()) {
            con.setAutoCommit(false);

            try {
                int userId;
                try (PreparedStatement userStmt = con.prepareStatement(insertUserSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    userStmt.setString(1, instructor.getUser().getUsername());
                    userStmt.setString(2, instructor.getUser().getPassword());
                    userStmt.setString(3, instructor.getUser().getRole().name());
                    userStmt.setBoolean(4, instructor.getUser().isActive());
                    userStmt.executeUpdate();

                    try (ResultSet keys = userStmt.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to retrieve generated user ID.");
                        }
                        userId = keys.getInt(1);
                    }
                }

                int contactId;
                try (PreparedStatement contactStmt = con.prepareStatement(insertContactSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    contactStmt.setString(1, instructor.getContact().getPrimaryContact());
                    contactStmt.setString(2, instructor.getContact().getPrimaryEmail());
                    contactStmt.executeUpdate();

                    try (ResultSet keys = contactStmt.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to retrieve generated contact ID.");
                        }
                        contactId = keys.getInt(1);
                    }
                }

                int addressId;
                try (PreparedStatement addressStmt = con.prepareStatement(insertAddressSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    addressStmt.setString(1, instructor.getAddress().getCity());
                    addressStmt.setString(2, instructor.getAddress().getState());
                    addressStmt.setString(3, instructor.getAddress().getPincode());
                    addressStmt.executeUpdate();

                    try (ResultSet keys = addressStmt.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to retrieve generated address ID.");
                        }
                        addressId = keys.getInt(1);
                    }
                }

                try (PreparedStatement instructorStmt = con.prepareStatement(insertInstructorSql)) {
                    instructorStmt.setString(1, instructor.getName());
                    instructorStmt.setDouble(2, instructor.getSalary());
                    instructorStmt.setInt(3, userId);
                    instructorStmt.setInt(4, contactId);
                    instructorStmt.setInt(5, addressId);
                    instructorStmt.executeUpdate();
                }

                con.commit();
                IO.println("Instructor onboarded successfully.");
            } catch (SQLException e) {
                con.rollback();
                System.out.println("Onboarding failed. Transaction rolled back.");
                e.printStackTrace();
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Database connection error.");
            e.printStackTrace();
        }
    }

    public List<CourseDto> getCourseInfo() {
        List<CourseDto> list = new ArrayList<>();
        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select c.id as course_id,
                    c.name as course_name,
                    c.fee,
                    i.name as instructor_name,
                    d.name as department_name
                    from course c
                    JOIN instructor i ON c.instructor_id = i.id
                    JOIN department d ON c.department_id = d.id
                    """;

            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst = stmt.executeQuery();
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
        } catch (SQLException e) {
            System.out.println("Operation denied");
            // e.printStackTrace();
        }
        return list;
    }

    public List<LearnerDto> getLearnerInfo() {
        List<LearnerDto> list = new ArrayList<>();

        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select l.id as id,
                    l.name as name,
                    u.username as username,
                    c.main_email as email,
                    coalesce(a.city , 'Not Provided') as city
                    from learner l
                    LEFT JOIN user u ON l.user_id = u.id
                    LEFT JOIN contact c ON l.contact_id = c.id
                    LEFT JOIN address a ON l.address_id = a.id;
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst = stmt.executeQuery();
            while (rst.next()) {
                LearnerDto dto = new LearnerDto(
                        rst.getInt("id"),
                        rst.getString("name"),
                        rst.getString("username"),
                        rst.getString("email"),
                        rst.getString("city")
                );
                list.add(dto);
            }
        } catch (SQLException e) {
            System.out.println("Operation denied");
            e.printStackTrace();
        }
        return list;
    }

    public List<InstructorDto> getInstructorInfo() {
        List<InstructorDto> list = new ArrayList<>();

        try (Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select i.id as id,
                    i.name as name,
                    u.username as username,
                    c.main_email as email,
                    coalesce(a.city, 'Not Provided') as city
                    from instructor i
                    LEFT JOIN user u ON i.user_id = u.id
                    LEFT JOIN contact c ON i.contact_id = c.id
                    LEFT JOIN address a ON i.address_id = a.id;
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst = stmt.executeQuery();
            while (rst.next()) {
                InstructorDto dto = new InstructorDto(
                        rst.getInt("id"),
                        rst.getString("name"),
                        rst.getString("username"),
                        rst.getString("email"),
                        rst.getString("city")
                );
                list.add(dto);
            }
        } catch (SQLException e) {
            System.out.println("Operation denied");
            e.printStackTrace();
        }
        return list;
    }

     public List<CourseInstructorStatDto> getCourseInstructorStat()  {
        List<CourseInstructorStatDto> list = new ArrayList<>();

        try(Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select i.name, count(c.id) as num_of_courses
                    from course c
                    JOIN instructor i ON c.instructor_id = i.id
                    group by i.name
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst =  stmt.executeQuery();
            while(rst.next()){
                CourseInstructorStatDto dto = new CourseInstructorStatDto(
                        rst.getString("name"),
                        rst.getInt("num_of_courses")
                );
                list.add(dto);
            }

        }
        catch(Exception e){
            e.printStackTrace();
            System.out.println(e.getMessage());
        }
        return list;
    }

}