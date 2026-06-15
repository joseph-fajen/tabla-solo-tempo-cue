# Tabla Solo Tempo Cue App

## Product Requirements Document

# PRD: Tabla Solo Tempo Cue App

**Status:** Draft v1.1 · spec-complete for v1, platform locked
**Owner:** Joe Fajen

---

## 1. Problem

A tabla solo (or a focused practice session) moves through a planned sequence of tempos — slow to fast — over many minutes. The performer needs to lock into each new tempo cleanly and on demand, while their hands are on the drums. Today this means relying on memory, a fixed metronome that has to be re-dialed mid-performance, or a guessed feel. There is no purpose-built way to **pre-plan an ordered set of tempos and step through them with a single tap.**

## 2. Who it's for

The primary user is a solo tabla player who plans the tempo arc of a performance in advance and wants a reliable cue during it. The same person, in a different mode, is a tabla student practicing transitions between set tempos. (You are the design-partner user here; secondary users are other tabla / percussion students.)

## 3. Context of use — the constraint that shapes everything

The app is used **on a stage or a practice mat, with both hands occupied by drums.** That implies:

- **Glanceable, not readable.** A quick look must convey the active tempo as something you can *feel* — a pulse — not a number to parse.
- **One-tap progression, no aiming.** Advancing is the only frequent action; it must require zero precision (see §4).
- **Two acoustic realities.** In practice an audible click is wanted. In performance (live audience, possibly a lehara/backing accompanist holding the tempo) clicking is intrusive and must be silenceable.
- **Small set, one screen.** A solo holds **up to 6 tempos.** The whole arc is always visible on a single screen; no scrolling.
- **Screen stays awake** between taps that are minutes apart, in possibly dim or bright light: high contrast, large targets.

## 4. Resolved design direction

These decisions are settled and drive the rest of the design:

- **Embody, don't just display.** The active tempo is shown as a **visual pulse at its BPM** so the performer can entrain to it, not just read a number. An audible click is a toggle, off by default for stage safety.
- **See the whole arc.** All of the solo's tempos (up to 6), each with its section label, are visible at once. The active one is enlarged; the others stay legible around it so the performer can see where they are and what's coming.
- **The pulse is a throbbing ring.** A ring around the active tempo's number expands/contracts at its BPM. The number itself stays steady and readable; only the ring moves. (Localized, never a full-screen flash, so the arc stays visible.)
- **Armed start.** On opening a solo, nothing pulses. The first tempo is highlighted but silent until the first tap, which starts it running.
- **Tap anywhere to advance, with wraparound.** The whole performance surface is the target. A tap advances to the next tempo; after the last, a tap loops back to the first.
- **Recovery is the same gesture.** There is no separate "back" control. To correct an over-advance, keep tapping to cycle around. (Trade-off accepted: no *direct* back; with ≤6 tempos the loop is short.)
- **Two modes, separated by necessity.** Because every tap in the performance view means "advance," editing controls cannot live there. **Setup and performance are distinct modes.**

## 5. Core concepts

- **Tempo** — a BPM value with a section label (e.g. "peshkar", "kaida", "tihai").
- **Solo (setlist)** — a named, ordered list of up to 6 tempos representing one performance's arc. Reusable across performances; you maintain several.
- **Active tempo** — the one currently cued, enlarged with its ring throbbing. Exactly one at a time.
- **Mode** — *Setup* (build/edit a solo) vs. *Performance* (run it; every tap advances).

## 6. Goals / Non-goals

**Goals**
- Pre-configure a short ordered list of labeled tempos (≤6) before a performance.
- Step through that list with a single tap anywhere on screen, cycling as needed.
- Keep the whole labeled arc visible while making the active tempo unmistakable via a throbbing ring, optionally audible.
- Save and reuse multiple solos.

**Non-goals (for v1)**
- Tala / cycle (matra) tracking or a full theka engine.
- Tap-tempo detection, audio recording, or pitch.
- Automatic tempo ramping between steps (you tap deliberately; the app never auto-advances).
- A separate back/undo control, scrolling lists, multi-device sync, or cloud accounts.

## 7. Functional requirements

### P0 — must have
1. **Setup mode:** create a solo and add an ordered list of up to 6 tempos. For each, enter a **BPM via numeric keypad** (with **+/- steppers for fine nudges**) and a **section label**. Reorder by **drag**; edit and delete any tempo.
2. **Performance mode** shows the whole arc — BPM and label per tempo — on one screen, in order, no scrolling.
3. On entering performance mode the solo is **armed and silent**; the first tempo is highlighted but not pulsing until the first tap.
4. The active tempo is **enlarged with a ring that throbs at its BPM**; the number and its label stay steady and the other tempos remain legible.
5. **Tap anywhere** advances to the next tempo, wrapping from the last back to the first.
6. **Audible click toggle**, off by default.
7. Keep the screen awake while in performance mode.
8. Performance and setup are separate modes; performance-mode taps never edit.

### P1 — should have
9. Save, name, and reopen multiple solos.
10. Remember the last-used solo on launch.

### P2 — later
11. Duplicate a solo as a starting template.
12. Fine nudge (±1 BPM) without leaving performance mode.
13. Subtle "first beat" accent distinct from other pulses.

## 8. Primary flow

1. **Before the show (Setup):** open or create a solo → add up to 6 tempos in order, each a BPM (keypad, steppers to nudge) plus a section label like "peshkar" or "kaida" → drag to reorder → name and save.
2. **At the start (Performance):** open the solo → the whole labeled arc is shown, armed and silent → tap to start the first tempo's ring throbbing.
3. **During:** when ready to shift, tap anywhere → emphasis and ring move to the next tempo.
4. **Recovery:** over-advanced? Keep tapping to cycle around to the one you want.
5. **End:** stop / close. The solo is saved as-is for next time.

## 9. Platform & scope

- **Platform (decided).** Android-native, built in Kotlin / Jetpack Compose / MVVM. Scope is **personal use only** for now; broader distribution is not a goal.
- **Architecture note.** Keep a thin **pure-Kotlin core** — solo data, the advance/wrap logic, persistence — free of Android UI imports, with platform behaviors (audible click, keep-screen-awake, storage) behind small interfaces. Cheap to do now, and it is exactly what a future Kotlin Multiplatform build would share to an iOS front end if iOS ever becomes real.
- **Storage.** Local on-device only; no backend or accounts.

Deliberately deferred (P2 and beyond): iOS, tala/matra tracking, tap-tempo, templates, in-performance nudge, first-beat accent.

## 10. Success criteria

- You can advance tempo mid-solo with a single tap, without looking closely.
- The active tempo is identifiable in under one second, in dim light, without losing sight of the rest of the arc.
- You can tell which section is coming next by its label, not just its number.
- An over-advance is recoverable by continuing to tap around the short loop.
- A full solo can be set up in under a minute.
- The click can be confirmed silent before walking on stage.