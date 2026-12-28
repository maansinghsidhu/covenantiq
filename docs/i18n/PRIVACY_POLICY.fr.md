# Politique de confidentialité — CovenantIQ

**Date d'entrée en vigueur :** 28 décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Adresse :** 89 Queens Head Road, Birmingham, UK  
**Contact :** support@northfieldsoftware.co.uk  

## 1. Architecture axée sur le mode hors ligne
CovenantIQ stocke vos documents CC&R de HOA, vos favoris de règles, vos notes de propriétaire, vos chronologies de régularisation d'infractions et vos listes de contrôle de conformité localement sur votre appareil à l'aide de Room SQLite et DataStore Preferences. La fonctionnalité principale ne nécessite aucun compte ni connexion Internet.

## 2. Synchronisation cloud optionnelle (CovenantIQ Pro)
Si vous choisissez de vous connecter avec Google Credential Manager dans les Paramètres, CovenantIQ utilise un locataire Firebase Identity Platform isolé (`covenantiq-n4y1j`) et une base de données Cloud Firestore dédiée (`covenantiq`) pour synchroniser vos dossiers de propriétés sur les appareils de votre foyer sous votre ID utilisateur (`/users/{uid}/...`). Vous pouvez vous déconnecter à tout moment.

## 3. Vérificateur d'amendes par IA optionnel (CovenantIQ Pro)
Lorsque vous appuyez sur **Examiner l'avis** en étant en ligne, seuls le texte ou l'image de l'avis d'infraction soumis et les extraits pertinents des CC&R sont envoyés à Firebase AI Logic (`gemini-2.5-flash`) pour générer votre résumé de conformité et le projet de lettre de réponse au conseil. Hors ligne, CovenantIQ effectue une correspondance de règles locale déterministe sans appel réseau.

## 4. Paiements et conservation des données
Les abonnements intégrés à l'application (\`covenantiq_pro_monthly\`, \`covenantiq_pro_yearly\`, \`covenantiq_pro_lifetime\`) sont traités en toute sécurité par Google Play Billing. CovenantIQ ne contient aucun réseau publicitaire tiers ni traqueur comportemental. Pour demander la suppression des dossiers synchronisés dans le cloud, contactez \`support@northfieldsoftware.co.uk\`.