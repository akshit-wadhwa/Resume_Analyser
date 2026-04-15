# ResumeAnalyser - Quick Setup & Deployment Guide

**Last Updated**: April 15, 2026

---

## 📋 Quick Setup (5 Minutes)

### Prerequisites

```
✓ Java 17 JDK
✓ Maven 3.8+
✓ Python 3.10+
✓ PostgreSQL 13+
✓ Git
✓ Gemini API Key (optional, fallback available)
```

---

## 🚀 Local Development Setup

### Step 1: Clone Repository (1 min)

```bash
git clone https://github.com/yourusername/ResumeAnalyser.git
cd ResumeAnalyser
```

### Step 2: Database Setup (2 min)

```bash
# Create PostgreSQL database
createdb resume_analyser

# Verify connection
psql -U postgres -d resume_analyser -c "SELECT version();"
```

### Step 3: Backend Configuration (1 min)

**File**: `backend/src/main/resources/application.yml`

```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/resume_analyser
    username: postgres
    password: YOUR_DB_PASSWORD # ← Change this

ml:
  endpoint: http://localhost:8000/analyze
  genai:
    enabled: false # Set to true if using Gemini API
    api-key: YOUR_GEMINI_API_KEY # ← Add if enabled
    model: gemini-pro
```

### Step 4: Environment Variables (1 min)

**Option A: Windows PowerShell (Temporary)**

```powershell
$env:GENAI_ENABLED="false"
$env:GENAI_API_KEY=""
```

**Option B: Windows Environment (Permanent)**

1. Right-click "This PC" → Properties
2. Advanced system settings → Environment Variables
3. Add new User variables:
   - `GENAI_ENABLED` = `false`
   - `GENAI_API_KEY` = `[your-key]`

**Option C: .env File (Recommended)**
Create file: `backend/.env`

```
GENAI_ENABLED=false
GENAI_API_KEY=
DB_PASSWORD=your-db-password
```

### Step 5: Start Services

**Terminal 1: ML Service (Python)**

```bash
cd ml-service

# Create virtual environment (first time only)
python -m venv .venv
.\.venv\Scripts\activate

# Install dependencies
pip install -r requirements.txt

# Start service
uvicorn app:app --reload --port 8000
```

Expected output:

```
INFO:     Uvicorn running on http://127.0.0.1:8000
INFO:     Application startup complete
```

**Terminal 2: Backend Service (Java)**

```bash
cd backend

# Build and start
mvn spring-boot:run
```

Expected output:

```
... Started ResumeAnalyserApplication ...
... Tomcat started on port 8081
```

### Step 6: Access Application

Open browser: **http://localhost:8081**

---

## 🔑 Gemini API Setup (Optional)

### Get Gemini API Key

1. Go to [Google AI Studio](https://aistudio.google.com)
2. Click "Get API Key"
3. Create new API key for "ResumeAnalyser"
4. Copy key

### Enable in Application

**Method 1: Environment Variable**

```powershell
$env:GENAI_ENABLED="true"
$env:GENAI_API_KEY="your-api-key-here"
$env:GENAI_MODEL="gemini-pro"
```

**Method 2: application.yml**

```yaml
ml:
  genai:
    enabled: true
    api-key: your-api-key-here
    model: gemini-pro
```

### Verify Integration

1. Upload resume and job description
2. Check backend logs for Gemini API calls
3. Verify enriched recommendations appear

---

## 🗂️ Project File Reference

### Critical Configuration Files

| File                                         | Purpose            | Status                  |
| -------------------------------------------- | ------------------ | ----------------------- |
| `backend/pom.xml`                            | Maven dependencies | ✅ Ready                |
| `backend/src/main/resources/application.yml` | Spring Boot config | ⚙️ Needs DB credentials |
| `ml-service/requirements.txt`                | Python packages    | ✅ Ready                |
| `ml-service/data/skills.txt`                 | Skill database     | ✅ Ready (2500+ skills) |

### Key Source Files

| Component      | File                              | Lines | Status |
| -------------- | --------------------------------- | ----- | ------ |
| Backend Entry  | `ResumeAnalyserApplication.java`  | 20    | ✅     |
| ML Integration | `GenAIRecommendationService.java` | 300+  | ✅     |
| ML Client      | `MLClient.java`                   | 150+  | ✅     |
| Web Controller | `WebMvcController.java`           | 250+  | ✅     |
| ML Service     | `ml-service/app.py`               | 350+  | ✅     |

---

## ✅ Verification Checklist

### Verify ML Service

```bash
# Test ML service endpoint
curl -X POST http://localhost:8000/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "resume_text": "Java Developer with 5 years experience",
    "job_text": "Senior Java Engineer required"
  }'

# Expected: JSON response with match_score, confidence_score, etc.
```

### Verify Backend

```bash
# Test API endpoint
curl http://localhost:8081/api/health

# Expected: 200 OK
```

### Verify Database

```bash
# Connect to database
psql -U postgres -d resume_analyser

# List tables
\dt

# Expected: users, resumes, job_descriptions, analysis_results tables
```

### Test Complete Flow

1. Browser: http://localhost:8081
2. Register: email@example.com / password123
3. Upload: Resume PDF + Job description
4. Analyze: Click analyze button
5. Wait: 3-5 seconds for results
6. Verify: Match score, skills, AI recommendations visible

---

## 🐛 Troubleshooting

### Issue: ML Service Error "connection refused"

**Solution**:

```bash
# Verify ML service is running
curl http://localhost:8000/docs

# If not, start it in new terminal
cd ml-service
.\.venv\Scripts\activate
uvicorn app:app --reload --port 8000
```

### Issue: Database Connection Error

**Solution**:

```bash
# Verify PostgreSQL is running
psql -U postgres -c "SELECT version();"

# Verify database exists
psql -U postgres -l | grep resume_analyser

# If not, create it
createdb resume_analyser
```

### Issue: Gemini API Error "Invalid API Key"

**Solution**:

```bash
# Verify API key in environment
echo $env:GENAI_API_KEY

# Re-set if needed
$env:GENAI_API_KEY="your-actual-key"

# Disable if not using (fallback will be used)
$env:GENAI_ENABLED="false"
```

### Issue: Port 8081 Already in Use

**Solution**:

```yaml
# In application.yml, change port
server:
  port: 8082 # Use different port
```

### Issue: Java/Maven Not Found

**Solution**:

```bash
# Verify Java installation
java -version  # Should show Java 17

# Verify Maven installation
mvn -version  # Should show Maven 3.8+

# Add to PATH if not found
# Windows: System Environment Variables → Add Java/Maven bin folders
```

---

## 📦 Building for Production

### Build Backend

```bash
cd backend
mvn clean package -DskipTests
# Creates: target/backend-0.0.1-SNAPSHOT.jar
```

### Build ML Service

```bash
cd ml-service
# Create standalone package (optional)
# For production, use container deployment (Docker)
```

### Create Docker Image

**Dockerfile for Backend**:

```dockerfile
FROM openjdk:17-jdk-slim

COPY target/backend-0.0.1-SNAPSHOT.jar app.jar

ENTRYPOINT ["java","-jar","/app.jar"]
```

**Build & Run**:

```bash
docker build -t resumeanalyser-backend .
docker run -p 8081:8081 -e GEMINI_API_KEY=xxx resumeanalyser-backend
```

---

## 🚢 Production Deployment

### Cloud Platform: AWS

```bash
# 1. Create RDS PostgreSQL instance
# 2. Create ECS task for backend
# 3. Create ECS task for ML service
# 4. Setup ALB (Application Load Balancer)
# 5. Configure CloudFormation for IaC

# Environment variables in ECS task definition:
{
  "environment": [
    {"name": "GENAI_ENABLED", "value": "true"},
    {"name": "GENAI_API_KEY", "value": "..."},
    {"name": "SPRING_DATASOURCE_URL", "value": "jdbc:postgresql://..."},
    {"name": "SPRING_DATASOURCE_PASSWORD", "value": "..."}
  ]
}
```

### Cloud Platform: Google Cloud (GCP)

```bash
# 1. Create Cloud SQL PostgreSQL
# 2. Deploy to Cloud Run (backend)
# 3. Deploy to Cloud Run (ML service)
# 4. Setup Cloud CDN for images

gcloud run deploy resumeanalyser-backend \
  --image gcr.io/PROJECT_ID/resumeanalyser:latest \
  --platform managed \
  --env-vars-file .env.production
```

### Cloud Platform: Azure

```bash
# 1. Create Azure Database for PostgreSQL
# 2. Deploy to App Service (backend)
# 3. Deploy Container Instance (ML service)
# 4. Setup Application Gateway

az container create \
  --resource-group myResourceGroup \
  --name resumeanalyser-backend \
  --image myregistry.azurecr.io/resumeanalyser:latest \
  --environment-variables GENAI_API_KEY=$GEMINI_API_KEY
```

---

## 📊 Monitoring & Logging

### Local Development Logs

```bash
# Backend logs
mvn spring-boot:run | grep -i "error\|warning"

# ML service logs
# Check FastAPI console output
```

### Production Monitoring

**Add Application Insights (Azure)**:

```xml
<!-- In backend/pom.xml -->
<dependency>
    <groupId>com.microsoft.azure</groupId>
    <artifactId>applicationinsights-spring-boot-starter</artifactId>
    <version>2.6.3</version>
</dependency>
```

**Add CloudWatch (AWS)**:

```java
// In GenAIRecommendationService.java
// Add CloudWatch metrics publishing
```

---

## 🔄 Scaling Considerations

### For 1000+ Users

1. **Database**: Enable read replicas
2. **Cache**: Add Redis layer
3. **ML Service**: Deploy multiple instances
4. **Load Balancing**: Setup NGINX/HAProxy
5. **CDN**: Use CloudFlare/CloudFront

### Scaling Architecture

```
┌─────────────────────────────┐
│   CloudFlare CDN            │
└────────────┬────────────────┘
             │
┌────────────▼─────────────────┐
│   NGINX Load Balancer        │
└────────────┬────────────────┬┘
             │                │
    ┌────────▼──────┐   ┌─────▼─────────┐
    │Backend Pod 1  │   │Backend Pod 2  │
    └────────┬──────┘   └─────┬─────────┘
             │                │
    ┌────────▼────────────────▼─────┐
    │    Redis Cache (Session)      │
    └────────┬───────────────────────┘
             │
    ┌────────▼──────────────────────┐
    │  PostgreSQL Primary           │
    │  + Read Replicas              │
    └────────────────────────────────┘
```

---

## 📝 Configuration Checklist

### Before Production Deployment

- [ ] Database credentials secure (AWS Secrets Manager)
- [ ] Gemini API key stored securely
- [ ] HTTPS/TLS enabled
- [ ] Database backups configured
- [ ] Monitoring/alerting setup
- [ ] Logging aggregation (ELK/CloudWatch)
- [ ] Rate limiting enabled
- [ ] CORS properly configured
- [ ] Security headers added
- [ ] SQL injection prevention verified
- [ ] Password hashing verified (bcrypt)
- [ ] Database connection pooling optimized

### Performance Tuning

- [ ] Database indexes created
- [ ] Query N+1 problems resolved
- [ ] Caching strategy implemented
- [ ] Static assets gzipped
- [ ] CDN configured for images
- [ ] Connection pool sized appropriately
- [ ] JVM heap size optimized
- [ ] Thread pool sizes tuned

---

## 📚 Additional Resources

### Documentation Files

- `PROJECT_REPORT.md` - Comprehensive overview
- `GEMINI_API_INTEGRATION.md` - AI integration details
- `EXECUTION_FLOWS_AND_MODELS.md` - Technical deep dive
- `DOCUMENTATION_INDEX.md` - Navigation guide
- `README.md` - Original quick start

### External Resources

- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [FastAPI Docs](https://fastapi.tiangolo.com/)
- [Gemini API](https://ai.google.dev/)
- [PostgreSQL Docs](https://www.postgresql.org/docs/)

---

## 🤝 Support

**For Issues**:

1. Check logs: `backend/logs/` and ML service console
2. Review troubleshooting section above
3. Check GitHub Issues
4. Search documentation files
5. Contact project maintainers

---

**Setup Complete!** 🎉

You're ready to:

- ✅ Run ResumeAnalyser locally
- ✅ Test ML analysis
- ✅ Integrate Gemini API
- ✅ Deploy to production

**Next Steps**:

1. Try uploading a resume
2. Verify analysis works
3. Enable Gemini API (optional)
4. Customize for your needs
5. Deploy to production
