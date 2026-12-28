# CovenantIQ — Explorador offline de regras CC&R e registro de conformidade para HOA

Pesquise CC&Rs, estatutos e diretrizes arquitetônicas de HOA de 100 páginas offline em segundos, calcule prazos estatutários de cura de infrações e relógios de aprovação automática ARC, e examine avisos de multas de HOA com o Gemini 2.5 Flash multimodal.

## Recursos principais
- **Conjunto de regras CC&R offline de texto completo:** Busca indexada FTS4 em SQLite em Estacionamento, Animais, Aluguéis/STR, Solar e EV, ARC/Exterior e Multas e Audiências, sem login obrigatório e sem anúncios.
- **Cronograma interativo de conformidade e controle de multas:** Componente personalizado `Canvas` registrando multas acumuladas dia a dia, prazos de cura, marcos de audiência e marcadores de aprovação automática ARC de 45 dias.
- **Lista de verificação de conformidade ARC e disputas:** Monitore evidências fotográficas, verificação de amostras e avisos de recebimento certificados com exportação para CSV (seguro para fórmulas) e pacotes PDF com marca.
- **Superpoderes nativos do Android:** Widget de tela inicial Jetpack Glance para contagens regressivas de prazos ao vivo, bloco de Quick Settings para busca instantânea de regras durante vistorias HOA e atalhos de aplicativos.
- **CovenantIQ Pro (Play Billing v8):** Verificador cruzado multimodal Gemini 2.5 Flash para avisos de multas, pacotes PDF de evidências de disputa e ARC com marca, predefinições de comparação multipropriedade e sincronização opcional com Cloud Firestore via Google Sign-In.

## Compilação a partir do código-fonte
\`\`\`bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
\`\`\`

## Privacidade e código aberto
A busca principal, os cálculos de cronogramas, os favoritos e o monitoramento de listas de verificação funcionam 100% offline no dispositivo. A sincronização opcional em nuvem e a análise com o Gemini 2.5 Flash são executadas apenas quando explicitamente acionadas pelo usuário. Consulte [PRIVACY_POLICY.md](PRIVACY_POLICY.md).