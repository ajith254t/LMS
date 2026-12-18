package com.model;

public class ProductReview {
    private int id;
    private int rating;
    private String reviewText;
    private int productId;
    public ProductReview() {
    }
    public ProductReview(int id, int rating, String reviewText, int productId) {
        this.id = id;
        this.rating = rating;
        this.reviewText = reviewText;
        this.productId = productId;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public int getRating() {
        return rating;
    }
    public void setRating(int rating) {
        this.rating = rating;
    }
    public String getReviewText() {
        return reviewText;
    }
    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }
    public int getProductId() {
        return productId;
    }
    public void setProductId(int productId) {
        this.productId = productId;
    }
    @Override
    public String toString() {
        return "ProductReview [id=" + id + ", rating=" + rating + ", reviewText=" + reviewText + ", productId="
                + productId + "]";
    }
    

    
    
}
