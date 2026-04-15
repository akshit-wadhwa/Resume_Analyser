package com.resumeanalyser.backend.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeanalyser.backend.model.LearningResource;

@Service
public class GenAIRecommendationService {

    private static final Logger logger = LoggerFactory.getLogger(GenAIRecommendationService.class);

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final boolean enabled;
    private final String endpoint;
    private final String apiKey;
    private final String model;

    public GenAIRecommendationService(RestTemplate restTemplate,
            ObjectMapper objectMapper,
            @Value("${ml.genai.enabled:false}") boolean enabled,
            @Value("${ml.genai.endpoint:}") String endpoint,
            @Value("${ml.genai.api-key:}") String apiKey,
            @Value("${ml.genai.model:gpt-4o-mini}") String model) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.model = model;
    }

    public RecommendationPack enrich(String resumeText, String jobText, MLClient.MLResponse mlResponse) {
        RecommendationPack fallback = buildFallback(resumeText, mlResponse);

        if (!enabled || endpoint == null || endpoint.isBlank()) {
            return fallback;
        }

        try {
            RecommendationPack aiPack = callGenAI(resumeText, jobText, mlResponse);
            return mergeWithFallback(aiPack, fallback);
        } catch (Exception ex) {
            logger.warn("GenAI enrichment failed, using fallback recommendations", ex);
            return fallback;
        }
    }

    private RecommendationPack callGenAI(String resumeText, String jobText, MLClient.MLResponse mlResponse) throws Exception {
        String prompt = buildPrompt(resumeText, jobText, mlResponse);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model);
        payload.put("temperature", 0.2);
        payload.put("response_format", Map.of("type", "json_object"));
        payload.put("messages", List.of(
                Map.of("role", "system", "content",
                        "You are a senior career mentor. Return only JSON with fields: summary, missingResumeSections, jdGapInsights, interviewFocusAreas, learningResources. learningResources is an array of {title, platform, type, url, reason}. Keep links valid and from major learning platforms."),
                Map.of("role", "user", "content", prompt)));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (apiKey != null && !apiKey.isBlank()) {
            headers.setBearerAuth(apiKey);
        }

        String response = restTemplate.postForObject(endpoint, new HttpEntity<>(payload, headers), String.class);
        if (response == null || response.isBlank()) {
            throw new IllegalStateException("Empty GenAI response");
        }

        JsonNode root = objectMapper.readTree(response);
        JsonNode contentNode = root.path("choices").path(0).path("message").path("content");
        if (contentNode.isMissingNode()) {
            throw new IllegalStateException("GenAI payload does not contain chat completion content");
        }

        String content = contentNode.asText();
        if (content == null || content.isBlank()) {
            throw new IllegalStateException("GenAI content is blank");
        }

        return objectMapper.readValue(content, RecommendationPack.class);
    }

    private RecommendationPack buildFallback(String resumeText, MLClient.MLResponse mlResponse) {
        RecommendationPack pack = new RecommendationPack();
        List<String> missingSkills = safeList(mlResponse != null ? mlResponse.missing_skills : null);

        pack.setSummary(buildSummary(mlResponse, missingSkills));
        pack.setMissingResumeSections(findMissingSections(resumeText));
        pack.setJdGapInsights(buildJdGapInsights(missingSkills));
        pack.setInterviewFocusAreas(buildInterviewFocus(missingSkills));
        pack.setLearningResources(buildLearningResources(missingSkills));
        return pack;
    }

    private RecommendationPack mergeWithFallback(RecommendationPack ai, RecommendationPack fallback) {
        RecommendationPack merged = new RecommendationPack();

        merged.setSummary(firstNonBlank(ai != null ? ai.getSummary() : null, fallback.getSummary()));
        merged.setMissingResumeSections(firstNonEmpty(ai != null ? ai.getMissingResumeSections() : null, fallback.getMissingResumeSections()));
        merged.setJdGapInsights(firstNonEmpty(ai != null ? ai.getJdGapInsights() : null, fallback.getJdGapInsights()));
        merged.setInterviewFocusAreas(firstNonEmpty(ai != null ? ai.getInterviewFocusAreas() : null, fallback.getInterviewFocusAreas()));
        merged.setLearningResources(firstNonEmptyResource(ai != null ? ai.getLearningResources() : null, fallback.getLearningResources()));

        return merged;
    }

    private String buildPrompt(String resumeText, String jobText, MLClient.MLResponse mlResponse) {
        StringBuilder sb = new StringBuilder();
        sb.append("Resume text:\n").append(trimForPrompt(resumeText)).append("\n\n");
        sb.append("Job description:\n").append(trimForPrompt(jobText)).append("\n\n");
        sb.append("Missing skills: ").append(safeList(mlResponse.missing_skills)).append("\n");
        sb.append("Weaknesses: ").append(safeList(mlResponse.weaknesses)).append("\n");
        sb.append("Match score: ").append(mlResponse.match_score).append("\n");
        sb.append("Confidence score: ").append(mlResponse.confidence_score).append("\n");
        sb.append("Give practical and specific recommendations.");
        return sb.toString();
    }

    private String trimForPrompt(String text) {
        if (text == null) {
            return "";
        }
        String normalized = text.replace("\r", " ").replace("\n", " ").trim();
        int maxLen = 2500;
        return normalized.length() > maxLen ? normalized.substring(0, maxLen) : normalized;
    }

    private String buildSummary(MLClient.MLResponse mlResponse, List<String> missingSkills) {
        if (mlResponse == null) {
            return "Resume analyzed. Focus on adding measurable impact, relevant projects, and core job-matching skills.";
        }
        return String.format(Locale.US,
                "Profile fit is %.1f%% with confidence %.1f%%. Prioritize improving %s and strengthen evidence with project outcomes and quantified impact.",
                mlResponse.match_score,
                mlResponse.confidence_score,
                missingSkills.isEmpty() ? "job-specific skills" : String.join(", ", missingSkills.subList(0, Math.min(3, missingSkills.size()))));
    }

    private List<String> findMissingSections(String resumeText) {
        String content = resumeText == null ? "" : resumeText.toLowerCase(Locale.ROOT);
        List<String> missing = new ArrayList<>();

        Map<String, String> sections = new LinkedHashMap<>();
        sections.put("professional summary", "Professional Summary section");
        sections.put("project", "Projects section with outcomes");
        sections.put("certification", "Certifications section");
        sections.put("github", "GitHub profile or project links");
        sections.put("linkedin", "LinkedIn profile link");
        sections.put("experience", "Experience section with quantified impact");

        for (Map.Entry<String, String> entry : sections.entrySet()) {
            if (!content.contains(entry.getKey())) {
                missing.add(entry.getValue());
            }
        }
        return missing;
    }

    private List<String> buildJdGapInsights(List<String> missingSkills) {
        List<String> insights = new ArrayList<>();
        for (String skill : missingSkills.subList(0, Math.min(6, missingSkills.size()))) {
            insights.add("JD expects " + skill + ", but resume does not provide clear evidence. Add a project bullet proving applied " + skill + ".");
        }
        if (insights.isEmpty()) {
            insights.add("Skill coverage is strong. Improve role-fit by highlighting leadership, ownership, and impact metrics aligned to the JD.");
        }
        return insights;
    }

    private List<String> buildInterviewFocus(List<String> missingSkills) {
        List<String> focusAreas = new ArrayList<>();
        for (String skill : missingSkills.subList(0, Math.min(4, missingSkills.size()))) {
            focusAreas.add("Prepare a project story and hands-on explanation for " + skill + ".");
        }
        if (focusAreas.isEmpty()) {
            focusAreas.add("Prepare STAR-format stories around system design trade-offs and business impact.");
        }
        return focusAreas;
    }

    private List<LearningResource> buildLearningResources(List<String> missingSkills) {
        Map<String, List<LearningResource>> catalog = buildCatalog();
        List<LearningResource> resources = new ArrayList<>();

        for (String skill : missingSkills) {
            String key = normalizeSkill(skill);
            List<LearningResource> mapped = catalog.get(key);
            if (mapped != null) {
                for (LearningResource item : mapped) {
                    if (resources.size() >= 8) {
                        return resources;
                    }
                    resources.add(item);
                }
            } else if (resources.size() < 8) {
                resources.add(searchResource(skill));
            }
        }

        if (resources.isEmpty()) {
            resources.add(defaultGeneralResource());
        }
        return resources;
    }

    private Map<String, List<LearningResource>> buildCatalog() {
        Map<String, List<LearningResource>> map = new HashMap<>();

        map.put("spring boot", List.of(
                resource("Spring Boot 3, Spring 6 and Hibernate", "Udemy", "Course", "https://www.udemy.com/course/spring-hibernate-tutorial/", "Build production backend services with Spring ecosystem."),
                resource("Spring Boot Tutorial", "YouTube", "Video", "https://www.youtube.com/watch?v=9SGDpanrc8U", "Strong practical introduction and project walkthrough.")));

        map.put("hibernate", List.of(
                resource("Java Persistence API (JPA): Hibernate", "Coursera", "Course", "https://www.coursera.org/learn/java-persistence-hibernate", "Deep dive into ORM mapping and persistence patterns."),
                resource("Hibernate Tutorial for Beginners", "YouTube", "Video", "https://www.youtube.com/watch?v=JdXQx8jR2lA", "Quick practical overview of entity mapping.")));

        map.put("sql", List.of(
                resource("SQL for Data Science", "Coursera", "Course", "https://www.coursera.org/learn/sql-for-data-science", "Strengthen querying and relational fundamentals."),
                resource("SQL Full Course", "YouTube", "Video", "https://www.youtube.com/watch?v=HXV3zeQKqGY", "Comprehensive SQL concepts and hands-on queries.")));

        map.put("python", List.of(
                resource("Python for Everybody", "Coursera", "Course", "https://www.coursera.org/specializations/python", "Core Python skills for automation and ML integration."),
                resource("Python Full Course", "YouTube", "Video", "https://www.youtube.com/watch?v=_uQrJ0TkZlc", "Beginner-to-intermediate Python practice.")));

        map.put("machine learning", List.of(
                resource("Machine Learning Specialization", "Coursera", "Course", "https://www.coursera.org/specializations/machine-learning-introduction", "Foundational ML concepts with practical labs."),
                resource("Machine Learning Course", "YouTube", "Video", "https://www.youtube.com/watch?v=Gv9_4yMHFhI", "Fast ML refresher focused on interview-ready basics.")));

        map.put("aws", List.of(
                resource("AWS Cloud Practitioner Essentials", "Coursera", "Course", "https://www.coursera.org/learn/aws-cloud-practitioner-essentials", "Understand AWS core services and architecture."),
                resource("AWS Full Course", "YouTube", "Video", "https://www.youtube.com/watch?v=3hLmDS179YE", "Hands-on intro for cloud deployment workflows.")));

        map.put("docker", List.of(
                resource("Docker Mastery", "Udemy", "Course", "https://www.udemy.com/course/docker-mastery/", "Production-grade containerization practices."),
                resource("Docker Tutorial for Beginners", "YouTube", "Video", "https://www.youtube.com/watch?v=3c-iBn73dDE", "Practical container basics with examples.")));

        return map;
    }

    private LearningResource defaultGeneralResource() {
        return resource(
                "Career Essentials in Generative AI",
                "LinkedIn Learning",
                "Course",
                "https://www.linkedin.com/learning/paths/career-essentials-in-generative-ai-by-microsoft-and-linkedin",
                "Improve modern AI literacy and professional productivity.");
    }

    private LearningResource searchResource(String skill) {
        String encoded = skill == null ? "career" : skill.trim().replace(" ", "+");
        return resource(
                "Learning path for " + skill,
                "YouTube",
                "Search",
                "https://www.youtube.com/results?search_query=" + encoded + "+full+course",
                "Targeted search results for rapid upskilling.");
    }

    private LearningResource resource(String title, String platform, String type, String url, String reason) {
        LearningResource item = new LearningResource();
        item.setTitle(title);
        item.setPlatform(platform);
        item.setType(type);
        item.setUrl(url);
        item.setReason(reason);
        return item;
    }

    private String normalizeSkill(String skill) {
        if (skill == null) {
            return "";
        }
        return skill.toLowerCase(Locale.ROOT).trim();
    }

    private List<String> safeList(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
    }

    private String firstNonBlank(String first, String second) {
        if (first != null && !first.isBlank()) {
            return first;
        }
        return second;
    }

    private List<String> firstNonEmpty(List<String> first, List<String> second) {
        if (first != null && !first.isEmpty()) {
            return first;
        }
        return second;
    }

    private List<LearningResource> firstNonEmptyResource(List<LearningResource> first, List<LearningResource> second) {
        if (first != null && !first.isEmpty()) {
            return first;
        }
        return second;
    }

    public static class RecommendationPack {

        private String summary;
        private List<String> missingResumeSections;
        private List<String> jdGapInsights;
        private List<LearningResource> learningResources;
        private List<String> interviewFocusAreas;

        public String getSummary() {
            return summary;
        }

        public void setSummary(String summary) {
            this.summary = summary;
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
    }
}
