# CovenantIQ — Explorador offline de reglas CC&R y registro de cumplimiento para HOA

Busca en CC&Rs, estatutos y normas arquitectónicas de HOA de 100 páginas offline en segundos, calcula plazos estatutarios de subsanación de infracciones y relojes de aprobación automática ARC, y examina avisos de multas de HOA con Gemini 2.5 Flash multimodal.

## Características principales
- **Conjunto de reglas CC&R offline de texto completo:** Búsqueda indexada FTS4 en SQLite en Estacionamiento, Mascotas, Alquileres/STR, Solar y EV, ARC/Exterior y Multas y Audiencias, sin inicio de sesión obligatorio y sin anuncios.
- **Cronograma interactivo de cumplimiento y control de multas:** Componente personalizado `Canvas` que registra multas acumuladas día a día, plazos de subsanación, hitos de audiencia y marcadores de aprobación automática ARC de 45 días.
- **Lista de verificación de cumplimiento ARC y disputas:** Realiza un seguimiento de pruebas fotográficas, verificación de muestras y acuses de recibo certificados con exportación a CSV (seguro para fórmulas) y paquetes PDF con marca.
- **Superpoderes nativos de Android:** Widget de pantalla de inicio Jetpack Glance para cuentas regresivas de plazos en vivo, mosaico de Quick Settings para búsqueda instantánea de reglas durante recorridos HOA y accesos directos de aplicaciones.
- **CovenantIQ Pro (Play Billing v8):** Verificador cruzado multimodal Gemini 2.5 Flash para avisos de multas, paquetes PDF de pruebas de disputa y ARC con marca, ajustes preestablecidos de comparación multipropiedad y sincronización opcional con Cloud Firestore mediante Google Sign-In.

## Compilación desde el código fuente
\`\`\`bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
\`\`\`

## Privacidad y código abierto
La búsqueda principal, los cálculos de cronogramas, los marcadores y el seguimiento de listas de verificación funcionan 100% offline en el dispositivo. La sincronización opcional en la nube y el análisis con Gemini 2.5 Flash se ejecutan únicamente cuando el usuario los activa explícitamente. Consulta [PRIVACY_POLICY.md](PRIVACY_POLICY.md).