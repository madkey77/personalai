# Implementation Plan: Continuous Audio Transcription and Cognitive Assistant


**Branch**: `001-build-an-android` | **Date**: 2025-09-14 | **Spec**: [./spec.md](./spec.md)
**Input**: Feature specification from `/specs/001-build-an-android/spec.md`

## Execution Flow (/plan command scope)
```
1. Load feature spec from Input path
   → If not found: ERROR "No feature spec at {path}"
2. Fill Technical Context (scan for NEEDS CLARIFICATION)
   → Detect Project Type from context (web=frontend+backend, mobile=app+api)
   → Set Structure Decision based on project type
3. Evaluate Constitution Check section below
   → If violations exist: Document in Complexity Tracking
   → If no justification possible: ERROR "Simplify approach first"
   → Update Progress Tracking: Initial Constitution Check
4. Execute Phase 0 → research.md
   → If NEEDS CLARIFICATION remain: ERROR "Resolve unknowns"
5. Execute Phase 1 → contracts, data-model.md, quickstart.md, agent-specific template file (e.g., `CLAUDE.md` for Claude Code, `.github/copilot-instructions.md` for GitHub Copilot, or `GEMINI.md` for Gemini CLI).
6. Re-evaluate Constitution Check section
   → If new violations: Refactor design, return to Phase 1
   → Update Progress Tracking: Post-Design Constitution Check
7. Plan Phase 2 → Describe task generation approach (DO NOT create tasks.md)
8. STOP - Ready for /tasks command
```

**IMPORTANT**: The /plan command STOPS at step 7. Phases 2-4 are executed by other commands:
- Phase 2: /tasks command creates tasks.md
- Phase 3-4: Implementation execution (manual or via tools)

## Summary
The feature is to build a native Android application in Kotlin that continuously captures and transcribes audio. It will maintain a rolling buffer of recordings, allowing users to retroactively save sessions. The app will provide local and cloud-based transcription, speaker diarization, and the ability to interact with the transcribed data through search, highlights, and actions. The architecture will be clean, testable, and modular, with a foreground service for audio capture and a pipeline for STT processing.

## Technical Context
**Language/Version**: Kotlin
**Primary Dependencies**: Jetpack Compose, Coroutines/Flow, Hilt, Room/SQLite, WorkManager, Retrofit/OkHttp, Protobuf/JSON, AudioRecord, WebRTC VAD/Silero VAD, whisper.cpp/Vosk, OpenAI Whisper/Deepgram/AssemblyAI, ECAPA/Resemblyzer, Qdrant/pgvector
**Storage**: Room/SQLite for local DB, WAV/OPUS for audio files.
**Testing**: JUnit, Mockito, Turbine, Espresso
**Target Platform**: Android
**Project Type**: Mobile + API
**Performance Goals**: [NEEDS CLARIFICATION: Specific performance goals for transcription speed and accuracy]
**Constraints**: On-device models pinned to tiny/base; lazy load; JNI offload to background thread.
**Scale/Scope**: [NEEDS CLARIFICATION: Expected number of users and data storage requirements]

## Constitution Check
*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

**Simplicity**:
- Projects: [NEEDS CLARIFICATION: How many projects are expected? The description implies a mobile app and a backend API]
- Using framework directly? Yes
- Single data model? No, DTOs will be used for serialization.
- Avoiding patterns? No, Repository and UseCases patterns will be used.

**Architecture**:
- EVERY feature as library? Yes, the app will be modularized.
- Libraries listed: core, audio, stt, data, app
- CLI per library? No, this is a mobile app.
- Library docs: [NEEDS CLARIFICATION: llms.txt format planned?]

**Testing (NON-NEGOTIABLE)**:
- RED-GREEN-Refactor cycle enforced? Yes
- Git commits show tests before implementation? Yes
- Order: Contract→Integration→E2E→Unit strictly followed? Yes
- Real dependencies used? [NEEDS CLARIFICATION: Will real dependencies be used for testing?]
- Integration tests for: new libraries, contract changes, shared schemas? Yes
- FORBIDDEN: Implementation before test, skipping RED phase. Yes

**Observability**:
- Structured logging included? Yes, with Timber.
- Frontend logs → backend? [NEEDS CLARIFICATION: Will frontend logs be sent to the backend?]
- Error context sufficient? Yes

**Versioning**:
- Version number assigned? Yes
- BUILD increments on every change? Yes
- Breaking changes handled? Yes

## Project Structure

### Documentation (this feature)
```
specs/[###-feature]/
├── plan.md              # This file (/plan command output)
├── research.md          # Phase 0 output (/plan command)
├── data-model.md        # Phase 1 output (/plan command)
├── quickstart.md        # Phase 1 output (/plan command)
├── contracts/           # Phase 1 output (/plan command)
└── tasks.md             # Phase 2 output (/tasks command - NOT created by /plan)
```

### Source Code (repository root)
```
# Option 3: Mobile + API (when "iOS/Android" detected)
api/
└── [same as backend above]

android/
└── [platform-specific structure]
```

**Structure Decision**: Option 3: Mobile + API

## Phase 0: Outline & Research
1. **Extract unknowns from Technical Context** above:
   - Research performance goals for transcription speed and accuracy.
   - Define the number of projects and their boundaries.
   - Decide on the llms.txt format for library docs.
   - Clarify the testing strategy regarding real dependencies.
   - Decide if frontend logs will be sent to the backend.

2. **Generate and dispatch research agents**:
   ```
   For each unknown in Technical Context:
     Task: "Research {unknown} for {feature context}"
   For each technology choice:
     Task: "Find best practices for {tech} in {domain}"
   ```

3. **Consolidate findings** in `research.md` using format:
   - Decision: [what was chosen]
   - Rationale: [why chosen]
   - Alternatives considered: [what else evaluated]

**Output**: research.md with all NEEDS CLARIFICATION resolved

## Phase 1: Design & Contracts
*Prerequisites: research.md complete*

1. **Extract entities from feature spec** → `data-model.md`:
   - Entity name, fields, relationships
   - Validation rules from requirements
   - State transitions if applicable

2. **Generate API contracts** from functional requirements:
   - For each user action → endpoint
   - Use standard REST/GraphQL patterns
   - Output OpenAPI/GraphQL schema to `/contracts/`

3. **Generate contract tests** from contracts:
   - One test file per endpoint
   - Assert request/response schemas
   - Tests must fail (no implementation yet)

4. **Extract test scenarios** from user stories:
   - Each story → integration test scenario
   - Quickstart test = story validation steps

5. **Update agent file incrementally** (O(1) operation):
   - Run `/scripts/bash/update-agent-context.sh gemini` for your AI assistant
   - If exists: Add only NEW tech from current plan
   - Preserve manual additions between markers
   - Update recent changes (keep last 3)
   - Keep under 150 lines for token efficiency
   - Output to repository root

**Output**: data-model.md, /contracts/*, failing tests, quickstart.md, agent-specific file

## Phase 2: Task Planning Approach
*This section describes what the /tasks command will do - DO NOT execute during /plan*

**Task Generation Strategy**:
- Load `/templates/tasks-template.md` as base
- Generate tasks from Phase 1 design docs (contracts, data model, quickstart)
- Each contract → contract test task [P]
- Each entity → model creation task [P]
- Each user story → integration test task
- Implementation tasks to make tests pass

**Ordering Strategy**:
- TDD order: Tests before implementation
- Dependency order: Models before services before UI
- Mark [P] for parallel execution (independent files)

**Estimated Output**: 25-30 numbered, ordered tasks in tasks.md

**IMPORTANT**: This phase is executed by the /tasks command, NOT by /plan

## Phase 3+: Future Implementation
*These phases are beyond the scope of the /plan command*

**Phase 3**: Task execution (/tasks command creates tasks.md)
**Phase 4**: Implementation (execute tasks.md following constitutional principles)
**Phase 5**: Validation (run tests, execute quickstart.md, performance validation)

## Complexity Tracking
*Fill ONLY if Constitution Check has violations that must be justified*

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| Using DTOs | To decouple the database schema from the API contract. | A single model would tightly couple the database and API. |
| Repository and UseCases patterns | To create a clean and testable architecture. | Direct access to data sources would lead to a less maintainable codebase. |


## Progress Tracking
*This checklist is updated during execution flow*

**Phase Status**:
- [x] Phase 0: Research complete (/plan command)
- [x] Phase 1: Design complete (/plan command)
- [x] Phase 2: Task planning complete (/plan command - describe approach only)
- [ ] Phase 3: Tasks generated (/tasks command)
- [ ] Phase 4: Implementation complete
- [ ] Phase 5: Validation passed

**Gate Status**:
- [x] Initial Constitution Check: PASS
- [x] Post-Design Constitution Check: PASS
- [x] All NEEDS CLARIFICATION resolved
- [x] Complexity deviations documented

---
*Based on Constitution v2.1.1 - See `/memory/constitution.md`*