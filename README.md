# Personal AI - Continuous Audio Transcription and Cognitive Assistant

A comprehensive Android application that continuously captures and transcribes audio, allowing users to retroactively save sessions, search through conversations, and take intelligent actions based on the content.

## Features

### Core Functionality
- **Continuous Audio Recording**: Captures audio in the background with a rolling buffer
- **Smart Session Management**: Save portions of the rolling buffer as named sessions
- **Real-time Transcription**: Local and cloud-based transcription for quick results and high accuracy
- **Speaker Diarization**: Identify different speakers in conversations
- **Intelligent Search**: Search through all saved sessions with natural language queries
- **Action Triggers**: Create tasks, calendar events, and other actions from conversation content

### Technical Features
- **Modular Architecture**: Clean separation of concerns with multiple modules
- **Modern Android Stack**: Jetpack Compose, Room, Hilt, Coroutines, Flow
- **Offline-first**: Local storage with cloud sync capabilities
- **Background Processing**: Continuous recording with foreground service
- **Audio Processing**: Ring buffer for efficient memory usage
- **REST API**: FastAPI backend for cloud processing and sync

## Project Structure

```
personalai/
├── android/                    # Android application
│   ├── app/                   # Main application module
│   ├── core/                  # Core business logic and utilities
│   ├── audio/                 # Audio recording and processing
│   ├── stt/                   # Speech-to-text functionality
│   └── data/                  # Data layer with Room entities and repositories
├── api/                       # FastAPI backend
│   └── src/
│       ├── main.py           # Main API server
│       └── requirements.txt  # Python dependencies
└── specs/                     # Project specifications and documentation
    └── 001-build-an-android/
        ├── spec.md           # Feature specification
        ├── plan.md           # Implementation plan
        ├── data-model.md     # Data model documentation
        ├── quickstart.md     # User guide
        └── contracts/        # API contracts
            └── openapi.yaml  # OpenAPI specification
```

## Android Architecture

### Modules
- **app**: Main application with UI components (Activities, Fragments, ViewModels)
- **core**: Business logic, use cases, and shared utilities
- **audio**: Audio recording, processing, and ring buffer implementation
- **stt**: Speech-to-text processing (local and cloud)
- **data**: Data layer with Room database, entities, DAOs, and repositories

### Key Components
- **Room Database**: Local storage for sessions, transcriptions, highlights, and actions
- **AudioRecorderService**: Foreground service for continuous audio recording
- **RingBuffer**: Efficient circular buffer for audio data storage
- **Repository Pattern**: Clean data access layer
- **Use Cases**: Business logic encapsulation
- **Jetpack Compose UI**: Modern declarative UI

## Backend API

### Endpoints
- `POST /sessions` - Create a new session
- `POST /transcriptions` - Submit audio for transcription
- `POST /sessions/{id}/highlights` - Create highlights in sessions
- `POST /search` - Search through transcribed content
- `POST /actions` - Trigger intelligent actions

### Technology Stack
- **FastAPI**: Modern Python web framework
- **Pydantic**: Data validation and serialization
- **uvicorn**: ASGI server

## Setup Instructions

### Android Application

1. **Prerequisites**
   - Android Studio Arctic Fox or later
   - Android SDK 24+
   - Kotlin 1.9.0+

2. **Build the project**
   ```bash
   cd android
   ./gradlew build
   ```

3. **Run the application**
   - Open Android Studio
   - Import the android project
   - Run on device or emulator

### Backend API

1. **Prerequisites**
   - Python 3.8+
   - pip

2. **Install dependencies**
   ```bash
   cd api
   pip install -r requirements.txt
   ```

3. **Run the server**
   ```bash
   cd api/src
   python main.py
   ```

   The API will be available at `http://localhost:8000`

## Usage

### Getting Started

1. **Launch the app** and grant microphone permissions
2. **Start recording** by tapping the record button
3. **Have conversations** - the app records continuously in the background
4. **Save sessions** by choosing a time range from the rolling buffer
5. **View transcriptions** in the session details
6. **Search and highlight** important moments
7. **Ask questions** about your conversations in the Memory section

### Features

#### Continuous Recording
- The app maintains a 30-180 minute rolling buffer of audio
- Low battery impact with efficient audio processing
- Automatic cleanup of old audio data

#### Session Management
- Retroactively save any portion of recent audio
- Name and organize your sessions
- View chronological list of all sessions

#### Transcription
- Local transcription for immediate results
- Cloud processing for higher accuracy
- Speaker identification and diarization

#### Search and Memory
- Natural language search across all sessions
- Ask questions about recent conversations
- Find specific topics or moments quickly

#### Actions
- Create tasks from conversation content
- Schedule calendar events
- Trigger custom automations

## Development

### Code Style
- Kotlin code style following Android conventions
- Detekt for static analysis and linting
- EditorConfig for consistent formatting

### Testing
- Unit tests for ViewModels, Use Cases, and Repositories
- Integration tests for database operations
- UI tests with Compose testing framework

### Architecture Principles
- Clean Architecture with clear separation of concerns
- MVVM pattern for UI components
- Repository pattern for data access
- Dependency Injection with Hilt
- Reactive programming with Coroutines and Flow

## Privacy and Security

- **Local-first**: Core functionality works offline
- **Encrypted storage**: Sensitive data encrypted at rest
- **Minimal data collection**: Only necessary data is processed
- **User control**: Full control over data retention and deletion
- **Transparent processing**: Clear indication of local vs cloud processing

## License

This project is for educational and demonstration purposes.

## Contributing

This is a reference implementation. For production use, consider:
- Robust error handling and edge cases
- Performance optimization for long recordings
- Advanced speech processing features
- Integration with more external services
- Comprehensive testing suite
- Security auditing and compliance