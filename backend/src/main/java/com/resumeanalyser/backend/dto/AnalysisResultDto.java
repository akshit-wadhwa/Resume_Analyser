package com.resumeanalyser.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

public class AnalysisResultDto {

    private String analysisId;
    private double matchScore;
    private double confidenceScore;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private List<String> weaknesses;
    private List<String> recommendations;
    private String genAiSummary;
    private List<String> missingResumeSections;
    private List<String> jdGapInsights;
    private List<LearningResourceDto> learningResources;
    private List<String> interviewFocusAreas;
    private double experienceYears;
    private List<String> education;
    private String seniority;
    private List<ProcessingStepDto> processingSteps;
    private LocalDateTime createdAt;

    public String getAnalysisId() {
        return analysisId;
    }

    public void setAnalysisId(String analysisId) {
        this.analysisId = analysisId;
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

    public List<LearningResourceDto> getLearningResources() {
        return learningResources;
    }

    public void setLearningResources(List<LearningResourceDto> learningResources) {
        this.learningResources = learningResources;
    }

    public List<String> getInterviewFocusAreas() {
        return interviewFocusAreas;
    }

    public void setInterviewFocusAreas(List<String> interviewFocusAreas) {
        this.interviewFocusAreas = interviewFocusAreas;
    }

    public double getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(double experienceYears) {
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

    public List<ProcessingStepDto> getProcessingSteps() {
        return processingSteps;
    }

    public void setProcessingSteps(List<ProcessingStepDto> processingSteps) {
        this.processingSteps = processingSteps;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
