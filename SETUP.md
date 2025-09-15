# Personal AI Android App - Setup Guide

## Quick Start

### Prerequisites
1. **Android Studio** (Latest version recommended)
2. **Java 8 or higher**
3. **Android SDK** with API level 33
4. **Python 3.8+** (for the backend API)

### Setup Steps

#### 1. Backend API Setup
```bash
# Navigate to the API directory
cd api

# Install Python dependencies
pip install -r requirements.txt

# Run the FastAPI server
cd src
python main.py
```
The API will be available at `http://localhost:8000`

#### 2. Android App Setup

**Option A: Using Android Studio (Recommended)**
1. Open Android Studio
2. Select "Open an existing project"
3. Navigate to `/mnt/c/Users/mathe/Programming/personalai/android`
4. Let Android Studio download and install any missing components
5. Accept SDK licenses when prompted
6. Click "Run" or use the green triangle button

**Option B: Command Line (Advanced)**
```bash
# Navigate to Android project
cd android

# Accept SDK licenses (if needed)
yes | $ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager --licenses

# Build the project
./gradlew build

# Install on connected device/emulator
./gradlew installDebug
```

### Running the App

1. **Start an Android Emulator** or connect an Android device
2. **Run the backend API** (from step 1 above)
3. **Launch the Android app** from Android Studio

### App Features

#### Main Screen
- View list of all recording sessions
- Tap "+" to create a new session
- Tap "Memory" icon to ask questions about recordings

#### Audio Recording
- App continuously records audio in the background
- 30-180 minute rolling buffer
- Save sessions retroactively

#### Database
- Local SQLite database with Room
- Automatic cloud sync (when backend is running)
- Offline-first architecture

### Project Structure

```
android/
├── app/           # Main application module
├── data/          # Data layer (Room, repositories)
├── core/          # Business logic and utilities
├── audio/         # Audio recording service
└── stt/           # Speech-to-text processing
```

### Configuration

#### Audio Permissions
The app requires microphone permission for audio recording. Grant this when prompted.

#### Network Configuration
Update the API endpoint in the app configuration:
- Default: `http://10.0.2.2:8000` (for emulator)
- For device: Use your computer's IP address

### Troubleshooting

#### Build Issues
1. **SDK License Error**: Accept SDK licenses in Android Studio
2. **Gradle Error**: Ensure Java 8+ is installed
3. **Module Not Found**: Sync project in Android Studio

#### Runtime Issues
1. **Audio Permission**: Grant microphone permission in app settings
2. **Network Error**: Ensure backend API is running
3. **Database Error**: Clear app data and restart

### Development

#### Key Components
- `MainActivity.kt`: Main entry point with Hilt integration
- `MainScreen.kt`: Primary UI with session list
- `AudioRecorderService.kt`: Background audio recording
- `PersonalAIDatabase.kt`: Room database configuration
- `SessionRepository.kt`: Data access layer

#### Testing
```bash
# Run unit tests
./gradlew test

# Run instrumentation tests
./gradlew connectedAndroidTest
```

### API Endpoints

The backend provides these endpoints:
- `POST /sessions` - Create new session
- `POST /transcriptions` - Submit for transcription
- `POST /search` - Search through sessions
- `POST /actions` - Trigger actions
- `GET /sessions` - List all sessions

### Next Steps

1. Grant microphone permission when prompted
2. Start recording by tapping the record button
3. Have conversations - they'll be recorded automatically
4. Save interesting portions as sessions
5. Use the search feature to find specific content
6. Ask questions in the Memory section

The app demonstrates a complete personal AI assistant with continuous audio recording, transcription, and intelligent search capabilities.