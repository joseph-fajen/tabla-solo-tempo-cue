# Phase 2 Prompt - Arc Strip

**Copy and paste this after clearing the context window:**

---

I'm continuing development on my tabla solo tempo cue Android app. Phase 1 is complete and committed. Now I need to build Phase 2: the Arc Strip.

## Project Context

**Repo:** `/Users/josephfajen/git/tabla-solo-tempo-cue`

**What the app does:** Pre-plan a sequence of tempos (up to 6) for a tabla solo, then navigate hands-free during performance by tapping anywhere on screen to advance to the next tempo.

**HTML prototype (the spec):** `html-prototype/tabla-tempo-prototype.html`

## What's Built (Phase 1)

- `ui/theme/Color.kt` - Tabla palette (saffron, oxblood, skin, syahi)
- `ui/components/Drumhead.kt` - Pulsing drumhead with BPM-synced animation
- `ui/components/SamIndicator.kt` - Screen edge glow on Sam (beat one of tala cycle)
- `ui/PerformanceScreen.kt` - Tap-to-advance, cycle selector, reset button
- `core/model/Tempo.kt` & `Solo.kt` - Simple data classes

The app launches, shows a pulsing drumhead, and advances through 4 hardcoded tempos on tap. Sam indicator glows on beat one of the selected tala cycle.

## Phase 2: Arc Strip

**Goal:** See all tempos at once, know where you are in the solo

From the implementation plan (`IMPLEMENTATION-PLAN-V2.md`):
- Create ArcStrip composable
- Show all tempos in a row at the bottom of the performance view
- Highlight active tempo
- Fade inactive tempos
- Add "slower → faster" caption below

**Reference the HTML prototype** for the exact design:
- `.arc-row` shows all tempos horizontally
- Each `.arc-item` has label (italic) and BPM number
- Active item has full opacity, saffron underline
- Inactive items are dimmed

## Files to Modify

1. Create `ui/components/ArcStrip.kt`
2. Update `ui/PerformanceScreen.kt` to include ArcStrip below the drumhead

## Success Criteria

After Phase 2, the performance view shows:
- Active label at top
- Pulsing drumhead in center
- Arc strip at bottom showing all 4 tempos with active one highlighted

Ready to build Phase 2.
