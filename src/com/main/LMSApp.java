package com.main;

import java.util.Scanner;

import com.controller.AuthController;
import com.controller.ProductReviewController;

public class LMSApp {
    void main(){
        Scanner sc = new Scanner(System.in);
        AuthController authController = new AuthController();
        while(true){
            authController.displayMenu();
            int input = sc.nextInt();
            if(input == 0 )

                break;
            switch(input){
                case 1-> {
                    authController.login();
                }
                case 2-> {
                    authController.signUp();
                    IO.println("SignUp success , please login");
                }
                case 3->
                {
                    ProductReviewController p=new ProductReviewController();
                    p.fetchReview(sc);
                }
                default-> {}
            }
        }
        sc.close();
    }
}