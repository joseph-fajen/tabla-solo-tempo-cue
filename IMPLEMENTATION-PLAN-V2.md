# Implementation Plan v2 - Tabla Solo Tempo Cue

**Status:** Ready to build
**Date:** 2026-06-15
**Approach:** Start fresh, HTML prototype is the spec

---

## Context

The first Android implementation failed. Issues:
- Over-engineered (Proto DataStore, complex navigation)
- Wrong UI paradigm (Material Design cards vs. drumhead metaphor)
- Crash in repository layer
- Poor UX (dialogs, hidden fields, unclear buttons)

The HTML prototype (`html-prototype/tabla-tempo-prototype.html`) was tested on phone and **works beautifully**. It proves the design. This rebuild ports that design to Android.

---

## Core Principles

1. **The HTML prototype is the spec** - Match its design, interaction model, and visual language
2. **Simple architecture** - No Proto DataStore, no complex patterns. JSON file + Compose UI.
3. **Performance view first** - The pulsing drumhead is the app. Everything else supports it.
4. **Test on emulator constantly** - Fast iteration, no surprises

---

## Design Reference (from HTML)

### Visual Language
- **Colors:**
  - Background: `#160F0D` (dark brown)
  - Raised surfaces: `#1F1614`
  - Skin (text): `#ECE0CC`
  - Saffron (accent): `#E79A2B`
  - Oxblood (borders): `#7A2A22`

- **Typography:**
  - Display font: Spline Sans (or system sans fallback)
  - Serif font: Fraunces (or Georgia fallback)
  - Labels: Italic serif
  - Numbers: Tabular nums, bold

### Layout
- **Performance view:** Full screen tap surface
  - Active label at top (italic serif, saffron)
  - Drumhead in center with pulsing ring
  - BPM number overlaid on drumhead
  - Arc strip at bottom showing all tempos
  - "Tap anywhere to begin" hint

- **Edit mode:** Replaces performance view (toggle via Edit/Done button)
  - List of tempo rows (BPM + label + reorder + delete)
  - +/- steppers for BPM (no slider)
  - Add tempo button (disabled at 6 tempos)
  - Done button returns to performance

### Interaction
- **Tap anywhere on stage** → advances to next tempo (wraps around)
- **First tap** → starts the pulse (armed-and-silent until then)
- **Edit button** → enters edit mode (performance stops)
- **Click toggle** → enables/disables audible click (off by default)

### Animation
- **Pulsing ring** synced to BPM:
  - Expands/contracts at tempo
  - Opacity pulses (0.2 → 1.0)
  - Glow increases on beat
  - Smooth, continuous (not discrete)

---

## Architecture

### Simple, flat structure:
```
app/src/main/kotlin/com/jfajen/tablacue/
├── MainActivity.kt           # Single activity
├── ui/
│   ├── PerformanceScreen.kt  # The drumhead + tap-to-advance
│   ├── EditScreen.kt         # Edit mode (replaces performance)
│   ├── components/
│   │   ├── Drumhead.kt       # Canvas drawing + pulsing ring
│   │   ├── ArcStrip.kt       # Bottom tempo overview
│   │   └── TempoEditor.kt    # Single tempo row in edit mode
│   └── theme/
│       ├── Color.kt          # Tabla color palette
│       └── Type.kt           # Typography
├── model/
│   ├── Solo.kt               # Data class
│   └── Tempo.kt              # Data class
└── storage/
    └── SoloStorage.kt        # JSON read/write (simple)
```

### Data Flow
- Single `MutableState<Solo>` in MainActivity
- Pass state + callbacks down to composables
- No ViewModel, no Repository pattern
- JSON file in app's private storage

### Storage Format
```json
{
  "name": "Practice Session",
  "tempos": [
    {"bpm": 70, "label": "Peshkar"},
    {"bpm": 85, "label": "Kaida"},
    {"bpm": 110, "label": "Rela"},
    {"bpm": 170, "label": "Tihai"}
  ]
}
```

---

## Implementation Phases

### Phase 1: Performance View (Core Experience)
**Goal:** See the drumhead pulse and tap to advance

- [ ] Create Color.kt with tabla palette
- [ ] Create Drumhead composable (Canvas API)
  - [ ] Draw drum surface (radial gradient)
  - [ ] Draw pulsing ring (animates with BPM)
  - [ ] Overlay BPM number (centered)
- [ ] Create PerformanceScreen
  - [ ] Active label at top
  - [ ] Drumhead in center
  - [ ] Tap anywhere → advance tempo
  - [ ] First tap → start pulsing (armed state)
- [ ] Hardcode initial tempos (same as HTML)
- [ ] Test on emulator

**Success:** Drumhead pulses smoothly, tap advances through 4 tempos

---

### Phase 2: Arc Strip (Visual Context)
**Goal:** See all tempos at once, know where you are

- [ ] Create ArcStrip composable
  - [ ] Show all tempos in a row
  - [ ] Highlight active tempo
  - [ ] Fade inactive tempos
- [ ] Add to PerformanceScreen below drumhead
- [ ] Test visual clarity (can you see what's coming?)

**Success:** Arc shows full sequence, active tempo is obvious

---

### Phase 3: Edit Mode (Tempo Management)
**Goal:** Add, edit, reorder, delete tempos

- [ ] Create EditScreen
  - [ ] List of TempoEditor rows
  - [ ] Each row: +/- steppers, BPM input, label input, reorder buttons, delete button
  - [ ] Add tempo button (disabled at 6)
  - [ ] Done button
- [ ] Add Edit/Done toggle to PerformanceScreen
- [ ] Switch between performance and edit views
- [ ] Test: can you create a solo from scratch?

**Success:** Can build a 6-tempo solo without frustration

---

### Phase 4: Persistence (Save/Load)
**Goal:** Solos persist across app restarts

- [ ] Create SoloStorage.kt
  - [ ] Save solo to JSON file
  - [ ] Load solo from JSON file
  - [ ] Handle missing file (first launch)
- [ ] Auto-save on Done (exiting edit mode)
- [ ] Load on app launch
- [ ] Test: create solo, close app, reopen

**Success:** Your work doesn't disappear

---

### Phase 5: Polish (Final Details)
**Goal:** Match HTML prototype quality

- [ ] Click toggle (audible metronome)
  - [ ] MediaPlayer or SoundPool for click sound
  - [ ] Sync to pulse animation
- [ ] Keep screen awake during performance
- [ ] Edge cases:
  - [ ] Can't delete last tempo
  - [ ] BPM clamps to 30-300
  - [ ] Empty label handling
- [ ] "Tap anywhere to begin" hint (fades after first tap)

**Success:** Feels polished, ready to use

---

## What We're NOT Building (v1 scope)

- Multiple solos (only current solo persists)
- Solo naming (just "current solo")
- Tala/matra tracking
- Tap-tempo detection
- Cloud sync
- Sharing/export

Keep it simple. One solo, works great.

---

## Development Workflow

1. **Build one phase at a time**
2. **Test on emulator after each phase**
3. **Refer to HTML prototype for design questions**
4. **Keep commits small** (one phase = one commit)

---

## Key Lessons from First Attempt

**Don't:**
- Over-engineer storage (Proto DataStore was overkill)
- Use dialogs for editing (full-screen edit mode is clearer)
- Split UI across multiple navigation screens
- Add architecture "because it's proper Android"

**Do:**
- Match the HTML prototype's design language
- Keep it simple (JSON file, flat architecture)
- Test on device frequently
- Trust the prototype (it works!)

---

## Success Criteria

After this rebuild, you should be able to:
1. Open the app and immediately see a pulsing drumhead
2. Tap anywhere to advance through tempos
3. Enter edit mode, adjust tempos, return to performance
4. Close and reopen the app - your solo is still there
5. Use it during practice without frustration

If these work, we're done.
