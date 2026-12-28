# Política de privacidade — CovenantIQ

**Data de vigência:** 28 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Endereço:** 89 Queens Head Road, Birmingham, UK  
**Contato:** support@northfieldsoftware.co.uk  

## 1. Arquitetura offline primeiro
O CovenantIQ armazena seus documentos CC&R de HOA, favoritos de regras, notas de proprietários, cronogramas de cura de infrações e listas de verificação de conformidade localmente no seu dispositivo usando Room SQLite e DataStore Preferences. A funcionalidade principal não exige conta nem conexão com a internet.

## 2. Sincronização opcional em nuvem (CovenantIQ Pro)
Se você optar por entrar com o Google Credential Manager nas Configurações, o CovenantIQ usa um locatário isolado do Firebase Identity Platform (`covenantiq-n4y1j`) e um banco de dados Cloud Firestore nomeado (`covenantiq`) para sincronizar suas pastas de propriedades em seus dispositivos domésticos sob o seu ID de usuário (`/users/{uid}/...`). Você pode sair a qualquer momento.

## 3. Verificador cruzado opcional de multas por IA (CovenantIQ Pro)
Quando você toca em **Examinar aviso** enquanto online, apenas o texto ou a imagem do aviso de infração enviado e os trechos relevantes de CC&R são enviados para o Firebase AI Logic (`gemini-2.5-flash`) para gerar seu resumo de conformidade e rascunho de carta de resposta à diretoria. Quando offline, o CovenantIQ executa correspondências de regras locais determinísticas sem chamadas de rede.

## 4. Pagamentos e retenção de dados
As assinaturas no aplicativo (\`covenantiq_pro_monthly\`, \`covenantiq_pro_yearly\`, \`covenantiq_pro_lifetime\`) são processadas com segurança pelo Google Play Billing. O CovenantIQ não contém redes de anúncios de terceiros nem rastreadores comportamentais. Para solicitar a exclusão de registros de pastas sincronizados na nuvem, entre em contato com \`support@northfieldsoftware.co.uk\`.