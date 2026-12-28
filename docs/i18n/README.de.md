# CovenantIQ — Offline-Explorer für HOA-CC&R-Regeln und Compliance-Protokoll

Durchsuchen Sie 100-seitige HOA-CC&Rs, Satzungen und architektonische Richtlinien in Sekunden offline, berechnen Sie gesetzliche Fristen zur Mängelbeseitigung und ARC-Automatikgenehmigungsfristen und prüfen Sie HOA-Bußgeldbescheide mit multimodalem Gemini 2.5 Flash.

## Hauptmerkmale
- **Offline-Volltext-CC&R-Regelwerk:** SQLite-FTS4-indexierte Suche über Parken, Haustiere, Vermietung/STR, Solar & EV, ARC/Außenbereich sowie Bußgelder & Anhörungen, ohne erzwungene Anmeldung und ohne Werbung.
- **Interaktive Compliance- und Bußgeld-Timeline:** Benutzerdefinierte `Canvas`-Komponente zur Verfolgung täglich anfallender Strafen, Mängelbeseitigungsfristen, Anhörungsmeilensteine und der 45-Tage-ARC-Automatikgenehmigungsmarker.
- **ARC-Compliance- und Streit-Checkliste:** Verfolgen Sie Fotobeweise, Musterprüfungen und Einschreibungsnachweise mit CSV-Export (formelsicher) und PDF-Paketen.
- **Native Android-Superkräfte:** Jetpack Glance Startbildschirm-Widget für Live-Fristen-Countdowns, Quick Settings Tile für die sofortige Regelsuche bei HOA-Rundgängen und App-Verknüpfungen.
- **CovenantIQ Pro (Play Billing v8):** Multimodaler Gemini 2.5 Flash-Prüfer für Bußgeldbescheide, Branded-ARC- und Streitbeleg-PDFs, Voreinstellungen für den objektübergreifenden Vergleich und optionale Cloud-Firestore-Synchronisierung via Google Sign-In.

## Aus dem Quellcode kompilieren
\`\`\`bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
\`\`\`

## Datenschutz und Open Source
Die Hauptsuche, Zeitberechnungen, Lesezeichen und das Checklisten-Tracking funktionieren zu 100 % offline auf dem Gerät. Optionale Cloud-Synchronisierung und Gemini 2.5 Flash-Analysen werden nur ausgeführt, wenn sie vom Benutzer ausdrücklich ausgelöst werden. Siehe [PRIVACY_POLICY.md](PRIVACY_POLICY.md).