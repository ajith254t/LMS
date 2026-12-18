package com.dao;

import java.util.List;

import com.model.ProductReview;

public interface ProductReviewDao {
    
    List<ProductReview>  fetchReview(int productId);

    

    
}
