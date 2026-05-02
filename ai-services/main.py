from fastapi import FastAPI
from pydantic import BaseModel
from typing import TypedDict

from langgraph.graph import StateGraph, END
from dotenv import load_dotenv
load_dotenv()
app = FastAPI()


# ---------------------------
# Request Model
# ---------------------------
class TicketRequest(BaseModel):
    title: str
    description: str


# ---------------------------
# Shared State
# ---------------------------
class TicketState(TypedDict):
    title: str
    description: str
    category: str
    priority: str
    response: str
    confidence: float   # NEW
    escalate: bool


# ---------------------------
# Agent 1 - Triage
# ---------------------------
def triage_node(state: TicketState):

    text = (
        state["title"] + " " + state["description"]
    ).lower()

    if "payment" in text or "refund" in text:
        state["category"] = "BILLING"
        state["priority"] = "HIGH"

    elif "login" in text or "password" in text:
        state["category"] = "ACCOUNT"
        state["priority"] = "MEDIUM"

    else:
        state["category"] = "GENERAL"
        state["priority"] = "LOW"

    return state


# ---------------------------
# Agent 2 - Resolver
# ---------------------------
from rag import retrieve_context


from rag import retrieve_context
import requests
import os

OPENROUTER_API_KEY = os.getenv("openrouter.api.key")


def is_vague_query(query):
    words = query.split()
    return len(words) < 4  # very short queries = vague





def resolver_node(state):

    query = state["title"] + " " + state["description"]


    if is_vague_query(query):
        state["response"] = "Your issue description is unclear. Please provide more details so we can assist you better."
        state["confidence"] = 0.3
        return state

    context_chunks = retrieve_context(query)
    context = "\n\n".join(context_chunks)[:1500]

    prompt = f"""
You are a professional customer support assistant.

STRICT RULES:
- You MUST use the provided context
- Do NOT give generic advice
- Do NOT say "contact support"
- Extract exact information like refund timelines, rules, or actions
-If the user query is unclear or vague, DO NOT guess.
-Instead ask the user for more details and set confidence LOW.

Context:
{context}

User Issue:
{query}

Write a clear, specific answer based ONLY on the context.

Also return confidence (0–1).

Format STRICTLY as JSON:
{{
  "answer": "...",
  "confidence": 0.85
}}
"""

    try:
        response = requests.post(
            "https://openrouter.ai/api/v1/chat/completions",
            headers={
                "Authorization": f"Bearer {OPENROUTER_API_KEY}",
                "Content-Type": "application/json",
                "HTTP-Referer": "http://localhost",
                "X-Title": "multi-agent-system"
            },
            json={
                "model": "openai/gpt-3.5-turbo",
                "messages": [
                    {"role": "user", "content": prompt}
                ]
            }
        )

        result = response.json()["choices"][0]["message"]["content"]

        import json
        parsed = json.loads(result)

        state["response"] = parsed["answer"]
        state["confidence"] = parsed["confidence"]

    except Exception as e:
        print("ERROR:", e)
        state["response"] = "Our team is reviewing your issue."
        state["confidence"] = 0.3

    return state


# ---------------------------
# Agent 3 - Escalation
# ---------------------------
def escalation_node(state):

    # Combine AI + guardrail
    if state["confidence"] < 0.7 or state.get("escalate", False):
        state["escalate"] = True
    else:
        state["escalate"] = False

    return state


def guardrail_node(state):

    response = state.get("response", "").lower()
    confidence = state.get("confidence", 0)

    # Rule 1 — low confidence
    if confidence < 0.5:
        state["escalate"] = True

    # Rule 2 — vague answer detection
    if "must report" in response or "agreement" in response:
        state["escalate"] = True

    # Rule 3 — generic detection
    if "contact support" in response:
        state["escalate"] = True

    return state


# ---------------------------
# Build Graph
# ---------------------------
builder = StateGraph(TicketState)

builder.add_node("triage", triage_node)
builder.add_node("resolver", resolver_node)
builder.add_node("escalation", escalation_node)
builder.add_node("guardrail", guardrail_node)


builder.set_entry_point("triage")

builder.add_edge("triage", "resolver")
# builder.add_edge("resolver", "escalation")


builder.add_edge("resolver", "guardrail")
builder.add_edge("guardrail", "escalation")
builder.add_edge("escalation", END)

graph = builder.compile()


# ---------------------------
# API Endpoint
# ---------------------------
@app.post("/process-ticket")
def process_ticket(ticket: TicketRequest):

    result = graph.invoke({
        "title": ticket.title,
        "description": ticket.description
    })

    return result

