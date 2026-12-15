package com.controller;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.dao.LearnerDao;
import com.dao.impl.LearnerDaoImpl;
import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;

public class LearnerController {
    Scanner sc = new Scanner(System.in);
    LearnerDao learnerDao = new LearnerDaoImpl();

    public void process(String username) {
        int learnerId = learnerDao.getOrCreateLearnerIdByUsername(username);
        if (learnerId == -1) {
            IO.println("Could not load or create learner profile for: " + username);
            return;
        }

        while (true) {
            IO.println("--------------Learner Dashboard-----------");
            IO.println("Learner: " + username + " | Learner ID: " + learnerId);
            IO.println("1 to see all enrolled courses");
            IO.println("2 to enroll in a course");
            IO.println("3. View Courses by Instructor");
            IO.println("4. View Courses & Instructor Stat");
            IO.println("0. Exit");
            IO.println("------------------------------------------");

            int input = sc.nextInt();
            sc.nextLine();
            if (input == 0) {
                break;
            }

            switch (input) {
                case 1 -> {
                    List<CourseDto> enrolledCourses = learnerDao.seeAllEnrolledCourses(learnerId);
                    if (enrolledCourses.isEmpty()) {
                        IO.println("No enrolled courses found for Learner ID: " + learnerId);
                    } else {
                        IO.println("===== Enrolled Courses =====");
                        enrolledCourses.forEach(System.out::println);
                    }
                }
                case 2 -> {
                    List<CourseDto> courses = learnerDao.viewAllCourses();
                    if (courses.isEmpty()) {
                        IO.println("No courses available.");
                    } else {
                        IO.println("===== Available Courses =====");
                        courses.forEach(System.out::println);

                        IO.println("Enter Course ID to enroll:");
                        int courseId = sc.nextInt();
                        sc.nextLine(); 

                        IO.println("Enter Coupon Code (or press Enter for none):");
                        String coupon = sc.nextLine();

                        boolean enrolled = learnerDao.enrollInCourse(learnerId, courseId, coupon);
                        if (enrolled) {
                            IO.println("Enrolled successfully in Course ID: " + courseId);
                        } else {
                            IO.println("Could not enroll. Invalid Course ID or already enrolled.");
                        }
                    }
                }
                case 3 -> {
                    Map<String, List<CourseDto>> map = learnerDao.viewCoursesByInstructorV1();
                    for (String key : map.keySet()) {
                        IO.println("Instructor: " + key.toUpperCase());
                        List<CourseDto> list = map.get(key);
                        IO.println("=====courses taught by instructor===== " + key);
                        list.forEach(System.out::println);
                    }
                }
                case 4 -> {
                    List<CourseInstructorStatDto> listDto = learnerDao.viewCoursesByInstructorV2();
                    listDto.forEach(System.out::println);
                }
                default -> IO.println("Invalid input");
            }
        }
    }
}