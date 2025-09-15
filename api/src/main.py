from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from typing import List, Optional, Dict, Any
import uuid
from datetime import datetime

app = FastAPI(title="Personal AI API", version="1.0.0")

# Pydantic models
class SessionCreate(BaseModel):
    user_id: str
    metadata: Optional[Dict[str, Any]] = {}

class SessionResponse(BaseModel):
    session_id: str
    user_id: str
    created_at: str

class TranscriptionCreate(BaseModel):
    session_id: str
    text: str
    start_time: float
    end_time: float
    confidence: Optional[float] = 0.0
    metadata: Optional[Dict[str, Any]] = {}

class TranscriptionResponse(BaseModel):
    transcription_id: str
    session_id: str
    text: str
    created_at: str

class HighlightCreate(BaseModel):
    text: str
    start_time: float
    end_time: float
    category: Optional[str] = "important"
    metadata: Optional[Dict[str, Any]] = {}

class HighlightResponse(BaseModel):
    highlight_id: str
    session_id: str
    text: str
    category: str
    created_at: str

class SearchRequest(BaseModel):
    query: str
    user_id: str
    filters: Optional[Dict[str, Any]] = {}
    limit: Optional[int] = 10
    semantic_search: Optional[bool] = False

class SearchResult(BaseModel):
    results: List[Dict[str, Any]]
    total_count: int
    similarity_scores: Optional[List[float]] = None

class ActionCreate(BaseModel):
    session_id: str
    action_type: str
    content: str
    due_date: Optional[str] = None
    priority: Optional[str] = "medium"
    metadata: Optional[Dict[str, Any]] = {}

class ActionResponse(BaseModel):
    action_id: str
    session_id: str
    action_type: str
    content: str
    created_at: str

class ActionTrigger(BaseModel):
    trigger_type: str = "manual"
    metadata: Optional[Dict[str, Any]] = {}

class ActionTriggerResponse(BaseModel):
    triggered_at: str
    status: str

# In-memory storage (replace with database in production)
sessions = {}
transcriptions = {}
highlights = {}
actions = {}

@app.get("/")
async def root():
    return {"message": "Personal AI API"}

@app.post("/sessions", response_model=SessionResponse)
async def create_session(session: SessionCreate):
    if not session.user_id:
        raise HTTPException(status_code=400, detail={"error": "user_id is required"})

    session_id = str(uuid.uuid4())
    created_at = datetime.now().isoformat()

    new_session = {
        "session_id": session_id,
        "user_id": session.user_id,
        "metadata": session.metadata,
        "created_at": created_at
    }

    sessions[session_id] = new_session

    return SessionResponse(
        session_id=session_id,
        user_id=session.user_id,
        created_at=created_at
    )

@app.post("/transcriptions", response_model=TranscriptionResponse)
async def create_transcription(transcription: TranscriptionCreate):
    if not transcription.session_id:
        raise HTTPException(status_code=400, detail={"error": "session_id is required"})

    if transcription.session_id not in sessions:
        raise HTTPException(status_code=404, detail="Session not found")

    if transcription.start_time >= transcription.end_time:
        raise HTTPException(status_code=400, detail={"error": "Invalid timestamps: start_time must be before end_time"})

    transcription_id = str(uuid.uuid4())
    created_at = datetime.now().isoformat()

    new_transcription = {
        "transcription_id": transcription_id,
        "session_id": transcription.session_id,
        "text": transcription.text,
        "start_time": transcription.start_time,
        "end_time": transcription.end_time,
        "confidence": transcription.confidence,
        "metadata": transcription.metadata,
        "created_at": created_at
    }

    transcriptions[transcription_id] = new_transcription

    return TranscriptionResponse(
        transcription_id=transcription_id,
        session_id=transcription.session_id,
        text=transcription.text,
        created_at=created_at
    )

@app.post("/sessions/{session_id}/highlights", response_model=HighlightResponse)
async def create_highlight(session_id: str, highlight: HighlightCreate):
    if not highlight.text:
        raise HTTPException(status_code=400, detail={"error": "text is required"})

    if session_id not in sessions:
        raise HTTPException(status_code=404, detail={"error": "Session not found"})

    highlight_id = str(uuid.uuid4())
    created_at = datetime.now().isoformat()

    new_highlight = {
        "highlight_id": highlight_id,
        "session_id": session_id,
        "text": highlight.text,
        "start_time": highlight.start_time,
        "end_time": highlight.end_time,
        "category": highlight.category,
        "metadata": highlight.metadata,
        "created_at": created_at
    }

    highlights[highlight_id] = new_highlight

    return HighlightResponse(
        highlight_id=highlight_id,
        session_id=session_id,
        text=highlight.text,
        category=highlight.category,
        created_at=created_at
    )

@app.post("/search", response_model=SearchResult)
async def search_sessions(search: SearchRequest):
    if not search.query:
        raise HTTPException(status_code=400, detail={"error": "query is required"})

    if not search.user_id:
        raise HTTPException(status_code=400, detail={"error": "user_id is required"})

    # Simple mock search implementation
    results = []
    similarity_scores = []

    # Search through transcriptions
    for transcription_id, transcription in transcriptions.items():
        if search.query.lower() in transcription["text"].lower():
            session = sessions.get(transcription["session_id"], {})
            if session.get("user_id") == search.user_id:
                result = {
                    "transcription_id": transcription_id,
                    "session_id": transcription["session_id"],
                    "text": transcription["text"],
                    "similarity_score": 0.85  # Mock similarity score
                }
                results.append(result)
                if search.semantic_search:
                    similarity_scores.append(0.85)

    # Search through highlights
    for highlight_id, highlight in highlights.items():
        if search.query.lower() in highlight["text"].lower():
            session = sessions.get(highlight["session_id"], {})
            if session.get("user_id") == search.user_id:
                result = {
                    "highlight_id": highlight_id,
                    "session_id": highlight["session_id"],
                    "text": highlight["text"],
                    "category": highlight["category"],
                    "similarity_score": 0.75  # Mock similarity score
                }
                results.append(result)
                if search.semantic_search:
                    similarity_scores.append(0.75)

    # Apply limit
    if search.limit and len(results) > search.limit:
        results = results[:search.limit]
        if similarity_scores:
            similarity_scores = similarity_scores[:search.limit]

    return SearchResult(
        results=results,
        total_count=len(results),
        similarity_scores=similarity_scores if search.semantic_search else None
    )

@app.post("/actions", response_model=ActionResponse)
async def create_action(action: ActionCreate):
    if not action.content:
        raise HTTPException(status_code=400, detail={"error": "content is required"})

    valid_action_types = ["reminder", "task", "calendar_event", "note"]
    if action.action_type not in valid_action_types:
        raise HTTPException(status_code=400, detail={"error": f"Invalid action_type. Must be one of: {valid_action_types}"})

    action_id = str(uuid.uuid4())
    created_at = datetime.now().isoformat()

    new_action = {
        "action_id": action_id,
        "session_id": action.session_id,
        "action_type": action.action_type,
        "content": action.content,
        "due_date": action.due_date,
        "priority": action.priority,
        "metadata": action.metadata,
        "status": "pending",
        "created_at": created_at,
        "triggered_at": None
    }

    actions[action_id] = new_action

    return ActionResponse(
        action_id=action_id,
        session_id=action.session_id,
        action_type=action.action_type,
        content=action.content,
        created_at=created_at
    )

@app.post("/actions/{action_id}/trigger", response_model=ActionTriggerResponse)
async def trigger_action(action_id: str, trigger: ActionTrigger):
    if action_id not in actions:
        raise HTTPException(status_code=404, detail={"error": "Action not found"})

    triggered_at = datetime.now().isoformat()
    actions[action_id]["triggered_at"] = triggered_at
    actions[action_id]["status"] = "triggered"

    return ActionTriggerResponse(
        triggered_at=triggered_at,
        status="triggered"
    )

@app.get("/sessions")
async def get_sessions():
    return list(sessions.values())

@app.get("/sessions/{session_id}")
async def get_session(session_id: str):
    if session_id not in sessions:
        raise HTTPException(status_code=404, detail="Session not found")
    return sessions[session_id]

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8001)