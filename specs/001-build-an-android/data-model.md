# Data Model: Continuous Audio Transcription and Cognitive Assistant

## Entities

### User
The primary user of the application.

**Fields**:
- `id`: String (UUID)
- `name`: String
- `email`: String
- `createdAt`: DateTime
- `updatedAt`: DateTime

### Session
A saved recording with its transcription, speaker labels, and metadata.

**Fields**:
- `id`: String (UUID)
- `userId`: String (foreign key to User)
- `name`: String
- `audioPath`: String
- `createdAt`: DateTime
- `updatedAt`: DateTime

### Transcription
The text representation of the audio, with timestamps and speaker information.

**Fields**:
- `id`: String (UUID)
- `sessionId`: String (foreign key to Session)
- `text`: String
- `timestamps`: JSON
- `speakerInfo`: JSON
- `createdAt`: DateTime
- `updatedAt`: DateTime

### Highlight
A user-marked point of interest within a session.

**Fields**:
- `id`: String (UUID)
- `sessionId`: String (foreign key to Session)
- `startTime`: Integer
- `endTime`: Integer
- `note`: String
- `createdAt`: DateTime
- `updatedAt`: DateTime

### Action
An external event triggered from the application (e.g., a calendar event).

**Fields**:
- `id`: String (UUID)
- `sessionId`: String (foreign key to Session)
- `type`: String (e.g., "create_task", "calendar_event")
- `payload`: JSON
- `status`: String (e.g., "pending", "success", "failure")
- `createdAt`: DateTime
- `updatedAt`: DateTime

### SyncJob
A job to sync data with the cloud.

**Fields**:
- `id`: String (UUID)
- `entity`: String (e.g., "Session", "Transcription")
- `entityId`: String
- `status`: String (e.g., "pending", "in_progress", "success", "failure")
- `createdAt`: DateTime
- `updatedAt`: DateTime

### ChunkLocalCache
A local cache of audio chunks.

**Fields**:
- `id`: String (UUID)
- `audioPath`: String
- `startTime`: Integer
- `endTime`: Integer
- `createdAt`: DateTime