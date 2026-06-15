# Feature: Tabla Solo Tempo Cue App v1

## Overview

Build a personal-use Android app for stepping through pre-planned tempo sequences during tabla performances. Two modes: Setup (create/edit solos) and Performance (tap-to-advance with pulsing ring).

**Full requirements:** See `PRD.md`
**Conventions:** See `CLAUDE.md`

## User Story

As a tabla performer, I want to pre-plan my tempo sequence and advance through it with single taps, so I can stay locked into the right tempo without touching a metronome dial mid-performance.

## Feature Metadata

| Attribute | Value |
|-----------|-------|
| Type | New Capability (greenfield) |
| Complexity | Medium |
| Systems | Core logic, Compose UI, Audio, Local persistence |
| Dependencies | Compose, Proto DataStore, ToneGenerator |

---

## Architecture

```
┌─────────────────────────────────────────────┐
│  UI Layer (Compose)                         │
│  ├── SetupScreen (list solos)              │
│  ├── SoloEditorScreen (edit tempos)        │
│  └── PerformanceScreen (tap-to-advance)    │
├─────────────────────────────────────────────┤
│  ViewModel (StateFlow)                      │
│  └── SoloViewModel                         │
├─────────────────────────────────────────────┤
│  Core Layer (Pure Kotlin - no Android)     │
│  ├── Tempo, Solo data classes              │
│  ├── SoloStateMachine (advance/wrap)       │
│  └── SoloRepository interface              │
├─────────────────────────────────────────────┤
│  Platform Layer (Android)                   │
│  ├── DataStoreSoloRepository               │
│  ├── ClickPlayer (ToneGenerator)           │
│  └── KeepScreenOn composable               │
└─────────────────────────────────────────────┘
```

**Key principle:** Core layer has zero Android imports → testable with plain JUnit, portable to KMP.

---

## Key Patterns

### BPM-synced pulsing ring
```kotlin
val scale by rememberInfiniteTransition().animateFloat(
    initialValue = 1f, targetValue = 1.25f,
    animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 60000 / bpm, easing = LinearEasing),
        repeatMode = RepeatMode.Reverse
    )
)
// Apply via Modifier.graphicsLayer { scaleX = scale; scaleY = scale }
```

### Screen wake (Performance mode only)
```kotlin
@Composable
fun KeepScreenOn() {
    val window = (LocalContext.current as? Activity)?.window
    DisposableEffect(Unit) {
        window?.addFlags(FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(FLAG_KEEP_SCREEN_ON) }
    }
}
```

### Click sound (built-in ToneGenerator)
```kotlin
val toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 50) // 50ms beep
// Call toneGenerator.release() when done
```

### State machine transitions
- `arm(solo)` → Armed state (index=0, running=false)
- `tap()` when armed → Start running (same index)
- `tap()` when running → Advance to next (wraparound at end)
- `stop()` → Reset to armed

---

## Files to Create

### Project Root
| File | Purpose |
|------|---------|
| `settings.gradle.kts` | Project settings, include :app |
| `build.gradle.kts` | Root build with plugin aliases |
| `gradle.properties` | JVM args, AndroidX flags |
| `gradle/libs.versions.toml` | Version catalog |
| `.gitignore` | Standard Android ignores |

### App Module
| File | Purpose |
|------|---------|
| `app/build.gradle.kts` | Compose, Proto DataStore deps |
| `app/src/main/AndroidManifest.xml` | Single activity, application class |
| `app/src/main/proto/solo.proto` | TempoProto, SoloProto, AppStateProto |
| `app/src/main/res/values/strings.xml` | App name |
| `app/src/main/res/values/themes.xml` | Base theme |

### Core Layer (`core/`)
| File | Purpose |
|------|---------|
| `model/Tempo.kt` | Data class: bpm (30-300), label |
| `model/Solo.kt` | Data class: id, name, tempos (max 6) |
| `logic/SoloStateMachine.kt` | arm(), tap(), stop() functions |
| `repository/SoloRepository.kt` | Interface: allSolos, saveSolo, deleteSolo |

### Platform Layer
| File | Purpose |
|------|---------|
| `TablaCueApp.kt` | Application class |
| `MainActivity.kt` | Single activity, Compose setContent |
| `data/AppStateSerializer.kt` | Proto DataStore serializer |
| `data/DataStoreSoloRepository.kt` | Repository implementation |
| `audio/ClickPlayer.kt` | ToneGenerator wrapper |

### UI Layer (`ui/`)
| File | Purpose |
|------|---------|
| `theme/Color.kt` | High-contrast colors for stage |
| `theme/Type.kt` | Large, readable typography |
| `theme/Theme.kt` | Dark theme (always) |
| `navigation/Routes.kt` | Setup, Performance, Editor routes |
| `navigation/NavGraph.kt` | NavHost with all routes |
| `viewmodel/SoloViewModel.kt` | State + actions for all screens |
| `components/PulsingRing.kt` | BPM-synced animation |
| `components/TempoCard.kt` | Tempo display (active/inactive) |
| `components/KeepScreenOn.kt` | Screen wake composable |
| `screens/SetupScreen.kt` | Solo list + FAB |
| `screens/SoloEditorScreen.kt` | Name, tempo list, drag-reorder |
| `screens/PerformanceScreen.kt` | Tap-anywhere, tempo arc |

### Tests
| File | Purpose |
|------|---------|
| `core/logic/SoloStateMachineTest.kt` | State transition tests |
| `core/model/SoloTest.kt` | Validation tests |

---

## Implementation Phases

### Phase 1: Project Scaffold
1. Create `settings.gradle.kts` with `:app` module
2. Create `gradle/libs.versions.toml` with versions: AGP 8.5, Kotlin 2.0, Compose BOM 2024.06, DataStore 1.1.1, Reorderable 2.1.1
3. Create root `build.gradle.kts` with plugin aliases
4. Create `gradle.properties`
5. Create `app/build.gradle.kts` with all dependencies + protobuf plugin
6. Create `AndroidManifest.xml`
7. Create `res/values/strings.xml` and `themes.xml`
8. Create directory structure under `app/src/main/kotlin/com/jfajen/tablacue/`
9. **Validate:** `./gradlew :app:dependencies`

### Phase 2: Core Layer
1. Create `Tempo.kt` — data class with BPM validation (30-300), label validation (not blank), DEFAULT_LABELS constant
2. Create `Solo.kt` — data class with id (UUID), name, tempos list, MAX_TEMPOS=6 validation
3. Create `SoloStateMachine.kt` — PerformanceState data class + arm/tap/stop functions
4. Create `SoloRepository.kt` — interface with Flow-based reads, suspend writes
5. Create `SoloStateMachineTest.kt` — test arm, tap start, tap advance, wraparound, stop
6. Create `SoloTest.kt` — test validations
7. **Validate:** `./gradlew :app:test`

### Phase 3: Platform Layer
1. Create `solo.proto` — TempoProto, SoloProto, AppStateProto messages
2. Create `AppStateSerializer.kt` — DataStore serializer
3. Create `DataStoreSoloRepository.kt` — implement interface with proto<->domain mapping
4. Create `ClickPlayer.kt` — ToneGenerator wrapper with playClick(), release()
5. **Validate:** `./gradlew :app:compileDebugKotlin`

### Phase 4: UI Foundation
1. Create `TablaCueApp.kt` — empty Application class
2. Create `Color.kt` — dark theme colors (PrimaryDark, ActiveRing, InactiveCard, etc.)
3. Create `Type.kt` — large displayLarge for BPM, headlineMedium for labels
4. Create `Theme.kt` — darkColorScheme, always dark
5. Create `Routes.kt` — sealed class with Setup, Performance(soloId), Editor(soloId)
6. Create `SoloViewModel.kt` — StateFlows for allSolos, performanceState, editorSolo; actions for CRUD + tap
7. Create `KeepScreenOn.kt` — DisposableEffect with FLAG_KEEP_SCREEN_ON
8. **Validate:** `./gradlew :app:compileDebugKotlin`

### Phase 5: Performance Screen
1. Create `PulsingRing.kt` — rememberInfiniteTransition, graphicsLayer scaling, CircleShape border
2. Create `TempoCard.kt` — Card with BPM + label, wraps PulsingRing when active+running
3. Create `PerformanceScreen.kt`:
   - Load solo via viewModel.enterPerformanceMode(soloId)
   - KeepScreenOn composable
   - Top bar: back button, solo name, click toggle
   - "Tap to start" text when armed
   - Tempo cards in rows of 3
   - Box with clickable modifier covering full screen → viewModel.tap()
   - LaunchedEffect to play click on tempo change
4. **Validate:** `./gradlew :app:compileDebugKotlin`

### Phase 6: Setup Screen
1. Create `SetupScreen.kt`:
   - LazyColumn of solos with play/edit/delete actions
   - FAB to create new solo
   - Empty state message
2. Create `SoloEditorScreen.kt`:
   - TopAppBar with back + save
   - OutlinedTextField for solo name
   - LazyColumn of tempos (standard Compose, no drag-reorder)
   - Add tempo dialog: BPM with steppers, label with preset buttons
   - Each tempo item: BPM/label display, delete button
3. Create `NavGraph.kt` — wire all routes with proper arguments
4. **Validate:** `./gradlew :app:compileDebugKotlin`

### Phase 7: Integration
1. Create `MainActivity.kt` — viewModels(), setContent with theme and NavGraph
2. Run `./gradlew :app:assembleDebug`
3. Install on emulator: `./gradlew :app:installDebug`
4. Manual test: create solo → add 3 tempos → save → play → tap through → verify wraparound
5. **Validate:** All acceptance criteria pass

---

## Validation Commands

```bash
# Compile
./gradlew :app:compileDebugKotlin

# Unit tests
./gradlew :app:test

# Lint
./gradlew :app:lint

# Build APK
./gradlew :app:assembleDebug

# Install & launch
./gradlew :app:installDebug
adb shell am start -n com.jfajen.tablacue/.MainActivity
```

---

## Acceptance Criteria

- [ ] Create, name, save solos with up to 6 tempos
- [ ] Add tempos with BPM (30-300) and section label
- [ ] Delete tempos and solos
- [ ] Performance mode shows all tempos on one screen
- [ ] Armed state on entry (highlighted, not pulsing)
- [ ] First tap starts pulsing ring
- [ ] Subsequent taps advance with wraparound
- [ ] Ring pulses at correct BPM
- [ ] Click toggle works
- [ ] Screen stays awake in performance mode
- [ ] All unit tests pass
- [ ] App builds and runs without crashes

---

## Dependencies

```toml
# gradle/libs.versions.toml key entries
[versions]
agp = "8.5.0"
kotlin = "2.0.0"
compose-bom = "2024.06.00"
datastore = "1.1.1"
protobuf = "3.24.0"
navigation = "2.7.7"
lifecycle = "2.8.3"

[libraries]
# Core: androidx-core-ktx, lifecycle-runtime, activity-compose
# Compose: compose-bom, ui, material3, ui-tooling-preview
# Navigation: navigation-compose
# Persistence: datastore, protobuf-kotlin-lite
# Coroutines: kotlinx-coroutines-core, kotlinx-coroutines-android
# Audio: ToneGenerator (built-in, no dependency needed)
```

---

## Notes

### Design Decisions
- **Pure-Kotlin core** — Testable, KMP-ready
- **Proto DataStore over Room** — Simpler for <1KB data
- **ToneGenerator over SoundPool** — Built-in, no external files needed
- **Dark theme only** — Stage visibility
- **No drag-reorder** — With ≤6 tempos, delete and re-add is sufficient

### Risks
| Risk | Mitigation |
|------|------------|
| High BPM timing | LinearEasing, graphicsLayer |
| Gradle/Proto config | Standard setup; debug if needed |

### Future (P2+)
- In-performance BPM nudge
- First-beat accent
- AudioTrack for sample-accurate timing
- iOS via KMP
