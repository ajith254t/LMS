package com.dao;
import com.enums.SortDirection;
import java.util.List;
import com.dto.CourseDto;
import com.model.Student;
public interface MySampleDao {
    int sum(int x,int y);
    String computeGrade(List<Double> list);
    List<String> getCityFromStudentList(List<Student> list);
    long countStudentsByCity(List<Student> list,String city);
    List<Student> sortStudentByAge(List<Student> list, SortDirection dierction);

}