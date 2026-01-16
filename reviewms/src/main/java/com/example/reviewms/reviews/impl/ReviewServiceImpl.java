package com.example.reviewms.reviews.impl;

import com.example.reviewms.reviews.Review;
import com.example.reviewms.reviews.ReviewRepository;
import com.example.reviewms.reviews.ReviewService;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ReviewServiceImpl  implements ReviewService {


    private final ReviewRepository  reviewRepository;



    public ReviewServiceImpl(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Override
    public List<Review> getAllReviews(Long companyId) {
        List<Review> review = reviewRepository.findByCompanyId(companyId);
        return review;
    }

    @Override
    public void addReview(Review review, Long companyId) {

            review.setCompanyId(companyId);
            reviewRepository.save(review);

    }

    @Override
    public Review getReviewById(Long reviewId) {
        return reviewRepository.findById(reviewId).orElse(null);
    }

    @Override
    public boolean updateReview(long reviewId, Review updatedReview) {

        Review review= reviewRepository.findById(reviewId).orElse(null);
        if (review != null) {
            review.setTitle(updatedReview.getTitle());
            review.setDescription(updatedReview.getDescription());
            review.setRating(updatedReview.getRating());
            review.setCompanyId(updatedReview.getCompanyId());
            reviewRepository.save(review);
            return true;
        }
        else {
            return false;
        }
    }

    @Override
    public boolean deleteReviewById(Long reviewId) {

        Review review= reviewRepository.findById(reviewId).orElse(null);

        if (review != null) {

            reviewRepository.delete(review);
            return true;
        }
        
        return false;
    }
}
