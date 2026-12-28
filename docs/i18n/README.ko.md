# CovenantIQ — 오프라인 HOA CC&amp;R 규약 검색 및 준수 관리 폴리오

100페이지에 달하는 HOA CC&amp;R, 규정, 건축 지침을 오프라인에서 몇 초 만에 검색하고, 법정 위반 시정 기간 및 ARC 간주 승인 카운트다운을 계산하며, 멀티모달 Gemini 2.5 Flash로 HOA 벌금 통지서를 교차 검증합니다.

## 주요 기능
- **오프라인 전문 CC&amp;R 검색:** 주차, 반려동물, 임대, 태양광 및 EV, ARC, 벌금에 대한 SQLite FTS4 인덱싱 검색 (로그인 및 광고 없음).
- **인터랙티브 시정 타임라인:** Compose Canvas로 일별 벌금 누적, 시정 마감일, ARC 자동 승인 마일스톤 시각화.
- **준수 및 증거 체크리스트:** 타임스탬프 사진, 컬러 스와치, 내용증명 수령증 추적 및 CSV/PDF 내보내기.
- **네이티브 안드로이드 슈퍼파워:** Glance 홈 화면 위젯, 퀵 설정 타일, 앱 바로 가기.
- **CovenantIQ Pro (Google Play Billing):** Gemini 2.5 Flash 벌금 통지서 심사관, ARC PDF 패킷, 멀티 프로퍼티 비교, Cloud Firestore 동기화.

## 소스코드 빌드
`ash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
`

## 프라이버시 및 오픈소스
핵심 검색, 타임라인 계산, 북마크는 기기 내에서 100% 오프라인으로 작동합니다. [PRIVACY_POLICY.ko.md](PRIVACY_POLICY.ko.md) 참조.
