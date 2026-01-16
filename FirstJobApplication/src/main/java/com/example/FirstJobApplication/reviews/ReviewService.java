package com.example.FirstJobApplication.reviews;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface ReviewService {

    List<Review> getAllReviews( Long companyId);
   // void createReview(@RequestBody Review review, @PathVariable Long companyId);

    void addReview(Review review, Long companyId);

    Review getReviewById(Long reviewId, Long companyId);

    boolean updateReview(long reviewId ,Review review, Long companyId);

    boolean deleteReviewById(Long reviewId, Long companyId);
}
