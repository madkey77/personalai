# Tasks: Continuous Audio Transcription and Cognitive Assistant

**Input**: Design documents from `/specs/001-build-an-android/`
**Prerequisites**: plan.md (required), research.md, data-model.md, contracts/

## Execution Flow (main)
```
1. Load plan.md from feature directory
   → If not found: ERROR "No implementation plan found"
   → Extract: tech stack, libraries, structure
2. Load optional design documents:
   → data-model.md: Extract entities → model tasks
   → contracts/: Each file → contract test task
   → research.md: Extract decisions → setup tasks
3. Generate tasks by category:
   → Setup: project init, dependencies, linting
   → Tests: contract tests, integration tests
   → Core: models, services, CLI commands
   → Integration: DB, middleware, logging
   → Polish: unit tests, performance, docs
4. Apply task rules:
   → Different files = mark [P] for parallel
   → Same file = sequential (no [P])
   → Tests before implementation (TDD)
5. Number tasks sequentially (T001, T002...)
6. Generate dependency graph
7. Create parallel execution examples
8. Validate task completeness:
   → All contracts have tests?
   → All entities have models?
   → All endpoints implemented?
9. Return: SUCCESS (tasks ready for execution)
```

## Format: `[ID] [P?] Description`
- **[P]**: Can run in parallel (different files, no dependencies)
- Include exact file paths in descriptions

## Path Conventions
- **Mobile**: `api/src/`, `android/src/`
- Paths shown below assume single project - adjust based on plan.md structure

## Phase 3.1: Setup
- [ ] T001 Create Android project with Kotlin and Jetpack Compose in `android/`
- [ ] T002 Add dependencies to `android/app/build.gradle.kts`: Coroutines, Flow, Hilt, Room, WorkManager, Retrofit, OkHttp, Protobuf, JUnit, Mockito, Turbine, Espresso, Timber
- [ ] T003 Set up project structure with modules: `app`, `core`, `audio`, `stt`, `data` in `android/`
- [ ] T004 Configure linting and code style rules in `android/`

## Phase 3.2: Tests First (TDD) ⚠️ MUST COMPLETE BEFORE 3.3
**CRITICAL: These tests MUST be written and MUST FAIL before ANY implementation**
- [ ] T005 [P] Contract test for `POST /sessions` in `api/tests/contract/test_sessions.py`
- [ ] T006 [P] Contract test for `POST /transcriptions` in `api/tests/contract/test_transcriptions.py`
- [ ] T007 [P] Contract test for `POST /sessions/{id}/highlights` in `api/tests/contract/test_highlights.py`
- [ ] T008 [P] Contract test for `POST /search` in `api/tests/contract/test_search.py`
- [ ] T009 [P] Contract test for `POST /actions` in `api/tests/contract/test_actions.py`
- [ ] T010 [P] Integration test for saving a session in `android/app/src/androidTest/java/com/personalai/integration/SessionSavingTest.kt`
- [ ] T011 [P] Integration test for asking a question in `android/app/src/androidTest/java/com/personalai/integration/MemoryTest.kt`
- [ ] T012 [P] Integration test for triggering an action in `android/app/src/androidTest/java/com/personalai/integration/ActionTriggeringTest.kt`

## Phase 3.3: Core Implementation (ONLY after tests are failing)
- [ ] T013 [P] Create Room entity for `User` in `android/data/src/main/java/com/personalai/data/local/model/UserEntity.kt`
- [ ] T014 [P] Create Room entity for `Session` in `android/data/src/main/java/com/personalai/data/local/model/SessionEntity.kt`
- [ ] T015 [P] Create Room entity for `Transcription` in `android/data/src/main/java/com/personalai/data/local/model/TranscriptionEntity.kt`
- [ ] T016 [P] Create Room entity for `Highlight` in `android/data/src/main/java/com/personalai/data/local/model/HighlightEntity.kt`
- [ ] T017 [P] Create Room entity for `Action` in `android/data/src/main/java/com/personalai/data/local/model/ActionEntity.kt`
- [ ] T018 [P] Create Room entity for `SyncJob` in `android/data/src/main/java/com/personalai/data/local/model/SyncJobEntity.kt`
- [ ] T019 [P] Create Room entity for `ChunkLocalCache` in `android/data/src/main/java/com/personalai/data/local/model/ChunkLocalCacheEntity.kt`
- [ ] T020 Create DAOs for all Room entities in `android/data/src/main/java/com/personalai/data/local/dao/`
- [ ] T021 Create a `Database` class that extends `RoomDatabase` in `android/data/src/main/java/com/personalai/data/local/`
- [ ] T022 Create a `Repository` for each entity in `android/data/src/main/java/com/personalai/data/repository/`
- [ ] T023 Create `UseCase` for each user action in `android/core/src/main/java/com/personalai/core/usecase/`
- [ ] T024 Implement `POST /sessions` endpoint in `api/src/main.py`
- [ ] T025 Implement `POST /transcriptions` endpoint in `api/src/main.py`
- [ ] T026 Implement `POST /sessions/{id}/highlights` endpoint in `api/src/main.py`
- [ ] T027 Implement `POST /search` endpoint in `api/src/main.py`
- [ ] T028 Implement `POST /actions` endpoint in `api/src/main.py`

## Phase 3.4: Integration
- [ ] T029 Implement `ForegroundRecorderService` to capture audio using `AudioRecord` in `android/audio/src/main/java/com/personalai/audio/`
- [ ] T030 Implement a ring buffer to store the last 30-180 minutes of audio in `android/audio/src/main/java/com/personalai/audio/`
- [ ] T031 Integrate WebRTC VAD or Silero VAD for voice activity detection in `android/audio/src/main/java/com/personalai/audio/`
- [ ] T032 Implement `SttPipeline` for local and cloud STT in `android/stt/src/main/java/com/personalai/stt/`
- [ ] T033 Integrate `whisper.cpp` or `Vosk` for local STT in `android/stt/src/main/java/com/personalai/stt/`
- [ ] T034 Integrate OpenAI Whisper, Deepgram, or AssemblyAI for cloud STT in `android/stt/src/main/java/com/personalai/stt/`
- [ ] T035 Implement `SyncEngine` using `WorkManager` to sync data with the cloud in `android/data/src/main/java/com/personalai/data/sync/`
- [ ] T036 Create the main screen with a list of saved sessions in `android/app/src/main/java/com/personalai/app/ui/main/`
- [ ] T037 Create the session screen to display the transcription in `android/app/src/main/java/com/personalai/app/ui/session/`
- [ ] T038 Create the "Memory" screen to ask questions in `android/app/src/main/java/com/personalai/app/ui/memory/`

## Phase 3.5: Polish
- [ ] T039 [P] Write unit tests for all `ViewModels`, `UseCases`, and `Repositories` in `android/app/src/test/java/com/personalai/`
- [ ] T040 [P] Write documentation for all public APIs in `docs/api.md`
- [ ] T041 [P] Implement performance monitoring and battery optimization.

## Dependencies
- Setup (T001-T004) before everything.
- Tests (T005-T012) before implementation (T013-T028).
- Models (T013-T019) before DAOs (T020).
- DAOs (T020) before Database (T021).
- Database (T021) before Repositories (T022).
- Repositories (T022) before UseCases (T023).
- UseCases (T023) before UI (T036-T038).
- API implementation (T024-T028) after API tests (T005-T009).
- Core implementation before integration.
- Everything before polish.

## Parallel Example
```
# Launch T005-T012 together:
Task: "Contract test for `POST /sessions` in `api/tests/contract/test_sessions.py`"
Task: "Contract test for `POST /transcriptions` in `api/tests/contract/test_transcriptions.py`"
Task: "Contract test for `POST /sessions/{id}/highlights` in `api/tests/contract/test_highlights.py`"
Task: "Contract test for `POST /search` in `api/tests/contract/test_search.py`"
Task: "Contract test for `POST /actions` in `api/tests/contract/test_actions.py`"
Task: "Integration test for saving a session in `android/app/src/androidTest/java/com/personalai/integration/SessionSavingTest.kt`"
Task: "Integration test for asking a question in `android/app/src/androidTest/java/com/personalai/integration/MemoryTest.kt`"
Task: "Integration test for triggering an action in `android/app/src/androidTest/java/com/personalai/integration/ActionTriggeringTest.kt`"
```

## Notes
- [P] tasks = different files, no dependencies
- Verify tests fail before implementing
- Commit after each task
- Avoid: vague tasks, same file conflicts

## Task Generation Rules
*Applied during main() execution*

1. **From Contracts**:
   - Each contract file → contract test task [P]
   - Each endpoint → implementation task
   
2. **From Data Model**:
   - Each entity → model creation task [P]
   - Relationships → service layer tasks
   
3. **From User Stories**:
   - Each story → integration test [P]
   - Quickstart scenarios → validation tasks

4. **Ordering**:
   - Setup → Tests → Models → Services → Endpoints → Polish
   - Dependencies block parallel execution

## Validation Checklist
*GATE: Checked by main() before returning*

- [ ] All contracts have corresponding tests
- [ ] All entities have model tasks
- [ ] All tests come before implementation
- [ ] Parallel tasks truly independent
- [ ] Each task specifies exact file path
- [ ] No task modifies same file as another [P] task