package com.dao.impl;

import java.util.List;

import com.dao.ProductReviewDao;
import com.model.ProductReview;
import com.repository.ProductReviewRepository;

public class ProductReviewDaoImpl implements ProductReviewDao{
    ProductReviewRepository prr=new ProductReviewRepository();
    @Override
    public List<ProductReview> fetchReview(int productId)
    {
       return  prr.getReviewsByProductId(productId);

    }
    
}
