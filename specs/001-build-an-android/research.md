# Research: Continuous Audio Transcription and Cognitive Assistant

## Performance Goals

**Decision**:
- **Real-time transcription latency**: <500ms for local transcription.
- **Cloud transcription accuracy**: Word Error Rate (WER) < 10%.
- **Battery consumption**: <10% per hour during continuous recording.

**Rationale**:
- Low latency for local transcription is crucial for a good user experience.
- High accuracy for cloud transcription is needed for the "memory" and search features.
- Low battery consumption is essential for a background-running application.

**Alternatives considered**:
- Higher latency for local transcription was rejected as it would make the app feel sluggish.
- Lower accuracy for cloud transcription was rejected as it would make the search and action features unreliable.

## Project Structure

**Decision**:
- The project will be structured as a multi-project build with a shared `core` module.
- The projects will be `app` (the Android application) and `api` (the backend service).

**Rationale**:
- A multi-project structure will allow for better separation of concerns and independent development of the mobile app and backend.
- A shared `core` module will contain common code, such as data models and business logic.

**Alternatives considered**:
- A single project was rejected as it would lead to a monolithic and less maintainable codebase.

## Library Documentation

**Decision**:
- Library documentation will follow the `llms.txt` format.

**Rationale**:
- The `llms.txt` format is a simple and effective way to document libraries for both humans and AI.

**Alternatives considered**:
- Other documentation formats were considered, but `llms.txt` was chosen for its simplicity.

## Testing Strategy

**Decision**:
- Real dependencies will be used for integration testing.
- Mocks will be used for unit testing.

**Rationale**:
- Using real dependencies for integration testing provides a higher level of confidence that the system will work as expected in a production environment.
- Using mocks for unit testing allows for faster and more isolated tests.

**Alternatives considered**:
- Using mocks for all tests was rejected as it would not provide sufficient confidence in the system's correctness.

## Logging

**Decision**:
- Frontend logs will be sent to the backend for centralized logging and analysis.

**Rationale**:
- Centralized logging will make it easier to debug issues and monitor the health of the system.

**Alternatives considered**:
- Storing logs only on the device was rejected as it would make it difficult to access and analyze them.