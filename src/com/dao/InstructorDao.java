package com.dao;

import java.util.List;

import com.dto.CourseDto;
import com.model.Contact;

public interface InstructorDao {
    int getInstructorIdByUsername(String username);
    List<CourseDto> viewInstructorCourses(String username);
    Contact getInstructorContact(String username);
    boolean editInstructorContact(String username, String newEmail, String newPhone);
}