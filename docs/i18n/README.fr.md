# CovenantIQ — Explorateur hors ligne de règles CC&R et journal de conformité HOA

Recherchez dans les CC&Rs, règlements et directives architecturales de HOA de 100 pages hors ligne en quelques secondes, calculez les délais statutaires de régularisation des infractions et les délais d'approbation automatique ARC, et examinez les avis d'amende de la HOA avec Gemini 2.5 Flash multimodal.

## Fonctionnalités clés
- **Recueil de règles CC&R hors ligne en texte intégral :** Recherche indexée FTS4 dans SQLite pour le stationnement, les animaux, les locations/STR, le solaire et les VE, l'ARC/extérieur et les amendes et audiences, sans connexion obligatoire et sans publicité.
- **Chronologie interactive de conformité et des amendes :** Composant personnalisé `Canvas` affichant les pénalités cumulées au jour le jour, les délais de régularisation, les jalons d'audience et les marqueurs d'approbation automatique ARC de 45 jours.
- **Liste de contrôle de conformité ARC et litiges :** Suivez les preuves photographiques, la vérification des échantillons et les avis de réception recommandés avec exportation CSV (sécurisé pour les formules) et packs PDF personnalisés.
- **Superpouvoirs natifs Android :** Widget d'écran d'accueil Jetpack Glance pour les comptes à rebours de délais en direct, vignette Quick Settings pour la recherche instantanée de règles lors des inspections HOA, et raccourcis d'application.
- **CovenantIQ Pro (Play Billing v8) :** Vérificateur croisé multimodal Gemini 2.5 Flash pour les avis d'amende, dossiers PDF de preuves de litige et ARC personnalisés, préréglages de comparaison multi-propriété et synchronisation optionnelle avec Cloud Firestore via Google Sign-In.

## Compilation depuis les sources
\`\`\`bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
\`\`\`

## Confidentialité et open source
La recherche principale, les calculs de chronologie, les favoris et le suivi des listes de contrôle fonctionnent 100 % hors ligne sur l'appareil. La synchronisation cloud optionnelle et l'analyse Gemini 2.5 Flash ne s'exécutent que lorsqu'elles sont explicitement déclenchées par l'utilisateur. Voir [PRIVACY_POLICY.md](PRIVACY_POLICY.md).