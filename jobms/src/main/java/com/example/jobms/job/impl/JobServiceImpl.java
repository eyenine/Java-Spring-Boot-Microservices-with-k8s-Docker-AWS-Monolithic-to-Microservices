package com.example.jobms.job.impl;

import com.example.jobms.job.Job;
import com.example.jobms.job.JobRepository;
import com.example.jobms.job.JobService;
import com.example.jobms.job.clients.CompanyClient;
import com.example.jobms.job.clients.ReviewClient;
import com.example.jobms.job.dto.JobDTO;
import com.example.jobms.job.external.Company;
import com.example.jobms.job.external.Review;
import com.example.jobms.job.mapper.JobMapper;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;


import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class JobServiceImpl implements JobService {
    private final CompanyClient companyClient;
    private final ReviewClient reviewClient;

    int attempt = 0;


    // private JobRepository jobRepository;


    public JobServiceImpl( JobRepository jobRepository, CompanyClient companyClient, ReviewClient reviewClient) {
        this.jobRepository = jobRepository;
        this.companyClient = companyClient;
        this.reviewClient = reviewClient;
    }


    private JobRepository jobRepository;



    @Override
//    @CircuitBreaker(name = "jobBreaker", fallbackMethod = "companyBreakerFallback")
//    @Retry(name = "companyBreaker", fallbackMethod = "companyBreakerFallback")
    @RateLimiter(name = "companyBreaker", fallbackMethod = "companyBreakerFallback")
    public List<JobDTO> findAll() {

        System.out.println("Attempt" + ++attempt);
        List<Job> jobs = jobRepository.findAll();
        System.out.println("Found " + jobs.size() + " jobs in database");

        return jobs.stream().map(this::convertJobToJobWithCompanyDTO)
                .collect(Collectors.toList());
    }

    public List<String> companyBreakerFallback() {
        List<String> list = new ArrayList<>();
        list.add("Dummy");
        return list;
    }
    private JobDTO convertJobToJobWithCompanyDTO(Job job) {
        System.out.println("=== Processing job ID: " + job.getId() + ", Company ID: " + job.getCompanyId() + " ===");
        
        try {
            System.out.println("Calling CompanyClient.getCompany(" + job.getCompanyId() + ")...");
            Company company = companyClient.getCompany(job.getCompanyId());
            System.out.println("✓ Company received: " + (company != null ? company.getName() : "null"));

            System.out.println("Calling ReviewClient.getReviews(" + job.getCompanyId() + ")...");
            List<Review> reviews = reviewClient.getReviews(job.getCompanyId());
            System.out.println("✓ Reviews received: " + (reviews != null ? reviews.size() : 0) + " reviews");

            if (reviews == null) {
                reviews = new ArrayList<>();
            }

            JobDTO jobDTO = JobMapper.mapJobToJobWithCompanyDTO(job, company, reviews);
            System.out.println("=== Successfully converted job to DTO ===");
            return jobDTO;
        } catch (Exception e) {
            System.err.println("ERROR: Failed to fetch company/reviews for job " + job.getId());
            System.err.println("Exception Type: " + e.getClass().getName());
            System.err.println("Exception Message: " + e.getMessage());
            e.printStackTrace();
            // Return a DTO with null company/reviews instead of failing completely
            return JobMapper.mapJobToJobWithCompanyDTO(job, null, new ArrayList<>());
        }
    }


    @Override
    public void createJob(Job job) {

        jobRepository.save(job);
    }

    @Override
    public JobDTO getJobById(Long id) {

        Job job = jobRepository.findById(id).orElse(null);
        if (job == null) {
            return null;
        }
        return convertJobToJobWithCompanyDTO(job);

    }

    @Override
    public boolean deleteJobById(Long id) {

        try {
            jobRepository.deleteById(id);
            return true;
        }
        catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean updateJob(Long id, Job job) {

        Optional<Job> optionalJob = jobRepository.findById(id);


        if (optionalJob.isPresent()) {
              Job job1 = optionalJob.get();
              job1.setTitle(job.getTitle());
              job1.setDescription(job.getDescription());
              job1.setMinSalary(job.getMinSalary());
              job1.setMaxSalary(job.getMaxSalary());
              job1.setLocation(job.getLocation());
              jobRepository.save(job1);
              return true;
            }
        return false;
    }


}
