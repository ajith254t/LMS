package com.controller;

import com.dao.AdminDao;
import com.dao.impl.AdminDaoImpl;
import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.enums.Role;
import com.model.Address;
import com.model.Contact;
import com.model.Instructor;
import com.model.User;
//import java.util.stream.Stream;
import java.util.List;
import java.util.Scanner;

public class AdminController {

    Scanner sc = new Scanner(System.in);
    AdminDao adminDao = new AdminDaoImpl();

    public void displayMenu() {
        IO.println("----------ADMIN------------");
        IO.println("1 to onboard instructor");
        IO.println("2 to view course info");
        IO.println("3 to view learner info");
        IO.println("4 to view instructor info");
        IO.println("5 to view course info for specific department");
        IO.println("6 to view course info with sorting options");        
        IO.println("0 to Exit");
        IO.println("---------------------------");
    }

    public void instructorSignUp() {
        sc.nextLine(); 

        IO.println("Enter instructor name: ");
        String name = sc.nextLine();

        IO.println("Enter username: ");
        String username = sc.nextLine();

        IO.println("Enter password: ");
        String password = sc.nextLine();

        IO.println("Enter primary contact: ");
        String phone = sc.nextLine();

        IO.println("Enter main email: ");
        String email = sc.nextLine();

        IO.println("Enter city: ");
        String city = sc.nextLine();

        IO.println("Enter state: ");
        String state = sc.nextLine();

        IO.println("Enter pincode: ");
        String pincode = sc.nextLine();

        IO.println("Enter salary: ");
        double salary = Double.parseDouble(sc.nextLine());

        Address address = new Address();
        address.setCity(city.isBlank() ? "Not Provided" : city);
        address.setState(state.isBlank() ? "Not Provided" : state);
        address.setPincode(pincode.isBlank() ? "Not Provided" : pincode);

        User user = new User(username, password, Role.INSTRUCTOR, true);

        Contact contact = new Contact();
        contact.setPrimaryContact(phone);
        contact.setPrimaryEmail(email);

        Instructor instructor = new Instructor();
        instructor.setName(name);
        instructor.setSalary(salary);
        instructor.setUser(user);
        instructor.setContact(contact);
        instructor.setAddress(address);

        adminDao.onboardInstructor(instructor);
    }

    public List<CourseDto> getCoursesInfo() {
        return adminDao.getCourseInfo();
    }

    public List<LearnerDto> getLearnerInfo() {
        return adminDao.getLearnerInfo();
    }

    public List<InstructorDto> getInstructorInfo() {
        return adminDao.getInstructorInfo();
    }
    public List<CourseDto> getCourseInfoByDepartment() {
        return adminDao.getCourseInfoByDepartment();

    }
     public List<CourseDto> getCourseInfoWithSorting() {
        return adminDao.getCourseInfoWithSorting();
    }
}