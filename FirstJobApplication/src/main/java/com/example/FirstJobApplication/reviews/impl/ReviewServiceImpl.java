package com.example.FirstJobApplication.reviews.impl;

import com.example.FirstJobApplication.company.Company;
import com.example.FirstJobApplication.company.CompanyRepository;
import com.example.FirstJobApplication.company.CompanyService;
import com.example.FirstJobApplication.reviews.Review;
import com.example.FirstJobApplication.reviews.ReviewRepository;
import com.example.FirstJobApplication.reviews.ReviewService;

import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ReviewServiceImpl  implements ReviewService {


    private final ReviewRepository  reviewRepository;
    private final CompanyRepository companyRepository;
    private final CompanyService companyService;


    public ReviewServiceImpl(ReviewRepository reviewRepository, CompanyRepository companyRepository, CompanyService companyService) {
        this.reviewRepository = reviewRepository;
        this.companyRepository = companyRepository;
        this.companyService = companyService;
    }

    @Override
    public List<Review> getAllReviews(Long companyId) {
        List<Review> review = reviewRepository.findByCompanyId(companyId);
        return review;
    }

    @Override
    public void addReview(Review review, Long companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found with id: " + companyId));
        review.setCompany(company);
        reviewRepository.save(review);
    }

    @Override
    public Review getReviewById(Long reviewId, Long companyId) {

        List<Review> reviews = reviewRepository.findByCompanyId(companyId);

        return reviews.stream()
                .filter(review -> review.getId().equals(reviewId))
                .findFirst().orElse(null);


    }

    @Override
    public boolean updateReview(long reviewId, Review review, Long companyId) {

        if (companyRepository.getCompanyById(companyId) != null) {
            Company company = companyRepository.getById(companyId);
            review.setCompany(company);
            review.setId(reviewId);
            reviewRepository.save(review);
            return true;
        }
        else {
            return false;
        }
    }

    @Override
    public boolean deleteReviewById(Long reviewId, Long companyId) {
        // Verify the company exists
        Company company = companyRepository.findById(companyId).orElse(null);
        if (company == null) {
            return false;
        }
        
        // Verify the review exists
        if (!reviewRepository.existsById(reviewId)) {
            return false;
        }
        
        // Get the review
        Review review = reviewRepository.findById(reviewId).orElse(null);
        if (review == null) {
            return false;
        }
        
        // Verify the review belongs to the specified company
        if (review.getCompany() == null || !review.getCompany().getId().equals(companyId)) {
            return false;
        }
        
        // Remove the review from the company's reviews list
        if (company.getReviews() != null) {
            company.getReviews().remove(review);
        }
        
        // Set the company reference to null before deletion
        review.setCompany(null);
        
        // Delete the review
        reviewRepository.deleteById(reviewId);
        
        // Update the company to reflect the removal (optional, but ensures consistency)
        companyRepository.save(company);
        
        return true;
    }
}
