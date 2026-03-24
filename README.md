# 🚀 AI Job Matcher

An intelligent backend-driven system that analyzes user resumes, matches them with relevant job opportunities, identifies skill gaps, and recommends personalized learning resources along with a structured roadmap.

---

## 📌 Overview

The **AI Job Matcher** is designed to:

- 📄 Parse and analyze resumes  
- 🧠 Extract and normalize skills  
- 🔍 Match jobs based on skill relevance  
- 📊 Rank jobs using AI-based scoring  
- ⚠️ Detect missing skills (skill gap analysis)  
- 📚 Recommend learning resources  
- 🗺️ Generate a personalized learning roadmap  

---

## 🏗️ Architecture

User Resume → Resume Parser → Skill Extraction  
                                 ↓  
                        Job Matching Engine  
                                 ↓  
                         AI Scoring System  
                                 ↓  
                      Skill Gap Detection  
                                 ↓  
                Recommendation Engine  
                                 ↓  
          Learning Resources + 7-Day Plan  

---

## 🧩 Core Features

### Resume Parsing
Extracts structured data such as contact info, skills, experience, and education.

### Job Matching
Matches resumes with job descriptions using similarity scoring.

### Skill Gap Detection
Identifies missing skills required for target jobs.

### Recommendation Engine
Suggests learning resources and avoids duplicate storage.

### Roadmap Generator
Creates a personalized 7-day learning plan.

---

## 🛠️ Tech Stack

- Backend: Java, Spring Boot  
- Database: PostgreSQL  
- Frontend: React, Tailwind CSS  

---

## ⚙️ Setup

```bash
git clone https://github.com/your-username/ai-job-matcher.git
cd ai-job-matcher
```

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

