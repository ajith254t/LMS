package com.dao.impl;
import com.dto.CourseInstructorStatDto;
import com.dao.LearnerDao;
import com.dto.CourseDto;
import com.repository.AdminRepository;
import com.utility.DBConnection;
import com.repository.LearnerRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LearnerDaoImpl implements LearnerDao {
    AdminRepository adminRepository = new AdminRepository();
    LearnerRepository learnerRepository = new LearnerRepository();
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
    public List<CourseInstructorStatDto> viewCoursesByInstructorV2() { // group by using SQL
        List<CourseInstructorStatDto> list =  adminRepository.getCourseInstructorStat();
        return list;
    }
    

    
}
   

