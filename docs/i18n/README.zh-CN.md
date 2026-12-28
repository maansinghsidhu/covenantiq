# CovenantIQ — 离线 HOA CC&amp;R 规约搜索与合规档案袋

离线秒搜百页 HOA CC&amp;R、 bylaws 及建筑指南，计算法定违规整改期与 ARC 默认批准倒计时，并通过多模态 Gemini 2.5 Flash 交叉审查 HOA 罚款通知。

## 核心功能
- **离线全文 CC&amp;R 搜索：** 基于 SQLite FTS4 的停车、宠物、租赁、太阳能与充电桩、ARC 及罚款全文本索引搜索（零强制登录、零广告）。
- **互动式整改与罚款时间轴：** 自定义 Compose Canvas 逐日追踪罚款累积、整改截止日期及 ARC 自动批准倒计时。
- **合规与证据核对清单：** 追踪带时间戳的照片、色板检查及挂号信收据，支持 CSV 与专业 PDF 导出。
- **原生 Android 超能力：** Glance 桌面小组件、快捷设置磁贴及应用快捷方式。
- **CovenantIQ Pro (Google Play Billing)：** Gemini 2.5 Flash 罚单交叉审查器、品牌 ARC PDF 数据包、多物业对比及云端 Firestore 同步。

## 源码构建
`ash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
`

## 隐私与开源
核心搜索、时间轴计算、书签和清单完全在本地离线运行。详情请参阅 [PRIVACY_POLICY.zh-CN.md](PRIVACY_POLICY.zh-CN.md)。
