# CovenantIQ — Offline HOA CC&R Rule Scanner & Compliance Folio

Search 100-page HOA CC&Rs, bylaws, and architectural guidelines offline in seconds, calculate statutory violation cure windows and ARC deemed-approved clocks, and cross-examine HOA fine notices with multimodal Gemini 2.5 Flash.

## Key Features
- **Offline Full-Text CC&R Rule Deck:** SQLite FTS4-indexed search across Parking, Pets, Rentals/STR, Solar & EV, ARC/Exterior, and Fines & Hearings with zero forced login and zero ads.
- **Interactive Compliance Timeline & Fine Stepper:** Custom Compose `Canvas` scrubbing day-by-day accrued penalties, cure deadlines, hearing milestones, and 45-day ARC auto-approval markers.
- **ARC & Dispute Compliance Checklist:** Track photo evidence, swatch checks, and certified notice receipts with CSV (formula-safe) and branded PDF packet export.
- **Native Android Superpowers:** Jetpack Glance Home Screen Widget for live cure countdowns, Quick Settings Tile for instant rule lookup during HOA walkthroughs, and App Shortcuts.
- **CovenantIQ Pro (Play Billing v8):** Multimodal Gemini 2.5 Flash fine-notice cross-examiner, branded ARC & dispute evidence PDF packets, multi-property comparison presets, and optional Google Sign-In + tenant-isolated Cloud Firestore binder sync.

## Build From Source
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Privacy & Open Source
Core search, timeline math, bookmarks, and checklist tracking work 100% offline on-device. Optional Cloud Sync and Gemini 2.5 Flash analysis run only when explicitly triggered by the user. See [PRIVACY_POLICY.md](PRIVACY_POLICY.md).
