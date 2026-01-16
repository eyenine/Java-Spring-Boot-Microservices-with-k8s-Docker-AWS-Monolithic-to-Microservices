package com.example.reviewms.reviews;

import com.example.reviewms.reviews.messaging.ReviewMessageProducer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    private ReviewService reviewService;
    private ReviewMessageProducer reviewMessageProducer;

    public ReviewController(ReviewService reviewService, ReviewMessageProducer reviewMessageProducer) {
        this.reviewService = reviewService;
        this.reviewMessageProducer = reviewMessageProducer;
    }

    @GetMapping
    public ResponseEntity<List<Review>> getReviews(@RequestParam  Long companyId) {
        return new ResponseEntity<>(reviewService.getAllReviews(companyId),HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<String> addReview(@RequestBody Review review, @RequestParam Long companyId) {
        reviewService.addReview(review,companyId);
        reviewMessageProducer.sendMessage(review);
        return new ResponseEntity<>("Review created",HttpStatus.CREATED);
    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<Review> getReviewById(@PathVariable Long reviewId) {
        Review review = reviewService.getReviewById(reviewId);
        if (review != null) {
            return new ResponseEntity<>(review, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<String> updateReview(@PathVariable Long reviewId,
                                               @RequestBody Review review) {


        boolean result = reviewService.updateReview(reviewId,review);
        if (result) {
            return new ResponseEntity<>("Review updated",HttpStatus.OK);
        }
        else {
            return new ResponseEntity<>("Review not found",HttpStatus.NOT_FOUND);
        }
    }


    @DeleteMapping("{reviewId}")
    public ResponseEntity<String> deleteReview(@PathVariable Long reviewId) {
        boolean isReviewDeleted = reviewService.deleteReviewById(reviewId);
        if (isReviewDeleted) {
            return new ResponseEntity<>("Review deleted",HttpStatus.OK);
        }
        else {
            return new ResponseEntity<>("Review not found",HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/averageRating")
    public double getAverageRating(@RequestParam Long companyId) {
       List<Review> reviewList = reviewService.getAllReviews(companyId);
       return reviewList.stream().mapToDouble(review -> review.getRating()).average().getAsDouble();

    }


}
