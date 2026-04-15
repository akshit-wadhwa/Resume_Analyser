package com.resumeanalyser.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.resumeanalyser.backend.model.AnalysisResult;

public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, Long> {

    @Query("select count(a) from AnalysisResult a")
    long countAnalyses();

    @Query("select coalesce(avg(a.matchScore), 0) from AnalysisResult a")
    Double averageMatchScore();

    List<AnalysisResult> findTop50ByUserIdOrderByCreatedAtDesc(Long userId);
}
