package com.example.FirstJobApplication.job.impl;

import com.example.FirstJobApplication.job.Job;
import com.example.FirstJobApplication.job.JobRepository;
import com.example.FirstJobApplication.job.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Optional;

@Service
public class JobServiceImpl implements JobService {




    @Autowired
    private JobRepository jobRepository;


    @Override
    public List<Job> findAll() {
        return jobRepository.findAll();
    }

    @Override
    public void createJob(Job job) {

        jobRepository.save(job);
    }

    @Override
    public Job getJobById(Long id) {

        return jobRepository.findById(id).orElse(null);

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
