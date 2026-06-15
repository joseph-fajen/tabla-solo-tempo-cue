# HTML Prototype → Android Mapping

Quick reference for porting HTML prototype to Android/Compose.

---

## Visual Elements

| HTML Element | Android/Compose Equivalent | Notes |
|--------------|---------------------------|-------|
| `.stage` (tap surface) | `Box(modifier = Modifier.fillMaxSize().clickable { })` | Full screen, tap anywhere advances |
| `.head` (drumhead) | `Canvas` with radial gradient | Paint the drum surface |
| `.ring` (pulsing border) | `Canvas` circle with animated scale/alpha | Syncs to BPM |
| `.bpm .num` | `Text` with `fontVariantSettings = "tnum"` | Tabular nums, centered over drumhead |
| `.active-label` | `Text` with italic serif font | Top of screen, shows current section |
| `.arc-row` | `Row` of tempo items | Bottom of screen, shows full sequence |
| `.arc-item` | `Column` with label + bpm | Faded when inactive, highlighted when active |
| Top bar | `TopAppBar` | Edit button + click toggle |
| Edit mode | Full `Column` replacing performance | Not a dialog, fills screen |
| `.erow` (tempo editor) | `Row` with steppers + inputs | +/- buttons, BPM field, label field, reorder, delete |

---

## Colors (CSS → Compose)

```kotlin
// From HTML :root variables
val TablaBackground = Color(0xFF160F0D)      // --bg
val TablaBackgroundRaised = Color(0xFF1F1614) // --bg-raise
val TablaSkin = Color(0xFFECE0CC)            // --skin
val TablaSkinDim = Color(0xFFECE0CC).copy(alpha = 0.34f) // --skin-dim
val TablaSaffron = Color(0xFFE79A2B)         // --saffron
val TablaSaffronSoft = Color(0xFFF4B860)     // --saffron-soft
val TablaOxblood = Color(0xFF7A2A22)         // --oxblood
val TablaSyahi = Color(0xFF0C0807)           // --syahi (drum center)
val TablaLine = Color(0xFF3A2A23)            // --line (borders)
```

---

## Typography

| HTML | Compose |
|------|---------|
| `font-family: var(--display)` | `fontFamily = FontFamily.SansSerif` |
| `font-family: var(--serif)` | `fontFamily = FontFamily.Serif` |
| `font-style: italic` | `fontStyle = FontStyle.Italic` |
| `font-variant-numeric: tabular-nums` | `fontFeatureSettings = "tnum"` |
| `letter-spacing: .14em` | `letterSpacing = 0.14.em` |
| `text-transform: uppercase` | `.uppercase()` in Kotlin |

---

## Animation (HTML → Compose)

### HTML Pulse Logic (lines 303-323)
```javascript
const period = 60000 / t.bpm;
const elapsed = now - startTime;
const phase = (elapsed % period) / period;  // 0→1 per beat
const intensity = Math.pow(1 - phase, 2.2); // snap on beat, decay
ring.style.transform = `scale(${1 + 0.22*intensity})`;
ring.style.opacity = (0.2 + 0.8*intensity);
```

### Android Equivalent
```kotlin
val currentTime = withFrameNanos { it } / 1_000_000f  // millis
val elapsed = currentTime - startTime
val period = 60_000f / bpm
val phase = (elapsed % period) / period
val intensity = (1f - phase).pow(2.2f)

// In Canvas
drawCircle(
    radius = baseRadius * (1f + 0.22f * intensity),
    alpha = 0.2f + 0.8f * intensity,
    color = TablaSaffron
)
```

Use `LaunchedEffect` with `withFrameNanos` for continuous animation.

---

## Interaction Model

### Performance View
- **State:** armed (quiet) → running (pulsing)
- **First tap:** Start pulsing, show first tempo
- **Subsequent taps:** Advance to next tempo (wrap at end)
- **Tap target:** Entire screen (not just drumhead)

### Edit View
- **Entry:** "Edit" button in top bar
- **Exit:** "Done" button returns to performance (resets to first tempo, armed state)
- **Tempo limit:** Max 6 tempos (disable "Add" button at 6)
- **Delete:** Can't delete last tempo (disable button if length == 1)

---

## Storage

### HTML (lines 241-246)
```javascript
let tempos = [
  { bpm: 70,  label: "Peshkar" },
  { bpm: 85,  label: "Kaida"   },
  { bpm: 110, label: "Rela"    },
  { bpm: 170, label: "Tihai"   },
];
```

### Android JSON File
```json
{
  "tempos": [
    {"bpm": 70, "label": "Peshkar"},
    {"bpm": 85, "label": "Kaida"},
    {"bpm": 110, "label": "Rela"},
    {"bpm": 170, "label": "Tihai"}
  ]
}
```

Use `kotlinx.serialization` or `Gson` to parse.

---

## Audio (Click Sound)

### HTML (lines 266-278)
Web Audio API: triangle wave, 1500Hz → 900Hz over 30ms

### Android
Use `SoundPool` or `MediaPlayer` with a short click sample. Simpler than synthesizing.

---

## Screen Wake

### HTML (lines 281-284)
```javascript
navigator.wakeLock.request("screen");
```

### Android
```kotlin
window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
```

In MainActivity or in PerformanceScreen's DisposableEffect.

---

## Default Tempos

Start with these 4 (same as HTML):
- 70 BPM - Peshkar
- 85 BPM - Kaida
- 110 BPM - Rela
- 170 BPM - Tihai

User can edit/reorder in edit mode.

---

## Key HTML Behaviors to Preserve

1. **Armed-and-silent start** - Ring visible but not pulsing until first tap
2. **Tap anywhere** - Not just the drumhead, the entire stage
3. **Wrap-around** - After last tempo, next tap goes to first
4. **Edit mode stops performance** - Entering edit resets to armed state
5. **No back button in performance** - Edit/Done toggle only
6. **Visual hierarchy** - Active tempo is unmistakable (larger, highlighted in arc)

---

## What NOT to Port

- Local storage / IndexedDB (use simple JSON file)
- Web Audio API synthesis (use Android SoundPool)
- CSS transitions (use Compose animations)
- Multiple solos (not in v1)

Keep it simple.
