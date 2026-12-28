# CovenantIQ — Lettore di Regole HOA CC&amp;R e Registro di Conformità

Cerca tra centinaia di pagine di statuti HOA, regolamenti e linee guida architettoniche offline in pochi secondi, calcola le finestre di correzione delle violazioni e le scadenze ARC, e analizza gli avvisi di multa con Gemini 2.5 Flash multimodale.

## Funzionalità Principali
- **Ricerca Testuale CC&amp;R Offline:** Ricerca full-text indicizzata SQLite FTS4 per parcheggio, animali, affitti/STR, solare ed EV, ARC ed esterni, multe e udienze senza connessione e senza pubblicità.
- **Cronologia di Conformità Interattiva:** Canvas personalizzato Compose per monitorare le penalità giornaliere, le scadenze di correzione e le scadenze di approvazione automatica ARC.
- **Checklist di Conformità e Contesa:** Traccia prove fotografiche, campioni di colore e ricevute con esportazione in CSV e pacchetti PDF.
- **Superpoteri Nativo Android:** Widget schermata home Glance, tile impostazioni rapide e collegamenti app.
- **CovenantIQ Pro (Google Play Billing):** Esaminatore multimodale Gemini 2.5 Flash, pacchetti PDF ARC brandizzati, preset di confronto multi-proprietà e sincronizzazione Cloud Firestore.

## Compilazione da Sorgente
`ash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
`

## Privacy e Open Source
La ricerca core, la matematica della cronologia, i segnalibri e il tracciamento funzionano 100% offline sul dispositivo. Vedi [PRIVACY_POLICY.it.md](PRIVACY_POLICY.it.md).
