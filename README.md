# Multi-Agent AI Support System

An AI-powered support automation platform that uses **agentic workflows, RAG pipelines, and LLM reasoning** to handle customer tickets intelligently.

---

## 🚀 Features

* Multi-agent workflow (LangGraph)

  * Triage Agent → classification
  * Resolver Agent → RAG + LLM response
  * Guardrail Layer → validation
  * Escalation Agent → decision making

* Retrieval-Augmented Generation (RAG)

  * Vector search using Qdrant
  * Semantic retrieval from enterprise PDFs

* AI Decision System

  * Confidence scoring
  * Guardrails (hallucination detection, vague query handling)
  * Smart escalation to human support

* Full-stack system

  * Spring Boot backend
  * FastAPI AI service
  * React frontend (user + admin dashboard)

---

## 🧠 System Architecture

User → React → Spring Boot → FastAPI (LangGraph)
→ Qdrant (vector search) → LLM → Guardrails → Decision → DB

---

## ⚙️ Tech Stack

**Backend:** Spring Boot, REST APIs, MySQL
**AI Service:** FastAPI, LangGraph, OpenRouter (LLM)
**RAG:** SentenceTransformers, Qdrant, PyMuPDF
**Frontend:** React, Tailwind CSS

---

## 🧩 Agent Workflow

1. **Triage Agent**

   * Classifies category & priority

2. **Resolver Agent**

   * Retrieves context from vector DB
   * Generates response using LLM
   * Outputs confidence score

3. **Guardrail Layer**

   * Detects:

     * vague queries
     * hallucinations
     * low-confidence outputs

4. **Escalation Agent**

   * Decides:

     * RESOLVED vs ESCALATED

---

## 📊 Observability

* AI latency tracking
* Confidence logging
* Escalation rate monitoring

---

## 🖥️ UI

### End User

* Submit ticket
* Get instant AI response
* Track status

### Admin Dashboard

* View tickets
* Monitor agent decisions
* Analyze escalation trends

---

## 🛠️ Setup

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

### AI Service

```bash
cd ai-service
pip install -r requirements.txt
uvicorn main:app --reload
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

---

## 🎯 Why This Project

This project demonstrates:

* Agentic AI workflows
* RAG pipelines
* LLM integration in real applications
* Production-style guardrails and monitoring
