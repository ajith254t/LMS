package com.dao.impl;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.dao.LearnerDao;
import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;
import com.repository.AdminRepository;
import com.repository.LearnerRepository;

public class LearnerDaoImpl implements LearnerDao {
    AdminRepository adminRepository = new AdminRepository();
    LearnerRepository learnerRepository = new LearnerRepository();

    @Override
    public int getOrCreateLearnerIdByUsername(String username) {
        return learnerRepository.getOrCreateLearnerIdByUsername(username);
    }

    @Override
    public List<CourseDto> viewAllCourses() {
        return learnerRepository.getAllCourses();
    }

    @Override
    public boolean enrollInCourse(int learnerId, int courseId, String coupon) {
        return learnerRepository.enrollInCourse(learnerId, courseId, coupon);
    }

    @Override
    public Map<String, List<CourseDto>> viewCoursesByInstructorV1() {
        List<CourseDto> listCourses = adminRepository.getCourseInfo();

        return listCourses.stream()
                .collect(Collectors.groupingBy(CourseDto::instructorName));
    }

    @Override
    public List<CourseDto> seeAllEnrolledCourses(int learnerId) {
        return learnerRepository.getEnrolledCoursesByLearnerId(learnerId);
    }

    @Override
    public List<CourseInstructorStatDto> viewCoursesByInstructorV2() {
        return adminRepository.getCourseInstructorStat();
    }
}