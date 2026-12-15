package com.dao.impl;

import java.util.List;

import com.dao.InstructorDao;
import com.dto.CourseDto;
import com.model.Contact;
import com.repository.InstructorRepository;

public class InstructorDaoImpl implements InstructorDao {
    private final InstructorRepository instructorRepository = new InstructorRepository();

    @Override
    public int getInstructorIdByUsername(String username) {
        return instructorRepository.getInstructorIdByUsername(username);
    }

    @Override
    public List<CourseDto> viewInstructorCourses(String username) {
        return instructorRepository.getCoursesByInstructorUsername(username);
    }

    @Override
    public Contact getInstructorContact(String username) {
        return instructorRepository.getInstructorContact(username);
    }

    @Override
    public boolean editInstructorContact(String username, String newEmail, String newPhone) {
        return instructorRepository.updateInstructorContact(username, newEmail, newPhone);
    }
}
