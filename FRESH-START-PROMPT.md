# Fresh Start Prompt - Tabla Solo Tempo Cue Android App

**Copy and paste this after clearing the context window:**

---

I'm rebuilding my tabla solo tempo cue Android app from scratch. The first implementation failed (over-engineered, poor UX, crashes). I have a working HTML prototype that proves the design, and I want to port that to Android with a simple, clean implementation.

## Project Context

**What it does:** Pre-plan a sequence of tempos (up to 6) for a tabla solo, then navigate hands-free during performance by tapping anywhere on screen to advance to the next tempo.

**Key constraint:** Used on stage with both hands on drums. Must be glanceable, require zero precision (tap anywhere), and show the whole tempo arc at once.

**Repo location:** `/Users/josephfajen/git/tabla-solo-tempo-cue`

**Android emulator:** Already set up and working (`Medium_Phone_API_36.1`)

## What Exists

1. **HTML prototype** (`html-prototype/tabla-tempo-prototype.html`) - **This is the spec**
   - Tested on phone, works beautifully
   - Tabla-themed colors (saffron, oxblood, skin tones)
   - Performance view: Pulsing drumhead in center, BPM overlaid, active label at top, arc strip at bottom showing all tempos
   - Tap anywhere on screen → advances to next tempo (wraps around)
   - Armed-and-silent until first tap
   - Edit mode: Full-screen replacement with tempo list, +/- steppers for BPM, reorder buttons
   - Simple toggle between performance and edit (Edit/Done button)

2. **PRD.md** - Product requirements (still valid)

3. **Failed Android implementation** - We're discarding this. It had:
   - Proto DataStore (overkill)
   - Dialog-based editing (poor UX)
   - Multi-screen navigation (wrong model)
   - Repository/ViewModel architecture (unnecessary complexity)
   - Crash in repository layer
   - Generic Material Design (no personality)

## What We're Building

**Port the HTML prototype to Android with minimal architecture:**

- **Single Activity** with toggle between performance and edit views
- **Performance view:** Full-screen tap surface with pulsing drumhead (Canvas API)
- **Edit view:** List of tempo editors (match HTML's +/- steppers, reorder, delete)
- **Simple storage:** JSON file (no Proto DataStore)
- **Flat architecture:** No ViewModels, no Repository pattern. Just composables + state.

## Implementation Plan

Read `IMPLEMENTATION-PLAN-V2.md` for the full plan. TL;DR:

1. **Phase 1:** Performance view with pulsing drumhead
2. **Phase 2:** Arc strip (show all tempos)
3. **Phase 3:** Edit mode
4. **Phase 4:** Persistence (JSON)
5. **Phase 5:** Polish (click toggle, keep-awake)

**Build one phase at a time. Test on emulator after each phase.**

## Design Reference

Colors (from HTML):
- Background: `#160F0D`
- Saffron (accent): `#E79A2B`
- Skin (text): `#ECE0CC`
- Oxblood (borders): `#7A2A22`

Typography:
- Labels: Italic serif
- Numbers: Tabular, bold

Visual metaphor: The drumhead with pulsing ring is the core. BPM number overlaid in center.

## Key Principles

1. **Match the HTML prototype** - When in doubt, refer to it
2. **Simple architecture** - No complex patterns
3. **Test frequently** - On emulator after each change
4. **Performance view first** - That's the app

## What I Need From You

Help me build this phase by phase, starting with Phase 1 (pulsing drumhead). When each phase works on the emulator, we'll move to the next.

Let's start by scaffolding Phase 1: the performance view with a pulsing drumhead. I want to see it working on the emulator before we continue.

---

**Additional context if needed:**
- The emulator is already running and has ADB tools configured
- Build commands work: `./gradlew assembleDebug`, `./gradlew installDebug`
- The app package is `com.jfajen.tablacue`
- I can test immediately on the emulator

Ready to start Phase 1?
