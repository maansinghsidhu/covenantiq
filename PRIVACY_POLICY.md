# Privacy Policy — CovenantIQ

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD (Maani Singh)  
**Address:** 89 Queens Head Road, Birmingham, UK  
**Contact:** support@northfieldsoftware.co.uk  

## 1. Offline-First Architecture
CovenantIQ stores your HOA CC&R documents, rule bookmarks, homeowner notes, violation cure timelines, and compliance checklists locally on your device using Room SQLite and DataStore Preferences. Core functionality requires no account and no internet connection.

## 2. Optional Cloud Sync (CovenantIQ Pro)
If you choose to sign in with Google Credential Manager in Settings, CovenantIQ uses an isolated Firebase Identity Platform tenant (`covenantiq-n4y1j`) and named Cloud Firestore database (`covenantiq`) to synchronize your property binders across your household devices under your user ID (`/users/{uid}/...`). You may sign out at any time.

## 3. Optional AI Fine-Notice Cross-Examiner (CovenantIQ Pro)
When you tap **Cross-Examine Notice** while online, only the violation notice text/image you submit and relevant CC&R excerpts are sent to Firebase AI Logic (`gemini-2.5-flash`) to generate your compliance summary and draft board response letter. When offline, CovenantIQ runs deterministic local rule matching without network calls.

## 4. Payments & Data Retention
In-app subscriptions (`covenantiq_pro_monthly`, `covenantiq_pro_yearly`, `covenantiq_pro_lifetime`) are processed securely by Google Play Billing. CovenantIQ contains no third-party ad networks or behavioral trackers. To request deletion of cloud-synced binder records, contact `support@northfieldsoftware.co.uk`.
