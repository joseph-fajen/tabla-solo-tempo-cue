# Tabla Solo Tempo Cue

A personal-use Android app for stepping through pre-planned tempo sequences during tabla solo performances or practice sessions.

**Full spec:** See [PRD.md](PRD.md) for complete requirements, resolved design decisions, and success criteria.

## Tech Stack

- **Platform:** Android (personal use, not for distribution)
- **Language:** Kotlin
- **UI:** Jetpack Compose
- **Architecture:** MVVM
- **Storage:** Local on-device (no backend)

### Architecture Principle

Keep a **pure-Kotlin core** — solo data model, advance/wrap logic, persistence interfaces — free of Android imports. Platform behaviors (audio, screen wake, storage) live behind small interfaces. This makes the core testable and portable (future KMP option).

## Project Structure

```
app/
├── src/main/kotlin/
│   ├── core/           # Pure Kotlin (no Android imports)
│   │   ├── model/      # Solo, Tempo data classes
│   │   ├── logic/      # Advance/wrap state machine
│   │   └── persistence/ # Repository interfaces
│   ├── ui/             # Compose screens
│   │   ├── setup/      # Solo editor
│   │   └── performance/ # Tap-to-advance view
│   ├── audio/          # Click playback
│   └── di/             # Dependency injection
└── src/test/kotlin/    # Unit tests (core logic)
```

## Dev Commands

```bash
# Build
./gradlew assembleDebug

# Run tests
./gradlew test

# Lint
./gradlew lint

# Install on connected device/emulator
./gradlew installDebug
```

## Behavior Rules

### Think Before Coding
Ask clarifying questions before acting. The PRD has resolved decisions — check it first. If something isn't covered, ask rather than assume.

### Simplicity First
This is a personal-use app with ≤6 tempos per solo. Write minimum viable code. Avoid production-scale patterns (DI frameworks, complex state management) unless they genuinely simplify the code.

### Surgical Changes
Touch only what's asked. Don't refactor adjacent code, add comments to unchanged functions, or "improve" things outside the task scope.

### Goal-Driven Execution
Define success criteria before starting work. "The ring pulses at the correct BPM" is testable; "improve the UI" is not.

## Guardrails

### Always Do (auto-approve)
- Format code
- Run lint
- Run tests
- Read any file
- Build the project

### Ask First (confirm before doing)
- Modify PRD.md
- Change architecture patterns
- Add new dependencies
- Refactor across multiple files

### Never Do
- Delete the PRD
- Add network permissions or backend calls
- Add analytics or tracking

## Verification

Changes are validated by:
1. **Compiles:** `./gradlew assembleDebug` succeeds
2. **Tests pass:** `./gradlew test` succeeds
3. **Runs on emulator:** App launches without crash
4. **Manual check:** Feature works as specified in PRD

## Success Criteria (from PRD)

- Advance tempo mid-solo with a single tap, without looking closely
- Active tempo identifiable in under one second, in dim light
- Section labels visible so you know what's coming
- Over-advance recoverable by tapping around the loop
- Full solo setup in under a minute
- Click confirmed silent before stage
