package com.resumeanalyser.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.resumeanalyser.backend.model.ComparisonRecord;

public interface ComparisonRepository extends JpaRepository<ComparisonRecord, Long> {
}
