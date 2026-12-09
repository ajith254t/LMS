package com.repository;

import com.dto.CourseDto;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LearnerRepository {

    public List<CourseDto> getEnrolledCoursesByLearnerId(int learnerId) {
        List<CourseDto> list = new ArrayList<>();
        String sql = """
                SELECT c.id AS course_id,
                       c.name AS course_name,
                       c.fee,
                       i.name AS instructor_name,
                       d.name AS department_name
                FROM learner_course lc
                JOIN course c ON lc.course_id = c.id
                JOIN instructor i ON c.instructor_id = i.id
                JOIN department d ON c.department_id = d.id
                WHERE lc.learner_id = ?
                ORDER BY lc.date_of_enroll, lc.id
                """;

        try (Connection con = DBConnection.dbConnect();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, learnerId);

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
            System.out.println("Operation denied");
            e.printStackTrace();
        }
        return list;
    }

    
}