package com.example.FirstJobApplication.reviews;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/companies/{companyId}")
public class ReviewController {

    private ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/reviews")
    public ResponseEntity<List<Review>> getReviews(@PathVariable Long companyId) {
        return new ResponseEntity<>(reviewService.getAllReviews(companyId),HttpStatus.OK);
    }

    @PostMapping("/reviews")
    public ResponseEntity<String> addReview(@RequestBody Review review, @PathVariable Long companyId) {
        reviewService.addReview(review,companyId);
        return new ResponseEntity<>("Review created",HttpStatus.CREATED);

    }

    @GetMapping("/reviews/{reviewId}")
    public ResponseEntity<Review> getReviewById(@PathVariable Long reviewId, @PathVariable Long companyId) {
        Review review = reviewService.getReviewById(reviewId, companyId);
        if (review != null) {
            return new ResponseEntity<>(review, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PutMapping("/reviews/{reviewId}")
    public ResponseEntity<String> updateReview(@PathVariable Long reviewId,
                                               @RequestBody Review review,
                                               @PathVariable Long companyId) {


        boolean result = reviewService.updateReview(reviewId,review,companyId);
        if (result) {
            return new ResponseEntity<>("Review updated",HttpStatus.OK);
        }
        else {
            return new ResponseEntity<>("Review not found",HttpStatus.NOT_FOUND);
        }
    }


    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<String> deleteReview(@PathVariable Long reviewId, @PathVariable Long companyId) {
        boolean isReviewDeleted = reviewService.deleteReviewById(reviewId,companyId);
        if (isReviewDeleted) {
            return new ResponseEntity<>("Review deleted",HttpStatus.OK);
        }
        else {
            return new ResponseEntity<>("Review not found",HttpStatus.NOT_FOUND);
        }
    }


}
