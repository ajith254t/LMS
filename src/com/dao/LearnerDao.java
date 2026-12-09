package com.dao;

import com.dto.CourseDto;

import java.util.List;
import java.util.Map;

public interface LearnerDao {
    List<CourseDto> viewAllCourses();
    boolean enrollInCourse(int learnerId, int courseId, String coupon);
    List<CourseDto> seeAllEnrolledCourses(int learnerId);
    Map<String, List<CourseDto>> viewCoursesByInstructorV1();
}