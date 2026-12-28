# Datenschutzrichtlinie — CovenantIQ

**Gültig ab:** 28. Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh)  
**Adresse:** 89 Queens Head Road, Birmingham, UK  
**Kontakt:** support@northfieldsoftware.co.uk  

## 1. Offline-First-Architektur
CovenantIQ speichert Ihre HOA-CC&R-Dokumente, Regel-Lesezeichen, Eigentümernotizen, Fristen zur Mängelbeseitigung und Compliance-Checklisten lokal auf Ihrem Gerät mithilfe von Room SQLite und DataStore Preferences. Die Kernfunktionalität erfordert kein Konto und keine Internetverbindung.

## 2. Optionale Cloud-Synchronisierung (CovenantIQ Pro)
Wenn Sie sich in den Einstellungen über den Google Credential Manager anmelden, verwendet CovenantIQ einen isolierten Firebase Identity Platform-Mandanten (`covenantiq-n4y1j`) und eine benannte Cloud Firestore-Datenbank (`covenantiq`), um Ihre Immobilienordner unter Ihrer Benutzer-ID (`/users/{uid}/...`) auf Ihren Haushaltsgeräten zu synchronisieren. Sie können sich jederzeit abmelden.

## 3. Optionaler KI-Bußgeldbescheid-Prüfer (CovenantIQ Pro)
Wenn Sie im Online-Modus auf **Bescheid prüfen** tippen, werden nur der von Ihnen übermittelte Text bzw. das Bild des Verstoßbescheids und relevante CC&R-Auszüge an Firebase AI Logic (`gemini-2.5-flash`) gesendet, um Ihre Compliance-Zusammenfassung und den Entwurf für das Antwortschreiben an den Vorstand zu generieren. Im Offline-Modus führt CovenantIQ deterministische lokale Regelabgleiche ohne Netzwerkaufrufe durch.

## 4. Zahlungen und Datenspeicherung
In-App-Abonnements (\`covenantiq_pro_monthly\`, \`covenantiq_pro_yearly\`, \`covenantiq_pro_lifetime\`) werden sicher über Google Play Billing abgewickelt. CovenantIQ enthält keine Werbenetzwerke von Drittanbietern oder Verhaltens-Tracker. Um die Löschung von in der Cloud synchronisierten Ordnerdatensätzen zu beantragen, wenden Sie sich an \`support@northfieldsoftware.co.uk\`.