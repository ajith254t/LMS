package com.controller;

import java.util.List;
import java.util.Scanner;

import com.dao.InstructorDao;
import com.dao.impl.InstructorDaoImpl;
import com.dto.CourseDto;
import com.model.Contact;

public class InstructorController {
    private final Scanner sc = new Scanner(System.in);
    private final InstructorDao instructorDao = new InstructorDaoImpl();

    public void process(String username) {
        int instructorId = instructorDao.getInstructorIdByUsername(username);
        if (instructorId == -1) {
            IO.println("No instructor profile found for username: " + username);
            return;
        }

        while (true) {
            IO.println("------------Instructor Dashboard----------");
            IO.println("Instructor: " + username + " | Instructor ID: " + instructorId);
            IO.println("1. Show instructor courses");
            IO.println("2. Edit instructor profile (email & contact)");
            IO.println("0. Exit");
            IO.println("------------------------------------------");

            int input = sc.nextInt();
            sc.nextLine();
            if (input == 0) {
                break;
            }

            switch (input) {
                case 1 -> {
                    List<CourseDto> courses = instructorDao.viewInstructorCourses(username);
                    if (courses.isEmpty()) {
                        IO.println("No courses assigned to " + username);
                    } else {
                        IO.println("===== Instructor Courses =====");
                        courses.forEach(System.out::println);
                    }
                }
                case 2 -> {
                    Contact current = instructorDao.getInstructorContact(username);
                    if (current != null) {
                        IO.println("Current Email: " + current.getPrimaryEmail());
                        IO.println("Current Contact: " + current.getPrimaryContact());
                    }

                    IO.println("Enter new email:");
                    String newEmail = sc.nextLine().trim();

                    IO.println("Enter new primary contact:");
                    String newPhone = sc.nextLine().trim();

                    boolean updated = instructorDao.editInstructorContact(username, newEmail, newPhone);
                    if (updated) {
                        IO.println("Instructor profile updated successfully.");
                    } else {
                        IO.println("Failed to update instructor profile.");
                    }
                }
                default -> IO.println("Invalid input");
            }
        }
    }
}