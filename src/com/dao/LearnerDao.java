package com.dao;

import java.util.List;
import java.util.Map;

import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;

public interface LearnerDao {
    int getOrCreateLearnerIdByUsername(String username);
    List<CourseDto> viewAllCourses();
    boolean enrollInCourse(int learnerId, int courseId, String coupon);
    Map<String, List<CourseDto>> viewCoursesByInstructorV1();
    List<CourseDto> seeAllEnrolledCourses(int learnerId);
    List<CourseInstructorStatDto> viewCoursesByInstructorV2();
}