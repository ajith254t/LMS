package com.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.model.ProductReview;
import com.utility.DBConnection;



public class ProductReviewRepository {
    public List<ProductReview> getReviewsByProductId(int productId)
    {
        List<ProductReview> reviews=new ArrayList<>();
        String sql="select id,rating,review_text,product_id from review where product_id=?";
        try(Connection con = DBConnection.dbConnect())
        {
            PreparedStatement call=con.prepareStatement(sql);
            call.setInt(1, productId);
            try(ResultSet rs=call.executeQuery())
            {
                while(rs.next())
                {
                    ProductReview review=new ProductReview(
                    rs.getInt("id"),
                    rs.getInt("rating"),
                    rs.getString("review_text"),
                    rs.getInt("product_id") 
                );
                    reviews.add(review);
                }
            }
            }catch(Exception e)
            {
                IO.println(e.getMessage());
            }
            return reviews;
        }
    }
    

