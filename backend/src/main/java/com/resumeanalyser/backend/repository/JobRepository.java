package com.resumeanalyser.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.resumeanalyser.backend.model.JobDescription;

public interface JobRepository extends JpaRepository<JobDescription, Long> {
}
