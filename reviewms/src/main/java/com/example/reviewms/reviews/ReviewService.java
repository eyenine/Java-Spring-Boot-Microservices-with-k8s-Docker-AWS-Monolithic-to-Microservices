package com.example.reviewms.reviews;

import java.util.List;

public interface ReviewService {

    List<Review> getAllReviews( Long companyId);
   // void createReview(@RequestBody Review review, @PathVariable Long companyId);

    void addReview(Review review, Long companyId);

    Review getReviewById(Long reviewId);

    boolean updateReview(long reviewId ,Review review);

    boolean deleteReviewById(Long reviewId);
}
