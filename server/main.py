from fastapi import FastAPI
from pydantic import BaseModel
from fastapi.concurrency import run_in_threadpool
import requests
import logging
import sqlite3
from requests.exceptions import Timeout, RequestException

# =======================
# CONFIG
# =======================
app = FastAPI(title="Personal Jk Brain")

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger("JkBrain")

OLLAMA_URL = "http://127.0.0.1:11434/api/generate"
OLLAMA_MODEL = "tinyllama"

SYSTEM_PROMPT = """You are Jarvis, an intelligent AI assistant.
Reply in ONE clear sentence.
Be helpful and concise.
"""

DB_FILE = "jarvis.db"
MAX_TURNS = 2   # SAFE for low RAM

# =======================
# DATABASE
# =======================
def get_db():
    return sqlite3.connect(DB_FILE, check_same_thread=False)

def init_db():
    with get_db() as conn:
        conn.execute("""
        CREATE TABLE IF NOT EXISTS memory (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id TEXT,
            role TEXT,
            message TEXT
        )
        """)

init_db()

# =======================
# MODEL
# =======================
class PromptRequest(BaseModel):
    text: str
    user_id: str

# =======================
# HELPERS
# =======================
def is_greeting(text: str) -> bool:
    return text.strip().lower() in {"hi", "hello", "hey", "hai", "hlo"}

def save_message(user_id, role, message):
    with get_db() as conn:
        conn.execute(
            "INSERT INTO memory (user_id, role, message) VALUES (?, ?, ?)",
            (user_id, role, message)
        )

def load_history(user_id):
    with get_db() as conn:
        cur = conn.execute(
            """SELECT role, message FROM memory
               WHERE user_id=?
               ORDER BY id DESC
               LIMIT ?""",
            (user_id, MAX_TURNS * 2)
        )
        rows = cur.fetchall()
    return list(reversed(rows))

def call_ollama(payload):
    try:
        response = requests.post(
            OLLAMA_URL,
            json=payload,
            timeout=120
        )
        response.raise_for_status()
        return response.json().get("response", "").strip()

    except Timeout:
        return "⚠️ Jarvis is thinking too long. Try again."

    except RequestException:
        return "❌ Jarvis brain is offline."

# =======================
# ROUTES
# =======================
@app.get("/")
def root():
    return {"status": "online", "message": "Jk Brain is active"}

@app.get("/health")
def health():
    return {"status": "online", "brain": "jarvis"}

@app.post("/v1/chat")
async def chat(request: PromptRequest):

    # Greeting shortcut
    if is_greeting(request.text):
        return {"response": "Hello! 👋 How can I help you?"}

    save_message(request.user_id, "user", request.text)

    history = load_history(request.user_id)
    context = [f"{r.capitalize()}: {m}" for r, m in history]

    prompt = f"""{SYSTEM_PROMPT}

Conversation:
{chr(10).join(context)}

Jarvis:"""

    payload = {
        "model": OLLAMA_MODEL,
        "prompt": prompt,
        "stream": False,
        "options": {
            "temperature": 0.2,
            "num_predict": 32
        }
    }

    text = await run_in_threadpool(
        lambda: call_ollama(payload)
    )

    if not text:
        text = "Okay."

    # Enforce one sentence
    text = text.replace("\n", " ")
    for end in [".", "!", "?"]:
        if end in text:
            text = text.split(end)[0] + end
            break

    save_message(request.user_id, "jarvis", text)

    return {"response": text}

# =======================
# RUN
# =======================
if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="127.0.0.1", port=8000)