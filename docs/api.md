# Personal AI API Documentation

This document describes the REST API endpoints for the Personal AI application.

## Base URL

```
http://localhost:8000
```

## Authentication

Currently, the API does not require authentication. In production, implement proper authentication using JWT tokens or API keys.

## Endpoints

### Sessions

#### Create Session
Creates a new recording session.

```http
POST /sessions
```

**Request Body:**
```json
{
  "user_id": "string (required)",
  "metadata": {
    "device": "string",
    "app_version": "string"
  }
}
```

**Response (201 Created):**
```json
{
  "session_id": "uuid",
  "user_id": "string",
  "created_at": "ISO-8601 timestamp"
}
```

**Error Responses:**
- `400 Bad Request` - Missing or invalid user_id
- `500 Internal Server Error` - Server error

#### Get Sessions
Retrieves all sessions.

```http
GET /sessions
```

**Response (200 OK):**
```json
[
  {
    "session_id": "uuid",
    "user_id": "string",
    "metadata": {},
    "created_at": "ISO-8601 timestamp"
  }
]
```

#### Get Session by ID
Retrieves a specific session.

```http
GET /sessions/{session_id}
```

**Response (200 OK):**
```json
{
  "session_id": "uuid",
  "user_id": "string",
  "metadata": {},
  "created_at": "ISO-8601 timestamp"
}
```

**Error Responses:**
- `404 Not Found` - Session not found

### Transcriptions

#### Create Transcription
Creates a new transcription for a session.

```http
POST /transcriptions
```

**Request Body:**
```json
{
  "session_id": "string (required)",
  "text": "string (required)",
  "start_time": "number (required) - Unix timestamp with milliseconds",
  "end_time": "number (required) - Unix timestamp with milliseconds",
  "confidence": "number (optional) - 0.0 to 1.0",
  "metadata": {
    "source": "local_whisper | cloud_api",
    "language": "string"
  }
}
```

**Response (201 Created):**
```json
{
  "transcription_id": "uuid",
  "session_id": "string",
  "text": "string",
  "created_at": "ISO-8601 timestamp"
}
```

**Error Responses:**
- `400 Bad Request` - Missing required fields or invalid timestamps
- `404 Not Found` - Session not found

### Highlights

#### Create Highlight
Creates a new highlight for a session.

```http
POST /sessions/{session_id}/highlights
```

**Request Body:**
```json
{
  "text": "string (required)",
  "start_time": "number (required)",
  "end_time": "number (required)",
  "category": "string (optional) - default: 'important'",
  "metadata": {
    "user_marked": "boolean",
    "importance": "string"
  }
}
```

**Response (201 Created):**
```json
{
  "highlight_id": "uuid",
  "session_id": "string",
  "text": "string",
  "category": "string",
  "created_at": "ISO-8601 timestamp"
}
```

**Error Responses:**
- `400 Bad Request` - Missing text field
- `404 Not Found` - Session not found

### Search

#### Search Memory
Searches through transcriptions and highlights.

```http
POST /search
```

**Request Body:**
```json
{
  "query": "string (required)",
  "user_id": "string (required)",
  "filters": {
    "date_range": {
      "start": "ISO-8601 timestamp",
      "end": "ISO-8601 timestamp"
    },
    "categories": ["string"]
  },
  "limit": "number (optional) - default: 10",
  "semantic_search": "boolean (optional) - default: false"
}
```

**Response (200 OK):**
```json
{
  "results": [
    {
      "transcription_id": "uuid (optional)",
      "highlight_id": "uuid (optional)",
      "session_id": "string",
      "text": "string",
      "similarity_score": "number (if semantic_search=true)"
    }
  ],
  "total_count": "number",
  "similarity_scores": ["number"] // only if semantic_search=true
}
```

**Error Responses:**
- `400 Bad Request` - Missing query or user_id

### Actions

#### Create Action
Creates a new action item.

```http
POST /actions
```

**Request Body:**
```json
{
  "session_id": "string (required)",
  "action_type": "string (required) - one of: reminder, task, calendar_event, note",
  "content": "string (required)",
  "due_date": "string (optional) - ISO-8601 timestamp",
  "priority": "string (optional) - default: 'medium'",
  "metadata": {
    "auto_generated": "boolean",
    "confidence": "number",
    "source_transcript": "string"
  }
}
```

**Response (201 Created):**
```json
{
  "action_id": "uuid",
  "session_id": "string",
  "action_type": "string",
  "content": "string",
  "created_at": "ISO-8601 timestamp"
}
```

**Error Responses:**
- `400 Bad Request` - Missing content or invalid action_type

#### Trigger Action
Triggers/executes an action.

```http
POST /actions/{action_id}/trigger
```

**Request Body:**
```json
{
  "trigger_type": "string (optional) - default: 'manual'",
  "metadata": {
    "triggered_by": "string",
    "device": "string"
  }
}
```

**Response (200 OK):**
```json
{
  "triggered_at": "ISO-8601 timestamp",
  "status": "triggered"
}
```

**Error Responses:**
- `404 Not Found` - Action not found

## Data Models

### Session
Represents a recording session.

```json
{
  "id": "uuid",
  "user_id": "string",
  "name": "string",
  "audio_path": "string",
  "created_at": "number (Unix timestamp)",
  "updated_at": "number (Unix timestamp)"
}
```

### Transcription
Represents transcribed text from audio.

```json
{
  "id": "uuid",
  "session_id": "string",
  "text": "string",
  "start_time": "number",
  "end_time": "number",
  "confidence": "number (0.0-1.0)",
  "language": "string",
  "created_at": "number",
  "updated_at": "number"
}
```

### Highlight
Represents an important segment marked by user or AI.

```json
{
  "id": "uuid",
  "session_id": "string",
  "text": "string",
  "start_time": "number",
  "end_time": "number",
  "category": "string",
  "user_marked": "boolean",
  "created_at": "number",
  "updated_at": "number"
}
```

### Action
Represents an action item extracted from conversations.

```json
{
  "id": "uuid",
  "session_id": "string",
  "action_type": "string",
  "content": "string",
  "due_date": "number (optional)",
  "priority": "string",
  "status": "string",
  "auto_generated": "boolean",
  "created_at": "number",
  "updated_at": "number",
  "triggered_at": "number (optional)",
  "completed_at": "number (optional)"
}
```

## Error Handling

All endpoints return errors in the following format:

```json
{
  "error": "string - Human readable error message"
}
```

Common HTTP status codes:
- `200 OK` - Request successful
- `201 Created` - Resource created successfully
- `400 Bad Request` - Invalid request data
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

## Rate Limiting

Currently no rate limiting is implemented. In production, implement rate limiting to prevent abuse.

## Changelog

### Version 1.0.0
- Initial API implementation
- Sessions, transcriptions, highlights, search, and actions endpoints
- Basic error handling and validation