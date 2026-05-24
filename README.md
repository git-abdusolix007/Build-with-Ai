# SkillPrint — Build with AI Hackathon Project

AI-powered educational analytics platform for public and higher education.

## Overview

SkillPrint transforms raw exam performance into structured skill intelligence.

The platform helps:
- professors analyze class-wide learning outcomes,
- students understand strengths and weaknesses,
- institutions identify skill gaps,
- future employers match students to suitable opportunities.

This project was developed for the **Build with AI Hackathon** under the **Public and Higher Education** track.

---

# Current Project Structure

```text
Build-with-Ai/
├── skillprint-backend      # FastAPI backend
├── skillprint-frontend     # React + Vite frontend
├── stem-tutor-ai           # Experimental AI tutoring app
```

---

# Tech Stack

## Frontend
- React
- TypeScript
- Tailwind CSS
- Vite

## Backend
- FastAPI
- SQLite
- SQLAlchemy

## AI
- Azure OpenAI
- GPT-4.1 / GPT-4.1-mini

## Deployment
- GitHub
- Vercel

---

# Features Currently Working

## Frontend
- Professor dashboard UI
- Student analytics dashboard
- Radar chart visualization
- Question tagging interface
- CSV upload interface
- Responsive layout
- Multi-page routing

## Backend
- FastAPI server
- SQLite database
- REST API endpoints
- Exam/question models
- Student skill profile calculations
- CSV parsing and validation
- Exam-question relationship validation

## Analytics
- Skill breakdown generation
- Topic-level analysis
- Strength/weakness identification
- Heatmap generation
- Profile recalculation pipeline

## Demo Data
- Multiple exams
- Tagged questions
- Multiple students
- Realistic scoring distributions
- Career matching examples

---

# Features Partially Working

## CSV Upload Pipeline
Current status:
- Upload works
- Parsing works
- Validation works

Still improving:
- exam-selection workflow
- multi-exam upload UX
- analytics refresh synchronization

## AI Features
Current status:
- Azure OpenAI integration structure exists
- prompts and architecture prepared

Still improving:
- live model integration
- automated narrative generation
- advanced semantic evaluation

## Career Matching
Current status:
- job matching architecture exists
- demo matching logic exists

Still improving:
- matching accuracy
- competency weighting
- recommendation explanations

---

# Features Not Yet Implemented

- Authentication/login system
- Real user accounts
- Cloud database
- Production backend hosting
- Real-time collaboration
- OCR-based exam paper analysis
- Full AI grading system
- Notification system
- Advanced settings/profile management

---

# Experimental App

## stem-tutor-ai

This is an experimental AI tutoring/mobile-app direction currently under development.

Current status:
- separate prototype project
- NOT currently connected to the main SkillPrint platform

Future plan:
- integrate tutoring recommendations directly from SkillPrint analytics
- generate personalized exercises based on weak skills
- connect student analytics with adaptive AI tutoring

---

# Vision

Future versions aim to support:
- AI-powered evaluation of already graded papers,
- OCR-based handwritten exam analysis,
- adaptive personalized tutoring,
- institution-wide learning analytics,
- career readiness scoring,
- intelligent educational recommendations.

---

# Running Locally

## Frontend

```bash
cd skillprint-frontend
npm install
npm run dev
```

Frontend:
```text
http://localhost:5173
```

---

## Backend

```bash
cd skillprint-backend
python -m venv venv
.\venv\Scripts\activate
pip install -r requirements.txt
uvicorn main:app --reload
```

Backend:
```text
http://localhost:8000
```

Swagger Docs:
```text
http://localhost:8000/docs
```

---

# Deployment

## Frontend
Hosted with:
- Vercel

## Backend
Planned:
- Azure App Service / Render

---

# Important Notes

This project is currently an MVP/hackathon prototype.

Some UI elements are placeholders or partially connected while core analytics functionality is actively being developed.

The primary focus of the current version is:
- educational analytics,
- skill mapping,
- performance visualization,
- AI-assisted insight generation.

---

# Team Notes

Developed using:
- ChatGPT Codex
- Cursor
- GitHub Copilot
- Azure OpenAI
- Stitch AI
- GitHub Education Pack
- Azure Credits

---

# Future Roadmap

- Full AI-powered grading
- Adaptive learning engine
- Mobile app integration
- Institution analytics dashboard
- Career pathway recommendations
- Personalized tutoring workflows
- LMS integration
- Multi-university deployment
