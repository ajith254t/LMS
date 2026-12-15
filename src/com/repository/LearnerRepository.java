package com.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.dto.CourseDto;
import com.utility.DBConnection;

public class LearnerRepository {

    public int getOrCreateLearnerIdByUsername(String username) {
        String getUserIdSql = "SELECT id FROM user WHERE username = ?";
        String selectLearnerSql = "SELECT id FROM learner WHERE user_id = ?";
        String insertLearnerSql = """
                INSERT INTO learner (name, user_id, contact_id, address_id)
                VALUES (?, ?, NULL, NULL)
                """;

        try (Connection con = DBConnection.dbConnect()) {
            int userId;
            try (PreparedStatement userStmt = con.prepareStatement(getUserIdSql)) {
                userStmt.setString(1, username);
                try (ResultSet rs = userStmt.executeQuery()) {
                    if (!rs.next()) {
                        return -1;
                    }
                    userId = rs.getInt("id");
                }
            }

            try (PreparedStatement selectStmt = con.prepareStatement(selectLearnerSql)) {
                selectStmt.setInt(1, userId);
                try (ResultSet rs = selectStmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("id");
                    }
                }
            }

            try (PreparedStatement insertStmt = con.prepareStatement(
                    insertLearnerSql, Statement.RETURN_GENERATED_KEYS)) {
                insertStmt.setString(1, username);
                insertStmt.setInt(2, userId);
                insertStmt.executeUpdate();

                try (ResultSet keys = insertStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading or creating learner profile.");
            e.printStackTrace();
        }
        return -1;
    }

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

    public List<CourseDto> getAllCourses() {
        List<CourseDto> list = new ArrayList<>();
        String sql = """
                SELECT c.id AS course_id,
                       c.name AS course_name,
                       c.fee,
                       i.name AS instructor_name,
                       d.name AS department_name
                FROM course c
                JOIN instructor i ON c.instructor_id = i.id
                JOIN department d ON c.department_id = d.id
                ORDER BY c.id
                """;

        try (Connection con = DBConnection.dbConnect();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rst = stmt.executeQuery()) {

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
            e.printStackTrace();
        }
        return list;
    }

    public boolean enrollInCourse(int learnerId, int courseId, String coupon) {
        String checkLearnerSql = "SELECT 1 FROM learner WHERE id = ?";
        String checkCourseSql = "SELECT fee FROM course WHERE id = ?";
        String checkDuplicateSql = "SELECT 1 FROM learner_course WHERE learner_id = ? AND course_id = ?";
        String insertSql = """
                INSERT INTO learner_course
                    (date_of_enroll, amount_paid, coupon, discount, learner_id, course_id)
                VALUES (CURDATE(), ?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.dbConnect()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement learnerStmt = con.prepareStatement(checkLearnerSql)) {
                    learnerStmt.setInt(1, learnerId);
                    try (ResultSet rs = learnerStmt.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                double fee;
                try (PreparedStatement courseStmt = con.prepareStatement(checkCourseSql)) {
                    courseStmt.setInt(1, courseId);
                    try (ResultSet rs = courseStmt.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        fee = rs.getDouble("fee");
                    }
                }

                try (PreparedStatement dupStmt = con.prepareStatement(checkDuplicateSql)) {
                    dupStmt.setInt(1, learnerId);
                    dupStmt.setInt(2, courseId);
                    try (ResultSet rs = dupStmt.executeQuery()) {
                        if (rs.next()) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                String cleanCoupon = (coupon == null || coupon.isBlank()) ? null : coupon.trim();
                int discount = "OFF500".equalsIgnoreCase(cleanCoupon) ? (int) Math.min(500.0, fee) : 0;
                double amountPaid = Math.max(0.0, fee - discount);

                int rows;
                try (PreparedStatement insertStmt = con.prepareStatement(insertSql)) {
                    insertStmt.setDouble(1, amountPaid);
                    insertStmt.setString(2, cleanCoupon);
                    insertStmt.setInt(3, discount);
                    insertStmt.setInt(4, learnerId);
                    insertStmt.setInt(5, courseId);
                    rows = insertStmt.executeUpdate();
                }

                con.commit();
                return rows > 0;
            } catch (SQLException e) {
                con.rollback();
                System.out.println("Enrollment failed. Transaction rolled back.");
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