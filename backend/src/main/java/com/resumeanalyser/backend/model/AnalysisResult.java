package com.resumeanalyser.backend.model;

import java.time.LocalDateTime;
import java.util.List;

import com.resumeanalyser.backend.util.LearningResourceListJsonConverter;
import com.resumeanalyser.backend.util.StringListJsonConverter;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "analysis_results")
public class AnalysisResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "resume_id", nullable = false)
    private Long resumeId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "match_score", nullable = false)
    private double matchScore;

    @Column(name = "confidence_score", nullable = false)
    private double confidenceScore;

    @Convert(converter = StringListJsonConverter.class)
    @Column(name = "matched_skills", nullable = false, columnDefinition = "TEXT")
    private List<String> matchedSkills;

    @Convert(converter = StringListJsonConverter.class)
    @Column(name = "missing_skills", nullable = false, columnDefinition = "TEXT")
    private List<String> missingSkills;

    @Convert(converter = StringListJsonConverter.class)
    @Column(nullable = false, columnDefinition = "TEXT")
    private List<String> weaknesses;

    @Convert(converter = StringListJsonConverter.class)
    @Column(nullable = false, columnDefinition = "TEXT")
    private List<String> recommendations;

    @Column(name = "gen_ai_summary", columnDefinition = "TEXT")
    private String genAiSummary;

    @Convert(converter = StringListJsonConverter.class)
    @Column(name = "missing_resume_sections", columnDefinition = "TEXT")
    private List<String> missingResumeSections;

    @Convert(converter = StringListJsonConverter.class)
    @Column(name = "jd_gap_insights", columnDefinition = "TEXT")
    private List<String> jdGapInsights;

    @Convert(converter = LearningResourceListJsonConverter.class)
    @Column(name = "learning_resources", columnDefinition = "TEXT")
    private List<LearningResource> learningResources;

    @Convert(converter = StringListJsonConverter.class)
    @Column(name = "interview_focus_areas", columnDefinition = "TEXT")
    private List<String> interviewFocusAreas;

    @Column(name = "processing_steps", nullable = false, columnDefinition = "TEXT")
    private String processingStepsJson;

    @Transient
    private List<ProcessingStep> processingSteps;
    @Column(name = "experience_years")
    private Double experienceYears;
    @Convert(converter = StringListJsonConverter.class)
    private List<String> education;
    private String seniority;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getResumeId() {
        return resumeId;
    }

    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public double getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(double matchScore) {
        this.matchScore = matchScore;
    }

    public double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(List<String> matchedSkills) {
        this.matchedSkills = matchedSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(List<String> missingSkills) {
        this.missingSkills = missingSkills;
    }

    public List<String> getWeaknesses() {
        return weaknesses;
    }

    public void setWeaknesses(List<String> weaknesses) {
        this.weaknesses = weaknesses;
    }

    public List<String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }

    public String getGenAiSummary() {
        return genAiSummary;
    }

    public void setGenAiSummary(String genAiSummary) {
        this.genAiSummary = genAiSummary;
    }

    public List<String> getMissingResumeSections() {
        return missingResumeSections;
    }

    public void setMissingResumeSections(List<String> missingResumeSections) {
        this.missingResumeSections = missingResumeSections;
    }

    public List<String> getJdGapInsights() {
        return jdGapInsights;
    }

    public void setJdGapInsights(List<String> jdGapInsights) {
        this.jdGapInsights = jdGapInsights;
    }

    public List<LearningResource> getLearningResources() {
        return learningResources;
    }

    public void setLearningResources(List<LearningResource> learningResources) {
        this.learningResources = learningResources;
    }

    public List<String> getInterviewFocusAreas() {
        return interviewFocusAreas;
    }

    public void setInterviewFocusAreas(List<String> interviewFocusAreas) {
        this.interviewFocusAreas = interviewFocusAreas;
    }

    public List<ProcessingStep> getProcessingSteps() {
        return processingSteps;
    }

    public void setProcessingSteps(List<ProcessingStep> processingSteps) {
        this.processingSteps = processingSteps;
    }

    public String getProcessingStepsJson() {
        return processingStepsJson;
    }

    public void setProcessingStepsJson(String processingStepsJson) {
        this.processingStepsJson = processingStepsJson;
    }

    public Double getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(Double experienceYears) {
        this.experienceYears = experienceYears;
    }

    public List<String> getEducation() {
        return education;
    }

    public void setEducation(List<String> education) {
        this.education = education;
    }

    public String getSeniority() {
        return seniority;
    }

    public void setSeniority(String seniority) {
        this.seniority = seniority;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
