package com.dao.impl;

import com.dao.AdminDao;
import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.repository.AdminRepository;
import com.dto.LearnerDto;
import com.model.Instructor;

import java.util.List;

public class AdminDaoImpl implements AdminDao {
    AdminRepository adminRepository = new AdminRepository();

    @Override
    public void onboardInstructor(Instructor instructor) {
        adminRepository.onboardInstructor(instructor);
    }
    
    @Override
    public List<CourseDto> getCourseInfo() {
        return adminRepository.getCourseInfo();
    }
     @Override
    public List<LearnerDto> getLearnerInfo() {
        return  adminRepository.getLearnerInfo();
    }
    @Override
public List<InstructorDto> getInstructorInfo() {
    return adminRepository.getInstructorInfo();
     }
     @Override
    public List<CourseDto> getCourseInfoByDepartment() {
        List<CourseDto> list = adminRepository.getCourseInfo(); 
        

        List<String> listDept =
                list.stream()   
                        .map(c-> c.departmentName())  
                        .distinct() 
                        .toList(); 

        int count = 1;
        for(String dept : listDept){
            IO.println("Press " + count++ + " for " + dept);
        }

        return null;
    }

}