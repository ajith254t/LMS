package com.controller;

import java.util.List;
import java.util.Scanner;

import com.dao.ProductReviewDao;
import com.dao.impl.ProductReviewDaoImpl;
import com.model.ProductReview;

public class ProductReviewController {
    ProductReviewDao reviewDao=new ProductReviewDaoImpl();
    public void fetchReview(Scanner sc)
    {
         IO.println("Enter the product ID");
         int productId=sc.nextInt();
         List<ProductReview> reviews=reviewDao.fetchReview(productId);
         for(ProductReview p:reviews)
         {
              IO.println(p);
         }

    }
    
}
