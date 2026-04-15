package com.resumeanalyser.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.resumeanalyser.backend.model.ResumeDocument;

public interface ResumeRepository extends JpaRepository<ResumeDocument, Long> {
}
