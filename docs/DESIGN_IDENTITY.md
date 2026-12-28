# CovenantIQ — Bespoke Design Identity & UX Architecture

## 1. Product Essence & Anti-Slop Differentiation
- **App Name:** CovenantIQ (`com.northfield.covenantiq`)
- **Play Store Title (`<= 30` chars):** `CovenantIQ: HOA CCR & Rules`
- **Archetype:** **Organic Calm** — *Civic Property Folio with Forest Sage & Warm Brass Accents*
- **UX Navigation Paradigm:** **Search-First Indexed Rule Deck & Compliance Checklist**
  - Opens directly to an instant, zero-login-wall search-first rule deck with persistent property binder header, category chips (`All`, `Parking`, `Pets`, `Rentals`, `Solar/EV`, `ARC/Exterior`, `Fines/Hearings`), and a 3-destination folio switcher (`Rule Deck`, `Compliance`, `AI & Binder`) — zero bottom-bar dashboard clutter and zero onboarding carousel walls.

---

## 2. Verified WCAG AA Light & Dark Color System (`>= 4.5:1`)
- **Material You Dynamic Color:** Supported as an optional toggle in Settings (defaults **OFF** so CovenantIQ's Civic Property Folio palette is unmistakable on first launch and screenshots).

| Token | Light Mode (`#F7F9F5` Base) | Dark Mode (`#131713` Base) | Purpose & Verified Contrast |
| --- | --- | --- | --- |
| `background` / `surface` | `#F7F9F5` | `#131713` | Crisp Parchment Sage / Deep Cypress Night |
| `surfaceContainer` | `#EBF0E6` | `#1C221C` | Rule folio cards & checklist trays |
| `surfaceContainerHigh` | `#E1E8DA` | `#252C25` | Active search bar & modal sheet cards |
| `primary` | `#2E6F40` | `#8CD49B` | Forest Sage primary actions & rule badges (`> 5.8:1` on surface) |
| `onPrimary` | `#FFFFFF` | `#083818` | Text/icons on primary buttons (`> 6.1:1`) |
| `primaryContainer` | `#CDE8D3` | `#1A532B` | Selected category pills & compliance pass chips |
| `onPrimaryContainer` | `#0F381B` | `#B8F1C4` | Text inside primary containers (`> 8.5:1`) |
| `secondary` | `#B45309` | `#F5B16D` | Warm Brass deadline warnings, fine escalation accents (`>= 4.77:1`) |
| `onSecondary` | `#FFFFFF` | `#4B2200` | Text on brass badges (`>= 5.02:1`) |
| `secondaryContainer` | `#FDE8D3` | `#6B3404` | Cure-window alert cards |
| `onSecondaryContainer` | `#431C00` | `#FFE0C2` | Text on cure-window alert cards |
| `tertiary` | `#2B5B6C` | `#92CDE0` | Civic Slate Teal for statutory citations & ARC deemed-approved markers |
| `error` | `#B3261E` | `#F2B8B5` | Overdue fine escalation & unenforceable clause flags |
| `onSurface` | `#181D18` | `#E3E8E1` | Primary body & rule text (`> 12:1`) |
| `onSurfaceVariant` | `#414940` | `#C1C9BE` | Metadata, bylaw citations & timestamps (`> 7.5:1`) |

---

## 3. Expressive Typography Pairing (`res/font/`)
- **Display & Section Headings:** **Bitter** (`bitter_variable.ttf`) — Editorial slab serif lending civic authority to CC&R article titles and compliance headers.
- **Body & Checklist Copy:** **Source Sans 3** (`source_sans_3_variable.ttf`) — High-legibility humanist sans optimized for long legal excerpts and `1.5x` system font scaling.
- **Section Codes, Currency & Dates:** **Roboto Mono** (`roboto_mono_variable.ttf`) with `fontFeatureSettings = "tnum"` on every section citation (`§4.02(b)`), countdown day counter, and accrued fine figure (`$250.00`) so live scrubbing never jitters.

---

## 4. Signature Interactive Compose `Canvas` & Haptics
- **`ComplianceTimelineCanvas`:**
  - Interactive Compose `Canvas` Compliance Timeline & Fine Escalation Stepper plotting:
    1. Notice Received (`D+0`)
    2. Statutory Cure Window (`D+cureDays`)
    3. Board Hearing Date (`D+hearingDay`)
    4. Accrued Daily Penalty Step/Curve (`$0` during cure window -> escalating daily/weekly fine accrual up to cap)
    5. ARC Auto-Approval / Deemed-Approved Countdown marker (`D+arcReviewDays`)
  - Supports touch-drag / tap day scrubbing across `D+0..D+60` with `HapticFeedbackType.TextHandleMove` ticks on milestone crossings and `AnimatedContent` numeric readouts.

---

## 5. Native Android Superpowers
1. **Jetpack Glance Home Screen Widget (`CovenantDeadlineWidget`):** Displays the most urgent active Violation Cure Window or ARC Deemed-Approved countdown (`Days Left`, `§ Section`, property label) and opens straight into Compliance on tap.
2. **Quick Settings Tile (`CovenantLookupTileService`):** One-tap tile in the Android notification shade for instant rule lookup during live HOA neighborhood walkthroughs (`ACTION_QUICK_LOOKUP` deep-link).
3. **Static App Shortcuts (`shortcuts.xml`):** Direct shortcuts for *Search CC&Rs*, *Log Violation Notice*, and *AI Fine Check*.
