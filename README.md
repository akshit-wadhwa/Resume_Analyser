# ResumeAnalyser

Spring Boot + Hibernate (JPA) MVC application for resume analysis and job matching, with a Python ML microservice.

## Technology Stack

- Java 17
- Spring Boot 3 (Web, Thymeleaf, Validation, Data JPA)
- Hibernate (via Spring Data JPA)
- PostgreSQL
- Python FastAPI ML service
- Maven multi-module build

## Modules

- `backend` : Spring Boot web app (MVC pages + REST endpoints + Hibernate persistence)
- `core` : Shared parsing utilities used by backend/frontend
- `frontend` : JavaFX desktop client
- `ml-service` : Python FastAPI ML analysis service
- `ResumeAnalyzer` : separate servlet/JSP implementation (legacy/classic flow)

## Prerequisites

- JDK 17 installed and available in PATH
- Maven installed and available in PATH
- PostgreSQL running locally
- Python 3.10+ for `ml-service`

## Configuration

Main backend config file:

- `backend/src/main/resources/application.yml`

Important values:

- DB URL, username, password under `spring.datasource`
- JPA mode under `spring.jpa`
- ML endpoint under `ml.endpoint` (default `http://localhost:8000/analyze`)
- Optional GenAI settings under `ml.genai`

Create database before running backend:

1. Create PostgreSQL DB named `resume_analyser`
2. Ensure user/password in `application.yml` are correct

## Run Spring Boot + Hibernate MVC

From project root:

1. Start ML service:

```powershell
cd ml-service
python -m venv .venv
.\.venv\Scripts\activate
pip install -r requirements.txt
uvicorn app:app --host 0.0.0.0 --port 8000
```

2. In a new terminal, run backend:

```powershell
cd <project-root>
mvn -pl backend -am spring-boot:run

```

If your Maven executes plugin goals on the root aggregator first, use this safer command instead:

```powershell
mvn -f backend/pom.xml spring-boot:run
```

Optional: enable GenAI recommendations before starting backend:

```powershell
$env:GENAI_ENABLED="true"
$env:GENAI_API_KEY="<your_api_key>"
# Optional overrides
# $env:GENAI_MODEL="gpt-4o-mini"
# $env:GENAI_ENDPOINT="https://api.openai.com/v1/chat/completions"
```

3. Open MVC app in browser:

- `http://localhost:8081/`

It redirects to the login page served by Spring MVC + Thymeleaf.

## Build Only (Compile Check)

```powershell
mvn -pl backend -am -DskipTests compile
```

## Quick Start (Single Flow)

1. Ensure PostgreSQL database `resume_analyser` exists.
2. Update DB credentials in `backend/src/main/resources/application.yml`.
3. Start ML service on port `8000`.
4. Start backend on port `8081`.
5. Open `http://localhost:8081/` and login/register.
6. Upload resume + JD and run analysis.

## Stop Services

- Stop ML service terminal with `Ctrl + C`.
- Stop backend terminal with `Ctrl + C`.

## Backend MVC Flow

- Login/Register: `/web/login`, `/web/register`
- Dashboard: `/web/dashboard`
- Upload for analysis: `/web/upload`
- Progress page: `/web/analyzing/{analysisId}`
- History page: `/web/history`

## Files Included in Spring Boot + Hibernate MVC Part

### Entry and Config

- `backend/src/main/java/com/resumeanalyser/backend/ResumeAnalyserApplication.java`
- `backend/src/main/resources/application.yml`
- `backend/src/main/resources/schema.sql`
- `backend/pom.xml`

### MVC Controllers

- `backend/src/main/java/com/resumeanalyser/backend/controller/RootController.java`
- `backend/src/main/java/com/resumeanalyser/backend/controller/WebMvcController.java`

### REST/API Controllers (still available)

- `backend/src/main/java/com/resumeanalyser/backend/controller/AuthController.java`
- `backend/src/main/java/com/resumeanalyser/backend/controller/AnalysisController.java`
- `backend/src/main/java/com/resumeanalyser/backend/controller/HistoryController.java`
- `backend/src/main/java/com/resumeanalyser/backend/controller/UserHistoryController.java`
- `backend/src/main/java/com/resumeanalyser/backend/controller/ComparisonController.java`
- `backend/src/main/java/com/resumeanalyser/backend/controller/AdminController.java`

### Hibernate/JPA Entities

- `backend/src/main/java/com/resumeanalyser/backend/model/User.java`
- `backend/src/main/java/com/resumeanalyser/backend/model/ResumeDocument.java`
- `backend/src/main/java/com/resumeanalyser/backend/model/JobDescription.java`
- `backend/src/main/java/com/resumeanalyser/backend/model/AnalysisResult.java`
- `backend/src/main/java/com/resumeanalyser/backend/model/ComparisonRecord.java`
- `backend/src/main/java/com/resumeanalyser/backend/model/ProcessingStep.java`

### Spring Data JPA Repositories

- `backend/src/main/java/com/resumeanalyser/backend/repository/UserRepository.java`
- `backend/src/main/java/com/resumeanalyser/backend/repository/ResumeRepository.java`
- `backend/src/main/java/com/resumeanalyser/backend/repository/JobRepository.java`
- `backend/src/main/java/com/resumeanalyser/backend/repository/AnalysisResultRepository.java`
- `backend/src/main/java/com/resumeanalyser/backend/repository/ComparisonRepository.java`

### Services

- `backend/src/main/java/com/resumeanalyser/backend/service/AuthService.java`
- `backend/src/main/java/com/resumeanalyser/backend/service/AnalysisService.java`
- `backend/src/main/java/com/resumeanalyser/backend/service/ComparisonService.java`
- `backend/src/main/java/com/resumeanalyser/backend/service/AdminService.java`
- `backend/src/main/java/com/resumeanalyser/backend/service/MLClient.java`
- `backend/src/main/java/com/resumeanalyser/backend/service/ParsingService.java`
- `backend/src/main/java/com/resumeanalyser/backend/service/RankingService.java`
- `backend/src/main/java/com/resumeanalyser/backend/service/ReportService.java`
- `backend/src/main/java/com/resumeanalyser/backend/service/CacheService.java`
- `backend/src/main/java/com/resumeanalyser/backend/service/AnalysisTracker.java`
- `backend/src/main/java/com/resumeanalyser/backend/service/AnalysisState.java`
- `backend/src/main/java/com/resumeanalyser/backend/service/AnalysisStatus.java`

### Thymeleaf Templates (MVC Views)

- `backend/src/main/resources/templates/login.html`
- `backend/src/main/resources/templates/register.html`
- `backend/src/main/resources/templates/dashboard.html`
- `backend/src/main/resources/templates/upload.html`
- `backend/src/main/resources/templates/analyzing.html`
- `backend/src/main/resources/templates/history.html`

### Static Assets

- `backend/src/main/resources/static/css/mvc.css`

### Utility Added for Hibernate JSON List Mapping

- `backend/src/main/java/com/resumeanalyser/backend/util/StringListJsonConverter.java`

## Troubleshooting

- If backend starts but analysis fails, verify ML service is running on port 8000.
- If DB errors appear, verify DB credentials and database existence.
- If port 8081 is busy, change `server.port` in `application.yml`.
