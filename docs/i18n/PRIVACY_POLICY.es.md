# Política de privacidad — CovenantIQ

**Fecha de vigencia:** 28 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Dirección:** 89 Queens Head Road, Birmingham, UK  
**Contacto:** support@northfieldsoftware.co.uk  

## 1. Arquitectura offline primero
CovenantIQ almacena tus documentos CC&R de HOA, marcadores de reglas, notas de propietarios, cronogramas de subsanación de infracciones y listas de verificación de cumplimiento localmente en tu dispositivo utilizando Room SQLite y DataStore Preferences. La funcionalidad principal no requiere cuenta ni conexión a internet.

## 2. Sincronización opcional en la nube (CovenantIQ Pro)
Si decides iniciar sesión con Google Credential Manager en Configuración, CovenantIQ utiliza un inquilino aislado de Firebase Identity Platform (`covenantiq-n4y1j`) y una base de datos Cloud Firestore nombrada (`covenantiq`) para sincronizar tus carpetas de propiedades en tus dispositivos domésticos bajo tu ID de usuario (`/users/{uid}/...`). Puedes cerrar sesión en cualquier momento.

## 3. Verificador cruzado opcional de multas por IA (CovenantIQ Pro)
Cuando tocas **Examinar aviso** mientras estás en línea, solo el texto o la imagen del aviso de infracción que envíes y los extractos pertinentes de las CC&R se envían a Firebase AI Logic (`gemini-2.5-flash`) para generar tu resumen de cumplimiento y borrador de carta de respuesta a la junta. Cuando estás offline, CovenantIQ ejecuta coincidencias de reglas locales deterministas sin llamadas de red.

## 4. Pagos y retención de datos
Las suscripciones dentro de la aplicación (\`covenantiq_pro_monthly\`, \`covenantiq_pro_yearly\`, \`covenantiq_pro_lifetime\`) se procesan de forma segura mediante Google Play Billing. CovenantIQ no contiene redes publicitarias de terceros ni rastreadores de comportamiento. Para solicitar la eliminación de registros de carpetas sincronizados en la nube, contacta a \`support@northfieldsoftware.co.uk\`.