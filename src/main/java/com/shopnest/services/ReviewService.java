package com.shopnest.service;

import com.shopnest.dao.ReviewDAO;
import com.shopnest.models.Review;

import java.util.List;

public class ReviewService {

    private final ReviewDAO reviewDAO = new ReviewDAO();

    public boolean addReview(Review review) {

        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        return reviewDAO.addReview(review);
    }

    public List<Review> getByProduct(int productId) {
        return reviewDAO.getReviewsByProduct(productId);
    }
}