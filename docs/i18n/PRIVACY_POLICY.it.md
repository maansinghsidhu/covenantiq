# Informativa sulla Privacy — CovenantIQ

**Data di entrata in vigore:** 28 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Indirizzo:** 89 Queens Head Road, Birmingham, UK  
**Contatto:** support@northfieldsoftware.co.uk  

## 1. Architettura Offline-First
CovenantIQ memorizza i documenti CC&amp;R HOA, i segnalibri, le note, le cronologie di correzione e le checklist localmente sul tuo dispositivo utilizzando Room SQLite e DataStore Preferences. Le funzioni principali non richiedono alcun account né connessione internet.

## 2. Sincronizzazione Cloud Facoltativa (CovenantIQ Pro)
Se scegli di accedere con Google Credential Manager nelle Impostazioni, CovenantIQ utilizza un tenant Firebase Identity Platform isolato (covenantiq-n4y1j) e un database Cloud Firestore (covenantiq) per sincronizzare i raccoglitori di proprietà tra i tuoi dispositivi (/users/{uid}/...). Puoi uscire in qualsiasi momento.

## 3. Esaminatore di Multe IA Facoltativo (CovenantIQ Pro)
Quando tocchi **Esamina Avviso** online, solo il testo o la foto dell'avviso e gli estratti CC&amp;R pertinenti vengono inviati a Firebase AI Logic (gemini-2.5-flash) per generare il riepilogo di conformità e la bozza di risposta. Offline, CovenantIQ esegue il matching deterministico locale senza chiamate di rete.

## 4. Pagamenti e Conservazione dei Dati
Gli abbonamenti in-app sono elaborati in modo sicuro da Google Play Billing. CovenantIQ non contiene reti pubblicitarie di terze parti o traccianti comportamentali. Per richiedere la cancellazione dei dati sincronizzati nel cloud, contatta support@northfieldsoftware.co.uk.
