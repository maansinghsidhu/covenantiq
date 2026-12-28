# CovenantIQ (`covenantiq`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #72 of 150 (Wave 3 · Position #12/30)
- **Package ID:** `com.northfield.covenantiq`
- **Google Play Title (`<= 30` chars):** `CovenantIQ: HOA CCR & Rules`
- **Cluster & Pillar:** `B1` — Contracts, Bills, Estimates, Policies & Fine-Print Multimodal AI Decoders (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **88/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `covenantiq-n4y1j`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `covenantiq`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#covenantiq`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Search 100-page HOA CC&Rs in seconds and verify fine notices offline.
- **Competitor Gap Verified:** Homeowners dealing with 100-page HOA CC&R PDFs and sudden violation fine notices currently rely on generic OCR PDF scanners that charge weekly subscriptions, struggle to search scanned multi-column legal bylaws, and offer zero structured tracking for architectural modification (ARC) deadlines or statutory cure windows.
- **Primary ASO Keyword:** `hoa ccr rule scanner`
- **Secondary ASO Keywords:** `hoa bylaw lookup app`, `ccr document search android`, `hoa fine dispute helper`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Search-First Indexed Rule Deck & Compliance Checklist**
- **Design Archetype:** Organic Calm (Civic Property Folio with Forest Sage & Warm Brass Accents)
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F7F9F5` · Dark Surface: `#131713`
  - Primary Accent: `#2E6F40` · Secondary Accent: `#B45309`
- **Typography Pairing:** Bitter (Editorial Slab) + Source Sans 3 (Body) + Roboto Mono (Section & Date Codes) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Compose Canvas Compliance Timeline & Fine Escalation Stepper plotting cure windows, hearing dates, and accrued penalty curves
- **Native Android Superpower:** Jetpack Glance Home Screen Widget showing active ARC / Violation Cure Deadline Countdown + Quick Settings Tile for instant rule lookup during HOA walkthroughs
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Offline FTS5 SQLite HOA CC&R & rule-indexing engine: extracts and chunks multi-page scanned CC&R/bylaw PDFs locally via ML Kit/PDF text into searchable sections (Parking, Pets, Rentals/STR, Solar/EV, Fence/Paint ARC, Fines/Hearings); computes fine-escalation timelines and ARC auto-approval/deemed-approved countdowns using deterministic calendar math completely offline.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline full-text FTS5 search across imported CC&R, bylaw, and rule PDFs with zero login wall and zero ads
- Offline violation-notice cure deadline calculator & ARC submission checklist builder
- Single-property rule bookmarking by category (Parking, Rentals, Pets, Solar/EV, Exterior) with plain-English note tags
- Basic text/Markdown summary export of relevant CC&R excerpts for board emails

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`covenantiq_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`covenantiq_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`covenantiq_pro_lifetime`): `$49.99`
- **Pro Features:**
- Multimodal Gemini 2.5 Flash fine-notice & multi-page bylaw cross-checker outputting structured JSON compliance verdicts and board response drafts
- Household & co-owner binder sync via Firebase Auth (Google Sign-In + Identity Platform Tenant) and named Cloud Firestore DB
- Branded Architectural Review (ARC) Application & Dispute Evidence PDF packet with cited CC&R sections
- Multi-property CC&R comparison presets (for buyers evaluating multiple HOA communities) and fine-escalation analytics
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal Firebase AI Logic (gemini-2.5-flash) HOA fine-notice photo & CC&R section cross-examiner returning structured JSON plain-English rule summaries, exact bylaw section citations, and polite HOA board hearing / ARC variance response letters.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`hoa_documents`, `ccr_sections`, `violation_cases`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-offline-ccr-fts-search-bookmark.yaml`
- `.maestro/02-violation-cure-deadline-checklist.yaml`
- `.maestro/03-pro-ai-fine-cross-check-pdf.yaml`
