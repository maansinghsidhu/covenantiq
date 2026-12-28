# 隐私政策 — CovenantIQ

**生效日期：** 2026 年 12 月 28 日  
**开发者：** Northfield Software LTD (Maani Singh)  
**地址：** 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** support@northfieldsoftware.co.uk  

## 1. 离线优先架构
CovenantIQ 使用 Room SQLite 和 DataStore Preferences 将您的 HOA CC&amp;R 文档、规约书签、业主备注、违规整改时间轴及合规核对清单完全存储在您的本地设备上。核心功能无需账号，也无需联网。

## 2. 可选云同步 (CovenantIQ Pro)
如果您选择在设置中使用 Google Credential Manager 登录，CovenantIQ 将通过隔离的 Firebase Identity Platform 租户 (covenantiq-n4y1j) 和 Cloud Firestore 数据库 (covenantiq)，在您的用户 ID (/users/{uid}/...) 下跨设备同步您的物业档案袋。您可以随时登出。

## 3. 可选 AI 罚单审查器 (CovenantIQ Pro)
当您在线点击**交叉审查通知**时，仅您提交的违规通知文本/图片及相关 CC&amp;R 摘录会被发送至 Firebase AI Logic (gemini-2.5-flash) 以生成合规摘要和管委会回复信草稿。离线时，CovenantIQ 在本地进行确定性规则匹配，不产生任何网络调用。

## 4. 支付与数据保留
应用内订阅由 Google Play Billing 安全处理。CovenantIQ 不包含任何第三方广告网络或行为追踪器。如需请求删除云端同步的记录，请联系 support@northfieldsoftware.co.uk。
