# Phase 5: Polish - Implementation Prompt

## Project Context

**Repo:** `/Users/josephfajen/git/tabla-solo-tempo-cue`

**What the app does:** Pre-plan a sequence of tempos (up to 6) for a tabla solo, then navigate hands-free during performance by tapping anywhere on screen to advance to the next tempo.

**Implementation plan:** `IMPLEMENTATION-PLAN-V2.md`

## What's Built (Phases 1-4)

- **Phase 1:** Performance view with pulsing drumhead, tap-to-advance
- **Phase 2:** Arc strip showing all tempos with active highlight
- **Phase 3:** Edit mode (add/remove/reorder/edit tempos)
- **Phase 4:** Persistence (JSON file, auto-save on Done and SLOWER/FASTER)

All tests passing. App is functional.

## Phase 5: Polish - What Needs Implementation

### 1. Click Toggle (Priority - User Requested)

**Goal:** Optional audible metronome click synced to the pulse

**Existing code:**
- `audio/ClickPlayer.kt` - Already exists with `init()`, `playClick()`, `release()` methods using ToneGenerator
- `ui/components/Drumhead.kt` - Has beat detection logic (lines 74-82) that could trigger clicks

**Implementation needed:**
- Add `onBeat` callback to Drumhead (similar to existing `onSam` callback)
- Add click toggle button to PerformanceScreen top bar
- Wire ClickPlayer to play on each beat when enabled
- Persist click preference (add to storage or use SharedPreferences)
- Initialize ClickPlayer when performance starts, release when stopped

**Beat detection location in Drumhead.kt:**
```kotlin
// Lines 74-82: Beat change detection
if (currentBeat != lastBeatNumber) {
    lastBeatNumber = currentBeat
    // Add onBeat() callback here
    if (currentBeat % cycleLength == 0) {
        onSam()
    }
}
```

### 2. Keep Screen Awake

**Existing code:** `ui/components/KeepScreenOn.kt` - Composable that sets FLAG_KEEP_SCREEN_ON

**Implementation needed:**
- Add `KeepScreenOn()` to PerformanceScreen (only when `isRunning` is true)

### 3. Edge Cases (Already Handled)

These are already implemented - just verify:
- ✅ Can't delete last tempo (`canDelete = tempos.size > 1` in EditScreen.kt:107)
- ✅ BPM clamps to 30-300 (`Tempo.BPM_RANGE` enforced in data class)
- ✅ Empty label handling (placeholder shown in EditScreen)
- ✅ "Tap anywhere to begin" hint (shows when `showHint` is true, fades after first tap)

## Key Files

| File | Purpose |
|------|---------|
| `MainActivity.kt` | App entry, state management, persistence |
| `ui/PerformanceScreen.kt` | Main performance view, needs click toggle |
| `ui/components/Drumhead.kt` | Pulsing animation, beat detection |
| `audio/ClickPlayer.kt` | Click sound (exists, needs wiring) |
| `ui/components/KeepScreenOn.kt` | Screen wake lock (exists, needs adding) |
| `storage/SoloStorage.kt` | JSON persistence |

## Implementation Order

1. **KeepScreenOn** - Quick win, just add composable
2. **Click toggle** - Main feature
   - Add `onBeat` callback to Drumhead
   - Add toggle button to top bar
   - Wire ClickPlayer
   - Persist preference

## Success Criteria

After Phase 5:
- Screen stays on during performance
- Click toggle in top bar (off by default)
- Audible click on each beat when enabled
- Click preference persists across app restarts
- App feels polished and ready for practice use

## Build/Test Commands

```bash
# Build
./gradlew assembleDebug

# Install
./gradlew installDebug

# Launch
adb shell am start -n com.jfajen.tablacue/.MainActivity

# Force close
adb shell am force-stop com.jfajen.tablacue

# Check saved data
adb shell run-as com.jfajen.tablacue cat files/solo.json

# Run tests
./gradlew test
```
